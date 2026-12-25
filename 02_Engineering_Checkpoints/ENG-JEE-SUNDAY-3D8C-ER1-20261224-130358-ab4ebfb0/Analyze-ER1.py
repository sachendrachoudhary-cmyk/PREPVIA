"""Read-only static recovery diagnosis. Never execute Android/Gradle or access a DB."""
import argparse,collections,csv,hashlib,json,re,sys,xml.etree.ElementTree as ET
from pathlib import Path
from io import StringIO
def ck(x,m):
 if not x: raise ValueError(m)
def sha(b):return hashlib.sha256(b).hexdigest().upper()
def read(p):return p.read_bytes()
def pin(p,h):
 b=read(p);ck(sha(b)==h.upper(),'SHA mismatch '+str(p));return b
def rows(b,delimiter=','):return list(csv.DictReader(StringIO(b.decode('utf-8-sig')),delimiter=delimiter))
def obj(b):return json.loads(b.decode('utf-8-sig'))
def dump(p,x):p.write_bytes((json.dumps(x,ensure_ascii=False,indent=2)+'\n').encode())
CP='ENG-JEE-SUNDAY.3D.8C.ER1'
C2='ENG-JEE-SUNDAY-3D8C2-20261221-181157-796f0646'
C4='ENG-JEE-SUNDAY-3D8C4B-20261221-183853-9c1882c8'
C5='ENG-JEE-SUNDAY-3D8C5-20261221-185326-c68329b5'
A='ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'
P='ENG-JEE-SUNDAY-3D8C7P-20261224-123219-e01ecb57'
PH='551F74064D4EEFCA99E6910CB920E257BBB842104E2D7640D2C2CF2A94382421'
PM='6987D5A7A68DABB4D380F32734D06D90BBA5D000302334A395FB95C4D7FFF491'
QH='3C3CFF70A804E54C22EE8140849FA965331276EA9F64E31C3471589F16CF0AF0'
QM='97E4C03DE1E0634F4ACCD09F03ADC64DB74C28B56E7979C619B805AA9B67D91E'
QZIP='8312989156BE50CA2DBE171113112A649C840E3E9D63831ED000F0B7ED5CCB0A'
QN='PREPVIA-ENG-JEE-SUNDAY-3D8C7Q-Pilot-Intake-Operationalization-20261224.zip'
SRC='app/src/main/java/com/example/data/'
TEST='app/src/test/java/com/example/'
F1='com.example.Phase4AChemistryContentAuditTest'
F2='com.example.Phase6A5ProductionAISecurityValidationTest'
T1='test09_chemistry_assessment_core_integration_audit'
T2='test14_existingAssessmentEngineUntouched'
XMLS={F1:(T1,'BD869EFA027812D03161DFB269FB931EB970ED0B8938BE8446BD14565D1977A7','Must contain 18 pre-configured Chemistry assessments'),F2:(T2,'B78E7555B7278FC5AE793DBB5FAAC6F082C1C93FC2B9D894AEFC6F8BF8F6F935','Biology assessments must be present')}
PINNED={
 A+'/Expected-Comprehensive-Test-IDs.csv':'CAF126D58D89574CBEF809C5A44BF466276FE3906C91C9325CE7F14E7122035A',
 C2+'/PREPVIA-ENG-JEE-SUNDAY-3D8C2-Receipt-20261221-181157-796f0646.json':'0891B3FE76FDD3E7F8197F75E293D0B8912A7B02A6418F7E0F11CC95BEC2FBF3',
 C2+'/Comprehensive-Verified-Test-Results.csv':'87BA5A46C33291B5455FA650F1DE08F1946C08101AE7500969935EADA0CDB873',
 C4+'/PREPVIA-ENG-JEE-SUNDAY-3D8C4B-Receipt-20261221-183853-9c1882c8.json':'9B4F2BC8D86BA3EB5D63364193E40E6DB37862A74043881B937871A37922B92E',
 C4+'/Candidate/'+TEST+'PrepviaAssessmentCapacityRecoveryProbeTest.kt':'53C128B7BCDB71C3759876A18F832235DBB55600153E75DA6D62B899AF865195',
 C4+'/Assessment-Capacity-Audit.tsv':'823215E519EF5440CC421FDFEEC7ABD8B1CD54EE77406689149CB76AF2DBE7ED',
 C5+'/Refined-Assessment-Recovery.csv':'4E03B15F26DA5D26FA6B0BB56C10DD5848561F7A68DFCA904C724D4ABE738FF1',
 C5+'/PREPVIA-ENG-JEE-SUNDAY-3D8C5-Receipt-20261221-185326-c68329b5.json':'77F2DD8C8DEA25E33189CF4B16B7B31D71248DCBA24674178B3F055F0BE50E00'
}
def owner(root):
 p=root/P
 r=obj(pin(p/f'PREPVIA-3D8C7P-Receipt-{P}.json',PH))
 ck(r['Status']=='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE' and r['ManifestSHA256']==PM,'7P owner receipt status/manifest')
 ms=rows(pin(p/'Artifact-Inventory-SHA256.csv',PM));ck(len(ms)==25,'7P manifest count')
 for m in ms:
  b=pin(p/m['RelativePath'],m['SHA256']);ck(len(b)==int(m['Bytes']),'7P bytes')
 archive=root.parent/'03_Academic_Development'
 dirs=[]
 for f in archive.glob('3D8C7Q-PILOT-PREFLIGHT-BLOCKED-*/Pilot-Preflight-Receipt.json'):
  if sha(read(f))==QH: dirs.append(f.parent)
 ck(len(dirs)>=1,'archived pinned 7Q receipt unavailable')
 # Multiple identical preserved copies are fine; verify at least one with correct package.
 matches=[d for d in dirs if (d/QN).is_file() and sha(read(d/QN))==QZIP]
 ck(matches,'archived 7Q ZIP unavailable or changed')
 qr=obj(pin(matches[0]/'Pilot-Preflight-Receipt.json',QH))
 ck(qr['Status']=='PILOT_TOOLING_VERIFIED_COLLECTION_BLOCKED' and qr['ManifestSHA256']==QM and qr['ActualReviewerAssignments']==0 and qr['ActualSubmissionsReceived']==0 and qr['Final7QCheckpointCreated'] is False,'7Q hold')
 result=[]
 for cl,(test,h,message) in XMLS.items():
  file=root/C2/'Candidate/app/build/test-results/testDebugUnitTest'/f'TEST-{cl}.xml'
  tree=ET.fromstring(pin(file,h))
  cases=[x for x in tree.iter('testcase') if x.attrib.get('classname')==cl and x.attrib.get('name')==test]
  ck(len(cases)==1,'XML case identity '+cl)
  failures=cases[0].findall('failure')
  ck(len(failures)==1 and message in (failures[0].attrib.get('message','')+' '+(failures[0].text or '')),'XML failure binding '+cl)
  result.append({'FailureID':cl+'::'+test,'HistoricalXML_SHA256':h,'FailureMessageBound':True})
 print('OWNER: pinned 7P installed receipt + 25 artifacts, archived 7Q preflight receipt+ZIP and two raw historical XML failure cases verified.')
 return result
def main(a):
 kit=a.kit
 inv=rows(pin(kit/'Tracked-Inventory-473.csv','06134C97FEB66CBFDF00C1F8220C04BC3B504FEF7AFD7A403287372AFFF1F2DB'))
 ck(len(inv)==len({x['Path'] for x in inv})==473,'tracked inventory')
 if a.official:
  source=a.official/C2/'Candidate';history=a.official
  # Verify separately pinned inventory bytes on workstation.
  pin(history/A/'Candidate-Tracked-SHA256.csv','06134C97FEB66CBFDF00C1F8220C04BC3B504FEF7AFD7A403287372AFFF1F2DB')
  xml=owner(a.official)
 else:source=a.source;history=a.history;xml=[]
 def sources():return {r['Path']:pin(source/r['Path'],r['SHA256']) for r in inv}
 src=sources();ev={k:pin(history/k,v) for k,v in PINNED.items()}
 def find(fragment):
  found=[b for k,b in ev.items() if fragment in k];ck(len(found)==1,fragment);return found[0]
 r=obj(find('3D8C2-Receipt-'))
 observed=rows(find('Comprehensive-Verified-Test-Results.csv'));expected=rows(find('Expected-Comprehensive-Test-IDs.csv'))
 def id(x):return x['Class']+'::'+x['Test']
 ck(len(observed)==len({id(x) for x in observed})==len(expected)==len({id(x) for x in expected})==1602 and {id(x) for x in observed}=={id(x) for x in expected},'exact test IDs')
 counts=collections.Counter(x['Outcome'] for x in observed)
 ck(counts=={'PASS':1600,'FAIL':2} and {id(x) for x in observed if x['Outcome']=='FAIL'}=={F1+'::'+T1,F2+'::'+T2} and r['Status']=='COMPLETE_WITH_KNOWN_HOLDS_NOT_ACCEPTED','historical regression')
 probe=obj(find('3D8C4B-Receipt-'))
 ck(probe['NativeProbeExpected']==probe['NativeProbePassed']==1 and probe['GradleExit']==0 and probe['TrackedSourcesUnchanged']==473 and probe['Activated']==0,'4B historical probe receipt')
 ptrs=[]
 def anchor(path,line,needle,label):
  b=src[path];lines=b.decode('utf-8-sig').splitlines()
  ck(needle in lines[line-1],label)
  ptrs.append({'Finding':label,'SourcePath':path,'SHA256':sha(b),'Line':line,'ExactLine':lines[line-1].strip()})
 repo=SRC+'repository/TeachingEngineRepository.kt';dao=SRC+'local/AssessmentDao.kt';sel=SRC+'repository/AssessmentQuestionSelectionService.kt';phys=SRC+'seed/PhysicsBatch1SeedData.kt'
 for path,line,n,label in [
 (TEST+'Phase4AChemistryContentAuditTest.kt',380,'18, assessments.size','Chemistry exact count assertion'),
 (TEST+'Phase4AChemistryContentAuditTest.kt',376,'getAllPublishedAssessmentsSync','Chemistry published query'),
 (TEST+'Phase6A5ProductionAISecurityValidationTest.kt',436,'getAllPublishedAssessmentsSync','Security published query'),
 (TEST+'Phase6A5ProductionAISecurityValidationTest.kt',440,'biologyExams.isNotEmpty()','Biology presence assertion'),
 (repo,609,'seedPhysicsBatch3OnDemand()','Physics before guard'),
 (repo,619,'seedDefaultAssessmentsIfNonePublished()','Fallback called later'),
 (repo,225,'seedPhysicsBatch1OnDemand()','Physics Batch 3 seeds Batch 1'),
 (repo,100,'insertAssessmentsIfAbsent(assessments)','Physics rows inserted'),
 (phys,194,'isPublished = true','Physics non-Sunday published seed'),
 (dao,27,'isPublished = 1 AND NOT EXISTS','Published DAO with Sunday exclusion'),
 (repo,698,'getAllPublishedAssessmentsSync().isNotEmpty()) return','Global guard skips unrelated subjects'),
 (repo,700,'AssessmentSeedData.getDefaultAssessments()','31 defaults after guard'),
 (repo,702,'ChemistryBatch2SeedData.getDefaultAssessments()','Chemistry default batch 2'),
 (repo,714,'questionCount = count','Unsafe counterfactual count shrink'),
 (repo,715,'maximumMarks = count','Unsafe counterfactual mark shrink'),
 (repo,728,'insertAssessmentIfAbsent(safeDefinition)','Non-destructive insertion but unsafe eligibility'),
 (repo,685,'MathematicsCurriculumFoundation','Repair route excludes 31 defaults'),
 (repo,330,'selected.size != effectiveDefinition.questionCount','Physics repair exact count'),
 (repo,302,'effectiveDefinition == null','Link repair not missing-definition creator'),
 (repo,409,'chap_chem_states_of_matter','NEET route exclusion'),
 (sel,177,'AceStudentMcqPool.eligible(db)','Technical-only selector pool'),
 (sel,180,'filter { it.isVerified }','Historical PYQ flag not independent clearance'),
 (sel,222,'it.chapterId == chapterId','Literal chapter mismatch risk'),
 (sel,225,'scopedSubjectQuestions','Subject-wide fallback threatens batch scope'),
 (SRC+'repository/AceStudentMcqPool.kt',8,'neither rights clearance nor scientific approval','Structural eligibility distinct from academic release'),
 (SRC+'model/UnifiedLearningModels.kt',36,'lower == "biology"','Biology alias supported'),
 (TEST+'AssessmentSeedingDataPreservationTest.kt',40,'assertEquals(before, assessmentSnapshot','Preserve existing unpublished collision'),
 (TEST+'AssessmentSeedingDataPreservationTest.kt',73,'expectedQuestionIds.size, inserted.questionCount','Legacy test encodes shrink behavior'),
 (TEST+'AssessmentSeedingDataPreservationTest.kt',85,'assessmentTablesSnapshot','Repeated fallback idempotency')]:
  anchor(path,line,n,label)
 probe_lines=find('PrepviaAssessmentCapacityRecoveryProbeTest.kt').decode('utf-8-sig').splitlines()
 for i,n in [(38,'initializeSeedDataIfNeeded'),(51,'assertEquals(31'),(58,'existingBefore.values.none'),(232,'getAllPublishedAssessmentsSync'),(235,'assertEquals('),(238,'getAssessmentById')]:
  ck(n in probe_lines[i-1],'4B probe anchor')
  ptrs.append({'Finding':'Historical 4B runtime corroboration','SourcePath':C4+'/Candidate/'+TEST+'PrepviaAssessmentCapacityRecoveryProbeTest.kt','SHA256':probe['DiagnosticProbeSHA256'],'Line':i,'ExactLine':probe_lines[i-1].strip()})
 # Compare every seed definition to the previous probe and refined audit, not inferred eligibility.
 audited={x['AssessmentID']:x for x in rows(find('Assessment-Capacity-Audit.tsv'),'\t')}
 refined={x['AssessmentID']:x for x in rows(find('Refined-Assessment-Recovery.csv'))}
 seeds={}
 for name in ('AssessmentSeedData','ChemistryBatch1SeedData','ChemistryBatch2SeedData','ChemistryBatch3SeedData'):
  path=SRC+'seed/'+name+'.kt';text=src[path].decode('utf-8-sig');part=text[text.index('fun getDefaultAssessments'):];base=text[:text.index('fun getDefaultAssessments')].count('\n')+1
  for m in re.finditer(r'AssessmentDefinitionEntity\(\s*id\s*=\s*"([^"]+)"([\s\S]*?)isPublished\s*=\s*true',part):
   aid=m[1];body=m[2];q=int(re.search(r'questionCount\s*=\s*(\d+)',body)[1]);marks=int(re.search(r'maximumMarks\s*=\s*(\d+)',body)[1])
   mode=re.search(r'selectionMode\s*=\s*AssessmentSelectionMode\.(\w+)\.name',body)[1]
   ck('examType = "NEET"' in body and aid not in seeds and marks==4*q,'seed fields '+aid)
   ck(q==int(audited[aid]['Requested'])==int(refined[aid]['Requested']) and mode==audited[aid]['SelectionMode'] and audited[aid]['Activated']=='false','prior count/mode '+aid)
   seeds[aid]={'AssessmentID':aid,'CanonicalSubject':audited[aid]['CanonicalSubject'],'SeedSourcePath':path,'SeedLine':base+part[:m.start()].count('\n'),'Requested':q,'MaximumMarks':marks,'SelectionMode':mode,'HistoricalSeedPublishedFlag':True,'HistoricalLegacyChapter':audited[aid]['LegacyChapter'],'ProposedChapterNotAuthorized':audited[aid]['ProposedChapter'],'HistoricalRouteStatus':audited[aid]['RouteStatus'],'ScopeAdjustedHistoricalTechnicalCount':int(refined[aid]['ScopeAdjustedCount']),'MinimumTechnicalShortfallStillOpen':int(refined[aid]['MinimumTechnicalShortfall']),'HistoricalDispositionPreserved':refined[aid]['RefinedDisposition'],'ActualReleaseApproved':False,'NewCapacityCredited':0,'Activated':False}
 ck(set(seeds)==set(audited)==set(refined) and len(seeds)==31,'seed coverage')
 ck(collections.Counter(x['CanonicalSubject'] for x in seeds.values())=={'subj_bio':13,'subj_chem':18} and sum(x['MinimumTechnicalShortfallStillOpen'] for x in seeds.values())==91,'preserved counts')
 ck(sources()==src and all(sha(read(history/k))==h for k,h in PINNED.items()),'read-only source/authority changed')
 a.out.mkdir(parents=True,exist_ok=False)
 dump(a.out/'Source-Trace.json',ptrs);dump(a.out/'Assessment-Recovery-31.json',[seeds[k] for k in sorted(seeds)])
 with (a.out/'Assessment-Recovery-31.csv').open('w',encoding='utf-8-sig',newline='') as f:
  w=csv.DictWriter(f,fieldnames=list(next(iter(seeds.values()))));w.writeheader();w.writerows(seeds[k] for k in sorted(seeds))
 summary={'Checkpoint':CP,'Status':'STATIC_CAUSAL_PATH_ESTABLISHED_HISTORICAL_NATIVE_CORROBORATION_RETAINED','TrackedSourceHashesVerifiedBeforeAndAfter':473,'HistoricalEngineeringInputsVerified':len(PINNED),'SourceTraceAnchors':len(ptrs),'HistoricalExactTestIDs':1602,'HistoricalPassed':1600,'HistoricalFailed':2,'ExactHistoricalFailureIDs':[F1+'::'+T1,F2+'::'+T2],'Historical4BProbePassed':1,'MissingDefinitionsHistoricallyCorroborated':31,'ChemistryDefinitions':18,'BiologyDefinitions':13,'RootCause':'GLOBAL_ANY_PUBLISHED_ASSESSMENT_GUARD_AFTER_PHYSICS_SEED','GuardRuntimeBranchInstrumentedFresh':False,'RemediationAuthorized':False,'MinimumTechnicalShortfallStillOpen':91,'NewCapacityCredited':0,'ActualReviewerAssignments':0,'ApprovalGatesClosed':0,'HistoricalFailuresResolved':0,'HistoricalFailuresWaived':0,'FreshRegressionExecuted':False,'ProductionPromotion':False,'RuntimeModified':False,'7QFinalAcceptance':False,'Limits':'Historical native 4B probe passed: all 31 definitions absent after initialization, no change in absence or published IDs during probe. Source control flow explains both historical failures. No fresh app run, production DB inspection, or branch instrumentation. Owner must separately verify raw historical XML and local source, pinned 7P and archived 7Q. No bypass, shrink or release permitted.'}
 dump(a.out/'Diagnostic-Summary.json',summary);print(json.dumps(summary))
 if a.official: print(json.dumps({'OwnerHistoricalXMLBindings':xml}))
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--kit',type=Path,required=True);p.add_argument('--out',type=Path,required=True);p.add_argument('--official',type=Path);p.add_argument('--source',type=Path);p.add_argument('--history',type=Path);a=p.parse_args()
 ck(bool(a.official)!=bool(a.source and a.history),'choose owner or copy mode')
 main(a)
