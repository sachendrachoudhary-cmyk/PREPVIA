import argparse,collections,csv,hashlib,io,json,re,subprocess,sys,tempfile,unicodedata,difflib
from pathlib import Path
from pypdf import PdfReader
CP='ENG-JEE-SUNDAY.3D.8C.7I'
H='ENG-JEE-SUNDAY-3D8C7H-20261223-123148-25e6c20d'
R='DA5362F30B52BB86F822F358E83B3653B0D8BB82AD2B76A9DB90E4126FE0945C'
M='38ED889438CAF12C5CBFC213486C51B07E8EA5C89450830342438701E8AB492C'
G='ENG-JEE-SUNDAY-3D8C7G-20261223-122034-c080002e'
NMC='39DBF78828116EBFE5CF7D1063B28DB6B72148156D5364BA7A7381AFEED4D750'
NTA='8B16375B6143A29743D3392915BBED0F886D3764F2F2D17932FAA0B852A3A089'
TRACK='06134C97FEB66CBFDF00C1F8220C04BC3B504FEF7AFD7A403287372AFFF1F2DB'
def ck(v,m):
    if not v: raise ValueError(m)
def sha(p): return hashlib.sha256(p.read_bytes()).hexdigest().upper()
def shat(s): return hashlib.sha256(s.encode('utf-8')).hexdigest().upper()
def load(p): return json.loads(p.read_text(encoding='utf-8-sig'))
def rows(p,sep=','): return list(csv.DictReader(io.StringIO(p.read_text(encoding='utf-8-sig')),delimiter=sep))
def dump(p,x): p.write_text(json.dumps(x,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def csvwrite(p,x):
    with p.open('w',encoding='utf-8-sig',newline='') as f:
        w=csv.DictWriter(f,fieldnames=list(x[0])); w.writeheader()
        for z in x: w.writerow({k:json.dumps(v,ensure_ascii=False,separators=(',',':')) if isinstance(v,(list,dict)) else v for k,v in z.items()})
def both(out,n,x): dump(out/(n+'.json'),x); csvwrite(out/(n+'.csv'),x)
def cnt(v): return dict(sorted(collections.Counter(v).items()))
def norm(s): return ''.join(unicodedata.normalize('NFKC',s).casefold().split())
def safe(s): ck(not s.startswith(('/','\\')) and ':' not in s and '\\' not in s and all(x not in ('','.','..') for x in s.split('/')),'unsafe path')
def auth(p,name,rh,mh,n):
    rp=p/name; mp=p/'Artifact-Inventory-SHA256.csv'; ck(sha(rp)==rh and sha(mp)==mh,'authority hashes'); rs=rows(mp); ids={x['RelativePath'] for x in rs}
    ck(len(rs)==len(ids)==n and {f.relative_to(p).as_posix() for f in p.rglob('*') if f.is_file()}==ids|{name,mp.name},'authority file coverage')
    for z in rs:
        safe(z['RelativePath']); q=p/z['RelativePath']; ck(q.stat().st_size==int(z['Bytes']) and sha(q)==z['SHA256'],'manifest mismatch '+z['RelativePath'])
    rec=load(rp); s=p/'Evidence/Verification-Summary.json'; ck(rec['Status']=='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE' and rec['GenerationExitCode']==0 and rec['ManifestSHA256']==mh and rec['ManifestFiles']==n and rec['SummarySHA256']==sha(s),'receipt fields'); return rec,load(s),rs

CP='ENG-JEE-SUNDAY.3D.8C.7K'
J='ENG-JEE-SUNDAY-3D8C7J-20261223-131044-870e77ea'
JR='B9E47F86A7EED0BEB94B8D9B80EACC293A61DFC7F0C017764EF26FA3A8CF18DF'
JM='9BC01D6685A8CC503F5D8559C659C8980464BFC1245D8ADD073296C564DE9DE7'
SPRINT='asmt_pyq_special_sprint'
COMMON=['VersionFingerprintBound','OriginDeterminationSigned','RightsDecisionSigned','RightsScopeCoversUse','RightsUnexpiredAndUnrevoked','TeacherApproved','ScopeApproved','AcademicReleaseApproved','ExplicitEligibilityAuthorized','ExamRouteAuthorized']
EXACT=['OfficialPaperHashBound','OfficialKeyHashBound','SessionCodeVariantItemVerified','StemExact','OptionsExactInOrder','KeyAndCorrectOptionVerified','AttributionVerified','AllConflictsResolved']
DERIVED=['SourceRelationshipDisclosed','SourceEvidenceBound','TransformationRightsCovered']
ORIGINAL=['CreationRecordBound','IndependentOriginReview','NoUnresolvedSourceDependence']
LABELS={'EXACT_PYQ':'VERIFIED_EXACT_PYQ','SOURCE_DERIVED':'SOURCE_DERIVED_PRACTICE','ORIGINAL':'PREPVIA_ORIGINAL_PRACTICE'}
def evaluate(case):
    label=case.get('OriginClass'); subject=case.get('Subject'); exam=case.get('TargetExam')
    if label not in LABELS or exam not in ('NEET','JEE') or subject not in ('PHYSICS','CHEMISTRY','BIOLOGY','MATHEMATICS'): return ('WITHHELD_INTERNAL',False)
    if (exam=='JEE' and subject=='BIOLOGY') or (exam=='NEET' and subject=='MATHEMATICS'): return ('WITHHELD_INTERNAL',False)
    if not all(case.get(k) is True for k in COMMON): return ('WITHHELD_INTERNAL',False)
    if label=='EXACT_PYQ' and (not all(case.get(k) is True for k in EXACT) or case.get('SourceExam') not in ('NEET','JEE')): return ('WITHHELD_INTERNAL',False)
    if label=='SOURCE_DERIVED' and (not all(case.get(k) is True for k in DERIVED) or case.get('SourceExam') not in ('NEET','JEE','OTHER')): return ('WITHHELD_INTERNAL',False)
    if label=='ORIGINAL' and (not all(case.get(k) is True for k in ORIGINAL) or case.get('UnresolvedHistoricalClaim') is not False or case.get('SourceExam')!='NONE'): return ('WITHHELD_INTERNAL',False)
    return (LABELS[label],label=='EXACT_PYQ' and case.get('SourceExam')==exam)
def tests():
    base={k:True for k in COMMON+EXACT+DERIVED+ORIGINAL}
    base.update(OriginClass='EXACT_PYQ',Subject='BIOLOGY',TargetExam='NEET',SourceExam='NEET',UnresolvedHistoricalClaim=False)
    combos=[
      ('exact_future_all_gates',{},'VERIFIED_EXACT_PYQ',True),
      ('other_exam_exact_not_sprint',{'Subject':'CHEMISTRY','SourceExam':'JEE'},'VERIFIED_EXACT_PYQ',False),
      ('biology_JEE_block',{'TargetExam':'JEE'},'WITHHELD_INTERNAL',False),
      ('math_NEET_block',{'Subject':'MATHEMATICS'},'WITHHELD_INTERNAL',False),
      ('missing_exam',{'TargetExam':None},'WITHHELD_INTERNAL',False),
      ('unknown_origin',{'OriginClass':'UNKNOWN'},'WITHHELD_INTERNAL',False),
      ('source_derived_future',{'OriginClass':'SOURCE_DERIVED'},'SOURCE_DERIVED_PRACTICE',False),
      ('source_derived_permission_missing',{'OriginClass':'SOURCE_DERIVED','TransformationRightsCovered':False},'WITHHELD_INTERNAL',False),
      ('source_derived_no_disclosure',{'OriginClass':'SOURCE_DERIVED','SourceRelationshipDisclosed':False},'WITHHELD_INTERNAL',False),
      ('source_derived_no_proof',{'OriginClass':'SOURCE_DERIVED','SourceEvidenceBound':False},'WITHHELD_INTERNAL',False),
      ('original_future',{'OriginClass':'ORIGINAL','SourceExam':'NONE'},'PREPVIA_ORIGINAL_PRACTICE',False),
      ('original_claim_unresolved',{'OriginClass':'ORIGINAL','SourceExam':'NONE','UnresolvedHistoricalClaim':True},'WITHHELD_INTERNAL',False),
      ('original_mislabel_source_derivative',{'OriginClass':'ORIGINAL','SourceExam':'NEET'},'WITHHELD_INTERNAL',False),
      ('original_no_creation_record',{'OriginClass':'ORIGINAL','SourceExam':'NONE','CreationRecordBound':False},'WITHHELD_INTERNAL',False),
      ('original_no_independent_origin_review',{'OriginClass':'ORIGINAL','SourceExam':'NONE','IndependentOriginReview':False},'WITHHELD_INTERNAL',False),
      ('original_source_dependency',{'OriginClass':'ORIGINAL','SourceExam':'NONE','NoUnresolvedSourceDependence':False},'WITHHELD_INTERNAL',False),
      ('non_boolean_approval',{'RightsDecisionSigned':'true'},'WITHHELD_INTERNAL',False),
      ('correction_reordered_options',{'OptionsExactInOrder':False},'WITHHELD_INTERNAL',False),
      ('no_verified_exam',{'SourceExam':'OTHER'},'WITHHELD_INTERNAL',False)]
    combos += [('withhold_'+k,{k:False},'WITHHELD_INTERNAL',False) for k in COMMON+EXACT]
    combos += [('missing_'+k,{k:None},'WITHHELD_INTERNAL',False) for k in COMMON+EXACT]
    result=[]
    for name,over,label,sprint in combos:
        c=dict(base,**over); actual=evaluate(c); ck(actual==(label,sprint),'policy scenario '+name)
        result.append({'FixtureID':name,'SyntheticInputs':c,'ExpectedLabel':label,'ExpectedSameExamExactPYQSprint':sprint,'ObservedLabel':actual[0],'ObservedSameExamExactPYQSprint':actual[1],'Pass':True,'SyntheticOnly':True,'ActualAuthorizationGranted':False})
    ck(len(result)==len({x['FixtureID'] for x in result})==55,'fixture count')
    return result
def claim_route(c):
    if c['NewPrimaryLocatorObservation']:
        if c['RelatedAlternateLocatorLead']:
            return ('P1','RECONCILE_CHECKED_LOCATOR_AND_RELATED_LEAD','Check exact claimed variant and separately compare alternate lead; preserve both locators; no corrected attribution without proof.')
        return ('P1','RECONCILE_CHECKED_LOCATOR_CONFLICT','Locate exact claimed language/session/variant, resolve checked mismatch with primary evidence; preserve conflicting observations.')
    p=c['HistoricalClaimRecord']['HistoricalProvenance']
    if p in ('RECORDED_REFERENCE_CONTRADICTION','SECONDARY_LOCATOR_CONFLICT','SECONDARY_YEAR_CONFLICT'):
        return ('P1','RECONCILE_PRIOR_CONFLICT','Recover exact primary paper and result-final key; adjudicate conflicting year/locator without overwriting the original.')
    if p=='RELATED_ITEM_NOT_EXACT':
        return ('P2','ASSESS_RELATED_ITEM_NOT_EXACT','Recover precise source relationship and primary evidence; if genuinely derived, require transformation permission and honest practice classification; not exact PYQ.')
    if p=='PAPER_LOCATED_ITEM_NOT_AUTHENTICATED':
        return ('P2','AUTHENTICATE_ITEM_IN_LOCATED_PAPER','Archive exact original item and corresponding final key; compare ordered options, stem, correct answer and variant.')
    if p=='SECONDARY_CORROBORATION_NOT_AUTHENTICATED':
        return ('P2','PROMOTE_SECONDARY_EVIDENCE_TO_PRIMARY','Use secondary lead only to locate exact primary paper and final key; verify item and all conflicts.')
    ck(p=='CLAIM_UNCONFIRMED','unknown claim category')
    return ('P3','RECOVER_PRIMARY_SOURCE_AND_ITEM','Obtain exact official paper, session, code, language/version and item plus final key; absent proof remains held.')
def plan(official,kit,out):
    jp=official/J; rn='PREPVIA-3D8C7J-Receipt-'+J+'.json'
    _,prior,mr=auth(jp,rn,JR,JM,30)
    ck(prior['Checkpoint']=='ENG-JEE-SUNDAY.3D.8C.7J' and prior['AcceptedAuthoritiesVerified']==10 and prior['PriorArtifactHashesVerified']==187 and prior['HistoricalClaimRows']==150 and prior['ClaimsWithoutNewItemComparison']==139 and prior['OfficialPDFsArchived']==7 and prior['VersionOriginRightsRows']==508 and prior['TrackedCandidateMismatches']==0 and prior['MinimumTechnicalShortfallStillOpen']==91 and prior['ApprovalGatesClosed']==0 and prior['AuthenticatedExactPYQ']==0 and prior['RightsClearances']==0,'accepted 7J state')
    a=load(kit/'CTO-Acceptance-7J.json')
    ck(a['Checkpoint']==CP and a['AcceptedPriorReceiptSHA256']==JR and 'I formally accept ENG-JEE-SUNDAY.3D.8C.7J' in a['OwnerDeclaration'] and 'ENG-JEE-SUNDAY.3D.8C.7K' in a['OwnerDeclaration'],'owner acceptance')
    tmp=Path(tempfile.mkdtemp(prefix='7K-prior-',dir=out.parent)); rebuilt=tmp/'Evidence'
    p=subprocess.run([sys.executable,str(jp/'Build-7J-Provenance.py'),'--official',str(official),'--kit',str(jp),'--out',str(rebuilt)],capture_output=True,text=True,encoding='utf-8',errors='replace')
    ck(p.returncode==0,'7J regeneration failed '+p.stderr[-3000:])
    previous=[z for z in mr if z['RelativePath'].startswith('Evidence/')]
    ck(len(previous)==17 and len(list(rebuilt.glob('*')))==17,'7J evidence count')
    for z in previous:
        f=rebuilt/z['RelativePath'][9:]; ck(f.stat().st_size==int(z['Bytes']) and sha(f)==z['SHA256'],'7J evidence mismatch '+z['RelativePath'])
    je=jp/'Evidence'; ge=official/G/'Evidence'; he=official/H/'Evidence'
    claims=load(je/'Historical-Claim-Authentication-150.json'); no_claim=load(je/'No-Recorded-Claim-Origin-Recovery-101.json'); ver=load(je/'Version-Origin-Rights-Recovery-508.json'); impact=load(je/'Assessment-Provenance-Impact-31.json')
    line=load(ge/'Logical-Lineage-342.json'); alloc=rows(ge/'Assessment-Allocation-862.csv'); gates=load(he/'Approval-Gate-Recovery-Plan.json')
    cb={z['LogicalQuestionID']:z for z in claims}; nb={z['LogicalQuestionID']:z for z in no_claim}; vb={z['EvidenceID']:z for z in ver}; lb={z['LogicalQuestionID']:z for z in line}; ab={z['AssessmentID']:z for z in impact}
    ck(len(cb)==len(claims)==150 and len(nb)==len(no_claim)==101 and not set(cb)&set(nb) and len(vb)==len(ver)==508 and len(lb)==342 and len(ab)==31 and len(alloc)==862 and len(gates)==9,'input count')
    ck(all(g['Status']=='OPEN_NOT_AUTHORIZED' and g['DecisionGranted'] is False for g in gates),'all gates open')
    ck(cnt(v['RecordType'] for v in ver)=={'CORRECTION_DRAFT':166,'HISTORICAL_ORIGINAL':251,'NEW_ORIGINAL_DRAFT':91},'version type')
    ck(len({v['FingerprintSHA256'] for v in ver})==508,'fingerprint count')
    claims_out=[]; unknown_out=[]; line_out=[]; version_out=[]; assessment_out=[]; byq={}
    alloc_by=collections.defaultdict(list)
    for v in alloc:
        ck(v['AssessmentID'] in ab and v['LogicalQuestionID'] in lb and v['CapacityCredit']=='0' and v['ReleaseEligible']=='False','allocation restrictions')
        alloc_by[v['LogicalQuestionID']].append(v)
    ck(len({(v['AssessmentID'],v['LogicalQuestionID']) for v in alloc})==862,'unique allocations')


    for c in claims:
        q=c['LogicalQuestionID']; l=lb[q]; v=vb[c['EvidenceID']]
        ck(l['OriginalEvidenceID']==c['EvidenceID'] and l['OriginalFingerprintSHA256']==v['FingerprintSHA256']==c['FingerprintSHA256'] and c['ExactPYQAuthenticated'] is False and c['ClaimLabelAuthorized'] is False,'claimed original binding')
        tier,route,step=claim_route(c); ids=sorted(x['AssessmentID'] for x in alloc_by[q]); ck(ids==sorted(c['AffectedAssessmentIDs']),'claim allocation binding')
        outrow={'LogicalQuestionID':q,'EvidenceID':c['EvidenceID'],'FingerprintSHA256':c['FingerprintSHA256'],'HistoricalClaimRecord':c['HistoricalClaimRecord'],'RecordedExam':c['RecordedExam'],'RecordedYear':c['RecordedYear'],'RecordedReference':c['RecordedReference'],'Prior7JFinding':c['NewFinding'],'PrimaryObservation':c['NewPrimaryLocatorObservation'],'RelatedAlternateLead':c['RelatedAlternateLocatorLead'],'SourcePursuit':c['SourcePursuit'],'PriorityTierProposed':tier,'RecoveryRouteProposed':route,'NextEvidenceAction':step,'PriorSourcePursuitAction':c['NextAction'],'IfUnresolved':'Keep exact claim internal and held; consider separately authorized genuinely independent replacement only after rights/scope/teacher decisions. Not a downgrade to original by deletion.','AlternateEvidenceID':l['AlternateEvidenceID'],'AlternateFingerprintSHA256':l['AlternateFingerprintSHA256'],'AffectedAssessmentIDs':ids,'ClaimHistoryPreserved':True,'ClaimDispositionAuthorized':False,'PYQLabelAuthorized':False,'RightsCleared':False,'EligibilityAuthorized':False,'CapacityCredit':0}
        claims_out.append(outrow); byq[q]=outrow
    for n in no_claim:
        q=n['LogicalQuestionID']; l=lb[q]; ck(n['EvidenceID']==l['OriginalEvidenceID'] and n['FingerprintSHA256']==l['OriginalFingerprintSHA256'],'unknown binding')
        ids=sorted(x['AssessmentID'] for x in alloc_by[q])
        unknown_out.append({'LogicalQuestionID':q,'EvidenceID':n['EvidenceID'],'FingerprintSHA256':n['FingerprintSHA256'],'PriorOriginStatus':n['OriginRecoveryStatus'],'PriorRightsRecord':n['PriorRightsRecord'],'RecoveryRouteProposed':'RECOVER_AUTHORING_AND_SOURCE_TRAIL','PriorityTierProposed':'P3','EvidenceChecklist':['Original author/owner or source identity and date','Dated authoring draft/history or identifiable published source and exact relation','Reference/asset inventory and rights scope; external-source similarity review','Fingerprint-specific origin determination and accountable rights review'],'IfUnresolved':'Hold; no PYQ or original-content claim. Consider separately authorized independent replacement; preserve historical evidence.','AlternateEvidenceID':l['AlternateEvidenceID'],'AlternateFingerprintSHA256':l['AlternateFingerprintSHA256'],'AffectedAssessmentIDs':ids,'OriginDeterminationGranted':False,'RightsCleared':False,'EligibilityAuthorized':False,'CapacityCredit':0})
    for l in line:
        q=l['LogicalQuestionID']; o=vb[l['OriginalEvidenceID']]; al=vb[l['AlternateEvidenceID']] if l['AlternateEvidenceID'] else None
        ck(o['LogicalQuestionID']==q and o['FingerprintSHA256']==l['OriginalFingerprintSHA256'] and (al is None or al['LogicalQuestionID']==q and al['FingerprintSHA256']==l['AlternateFingerprintSHA256']),'lineage fingerprint join')
        ck(l['CapacityCredit']==0 and l['ReleaseStatus']=='HOLD_NOT_AUTHORIZED' and l['ConditionalPointerIsSelectionAuthorization'] is False,'lineage hold')
        ids=sorted(x['AssessmentID'] for x in alloc_by[q]); ck(ids==sorted(l['AssessmentIDs']),'lineage allocation membership')
        deficits=[a for a in ids if int(ab[a]['PriorAssessmentDefinition']['MinimumTechnicalShortfall'])>0]
        group='CLAIMED_HISTORICAL' if q in cb else 'UNCLAIMED_HISTORICAL' if q in nb else 'NEW_AI_ASSISTED_DRAFT'
        ck((q in cb or q in nb)==(l['RecordKind']=='HISTORICAL_LINEAGE'),'lineage origin class')
        tier=byq[q]['PriorityTierProposed'] if q in cb else 'P3' if q in nb else 'P2'
        route=byq[q]['RecoveryRouteProposed'] if q in cb else 'RECOVER_AUTHORING_AND_SOURCE_TRAIL' if q in nb else 'DOCUMENT_NEW_DRAFT_CREATION_AND_RIGHTS'
        candidate='REVIEW_EXISTING_ALTERNATE_AS_SAME_LINEAGE_NOT_APPROVED' if al else 'NO_EXISTING_ALTERNATE_CONSIDER_INDEPENDENT_REPLACEMENT_ONLY_IF_NEEDED_AND_AUTHORIZED' if q in cb or q in nb else 'REVIEW_EXISTING_NEW_DRAFT_NOT_CREDITED'
        line_out.append({'LogicalQuestionID':q,'OriginGroup':group,'PrimaryRecoveryTier':tier,'RecoveryRouteProposed':route,'DirectDeficitDefinitionIDs':deficits,'InExactPYQSprintPlanningPool':SPRINT in ids,'InScopeHistoricalExceptionRisk':any(x['HistoricalExceptionRisk']=='True' for x in alloc_by[q]),'PriorDisposition':l['Disposition'],'OriginalEvidenceID':l['OriginalEvidenceID'],'OriginalFingerprintSHA256':l['OriginalFingerprintSHA256'],'AlternateEvidenceID':l['AlternateEvidenceID'],'AlternateFingerprintSHA256':l['AlternateFingerprintSHA256'],'CandidateFallbackProposed':candidate,'AffectedAssessmentIDs':ids,'AssessmentMembershipCount':len(ids),'SelectedEvidenceID':None,'ReplacementAuthorized':False,'NewQuestionAuthored':False,'CapacityCredit':0,'ReleaseEligible':False})
    order={'P1':1,'P2':2,'P3':3}
    line_out.sort(key=lambda z:(order[z['PrimaryRecoveryTier']],not bool(z['DirectDeficitDefinitionIDs']),not z['InExactPYQSprintPlanningPool'],not z['InScopeHistoricalExceptionRisk'],z['LogicalQuestionID']))
    for rank,l in enumerate(line_out,1): l['ProposedQueueRank']=rank
    lout={v['LogicalQuestionID']:v for v in line_out}
    required_common=['Exact evidence ID and fingerprint','Creator/source/rights holder identity and provenance chain','Authority to grant and authenticated permission or documented reviewed basis','Permitted use scope (app, exams, territories, duration, modification, distribution and commercial use as applicable)','Attribution obligations and restrictions; expiry/revocation','Named accountable reviewer, approval artifact hash, signed decision and timestamp','If uncertain, keep held and refer to qualified reviewer']
    for v in ver:
        q=v['LogicalQuestionID']; l=lb[q]; r=v['PriorRightsRecord']
        ck(v['FingerprintSHA256']==r['FingerprintSHA256'] and v['EvidenceID']==r['EvidenceID'] and v['RightsCleared'] is False and v['AuthenticatedExactPYQ'] is False and v['TeacherApproved'] is False and v['AcademicReleaseApproved'] is False and v['EligibilityAuthorized'] is False and v['CapacityCredit']==0,'prior version boundary')
        kind=v['RecordType']
        if kind=='HISTORICAL_ORIGINAL' and q in cb:
            requirement=['Resolve exact recorded exam claim with official paper/key and variant; evidence of source relationship if adapted','Record claim decision separately from rights decision']
        elif kind=='HISTORICAL_ORIGINAL':
            requirement=['Recover authoring/creation trail or identifiable source; no recorded claim is not proof of originality']
        elif kind=='CORRECTION_DRAFT':
            ck(l['AlternateEvidenceID']==v['EvidenceID'],'correction alternate identity')
            requirement=['Compare this exact version against original and other sources; identify source dependence and changes','Document revision/replacement authorship and any required underlying-source permission; no rights or PYQ inheritance','If independent alternative proposed, document separate creation and independent origin review; same lineage, not new capacity']
        else:
            requirement=['Document AI-assisted creation checkpoint, source basis and review of applicable terms or permissions','Review external-source similarity and scope; not guaranteed global originality; no PYQ claim']
        ck(evaluate({'OriginClass':'UNKNOWN'})==('WITHHELD_INTERNAL',False),'actual withheld')
        version_out.append({'EvidenceID':v['EvidenceID'],'LogicalQuestionID':q,'QuestionID':v['QuestionID'],'FingerprintSHA256':v['FingerprintSHA256'],'RecordType':kind,'PriorOriginStatus':v['OriginRecoveryStatus'],'PriorRightsRecord':r,'HistoricalClaimOnLineage':v['HistoricalClaimOnLineage'],'HistoricalClaimTransfers':False,'PriorDisposition':l['Disposition'],'SourceEvidenceCheckpoint':r['SourceCheckpoint'],'SourceEvidenceReceiptSHA256':r['SourceReceiptSHA256'],'RequiredRecoveryEvidence':required_common+requirement,'ProposedRightsReviewerRole':'Owner-designated qualified rights reviewer','ProposedOriginReviewerRole':'Independent origin/provenance reviewer','OriginDecisionStatus':'PENDING_NOT_GRANTED','RightsDecisionStatus':'PENDING_NOT_GRANTED','RightsDecisionArtifact':None,'RightsDecisionFingerprint':None,'RightsDecisionExpiry':None,'StudentFacingLabelPolicyResult':'WITHHELD_INTERNAL','ExactPYQLabelAuthorized':False,'OriginalLabelAuthorized':False,'RightsCleared':False,'TeacherApproved':False,'AcademicReleaseApproved':False,'EligibilityAuthorized':False,'CapacityCredit':0})
    ck(len(version_out)==508 and len(line_out)==342 and len(unknown_out)==101 and len(claims_out)==150,'output coverage')
    ck(sum(x['AssessmentMembershipCount'] for x in line_out)==862,'allocation coverage')
    allocation_out=[]
    for a in alloc:
        q=a['LogicalQuestionID']; l=lout[q]
        allocation_out.append({'AssessmentID':a['AssessmentID'],'LogicalQuestionID':q,'PriorAllocation':a,'OriginGroup':l['OriginGroup'],'RecoveryRouteProposed':l['RecoveryRouteProposed'],'SourceExamClaim':cb[q]['RecordedExam'] if q in cb else None,'ExactPYQEligible':False,'SelectionAuthorized':False,'CapacityCredit':0,'ReleaseEligible':False})
    for a in impact:
        aid=a['AssessmentID']; d=a['PriorAssessmentDefinition']; members=[v for v in allocation_out if v['AssessmentID']==aid]
        ck(len(members)==a['AllocationRows']==a['UniqueLineages'],'definition allocation count')
        groupcounts=cnt(v['OriginGroup'] for v in members)
        ck(groupcounts.get('CLAIMED_HISTORICAL',0)==a['HistoricalClaimLineages'] and groupcounts.get('UNCLAIMED_HISTORICAL',0)==a['HistoricalNoClaimLineages'],'definition origin counts')
        assessment_out.append({'AssessmentID':aid,'StaticExam':d['StaticSeed']['Exam'],'Subject':d['Subject'],'RequestedCountUnchanged':int(d['Requested']),'PriorDisposition':d['RefinedDisposition'],'AllocationMemberships':len(members),'ClaimedHistoricalMemberships':groupcounts.get('CLAIMED_HISTORICAL',0),'UnclaimedHistoricalMemberships':groupcounts.get('UNCLAIMED_HISTORICAL',0),'NewDraftMemberships':groupcounts.get('NEW_AI_ASSISTED_DRAFT',0),'Priority1Memberships':sum(lout[v['LogicalQuestionID']]['PrimaryRecoveryTier']=='P1' for v in members),'RecordedLocatorMismatchMemberships':a['NewLocatorMismatchLineages'],'SameExamExactPYQApproved':0,'PYQSprintOnlyRequestedCount':int(d['Requested']) if aid==SPRINT else None,'PYQSprintConditionalReleaseGap':int(d['Requested']) if aid==SPRINT else None,'PriorMinimumTechnicalShortfall':int(d['MinimumTechnicalShortfall']),'PriorConditionalConservativeShortfallNotApproved':int(d['ConditionalConservativeShortfallNotApproved']) if d['ConditionalConservativeShortfallNotApproved'] is not None else None,'EffectiveReleaseEligibleCount':0,'ReleaseStatus':'HOLD_NOT_AUTHORIZED','NewCapacityCredited':0,'RequestedCountChanged':False})
    ck(sum(v['AllocationMemberships'] for v in assessment_out)==862 and sum(v['PriorMinimumTechnicalShortfall'] for v in assessment_out)==91 and sum(v['PriorConditionalConservativeShortfallNotApproved'] for v in assessment_out if v['PriorConditionalConservativeShortfallNotApproved'] is not None)==33,'capacity boundaries')
    sprint=next(x for x in assessment_out if x['AssessmentID']==SPRINT)
    ck(sprint['PYQSprintOnlyRequestedCount']==20 and sprint['SameExamExactPYQApproved']==0 and sprint['ClaimedHistoricalMemberships']==114,'sprint count')


    policy={'Checkpoint':CP,'Status':'PROPOSED_NOT_IMPLEMENTED_NOT_AUTHORIZED','CurrentPolicyOutputForAll508Versions':'WITHHELD_INTERNAL','InternalRecordsRetainOriginalClaimAndAllObservations':True,'Labels':[
       {'Label':'WITHHELD_INTERNAL','Meaning':'Do not expose as verified PYQ, source-derived or original; internal provenance metadata remains immutable.'},
       {'Label':'VERIFIED_EXACT_PYQ','Meaning':'Future only: exact version, official primary evidence and key, same variant, unchanged stem and ordered options, correct-option identity, signed attribution, rights and all approvals.'},
       {'Label':'SOURCE_DERIVED_PRACTICE','Meaning':'Future only: verified source relationship, transformation evidence and permission, disclosed attribution; never exact PYQ or PYQ sprint.'},
       {'Label':'PREPVIA_ORIGINAL_PRACTICE','Meaning':'Future only: documented independent creation and origin review, no unresolved source dependence or historical claim; approved rights and academic gates. AI-assisted drafting alone insufficient.'}],
       'CommonRequiredFlags':COMMON,'ExactRequiredFlags':EXACT,'DerivedRequiredFlags':DERIVED,'OriginalRequiredFlags':ORIGINAL,'LabelIsNotEligibilityOrActivation':True,'SameExamExactPYQSprintRule':'All common/exact checks and source exam equals target exam; JEE PCM only. NEET Biology not JEE; unrelated labels never satisfy PYQ-only selection.','Revisions':'Any change to stem, ordered options, answer or version reopens exact-label determination; no implicit inheritance. Strict policy intentionally treats reordering as not exact until separate policy decision.','OriginDecisionSeparateFromRights':True,'RightsClearanceSeparateFromIndependentAcademicApproval':True,'Revocation':'On expiry, evidence conflict, fingerprint change or rights revocation, withhold pending re-review. Preserve historical log.','NoProductionMutation':True,'NoRealApprovalGranted':True}
    # Shared retrieval batches cut duplicate document collection but cannot clear a single claim.
    pursuit=collections.defaultdict(list)
    for c in claims_out:
        p=c['SourcePursuit']; pursuit[(p['Exam'],p['Year'],p['Session'])].append(c)
    batches=[]
    for key,cc in sorted(pursuit.items()):
        first=cc[0]['SourcePursuit']; ck(all(c['SourcePursuit']==first for c in cc),'source pursuit grouping')
        batches.append({'Exam':key[0],'Year':key[1],'Session':key[2],'ClaimCount':len(cc),'PriorityCounts':cnt(c['PriorityTierProposed'] for c in cc),'ClaimIDs':[c['LogicalQuestionID'] for c in cc],'PriorSourcePursuit':first,'RequiredSharedEvidence':'Exact exam/session source and official result-final key; per-claim code/language/version/item identity still required. Official retrieval alone is not item authentication.','NewSourceRetrieved':False,'ClaimsAuthenticated':0,'RightsGranted':0})
    ck(len(batches)==13 and sum(x['ClaimCount'] for x in batches)==150,'shared pursuit batches')
    t=tests(); ck(all(x['Pass'] for x in t),'synthetic tests')
    out.mkdir(parents=True,exist_ok=False)
    both(out,'Historical-Claim-Disposition-150',claims_out); both(out,'Unknown-Origin-Disposition-101',unknown_out)
    both(out,'Lineage-Recovery-Queue-342',line_out); both(out,'Version-Rights-Label-Control-508',version_out)
    both(out,'Assessment-Rights-Label-Impact-31',assessment_out); both(out,'Assessment-Allocation-Governance-862',allocation_out)
    both(out,'Shared-Source-Recovery-Batches-13',batches); dump(out/'Proposed-PYQ-Label-Policy.json',policy); both(out,'Synthetic-Policy-Fixtures-55',t)
    dump(out/'Prior-Approval-Gates-Carried-9.json',gates)
    dump(out/'Decision-Evidence-Intake-Template.json',{'Status':'BLANK_TEMPLATE_NOT_A_DECISION','MandatoryFields':['DecisionID','EvidenceID','FingerprintSHA256','LogicalQuestionID','ProposedOriginClass','SourceExam','SourceYear','Session','Language','BookletOrCBTQuestionID','OfficialPaperSHA256','OfficialKeySHA256','ExactComparisonArtifactSHA256','ConflictDispositionArtifactSHA256','CreatorOrSourceIdentity','RightsHolderOrAuthority','PermissionBasisArtifactSHA256','UseScope','ModificationScope','AttributionObligations','Territory','TermAndExpiry','RevocationStatus','OriginReviewer','RightsReviewer','DecisionTimestamp','SignedDecisionArtifactSHA256','IndependentAcademicReviewArtifactSHA256','ScopeDecisionArtifactSHA256','SeparateReleaseAuthorizationArtifactSHA256'],'DecisionOptions':['HOLD_MORE_EVIDENCE','REJECT_CLAIM_KEEP_HISTORY','PROPOSE_EXACT_PYQ','PROPOSE_SOURCE_DERIVED','PROPOSE_ORIGINAL','REJECT_VERSION_KEEP_HISTORY'],'RightsDecisionOptions':['HOLD','DENY','REQUEST_QUALIFIED_REVIEW','APPROVE_EXACT_VERSION_DEFINED_SCOPE_ONLY'],'DefaultDecision':'HOLD_MORE_EVIDENCE','NoSignatureOrRealDecisionProvided':True})
    auth(jp,rn,JR,JM,30)
    summary={'Checkpoint':CP,'Status':'ORIGIN_RIGHTS_AND_LABEL_GOVERNANCE_PLAN_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','PriorAcceptedReceiptSHA256':JR,'PriorManifestSHA256':JM,'AcceptedAuthoritiesVerified':11,'PriorArtifactHashesVerified':217,'Prior7JEvidenceFilesRegenerated':17,'HistoricalClaimDispositionRows':len(claims_out),'ClaimRecoveryRouteCounts':cnt(x['RecoveryRouteProposed'] for x in claims_out),'ClaimPriorityCounts':cnt(x['PriorityTierProposed'] for x in claims_out),'SharedSourceRecoveryBatches':len(batches),'HistoricalUnclaimedOriginRows':len(unknown_out),'VersionRightsLabelRows':len(version_out),'VersionTypeCounts':cnt(x['RecordType'] for x in version_out),'CorrectionVersionsOnClaimedLineages':sum(x['RecordType']=='CORRECTION_DRAFT' and x['HistoricalClaimOnLineage'] for x in version_out),'LogicalLineageQueueRows':len(line_out),'LineagePriorityCounts':cnt(x['PrimaryRecoveryTier'] for x in line_out),'HistoricalLineagesWithExistingAlternate':sum(x['OriginGroup']!='NEW_AI_ASSISTED_DRAFT' and bool(x['AlternateEvidenceID']) for x in line_out),'HistoricalLineagesWithoutExistingAlternate':sum(x['OriginGroup']!='NEW_AI_ASSISTED_DRAFT' and not x['AlternateEvidenceID'] for x in line_out),'AssessmentDefinitions':len(assessment_out),'AllocationRows':len(allocation_out),'RequestedQuestionCountsPreserved':31,'PYQSprintRequested':20,'PYQSprintExactApproved':0,'PYQSprintConditionalReleaseGapNotTechnicalCapacity':20,'CurrentVersionsWithLabelWithheld':len(version_out),'SyntheticPolicyFixturesPassed':len(t),'SyntheticPolicyFixturesExpected':55,'PolicyImplementedInRuntime':False,'ActualOriginDeterminationsGranted':0,'HistoricalClaimAttributionChanged':0,'NewItemComparisonsPerformed':0,'PriorRecordedLocatorMismatches':11,'PriorRelatedAlternateLeads':2,'PriorClaimsWithoutNewItemComparison':139,'HistoricalExceptionRows':51,'PriorConditionalConservativeResidualNotUnique':33,'MinimumTechnicalShortfallStillOpen':91,'AdditionalUniqueDraftRequirementDetermined':False,'NewDraftsAuthored':0,'NewCapacityCredited':0,'AuthenticatedExactPYQ':0,'RightsClearances':0,'IndependentTeacherApprovals':0,'AcademicReleaseApprovals':0,'ApprovalGatesClosed':0,'ApprovalGatesCarried':9,'EligibilityAuthorized':False,'Activated':0,'TrackedCandidateFilesBeforeAndAfter':473,'TrackedCandidateMismatches':0,'JeeSundayStaticSubjects':prior['JeeSundayStaticSubjects'],'JeeSundayPaperContractSHA256':prior['JeeSundayPaperContractSHA256'],'NewDraftsAssignedToJeeSunday':0,'FreshJeeEndToEndIsolationTestExecuted':False,'ProvisionalSyllabus2026For2027':True,'TargetedNativeAccepted':503,'HostAccepted':444,'ComprehensivePassed':1600,'ComprehensiveExpected':1602,'HistoricalFailureIDs':prior['HistoricalFailureIDs'],'HistoricalFailuresResolved':0,'HistoricalFailuresWaived':0,'FreshRegressionExecuted':False,'ComprehensiveRegressionAccepted':False,'RuntimeSourceModified':False,'ProductionDatabaseModified':False,'AssessmentCountChanged':False,'ProductionPromotion':False,'Limits':'Proposed disposition and recovery workflow only; no fresh item comparison, legal determination, independent origin/academic decision, label authorization, version selection or production enforcement. Synthetic fixtures test a planning-only reference policy, not app runtime. No additional unique deficit determined.'}
    dump(out/'Verification-Summary.json',summary); print(json.dumps(summary,ensure_ascii=False))
if __name__=='__main__':
    ap=argparse.ArgumentParser(); ap.add_argument('--official',required=True,type=Path); ap.add_argument('--kit',required=True,type=Path); ap.add_argument('--out',required=True,type=Path); args=ap.parse_args(); plan(args.official,args.kit,args.out)

