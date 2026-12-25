package com.example.data.repository;

import java.io.*;
import java.security.*;
import java.util.*;
import static com.example.data.repository.JeeSundayActionAuthority.*;
import com.example.data.repository.JeeSundayAdmission.Principal;
import com.example.data.repository.JeeSundayAdmission.Auth;

/** Isolated synthetic canonical examination snapshot. Not an edit permit or production DTO. */
final class JeeSundayCanonicalSnapshot {
    static final String DOMAIN="PREPVIA-JEE-EXAM-SNAPSHOT-V1", ZERO="0000000000000000000000000000000000000000000000000000000000000000";
    static final int MAX=1_048_576;
    static void require(boolean yes,String msg){if(!yes)throw new IllegalArgumentException(msg);}
    static boolean terminal(Phase p){return p==Phase.SUBMITTED||p==Phase.AUTO_SUBMITTED;}
    static String synthetic(String s){require(s!=null&&s.matches("synthetic_[A-Za-z0-9_.-]{1,150}"),"Synthetic identity required");return s;}
    static String sha(byte[] b){try{
        byte[] hash=MessageDigest.getInstance("SHA-256").digest(b);
        StringBuilder hex=new StringBuilder();for(byte x:hash)hex.append(String.format(Locale.ROOT,"%02x",x&255));return hex.toString();
    }catch(GeneralSecurityException e){throw new IllegalStateException(e);}}
    interface Writer{void write(DataOutputStream d)throws IOException;}
    static byte[] encode(Writer body){try{
        ByteArrayOutputStream raw=new ByteArrayOutputStream();
        try(DataOutputStream d=new DataOutputStream(raw)){body.write(d);}
        return raw.toByteArray();
    }catch(IOException ex){throw new IllegalArgumentException("Unencodable canonical bytes",ex);}}
    static void bytes(DataOutputStream d,byte[] b,int max)throws IOException{
        require(b!=null&&b.length<=max,"Blob bound");d.writeInt(b.length);d.write(b);
    }
    static byte[] bytes(DataInputStream d,int max)throws IOException{
        int n=d.readInt();require(n>=0&&n<=max&&n<=d.available(),"Invalid blob length");
        byte[] b=new byte[n];d.readFully(b);return b;
    }
    static void text(DataOutputStream d,String value)throws IOException{
        require(value!=null&&value.length()<=8192,"Text bound");d.writeUTF(value);
    }
    static String text(DataInputStream d)throws IOException{
        String s=d.readUTF();require(s.length()<=8192,"Text bound");return s;
    }
    static void expect(DataInputStream d,String expected)throws IOException{require(text(d).equals(expected),"Binding mismatch");}
    static final class Context{
        final Scope scope;
        final Principal owner;
        final List<JeeFrozenPaperV2.QuestionView> questions;
        private final byte[] binding;
        Context(Principal owner,int selected,JeeFrozenPaperV2 first,JeeSundayPaperContract.Slot slot1,String id1,String sha1,
                JeeFrozenPaperV2 second,JeeSundayPaperContract.Slot slot2,String id2,String sha2){
            require(owner!=null&&owner.auth==Auth.ONLINE_ACTIVE,"Synthetic online owner required");
            synthetic(owner.uid);synthetic(owner.sessionId);synthetic(owner.profileId);
            this.owner=owner;
            scope=scopeSynthetic(owner.targetExam,selected,first,slot1,id1,sha1,second,slot2,id2,sha2);
            questions=Collections.unmodifiableList(new ArrayList<>((selected==1?first:second).questions()));
            require(!questions.isEmpty()&&questions.size()<=1024,"Question count bound");
            Set<String> ids=new HashSet<>();
            for(var q:questions)require(q.id!=null&&!q.id.isEmpty()&&q.id.length()<=8192&&ids.add(q.id),"Invalid question ID");
            binding=encode(d->{
                text(d,DOMAIN);text(d,scope.exam);d.writeInt(scope.selected);
                text(d,owner.uid);text(d,owner.sessionId);text(d,owner.profileId);
                d.writeInt(scope.papers.size());
                for(PaperBinding p:scope.papers){
                    text(d,p.assessment);text(d,p.slot);text(d,p.sha256);text(d,p.syllabus);text(d,p.policy);
                    d.writeInt(p.number);d.writeInt(p.year);d.writeInt(p.syllabusRevision);
                    d.writeLong(p.opens);d.writeLong(p.closes);d.writeLong(p.release);
                }
            });
        }
        String bindingDigest(){return sha(binding);}
        void requireOwner(Command c){
            require(c!=null&&owner.uid.equals(c.uid)&&owner.sessionId.equals(c.authSession)&&owner.profileId.equals(c.profile)
                &&scope.exam.equals(c.scope.exam)&&scope.selected==c.scope.selected&&scope.papers.size()==c.scope.papers.size(),"Owner/scope mismatch");
            for(int i=0;i<scope.papers.size();i++){
                PaperBinding a=scope.papers.get(i),b=c.scope.papers.get(i);
                require(a.assessment.equals(b.assessment)&&a.slot.equals(b.slot)&&a.sha256.equals(b.sha256)
                    &&a.syllabus.equals(b.syllabus)&&a.policy.equals(b.policy)&&a.number==b.number&&a.year==b.year
                    &&a.syllabusRevision==b.syllabusRevision&&a.opens==b.opens&&a.closes==b.closes&&a.release==b.release,"Frozen paper mismatch");
            }
        }
        List<Answer> blank(){List<Answer> rows=new ArrayList<>();for(var q:questions)rows.add(new Answer(q.id,"BLANK","",0));return rows;}
        int index(String q){for(int i=0;i<questions.size();i++)if(questions.get(i).id.equals(q))return i;throw new IllegalArgumentException("Unknown question");}
        byte[] savePayload(String id,String type,String value){
            JeeTypedResponse.restore(questions.get(index(id)),type,value);
            return encode(d->{text(d,"PREPVIA-JEE-SAVE-RESPONSE-V1");text(d,id);text(d,type);text(d,value);});
        }
        Answer decodePayload(byte[] input,long time){
            require(input!=null&&input.length<=65_536,"Payload bound");
            try(DataInputStream d=new DataInputStream(new ByteArrayInputStream(input))){
                expect(d,"PREPVIA-JEE-SAVE-RESPONSE-V1");String id=text(d),type=text(d),value=text(d);
                require(d.available()==0&&Arrays.equals(input,savePayload(id,type,value)),"Noncanonical payload");
                return new Answer(id,type,value,time);
            }catch(IOException e){throw new IllegalArgumentException("Malformed payload",e);}
        }
        Snapshot create(String session,long revision,Phase phase,long started,long committed,List<Answer> responses){
            synthetic(session);require(revision>0&&phase!=null&&phase!=Phase.NONE,"Invalid revision/phase");
            PaperBinding p=scope.active();
            require(started>=p.opens&&started<p.closes&&committed>=started,"Invalid session time");
            require(phase==Phase.AUTO_SUBMITTED?committed>=p.closes:committed<p.closes,"Invalid phase time");
            require(responses!=null&&responses.size()==questions.size(),"Incomplete frozen response vector");
            List<Answer> rows=new ArrayList<>(responses);
            for(int i=0;i<questions.size();i++){
                Answer a=rows.get(i);var q=questions.get(i);
                require(a!=null&&q.id.equals(a.question),"Wrong frozen question order");
                JeeTypedResponse.restore(q,a.type,a.value);
                require(a.updated==0?("BLANK".equals(a.type)&&a.value.isEmpty()):
                    (a.updated>=started&&a.updated<p.closes&&a.updated<=committed),"Invalid response time");
                if(revision==1)require(phase==Phase.IN_PROGRESS&&started==committed&&a.updated==0,"Revision one is blank OPEN");
            }
            byte[] canonical=encode(d->{
                d.write(binding);text(d,session);d.writeLong(revision);text(d,phase.name());
                d.writeLong(started);d.writeLong(committed);d.writeLong(terminal(phase)?committed:-1);
                d.writeInt(rows.size());for(Answer a:rows){text(d,a.question);text(d,a.type);text(d,a.value);d.writeLong(a.updated);}
            });
            require(canonical.length<=MAX,"Snapshot bound");
            return new Snapshot(session,revision,phase,started,committed,rows,canonical);
        }
        Snapshot restore(byte[] input,String digest){
            require(input!=null&&input.length<=MAX&&digest!=null&&digest.matches("[0-9a-f]{64}"),"Invalid snapshot bound/digest");
            byte[] copy=input.clone();require(sha(copy).equals(digest),"Snapshot digest mismatch");
            try(DataInputStream d=new DataInputStream(new ByteArrayInputStream(copy))){
                require(d.available()>=binding.length,"Truncated binding");byte[] actual=new byte[binding.length];d.readFully(actual);
                require(Arrays.equals(binding,actual),"Snapshot owner/scope mismatch");
                String session=text(d);long revision=d.readLong();Phase phase=Phase.valueOf(text(d));
                long started=d.readLong(),committed=d.readLong(),submitted=d.readLong();
                require(submitted==(terminal(phase)?committed:-1),"Invalid finalization evidence");
                int count=d.readInt();require(count==questions.size(),"Wrong snapshot question count");
                List<Answer> rows=new ArrayList<>();
                for(int i=0;i<count;i++)rows.add(new Answer(text(d),text(d),text(d),d.readLong()));
                require(d.available()==0,"Trailing snapshot bytes");
                Snapshot s=create(session,revision,phase,started,committed,rows);
                require(Arrays.equals(s.canonical,copy),"Noncanonical snapshot bytes");return s;
            }catch(IOException e){throw new IllegalArgumentException("Malformed snapshot",e);}
        }
    }
    static final class Answer{
        final String question,type,value;final long updated;
        Answer(String q,String t,String v,long u){question=q;type=t;value=v;updated=u;}
        boolean same(Answer a){return a!=null&&question.equals(a.question)&&type.equals(a.type)&&value.equals(a.value)&&updated==a.updated;}
    }
    static final class Snapshot{
        final String session,digest;final long revision,started,committed;final Phase phase;
        final List<Answer> responses;private final byte[] canonical;
        private Snapshot(String session,long revision,Phase phase,long started,long committed,List<Answer> responses,byte[] canonical){
            this.session=session;this.revision=revision;this.phase=phase;this.started=started;this.committed=committed;
            this.responses=Collections.unmodifiableList(new ArrayList<>(responses));this.canonical=canonical.clone();digest=sha(canonical);
        }
        byte[] bytes(){return canonical.clone();}
    }
}
