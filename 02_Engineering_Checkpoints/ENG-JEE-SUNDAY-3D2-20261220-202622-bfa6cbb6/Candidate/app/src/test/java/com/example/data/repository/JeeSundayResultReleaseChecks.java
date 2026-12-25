package com.example.data.repository;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.security.*;
import static com.example.data.repository.JeeSundayResultRelease.*;
import static com.example.data.repository.JeeSundayAdmission.Auth;
import com.example.data.repository.JeeSundayAdmission.Principal;
import static com.example.data.repository.JeeSundayPaperContract.*;
import static com.example.data.repository.JeeFrozenPaperV2.*;
import static com.example.data.repository.JeeSundayScoring.*;

public final class JeeSundayResultReleaseChecks {
    private static final LocalDate DATE=LocalDate.of(2026,12,27);
    private static final String SYL=String.format(Locale.ROOT,"%064x",2027);
    private static void check(boolean pass){if(!pass)throw new AssertionError("Check failed");}
    private static void reject(Runnable r){try{r.run();}catch(IllegalArgumentException expected){return;}throw new AssertionError("Expected rejection");}
    private static List<Section> advSections(){
        List<Section> s=new ArrayList<>();
        for(Subject subject:Subject.values()){
            s.add(new Section(subject,Kind.SINGLE_CHOICE,1,3,1,false));
            s.add(new Section(subject,Kind.MULTIPLE_CHOICE,1,4,2,true));
            s.add(new Section(subject,Kind.DECIMAL_RANGE,1,4,0,false));
        }return s;
    }
    private static JeeFrozenPaperV2 fixture(Slot slot,int offset,List<Section> sections){
        List<Selection> rows=new ArrayList<>();Map<String,Binding> bindings=new HashMap<>();int ix=offset;
        for(int n=0;n<sections.size();n++){
            Section s=sections.get(n);
            for(int j=0;j<s.count;j++){
                String id="synthetic_score_"+(++ix);List<Option> opts=new ArrayList<>();int mask=0;
                BigDecimal lo=null,hi=null;
                if(s.kind==Kind.SINGLE_CHOICE||s.kind==Kind.MULTIPLE_CHOICE){
                    for(int k=0;k<4;k++)opts.add(new Option(id+"_o"+k,String.valueOf((char)('A'+k)),"Synthetic option "+k));
                    mask=s.kind==Kind.SINGLE_CHOICE?2:7;
                }else{
                    lo=new BigDecimal(s.kind==Kind.INTEGER?(j%2==0?"0":"-12"):"1.70");
                    hi=s.kind==Kind.INTEGER?lo:new BigDecimal("1.75");
                }
                Content c=new Content(id,"synthetic_concept_"+ix,s.subject,s.kind,"Synthetic prompt","Synthetic explanation",opts,mask,lo,hi);
                String rev=String.format(Locale.ROOT,"%064x",ix);
                rows.add(new Selection(new Item(id,rev,slot.exam,s.subject,s.kind,n),c));
                bindings.put(id,new Binding(id,rev,c.payloadSha256(),"synthetic_"+ix,slot.exam,2027,1,SYL));
            }
        }
        return capture("synthetic_scoring_"+offset,slot,2027,1,SYL,"synthetic_scoring_policy",
            slot.opens.minusSeconds(3600),sections,rows,bindings);
    }
    private static JeeFrozenPaperV2 main(){return fixture(mainSlot(DATE),0,main2027Sections());}
    private static JeeFrozenPaperV2 adv(int n,int offset){return fixture(advancedSlots(DATE,Duration.ofMinutes(270)).get(n-1),offset,advSections());}
    private static Submission submitted(JeeFrozenPaperV2 p){
        long t=p.opens.toEpochMilli();
        return new Submission("session_"+p.assessmentId,"synthetic_student",p.assessmentId,p.sha256,"SUBMITTED",t,p.closes.toEpochMilli(),t+5000,t+5000);
    }
    private static Result score(JeeFrozenPaperV2 p,Response... rows){Submission s=submitted(p);return score(p,s,Arrays.asList(rows));}
    private static Result score(JeeFrozenPaperV2 p,Submission s,List<Response> rows){
        return JeeSundayScoring.score(p,p.sha256,"synthetic_student",s,rows,s.lastActionAt);
    }
    private static Response response(JeeFrozenPaperV2 p,int index,JeeTypedResponse t){
        return new Response(submitted(p).sessionId,p.questions().get(index).id,t.type.name(),t.value,p.opens.toEpochMilli()+1000);
    }
    private static Response choice(JeeFrozenPaperV2 p,int index,int... options){
        QuestionView q=p.questions().get(index);List<String> ids=new ArrayList<>();
        for(int i:options)ids.add(q.options.get(i).id);
        return response(p,index,JeeTypedResponse.choices(q,ids));
    }
    private static Response num(JeeFrozenPaperV2 p,int index,String value){return response(p,index,JeeTypedResponse.number(p.questions().get(index),value));}
    private static final KeyPair KEY=key();
    private static KeyPair key(){
        try{KeyPairGenerator g=KeyPairGenerator.getInstance("RSA");g.initialize(2048);return g.generateKeyPair();}
        catch(GeneralSecurityException e){throw new AssertionError(e);}
    }
    private static byte[] sign(Grant g){
        try{Signature s=Signature.getInstance("SHA256withRSA");s.initSign(KEY.getPrivate());s.update(g.canonical());return s.sign();}
        catch(GeneralSecurityException e){throw new AssertionError(e);}
    }
    private static class G {
        final JeeFrozenPaperV2 p=main();final Result result=score(p,choice(p,0,1));final Target target=JeeSundayResultRelease.main(result,mainSlot(DATE));
        final long time=target.releaseAt;final Principal principal=new Principal("synthetic_uid","synthetic_auth","synthetic_student","JEE_MAIN",Auth.ONLINE_ACTIVE);
        final JeeSundayResultRelease policy=new JeeSundayResultRelease(Collections.singletonMap("synthetic_key",KEY.getPublic()));
        Grant grant(){return new Grant("synthetic_key",principal.uid,principal.sessionId,principal.profileId,target.exam,target.firstSlotId,"",target.resultSha256,time,time,time+30_000);}
        Decision eval(Grant g){return policy.evaluate(target,principal,time,g,sign(g));}
    }
    public static void exactBoundaryAllowsOnlyPreview(){G x=new G();check(x.eval(x.grant())==Decision.ELIGIBLE_PREVIEW_ONLY);}
    public static void beforeBoundaryDenied(){G x=new G();Grant g=x.grant();check(x.policy.evaluate(x.target,x.principal,x.time-1,g,sign(g))==Decision.BEFORE_RELEASE);}
    public static void defaultNoAuthority(){G x=new G();Grant g=x.grant();check(new JeeSundayResultRelease().evaluate(x.target,x.principal,x.time,g,sign(g))==Decision.AUTHORITY_UNAVAILABLE);}
    public static void invalidPrincipalDenied(){G x=new G();Grant g=x.grant();for(Auth a:Auth.values())if(a!=Auth.ONLINE_ACTIVE)check(x.policy.evaluate(x.target,new Principal("synthetic_uid","synthetic_auth","synthetic_student","JEE_MAIN",a),x.time,g,sign(g))==Decision.AUTH_REQUIRED);}
    public static void wrongProfileScopeDenied(){G x=new G();Grant g=x.grant();check(x.policy.evaluate(x.target,new Principal("synthetic_uid","synthetic_auth","other","JEE_MAIN",Auth.ONLINE_ACTIVE),x.time,g,sign(g))==Decision.SCOPE_BLOCKED);check(x.policy.evaluate(x.target,new Principal("synthetic_uid","synthetic_auth","synthetic_student","JEE_ADVANCED",Auth.ONLINE_ACTIVE),x.time,g,sign(g))==Decision.SCOPE_BLOCKED);}
    public static void authSessionAndUidBound(){G x=new G();Grant g=x.grant();check(x.policy.evaluate(x.target,new Principal("other","synthetic_auth","synthetic_student","JEE_MAIN",Auth.ONLINE_ACTIVE),x.time,g,sign(g))==Decision.DENIED);check(x.policy.evaluate(x.target,new Principal("synthetic_uid","other","synthetic_student","JEE_MAIN",Auth.ONLINE_ACTIVE),x.time,g,sign(g))==Decision.DENIED);}
    public static void wrongResultAndSlotDenied(){G x=new G();Grant g=x.grant();check(x.eval(new Grant(g.keyId,g.uid,g.authSession,g.profileId,g.exam,g.firstSlotId,"",SYL,g.releaseAt,g.issuedAt,g.expiresAt))==Decision.DENIED);check(x.eval(new Grant(g.keyId,g.uid,g.authSession,g.profileId,g.exam,"other","",g.resultSha256,g.releaseAt,g.issuedAt,g.expiresAt))==Decision.DENIED);}
    public static void forgedSignatureDenied(){G x=new G();Grant g=x.grant();byte[] sig=sign(g);sig[0]^=1;check(x.policy.evaluate(x.target,x.principal,x.time,g,sig)==Decision.DENIED);}
    public static void unknownPinDenied(){G x=new G();Grant g=x.grant();check(new JeeSundayResultRelease(Collections.singletonMap("other",KEY.getPublic())).evaluate(x.target,x.principal,x.time,g,sign(g))==Decision.DENIED);}
    public static void signedTimeAndExpiryDenied(){G x=new G();Grant g=x.grant();check(x.policy.evaluate(x.target,x.principal,g.expiresAt,g,sign(g))==Decision.DENIED);for(long t:new long[]{x.time-1,x.time+1})check(x.eval(new Grant(g.keyId,g.uid,g.authSession,g.profileId,g.exam,g.firstSlotId,"",g.resultSha256,g.releaseAt,t,x.time+30_000))==Decision.DENIED);check(x.eval(new Grant(g.keyId,g.uid,g.authSession,g.profileId,g.exam,g.firstSlotId,"",g.resultSha256,g.releaseAt,g.issuedAt,g.expiresAt+1))==Decision.DENIED);}
    public static void advancedBothRequired(){
        JeeFrozenPaperV2 a=adv(1,100),b=adv(2,200);Result ar=score(a),br=score(b);Combined c=combine(a,ar,b,br);
        List<Slot> slots=advancedSlots(DATE,Duration.ofMinutes(270));
        Target t=JeeSundayResultRelease.advanced(ar,slots.get(0),br,slots.get(1),c);
        G x=new G();Principal p=new Principal("synthetic_uid","synthetic_auth","synthetic_student","JEE_ADVANCED",Auth.ONLINE_ACTIVE);
        Grant g=new Grant("synthetic_key",p.uid,p.sessionId,p.profileId,t.exam,t.firstSlotId,t.secondSlotId,t.resultSha256,t.releaseAt,t.releaseAt,t.releaseAt+30_000);
        check(x.policy.evaluate(t,p,t.releaseAt,g,sign(g))==Decision.ELIGIBLE_PREVIEW_ONLY);
        check(x.policy.evaluate(t,p,t.releaseAt-1,g,sign(g))==Decision.BEFORE_RELEASE);
        Grant single=new Grant(g.keyId,g.uid,g.authSession,g.profileId,g.exam,g.firstSlotId,g.secondSlotId,ar.sha256,g.releaseAt,g.issuedAt,g.expiresAt);
        check(x.policy.evaluate(t,p,t.releaseAt,single,sign(single))==Decision.DENIED);
        reject(()->JeeSundayResultRelease.main(ar,slots.get(0)));
        reject(()->JeeSundayResultRelease.advanced(br,slots.get(1),ar,slots.get(0),c));
    }
    public static void canonicalProjectionDeterministic(){
        JeeFrozenPaperV2 p=main();Response a=choice(p,0,1),b=num(p,20,"0");
        Result x=score(p,a,b),y=score(p,b,a);
        byte[] first=JeeSundayResultEvidence.paper(x),second=JeeSundayResultEvidence.paper(y);check(Arrays.equals(first,second));first[0]^=1;
        check(Arrays.equals(second,JeeSundayResultEvidence.paper(x)));
    }
    public static void projectionChangesForSameMarks(){
        JeeFrozenPaperV2 p=main();Result a=score(p,choice(p,0,0)),b=score(p,choice(p,0,2));
        check(a.total.marks==b.total.marks&&!Arrays.equals(JeeSundayResultEvidence.paper(a),JeeSundayResultEvidence.paper(b)));
    }
    public static void combinedProjectionBindsBoth(){
        JeeFrozenPaperV2 a=adv(1,100),b=adv(2,200);Result ar=score(a),br=score(b),other=score(b,choice(b,1,0));
        Combined x=combine(a,ar,b,br),y=combine(a,ar,b,other);
        check(Arrays.equals(JeeSundayResultEvidence.combined(x),JeeSundayResultEvidence.combined(combine(a,ar,b,br))));
        check(!Arrays.equals(JeeSundayResultEvidence.combined(x),JeeSundayResultEvidence.combined(y)));
    }
    public static void main(String[] args)throws Exception{
        List<java.lang.reflect.Method> methods=new ArrayList<>();
        for(java.lang.reflect.Method m:JeeSundayResultReleaseChecks.class.getDeclaredMethods())if(java.lang.reflect.Modifier.isPublic(m.getModifiers())&&java.lang.reflect.Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class)methods.add(m);
        methods.sort(Comparator.comparing(java.lang.reflect.Method::getName));
        for(java.lang.reflect.Method m:methods){m.invoke(null);System.out.println("PASS "+m.getName());}
        System.out.println("TOTAL "+methods.size()+"/"+methods.size()+" PASS");
    }
}
