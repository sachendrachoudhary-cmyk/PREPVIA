package com.example.data.repository;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import static com.example.data.repository.JeeSundayPaperContract.*;

/** Internal scoring contract for isolated staging. Not a release gate or a learner UI.
 * Digests bind evidence; they are not signatures or proof of an authorized submission. */
public final class JeeSundayScoring {
    private JeeSundayScoring() {}
    public enum Outcome { FULL, PARTIAL, INCORRECT, UNANSWERED }
    public static final int VERSION = 1;
    public static final class Submission {
        public final String sessionId, studentId, assessmentId, paperSha256, status;
        public final long startedAt, expiresAt, lastActionAt, submittedAt;
        public Submission(String sessionId,String studentId,String assessmentId,String paperSha256,String status,
                          long startedAt,long expiresAt,long lastActionAt,long submittedAt) {
            this.sessionId=id(sessionId); this.studentId=id(studentId); this.assessmentId=id(assessmentId);
            this.paperSha256=id(paperSha256); this.status=id(status);
            this.startedAt=startedAt; this.expiresAt=expiresAt; this.lastActionAt=lastActionAt; this.submittedAt=submittedAt;
        }
    }
    public static final class Response {
        public final String sessionId, questionId, type, value;
        public final long updatedAt;
        public Response(String sessionId,String questionId,String type,String value,long updatedAt) {
            this.sessionId=id(sessionId); this.questionId=id(questionId); this.type=id(type);
            require(value!=null && value.length()<=262176,"Invalid response value");
            this.value=value; this.updatedAt=updatedAt;
        }
    }
    public static final class ItemScore {
        public final String questionId;
        public final Subject subject;
        public final int sectionIndex, marks, maximum;
        public final Outcome outcome;
        private ItemScore(JeeFrozenPaperV2.QuestionView q,int marks,Outcome outcome) {
            questionId=q.id;subject=q.subject;sectionIndex=q.sectionIndex;maximum=q.fullMarks;
            this.marks=marks;this.outcome=outcome;
        }
    }
    public static final class Totals {
        public final int questions, marks, maximum, full, partial, incorrect, unanswered;
        private Totals(int questions,int marks,int maximum,int full,int partial,int incorrect,int unanswered) {
            this.questions=questions;this.marks=marks;this.maximum=maximum;this.full=full;this.partial=partial;
            this.incorrect=incorrect;this.unanswered=unanswered;
        }
        private Totals plus(Totals b) {
            return new Totals(Math.addExact(questions,b.questions),Math.addExact(marks,b.marks),Math.addExact(maximum,b.maximum),
                    Math.addExact(full,b.full),Math.addExact(partial,b.partial),Math.addExact(incorrect,b.incorrect),
                    Math.addExact(unanswered,b.unanswered));
        }
    }
    private static final Totals ZERO=new Totals(0,0,0,0,0,0,0);
    private static Totals one(ItemScore i) {
        return new Totals(1,i.marks,i.maximum,i.outcome==Outcome.FULL?1:0,
            i.outcome==Outcome.PARTIAL?1:0,i.outcome==Outcome.INCORRECT?1:0,i.outcome==Outcome.UNANSWERED?1:0);
    }
    public static final class Result {
        public final Submission submission;
        public final Exam exam;
        public final int paperNumber;
        public final String slotId, submissionSha256, sha256;
        public final Totals total;
        public final Map<Subject,Totals> bySubject;
        public final List<ItemScore> items;
        private Result(JeeFrozenPaperV2 paper,Submission submission,String inputDigest,List<ItemScore> scores) {
            this.submission=submission; exam=paper.exam; paperNumber=paper.paperNumber; slotId=paper.slotId;
            submissionSha256=inputDigest; items=Collections.unmodifiableList(new ArrayList<>(scores));
            EnumMap<Subject,Totals> sums=new EnumMap<>(Subject.class);
            for(Subject s:Subject.values())sums.put(s,ZERO);
            Totals all=ZERO;
            for(ItemScore i:items){Totals t=one(i);all=all.plus(t);sums.put(i.subject,sums.get(i.subject).plus(t));}
            total=all;bySubject=Collections.unmodifiableMap(sums);
            require(total.questions==paper.questionCount && total.maximum==paper.maximumMarks,"Score cardinality mismatch");
            sha256=digest(out->{
                field(out,"PREPVIA-JEE-SCORE-V1");field(out,inputDigest);out.writeInt(items.size());
                for(ItemScore i:items) {
                    field(out,i.questionId);field(out,i.subject.name());out.writeInt(i.sectionIndex);
                    out.writeInt(i.marks);out.writeInt(i.maximum);field(out,i.outcome.name());
                }
            });
        }
    }
    public static final class Combined {
        public final String firstResultSha256, secondResultSha256, sha256;
        public final Totals total;
        public final Map<Subject,Totals> bySubject;
        private Combined(Result first,Result second) {
            firstResultSha256=first.sha256;secondResultSha256=second.sha256;
            total=first.total.plus(second.total);
            EnumMap<Subject,Totals> by=new EnumMap<>(Subject.class);
            for(Subject s:Subject.values())by.put(s,first.bySubject.get(s).plus(second.bySubject.get(s)));
            bySubject=Collections.unmodifiableMap(by);
            sha256=digest(out->{field(out,"PREPVIA-JEE-ADVANCED-COMBINED-V1");field(out,first.sha256);field(out,second.sha256);});
        }
    }
    private static void require(boolean p,String message){if(!p)throw new IllegalArgumentException(message);}
    private static String id(String v) {
        require(v!=null&&!v.isEmpty()&&v.length()<=65536&&!v.trim().isEmpty(),"Invalid identifier");
        require(StandardCharsets.UTF_8.newEncoder().canEncode(v),"Invalid identifier encoding");
        return v;
    }
    private interface Encode {void write(DataOutputStream out)throws IOException;}
    private static void field(DataOutputStream out,String value)throws IOException {
        require(StandardCharsets.UTF_8.newEncoder().canEncode(value),"Invalid evidence encoding");
        byte[] b=value.getBytes(StandardCharsets.UTF_8);out.writeInt(b.length);out.write(b);
    }
    private static String digest(Encode encode) {
        try {
            MessageDigest md=MessageDigest.getInstance("SHA-256");
            try(DataOutputStream out=new DataOutputStream(new java.security.DigestOutputStream(new OutputStream(){
                @Override public void write(int b){}
                @Override public void write(byte[] b,int off,int len){}
            },md))) {encode.write(out);}
            StringBuilder result=new StringBuilder();
            for(byte b:md.digest())result.append(String.format(Locale.ROOT,"%02x",b&255));
            return result.toString();
        }catch(IOException|NoSuchAlgorithmException e){throw new IllegalStateException("Score encoding failed",e);}
    }
    /** Request identity, clock and SHA must be supplied by trusted staging caller; no implicit trust in stored header. */
    public static Result score(JeeFrozenPaperV2 paper,String expectedSha,String expectedStudent,Submission s,List<Response> responses,long now) {
        Objects.requireNonNull(paper);Objects.requireNonNull(s);Objects.requireNonNull(responses);
        require(paper.sha256.equals(expectedSha)&&s.paperSha256.equals(expectedSha)&&s.studentId.equals(id(expectedStudent))
                &&s.assessmentId.equals(paper.assessmentId),"Submission binding mismatch");
        require(s.expiresAt==paper.closes.toEpochMilli()&&s.startedAt>=paper.opens.toEpochMilli()
                &&s.startedAt<s.expiresAt&&s.lastActionAt>=s.startedAt&&s.submittedAt==s.lastActionAt
                &&now>=s.submittedAt,"Invalid submission time");
        require(("SUBMITTED".equals(s.status)&&s.submittedAt<s.expiresAt)
                ||("AUTO_SUBMITTED".equals(s.status)&&s.submittedAt>=s.expiresAt),"Not validly finalized");
        List<JeeFrozenPaperV2.QuestionView> questions=paper.questions();
        require(responses.size()<=questions.size(),"Excess response count");
        Map<String,Response> byId=new HashMap<>();
        for(Response r:responses){
            require(r!=null&&r.sessionId.equals(s.sessionId)&&r.updatedAt>=s.startedAt&&r.updatedAt<s.expiresAt
                    &&r.updatedAt<=s.submittedAt,"Invalid stored response ownership/time");
            require(byId.put(r.questionId,r)==null,"Duplicate response");
        }
        List<ItemScore> items=new ArrayList<>();
        String inputDigest=digest(out->{
            field(out,"PREPVIA-JEE-SUBMISSION-V1");field(out,paper.sha256);field(out,paper.slotId);
            field(out,s.assessmentId);field(out,s.sessionId);field(out,s.studentId);field(out,s.status);
            out.writeLong(s.startedAt);out.writeLong(s.expiresAt);out.writeLong(s.lastActionAt);out.writeLong(s.submittedAt);
            out.writeInt(questions.size());
            for(JeeFrozenPaperV2.QuestionView q:questions){
                field(out,q.id);Response r=byId.remove(q.id);out.writeBoolean(r!=null);
                int marks=0;Outcome outcome=Outcome.UNANSWERED;
                if(r!=null){
                    JeeTypedResponse typed=JeeTypedResponse.restore(q,r.type,r.value);
                    field(out,typed.type.name());field(out,typed.value);out.writeLong(r.updatedAt);
                    if(typed.type!=JeeTypedResponse.Type.BLANK){
                        marks=typed.type==JeeTypedResponse.Type.CHOICES
                                ?paper.scoreChoiceIds(q.id,JeeTypedResponse.choiceIds(typed.value))
                                :paper.scoreNumericValue(q.id,typed.value);
                        require(marks>=-q.penalty&&marks<=q.fullMarks,"Mark outside frozen policy");
                        outcome=marks==q.fullMarks?Outcome.FULL:marks>0?Outcome.PARTIAL:Outcome.INCORRECT;
                    }
                }
                items.add(new ItemScore(q,marks,outcome));
            }
            require(byId.isEmpty(),"Response outside frozen paper");
        });
        return new Result(paper,s,inputDigest,items);
    }
    /** Only two complete, verified, same-learner Advanced papers can aggregate; no missing-paper estimate. */
    public static Combined combine(JeeFrozenPaperV2 firstPaper,Result first,JeeFrozenPaperV2 secondPaper,Result second) {
        Objects.requireNonNull(first);Objects.requireNonNull(second);
        JeeFrozenPaperV2.requireAdvancedPair(firstPaper,secondPaper);
        require(first.submission.paperSha256.equals(firstPaper.sha256)&&second.submission.paperSha256.equals(secondPaper.sha256)
                &&first.submission.studentId.equals(second.submission.studentId)
                &&!first.submission.sessionId.equals(second.submission.sessionId),"Result pair binding mismatch");
        return new Combined(first,second);
    }
}
