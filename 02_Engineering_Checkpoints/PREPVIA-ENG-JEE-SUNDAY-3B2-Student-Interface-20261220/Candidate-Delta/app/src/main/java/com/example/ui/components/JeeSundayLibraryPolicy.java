package com.example.ui.components;

import com.example.data.repository.JeeSundayAdmission;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Read-only test-library boundary. Not a session/authorization or publication service. */
public final class JeeSundayLibraryPolicy {
    private static final Set<String> PRACTICE_TYPES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "PRACTICE","CHAPTER_TEST","TOPIC_TEST","SUBJECT_TEST","FULL_SYLLABUS_TEST","PYQ_TEST","MISTAKE_TEST","REVISION_TEST"
    )));
    public static final String RESERVED_TYPE = "JEE_SUNDAY_V2";
    private JeeSundayLibraryPolicy() {}
    public static boolean isJee(JeeSundayAdmission.Route route) {
        return route == JeeSundayAdmission.Route.JEE_MAIN || route == JeeSundayAdmission.Route.JEE_ADVANCED;
    }
    public static String title(JeeSundayAdmission.Route route) {
        if (route == JeeSundayAdmission.Route.JEE_MAIN) return "JEE Main";
        if (route == JeeSundayAdmission.Route.JEE_ADVANCED) return "JEE Advanced";
        throw new IllegalArgumentException("JEE route required");
    }
    public static String status(JeeSundayAdmission.Auth auth) {
        if (auth == JeeSundayAdmission.Auth.GUEST) return "Sign in to check eligibility when exams become available.";
        if (auth == JeeSundayAdmission.Auth.OFFLINE) return "An online connection is required to verify eligibility.";
        if (auth == JeeSundayAdmission.Auth.DEVELOPMENT || auth == JeeSundayAdmission.Auth.UNAVAILABLE || auth == null)
            return "Account eligibility has not been verified.";
        return "The examination service is not available yet.";
    }
    private static boolean normalJeeType(String type, Long opens, Long closes, Long release) {
        return PRACTICE_TYPES.contains(type) && opens == null && closes == null && release == null;
    }
    /** Only legacy, unscheduled practice for the exact JEE profile can appear as a launchable row. */
    public static boolean practiceVisible(String profile, String exam, String type, boolean published,
                                          Long opens, Long closes, Long release) {
        return isJee(JeeSundayAdmission.route(profile)) && profile.equals(exam) && published &&
            normalJeeType(type, opens, closes, release);
    }
    /**
     * Existing NEET session behavior is retained for exact NEET scope. Existing private rotating JEE
     * practice attempts can be resumed; no typed/scheduled/competitive JEE record uses this runner.
     * Visibility is not authorization. The existing service must still authorize and load the session.
     */
    public static boolean legacyRunnerVisible(String profile, String exam, String type, Long opens, Long closes, Long release) {
        if (RESERVED_TYPE.equals(type)) return false;
        JeeSundayAdmission.Route route = JeeSundayAdmission.route(profile);
        if (route == JeeSundayAdmission.Route.NEET_LEGACY) return "NEET".equals(exam);
        return isJee(route) && profile.equals(exam) && normalJeeType(type, opens, closes, release);
    }
}
