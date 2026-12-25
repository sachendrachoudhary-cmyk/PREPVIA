package com.example.ui.components;

import com.example.data.repository.JeeSundayAdmission;
import java.util.Arrays;
import java.util.Objects;
import static com.example.ui.components.JeeSundayLibraryPolicy.*;
import com.example.data.repository.JeeSundayAdmission.Auth;
import com.example.data.repository.JeeSundayAdmission.Route;

public final class JeeSundayLibraryPolicyChecks {
    private static void eq(Object expected,Object actual){if(!Objects.equals(expected,actual))throw new AssertionError("Expected "+expected+", got "+actual);}
    private static boolean practice(String profile,String exam,String type,boolean published){return practiceVisible(profile,exam,type,published,null,null,null);}
    private static boolean runner(String profile,String exam,String type){return legacyRunnerVisible(profile,exam,type,null,null,null);}
    public static void exactRoute(){
        eq(true,isJee(JeeSundayAdmission.route("JEE_MAIN")));eq(true,isJee(JeeSundayAdmission.route("JEE_ADVANCED")));
        eq(false,isJee(JeeSundayAdmission.route("NEET")));
        for(String unknown:Arrays.asList(null,"JEE","jee_main","JEE_MAIN ","NEET_UG",""))eq(false,isJee(JeeSundayAdmission.route(unknown)));
    }
    public static void correctTitles(){eq("JEE Main",title(Route.JEE_MAIN));eq("JEE Advanced",title(Route.JEE_ADVANCED));}
    public static void invalidTitleRejected(){try{title(Route.BLOCK_UNKNOWN);throw new AssertionError("Expected rejection");}catch(IllegalArgumentException ok){/*expected*/}}
    public static void ordinaryPracticeRetained(){for(String type:Arrays.asList("PRACTICE","CHAPTER_TEST","TOPIC_TEST","SUBJECT_TEST","FULL_SYLLABUS_TEST","PYQ_TEST","MISTAKE_TEST","REVISION_TEST"))eq(true,practice("JEE_MAIN","JEE_MAIN",type,true));}
    public static void scopeIsolation(){eq(false,practice("JEE_MAIN","JEE_ADVANCED","PRACTICE",true));eq(false,practice("JEE_ADVANCED","JEE_MAIN","PRACTICE",true));eq(false,practice("JEE_MAIN","NEET","PRACTICE",true));}
    public static void unknownProfileDenied(){eq(false,practice("JEE","JEE","PRACTICE",true));eq(false,runner("JEE","JEE","PRACTICE"));eq(false,runner(null,"NEET","PRACTICE"));}
    public static void unpublishedPracticeDenied(){eq(false,practice("JEE_MAIN","JEE_MAIN","CHAPTER_TEST",false));}
    public static void reservedSundayDeniedEvenIfPublished(){eq(false,practice("JEE_MAIN","JEE_MAIN",RESERVED_TYPE,true));eq(false,runner("JEE_MAIN","JEE_MAIN",RESERVED_TYPE));eq(false,runner("NEET","NEET",RESERVED_TYPE));}
    public static void scheduledJeeCannotUseLegacy(){for(Long[] t:Arrays.asList(new Long[]{1L,null,null},new Long[]{null,2L,null},new Long[]{null,null,3L})){eq(false,practiceVisible("JEE_MAIN","JEE_MAIN","PRACTICE",true,t[0],t[1],t[2]));eq(false,legacyRunnerVisible("JEE_MAIN","JEE_MAIN","PRACTICE",t[0],t[1],t[2]));}}
    public static void competitiveUnknownCannotUseLegacy(){for(String type:Arrays.asList(null,"COMPETITIVE_EXAM","SUNDAY","UNRECOGNIZED")){eq(false,practice("JEE_ADVANCED","JEE_ADVANCED",type,true));eq(false,runner("JEE_ADVANCED","JEE_ADVANCED",type));}}
    public static void neetLegacySundayRetained(){eq(true,legacyRunnerVisible("NEET","NEET","COMPETITIVE_EXAM",1L,2L,3L));eq(true,runner("NEET","NEET","CHAPTER_TEST"));eq(false,runner("NEET","JEE_MAIN","CHAPTER_TEST"));}
    public static void privatePracticeSessionRemainsVisible(){eq(true,runner("JEE_ADVANCED","JEE_ADVANCED","CHAPTER_TEST"));eq(false,runner("JEE_ADVANCED","JEE_MAIN","CHAPTER_TEST"));}
    public static void authMessagesFailClosed(){eq("The examination service is not available yet.",status(Auth.ONLINE_ACTIVE));eq("Sign in to check eligibility when exams become available.",status(Auth.GUEST));eq("An online connection is required to verify eligibility.",status(Auth.OFFLINE));for(Auth auth:Arrays.asList(Auth.DEVELOPMENT,Auth.UNAVAILABLE,null))eq("Account eligibility has not been verified.",status(auth));}
    public static void main(String[] args)throws Exception {
        java.lang.reflect.Method[] ms=JeeSundayLibraryPolicyChecks.class.getDeclaredMethods();
        Arrays.sort(ms,java.util.Comparator.comparing(java.lang.reflect.Method::getName));
        int n=0;
        for(java.lang.reflect.Method m:ms)if(java.lang.reflect.Modifier.isPublic(m.getModifiers())&&java.lang.reflect.Modifier.isStatic(m.getModifiers())&&m.getReturnType()==void.class&&m.getParameterCount()==0){m.invoke(null);System.out.println("PASS "+m.getName());n++;}
        eq(13,n);System.out.println("TOTAL "+n+"/"+n+" PASS");
    }
}
