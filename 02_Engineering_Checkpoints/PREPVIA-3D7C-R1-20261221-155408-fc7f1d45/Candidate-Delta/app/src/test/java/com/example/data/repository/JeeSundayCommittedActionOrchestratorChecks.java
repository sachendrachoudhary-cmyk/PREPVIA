package com.example.data.repository;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.lang.reflect.*;
import static com.example.data.repository.JeeSundayActionAuthority.*;
import static com.example.data.repository.JeeSundayPaperContract.*;
import static com.example.data.repository.JeeSundayCanonicalSnapshot.*;
import static com.example.data.repository.JeeSundayCommittedActionOrchestrator.*;
import com.example.data.repository.JeeSundayAdmission.Principal;
import com.example.data.repository.JeeSundayAdmission.Auth;

public final class JeeSundayCommittedActionOrchestratorChecks {
    private static final LocalDate DATE=LocalDate.of(2026,12,27);
    private static final String KID="synthetic_orchestration_key", SESSION="synthetic_orchestrated_session", EPOCH="synthetic_clock";
    private static final KeyPair KEY=key();
    private static KeyPair key(){try{KeyPairGenerator g=KeyPairGenerator.getInstance("RSA");g.initialize(2048);return g.generateKeyPair();}catch(GeneralSecurityException e){throw new AssertionError(e);}}
    private static Map<String,PublicKey> pins(){return Collections.singletonMap(KID,KEY.getPublic());}
    private static byte[] sign(Receipt r){try{Signature s=Signature.getInstance("SHA256withRSA");s.initSign(KEY.getPrivate());s.update(r.canonical());return s.sign();}catch(GeneralSecurityException e){throw new AssertionError(e);}}
    private static void check(boolean yes){if(!yes)throw new AssertionError("Check failed");}
    private static void is(Status got,Status expected){if(got!=expected)throw new AssertionError("Expected "+expected+" but got "+got);}
    private static Principal owner(String exam,String profile,Auth auth){return new Principal("synthetic_uid","synthetic_auth_session",profile,exam,auth);}
    private static Context main(String profile){
        var p=JeeSundayStudentPresentationChecks.mainPaper();
        return new Context(owner("JEE_MAIN",profile,Auth.ONLINE_ACTIVE),1,p,mainSlot(DATE),p.assessmentId,p.sha256,null,null,null,null);
    }
    private static Context adv(int selected){
        var a=JeeSundayAdvancedJourneyChecks.p1();var b=JeeSundayAdvancedJourneyChecks.p2();var slots=advancedSlots(DATE,Duration.ofMinutes(270));
        return new Context(owner("JEE_ADVANCED","synthetic_profile",Auth.ONLINE_ACTIVE),selected,a,slots.get(0),a.assessmentId,a.sha256,b,slots.get(1),b.assessmentId,b.sha256);
    }
    /** Synthetic external server only, ephemeral fixture key. Deliberately disconnected from production. */
    private static final class Server implements Gateway {
        final Context context;Snapshot committed;
        final Map<String,Snapshot> snapshots=new HashMap<>();final Map<String,String> digests=new HashMap<>();
        final List<Request> requests=new ArrayList<>();
        long sampleOverride=-1;int writes;
        boolean timeoutOnce,nullOnce,tamperSigOnce,tamperSnapshotOnce,unknownKeyOnce,wrongRequestOnce;
        Runnable afterExchange;
        Server(Context context){this.context=context;}
        @Override public synchronized Reply exchange(Request r)throws IOException{
            Command c=r.command;context.requireOwner(c);requests.add(r);
            Snapshot s=snapshots.get(c.operationId);
            if(s!=null){if(!digests.get(c.operationId).equals(c.requestDigest))throw new IOException("Synthetic operation conflict");}
            else{
                if(c.action==Action.OPEN){
                    if(committed!=null)throw new IOException("Synthetic scope already bound");
                    long t=context.scope.active().opens+1000;
                    s=context.create(SESSION,1,Phase.IN_PROGRESS,t,t,context.blank());committed=s;writes++;
                }else{
                    if(committed==null||!committed.session.equals(c.sessionId))throw new IOException("Unknown synthetic session");
                    Snapshot prior=committed;
                    if(c.action==Action.RECOVER){
                        if(c.knownRevision>prior.revision)throw new IOException("Ahead of server");
                        s=prior;
                    }else{
                        if(prior.revision!=c.knownRevision||!prior.digest.equals(c.knownSnapshotDigest)||prior.phase!=Phase.IN_PROGRESS)
                            throw new IOException("Synthetic stale command");
                        long t=c.action==Action.DEADLINE_FINALIZE?context.scope.active().closes:prior.committed+1;
                        Phase p=c.action==Action.SAVE_RESPONSE?Phase.IN_PROGRESS:c.action==Action.MANUAL_FINALIZE?Phase.SUBMITTED:Phase.AUTO_SUBMITTED;
                        List<Answer> rows=new ArrayList<>(prior.responses);
                        if(c.action==Action.SAVE_RESPONSE){Answer answer=context.decodePayload(r.payload(),t);rows.set(context.index(answer.question),answer);}
                        s=context.create(SESSION,prior.revision+1,p,prior.started,t,rows);committed=s;writes++;
                    }
                }
                snapshots.put(c.operationId,s);digests.put(c.operationId,c.requestDigest);
            }
            long time=Math.max(s.committed+1,sampleOverride);
            Receipt receipt=new Receipt(unknownKeyOnce?"synthetic_unknown_key":KID,r.nonce,wrongRequestOnce?ZERO:c.requestDigest,s.session,s.digest,
                s.phase,s.revision,s.committed,time,time+30000,true,true,true);
            unknownKeyOnce=false;wrongRequestOnce=false;
            byte[] sig=sign(receipt),bytes=s.bytes();
            if(tamperSigOnce){sig[0]^=1;tamperSigOnce=false;}
            if(tamperSnapshotOnce){bytes[bytes.length-1]^=1;tamperSnapshotOnce=false;}
            if(afterExchange!=null){Runnable hook=afterExchange;afterExchange=null;hook.run();}
            if(timeoutOnce){timeoutOnce=false;throw new IOException("Synthetic timeout following commit");}
            if(nullOnce){nullOnce=false;return null;}
            return new Reply(receipt,sig,bytes);
        }
    }
    private static final class Fixture {
        final Context context;final Path dir;final Server server;
        final AtomicReference<Principal> principal;
        final AtomicReference<Sample> clock=new AtomicReference<>(new Sample(EPOCH,1000));
        final AtomicReference<JeeSundayStagedReceiptJournal.Fault> fault=new AtomicReference<>(JeeSundayStagedReceiptJournal.Fault.NONE);
        final JeeSundayCommittedActionOrchestrator orch;
        final String question,type,value;
        Fixture()throws IOException{this(main("synthetic_profile"));}
        Fixture(Context context)throws IOException{
            this(context,Files.createTempDirectory("synthetic_orchestration_"),true);
        }
        Fixture(Context context,Path directory,boolean cleanup)throws IOException{
            this.context=context;dir=directory;
            if(cleanup){dir.toFile().deleteOnExit();dir.resolve("committed-evidence.bin").toFile().deleteOnExit();dir.resolve("committed-evidence.lock").toFile().deleteOnExit();}
            principal=new AtomicReference<>(context.owner);server=new Server(context);orch=make(dir,server,pins());
            var q=context.questions.stream().filter(x->x.kind==Kind.SINGLE_CHOICE||x.kind==Kind.MULTIPLE_CHOICE).findFirst().orElseThrow();
            var v=JeeTypedResponse.choices(q,Collections.singletonList(q.options.get(0).id));question=q.id;type=v.type.name();value=v.value;
        }
        JeeSundayCommittedActionOrchestrator make(Path path,Gateway gateway,Map<String,PublicKey> keys)throws IOException{
            return new JeeSundayCommittedActionOrchestrator(context,path,keys,clock::get,principal::get,gateway,
                ()->fault.getAndSet(JeeSundayStagedReceiptJournal.Fault.NONE));
        }
        JeeSundayStagedReceiptJournal.View view()throws IOException{return new JeeSundayStagedReceiptJournal(dir,context,pins()).inspect();}
        Status save(){return orch.save(question,type,value);}
        void opened(){is(orch.open(),Status.EVIDENCE_RECORDED);}
        void sameRetry(){
            int n=server.requests.size();check(n>=2);Request a=server.requests.get(n-2),b=server.requests.get(n-1);
            check(a.command.operationId.equals(b.command.operationId)&&a.command.requestDigest.equals(b.command.requestDigest)
                &&!a.nonce.equals(b.nonce)&&Arrays.equals(a.payload(),b.payload()));
        }
        Path newDir()throws IOException{Path p=Files.createTempDirectory("synthetic_orchestration_recovery_");p.toFile().deleteOnExit();
            p.resolve("committed-evidence.bin").toFile().deleteOnExit();p.resolve("committed-evidence.lock").toFile().deleteOnExit();return p;}
    }
    public static void noGatewayFailsClosed()throws Exception{
        Fixture f=new Fixture();var x=f.make(f.dir,null,pins());is(x.open(),Status.AUTHORITY_UNAVAILABLE);is(x.retry(),Status.NO_PENDING);check(f.view().latest==null);
    }
    public static void emptyPinsNeverExchange()throws Exception{
        Fixture f=new Fixture();var x=f.make(f.dir,f.server,Collections.emptyMap());is(x.open(),Status.AUTHORITY_UNAVAILABLE);check(f.server.requests.isEmpty()&&f.view().latest==null);
    }
    public static void offlineOwnerNeverExchange()throws Exception{
        Fixture f=new Fixture();f.principal.set(null);is(f.orch.open(),Status.AUTH_REQUIRED);check(f.server.requests.isEmpty());
    }
    public static void wrongProfileNeverExchange()throws Exception{
        Fixture f=new Fixture();f.principal.set(owner("JEE_MAIN","synthetic_other",Auth.ONLINE_ACTIVE));is(f.orch.open(),Status.SCOPE_BLOCKED);check(f.server.requests.isEmpty());
    }
    public static void openOnlyRecordsSignedEvidence()throws Exception{
        Fixture f=new Fixture();f.opened();check(f.view().latest.revision==1&&f.view().latest.digest.equals(f.server.committed.digest)&&f.server.writes==1);
        is(f.orch.open(),Status.RECOVERY_REQUIRED);check(f.server.requests.size()==1);
    }
    public static void saveWithoutOpenRequiresRecovery()throws Exception{
        Fixture f=new Fixture();is(f.save(),Status.RECOVERY_REQUIRED);check(f.view().latest==null&&f.server.requests.isEmpty());
    }
    public static void invalidTypedPayloadNeverReachesGateway()throws Exception{
        Fixture f=new Fixture();f.opened();is(f.orch.save(f.question,"BLANK","invalid"),Status.INVALID_INPUT);
        check(f.server.requests.size()==1);is(f.orch.retry(),Status.NO_PENDING);
    }
    public static void saveRecordsExactlyOneTypedResponse()throws Exception{
        Fixture f=new Fixture();f.opened();is(f.save(),Status.EVIDENCE_RECORDED);check(f.view().latest.revision==2&&f.view().latest.digest.equals(f.server.committed.digest)&&f.server.writes==2);
    }
    public static void operationIdsDistinctAcrossActions()throws Exception{
        Fixture f=new Fixture();f.opened();is(f.save(),Status.EVIDENCE_RECORDED);
        check(!f.server.requests.get(0).command.operationId.equals(f.server.requests.get(1).command.operationId));
    }
    public static void noAutomaticMutationAfterNewAdapter()throws Exception{
        Fixture f=new Fixture();f.opened();var next=f.make(f.dir,f.server,pins());is(next.save(f.question,f.type,f.value),Status.RECOVERY_REQUIRED);
        check(f.server.requests.size()==1);
    }
    public static void freshRecoveryAllowsOnlyNewExternalRequest()throws Exception{
        Fixture f=new Fixture();f.opened();var next=f.make(f.dir,f.server,pins());
        is(next.recover(null),Status.EVIDENCE_RECORDED);check(f.server.writes==1);
        is(next.save(f.question,f.type,f.value),Status.EVIDENCE_RECORDED);check(f.server.writes==2&&f.view().latest.revision==2);
    }
    public static void recoveryWrongSessionRejectedBeforeExchange()throws Exception{
        Fixture f=new Fixture();f.opened();is(f.orch.recover("synthetic_foreign"),Status.SCOPE_BLOCKED);check(f.server.requests.size()==1);
    }
    public static void freshRecoveryRequiresExternalSessionId()throws Exception{
        Fixture f=new Fixture();is(f.orch.recover(null),Status.INVALID_INPUT);check(f.server.requests.isEmpty());
    }
    public static void emptyJournalRecoveryUsesExternalSession()throws Exception{
        Fixture f=new Fixture();f.opened();Path dir=f.newDir();var next=f.make(dir,f.server,pins());
        is(next.recover(SESSION),Status.EVIDENCE_RECORDED);var v=new JeeSundayStagedReceiptJournal(dir,f.context,pins()).inspect();
        check(v.latest.digest.equals(f.server.committed.digest)&&f.server.writes==1);
    }
    public static void manualFinalizationTerminalNoReopen()throws Exception{
        Fixture f=new Fixture();f.opened();is(f.orch.manualFinalize(),Status.EVIDENCE_RECORDED);check(f.view().latest.phase==Phase.SUBMITTED);
        is(f.orch.save(f.question,f.type,f.value),Status.TERMINAL_EVIDENCE);is(f.orch.open(),Status.TERMINAL_EVIDENCE);check(f.server.writes==2);
    }
    public static void deadlineFinalizationExternalReceipt()throws Exception{
        Fixture f=new Fixture();f.opened();is(f.orch.deadlineFinalize(),Status.EVIDENCE_RECORDED);
        check(f.view().latest.phase==Phase.AUTO_SUBMITTED&&f.view().latest.committed==f.context.scope.active().closes);
    }
    public static void terminalRecoverySameEvidenceNeverReopens()throws Exception{
        Fixture f=new Fixture();f.opened();is(f.orch.deadlineFinalize(),Status.EVIDENCE_RECORDED);
        var next=f.make(f.dir,f.server,pins());is(next.recover(null),Status.EVIDENCE_RECORDED);
        is(next.save(f.question,f.type,f.value),Status.TERMINAL_EVIDENCE);check(f.view().latest.phase==Phase.AUTO_SUBMITTED&&f.server.writes==2);
    }
    public static void freshTerminalRecoveryStaysTerminal()throws Exception{
        Fixture f=new Fixture();f.opened();is(f.orch.manualFinalize(),Status.EVIDENCE_RECORDED);
        Path dir=f.newDir();var next=f.make(dir,f.server,pins());
        is(next.recover(SESSION),Status.EVIDENCE_RECORDED);is(next.open(),Status.TERMINAL_EVIDENCE);
        check(new JeeSundayStagedReceiptJournal(dir,f.context,pins()).inspect().latest.phase==Phase.SUBMITTED);
    }
    public static void lateOpenEvidenceNeverPermitsNewSaveOrManual()throws Exception{
        Fixture f=new Fixture();f.server.sampleOverride=f.context.scope.active().closes+1;f.opened();
        is(f.save(),Status.WINDOW_UNCERTAIN);is(f.orch.manualFinalize(),Status.WINDOW_UNCERTAIN);check(f.server.requests.size()==1);
        is(f.orch.deadlineFinalize(),Status.EVIDENCE_RECORDED);
    }
    public static void timeoutAfterCommitRetrySameOperationFreshNonce()throws Exception{
        Fixture f=new Fixture();f.server.timeoutOnce=true;is(f.orch.open(),Status.TRANSPORT_UNCERTAIN);check(f.server.writes==1&&f.view().latest==null);
        is(f.orch.open(),Status.RETRY_REQUIRED);is(f.orch.retry(),Status.EVIDENCE_RECORDED);f.sameRetry();check(f.server.writes==1&&f.view().latest.revision==1);
    }
    public static void nullReplyFailsClosedAndExactRetry()throws Exception{
        Fixture f=new Fixture();f.server.nullOnce=true;is(f.orch.open(),Status.TRANSPORT_UNCERTAIN);check(f.view().latest==null);
        is(f.orch.retry(),Status.EVIDENCE_RECORDED);f.sameRetry();check(f.server.writes==1);
    }
    public static void badSignatureNoStageAndFreshRetry()throws Exception{
        Fixture f=new Fixture();f.server.tamperSigOnce=true;is(f.orch.open(),Status.PROOF_REJECTED);check(f.view().latest==null);
        is(f.orch.retry(),Status.EVIDENCE_RECORDED);f.sameRetry();
    }
    public static void badSnapshotNoStageAndFreshRetry()throws Exception{
        Fixture f=new Fixture();f.server.tamperSnapshotOnce=true;is(f.orch.open(),Status.PROOF_REJECTED);check(f.view().latest==null);
        is(f.orch.retry(),Status.EVIDENCE_RECORDED);f.sameRetry();
    }
    public static void unknownSignerDenied()throws Exception{
        Fixture f=new Fixture();f.server.unknownKeyOnce=true;is(f.orch.open(),Status.PROOF_REJECTED);check(f.view().latest==null);
        is(f.orch.retry(),Status.EVIDENCE_RECORDED);
    }
    public static void signedWrongRequestDenied()throws Exception{
        Fixture f=new Fixture();f.server.wrongRequestOnce=true;is(f.orch.open(),Status.PROOF_REJECTED);check(f.view().latest==null);
        is(f.orch.retry(),Status.EVIDENCE_RECORDED);f.sameRetry();
    }
    public static void identityChangeDuringExchangeBlocksStaging()throws Exception{
        Fixture f=new Fixture();f.server.afterExchange=()->f.principal.set(owner("JEE_MAIN","synthetic_other",Auth.ONLINE_ACTIVE));
        is(f.orch.open(),Status.SCOPE_BLOCKED);check(f.view().latest==null&&f.server.writes==1);
        is(f.orch.retry(),Status.SCOPE_BLOCKED);check(f.server.requests.size()==1);
        f.principal.set(f.context.owner);is(f.orch.retry(),Status.EVIDENCE_RECORDED);f.sameRetry();
    }
    public static void principalChangeImmediatelyBeforeStageBlocks()throws Exception{
        Fixture f=new Fixture();AtomicInteger reads=new AtomicInteger();
        var x=new JeeSundayCommittedActionOrchestrator(f.context,f.dir,pins(),f.clock::get,
            ()->reads.incrementAndGet()>=4?null:f.context.owner,f.server);
        is(x.open(),Status.AUTH_REQUIRED);check(f.view().latest==null&&f.server.writes==1);
    }
    public static void missingClockBeforeExchangeNoPending()throws Exception{
        Fixture f=new Fixture();f.clock.set(null);is(f.orch.open(),Status.CLOCK_UNCERTAIN);check(f.server.requests.isEmpty());is(f.orch.retry(),Status.NO_PENDING);
        f.clock.set(new Sample(EPOCH,1000));f.opened();
    }
    public static void clockRollbackAfterCommitNoStage()throws Exception{
        Fixture f=new Fixture();f.server.afterExchange=()->f.clock.set(new Sample(EPOCH,999));
        is(f.orch.open(),Status.CLOCK_UNCERTAIN);check(f.view().latest==null);
        f.clock.set(new Sample(EPOCH,1200));is(f.orch.retry(),Status.EVIDENCE_RECORDED);f.sameRetry();
    }
    public static void excessiveTransportElapsedFailsClosed()throws Exception{
        Fixture f=new Fixture();f.server.afterExchange=()->f.clock.set(new Sample(EPOCH,11001));
        is(f.orch.open(),Status.CLOCK_UNCERTAIN);check(f.view().latest==null);
        f.clock.set(new Sample(EPOCH,12000));is(f.orch.retry(),Status.EVIDENCE_RECORDED);
    }
    public static void recoveryAtDeadlineUncertainDoesNotStage()throws Exception{
        Fixture f=new Fixture();f.opened();var next=f.make(f.dir,f.server,pins());f.server.sampleOverride=f.context.scope.active().closes;
        int count=f.view().evidenceCount;is(next.recover(null),Status.WINDOW_UNCERTAIN);check(f.view().evidenceCount==count);
        is(next.save(f.question,f.type,f.value),Status.RETRY_REQUIRED);
    }
    public static void failureBeforeAtomicCommitRetriesOnce()throws Exception{
        Fixture f=new Fixture();f.fault.set(JeeSundayStagedReceiptJournal.Fault.BEFORE_ATOMIC_MOVE);
        is(f.orch.open(),Status.PERSISTENCE_UNCERTAIN);check(f.view().latest==null);
        is(f.orch.retry(),Status.EVIDENCE_RECORDED);f.sameRetry();check(f.server.writes==1);
    }
    public static void failureAfterAtomicCommitReportsAlreadyRecorded()throws Exception{
        Fixture f=new Fixture();f.fault.set(JeeSundayStagedReceiptJournal.Fault.AFTER_ATOMIC_MOVE);
        is(f.orch.open(),Status.PERSISTENCE_UNCERTAIN);check(f.view().latest.revision==1);
        is(f.orch.retry(),Status.ALREADY_RECORDED);f.sameRetry();check(f.view().evidenceCount==1&&f.server.writes==1);
    }
    public static void saveTimeoutKeepsExactPayloadAndBlocksNewActions()throws Exception{
        Fixture f=new Fixture();f.opened();f.server.timeoutOnce=true;is(f.save(),Status.TRANSPORT_UNCERTAIN);
        is(f.orch.manualFinalize(),Status.RETRY_REQUIRED);check(f.view().latest.revision==1);
        byte[] copy=f.server.requests.get(1).payload();copy[0]^=1;
        is(f.orch.retry(),Status.EVIDENCE_RECORDED);f.sameRetry();check(f.view().latest.revision==2);
    }
    public static void reentrantGatewayNeverCreatesSecondCommand()throws Exception{
        Fixture f=new Fixture();f.server.afterExchange=()->is(f.orch.open(),Status.BUSY);f.opened();check(f.server.requests.size()==1);
    }
    public static void corruptJournalBlocksBeforeExternalRequest()throws Exception{
        Fixture f=new Fixture();f.opened();Path file=f.dir.resolve("committed-evidence.bin");byte[] b=Files.readAllBytes(file);b[b.length/2]^=1;Files.write(file,b);
        is(f.orch.save(f.question,f.type,f.value),Status.PERSISTENCE_UNCERTAIN);check(f.server.requests.size()==1);
    }
    public static void wrongContextJournalCannotExchange()throws Exception{
        Fixture f=new Fixture();f.opened();Context other=main("synthetic_other");Server server=new Server(other);
        var x=new JeeSundayCommittedActionOrchestrator(other,f.dir,pins(),f.clock::get,()->other.owner,server);
        is(x.open(),Status.PERSISTENCE_UNCERTAIN);check(server.requests.isEmpty());
    }
    public static void competingRecoveryCasConflictKeepsNewerEvidence()throws Exception{
        Fixture f=new Fixture();f.opened();var other=f.make(f.dir,f.server,pins());is(other.recover(null),Status.EVIDENCE_RECORDED);
        f.server.afterExchange=()->is(other.recover(null),Status.EVIDENCE_RECORDED);
        is(f.save(),Status.EVIDENCE_CONFLICT);check(f.view().latest.revision==2&&f.view().latest.digest.equals(f.server.committed.digest));
        is(f.orch.deadlineFinalize(),Status.RETRY_REQUIRED);
    }
    public static void oldCommittedRetryAfterNewerEvidenceCannotUnlock()throws Exception{
        Fixture f=new Fixture();f.fault.set(JeeSundayStagedReceiptJournal.Fault.AFTER_ATOMIC_MOVE);
        is(f.orch.open(),Status.PERSISTENCE_UNCERTAIN);
        var other=f.make(f.dir,f.server,pins());is(other.recover(null),Status.EVIDENCE_RECORDED);is(other.save(f.question,f.type,f.value),Status.EVIDENCE_RECORDED);
        is(f.orch.retry(),Status.ALREADY_RECORDED);check(f.view().latest.revision==2);
        is(f.save(),Status.RECOVERY_REQUIRED);
    }
    public static void externalJournalAdvanceRequiresFreshRecovery()throws Exception{
        Fixture f=new Fixture();f.opened();var other=f.make(f.dir,f.server,pins());is(other.recover(null),Status.EVIDENCE_RECORDED);is(other.save(f.question,f.type,f.value),Status.EVIDENCE_RECORDED);
        is(f.save(),Status.RECOVERY_REQUIRED);is(f.orch.recover(null),Status.EVIDENCE_RECORDED);is(f.save(),Status.EVIDENCE_RECORDED);
        check(f.view().latest.revision==3);
    }
    public static void advancedPaperTwoScopeRecordedExactly()throws Exception{
        Fixture f=new Fixture(adv(2));f.opened();is(f.save(),Status.EVIDENCE_RECORDED);
        check(f.server.requests.get(0).command.scope.selected==2&&f.server.requests.get(0).command.scope.papers.size()==2&&f.view().latest.revision==2);
        Context other=adv(1);Server server=new Server(other);var x=new JeeSundayCommittedActionOrchestrator(other,f.dir,pins(),f.clock::get,()->other.owner,server);
        is(x.open(),Status.PERSISTENCE_UNCERTAIN);check(server.requests.isEmpty());
    }
    public static void replyCopiesArraysAndDoesNotExposeSnapshot()throws Exception{
        Fixture f=new Fixture();Gateway bridge=r->{Reply reply=f.server.exchange(r);byte[] x=reply.signature(),y=reply.snapshot();x[0]^=1;y[0]^=1;return reply;};
        var x=f.make(f.dir,bridge,pins());is(x.open(),Status.EVIDENCE_RECORDED);
    }
    public static void noEditPermitOrScoreInStatusSurface()throws Exception{
        for(var m:JeeSundayCommittedActionOrchestrator.class.getDeclaredMethods()){
            if(m.getName().equals("open")||m.getName().equals("recover")||m.getName().equals("save")||m.getName().equals("manualFinalize")||m.getName().equals("deadlineFinalize")||m.getName().equals("retry"))
                check(m.getReturnType()==Status.class);
        }
        Fixture f=new Fixture();f.opened();f.principal.set(null);is(f.save(),Status.AUTH_REQUIRED);check(f.server.writes==1);
    }
    public static void main(String[] args)throws Exception{
        if(args.length==2&&args[0].equals("restart-write")){
            Fixture f=new Fixture(main("synthetic_profile"),Paths.get(args[1]),false);
            check(f.view().latest==null);f.opened();is(f.save(),Status.EVIDENCE_RECORDED);
            System.out.println("PUBLIC_KEY="+Base64.getEncoder().encodeToString(KEY.getPublic().getEncoded()));
            System.out.println("DIGEST="+f.view().latest.digest);return;
        }
        if(args.length==4&&args[0].equals("restart-read")){
            Context c=main("synthetic_profile");Path dir=Paths.get(args[1]);
            PublicKey pub=KeyFactory.getInstance("RSA").generatePublic(new java.security.spec.X509EncodedKeySpec(Base64.getDecoder().decode(args[2])));
            Map<String,PublicKey> keys=Collections.singletonMap(KID,pub);
            var evidence=new JeeSundayStagedReceiptJournal(dir,c,keys).inspect();
            check(evidence.evidenceCount==2&&evidence.latest.revision==2&&evidence.latest.digest.equals(args[3]));
            AtomicInteger calls=new AtomicInteger();
            var adapter=new JeeSundayCommittedActionOrchestrator(c,dir,keys,()->new Sample(EPOCH,1000),()->c.owner,r->{calls.incrementAndGet();throw new IOException("Unexpected call");});
            var q=c.questions.stream().filter(x->x.kind==Kind.SINGLE_CHOICE||x.kind==Kind.MULTIPLE_CHOICE).findFirst().orElseThrow();
            var v=JeeTypedResponse.choices(q,Collections.singletonList(q.options.get(0).id));
            is(adapter.save(q.id,v.type.name(),v.value),Status.RECOVERY_REQUIRED);check(calls.get()==0);
            System.out.println("ORCHESTRATION_PROCESS_RESTART_READ_PASS");return;
        }
        List<Method> tests=new ArrayList<>();for(Method m:JeeSundayCommittedActionOrchestratorChecks.class.getDeclaredMethods())
            if(Modifier.isPublic(m.getModifiers())&&Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class)tests.add(m);
        tests.sort(Comparator.comparing(Method::getName));for(Method m:tests){m.invoke(null);System.out.println("PASS "+m.getName());}
        System.out.println("TOTAL "+tests.size()+"/"+tests.size()+" PASS");
    }
}
