package com.example.data.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import static com.example.data.repository.JeeSundayPaperContract.*;
import static com.example.data.repository.JeeFrozenPaperV2.*;
import static com.example.data.repository.JeeSundayScoring.*;

public final class JeeSundayScoringChecks {
    private static final LocalDate DATE=LocalDate.of(2026,12,27);
    private static final String SYL=String.format(Locale.ROOT,"%064x",2027);
    private static void check(boolean pass){if(!pass)throw new AssertionError("Check failed");}
    private static void reject(Runnable r){try{r.run();}catch(IllegalArgumentException expected){return;}throw new AssertionError("Expected rejection");}
    private static List<Section> advSections(){
        List<Section> s=new ArrayList<>();
        for(Subject subject:Subject.values()){
            s.add(new Section(subject,Kind.SINGLE_CHOICE,1,3,1,false));
            s.add(new Section(subject,Kind.MULTIPLE_CHOICE,1,4,2,true));
            s.add(new Section(subject,Kind.DECIMAL_RANGE,1,4,0,false));
        }return s;
    }
    private static JeeFrozenPaperV2 fixture(Slot slot,int offset,List<Section> sections){
        List<Selection> rows=new ArrayList<>();Map<String,Binding> bindings=new HashMap<>();int ix=offset;
        for(int n=0;n<sections.size();n++){
            Section s=sections.get(n);
            for(int j=0;j<s.count;j++){
                String id="synthetic_score_"+(++ix);List<Option> opts=new ArrayList<>();int mask=0;
                BigDecimal lo=null,hi=null;
                if(s.kind==Kind.SINGLE_CHOICE||s.kind==Kind.MULTIPLE_CHOICE){
                    for(int k=0;k<4;k++)opts.add(new Option(id+"_o"+k,String.valueOf((char)('A'+k)),"Synthetic option "+k));
                    mask=s.kind==Kind.SINGLE_CHOICE?2:7;
                }else{
                    lo=new BigDecimal(s.kind==Kind.INTEGER?(j%2==0?"0":"-12"):"1.70");
                    hi=s.kind==Kind.INTEGER?lo:new BigDecimal("1.75");
                }
                Content c=new Content(id,"synthetic_concept_"+ix,s.subject,s.kind,"Synthetic prompt","Synthetic explanation",opts,mask,lo,hi);
                String rev=String.format(Locale.ROOT,"%064x",ix);
                rows.add(new Selection(new Item(id,rev,slot.exam,s.subject,s.kind,n),c));
                bindings.put(id,new Binding(id,rev,c.payloadSha256(),"synthetic_"+ix,slot.exam,2027,1,SYL));
            }
        }
        return capture("synthetic_scoring_"+offset,slot,2027,1,SYL,"synthetic_scoring_policy",
            slot.opens.minusSeconds(3600),sections,rows,bindings);
    }
    private static JeeFrozenPaperV2 main(){return fixture(mainSlot(DATE),0,main2027Sections());}
    private static JeeFrozenPaperV2 adv(int n,int offset){return fixture(advancedSlots(DATE,Duration.ofMinutes(270)).get(n-1),offset,advSections());}
    private static Submission submitted(JeeFrozenPaperV2 p){
        long t=p.opens.toEpochMilli();
        return new Submission("session_"+p.assessmentId,"synthetic_student",p.assessmentId,p.sha256,"SUBMITTED",t,p.closes.toEpochMilli(),t+5000,t+5000);
    }
    private static Result score(JeeFrozenPaperV2 p,Response... rows){Submission s=submitted(p);return score(p,s,Arrays.asList(rows));}
    private static Result score(JeeFrozenPaperV2 p,Submission s,List<Response> rows){
        return JeeSundayScoring.score(p,p.sha256,"synthetic_student",s,rows,s.lastActionAt);
    }
    private static Response response(JeeFrozenPaperV2 p,int index,JeeTypedResponse t){
        return new Response(submitted(p).sessionId,p.questions().get(index).id,t.type.name(),t.value,p.opens.toEpochMilli()+1000);
    }
    private static Response choice(JeeFrozenPaperV2 p,int index,int... options){
        QuestionView q=p.questions().get(index);List<String> ids=new ArrayList<>();
        for(int i:options)ids.add(q.options.get(i).id);
        return response(p,index,JeeTypedResponse.choices(q,ids));
    }
    private static Response num(JeeFrozenPaperV2 p,int index,String value){return response(p,index,JeeTypedResponse.number(p.questions().get(index),value));}
    public static void mainAllBlank(){JeeFrozenPaperV2 p=main();Result r=score(p);check(r.total.maximum==300&&r.total.marks==0&&r.total.unanswered==75&&r.total.questions==75);}
    public static void mainAllCorrect(){
        JeeFrozenPaperV2 p=main();List<Response> rows=new ArrayList<>();
        for(int i=0;i<75;i++)rows.add(i%25<20?choice(p,i,1):num(p,i,(i%25-20)%2==0?"0":"-12"));
        Result r=score(p,submitted(p),rows);check(r.total.marks==300&&r.total.full==75&&r.total.incorrect==0);
        for(Totals s:r.bySubject.values())check(s.marks==100&&s.maximum==100&&s.questions==25);
    }
    public static void mainWrongNegative(){
        JeeFrozenPaperV2 p=main();Result r=score(p,choice(p,0,0),num(p,20,"10"));check(r.total.marks==-2&&r.total.incorrect==2&&r.total.unanswered==73);
    }
    public static void numericZeroAndNegative(){
        JeeFrozenPaperV2 p=main();Result r=score(p,num(p,20,"+0.00"),num(p,21,"-12.0"));check(r.total.marks==8&&r.total.full==2);
    }
    public static void blankEvidenceDistinguished(){
        JeeFrozenPaperV2 p=main();Result a=score(p),b=score(p,response(p,0,JeeTypedResponse.blank()));
        check(a.total.unanswered==b.total.unanswered&&a.total.marks==b.total.marks&&!a.submissionSha256.equals(b.submissionSha256));
    }
    public static void advancedPartialAndPenalty(){
        JeeFrozenPaperV2 p=adv(1,100);Result r=score(p,choice(p,1,0,1),choice(p,4,0,3),choice(p,7,0,1,2));
        check(r.total.marks==4&&r.total.full==1&&r.total.partial==1&&r.total.incorrect==1&&r.total.maximum==33);
    }
    public static void advancedNumericInclusiveAndNoPenalty(){
        JeeFrozenPaperV2 p=adv(1,100);Result r=score(p,num(p,2,"1.70"),num(p,5,"1.75"),num(p,8,"1.76"));
        check(r.total.marks==8&&r.total.full==2&&r.total.incorrect==1&&r.items.get(8).outcome==Outcome.INCORRECT);
    }
    public static void deterministicResponseOrder(){
        JeeFrozenPaperV2 p=main();Response a=choice(p,0,1),b=num(p,20,"0");
        Result x=score(p,a,b), y=score(p,b,a);
        check(x.sha256.equals(y.sha256)&&x.submissionSha256.equals(y.submissionSha256)&&x.sha256.matches("[0-9a-f]{64}"));
    }
    public static void digestChangesWithAnswerAndTime(){
        JeeFrozenPaperV2 p=main();Response a=choice(p,0,0),b=choice(p,0,2);
        check(!score(p,a).sha256.equals(score(p,b).sha256));
        Response later=new Response(a.sessionId,a.questionId,a.type,a.value,a.updatedAt+1);
        check(!score(p,a).sha256.equals(score(p,later).sha256));
    }
    public static void immutableResults(){
        JeeFrozenPaperV2 p=main();Result r=score(p,choice(p,0,1));
        try{r.items.clear();throw new AssertionError();}catch(UnsupportedOperationException expected){}
        try{r.bySubject.clear();throw new AssertionError();}catch(UnsupportedOperationException expected){}
        check(r.total.marks==4);
    }
    public static void duplicateRejected(){JeeFrozenPaperV2 p=main();Response a=choice(p,0,1);reject(()->score(p,a,a));}
    public static void unknownQuestionRejected(){JeeFrozenPaperV2 p=main();Response a=choice(p,0,1);reject(()->score(p,new Response(a.sessionId,"unknown",a.type,a.value,a.updatedAt)));}
    public static void foreignResponseRejected(){JeeFrozenPaperV2 p=main();Response a=choice(p,0,1);reject(()->score(p,new Response("other",a.questionId,a.type,a.value,a.updatedAt)));}
    public static void wrongLearnerOrHashRejected(){
        JeeFrozenPaperV2 p=main();Submission s=submitted(p);
        reject(()->JeeSundayScoring.score(p,p.sha256,"other",s,Collections.emptyList(),s.lastActionAt));
        reject(()->JeeSundayScoring.score(p,SYL,s.studentId,s,Collections.emptyList(),s.lastActionAt));
        reject(()->score(p,new Submission(s.sessionId,s.studentId,"other",s.paperSha256,s.status,s.startedAt,s.expiresAt,s.lastActionAt,s.submittedAt),Collections.emptyList()));
    }
    public static void openOrForgedStatusRejected(){
        JeeFrozenPaperV2 p=main();Submission s=submitted(p);
        for(String st:Arrays.asList("IN_PROGRESS","CANCELLED","AUTO_SUBMITTED")){
            Submission a=new Submission(s.sessionId,s.studentId,s.assessmentId,s.paperSha256,st,s.startedAt,s.expiresAt,s.lastActionAt,s.submittedAt);
            reject(()->score(p,a,Collections.emptyList()));
        }
    }
    public static void clockAndDeadlineRejected(){
        JeeFrozenPaperV2 p=main();Submission s=submitted(p);Response a=choice(p,0,1);
        reject(()->JeeSundayScoring.score(p,p.sha256,s.studentId,s,Collections.emptyList(),s.submittedAt-1));
        reject(()->score(p,new Response(a.sessionId,a.questionId,a.type,a.value,s.startedAt-1)));
        reject(()->score(p,new Response(a.sessionId,a.questionId,a.type,a.value,s.submittedAt+1)));
        reject(()->score(p,new Submission(s.sessionId,s.studentId,s.assessmentId,s.paperSha256,s.status,s.startedAt,s.expiresAt+1,s.lastActionAt,s.submittedAt),Collections.emptyList()));
    }
    public static void autoSubmitAndBoundary(){
        JeeFrozenPaperV2 p=main();Submission s=submitted(p);long t=s.expiresAt;
        Submission closed=new Submission(s.sessionId,s.studentId,s.assessmentId,s.paperSha256,"AUTO_SUBMITTED",s.startedAt,t,t,t);
        Response a=choice(p,0,1);check(score(p,closed,Collections.singletonList(a)).total.marks==4);
        reject(()->score(p,closed,Collections.singletonList(new Response(a.sessionId,a.questionId,a.type,a.value,t))));
        reject(()->score(p,new Submission(s.sessionId,s.studentId,s.assessmentId,s.paperSha256,"SUBMITTED",s.startedAt,t,t,t),Collections.emptyList()));
    }
    public static void malformedTypedRowsRejected(){
        JeeFrozenPaperV2 p=main();Response a=choice(p,0,1);
        reject(()->score(p,new Response(a.sessionId,a.questionId,"NUMBER","12",a.updatedAt)));
        reject(()->score(p,new Response(a.sessionId,a.questionId,"CHOICES","2:q",a.updatedAt)));
        reject(()->score(p,new Response(a.sessionId,a.questionId,"BLANK","x",a.updatedAt)));
        reject(()->score(p,new Response(a.sessionId,p.questions().get(20).id,"NUMBER","1.5",a.updatedAt)));
    }
    public static void advancedCombined(){
        JeeFrozenPaperV2 a=adv(1,100),b=adv(2,200);Result ar=score(a,choice(a,1,0,1)),br=score(b,num(b,2,"1.75"));
        Combined c=combine(a,ar,b,br);check(c.total.marks==6&&c.total.maximum==66&&c.total.questions==18&&c.total.partial==1&&c.total.full==1);
        check(c.sha256.equals(combine(a,ar,b,br).sha256));
    }
    public static void advancedPairRejectsWrongIdentity(){
        JeeFrozenPaperV2 a=adv(1,100),b=adv(2,200),other=adv(2,300);Result ar=score(a),br=score(b);
        reject(()->combine(b,br,a,ar));reject(()->combine(a,ar,other,br));
        Submission s=submitted(b);Submission stranger=new Submission(s.sessionId,"other",s.assessmentId,s.paperSha256,s.status,s.startedAt,s.expiresAt,s.lastActionAt,s.submittedAt);
        Result foreign=JeeSundayScoring.score(b,b.sha256,"other",stranger,Collections.emptyList(),s.submittedAt);
        reject(()->combine(a,ar,b,foreign));
        Submission same=new Submission(ar.submission.sessionId,s.studentId,s.assessmentId,s.paperSha256,s.status,s.startedAt,s.expiresAt,s.lastActionAt,s.submittedAt);
        reject(()->combine(a,ar,b,score(b,same,Collections.emptyList())));
    }
    public static void mainCannotCombine(){JeeFrozenPaperV2 p=main();Result r=score(p);reject(()->combine(p,r,p,r));}
    public static void main(String[] args)throws Exception{
        int n=0;
        for(java.lang.reflect.Method m:JeeSundayScoringChecks.class.getDeclaredMethods())
            if(java.lang.reflect.Modifier.isPublic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class){
                m.invoke(null);System.out.println("PASS "+m.getName());n++;
            }
        System.out.println("TOTAL "+n+"/"+n+" PASS");
    }
}
