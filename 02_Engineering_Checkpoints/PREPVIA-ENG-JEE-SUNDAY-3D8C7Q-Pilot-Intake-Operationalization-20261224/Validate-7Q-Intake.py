"""Evidence intake preflight ONLY. Never grants rights, approval, selection or eligibility."""
import argparse, json, hashlib, re, sys
from datetime import datetime
from pathlib import Path
BIND=['PacketID','EvidenceID','LogicalQuestionID','FingerprintSHA256']
ROLES={'BLIND_SOLVE':'INDEPENDENT_ACADEMIC','INDEPENDENT_ACADEMIC':'INDEPENDENT_ACADEMIC','ORIGIN':'ORIGIN','RIGHTS':'RIGHTS','SCOPE':'SCOPE'}
KINDS=list(ROLES)
def ck(x,m):
 if not x:raise ValueError(m)
def unique(pairs):
 d={}
 for k,v in pairs:
  ck(k not in d,'duplicate JSON field '+k);d[k]=v
 return d
def load(p):return json.loads(p.read_text(encoding='utf-8-sig'),object_pairs_hook=unique)
def text(v):return isinstance(v,str) and bool(v.strip())
def date(v):
 ck(text(v),'missing timestamp with timezone')
 try:d=datetime.fromisoformat(v.replace('Z','+00:00'))
 except ValueError:raise ValueError('invalid timestamp')
 ck(d.utcoffset() is not None,'timestamp requires timezone')
 return d
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest().upper()
def artifact(root,ref):
 ck(isinstance(ref,dict) and set(ref)=={'Path','SHA256'},'artifact reference shape')
 rel=ref['Path'];h=ref['SHA256'];ck(isinstance(rel,str) and re.fullmatch(r'[A-Za-z0-9][A-Za-z0-9._ /-]*',rel) and all(s not in ('','.','..') for s in rel.split('/')),'unsafe attachment path')
 ck(isinstance(h,str) and re.fullmatch(r'[a-fA-F0-9]{64}',h),'invalid attachment SHA256')
 p=root
 for segment in rel.split('/'):
  p=p/segment
  ck(not p.is_symlink() and not (hasattr(p,'is_junction') and p.is_junction()),'attachment link/junction not allowed')
 ck(p.is_file() and p.resolve().is_relative_to(root.resolve()) and sha(p)==h.upper(),'attachment missing, escapes root or hash mismatch: '+rel)
 return h.upper()
def match_rows(actual,template,key):
 ck(isinstance(actual,list) and all(isinstance(r,dict) for r in actual),'row shape')
 exp={tuple(r[k] for k in key):r for r in template}
 ck(len(actual)==len(template),'row count')
 got={}
 for r in actual:
  ck(all(k in r and isinstance(r[k],str) for k in key),'missing row identity')
  ident=tuple(r[k] for k in key)
  ck(ident in exp and ident not in got,'unknown or duplicate row identity')
  ck(set(r)==set(exp[ident]),'unexpected/missing fields '+str(ident))
  got[ident]=r
 return [(got[k],v) for k,v in exp.items()]
def validate(templates,folder):
 ck(folder.is_dir() and not folder.is_symlink(),'intake folder not found or linked')
 root=folder/'Attachments'
 ck(root.is_dir() and not root.is_symlink() and not (hasattr(root,'is_junction') and root.is_junction()),'Attachments folder not found or linked')
 names=['Assignments','Blind-Responses','Decisions']
 data={}
 for name in names:
  f=folder/(name+'.json');ck(f.is_file() and not f.is_symlink(),'missing or linked '+name)
  data[name]=load(f)
 def pairs(n,key):return match_rows(data[n],load(templates/(n+'.json')),key)
 assignments={};ids=set();received=[]
 for r,t in pairs('Assignments',['AssignmentID']):
  ck(r['Role']==t['Role'],'assignment role changed')
  if r==t:continue
  ck(text(r['ReviewerIdentity']),'reviewer identity missing')
  ck(r['ReviewerIdentity']==r['ReviewerIdentity'].strip(),'identity surrounding whitespace')
  ck(r['Role'] in ['ORIGIN','RIGHTS','SCOPE','INDEPENDENT_ACADEMIC'],'unknown role')
  for field in ['QualificationOrAuthorityArtifact','SignedAssignmentArtifact','ConflictDisclosureArtifact']:artifact(root,r[field])
  when=date(r['AcceptedAt'])
  if r['Role']=='INDEPENDENT_ACADEMIC':ck(r['IndependentOfDraftAuthoringAttested'] is True,'independence attestation missing')
  else:ck(r['IndependentOfDraftAuthoringAttested'] in (True,False,None),'invalid independence field')
  assignments[r['AssignmentID']]=(r,when);ids.add(r['ReviewerIdentity'].casefold())
 # Distinct reviewer from origin/rights is a proposed pilot conflict-control; same scope reviewer allowed.
 for r,_ in assignments.values():
  if r['Role']=='INDEPENDENT_ACADEMIC':
   ck(all(r['ReviewerIdentity'].casefold()!=q['ReviewerIdentity'].casefold() for q,_ in assignments.values() if q['Role'] in ('ORIGIN','RIGHTS')),'academic reviewer conflicts with origin/rights assignment')
 def common(r,t):
  ck(all(r[k]==t[k] for k in BIND),'fingerprint/packet binding changed')
  ck(r['DecisionType']==t['DecisionType'],'decision type changed')
  if r==t:return None
  aid=r['AssignmentID'];ck(isinstance(aid,str) and aid in assignments,'unaccepted reviewer assignment')
  ar,at=assignments[aid]
  ck(ar['Role']==ROLES[r['DecisionType']] and r['ReviewerIdentity']==ar['ReviewerIdentity'],'role or reviewer identity mismatch')
  dt=date(r['DecisionDate']);ck(dt>=at,'decision timestamp precedes assignment')
  h=artifact(root,r['SignedRecord'])
  ck(isinstance(r['SupportingArtifacts'],list) and bool(r['SupportingArtifacts']),'supporting evidence required')
  supporting=[artifact(root,x) for x in r['SupportingArtifacts']]
  ck(len(supporting)==len(set(supporting)) and h not in supporting,'duplicate or self-supporting evidence')
  return dt,h
 blind={}
 for r,t in pairs('Blind-Responses',['EvidenceID','DecisionType']):
  c=common(r,t)
  if c is None:continue
  ck(r['IndependentAnswerKey'] in list('ABCD') and text(r['IndependentReasoning']) and text(r['AmbiguityAndDistractorFindings']) and r['NoKeyOrPriorExplanationAccessAttested'] is True,'blind solve incomplete or unblinded')
  blind[r['EvidenceID']]=(r,c);received.append(c[1])
 count=0
 for r,t in pairs('Decisions',['EvidenceID','DecisionType']):
  c=common(r,t)
  if c is None:continue
  kind=r['DecisionType'];ck(r['Decision'] in ('APPROVE','REJECT','REVISE','HOLD') and text(r['Reason']),'decision or reason missing')
  if kind=='ORIGIN':
   ck(r['OriginClassification'] in ('AI_ASSISTED_PREPVIA_DRAFT','ORIGIN_UNRESOLVED','EXTERNAL_ORIGIN_CONCERN') and text(r['CreationTrailAndSimilarityAssessment']),'origin evidence incomplete or prohibited exact-PYQ label')
   ck(r['Decision']!='APPROVE' or r['OriginClassification']=='AI_ASSISTED_PREPVIA_DRAFT','unresolved origin cannot recommend approval')
  if kind=='RIGHTS':
   ck(all(text(r[k]) for k in ('RightsBasis','PermittedUse','Restrictions','ExpiryOrNoExpiryBasis')),'rights details missing')
  if kind=='SCOPE':
   ck(r['DefinitionIDs']==t['DefinitionIDs'] and text(r['UnitChapterConcept']),'scope or assessment changed')
   artifact(root,r['SyllabusAuthorityArtifact'])
  if kind=='INDEPENDENT_ACADEMIC':
   ck(r['EvidenceID'] in blind,'academic response lacks recorded blind submission')
   b,bc=blind[r['EvidenceID']]
   ck(r['AssignmentID']==b['AssignmentID'] and c[0]>bc[0] and isinstance(r['BlindSolutionArtifactSHA256'],str) and r['BlindSolutionArtifactSHA256'].upper()==bc[1] and r['IndependentAnswerKey']==b['IndependentAnswerKey'] and r['KeyAccessAfterBlindSubmissionAttested'] is True,'blind submission chronology or binding mismatch')
   ck(text(r['ReasoningAndDistractorAssessment']) and text(r['KeyComparisonFindings']),'academic review details missing')
  received.append(c[1]);count+=1
 ck(len(received)==len(set(received)),'same signed decision artifact reused across records')
 return {'Status':'STRUCTURAL_PREFLIGHT_ONLY_AWAITING_CUSTODIAN' if received or assignments else 'NO_SUBMISSIONS_AWAITING_REVIEWERS','AssignmentRecordsStructurallyComplete':len(assignments),'BlindResponsesStructurallyComplete':len(blind),'DecisionSectionsStructurallyComplete':count,'ReviewerIdentitiesOrSignaturesActuallyVerified':0,'ActualApprovalsGranted':0,'CapacityCredit':0,'GateClosures':0,'EligibilityAuthorized':False,'Limits':'Hashes/identity strings/schema/declared chronology only; no verification of identity, qualification, signature authenticity, claimed independence, substantive accuracy, actual receipt time or legal rights.'}
if __name__=='__main__':
 ap=argparse.ArgumentParser();ap.add_argument('--intake',type=Path,required=True);ap.add_argument('--templates',type=Path,default=Path(__file__).parent/'Pilot/Intake-Templates');a=ap.parse_args()
 try:
  ck(not a.intake.resolve().is_relative_to(Path(__file__).parent.resolve()),'use a separate writable intake folder, not the sealed kit')
  print(json.dumps(validate(a.templates,a.intake),indent=2))
 except (ValueError,KeyError,TypeError,OSError) as e:
  print('INTAKE HELD: '+str(e),file=sys.stderr);sys.exit(2)
