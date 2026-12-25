package com.example.data.repository;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import com.example.data.repository.JeeSundayStudentTimerRecovery.Sample;
import com.example.data.repository.JeeSundayStudentPresentation.Question;
import com.example.data.repository.JeeSundayStudentInteraction.Draft;
import com.example.data.repository.JeeSundayStudentInteraction.Event;
import com.example.data.repository.JeeTypedResponse.Type;

/** Isolated synthetic submission preview, never a production attempt or result. The acceptance
 * contract here is in-memory only; an authorized service must independently validate the typed
 * responses, deadline, scope and durable idempotency before any actual submission. */
public final class JeeSundayStudentSubmission {
    private JeeSundayStudentSubmission(){}
    public enum Phase { EDITING, CONFIRMING, FINALIZED, CLOCK_LOCKED }
    public enum Origin { MANUAL_CONFIRMED, DEADLINE_AUTO }
    public enum Notice { NONE, INVALID_DRAFTS }
    public enum Omission { NONE, UNANSWERED, INVALID_AT_DEADLINE }
    public static final class Confirmation {
        public final int answered, unanswered, marked;
        private Confirmation(JeeSundayStudentInteraction.Summary s){
            answered=s.answered;unanswered=s.unanswered;marked=s.marked;
        }
    }
    public static final class Response {
        public final String questionId, value;
        public final Type type;
        public final Omission omission;
        public final boolean marked;
        private Response(String id,Type type,String value,Omission omission,boolean marked){
            this.questionId=id;this.type=type;this.value=value;this.omission=omission;this.marked=marked;
        }
    }
    public static final class Submission {
        public final String syntheticSessionId, exactRoute, sourceCheckpointSha256, evidenceSha256;
        public final int paperNumber, answered, unanswered, invalidExcluded, marked;
        public final long effectiveCloseMillis, observedCloseMillis;
        public final Origin origin;
        public final List<Response> responses;
        private Submission(JeeSundayStudentTimerRecovery.State timer,Origin origin,List<Response> responses){
            syntheticSessionId=timer.sessionId;exactRoute=timer.interaction.paper.route.name();
            paperNumber=timer.interaction.paper.paperNumber;this.origin=origin;
            observedCloseMillis=timer.lastObservedMillis;
            effectiveCloseMillis=origin==Origin.DEADLINE_AUTO?timer.deadlineMillis:observedCloseMillis;
            sourceCheckpointSha256=hex(sha(JeeSundayStudentTimerRecovery.checkpoint(timer)));
            this.responses=Collections.unmodifiableList(new ArrayList<>(responses));
            int a=0,b=0,i=0,m=0;
            for(Response r:this.responses){
                if(r.type!=Type.BLANK)a++;else if(r.omission==Omission.INVALID_AT_DEADLINE)i++;else b++;
                if(r.marked)m++;
            }
            answered=a;unanswered=b;invalidExcluded=i;marked=m;
            evidenceSha256=evidence(this);
        }
    }
    public static final class State {
        public final JeeSundayStudentTimerRecovery.State timer;
        public final Phase phase;
        public final Notice notice;
        public final Confirmation confirmation;
        public final Submission submission;
        private State(JeeSundayStudentTimerRecovery.State timer,Phase phase,Notice notice,Confirmation confirmation,Submission submission){
            this.timer=timer;this.phase=phase;this.notice=notice;this.confirmation=confirmation;this.submission=submission;
        }
    }
    private static void require(boolean yes,String message){if(!yes)throw new IllegalArgumentException(message);}
    private static byte[] sha(byte[] bytes){
        try{return MessageDigest.getInstance("SHA-256").digest(bytes);}
        catch(NoSuchAlgorithmException e){throw new IllegalStateException("SHA-256 unavailable",e);}
    }
    private static String hex(byte[] bytes){StringBuilder h=new StringBuilder();for(byte b:bytes)h.append(String.format(Locale.ROOT,"%02x",b&255));return h.toString();}
    private static void field(DataOutputStream d,String s)throws IOException{
        byte[] bytes=s.getBytes(StandardCharsets.UTF_8);d.writeInt(bytes.length);d.write(bytes);
    }
    private static String evidence(Submission s){
        try{
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            try(DataOutputStream d=new DataOutputStream(bytes)){
                field(d,"PREPVIA-SYNTHETIC-SUBMISSION-1");field(d,s.syntheticSessionId);field(d,s.exactRoute);
                d.writeInt(s.paperNumber);field(d,s.origin.name());d.writeLong(s.effectiveCloseMillis);d.writeLong(s.observedCloseMillis);
                field(d,s.sourceCheckpointSha256);d.writeInt(s.responses.size());
                for(Response r:s.responses){
                    field(d,r.questionId);field(d,r.type.name());field(d,r.value);field(d,r.omission.name());d.writeBoolean(r.marked);
                }
            }
            return hex(sha(bytes.toByteArray()));
        }catch(IOException e){throw new IllegalStateException("Evidence encoding failed",e);}
    }
    /** All questions retained in exact paper order, with explicit blanks. No answer keys, marks or score. */
    private static List<Response> records(JeeSundayStudentTimerRecovery.State timer,Origin origin){
        JeeSundayStudentInteraction.State s=timer.interaction;List<Response> out=new ArrayList<>();
        for(int i=0;i<s.paper.questions.size();i++){
            Question q=s.paper.questions.get(i);Draft draft=s.drafts.get(q.id);
            boolean marked=s.reviewIds.contains(q.id);
            JeeSundayStudentInteraction.Status status=s.statusAt(i);
            boolean invalid=status==JeeSundayStudentInteraction.Status.INVALID||status==JeeSundayStudentInteraction.Status.MARKED_INVALID;
            boolean answered=status==JeeSundayStudentInteraction.Status.ANSWERED||status==JeeSundayStudentInteraction.Status.MARKED_ANSWERED;
            if(invalid){
                require(origin==Origin.DEADLINE_AUTO,"Invalid drafts must be corrected or cleared before manual confirmation");
                out.add(new Response(q.id,Type.BLANK,"",Omission.INVALID_AT_DEADLINE,marked));
            }else if(!answered){out.add(new Response(q.id,Type.BLANK,"",Omission.UNANSWERED,marked));}
            else {
                require(draft!=null,"Answered question without draft");
                if(!draft.selectedIds.isEmpty()){
                    StringBuilder encoded=new StringBuilder();
                    // Existing reducer preserves canonical frozen option order.
                    for(String id:draft.selectedIds)encoded.append(id.length()).append(':').append(id);
                    out.add(new Response(q.id,Type.CHOICES,encoded.toString(),Omission.NONE,marked));
                }else out.add(new Response(q.id,Type.NUMBER,draft.numericDraft.trim(),Omission.NONE,marked));
            }
        }
        return out;
    }
    private static State finalized(JeeSundayStudentTimerRecovery.State timer,Origin origin){
        require(origin==Origin.DEADLINE_AUTO?timer.phase==JeeSundayStudentTimerRecovery.Phase.TIME_ENDED:timer.phase==JeeSundayStudentTimerRecovery.Phase.OPEN,
            "Submission requires unambiguous clock state");
        Submission proof=new Submission(timer,origin,records(timer,origin));
        return new State(timer,Phase.FINALIZED,Notice.NONE,null,proof);
    }
    private static State closeIfNeeded(State s){
        if(s.timer.phase==JeeSundayStudentTimerRecovery.Phase.TIME_ENDED)return finalized(s.timer,Origin.DEADLINE_AUTO);
        if(s.timer.phase==JeeSundayStudentTimerRecovery.Phase.CLOCK_UNCERTAIN)return new State(s.timer,Phase.CLOCK_LOCKED,Notice.NONE,null,null);
        return s;
    }
    public static State begin(JeeSundayStudentTimerRecovery.State timer){
        require(timer!=null,"Synthetic timer state required");
        return closeIfNeeded(new State(timer,Phase.EDITING,Notice.NONE,null,null));
    }
    /** Every event checks time first. Finalized/locked states are immutable and never re-open. */
    public static State observe(State state,Sample sample){
        require(state!=null&&sample!=null,"State and sample required");
        if(state.phase==Phase.FINALIZED||state.phase==Phase.CLOCK_LOCKED)return state;
        var timer=JeeSundayStudentTimerRecovery.observe(state.timer,sample);
        if(timer==state.timer)return state;
        return closeIfNeeded(new State(timer,state.phase,state.notice,state.confirmation,null));
    }
    public static State edit(State state,Event event,Sample sample){
        require(event!=null,"Event required");
        State current=observe(state,sample);
        if(current.phase!=Phase.EDITING)return current;
        var timer=JeeSundayStudentTimerRecovery.reduce(current.timer,event,sample);
        return timer==current.timer?current:closeIfNeeded(new State(timer,Phase.EDITING,Notice.NONE,null,null));
    }
    public static State request(State state,Sample sample){
        State current=observe(state,sample);
        if(current.phase!=Phase.EDITING)return current;
        var summary=current.timer.interaction.summary();
        if(summary.invalid!=0)return new State(current.timer,Phase.EDITING,Notice.INVALID_DRAFTS,null,null);
        return new State(current.timer,Phase.CONFIRMING,Notice.NONE,new Confirmation(summary),null);
    }
    public static State cancel(State state,Confirmation confirmation,Sample sample){
        State current=observe(state,sample);
        if(current.phase!=Phase.CONFIRMING||confirmation==null||current.confirmation!=confirmation)return current;
        return new State(current.timer,Phase.EDITING,Notice.NONE,null,null);
    }
    public static State confirm(State state,Confirmation confirmation,Sample sample){
        State current=observe(state,sample);
        if(current.phase!=Phase.CONFIRMING||confirmation==null||current.confirmation!=confirmation)return current;
        return finalized(current.timer,Origin.MANUAL_CONFIRMED);
    }
}

