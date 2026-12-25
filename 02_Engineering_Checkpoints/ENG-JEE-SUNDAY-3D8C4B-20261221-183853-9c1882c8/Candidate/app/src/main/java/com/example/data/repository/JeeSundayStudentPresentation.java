package com.example.data.repository;

import java.util.*;
import static com.example.data.repository.JeeSundayPaperContract.*;

/**
 * Disconnected presentation contract. Not admission, session ownership, or publication authority.
 * Only a package-private synthetic preview constructor exists. No production route or live
 * paper source may call it. A future authenticated service must supply a separate key-free DTO.
 */
public final class JeeSundayStudentPresentation {
    private JeeSundayStudentPresentation() {}
    public enum Mode { UNAVAILABLE, SYNTHETIC_READ_ONLY }
    public static final class OptionView {
        public final String id, label, text;
        private OptionView(JeeFrozenPaperV2.Option option) {
            id=option.id; label=option.label; text=option.text;
        }
    }
    public static final class Question {
        public final String id, prompt;
        public final Subject subject;
        public final Kind kind;
        public final int sectionIndex, fullMarks, penalty;
        public final boolean subsetPartialCredit;
        public final List<OptionView> options;
        private Question(JeeFrozenPaperV2.QuestionView q) {
            id=q.id; prompt=q.prompt; subject=q.subject; kind=q.kind;
            sectionIndex=q.sectionIndex; fullMarks=q.fullMarks; penalty=q.penalty;
            subsetPartialCredit=q.subsetPartialCredit;
            List<OptionView> copy=new ArrayList<>();
            for(JeeFrozenPaperV2.Option o:q.options) copy.add(new OptionView(o));
            options=Collections.unmodifiableList(copy);
        }
    }
    public static final class State {
        public final Mode mode;
        public final JeeSundayAdmission.Route route;
        public final int paperNumber, maximumMarks;
        public final List<Question> questions;
        private State(Mode mode,JeeSundayAdmission.Route route,int paperNumber,int maximumMarks,List<Question> questions) {
            this.mode=mode; this.route=route; this.paperNumber=paperNumber; this.maximumMarks=maximumMarks;
            this.questions=Collections.unmodifiableList(new ArrayList<>(questions));
        }
    }
    public static State unavailable(String exactProfile) {
        return new State(Mode.UNAVAILABLE,JeeSundayAdmission.route(exactProfile),0,0,Collections.emptyList());
    }
    private static void require(boolean check,String message) {
        if(!check) throw new IllegalArgumentException(message);
    }
    /** Synthetic test harness only. Names/labels are a fixture convention, not an auth guarantee. */
    static State previewSynthetic(String exactProfile,int requestedPaper,String expectedAssessment,
                                  String expectedDigest,JeeFrozenPaperV2 p) {
        JeeSundayAdmission.Route route=JeeSundayAdmission.route(exactProfile);
        require(route==JeeSundayAdmission.Route.JEE_MAIN || route==JeeSundayAdmission.Route.JEE_ADVANCED,"JEE profile required");
        require(p!=null && p.exam.name().equals(exactProfile) && p.paperNumber==requestedPaper &&
                requestedPaper>=1 && requestedPaper<=(route==JeeSundayAdmission.Route.JEE_MAIN?1:2),"Exact paper required");
        require(p.assessmentId.equals(expectedAssessment) && p.sha256.equals(expectedDigest),"Paper identity mismatch");
        require(p.assessmentId.startsWith("synthetic_"),"Synthetic fixture required");
        List<Question> questions=new ArrayList<>();
        Set<String> seen=new HashSet<>();
        for(JeeFrozenPaperV2.QuestionView q:p.questions()) {
            require(q.id.startsWith("synthetic_") && q.prompt.startsWith("Synthetic ") && seen.add(q.id),"Synthetic distinct question required");
            questions.add(new Question(q));
        }
        require(!questions.isEmpty() && questions.size()==p.questionCount,"Incomplete paper");
        return new State(Mode.SYNTHETIC_READ_ONLY,route,requestedPaper,p.maximumMarks,questions);
    }
}

