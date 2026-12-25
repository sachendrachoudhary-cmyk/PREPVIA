package com.example.data.repository;

import java.io.*;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.*;
import java.security.*;
import java.time.Instant;
import java.util.*;
import static com.example.data.repository.JeeSundayPaperContract.*;

/** Isolated frozen-paper candidate. No Room access, live eligibility decision, or activation.
 *  The caller MUST obtain exact bindings and trusted digest from the governed repository.
 */
public final class JeeFrozenPaperV2 {
    public static final int VERSION = 2;
    private static final String DOMAIN = "PREPVIA-JEE-FROZEN-PAPER-V2";
    private static final int MAX_BYTES = 8 * 1024 * 1024, MAX_FIELD = 64 * 1024, MAX_ITEMS = 1000, MAX_SECTIONS = 60;
    private static void require(boolean yes, String msg) { if (!yes) throw new IllegalArgumentException(msg); }
    private static String checked(String s) {
        require(s != null && s.length()<=MAX_FIELD && !s.trim().isEmpty() && utf8(s).length <= MAX_FIELD, "Missing/oversized field");
        return s;
    }
    private static String shaString(String s) {
        require(s != null && s.matches("[0-9a-f]{64}"), "Expected canonical SHA-256");
        return s;
    }
    private static byte[] utf8(String s) {
        try {
            ByteBuffer b = StandardCharsets.UTF_8.newEncoder().onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT).encode(java.nio.CharBuffer.wrap(s));
            byte[] out = new byte[b.remaining()]; b.get(out); return out;
        } catch (CharacterCodingException e) { throw new IllegalArgumentException("Invalid Unicode", e); }
    }
    private static String hash(byte[] data) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
            StringBuilder out = new StringBuilder(64);
            for (byte b : digest) out.append(String.format(Locale.ROOT, "%02x", b & 255));
            return out.toString();
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    public static final class Option {
        public final String id, label, text;
        public Option(String id, String label, String text) {
            this.id = checked(id); this.label = checked(label); this.text = checked(text);
            require(label.matches("[A-D]"), "Unknown option label");
        }
    }

    /** Immutable content, not permission to use it. Order and option identities are canonical. */
    public static final class Content {
        public final String id, conceptId, prompt;
        private final String explanation;
        public final Subject subject;
        public final Kind kind;
        public final List<Option> options;
        private final int correctMask;
        private final BigDecimal low, high;
        public Content(String id, String conceptId, Subject subject, Kind kind, String prompt, String explanation,
                       List<Option> options, int correctMask, BigDecimal low, BigDecimal high) {
            this.id = checked(id); this.conceptId = checked(conceptId); this.prompt = checked(prompt);
            this.explanation = checked(explanation); this.subject = Objects.requireNonNull(subject);
            this.kind = Objects.requireNonNull(kind);
            require(options!=null && options.size()<=4,"Too many options");
            List<Option> copy = new ArrayList<>(options);
            copy.sort(Comparator.comparing(o -> o.label));
            this.options = Collections.unmodifiableList(copy);
            this.correctMask = correctMask; this.low = canonicalDecimal(low); this.high = canonicalDecimal(high);
            if (kind == Kind.SINGLE_CHOICE || kind == Kind.MULTIPLE_CHOICE) {
                require(copy.size() == 4 && this.low == null && this.high == null && correctMask >= 1 && correctMask <= 15, "Invalid choice key");
                Set<String> ids = new HashSet<>(), texts = new HashSet<>();
                for (int i=0;i<4;i++) {
                    Option o=copy.get(i);
                    require(o.label.equals(String.valueOf((char)('A'+i))) && ids.add(o.id)
                            && texts.add(o.text.trim().toLowerCase(Locale.ROOT)), "Duplicate/missing choice");
                }
                if (kind == Kind.SINGLE_CHOICE) require(Integer.bitCount(correctMask)==1, "Expected one correct choice");
            } else {
                require(copy.isEmpty() && correctMask == 0 && this.low != null && this.high != null
                        && this.low.compareTo(this.high)<=0, "Invalid numeric key");
                if (kind == Kind.INTEGER) require(this.low.compareTo(this.high)==0 && this.low.scale()<=0, "Integer key required");
            }
        }
        public String payloadSha256() { return hash(encoded(out -> { field(out,"PREPVIA-JEE-CONTENT-V2"); writeContent(out,this); })); }
        private static BigDecimal canonicalDecimal(BigDecimal n) {
            if (n==null) return null;
            // Bound exponent/precision before expanding to a plain string.
            require(n.precision()<=48 && n.scale()>=-47 && n.scale()<=48, "Numeric key too large");
            BigDecimal c=n.stripTrailingZeros();
            require(c.scale()<=2 && c.toPlainString().length()<=48, "Unsupported numeric key precision");
            return c;
        }
    }

    /** Exact revision and content digest supplied by a separate trusted resolver; metadata alone is not approval. */
    public static final class Binding {
        public final String questionId, sourceRevisionSha256, payloadSha256, evidenceRef;
        public final Exam exam;
        public final int syllabusYear, syllabusRevision;
        public final String syllabusSha256;
        public Binding(String questionId, String sourceRevisionSha256, String payloadSha256, String evidenceRef,
                       Exam exam, int syllabusYear, int syllabusRevision, String syllabusSha256) {
            this.questionId=checked(questionId); this.sourceRevisionSha256=shaString(sourceRevisionSha256);
            this.payloadSha256=shaString(payloadSha256); this.evidenceRef=checked(evidenceRef);
            this.exam=Objects.requireNonNull(exam); this.syllabusYear=syllabusYear; this.syllabusRevision=syllabusRevision;
            this.syllabusSha256=shaString(syllabusSha256);
            require(syllabusYear>=2000 && syllabusYear<=2100 && syllabusRevision>0,"Invalid syllabus identity");
        }
    }
    public static final class Selection {
        public final Item item;
        public final Content content;
        public Selection(Item item, Content content) {
            this.item=Objects.requireNonNull(item); this.content=Objects.requireNonNull(content);
            require(item.id.equals(content.id) && item.subject==content.subject && item.kind==content.kind,"Allocation/content mismatch");
        }
    }
    private static final class Entry {
        final Selection selection; final Binding binding;
        Entry(Selection selection, Binding binding) { this.selection=selection; this.binding=binding; }
    }

    public final String assessmentId, slotId, syllabusSha256, policyId;
    public final Exam exam;
    public final int paperNumber, syllabusYear, syllabusRevision, maximumMarks, questionCount;
    public final Instant opens, closes, results, createdAt;
    private final List<Section> sections;
    private final List<Entry> entries;
    private final byte[] bytes;
    public final String sha256;

    private JeeFrozenPaperV2(String assessmentId, Slot slot, int year, int revision, String syllabusSha, String policy,
                               Instant created, List<Section> sections, List<Selection> selections, Map<String,Binding> bindings) {
        this.assessmentId=checked(assessmentId); this.slotId=slot.id(); this.exam=slot.exam; this.paperNumber=slot.paperNumber;
        this.opens=slot.opens; this.closes=slot.closes; this.results=slot.results;
        this.createdAt=Objects.requireNonNull(created); require(created.toEpochMilli()>=0 && created.isBefore(opens)
            && created.equals(Instant.ofEpochMilli(created.toEpochMilli())), "Freeze before opening, millisecond time required");
        require(opens.equals(Instant.ofEpochMilli(opens.toEpochMilli())) && closes.equals(Instant.ofEpochMilli(closes.toEpochMilli()))
            && results.equals(Instant.ofEpochMilli(results.toEpochMilli())), "Slot times must be millisecond-exact");
        require(slot.exam!=Exam.JEE_MAIN || year==2027,"Main policy is verified for 2027 only");
        this.syllabusYear=year; this.syllabusRevision=revision; this.syllabusSha256=shaString(syllabusSha); this.policyId=checked(policy);
        require(year>=2000 && year<=2100 && revision>0,"Invalid syllabus identity");
        require(sections!=null && sections.size()<=MAX_SECTIONS && selections!=null && selections.size()<=MAX_ITEMS
            && bindings!=null && bindings.size()==selections.size(),"Invalid snapshot cardinality");
        this.sections=Collections.unmodifiableList(new ArrayList<>(sections));
        List<Selection> copy=new ArrayList<>(selections);
        Map<String,Binding> evidence=new HashMap<>(bindings);
        require(this.sections.size()<=MAX_SECTIONS && copy.size()<=MAX_ITEMS && evidence.size()==copy.size(),"Invalid snapshot cardinality");
        List<Item> allocation=new ArrayList<>(); List<Entry> frozen=new ArrayList<>();
        Set<String> optionIds=new HashSet<>();
        int prevSection=-1;
        for (Selection s:copy) {
            Item i=s.item; Content c=s.content;
            Binding b=evidence.get(i.id);
            require(b!=null && b.questionId.equals(i.id) && b.sourceRevisionSha256.equals(i.revisionSha256)
                && b.payloadSha256.equals(c.payloadSha256()) && b.exam==exam && b.syllabusYear==year
                && b.syllabusRevision==revision && b.syllabusSha256.equals(syllabusSha256),"Exact revision/content/scope evidence mismatch");
            require(i.sectionIndex>=prevSection,"Question order must follow section order");
            prevSection=i.sectionIndex;
            for (Option o:c.options) require(optionIds.add(o.id),"Duplicate option identity across paper");
            allocation.add(i); frozen.add(new Entry(s,b));
        }
        this.maximumMarks=validateStructure(exam,this.sections,allocation);
        this.questionCount=frozen.size(); this.entries=Collections.unmodifiableList(frozen);
        this.bytes=encoded(this::writePaper);
        require(bytes.length<=MAX_BYTES,"Frozen paper exceeds size limit");
        this.sha256=hash(bytes);
    }

    /** A capture candidate, not an insert. Existing session and V1/V2 collision checks belong in one transaction. */
    public static JeeFrozenPaperV2 capture(String assessmentId, Slot slot, int year, int revision, String syllabusSha,
                                          String policy, Instant created, List<Section> sections,
                                          List<Selection> selections, Map<String,Binding> bindings) {
        return new JeeFrozenPaperV2(assessmentId, Objects.requireNonNull(slot), year, revision, syllabusSha, policy, created, sections, selections, bindings);
    }
    public byte[] canonicalBytes() { return bytes.clone(); }
    private interface Writer { void write(DataOutputStream out) throws IOException; }
    private static byte[] encoded(Writer writer) {
        try {
            ByteArrayOutputStream b=new ByteArrayOutputStream() {
                @Override public synchronized void write(int value) { require(size()<MAX_BYTES,"Encoding exceeds size limit"); super.write(value); }
                @Override public synchronized void write(byte[] data,int offset,int length) {
                    require(length>=0 && length<=MAX_BYTES-size(),"Encoding exceeds size limit"); super.write(data,offset,length);
                }
            };
            try(DataOutputStream out=new DataOutputStream(b)) { writer.write(out); }
            return b.toByteArray();
        } catch(IOException e) { throw new IllegalArgumentException("Encoding failed",e); }
    }
    private static void field(DataOutputStream out,String s) throws IOException {
        byte[] b=utf8(checked(s)); out.writeInt(b.length); out.write(b);
    }
    private static String field(DataInputStream in) throws IOException {
        int count=in.readInt();
        require(count>0 && count<=MAX_FIELD && count<=in.available(),"Invalid field length");
        byte[] b=new byte[count]; in.readFully(b);
        return checked(StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(b)).toString());
    }
    private static int count(DataInputStream in,int max) throws IOException {
        int n=in.readInt(); require(n>=0 && n<=max,"Invalid collection length"); return n;
    }
    private static void writeContent(DataOutputStream out,Content c) throws IOException {
        field(out,c.id); field(out,c.conceptId); field(out,c.subject.name()); field(out,c.kind.name());
        field(out,c.prompt); field(out,c.explanation); out.writeInt(c.options.size());
        for(Option o:c.options) { field(out,o.id); field(out,o.label); field(out,o.text); }
        out.writeInt(c.correctMask);
        if(c.low!=null) { field(out,c.low.toPlainString()); field(out,c.high.toPlainString()); }
    }
    private static Content readContent(DataInputStream in) throws IOException {
        String id=field(in), concept=field(in); Subject subject=Subject.valueOf(field(in)); Kind kind=Kind.valueOf(field(in));
        String prompt=field(in), explanation=field(in);
        List<Option> options=new ArrayList<>();
        int n=count(in,4);
        for(int i=0;i<n;i++) options.add(new Option(field(in),field(in),field(in)));
        int mask=in.readInt(); BigDecimal lo=null,hi=null;
        if(kind==Kind.INTEGER || kind==Kind.DECIMAL_RANGE) { lo=numericField(in); hi=numericField(in); }
        return new Content(id,concept,subject,kind,prompt,explanation,options,mask,lo,hi);
    }
    private static BigDecimal numericField(DataInputStream in) throws IOException {
        String s=field(in); require(s.length()<=48 && s.matches("-?[0-9]+(\\.[0-9]{1,2})?"),"Invalid encoded numeric key");
        return new BigDecimal(s);
    }
    private void writePaper(DataOutputStream out) throws IOException {
        field(out,DOMAIN); out.writeInt(VERSION); field(out,assessmentId); field(out,slotId); field(out,exam.name()); out.writeInt(paperNumber);
        out.writeLong(opens.toEpochMilli()); out.writeLong(closes.toEpochMilli()); out.writeLong(results.toEpochMilli()); out.writeLong(createdAt.toEpochMilli());
        out.writeInt(syllabusYear); out.writeInt(syllabusRevision); field(out,syllabusSha256); field(out,policyId);
        out.writeInt(maximumMarks); out.writeInt(questionCount); out.writeInt(sections.size());
        for(Section s:sections) { field(out,s.subject.name()); field(out,s.kind.name()); out.writeInt(s.count);
            out.writeInt(s.full); out.writeInt(s.penalty); out.writeBoolean(s.subsetPartialCredit); }
        for(Entry e:entries) {
            out.writeInt(e.selection.item.sectionIndex);
            field(out,e.binding.sourceRevisionSha256); field(out,e.binding.payloadSha256); field(out,e.binding.evidenceRef);
            writeContent(out,e.selection.content);
        }
    }

    /** Read only with separately trusted digest and expected identity; never re-seal from current mutable questions. */
    public static JeeFrozenPaperV2 restore(byte[] data,String trustedSha,String expectedAssessmentId,Slot expectedSlot) {
        require(data!=null && data.length>0 && data.length<=MAX_BYTES,"Invalid snapshot size");
        byte[] copy=data.clone();
        require(hash(copy).equals(shaString(trustedSha)),"Snapshot hash mismatch");
        Objects.requireNonNull(expectedSlot);
        try(DataInputStream in=new DataInputStream(new ByteArrayInputStream(copy))) {
            require(DOMAIN.equals(field(in)) && in.readInt()==VERSION,"Unknown snapshot version/domain");
            String id=field(in), slot=field(in); Exam exam=Exam.valueOf(field(in)); int paper=in.readInt();
            long opens=in.readLong(), closes=in.readLong(), results=in.readLong(), created=in.readLong();
            require(id.equals(expectedAssessmentId) && slot.equals(expectedSlot.id()) && exam==expectedSlot.exam
                && paper==expectedSlot.paperNumber && opens==expectedSlot.opens.toEpochMilli()
                && closes==expectedSlot.closes.toEpochMilli() && results==expectedSlot.results.toEpochMilli(),"Snapshot identity/time mismatch");
            int year=in.readInt(), revision=in.readInt(); String syllabus=field(in), policy=field(in);
            int max=in.readInt(), n=count(in,MAX_ITEMS), sn=count(in,MAX_SECTIONS);
            List<Section> sections=new ArrayList<>(); List<Selection> selections=new ArrayList<>(); Map<String,Binding> bindings=new HashMap<>();
            for(int i=0;i<sn;i++) sections.add(new Section(Subject.valueOf(field(in)),Kind.valueOf(field(in)),in.readInt(),in.readInt(),in.readInt(),in.readBoolean()));
            for(int i=0;i<n;i++) {
                int index=in.readInt(); String source=field(in), payload=field(in), evidence=field(in);
                Content c=readContent(in);
                selections.add(new Selection(new Item(c.id,source,exam,c.subject,c.kind,index),c));
                require(bindings.put(c.id,new Binding(c.id,source,payload,evidence,exam,year,revision,syllabus))==null,"Duplicate binding");
            }
            require(in.available()==0,"Trailing bytes");
            JeeFrozenPaperV2 frozen=capture(id,expectedSlot,year,revision,syllabus,policy,Instant.ofEpochMilli(created),sections,selections,bindings);
            require(frozen.maximumMarks==max && frozen.questionCount==n && Arrays.equals(copy,frozen.bytes),"Noncanonical or inconsistent snapshot");
            return frozen;
        } catch(IOException e) { throw new IllegalArgumentException("Malformed frozen paper",e); }
    }

    /** Public projection has no answer, explanation, payload/evidence hash, or numeric bounds. */
    public static final class QuestionView {
        public final String id, conceptId, prompt;
        public final Subject subject; public final Kind kind;
        public final List<Option> options;
        public final int sectionIndex, fullMarks, penalty;
        public final boolean subsetPartialCredit;
        private QuestionView(Entry e,Section s) {
            Content c=e.selection.content;
            id=c.id; conceptId=c.conceptId; prompt=c.prompt; subject=c.subject; kind=c.kind; options=c.options;
            sectionIndex=e.selection.item.sectionIndex; fullMarks=s.full; penalty=s.penalty; subsetPartialCredit=s.subsetPartialCredit;
        }
    }
    public List<QuestionView> questions() {
        List<QuestionView> result=new ArrayList<>();
        for(Entry e:entries) result.add(new QuestionView(e,sections.get(e.selection.item.sectionIndex)));
        return Collections.unmodifiableList(result);
    }
    private Entry entry(String id) {
        for(Entry e:entries) if(e.selection.content.id.equals(id)) return e;
        throw new IllegalArgumentException("Unknown question");
    }
    /** Evaluation only for trusted service; never directly expose to learner/UI before release. */
    public int scoreChoiceIds(String id,List<String> selectedIds) {
        Entry e=entry(id); int mask=0; Set<String> seen=new HashSet<>();
        for(String selected:Objects.requireNonNull(selectedIds)) {
            require(seen.add(selected),"Duplicate chosen option");
            Option opt=null; for(Option o:e.selection.content.options) if(o.id.equals(selected)) opt=o;
            require(opt!=null,"Unknown option");
            mask|=1<<(opt.label.charAt(0)-'A');
        }
        return scoreChoice(sections.get(e.selection.item.sectionIndex),e.selection.content.correctMask,mask);
    }
    public int scoreNumericValue(String id,String entered) {
        Entry e=entry(id); return scoreNumeric(sections.get(e.selection.item.sectionIndex),e.selection.content.low,e.selection.content.high,entered);
    }
    /** Pair binding requires shared exam scope/session timing and two distinct complete papers. */
    public static void requireAdvancedPair(JeeFrozenPaperV2 first,JeeFrozenPaperV2 second) {
        require(first.exam==Exam.JEE_ADVANCED && second.exam==Exam.JEE_ADVANCED && first.paperNumber==1 && second.paperNumber==2
            && !first.assessmentId.equals(second.assessmentId) && first.closes.isBefore(second.opens) && first.results.equals(second.results)
            && first.syllabusYear==second.syllabusYear && first.syllabusRevision==second.syllabusRevision
            && first.syllabusSha256.equals(second.syllabusSha256), "Wrong Advanced pair");
        require(first.opens.atZone(SundayExamSchedule.INDIA_ZONE).toLocalDate().equals(second.opens.atZone(SundayExamSchedule.INDIA_ZONE).toLocalDate()),"Wrong Sunday");
        List<Item> a=new ArrayList<>(), b=new ArrayList<>();
        for(Entry e:first.entries) a.add(e.selection.item);
        for(Entry e:second.entries) b.add(e.selection.item);
        requireDistinctAdvancedPapers(a,b);
    }
}
