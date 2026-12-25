package com.example.data.repository;

import java.io.IOException;
import java.nio.file.Path;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.util.*;
import java.util.function.Supplier;
import static com.example.data.repository.JeeSundayActionAuthority.*;
import static com.example.data.repository.JeeSundayCanonicalSnapshot.*;
import com.example.data.repository.JeeSundayAdmission.Principal;
import com.example.data.repository.JeeSundayAdmission.Auth;

/**
 * Isolated synthetic orchestration of externally committed evidence ONLY.
 * No networking, real authentication, app routing, result release or permission to edit.
 * External service must independently authorize, serialize, commit and sign; this adapter records evidence.
 */
final class JeeSundayCommittedActionOrchestrator {
    enum Status {
        EVIDENCE_RECORDED, ALREADY_RECORDED, NO_PENDING, RETRY_REQUIRED, BUSY,
        AUTH_REQUIRED, SCOPE_BLOCKED, AUTHORITY_UNAVAILABLE, CLOCK_UNCERTAIN, WINDOW_UNCERTAIN,
        PROOF_REJECTED, TRANSPORT_UNCERTAIN, PERSISTENCE_UNCERTAIN, EVIDENCE_CONFLICT,
        INVALID_INPUT, RECOVERY_REQUIRED, TERMINAL_EVIDENCE
    }
    /** Fixture-only synchronous bridge. No endpoint, production API or client credentials.
     * Transport must handle its own bounded I/O/cancellation; authority verifier bounds observed RTT. */
    interface Gateway { Reply exchange(Request request)throws IOException; }
    static final class Request {
        final Command command;final String nonce;
        private final byte[] payload;
        private Request(Command command,String nonce,byte[] payload){
            this.command=command;this.nonce=nonce;this.payload=payload.clone();
        }
        byte[] payload(){return payload.clone();}
    }
    static final class Reply {
        final Receipt receipt;private final byte[] signature,snapshot;
        Reply(Receipt receipt,byte[] signature,byte[] snapshot){
            require(receipt!=null&&signature!=null&&signature.length<=512&&signature.length>0
                &&snapshot!=null&&snapshot.length>0&&snapshot.length<=MAX,"Bounded signed reply required");
            this.receipt=receipt;this.signature=signature.clone();this.snapshot=snapshot.clone();
        }
        byte[] signature(){return signature.clone();}
        byte[] snapshot(){return snapshot.clone();}
    }
    private static final byte[] EMPTY=new byte[0];
    private final Context context;
    private final JeeSundayActionAuthority authority;
    private final JeeSundayStagedReceiptJournal journal;
    private final Supplier<Principal> currentPrincipal;
    private final Gateway gateway; // null = unavailable; never fallback
    private final Supplier<JeeSundayStagedReceiptJournal.Fault> fault;
    private final SecureRandom random=new SecureRandom();
    private final Set<String> generated=new HashSet<>();
    private boolean busy;
    private Pending pending;
    // These are only prerequisites for forming a future external request, NOT edit authorization.
    private String reconciledDigest;
    private boolean priorObservationBeforeDeadline;
    private static final class Pending {
        final Command command;final byte[] payload;
        boolean exchangeAttempted;
        Pending(Command c,byte[] payload){command=c;this.payload=payload.clone();}
    }
    JeeSundayCommittedActionOrchestrator(Context context,Path syntheticDirectory,Map<String,PublicKey> pins,
            Supplier<Sample> clock,Supplier<Principal> principal,Gateway gateway)throws IOException{
        this(context,syntheticDirectory,pins,clock,principal,gateway,()->JeeSundayStagedReceiptJournal.Fault.NONE);
    }
    JeeSundayCommittedActionOrchestrator(Context context,Path syntheticDirectory,Map<String,PublicKey> pins,
            Supplier<Sample> clock,Supplier<Principal> principal,Gateway gateway,
            Supplier<JeeSundayStagedReceiptJournal.Fault> fault)throws IOException{
        this.context=Objects.requireNonNull(context);
        Map<String,PublicKey> copy=Collections.unmodifiableMap(new HashMap<>(Objects.requireNonNull(pins)));
        authority=new JeeSundayActionAuthority(copy,Objects.requireNonNull(clock));
        journal=new JeeSundayStagedReceiptJournal(syntheticDirectory,context,copy);
        currentPrincipal=Objects.requireNonNull(principal);this.gateway=gateway;this.fault=Objects.requireNonNull(fault);
    }
    private void clearReconciliation(){reconciledDigest=null;priorObservationBeforeDeadline=false;}
    private Principal observed(){try{return currentPrincipal.get();}catch(RuntimeException ex){return null;}}
    private Status principalStatus(Principal p){
        if(p==null||p.auth!=Auth.ONLINE_ACTIVE)return Status.AUTH_REQUIRED;
        if(!context.owner.uid.equals(p.uid)||!context.owner.sessionId.equals(p.sessionId)
            ||!context.owner.profileId.equals(p.profileId)||!context.scope.exam.equals(p.targetExam))return Status.SCOPE_BLOCKED;
        return null;
    }
    private String operationId(){
        require(generated.size()<JeeSundayStagedReceiptJournal.MAX_ENTRIES,"Candidate operation bound");
        byte[] bytes=new byte[32];String id;
        do{random.nextBytes(bytes);StringBuilder h=new StringBuilder("synthetic_orchestration_");for(byte b:bytes)h.append(String.format(Locale.ROOT,"%02x",b&255));id=h.toString();}
        while(!generated.add(id));return id;
    }
    synchronized Status open(){return start(Action.OPEN,null,null,null,null);}
    synchronized Status recover(String externallyResolvedSession){return start(Action.RECOVER,externallyResolvedSession,null,null,null);}
    synchronized Status save(String question,String type,String value){return start(Action.SAVE_RESPONSE,null,question,type,value);}
    synchronized Status manualFinalize(){return start(Action.MANUAL_FINALIZE,null,null,null,null);}
    synchronized Status deadlineFinalize(){return start(Action.DEADLINE_FINALIZE,null,null,null,null);}
    synchronized Status retry(){
        if(busy)return Status.BUSY;
        if(pending==null)return Status.NO_PENDING;
        busy=true;try{return dispatch();}finally{busy=false;}
    }
    private Status start(Action action,String externalSession,String question,String type,String value){
        if(busy)return Status.BUSY;
        if(pending!=null)return Status.RETRY_REQUIRED;
        busy=true;
        try{
            Principal p=observed();Status denial=principalStatus(p);
            if(denial!=null){clearReconciliation();return denial;}
            if(gateway==null){clearReconciliation();return Status.AUTHORITY_UNAVAILABLE;}
            Snapshot prior;
            try{prior=journal.inspect().latest;}
            catch(IOException|RuntimeException ex){clearReconciliation();return Status.PERSISTENCE_UNCERTAIN;}
            if(action==Action.OPEN&&prior!=null){clearReconciliation();return terminal(prior.phase)?Status.TERMINAL_EVIDENCE:Status.RECOVERY_REQUIRED;}
            if(action!=Action.OPEN&&action!=Action.RECOVER){
                if(prior==null||!prior.digest.equals(reconciledDigest)){clearReconciliation();return Status.RECOVERY_REQUIRED;}
                if(terminal(prior.phase)){clearReconciliation();return Status.TERMINAL_EVIDENCE;}
                if(action!=Action.DEADLINE_FINALIZE&&!priorObservationBeforeDeadline)return Status.WINDOW_UNCERTAIN;
            }
            try{
                String session=action==Action.OPEN?"":prior==null?synthetic(externalSession):prior.session;
                if(action==Action.RECOVER&&externalSession!=null&&!session.equals(externalSession)){clearReconciliation();return Status.SCOPE_BLOCKED;}
                byte[] payload=action==Action.SAVE_RESPONSE?context.savePayload(question,type,value):EMPTY;
                Command command=commandSynthetic(context.scope,p,action,operationId(),session,
                    prior==null?0:prior.revision,prior==null?Phase.NONE:prior.phase,prior==null?ZERO:prior.digest,payload);
                pending=new Pending(command,payload);
            }catch(IllegalArgumentException|NullPointerException ex){return Status.INVALID_INPUT;}
            return dispatch();
        }finally{busy=false;}
    }
    private Status mapped(Decision d){
        if(d==Decision.AUTH_REQUIRED)return Status.AUTH_REQUIRED;
        if(d==Decision.SCOPE_BLOCKED)return Status.SCOPE_BLOCKED;
        if(d==Decision.AUTHORITY_UNAVAILABLE)return Status.AUTHORITY_UNAVAILABLE;
        if(d==Decision.CLOCK_UNCERTAIN)return Status.CLOCK_UNCERTAIN;
        if(d==Decision.WINDOW_UNCERTAIN)return Status.WINDOW_UNCERTAIN;
        return Status.PROOF_REJECTED;
    }
    private Status failedBeforeExchange(Status status){
        clearReconciliation();
        if(pending!=null&&!pending.exchangeAttempted)pending=null;
        return status;
    }
    private Status dispatch(){
        Pending op=pending;
        if(op==null)return Status.NO_PENDING;
        Principal p=observed();Status denial=principalStatus(p);
        if(denial!=null)return failedBeforeExchange(denial);
        if(gateway==null)return failedBeforeExchange(Status.AUTHORITY_UNAVAILABLE);
        Begin begun;
        try{begun=authority.begin(op.command,p);}
        catch(RuntimeException ex){return failedBeforeExchange(Status.CLOCK_UNCERTAIN);}
        if(begun.challenge==null)return failedBeforeExchange(mapped(begun.blocked));
        // From this point, even an I/O error may mean the server already committed. Keep the exact command.
        op.exchangeAttempted=true;clearReconciliation();
        Reply reply;
        try{reply=gateway.exchange(new Request(op.command,begun.challenge.nonce,op.payload));}
        catch(IOException|RuntimeException ex){return Status.TRANSPORT_UNCERTAIN;}
        if(reply==null)return Status.TRANSPORT_UNCERTAIN;
        Principal after=observed();Status afterDenial=principalStatus(after);
        Verification verification;
        try{verification=authority.verify(begun.challenge,after,reply.receipt,reply.signature());}
        catch(RuntimeException ex){return Status.PROOF_REJECTED;}
        if(afterDenial!=null)return afterDenial; // verifier consumed challenge; no data applied
        if(verification.verified==null)return mapped(verification.decision);
        Verified proof=verification.verified;
        byte[] canonical=reply.snapshot();
        Snapshot decoded;
        try{
            decoded=context.restore(canonical,proof.receipt.snapshotDigest);
            require(decoded.session.equals(proof.receipt.sessionId)&&decoded.revision==proof.receipt.revision
                &&decoded.phase==proof.receipt.phase&&decoded.committed==proof.receipt.committedAt,"Receipt snapshot mismatch");
        }catch(RuntimeException ex){return Status.PROOF_REJECTED;}
        // Recheck principal immediately before staging; never treat a previous online observation as permission.
        Status finalDenial=principalStatus(observed());
        if(finalDenial!=null)return finalDenial;
        JeeSundayStagedReceiptJournal.Outcome outcome;
        try{
            outcome=journal.apply(proof,canonical,op.payload,Objects.requireNonNull(fault.get()));
            Snapshot latest=journal.inspect().latest;
            if(latest!=null&&latest.digest.equals(decoded.digest)){
                reconciledDigest=latest.digest;
                priorObservationBeforeDeadline=proof.beforeDeadlineAtObservation;
            }
            // A retry from an older committed operation is evidence only; do not unlock newer state.
            pending=null;
            return outcome==JeeSundayStagedReceiptJournal.Outcome.APPLIED?Status.EVIDENCE_RECORDED:Status.ALREADY_RECORDED;
        }catch(IllegalArgumentException ex){clearReconciliation();return Status.EVIDENCE_CONFLICT;}
        catch(IOException|RuntimeException ex){clearReconciliation();return Status.PERSISTENCE_UNCERTAIN;}
    }
}
