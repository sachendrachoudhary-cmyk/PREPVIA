package com.example.data.repository;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;

/** Shared Sunday calendar rules for the weekly exam and the existing Biology challenge. */
public final class SundayExamSchedule {
    public static final ZoneId INDIA_ZONE = ZoneId.of("Asia/Kolkata");

    private static final LocalTime START_TIME = LocalTime.of(11, 0);
    private static final Duration FULL_PAPER_RESULT_DELAY = Duration.ofMinutes(30);

    private final Instant opensAt;
    private final Instant closesAt;
    private final Instant resultsAt;

    private SundayExamSchedule(Instant opensAt, Duration duration, Duration resultDelay) {
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("Exam duration must be positive.");
        }
        if (resultDelay.isNegative()) {
            throw new IllegalArgumentException("Result delay must be non-negative.");
        }
        this.opensAt = opensAt;
        this.closesAt = opensAt.plus(duration);
        this.resultsAt = closesAt.plus(resultDelay);
    }

    public static Instant startOnOrAfter(LocalDate dateInIndia) {
        return dateInIndia.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
                .atTime(START_TIME)
                .atZone(INDIA_ZONE)
                .toInstant();
    }

    public static SundayExamSchedule fullPaper(LocalDate dateInIndia, Duration paperDuration) {
        return fromStart(startOnOrAfter(dateInIndia), paperDuration, FULL_PAPER_RESULT_DELAY);
    }

    static SundayExamSchedule fromStart(Instant opensAt, Duration duration, Duration resultDelay) {
        return new SundayExamSchedule(opensAt, duration, resultDelay);
    }

    public Instant opensAt() {
        return opensAt;
    }

    public Instant closesAt() {
        return closesAt;
    }

    public Instant resultsAt() {
        return resultsAt;
    }

    /** The caller supplies trusted time. Early submission never changes result availability. */
    public boolean areResultsAvailableAt(Instant now) {
        return !now.isBefore(resultsAt);
    }
}
