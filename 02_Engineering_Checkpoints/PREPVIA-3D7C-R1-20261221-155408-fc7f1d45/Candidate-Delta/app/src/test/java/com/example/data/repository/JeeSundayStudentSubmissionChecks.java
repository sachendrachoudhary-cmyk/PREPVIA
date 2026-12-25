package com.example.data.repository;
import java.util.*;
import java.lang.reflect.*;
import static com.example.data.repository.JeeSundayStudentSubmission.*;
import static com.example.data.repository.JeeSundayStudentInteraction.navigate;
import static com.example.data.repository.JeeSundayStudentInteraction.option;
import static com.example.data.repository.JeeSundayStudentInteraction.number;
import static com.example.data.repository.JeeSundayStudentInteraction.review;
import static com.example.data.repository.JeeSundayStudentInteraction.clear;
import com.example.data.repository.JeeSundayStudentTimerRecovery.Sample;
import com.example.data.repository.JeeTypedResponse.Type;
public final class JeeSundayStudentSubmissionChecks {
    private static final long START=1000, END=START+JeeSundayStudentTimerRecovery.PAPER_DURATION_MS;
    private static final String SESSION="synthetic_submission_1", EPOCH="synthetic_epoch_1";
    private static Sample at(long time){return new Sample(EPOCH,time);}
    private static void check(boolean x){if(!x)throw new AssertionError("Check failed");}
    private static void immutable(Runnable r){try{r.run();}catch(UnsupportedOperationException e){return;}throw new AssertionError("Expected immutable collection");}
    public static State mainState(){return begin(JeeSundayStudentTimerRecovery.begin(JeeSundayStudentPresentationChecks.mainPreview(),SESSION,START,at(START)));}
    public static State advancedState(int p){return begin(JeeSundayStudentTimerRecovery.begin(JeeSundayStudentPresentationChecks.advancedPreview(p),SESSION,START,at(START)));}
    private static State go(State s,int i){return edit(s,navigate(s.timer.interaction,i),at(s.timer.lastObservedMillis));}
    private static State choose(State s,int i){return edit(s,option(s.timer.interaction,s.timer.interaction.current().options.get(i).id),at(s.timer.lastObservedMillis));}
    private static State num(State s,String v){return edit(s,number(s.timer.interaction,v),at(s.timer.lastObservedMillis));}
    private static State mark(State s){return edit(s,review(s.timer.interaction),at(s.timer.lastObservedMillis));}
    private static State manual(State s){State c=request(s,at(s.timer.lastObservedMillis));return confirm(c,c.confirmation,at(c.timer.lastObservedMillis));}
    public static State expire(State s){return observe(s,at(END));}
    public static void initialEditingNoEvidence(){State s=mainState();check(s.phase==Phase.EDITING&&s.submission==null&&s.confirmation==null);}
    public static void requestRequiresConfirmation(){State s=request(mainState(),at(START));check(s.phase==Phase.CONFIRMING&&s.submission==null&&s.confirmation!=null);}
    public static void blankPaperExplicitlyConfirmed(){State s=manual(mainState());check(s.phase==Phase.FINALIZED&&s.submission.answered==0&&s.submission.unanswered==75&&s.submission.origin==Origin.MANUAL_CONFIRMED);}
    public static void summaryCountsReviewAndBlanks(){State s=request(mark(choose(mainState(),0)),at(START));check(s.confirmation.answered==1&&s.confirmation.unanswered==74&&s.confirmation.marked==1);}
    public static void cancelRetainsExactDraft(){State s=choose(mainState(),0);State c=request(s,at(START));State t=cancel(c,c.confirmation,at(START+10));check(t.phase==Phase.EDITING&&t.timer.interaction.drafts.equals(s.timer.interaction.drafts)&&t.submission==null);}
    public static void staleConfirmationCannotSubmit(){State s=request(mainState(),at(START));Confirmation first=s.confirmation;s=cancel(s,first,at(START));s=request(s,at(START));check(s.confirmation!=first&&confirm(s,first,at(START))==s);}
    public static void foreignConfirmationCannotSubmit(){State a=request(mainState(),at(START)),b=request(advancedState(1),at(START));check(confirm(b,a.confirmation,at(START))==b);}
    public static void invalidDraftBlocksManualRequest(){State s=num(go(mainState(),20),"12.5");State t=request(s,at(START));check(t.phase==Phase.EDITING&&t.notice==Notice.INVALID_DRAFTS&&t.confirmation==null&&t.submission==null);}
    public static void clearingInvalidAllowsManual(){State s=num(go(mainState(),20),"12.5");s=request(s,at(START));s=edit(s,clear(s.timer.interaction),at(START));check(s.notice==Notice.NONE&&manual(s).phase==Phase.FINALIZED);}
    public static void editsDoNotApplyDuringConfirmation(){State s=request(mainState(),at(START));State t=edit(s,option(s.timer.interaction,s.timer.interaction.current().options.get(0).id),at(START+1));check(t.phase==Phase.CONFIRMING&&t.timer.interaction.drafts.isEmpty()&&t.confirmation==s.confirmation);}
    public static void repeatedRequestKeepsTicket(){State s=request(mainState(),at(START));check(request(s,at(START))==s);}
    public static void lateRequestAutoFinalizes(){State s=request(mainState(),at(END+25));check(s.phase==Phase.FINALIZED&&s.submission.origin==Origin.DEADLINE_AUTO&&s.submission.effectiveCloseMillis==END&&s.submission.observedCloseMillis==END+25);}
    public static void exactDeadlineConfirmIsAuto(){State s=request(mainState(),at(START));State t=confirm(s,s.confirmation,at(END));check(t.phase==Phase.FINALIZED&&t.submission.origin==Origin.DEADLINE_AUTO);}
    public static void exactDeadlineCancelIsAuto(){State s=request(mainState(),at(START));check(cancel(s,s.confirmation,at(END)).submission.origin==Origin.DEADLINE_AUTO);}
    public static void manualBeforeDeadlineExactTime(){State s=request(choose(mainState(),1),at(START+10));State t=confirm(s,s.confirmation,at(END-1));check(t.submission.origin==Origin.MANUAL_CONFIRMED&&t.submission.effectiveCloseMillis==END-1&&t.submission.observedCloseMillis==END-1);}
    public static void epochChangeLocksWithoutSubmission(){State s=request(mainState(),at(START));State t=confirm(s,s.confirmation,new Sample("synthetic_other_epoch",END));check(t.phase==Phase.CLOCK_LOCKED&&t.submission==null);}
    public static void rollbackLocksWithoutSubmission(){State s=request(mainState(),at(START+10));State t=confirm(s,s.confirmation,at(START+9));check(t.phase==Phase.CLOCK_LOCKED&&t.submission==null);}
    public static void finalizedManualImmutableAndIdempotent(){State s=manual(choose(mainState(),0));check(observe(s,at(END+1))==s&&request(s,at(START))==s&&edit(s,clear(s.timer.interaction),at(END))==s&&s.submission.answered==1);}
    public static void finalizedAutoImmutableAndIdempotent(){State s=expire(choose(mainState(),0));check(observe(s,at(END+1))==s&&confirm(s,null,at(END))==s&&edit(s,clear(s.timer.interaction),at(END))==s);}
    public static void expiredInvalidExplicitlyExcluded(){State s=num(go(choose(mainState(),0),20),"-");s=expire(s);check(s.submission.answered==1&&s.submission.unanswered==73&&s.submission.invalidExcluded==1&&s.submission.responses.get(20).type==Type.BLANK&&s.submission.responses.get(20).omission==Omission.INVALID_AT_DEADLINE);}
    public static void canonicalSingleChoiceParity(){State s=choose(mainState(),2);var expected=JeeTypedResponse.choices(JeeSundayStudentPresentationChecks.mainPaper().questions().get(0),s.timer.interaction.currentDraft().selectedIds);var r=manual(s).submission.responses.get(0);check(r.type==expected.type&&r.value.equals(expected.value));}
    public static void canonicalIntegerParity(){State s=num(go(mainState(),20)," -12.0 ");var expected=JeeTypedResponse.number(JeeSundayStudentPresentationChecks.mainPaper().questions().get(20),s.timer.interaction.currentDraft().numericDraft);var r=manual(s).submission.responses.get(20);check(r.type==expected.type&&r.value.equals(expected.value));}
    public static void canonicalAdvancedMultipleParity(){State s=go(advancedState(2),1);s=choose(s,3);s=choose(s,0);var expected=JeeTypedResponse.choices(JeeSundayStudentPresentationChecks.advancedPaper(2).questions().get(1),s.timer.interaction.currentDraft().selectedIds);var r=manual(s).submission.responses.get(1);check(r.type==expected.type&&r.value.equals(expected.value));}
    public static void canonicalAdvancedDecimalParity(){State s=num(go(advancedState(2),2),"+1.75");var expected=JeeTypedResponse.number(JeeSundayStudentPresentationChecks.advancedPaper(2).questions().get(2),s.timer.interaction.currentDraft().numericDraft);var r=manual(s).submission.responses.get(2);check(r.type==expected.type&&r.value.equals(expected.value));}
    public static void allQuestionIdsAndOrderPreserved(){State s=manual(mainState());check(s.submission.responses.size()==75);for(int i=0;i<75;i++){Response r=s.submission.responses.get(i);check(r.questionId.equals(s.timer.interaction.paper.questions.get(i).id)&&r.type==Type.BLANK&&r.omission==Omission.UNANSWERED);}}
    public static void evidenceDeterministicForIdenticalState(){State s=choose(mainState(),1);Submission a=manual(s).submission,b=manual(s).submission;check(a.evidenceSha256.equals(b.evidenceSha256)&&a.sourceCheckpointSha256.equals(b.sourceCheckpointSha256)&&a.evidenceSha256.matches("[0-9a-f]{64}"));}
    public static void evidenceBindsAnswerAndPaper(){Submission a=manual(choose(mainState(),0)).submission,b=manual(choose(mainState(),1)).submission,c=manual(choose(advancedState(1),0)).submission;check(!a.evidenceSha256.equals(b.evidenceSha256)&&!a.evidenceSha256.equals(c.evidenceSha256));}
    public static void recordsImmutable(){State s=manual(mainState());immutable(()->s.submission.responses.clear());}
    public static void reviewMarkerPreservedOnBlank(){State s=manual(mark(mainState()));check(s.submission.marked==1&&s.submission.responses.get(0).marked&&s.submission.responses.get(0).omission==Omission.UNANSWERED);}
    public static void recoveredDraftCanBeConfirmed(){State s=choose(mainState(),0);var t=s.timer;var restored=JeeSundayStudentTimerRecovery.recover(JeeSundayStudentPresentationChecks.mainPreview(),SESSION,START,t.revision,JeeSundayStudentTimerRecovery.checkpoint(t),at(START+100));State done=manual(begin(restored));check(done.submission.answered==1&&done.submission.effectiveCloseMillis==START+100);}
    public static void alreadyExpiredTimerAutoFinalizes(){var timer=JeeSundayStudentTimerRecovery.observe(mainState().timer,at(END));check(begin(timer).submission.origin==Origin.DEADLINE_AUTO);}
    public static void uncertainTimerCannotFinalize(){var timer=JeeSundayStudentTimerRecovery.observe(mainState().timer,new Sample("synthetic_other_epoch",START));State s=begin(timer);check(s.phase==Phase.CLOCK_LOCKED&&s.submission==null&&observe(s,at(END))==s);}
    public static void main(String[] args)throws Exception{List<Method> tests=new ArrayList<>();for(Method m:JeeSundayStudentSubmissionChecks.class.getDeclaredMethods())if(Modifier.isPublic(m.getModifiers())&&Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class)tests.add(m);tests.sort(Comparator.comparing(Method::getName));for(Method m:tests){m.invoke(null);System.out.println("PASS "+m.getName());}System.out.println("TOTAL "+tests.size()+"/"+tests.size()+" PASS");}
}

