package com.example;

import com.example.data.repository.SundayExamSchedule;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SundayExamScheduleTest {
    @Test
    public void opensOnSundayAtElevenInIndia() {
        Instant sundayStart = Instant.parse("2026-12-13T05:30:00Z");

        assertEquals(sundayStart, SundayExamSchedule.startOnOrAfter(LocalDate.of(2026, 12, 12)));
        assertEquals(sundayStart, SundayExamSchedule.startOnOrAfter(LocalDate.of(2026, 12, 13)));
        assertEquals(Instant.parse("2026-12-20T05:30:00Z"),
                SundayExamSchedule.startOnOrAfter(LocalDate.of(2026, 12, 14)));
    }

    @Test
    public void earlySubmissionDoesNotRevealResults() {
        SundayExamSchedule schedule =
                SundayExamSchedule.fullPaper(LocalDate.of(2026, 12, 13), Duration.ofHours(3));

        assertEquals(Instant.parse("2026-12-13T05:30:00Z"), schedule.opensAt());
        assertEquals(Instant.parse("2026-12-13T08:30:00Z"), schedule.closesAt());
        assertEquals(Instant.parse("2026-12-13T09:00:00Z"), schedule.resultsAt());
        assertFalse(schedule.areResultsAvailableAt(Instant.parse("2026-12-13T06:30:00Z")));
        assertFalse(schedule.areResultsAvailableAt(schedule.closesAt()));
        assertFalse(schedule.areResultsAvailableAt(schedule.resultsAt().minusMillis(1)));
        assertTrue(schedule.areResultsAvailableAt(schedule.resultsAt()));
    }

    @Test
    public void resultTimeUsesActualPaperDurationAcrossYearBoundary() {
        SundayExamSchedule schedule =
                SundayExamSchedule.fullPaper(LocalDate.of(2026, 12, 31), Duration.ofMinutes(150));

        assertEquals(Instant.parse("2027-01-03T05:30:00Z"), schedule.opensAt());
        assertEquals(Instant.parse("2027-01-03T08:00:00Z"), schedule.closesAt());
        assertEquals(Instant.parse("2027-01-03T08:30:00Z"), schedule.resultsAt());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsZeroLengthPapers() {
        SundayExamSchedule.fullPaper(LocalDate.of(2026, 12, 13), Duration.ZERO);
    }
}
