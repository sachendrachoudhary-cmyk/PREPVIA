package com.example.data.repository;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.util.*;
import java.util.function.LongSupplier;
import static com.example.data.repository.JeeSundayPaperContract.*;

/**
 * Candidate-only read-only Sunday admission policy. A signed decision is NOT a session,
 * a content approval, or a publication operation. No production keys, network, Room or UI wiring.
 * The deployment must pin a separately verified authority key, authenticate the backend request,
 * and supply platform monotonic elapsed time. Never infer authority from a local flag/database row.
 */
public final class JeeSundayAdmission {
    private static final String DOMAIN = "PREPVIA-JEE-SUNDAY-ADMISSION-PREVIEW-V1";
    private static final long MAX_ROUND_TRIP_MS = 10_000, MAX_GRANT_LIFETIME_MS = 30_000;
    public enum Route { NEET_LEGACY, JEE_MAIN, JEE_ADVANCED, BLOCK_UNKNOWN }
    public enum Auth { ONLINE_ACTIVE, OFFLINE, GUEST, DEVELOPMENT, UNAVAILABLE }
    public enum Publication { PUBLISHED_INDEPENDENTLY_APPROVED, DRAFT, HELD, REVOKED, APPROVED_NOT_PUBLISHED }
    public enum Decision {
        AUTH_REQUIRED, SCOPE_BLOCKED, AUTHORITY_UNAVAILABLE, DENIED, UPCOMING,
        WINDOW_UNCERTAIN, CLOSED, ELIGIBLE_PREVIEW_ONLY
    }
    public static Route route(String exactProfileExam) {
        if ("NEET".equals(exactProfileExam)) return Route.NEET_LEGACY;
        if ("JEE_MAIN".equals(exactProfileExam)) return Route.JEE_MAIN;
        if ("JEE_ADVANCED".equals(exactProfileExam)) return Route.JEE_ADVANCED;
        return Route.BLOCK_UNKNOWN;
    }
    private static String id(String s) {
        if (s == null || !s.matches("[A-Za-z0-9._:@-]{1,160}"))
            throw new IllegalArgumentException("Missing or invalid identity");
        return s;
    }
    private static String sha(String s) {
        if (s == null || !s.matches("[0-9a-f]{64}")) throw new IllegalArgumentException("Invalid digest");
        return s;
    }
    public static final class Principal {
        public final String uid, sessionId, profileId, targetExam;
        public final Auth auth;
        // Snapshot from identity/profile adapter, never a substitute for backend token verification.
        public Principal(String uid, String sessionId, String profileId, String targetExam, Auth auth) {
            this.uid=uid; this.sessionId=sessionId; this.profileId=profileId;
            this.targetExam=targetExam; this.auth=Objects.requireNonNull(auth);
        }
        private boolean valid() {
            if(auth!=Auth.ONLINE_ACTIVE) return false;
            try { id(uid);id(sessionId);id(profileId); return true; }
            catch(IllegalArgumentException e) { return false; }
        }
        private boolean same(Principal other) {
            return other!=null && other.valid() && auth==other.auth && Objects.equals(uid,other.uid)
                && Objects.equals(sessionId,other.sessionId) && Objects.equals(profileId,other.profileId)
                && Objects.equals(targetExam,other.targetExam);
        }
    }
    public static final class PaperRequest {
        public final String assessmentId;
        public final Slot slot;
        public PaperRequest(String assessmentId, Slot slot) { this.assessmentId=id(assessmentId); this.slot=Objects.requireNonNull(slot); }
    }
    public static final class PaperClaim {
        public final String assessmentId, slotId, paperSha256, syllabusSha256, policyId;
        public final int syllabusYear, syllabusRevision;
        public final Publication publication;
        public PaperClaim(String assessmentId, String slotId, String paperSha256, int year, int revision,
                          String syllabusSha256, String policyId, Publication publication) {
            this.assessmentId=id(assessmentId); this.slotId=id(slotId); this.paperSha256=sha(paperSha256);
            if(year<2000 || year>2100 || revision<=0) throw new IllegalArgumentException("Invalid syllabus identity");
            this.syllabusYear=year; this.syllabusRevision=revision; this.syllabusSha256=sha(syllabusSha256);
            this.policyId=id(policyId); this.publication=Objects.requireNonNull(publication);
        }
    }
    /** Wire fields for the independently authenticated signer; canonical() is a public encoding, not a signer. */
    public static final class Grant {
        public final String keyId, nonce, uid, sessionId, profileId, targetExam;
        public final int requestedPaper;
        public final long serverTimeMs, expiresAtMs;
        public final boolean accountAndProfileAuthorized;
        public final List<PaperClaim> papers;
        public Grant(String keyId,String nonce,String uid,String sessionId,String profileId,String targetExam,
                     int requestedPaper,long serverTimeMs,long expiresAtMs,boolean accountAndProfileAuthorized,List<PaperClaim> papers) {
            this.keyId=id(keyId); this.nonce=sha(nonce); this.uid=id(uid); this.sessionId=id(sessionId);
            this.profileId=id(profileId); this.targetExam=id(targetExam); this.requestedPaper=requestedPaper;
            this.serverTimeMs=serverTimeMs; this.expiresAtMs=expiresAtMs;
            this.accountAndProfileAuthorized=accountAndProfileAuthorized;
            if(papers==null || papers.isEmpty() || papers.size()>2) throw new IllegalArgumentException("Wrong paper count");
            List<PaperClaim> copy=new ArrayList<>(papers);
            for(PaperClaim p:copy) Objects.requireNonNull(p);
            this.papers=Collections.unmodifiableList(copy);
        }
        public byte[] canonical() {
            try {
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                try(DataOutputStream out=new DataOutputStream(bytes)) {
                    // All strings checked ASCII; writeUTF uses unsigned 2-byte byte length followed by bytes.
                    out.writeUTF(DOMAIN); out.writeUTF(keyId); out.writeUTF(nonce);out.writeUTF(uid);
                    out.writeUTF(sessionId);out.writeUTF(profileId);out.writeUTF(targetExam);
                    out.writeInt(requestedPaper);out.writeLong(serverTimeMs);out.writeLong(expiresAtMs);
                    out.writeBoolean(accountAndProfileAuthorized);out.writeInt(papers.size());
                    for(PaperClaim p:papers) {
                        out.writeUTF(p.assessmentId);out.writeUTF(p.slotId);out.writeUTF(p.paperSha256);
                        out.writeInt(p.syllabusYear);out.writeInt(p.syllabusRevision);
                        out.writeUTF(p.syllabusSha256);out.writeUTF(p.policyId);out.writeUTF(p.publication.name());
                    }
                }
                return bytes.toByteArray();
            } catch(IOException e) { throw new IllegalStateException("Canonical encoding unavailable",e); }
        }
    }
    public static final class Challenge {
        public final String nonce;
        public final Principal principal;
        public final List<PaperRequest> papers;
        public final int requestedPaper;
        private final long startedAtElapsed;
        private final JeeSundayAdmission owner;
        private boolean consumed;
        private Challenge(String nonce,Principal principal,List<PaperRequest> papers,int selected,long started,JeeSundayAdmission owner) {
            this.nonce=nonce; this.principal=principal; this.papers=Collections.unmodifiableList(new ArrayList<>(papers));
            this.requestedPaper=selected; this.startedAtElapsed=started; this.owner=owner;
        }
    }
    public static final class Begin {
        public final Decision blocked;
        public final Challenge challenge;
        private Begin(Decision blocked,Challenge challenge) { this.blocked=blocked;this.challenge=challenge; }
    }
    private final Map<String,PublicKey> pinned;
    private final LongSupplier monotonicMs;
    private final SecureRandom random = new SecureRandom();
    /** Keys must come from approved deployment configuration, never from the response or user. Empty means deny. */
    public JeeSundayAdmission(Map<String,PublicKey> pinned,LongSupplier monotonicMs) {
        this.pinned=Collections.unmodifiableMap(new HashMap<>(Objects.requireNonNull(pinned)));
        this.monotonicMs=Objects.requireNonNull(monotonicMs);
        for(Map.Entry<String,PublicKey> e:this.pinned.entrySet()) {
            id(e.getKey());
            if(!(e.getValue() instanceof RSAPublicKey)) throw new IllegalArgumentException("RSA key required");
            RSAPublicKey rsa=(RSAPublicKey)e.getValue();
            if(rsa.getModulus().bitLength()<2048 || rsa.getModulus().bitLength()>4096 ||
                    !rsa.getPublicExponent().equals(java.math.BigInteger.valueOf(65537)))
                throw new IllegalArgumentException("Invalid authority key parameters");
        }
    }
    private boolean matchesRequests(Principal p,List<PaperRequest> papers,int selected) {
        if(papers==null) return false;
        Route route=route(p.targetExam);
        int need=route==Route.JEE_MAIN?1:route==Route.JEE_ADVANCED?2:0;
        if(need==0 || papers.size()!=need || selected<1 || selected>need) return false;
        Set<String> ids=new HashSet<>();
        for(int i=0;i<need;i++) {
            PaperRequest r=papers.get(i);
            if(r==null || r.slot.paperNumber!=i+1 || !r.slot.acceptsProfile(p.targetExam) || !ids.add(r.assessmentId)) return false;
        }
        if(need==2) {
            Slot x=papers.get(0).slot,y=papers.get(1).slot;
            if(!x.closes.isBefore(y.opens) || !x.results.equals(y.results) ||
               !x.opens.atZone(SundayExamSchedule.INDIA_ZONE).toLocalDate().equals(y.opens.atZone(SundayExamSchedule.INDIA_ZONE).toLocalDate())) return false;
        }
        return true;
    }
    public Begin begin(Principal principal,List<PaperRequest> papers,int requestedPaper) {
        if(principal==null || !principal.valid()) return new Begin(Decision.AUTH_REQUIRED,null);
        List<PaperRequest> copy=papers==null?null:new ArrayList<>(papers);
        if(!matchesRequests(principal,copy,requestedPaper)) return new Begin(Decision.SCOPE_BLOCKED,null);
        if(pinned.isEmpty()) return new Begin(Decision.AUTHORITY_UNAVAILABLE,null);
        try {
            long t=monotonicMs.getAsLong();if(t<0) return new Begin(Decision.AUTHORITY_UNAVAILABLE,null);
            byte[] nonce=new byte[32];random.nextBytes(nonce);
            StringBuilder h=new StringBuilder(64);
            for(byte b:nonce) h.append(String.format(Locale.ROOT,"%02x",b&255));
            return new Begin(null,new Challenge(h.toString(),principal,copy,requestedPaper,t,this));
        } catch(RuntimeException e){return new Begin(Decision.AUTHORITY_UNAVAILABLE,null);}
    }
    private boolean signatureValid(Grant grant,byte[] signature) {
        try {
            PublicKey key=pinned.get(grant.keyId);
            if(key==null || signature==null || signature.length<256 || signature.length>512) return false;
            Signature verifier=Signature.getInstance("SHA256withRSA");verifier.initVerify(key);
            verifier.update(grant.canonical());return verifier.verify(signature.clone());
        } catch(Exception e){return false;}
    }
    /** Consume one challenge. Fresh signed time establishes an interval, not trust in user's wall clock.
     * Returns only a UI state; never exposes payload, digest, keys, score or a reusable admission token.
     */
    public Decision complete(Challenge challenge,Principal current,Grant grant,byte[] signature,List<byte[]> localPaperBytes) {
        if(challenge==null || challenge.owner!=this) return Decision.DENIED;
        synchronized(challenge) {if(challenge.consumed) return Decision.DENIED;challenge.consumed=true;}
        try {
            if(!challenge.principal.same(current)) return Decision.AUTH_REQUIRED;
            long received=monotonicMs.getAsLong();
            if(received<challenge.startedAtElapsed || received-challenge.startedAtElapsed>MAX_ROUND_TRIP_MS) return Decision.DENIED;
            long elapsed=received-challenge.startedAtElapsed;
            if(grant==null || !signatureValid(grant,signature)) return Decision.AUTHORITY_UNAVAILABLE;
            if(!grant.accountAndProfileAuthorized || !grant.nonce.equals(challenge.nonce) ||
               !grant.uid.equals(current.uid) || !grant.sessionId.equals(current.sessionId) ||
               !grant.profileId.equals(current.profileId) || !grant.targetExam.equals(current.targetExam) ||
               grant.requestedPaper!=challenge.requestedPaper) return Decision.DENIED;
            if(grant.serverTimeMs<0 || grant.expiresAtMs<=grant.serverTimeMs ||
               grant.expiresAtMs-grant.serverTimeMs>MAX_GRANT_LIFETIME_MS) return Decision.DENIED;
            long upper=Math.addExact(grant.serverTimeMs,elapsed);
            if(upper>=grant.expiresAtMs || grant.papers.size()!=challenge.papers.size() ||
               localPaperBytes==null || localPaperBytes.size()!=challenge.papers.size()) return Decision.DENIED;
            List<JeeFrozenPaperV2> restored=new ArrayList<>();
            for(int i=0;i<challenge.papers.size();i++) {
                PaperRequest expected=challenge.papers.get(i);PaperClaim claim=grant.papers.get(i);
                if(claim.publication!=Publication.PUBLISHED_INDEPENDENTLY_APPROVED ||
                   !claim.assessmentId.equals(expected.assessmentId) || !claim.slotId.equals(expected.slot.id())) return Decision.DENIED;
                JeeFrozenPaperV2 p=JeeFrozenPaperV2.restore(localPaperBytes.get(i),claim.paperSha256,expected.assessmentId,expected.slot);
                if(p.syllabusYear!=claim.syllabusYear || p.syllabusRevision!=claim.syllabusRevision ||
                   !p.syllabusSha256.equals(claim.syllabusSha256) || !p.policyId.equals(claim.policyId) ||
                   p.createdAt.toEpochMilli()>grant.serverTimeMs) return Decision.DENIED;
                restored.add(p);
            }
            if(restored.size()==2) JeeFrozenPaperV2.requireAdvancedPair(restored.get(0),restored.get(1));
            // Recheck elapsed after parsing and verification, since validation can consume time.
            long end=monotonicMs.getAsLong();
            if(end<received || end-challenge.startedAtElapsed>MAX_ROUND_TRIP_MS) return Decision.DENIED;
            upper=Math.addExact(grant.serverTimeMs,end-challenge.startedAtElapsed);
            if(upper>=grant.expiresAtMs) return Decision.DENIED;
            Slot slot=challenge.papers.get(challenge.requestedPaper-1).slot;
            long opens=slot.opens.toEpochMilli(), closes=slot.closes.toEpochMilli();
            if(grant.serverTimeMs>=closes) return Decision.CLOSED;
            if(upper<opens) return Decision.UPCOMING;
            if(grant.serverTimeMs<opens || upper>=closes) return Decision.WINDOW_UNCERTAIN;
            return Decision.ELIGIBLE_PREVIEW_ONLY;
        } catch(RuntimeException e){return Decision.DENIED;}
    }
}
