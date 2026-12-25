package com.example.data.repository;

import java.io.*;
import java.nio.charset.StandardCharsets;
import static com.example.data.repository.JeeSundayScoring.*;
import static com.example.data.repository.JeeSundayPaperContract.*;

/** Canonical immutable score projection storage; no answers, prompts, keys, explanations or tokens. */
public final class JeeSundayResultEvidence {
    private JeeSundayResultEvidence(){}
    public static final int VERSION=1;
    private interface Encoder {void write(DataOutputStream out)throws IOException;}
    private static byte[] encode(Encoder e){
        try{
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            try(DataOutputStream out=new DataOutputStream(bytes)){e.write(out);}
            return bytes.toByteArray();
        }catch(IOException x){throw new IllegalStateException("Result encoding failed",x);}
    }
    private static void field(DataOutputStream out,String s)throws IOException{
        if(!StandardCharsets.UTF_8.newEncoder().canEncode(s))throw new IllegalArgumentException("Invalid evidence encoding");
        byte[] b=s.getBytes(StandardCharsets.UTF_8);out.writeInt(b.length);out.write(b);
    }
    private static void totals(DataOutputStream out,Totals t)throws IOException{
        out.writeInt(t.questions);out.writeInt(t.marks);out.writeInt(t.maximum);out.writeInt(t.full);
        out.writeInt(t.partial);out.writeInt(t.incorrect);out.writeInt(t.unanswered);
    }
    public static byte[] paper(Result r){
        return encode(out->{
            field(out,"PREPVIA-JEE-STORED-PAPER-RESULT-V1");out.writeInt(VERSION);
            field(out,r.submission.sessionId);field(out,r.submission.studentId);field(out,r.submission.assessmentId);
            field(out,r.submission.paperSha256);field(out,r.submissionSha256);field(out,r.sha256);
            field(out,r.exam.name());out.writeInt(r.paperNumber);field(out,r.slotId);out.writeLong(r.submission.submittedAt);
            totals(out,r.total);for(Subject s:Subject.values()){field(out,s.name());totals(out,r.bySubject.get(s));}
            out.writeInt(r.items.size());
            for(ItemScore i:r.items){field(out,i.questionId);field(out,i.subject.name());out.writeInt(i.sectionIndex);
                out.writeInt(i.marks);out.writeInt(i.maximum);field(out,i.outcome.name());}
        });
    }
    public static byte[] combined(Combined c){
        return encode(out->{
            field(out,"PREPVIA-JEE-STORED-ADVANCED-RESULT-V1");out.writeInt(VERSION);
            field(out,c.firstResultSha256);field(out,c.secondResultSha256);field(out,c.sha256);
            totals(out,c.total);for(Subject s:Subject.values()){field(out,s.name());totals(out,c.bySubject.get(s));}
        });
    }
}
