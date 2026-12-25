package com.example.data.repository;
import java.time.*;
import java.util.*;
import java.lang.reflect.*;
import static com.example.data.repository.JeeSundayStudentTimerRecovery.*;
import static com.example.data.repository.JeeSundayStudentInteraction.navigate;
import static com.example.data.repository.JeeSundayStudentInteraction.option;
import static com.example.data.repository.JeeSundayStudentInteraction.number;
import static com.example.data.repository.JeeSundayStudentInteraction.review;
import static com.example.data.repository.JeeSundayStudentInteraction.clear;
public final class JeeSundayStudentTimerRecoveryChecks {
    private static final String SESSION="synthetic_session_1", EPOCH="synthetic_epoch_1";
    private static final long OPENING=1000, END=OPENING+PAPER_DURATION_MS;
    private static void check(boolean x){if(!x)throw new AssertionError("Check failed");}
    private static void reject(Runnable r){try{r.run();}catch(IllegalArgumentException e){return;}throw new AssertionError("Expected rejection");}
    private static Sample sample(long n){return new Sample(EPOCH,n);}
    private static JeeSundayStudentPresentation.State mainPaper(){return JeeSundayStudentPresentationChecks.mainPreview();}
    private static JeeSundayStudentPresentation.State advPaper(int n){return JeeSundayStudentPresentationChecks.advancedPreview(n);}
    private static JeeSundayStudentTimerRecovery.State beginMain(){return begin(mainPaper(),SESSION,OPENING,sample(OPENING));}
    public static JeeSundayStudentTimerRecovery.State mainTimed(){return beginMain();}
    public static JeeSundayStudentTimerRecovery.State at(JeeSundayStudentTimerRecovery.State s,long offset){return observe(s,sample(OPENING+offset));}
    private static JeeSundayStudentTimerRecovery.State go(JeeSundayStudentTimerRecovery.State s,int i){
        return JeeSundayStudentTimerRecovery.reduce(s,navigate(s.interaction,i),sample(s.lastObservedMillis));
    }
    private static JeeSundayStudentTimerRecovery.State select(JeeSundayStudentTimerRecovery.State s,int i){
        return JeeSundayStudentTimerRecovery.reduce(s,option(s.interaction,s.interaction.current().options.get(i).id),sample(s.lastObservedMillis));
    }
    private static JeeSundayStudentTimerRecovery.State restore(JeeSundayStudentTimerRecovery.State s,JeeSundayStudentPresentation.State p,long now){
        return recover(p,SESSION,OPENING,s.revision,checkpoint(s),sample(now));
    }
    public static void contractDurationMatchesBothExams(){
        var day=LocalDate.of(2026,12,27);var m=JeeSundayPaperContract.mainSlot(day);
        check(Duration.between(m.opens,m.closes).toMillis()==PAPER_DURATION_MS);
        for(var slot:JeeSundayPaperContract.advancedSlots(day,Duration.ofMinutes(270)))check(Duration.between(slot.opens,slot.closes).toMillis()==PAPER_DURATION_MS);
    }
    public static void initialCountdown(){var s=beginMain();check(s.phase==Phase.OPEN&&s.remainingMillis()==PAPER_DURATION_MS&&s.displayTime().equals("03:00:00")&&s.revision==0);}
    public static void lateStartDoesNotExtendWindow(){var s=begin(mainPaper(),SESSION,OPENING,sample(OPENING+60_000));check(s.remainingMillis()==PAPER_DURATION_MS-60_000&&s.displayTime().equals("02:59:00"));}
    public static void preOpeningRejected(){reject(()->begin(mainPaper(),SESSION,OPENING,sample(OPENING-1)));}
    public static void invalidSessionAndOpeningRejected(){reject(()->begin(mainPaper(),"live",OPENING,sample(OPENING)));reject(()->begin(mainPaper(),SESSION,-1,sample(0)));reject(()->begin(mainPaper(),SESSION,Long.MAX_VALUE,sample(Long.MAX_VALUE)));}
    public static void unavailablePaperRejected(){reject(()->begin(JeeSundayStudentPresentation.unavailable("JEE_MAIN"),SESSION,OPENING,sample(OPENING)));}
    public static void sampleValidation(){reject(()->new Sample("live",1000));reject(()->new Sample(EPOCH,-1));}
    public static void tickUsesAbsoluteAnchor(){var s=observe(beginMain(),sample(OPENING+123_456));check(s.remainingMillis()==PAPER_DURATION_MS-123_456&&s.displayTime().equals("02:57:57"));var t=observe(s,sample(OPENING+200_000));check(t.remainingMillis()==PAPER_DURATION_MS-200_000);}
    public static void roundingAndBoundary(){var s=observe(beginMain(),sample(END-1));check(s.displaySeconds()==1&&s.displayTime().equals("00:00:01"));s=observe(s,sample(END));check(s.displaySeconds()==0&&s.phase==Phase.TIME_ENDED);}
    public static void alreadyExpiredAtEntry(){var s=begin(mainPaper(),SESSION,OPENING,sample(END+1));check(s.phase==Phase.TIME_ENDED&&s.remainingMillis()==0);}
    public static void repeatedSampleDoesNotChangeRevision(){var s=beginMain();check(observe(s,sample(OPENING))==s);}
    public static void backwardSampleLocksPermanently(){var s=observe(beginMain(),sample(OPENING+10));var t=observe(s,sample(OPENING+9));check(t.phase==Phase.CLOCK_UNCERTAIN&&t.remainingMillis()==-1&&t.displayTime().equals("--:--:--"));check(observe(t,sample(END))==t);}
    public static void changedEpochLocksPermanently(){var s=beginMain();var t=observe(s,new Sample("synthetic_epoch_2",OPENING));check(t.phase==Phase.CLOCK_UNCERTAIN&&observe(t,sample(OPENING+20))==t);}
    public static void expiryCannotReopen(){var s=observe(beginMain(),sample(END));check(observe(s,sample(OPENING))==s);}
    public static void exactDeadlineRefusesAnswer(){var s=beginMain();var e=option(s.interaction,s.interaction.current().options.get(0).id);var t=JeeSundayStudentTimerRecovery.reduce(s,e,sample(END));check(t.phase==Phase.TIME_ENDED&&t.interaction.drafts.isEmpty());}
    public static void lockedClockRefusesAnswer(){var s=beginMain();var e=option(s.interaction,s.interaction.current().options.get(0).id);var t=JeeSundayStudentTimerRecovery.reduce(s,e,new Sample("synthetic_epoch_2",OPENING+5));check(t.phase==Phase.CLOCK_UNCERTAIN&&t.interaction.drafts.isEmpty());}
    public static void openAnswerRetainsTimeAndRevision(){var s=beginMain();var e=option(s.interaction,s.interaction.current().options.get(0).id);var t=JeeSundayStudentTimerRecovery.reduce(s,e,sample(OPENING+500));check(t.interaction.summary().answered==1&&t.remainingMillis()==PAPER_DURATION_MS-500&&t.revision==2&&s.interaction.drafts.isEmpty());}
    public static void openRecoveryDoesNotResetTime(){var s=observe(beginMain(),sample(OPENING+1000));var t=restore(s,mainPaper(),OPENING+60_000);check(t.phase==Phase.OPEN&&t.remainingMillis()==PAPER_DURATION_MS-60_000&&t.revision>s.revision);}
    public static void recoveryRestoresDraftNavigationReview(){var s=select(beginMain(),1);s=go(s,20);s=JeeSundayStudentTimerRecovery.reduce(s,number(s.interaction,"-"),sample(OPENING));s=JeeSundayStudentTimerRecovery.reduce(s,review(s.interaction),sample(OPENING));var t=restore(s,mainPaper(),OPENING+5);check(t.interaction.currentIndex==20&&t.interaction.currentDraft().numericDraft.equals("-")&&t.interaction.currentMarked()&&t.interaction.summary().answered==1&&t.interaction.summary().invalid==1);}
    public static void advancedMultipleDraftRecovery(){var s=begin(advPaper(2),SESSION,OPENING,sample(OPENING));s=go(s,1);s=select(s,3);s=select(s,0);var t=restore(s,advPaper(2),OPENING+10);check(t.interaction.paper.paperNumber==2&&t.interaction.currentDraft().selectedIds.equals(s.interaction.currentDraft().selectedIds));}
    public static void recoveryExpiredLockedButDraftRetained(){var s=select(beginMain(),0);var t=restore(s,mainPaper(),END);check(t.phase==Phase.TIME_ENDED&&t.interaction.summary().answered==1);var e=clear(t.interaction);check(JeeSundayStudentTimerRecovery.reduce(t,e,sample(END+1))==t);}
    public static void recoveryEpochChangeLocks(){var s=select(beginMain(),0);var t=recover(mainPaper(),SESSION,OPENING,s.revision,checkpoint(s),new Sample("synthetic_epoch_2",OPENING));check(t.phase==Phase.CLOCK_UNCERTAIN&&t.interaction.summary().answered==1);}
    public static void recoveryRollbackLocks(){var s=observe(beginMain(),sample(OPENING+10));var t=restore(s,mainPaper(),OPENING+9);check(t.phase==Phase.CLOCK_UNCERTAIN);}
    public static void recoveryRejectsOtherSessionAndOpening(){var s=beginMain();byte[] b=checkpoint(s);reject(()->recover(mainPaper(),"synthetic_session_2",OPENING,s.revision,b,sample(OPENING)));reject(()->recover(mainPaper(),SESSION,OPENING+1,s.revision,b,sample(OPENING+1)));}
    public static void recoveryRejectsWrongPaper(){var s=begin(advPaper(1),SESSION,OPENING,sample(OPENING));reject(()->recover(advPaper(2),SESSION,OPENING,s.revision,checkpoint(s),sample(OPENING)));reject(()->recover(mainPaper(),SESSION,OPENING,s.revision,checkpoint(s),sample(OPENING)));}
    public static void staleRevisionRejected(){var before=beginMain();var after=select(before,1);reject(()->recover(mainPaper(),SESSION,OPENING,after.revision,checkpoint(before),sample(OPENING)));}
    public static void corruptOrTruncatedCheckpointRejected(){var s=beginMain();byte[] b=checkpoint(s),bad=b.clone();bad[4]^=1;reject(()->recover(mainPaper(),SESSION,OPENING,s.revision,bad,sample(OPENING)));reject(()->recover(mainPaper(),SESSION,OPENING,s.revision,Arrays.copyOf(b,b.length-1),sample(OPENING)));}
    public static void checkpointDeterministicAndDefensive(){var s=select(beginMain(),0);byte[] a=checkpoint(s),b=checkpoint(s);check(Arrays.equals(a,b));a[0]^=1;check(Arrays.equals(b,checkpoint(s)));var t=restore(s,mainPaper(),OPENING);check(Arrays.equals(b,checkpoint(t)));}
    public static void lockedCheckpointCannotReopen(){var s=observe(beginMain(),new Sample("synthetic_epoch_2",OPENING));var t=restore(s,mainPaper(),OPENING);check(t.phase==Phase.CLOCK_UNCERTAIN&&t.revision==s.revision);}
    public static void expiredCheckpointCannotReopen(){var s=observe(beginMain(),sample(END));var t=restore(s,mainPaper(),OPENING);check(t.phase==Phase.TIME_ENDED&&t.displayTime().equals("00:00:00"));}
    public static void main(String[] args)throws Exception{List<Method> tests=new ArrayList<>();for(Method m:JeeSundayStudentTimerRecoveryChecks.class.getDeclaredMethods())if(Modifier.isPublic(m.getModifiers())&&Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class)tests.add(m);tests.sort(Comparator.comparing(Method::getName));for(Method m:tests){m.invoke(null);System.out.println("PASS "+m.getName());}System.out.println("TOTAL "+tests.size()+"/"+tests.size()+" PASS");}
}

