package com.example.data.repository;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import java.lang.reflect.*;
import static com.example.data.repository.JeeSundayPaperContract.*;
import static com.example.data.repository.JeeFrozenPaperV2.*;
import static com.example.data.repository.JeeSundayAdvancedJourney.*;
import com.example.data.repository.JeeSundayStudentTimerRecovery.Sample;
public final class JeeSundayAdvancedJourneyChecks {
    public static final long OPEN=1000, D=JeeSundayStudentTimerRecovery.PAPER_DURATION_MS,
        END1=OPEN+D, OPEN2=OPEN+270*60*1000L, END2=OPEN2+D;
    private static final String SYL=String.format(Locale.ROOT,"%064x",2027);
    private static final LocalDate DATE=LocalDate.of(2026,12,27);
    public static Sample at(long millis){return new Sample("synthetic_pair_epoch",millis);}
    private static void check(boolean b){if(!b)throw new AssertionError("Check failed");}
    private static void reject(Runnable r){try{r.run();}catch(IllegalArgumentException e){return;}throw new AssertionError("Expected rejection");}
    private static JeeFrozenPaperV2 paper(int paper,int revisionOffset,LocalDate date,boolean synthetic){
        Slot slot=advancedSlots(date,Duration.ofMinutes(270)).get(paper-1);
        List<Section> sections=new ArrayList<>();
        for(Subject s:Subject.values()){
            if(paper==1){
                sections.add(new Section(s,Kind.SINGLE_CHOICE,1,3,1,false));
                sections.add(new Section(s,Kind.MULTIPLE_CHOICE,1,4,2,true));
                sections.add(new Section(s,Kind.DECIMAL_RANGE,1,4,0,false));
            }else{
                sections.add(new Section(s,Kind.MULTIPLE_CHOICE,2,4,1,true));
                sections.add(new Section(s,Kind.INTEGER,1,3,1,false));
                sections.add(new Section(s,Kind.DECIMAL_RANGE,1,4,0,false));
            }
        }
        List<Selection> rows=new ArrayList<>();Map<String,Binding> bindings=new HashMap<>();int count=0;
        for(int i=0;i<sections.size();i++){
            Section s=sections.get(i);
            for(int n=0;n<s.count;n++){
                int num=++count;String id="synthetic_pair_"+paper+"_"+num;
                List<Option> options=new ArrayList<>();int mask=0;BigDecimal low=null,high=null;
                if(s.kind==Kind.SINGLE_CHOICE||s.kind==Kind.MULTIPLE_CHOICE){
                    for(int x=0;x<4;x++)options.add(new Option(id+"_opt"+x,String.valueOf((char)('A'+x)),"Choice "+x));
                    mask=s.kind==Kind.SINGLE_CHOICE?1:7;
                }else{low=BigDecimal.ONE;high=s.kind==Kind.INTEGER?low:new BigDecimal("1.5");}
                Content c=new Content(id,"concept_"+paper+"_"+num,(s.subject),s.kind,
                    (synthetic?"Synthetic ":"Actual ")+"pair "+paper+" question "+num,"Hidden explanation",options,mask,low,high);
                String rev=String.format(Locale.ROOT,"%064x",revisionOffset+num);
                rows.add(new Selection(new Item(id,rev,slot.exam,s.subject,s.kind,i),c));
                bindings.put(id,new Binding(id,rev,c.payloadSha256(),"synthetic_pair_evidence_"+paper+"_"+num,slot.exam,2027,1,SYL));
            }
        }
        return capture("synthetic_pair_assessment_"+paper,slot,2027,1,SYL,"synthetic-explicit-policy",slot.opens.minusSeconds(3600),sections,rows,bindings);
    }
    static JeeFrozenPaperV2 p1(){return paper(1,100,DATE,true);}
    static JeeFrozenPaperV2 p2(){return paper(2,200,DATE,true);}
    private static State create(String scope,JeeFrozenPaperV2 a,JeeFrozenPaperV2 b,long open,Sample sample){
        return previewSynthetic(scope,"synthetic_journey",a.assessmentId,a.sha256,b.assessmentId,b.sha256,a,b,open,sample);
    }
    public static State initial(long t){return create("JEE_ADVANCED",p1(),p2(),OPEN,at(t));}
    public static State first(){return start(initial(OPEN),1,at(OPEN));}
    private static State manual(State s,long time){
        int n=s.activePaper();State c=request(s,n,at(time));return confirm(c,n,c.active.confirmation,at(time));
    }
    public static State breakState(){return manual(first(),OPEN);}
    public static State second(){return start(observe(breakState(),at(OPEN2)),2,at(OPEN2));}
    private static State choose(State s,int option,long t){
        var i=s.active.timer.interaction;
        return edit(s,s.activePaper(),JeeSundayStudentInteraction.option(i,i.current().options.get(option).id),at(t));
    }
    private static State go(State s,int index,long t){return edit(s,s.activePaper(),JeeSundayStudentInteraction.navigate(s.active.timer.interaction,index),at(t));}
    private static State num(State s,String v,long t){return edit(s,s.activePaper(),JeeSundayStudentInteraction.number(s.active.timer.interaction,v),at(t));}
    public static void exactScopeOnly(){reject(()->create("JEE_MAIN",p1(),p2(),OPEN,at(OPEN)));reject(()->create("NEET",p1(),p2(),OPEN,at(OPEN)));reject(()->create("jee_advanced",p1(),p2(),OPEN,at(OPEN)));}
    public static void reverseOrSamePaperDenied(){reject(()->create("JEE_ADVANCED",p2(),p1(),OPEN,at(OPEN)));reject(()->create("JEE_ADVANCED",p1(),p1(),OPEN,at(OPEN)));}
    public static void duplicateRevisionPairDenied(){reject(()->create("JEE_ADVANCED",p1(),paper(2,100,DATE,true),OPEN,at(OPEN)));}
    public static void differentSundayDenied(){reject(()->create("JEE_ADVANCED",p1(),paper(2,200,DATE.plusWeeks(1),true),OPEN,at(OPEN)));}
    public static void wrongExpectedDigestDenied(){var a=p1();var b=p2();reject(()->previewSynthetic("JEE_ADVANCED","synthetic_journey",a.assessmentId,b.sha256,b.assessmentId,b.sha256,a,b,OPEN,at(OPEN)));}
    public static void nonSyntheticPromptDenied(){reject(()->create("JEE_ADVANCED",p1(),paper(2,200,DATE,false),OPEN,at(OPEN)));}
    public static void invalidAnchorDenied(){reject(()->create("JEE_ADVANCED",p1(),p2(),Long.MAX_VALUE,at(OPEN)));}
    public static void preOpeningHidesQuestions(){State s=initial(OPEN-1);check(s.phase==Phase.PAPER1_UPCOMING&&s.active==null&&s.millisUntilNextOpening()==1&&start(s,1,at(OPEN-1))==s);}
    public static void paper1ReadyOnlyAtOpen(){State s=observe(initial(OPEN-1),at(OPEN));check(s.phase==Phase.PAPER1_READY&&s.active==null&&start(s,2,at(OPEN))==s);}
    public static void paper1LateStartKeepsDeadline(){State s=start(initial(OPEN+500),1,at(OPEN+500));check(s.active.timer.deadlineMillis==END1&&s.active.timer.remainingMillis()==D-500);}
    public static void missedPaper1CannotFabricateOrSkip(){State s=initial(END1);check(s.phase==Phase.PAPER1_MISSED&&s.active==null&&s.proof(1)==null&&start(s,2,at(OPEN2))==s);}
    public static void paper1OwnPolicyAndOrder(){State s=first();var q=s.active.timer.interaction.paper.questions;check(q.size()==9&&q.get(0).kind==Kind.SINGLE_CHOICE&&q.get(1).kind==Kind.MULTIPLE_CHOICE&&q.get(1).penalty==2&&q.get(1).subsetPartialCredit&&q.get(2).kind==Kind.DECIMAL_RANGE);}
    public static void paper2OwnPolicyAndOrder(){State s=second();var q=s.active.timer.interaction.paper.questions;check(q.size()==12&&q.get(0).kind==Kind.MULTIPLE_CHOICE&&q.get(1).sectionIndex==q.get(0).sectionIndex&&q.get(2).kind==Kind.INTEGER&&q.get(0).penalty==1);}
    public static void paper1ConfirmCancelStaysInPaper(){State s=choose(first(),0,OPEN);State c=request(s,1,at(OPEN));State t=cancel(c,1,c.active.confirmation,at(OPEN));check(t.phase==Phase.PAPER1_ACTIVE&&t.active.timer.interaction.summary().answered==1&&!t.firstFinalized);}
    public static void invalidPaper1EditBlocksConfirmation(){State s=num(go(first(),2,OPEN),"-",OPEN);State c=request(s,1,at(OPEN));check(c.active.notice==JeeSundayStudentSubmission.Notice.INVALID_DRAFTS&&!c.firstFinalized);}
    public static void earlyFinalizeWaitsForActualOpening(){State s=breakState();check(s.phase==Phase.BETWEEN_PAPERS&&s.firstFinalized&&s.active==null&&s.millisUntilNextOpening()==OPEN2-OPEN);check(start(s,2,at(OPEN2-1)).phase==Phase.BETWEEN_PAPERS);}
    public static void deadlineAutoThenBreak(){State s=observe(first(),at(END1));check(s.phase==Phase.BETWEEN_PAPERS&&s.firstFinalized&&s.proof(1).origin==JeeSundayStudentSubmission.Origin.DEADLINE_AUTO&&s.proof(1).effectiveCloseMillis==END1);}
    public static void delayedObservationFinalizesFirstWithoutOpeningSecond(){State s=observe(first(),at(OPEN2+8));check(s.phase==Phase.PAPER2_READY&&s.active==null&&s.proof(1).effectiveCloseMillis==END1);}
    public static void separateSessionAndBlankState(){State s=choose(first(),0,OPEN);String id=s.active.timer.sessionId;State b=manual(s,OPEN);State t=start(b,2,at(OPEN2));check(t.active.timer.interaction.drafts.isEmpty()&&t.active.timer.interaction.currentIndex==0&&!id.equals(t.active.timer.sessionId)&&t.active.timer.deadlineMillis==END2&&t.proof(1).answered==1);}
    public static void stalePaper1EditIgnoredInPaper2(){State s=first();var e=JeeSundayStudentInteraction.option(s.active.timer.interaction,s.active.timer.interaction.current().options.get(0).id);State t=start(manual(s,OPEN),2,at(OPEN2));check(edit(t,1,e,at(OPEN2))==t&&edit(t,2,e,at(OPEN2))==t);}
    public static void stalePaper1ConfirmationIgnoredInPaper2(){State s=request(first(),1,at(OPEN));var ticket=s.active.confirmation;State t=start(confirm(s,1,ticket,at(OPEN)),2,at(OPEN2));t=request(t,2,at(OPEN2));check(confirm(t,1,ticket,at(OPEN2))==t&&confirm(t,2,ticket,at(OPEN2))==t);}
    public static void paper2NoRestartOrBack(){State s=second();check(start(s,1,at(OPEN2))==s&&start(s,2,at(OPEN2))==s);}
    public static void bothFinalizedOnlyAfterSecond(){State a=breakState();check(a.firstFinalized&&!a.secondFinalized&&a.proof(2)==null);State s=manual(choose(second(),1,OPEN2),OPEN2);check(s.phase==Phase.BOTH_FINALIZED&&s.firstFinalized&&s.secondFinalized&&s.active==null&&s.proof(1).paperNumber==1&&s.proof(2).paperNumber==2&&s.proof(2).answered==1&&!s.proof(1).evidenceSha256.equals(s.proof(2).evidenceSha256));}
    public static void paper2DeadlineAutoFinalizes(){State s=observe(second(),at(END2));check(s.phase==Phase.BOTH_FINALIZED&&s.proof(2).origin==JeeSundayStudentSubmission.Origin.DEADLINE_AUTO&&s.proof(2).effectiveCloseMillis==END2);}
    public static void paper2MissedDoesNotClaimComplete(){State s=observe(breakState(),at(END2));check(s.phase==Phase.PAPER2_MISSED&&s.firstFinalized&&!s.secondFinalized&&s.proof(2)==null);}
    public static void clockRollbackBetweenLocks(){State s=observe(breakState(),at(END1));State t=observe(s,at(END1-1));check(t.phase==Phase.CLOCK_LOCKED&&t.firstFinalized&&start(t,2,at(OPEN2))==t);}
    public static void epochChangePaper2RetainsFirstOnly(){State s=observe(second(),new Sample("synthetic_other_epoch",OPEN2));check(s.phase==Phase.CLOCK_LOCKED&&s.firstFinalized&&!s.secondFinalized&&s.active==null);}
    public static void clockRollbackBeforeOpenLocks(){State s=initial(OPEN-1);check(observe(s,at(OPEN-2)).phase==Phase.CLOCK_LOCKED);}
    public static void finalizedPairCannotReopen(){State s=manual(second(),OPEN2);check(observe(s,at(0))==s&&start(s,1,at(OPEN))==s&&request(s,2,at(OPEN2))==s);}
    public static void paper2DeadlineWinsOverConfirmation(){State s=request(second(),2,at(OPEN2));State t=confirm(s,2,s.active.confirmation,at(END2));check(t.phase==Phase.BOTH_FINALIZED&&t.proof(2).origin==JeeSundayStudentSubmission.Origin.DEADLINE_AUTO);}
    public static void paper2InvalidAtDeadlineExcluded(){State s=num(go(second(),2,OPEN2),"-",OPEN2);s=observe(s,at(END2));check(s.proof(2).invalidExcluded==1&&s.proof(1).invalidExcluded==0);}
    public static void advancedTypedMultipleAndInteger(){State s=choose(choose(second(),3,OPEN2),0,OPEN2);s=num(go(s,2,OPEN2),"17",OPEN2);State t=manual(s,OPEN2);check(t.proof(2).answered==2&&t.proof(2).responses.get(0).type==JeeTypedResponse.Type.CHOICES&&t.proof(2).responses.get(2).type==JeeTypedResponse.Type.NUMBER);}
    public static void main(String[] args)throws Exception{List<Method> tests=new ArrayList<>();for(Method m:JeeSundayAdvancedJourneyChecks.class.getDeclaredMethods())if(Modifier.isPublic(m.getModifiers())&&Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class)tests.add(m);tests.sort(Comparator.comparing(Method::getName));for(Method m:tests){m.invoke(null);System.out.println("PASS "+m.getName());}System.out.println("TOTAL "+tests.size()+"/"+tests.size()+" PASS");}
}
