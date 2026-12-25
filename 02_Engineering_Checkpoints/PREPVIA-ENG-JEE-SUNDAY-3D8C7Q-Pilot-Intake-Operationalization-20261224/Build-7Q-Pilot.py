import argparse,csv,hashlib,json,re,sys,subprocess,tempfile
from pathlib import Path
P='ENG-JEE-SUNDAY-3D8C7P-20261224-123219-e01ecb57'
RH='551F74064D4EEFCA99E6910CB920E257BBB842104E2D7640D2C2CF2A94382421'
MH='6987D5A7A68DABB4D380F32734D06D90BBA5D000302334A395FB95C4D7FFF491'
CP='ENG-JEE-SUNDAY.3D.8C.7Q'
AID='test_chem_batch2_grand_assessment'
IDS=['q_prepvia_3d8c7a_chem_'+x for x in ['eq_001','eq_002','goc_001','hydro_001','redox_001']]
BIND=['PacketID','EvidenceID','LogicalQuestionID','FingerprintSHA256']
ROLES={'BLIND_SOLVE':'INDEPENDENT_ACADEMIC','INDEPENDENT_ACADEMIC':'INDEPENDENT_ACADEMIC','ORIGIN':'ORIGIN','RIGHTS':'RIGHTS','SCOPE':'SCOPE'}
def ck(x,m):
 if not x: raise ValueError(m)
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest().upper()
def load(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def dump(p,x):
 p.parent.mkdir(parents=True,exist_ok=True)
 p.write_bytes((json.dumps(x,ensure_ascii=False,indent=2)+'\n').encode())
def manifest(p,copy):
 mp=p/'Artifact-Inventory-SHA256.csv'
 ck(sha(mp)==MH,'7P manifest pin')
 with mp.open(encoding='utf-8-sig',newline='') as f:rows=list(csv.DictReader(f))
 paths={r['RelativePath'] for r in rows}
 ck(len(paths)==len(rows)==25,'7P manifest count')
 rn='PREPVIA-3D8C7P-Receipt-'+P+'.json'
 ck({f.relative_to(p).as_posix() for f in p.rglob('*') if f.is_file()}==paths|{mp.name}|(set() if copy else {rn}),'7P manifest coverage')
 for r in rows:
  rel=r['RelativePath'];ck(rel and not re.search(r'(^/|(^|/)\.\.?(/|$)|\\|:)',rel),'unsafe path')
  f=p/rel;ck(f.is_file() and f.stat().st_size==int(r['Bytes']) and sha(f)==r['SHA256'],'input mismatch '+rel)
 if not copy:
  rp=p/rn;ck(sha(rp)==RH,'7P receipt hash');r=load(rp)
  ck(r['Checkpoint']=='ENG-JEE-SUNDAY.3D.8C.7P' and r['Status']=='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE' and r['GenerationExitCode']==0 and r['ManifestSHA256']==MH and r['ManifestFiles']==25 and r['RegeneratedEvidenceFiles']==20 and r['SummarySHA256']==sha(p/'Evidence/Verification-Summary.json'),'7P receipt binding')
 return rows
def main(a):
 p=a.prepare_copy if a.prepare_copy else a.official/P
 rs=manifest(p,bool(a.prepare_copy))
 ac=load(a.kit/'CTO-Acceptance-7P.json');ck(ac['AcceptedReceiptSHA256']==RH and ac['AcceptedManifestSHA256']==MH and ac['AuthorizedNextCheckpoint']==CP,'acceptance binding')
 if not a.prepare_copy:
  with tempfile.TemporaryDirectory(prefix='PREPVIA-7Q-prior-',dir=a.out.parent) as td:
   o=Path(td)/'Evidence'
   sub=subprocess.run([sys.executable,str(p/'Build-7P-ReviewerReadiness.py'),'--official',str(a.official),'--kit',str(p),'--out',str(o)],capture_output=True,text=True,encoding='utf-8',errors='replace')
   ck(sub.returncode==0,'7P recursive regeneration: '+(sub.stderr or sub.stdout)[-3000:])
   expected=[r for r in rs if r['RelativePath'].startswith('Evidence/')]
   ck(len(expected)==20 and len([f for f in o.rglob('*') if f.is_file()])==20,'7P regeneration count')
   for r in expected:
    f=o/r['RelativePath'][9:];ck(f.stat().st_size==int(r['Bytes']) and sha(f)==r['SHA256'],'7P regeneration '+r['RelativePath'])
  print('OWNER AUTHORITY CHECK: pinned 7P receipt and recursive regeneration of 20 evidence files verified.')
 else:print('COPY PREPARATION ONLY: pinned 7P manifest and 25 artifacts; installed owner receipt/full recursive chain not checked here.')
 def pick(n):
  records=load(p/'Evidence'/(n+'.json')); d={r['LogicalQuestionID']:r for r in records if r['LogicalQuestionID'] in IDS}
  ck(set(d)==set(IDS) and len([r for r in records if r['LogicalQuestionID'] in IDS])==5,'pilot selection '+n)
  return [d[x] for x in IDS]
 vp=pick('Version-Reviewer-Packets-508');bl=pick('Blind-Academic-Review-508');keys=pick('Controlled-Key-Reference-508');forms=pick('Fingerprint-Decision-Intake-508');line=pick('Lineage-Decision-Packets-342')
 prior=load(p/'Evidence/Verification-Summary.json')
 for k,v in {'VersionReviewerPackets':508,'LineageDecisionPackets':342,'AssessmentDefinitions':31,'MinimumTechnicalShortfallStillOpen':91,'NewCapacityCredited':0,'RightsClearances':0,'IndependentTeacherApprovals':0,'ApprovalGatesClosed':0,'CurrentVersionsWithLabelWithheld':508,'AllocationRows':862}.items():ck(prior[k]==v,'prior '+k)
 assessment=[x for x in load(p/'Evidence/Assessment-Execution-Priority-31.json') if x['AssessmentID']==AID]
 ck(len(assessment)==1 and assessment[0]['StaticExam']=='NEET' and assessment[0]['Subject']=='subj_chem' and assessment[0]['RequestedCountUnchanged']==25 and assessment[0]['CurrentOpenTechnicalShortfall']==5 and assessment[0]['ConditionalConservativeResidualNotUnique']==6,'assessment boundary')
 bindings=[];decisions=[];blind=[];md=['# PREPVIA — independent Chemistry pilot (NEET)','Solve all five without reviewing the key, previous explanations, or AI assistance. Write independent reasoning, ambiguity and distractor findings. The fingerprint binds your answer to this exact draft. No release authorization.','']
 for v,b,k,f,l in zip(vp,bl,keys,forms,line):
  bind={x:v[x] for x in BIND}; bindings.append(bind)
  ck(all(all(z[x]==bind[x] for x in BIND) for z in (b,k,f)),'binding')
  ck(v['SourceAuthority']['Checkpoint']=='ENG-JEE-SUNDAY.3D.8C.7A' and v['RecordType']=='NEW_ORIGINAL_DRAFT' and v['AffectedAssessmentIDs']==[AID] and v['PriorProvenanceDisposition']=='ORIGINAL_AI_ASSISTED_DRAFT_NOT_PYQ','draft scope')
  ck(l['VersionPacketIDs']==[v['PacketID']] and l['EvidenceFingerprints']=={v['EvidenceID']:v['FingerprintSHA256']} and len(k['RecordedCorrectKeyLabels'])==1,'lineage key')
  ck(not any(v[x] for x in ['OriginDecisionGranted','RightsCleared','ScopeDecisionGranted','IndependentTeacherApproved','AcademicReleaseApproved','EligibilityAuthorized','CapacityCredit']),'hold')
  ck(len(b['OrderedOptions'])==4 and [o['Label'] for o in b['OrderedOptions']]==list('ABCD') and b['ReviewerProposedKey'] is None,'blind shape')
  md.extend(['## '+v['LogicalQuestionID'],'Fingerprint: '+v['FingerprintSHA256'],'',b['QuestionPrompt'],'']+[o['Label']+'. '+o['Text'] for o in b['OrderedOptions']]+['','Independent answer:','Independent reasoning:','Ambiguity and distractor findings:',''])
  common={'AssignmentID':None,'ReviewerIdentity':None,'DecisionDate':None,'SignedRecord':None,'SupportingArtifacts':[]}
  blind.append({**bind,'DecisionType':'BLIND_SOLVE',**common,'IndependentAnswerKey':None,'IndependentReasoning':None,'AmbiguityAndDistractorFindings':None,'NoKeyOrPriorExplanationAccessAttested':None})
  for field in ('OriginDecision','RightsDecision','ScopeDecision','IndependentAcademicDecision'):
   priorf=f[field];kind=priorf['DecisionType']
   specific={
    'ORIGIN':{'OriginClassification':None,'CreationTrailAndSimilarityAssessment':None},
    'RIGHTS':{'RightsBasis':None,'PermittedUse':None,'Restrictions':None,'ExpiryOrNoExpiryBasis':None},
    'SCOPE':{'UnitChapterConcept':None,'SyllabusAuthorityArtifact':None,'DefinitionIDs':[AID]},
    'INDEPENDENT_ACADEMIC':{'BlindSolutionArtifactSHA256':None,'IndependentAnswerKey':None,'ReasoningAndDistractorAssessment':None,'KeyComparisonFindings':None,'KeyAccessAfterBlindSubmissionAttested':None}
   }[kind]
   decisions.append({**bind,'DecisionType':kind,**common,'Decision':None,'Reason':None,**specific})
 out=a.out;out.mkdir(parents=True,exist_ok=False)
 dump(out/'Pilot-Bindings-5.json',bindings)
 (out/'Blind').mkdir();(out/'Blind'/'Chemistry-Blind-Worksheet-5.md').write_bytes(('\n'.join(md)+'\n').encode())
 dump(out/'Blind'/'Blind-Response-Template.json',blind)
 dump(out/'Controlled'/'Controlled-Key-References-5.json',keys)
 dump(out/'Custodian'/'Pilot-Version-Evidence-5.json',vp)
 dump(out/'Custodian'/'Pilot-Assessment-Context.json',assessment[0])
 dump(out/'Intake-Templates'/'Assignments.json',[{'AssignmentID':'PILOT-'+role,'Role':role,'ReviewerIdentity':None,'QualificationOrAuthorityArtifact':None,'SignedAssignmentArtifact':None,'ConflictDisclosureArtifact':None,'AcceptedAt':None,'IndependentOfDraftAuthoringAttested':None} for role in ['ORIGIN','RIGHTS','SCOPE','INDEPENDENT_ACADEMIC']])
 dump(out/'Intake-Templates'/'Decisions.json',decisions)
 dump(out/'Intake-Templates'/'Blind-Responses.json',blind)
 summary={'Checkpoint':CP,'Status':'PILOT_INTAKE_OPERATIONALIZED_AWAITING_REAL_REVIEWERS_AND_EVIDENCE','PriorAcceptedReceiptSHA256':RH,'PriorManifestSHA256':MH,'PriorAuthorityChainCountExpectedOnOwnerVerification':17,'PriorArtifactCountExpectedOnOwnerVerification':375,'Prior7PEvidenceFilesRequiredForOwnerRegeneration':20,'Direct7PArtifactHashesVerified':25,'PilotDrafts':5,'PilotAssessmentID':AID,'PilotRequestedCountPreserved':25,'PilotTechnicalShortfallStillOpen':5,'PilotConditionalResidualNotUnique':6,'PilotBlankAssignments':4,'PilotBlankDecisionSections':20,'PilotBlankBlindResponses':5,'ActualReviewerAssignments':0,'ActualSubmissionsReceived':0,'ActualDecisionsGranted':0,'GateClosuresGranted':0,'PilotCapacityCredit':0,'MinimumTechnicalShortfallStillOpen':91,'HistoricalFailures':2,'FullPriorSummary':prior,'Limits':'Operational templates and evidence preflight only. Actual identity, independence, signature, chronology, origin, scope, rights and academic judgments require separate human custodian verification. No install or final 7Q checkpoint while collection is pending.'}
 dump(out/'Pilot-Summary.json',summary)
 print(json.dumps({k:v for k,v in summary.items() if k!='FullPriorSummary'}))
if __name__=='__main__':
 ap=argparse.ArgumentParser();ap.add_argument('--official',type=Path);ap.add_argument('--prepare-copy',type=Path);ap.add_argument('--kit',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
 ck(bool(a.official)^bool(a.prepare_copy),'choose official or preparation copy');main(a)
