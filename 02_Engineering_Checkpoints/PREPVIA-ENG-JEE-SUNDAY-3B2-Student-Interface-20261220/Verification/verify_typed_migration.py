"""Rehearse the exact candidate migration SQL and DAO UPDATE strings on SQLite shells.
Not a Room compiler, Android or native Kotlin test."""
import hashlib, pathlib, re, sqlite3
root=pathlib.Path(__file__).resolve().parent.parent
candidate=root/"Candidate-Delta/app/src/main/java/com/example/data"
migration=(candidate/"local/DatabaseMigrations.kt").read_text()
dao=(candidate/"ace/AceJeeTypedPersistence.kt").read_text()
v1=re.findall(r'db\.execSQL\("(CREATE TABLE IF NOT EXISTS `ace_assessment_[^"]+)"\)',migration)
block=migration.split("val MIGRATION_15_16 =")[1].split("All registered migrations")[0]
v2=re.findall(r'db\.execSQL\("([^"]+)"\)',block)
assert len(v1)==3 and len(v2)==5
def query(name):
 m=re.search(r'@Query\("([^"]+)"\)\s+suspend fun '+name+r'\(',dao);assert m,name;return m.group(1)
touch=query("touch");finalize=query("finalizeSession");update=query("updateResponse")
con=sqlite3.connect(":memory:");con.execute("PRAGMA foreign_keys=ON")
con.executescript("CREATE TABLE assessment_definitions(id TEXT PRIMARY KEY); CREATE TABLE assessment_sessions(id TEXT PRIMARY KEY,assessmentId TEXT NOT NULL REFERENCES assessment_definitions(id)); PRAGMA user_version=15;")
for sql in v1:con.execute(sql)
con.execute("INSERT INTO assessment_definitions VALUES ('legacy')")
con.execute("INSERT INTO assessment_sessions VALUES ('old_session','legacy')")
con.execute("INSERT INTO ace_assessment_snapshots VALUES ('legacy',1,1,1,4,'synthetic-old-digest')")
con.execute("INSERT INTO ace_assessment_question_snapshots VALUES ('legacy','q1','c1','MCQ','legacy question','explanation',0,4,1)")
con.execute("INSERT INTO ace_assessment_option_snapshots VALUES ('legacy','q1','o1','A','answer',1)")
def legacy():
 tables=["assessment_definitions","assessment_sessions","ace_assessment_snapshots","ace_assessment_question_snapshots","ace_assessment_option_snapshots"]
 return [(t,con.execute("SELECT sql FROM sqlite_master WHERE name=?",(t,)).fetchone(),con.execute("SELECT * FROM "+t).fetchall()) for t in tables]
before=legacy()
for sql in v2:con.execute(sql)
assert legacy()==before;assert con.execute("PRAGMA user_version").fetchone()[0]==15
print("PASS exact additive migration DDL leaves synthetic V1 and legacy rows unchanged")
blob=(root/"Verification/SYNTHETIC-Main-Paper-V2.bin").read_bytes();h=hashlib.sha256(blob).hexdigest()
assert h=="995deaecaab9340cf0fa5268821dd8b4d2518f4f019dce5f27ff97488282ef95"
con.execute("INSERT INTO assessment_definitions VALUES ('synthetic_main')")
con.execute("INSERT INTO ace_jee_paper_snapshots_v2 VALUES ('synthetic_main','slot1',2,100,?,?)",(h,blob))
assert con.execute("SELECT canonicalPayload,sha256 FROM ace_jee_paper_snapshots_v2").fetchone()==(blob,h)
print("PASS exact synthetic V2 blob stored byte-for-byte")
def integrity_rejected(stmt,args=()):
 try:con.execute(stmt,args)
 except sqlite3.IntegrityError:return
 raise AssertionError("Expected constraint")
con.execute("INSERT INTO assessment_definitions VALUES ('other')")
integrity_rejected("INSERT INTO ace_jee_paper_snapshots_v2 VALUES ('other','slot1',2,100,?,?)",(h,blob))
print("PASS unique frozen slot constraint")
con.execute("INSERT INTO ace_jee_typed_sessions VALUES ('s1','synthetic_main','learner_a',?,200,300,200,NULL,'IN_PROGRESS')",(h,))
integrity_rejected("INSERT INTO ace_jee_typed_sessions VALUES ('s2','synthetic_main','learner_a',?,200,300,200,NULL,'IN_PROGRESS')",(h,))
print("PASS one typed session per learner and assessment")
integrity_rejected("INSERT INTO ace_jee_typed_sessions VALUES ('s3','unknown','learner_a',?,200,300,200,NULL,'IN_PROGRESS')",(h,))
integrity_rejected("INSERT INTO ace_jee_typed_responses VALUES ('not-session','q1','BLANK','',201)")
print("PASS session and response parent foreign keys")
def act(sql,**changes):
 p=dict(id="s1",student="learner_a",hash=h,now=210,status="SUBMITTED",question="q1",type="NUMBER",value="12");p.update(changes)
 return con.execute(sql,p).rowcount
assert act(touch)==1
con.execute("INSERT INTO ace_jee_typed_responses VALUES ('s1','q1','NUMBER','12',210)")
assert act(touch,student="learner_b",now=211)==0
assert act(touch,hash="wrong",now=211)==0
assert act(touch,now=209)==0
assert act(touch,now=300)==0
print("PASS exact touch SQL rejects cross-owner/hash/time rollback/expiry")
assert act(touch,now=212)==1
assert act(update,now=212,type="BLANK",value="")==1
assert con.execute("SELECT responseType,responseValue,updatedAt FROM ace_jee_typed_responses").fetchone()==("BLANK","",212)
assert act(update,now=211)==0
print("PASS typed replacement query preserves canonical cleared response and rejects stale write")
assert act(finalize,now=213)==1
assert act(finalize,now=214)==0
assert act(touch,now=214)==0
assert act(update,now=214,type="NUMBER",value="99")==0
assert con.execute("SELECT status,submittedAt,lastActionAt FROM ace_jee_typed_sessions").fetchone()==("SUBMITTED",213,213)
print("PASS idempotent finalize and no subsequent authorized touch")
# Direct insert still requires the store transaction; SQL constraints alone are not authentication.
for sql in ["DELETE FROM assessment_definitions WHERE id='synthetic_main'","DELETE FROM ace_jee_paper_snapshots_v2 WHERE assessmentId='synthetic_main'","DELETE FROM ace_jee_typed_sessions WHERE sessionId='s1'"]:
 integrity_rejected(sql)
print("PASS retention foreign keys prevent cascading deletion")
con.execute("SAVEPOINT rehearsal");con.execute("INSERT INTO assessment_definitions VALUES ('rollback')");con.execute("ROLLBACK TO rehearsal");con.execute("RELEASE rehearsal")
assert con.execute("SELECT id FROM assessment_definitions WHERE id='rollback'").fetchone() is None
assert con.execute("PRAGMA foreign_key_check").fetchall()==[]
after=legacy()
assert all(a[:2]==b[:2] and all(row in b[2] for row in a[2]) for a,b in zip(before,after))
print("PASS rollback, foreign-key check and original legacy rows retained")
print("TOTAL 10/10 PASS (SQL rehearsal, not Room)")
