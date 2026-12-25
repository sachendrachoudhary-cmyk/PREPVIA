"""Synthetic fixtures only; no actual reviewer, signature or approval."""
import copy,hashlib,importlib.util,json,tempfile,shutil
import sys;sys.dont_write_bytecode=True
from pathlib import Path
BASE=Path(__file__).parent
spec=importlib.util.spec_from_file_location('v',BASE/'Validate-7Q-Intake.py');v=importlib.util.module_from_spec(spec);spec.loader.exec_module(v)
T=BASE/'Pilot/Intake-Templates'
def save(p,x):p.write_text(json.dumps(x),encoding='utf-8')
results={}
with tempfile.TemporaryDirectory() as d:
 p=Path(d);(p/'Attachments').mkdir()
 for f in T.glob('*.json'):shutil.copyfile(f,p/f.name)
 blank={n:v.load(p/(n+'.json')) for n in ['Assignments','Blind-Responses','Decisions']}
 def attach(name):
  f=p/'Attachments'/name;f.write_bytes(('SYNTHETIC ONLY '+name).encode());return {'Path':name,'SHA256':v.sha(f)}
 def run(name,data,ok):
  for n,r in data.items():save(p/(n+'.json'),r)
  try:r=v.validate(T,p);actual=True;assert r['ActualApprovalsGranted']==r['CapacityCredit']==r['GateClosures']==0
  except (ValueError,TypeError,KeyError,OSError):actual=False
  assert actual==ok,name
  results[name]='PASS'
 run('empty intake held with no decisions',blank,True)
 full=copy.deepcopy(blank)
 for i,r in enumerate(full['Assignments']):
  r.update(ReviewerIdentity='SYNTHETIC '+r['Role'],QualificationOrAuthorityArtifact=attach('qual'+str(i)),SignedAssignmentArtifact=attach('assign'+str(i)),ConflictDisclosureArtifact=attach('conflict'+str(i)),AcceptedAt='2026-12-24T10:00:00+05:30',IndependentOfDraftAuthoringAttested=True)
 for i,b in enumerate(full['Blind-Responses']):
  b.update(AssignmentID='PILOT-INDEPENDENT_ACADEMIC',ReviewerIdentity='SYNTHETIC INDEPENDENT_ACADEMIC',DecisionDate='2026-12-24T11:00:00+05:30',SignedRecord=attach('blind'+str(i)),SupportingArtifacts=[attach('solution'+str(i))],IndependentAnswerKey='A',IndependentReasoning='Synthetic test',AmbiguityAndDistractorFindings='Synthetic only',NoKeyOrPriorExplanationAccessAttested=True)
 for i,r in enumerate(full['Decisions']):
  k=r['DecisionType'];r.update(AssignmentID='PILOT-'+k,ReviewerIdentity='SYNTHETIC '+k,DecisionDate='2026-12-24T12:00:00+05:30',SignedRecord=attach('decision'+str(i)),SupportingArtifacts=[attach('support'+str(i))],Decision='HOLD',Reason='Synthetic only')
  if k=='ORIGIN':r.update(OriginClassification='ORIGIN_UNRESOLVED',CreationTrailAndSimilarityAssessment='Synthetic only')
  if k=='RIGHTS':r.update(RightsBasis='Synthetic only',PermittedUse='None',Restrictions='No use',ExpiryOrNoExpiryBasis='Synthetic only')
  if k=='SCOPE':r.update(UnitChapterConcept='Synthetic only',SyllabusAuthorityArtifact=attach('scope'+str(i)))
  if k=='INDEPENDENT_ACADEMIC':
   b=next(x for x in full['Blind-Responses'] if x['EvidenceID']==r['EvidenceID'])
   r.update(BlindSolutionArtifactSHA256=b['SignedRecord']['SHA256'],IndependentAnswerKey=b['IndependentAnswerKey'],ReasoningAndDistractorAssessment='Synthetic only',KeyComparisonFindings='Synthetic only',KeyAccessAfterBlindSubmissionAttested=True)
 run('complete synthetic intake remains held',full,True)
 def bad(name,fn):
  data=copy.deepcopy(full);fn(data);run(name,data,False)
 bad('changed fingerprint',lambda d:d['Decisions'][0].update(FingerprintSHA256='0'*64))
 bad('duplicated identity',lambda d:d['Decisions'].__setitem__(1,d['Decisions'][0]))
 bad('changed reviewer',lambda d:d['Decisions'][0].update(ReviewerIdentity='other'))
 bad('wrong role assignment',lambda d:d['Decisions'][0].update(AssignmentID='PILOT-RIGHTS'))
 bad('attachment hash mismatch',lambda d:d['Decisions'][0]['SignedRecord'].update(SHA256='0'*64))
 bad('path traversal',lambda d:d['Decisions'][0]['SignedRecord'].update(Path='../Assignments.json'))
 bad('missing attachment',lambda d:d['Decisions'][0]['SignedRecord'].update(Path='missing'))
 bad('self approval field',lambda d:d['Decisions'][0].update(DecisionGranted=True))
 bad('claimed PYQ from pilot',lambda d:d['Decisions'][0].update(OriginClassification='EXACT_PYQ'))
 bad('unresolved origin approval',lambda d:d['Decisions'][0].update(Decision='APPROVE'))
 bad('lost blind recording',lambda d:d['Blind-Responses'].__setitem__(0,blank['Blind-Responses'][0]))
 bad('unblinded attestation',lambda d:d['Blind-Responses'][0].update(NoKeyOrPriorExplanationAccessAttested=False))
 bad('academic decision predates blind',lambda d:d['Decisions'][3].update(DecisionDate='2026-12-24T10:30:00+05:30'))
 bad('wrong blind hash',lambda d:d['Decisions'][3].update(BlindSolutionArtifactSHA256='0'*64))
 bad('wrong assessment',lambda d:d['Decisions'][2].update(DefinitionIDs=['JEE_SUNDAY']))
 bad('academic reviewer not independent',lambda d:d['Assignments'][3].update(IndependentOfDraftAuthoringAttested=False))
 bad('same reviewer origin and academic',lambda d:d['Assignments'][3].update(ReviewerIdentity=d['Assignments'][0]['ReviewerIdentity']))
 bad('reused signed decision',lambda d:d['Decisions'][1].update(SignedRecord=d['Decisions'][0]['SignedRecord']))
 bad('missing reasoning',lambda d:d['Blind-Responses'][0].update(IndependentReasoning=''))
print(json.dumps({'SyntheticFixturesPassed':len(results),'Results':results,'ActualApprovalsGranted':0},indent=2))
