package com.example.data.repository;

import java.io.*;
import java.security.*;
import java.security.interfaces.RSAPublicKey;
import java.math.BigInteger;
import java.util.*;
import static com.example.data.repository.JeeSundayPaperContract.*;
import static com.example.data.repository.JeeSundayScoring.*;

/** Status-only release boundary. No transport, deployed signer, trusted clock or actual result disclosure.
 * A caller must independently authenticate the principal and obtain authoritative time. Never use device wall time. */
public final class JeeSundayResultRelease {
    public enum Decision { AUTH_REQUIRED, SCOPE_BLOCKED, BEFORE_RELEASE, AUTHORITY_UNAVAILABLE, DENIED, ELIGIBLE_PREVIEW_ONLY }
    private static final long MAX_GRANT_MS=30_000;
    private final Map<String,RSAPublicKey> pins;
    public JeeSundayResultRelease(){this(Collections.emptyMap());}
    public JeeSundayResultRelease(Map<String,PublicKey> keys){
        Map<String,RSAPublicKey> out=new HashMap<>();
        for(Map.Entry<String,PublicKey> e:Objects.requireNonNull(keys).entrySet()){
            id(e.getKey());
            if(!(e.getValue() instanceof RSAPublicKey))throw new IllegalArgumentException("RSA key required");
            RSAPublicKey key=(RSAPublicKey)e.getValue();
            require(key.getModulus().bitLength()>=2048&&key.getModulus().bitLength()<=4096
                    &&BigInteger.valueOf(65537).equals(key.getPublicExponent()),"Invalid pinned key");
            out.put(e.getKey(),key);
        }
        pins=Collections.unmodifiableMap(out);
    }
    private static void require(boolean p,String m){if(!p)throw new IllegalArgumentException(m);}
    private static String id(String s){require(s!=null&&s.matches("[A-Za-z0-9._:@-]{1,160}"),"Invalid identity");return s;}
    private static String sha(String s){require(s!=null&&s.matches("[0-9a-f]{64}"),"Invalid digest");return s;}
    public static final class Target {
        public final String studentId, exam, firstSlotId, secondSlotId, resultSha256;
        public final long releaseAt;
        private Target(String student, String exam,String first,String second,String hash,long release){
            studentId=id(student);this.exam=exam;firstSlotId=id(first);secondSlotId=second.isEmpty()?"":id(second);
            resultSha256=sha(hash);require(release>=0,"Invalid release time");releaseAt=release;
        }
    }
    private static void match(Result r,Slot s){
        require(r.exam==s.exam&&r.paperNumber==s.paperNumber&&r.slotId.equals(s.id()),"Wrong result slot");
    }
    public static Target main(Result r,Slot s){
        match(r,s);require(s.exam==Exam.JEE_MAIN&&s.paperNumber==1,"Main result required");
        return new Target(r.submission.studentId,s.exam.name(),s.id(),"",r.sha256,s.results.toEpochMilli());
    }
    public static Target advanced(Result a,Slot x,Result b,Slot y,Combined c){
        match(a,x);match(b,y);
        require(x.exam==Exam.JEE_ADVANCED&&y.exam==Exam.JEE_ADVANCED&&x.paperNumber==1&&y.paperNumber==2
                &&x.results.equals(y.results)&&x.closes.isBefore(y.opens)&&a.submission.studentId.equals(b.submission.studentId)
                &&!a.submission.sessionId.equals(b.submission.sessionId)
                &&c.firstResultSha256.equals(a.sha256)&&c.secondResultSha256.equals(b.sha256),"Wrong Advanced result pair");
        return new Target(a.submission.studentId,x.exam.name(),x.id(),y.id(),c.sha256,x.results.toEpochMilli());
    }
    /** Wire payload: independently authenticated signer must verify exact final authorized persisted result and release policy.
     * Domain separated from admission. No private key accepted or stored by this class. */
    public static final class Grant {
        public final String keyId,uid,authSession,profileId,exam,firstSlotId,secondSlotId,resultSha256;
        public final long releaseAt,issuedAt,expiresAt;
        public Grant(String keyId,String uid,String authSession,String profileId,String exam,String firstSlotId,
                     String secondSlotId,String resultSha256,long releaseAt,long issuedAt,long expiresAt){
            this.keyId=id(keyId);this.uid=id(uid);this.authSession=id(authSession);this.profileId=id(profileId);
            require("JEE_MAIN".equals(exam)||"JEE_ADVANCED".equals(exam),"Invalid exam");this.exam=exam;
            this.firstSlotId=id(firstSlotId);this.secondSlotId=Objects.requireNonNull(secondSlotId);
            if("JEE_MAIN".equals(exam))require(secondSlotId.isEmpty(),"Unexpected second slot");else id(secondSlotId);
            this.resultSha256=sha(resultSha256);this.releaseAt=releaseAt;this.issuedAt=issuedAt;this.expiresAt=expiresAt;
        }
        public byte[] canonical(){
            try {
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                try(DataOutputStream out=new DataOutputStream(bytes)){
                    for(String s:Arrays.asList("PREPVIA-JEE-RESULT-RELEASE-PREVIEW-V1",keyId,uid,authSession,
                            profileId,exam,firstSlotId,secondSlotId,resultSha256))out.writeUTF(s);
                    out.writeLong(releaseAt);out.writeLong(issuedAt);out.writeLong(expiresAt);
                }return bytes.toByteArray();
            }catch(IOException ex){throw new IllegalStateException("Release encoding failed",ex);}
        }
    }
    /** Reusable, short-lived read-only status proof, not a start/write token or bearer authorization.
     * trustedNow must be fresh external authenticated server time, not a local clock. */
    public Decision evaluate(Target target,JeeSundayAdmission.Principal principal,long trustedNow,Grant grant,byte[] signature){
        if(principal==null||principal.auth!=JeeSundayAdmission.Auth.ONLINE_ACTIVE)return Decision.AUTH_REQUIRED;
        try{id(principal.uid);id(principal.sessionId);id(principal.profileId);}catch(IllegalArgumentException e){return Decision.AUTH_REQUIRED;}
        if(target==null||!target.exam.equals(principal.targetExam)||!target.studentId.equals(principal.profileId))return Decision.SCOPE_BLOCKED;
        if(trustedNow<0)return Decision.DENIED;
        if(trustedNow<target.releaseAt)return Decision.BEFORE_RELEASE;
        if(pins.isEmpty()||grant==null||signature==null)return Decision.AUTHORITY_UNAVAILABLE;
        RSAPublicKey key=pins.get(grant.keyId);
        if(key==null||signature.length!=(key.getModulus().bitLength()+7)/8)return Decision.DENIED;
        if(!grant.uid.equals(principal.uid)||!grant.authSession.equals(principal.sessionId)||!grant.profileId.equals(principal.profileId)
                ||!grant.exam.equals(target.exam)||!grant.firstSlotId.equals(target.firstSlotId)||!grant.secondSlotId.equals(target.secondSlotId)
                ||!grant.resultSha256.equals(target.resultSha256)||grant.releaseAt!=target.releaseAt
                ||grant.issuedAt<grant.releaseAt||grant.issuedAt>trustedNow||grant.expiresAt<=trustedNow
                ||grant.expiresAt-grant.issuedAt>MAX_GRANT_MS)return Decision.DENIED;
        try{
            Signature verifier=Signature.getInstance("SHA256withRSA");verifier.initVerify(key);verifier.update(grant.canonical());
            return verifier.verify(signature.clone())?Decision.ELIGIBLE_PREVIEW_ONLY:Decision.DENIED;
        }catch(GeneralSecurityException e){return Decision.DENIED;}
    }
}
