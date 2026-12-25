"""SQLite rehearsal only; exact V1 table DDL extracted from current migration; synthetic parent shells."""
import datetime, hashlib, pathlib, re, sqlite3, struct, sys
root=pathlib.Path(__file__).resolve().parent.parent
source=pathlib.Path(sys.argv[1]).read_text(encoding="utf-8-sig")
ddl=re.findall(r'db\.execSQL\("(CREATE TABLE IF NOT EXISTS `ace_assessment_[^"]+)"\)',source)
assert len(ddl)==3
db=sqlite3.connect(":memory:")
db.execute("PRAGMA foreign_keys=ON")
db.executescript("""
CREATE TABLE assessment_definitions(id TEXT PRIMARY KEY,examType TEXT NOT NULL,isPublished INTEGER NOT NULL,
   startTime INTEGER,endTime INTEGER,resultReleaseTime INTEGER,durationSeconds INTEGER,
   questionCount INTEGER,maximumMarks INTEGER);
CREATE TABLE assessment_sessions(id TEXT PRIMARY KEY,assessmentId TEXT NOT NULL REFERENCES assessment_definitions(id));
PRAGMA user_version=15;
""")
for stmt in ddl: db.execute(stmt)
v1_tables=["ace_assessment_snapshots","ace_assessment_question_snapshots","ace_assessment_option_snapshots"]
def legacy_state():
    return [(t,db.execute("SELECT sql FROM sqlite_master WHERE type='table' AND name=?",(t,)).fetchone()[0],
             db.execute(f"SELECT * FROM {t} ORDER BY 1,2").fetchall()) for t in v1_tables]
def field(s):
    b=s.encode("utf-8");return struct.pack(">i",len(b))+b
def i(n):return struct.pack(">i",n)
def l(n):return struct.pack(">q",n)
# Match Kotlin V1 field order on synthetic rows, independently; this is not native Kotlin execution.
def v1_digest():
    b=field("ACE-ASSESSMENT-SNAPSHOT-V1")+field("legacy_neet")+i(1)+l(100)+i(1)+i(4)+i(1)
    b+=field("legacy_neet")+field("q1")+field("c1")+field("MCQ")+field("Synthetic Ω")+field("Explanation")+i(0)+i(4)+i(1)+i(4)
    for j,label in enumerate("ABCD"):
        b+=field("legacy_neet")+field("q1")+field("opt"+str(j))+field(label)+field("Choice "+label)+bytes([int(j==1)])
    return hashlib.sha256(b).hexdigest()
db.execute("INSERT INTO assessment_definitions VALUES ('legacy_neet','NEET',1,NULL,NULL,NULL,10800,1,4)")
db.execute("INSERT INTO ace_assessment_snapshots VALUES (?,?,?,?,?,?)",("legacy_neet",1,100,1,4,v1_digest()))
db.execute("INSERT INTO ace_assessment_question_snapshots VALUES (?,?,?,?,?,?,?,?,?)",("legacy_neet","q1","c1","MCQ","Synthetic Ω","Explanation",0,4,1))
for j,label in enumerate("ABCD"):db.execute("INSERT INTO ace_assessment_option_snapshots VALUES (?,?,?,?,?,?)",("legacy_neet","q1","opt"+str(j),label,"Choice "+label,int(j==1)))
db.commit(); old=legacy_state()
db.executescript((root/"Migration-Plan/Proposed-15-to-16.sql").read_text())
assert legacy_state()==old
assert db.execute("PRAGMA user_version").fetchone()[0]==15
print("PASS additive DDL preserves legacy V1 schema, rows, digest field, DB version in rehearsal")
blob=(root/"Verification/SYNTHETIC-Main-Paper-V2.bin").read_bytes()
sha=hashlib.sha256(blob).hexdigest()
log=(root/"Verification/Host-V2-Run.txt").read_text()
assert "SYNTHETIC_FIXTURE_SHA256 "+sha in log
opens=int(datetime.datetime(2026,12,27,5,30,tzinfo=datetime.timezone.utc).timestamp()*1000)
record=dict(assessmentId="synthetic_main",slotId=f"sunday_jee_main_1_{opens}",formatVersion=2,createdAt=opens-3600000,sha256=sha,canonicalPayload=blob,
            examType="JEE_MAIN",opensAt=opens,closesAt=opens+10800000,resultsAt=opens+12600000,questionCount=75,maximumMarks=300)
guard=(root/"Migration-Plan/Proposed-Guarded-Insert.sql").read_text()
def definition(id,exam="JEE_MAIN",published=0):
    db.execute("INSERT INTO assessment_definitions VALUES (?,?,?,?,?,?,?,?,?)",(id,exam,published,record["opensAt"],record["closesAt"],record["resultsAt"],10800,75,300))
def guarded(**changes):
    d=dict(record);d.update(changes);return db.execute(guard,d).rowcount
definition("synthetic_main")
assert guarded()==1
assert db.execute("SELECT canonicalPayload,sha256 FROM ace_jee_paper_snapshots_v2").fetchone()==(blob,sha)
print("PASS exact Java-generated synthetic blob and digest round-trip through SQLite")
assert guarded()==0
print("PASS repeated capture rejected")
definition("collision"); assert guarded(assessmentId="collision")==0
print("PASS same slot cannot be inserted twice")
definition("attempted");db.execute("INSERT INTO assessment_sessions VALUES ('s1','attempted')")
assert guarded(assessmentId="attempted",slotId="different")==0
print("PASS existing session prevents retroactive capture")
definition("v1_jee");db.execute("INSERT INTO ace_assessment_snapshots VALUES ('v1_jee',1,1,1,4,'synthetic_v1')")
assert guarded(assessmentId="v1_jee",slotId="different")==0
print("PASS existing V1 snapshot prevents V2 overwrite")
definition("live",published=1);assert guarded(assessmentId="live",slotId="different")==0
print("PASS published definition rejected by preparation guard")
definition("neet_candidate",exam="NEET");assert guarded(assessmentId="neet_candidate",slotId="different",examType="NEET")==0
print("PASS NEET definition rejected by JEE path")
definition("delta");assert guarded(assessmentId="delta",slotId="different",maximumMarks=299)==0
assert guarded(assessmentId="delta",slotId="different",createdAt=opens)==0
assert guarded(assessmentId="delta",slotId="different",closesAt=opens+100000)==0
assert guarded(assessmentId="delta",slotId="different",formatVersion=3)==0
assert guarded(assessmentId="delta",slotId="different",questionCount=74)==0
print("PASS invalid allocation, time, version or late capture rejected")
try:
    db.execute("DELETE FROM assessment_definitions WHERE id='synthetic_main'")
    raise AssertionError("Expected retention constraint")
except sqlite3.IntegrityError: pass
assert db.execute("SELECT COUNT(*) FROM ace_jee_paper_snapshots_v2").fetchone()[0]==1
print("PASS parent deletion restricted while frozen V2 exists")
# Rollback on failed multi-step operation: start savepoint, insert definition + synthetic unique slot with test data,
# roll back (in production payload identity must be verified before any insert, not a raw SQL call).
db.execute("SAVEPOINT mock_prepare");definition("rollback")
db.execute("ROLLBACK TO mock_prepare");db.execute("RELEASE mock_prepare")
assert db.execute("SELECT COUNT(*) FROM assessment_definitions WHERE id='rollback'").fetchone()[0]==0
assert db.execute("PRAGMA foreign_key_check").fetchall()==[]
# Compare exact legacy row subsets; synthetic v1_jee header added only to test collision, not migration.
now=legacy_state()
assert all(a[0:2]==b[0:2] for a,b in zip(old,now))
for a,b in zip(old,now):assert all(r in b[2] for r in a[2])
assert db.execute("SELECT sha256 FROM ace_assessment_snapshots WHERE assessmentId='legacy_neet'").fetchone()[0]==v1_digest()
print("PASS rollback and foreign key check; existing V1 rows and digest unchanged")
print("TOTAL 11/11 PASS (synthetic SQLite rehearsal only)")
