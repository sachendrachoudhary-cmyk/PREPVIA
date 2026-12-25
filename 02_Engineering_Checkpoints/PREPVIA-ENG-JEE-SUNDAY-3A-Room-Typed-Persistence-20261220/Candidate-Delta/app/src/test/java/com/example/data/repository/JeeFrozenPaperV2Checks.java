package com.example.data.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.security.*;
import java.nio.charset.StandardCharsets;
import static com.example.data.repository.JeeSundayPaperContract.*;
import static com.example.data.repository.JeeFrozenPaperV2.*;

public final class JeeFrozenPaperV2Checks {
    private static final LocalDate DATE=LocalDate.of(2026,12,27);
    private static final String SYL=String.format("%064x",2027);
    private static void check(boolean x) { if(!x) throw new AssertionError("Check failed"); }
    private static void reject(Runnable r) { try {r.run();}catch(IllegalArgumentException e){return;} throw new AssertionError("Expected rejection"); }
    private static String digest(byte[] b) {
        try {StringBuilder s=new StringBuilder();for(byte x:MessageDigest.getInstance("SHA-256").digest(b))s.append(String.format("%02x",x&255));return s.toString();}
        catch(GeneralSecurityException e){throw new AssertionError(e);}
    }
    private static class Fixture {
        final String id; final Slot slot; final List<Section> sections; final List<Selection> rows=new ArrayList<>();
        final Map<String,Binding> bindings=new HashMap<>();
        Fixture(String id,Slot slot,List<Section> sections,int offset) {
            this.id=id;this.slot=slot;this.sections=new ArrayList<>(sections);int ix=offset;
            for(int n=0;n<sections.size();n++) {Section s=sections.get(n);
                for(int j=0;j<s.count;j++){
                    String q="synthetic_"+(++ix); List<Option> options=new ArrayList<>(); int mask=0;
                    BigDecimal low=null,high=null;
                    if(s.kind==Kind.SINGLE_CHOICE || s.kind==Kind.MULTIPLE_CHOICE) {
                        for(int k=0;k<4;k++)options.add(new Option(q+"_opt"+k,String.valueOf((char)('A'+k)),"Choice "+k));
                        mask=s.kind==Kind.SINGLE_CHOICE?2:7;
                    }else{low=new BigDecimal(s.kind==Kind.INTEGER?"12":"1.70");high=new BigDecimal(s.kind==Kind.INTEGER?"12":"1.75");}
                    Content c=new Content(q,"concept_"+ix,s.subject,s.kind,"Synthetic prompt "+ix+" Ω","Synthetic explanation "+ix,options,mask,low,high);
                    String rev=String.format(Locale.ROOT,"%064x",ix);
                    rows.add(new Selection(new Item(q,rev,slot.exam,s.subject,s.kind,n),c));
                    bindings.put(q,new Binding(q,rev,c.payloadSha256(),"synthetic_evidence_"+ix,slot.exam,2027,1,SYL));
                }
            }
        }
        JeeFrozenPaperV2 seal(){return capture(id,slot,2027,1,SYL,"candidate-policy",slot.opens.minusSeconds(3600),sections,rows,bindings);}
    }
    private static Fixture mainFixture(){return new Fixture("synthetic_main",mainSlot(DATE),main2027Sections(),0);}
    private static List<Section> advanced() {
        List<Section> s=new ArrayList<>();
        for(Subject subject:Subject.values()){
            s.add(new Section(subject,Kind.SINGLE_CHOICE,1,3,1,false));
            s.add(new Section(subject,Kind.MULTIPLE_CHOICE,1,4,1,true));
            s.add(new Section(subject,Kind.DECIMAL_RANGE,1,4,0,false));
        }return s;
    }
    private static Fixture adv(int paper,int offset){return new Fixture("synthetic_adv"+paper,advancedSlots(DATE,Duration.ofMinutes(270)).get(paper-1),advanced(),offset);}
    private static Selection changedPrompt(Selection old,String prompt) {
        Content c=old.content;return new Selection(old.item,new Content(c.id,c.conceptId,c.subject,c.kind,prompt,"Synthetic replacement explanation",c.options,2,null,null));
    }
    public static void mainRoundTrip() {
        Fixture f=mainFixture();JeeFrozenPaperV2 p=f.seal(),restored=restore(p.canonicalBytes(),p.sha256,f.id,f.slot);
        check(p.questionCount==75&&p.maximumMarks==300&&Arrays.equals(p.canonicalBytes(),restored.canonicalBytes())&&p.sha256.equals(restored.sha256));
        check(restored.questions().get(0).prompt.contains("Ω"));
    }
    public static void advancedRoundTrip() {
        Fixture f=adv(1,100);JeeFrozenPaperV2 p=f.seal(),r=restore(p.canonicalBytes(),p.sha256,f.id,f.slot);
        check(r.maximumMarks==33&&r.questionCount==9&&r.sha256.equals(p.sha256));
        check(r.scoreChoiceIds("synthetic_102",Arrays.asList("synthetic_102_opt0","synthetic_102_opt1"))==2);
        check(r.scoreNumericValue("synthetic_103","1.75")==4);
        check(r.scoreNumericValue("synthetic_103","1.76")==0);
    }
    public static void deterministicBindingOrder() {
        Fixture f=mainFixture();JeeFrozenPaperV2 p=f.seal();
        List<Option> reversed=new ArrayList<>(f.rows.get(0).content.options);Collections.reverse(reversed);
        Selection old=f.rows.get(0);Content c=old.content;
        f.rows.set(0,new Selection(old.item,new Content(c.id,c.conceptId,c.subject,c.kind,c.prompt,"Synthetic explanation 1",reversed,2,null,null)));
        check(p.sha256.equals(f.seal().sha256));
    }
    public static void mutationIsolation() {
        Fixture f=mainFixture();JeeFrozenPaperV2 p=f.seal();String h=p.sha256;byte[] b=p.canonicalBytes();b[0]^=1;
        f.rows.clear();f.sections.clear();f.bindings.clear();
        check(p.questions().size()==75 && p.sha256.equals(h) && digest(p.canonicalBytes()).equals(h));
        try{p.questions().clear();throw new AssertionError();}catch(UnsupportedOperationException expected){}
        try{p.questions().get(0).options.clear();throw new AssertionError();}catch(UnsupportedOperationException expected){}
    }
    public static void tamperedBytesRejected() {
        Fixture f=mainFixture();JeeFrozenPaperV2 p=f.seal();byte[] b=p.canonicalBytes();b[b.length-1]^=1;
        reject(()->restore(b,p.sha256,f.id,f.slot));
    }
    public static void trailingBytesRejectedEvenWithRehash() {
        Fixture f=mainFixture();JeeFrozenPaperV2 p=f.seal();byte[] b=Arrays.copyOf(p.canonicalBytes(),p.canonicalBytes().length+1);
        reject(()->restore(b,digest(b),f.id,f.slot));
    }
    public static void truncatedBytesRejected() {
        Fixture f=mainFixture();JeeFrozenPaperV2 p=f.seal();byte[] b=Arrays.copyOf(p.canonicalBytes(),p.canonicalBytes().length-1);
        reject(()->restore(b,digest(b),f.id,f.slot));
    }
    public static void unknownVersionRejected() {
        Fixture f=mainFixture();JeeFrozenPaperV2 p=f.seal();byte[] b=p.canonicalBytes();
        int header=4+"PREPVIA-JEE-FROZEN-PAPER-V2".length(); b[header+3]=3;
        reject(()->restore(b,digest(b),f.id,f.slot));
    }
    public static void invalidFieldLengthRejected() {
        Fixture f=mainFixture();byte[] b=f.seal().canonicalBytes();b[0]=127;
        reject(()->restore(b,digest(b),f.id,f.slot));
    }
    public static void wrongIdentityRejected() {
        Fixture f=mainFixture();JeeFrozenPaperV2 p=f.seal();
        reject(()->restore(p.canonicalBytes(),p.sha256,"other",f.slot));
        reject(()->restore(p.canonicalBytes(),p.sha256,f.id,mainSlot(DATE.plusDays(7))));
        reject(()->restore(p.canonicalBytes(),p.sha256,f.id,adv(1,100).slot));
    }
    public static void missingEvidenceRejected() {
        Fixture f=mainFixture();f.bindings.remove(f.rows.get(0).item.id);reject(f::seal);
    }
    public static void revisionMismatchRejected(){
        Fixture f=mainFixture();Selection s=f.rows.get(0);
        Item i=new Item(s.item.id,String.format("%064x",999),s.item.scope,s.item.subject,s.item.kind,s.item.sectionIndex);
        f.rows.set(0,new Selection(i,s.content));reject(f::seal);
    }
    public static void payloadMutationRejected(){
        Fixture f=mainFixture();f.rows.set(0,changedPrompt(f.rows.get(0),"Altered question"));
        reject(f::seal);
    }
    public static void keyMutationRejected(){
        Fixture f=mainFixture();Selection old=f.rows.get(0);Content c=old.content;
        f.rows.set(0,new Selection(old.item,new Content(c.id,c.conceptId,c.subject,c.kind,c.prompt,"Synthetic explanation 1",c.options,4,null,null)));
        reject(f::seal);
    }
    public static void scopeBindingMismatchRejected(){
        Fixture f=mainFixture();Binding b=f.bindings.get(f.rows.get(0).item.id);
        f.bindings.put(b.questionId,new Binding(b.questionId,b.sourceRevisionSha256,b.payloadSha256,b.evidenceRef,Exam.JEE_ADVANCED,2027,1,SYL));reject(f::seal);
    }
    public static void syllabusMismatchRejected(){
        Fixture f=mainFixture();Binding b=f.bindings.get(f.rows.get(0).item.id);
        f.bindings.put(b.questionId,new Binding(b.questionId,b.sourceRevisionSha256,b.payloadSha256,b.evidenceRef,b.exam,2027,2,SYL));reject(f::seal);
    }
    public static void lateCaptureRejected(){
        Fixture f=mainFixture();
        reject(()->capture(f.id,f.slot,2027,1,SYL,"candidate-policy",f.slot.opens,f.sections,f.rows,f.bindings));
    }
    public static void shortageRejected(){
        Fixture f=mainFixture();f.bindings.remove(f.rows.remove(74).item.id);reject(f::seal);
    }
    public static void invalidSectionOrderRejected(){
        Fixture f=mainFixture();Collections.swap(f.rows,0,25);reject(f::seal);
    }
    public static void numericRangeValidation(){
        reject(()->new Content("q","c",Subject.PHYSICS,Kind.INTEGER,"p","x",Collections.emptyList(),0,new BigDecimal("1.5"),new BigDecimal("1.5")));
        reject(()->new Content("q","c",Subject.PHYSICS,Kind.DECIMAL_RANGE,"p","x",Collections.emptyList(),0,new BigDecimal("2"),new BigDecimal("1")));
        reject(()->new Content("q","c",Subject.PHYSICS,Kind.DECIMAL_RANGE,"p","x",Collections.emptyList(),0,new BigDecimal("1E+100000"),new BigDecimal("1E+100000")));
    }
    public static void invalidChoiceKeysRejected(){
        List<Option> opts=mainFixture().rows.get(0).content.options;
        reject(()->new Content("q","c",Subject.PHYSICS,Kind.SINGLE_CHOICE,"p","x",opts,3,null,null));
        List<Option> duplicate=new ArrayList<>(opts);duplicate.set(3,new Option(opts.get(0).id,"D","Different"));
        reject(()->new Content("q","c",Subject.PHYSICS,Kind.SINGLE_CHOICE,"p","x",duplicate,2,null,null));
    }
    public static void scoringFrozenIds(){
        Fixture f=mainFixture();JeeFrozenPaperV2 p=f.seal();f.rows.clear();f.bindings.clear();
        check(p.scoreChoiceIds("synthetic_1",Collections.singletonList("synthetic_1_opt1"))==4);
        check(p.scoreChoiceIds("synthetic_1",Collections.singletonList("synthetic_1_opt0"))==-1);
        check(p.scoreChoiceIds("synthetic_1",Collections.emptyList())==0);
        check(p.scoreNumericValue("synthetic_21","12")==4&&p.scoreNumericValue("synthetic_21","11")==-1);
        reject(()->p.scoreChoiceIds("synthetic_1",Collections.singletonList("synthetic_2_opt1")));
        reject(()->p.scoreChoiceIds("synthetic_1",Arrays.asList("synthetic_1_opt1","synthetic_1_opt1")));
        reject(()->p.scoreNumericValue("synthetic_1","12"));
        reject(()->p.scoreChoiceIds("synthetic_21",Collections.emptyList()));
    }
    public static void learnerViewContainsNoKeys(){
        Set<String> actual=new HashSet<>();for(java.lang.reflect.Field f:QuestionView.class.getFields())actual.add(f.getName());
        check(actual.equals(new HashSet<>(Arrays.asList("id","conceptId","prompt","subject","kind","options","sectionIndex","fullMarks","penalty","subsetPartialCredit"))));
        Set<String> optionFields=new HashSet<>();for(java.lang.reflect.Field f:Option.class.getFields())optionFields.add(f.getName());
        check(optionFields.equals(new HashSet<>(Arrays.asList("id","label","text"))));
    }
    public static void advancedPairIsolation(){
        JeeFrozenPaperV2 a=adv(1,100).seal(),b=adv(2,200).seal();requireAdvancedPair(a,b);
        reject(()->requireAdvancedPair(a,adv(2,100).seal()));
        reject(()->requireAdvancedPair(b,a));
        reject(()->requireAdvancedPair(a,mainFixture().seal()));
    }
    public static void changedQuestionOrderChangesDigest(){
        Fixture f=mainFixture();String old=f.seal().sha256;Collections.swap(f.rows,0,1);
        check(!old.equals(f.seal().sha256));
    }
    public static void changedPolicyChangesDigest(){
        Fixture f=mainFixture();String old=f.seal().sha256;
        JeeFrozenPaperV2 p=capture(f.id,f.slot,2027,1,SYL,"different-policy",f.slot.opens.minusSeconds(3600),f.sections,f.rows,f.bindings);
        check(!old.equals(p.sha256));
    }
    public static void wrongMainYearRejected(){
        Fixture f=mainFixture();
        for(Binding b:new ArrayList<>(f.bindings.values()))
            f.bindings.put(b.questionId,new Binding(b.questionId,b.sourceRevisionSha256,b.payloadSha256,b.evidenceRef,b.exam,2026,1,SYL));
        reject(()->capture(f.id,f.slot,2026,1,SYL,"candidate-policy",f.slot.opens.minusSeconds(3600),f.sections,f.rows,f.bindings));
    }
    public static void numericKeyMutationRejected(){
        Fixture f=mainFixture();Selection old=f.rows.get(20);Content c=old.content;
        f.rows.set(20,new Selection(old.item,new Content(c.id,c.conceptId,c.subject,c.kind,c.prompt,"Synthetic explanation 21",Collections.emptyList(),0,new BigDecimal("13"),new BigDecimal("13"))));
        reject(f::seal);
    }
    public static void optionMutationRejected(){
        Fixture f=mainFixture();Selection old=f.rows.get(0);Content c=old.content;
        List<Option> opts=new ArrayList<>(c.options);Option o=opts.get(0);opts.set(0,new Option(o.id,o.label,"Altered option"));
        f.rows.set(0,new Selection(old.item,new Content(c.id,c.conceptId,c.subject,c.kind,c.prompt,"Synthetic explanation 1",opts,2,null,null)));
        reject(f::seal);
    }
    public static void invalidUnicodeRejected(){
        reject(()->new Option("id","A","bad"+'\uD800'));
    }
    public static void main(String[] args)throws Exception{
        java.lang.reflect.Method[] ms=JeeFrozenPaperV2Checks.class.getDeclaredMethods();Arrays.sort(ms,Comparator.comparing(java.lang.reflect.Method::getName));
        int n=0;
        for(java.lang.reflect.Method m:ms)if(java.lang.reflect.Modifier.isPublic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class){
            m.invoke(null);System.out.println("PASS "+m.getName());n++;}
        if(n!=30)throw new AssertionError("Unexpected check count "+n);
        System.out.println("TOTAL "+n+"/"+n+" PASS");
        if(args.length==1) {
            JeeFrozenPaperV2 p=mainFixture().seal();
            java.nio.file.Files.write(java.nio.file.Paths.get(args[0]),p.canonicalBytes());
            System.out.println("SYNTHETIC_FIXTURE_SHA256 "+p.sha256);
        } else if(args.length!=0) throw new IllegalArgumentException("Expected one optional fixture path");
    }
}
