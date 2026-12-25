package com.example.data.repository;

import java.math.BigDecimal;
import java.util.*;
import com.example.data.repository.JeeSundayPaperContract.Kind;
import com.example.data.repository.JeeSundayStudentPresentation.Question;

/** Synthetic-only in-memory draft reducer. Not an exam session, timer, persistence, score, or
 * authority. No answer keys or references to frozen payloads. A future authorized adapter must
 * canonicalize and verify drafts using the existing typed persistence contract before writing. */
public final class JeeSundayStudentInteraction {
    private JeeSundayStudentInteraction() {}
    public enum Status { UNANSWERED, INVALID, ANSWERED, MARKED_UNANSWERED, MARKED_INVALID, MARKED_ANSWERED }
    private enum Action { NAVIGATE, CHOICE, NUMBER, CLEAR, REVIEW }

    public static final class Draft {
        public final List<String> selectedIds;
        public final String numericDraft;
        private Draft(List<String> selectedIds,String numericDraft) {
            this.selectedIds=Collections.unmodifiableList(new ArrayList<>(selectedIds));
            this.numericDraft=numericDraft;
        }
    }
    private static final Draft EMPTY=new Draft(Collections.emptyList(),"");
    public static final class Summary {
        public final int answered, unanswered, invalid, marked;
        private Summary(int answered,int unanswered,int invalid,int marked){
            this.answered=answered;this.unanswered=unanswered;this.invalid=invalid;this.marked=marked;
        }
    }
    public static final class State {
        public final JeeSundayStudentPresentation.State paper;
        public final int currentIndex;
        public final Map<String,Draft> drafts;
        public final Set<String> reviewIds;
        private State(JeeSundayStudentPresentation.State paper,int currentIndex,Map<String,Draft> drafts,Set<String> reviewIds) {
            this.paper=paper;this.currentIndex=currentIndex;
            this.drafts=Collections.unmodifiableMap(new LinkedHashMap<>(drafts));
            this.reviewIds=Collections.unmodifiableSet(new LinkedHashSet<>(reviewIds));
        }
        public Question current(){return paper.questions.get(currentIndex);}
        public Draft currentDraft(){return drafts.getOrDefault(current().id,EMPTY);}
        public boolean currentMarked(){return reviewIds.contains(current().id);}
        public Status statusAt(int index){
            require(index>=0&&index<paper.questions.size(),"Question index outside paper");
            Question q=paper.questions.get(index);Draft d=drafts.getOrDefault(q.id,EMPTY);
            boolean marked=reviewIds.contains(q.id);
            if(isChoice(q.kind))return d.selectedIds.isEmpty()?(marked?Status.MARKED_UNANSWERED:Status.UNANSWERED):(marked?Status.MARKED_ANSWERED:Status.ANSWERED);
            String value=d.numericDraft.trim();
            if(value.isEmpty())return marked?Status.MARKED_UNANSWERED:Status.UNANSWERED;
            if(!validNumber(q.kind,value))return marked?Status.MARKED_INVALID:Status.INVALID;
            return marked?Status.MARKED_ANSWERED:Status.ANSWERED;
        }
        public Summary summary(){
            int answered=0,blank=0,invalid=0;
            for(int i=0;i<paper.questions.size();i++){
                switch(statusAt(i)){
                    case ANSWERED:case MARKED_ANSWERED:answered++;break;
                    case INVALID:case MARKED_INVALID:invalid++;break;
                    default:blank++;
                }
            }
            return new Summary(answered,blank,invalid,reviewIds.size());
        }
    }
    /** Event identity is scoped to a single preview object and the active question at creation. */
    public static final class Event {
        private final JeeSundayStudentPresentation.State paper;
        private final String questionId, value;
        private final Action action;
        private final int index;
        private Event(State source,Action action,String value,int index){
            this.paper=source.paper;this.questionId=source.current().id;
            this.action=action;this.value=value;this.index=index;
        }
    }
    private static void require(boolean ok,String message){if(!ok)throw new IllegalArgumentException(message);}
    private static boolean isChoice(Kind k){return k==Kind.SINGLE_CHOICE||k==Kind.MULTIPLE_CHOICE;}
    private static boolean validNumber(Kind k,String v){
        if(v.length()>48||!v.matches("[+-]?[0-9]+(\\.[0-9]{1,2})?"))return false;
        return k!=Kind.INTEGER||new BigDecimal(v).stripTrailingZeros().scale()<=0;
    }
    public static State begin(JeeSundayStudentPresentation.State paper){
        require(paper!=null&&paper.mode==JeeSundayStudentPresentation.Mode.SYNTHETIC_READ_ONLY&&!paper.questions.isEmpty(),"Synthetic presentation required");
        return new State(paper,0,Collections.emptyMap(),Collections.emptySet());
    }
    public static Event navigate(State source,int index){return new Event(source,Action.NAVIGATE,"",index);}
    public static Event option(State source,String optionId){return new Event(source,Action.CHOICE,optionId,-1);}
    public static Event number(State source,String draft){return new Event(source,Action.NUMBER,draft,-1);}
    public static Event clear(State source){return new Event(source,Action.CLEAR,"",-1);}
    public static Event review(State source){return new Event(source,Action.REVIEW,"",-1);}
    public static State reduce(State state,Event event){
        require(state!=null&&event!=null,"State and event required");
        // Ignore stale callbacks from another presentation or question. No cross-paper writes.
        if(state.paper!=event.paper||!state.current().id.equals(event.questionId))return state;
        if(event.action==Action.NAVIGATE){
            require(event.index>=0&&event.index<state.paper.questions.size(),"Question index outside paper");
            return event.index==state.currentIndex?state:new State(state.paper,event.index,state.drafts,state.reviewIds);
        }
        Question q=state.current();
        Map<String,Draft> drafts=new LinkedHashMap<>(state.drafts);Set<String> review=new LinkedHashSet<>(state.reviewIds);
        switch(event.action){
            case CHOICE:
                require(isChoice(q.kind),"Choice question required");
                require(q.options.stream().anyMatch(o->o.id.equals(event.value)),"Unknown option for active question");
                Set<String> selected=new HashSet<>(state.currentDraft().selectedIds);
                if(q.kind==Kind.SINGLE_CHOICE){
                    boolean wasSelected=selected.contains(event.value);selected.clear();if(!wasSelected)selected.add(event.value);
                }else if(!selected.remove(event.value))selected.add(event.value);
                List<String> ordered=new ArrayList<>();for(JeeSundayStudentPresentation.OptionView o:q.options)if(selected.contains(o.id))ordered.add(o.id);
                if(ordered.isEmpty())drafts.remove(q.id);else drafts.put(q.id,new Draft(ordered,""));
                break;
            case NUMBER:
                require(!isChoice(q.kind),"Numeric question required");
                require(event.value!=null&&event.value.length()<=48,"Numeric draft exceeds input bound");
                if(event.value.isEmpty())drafts.remove(q.id);else drafts.put(q.id,new Draft(Collections.emptyList(),event.value));
                break;
            case CLEAR: drafts.remove(q.id);break;
            case REVIEW: if(!review.remove(q.id))review.add(q.id);break;
            default:throw new IllegalStateException("Unknown action");
        }
        return new State(state.paper,state.currentIndex,drafts,review);
    }
}

