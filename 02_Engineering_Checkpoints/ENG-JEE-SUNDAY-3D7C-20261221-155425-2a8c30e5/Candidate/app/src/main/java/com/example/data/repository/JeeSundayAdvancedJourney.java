package com.example.data.repository;

import java.time.Duration;
import static com.example.data.repository.JeeSundayStudentSubmission.*;
import com.example.data.repository.JeeSundayStudentTimerRecovery.Sample;

/** Disconnected synthetic Advanced pair journey. No actual exam, durable state, authority or score. */
public final class JeeSundayAdvancedJourney {
    private JeeSundayAdvancedJourney(){}
    public enum Phase { PAPER1_UPCOMING, PAPER1_READY, PAPER1_ACTIVE, BETWEEN_PAPERS,
        PAPER2_READY, PAPER2_ACTIVE, BOTH_FINALIZED, PAPER1_MISSED, PAPER2_MISSED, CLOCK_LOCKED }
    private static final long D=JeeSundayStudentTimerRecovery.PAPER_DURATION_MS;
    private static final class Pair {
        final JeeSundayStudentPresentation.State first, second;
        final String session1, session2, epoch;
        final long open1, close1, open2, close2;
        Pair(JeeSundayStudentPresentation.State first,JeeSundayStudentPresentation.State second,
             String journey, String epoch,long open1,long offset){
            this.first=first;this.second=second;this.epoch=epoch;
            this.open1=open1;close1=Math.addExact(open1,D);
            open2=Math.addExact(open1,offset);close2=Math.addExact(open2,D);
            session1=journey+"_p1";session2=journey+"_p2";
        }
    }
    public static final class State {
        private final Pair pair;
        private final JeeSundayStudentSubmission.State first, second;
        public final Phase phase;
        public final long lastObservedMillis;
        public final boolean firstFinalized, secondFinalized;
        public final int firstQuestionCount, secondQuestionCount;
        /** Null unless exactly one paper is being edited or confirmed. */
        public final JeeSundayStudentSubmission.State active;
        private State(Pair pair,JeeSundayStudentSubmission.State first,JeeSundayStudentSubmission.State second,
                      Phase phase,long last){
            this.pair=pair;this.first=first;this.second=second;this.phase=phase;lastObservedMillis=last;
            firstFinalized=finalized(first);secondFinalized=finalized(second);
            firstQuestionCount=pair.first.questions.size();secondQuestionCount=pair.second.questions.size();
            active=phase==Phase.PAPER1_ACTIVE?first:phase==Phase.PAPER2_ACTIVE?second:null;
        }
        public int activePaper(){return phase==Phase.PAPER1_ACTIVE?1:phase==Phase.PAPER2_ACTIVE?2:0;}
        public long millisUntilNextOpening(){
            if(phase==Phase.PAPER1_UPCOMING)return pair.open1-lastObservedMillis;
            if(phase==Phase.BETWEEN_PAPERS)return pair.open2-lastObservedMillis;
            return 0;
        }
        // Synthetic QA only; no scores, keys or real release permission.
        Submission proof(int paper){return paper==1&&firstFinalized?first.submission:
            paper==2&&secondFinalized?second.submission:null;}
    }
    private static boolean finalized(JeeSundayStudentSubmission.State state){
        return state!=null&&state.phase==JeeSundayStudentSubmission.Phase.FINALIZED;
    }
    private static void require(boolean ok,String message){if(!ok)throw new IllegalArgumentException(message);}
    /** Exact independently supplied identities; pair validation uses frozen policy, dates and distinct revisions.
     * Monotonic openings are synthetic anchors, with offset derived from accepted frozen slots.
     * The owner harness supplies samples; not an authenticated clock. */
    static State previewSynthetic(String exactProfile,String journey,String assessment1,String digest1,
         String assessment2,String digest2,JeeFrozenPaperV2 first,JeeFrozenPaperV2 second,long open1,Sample sample){
        require("JEE_ADVANCED".equals(exactProfile)&&first!=null&&second!=null&&sample!=null,"Exact Advanced pair required");
        require(journey!=null&&journey.matches("synthetic_[A-Za-z0-9_-]{1,70}")&&open1>=0,"Synthetic journey required");
        JeeFrozenPaperV2.requireAdvancedPair(first,second);
        require(!first.sha256.equals(second.sha256)&&!first.slotId.equals(second.slotId),"Distinct pair identities required");
        var a=JeeSundayStudentPresentation.previewSynthetic(exactProfile,1,assessment1,digest1,first);
        var b=JeeSundayStudentPresentation.previewSynthetic(exactProfile,2,assessment2,digest2,second);
        long offset=Duration.between(first.opens,second.opens).toMillis();
        require(Duration.between(first.opens,first.closes).toMillis()==D&&
                Duration.between(second.opens,second.closes).toMillis()==D&&offset>D&&
                open1<=Long.MAX_VALUE-offset-D,"Invalid synthetic opening anchors");
        Pair pair=new Pair(a,b,journey,sample.epoch,open1,offset);
        return derive(pair,null,null,sample.elapsedMillis);
    }
    private static State derive(Pair p,JeeSundayStudentSubmission.State a,JeeSundayStudentSubmission.State b,long now){
        Phase phase;
        if(a!=null&&a.phase==JeeSundayStudentSubmission.Phase.CLOCK_LOCKED||
           b!=null&&b.phase==JeeSundayStudentSubmission.Phase.CLOCK_LOCKED)phase=Phase.CLOCK_LOCKED;
        else if(finalized(b))phase=Phase.BOTH_FINALIZED;
        else if(b!=null)phase=Phase.PAPER2_ACTIVE;
        else if(finalized(a))phase=now<p.open2?Phase.BETWEEN_PAPERS:now<p.close2?Phase.PAPER2_READY:Phase.PAPER2_MISSED;
        else if(a!=null)phase=Phase.PAPER1_ACTIVE;
        else phase=now<p.open1?Phase.PAPER1_UPCOMING:now<p.close1?Phase.PAPER1_READY:Phase.PAPER1_MISSED;
        return new State(p,a,b,phase,now);
    }
    private static boolean terminal(Phase p){return p==Phase.BOTH_FINALIZED||p==Phase.CLOCK_LOCKED||
        p==Phase.PAPER1_MISSED||p==Phase.PAPER2_MISSED;}
    public static State observe(State state,Sample sample){
        require(state!=null&&sample!=null,"State and sample required");
        if(terminal(state.phase))return state;
        Pair p=state.pair;
        if(!p.epoch.equals(sample.epoch)||sample.elapsedMillis<state.lastObservedMillis){
            var a=state.first;var b=state.second;
            if(state.activePaper()==1)a=JeeSundayStudentSubmission.observe(a,sample);
            if(state.activePaper()==2)b=JeeSundayStudentSubmission.observe(b,sample);
            return new State(p,a,b,Phase.CLOCK_LOCKED,state.lastObservedMillis);
        }
        if(sample.elapsedMillis==state.lastObservedMillis)return state;
        var a=state.first;var b=state.second;
        if(state.activePaper()==1)a=JeeSundayStudentSubmission.observe(a,sample);
        if(state.activePaper()==2)b=JeeSundayStudentSubmission.observe(b,sample);
        return derive(p,a,b,sample.elapsedMillis);
    }
    /** A missed unstarted paper never fabricates a blank submission or permits a complete pair. */
    public static State start(State state,int paper,Sample sample){
        State s=observe(state,sample);Pair p=s.pair;
        if(paper==1&&s.phase==Phase.PAPER1_READY)
            return derive(p,begin(JeeSundayStudentTimerRecovery.begin(p.first,p.session1,p.open1,sample)),null,s.lastObservedMillis);
        if(paper==2&&s.phase==Phase.PAPER2_READY)
            return derive(p,s.first,begin(JeeSundayStudentTimerRecovery.begin(p.second,p.session2,p.open2,sample)),s.lastObservedMillis);
        return s;
    }
    private static State replace(State s,JeeSundayStudentSubmission.State next){
        if(next==s.active)return s;
        return derive(s.pair,s.activePaper()==1?next:s.first,s.activePaper()==2?next:s.second,s.lastObservedMillis);
    }
    /** The originating paper is mandatory; time is evaluated before accepting any event. */
    public static State edit(State state,int paper,JeeSundayStudentInteraction.Event event,Sample sample){
        require(event!=null,"Event required");State s=observe(state,sample);
        return s.active!=null&&s.activePaper()==paper?replace(s,JeeSundayStudentSubmission.edit(s.active,event,sample)):s;
    }
    public static State request(State state,int paper,Sample sample){
        State s=observe(state,sample);
        return s.active!=null&&s.activePaper()==paper?replace(s,JeeSundayStudentSubmission.request(s.active,sample)):s;
    }
    public static State cancel(State state,int paper,Confirmation ticket,Sample sample){
        State s=observe(state,sample);
        return s.active!=null&&s.activePaper()==paper?replace(s,JeeSundayStudentSubmission.cancel(s.active,ticket,sample)):s;
    }
    public static State confirm(State state,int paper,Confirmation ticket,Sample sample){
        State s=observe(state,sample);
        return s.active!=null&&s.activePaper()==paper?replace(s,JeeSundayStudentSubmission.confirm(s.active,ticket,sample)):s;
    }
}
