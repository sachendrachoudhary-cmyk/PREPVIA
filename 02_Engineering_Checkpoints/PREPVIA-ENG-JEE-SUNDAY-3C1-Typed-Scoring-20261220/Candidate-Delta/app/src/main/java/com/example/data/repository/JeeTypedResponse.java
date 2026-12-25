package com.example.data.repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import com.example.data.repository.JeeSundayPaperContract.Kind;

/** Canonical response storage, no access to answer keys or marks. */
public final class JeeTypedResponse {
    public enum Type { BLANK, CHOICES, NUMBER }
    public final Type type;
    public final String value;
    private JeeTypedResponse(Type type,String value){this.type=type;this.value=value;}
    private static void require(boolean condition,String message){if(!condition)throw new IllegalArgumentException(message);}
    public static JeeTypedResponse blank(){return new JeeTypedResponse(Type.BLANK,"");}
    public static JeeTypedResponse choices(JeeFrozenPaperV2.QuestionView question,List<String> selected){
        require(question.kind==Kind.SINGLE_CHOICE||question.kind==Kind.MULTIPLE_CHOICE,"Choice question required");
        require(selected!=null&&selected.size()<=4,"Invalid selected options");
        Set<String> ids=new HashSet<>(selected);
        require(ids.size()==selected.size(),"Duplicate option selection");
        if(question.kind==Kind.SINGLE_CHOICE)require(ids.size()<=1,"One option only");
        if(ids.isEmpty())return blank();
        StringBuilder out=new StringBuilder();
        for(JeeFrozenPaperV2.Option opt:question.options)if(ids.remove(opt.id))out.append(opt.id.length()).append(':').append(opt.id);
        require(ids.isEmpty(),"Unknown option");
        return new JeeTypedResponse(Type.CHOICES,out.toString());
    }
    public static JeeTypedResponse number(JeeFrozenPaperV2.QuestionView question,String entered){
        require(question.kind==Kind.INTEGER||question.kind==Kind.DECIMAL_RANGE,"Numeric question required");
        if(entered==null||entered.trim().isEmpty())return blank();
        String v=entered.trim();
        require(v.length()<=48&&v.matches("[+-]?[0-9]+(\\.[0-9]{1,2})?"),"Invalid numerical entry");
        if(question.kind==Kind.INTEGER)require(new BigDecimal(v).stripTrailingZeros().scale()<=0,"Integer required");
        return new JeeTypedResponse(Type.NUMBER,v);
    }
    public static List<String> choiceIds(String encoded){
        require(encoded!=null&&encoded.length()<=262176,"Invalid choice encoding");
        List<String> ids=new ArrayList<>();int i=0;
        while(i<encoded.length()){
            int colon=encoded.indexOf(':',i);
            require(colon>i&&colon-i<=5,"Invalid option length");
            String length=encoded.substring(i,colon);
            require(length.matches("[1-9][0-9]*"),"Invalid option length");
            int n=Integer.parseInt(length);int start=colon+1;
            require(n<=65536&&n<=encoded.length()-start&&ids.size()<4,"Invalid option size");
            ids.add(encoded.substring(start,start+n));i=start+n;
        }
        return Collections.unmodifiableList(ids);
    }
    public static JeeTypedResponse restore(JeeFrozenPaperV2.QuestionView q,String type,String value){
        require(type!=null&&value!=null,"Missing answer fields");
        Type t=Type.valueOf(type);
        JeeTypedResponse actual=t==Type.BLANK?blank():t==Type.CHOICES?choices(q,choiceIds(value)):number(q,value);
        require(t==actual.type&&value.equals(actual.value),"Noncanonical response");
        return actual;
    }
    public static void requireOpen(Instant opens,Instant closes,Instant now){
        require(now!=null&&!now.isBefore(opens)&&now.isBefore(closes),"Outside exam window");
    }
    public static void requireMonotonic(long last,long now){require(now>=last,"Time moved backwards");}
    public static boolean autoSubmission(Instant closes,Instant now){return !now.isBefore(closes);}
}
