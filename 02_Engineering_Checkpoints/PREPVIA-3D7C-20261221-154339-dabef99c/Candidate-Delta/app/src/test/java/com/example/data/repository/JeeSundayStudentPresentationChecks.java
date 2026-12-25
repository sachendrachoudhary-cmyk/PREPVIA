package com.example.data.repository;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.lang.reflect.*;
import static com.example.data.repository.JeeSundayPaperContract.*;
import static com.example.data.repository.JeeFrozenPaperV2.*;
import static com.example.data.repository.JeeSundayStudentPresentation.*;
public final class JeeSundayStudentPresentationChecks {
    private static final LocalDate DATE=LocalDate.of(2026,12,27);
    private static final String SYL=String.format(Locale.ROOT,"%064x",2027);
    private static void check(boolean x){if(!x)throw new AssertionError("Check failed");}
    private static void reject(Runnable fn){try{fn.run();}catch(IllegalArgumentException e){return;}throw new AssertionError("Expected rejection");}
    private static void immutable(Runnable fn){try{fn.run();}catch(UnsupportedOperationException e){return;}throw new AssertionError("Expected immutable list");}
    private static List<Section> advanced(){
        List<Section> sections=new ArrayList<>();
        for(Subject s:Subject.values()){
            sections.add(new Section(s,Kind.SINGLE_CHOICE,1,3,1,false));
            sections.add(new Section(s,Kind.MULTIPLE_CHOICE,1,4,1,true));
            sections.add(new Section(s,Kind.DECIMAL_RANGE,1,4,0,false));
        }
        return sections;
    }
    static JeeFrozenPaperV2 fixture(Slot slot,String id,boolean syntheticPrompt) {
        List<Section> sections=slot.exam==Exam.JEE_MAIN?main2027Sections():advanced();
        List<Selection> rows=new ArrayList<>();Map<String,Binding> bindings=new HashMap<>();
        int ix=0;
        for(int j=0;j<sections.size();j++){
            Section s=sections.get(j);
            for(int n=0;n<s.count;n++){
                String q="synthetic_"+slot.paperNumber+"_"+(++ix);
                List<Option> options=new ArrayList<>();int mask=0;BigDecimal low=null,high=null;
                if(s.kind==Kind.SINGLE_CHOICE || s.kind==Kind.MULTIPLE_CHOICE){
                    for(int k=0;k<4;k++)options.add(new Option(q+"_opt"+k,String.valueOf((char)('A'+k)),"Choice "+k));
                    mask=s.kind==Kind.SINGLE_CHOICE?2:7;
                }else{low=new BigDecimal("12");high=low;}
                Content c=new Content(q,"concept_"+ix,s.subject,s.kind,(syntheticPrompt?"Synthetic ":"Actual ")+"question "+ix,"Hidden explanation",options,mask,low,high);
                String rev=String.format(Locale.ROOT,"%064x",ix);
                rows.add(new Selection(new Item(q,rev,slot.exam,s.subject,s.kind,j),c));
                bindings.put(q,new Binding(q,rev,c.payloadSha256(),"synthetic_evidence_"+ix,slot.exam,2027,1,SYL));
            }
        }
        return capture(id,slot,2027,1,SYL,"candidate-policy",slot.opens.minusSeconds(3600),sections,rows,bindings);
    }
    static JeeFrozenPaperV2 mainPaper(){return fixture(mainSlot(DATE),"synthetic_main",true);}
    static JeeFrozenPaperV2 advancedPaper(int paper){return fixture(advancedSlots(DATE,Duration.ofMinutes(270)).get(paper-1),"synthetic_adv"+paper,true);}
    public static State mainPreview(){JeeFrozenPaperV2 p=mainPaper();return previewSynthetic("JEE_MAIN",1,p.assessmentId,p.sha256,p);}
    public static State advancedPreview(int paper){JeeFrozenPaperV2 p=advancedPaper(paper);return previewSynthetic("JEE_ADVANCED",paper,p.assessmentId,p.sha256,p);}
    public static void mainExactStructure(){State x=mainPreview();check(x.route==JeeSundayAdmission.Route.JEE_MAIN&&x.paperNumber==1&&x.questions.size()==75&&x.maximumMarks==300);}
    public static void advancedExactPaperScope(){State x=advancedPreview(2);check(x.route==JeeSundayAdmission.Route.JEE_ADVANCED&&x.paperNumber==2&&x.questions.size()==9&&x.maximumMarks==33);}
    public static void unknownAndNeetUnavailable(){for(String s:new String[]{null,"JEE","NEET","jee_main"}){State x=unavailable(s);check(x.mode==Mode.UNAVAILABLE&&x.questions.isEmpty()&&x.paperNumber==0&&x.maximumMarks==0);}}
    public static void exactScopeMismatchRejected(){JeeFrozenPaperV2 p=mainPaper();reject(()->previewSynthetic("JEE_ADVANCED",1,p.assessmentId,p.sha256,p));reject(()->previewSynthetic("NEET",1,p.assessmentId,p.sha256,p));}
    public static void wrongPaperRejected(){JeeFrozenPaperV2 p=advancedPaper(2);reject(()->previewSynthetic("JEE_ADVANCED",1,p.assessmentId,p.sha256,p));}
    public static void wrongDigestOrAssessmentRejected(){JeeFrozenPaperV2 p=mainPaper();reject(()->previewSynthetic("JEE_MAIN",1,"synthetic_other",p.sha256,p));reject(()->previewSynthetic("JEE_MAIN",1,p.assessmentId,SYL,p));}
    public static void nonSyntheticAssessmentRejected(){JeeFrozenPaperV2 p=fixture(mainSlot(DATE),"live_main",true);reject(()->previewSynthetic("JEE_MAIN",1,p.assessmentId,p.sha256,p));}
    public static void nonSyntheticPromptRejected(){JeeFrozenPaperV2 p=fixture(mainSlot(DATE),"synthetic_main",false);reject(()->previewSynthetic("JEE_MAIN",1,p.assessmentId,p.sha256,p));}
    public static void preservesQuestionOptionOrder(){JeeFrozenPaperV2 p=mainPaper();State x=mainPreview();for(int i=0;i<x.questions.size();i++){Question q=x.questions.get(i);QuestionView original=p.questions().get(i);check(q.id.equals(original.id)&&q.prompt.equals(original.prompt)&&q.kind==original.kind&&q.subject==original.subject&&q.sectionIndex==original.sectionIndex&&q.fullMarks==original.fullMarks&&q.penalty==original.penalty&&q.options.size()==original.options.size());for(int j=0;j<q.options.size();j++){check(q.options.get(j).id.equals(original.options.get(j).id)&&q.options.get(j).label.equals(original.options.get(j).label)&&q.options.get(j).text.equals(original.options.get(j).text));}}}
    public static void numericAndMultipleKindsDistinct(){State x=advancedPreview(1);check(x.questions.get(0).kind==Kind.SINGLE_CHOICE&&x.questions.get(1).kind==Kind.MULTIPLE_CHOICE&&x.questions.get(1).options.size()==4&&x.questions.get(2).kind==Kind.DECIMAL_RANGE&&x.questions.get(2).options.isEmpty());check(mainPreview().questions.get(20).kind==Kind.INTEGER);}
    public static void immutableProjection(){State x=mainPreview();immutable(()->x.questions.clear());immutable(()->x.questions.get(0).options.clear());}
    public static void presentationHasNoKeyResultOrSessionFields(){check(fields(State.class).equals(new HashSet<>(Arrays.asList("mode","route","paperNumber","maximumMarks","questions"))));check(fields(Question.class).equals(new HashSet<>(Arrays.asList("id","prompt","subject","kind","sectionIndex","fullMarks","penalty","subsetPartialCredit","options"))));check(fields(OptionView.class).equals(new HashSet<>(Arrays.asList("id","label","text"))));}
    private static Set<String> fields(Class<?> c){Set<String> s=new HashSet<>();for(Field f:c.getDeclaredFields())s.add(f.getName());return s;}
    public static void main(String[] args)throws Exception{List<Method> tests=new ArrayList<>();for(Method m:JeeSundayStudentPresentationChecks.class.getDeclaredMethods())if(Modifier.isPublic(m.getModifiers())&&Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class)tests.add(m);tests.sort(Comparator.comparing(Method::getName));for(Method m:tests){m.invoke(null);System.out.println("PASS "+m.getName());}System.out.println("TOTAL "+tests.size()+"/"+tests.size()+" PASS");}
}

