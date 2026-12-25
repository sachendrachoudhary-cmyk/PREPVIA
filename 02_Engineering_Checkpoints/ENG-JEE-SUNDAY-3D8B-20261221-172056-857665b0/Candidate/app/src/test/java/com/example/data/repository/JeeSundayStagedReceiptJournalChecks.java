package com.example.data.repository;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.lang.reflect.*;
import static com.example.data.repository.JeeSundayActionAuthority.*;
import static com.example.data.repository.JeeSundayPaperContract.*;
import static com.example.data.repository.JeeSundayCanonicalSnapshot.*;
import static com.example.data.repository.JeeSundayStagedReceiptJournal.*;
import com.example.data.repository.JeeSundayAdmission.Principal;
import com.example.data.repository.JeeSundayAdmission.Auth;

public final class JeeSundayStagedReceiptJournalChecks {
    private static final LocalDate DATE=LocalDate.of(2026,12,27);
    private static final String KEY_ID="synthetic_journal_key", SESSION="synthetic_journal_session";
    private static final byte[] EMPTY=new byte[0];
    private static final KeyPair KEY=key();
    private static KeyPair key(){try{KeyPairGenerator g=KeyPairGenerator.getInstance("RSA");g.initialize(2048);return g.generateKeyPair();}catch(Exception e){throw new AssertionError(e);}}
    private static Map<String,PublicKey> pins(){return Collections.singletonMap(KEY_ID,KEY.getPublic());}
    private static void check(boolean b){if(!b)throw new AssertionError("Check failed");}
    private interface Task{void run()throws Exception;}
    private static void reject(Task r)throws Exception{try{r.run();}catch(IllegalArgumentException|IOException expected){return;}throw new AssertionError("Expected rejection");}
    private static Principal owner(String exam,String profile){return new Principal("synthetic_uid","synthetic_auth_session",profile,exam,Auth.ONLINE_ACTIVE);}
    private static Context main(String profile){
        var p=JeeSundayStudentPresentationChecks.mainPaper();
        return new Context(owner("JEE_MAIN",profile),1,p,mainSlot(DATE),p.assessmentId,p.sha256,null,null,null,null);
    }
    private static Context adv(int selected){
        var a=JeeSundayAdvancedJourneyChecks.p1();var b=JeeSundayAdvancedJourneyChecks.p2();var slots=advancedSlots(DATE,Duration.ofMinutes(270));
        return new Context(owner("JEE_ADVANCED","synthetic_profile"),selected,a,slots.get(0),a.assessmentId,a.sha256,b,slots.get(1),b.assessmentId,b.sha256);
    }
    private static byte[] sign(Receipt r)throws Exception{
        Signature s=Signature.getInstance("SHA256withRSA");s.initSign(KEY.getPrivate());s.update(r.canonical());return s.sign();
    }
    private static final class Fixture{
        final Context context;final Path dir;final long start;
        final JeeSundayStagedReceiptJournal journal;
        Fixture()throws IOException{this(main("synthetic_profile"));}
        Fixture(Context context)throws IOException{
            this(context,Files.createTempDirectory("synthetic_jee_journal_"),true);
        }
        Fixture(Context context,Path directory,boolean cleanup)throws IOException{
            this.context=context;dir=directory;
            if(cleanup){dir.toFile().deleteOnExit();dir.resolve("committed-evidence.bin").toFile().deleteOnExit();dir.resolve("committed-evidence.lock").toFile().deleteOnExit();}
            journal=reopen();start=context.scope.active().opens+1000;
        }
        JeeSundayStagedReceiptJournal reopen()throws IOException{return new JeeSundayStagedReceiptJournal(dir,context,pins());}
        Snapshot blank(){return context.create(SESSION,1,Phase.IN_PROGRESS,start,start,context.blank());}
        Snapshot next(Snapshot prior,Phase phase,long timestamp){
            return context.create(prior.session,prior.revision+1,phase,prior.started,timestamp,prior.responses);
        }
        byte[] payload(){
            for(var q:context.questions)if(q.kind==Kind.SINGLE_CHOICE||q.kind==Kind.MULTIPLE_CHOICE){
                var v=JeeTypedResponse.choices(q,Collections.singletonList(q.options.get(0).id));return context.savePayload(q.id,v.type.name(),v.value);
            }
            throw new AssertionError("Synthetic choice fixture required");
        }
        Snapshot changed(Snapshot old,byte[] payload,long when){
            List<Answer> rows=new ArrayList<>(old.responses);Answer a=context.decodePayload(payload,when);rows.set(context.index(a.question),a);
            return context.create(old.session,old.revision+1,Phase.IN_PROGRESS,old.started,when,rows);
        }
        Verified proof(Action action,String op,Snapshot prior,Snapshot next,byte[] payload)throws Exception{
            return proofAt(action,op,prior,next,payload,next.committed+1);
        }
        Verified proofAt(Action action,String op,Snapshot prior,Snapshot next,byte[] payload,long serverTime)throws Exception{
            Command c=commandSynthetic(context.scope,context.owner,action,"synthetic_"+op,action==Action.OPEN?"":next.session,
                prior==null?0:prior.revision,prior==null?Phase.NONE:prior.phase,prior==null?ZERO:prior.digest,payload);
            var authority=new JeeSundayActionAuthority(pins(),()->new Sample("synthetic_clock",1000));
            var challenge=authority.begin(c,context.owner).challenge;check(challenge!=null);
            var receipt=new Receipt(KEY_ID,challenge.nonce,c.requestDigest,next.session,next.digest,next.phase,next.revision,
                next.committed,serverTime,serverTime+30000,true,true,true);
            Verification result=authority.verify(challenge,context.owner,receipt,sign(receipt));check(result.verified!=null);return result.verified;
        }
        Snapshot open()throws Exception{Snapshot s=blank();check(journal.apply(proof(Action.OPEN,"open",null,s,EMPTY),s.bytes(),EMPTY)==Outcome.APPLIED);return s;}
        Snapshot save(Snapshot prior)throws Exception{byte[] p=payload();Snapshot s=changed(prior,p,prior.committed+1);
            check(journal.apply(proof(Action.SAVE_RESPONSE,"save",prior,s,p),s.bytes(),p)==Outcome.APPLIED);return s;}
        Path state(){return dir.resolve("committed-evidence.bin");}
    }
    public static void snapshotDeterministicAndImmutable()throws Exception{
        Fixture f=new Fixture();Snapshot a=f.blank(),b=f.blank();check(Arrays.equals(a.bytes(),b.bytes())&&a.digest.equals(b.digest));
        byte[] copy=a.bytes();copy[0]^=1;check(Arrays.equals(a.bytes(),b.bytes()));check(f.context.restore(a.bytes(),a.digest).digest.equals(a.digest));
    }
    public static void digestMismatchRejected()throws Exception{Fixture f=new Fixture();Snapshot s=f.blank();byte[] b=s.bytes();b[b.length-1]^=1;reject(()->f.context.restore(b,s.digest));}
    public static void trailingBytesEvenRehashedRejected()throws Exception{Fixture f=new Fixture();byte[] b=Arrays.copyOf(f.blank().bytes(),f.blank().bytes().length+1);reject(()->f.context.restore(b,sha(b)));}
    public static void truncatedRehashedRejected()throws Exception{Fixture f=new Fixture();byte[] b=Arrays.copyOf(f.blank().bytes(),f.blank().bytes().length-7);reject(()->f.context.restore(b,sha(b)));}
    public static void ownerBindingRejected()throws Exception{Fixture f=new Fixture();Snapshot s=f.blank();reject(()->main("synthetic_other").restore(s.bytes(),s.digest));}
    public static void selectedPaperAndExamBindingRejected()throws Exception{
        Fixture a=new Fixture(adv(1)),b=new Fixture(adv(2));Snapshot s=a.blank();reject(()->b.context.restore(s.bytes(),s.digest));reject(()->main("synthetic_profile").restore(s.bytes(),s.digest));
    }
    public static void advancedExactPaperTwoRoundtrip()throws Exception{Fixture f=new Fixture(adv(2));Snapshot s=f.blank();check(f.context.restore(s.bytes(),s.digest).digest.equals(s.digest));f.open();check(f.reopen().inspect().latest.digest.equals(s.digest));}
    public static void incompleteOrReorderedQuestionsRejected()throws Exception{
        Fixture f=new Fixture();List<Answer> rows=f.context.blank();rows.remove(0);reject(()->f.context.create(SESSION,1,Phase.IN_PROGRESS,f.start,f.start,rows));
        List<Answer> swap=f.context.blank();Collections.swap(swap,0,1);reject(()->f.context.create(SESSION,1,Phase.IN_PROGRESS,f.start,f.start,swap));
    }
    public static void typedValueAndUnknownQuestionRejected()throws Exception{
        Fixture f=new Fixture();String id=f.context.questions.get(0).id;reject(()->f.context.savePayload(id,"BLANK","fake"));
        reject(()->f.context.savePayload("synthetic_missing","BLANK",""));
        reject(()->f.context.savePayload(id,"NONEXISTENT","1"));
    }
    public static void invalidRevisionTimePhaseRejected()throws Exception{
        Fixture f=new Fixture();reject(()->f.context.create(SESSION,0,Phase.IN_PROGRESS,f.start,f.start,f.context.blank()));
        reject(()->f.context.create(SESSION,1,Phase.SUBMITTED,f.start,f.start,f.context.blank()));
        reject(()->f.context.create(SESSION,2,Phase.IN_PROGRESS,f.start,f.context.scope.active().closes,f.context.blank()));
        reject(()->f.context.create(SESSION,2,Phase.AUTO_SUBMITTED,f.start,f.start,f.context.blank()));
    }
    public static void initialSnapshotCannotContainResponse()throws Exception{
        Fixture f=new Fixture();List<Answer> rows=f.context.blank();Answer a=f.context.decodePayload(f.payload(),f.start);rows.set(f.context.index(a.question),a);
        reject(()->f.context.create(SESSION,1,Phase.IN_PROGRESS,f.start,f.start,rows));
    }
    public static void responseOutsideWindowRejected()throws Exception{
        Fixture f=new Fixture();List<Answer> rows=f.context.blank();Answer a=f.context.decodePayload(f.payload(),f.context.scope.active().closes);rows.set(f.context.index(a.question),a);
        reject(()->f.context.create(SESSION,2,Phase.AUTO_SUBMITTED,f.start,f.context.scope.active().closes,rows));
    }
    public static void openDurableReopen()throws Exception{
        Fixture f=new Fixture();check(f.journal.inspect().latest==null);Snapshot s=f.open();View v=f.reopen().inspect();check(v.evidenceCount==1&&v.latest.digest.equals(s.digest));
    }
    public static void proofIsRequired()throws Exception{Fixture f=new Fixture();reject(()->f.journal.apply(null,f.blank().bytes(),EMPTY));check(f.journal.inspect().latest==null);}
    public static void proofSnapshotMismatchRejected()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.blank(),other=f.context.create("synthetic_other_session",1,Phase.IN_PROGRESS,f.start,f.start,f.context.blank());
        Verified p=f.proof(Action.OPEN,"open",null,s,EMPTY);reject(()->f.journal.apply(p,other.bytes(),EMPTY));check(!Files.exists(f.state()));
    }
    public static void durablePinIndependentlyChecked()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.blank();Verified p=f.proof(Action.OPEN,"open",null,s,EMPTY);
        var denied=new JeeSundayStagedReceiptJournal(f.dir,f.context,Collections.emptyMap());reject(()->denied.apply(p,s.bytes(),EMPTY));
        f.journal.apply(p,s.bytes(),EMPTY);reject(()->denied.inspect());
    }
    public static void duplicateExactAndFreshNonceRetryNoWrite()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.blank();Verified a=f.proof(Action.OPEN,"open",null,s,EMPTY),b=f.proof(Action.OPEN,"open",null,s,EMPTY);
        check(f.journal.apply(a,s.bytes(),EMPTY)==Outcome.APPLIED);byte[] before=Files.readAllBytes(f.state());
        check(f.reopen().apply(a,s.bytes(),EMPTY)==Outcome.ALREADY_RECORDED&&f.reopen().apply(b,s.bytes(),EMPTY)==Outcome.ALREADY_RECORDED);
        check(Arrays.equals(before,Files.readAllBytes(f.state())));
    }
    public static void differentOperationCannotReopen()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open();Verified p=f.proof(Action.OPEN,"another",null,s,EMPTY);reject(()->f.reopen().apply(p,s.bytes(),EMPTY));
    }
    public static void operationIdConflictRejected()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open();byte[] payload=f.payload();Snapshot t=f.changed(s,payload,s.committed+1);
        Verified p=f.proof(Action.SAVE_RESPONSE,"open",s,t,payload);reject(()->f.journal.apply(p,t.bytes(),payload));check(f.reopen().inspect().latest.digest.equals(s.digest));
    }
    public static void saveDurableCanonicalResponse()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open(),t=f.save(s);View v=f.reopen().inspect();check(v.evidenceCount==2&&v.latest.digest.equals(t.digest));
    }
    public static void saveWrongPayloadRejected()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open();byte[] p=f.payload();Snapshot t=f.changed(s,p,s.committed+1);Verified proof=f.proof(Action.SAVE_RESPONSE,"save",s,t,p);
        byte[] bad=p.clone();bad[bad.length-1]^=1;reject(()->f.journal.apply(proof,t.bytes(),bad));check(f.journal.inspect().evidenceCount==1);
    }
    public static void saveCannotChangeUnrequestedResponse()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open();byte[] p=f.payload();Snapshot t=f.changed(s,p,s.committed+1);
        List<Answer> rows=new ArrayList<>(t.responses);Answer wanted=f.context.decodePayload(p,t.committed);
        int i=(f.context.index(wanted.question)+1)%rows.size();Answer unrelated=rows.get(i);rows.set(i,new Answer(unrelated.question,"BLANK","",t.committed));
        Snapshot other=f.context.create(SESSION,2,Phase.IN_PROGRESS,s.started,t.committed,rows);
        Verified proof=f.proof(Action.SAVE_RESPONSE,"save",s,other,p);reject(()->f.journal.apply(proof,other.bytes(),p));
    }
    public static void staleConcurrentCasRejected()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open();byte[] p=f.payload();Snapshot a=f.changed(s,p,s.committed+1),b=f.changed(s,p,s.committed+2);
        Verified pa=f.proof(Action.SAVE_RESPONSE,"a",s,a,p),pb=f.proof(Action.SAVE_RESPONSE,"b",s,b,p);
        ExecutorService x=Executors.newFixedThreadPool(2);try{
            Callable<Boolean> ca=()->{try{return f.reopen().apply(pa,a.bytes(),p)==Outcome.APPLIED;}catch(IllegalArgumentException ex){return false;}};
            Callable<Boolean> cb=()->{try{return f.reopen().apply(pb,b.bytes(),p)==Outcome.APPLIED;}catch(IllegalArgumentException ex){return false;}};
            Future<Boolean> u=x.submit(ca),v=x.submit(cb);check(u.get()^v.get());check(f.reopen().inspect().evidenceCount==2);
        }finally{x.shutdownNow();}
    }
    public static void manualFinalizationDurable()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.save(f.open()),t=f.next(s,Phase.SUBMITTED,s.committed+1);
        f.journal.apply(f.proof(Action.MANUAL_FINALIZE,"manual",s,t,EMPTY),t.bytes(),EMPTY);check(f.reopen().inspect().latest.phase==Phase.SUBMITTED);
    }
    public static void deadlineFinalizationDurable()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open(),t=f.next(s,Phase.AUTO_SUBMITTED,f.context.scope.active().closes);
        f.journal.apply(f.proof(Action.DEADLINE_FINALIZE,"deadline",s,t,EMPTY),t.bytes(),EMPTY);check(f.reopen().inspect().latest.phase==Phase.AUTO_SUBMITTED);
    }
    public static void finalizeCannotChangeResponses()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open(),changed=f.changed(s,f.payload(),s.committed+1);
        Snapshot t=f.context.create(SESSION,2,Phase.SUBMITTED,s.started,changed.committed,changed.responses);
        Verified proof=f.proof(Action.MANUAL_FINALIZE,"bad",s,t,EMPTY);reject(()->f.journal.apply(proof,t.bytes(),EMPTY));
    }
    public static void terminalSameProofRecoveryRetainsEvidence()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open(),t=f.next(s,Phase.AUTO_SUBMITTED,f.context.scope.active().closes);
        f.journal.apply(f.proof(Action.DEADLINE_FINALIZE,"auto",s,t,EMPTY),t.bytes(),EMPTY);
        f.reopen().apply(f.proof(Action.RECOVER,"recover",t,t,EMPTY),t.bytes(),EMPTY);
        View v=f.reopen().inspect();check(v.evidenceCount==3&&v.latest.digest.equals(t.digest));
    }
    public static void oldOpenReplayAfterTerminalNeverReopens()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.blank();Verified p=f.proof(Action.OPEN,"open",null,s,EMPTY);f.journal.apply(p,s.bytes(),EMPTY);
        Snapshot t=f.next(s,Phase.SUBMITTED,s.committed+1);f.journal.apply(f.proof(Action.MANUAL_FINALIZE,"final",s,t,EMPTY),t.bytes(),EMPTY);
        check(f.reopen().apply(p,s.bytes(),EMPTY)==Outcome.ALREADY_RECORDED&&f.reopen().inspect().latest.phase==Phase.SUBMITTED);
    }
    public static void freshRecoveryCannotOverrideExistingTerminal()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open(),t=f.next(s,Phase.SUBMITTED,s.committed+1);
        f.journal.apply(f.proof(Action.MANUAL_FINALIZE,"final",s,t,EMPTY),t.bytes(),EMPTY);
        Snapshot newer=f.context.create(SESSION,3,Phase.IN_PROGRESS,s.started,t.committed+1,s.responses);
        Verified fresh=f.proof(Action.RECOVER,"fresh",null,newer,EMPTY);reject(()->f.reopen().apply(fresh,newer.bytes(),EMPTY));
    }
    public static void freshTerminalRecoveryDurable()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.context.create(SESSION,5,Phase.AUTO_SUBMITTED,f.start,f.context.scope.active().closes,f.context.blank());
        f.journal.apply(f.proof(Action.RECOVER,"fresh",null,s,EMPTY),s.bytes(),EMPTY);check(f.reopen().inspect().latest.phase==Phase.AUTO_SUBMITTED);
    }
    public static void higherRecoveryCannotRollBackResponse()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.save(f.open());Snapshot t=f.context.create(SESSION,s.revision+2,Phase.IN_PROGRESS,s.started,s.committed+10,f.context.blank());
        Verified proof=f.proof(Action.RECOVER,"bad",s,t,EMPTY);reject(()->f.journal.apply(proof,t.bytes(),EMPTY));
    }
    public static void higherRecoveryPreservesAndAdvances()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.save(f.open());Snapshot t=f.context.create(SESSION,s.revision+2,Phase.IN_PROGRESS,s.started,s.committed+10,s.responses);
        f.journal.apply(f.proof(Action.RECOVER,"advance",s,t,EMPTY),t.bytes(),EMPTY);check(f.reopen().inspect().latest.revision==t.revision);
    }
    public static void preCommitFaultLeavesNoOpen()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.blank();Verified p=f.proof(Action.OPEN,"open",null,s,EMPTY);
        reject(()->f.journal.apply(p,s.bytes(),EMPTY,Fault.BEFORE_ATOMIC_MOVE));check(f.reopen().inspect().latest==null);
        check(f.reopen().apply(p,s.bytes(),EMPTY)==Outcome.APPLIED);
    }
    public static void preCommitFaultPreservesExactPriorBytes()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open();byte[] original=Files.readAllBytes(f.state()),p=f.payload();Snapshot t=f.changed(s,p,s.committed+1);
        Verified proof=f.proof(Action.SAVE_RESPONSE,"save",s,t,p);reject(()->f.journal.apply(proof,t.bytes(),p,Fault.BEFORE_ATOMIC_MOVE));
        check(Arrays.equals(original,Files.readAllBytes(f.state()))&&f.reopen().inspect().latest.digest.equals(s.digest));
    }
    public static void postCommitAmbiguityIdempotentOnRestart()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open();byte[] p=f.payload();Snapshot t=f.changed(s,p,s.committed+1);Verified proof=f.proof(Action.SAVE_RESPONSE,"save",s,t,p);
        reject(()->f.journal.apply(proof,t.bytes(),p,Fault.AFTER_ATOMIC_MOVE));check(f.reopen().inspect().latest.digest.equals(t.digest));
        check(f.reopen().apply(proof,t.bytes(),p)==Outcome.ALREADY_RECORDED);
    }
    public static void orphanStageNeverInterpretedAsCommit()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open();Path orphan=f.dir.resolve("synthetic_pending_interrupted.bin");orphan.toFile().deleteOnExit();
        Files.write(orphan,new byte[]{1,2,3});check(f.reopen().inspect().latest.digest.equals(s.digest));
    }
    public static void corruptPersistedJournalFailsClosed()throws Exception{
        Fixture f=new Fixture();f.open();byte[] bytes=Files.readAllBytes(f.state());bytes[bytes.length/2]^=1;Files.write(f.state(),bytes);
        reject(()->f.reopen().inspect());
    }
    public static void persistentlyTamperedSignatureFailsEvenRehashed()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.blank();Verified proof=f.proof(Action.OPEN,"open",null,s,EMPTY);f.journal.apply(proof,s.bytes(),EMPTY);
        byte[] body;try(DataInputStream d=new DataInputStream(new ByteArrayInputStream(Files.readAllBytes(f.state())))){body=bytes(d,MAX_FILE-68);}
        byte[] sig=proof.signature();int found=-1;outer:for(int i=0;i<=body.length-sig.length;i++){for(int j=0;j<sig.length;j++)if(body[i+j]!=sig[j])continue outer;found=i;break;}
        check(found>=0);body[found]^=1;byte[] rewritten=encode(d->{bytes(d,body,MAX_FILE-68);text(d,sha(body));});Files.write(f.state(),rewritten);
        reject(()->f.reopen().inspect());
    }
    public static void journalContextCannotBeSwapped()throws Exception{
        Fixture f=new Fixture();f.open();var other=new JeeSundayStagedReceiptJournal(f.dir,main("synthetic_other"),pins());reject(()->other.inspect());
    }
    public static void noSecondPaperContamination()throws Exception{
        Fixture f=new Fixture(adv(1));Snapshot s=f.open();var other=new JeeSundayStagedReceiptJournal(f.dir,adv(2),pins());reject(()->other.inspect());check(f.reopen().inspect().latest.digest.equals(s.digest));
    }
    public static void lateSignedCommitEvidenceNotEditablePermit()throws Exception{
        Fixture f=new Fixture();Snapshot s=f.open();byte[] p=f.payload();Snapshot t=f.changed(s,p,s.committed+1);
        Verified proof=f.proofAt(Action.SAVE_RESPONSE,"late",s,t,p,f.context.scope.active().closes+1);
        check(!proof.beforeDeadlineAtObservation&&f.journal.apply(proof,t.bytes(),p)==Outcome.APPLIED);
        check(f.reopen().inspect().latest.digest.equals(t.digest)); // evidence, not permission
    }
    public static void main(String[] args)throws Exception{
        if(args.length==2&&args[0].equals("restart-write")){
            Fixture f=new Fixture(main("synthetic_profile"),Paths.get(args[1]),false);
            check(f.journal.inspect().latest==null);Snapshot s=f.save(f.open());
            System.out.println("PUBLIC_KEY="+Base64.getEncoder().encodeToString(KEY.getPublic().getEncoded()));
            System.out.println("DIGEST="+s.digest);return;
        }
        if(args.length==4&&args[0].equals("restart-read")){
            PublicKey pub=KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(args[2])));
            View v=new JeeSundayStagedReceiptJournal(Paths.get(args[1]),main("synthetic_profile"),Collections.singletonMap(KEY_ID,pub)).inspect();
            check(v.evidenceCount==2&&v.latest.digest.equals(args[3]));System.out.println("PROCESS_RESTART_READ_PASS");return;
        }
        if(args.length==1&&args[0].equals("restart-test")){
            Fixture f=new Fixture();Snapshot s=f.save(f.open());
            String java=Paths.get(System.getProperty("java.home"),"bin","java").toString();
            Process child=new ProcessBuilder(java,"-cp",System.getProperty("java.class.path"),JeeSundayStagedReceiptJournalChecks.class.getName(),"restart-read",
                f.dir.toString(),Base64.getEncoder().encodeToString(KEY.getPublic().getEncoded()),s.digest).inheritIO().start();
            check(child.waitFor()==0);return;
        }
        List<Method> tests=new ArrayList<>();for(Method m:JeeSundayStagedReceiptJournalChecks.class.getDeclaredMethods())
            if(Modifier.isPublic(m.getModifiers())&&Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class)tests.add(m);
        tests.sort(Comparator.comparing(Method::getName));for(Method m:tests){m.invoke(null);System.out.println("PASS "+m.getName());}System.out.println("TOTAL "+tests.size()+"/"+tests.size()+" PASS");
    }
}
