import argparse,collections,csv,hashlib,json,re,subprocess,sys,tempfile
from pathlib import Path
CP='ENG-JEE-SUNDAY.3D.8C.7O'
N='ENG-JEE-SUNDAY-3D8C7N-20261224-113557-a45671a0'
NR='349A1559FA92F6053FD2ED09F7F05AF18C58649FCDEF03AF187CDCAEE4A1BECB'
NM='508BEBE243DC6D7C08C048EF234D246D845AAA82DC88A6AD5AE8B2E344464EEE'
K='ENG-JEE-SUNDAY-3D8C7K-20261223-182633-91d9c131'
G='ENG-JEE-SUNDAY-3D8C7G-20261223-122034-c080002e'
def ck(v,m):
 if not v:raise ValueError(m)
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest().upper()
def load(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def dump(p,x):p.write_text(json.dumps(x,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def both(out,name,rows):
 dump(out/(name+'.json'),rows)
 with (out/(name+'.csv')).open('w',encoding='utf-8-sig',newline='') as f:
  w=csv.DictWriter(f,fieldnames=list(rows[0]));w.writeheader()
  for r in rows:w.writerow({k:json.dumps(v,ensure_ascii=False,separators=(',',':')) if isinstance(v,(list,dict)) else v for k,v in r.items()})
def indexed(rows,key,count):
 d={x[key]:x for x in rows};ck(len(rows)==len(d)==count,key+' cardinality');return d
def auth(p):
 rn='PREPVIA-3D8C7N-Receipt-'+N+'.json';mp=p/'Artifact-Inventory-SHA256.csv'
 ck(sha(p/rn)==NR and sha(mp)==NM,'7N authority hashes')
 with mp.open(encoding='utf-8-sig',newline='') as f:rs=list(csv.DictReader(f))
 ids={x['RelativePath'] for x in rs};ck(len(rs)==len(ids)==28 and {f.relative_to(p).as_posix() for f in p.rglob('*') if f.is_file()}==ids|{rn,mp.name},'7N file coverage')
 for z in rs:
  rel=z['RelativePath'];ck(rel and not re.search(r'(^/|(^|/)\.\.?(/|$)|\\|:)',rel),'unsafe path')
  f=p/rel;ck(f.is_file() and f.stat().st_size==int(z['Bytes']) and sha(f)==z['SHA256'],'7N mismatch '+rel)
 rec=load(p/rn);s=p/'Evidence/Verification-Summary.json'
 ck(rec['Status']=='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE' and rec['GenerationExitCode']==0 and rec['ManifestSHA256']==NM and rec['ManifestFiles']==28 and rec['SummarySHA256']==sha(s),'7N receipt')
 return load(s),rs
def plan(root,kit,out):
 np=root/N;prior,rs=auth(np)
 with tempfile.TemporaryDirectory(prefix='PREPVIA-7O-prior-',dir=out.parent) as td:
  po=Path(td)/'Evidence'
  proc=subprocess.run([sys.executable,str(np/'Build-7N-UnconfirmedRecovery.py'),'--official',str(root),'--kit',str(np),'--out',str(po)],capture_output=True,text=True,encoding='utf-8',errors='replace')
  ck(proc.returncode==0,'7N regeneration '+proc.stderr[-4000:])
  expected=[x for x in rs if x['RelativePath'].startswith('Evidence/')]
  ck(len(expected)==19 and len(list(po.rglob('*.*')))==19,'7N evidence count')
  for z in expected:
   p=po/z['RelativePath'][9:];ck(p.stat().st_size==int(z['Bytes']) and sha(p)==z['SHA256'],'7N regeneration '+z['RelativePath'])
 ac=load(kit/'CTO-Acceptance-7N.json')
 ck(ac['AcceptedCheckpoint']=='ENG-JEE-SUNDAY.3D.8C.7N' and ac['AcceptedReceiptSHA256']==NR and ac['AcceptedManifestSHA256']==NM and ac['AuthorizedNextCheckpoint']==CP,'acceptance binding')
 def ev(base,f):return load(base/'Evidence'/(f+'.json'))
 gp=root/G;kp=root/K
 claims=indexed(ev(np,'Historical-Claim-Carry-Forward-150'),'LogicalQuestionID',150)
 unknown=indexed(ev(kp,'Unknown-Origin-Disposition-101'),'LogicalQuestionID',101)
 versions=indexed(ev(kp,'Version-Rights-Label-Control-508'),'EvidenceID',508)
 academic=indexed(ev(gp,'Academic-Evidence-508'),'EvidenceID',508)
 lines=indexed(ev(kp,'Lineage-Recovery-Queue-342'),'LogicalQuestionID',342)
 origin={x['LogicalQuestionID']:x for x in academic.values() if x['RecordType']=='HISTORICAL_ORIGINAL'}
 ck(len(origin)==251 and set(claims).isdisjoint(unknown) and set(claims)|set(unknown)==set(origin),'historical partition')
 ck(set(versions)==set(academic),'version coverage')
 ck(collections.Counter(x['PriorityTier'] for x in claims.values())=={'P1':28,'P2':50,'P3':72},'claim tiers')
 ck(collections.Counter(x['RecordType'] for x in academic.values())=={'HISTORICAL_ORIGINAL':251,'CORRECTION_DRAFT':166,'NEW_ORIGINAL_DRAFT':91},'version types')
 for eid,v in versions.items():
  a=academic[eid];ck(v['FingerprintSHA256']==a['FingerprintSHA256'] and v['LogicalQuestionID']==a['LogicalQuestionID'] and v['RecordType']==a['RecordType'],'version binding '+eid)
  ck(not any(v[x] for x in ('HistoricalClaimTransfers','ExactPYQLabelAuthorized','OriginalLabelAuthorized','RightsCleared','TeacherApproved','AcademicReleaseApproved','EligibilityAuthorized','CapacityCredit')) and v['StudentFacingLabelPolicyResult']=='WITHHELD_INTERNAL','prior hold '+eid)
 alloc=ev(kp,'Assessment-Allocation-Governance-862');impacts=indexed(ev(kp,'Assessment-Rights-Label-Impact-31'),'AssessmentID',31)
 ck(len(alloc)==len({(x['AssessmentID'],x['LogicalQuestionID']) for x in alloc})==862,'allocation cardinality')
 ck(all(x['AssessmentID'] in impacts and x['LogicalQuestionID'] in lines and not any(x[k] for k in ['ExactPYQEligible','SelectionAuthorized','CapacityCredit','ReleaseEligible']) for x in alloc),'allocation hold')
 byline=collections.defaultdict(list)
 for z in alloc:byline[z['LogicalQuestionID']].append(z['AssessmentID'])
 # These are mutually exclusive *recommendation classes*, not origin determinations.
 route={
 'CHECKED_RECORDED_LOCATOR_MISMATCH_HOLD':('Resolve recorded paper code, language, session and item with primary source. Independent reviewer must reconcile mismatch; retain disputed attribution internally.','Pursue specific variant/locator; if unresolved preserve hold.'),
 'UNBOUND_VARIANT_SAMPLE_MISMATCH_HOLD':('Recover missing code/edition and matching item before evaluating sampled mismatch; no all-variant inference.','Obtain exact variant rather than transferring sample key.'),
 'RELATED_ITEM_NONEXACT_HOLD':('Recover exact claimed item or independently document nonexact source relationship; do not elevate related lead or transfer keys.','Compare exact stem and ordered options, confirm source and rights.'),
 'RECORDED_LOCATOR_KEY_ONLY_HOLD':('Recover matching official booklet and exact item; code/number key entry alone cannot identify the item.','Bind official booklet, session, code, language, number and key.'),
 'ALTERNATE_LOCATOR_KEY_ONLY_HOLD':('Recover official item at secondary alternate locator and reconcile recorded versus alternate attribution; no correction without decision.','Do not transfer alternate key or change historical reference.'),
 'EXAM_SESSION_ONLY_HOLD':('Recover official question identifier and exact paper item for recorded date/shift; session page is not item evidence.','Preserve provisional/final key distinction; recover exact question ID.'),
 'NO_BOUNDED_ITEM_OR_KEY_EVIDENCE_HOLD':('Recover exact primary source/item or owner authoring/source trail. Prior secondary and source pursuit records remain preserved.','Target recorded locator or conflict; no broad repeat search or inferred attribution.'),
 'NO_RECORDED_CLAIM_UNKNOWN_ORIGIN_HOLD':('Recover creation/source trail and fingerprint-specific origin/rights decision. Absence of claim does not prove original authorship.','Preserve unknown status; if unresolved consider separate authorized independent replacement.')}
 hist=[];details=[];flags_count=collections.Counter()
 for q in sorted(origin):
  o=origin[q];l=lines[q];ck(l['OriginalEvidenceID']==o['EvidenceID'] and l['OriginalFingerprintSHA256']==o['FingerprintSHA256'],'lineage binding '+q)
  alt=l['AlternateEvidenceID'];ck((alt is None and l['AlternateFingerprintSHA256'] is None) or (alt in academic and academic[alt]['LogicalQuestionID']==q and academic[alt]['FingerprintSHA256']==l['AlternateFingerprintSHA256']),'alternate binding '+q)
  ids=sorted(byline[q]);ck(ids==sorted(l['AffectedAssessmentIDs']),'assessment memberships '+q)
  flags={k:False for k in ['RecordedLocatorMismatch','UnboundVariantMismatch','RelatedNonexact','RecordedKeyOnly','AlternateKeyOnly','ExamSessionOnly']}
  if q in claims:
   n=claims[q];m=n['Prior7MClaimRecord'];p=m['Prior7LClaimRecord'];d=p['PriorClaimDisposition'];h=d['HistoricalClaimRecord']
   for x in (n,m,p,d,h):
    ck(x['LogicalQuestionID']==q and x['FingerprintSHA256']==o['FingerprintSHA256'],'claim history binding '+q)
   for x in (n,m,p):ck(x['ClaimHistoryPreserved'] and not any(x[k] for k in ['AttributionChanged','ExactPYQAuthenticated','OriginDecisionGranted','RightsCleared','PYQLabelAuthorized','EligibilityAuthorized','CapacityCredit']),'claim status '+q)
   direct=p['NewDirectEvidence'];pa=p['AlternateEvidence'];nv=n['VisualEvidence']
   flags['RecordedLocatorMismatch']=d['Prior7JFinding']=='RECORDED_LOCATOR_MISMATCH_IN_CHECKED_VARIANT' or bool(direct and direct['Finding']=='RECORDED_LOCATOR_MISMATCH_IN_CHECKED_BILINGUAL_VARIANT')
   flags['UnboundVariantMismatch']=any(x['Finding']=='UNBOUND_SAME_NUMBER_VARIANT_MISMATCH' for x in nv)
   flags['RelatedNonexact']=bool(d['RelatedAlternateLead'] or any(x['Finding']=='RELATED_ALTERNATE_NOT_EXACT' for x in pa) or m['RelatedBookletEvidence'] or any(x['Finding'] in ('RELATED_NOT_EXACT','CROSS_YEAR_RELATED_NOT_EXACT') for x in nv))
   flags['RecordedKeyOnly']=bool((direct and direct['Finding']=='RECORDED_LOCATOR_FINAL_KEY_ENTRY_ONLY') or m['RecordedLocatorKeyOnlyEvidence'] or n['RecordedLocatorKeyOnlyEvidence'])
   flags['AlternateKeyOnly']=bool(any(x['Finding']=='SECONDARY_ALTERNATE_LEAD_KEY_ENTRY_ONLY' for x in pa) or m['AlternateKeyOnlyEvidence'])
   flags['ExamSessionOnly']=bool(n['JeeSessionKeyEvidence'])
   classes=['CHECKED_RECORDED_LOCATOR_MISMATCH_HOLD','UNBOUND_VARIANT_SAMPLE_MISMATCH_HOLD','RELATED_ITEM_NONEXACT_HOLD','RECORDED_LOCATOR_KEY_ONLY_HOLD','ALTERNATE_LOCATOR_KEY_ONLY_HOLD','EXAM_SESSION_ONLY_HOLD']
   cls=next((c for c,f in zip(classes,flags.values()) if f),'NO_BOUNDED_ITEM_OR_KEY_EVIDENCE_HOLD')
   tier=n['PriorityTier'];recorded_exam=d['RecordedExam'];year=d['RecordedYear'];ref=d['RecordedReference'];prov=h['HistoricalProvenance']
   prior_findings={'7J':d['Prior7JFinding'],'7L':p['NewFinding'],'7M':m['NewFinding'],'7N':n['NewFinding']}
   details.append({'LogicalQuestionID':q,'EvidenceID':o['EvidenceID'],'FingerprintSHA256':o['FingerprintSHA256'],'PriorityTier':tier,'RecommendationClass':cls,'EvidenceFlags':flags,'PriorRecoveryRecord':n,'OriginDecisionGranted':False,'ClaimAttributionChanged':False})
  else:
   u=unknown[q];ck(u['EvidenceID']==o['EvidenceID'] and u['FingerprintSHA256']==o['FingerprintSHA256'] and not any(u[x] for x in ('OriginDeterminationGranted','RightsCleared','EligibilityAuthorized','CapacityCredit')),'unknown binding '+q)
   cls='NO_RECORDED_CLAIM_UNKNOWN_ORIGIN_HOLD';tier=u['PriorityTierProposed'];recorded_exam=year=ref=None;prov=u['PriorOriginStatus'];prior_findings={}
  flags_count.update(k for k,v in flags.items() if v)
  hist.append({'LogicalQuestionID':q,'EvidenceID':o['EvidenceID'],'FingerprintSHA256':o['FingerprintSHA256'],'RecordedClaimExists':q in claims,'RecordedExam':recorded_exam,'RecordedYear':year,'RecordedReference':ref,'PriorProvenanceDisposition':prov,'RecoveryPriority':tier,'PriorStageFindings':prior_findings,'EvidenceFlags':flags,'RecommendationClass':cls,'RecommendedEvidenceAction':route[cls][0],'TargetedNextAction':route[cls][1],'PriorRecoveryRoute':l['RecoveryRouteProposed'],'PriorDisposition':l['PriorDisposition'],'ExistingAlternateEvidenceID':alt,'ExistingAlternateFingerprintSHA256':l['AlternateFingerprintSHA256'],'FallbackRecommendation':'REVIEW_EXISTING_ALTERNATE_IN_SAME_LINEAGE_NO_AUTOMATIC_SELECTION' if alt else 'NO_EXISTING_ALTERNATE_HOLD_OR_REQUEST_SEPARATE_REPLACEMENT_AUTHORITY','AffectedAssessmentIDs':ids,'RecordedHistoricalClaimPreserved':q in claims,'OriginDecisionGranted':False,'RightsCleared':False,'ExactPYQAuthenticated':False,'PYQLabelAuthorized':False,'OriginalLabelAuthorized':False,'ReplacementAuthorized':False,'EligibilityAuthorized':False,'CapacityCredit':0})
 histidx=indexed(hist,'LogicalQuestionID',251)
 # Carry source-specific provenance, rights and release restrictions for every version independently.
 versionrows=[]
 for eid,v in sorted(versions.items()):
  a=academic[eid];q=v['LogicalQuestionID'];rt=v['RecordType'];base=histidx.get(q)
  if rt=='HISTORICAL_ORIGINAL':c=base['RecommendationClass'];action=base['RecommendedEvidenceAction']
  elif rt=='CORRECTION_DRAFT':
   ck(base is not None and base['ExistingAlternateEvidenceID']==eid,'correction mapping')
   c='CORRECTION_VERSION_SEPARATE_ORIGIN_RIGHTS_REVIEW_NO_PYQ_TRANSFER';action='Review exact alternate fingerprint independently, document origin and rights; no historical PYQ attribution or key transfer. One version per lineage only after approval.'
  else:
   ck(base is None,'new draft lineage')
   c='NEW_AI_ASSISTED_DRAFT_AUTHORING_TRAIL_HOLD';action='Retain documented PREPVIA authoring trail; obtain fingerprint-specific owner origin/rights decision and independent academic review. No PYQ/approved original label or capacity credit.'
  versionrows.append({'EvidenceID':eid,'LogicalQuestionID':q,'QuestionID':v['QuestionID'],'FingerprintSHA256':v['FingerprintSHA256'],'RecordType':rt,'RecommendationClass':c,'HistoricalLineageRecommendation':base['RecommendationClass'] if base else None,'RecommendedEvidenceAction':action,'PriorVersionRightsLabelRecord':v,'ProvenanceDispositionPreserved':a['ProvenanceDisposition'],'RightsDispositionPreserved':a['RightsDisposition'],'HistoricalClaimTransfers':False,'OriginDecisionStatus':'PENDING_NOT_GRANTED','RightsDecisionStatus':'PENDING_NOT_GRANTED','StudentFacingLabelPolicyResult':'WITHHELD_INTERNAL','ExactPYQLabelAuthorized':False,'OriginalLabelAuthorized':False,'RightsCleared':False,'TeacherApproved':False,'AcademicReleaseApproved':False,'EligibilityAuthorized':False,'CapacityCredit':0})
 vc=indexed(versionrows,'EvidenceID',508)
 queue=[]
 for q,l in sorted(lines.items(),key=lambda kv:kv[1]['ProposedQueueRank']):
  base=histidx.get(q);eid=l['OriginalEvidenceID'];ck(eid in vc and vc[eid]['FingerprintSHA256']==l['OriginalFingerprintSHA256'],'queue binding '+q)
  ck(not any(l[x] for x in ('SelectedEvidenceID','ReplacementAuthorized','NewQuestionAuthored','CapacityCredit','ReleaseEligible')),'queue hold')
  queue.append({'LogicalQuestionID':q,'PriorQueueRank':l['ProposedQueueRank'],'OriginGroup':l['OriginGroup'],'RecommendationClass':base['RecommendationClass'] if base else vc[eid]['RecommendationClass'],'OriginalEvidenceID':eid,'OriginalFingerprintSHA256':l['OriginalFingerprintSHA256'],'AlternateEvidenceID':l['AlternateEvidenceID'],'AlternateFingerprintSHA256':l['AlternateFingerprintSHA256'],'AffectedAssessmentIDs':sorted(byline[q]),'PriorQueueRecord':l,'ReviewEvidenceNeeded':'Fingerprint-specific provenance/rights decision; independent teacher review; explicit selection, scope, eligibility and release decisions.','SelectedEvidenceID':None,'ReplacementAuthorized':False,'ReleaseEligible':False,'CapacityCredit':0})
 qidx=indexed(queue,'LogicalQuestionID',342)
 allocation=[]
 for a in alloc:
  q=a['LogicalQuestionID'];allocation.append({'AssessmentID':a['AssessmentID'],'LogicalQuestionID':q,'OriginGroup':a['OriginGroup'],'RecommendationClass':qidx[q]['RecommendationClass'],'PriorAllocationGovernance':a,'ExactPYQEligible':False,'SelectionAuthorized':False,'ReleaseEligible':False,'CapacityCredit':0})
 impact=[]
 for aid,a in sorted(impacts.items()):
  rows=[x for x in allocation if x['AssessmentID']==aid];ck(len(rows)==a['AllocationMemberships'],'assessment allocation '+aid)
  impact.append({'AssessmentID':aid,'StaticExam':a['StaticExam'],'Subject':a['Subject'],'RequestedCountUnchanged':a['RequestedCountUnchanged'],'AllocationMemberships':len(rows),'RecommendationMembershipCounts':dict(sorted(collections.Counter(x['RecommendationClass'] for x in rows).items())),'PriorAssessmentImpact':a,'ExactPYQApproved':0,'EffectiveReleaseEligibleCount':0,'RequestedCountChanged':False,'ReleaseStatus':'HOLD_NOT_AUTHORIZED','CapacityCredit':0})
 gates=ev(kp,'Prior-Approval-Gates-Carried-9');ck(len(gates)==9 and all(not x['DecisionGranted'] for x in gates),'approval carry')
 gateplan=[{'GateID':x['GateID'],'PriorGateRecord':x,'7OPlanningEffect':'Consolidated recommendations only; closure evidence and decision still required.','GateClosed':False,'DecisionGranted':False} for x in gates]
 counts=collections.Counter(x['RecommendationClass'] for x in hist)
 ck(sum(counts.values())==251 and counts['NO_RECORDED_CLAIM_UNKNOWN_ORIGIN_HOLD']==101,'recommendation coverage')
 out.mkdir(parents=True,exist_ok=False)
 for name,rows in [('Historical-Origin-Recommendations-251',hist),('Claim-Evidence-Consolidation-150',details),('Unknown-Origin-Carry-Forward-101',[{'LogicalQuestionID':q,'Recommendation':histidx[q],'PriorUnknownOriginRecord':unknown[q]} for q in sorted(unknown)]),('Version-Rights-Label-Recommendations-508',versionrows),('Lineage-Decision-Queue-342',queue),('Assessment-Allocation-Impact-862',allocation),('Assessment-Impact-31',impact)]:both(out,name,rows)
 dump(out/'Approval-Gates-Carried-9.json',gateplan)
 dump(out/'Decision-Intake-Template.json',{'SchemaPurpose':'Blank owner/reviewer intake only; does not grant approval. Do not populate by assumption. Origin, rights, independent academic and engineering decisions separate.','Required':['EvidenceID','FingerprintSHA256','LogicalQuestionID','ReviewerRole','ReviewerIdentity','DecisionDate','Decision','EvidenceArtifactSHA256','EvidenceLocator','Reason','ApplicableExamSessionLanguageAndCodeIfPYQ','RightsBasisAndPermittedUse','RightsExpiryIfApplicable','IndependentAcademicDecisionArtifactIfApplicable'],'Defaults':{'OriginDecision':None,'RightsDecision':None,'IndependentTeacherDecision':None,'AcademicReleaseDecision':None,'SelectionAuthorized':False,'EligibilityAuthorized':False,'CapacityCredit':0},'VersionRule':'A correction or replacement is never an additional unique slot; exact PYQ attribution and rights do not transfer.'})
 dump(out/'Recovery-Closure-Plan.json',{'Meaning':'Scheduled evidence recovery review complete for P1, P2, P3, not origin adjudication. No blanket abandonment or legal determination.','EvidenceClassificationPrecedence':['RecordedLocatorMismatch','UnboundVariantMismatch','RelatedNonexact','RecordedKeyOnly','AlternateKeyOnly','ExamSessionOnly','No bounded item/key/session evidence'],'FlagNote':'Flags overlap across stages; exclusive recommendation uses precedence; no evidence category represents authentication. Source pursuit and original historical raw dispositions remain preserved.','HistoricalFallbacks':{'ExistingAlternate':sum(bool(x['ExistingAlternateEvidenceID']) for x in hist),'NoExistingAlternate':sum(not x['ExistingAlternateEvidenceID'] for x in hist)},'NextRecommendedGate':'Owner and independent reviewer decision-packet preparation and approval pathway, subject to separate CTO authorization. No fresh authoring; no approval creation.','ApprovedOption':'A','PYQSprintExactGap':20,'MinimumTechnicalShortfallStillOpen':91,'ConservativeResidualDefinitionMembershipsNotUnique':33})
 auth(np)
 carry=['HistoricalUnclaimedOriginRows','VersionRightsLabelRows','LogicalLineageQueueRows','AssessmentDefinitions','AllocationRows','RequestedQuestionCountsPreserved','PYQSprintRequested','PYQSprintExactApproved','PYQSprintConditionalReleaseGapNotTechnicalCapacity','CurrentVersionsWithLabelWithheld','ActualOriginDeterminationsGranted','HistoricalClaimAttributionChanged','HistoricalExceptionRows','PriorConditionalConservativeResidualNotUnique','MinimumTechnicalShortfallStillOpen','AdditionalUniqueDraftRequirementDetermined','NewDraftsAuthored','NewCapacityCredited','AuthenticatedExactPYQ','RightsClearances','IndependentTeacherApprovals','AcademicReleaseApprovals','ApprovalGatesClosed','ApprovalGatesCarried','EligibilityAuthorized','Activated','TrackedCandidateFilesBeforeAndAfter','TrackedCandidateMismatches','JeeSundayStaticSubjects','JeeSundayPaperContractSHA256','NewDraftsAssignedToJeeSunday','FreshJeeEndToEndIsolationTestExecuted','ProvisionalSyllabus2026For2027','TargetedNativeAccepted','HostAccepted','ComprehensivePassed','ComprehensiveExpected','HistoricalFailureIDs','HistoricalFailuresResolved','HistoricalFailuresWaived','FreshRegressionExecuted','ComprehensiveRegressionAccepted','RuntimeSourceModified','ProductionDatabaseModified','AssessmentCountChanged','ProductionPromotion']
 summary={'Checkpoint':CP,'Status':'CONSOLIDATED_PROVENANCE_RECOVERY_RECOMMENDATIONS_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','PriorAcceptedReceiptSHA256':NR,'PriorManifestSHA256':NM,'AcceptedAuthoritiesVerified':prior['AcceptedAuthoritiesVerified']+1,'PriorArtifactHashesVerified':prior['PriorArtifactHashesVerified']+len(rs),'Prior7NEvidenceFilesRegenerated':len(expected),'HistoricalClaimRowsConsolidated':len(details),'Priority1ClaimsCarried':28,'Priority2ClaimsCarried':50,'Priority3ClaimsCarried':72,'HistoricalOriginRecommendations':len(hist),'HistoricalClaimRecommendationClasses':dict(sorted(collections.Counter(x['RecommendationClass'] for x in hist if x['RecordedClaimExists']).items())),'HistoricalRecommendationClasses':dict(sorted(counts.items())),'OverlappingEvidenceFlagCounts':dict(sorted(flags_count.items())),'HistoricalExistingAlternates':sum(bool(x['ExistingAlternateEvidenceID']) for x in hist),'HistoricalWithoutAlternate':sum(not x['ExistingAlternateEvidenceID'] for x in hist),'VersionTypeCounts':dict(sorted(collections.Counter(x['RecordType'] for x in versionrows).items())),'OriginUnknownRowsCarried':len(unknown),'VersionRecommendations':len(versionrows),'LineageDecisionQueueRows':len(queue),'AssessmentImpactRows':len(impact),'AllocationImpactRows':len(allocation),'NewExternalSourcesArchived':0,'NewItemComparisonsPerformed':0,'ScheduledRecoveryReviewComplete':True,'OriginAdjudicationComplete':False,'ActualOriginDeterminationsGranted':0,'PublisherDigitalSignatureValidated':False,'SemanticComparisonsIndependentlyReperformed':False,**{k:prior[k] for k in carry},'Limits':'Consolidated accepted evidence and recommendation precedence only. Overlapping evidence flags are not mutually exclusive. Checked locator mismatch is limited to checked variants; no exhaustive search, independent semantic re-performance, source/rights determination, label or release decision. No actual origin adjudication, selection, additional authoring, capacity or approval. No fresh regression or runtime integration.'}
 dump(out/'Verification-Summary.json',summary);print(json.dumps(summary,ensure_ascii=False))
if __name__=='__main__':
 ap=argparse.ArgumentParser();ap.add_argument('--official',required=True,type=Path);ap.add_argument('--kit',required=True,type=Path);ap.add_argument('--out',required=True,type=Path);a=ap.parse_args();plan(a.official,a.kit,a.out)
