package com.example.data.repository;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/**
 * Isolated, side-effect-free JEE weekly exam domain contract. Not a publication authorization.
 * Uses the existing Sunday calendar; never routes JEE through NEET scoring.
 * Exact revision evidence and persistence must be validated by the existing governed repository.
 */
public final class JeeSundayPaperContract {
    private JeeSundayPaperContract() {}
    public enum Exam { JEE_MAIN, JEE_ADVANCED }
    public enum Subject { PHYSICS, CHEMISTRY, MATHEMATICS }
    public enum Kind { SINGLE_CHOICE, MULTIPLE_CHOICE, INTEGER, DECIMAL_RANGE }
    private static final Duration PAPER_DURATION = Duration.ofHours(3);
    private static final Duration RELEASE_DELAY = Duration.ofMinutes(30);
    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }

    public static final class Slot {
        public final Exam exam;
        public final int paperNumber;
        public final Instant opens, closes, results;
        private Slot(Exam exam, int paperNumber, Instant opens, Instant results) {
            this.exam = exam; this.paperNumber = paperNumber; this.opens = opens;
            this.closes = opens.plus(PAPER_DURATION); this.results = results;
        }
        public String id() {
            return "sunday_" + exam.name().toLowerCase(Locale.ROOT) + "_" + paperNumber + "_" + opens.toEpochMilli();
        }
        public boolean canEnter(Instant now) { return !now.isBefore(opens) && now.isBefore(closes); }
        public boolean canReveal(Instant now) { return !now.isBefore(results); }
        public Duration remaining(Instant now) {
            require(!now.isBefore(opens), "Paper has not opened");
            return now.isBefore(closes) ? Duration.between(now, closes) : Duration.ZERO;
        }
        public boolean acceptsProfile(String targetExam) { return exam.name().equals(targetExam); }
    }

    public static Slot mainSlot(LocalDate indiaDate) {
        SundayExamSchedule s = SundayExamSchedule.fullPaper(indiaDate, PAPER_DURATION);
        return new Slot(Exam.JEE_MAIN, 1, s.opensAt(), s.resultsAt());
    }
    /** Product mock timing, not a claim about official examination clock times. */
    public static List<Slot> advancedSlots(LocalDate indiaDate, Duration secondPaperOffset) {
        require(secondPaperOffset != null && secondPaperOffset.compareTo(PAPER_DURATION) > 0
                && secondPaperOffset.compareTo(Duration.ofHours(9)) <= 0, "Paper 2 needs a nonoverlapping same-day slot");
        Instant first = SundayExamSchedule.startOnOrAfter(indiaDate);
        Instant second = first.plus(secondPaperOffset);
        Instant results = second.plus(PAPER_DURATION).plus(RELEASE_DELAY);
        require(results.atZone(SundayExamSchedule.INDIA_ZONE).toLocalDate().equals(first.atZone(SundayExamSchedule.INDIA_ZONE).toLocalDate()),
                "Both papers and release must fit in the same Indian calendar day");
        return Collections.unmodifiableList(Arrays.asList(new Slot(Exam.JEE_ADVANCED, 1, first, results),
                new Slot(Exam.JEE_ADVANCED, 2, second, results)));
    }

    public static final class Section {
        public final Subject subject;
        public final Kind kind;
        public final int count, full, penalty;
        public final boolean subsetPartialCredit;
        public Section(Subject subject, Kind kind, int count, int full, int penalty, boolean partial) {
            this.subject = Objects.requireNonNull(subject); this.kind = Objects.requireNonNull(kind);
            require(count > 0 && count <= 100 && full > 0 && full <= 20 && penalty >= 0 && penalty <= full, "Invalid section marks/count");
            require(!partial || (kind == Kind.MULTIPLE_CHOICE && full == 4), "Partial-credit policy supports four-point multiple choice only");
            this.count = count; this.full = full; this.penalty = penalty; this.subsetPartialCredit = partial;
        }
    }
    public static List<Section> main2027Sections() {
        List<Section> result = new ArrayList<>();
        for (Subject s : Subject.values()) {
            result.add(new Section(s, Kind.SINGLE_CHOICE, 20, 4, 1, false));
            result.add(new Section(s, Kind.INTEGER, 5, 4, 1, false));
        }
        return Collections.unmodifiableList(result);
    }

    /** Each item is bound to the exact revision and requested scope. Metadata is not approval. */
    public static final class Item {
        public final String id, revisionSha256;
        public final Exam scope;
        public final Subject subject;
        public final Kind kind;
        public final int sectionIndex;
        public Item(String id, String revisionSha256, Exam scope, Subject subject, Kind kind, int sectionIndex) {
            require(id != null && !id.trim().isEmpty(), "Missing question identity");
            require(revisionSha256 != null && revisionSha256.matches("[A-Fa-f0-9]{64}"), "Missing exact revision digest");
            this.id = id; this.revisionSha256 = revisionSha256.toLowerCase(Locale.ROOT);
            this.scope = Objects.requireNonNull(scope); this.subject = Objects.requireNonNull(subject);
            this.kind = Objects.requireNonNull(kind); this.sectionIndex = sectionIndex;
        }
    }
    /** Enforces exact allocations, distinct IDs and exam/subject/type isolation. No fallback or truncation. */
    public static int validateStructure(Exam exam, List<Section> sections, List<Item> items) {
        Objects.requireNonNull(exam); Objects.requireNonNull(sections); Objects.requireNonNull(items);
        require(!sections.isEmpty(), "Missing section policy");
        if (exam == Exam.JEE_MAIN) {
            List<Section> expected = main2027Sections();
            require(sections.size() == expected.size(), "Main 2027 needs six sections");
            for (int i = 0; i < expected.size(); i++) {
                Section a = sections.get(i), b = expected.get(i);
                require(a.subject == b.subject && a.kind == b.kind && a.count == b.count && a.full == b.full &&
                        a.penalty == b.penalty && !a.subsetPartialCredit, "Main 2027 section mismatch");
            }
        }
        int[] counts = new int[sections.size()];
        Set<String> ids = new HashSet<>(), revisions = new HashSet<>();
        Set<Subject> subjects = EnumSet.noneOf(Subject.class);
        for (Item item : items) {
            require(item.scope == exam, "Wrong examination scope");
            require(ids.add(item.id) && revisions.add(item.revisionSha256), "Duplicate question/revision");
            require(item.sectionIndex >= 0 && item.sectionIndex < sections.size(), "Unknown section");
            Section section = sections.get(item.sectionIndex);
            require(item.subject == section.subject && item.kind == section.kind, "Question does not match its section");
            counts[item.sectionIndex]++;
        }
        int maximum = 0;
        for (int i = 0; i < sections.size(); i++) {
            Section s = sections.get(i);
            subjects.add(s.subject);
            require(counts[i] == s.count, "Insufficient or excess questions for section " + i);
            maximum = Math.addExact(maximum, Math.multiplyExact(s.full, s.count));
        }
        require(subjects.size() == Subject.values().length, "All PCM subjects required");
        return maximum;
    }
    public static void requireDistinctAdvancedPapers(List<Item> first, List<Item> second) {
        require(first != null && second != null && !first.isEmpty() && !second.isEmpty(), "Both Advanced papers required");
        Set<String> ids = new HashSet<>(), revisions = new HashSet<>();
        for (List<Item> paper : Arrays.asList(first, second)) {
            for (Item i : paper) {
                require(i.scope == Exam.JEE_ADVANCED && ids.add(i.id) && revisions.add(i.revisionSha256), "Advanced papers must be distinct");
            }
        }
    }

    private static void validateMask(int mask, boolean allowBlank) {
        require(mask >= (allowBlank ? 0 : 1) && mask <= 15, "Option mask must refer only to A-D");
    }
    /** Option bitmask A=1, B=2, C=4, D=8; 0 means unanswered. No label/text guessing. */
    public static int scoreChoice(Section section, int correctMask, int chosenMask) {
        require(section.kind == Kind.SINGLE_CHOICE || section.kind == Kind.MULTIPLE_CHOICE, "Choice section required");
        validateMask(correctMask, false); validateMask(chosenMask, true);
        if (section.kind == Kind.SINGLE_CHOICE) {
            require(Integer.bitCount(correctMask) == 1 && Integer.bitCount(chosenMask) <= 1, "Single-choice expects one option");
        }
        if (chosenMask == 0) return 0;
        if (chosenMask == correctMask) return section.full;
        if (section.subsetPartialCredit && (chosenMask & correctMask) == chosenMask) return Integer.bitCount(chosenMask);
        return -section.penalty;
    }
    /** Scores an entered value against immutable accepted inclusive bounds; no live answer-key lookup. */
    public static int scoreNumeric(Section section, BigDecimal low, BigDecimal high, String entered) {
        require(section.kind == Kind.INTEGER || section.kind == Kind.DECIMAL_RANGE, "Numeric section required");
        require(low != null && high != null && low.compareTo(high) <= 0, "Invalid numeric key bounds");
        if (section.kind == Kind.INTEGER) {
            require(low.compareTo(high) == 0 && low.stripTrailingZeros().scale() <= 0, "Main key must be a single approved integer");
        }
        if (entered == null || entered.trim().isEmpty()) return 0;
        String value = entered.trim();
        require(value.length() <= 48 && value.matches("[+-]?[0-9]+(\\.[0-9]{1,2})?"), "Invalid numeric entry");
        BigDecimal answer = new BigDecimal(value);
        if (section.kind == Kind.INTEGER) require(answer.stripTrailingZeros().scale() <= 0, "Enter an integer");
        return answer.compareTo(low) >= 0 && answer.compareTo(high) <= 0 ? section.full : -section.penalty;
    }
}
