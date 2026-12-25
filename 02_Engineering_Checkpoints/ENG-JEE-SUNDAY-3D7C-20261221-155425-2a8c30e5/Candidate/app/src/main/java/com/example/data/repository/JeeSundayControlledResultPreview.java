package com.example.data.repository;

import java.security.MessageDigest;
import java.util.*;
import static com.example.data.repository.JeeSundayPaperContract.*;
import com.example.data.repository.JeeSundayAdmission.Principal;
import com.example.data.repository.JeeSundayScoring.Result;
import com.example.data.repository.JeeSundayScoring.Combined;
import com.example.data.repository.JeeSundayScoring.Submission;
import com.example.data.repository.JeeSundayScoring.Response;
import com.example.data.repository.JeeSundayScoring.Totals;
import com.example.data.repository.JeeSundayResultRelease.Grant;

/** Disconnected synthetic result projection. Does NOT authorize disclosure of an actual result.
 * Only the package-private fixture harness can construct result views. A future authorized,
 * fresh-result service must provide a separate authenticated key-free DTO. */
public final class JeeSundayControlledResultPreview {
    private JeeSundayControlledResultPreview(){}
    public enum Status { UNAVAILABLE, AUTH_REQUIRED, SCOPE_BLOCKED, INCOMPLETE,
        BEFORE_RELEASE, AUTHORITY_UNAVAILABLE, INTEGRITY_BLOCKED, DENIED, SYNTHETIC_RESULT }
    public static final class Summary {
        public final int questions, marks, maximum, full, partial, incorrect, unanswered;
        private Summary(Totals t){
            questions=t.questions;marks=t.marks;maximum=t.maximum;full=t.full;
            partial=t.partial;incorrect=t.incorrect;unanswered=t.unanswered;
        }
    }
    public static final class SubjectSummary {
        public final Subject subject;
        public final Summary summary;
        private SubjectSummary(Subject subject,Totals t){this.subject=subject;summary=new Summary(t);}
    }
    public static final class PaperSummary {
        public final int paperNumber;
        public final Summary summary;
        public final List<SubjectSummary> subjects;
        private PaperSummary(Result r){
            paperNumber=r.paperNumber;summary=new Summary(r.total);subjects=subjectViews(r.bySubject);
        }
    }
    public static final class State {
        public final Status status;
        public final JeeSundayAdmission.Route route;
        public final Summary overall;
        public final List<SubjectSummary> subjects;
        public final List<PaperSummary> papers;
        private State(Status status,JeeSundayAdmission.Route route,Summary overall,
                      List<SubjectSummary> subjects,List<PaperSummary> papers){
            this.status=status;this.route=route;this.overall=overall;
            this.subjects=Collections.unmodifiableList(new ArrayList<>(subjects));
            this.papers=Collections.unmodifiableList(new ArrayList<>(papers));
        }
    }
    private static List<SubjectSummary> subjectViews(Map<Subject,Totals> totals){
        List<SubjectSummary> out=new ArrayList<>();
        for(Subject s:Subject.values())out.add(new SubjectSummary(s,totals.get(s)));
        return Collections.unmodifiableList(out);
    }
    private static State hidden(Status status,JeeSundayAdmission.Route route){
        return new State(status,route,null,Collections.emptyList(),Collections.emptyList());
    }
    public static State unavailable(String exactProfile){return hidden(Status.UNAVAILABLE,JeeSundayAdmission.route(exactProfile));}
    /** Synthetic sealed-evidence input, NEVER a learner DTO or durable record. All input bytes copied. */
    static final class PaperInput {
        final JeeFrozenPaperV2 frozen;
        final String expectedAssessment, expectedDigest;
        final Slot slot;
        final Submission submission;
        final List<Response> responses;
        private final byte[] evidence;
        PaperInput(JeeFrozenPaperV2 frozen,String expectedAssessment,String expectedDigest,Slot slot,
                   Submission submission,List<Response> responses,byte[] evidence){
            this.frozen=frozen;this.expectedAssessment=expectedAssessment;this.expectedDigest=expectedDigest;
            this.slot=slot;this.submission=submission;
            this.responses=responses==null?null:Collections.unmodifiableList(new ArrayList<>(responses));
            this.evidence=evidence==null?null:evidence.clone();
        }
        private boolean complete(){return submission!=null&&responses!=null&&evidence!=null;}
    }
    private static boolean syntheticId(String s){return s!=null&&s.matches("synthetic_[A-Za-z0-9_.-]{1,150}");}
    private static void require(boolean pass,String message){if(!pass)throw new IllegalArgumentException(message);}
    private static void paperIdentity(PaperInput p,String scope,int number){
        require(p!=null&&p.frozen!=null&&p.slot!=null,"Missing frozen synthetic paper");
        JeeFrozenPaperV2 f=p.frozen;Slot s=p.slot;
        require(f.paperNumber==number&&s.paperNumber==number&&f.exam.name().equals(scope)&&
                s.exam==f.exam&&s.id().equals(f.slotId)&&s.opens.equals(f.opens)&&s.closes.equals(f.closes)&&
                s.results.equals(f.results)&&syntheticId(f.assessmentId),"Exact synthetic slot required");
        // Reuse accepted scope, expected assessment/digest and synthetic question-marker validation.
        JeeSundayStudentPresentation.previewSynthetic(scope,number,p.expectedAssessment,p.expectedDigest,f);
    }
    private static boolean belongs(PaperInput p,Principal principal){
        return p==null||p.submission==null||
            (syntheticId(p.submission.sessionId)&&syntheticId(p.submission.studentId)&&
             p.submission.studentId.equals(principal.profileId));
    }
    private static Result sealed(PaperInput p,Principal principal,long now){
        Result result=JeeSundayScoring.score(p.frozen,p.expectedDigest,principal.profileId,p.submission,p.responses,now);
        require(MessageDigest.isEqual(p.evidence,JeeSundayResultEvidence.paper(result)),"Stored evidence mismatch");
        return result;
    }
    private static Status mapped(JeeSundayResultRelease.Decision d){
        switch(d){
            case AUTH_REQUIRED:return Status.AUTH_REQUIRED;
            case SCOPE_BLOCKED:return Status.SCOPE_BLOCKED;
            case BEFORE_RELEASE:return Status.BEFORE_RELEASE;
            case AUTHORITY_UNAVAILABLE:return Status.AUTHORITY_UNAVAILABLE;
            default:return Status.DENIED;
        }
    }
    /** Each fresh synthetic observation must recompute this state; no cached authorization.
     * ELIGIBLE_PREVIEW_ONLY from the inherited gate permits ONLY fixture presentation here.
     * No keys or actual results are distributed by this candidate; local evidence isn't authority. */
    static State previewSynthetic(String exactProfile,Principal principal,PaperInput first,PaperInput second,
                                  byte[] combinedEvidence,long syntheticNow,JeeSundayResultRelease verifier,
                                  Grant grant,byte[] signature){
        JeeSundayAdmission.Route route=JeeSundayAdmission.route(exactProfile);
        boolean advanced=route==JeeSundayAdmission.Route.JEE_ADVANCED;
        if(!advanced&&route!=JeeSundayAdmission.Route.JEE_MAIN)return hidden(Status.SCOPE_BLOCKED,route);
        if(principal==null||principal.auth!=JeeSundayAdmission.Auth.ONLINE_ACTIVE||
           !syntheticId(principal.uid)||!syntheticId(principal.sessionId)||!syntheticId(principal.profileId))
            return hidden(Status.AUTH_REQUIRED,route);
        if(!exactProfile.equals(principal.targetExam)||!belongs(first,principal)||!belongs(second,principal))
            return hidden(Status.SCOPE_BLOCKED,route);
        if(syntheticNow<0)return hidden(Status.DENIED,route);
        if(first==null)return hidden(Status.INCOMPLETE,route);
        if(!advanced&&(second!=null||combinedEvidence!=null))return hidden(Status.SCOPE_BLOCKED,route);
        try{
            paperIdentity(first,exactProfile,1);
            if(advanced){
                if(second==null)return hidden(Status.INCOMPLETE,route);
                paperIdentity(second,exactProfile,2);
                JeeFrozenPaperV2.requireAdvancedPair(first.frozen,second.frozen);
            }
            // No paper totals or completion counts are exposed on any denied/incomplete path.
            if(!first.complete()||(advanced&&(!second.complete()||combinedEvidence==null)))
                return hidden(Status.INCOMPLETE,route);
            if(syntheticNow<first.slot.results.toEpochMilli())return hidden(Status.BEFORE_RELEASE,route);
            if(verifier==null||grant==null||signature==null)return hidden(Status.AUTHORITY_UNAVAILABLE,route);
            if(!syntheticId(grant.keyId))return hidden(Status.DENIED,route);
            Result a=sealed(first,principal,syntheticNow);
            Result b=null;Combined combined=null;
            JeeSundayResultRelease.Target target;
            if(advanced){
                b=sealed(second,principal,syntheticNow);
                combined=JeeSundayScoring.combine(first.frozen,a,second.frozen,b);
                require(MessageDigest.isEqual(combinedEvidence,JeeSundayResultEvidence.combined(combined)),
                    "Combined stored evidence mismatch");
                target=JeeSundayResultRelease.advanced(a,first.slot,b,second.slot,combined);
            }else target=JeeSundayResultRelease.main(a,first.slot);
            JeeSundayResultRelease.Decision d=verifier.evaluate(target,principal,syntheticNow,grant,signature);
            if(d!=JeeSundayResultRelease.Decision.ELIGIBLE_PREVIEW_ONLY)return hidden(mapped(d),route);
            return new State(Status.SYNTHETIC_RESULT,route,new Summary(advanced?combined.total:a.total),
                subjectViews(advanced?combined.bySubject:a.bySubject),
                advanced?Arrays.asList(new PaperSummary(a),new PaperSummary(b)):Collections.singletonList(new PaperSummary(a)));
        }catch(IllegalArgumentException|NullPointerException|ArithmeticException invalid){
            return hidden(Status.INTEGRITY_BLOCKED,route);
        }
    }
}
