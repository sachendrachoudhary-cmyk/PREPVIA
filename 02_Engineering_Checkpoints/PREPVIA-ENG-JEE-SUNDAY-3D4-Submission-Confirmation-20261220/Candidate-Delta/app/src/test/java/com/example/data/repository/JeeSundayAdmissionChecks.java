package com.example.data.repository;
import java.math.BigDecimal;
import java.time.*;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.GeneralSecurityException;
import java.security.Signature;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import static com.example.data.repository.JeeSundayPaperContract.*;
import static com.example.data.repository.JeeFrozenPaperV2.*;
import static com.example.data.repository.JeeSundayAdmission.*;

public final class JeeSundayAdmissionChecks {
    private static final LocalDate DATE=LocalDate.of(2026,12,27);
    private static final String SYL=hex(2027);
    private static final KeyPair KEY=key();
    private static String hex(int n){return String.format(Locale.ROOT,"%064x",n);}
    private static KeyPair key(){
        try{KeyPairGenerator g=KeyPairGenerator.getInstance("RSA");g.initialize(2048);return g.generateKeyPair();}
        catch(GeneralSecurityException e){throw new AssertionError(e);}
    }
    private static byte[] sign(Grant g,KeyPair key){
        try{Signature s=Signature.getInstance("SHA256withRSA");s.initSign(key.getPrivate());s.update(g.canonical());return s.sign();}
        catch(GeneralSecurityException e){throw new AssertionError(e);}
    }
    private static void eq(Object wanted,Object actual){if(!Objects.equals(wanted,actual))throw new AssertionError("Expected "+wanted+", got "+actual);}
    private static JeeFrozenPaperV2 paper(Slot slot,int offset){
        List<Section> sections=slot.exam==Exam.JEE_MAIN?main2027Sections():Arrays.asList(
            new Section(Subject.PHYSICS,Kind.MULTIPLE_CHOICE,1,4,1,true),
            new Section(Subject.CHEMISTRY,Kind.MULTIPLE_CHOICE,1,4,1,true),
            new Section(Subject.MATHEMATICS,Kind.MULTIPLE_CHOICE,1,4,1,true));
        List<Selection> selections=new ArrayList<>();Map<String,Binding> bindings=new HashMap<>();
        int number=offset;
        for(int i=0;i<sections.size();i++){
            Section section=sections.get(i);
            for(int j=0;j<section.count;j++){
                String id="synthetic_q_"+number;String rev=hex(number++);
                List<Option> options=new ArrayList<>();
                boolean choice=section.kind==Kind.SINGLE_CHOICE||section.kind==Kind.MULTIPLE_CHOICE;
                if(choice)for(int k=0;k<4;k++)options.add(new Option(id+"_o"+k,String.valueOf((char)('A'+k)),"Synthetic option "+k));
                Content c=new Content(id,"synthetic_concept",section.subject,section.kind,"Synthetic prompt "+id,"Synthetic explanation",
                    options,choice?1:0,choice?null:BigDecimal.ONE,choice?null:BigDecimal.ONE);
                selections.add(new Selection(new Item(id,rev,slot.exam,section.subject,section.kind,i),c));
                bindings.put(id,new Binding(id,rev,c.payloadSha256(),"synthetic_test_evidence",slot.exam,2027,1,SYL));
            }
        }
        return JeeFrozenPaperV2.capture("synthetic_assessment_"+offset+"_"+slot.paperNumber,slot,2027,1,SYL,"synthetic_policy",slot.opens.minusSeconds(36000),sections,selections,bindings);
    }
    private static final JeeFrozenPaperV2 MAIN=paper(mainSlot(DATE),100);
    private static final List<Slot> ADV=advancedSlots(DATE,Duration.ofMinutes(270));
    private static final JeeFrozenPaperV2 A1=paper(ADV.get(0),300), A2=paper(ADV.get(1),400), A2_DUP=paper(ADV.get(1),300);
    private static Principal principal(String exam){return new Principal("synthetic_uid","synthetic_session","synthetic_profile",exam,Auth.ONLINE_ACTIVE);}
    private static PaperClaim claim(JeeFrozenPaperV2 p,Publication state){return new PaperClaim(p.assessmentId,p.slotId,p.sha256,p.syllabusYear,p.syllabusRevision,p.syllabusSha256,p.policyId,state);}
    private static final class Fixture {
        final AtomicLong time=new AtomicLong(1000);
        final JeeSundayAdmission engine=new JeeSundayAdmission(Collections.singletonMap("synthetic_key",KEY.getPublic()),time::get);
        final List<JeeFrozenPaperV2> papers;
        final List<PaperRequest> requests=new ArrayList<>();
        final List<PaperClaim> claims=new ArrayList<>();
        final List<byte[]> bytes=new ArrayList<>();
        final Principal principal;
        final Challenge challenge;
        long server, expiry;
        Fixture(){this(Collections.singletonList(MAIN),Collections.singletonList(mainSlot(DATE)),1);}
        Fixture(List<JeeFrozenPaperV2> papers,List<Slot> slots,int requested){
            this.papers=papers;principal=principal(papers.get(0).exam.name());
            for(int i=0;i<papers.size();i++){
                requests.add(new PaperRequest(papers.get(i).assessmentId,slots.get(i)));
                claims.add(claim(papers.get(i),Publication.PUBLISHED_INDEPENDENTLY_APPROVED));bytes.add(papers.get(i).canonicalBytes());
            }
            challenge=engine.begin(principal,requests,requested).challenge;
            if(challenge==null)throw new AssertionError("Challenge missing");
            time.addAndGet(200);server=papers.get(requested-1).opens.toEpochMilli()+1000;expiry=server+30_000;
        }
        Grant grant(){return g("synthetic_key",challenge.nonce,principal.uid,principal.sessionId,principal.profileId,principal.targetExam,challenge.requestedPaper,true);}
        Grant g(String key,String nonce,String uid,String session,String profile,String exam,int requested,boolean allowed) {
            return new Grant(key,nonce,uid,session,profile,exam,requested,server,expiry,allowed,claims);
        }
        Decision resolve(Grant g){return engine.complete(challenge,principal,g,sign(g,KEY),bytes);}
        Decision resolve(){return resolve(grant());}
    }
    public static void exactRouting(){eq(Route.NEET_LEGACY,route("NEET"));eq(Route.JEE_MAIN,route("JEE_MAIN"));eq(Route.JEE_ADVANCED,route("JEE_ADVANCED"));for(String s:Arrays.asList(null,"JEE","jee_main","NEET_UG","JEE_MAIN "))eq(Route.BLOCK_UNKNOWN,route(s));}
    public static void noKeyFailsClosed(){Fixture f=new Fixture();eq(Decision.AUTHORITY_UNAVAILABLE,new JeeSundayAdmission(Collections.emptyMap(),f.time::get).begin(f.principal,f.requests,1).blocked);}
    public static void guestOfflineDevDenied(){Fixture f=new Fixture();for(Auth auth:Arrays.asList(Auth.GUEST,Auth.OFFLINE,Auth.DEVELOPMENT,Auth.UNAVAILABLE)) eq(Decision.AUTH_REQUIRED,f.engine.begin(new Principal("u","s","p","JEE_MAIN",auth),f.requests,1).blocked);}
    public static void crossExamDenied(){Fixture f=new Fixture();eq(Decision.SCOPE_BLOCKED,f.engine.begin(principal("JEE_ADVANCED"),f.requests,1).blocked);eq(Decision.SCOPE_BLOCKED,f.engine.begin(principal("NEET"),f.requests,1).blocked);}
    public static void validMainPreview(){Fixture f=new Fixture();eq(Decision.ELIGIBLE_PREVIEW_ONLY,f.resolve());}
    public static void validAdvancedPaper2(){Fixture f=new Fixture(Arrays.asList(A1,A2),ADV,2);eq(Decision.ELIGIBLE_PREVIEW_ONLY,f.resolve());}
    public static void missingAdvancedPair(){Fixture f=new Fixture(Arrays.asList(A1,A2),ADV,2);eq(Decision.SCOPE_BLOCKED,f.engine.begin(f.principal,Collections.singletonList(f.requests.get(0)),1).blocked);}
    public static void duplicateAdvancedContentDenied(){Fixture f=new Fixture(Arrays.asList(A1,A2_DUP),ADV,1);eq(Decision.DENIED,f.resolve());}
    public static void draftHeldRevokedDenied(){for(Publication state:Arrays.asList(Publication.DRAFT,Publication.HELD,Publication.REVOKED,Publication.APPROVED_NOT_PUBLISHED)){Fixture f=new Fixture();f.claims.set(0,claim(MAIN,state));eq(Decision.DENIED,f.resolve());}}
    public static void advancedOtherPaperHeld(){Fixture f=new Fixture(Arrays.asList(A1,A2),ADV,1);f.claims.set(1,claim(A2,Publication.HELD));eq(Decision.DENIED,f.resolve());}
    public static void wrongSignature(){Fixture f=new Fixture();Grant g=f.grant();byte[] sig=sign(g,KEY);sig[0]^=1;eq(Decision.AUTHORITY_UNAVAILABLE,f.engine.complete(f.challenge,f.principal,g,sig,f.bytes));}
    public static void unpinnedKeyDenied(){Fixture f=new Fixture();Grant g=f.g("unknown",f.challenge.nonce,f.principal.uid,f.principal.sessionId,f.principal.profileId,f.principal.targetExam,1,true);eq(Decision.AUTHORITY_UNAVAILABLE,f.resolve(g));}
    public static void wrongSignerDenied(){Fixture f=new Fixture();Grant g=f.grant();eq(Decision.AUTHORITY_UNAVAILABLE,f.engine.complete(f.challenge,f.principal,g,sign(g,key()),f.bytes));}
    public static void replayDenied(){Fixture f=new Fixture();Grant g=f.grant();eq(Decision.ELIGIBLE_PREVIEW_ONLY,f.resolve(g));eq(Decision.DENIED,f.resolve(g));}
    public static void nonceMismatch(){Fixture f=new Fixture();eq(Decision.DENIED,f.resolve(f.g("synthetic_key",hex(99),f.principal.uid,f.principal.sessionId,f.principal.profileId,f.principal.targetExam,1,true)));}
    public static void signedButWrongPrincipal(){for(String field:Arrays.asList("uid","session","profile","exam","paper")){Fixture f=new Fixture();Principal p=f.principal;Grant g=f.g("synthetic_key",f.challenge.nonce,field.equals("uid")?"other":p.uid,field.equals("session")?"other":p.sessionId,field.equals("profile")?"other":p.profileId,field.equals("exam")?"JEE_ADVANCED":p.targetExam,field.equals("paper")?2:1,true);eq(Decision.DENIED,f.resolve(g));}}
    public static void currentIdentityChanged(){Fixture f=new Fixture();Grant g=f.grant();Principal other=new Principal(f.principal.uid,"changed",f.principal.profileId,f.principal.targetExam,Auth.ONLINE_ACTIVE);eq(Decision.AUTH_REQUIRED,f.engine.complete(f.challenge,other,g,sign(g,KEY),f.bytes));}
    public static void accountProfileNotAuthorized(){Fixture f=new Fixture();Principal p=f.principal;eq(Decision.DENIED,f.resolve(f.g("synthetic_key",f.challenge.nonce,p.uid,p.sessionId,p.profileId,p.targetExam,1,false)));}
    public static void tamperedPaperRejected(){Fixture f=new Fixture();f.bytes.get(0)[0]^=1;eq(Decision.DENIED,f.resolve());}
    public static void wrongClaimMetadataRejected(){Fixture f=new Fixture();f.claims.set(0,new PaperClaim(MAIN.assessmentId,MAIN.slotId,MAIN.sha256,2027,2,SYL,MAIN.policyId,Publication.PUBLISHED_INDEPENDENTLY_APPROVED));eq(Decision.DENIED,f.resolve());}
    public static void wrongSlotRejected(){Fixture f=new Fixture();f.claims.set(0,new PaperClaim(MAIN.assessmentId,mainSlot(DATE.plusWeeks(1)).id(),MAIN.sha256,2027,1,SYL,MAIN.policyId,Publication.PUBLISHED_INDEPENDENTLY_APPROVED));eq(Decision.DENIED,f.resolve());}
    public static void wrongSignedDigest(){Fixture f=new Fixture();f.claims.set(0,new PaperClaim(MAIN.assessmentId,MAIN.slotId,hex(17),2027,1,SYL,MAIN.policyId,Publication.PUBLISHED_INDEPENDENTLY_APPROVED));eq(Decision.DENIED,f.resolve());}
    public static void slowOrRollbackDenied(){for(long t:new long[]{999,11_001}){Fixture f=new Fixture();f.time.set(t);eq(Decision.DENIED,f.resolve());}}
    public static void invalidExpiryDenied(){for(long delta:new long[]{0,100,30_001}){Fixture f=new Fixture();f.expiry=f.server+delta;eq(Decision.DENIED,f.resolve());}}
    public static void beforeOpen(){Fixture f=new Fixture();f.server=MAIN.opens.toEpochMilli()-500;f.expiry=f.server+30_000;eq(Decision.UPCOMING,f.resolve());}
    public static void openingBoundaryUncertain(){Fixture f=new Fixture();f.server=MAIN.opens.toEpochMilli()-100;f.expiry=f.server+30_000;eq(Decision.WINDOW_UNCERTAIN,f.resolve());}
    public static void closingBoundaryUncertain(){Fixture f=new Fixture();f.server=MAIN.closes.toEpochMilli()-100;f.expiry=f.server+30_000;eq(Decision.WINDOW_UNCERTAIN,f.resolve());}
    public static void atCloseDenied(){Fixture f=new Fixture();f.server=MAIN.closes.toEpochMilli();f.expiry=f.server+30_000;eq(Decision.CLOSED,f.resolve());}
    public static void foreignChallengeRejected(){Fixture f=new Fixture();Grant g=f.grant();JeeSundayAdmission other=new JeeSundayAdmission(Collections.singletonMap("synthetic_key",KEY.getPublic()),f.time::get);eq(Decision.DENIED,other.complete(f.challenge,f.principal,g,sign(g,KEY),f.bytes));}
    public static void grantMutationIsolation(){Fixture f=new Fixture();Grant g=f.grant();f.claims.clear();eq(Decision.ELIGIBLE_PREVIEW_ONLY,f.resolve(g));}
    public static void main(String[] args)throws Exception{
        List<java.lang.reflect.Method> methods=new ArrayList<>();
        for(java.lang.reflect.Method m:JeeSundayAdmissionChecks.class.getDeclaredMethods())if(java.lang.reflect.Modifier.isPublic(m.getModifiers())&&java.lang.reflect.Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class)methods.add(m);
        methods.sort(Comparator.comparing(java.lang.reflect.Method::getName));
        for(java.lang.reflect.Method m:methods){m.invoke(null);System.out.println("PASS "+m.getName());}
        System.out.println("TOTAL "+methods.size()+"/"+methods.size()+" PASS");
    }
}
