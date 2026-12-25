"""Exact DDL rehearsal on synthetic SQLite, not Room or Android compilation."""
import pathlib,re,sqlite3,hashlib
root=pathlib.Path(__file__).resolve().parent.parent
m=(root/'Candidate-Delta/app/src/main/java/com/example/data/local/DatabaseMigrations.kt').read_text()
def ddl(start,end):
    return re.findall(r'db\.execSQL\("([^"]+)"\)',m.split(start)[1].split(end)[0])
v2=ddl('val MIGRATION_15_16 =','val MIGRATION_16_17 =')
v3=ddl('val MIGRATION_16_17 =','All registered migrations')
assert len(v2)==5 and len(v3)==3
con=sqlite3.connect(':memory:');con.execute('PRAGMA foreign_keys=ON')
con.executescript("CREATE TABLE assessment_definitions(id TEXT PRIMARY KEY); CREATE TABLE assessment_sessions(id TEXT PRIMARY KEY, assessmentId TEXT REFERENCES assessment_definitions(id)); CREATE TABLE assessment_results(sessionId TEXT PRIMARY KEY,score INTEGER); PRAGMA user_version=16;")
for sql in v2:con.execute(sql)
blob=(root/'Verification/SYNTHETIC-Main-Paper-V2.bin').read_bytes();h=hashlib.sha256(blob).hexdigest()
assert h=='995deaecaab9340cf0fa5268821dd8b4d2518f4f019dce5f27ff97488282ef95'
con.execute("INSERT INTO assessment_definitions VALUES ('legacy')")
con.execute("INSERT INTO assessment_sessions VALUES ('legacy_s','legacy')")
con.execute("INSERT INTO assessment_results VALUES ('legacy_s',4)")
for n in range(1,5):
    a=f'a{n}';s=f's{n}'
    con.execute('INSERT INTO assessment_definitions VALUES (?)',(a,))
    con.execute('INSERT INTO ace_jee_paper_snapshots_v2 VALUES (?,?,2,100,?,?)',(a,f'slot{n}',h,blob))
    con.execute("INSERT INTO ace_jee_typed_sessions VALUES (?,?,'synthetic_student',?,200,300,210,210,'SUBMITTED')",(s,a,h))
    con.execute("INSERT INTO ace_jee_typed_responses VALUES (?,'q1','BLANK','',205)",(s,))
names=[x[0] for x in con.execute("SELECT name FROM sqlite_master WHERE type='table'").fetchall()]
def before(t):return (con.execute('SELECT sql FROM sqlite_master WHERE name=?',(t,)).fetchall(),con.execute('SELECT * FROM '+t).fetchall())
old={t:before(t) for t in names}
for sql in v3:con.execute(sql)
assert all(before(t)==b for t,b in old.items())
assert con.execute('SELECT * FROM ace_jee_sealed_results').fetchall()==[] and con.execute('SELECT * FROM ace_jee_advanced_results').fetchall()==[]
print('PASS exact additive v16->17 DDL preserves all synthetic legacy and typed table schemas and rows')
def denied(sql,args=()):
    try:con.execute(sql,args)
    except sqlite3.IntegrityError:return
    raise AssertionError('Expected constraint')
def paper(s):con.execute("INSERT INTO ace_jee_sealed_results VALUES (?,1,'submission','result',?)",(s,b'evidence'))
paper('s1');paper('s2')
assert con.execute("SELECT canonicalEvidence FROM ace_jee_sealed_results WHERE sessionId='s1'").fetchone()==(b'evidence',)
denied("INSERT INTO ace_jee_sealed_results VALUES ('s1',1,'different','different',X'00')")
assert con.execute("SELECT resultSha256 FROM ace_jee_sealed_results WHERE sessionId='s1'").fetchone()==('result',)
print('PASS one exact primary-key result row, duplicate insert aborted')
denied("INSERT INTO ace_jee_sealed_results VALUES ('unknown',1,'s','r',X'00')")
denied("INSERT INTO ace_jee_advanced_results VALUES ('s1','s3',1,'pair',X'01')")
print('PASS paper and pair parent FKs')
con.execute("INSERT INTO ace_jee_advanced_results VALUES ('s1','s2',1,'pair',X'01')")
paper('s3')
denied("INSERT INTO ace_jee_advanced_results VALUES ('s3','s2',1,'pair2',X'02')")
denied("INSERT INTO ace_jee_advanced_results VALUES ('s1','s3',1,'pair2',X'02')")
print('PASS uniqueness of both ordered pair roles')
denied("DELETE FROM ace_jee_sealed_results WHERE sessionId='s1'")
denied("DELETE FROM ace_jee_sealed_results WHERE sessionId='s2'")
denied("DELETE FROM ace_jee_typed_sessions WHERE sessionId='s1'")
print('PASS RESTRICT retention of session and result parents')
con.execute('SAVEPOINT pair_attempt');paper('s4')
denied("INSERT INTO ace_jee_advanced_results VALUES ('s4','s2',1,'pair3',X'03')")
con.execute('ROLLBACK TO pair_attempt');con.execute('RELEASE pair_attempt')
assert con.execute("SELECT * FROM ace_jee_sealed_results WHERE sessionId='s4'").fetchone() is None
print('PASS failed pair can roll back its newly inserted result')
assert con.execute('PRAGMA foreign_key_check').fetchall()==[] and all(before(t)==b for t,b in old.items())
print('PASS foreign-key integrity and original rows unchanged')
print('TOTAL 7/7 PASS (SQL rehearsal only)')
