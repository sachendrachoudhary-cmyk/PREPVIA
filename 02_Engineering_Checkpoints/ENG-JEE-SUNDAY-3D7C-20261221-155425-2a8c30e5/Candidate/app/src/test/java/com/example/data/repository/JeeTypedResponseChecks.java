package com.example.data.repository;
import java.time.*;
import java.nio.file.*;
import java.util.*;
import static com.example.data.repository.JeeSundayPaperContract.*;
public final class JeeTypedResponseChecks {
    private static JeeFrozenPaperV2 paper;
    private static final Slot SLOT=mainSlot(LocalDate.of(2026,12,27));
    private static void check(boolean x){if(!x)throw new AssertionError("Check failed");}
    private static void reject(Runnable r){try{r.run();}catch(IllegalArgumentException x){return;}throw new AssertionError("Expected rejection");}
    private static JeeFrozenPaperV2.QuestionView choice(){return paper.questions().get(0);}
    private static JeeFrozenPaperV2.QuestionView numeric(){return paper.questions().get(20);}
    public static void choiceRoundTrip(){
        String id=choice().options.get(2).id;JeeTypedResponse r=JeeTypedResponse.choices(choice(),Collections.singletonList(id));
        check(r.type==JeeTypedResponse.Type.CHOICES&&JeeTypedResponse.choiceIds(r.value).equals(Collections.singletonList(id)));
        check(JeeTypedResponse.restore(choice(),r.type.name(),r.value).value.equals(r.value));
    }
    public static void wrongOption(){reject(()->JeeTypedResponse.choices(choice(),Collections.singletonList("not-in-paper")));}
    public static void duplicateOption(){String id=choice().options.get(0).id;reject(()->JeeTypedResponse.choices(choice(),Arrays.asList(id,id)));}
    public static void multipleInSingle(){reject(()->JeeTypedResponse.choices(choice(),Arrays.asList(choice().options.get(0).id,choice().options.get(1).id)));}
    public static void numericRoundTrip(){JeeTypedResponse r=JeeTypedResponse.number(numeric()," -12.0 ");check(r.type==JeeTypedResponse.Type.NUMBER&&r.value.equals("-12.0"));check(JeeTypedResponse.restore(numeric(),r.type.name(),r.value).value.equals("-12.0"));}
    public static void rejectMalformedNumber(){reject(()->JeeTypedResponse.number(numeric(),"1e3"));reject(()->JeeTypedResponse.number(numeric(),"1.25"));reject(()->JeeTypedResponse.number(numeric(),"NaN"));}
    public static void blankRoundTrip(){check(JeeTypedResponse.choices(choice(),Collections.emptyList()).type==JeeTypedResponse.Type.BLANK);check(JeeTypedResponse.number(numeric()," ").type==JeeTypedResponse.Type.BLANK);check(JeeTypedResponse.restore(numeric(),"BLANK","").value.isEmpty());}
    public static void crossKindRejected(){reject(()->JeeTypedResponse.number(choice(),"1"));reject(()->JeeTypedResponse.choices(numeric(),Collections.emptyList()));}
    public static void malformedEncoding(){reject(()->JeeTypedResponse.choiceIds("0:"));reject(()->JeeTypedResponse.choiceIds("1:x2:y"));reject(()->JeeTypedResponse.choiceIds("01:x"));reject(()->JeeTypedResponse.restore(choice(),"BLANK","junk"));reject(()->JeeTypedResponse.restore(choice(),"CHOICES",""));}
    public static void windowBoundaries(){reject(()->JeeTypedResponse.requireOpen(SLOT.opens,SLOT.closes,SLOT.opens.minusMillis(1)));JeeTypedResponse.requireOpen(SLOT.opens,SLOT.closes,SLOT.opens);JeeTypedResponse.requireOpen(SLOT.opens,SLOT.closes,SLOT.closes.minusMillis(1));reject(()->JeeTypedResponse.requireOpen(SLOT.opens,SLOT.closes,SLOT.closes));}
    public static void rollbackClock(){reject(()->JeeTypedResponse.requireMonotonic(100,99));JeeTypedResponse.requireMonotonic(100,100);}
    public static void autoClose(){check(!JeeTypedResponse.autoSubmission(SLOT.closes,SLOT.closes.minusMillis(1))&&JeeTypedResponse.autoSubmission(SLOT.closes,SLOT.closes));}
    public static void main(String[] args)throws Exception{
        paper=JeeFrozenPaperV2.restore(Files.readAllBytes(Paths.get(args[0])),args[1],"synthetic_main",SLOT);
        runChecks();
    }
    public static void runChecks()throws Exception{
        java.lang.reflect.Method[] ms=JeeTypedResponseChecks.class.getDeclaredMethods();Arrays.sort(ms,Comparator.comparing(java.lang.reflect.Method::getName));int n=0;
        for(java.lang.reflect.Method m:ms)if(java.lang.reflect.Modifier.isPublic(m.getModifiers())&&m.getParameterCount()==0&&m.getReturnType()==void.class&&!m.getName().equals("runChecks")){m.invoke(null);System.out.println("PASS "+m.getName());n++;}
        if(n!=12)throw new AssertionError("Unexpected check count "+n);System.out.println("TOTAL "+n+"/"+n+" PASS");
    }
}
