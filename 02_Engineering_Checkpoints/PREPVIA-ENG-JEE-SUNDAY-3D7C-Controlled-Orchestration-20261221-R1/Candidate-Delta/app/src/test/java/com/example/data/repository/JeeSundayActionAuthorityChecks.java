package com.example.data.repository;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.security.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import static com.example.data.repository.JeeSundayActionAuthority.*;
import static com.example.data.repository.JeeSundayPaperContract.*;
import com.example.data.repository.JeeSundayAdmission.Principal;
import com.example.data.repository.JeeSundayAdmission.Auth;

public final class JeeSundayActionAuthorityChecks {
    private static final LocalDate DATE=LocalDate.of(2026,12,27);
    private static final String KID="synthetic_authority_key", SESSION="synthetic_authoritative_session",
        OP="synthetic_operation_1", EPOCH="synthetic_clock_epoch", ZERO=String.format(Locale.ROOT,"%064x",0),
        OLD=String.format(Locale.ROOT,"%064x",1), NEW=String.format(Locale.ROOT,"%064x",2);
    private static final KeyPair KEY=key();
    private static final Map<String,PublicKey> PINS=Collections.singletonMap(KID,KEY.getPublic());
    private static final byte[] EMPTY=new byte[0], PAYLOAD=new byte[]{1,2,3};
    private static KeyPair key(){try{KeyPairGenerator g=KeyPairGenerator.getInstance("RSA");g.initialize(2048);return g.generateKeyPair();}catch(GeneralSecurityException e){throw new AssertionError(e);}}
    private static byte[] sign(Receipt r){try{Signature s=Signature.getInstance("SHA256withRSA");s.initSign(KEY.getPrivate());s.update(r.canonical());return s.sign();}catch(GeneralSecurityException e){throw new AssertionError(e);}}
    private static void check(boolean b){if(!b)throw new AssertionError("Check failed");}
    private static void reject(Runnable r){try{r.run();}catch(IllegalArgumentException expected){return;}throw new AssertionError("Expected rejection");}
    private static void denied(Verification result,Decision d){check(result.decision==d&&result.verified==null);}
    private static Principal owner(String exam){return new Principal("synthetic_uid","synthetic_auth_session","synthetic_profile",exam,Auth.ONLINE_ACTIVE);}
    private static Scope mainScope(){
        var p=JeeSundayStudentPresentationChecks.mainPaper();
        return scopeSynthetic("JEE_MAIN",1,p,mainSlot(DATE),p.assessmentId,p.sha256,null,null,null,null);
    }
    private static Scope advScope(int paper){
        var a=JeeSundayAdvancedJourneyChecks.p1();var b=JeeSundayAdvancedJourneyChecks.p2();
        var slots=advancedSlots(DATE,Duration.ofMinutes(270));
        return scopeSynthetic("JEE_ADVANCED",paper,a,slots.get(0),a.assessmentId,a.sha256,b,slots.get(1),b.assessmentId,b.sha256);
    }
    private static class Fixture {
        final Scope scope;final Principal owner;final Command command;
        final AtomicReference<Sample> clock=new AtomicReference<>(new Sample(EPOCH,1000));
        final JeeSundayActionAuthority authority=new JeeSundayActionAuthority(PINS,clock::get);
        Fixture(Action action){this(mainScope(),action,action==Action.OPEN?0:4,action==Action.OPEN?Phase.NONE:Phase.IN_PROGRESS);}
        Fixture(Scope scope,Action action,long revision,Phase phase){
            this.scope=scope;owner=owner(scope.exam);
            command=commandSynthetic(scope,owner,action,OP,action==Action.OPEN?"":SESSION,revision,phase,revision==0?ZERO:OLD,
                action==Action.SAVE_RESPONSE?PAYLOAD:EMPTY);
        }
        Challenge begin(){Begin b=authority.begin(command,owner);check(b.blocked==null&&b.challenge!=null);return b.challenge;}
        long time(Phase phase){return phase==Phase.AUTO_SUBMITTED?scope.active().closes:scope.active().opens+1000;}
        Receipt receipt(Challenge c){
            Phase phase=c.command.action==Action.DEADLINE_FINALIZE?Phase.AUTO_SUBMITTED:
                c.command.action==Action.MANUAL_FINALIZE?Phase.SUBMITTED:
                c.command.action==Action.RECOVER?(c.command.knownPhase==Phase.NONE?Phase.IN_PROGRESS:c.command.knownPhase):Phase.IN_PROGRESS;
            long rev=c.command.action==Action.OPEN?1:c.command.action==Action.RECOVER?Math.max(1,c.command.knownRevision):c.command.knownRevision+1;
            long commit=time(phase),now=commit+10;
            String digest=c.command.action==Action.RECOVER&&c.command.knownRevision>0?OLD:NEW;
            return receipt(c,SESSION,digest,phase,rev,commit,now,now+30_000,true,true,true);
        }
        Receipt receipt(Challenge c,String session,String digest,Phase phase,long rev,long commit,long now,long expiry,boolean auth,boolean eligible,boolean predecessor){
            return new Receipt(KID,c.nonce,c.command.requestDigest,session,digest,phase,rev,commit,now,expiry,auth,eligible,predecessor);
        }
        Verification verify(Challenge c,Receipt r){return authority.verify(c,owner,r,sign(r));}
        Verification normal(){Challenge c=begin();return verify(c,receipt(c));}
    }
    public static void scopeMainExactAndPairOrder(){check(mainScope().papers.size()==1&&mainScope().active().number==1&&advScope(2).papers.size()==2&&advScope(2).active().number==2);}
    public static void invalidScopeRejected(){var p=JeeSundayStudentPresentationChecks.mainPaper();reject(()->scopeSynthetic("NEET",1,p,mainSlot(DATE),p.assessmentId,p.sha256,null,null,null,null));reject(()->scopeSynthetic("JEE_MAIN",2,p,mainSlot(DATE),p.assessmentId,p.sha256,null,null,null,null));}
    public static void wrongFrozenDigestRejected(){var p=JeeSundayStudentPresentationChecks.mainPaper();reject(()->scopeSynthetic("JEE_MAIN",1,p,mainSlot(DATE),p.assessmentId,OLD,null,null,null,null));}
    public static void reversedAdvancedPairRejected(){var a=JeeSundayAdvancedJourneyChecks.p1();var b=JeeSundayAdvancedJourneyChecks.p2();var slots=advancedSlots(DATE,Duration.ofMinutes(270));reject(()->scopeSynthetic("JEE_ADVANCED",1,b,slots.get(1),b.assessmentId,b.sha256,a,slots.get(0),a.assessmentId,a.sha256));}
    public static void emptyPinsFailClosed(){Fixture f=new Fixture(Action.OPEN);Begin b=new JeeSundayActionAuthority(Collections.emptyMap(),f.clock::get).begin(f.command,f.owner);check(b.blocked==Decision.AUTHORITY_UNAVAILABLE&&b.challenge==null);}
    public static void invalidPinRejected(){reject(()->new JeeSundayActionAuthority(Collections.singletonMap("real_key",KEY.getPublic()),()->new Sample(EPOCH,1000)));}
    public static void nonSyntheticOrOfflinePrincipalDenied(){Fixture f=new Fixture(Action.OPEN);check(f.authority.begin(f.command,new Principal("real_uid","synthetic_auth_session","synthetic_profile","JEE_MAIN",Auth.ONLINE_ACTIVE)).blocked==Decision.AUTH_REQUIRED);for(Auth a:Auth.values())if(a!=Auth.ONLINE_ACTIVE)check(f.authority.begin(f.command,new Principal(f.owner.uid,f.owner.sessionId,f.owner.profileId,"JEE_MAIN",a)).blocked==Decision.AUTH_REQUIRED);}
    public static void wrongOwnerOrScopeBeginDenied(){Fixture f=new Fixture(Action.OPEN);check(f.authority.begin(f.command,owner("JEE_ADVANCED")).blocked==Decision.SCOPE_BLOCKED);check(f.authority.begin(f.command,new Principal(f.owner.uid,f.owner.sessionId,"synthetic_other","JEE_MAIN",Auth.ONLINE_ACTIVE)).blocked==Decision.SCOPE_BLOCKED);}
    public static void openReceiptVerified(){Fixture f=new Fixture(Action.OPEN);Verification v=f.normal();check(v.decision==Decision.VERIFIED_SYNTHETIC_COMMIT&&v.verified.receipt.revision==1&&v.verified.receipt.sessionId.equals(SESSION)&&v.verified.beforeDeadlineAtObservation);}
    public static void commandHashStableAndNonceFresh(){Fixture f=new Fixture(Action.SAVE_RESPONSE);Challenge a=f.begin(),b=f.begin();check(a.command.requestDigest.equals(b.command.requestDigest)&&a.nonce.matches("[0-9a-f]{64}")&&!a.nonce.equals(b.nonce));}
    public static void commandHashesBindActionPayloadAndOperation(){Fixture f=new Fixture(Action.SAVE_RESPONSE);Command c=f.command;Command x=commandSynthetic(f.scope,f.owner,Action.SAVE_RESPONSE,OP,SESSION,4,Phase.IN_PROGRESS,OLD,new byte[]{1,2,4});Command y=commandSynthetic(f.scope,f.owner,Action.SAVE_RESPONSE,"synthetic_other_op",SESSION,4,Phase.IN_PROGRESS,OLD,PAYLOAD);Command z=commandSynthetic(f.scope,f.owner,Action.MANUAL_FINALIZE,OP,SESSION,4,Phase.IN_PROGRESS,OLD,EMPTY);check(!c.requestDigest.equals(x.requestDigest)&&!c.requestDigest.equals(y.requestDigest)&&!c.requestDigest.equals(z.requestDigest));}
    public static void commandBindsSelectedPaperAndRevision(){Scope a=advScope(1),b=advScope(2);Principal p=owner("JEE_ADVANCED");Command x=commandSynthetic(a,p,Action.SAVE_RESPONSE,OP,SESSION,4,Phase.IN_PROGRESS,OLD,PAYLOAD),y=commandSynthetic(b,p,Action.SAVE_RESPONSE,OP,SESSION,4,Phase.IN_PROGRESS,OLD,PAYLOAD),z=commandSynthetic(a,p,Action.SAVE_RESPONSE,OP,SESSION,5,Phase.IN_PROGRESS,OLD,PAYLOAD);check(!x.requestDigest.equals(y.requestDigest)&&!x.requestDigest.equals(z.requestDigest));}
    public static void payloadBytesNotRetainedOrMutable(){Fixture f=new Fixture(Action.SAVE_RESPONSE);byte[] data=PAYLOAD.clone();Command c=commandSynthetic(f.scope,f.owner,Action.SAVE_RESPONSE,OP,SESSION,4,Phase.IN_PROGRESS,OLD,data);String prior=c.requestDigest;data[0]^=1;check(c.requestDigest.equals(prior)&&Arrays.equals(c.canonical(),f.command.canonical()));}
    public static void invalidPayloadShapeRejected(){Fixture f=new Fixture(Action.SAVE_RESPONSE);reject(()->commandSynthetic(f.scope,f.owner,Action.SAVE_RESPONSE,OP,SESSION,4,Phase.IN_PROGRESS,OLD,EMPTY));reject(()->commandSynthetic(f.scope,f.owner,Action.SAVE_RESPONSE,OP,SESSION,4,Phase.IN_PROGRESS,OLD,new byte[65537]));reject(()->commandSynthetic(f.scope,f.owner,Action.MANUAL_FINALIZE,OP,SESSION,4,Phase.IN_PROGRESS,OLD,PAYLOAD));}
    public static void openWithExistingSessionRejected(){Fixture f=new Fixture(Action.OPEN);reject(()->commandSynthetic(f.scope,f.owner,Action.OPEN,OP,SESSION,0,Phase.NONE,ZERO,EMPTY));}
    public static void terminalMutationRejected(){Fixture f=new Fixture(Action.OPEN);reject(()->commandSynthetic(f.scope,f.owner,Action.SAVE_RESPONSE,OP,SESSION,4,Phase.SUBMITTED,OLD,PAYLOAD));reject(()->commandSynthetic(f.scope,f.owner,Action.MANUAL_FINALIZE,OP,SESSION,Long.MAX_VALUE,Phase.IN_PROGRESS,OLD,EMPTY));}
    public static void knownRevisionShapeRejected(){Fixture f=new Fixture(Action.OPEN);reject(()->commandSynthetic(f.scope,f.owner,Action.RECOVER,OP,SESSION,0,Phase.IN_PROGRESS,ZERO,EMPTY));reject(()->commandSynthetic(f.scope,f.owner,Action.RECOVER,OP,SESSION,1,Phase.IN_PROGRESS,ZERO,EMPTY));}
    public static void challengeSingleUse(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);check(f.verify(c,r).verified!=null);denied(f.verify(c,r),Decision.DENIED);}
    public static void failedChallengeConsumed(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);byte[] bad=sign(r);bad[0]^=1;denied(f.authority.verify(c,f.owner,r,bad),Decision.DENIED);denied(f.verify(c,r),Decision.DENIED);}
    public static void foreignVerifierCannotConsume(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);JeeSundayActionAuthority other=new JeeSundayActionAuthority(PINS,f.clock::get);denied(other.verify(c,f.owner,r,sign(r)),Decision.DENIED);check(f.verify(c,r).verified!=null);}
    public static void concurrentChallengeOnlyOneVerified(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);byte[] sig=sign(r);ExecutorService e=Executors.newFixedThreadPool(2);try{Callable<Boolean> task=()->f.authority.verify(c,f.owner,r,sig).verified!=null;Future<Boolean> a=e.submit(task),b=e.submit(task);check(a.get()^b.get());}catch(Exception ex){throw new AssertionError(ex);}finally{e.shutdownNow();}}
    public static void nonceMismatchDenied(){Fixture f=new Fixture(Action.OPEN);Challenge a=f.begin(),b=f.begin();denied(f.verify(a,f.receipt(b)),Decision.DENIED);}
    public static void wrongRequestHashDenied(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);Receipt changed=new Receipt(r.keyId,r.nonce,OLD,r.sessionId,r.snapshotDigest,r.phase,r.revision,r.committedAt,r.serverTime,r.expiresAt,true,true,true);denied(f.verify(c,changed),Decision.DENIED);}
    public static void signedUnknownKeyDenied(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);Receipt other=new Receipt("synthetic_unknown_key",r.nonce,r.requestDigest,r.sessionId,r.snapshotDigest,r.phase,r.revision,r.committedAt,r.serverTime,r.expiresAt,true,true,true);denied(f.verify(c,other),Decision.DENIED);}
    public static void changedPrincipalDenied(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);Principal p=new Principal(f.owner.uid,"synthetic_new_auth",f.owner.profileId,f.owner.targetExam,Auth.ONLINE_ACTIVE);denied(f.authority.verify(c,p,r,sign(r)),Decision.SCOPE_BLOCKED);}
    public static void signedOwnerOrEligibilityDenials(){for(int i=0;i<3;i++){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);denied(f.verify(c,f.receipt(c,r.sessionId,r.snapshotDigest,r.phase,r.revision,r.committedAt,r.serverTime,r.expiresAt,i!=0,i!=1,i!=2)),Decision.DENIED);}}
    public static void advancedPaper2RequiresPredecessorAttestation(){Fixture f=new Fixture(advScope(2),Action.OPEN,0,Phase.NONE);Challenge c=f.begin();Receipt r=f.receipt(c);denied(f.verify(c,f.receipt(c,r.sessionId,r.snapshotDigest,r.phase,r.revision,r.committedAt,r.serverTime,r.expiresAt,true,true,false)),Decision.DENIED);check(new Fixture(advScope(2),Action.OPEN,0,Phase.NONE).normal().verified!=null);}
    public static void elapsedRollbackDenied(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();f.clock.set(new Sample(EPOCH,999));denied(f.verify(c,f.receipt(c)),Decision.CLOCK_UNCERTAIN);}
    public static void epochChangeDenied(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();f.clock.set(new Sample("synthetic_changed_epoch",1001));denied(f.verify(c,f.receipt(c)),Decision.CLOCK_UNCERTAIN);}
    public static void missingClockDenied(){Fixture f=new Fixture(Action.OPEN);f.clock.set(null);check(f.authority.begin(f.command,f.owner).blocked==Decision.CLOCK_UNCERTAIN);}
    public static void roundTripBoundary(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();f.clock.set(new Sample(EPOCH,11_000));Receipt r=f.receipt(c);Verification v=f.verify(c,r);check(v.verified!=null&&v.verified.observationUpper==r.serverTime+10_000);}
    public static void excessiveRoundTripDenied(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();f.clock.set(new Sample(EPOCH,11_001));denied(f.verify(c,f.receipt(c)),Decision.CLOCK_UNCERTAIN);}
    public static void expiryBoundaryDenied(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);f.clock.set(new Sample(EPOCH,1005));denied(f.verify(c,f.receipt(c,r.sessionId,r.snapshotDigest,r.phase,r.revision,r.committedAt,r.serverTime,r.serverTime+5,true,true,true)),Decision.CLOCK_UNCERTAIN);}
    public static void excessiveGrantLifetimeDenied(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);denied(f.verify(c,f.receipt(c,r.sessionId,r.snapshotDigest,r.phase,r.revision,r.committedAt,r.serverTime,r.serverTime+30001,true,true,true)),Decision.CLOCK_UNCERTAIN);}
    public static void overflowTimeDenied(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();f.clock.set(new Sample(EPOCH,1002));Receipt r=f.receipt(c);denied(f.verify(c,f.receipt(c,r.sessionId,r.snapshotDigest,r.phase,r.revision,r.committedAt,Long.MAX_VALUE-1,Long.MAX_VALUE,true,true,true)),Decision.CLOCK_UNCERTAIN);}
    public static void commitAfterSigningDenied(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);denied(f.verify(c,f.receipt(c,r.sessionId,r.snapshotDigest,r.phase,r.revision,r.serverTime+1,r.serverTime,r.expiresAt,true,true,true)),Decision.DENIED);}
    public static void preOpeningCommitDenied(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);denied(f.verify(c,f.receipt(c,r.sessionId,r.snapshotDigest,r.phase,r.revision,f.scope.active().opens-1,r.serverTime,r.expiresAt,true,true,true)),Decision.DENIED);}
    public static void openRevisionOneOnly(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);denied(f.verify(c,f.receipt(c,r.sessionId,r.snapshotDigest,r.phase,2,r.committedAt,r.serverTime,r.expiresAt,true,true,true)),Decision.DENIED);}
    public static void saveCommitSameOwnerNextRevision(){Fixture f=new Fixture(Action.SAVE_RESPONSE);Verification v=f.normal();check(v.verified!=null&&v.verified.receipt.revision==5&&v.verified.receipt.phase==Phase.IN_PROGRESS);}
    public static void saveWrongSessionDenied(){Fixture f=new Fixture(Action.SAVE_RESPONSE);Challenge c=f.begin();Receipt r=f.receipt(c);denied(f.verify(c,f.receipt(c,"synthetic_other_session",r.snapshotDigest,r.phase,r.revision,r.committedAt,r.serverTime,r.expiresAt,true,true,true)),Decision.DENIED);}
    public static void saveSkippedRevisionDenied(){Fixture f=new Fixture(Action.SAVE_RESPONSE);Challenge c=f.begin();Receipt r=f.receipt(c);denied(f.verify(c,f.receipt(c,r.sessionId,r.snapshotDigest,r.phase,6,r.committedAt,r.serverTime,r.expiresAt,true,true,true)),Decision.DENIED);}
    public static void mutationUnchangedStateDigestDenied(){Fixture f=new Fixture(Action.SAVE_RESPONSE);Challenge c=f.begin();Receipt r=f.receipt(c);denied(f.verify(c,f.receipt(c,r.sessionId,OLD,r.phase,r.revision,r.committedAt,r.serverTime,r.expiresAt,true,true,true)),Decision.DENIED);}
    public static void manualFinalizationBeforeDeadline(){Verification v=new Fixture(Action.MANUAL_FINALIZE).normal();check(v.verified!=null&&v.verified.receipt.phase==Phase.SUBMITTED&&!v.verified.beforeDeadlineAtObservation);}
    public static void manualAtDeadlineDenied(){Fixture f=new Fixture(Action.MANUAL_FINALIZE);Challenge c=f.begin();long end=f.scope.active().closes;denied(f.verify(c,f.receipt(c,SESSION,NEW,Phase.SUBMITTED,5,end,end,end+1000,true,true,true)),Decision.DENIED);}
    public static void deadlineFinalizeExactlyAtDeadline(){Verification v=new Fixture(Action.DEADLINE_FINALIZE).normal();check(v.verified!=null&&v.verified.receipt.phase==Phase.AUTO_SUBMITTED&&!v.verified.beforeDeadlineAtObservation);}
    public static void deadlinePrematureDenied(){Fixture f=new Fixture(Action.DEADLINE_FINALIZE);Challenge c=f.begin();long end=f.scope.active().closes;denied(f.verify(c,f.receipt(c,SESSION,NEW,Phase.AUTO_SUBMITTED,5,end-1,end,end+1000,true,true,true)),Decision.DENIED);}
    public static void validPriorCommitAfterWindowDoesNotPermitEditing(){Fixture f=new Fixture(Action.SAVE_RESPONSE);Challenge c=f.begin();long end=f.scope.active().closes;Verification v=f.verify(c,f.receipt(c,SESSION,NEW,Phase.IN_PROGRESS,5,end-1,end+1,end+1000,true,true,true));check(v.verified!=null&&!v.verified.beforeDeadlineAtObservation);}
    public static void recoverExactRevisionAndDigest(){Fixture f=new Fixture(Action.RECOVER);check(f.normal().verified!=null);}
    public static void freshRecoveryOfAuthoritativeSession(){Fixture f=new Fixture(mainScope(),Action.RECOVER,0,Phase.NONE);check(f.normal().verified!=null);}
    public static void recoveryCanAdvanceToAuthoritativeSnapshot(){Fixture f=new Fixture(Action.RECOVER);Challenge c=f.begin();Receipt r=f.receipt(c);check(f.verify(c,f.receipt(c,r.sessionId,NEW,r.phase,8,r.committedAt,r.serverTime,r.expiresAt,true,true,true)).verified!=null);}
    public static void recoveryRollbackDenied(){Fixture f=new Fixture(Action.RECOVER);Challenge c=f.begin();Receipt r=f.receipt(c);denied(f.verify(c,f.receipt(c,r.sessionId,r.snapshotDigest,r.phase,3,r.committedAt,r.serverTime,r.expiresAt,true,true,true)),Decision.DENIED);}
    public static void recoverySameRevisionChangedDigestDenied(){Fixture f=new Fixture(Action.RECOVER);Challenge c=f.begin();Receipt r=f.receipt(c);denied(f.verify(c,f.receipt(c,r.sessionId,NEW,r.phase,4,r.committedAt,r.serverTime,r.expiresAt,true,true,true)),Decision.DENIED);}
    public static void terminalRecoveryCannotReopen(){Fixture f=new Fixture(mainScope(),Action.RECOVER,4,Phase.SUBMITTED);Challenge c=f.begin();Receipt r=f.receipt(c);denied(f.verify(c,f.receipt(c,r.sessionId,NEW,Phase.IN_PROGRESS,5,r.committedAt,r.serverTime,r.expiresAt,true,true,true)),Decision.DENIED);}
    public static void terminalRecoverySameProofAllowed(){Fixture f=new Fixture(mainScope(),Action.RECOVER,4,Phase.AUTO_SUBMITTED);Verification v=f.normal();check(v.verified!=null&&!v.verified.beforeDeadlineAtObservation);}
    public static void recoveryBoundaryUncertainFailsClosed(){Fixture f=new Fixture(Action.RECOVER);Challenge c=f.begin();long end=f.scope.active().closes;f.clock.set(new Sample(EPOCH,1001));denied(f.verify(c,f.receipt(c,SESSION,OLD,Phase.IN_PROGRESS,4,end-2,end-1,end+1000,true,true,true)),Decision.WINDOW_UNCERTAIN);}
    public static void verifiedSignatureDefensiveCopy(){Fixture f=new Fixture(Action.OPEN);Challenge c=f.begin();Receipt r=f.receipt(c);byte[] sig=sign(r);Verification v=f.authority.verify(c,f.owner,r,sig);check(v.verified!=null);sig[0]^=1;byte[] x=v.verified.signature();check(!Arrays.equals(sig,x));x[0]^=1;check(!Arrays.equals(x,v.verified.signature()));}
    public static void main(String[] args)throws Exception{List<Method> tests=new ArrayList<>();for(Method m:JeeSundayActionAuthorityChecks.class.getDeclaredMethods())if(Modifier.isPublic(m.getModifiers())&&Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class)tests.add(m);tests.sort(Comparator.comparing(Method::getName));for(Method m:tests){m.invoke(null);System.out.println("PASS "+m.getName());}System.out.println("TOTAL "+tests.size()+"/"+tests.size()+" PASS");}
}
