package com.example.data.repository;

import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import static com.example.data.repository.JeeSundayPaperContract.*;

/** Independent host-JVM checks, also callable from Gradle JUnit. Synthetic data only. */
public final class JeeSundayPaperContractChecks {
    private static final LocalDate DATE = LocalDate.of(2026,12,21);
    private static void check(boolean condition) { if (!condition) throw new AssertionError("Check failed"); }
    private static void reject(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Expected rejection");
    }
    private static List<Item> items(Exam exam, List<Section> sections, int offset) {
        List<Item> out = new ArrayList<>();
        int id = offset;
        for (int i = 0; i < sections.size(); i++) {
            Section s = sections.get(i);
            for (int j = 0; j < s.count; j++) {
                id++;
                out.add(new Item("synthetic_" + id, String.format(Locale.ROOT,"%064x", id), exam, s.subject, s.kind, i));
            }
        }
        return out;
    }
    private static List<Section> advancedExample() {
        List<Section> out = new ArrayList<>();
        for (Subject s : Subject.values()) {
            out.add(new Section(s, Kind.SINGLE_CHOICE, 4, 3, 1, false));
            out.add(new Section(s, Kind.MULTIPLE_CHOICE, 4, 4, 1, true));
            out.add(new Section(s, Kind.DECIMAL_RANGE, 4, 4, 0, false));
        }
        return out;
    }
    public static void mainCalendar() {
        Slot s = mainSlot(DATE);
        check(s.opens.equals(Instant.parse("2026-12-27T05:30:00Z")));
        check(s.closes.equals(Instant.parse("2026-12-27T08:30:00Z")));
        check(s.results.equals(Instant.parse("2026-12-27T09:00:00Z")));
    }
    public static void mainWindow() {
        Slot s = mainSlot(DATE);
        check(!s.canEnter(s.opens.minusMillis(1))); check(s.canEnter(s.opens));
        check(s.canEnter(s.closes.minusMillis(1))); check(!s.canEnter(s.closes));
        check(!s.canReveal(s.results.minusMillis(1))); check(s.canReveal(s.results));
        check(s.remaining(s.opens.plusSeconds(3600)).equals(Duration.ofHours(2)));
        check(s.remaining(s.closes).isZero()); reject(() -> s.remaining(s.opens.minusSeconds(1)));
    }
    public static void examProfileAndIds() {
        Slot m = mainSlot(DATE), a = advancedSlots(DATE,Duration.ofMinutes(270)).get(0);
        check(m.acceptsProfile("JEE_MAIN") && !m.acceptsProfile("NEET") && !m.acceptsProfile("JEE_ADVANCED") && !m.acceptsProfile("JEE"));
        check(a.acceptsProfile("JEE_ADVANCED") && !a.acceptsProfile("JEE_MAIN"));
        check(!m.id().equals(a.id()) && m.id().equals(mainSlot(DATE.plusDays(1)).id()));
    }
    public static void advancedWindows() {
        List<Slot> a = advancedSlots(DATE,Duration.ofMinutes(270));
        check(a.size()==2 && a.get(0).paperNumber==1 && a.get(1).paperNumber==2);
        check(a.get(1).opens.equals(a.get(0).closes.plusSeconds(5400)));
        check(a.get(0).results.equals(a.get(1).closes.plusSeconds(1800)));
        check(!a.get(0).canReveal(a.get(0).closes.plusSeconds(1800)));
        check(a.get(1).canReveal(a.get(0).results));
        check(!a.get(0).id().equals(a.get(1).id()));
        reject(() -> advancedSlots(DATE,Duration.ofHours(3)));
        reject(() -> advancedSlots(DATE,Duration.ofHours(10)));
    }
    public static void mainExact75() {
        List<Section> s = main2027Sections();
        List<Item> i = items(Exam.JEE_MAIN,s,0);
        check(i.size()==75 && validateStructure(Exam.JEE_MAIN,s,i)==300);
    }
    public static void shortageRejected() {
        List<Section> s=main2027Sections(); List<Item> i=items(Exam.JEE_MAIN,s,0);
        i.remove(74); reject(() -> validateStructure(Exam.JEE_MAIN,s,i));
    }
    public static void excessRejected() {
        List<Section> s=main2027Sections(); List<Item> i=items(Exam.JEE_MAIN,s,0);
        i.add(new Item("other",String.format("%064x",99),Exam.JEE_MAIN,s.get(0).subject,s.get(0).kind,0));
        reject(() -> validateStructure(Exam.JEE_MAIN,s,i));
    }
    public static void duplicateIdRejected() {
        List<Section> s=main2027Sections(); List<Item> i=items(Exam.JEE_MAIN,s,0);
        Item q=i.get(0); i.set(1,new Item(q.id,i.get(1).revisionSha256,q.scope,q.subject,q.kind,q.sectionIndex));
        reject(() -> validateStructure(Exam.JEE_MAIN,s,i));
    }
    public static void duplicateRevisionRejected() {
        List<Section> s=main2027Sections(); List<Item> i=items(Exam.JEE_MAIN,s,0);
        Item q=i.get(1); i.set(1,new Item(q.id,i.get(0).revisionSha256,q.scope,q.subject,q.kind,q.sectionIndex));
        reject(() -> validateStructure(Exam.JEE_MAIN,s,i));
    }
    public static void mismatchedScopeRejected() {
        List<Section> s=main2027Sections(); List<Item> i=items(Exam.JEE_MAIN,s,0);
        Item q=i.get(0); i.set(0,new Item(q.id,q.revisionSha256,Exam.JEE_ADVANCED,q.subject,q.kind,q.sectionIndex));
        reject(() -> validateStructure(Exam.JEE_MAIN,s,i));
    }
    public static void mismatchedSectionRejected() {
        List<Section> s=main2027Sections(); List<Item> i=items(Exam.JEE_MAIN,s,0);
        Item q=i.get(0); i.set(0,new Item(q.id,q.revisionSha256,q.scope,Subject.CHEMISTRY,Kind.INTEGER,q.sectionIndex));
        reject(() -> validateStructure(Exam.JEE_MAIN,s,i));
    }
    public static void mainRuleTamperRejected() {
        List<Section> s=new ArrayList<>(main2027Sections()); Section q=s.get(0);
        s.set(0,new Section(q.subject,q.kind,q.count,3,1,false));
        reject(() -> validateStructure(Exam.JEE_MAIN,s,items(Exam.JEE_MAIN,s,0)));
    }
    public static void advancedVariableSections() {
        List<Section> s=advancedExample();
        check(validateStructure(Exam.JEE_ADVANCED,s,items(Exam.JEE_ADVANCED,s,0))==132);
        List<Section> one=Collections.singletonList(s.get(0));
        reject(() -> validateStructure(Exam.JEE_ADVANCED,one,items(Exam.JEE_ADVANCED,one,0)));
    }
    public static void advancedPaperIsolation() {
        List<Section> s=advancedExample(); List<Item> first=items(Exam.JEE_ADVANCED,s,0);
        requireDistinctAdvancedPapers(first,items(Exam.JEE_ADVANCED,s,100));
        reject(() -> requireDistinctAdvancedPapers(first,items(Exam.JEE_ADVANCED,s,0)));
        reject(() -> requireDistinctAdvancedPapers(first,Collections.emptyList()));
    }
    public static void mainChoiceScoring() {
        Section s=main2027Sections().get(0);
        check(scoreChoice(s,2,2)==4 && scoreChoice(s,2,1)==-1 && scoreChoice(s,2,0)==0);
        reject(() -> scoreChoice(s,2,3)); reject(() -> scoreChoice(s,0,0)); reject(() -> scoreChoice(s,2,16));
    }
    public static void mainNumericScoring() {
        Section s=main2027Sections().get(1); BigDecimal b=new BigDecimal("-12");
        check(scoreNumeric(s,b,b,"-12")==4 && scoreNumeric(s,b,b,"-11")==-1 && scoreNumeric(s,b,b,"")==0);
        reject(() -> scoreNumeric(s,b,b,"-12.4")); reject(() -> scoreNumeric(s,b,b,"NaN"));
        reject(() -> scoreNumeric(s,b,new BigDecimal("-11"),"-12"));
    }
    public static void advancedPartialScoring() {
        Section s=advancedExample().get(1);
        check(scoreChoice(s,15,15)==4 && scoreChoice(s,15,7)==3 && scoreChoice(s,7,3)==2);
        check(scoreChoice(s,7,1)==1 && scoreChoice(s,7,8)==-1 && scoreChoice(s,7,9)==-1 && scoreChoice(s,7,0)==0);
        check(scoreChoice(s,1,1)==4 && scoreChoice(s,1,2)==-1);
    }
    public static void advancedExhaustiveOptionMasks() {
        Section s=advancedExample().get(1);
        for(int key=1;key<=15;key++) for(int chosen=0;chosen<=15;chosen++) {
            int actual=scoreChoice(s,key,chosen);
            int expected;
            if(chosen==0) expected=0;
            else if(chosen==key) expected=4;
            else if((chosen & ~key)!=0) expected=-1;
            else expected=Integer.bitCount(chosen);
            check(actual==expected);
        }
    }
    public static void advancedNumericScoring() {
        Section s=advancedExample().get(2); BigDecimal low=new BigDecimal("1.70"), high=new BigDecimal("1.75");
        check(scoreNumeric(s,low,high,"1.70")==4 && scoreNumeric(s,low,high,"1.75")==4);
        check(scoreNumeric(s,low,high,"1.73")==4 && scoreNumeric(s,low,high,"1.76")==0);
        reject(() -> scoreNumeric(s,low,high,"1.701")); reject(() -> scoreNumeric(s,high,low,"1.73"));
    }
    public static void badMetadataRejected() {
        reject(() -> new Item("q","bad",Exam.JEE_MAIN,Subject.PHYSICS,Kind.INTEGER,0));
        reject(() -> new Section(Subject.PHYSICS,Kind.INTEGER,5,4,1,true));
        reject(() -> new Section(Subject.PHYSICS,Kind.SINGLE_CHOICE,0,4,1,false));
    }
    public static void main(String[] args) throws Exception {
        java.lang.reflect.Method[] methods=JeeSundayPaperContractChecks.class.getDeclaredMethods();
        Arrays.sort(methods,Comparator.comparing(java.lang.reflect.Method::getName));
        int count=0;
        for (java.lang.reflect.Method m:methods) {
            if (java.lang.reflect.Modifier.isPublic(m.getModifiers()) && m.getParameterCount()==0 && m.getReturnType()==void.class) {
                m.invoke(null); System.out.println("PASS "+m.getName()); count++;
            }
        }
        if (count!=20) throw new AssertionError("Unexpected test count "+count);
        System.out.println("TOTAL "+count+"/"+count+" PASS");
    }
}
