package com.example.data.repository;
import java.time.*;
import java.util.*;
import java.security.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import static com.example.data.repository.JeeSundayPaperContract.*;
import static com.example.data.repository.JeeSundayControlledResultPreview.*;
import com.example.data.repository.JeeSundayAdmission.Auth;
import com.example.data.repository.JeeSundayAdmission.Principal;
import com.example.data.repository.JeeSundayScoring.Submission;
import com.example.data.repository.JeeSundayScoring.Response;
import com.example.data.repository.JeeSundayScoring.Result;
import com.example.data.repository.JeeSundayScoring.Combined;
import com.example.data.repository.JeeSundayResultRelease.Grant;
import com.example.data.repository.JeeSundayResultRelease.Target;

public final class JeeSundayControlledResultChecks {
    private static final LocalDate DATE=LocalDate.of(2026,12,27);
    private static final String STUDENT="synthetic_result_student", UID="synthetic_result_uid", AUTH="synthetic_result_auth";
    private static final KeyPair KEY=key();
    private static KeyPair key(){
        try{KeyPairGenerator g=KeyPairGenerator.getInstance("RSA");g.initialize(2048);return g.generateKeyPair();}
        catch(GeneralSecurityException e){throw new AssertionError(e);}
    }
    private static byte[] sign(Grant g){
        try{Signature sig=Signature.getInstance("SHA256withRSA");sig.initSign(KEY.getPrivate());sig.update(g.canonical());return sig.sign();}
        catch(GeneralSecurityException e){throw new AssertionError(e);}
    }
    private static void check(boolean ok){if(!ok)throw new AssertionError("Check failed");}
    private static void hidden(State s,Status status){
        check(s.status==status&&s.overall==null&&s.subjects.isEmpty()&&s.papers.isEmpty());
    }
    private static void immutable(Runnable r){try{r.run();}catch(UnsupportedOperationException e){return;}throw new AssertionError("Expected immutable view");}
    private static Principal principal(String exam){return new Principal(UID,AUTH,STUDENT,exam,Auth.ONLINE_ACTIVE);}
    private static final JeeSundayResultRelease VERIFIER=new JeeSundayResultRelease(Collections.singletonMap("synthetic_result_key",KEY.getPublic()));
    private static Submission submit(JeeFrozenPaperV2 p,String student,String session,String status){
        long open=p.opens.toEpochMilli(), close=p.closes.toEpochMilli();
        long t="AUTO_SUBMITTED".equals(status)?close:open+5000;
        return new Submission(session,student,p.assessmentId,p.sha256,status,open,close,t,t);
    }
    private static Response choice(JeeFrozenPaperV2 p,Submission sub,int ix,int... options){
        var q=p.questions().get(ix);List<String> selected=new ArrayList<>();
        for(int k:options)selected.add(q.options.get(k).id);
        var typed=JeeTypedResponse.choices(q,selected);
        return new Response(sub.sessionId,q.id,typed.type.name(),typed.value,sub.startedAt+1000);
    }
    private static Response number(JeeFrozenPaperV2 p,Submission sub,int ix,String val){
        var q=p.questions().get(ix);var typed=JeeTypedResponse.number(q,val);
        return new Response(sub.sessionId,q.id,typed.type.name(),typed.value,sub.startedAt+1000);
    }
    private static class Fixture {
        final boolean advanced;
        final String exam;
        final JeeFrozenPaperV2 p,q;
        final Slot s1,s2;
        final Submission a,b;
        final List<Response> ra,rb;
        final Result ar,br;
        final Combined combined;
        final byte[] ea,eb,ec;
        final Target target;
        final Grant grant;
        final Principal owner;
        final long now;
        Fixture(boolean advanced,boolean negative,boolean auto){
            this.advanced=advanced;exam=advanced?"JEE_ADVANCED":"JEE_MAIN";owner=principal(exam);
            var slots=advancedSlots(DATE,Duration.ofMinutes(270));
            p=advanced?JeeSundayAdvancedJourneyChecks.p1():JeeSundayStudentPresentationChecks.mainPaper();
            q=advanced?JeeSundayAdvancedJourneyChecks.p2():null;
            s1=advanced?slots.get(0):mainSlot(DATE);s2=advanced?slots.get(1):null;
            a=submit(p,STUDENT,"synthetic_result_p1",auto?"AUTO_SUBMITTED":"SUBMITTED");
            b=advanced?submit(q,STUDENT,"synthetic_result_p2","SUBMITTED"):null;
            ra=advanced?Arrays.asList(choice(p,a,0,0),choice(p,a,1,0,1),number(p,a,2,"1.25")):
                negative?Collections.singletonList(choice(p,a,0,0)):Arrays.asList(choice(p,a,0,1),choice(p,a,1,0),number(p,a,20,"12"));
            rb=advanced?Arrays.asList(choice(q,b,0,0,1),choice(q,b,1,3),number(q,b,2,"1")):null;
            now=s1.results.toEpochMilli();
            ar=JeeSundayScoring.score(p,p.sha256,STUDENT,a,ra,now);
            br=advanced?JeeSundayScoring.score(q,q.sha256,STUDENT,b,rb,now):null;
            combined=advanced?JeeSundayScoring.combine(p,ar,q,br):null;
            ea=JeeSundayResultEvidence.paper(ar);eb=advanced?JeeSundayResultEvidence.paper(br):null;
            ec=advanced?JeeSundayResultEvidence.combined(combined):null;
            target=advanced?JeeSundayResultRelease.advanced(ar,s1,br,s2,combined):JeeSundayResultRelease.main(ar,s1);
            grant=new Grant("synthetic_result_key",owner.uid,owner.sessionId,owner.profileId,exam,target.firstSlotId,
                target.secondSlotId,target.resultSha256,now,now,now+30_000);
        }
        PaperInput first(){return new PaperInput(p,p.assessmentId,p.sha256,s1,a,ra,ea);}
        PaperInput second(){return advanced?new PaperInput(q,q.assessmentId,q.sha256,s2,b,rb,eb):null;}
        State show(){return show(first(),second(),ec,now,owner,VERIFIER,grant,sign(grant));}
        State show(PaperInput x,PaperInput y,byte[] e,long time,Principal principal,JeeSundayResultRelease release,Grant g,byte[] sig){
            return previewSynthetic(exam,principal,x,y,e,time,release,g,sig);
        }
        State at(long t){return show(first(),second(),ec,t,owner,VERIFIER,grant,sign(grant));}
        State grant(Grant g){return show(first(),second(),ec,now,owner,VERIFIER,g,sign(g));}
    }
    private static Fixture main(){return new Fixture(false,false,false);}
    private static Fixture advanced(){return new Fixture(true,false,false);}
    public static State mainVisible(){return main().show();}
    public static State advancedVisible(){return advanced().show();}
    public static State mainPending(){Fixture f=main();return f.at(f.now-1);}
    public static State advancedIncomplete(){Fixture f=advanced();return f.show(f.first(),null,null,f.now,f.owner,VERIFIER,f.grant,sign(f.grant));}
    public static State mainDenied(){Fixture f=main();return f.at(f.grant.expiresAt);}
    public static State mainNoAuthority(){Fixture f=main();return f.show(f.first(),null,null,f.now,f.owner,new JeeSundayResultRelease(),f.grant,sign(f.grant));}
    public static void defaultStateNeverHasScore(){hidden(unavailable("JEE_MAIN"),Status.UNAVAILABLE);}
    public static void mainExactReleaseBoundary(){State s=mainVisible();check(s.status==Status.SYNTHETIC_RESULT&&s.overall.questions==75&&s.overall.maximum==300&&s.overall.marks==7&&s.papers.size()==1);}
    public static void mainNegativeMarksNotClamped(){State s=new Fixture(false,true,false).show();check(s.overall.marks==-1&&s.overall.incorrect==1&&s.overall.unanswered==74);}
    public static void autoSubmittedEligibleOnlyWithProof(){State s=new Fixture(false,false,true).show();check(s.status==Status.SYNTHETIC_RESULT&&s.overall.marks==7);}
    public static void subjectTotalsConsistent(){State s=mainVisible();int marks=0,max=0,q=0;for(var x:s.subjects){marks+=x.summary.marks;max+=x.summary.maximum;q+=x.summary.questions;}check(s.subjects.size()==3&&marks==s.overall.marks&&max==s.overall.maximum&&q==s.overall.questions);}
    public static void outcomePartitionExact(){State s=mainVisible();check(s.overall.full==2&&s.overall.partial==0&&s.overall.incorrect==1&&s.overall.unanswered==72);}
    public static void advancedScoresBothInOrder(){State s=advancedVisible();check(s.status==Status.SYNTHETIC_RESULT&&s.papers.size()==2&&s.papers.get(0).paperNumber==1&&s.papers.get(1).paperNumber==2&&s.overall.questions==21&&s.overall.maximum==78);}
    public static void advancedCombinedDerivedNotEstimated(){State s=advancedVisible();check(s.overall.marks==s.papers.get(0).summary.marks+s.papers.get(1).summary.marks&&s.overall.maximum==s.papers.get(0).summary.maximum+s.papers.get(1).summary.maximum&&s.overall.partial==2&&s.overall.full==3);}
    public static void advancedIncompleteNoPaperScore(){hidden(advancedIncomplete(),Status.INCOMPLETE);}
    public static void missingCombinedEvidenceNoScores(){Fixture f=advanced();hidden(f.show(f.first(),f.second(),null,f.now,f.owner,VERIFIER,f.grant,sign(f.grant)),Status.INCOMPLETE);}
    public static void missingPaperEvidenceNoScores(){Fixture f=main();PaperInput p=new PaperInput(f.p,f.p.assessmentId,f.p.sha256,f.s1,f.a,f.ra,null);hidden(f.show(p,null,null,f.now,f.owner,VERIFIER,f.grant,sign(f.grant)),Status.INCOMPLETE);}
    public static void missingSubmissionNoScores(){Fixture f=main();PaperInput p=new PaperInput(f.p,f.p.assessmentId,f.p.sha256,f.s1,null,f.ra,f.ea);hidden(f.show(p,null,null,f.now,f.owner,VERIFIER,f.grant,sign(f.grant)),Status.INCOMPLETE);}
    public static void beforeExactBoundaryNoScores(){hidden(mainPending(),Status.BEFORE_RELEASE);}
    public static void advancedSharedReleaseBoundary(){Fixture f=advanced();hidden(f.at(f.now-1),Status.BEFORE_RELEASE);}
    public static void noPinsNoScore(){hidden(mainNoAuthority(),Status.AUTHORITY_UNAVAILABLE);}
    public static void missingGrantNoScore(){Fixture f=main();hidden(f.show(f.first(),null,null,f.now,f.owner,VERIFIER,null,null),Status.AUTHORITY_UNAVAILABLE);}
    public static void forgedSignatureNoScore(){Fixture f=main();byte[] sig=sign(f.grant);sig[0]^=1;hidden(f.show(f.first(),null,null,f.now,f.owner,VERIFIER,f.grant,sig),Status.DENIED);}
    public static void expiryClearsFreshProjection(){Fixture f=main();check(f.show().status==Status.SYNTHETIC_RESULT);hidden(f.at(f.grant.expiresAt),Status.DENIED);}
    public static void wrongScopeNoScore(){Fixture f=main();hidden(f.show(f.first(),null,null,f.now,principal("JEE_ADVANCED"),VERIFIER,f.grant,sign(f.grant)),Status.SCOPE_BLOCKED);}
    public static void wrongOwnerNoScore(){Fixture f=main();Principal other=new Principal(UID,AUTH,"synthetic_other_student","JEE_MAIN",Auth.ONLINE_ACTIVE);hidden(f.show(f.first(),null,null,f.now,other,VERIFIER,f.grant,sign(f.grant)),Status.SCOPE_BLOCKED);}
    public static void changedAuthSessionNoScore(){Fixture f=main();Principal other=new Principal(UID,"synthetic_changed_auth",STUDENT,"JEE_MAIN",Auth.ONLINE_ACTIVE);hidden(f.show(f.first(),null,null,f.now,other,VERIFIER,f.grant,sign(f.grant)),Status.DENIED);}
    public static void offlineGuestNoScore(){Fixture f=main();for(Auth a:Auth.values())if(a!=Auth.ONLINE_ACTIVE)hidden(f.show(f.first(),null,null,f.now,new Principal(UID,AUTH,STUDENT,"JEE_MAIN",a),VERIFIER,f.grant,sign(f.grant)),Status.AUTH_REQUIRED);}
    public static void nonSyntheticIdentityNoScore(){Fixture f=main();hidden(f.show(f.first(),null,null,f.now,new Principal("actual_uid",AUTH,STUDENT,"JEE_MAIN",Auth.ONLINE_ACTIVE),VERIFIER,f.grant,sign(f.grant)),Status.AUTH_REQUIRED);}
    public static void invalidClockNoScore(){Fixture f=main();hidden(f.at(-1),Status.DENIED);}
    public static void corruptedStoredEvidenceNoScore(){Fixture f=main();byte[] e=f.ea.clone();e[0]^=1;PaperInput p=new PaperInput(f.p,f.p.assessmentId,f.p.sha256,f.s1,f.a,f.ra,e);hidden(f.show(p,null,null,f.now,f.owner,VERIFIER,f.grant,sign(f.grant)),Status.INTEGRITY_BLOCKED);}
    public static void corruptCombinedNoPaperScores(){Fixture f=advanced();byte[] e=f.ec.clone();e[0]^=1;hidden(f.show(f.first(),f.second(),e,f.now,f.owner,VERIFIER,f.grant,sign(f.grant)),Status.INTEGRITY_BLOCKED);}
    public static void evidenceInputDefensiveCopy(){Fixture f=main();byte[] e=f.ea.clone();var input=new PaperInput(f.p,f.p.assessmentId,f.p.sha256,f.s1,f.a,f.ra,e);e[0]^=1;check(f.show(input,null,null,f.now,f.owner,VERIFIER,f.grant,sign(f.grant)).status==Status.SYNTHETIC_RESULT);}
    public static void incorrectExpectedDigestNoScore(){Fixture f=main();var input=new PaperInput(f.p,f.p.assessmentId,String.format("%064x",1),f.s1,f.a,f.ra,f.ea);hidden(f.show(input,null,null,f.now,f.owner,VERIFIER,f.grant,sign(f.grant)),Status.INTEGRITY_BLOCKED);}
    public static void secondPaperReversedNoScore(){Fixture f=advanced();hidden(f.show(f.second(),f.first(),f.ec,f.now,f.owner,VERIFIER,f.grant,sign(f.grant)),Status.INTEGRITY_BLOCKED);}
    public static void unfinalizedSubmissionNoScore(){Fixture f=main();Submission pending=submit(f.p,STUDENT,"synthetic_result_p1","IN_PROGRESS");var input=new PaperInput(f.p,f.p.assessmentId,f.p.sha256,f.s1,pending,f.ra,f.ea);hidden(f.show(input,null,null,f.now,f.owner,VERIFIER,f.grant,sign(f.grant)),Status.INTEGRITY_BLOCKED);}
    public static void signedWrongResultNoScore(){Fixture f=main();Grant g=f.grant;hidden(f.grant(new Grant(g.keyId,g.uid,g.authSession,g.profileId,g.exam,g.firstSlotId,g.secondSlotId,String.format("%064x",3),g.releaseAt,g.issuedAt,g.expiresAt)),Status.DENIED);}
    public static void advancedSinglePaperHashCannotUnlockPair(){Fixture f=advanced();Grant g=f.grant;hidden(f.grant(new Grant(g.keyId,g.uid,g.authSession,g.profileId,g.exam,g.firstSlotId,g.secondSlotId,f.ar.sha256,g.releaseAt,g.issuedAt,g.expiresAt)),Status.DENIED);}
    public static void mainRejectsUnexpectedSecond(){Fixture f=main();hidden(f.show(f.first(),f.first(),f.ea,f.now,f.owner,VERIFIER,f.grant,sign(f.grant)),Status.SCOPE_BLOCKED);}
    public static void unknownProfileNeverFallsBack(){Fixture f=main();hidden(previewSynthetic("NEET",f.owner,f.first(),null,null,f.now,VERIFIER,f.grant,sign(f.grant)),Status.SCOPE_BLOCKED);}
    public static void viewCollectionsImmutable(){State s=advancedVisible();immutable(()->s.papers.clear());immutable(()->s.subjects.clear());immutable(()->s.papers.get(0).subjects.clear());}
    public static void viewFieldsDoNotContainSensitiveEvidence(){Set<String> state=new HashSet<>();for(var f:State.class.getFields())state.add(f.getName());check(state.equals(Set.of("status","route","overall","subjects","papers")));Set<String> paper=new HashSet<>();for(var f:PaperSummary.class.getFields())paper.add(f.getName());check(paper.equals(Set.of("paperNumber","summary","subjects")));}
    public static void main(String[] args)throws Exception{List<Method> tests=new ArrayList<>();for(Method m:JeeSundayControlledResultChecks.class.getDeclaredMethods())if(Modifier.isPublic(m.getModifiers())&&Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class)tests.add(m);tests.sort(Comparator.comparing(Method::getName));for(Method m:tests){m.invoke(null);System.out.println("PASS "+m.getName());}System.out.println("TOTAL "+tests.size()+"/"+tests.size()+" PASS");}
}
