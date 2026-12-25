import argparse,collections,csv,hashlib,json,re,subprocess,sys,tempfile
from pathlib import Path
CP='ENG-JEE-SUNDAY.3D.8C.7P'
O='ENG-JEE-SUNDAY-3D8C7O-20261224-115526-3ce58fec'
OR='BE9F2021A8374AC56FDC60364ED79A1D5686709825A8C25919DC30350CD18251'
OM='7F15DA8019EBC8ADBFD4AB7C79E6800B18A2815ACD7003ABCD3537F841AAA7F5'
G='ENG-JEE-SUNDAY-3D8C7G-20261223-122034-c080002e'
H='ENG-JEE-SUNDAY-3D8C7H-20261223-123148-25e6c20d'
I='ENG-JEE-SUNDAY-3D8C7I-20261223-124912-3ea7f072'
INPUTS={O:(OM,23),G:('52D8B5BC57B84CAD31FF2677264A7BC6E67D952117A7330FAE5205A821C5921A',23),H:('38ED889438CAF12C5CBFC213486C51B07E8EA5C89450830342438701E8AB492C',37),I:('F5BC4ABDC02933CF54D0CB2463D3775456740F0EAC9D08B3A31E8227DE359B26',32)}
def ck(v,m):
 if not v:raise ValueError(m)
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest().upper()
def load(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def dump(p,x):p.write_bytes((json.dumps(x,ensure_ascii=False,indent=2)+'\n').encode('utf-8'))
def both(out,name,rows):
 dump(out/(name+'.json'),rows)
 with (out/(name+'.csv')).open('w',encoding='utf-8-sig',newline='') as f:
  w=csv.DictWriter(f,fieldnames=list(rows[0]));w.writeheader()
  for r in rows:w.writerow({k:json.dumps(v,ensure_ascii=False,separators=(',',':')) if isinstance(v,(list,dict)) else v for k,v in r.items()})
def idx(rows,key,count):
 d={x[key]:x for x in rows};ck(len(rows)==len(d)==count,key+' count');return d
def manifest(root,name,copy):
 p=root/name;mh,count=INPUTS[name];mp=p/'Artifact-Inventory-SHA256.csv'
 ck(sha(mp)==mh,'manifest pin '+name)
 with mp.open(encoding='utf-8-sig',newline='') as f:rs=list(csv.DictReader(f))
 paths={x['RelativePath'] for x in rs}
 ck(len(paths)==len(rs)==count,'manifest count '+name)
 for z in rs:
  rel=z['RelativePath'];ck(rel and not re.search(r'(^/|(^|/)\.\.?(/|$)|\\|:)',rel),'unsafe path')
  f=p/rel;ck(f.is_file() and f.stat().st_size==int(z['Bytes']) and sha(f)==z['SHA256'],'input mismatch '+name+'/'+rel)
 if name==O:
  rn='PREPVIA-3D8C7O-Receipt-'+O+'.json';extra=set() if copy else {rn}
  ck({f.relative_to(p).as_posix() for f in p.rglob('*') if f.is_file()}==paths|{mp.name}|extra,'7O coverage')
  if not copy:
   rf=p/rn;ck(sha(rf)==OR,'7O owner receipt hash')
   r=load(rf);ck(r['Status']=='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE' and r['GenerationExitCode']==0 and r['ManifestSHA256']==OM and r['ManifestFiles']==count and r['SummarySHA256']==sha(p/'Evidence/Verification-Summary.json'),'7O receipt binding')
 return rs
def blank(kind):
 return {'DecisionType':kind,'ReviewerIdentity':None,'ReviewerRole':None,'QualificationOrAuthorityEvidence':None,'DecisionDate':None,'Decision':None,'Reason':None,'SupportingArtifactSHA256':None,'SignedDecisionArtifactSHA256':None,'DecisionGranted':False}
def plan(root,kit,out,copy=False):
 for n in INPUTS:manifest(root,n,copy)
 op=root/O;prior=load(op/'Evidence/Verification-Summary.json')
 if not copy:
  rs=manifest(root,O,False)
  with tempfile.TemporaryDirectory(prefix='PREPVIA-7P-prior-',dir=out.parent) as td:
   po=Path(td)/'Evidence'
   proc=subprocess.run([sys.executable,str(op/'Build-7O-ProvenanceClosure.py'),'--official',str(root),'--kit',str(op),'--out',str(po)],capture_output=True,text=True,encoding='utf-8',errors='replace')
   ck(proc.returncode==0,'7O regeneration '+proc.stderr[-4000:])
   exp=[x for x in rs if x['RelativePath'].startswith('Evidence/')]
   ck(len(exp)==18 and len(list(po.rglob('*.*')))==18,'7O evidence count')
   for z in exp:
    p=po/z['RelativePath'][9:];ck(p.stat().st_size==int(z['Bytes']) and sha(p)==z['SHA256'],'7O regeneration '+z['RelativePath'])
  print('OWNER AUTHORITY CHECK: pinned 7O receipt, recursive preceding authority regeneration and 18 byte-identical 7O evidence files verified.')
 else:print('COPY PREPARATION ONLY: four previously accepted package manifests and 115 artifacts verified; installed owner receipts/full recursive regeneration NOT checked here.')
 ac=load(kit/'CTO-Acceptance-7O.json');ck(ac['AcceptedCheckpoint']=='ENG-JEE-SUNDAY.3D.8C.7O' and ac['AcceptedReceiptSHA256']==OR and ac['AcceptedManifestSHA256']==OM and ac['AuthorizedNextCheckpoint']==CP,'acceptance binding')
 def ev(base,f):return load(base/'Evidence'/(f+'.json'))
 gp=root/G;hp=root/H;ip=root/I
 versions=idx(ev(op,'Version-Rights-Label-Recommendations-508'),'EvidenceID',508);academic=idx(ev(gp,'Academic-Evidence-508'),'EvidenceID',508)
 queue=idx(ev(op,'Lineage-Decision-Queue-342'),'LogicalQuestionID',342);hist=idx(ev(op,'Historical-Origin-Recommendations-251'),'LogicalQuestionID',251)
 claim=idx(ev(op,'Claim-Evidence-Consolidation-150'),'LogicalQuestionID',150);unknown=idx(ev(op,'Unknown-Origin-Carry-Forward-101'),'LogicalQuestionID',101)
 ck(set(claim).isdisjoint(unknown) and set(claim)|set(unknown)==set(hist),'historical partition');ck(set(versions)==set(academic),'version coverage')
 alloc=ev(op,'Assessment-Allocation-Impact-862');assess=idx(ev(op,'Assessment-Impact-31'),'AssessmentID',31)
 static=idx(ev(gp,'Assessment-Reconciliation-31'),'AssessmentID',31);aplan=idx(ev(hp,'Assessment-Approval-Gate-Plan-31'),'AssessmentID',31)
 ck(set(assess)==set(static)==set(aplan),'assessment IDs');ck(len(alloc)==len({(x['AssessmentID'],x['LogicalQuestionID']) for x in alloc})==862,'allocation coverage')
 for x in alloc:ck(x['AssessmentID'] in assess and x['LogicalQuestionID'] in queue and not any(x[k] for k in ('ExactPYQEligible','SelectionAuthorized','ReleaseEligible','CapacityCredit')),'allocation hold')
 ex=idx(ev(hp,'Exception-Disposition-Plan-51'),'ExceptionID',51);pairs=idx(ev(hp,'Objective-Pair-Review-8'),'PairID',8);clusters=idx(ev(hp,'Same-Concept-Cluster-Plan-31'),'ClusterID',31)
 scope=idx(ev(ip,'Scope-Exception-Recommendations-30'),'ExceptionID',30);ck(set(scope)<=set(ex),'scope IDs')
 mappings=idx(ev(ip,'Legacy-Chapter-Identity-Review-9'),'AssessmentID',9);special=idx(ev(hp,'Special-Mode-Recovery-4'),'AssessmentID',4)
 coverage=ev(ip,'Grand-Coverage-Scope-Review-2');ck(len(coverage)==2,'grand coverage')
 rg=idx(ev(hp,'Historical-Regression-Recovery-2'),'FailureID',2);ck(set(rg)==set(prior['HistoricalFailureIDs']),'regression IDs')
 residual=idx(ev(hp,'Conditional-Residual-Definitions-16'),'AssessmentID',16);risks=idx(ev(hp,'Conditional-Residual-Existing-Lineages-20'),'LogicalQuestionID',20)
 ck(sum(x['ConditionalDefinitionMemberships'] for x in risks.values())==33 and set(risks)<=set(queue),'nonunique residual memberships')
 byline=collections.defaultdict(list);byassess=collections.defaultdict(list)
 for a in alloc:byline[a['LogicalQuestionID']].append(a['AssessmentID']);byassess[a['AssessmentID']].append(a['LogicalQuestionID'])
 efor=collections.defaultdict(list);pfor=collections.defaultdict(list);cfor=collections.defaultdict(list)
 for k,x in ex.items():
  for p in x['EvidencePointers']:
   q=p['LogicalQuestionID'];l=queue[q];ck(p['OriginalEvidenceID']==l['OriginalEvidenceID'] and p['OriginalSHA256']==l['OriginalFingerprintSHA256'] and p['AlternateEvidenceID']==l['AlternateEvidenceID'] and p['AlternateSHA256']==l['AlternateFingerprintSHA256'],'exception pointer '+k)
  for q in x['AffectedLineages']:ck(q in queue,'exception lineage');efor[q].append(k)
 for k,x in pairs.items():
  for q in x['Lineages']:ck(q in queue,'pair lineage');pfor[q].append(k)
 for k,x in clusters.items():
  for q in x['HistoricalCluster']['QuestionIDs']:ck(q in queue,'cluster lineage');cfor[q].append(k)
 for k,x in scope.items():
  q=x['LogicalQuestionID'];ck(x['OriginalFingerprintSHA256']==queue[q]['OriginalFingerprintSHA256'] and x['AlternateFingerprintSHA256']==queue[q]['AlternateFingerprintSHA256'],'scope fingerprint '+k)
 vr=[];blind=[];keys=[];intake=[]
 for eid,v in sorted(versions.items()):
  a=academic[eid];q=v['LogicalQuestionID'];l=queue[q];rt=v['RecordType'];qu=a['Question']
  ck(a['FingerprintSHA256']==v['FingerprintSHA256'] and a['LogicalQuestionID']==q and a['RecordType']==rt and eid in (l['OriginalEvidenceID'],l['AlternateEvidenceID']),'version binding '+eid)
  ck(not any(v[k] for k in ('HistoricalClaimTransfers','ExactPYQLabelAuthorized','OriginalLabelAuthorized','RightsCleared','TeacherApproved','AcademicReleaseApproved','EligibilityAuthorized','CapacityCredit')) and v['StudentFacingLabelPolicyResult']=='WITHHELD_INTERNAL','version hold')
  pid='VP:'+eid;artifact={'Checkpoint':a['SourceCheckpoint'],'SourceFile':a['SourceFile'],'SourceRecordKey':a['SourceRecordKey'],'SourceReceiptSHA256':a['SourceReceiptSHA256']}
  origin=hist.get(q)
  vr.append({'PacketID':pid,'EvidenceID':eid,'LogicalQuestionID':q,'QuestionID':a['QuestionID'],'FingerprintSHA256':a['FingerprintSHA256'],'RecordType':rt,'SourceAuthority':artifact,'RecommendationClass':v['RecommendationClass'],'PriorProvenanceDisposition':a['ProvenanceDisposition'],'PriorRightsDisposition':a['RightsDisposition'],'HistoricalOriginRecommendation':origin['RecommendationClass'] if origin else None,'HistoricalClaimRecord':claim[q] if q in claim and rt=='HISTORICAL_ORIGINAL' else None,'UnknownOriginRecord':unknown[q] if q in unknown and rt=='HISTORICAL_ORIGINAL' else None,'RecommendedOriginRightsAction':v['RecommendedEvidenceAction'],'OriginRightsEvidenceChecklist':['Evidence-specific authoring/source trail and artifact hash','Exact official paper identity, language, code, session, item and authoritative key if exact PYQ asserted','Documented rights basis, permitted distribution, restrictions and expiry if applicable','Qualified independent reviewer and signed fingerprint-specific decision'],'ScopeEvidenceChecklist':['Exact applicable syllabus and unit/chapter/concept, target blueprint','Use accepted 2026 provisional authority until official applicable update verified','Resolve linked mapping/remap/boundary exceptions by separate decision'],'AcademicEvidenceChecklist':['Independent blind solve and written reasoning before access to controlled key reference','Verify key, explanation, difficulty, ambiguity and distractors; no approval by agreement alone','Review learning objective diversity and linked exceptions'],'AffectedAssessmentIDs':sorted(byline[q]),'LinkedExceptionIDs':sorted(efor[q]),'LinkedObjectivePairIDs':sorted(pfor[q]),'LinkedConceptClusterIDs':sorted(cfor[q]),'PriorVersionRightsLabelRecommendation':v,'OriginDecisionGranted':False,'RightsCleared':False,'ScopeDecisionGranted':False,'IndependentTeacherApproved':False,'AcademicReleaseApproved':False,'ExactPYQLabelAuthorized':False,'OriginalLabelAuthorized':False,'EligibilityAuthorized':False,'CapacityCredit':0})
  blind.append({'PacketID':pid,'EvidenceID':eid,'LogicalQuestionID':q,'FingerprintSHA256':a['FingerprintSHA256'],'RecordType':rt,'QuestionType':qu['QuestionType'],'QuestionPrompt':qu['Prompt'],'OrderedOptions':[{'Label':opt['Label'],'Text':opt['Text']} for opt in qu['Options']],'ReviewerProposedKey':None,'ReviewerIndependentSolution':None,'AmbiguityAndDistractorFindings':None,'ReviewerIdentity':None,'ReviewDate':None,'IndependentReviewComplete':False})
  keys.append({'PacketID':pid,'EvidenceID':eid,'LogicalQuestionID':q,'FingerprintSHA256':a['FingerprintSHA256'],'RecordedCorrectKeyLabels':[opt['Label'] for opt in qu['Options'] if opt['Correct']],'RecordedExplanation':qu['Explanation'],'RecordedConceptID':qu['ConceptID'],'RecordedChapterID':qu['ChapterID'],'RecordedDifficulty':qu['Difficulty'],'PriorReviewContext':a['ReviewContext'],'ReferenceOnlyNotNewApproval':True,'OpenOnlyAfterBlindResponseRecorded':True})
  intake.append({'PacketID':pid,'EvidenceID':eid,'LogicalQuestionID':q,'FingerprintSHA256':a['FingerprintSHA256'],'OriginDecision':{**blank('ORIGIN'),'OriginClassification':None,'ExactPaperIdentifier':None,'ExactQuestionLocator':None,'PaperArtifactSHA256':None,'KeyArtifactSHA256':None},'RightsDecision':{**blank('RIGHTS'),'RightsBasis':None,'PermittedUse':None,'Restrictions':None,'ExpiryOrNoExpiryBasis':None},'ScopeDecision':{**blank('SCOPE'),'SyllabusAuthorityArtifactSHA256':None,'UnitChapterConcept':None,'DefinitionIDs':None},'IndependentAcademicDecision':{**blank('INDEPENDENT_ACADEMIC'),'BlindSolutionArtifactSHA256':None,'IndependentAnswerKey':None,'IndependentReasoning':None,'ExceptionDispositionRecordIDs':None},'NoSelectionOrActivation':True,'CapacityCredit':0})
 ck(len(vr)==len(blind)==len(keys)==len(intake)==508,'packet count')
 ck(all(all(set(t)=={'Label','Text'} for t in x['OrderedOptions']) and x['ReviewerProposedKey'] is None and not x['IndependentReviewComplete'] for x in blind),'blind options')
 lineage=[]
 for q,l in sorted(queue.items(),key=lambda kv:kv[1]['PriorQueueRank']):
  eids=[l['OriginalEvidenceID']]+([l['AlternateEvidenceID']] if l['AlternateEvidenceID'] else [])
  ck(all(eid in versions and versions[eid]['LogicalQuestionID']==q for eid in eids),'lineage binding');ck(sorted(byline[q])==sorted(l['AffectedAssessmentIDs']),'lineage allocation')
  lineage.append({'LineagePacketID':'LP:'+q,'LogicalQuestionID':q,'PriorQueueRank':l['PriorQueueRank'],'OriginGroup':l['OriginGroup'],'RecommendationClass':l['RecommendationClass'],'VersionPacketIDs':['VP:'+eid for eid in eids],'EvidenceFingerprints':{eid:versions[eid]['FingerprintSHA256'] for eid in eids},'AffectedAssessmentIDs':sorted(byline[q]),'LinkedExceptionIDs':sorted(efor[q]),'LinkedObjectivePairIDs':sorted(pfor[q]),'LinkedConceptClusterIDs':sorted(cfor[q]),'ConditionalResidualRisk':q in risks,'DirectDeficitDefinitionIDs':l['PriorQueueRecord']['DirectDeficitDefinitionIDs'],'PYQSprintPlanningPool':l['PriorQueueRecord']['InExactPYQSprintPlanningPool'],'ReviewSequence':['Separate version origin, rights, scope and independent academic decisions','Resolve linked exceptions and objective diversity','At most one approved version per lineage; no automatic selection, replacement or release'],'SelectionIntake':{**blank('LINEAGE_SELECTION'),'SelectedEvidenceID':None,'SelectedFingerprintSHA256':None,'VersionDecisionArtifactSHA256s':None,'ExceptionDecisionArtifactSHA256s':None},'PriorQueueRecord':l,'SelectedEvidenceID':None,'ReleaseEligible':False,'CapacityCredit':0})
 ck(len(lineage)==342 and len({p for x in lineage for p in x['VersionPacketIDs']})==508 and sum(len(x['VersionPacketIDs']) for x in lineage)==508,'lineage coverage')
 exceptions=[{'ReviewPacketID':'EXR:'+k,'ExceptionID':k,'AffectedLineages':x['AffectedLineages'],'VersionPacketIDs':['VP:'+eid for p in x['EvidencePointers'] for eid in [p['OriginalEvidenceID'],p['AlternateEvidenceID']] if eid],'PriorExceptionPlan':x,'PriorScopeRecommendation':scope.get(k),'DecisionIntake':blank('EXCEPTION_DISPOSITION'),'HistoricalDispositionChanged':False,'EligibilityAuthorized':False,'CapacityCredit':0} for k,x in sorted(ex.items())]
 diversity=[{'ReviewPacketID':'DR:'+k,'ReviewType':'OBJECTIVE_PAIR','Lineages':x['Lineages'],'PriorDiversityPlan':x,'DecisionIntake':blank('DIVERSITY_REVIEW'),'ExclusionAuthorized':False,'CapacityCredit':0} for k,x in sorted(pairs.items())]+[{'ReviewPacketID':'DR:'+k,'ReviewType':'SAME_CONCEPT_CLUSTER','Lineages':x['HistoricalCluster']['QuestionIDs'],'PriorDiversityPlan':x,'DecisionIntake':blank('DIVERSITY_REVIEW'),'ExclusionAuthorized':False,'CapacityCredit':0} for k,x in sorted(clusters.items())]
 assessments=[]
 for aid,a in sorted(assess.items()):
  st=static[aid];pl=aplan[aid];qids=sorted(byassess[aid]);n=int(st['CurrentTechnicalShortfallStillOpenNoCredit'] or 0);res=int(st['ConditionalConservativeShortfallNotApproved'] or 0);pyq=int(a['PriorAssessmentImpact']['PYQSprintConditionalReleaseGap'] or 0)
  ck(len(qids)==a['AllocationMemberships'] and int(st['Requested'])==int(a['RequestedCountUnchanged'])==pl['Requested'],'assessment binding '+aid)
  ck(set(pl['AllLinkedExceptionIDs'])<=set(ex) and set(pl['AllLinkedClusterIDs'])<=set(clusters),'assessment links')
  gcover=[x for x in coverage if x['AssessmentID']==aid];reasons=[]
  if n:reasons.append('OPEN_BASELINE_TECHNICAL_SHORTFALL')
  if pyq:reasons.append('DISTINCT_EXACT_PYQ_RELEASE_GAP_NOT_CAPACITY')
  if res:reasons.append('CONSERVATIVE_RESIDUAL_MEMBERSHIPS_NOT_UNIQUE')
  if aid in mappings:reasons.append('LEGACY_MAPPING_HOLD')
  if aid in special:reasons.append('SPECIAL_MODE_HOLD')
  if gcover:reasons.append('GRAND_COVERAGE_SCOPE_HOLD')
  if 'ROUTE' in st['RefinedDisposition']:reasons.append('ROUTE_HOLD')
  tier='P1' if n or pyq else 'P2' if reasons or pl['AllLinkedExceptionIDs'] else 'P3'
  assessments.append({'AssessmentID':aid,'ProposedExecutionPriority':tier,'RequestedCountUnchanged':a['RequestedCountUnchanged'],'StaticExam':a['StaticExam'],'Subject':a['Subject'],'AllocationMemberships':len(qids),'CurrentOpenTechnicalShortfall':n,'ConditionalConservativeResidualNotUnique':st['ConditionalConservativeShortfallNotApproved'],'ConditionalResidualNumericForPlanningSumOnly':res,'ExactPYQReleaseGapNotCapacity':pyq,'PriorityReasons':reasons,'LineagePacketIDs':['LP:'+q for q in qids],'LinkedExceptionIDs':pl['AllLinkedExceptionIDs'],'LinkedConceptClusterIDs':pl['AllLinkedClusterIDs'],'RequiredGateIDs':['G01','G02','G03','G04','G05','G06','G07','G08','G09'],'PriorAssessmentImpact':a,'PriorAssessmentApprovalGatePlan':pl,'LegacyMappingHold':mappings.get(aid),'SpecialModeHold':special.get(aid),'GrandCoverageHolds':gcover,'PriorConditionalResidualDefinition':residual.get(aid),'ReleaseDecisionIntake':blank('ASSESSMENT_RELEASE'),'EffectiveReleaseEligibleCount':0,'RequestedCountChanged':False,'Activated':False,'CapacityCredit':0})
 assessments.sort(key=lambda x:(x['ProposedExecutionPriority'],-x['CurrentOpenTechnicalShortfall'],-x['ExactPYQReleaseGapNotCapacity'],-x['ConditionalResidualNumericForPlanningSumOnly'],x['AssessmentID']))
 for rank,x in enumerate(assessments,1):x['ProposedExecutionRank']=rank
 ck(sum(x['CurrentOpenTechnicalShortfall'] for x in assessments)==91 and sum(x['ConditionalResidualNumericForPlanningSumOnly'] for x in assessments)==33 and sum(x['ExactPYQReleaseGapNotCapacity'] for x in assessments)==20,'distinct gap arithmetic')
 ck(sum(x['AllocationMemberships'] for x in assessments)==862,'assessment allocation')
 priorg=idx(ev(op,'Approval-Gates-Carried-9'),'GateID',9);gates=[];visited=set()
 work={
 'G01':('Record explicit authorized scope, authority hashes and preservation constraints; no implementation.',['Signed scope and authority record']),
 'G02':('Review 30 scope recommendations, nine mapping holds and two grand coverage issues. Verify updated official syllabus if published before release.',['Scope decisions for exact version and definition IDs','Applicable official syllabus archive/hash']),
 'G03':('Complete 508 separate origin/rights reviews; 150 claimed and 101 unknown originals. Exact-PYQ labels withheld until authenticated.',['Signed origin and rights decisions with supporting artifacts','Exact primary paper/item/key where applicable']),
 'G04':('Blind solve before key reference access; assess item quality and resolve 51 exceptions, eight pairs and 31 concept clusters.',['Independent signed academic decisions','Exception/diversity dispositions']),
 'G05':('Select at most one approved version per lineage after G02-G04. Recompute pools for 31 definitions, actual unique additional deficit only after decision.',['Signed selection/capacity ledger','Separate further authoring authority if needed']),
 'G06':('Plan isolated mapping probes for nine legacy IDs, four special modes, two grand chapters; preserve exam routes/counts.',['Approved mapping/route probe and reproducible results']),
 'G07':('Disposable candidate only after separate authorization. Investigate both exact historical failures; no assertion waiver or assessment activation to pass.',['Authorized source deltas, rollback plan','Fresh targeted native/host evidence']),
 'G08':('Fresh full regression and end-to-end isolation after authorized changes; investigate failures, no silent skip.',['Fresh required regression results; zero failures; explicit isolation evidence']),
 'G09':('Review prior gate closure evidence and signed release decision; no implicit activation/promotion.',['Signed scoped release and promotion record'])}
 for gid,x in sorted(priorg.items()):
  p=x['PriorGateRecord'];ck(set(p['DependsOn'])<=visited and not x['GateClosed'] and not x['DecisionGranted'],'gate dependency '+gid);visited.add(gid)
  action,need=work[gid];gates.append({'GateID':gid,'GateName':p['Gate'],'PrerequisiteGateIDs':p['DependsOn'],'PriorGateRecord':x,'ProposedAccountableRole':p['AccountableRoleProposed'],'ExecutionAction':action,'EvidenceToSubmit':need,'GateClosureEvidenceRequired':p['ClosureEvidence'],'ClosureDecisionIntake':blank('GATE_CLOSURE'),'ExecutionReadiness':'AWAIT_SEPARATE_AUTHORIZATION_OR_REVIEWER_EVIDENCE' if not p['DependsOn'] else 'BLOCKED_BY_OPEN_PREREQUISITES','GateClosed':False,'DecisionGranted':False})
 engineering={'LegacyMappingReview9':list(mappings.values()),'SpecialModeRecovery4':list(special.values()),'GrandCoverageScope2':coverage,'ConditionalResidualDefinitions16':list(residual.values()),'ConditionalResidualExistingLineages20':list(risks.values()),'HistoricalRegressionFailures2':list(rg.values()),'OfficialSyllabusAuthority':ev(ip,'Official-Syllabus-Authority'),'IsolationRequirements':{'JeeSundaySubjects':prior['JeeSundayStaticSubjects'],'JeeSundayContractSHA256':prior['JeeSundayPaperContractSHA256'],'FreshE2EIsolationExecuted':False,'NoBiologyInJeeSunday':True,'NoNewAssessmentActivation':True,'NoHistoricalAssertionWaiver':True},'ExecutionAuthorized':False,'ProbesExecuted':False,'FreshRegressionExecuted':False}
 out.mkdir(parents=True,exist_ok=False)
 for name,rows in [('Version-Reviewer-Packets-508',vr),('Blind-Academic-Review-508',blind),('Controlled-Key-Reference-508',keys),('Lineage-Decision-Packets-342',lineage),('Exception-Review-Packets-51',exceptions),('Diversity-Review-Packets-39',diversity),('Assessment-Execution-Priority-31',assessments),('Approval-Gate-Execution-Plan-9',gates)]:both(out,name,rows)
 dump(out/'Fingerprint-Decision-Intake-508.json',intake);dump(out/'Engineering-Recovery-Planning.json',engineering)
 dump(out/'Reviewer-Intake-Protocol.json',{'Purpose':'Blank forms and review packets, not approvals. Copy blank forms into separate authorized review workspace; freeze checkpoint bytes. Send only the blind worksheet to the independent solver initially; separate key reference access is procedural, not encrypted or technically enforced.','DecisionVocabulary':['APPROVE','REJECT','REVISE','HOLD'],'RequiredBindings':['PacketID','EvidenceID','LogicalQuestionID','FingerprintSHA256','DecisionType','ReviewerIdentity','ReviewerRole','QualificationOrAuthorityEvidence','DecisionDate','Decision','Reason','SupportingArtifactSHA256','SignedDecisionArtifactSHA256'],'Rules':['Every approval requires exact fingerprint, independently attributable signed artifact, and separate authority/signature/byte verification. Empty fields are not decisions.','Origin, rights, scope, academic, selection and release are separate; missing, expired, rejected or mismatched evidence stays held.','No historical claim/key/rights transfer to alternate. Unknown origin is not original authorship.','No AI desk review or technical checkpoint impersonates independent reviewer.','One version per lineage; replacement adds no unique capacity.','No scope map, assertion waiver, assessment count or production change without separate authorized checkpoint.'],'SubmissionLifecycle':['Reviewer submits signed record plus hashed supporting evidence in authorized workspace','Custodian verifies identity, authority, signature, artifact bytes and fingerprint binding','Independent academic lead resolves exceptions; selection after G02/G03/G04','CTO authorizes isolated engineering, then fresh regression and separate release'],'CurrentApprovalRecordsPopulated':0,'ReviewerAssignmentsMade':0,'GateClosuresGranted':0})
 for n in INPUTS:manifest(root,n,copy)
 keep=['HistoricalClaimRowsConsolidated','HistoricalOriginRecommendations','OriginUnknownRowsCarried','VersionTypeCounts','HistoricalExistingAlternates','HistoricalWithoutAlternate','HistoricalUnclaimedOriginRows','VersionRightsLabelRows','LogicalLineageQueueRows','AssessmentDefinitions','AllocationRows','RequestedQuestionCountsPreserved','PYQSprintRequested','PYQSprintExactApproved','PYQSprintConditionalReleaseGapNotTechnicalCapacity','CurrentVersionsWithLabelWithheld','ActualOriginDeterminationsGranted','HistoricalClaimAttributionChanged','HistoricalExceptionRows','PriorConditionalConservativeResidualNotUnique','MinimumTechnicalShortfallStillOpen','AdditionalUniqueDraftRequirementDetermined','NewDraftsAuthored','NewCapacityCredited','AuthenticatedExactPYQ','RightsClearances','IndependentTeacherApprovals','AcademicReleaseApprovals','ApprovalGatesClosed','ApprovalGatesCarried','EligibilityAuthorized','Activated','TrackedCandidateFilesBeforeAndAfter','TrackedCandidateMismatches','JeeSundayStaticSubjects','JeeSundayPaperContractSHA256','NewDraftsAssignedToJeeSunday','FreshJeeEndToEndIsolationTestExecuted','ProvisionalSyllabus2026For2027','TargetedNativeAccepted','HostAccepted','ComprehensivePassed','ComprehensiveExpected','HistoricalFailureIDs','HistoricalFailuresResolved','HistoricalFailuresWaived','FreshRegressionExecuted','ComprehensiveRegressionAccepted','RuntimeSourceModified','ProductionDatabaseModified','AssessmentCountChanged','ProductionPromotion']
 summary={'Checkpoint':CP,'Status':'REVIEWER_DECISION_PACKETS_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','PriorAcceptedReceiptSHA256':OR,'PriorManifestSHA256':OM,'OwnerVerificationRequired':True,'PriorAuthorityChainCountExpectedOnOwnerVerification':prior['AcceptedAuthoritiesVerified']+1,'PriorArtifactCountExpectedOnOwnerVerification':prior['PriorArtifactHashesVerified']+23,'Prior7OEvidenceFilesRequiredForOwnerRegeneration':18,'DirectInputManifestPins':{n:h for n,(h,c) in INPUTS.items()},'DirectInputArtifactHashesVerified':sum(c for h,c in INPUTS.values()),'VersionReviewerPackets':len(vr),'BlindAcademicWorksheets':len(blind),'ControlledKeyReferences':len(keys),'BlankFingerprintDecisionIntakes':len(intake),'BlankVersionDecisionSections':len(intake)*4,'LineageDecisionPackets':len(lineage),'ExceptionReviewPackets':len(exceptions),'ScopeRecommendationsLinked':len(scope),'ObjectivePairReviewPackets':len(pairs),'SameConceptClusterReviewPackets':len(clusters),'DiversityReviewPackets':len(diversity),'AssessmentExecutionPlans':len(assessments),'AssessmentPriorityCounts':dict(sorted(collections.Counter(x['ProposedExecutionPriority'] for x in assessments).items())),'AssessmentPlanTechnicalDeficitDefinitions':sum(x['CurrentOpenTechnicalShortfall']>0 for x in assessments),'AssessmentPlanConditionalResidualDefinitions':sum(x['ConditionalResidualNumericForPlanningSumOnly']>0 for x in assessments),'LegacyMappingHolds':len(mappings),'SpecialModeHolds':len(special),'GrandCoverageHolds':len(coverage),'ConditionalResidualExistingRiskLineages':len(risks),'GateExecutionPlans':len(gates),'GatePrerequisiteEdges':sum(len(x['PrerequisiteGateIDs']) for x in gates),'ReviewerAssignmentsMade':0,'DecisionFormsPopulated':0,'IndependentSemanticReviewsPerformed':0,'NewExternalSourcesArchived':0,'NewItemComparisonsPerformed':0,'PublisherDigitalSignatureValidated':False,'SemanticComparisonsIndependentlyReperformed':False,**{k:prior[k] for k in keep},'Limits':'Readiness and blank evidence packets only. Blind review procedural, no actual independent review, assigned signer or decision. Prior keys/explanations reference only. Priority is proposed, not eligibility. No fresh scope search, source/rights determination, authoring, selection, engineering probe, regression or release. Copy preparation validates four accepted manifests; owner must verify installed receipt and recursively regenerate prior evidence before accepting 7P.'}
 dump(out/'Verification-Summary.json',summary);print(json.dumps(summary,ensure_ascii=False))
if __name__=='__main__':
 ap=argparse.ArgumentParser();ap.add_argument('--official',required=True,type=Path);ap.add_argument('--kit',required=True,type=Path);ap.add_argument('--out',required=True,type=Path);ap.add_argument('--prepare-copy',action='store_true',help='Offline preparation only; never makes owner receipt');a=ap.parse_args();plan(a.official,a.kit,a.out,a.prepare_copy)
