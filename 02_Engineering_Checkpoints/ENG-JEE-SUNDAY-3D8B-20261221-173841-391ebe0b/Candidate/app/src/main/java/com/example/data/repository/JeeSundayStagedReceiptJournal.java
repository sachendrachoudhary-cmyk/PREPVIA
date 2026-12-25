package com.example.data.repository;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.file.*;
import java.security.*;
import java.security.interfaces.RSAPublicKey;
import java.math.BigInteger;
import java.util.*;
import static com.example.data.repository.JeeSundayActionAuthority.*;
import static com.example.data.repository.JeeSundayCanonicalSnapshot.*;

/** Synthetic, isolated committed-evidence journal. No Room, app route, live service or write permit.
 * A complete replacement is validated and forced before atomic rename; no non-atomic fallback.
 * Local files are not an anti-tamper/rollback trust anchor. Production durable storage is gated. */
final class JeeSundayStagedReceiptJournal {
    static final String DOMAIN="PREPVIA-JEE-STAGED-RECEIPT-JOURNAL-V1";
    static final int MAX_ENTRIES=512, MAX_FILE=64*1024*1024;
    private static final Object JVM_LOCK=new Object();
    enum Outcome { APPLIED, ALREADY_RECORDED }
    enum Fault { NONE, BEFORE_ATOMIC_MOVE, AFTER_ATOMIC_MOVE }
    private final Context context;
    private final Map<String,RSAPublicKey> pins;
    private final Path dir, state, lockPath;
    JeeSundayStagedReceiptJournal(Path directory,Context context,Map<String,PublicKey> pins)throws IOException{
        this.context=Objects.requireNonNull(context);
        require(directory!=null&&directory.getFileName().toString().startsWith("synthetic_"),"Explicit synthetic directory required");
        dir=directory.toAbsolutePath().normalize();
        require(Files.isDirectory(dir,LinkOption.NOFOLLOW_LINKS)&&!Files.isSymbolicLink(dir),"Isolated existing directory required");
        state=dir.resolve("committed-evidence.bin");lockPath=dir.resolve("committed-evidence.lock");
        Map<String,RSAPublicKey> copy=new HashMap<>();
        for(var e:Objects.requireNonNull(pins).entrySet()){
            synthetic(e.getKey());require(e.getValue() instanceof RSAPublicKey,"Pinned RSA required");
            RSAPublicKey k=(RSAPublicKey)e.getValue();
            require(k.getModulus().bitLength()>=2048&&k.getModulus().bitLength()<=4096&&BigInteger.valueOf(65537).equals(k.getPublicExponent()),"Invalid pin");
            copy.put(e.getKey(),k);
        }
        this.pins=Collections.unmodifiableMap(copy);
    }
    static final class View {
        final int evidenceCount;
        final Snapshot latest; // evidence only: never authorizes edits, even if IN_PROGRESS
        private View(List<Entry> history){evidenceCount=history.size();latest=history.isEmpty()?null:history.get(history.size()-1).snapshot;}
    }
    private static final class Entry{
        final Command command;final Receipt receipt;final byte[] payload,signature;final long lower,upper;final Snapshot snapshot;
        Entry(Command c,Receipt r,byte[] payload,byte[] signature,long lower,long upper,Snapshot s){
            command=c;receipt=r;this.payload=payload.clone();this.signature=signature.clone();this.lower=lower;this.upper=upper;snapshot=s;
        }
        void write(DataOutputStream d)throws IOException{
            text(d,command.action.name());text(d,command.operationId);text(d,command.sessionId);
            d.writeLong(command.knownRevision);text(d,command.knownPhase.name());text(d,command.knownSnapshotDigest);
            bytes(d,payload,65536);text(d,command.requestDigest);
            text(d,receipt.keyId);text(d,receipt.nonce);text(d,receipt.requestDigest);text(d,receipt.sessionId);text(d,receipt.snapshotDigest);
            text(d,receipt.phase.name());d.writeLong(receipt.revision);d.writeLong(receipt.committedAt);d.writeLong(receipt.serverTime);d.writeLong(receipt.expiresAt);
            d.writeBoolean(receipt.accountAuthorized);d.writeBoolean(receipt.papersEligible);d.writeBoolean(receipt.paperPredecessorSatisfied);
            bytes(d,signature,512);d.writeLong(lower);d.writeLong(upper);bytes(d,snapshot.bytes(),MAX);
        }
    }
    private Entry readEntry(DataInputStream d)throws IOException{
        Action action=Action.valueOf(text(d));String op=text(d),session=text(d);
        long rev=d.readLong();Phase phase=Phase.valueOf(text(d));String digest=text(d);
        byte[] payload=bytes(d,65536);
        Command c=commandSynthetic(context.scope,context.owner,action,op,session,rev,phase,digest,payload);
        expect(d,c.requestDigest);
        Receipt r=new Receipt(text(d),text(d),text(d),text(d),text(d),Phase.valueOf(text(d)),
            d.readLong(),d.readLong(),d.readLong(),d.readLong(),d.readBoolean(),d.readBoolean(),d.readBoolean());
        byte[] signature=bytes(d,512);long lower=d.readLong(),upper=d.readLong();
        Snapshot snapshot=context.restore(bytes(d,MAX),r.snapshotDigest);
        return new Entry(c,r,payload,signature,lower,upper,snapshot);
    }
    private void validateEvidence(Entry e){
        Command c=e.command;Receipt r=e.receipt;Snapshot s=e.snapshot;
        context.requireOwner(c);
        require(c.requestDigest.equals(r.requestDigest)&&r.accountAuthorized&&r.papersEligible&&r.paperPredecessorSatisfied,"Unsigned or unbound authority evidence");
        require(r.sessionId.equals(s.session)&&r.snapshotDigest.equals(s.digest)&&r.revision==s.revision&&r.phase==s.phase
            &&r.committedAt==s.committed,"Snapshot/receipt mismatch");
        require(r.serverTime>=r.committedAt&&e.lower==r.serverTime&&e.upper>=e.lower&&e.upper-e.lower<=10000
            &&r.expiresAt>e.upper&&r.expiresAt-r.serverTime<=30000,"Invalid original observation");
        if(c.action==Action.RECOVER&&s.phase==Phase.IN_PROGRESS)require(e.upper<context.scope.active().closes,"Recovery window uncertain");
        RSAPublicKey k=pins.get(r.keyId);
        require(k!=null&&e.signature.length==(k.getModulus().bitLength()+7)/8,"Unknown receipt key");
        try{Signature verifier=Signature.getInstance("SHA256withRSA");verifier.initVerify(k);verifier.update(r.canonical());
            require(verifier.verify(e.signature),"Receipt signature mismatch");
        }catch(GeneralSecurityException ex){throw new IllegalArgumentException("Receipt signature unavailable",ex);}
        Command regenerated=commandSynthetic(context.scope,context.owner,c.action,c.operationId,c.sessionId,c.knownRevision,c.knownPhase,c.knownSnapshotDigest,e.payload);
        require(Arrays.equals(regenerated.canonical(),c.canonical()),"Payload or command mismatch");
        if(c.action==Action.SAVE_RESPONSE)context.decodePayload(e.payload,s.committed);
        if(c.action==Action.OPEN)require(s.revision==1&&s.phase==Phase.IN_PROGRESS,"Invalid OPEN");
        else{
            require(c.sessionId.equals(s.session),"Wrong session");
            if(c.action==Action.RECOVER){
                require(s.revision>=c.knownRevision,"Receipt rollback");
                if(s.revision==c.knownRevision)require(s.phase==c.knownPhase&&s.digest.equals(c.knownSnapshotDigest),"Recovery changes same revision");
                else require(!terminal(c.knownPhase)&&!s.digest.equals(c.knownSnapshotDigest),"Recovery reopens terminal");
            }else{
                require(c.knownRevision<Long.MAX_VALUE&&s.revision==c.knownRevision+1&&!s.digest.equals(c.knownSnapshotDigest),"Invalid next revision");
                require((c.action==Action.SAVE_RESPONSE&&s.phase==Phase.IN_PROGRESS)||
                    (c.action==Action.MANUAL_FINALIZE&&s.phase==Phase.SUBMITTED)||
                    (c.action==Action.DEADLINE_FINALIZE&&s.phase==Phase.AUTO_SUBMITTED),"Wrong action phase");
            }
        }
    }
    private static boolean exactRetry(Entry a,Entry b){
        return a.command.requestDigest.equals(b.command.requestDigest)&&a.snapshot.digest.equals(b.snapshot.digest)
            &&a.snapshot.revision==b.snapshot.revision&&a.snapshot.committed==b.snapshot.committed;
    }
    private void transition(List<Entry> history,Entry e){
        Command c=e.command;Snapshot next=e.snapshot;
        Snapshot prior=history.isEmpty()?null:history.get(history.size()-1).snapshot;
        if(prior==null){
            require(c.knownRevision==0&&c.knownPhase==Phase.NONE&&c.knownSnapshotDigest.equals(ZERO)
                &&(c.action==Action.OPEN||c.action==Action.RECOVER),"Missing local CAS preimage");
            return;
        }
        require(c.action!=Action.OPEN&&prior.session.equals(c.sessionId)&&prior.session.equals(next.session),"Session already bound");
        require(c.knownRevision==prior.revision&&c.knownPhase==prior.phase&&c.knownSnapshotDigest.equals(prior.digest),"Stale or wrong CAS preimage");
        if(next.revision==prior.revision){
            require(c.action==Action.RECOVER&&Arrays.equals(prior.bytes(),next.bytes()),"Same revision conflict");return;
        }
        require(next.revision>prior.revision&&!terminal(prior.phase)&&next.started==prior.started&&next.committed>=prior.committed,"Rollback/terminal/time conflict");
        if(c.action==Action.SAVE_RESPONSE){
            Answer expected=context.decodePayload(e.payload,next.committed);int changed=context.index(expected.question);
            for(int i=0;i<prior.responses.size();i++)require(next.responses.get(i).same(i==changed?expected:prior.responses.get(i)),"SAVE changed unrequested response");
        }else if(c.action==Action.RECOVER){
            for(int i=0;i<prior.responses.size();i++){
                Answer a=prior.responses.get(i),b=next.responses.get(i);
                require(b.updated>=a.updated&&(a.same(b)||b.updated>=prior.committed),"Recovery response rolled back");
            }
        }else{
            for(int i=0;i<prior.responses.size();i++)require(prior.responses.get(i).same(next.responses.get(i)),"Finalization changed response");
        }
    }
    private byte[] frame(List<Entry> entries){
        byte[] body=encode(d->{
            text(d,DOMAIN);text(d,context.bindingDigest());d.writeInt(entries.size());
            long length=0;
            for(Entry e:entries){
                byte[] row=encode(e::write);length+=row.length;
                require(length<=MAX_FILE-512,"Journal size bound");d.write(row);
            }
        });
        require(body.length<=MAX_FILE-68,"Journal size bound");
        return encode(d->{bytes(d,body,MAX_FILE-68);text(d,sha(body));});
    }
    private List<Entry> load()throws IOException{
        List<Entry> history=new ArrayList<>();
        if(!Files.exists(state,LinkOption.NOFOLLOW_LINKS))return history;
        require(Files.isRegularFile(state,LinkOption.NOFOLLOW_LINKS)&&Files.size(state)<=MAX_FILE,"Invalid journal file");
        byte[] raw=Files.readAllBytes(state);
        require(raw.length<=MAX_FILE,"Journal size bound");
        try(DataInputStream outer=new DataInputStream(new ByteArrayInputStream(raw))){
            byte[] body=bytes(outer,MAX_FILE-68);expect(outer,sha(body));require(outer.available()==0,"Trailing journal bytes");
            try(DataInputStream d=new DataInputStream(new ByteArrayInputStream(body))){
                expect(d,DOMAIN);expect(d,context.bindingDigest());
                int n=d.readInt();require(n>0&&n<=MAX_ENTRIES,"Journal entry bound");
                Set<String> ops=new HashSet<>();
                for(int i=0;i<n;i++){Entry e=readEntry(d);require(ops.add(e.command.operationId),"Duplicate persisted operation");
                    validateEvidence(e);transition(history,e);history.add(e);}
                require(d.available()==0&&Arrays.equals(raw,frame(history)),"Noncanonical journal bytes");
            }
        }
        return history;
    }
    private interface Transaction<T>{T run()throws IOException;}
    private <T>T locked(Transaction<T> tx)throws IOException{
        synchronized(JVM_LOCK){
            require(!Files.isSymbolicLink(lockPath),"Invalid lock path");
            try(FileChannel ch=FileChannel.open(lockPath,StandardOpenOption.CREATE,StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS);
                FileLock ignored=ch.lock()){return tx.run();}
        }
    }
    View inspect()throws IOException{return locked(()->new View(load()));}
    Outcome apply(Verified proof,byte[] canonical,byte[] payload)throws IOException{return apply(proof,canonical,payload,Fault.NONE);}
    Outcome apply(Verified proof,byte[] canonical,byte[] payload,Fault fault)throws IOException{
        require(proof!=null&&canonical!=null&&payload!=null&&fault!=null,"Verified external commit required");
        require(payload.length<=65536,"Payload bound");
        Entry e=new Entry(proof.command,proof.receipt,payload,proof.signature(),proof.observationLower,proof.observationUpper,
            context.restore(canonical,proof.receipt.snapshotDigest));
        validateEvidence(e);
        return locked(()->{
            List<Entry> entries=load();
            for(Entry old:entries)if(old.command.operationId.equals(e.command.operationId)){
                require(exactRetry(old,e),"Operation ID conflict");return Outcome.ALREADY_RECORDED;
            }
            require(entries.size()<MAX_ENTRIES,"Journal capacity exceeded");
            transition(entries,e);entries.add(e);
            byte[] wanted=frame(entries);
            Path temp=Files.createTempFile(dir,"synthetic_pending_",".bin");
            try{
                try(FileChannel ch=FileChannel.open(temp,StandardOpenOption.WRITE,StandardOpenOption.TRUNCATE_EXISTING)){
                    ByteBuffer b=ByteBuffer.wrap(wanted);while(b.hasRemaining())ch.write(b);ch.force(true);
                }
                require(Arrays.equals(wanted,Files.readAllBytes(temp)),"Staged write mismatch");
                if(fault==Fault.BEFORE_ATOMIC_MOVE)throw new IOException("Synthetic failure before atomic move");
                // Same directory, single atomic replacement; no fallback or deletion of old state.
                Files.move(temp,state,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
                if(fault==Fault.AFTER_ATOMIC_MOVE)throw new IOException("Synthetic ambiguous acknowledgement");
                require(Arrays.equals(wanted,Files.readAllBytes(state)),"Committed file mismatch");
                load();return Outcome.APPLIED;
            }finally{Files.deleteIfExists(temp);}
        });
    }
}
