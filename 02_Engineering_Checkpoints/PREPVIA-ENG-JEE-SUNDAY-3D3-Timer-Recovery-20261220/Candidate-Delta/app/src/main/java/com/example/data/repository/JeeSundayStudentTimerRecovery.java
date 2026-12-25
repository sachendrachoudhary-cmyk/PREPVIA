package com.example.data.repository;

import java.io.*;
import java.security.*;
import java.util.*;
import com.example.data.repository.JeeSundayStudentPresentation.Question;
import com.example.data.repository.JeeSundayStudentInteraction.Draft;
import com.example.data.repository.JeeSundayPaperContract.Kind;

/** Synthetic preview clock and recoverable draft checkpoint. No live authority, device wall
 * clock, database, background worker or submission. A future authority must independently
 * attest session, deadline, epoch/time and current checkpoint revision. Local checksums
 * are corruption guards, NOT authenticity or rollback protection. */
public final class JeeSundayStudentTimerRecovery {
    private JeeSundayStudentTimerRecovery(){}
    public static final long PAPER_DURATION_MS=3L*60*60*1000;
    private static final int MAGIC=0x50545633, VERSION=1, MAX_BYTES=512*1024, HASH_BYTES=32;
    public enum Phase { OPEN, TIME_ENDED, CLOCK_UNCERTAIN }
    public static final class Sample {
        public final String epoch;
        public final long elapsedMillis;
        public Sample(String epoch,long elapsedMillis){
            require(syntheticId(epoch)&&elapsedMillis>=0,"Invalid synthetic clock sample");
            this.epoch=epoch;this.elapsedMillis=elapsedMillis;
        }
    }
    public static final class State {
        public final JeeSundayStudentInteraction.State interaction;
        public final String sessionId, epoch;
        public final long openingMillis, deadlineMillis, lastObservedMillis, revision;
        public final Phase phase;
        private final byte[] fingerprint;
        private State(JeeSundayStudentInteraction.State interaction,String sessionId,String epoch,
                      long opening,long deadline,long last,long revision,Phase phase,byte[] fingerprint){
            this.interaction=interaction;this.sessionId=sessionId;this.epoch=epoch;
            this.openingMillis=opening;this.deadlineMillis=deadline;this.lastObservedMillis=last;
            this.revision=revision;this.phase=phase;this.fingerprint=fingerprint.clone();
        }
        /** -1 signals unavailable time, not a large countdown or a newly granted window. */
        public long remainingMillis(){
            if(phase==Phase.CLOCK_UNCERTAIN)return -1;
            return phase==Phase.TIME_ENDED?0:deadlineMillis-lastObservedMillis;
        }
        public long displaySeconds(){
            long remaining=remainingMillis();return remaining<0?-1:(remaining+999)/1000;
        }
        public String displayTime(){
            long n=displaySeconds();
            return n<0?"--:--:--":String.format(Locale.ROOT,"%02d:%02d:%02d",n/3600,(n/60)%60,n%60);
        }
    }
    private static boolean syntheticId(String s){return s!=null&&s.matches("synthetic_[A-Za-z0-9_-]{1,80}");}
    private static void require(boolean yes,String message){if(!yes)throw new IllegalArgumentException(message);}
    private static boolean choice(Kind k){return k==Kind.SINGLE_CHOICE||k==Kind.MULTIPLE_CHOICE;}
    private static byte[] sha(byte[] b){
        try{return MessageDigest.getInstance("SHA-256").digest(b);}
        catch(NoSuchAlgorithmException e){throw new IllegalStateException("SHA-256 unavailable",e);}
    }
    private static void checkPaper(JeeSundayStudentPresentation.State paper){
        require(paper!=null&&paper.mode==JeeSundayStudentPresentation.Mode.SYNTHETIC_READ_ONLY&&
                !paper.questions.isEmpty()&&paper.questions.size()<=1000,"Synthetic paper required");
    }
    /** Key-free projection identity; not a substitute for the frozen authoritative digest. */
    private static byte[] fingerprint(JeeSundayStudentPresentation.State paper){
        checkPaper(paper);
        try {
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            try(DataOutputStream d=new DataOutputStream(bytes)){
                d.writeUTF("PREPVIA-JEE-SYNTHETIC-PROJECTION-1");
                d.writeUTF(paper.route.name());d.writeInt(paper.paperNumber);d.writeInt(paper.maximumMarks);
                d.writeInt(paper.questions.size());
                for(Question q:paper.questions){
                    d.writeUTF(q.id);d.writeUTF(q.prompt);d.writeUTF(q.subject.name());d.writeUTF(q.kind.name());
                    d.writeInt(q.sectionIndex);d.writeInt(q.fullMarks);d.writeInt(q.penalty);d.writeBoolean(q.subsetPartialCredit);
                    d.writeInt(q.options.size());
                    for(JeeSundayStudentPresentation.OptionView o:q.options){d.writeUTF(o.id);d.writeUTF(o.label);d.writeUTF(o.text);}
                }
            }
            return sha(bytes.toByteArray());
        }catch(IOException e){throw new IllegalArgumentException("Projection exceeds encoding bounds",e);}
    }
    private static long deadline(long opening){
        require(opening>=0&&opening<=Long.MAX_VALUE-PAPER_DURATION_MS,"Invalid opening anchor");
        return opening+PAPER_DURATION_MS;
    }
    public static State begin(JeeSundayStudentPresentation.State paper,String syntheticSessionId,long openingMillis,Sample sample){
        checkPaper(paper);require(syntheticId(syntheticSessionId)&&sample!=null&&sample.elapsedMillis>=openingMillis,"Missing session or pre-opening sample");
        long end=deadline(openingMillis);
        return new State(JeeSundayStudentInteraction.begin(paper),syntheticSessionId,sample.epoch,openingMillis,end,
            sample.elapsedMillis,0,sample.elapsedMillis>=end?Phase.TIME_ENDED:Phase.OPEN,fingerprint(paper));
    }
    private static State update(State s,JeeSundayStudentInteraction.State interaction,long last,Phase phase){
        require(s.revision<Long.MAX_VALUE,"Checkpoint revision exhausted");
        return new State(interaction,s.sessionId,s.epoch,s.openingMillis,s.deadlineMillis,last,s.revision+1,phase,s.fingerprint);
    }
    public static State observe(State state,Sample sample){
        require(state!=null&&sample!=null,"State and sample required");
        if(state.phase!=Phase.OPEN)return state;
        if(!state.epoch.equals(sample.epoch)||sample.elapsedMillis<state.lastObservedMillis)
            return update(state,state.interaction,state.lastObservedMillis,Phase.CLOCK_UNCERTAIN);
        if(sample.elapsedMillis==state.lastObservedMillis)return state;
        return update(state,state.interaction,sample.elapsedMillis,
            sample.elapsedMillis>=state.deadlineMillis?Phase.TIME_ENDED:Phase.OPEN);
    }
    /** Check time before touching draft state, including at the exact deadline. */
    public static State reduce(State state,JeeSundayStudentInteraction.Event event,Sample sample){
        require(event!=null,"Event required");
        State current=observe(state,sample);
        if(current.phase!=Phase.OPEN)return current;
        JeeSundayStudentInteraction.State changed=JeeSundayStudentInteraction.reduce(current.interaction,event);
        return changed==current.interaction?current:update(current,changed,current.lastObservedMillis,current.phase);
    }
    /** Bounded transferable synthetic snapshot. Byte array contains no credentials, answer keys,
     * score, real learner identity or frozen paper blob. No file or DB is written here. */
    public static byte[] checkpoint(State state){
        require(state!=null,"State required");
        try{
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            try(DataOutputStream d=new DataOutputStream(bytes)){
                d.writeInt(MAGIC);d.writeInt(VERSION);
                d.writeUTF(state.sessionId);d.writeUTF(state.epoch);d.write(state.fingerprint);
                d.writeLong(state.openingMillis);d.writeLong(state.lastObservedMillis);d.writeLong(state.revision);d.writeUTF(state.phase.name());
                d.writeInt(state.interaction.currentIndex);
                d.writeInt(state.interaction.drafts.size());
                // Encode in exact paper order for stable recoverable state.
                for(Question q:state.interaction.paper.questions){
                    Draft draft=state.interaction.drafts.get(q.id);if(draft==null)continue;
                    d.writeUTF(q.id);d.writeInt(draft.selectedIds.size());for(String id:draft.selectedIds)d.writeUTF(id);
                    d.writeUTF(draft.numericDraft);
                }
                d.writeInt(state.interaction.reviewIds.size());
                for(Question q:state.interaction.paper.questions)if(state.interaction.reviewIds.contains(q.id))d.writeUTF(q.id);
            }
            byte[] payload=bytes.toByteArray();
            require(payload.length<=MAX_BYTES-HASH_BYTES,"Checkpoint exceeds size bound");
            byte[] out=Arrays.copyOf(payload,payload.length+HASH_BYTES);
            System.arraycopy(sha(payload),0,out,payload.length,HASH_BYTES);
            return out;
        }catch(IOException e){throw new IllegalArgumentException("Checkpoint encoding failed",e);}
    }
    private static int count(DataInputStream d,int max)throws IOException{
        int n=d.readInt();require(n>=0&&n<=max,"Invalid checkpoint count");return n;
    }
    private static JeeSundayStudentInteraction.State navigate(JeeSundayStudentInteraction.State s,int i){
        return JeeSundayStudentInteraction.reduce(s,JeeSundayStudentInteraction.navigate(s,i));
    }
    private static JeeSundayStudentInteraction.State restoreDrafts(JeeSundayStudentPresentation.State p,DataInputStream d,int index)throws IOException{
        Map<String,Integer> questions=new HashMap<>();
        for(int i=0;i<p.questions.size();i++)require(questions.put(p.questions.get(i).id,i)==null,"Duplicate projection question");
        require(index>=0&&index<p.questions.size(),"Invalid recovered question index");
        Set<String> draftIds=new HashSet<>(), reviewIds=new HashSet<>();
        JeeSundayStudentInteraction.State s=JeeSundayStudentInteraction.begin(p);
        int drafts=count(d,p.questions.size());
        for(int i=0;i<drafts;i++){
            String id=d.readUTF();Integer qIndex=questions.get(id);
            require(qIndex!=null&&draftIds.add(id),"Unknown or duplicate draft question");
            Question q=p.questions.get(qIndex);s=navigate(s,qIndex);
            int n=count(d,4);Set<String> chosen=new HashSet<>();
            for(int j=0;j<n;j++)require(chosen.add(d.readUTF()),"Duplicate selected option");
            String numeric=d.readUTF();
            if(choice(q.kind)){
                require(n>0&&numeric.isEmpty()&&(q.kind!=Kind.SINGLE_CHOICE||n==1),"Invalid choice draft shape");
                for(JeeSundayStudentPresentation.OptionView o:q.options)if(chosen.remove(o.id))
                    s=JeeSundayStudentInteraction.reduce(s,JeeSundayStudentInteraction.option(s,o.id));
                require(chosen.isEmpty(),"Unknown recovered option");
            }else{
                require(n==0&&!numeric.isEmpty()&&numeric.length()<=48,"Invalid numeric draft shape");
                s=JeeSundayStudentInteraction.reduce(s,JeeSundayStudentInteraction.number(s,numeric));
            }
        }
        int reviews=count(d,p.questions.size());
        for(int i=0;i<reviews;i++){
            String id=d.readUTF();Integer qIndex=questions.get(id);
            require(qIndex!=null&&reviewIds.add(id),"Unknown or duplicate review question");
            s=navigate(s,qIndex);s=JeeSundayStudentInteraction.reduce(s,JeeSundayStudentInteraction.review(s));
        }
        return navigate(s,index);
    }
    /** Restore only against independently supplied expected session, original opening and
     * exact latest revision. Same monotonic epoch required; changed/rolled-back clock locks.
     * The future production adapter must authenticate these parameters (not implemented). */
    public static State recover(JeeSundayStudentPresentation.State paper,String expectedSession,long expectedOpening,
                                long expectedRevision,byte[] encoded,Sample sample){
        checkPaper(paper);require(syntheticId(expectedSession)&&expectedRevision>=0&&sample!=null,"Missing recovery scope");
        require(encoded!=null&&encoded.length>HASH_BYTES&&encoded.length<=MAX_BYTES,"Invalid checkpoint size");
        // Work on a defensive copy; caller cannot mutate the buffer during verification.
        byte[] bytes=encoded.clone();
        byte[] payload=Arrays.copyOf(bytes,bytes.length-HASH_BYTES);
        byte[] digest=Arrays.copyOfRange(bytes,payload.length,bytes.length);
        require(MessageDigest.isEqual(sha(payload),digest),"Checkpoint checksum mismatch");
        try(DataInputStream d=new DataInputStream(new ByteArrayInputStream(payload))){
            require(d.readInt()==MAGIC&&d.readInt()==VERSION,"Unsupported checkpoint format");
            String session=d.readUTF(),epoch=d.readUTF();byte[] fp=new byte[HASH_BYTES];d.readFully(fp);
            long opening=d.readLong(),last=d.readLong(),revision=d.readLong();Phase phase=Phase.valueOf(d.readUTF());
            long end=deadline(opening);
            require(session.equals(expectedSession)&&syntheticId(epoch)&&opening==expectedOpening&&
                revision==expectedRevision&&revision>=0&&last>=opening&&MessageDigest.isEqual(fp,fingerprint(paper)),"Recovery scope mismatch");
            require((phase==Phase.TIME_ENDED)==(last>=end),"Clock phase inconsistent with last sample");
            int index=d.readInt();
            JeeSundayStudentInteraction.State interaction=restoreDrafts(paper,d,index);
            require(d.read()==-1,"Trailing checkpoint data");
            State s=new State(interaction,session,epoch,opening,end,last,revision,phase,fp);
            // Canonical bytes reject reordered, duplicate, or noncanonical encodings.
            require(MessageDigest.isEqual(checkpoint(s),bytes),"Noncanonical checkpoint");
            return observe(s,sample);
        }catch(IOException e){throw new IllegalArgumentException("Checkpoint decoding failed",e);}
    }
}

