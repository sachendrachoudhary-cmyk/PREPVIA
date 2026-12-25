package com.example.data.repository;

import java.io.*;
import java.math.BigInteger;
import java.security.*;
import java.security.interfaces.RSAPublicKey;
import java.util.*;
import java.util.function.Supplier;
import static com.example.data.repository.JeeSundayPaperContract.*;
import com.example.data.repository.JeeSundayAdmission.Principal;
import com.example.data.repository.JeeSundayAdmission.Auth;

/**
 * Isolated synthetic committed-action receipt protocol. NOT a permission token, live service,
 * publication, real attempt, or durable storage. The server must independently authenticate,
 * authorize, validate payload, atomically commit and bind a canonical durable snapshot.
 * This class can only verify synthetic harness input; it never signs or performs a mutation.
 */
public final class JeeSundayActionAuthority {
    private static final String REQUEST="PREPVIA-JEE-ACTION-REQUEST-V1",
        RECEIPT="PREPVIA-JEE-ACTION-COMMIT-RECEIPT-V1", PAYLOAD="PREPVIA-JEE-ACTION-PAYLOAD-V1";
    private static final String ZERO="0000000000000000000000000000000000000000000000000000000000000000";
    private static final long MAX_ROUND_TRIP=10_000, MAX_LIFETIME=30_000;
    public enum Action { OPEN, RECOVER, SAVE_RESPONSE, MANUAL_FINALIZE, DEADLINE_FINALIZE }
    public enum Phase { NONE, IN_PROGRESS, SUBMITTED, AUTO_SUBMITTED }
    public enum Decision { AUTH_REQUIRED, SCOPE_BLOCKED, AUTHORITY_UNAVAILABLE, DENIED, CLOCK_UNCERTAIN,
        WINDOW_UNCERTAIN, VERIFIED_SYNTHETIC_COMMIT }
    private static void require(boolean yes,String message){if(!yes)throw new IllegalArgumentException(message);}
    private static boolean synthetic(String s){return s!=null&&s.matches("synthetic_[A-Za-z0-9_.-]{1,150}");}
    private static String id(String s){require(s!=null&&s.matches("[A-Za-z0-9._:@-]{1,160}"),"Invalid identity");return s;}
    private static String shaField(String s){require(s!=null&&s.matches("[0-9a-f]{64}"),"Invalid digest");return s;}
    private static boolean principal(Principal p){
        return p!=null&&p.auth==Auth.ONLINE_ACTIVE&&synthetic(p.uid)&&synthetic(p.sessionId)&&synthetic(p.profileId);
    }
    private static boolean same(Principal a,Principal b){
        return principal(a)&&principal(b)&&a.uid.equals(b.uid)&&a.sessionId.equals(b.sessionId)&&
            a.profileId.equals(b.profileId)&&Objects.equals(a.targetExam,b.targetExam);
    }
    private static boolean terminal(Phase p){return p==Phase.SUBMITTED||p==Phase.AUTO_SUBMITTED;}
    private interface Encoder{void write(DataOutputStream d)throws IOException;}
    private static byte[] encoded(Encoder e){
        try{ByteArrayOutputStream out=new ByteArrayOutputStream();try(DataOutputStream d=new DataOutputStream(out)){e.write(d);}return out.toByteArray();}
        catch(IOException ex){throw new IllegalStateException("Canonical encoding unavailable",ex);}
    }
    private static String sha(byte[] bytes){try{
        byte[] digest=MessageDigest.getInstance("SHA-256").digest(bytes);StringBuilder h=new StringBuilder();
        for(byte b:digest)h.append(String.format(Locale.ROOT,"%02x",b&255));return h.toString();
    }catch(NoSuchAlgorithmException ex){throw new IllegalStateException("SHA-256 unavailable",ex);}}
    private static String payload(Action action,byte[] value){
        require(value!=null&&value.length<=65_536,"Invalid payload bound");
        require(action==Action.SAVE_RESPONSE?value.length>0:value.length==0,"Unexpected payload shape");
        byte[] copy=value.clone();
        return sha(encoded(d->{d.writeUTF(PAYLOAD);d.writeUTF(action.name());d.writeInt(copy.length);d.write(copy);}));
    }
    public static final class Sample {
        public final String epoch;
        public final long elapsed;
        public Sample(String epoch,long elapsed){
            require(synthetic(epoch)&&elapsed>=0,"Invalid synthetic clock sample");this.epoch=epoch;this.elapsed=elapsed;
        }
    }
    public static final class PaperBinding {
        public final String assessment,slot,sha256,syllabus,policy;
        public final int number,year,syllabusRevision;
        public final long opens,closes,release;
        private PaperBinding(JeeFrozenPaperV2 p,Slot s){
            assessment=id(p.assessmentId);slot=id(p.slotId);sha256=shaField(p.sha256);
            syllabus=shaField(p.syllabusSha256);policy=id(p.policyId);number=p.paperNumber;
            year=p.syllabusYear;syllabusRevision=p.syllabusRevision;
            opens=s.opens.toEpochMilli();closes=s.closes.toEpochMilli();release=s.results.toEpochMilli();
            require(opens>=0&&opens<closes&&closes<release,"Invalid slot");
        }
        private void encode(DataOutputStream d)throws IOException{
            d.writeUTF(assessment);d.writeUTF(slot);d.writeUTF(sha256);d.writeUTF(syllabus);d.writeUTF(policy);
            d.writeInt(number);d.writeInt(year);d.writeInt(syllabusRevision);
            d.writeLong(opens);d.writeLong(closes);d.writeLong(release);
        }
    }
    public static final class Scope {
        public final String exam;
        public final int selected;
        public final List<PaperBinding> papers;
        private Scope(String exam,int selected,List<PaperBinding> papers){
            this.exam=exam;this.selected=selected;this.papers=Collections.unmodifiableList(new ArrayList<>(papers));
        }
        public PaperBinding active(){return papers.get(selected-1);}
    }
    private static PaperBinding paper(String scope,int number,JeeFrozenPaperV2 p,Slot slot,String expectedId,String expectedSha){
        require(p!=null&&slot!=null&&synthetic(p.assessmentId)&&number==slot.paperNumber&&slot.exam.name().equals(scope)&&
            p.slotId.equals(slot.id())&&p.opens.equals(slot.opens)&&p.closes.equals(slot.closes)&&p.results.equals(slot.results),"Wrong synthetic paper/slot");
        JeeSundayStudentPresentation.previewSynthetic(scope,number,expectedId,expectedSha,p);
        return new PaperBinding(p,slot);
    }
    static Scope scopeSynthetic(String exam,int selected,JeeFrozenPaperV2 first,Slot slot1,String id1,String sha1,
                                JeeFrozenPaperV2 second,Slot slot2,String id2,String sha2){
        require("JEE_MAIN".equals(exam)||"JEE_ADVANCED".equals(exam),"Exact JEE scope required");
        boolean adv="JEE_ADVANCED".equals(exam);require(selected>=1&&selected<=(adv?2:1),"Invalid selected paper");
        PaperBinding a=paper(exam,1,first,slot1,id1,sha1);
        if(!adv){require(second==null&&slot2==null&&id2==null&&sha2==null,"Unexpected second paper");return new Scope(exam,selected,Collections.singletonList(a));}
        PaperBinding b=paper(exam,2,second,slot2,id2,sha2);
        JeeFrozenPaperV2.requireAdvancedPair(first,second);return new Scope(exam,selected,Arrays.asList(a,b));
    }
    /** Canonical command hash remains stable across fresh nonce retries. No payload bytes retained. */
    public static final class Command {
        public final Scope scope;
        public final Action action;
        public final String uid,authSession,profile,operationId,sessionId,knownSnapshotDigest,payloadDigest,requestDigest;
        public final long knownRevision;
        public final Phase knownPhase;
        private Command(Scope scope,Principal p,Action action,String operationId,String sessionId,long revision,
                        Phase phase,String digest,byte[] payload){
            require(scope!=null&&principal(p)&&scope.exam.equals(p.targetExam),"Exact synthetic owner required");
            require(action!=null&&synthetic(operationId)&&phase!=null&&revision>=0,"Invalid command");
            this.scope=scope;this.action=action;uid=p.uid;authSession=p.sessionId;profile=p.profileId;
            this.operationId=operationId;this.sessionId=Objects.requireNonNull(sessionId);
            knownRevision=revision;knownPhase=phase;knownSnapshotDigest=shaField(digest);
            require((revision==0)==(phase==Phase.NONE)&&(revision==0)==ZERO.equals(knownSnapshotDigest),"Invalid known revision/state");
            if(action==Action.OPEN)require(sessionId.isEmpty()&&revision==0,"Open requires unassigned session");
            else {
                require(synthetic(sessionId),"Existing synthetic session required");
                if(action!=Action.RECOVER)require(revision>0&&revision<Long.MAX_VALUE&&phase==Phase.IN_PROGRESS,"Mutation requires editable known revision");
            }
            payloadDigest=payload(action,payload);requestDigest=sha(canonical());
        }
        public byte[] canonical(){return encoded(d->{
            d.writeUTF(REQUEST);d.writeUTF(scope.exam);d.writeInt(scope.selected);
            d.writeUTF(uid);d.writeUTF(authSession);d.writeUTF(profile);d.writeUTF(operationId);
            d.writeUTF(action.name());d.writeUTF(sessionId);d.writeLong(knownRevision);
            d.writeUTF(knownPhase.name());d.writeUTF(knownSnapshotDigest);d.writeUTF(payloadDigest);
            d.writeInt(scope.papers.size());for(PaperBinding p:scope.papers)p.encode(d);
        });}
        private boolean owns(Principal p){return principal(p)&&scope.exam.equals(p.targetExam)&&uid.equals(p.uid)&&authSession.equals(p.sessionId)&&profile.equals(p.profileId);}
    }
    static Command commandSynthetic(Scope scope,Principal principal,Action action,String operationId,String sessionId,
                                   long knownRevision,Phase phase,String knownDigest,byte[] payload){
        return new Command(scope,principal,action,operationId,sessionId,knownRevision,phase,knownDigest,payload);
    }
    /** Authoritative post-commit wire payload. No client signer and no raw snapshot in receipt. */
    public static final class Receipt {
        public final String keyId,nonce,requestDigest,sessionId,snapshotDigest;
        public final Phase phase;
        public final long revision,committedAt,serverTime,expiresAt;
        public final boolean accountAuthorized,papersEligible,paperPredecessorSatisfied;
        public Receipt(String keyId,String nonce,String requestDigest,String sessionId,String snapshotDigest,
                       Phase phase,long revision,long committedAt,long serverTime,long expiresAt,
                       boolean accountAuthorized,boolean papersEligible,boolean paperPredecessorSatisfied){
            this.keyId=id(keyId);this.nonce=shaField(nonce);this.requestDigest=shaField(requestDigest);
            this.sessionId=id(sessionId);this.snapshotDigest=shaField(snapshotDigest);this.phase=Objects.requireNonNull(phase);
            this.revision=revision;this.committedAt=committedAt;this.serverTime=serverTime;this.expiresAt=expiresAt;
            this.accountAuthorized=accountAuthorized;this.papersEligible=papersEligible;this.paperPredecessorSatisfied=paperPredecessorSatisfied;
        }
        public byte[] canonical(){return encoded(d->{
            d.writeUTF(RECEIPT);d.writeUTF(keyId);d.writeUTF(nonce);d.writeUTF(requestDigest);d.writeUTF(sessionId);d.writeUTF(snapshotDigest);
            d.writeUTF(phase.name());d.writeLong(revision);d.writeLong(committedAt);d.writeLong(serverTime);d.writeLong(expiresAt);
            d.writeBoolean(accountAuthorized);d.writeBoolean(papersEligible);d.writeBoolean(paperPredecessorSatisfied);
        });}
    }
    private final Map<String,RSAPublicKey> pins;
    private final Supplier<Sample> clock;
    private final SecureRandom random=new SecureRandom();
    /** Candidate configuration only; empty key set is deny. No production pin or clock adapter supplied. */
    public JeeSundayActionAuthority(Map<String,PublicKey> pins,Supplier<Sample> clock){
        Map<String,RSAPublicKey> copy=new HashMap<>();
        for(var e:Objects.requireNonNull(pins).entrySet()){
            require(synthetic(e.getKey())&&e.getValue() instanceof RSAPublicKey,"Synthetic RSA pin required");
            RSAPublicKey key=(RSAPublicKey)e.getValue();
            require(key.getModulus().bitLength()>=2048&&key.getModulus().bitLength()<=4096&&
                BigInteger.valueOf(65537).equals(key.getPublicExponent()),"Invalid RSA pin");
            copy.put(e.getKey(),key);
        }
        this.pins=Collections.unmodifiableMap(copy);this.clock=Objects.requireNonNull(clock);
    }
    public static final class Challenge {
        public final String nonce;
        public final Command command;
        private final Principal principal;
        private final Sample started;
        private final JeeSundayActionAuthority owner;
        private boolean consumed;
        private Challenge(String nonce,Command command,Principal principal,Sample started,JeeSundayActionAuthority owner){
            this.nonce=nonce;this.command=command;this.principal=principal;this.started=started;this.owner=owner;
        }
    }
    public static final class Begin {
        // Non-null blocked decision, or a single in-memory challenge.
        public final Decision blocked;
        public final Challenge challenge;
        private Begin(Decision blocked,Challenge challenge){this.blocked=blocked;this.challenge=challenge;}
    }
    private Sample readClock(){try{return clock.get();}catch(RuntimeException e){return null;}}
    public Begin begin(Command command,Principal principal){
        if(!principal(principal))return new Begin(Decision.AUTH_REQUIRED,null);
        if(command==null||!command.owns(principal))return new Begin(Decision.SCOPE_BLOCKED,null);
        if(pins.isEmpty())return new Begin(Decision.AUTHORITY_UNAVAILABLE,null);
        Sample s=readClock();if(s==null)return new Begin(Decision.CLOCK_UNCERTAIN,null);
        byte[] nonce=new byte[32];random.nextBytes(nonce);StringBuilder h=new StringBuilder();
        for(byte b:nonce)h.append(String.format(Locale.ROOT,"%02x",b&255));
        return new Begin(null,new Challenge(h.toString(),command,principal,s,this));
    }
    /** A synthetic attestation of an already committed action, NOT a reusable permit.
     * The snapshot itself has not been validated here. Future durable integration must verify bytes,
     * persist atomically, revalidate server state on recovery and avoid applying stale proofs. */
    public static final class Verified {
        public final Command command;
        public final Receipt receipt;
        public final long observationLower,observationUpper;
        public final boolean beforeDeadlineAtObservation;
        private final byte[] signature;
        private Verified(Command command,Receipt receipt,long lower,long upper,byte[] signature){
            this.command=command;this.receipt=receipt;observationLower=lower;observationUpper=upper;
            beforeDeadlineAtObservation=receipt.phase==Phase.IN_PROGRESS&&upper<command.scope.active().closes;
            this.signature=signature.clone();
        }
        public byte[] signature(){return signature.clone();}
    }
    public static final class Verification {
        public final Decision decision;
        public final Verified verified;
        private Verification(Decision d,Verified v){decision=d;verified=v;}
    }
    private static Verification deny(Decision d){return new Verification(d,null);}
    private static boolean transition(Command c,Receipt r){
        if(r.phase==Phase.NONE||r.revision<=0||ZERO.equals(r.snapshotDigest)||!synthetic(r.sessionId))return false;
        PaperBinding p=c.scope.active();
        if(r.committedAt<p.opens||r.committedAt>r.serverTime)return false;
        if(r.phase==Phase.AUTO_SUBMITTED?r.committedAt<p.closes:r.committedAt>=p.closes)return false;
        if(c.action==Action.OPEN)return r.revision==1&&r.phase==Phase.IN_PROGRESS;
        if(!r.sessionId.equals(c.sessionId))return false;
        if(c.action==Action.RECOVER){
            if(r.revision<c.knownRevision)return false;
            if(r.revision==c.knownRevision)return r.phase==c.knownPhase&&r.snapshotDigest.equals(c.knownSnapshotDigest);
            return !terminal(c.knownPhase)&&!r.snapshotDigest.equals(c.knownSnapshotDigest);
        }
        if(c.knownRevision==Long.MAX_VALUE||r.revision!=c.knownRevision+1||r.snapshotDigest.equals(c.knownSnapshotDigest))return false;
        return (c.action==Action.SAVE_RESPONSE&&r.phase==Phase.IN_PROGRESS)||
               (c.action==Action.MANUAL_FINALIZE&&r.phase==Phase.SUBMITTED)||
               (c.action==Action.DEADLINE_FINALIZE&&r.phase==Phase.AUTO_SUBMITTED);
    }
    public Verification verify(Challenge challenge,Principal current,Receipt receipt,byte[] signature){
        if(challenge==null||challenge.owner!=this)return deny(Decision.DENIED);
        synchronized(challenge){if(challenge.consumed)return deny(Decision.DENIED);challenge.consumed=true;}
        if(!principal(current))return deny(Decision.AUTH_REQUIRED);
        if(!same(challenge.principal,current)||!challenge.command.owns(current))return deny(Decision.SCOPE_BLOCKED);
        if(receipt==null||signature==null)return deny(Decision.AUTHORITY_UNAVAILABLE);
        Command c=challenge.command;RSAPublicKey key=pins.get(receipt.keyId);
        if(key==null||signature.length!=(key.getModulus().bitLength()+7)/8||
           !challenge.nonce.equals(receipt.nonce)||!c.requestDigest.equals(receipt.requestDigest)||
           !receipt.accountAuthorized||!receipt.papersEligible||!receipt.paperPredecessorSatisfied)return deny(Decision.DENIED);
        byte[] sig=signature.clone();
        try{Signature verifier=Signature.getInstance("SHA256withRSA");verifier.initVerify(key);verifier.update(receipt.canonical());
            if(!verifier.verify(sig))return deny(Decision.DENIED);
        }catch(GeneralSecurityException e){return deny(Decision.DENIED);}
        Sample end=readClock();if(end==null||!challenge.started.epoch.equals(end.epoch)||end.elapsed<challenge.started.elapsed)return deny(Decision.CLOCK_UNCERTAIN);
        long elapsed=end.elapsed-challenge.started.elapsed;
        if(elapsed>MAX_ROUND_TRIP||receipt.serverTime<0||receipt.expiresAt<=receipt.serverTime||
           receipt.expiresAt-receipt.serverTime>MAX_LIFETIME||receipt.serverTime>Long.MAX_VALUE-elapsed)
            return deny(Decision.CLOCK_UNCERTAIN);
        long upper=receipt.serverTime+elapsed;
        if(upper>=receipt.expiresAt)return deny(Decision.CLOCK_UNCERTAIN);
        if(!transition(c,receipt))return deny(Decision.DENIED);
        // For recovery, a still-open snapshot near or past the deadline cannot restore editing.
        if(c.action==Action.RECOVER&&receipt.phase==Phase.IN_PROGRESS&&upper>=c.scope.active().closes)
            return deny(Decision.WINDOW_UNCERTAIN);
        return new Verification(Decision.VERIFIED_SYNTHETIC_COMMIT,new Verified(c,receipt,receipt.serverTime,upper,sig));
    }
}
