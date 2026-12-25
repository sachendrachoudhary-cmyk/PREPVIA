package com.example.data.repository;
import java.util.*;
import java.lang.reflect.*;
import static com.example.data.repository.JeeSundayStudentInteraction.*;
public final class JeeSundayStudentInteractionChecks {
    private static void check(boolean x){if(!x)throw new AssertionError("Check failed");}
    private static void reject(Runnable run){try{run.run();}catch(IllegalArgumentException e){return;}throw new AssertionError("Expected rejection");}
    private static void immutable(Runnable run){try{run.run();}catch(UnsupportedOperationException e){return;}throw new AssertionError("Expected immutable collection");}
    private static State mainState(){return begin(JeeSundayStudentPresentationChecks.mainPreview());}
    private static State advState(int paper){return begin(JeeSundayStudentPresentationChecks.advancedPreview(paper));}
    private static State go(State s,int i){return reduce(s,navigate(s,i));}
    private static State choice(State s,int i){return reduce(s,option(s,s.current().options.get(i).id));}
    private static State num(State s,String v){return reduce(s,number(s,v));}
    private static State mark(State s){return reduce(s,review(s));}
    private static String id(State s,int i){return s.current().options.get(i).id;}
    public static void unavailableRejected(){reject(()->begin(JeeSundayStudentPresentation.unavailable("JEE_MAIN")));reject(()->begin(null));}
    public static void initialStateExact(){State s=mainState();check(s.currentIndex==0&&s.drafts.isEmpty()&&s.reviewIds.isEmpty()&&s.summary().unanswered==75&&s.summary().answered==0&&s.summary().invalid==0);}
    public static void navigationBounds(){State s=mainState();reject(()->go(s,-1));reject(()->go(s,75));check(go(s,74).currentIndex==74);}
    public static void navigationPreservesDrafts(){State s=choice(mainState(),1);String selected=id(s,1);s=go(s,74);check(s.currentDraft().selectedIds.isEmpty());s=go(s,0);check(s.currentDraft().selectedIds.equals(Collections.singletonList(selected)));}
    public static void singleChoiceReplaces(){State s=choice(mainState(),0);s=choice(s,2);check(s.currentDraft().selectedIds.equals(Collections.singletonList(id(s,2))));check(s.summary().answered==1);}
    public static void singleChoiceToggleClears(){State s=choice(mainState(),2);s=choice(s,2);check(s.currentDraft().selectedIds.isEmpty()&&s.statusAt(0)==Status.UNANSWERED);}
    public static void multipleChoiceCanonicalOrder(){State s=go(advState(1),1);s=choice(s,3);s=choice(s,0);s=choice(s,2);check(s.currentDraft().selectedIds.equals(Arrays.asList(id(s,0),id(s,2),id(s,3))));}
    public static void multipleChoiceToggle(){State s=go(advState(1),1);s=choice(s,0);s=choice(s,2);s=choice(s,0);check(s.currentDraft().selectedIds.equals(Collections.singletonList(id(s,2))));}
    public static void wrongOptionRejected(){State s=mainState();reject(()->reduce(s,option(s,"different_question_option")));reject(()->reduce(s,option(s,null)));}
    public static void staleQuestionEventIgnored(){State s=mainState();Event e=option(s,id(s,0));State next=go(s,1);check(reduce(next,e)==next&&next.drafts.isEmpty());}
    public static void crossPaperEventIgnored(){State a=mainState(),b=advState(1);Event e=option(a,id(a,0));check(reduce(b,e)==b&&b.drafts.isEmpty());}
    public static void wrongTypedInputRejected(){State a=mainState(),b=go(a,20);reject(()->num(a,"12"));reject(()->reduce(b,option(b,"invalid")));}
    public static void integerDraftValidation(){State s=go(mainState(),20);s=num(s,"-12");check(s.statusAt(20)==Status.ANSWERED);s=num(s,"12.0");check(s.statusAt(20)==Status.ANSWERED);s=num(s,"12.25");check(s.statusAt(20)==Status.INVALID);}
    public static void decimalDraftValidation(){State s=go(advState(1),2);s=num(s,"+1.75");check(s.statusAt(2)==Status.ANSWERED);s=num(s,"1.755");check(s.statusAt(2)==Status.INVALID);s=num(s,"1e2");check(s.statusAt(2)==Status.INVALID);}
    public static void incompleteAndBlankDrafts(){State s=go(mainState(),20);s=num(s,"-");check(s.statusAt(20)==Status.INVALID);s=num(s," ");check(s.statusAt(20)==Status.UNANSWERED);s=num(s,"");check(!s.drafts.containsKey(s.current().id));}
    public static void numericBoundRejected(){State s=go(mainState(),20);char[] large=new char[49];Arrays.fill(large,'1');reject(()->num(s,new String(large)));reject(()->num(s,null));}
    public static void invalidDraftRetainedAcrossNavigation(){State s=num(go(mainState(),20),"12.");s=go(s,0);s=go(s,20);check(s.currentDraft().numericDraft.equals("12.")&&s.summary().invalid==1);}
    public static void reviewIndependentFromAnswer(){State s=mark(mainState());check(s.statusAt(0)==Status.MARKED_UNANSWERED);s=choice(s,1);check(s.statusAt(0)==Status.MARKED_ANSWERED);s=mark(s);check(s.statusAt(0)==Status.ANSWERED);}
    public static void clearRetainsReview(){State s=mark(choice(mainState(),0));s=reduce(s,clear(s));check(s.statusAt(0)==Status.MARKED_UNANSWERED&&s.currentMarked());}
    public static void summaryBalancesAllQuestions(){State s=choice(mainState(),0);s=mark(s);s=go(s,20);s=num(s,"-");s=mark(s);Summary t=s.summary();check(t.answered==1&&t.invalid==1&&t.unanswered==73&&t.marked==2&&s.statusAt(20)==Status.MARKED_INVALID);}
    public static void stateAndDraftImmutable(){State a=mainState(),b=choice(a,0);check(a.drafts.isEmpty());immutable(()->b.drafts.clear());immutable(()->b.reviewIds.add("x"));immutable(()->b.currentDraft().selectedIds.clear());}
    public static void advancedPapersRemainIndependent(){State a=choice(advState(1),0),b=advState(2);check(a.paper.paperNumber==1&&b.paper.paperNumber==2&&b.drafts.isEmpty()&&b.summary().unanswered==9);check(reduce(b,review(a))==b);}
    public static void main(String[] args)throws Exception{List<Method> tests=new ArrayList<>();for(Method m:JeeSundayStudentInteractionChecks.class.getDeclaredMethods())if(Modifier.isPublic(m.getModifiers())&&Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class)tests.add(m);tests.sort(Comparator.comparing(Method::getName));for(Method m:tests){m.invoke(null);System.out.println("PASS "+m.getName());}System.out.println("TOTAL "+tests.size()+"/"+tests.size()+" PASS");}
}

