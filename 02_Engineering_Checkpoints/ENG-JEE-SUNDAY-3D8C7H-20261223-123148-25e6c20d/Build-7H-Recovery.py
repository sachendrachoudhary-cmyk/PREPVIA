import argparse,collections,csv,hashlib,io,json,re,subprocess,sys,tempfile,xml.etree.ElementTree as ET
from pathlib import Path

CP='ENG-JEE-SUNDAY.3D.8C.7H'
G='ENG-JEE-SUNDAY-3D8C7G-20261223-122034-c080002e'
R='80E423AF504C1CB1689ED321317E7A8B6798C5B519A4AE5B2CBF530C5B106ACF'
M='52D8B5BC57B84CAD31FF2677264A7BC6E67D952117A7330FAE5205A821C5921A'
HOLD='HOLD_NOT_AUTHORIZED'
C2='ENG-JEE-SUNDAY-3D8C2-20261221-181157-796f0646'
C2R='0891B3FE76FDD3E7F8197F75E293D0B8912A7B02A6418F7E0F11CC95BEC2FBF3'
C2CSV='87BA5A46C33291B5455FA650F1DE08F1946C08101AE7500969935EADA0CDB873'

def ck(v,m):
    if not v: raise ValueError(m)
def sha(p): return hashlib.sha256(p.read_bytes()).hexdigest().upper()
def load(p): return json.loads(p.read_text(encoding='utf-8-sig'))
def rows(p): return list(csv.DictReader(io.StringIO(p.read_text(encoding='utf-8-sig'))))
def dump(p,x): p.write_text(json.dumps(x,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def csvwrite(p,x):
    with p.open('w',encoding='utf-8-sig',newline='') as f:
        w=csv.DictWriter(f,fieldnames=list(x[0])); w.writeheader()
        for z in x: w.writerow({k:json.dumps(v,ensure_ascii=False,separators=(',',':')) if isinstance(v,(list,dict)) else v for k,v in z.items()})
def both(out,n,x):
    dump(out/(n+'.json'),x); csvwrite(out/(n+'.csv'),x)
def cnt(v): return dict(sorted(collections.Counter(v).items()))
def safe(s): ck(not s.startswith(('/','\\')) and ':' not in s and '\\' not in s and all(x not in ('','.','..') for x in s.split('/')),'unsafe relative path')
def authority(p,receipt,rh,mh,n):
    r=p/receipt; m=p/'Artifact-Inventory-SHA256.csv'
    ck(sha(r)==rh and sha(m)==mh,'authority hash '+p.name)
    mr=rows(m); names={z['RelativePath'] for z in mr}
    ck(len(mr)==len(names)==n,'manifest count '+p.name)
    actual={f.relative_to(p).as_posix() for f in p.rglob('*') if f.is_file()}
    ck(actual==names|{receipt,m.name},'manifest coverage '+p.name)
    for z in mr:
        safe(z['RelativePath']); f=p/z['RelativePath']; ck(f.stat().st_size==int(z['Bytes']) and sha(f)==z['SHA256'],'file hash '+z['RelativePath'])
    rec=load(r); s=p/'Evidence/Verification-Summary.json'
    ck(rec['Status']=='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE' and rec['GenerationExitCode']==0 and rec['ManifestSHA256']==mh and rec['ManifestFiles']==n and sha(s)==rec['SummarySHA256'],'receipt binding '+p.name)
    return rec,load(s),mr

EX_ACTION={
 'SYLLABUS_BOUNDARY':('SCOPE','Confirm exact official syllabus unit and applicable edition; reviewer compares original/context and any proposed alternate against strict assessment scope. If evidence insufficient retain hold; do not relabel enrichment as eligible.'),
 'CROSS_UNIT_MAPPING':('MAPPING','Record primary and secondary unit, concept and chapter against target blueprint; validate mapping in isolated probe under later authorization. Preserve mapping-only disposition; no automatic exclusion or inclusion.'),
 'ACCEPTED_OBJECTIVE_OVERLAP':('DIVERSITY','Compare both original objectives and proposed alternates side by side; independent reviewer must demonstrate distinct reasoning tasks and approved one-version-per-lineage; retain existing overlap hold until documented.'),
 'ACCEPTED_OBJECTIVE_PAIR':('DIVERSITY','Resolve with the corresponding objective-overlap evidence as one paired review task; verify distinct skills for both lineages. Preserve both historical rows, do not double-count pairs or alternate versions.'),
 'PROPOSED_CONCEPT_REMAP':('MAPPING','Check old and proposed concept identity, syllabus scope and chapter compatibility; approve or reject remap in separate decision and later test migration/selection in isolated candidate.'),
 'ORIGINAL_DUPLICATE_OPTION_TEXT':('ITEM_QUALITY','Verify original repeated normalized distractor against accepted correction; independent reviewer verifies four genuinely distinct options, one defensible key and rationale. Original is not silently repaired.')
}
CLAIM_ACTION={
 'CLAIM_UNCONFIRMED':'Find official paper identity, exam session/year, language, code, exact item locator and official final key; compare exact text/options, retain no-authentication hold if missing.',
 'RELATED_ITEM_NOT_EXACT':'Document side-by-side difference from related item; no exact PYQ label. Confirm independently sourced or authorized adaptation and rights; otherwise hold or propose separate no-PYQ alternative.',
 'SECONDARY_LOCATOR_CONFLICT':'Resolve conflicting locator against official paper and final key; preserve both conflicting references in evidence. No exact label without match.',
 'SECONDARY_CORROBORATION_NOT_AUTHENTICATED':'Trace secondary corroboration to official primary paper/item/key; secondary agreement alone insufficient.',
 'PAPER_LOCATED_ITEM_NOT_AUTHENTICATED':'Match exact item, paper code, option order and final key; paper-level locator alone is insufficient.',
 'SECONDARY_YEAR_CONFLICT':'Reconcile conflicting years/session with primary official paper and key; record contradiction rather than silently changing the year.',
 'RECORDED_REFERENCE_CONTRADICTION':'Escalate contradicted claim; preserve original record; separately authorize corrected attribution or non-PYQ alternative only on evidence.',
 'NO_RECORDED_CLAIM_ORIGIN_UNKNOWN':'Establish author/source and rights chain; absence of a PYQ claim does not prove originality.'
}
def historical_regression(official):
    p=official/C2; rp=p/('PREPVIA-ENG-JEE-SUNDAY-3D8C2-Receipt-20261221-181157-796f0646.json'); cp=p/'Comprehensive-Verified-Test-Results.csv'
    ck(sha(rp)==C2R and sha(cp)==C2CSV,'historical regression snapshot hash')
    rc=load(rp); rr=rows(cp); ck(rc['ResultsCSV_SHA256']==C2CSV and rc['Status']=='COMPLETE_WITH_KNOWN_HOLDS_NOT_ACCEPTED' and rc['Expected']==1602 and rc['Passed']==1600 and rc['Failed']==2 and rc['NewFailures']==[] and rc['RecoveredHolds']==[] and rc['IntegrityPass'] and rc['ExactInventory'] and rc['GradleExit']==1 and len(rr)==len({(x['Class'],x['Test']) for x in rr})==1602 and cnt(x['Outcome'] for x in rr)=={'FAIL':2,'PASS':1600},'historical regression results')
    specs=[
      ('Phase4AChemistryContentAuditTest','test09_chemistry_assessment_core_integration_audit','BD869EFA027812D03161DFB269FB931EB970ED0B8938BE8446BD14565D1977A7',380,
       'Must contain 18 pre-configured Chemistry assessments (15 Chapter Tests + 3 Grand Subject Tests) expected:<18> but was:<0>',
       'Trace NEET Chemistry seed/publication filters, chapter route exclusion, DAO and fixture setup separately; compare all 18 static definitions to authorized eligible pool and published fixture state. Inspect exact links/counts/marks, exam and publication conditions. Do not publish held definitions to satisfy the count. States of Matter route hold requires explicit disposition.'),
      ('Phase6A5ProductionAISecurityValidationTest','test14_existingAssessmentEngineUntouched','B78E7555B7278FC5AE793DBB5FAAC6F082C1C93FC2B9D894AEFC6F8BF8F6F935',440,
       'Biology assessments must be present',
       'Trace Biology subject ID, mapping, seed and publication filter versus DAO readiness contract. Compare pristine and isolated authorized fixture; verify real eligible Biology definitions and NEET-only isolation. Do not create artificial live published rows or weaken the assertion.')
    ]
    base=official/'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'/'Candidate'
    inv=official/'PREPVIA-3D8C6A-Handover-20261221-191330-7227637a'/'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'/'Candidate-Tracked-SHA256.csv'
    ck(sha(inv)=='06134C97FEB66CBFDF00C1F8220C04BC3B504FEF7AFD7A403287372AFFF1F2DB','tracked source manifest')
    by={z['Path']:z['SHA256'].upper() for z in rows(inv)}
    out=[]
    for cls,test,h,line,msg,plan in specs:
        full='com.example.'+cls; rel='Candidate/app/build/test-results/testDebugUnitTest/TEST-'+full+'.xml'; xp=p/rel
        ck(sha(xp)==h,'local historical XML snapshot hash')
        cases=[x for x in ET.parse(xp).findall('testcase') if x.get('name')==test and x.get('classname')==full]
        ck(len(cases)==1 and len(cases[0].findall('failure'))==1,'historical XML case')
        f=cases[0].find('failure'); ck(f.get('type')=='java.lang.AssertionError' and f.get('message')=='java.lang.AssertionError: '+msg,'historic assertion message')
        found=[x for x in rr if x['Class']==full and x['Test']==test]; ck(len(found)==1 and found[0]['Outcome']=='FAIL','historic CSV case')
        src='app/src/test/java/com/example/'+cls+'.kt'; ck(src in by and sha(base/src)==by[src],'test source tracked hash')
        excerpt=(base/src).read_text(encoding='utf-8-sig').splitlines()[line-1].strip()
        out.append({'FailureID':full+'::'+test,'HistoricalStatus':'FAIL_UNRESOLVED_NOT_WAIVED','HistoricalReceiptSHA256':C2R,'HistoricalCSV_SHA256':C2CSV,'LocalHistoricalXMLPath':C2+'/'+rel,'LocalHistoricalXML_SHA256':h,'XMLBindingLimit':'Pinned local readback, not a new accepted regressor receipt or fresh run','AssertionAtFailure':msg,'TestSourcePath':src,'TestSourceSHA256':by[src],'AssertionLine':line,'AssertionSourceText':excerpt,'RecoveryInvestigation':plan,'ClosureEvidence':'Separate authorization; reproduce failure on clean disposable candidate, isolate root cause, approve contract-preserving delta, run unchanged named assertion and full suite with all expected IDs, zero unexpected failures/skips, retain mapping/rights/eligibility holds until separately cleared.','RootCauseConfirmed':False,'FreshTestExecuted':False,'Waived':False,'Resolved':False})
    return out

def build(official,kit,out):
    gp=official/G; recipe='PREPVIA-3D8C7G-Receipt-'+G+'.json'
    rec,s,mr=authority(gp,recipe,R,M,23)
    ck(rec['Checkpoint']=='ENG-JEE-SUNDAY.3D.8C.7G' and s['AcademicEvidenceRecords']==508 and s['LogicalQuestionSlotsForPlanningOnly']==342 and s['AllocationRows']==862 and s['AcceptedAuthoritiesVerified']==7 and s['PriorArtifactHashesVerified']==95 and s['MinimumTechnicalShortfallStillOpen']==91 and s['ConditionalConservativeResidualNotUniqueNotApproved']==33,'prior scope')
    a=load(kit/'CTO-Acceptance-7G.json'); ck(a['Checkpoint']==CP and a['AcceptedPriorReceiptSHA256']==R and a['AcceptedPrior']=='ENG-JEE-SUNDAY.3D.8C.7G' and 'I formally accept ENG-JEE-SUNDAY.3D.8C.7G' in a['OwnerDeclaration'] and '3D.8C.7H' in a['OwnerDeclaration'],'CTO authority')
    # Execute only the exact accepted 7G verifier after authenticating its entire manifest.
    if True:
        rebuilt=Path(tempfile.mkdtemp(prefix='PREPVIA-7H-7G-readonly-',dir=out.parent))/'Evidence'
        p=subprocess.run([sys.executable,str(gp/'Verify-Reconciliation-7G.py'),'--official',str(official),'--kit',str(gp),'--out',str(rebuilt)],capture_output=True,text=True,encoding='utf-8',errors='replace')
        ck(p.returncode==0,'7G regeneration failed: '+p.stderr[-1500:])
        evidence_files=[z for z in mr if z['RelativePath'].startswith('Evidence/')]
        ck(len(evidence_files)==18 and len(list(rebuilt.glob('*')))==18,'7G regenerated files')
        for z in evidence_files:
            f=rebuilt/z['RelativePath'][9:]; ck(f.stat().st_size==int(z['Bytes']) and sha(f)==z['SHA256'],'7G regeneration mismatch '+z['RelativePath'])
    e=gp/'Evidence'; es=load(e/'Academic-Evidence-508.json'); lin=load(e/'Logical-Lineage-342.json'); pr=load(e/'Provenance-Rights-Version-Ledger-508.json'); defs=load(e/'Assessment-Reconciliation-31.json'); alloc=rows(e/'Assessment-Allocation-862.csv'); ex=rows(e/'Accepted-6D-Exception-Register-51.csv'); cl=load(e/'Accepted-6D-Same-Concept-Clusters-31.json'); gates=load(e/'Outstanding-Gates.json')
    eb={z['EvidenceID']:z for z in es}; lb={z['LogicalQuestionID']:z for z in lin}; db={z['AssessmentID']:z for z in defs}; rb={z['EvidenceID']:z for z in pr}
    ck(len(es)==len(eb)==len(pr)==len(rb)==508 and set(eb)==set(rb) and len(lin)==len(lb)==342 and len(defs)==len(db)==31 and len(alloc)==862 and len(ex)==51 and len(cl)==31,'accepted evidence accounting')
    ck(all(z['CapacityCredit']==0 and not z['EligibilityAuthorized'] and not z['Activated'] and not z['AcademicReleaseApproval'] and not z['IndependentTeacherApproval'] for z in es),'evidence holds')
    ck(all(z['CapacityCredit']==0 and not z['RightsCleared'] and not z['TeacherApproved'] and not z['AcademicReleaseApproved'] and not z['AuthenticatedExactPYQ'] and not z['EligibilityAuthorized'] and z['FingerprintSHA256']==eb[z['EvidenceID']]['FingerprintSHA256'] for z in pr),'provenance holds')
    ck(all(z['CapacityCredit']=='0' and z['ReleaseEligible']=='False' and z['ReleaseStatus']==HOLD for z in alloc),'allocation holds')
    ck(all(s[k]==0 for k in ('RightsClearances','IndependentTeacherApprovals','AcademicReleaseApprovals','NewCapacityCredited','ReleaseEligibleCount','Activated','NewDraftsAssignedToJeeSunday')) and not s['FreshRegressionExecuted'] and not s['ComprehensiveRegressionAccepted'],'prior release boundary')
    out.mkdir(parents=True,exist_ok=False)
    exq=collections.defaultdict(list); xp=[]; pairs=collections.defaultdict(list)
    for i,x in enumerate(ex,1):
        q=x['QuestionID']; related=x['RelatedQuestionID']; ck(q in lb and (not related or related in lb) and x['Type'] in EX_ACTION and x['EligibilityChangeAuthorized']=='False' and x['CapacityCredit']=='0','exception boundary')
        xid=f'EX-{i:03d}'; role,action=EX_ACTION[x['Type']]; qs=[q]+([related] if related else []); refs=[lb[j] for j in qs]
        for j in qs: exq[j].append(xid)
        pair='|'.join(sorted(qs)) if x['Type'] in ('ACCEPTED_OBJECTIVE_PAIR','ACCEPTED_OBJECTIVE_OVERLAP') else None
        if pair: pairs[pair].append(xid)
        xp.append({'ExceptionID':xid,'HistoricalRow':x,'AffectedLineages':qs,'EvidencePointers':[{'LogicalQuestionID':v['LogicalQuestionID'],'OriginalEvidenceID':v['OriginalEvidenceID'],'OriginalSHA256':v['OriginalFingerprintSHA256'],'AlternateEvidenceID':v['AlternateEvidenceID'],'AlternateSHA256':v['AlternateFingerprintSHA256']} for v in refs],'AssessmentIDs':sorted({aid for v in refs for aid in v['AssessmentIDs']}),'PairedObjectiveTaskKey':pair,'RecoveryGate':role,'ProposedAction':action,'EvidenceRequired':'Fingerprint-bound independent reviewer record, explicit disposition with reason and authority, impacted definition eligibility review; no silent disposition change.','Decision':'PENDING_NOT_GRANTED','HistoricalDispositionUnchanged':True,'CapacityCredit':0,'ReleaseAuthorized':False})
    ck(cnt(x['Type'] for x in ex)=={'ACCEPTED_OBJECTIVE_OVERLAP':12,'ACCEPTED_OBJECTIVE_PAIR':8,'CROSS_UNIT_MAPPING':12,'ORIGINAL_DUPLICATE_OPTION_TEXT':1,'PROPOSED_CONCEPT_REMAP':4,'SYLLABUS_BOUNDARY':14} and len(exq)==45 and len(pairs)==8,'exception grouping')
    pairrows=[{'PairID':f'PAIR-{i:02d}','Lineages':p.split('|'),'HistoricalExceptionIDs':v,'OriginalAndAlternatePointers':[lb[q]['ConditionalReviewPointer'] for q in p.split('|')],'Decision':'PENDING_INDEPENDENT_DIVERSITY_REVIEW','Action':'Compare both original and draft learning objectives, solve without seeing keys, certify distinct reasoning and mutually compatible assessment placement; do not count two versions of one lineage.','CapacityCredit':0} for i,(p,v) in enumerate(sorted(pairs.items()),1)]
    clusters=[]; cq=collections.defaultdict(list)
    for i,c in enumerate(cl,1):
        ids=c['QuestionIDs']; ck(len(ids)==c['Count'] and all(q in lb for q in ids),'cluster members')
        cid=f'CL-{i:02d}'
        for q in ids: cq[q].append(cid)
        clusters.append({'ClusterID':cid,'HistoricalCluster':c,'EvidencePointers':[{'LogicalQuestionID':q,'OriginalEvidenceID':lb[q]['OriginalEvidenceID'],'AlternateEvidenceID':lb[q]['AlternateEvidenceID'],'OriginalConceptID':lb[q]['OriginalConceptID'],'AlternateConceptID':lb[q]['AlternateConceptID']} for q in ids],'ExceptionIDs':sorted({v for q in ids for v in exq.get(q,[])}),'AffectedAssessmentIDs':sorted({aid for q in ids for aid in lb[q]['AssessmentIDs']}),'Action':'Review learning objective, solution path and distractors across all members and alternates; distinguish concept coverage from duplicate objective. Shared concept alone is not exclusion evidence.','Decision':'PENDING_INDEPENDENT_DIVERSITY_REVIEW','CapacityCredit':0})
    both(out,'Exception-Disposition-Plan-51',xp); both(out,'Objective-Pair-Review-8',pairrows); both(out,'Same-Concept-Cluster-Plan-31',clusters)
    rights=[]; claims=[]; review=[]
    for z in pr:
        ev=eb[z['EvidenceID']]; kind=z['RecordType']; q=z['LogicalQuestionID']
        if kind=='HISTORICAL_ORIGINAL':
            action=CLAIM_ACTION[z['HistoricalProvenance']]
            if z['HistoricalClaimRecordedForOriginal']:
                claims.append({**z,'ClaimRecoveryAction':action,'EvidenceToCollect':['Official paper/session/code/language/item locator','Exact stem/options and final answer key comparison','Source evidence hash, date, reviewer and discrepancy assessment','Owner rights decision independently of claim authentication'],'ClaimDecision':'PENDING_UNVERIFIED','ExactPYQLabelAuthorized':False})
        elif kind=='CORRECTION_DRAFT': action='Preserve historical origin review separately. Document creation/change and retained source expression; assess rights to this exact draft. Do not inherit PYQ label, original approval or additional capacity.'
        else: action='Document AI-assisted authorship, creation checkpoint, source basis and rights/terms review; compare scoped originality evidence and assess external-source similarity independently. Never claim historical PYQ or guaranteed global originality.'
        rights.append({**z,'SourceCheckpoint':ev['SourceCheckpoint'],'SourceReceiptSHA256':ev['SourceReceiptSHA256'],'OriginRightsRecoveryAction':action,'RequiredRightsDecisionEvidence':['Identified creator/source and exact version fingerprint','Evidence of permitted use/distribution and any obligations, or documented owner determination','Named accountable rights reviewer, timestamp, decision and reason; escalate uncertainty'],'RightsDecision':'PENDING_NOT_GRANTED','ClaimAuthenticationDoesNotGrantRights':True,'ReviewGate':'INDEPENDENT_ACADEMIC_REVIEW_PENDING','AcademicDecision':'PENDING_NOT_GRANTED','ReleaseDecision':'PENDING_NOT_GRANTED'})
    ck(len(claims)==150 and cnt(x['HistoricalProvenance'] for x in claims)=={'CLAIM_UNCONFIRMED':72,'PAPER_LOCATED_ITEM_NOT_AUTHENTICATED':6,'RECORDED_REFERENCE_CONTRADICTION':3,'RELATED_ITEM_NOT_EXACT':37,'SECONDARY_CORROBORATION_NOT_AUTHENTICATED':13,'SECONDARY_LOCATOR_CONFLICT':14,'SECONDARY_YEAR_CONFLICT':5},'historical PYQ categories')
    for x in lin:
        q=x['LogicalQuestionID']; orig=eb[x['OriginalEvidenceID']]; alt=eb[x['AlternateEvidenceID']] if x['AlternateEvidenceID'] else None; pointer=eb[x['ConditionalReviewPointer']]
        review.append({'LogicalQuestionID':q,'RecordKind':x['RecordKind'],'PriorDisposition':x['Disposition'],'OriginalEvidenceID':orig['EvidenceID'],'OriginalFingerprint':orig['FingerprintSHA256'],'OriginalKey':x['OriginalKey'],'AlternateEvidenceID':alt['EvidenceID'] if alt else None,'AlternateFingerprint':alt['FingerprintSHA256'] if alt else None,'AlternateKey':x['AlternateKey'],'PlanningReviewPointer':pointer['EvidenceID'],'CandidateFingerprintForReviewOnly':pointer['FingerprintSHA256'],'ExceptionIDs':exq.get(q,[]),'ClusterIDs':cq.get(q,[]),'AssessmentIDs':x['AssessmentIDs'],'HistoricalClaimRecorded':rb[orig['EvidenceID']]['HistoricalClaimRecordedForOriginal'],'ReviewAction':'Independent subject expert solves selected version without key, verifies explanation, unique correct option and plausible distractors, syllabus, difficulty, learning objective and any linked exception; compare original and alternate where present. Record version-specific accept/reject/revise; CTO selection and release are separate.','ReviewerIdentity':None,'Decision':None,'DecisionEvidenceSHA256':None,'SelectedForRelease':False,'NewCapacityCredit':0,'EligibilityAuthorized':False})
    both(out,'Provenance-Rights-Action-Ledger-508',rights); both(out,'Historical-PYQ-Claim-Recovery-150',claims); both(out,'Independent-Academic-Review-Queue-342',review)
    assess=[]; residual=[]; riskmap=collections.defaultdict(list); covered=set()
    mapping=gates['LegacyMappingsHeld']; mapby={v['AssessmentID']:v for v in mapping}; special={v['AssessmentID']:v for v in gates['SpecialModeHolds']}
    for d in defs:
        aid=d['AssessmentID']; aa=[z for z in alloc if z['AssessmentID']==aid]; qs={z['LogicalQuestionID'] for z in aa}; held={z['LogicalQuestionID'] for z in aa if z['HistoricalExceptionRisk']=='True'}
        ck(qs==set(d['ScopeAdjustedOriginalIDs'])|set(d['AssignedNewDraftIDs']) and held==set(d['ExceptionRiskIDs']) and len(qs)==len(aa),'allocation mapping')
        req=int(d['Requested']); c=d['ConditionalConservativeShortfallNotApproved']; route=d['RefinedDisposition']=='HOLD_ROUTE'; ck((c is None)==route,'route scenario')
        if c:
            ck(c==len(held),'residual membership match')
            for q in sorted(held): riskmap[q].append(aid)
            residual.append({'AssessmentID':aid,'Subject':d['Subject'],'Requested':req,'ConservativeConditionalPool':d['ConditionalCountIfHistoricalExceptionHoldsRetainedAndAllAssignedDraftsCleared'],'ConditionalResidualNotUnique':c,'HistoricalRiskLineages':sorted(held),'PotentialRecoveryIfAllSeparatelyClearedHypothetical':len(held),'AdditionalUniqueDraftRequirementDetermined':False,'NewCapacityCredit':0})
        assess.append({'AssessmentID':aid,'Subject':d['Subject'],'Requested':req,'ExistingDisposition':d['RefinedDisposition'],'ExistingFinding':d['AdditionalFinding'],'StaticSeed':d['StaticSeed'],'OriginalScopeCount':int(d['ScopeAdjustedCount']),'DirectNewDraftCount':d['AssignedNewDraftCount'],'AllocationRecords':len(aa),'HistoricalRiskLineages':sorted(held),'AllLinkedExceptionIDs':sorted({v for q in qs for v in exq.get(q,[])}),'AllLinkedClusterIDs':sorted({v for q in qs for v in cq.get(q,[])}),'ConditionalBaselineShortfallNotApproved':d['ConditionalBaselineShortfallNotApproved'],'ConditionalConservativeResidualNotUnique':c,'MinimumTechnicalShortfallStillOpen':d['CurrentTechnicalShortfallStillOpenNoCredit'],'LegacyMappingHold':mapby.get(aid),'SpecialModeHold':special.get(aid),'ClosureEvidence':'Verify requested count and blueprint, one approved version per distinct lineage, academic and rights decisions, valid mapping/route, deterministic eligibility pool, no cross-exam leakage; runtime selection and publication separately authorized. Preserve any special mode hold.','EligibilityAuthorized':False,'ReleaseApproved':False,'Activated':False,'CapacityCredit':0,'DispositionUnchanged':True})
    ck(len(residual)==16 and sum(x['ConditionalResidualNotUnique'] for x in residual)==33 and len(riskmap)==20 and sum(len(v) for v in riskmap.values())==33 and sum(x['MinimumTechnicalShortfallStillOpen'] for x in assess)==91,'residual scenario')
    risk=[{'LogicalQuestionID':q,'AffectedResidualAssessmentIDs':sorted(aids),'ConditionalDefinitionMemberships':len(aids),'ExceptionIDs':exq.get(q,[]),'ReviewPointer':lb[q]['ConditionalReviewPointer'],'OriginalFingerprint':lb[q]['OriginalFingerprintSHA256'],'AlternateFingerprint':lb[q]['AlternateFingerprintSHA256'],'Interpretation':'One existing historical lineage with one or more risk memberships in conservative scenario; not additional authoring requirement or restoration authorization.','CapacityCredit':0,'EligibilityAuthorized':False} for q,aids in sorted(riskmap.items())]
    both(out,'Assessment-Approval-Gate-Plan-31',assess); both(out,'Conditional-Residual-Definitions-16',residual); both(out,'Conditional-Residual-Existing-Lineages-20',risk)
    mp=[]
    for m in mapping:
        mp.append({**m,'Action':'Verify canonical chapter against approved curriculum and concept relations; plan read-only/isolated selector probe with old and proposed IDs, exact requested counts, eligible distinct lineages, no JEE leakage, no mutation of sealed/production sources.','DecisionRequired':'Separate mapping approval and candidate integration authorization after documented probe.','ProbeExecuted':False,'CapacityCredit':0})
    ck(len(mp)==9 and all(not m['MappingChanged'] and not m['EligibilityAuthorized'] for m in mp),'mapping holds')
    both(out,'Legacy-Mapping-Recovery-9',mp)
    grand=db['asmt_neet_biology_grand_simulation']; covered=cnt(eb[lb[q]['OriginalEvidenceID']]['Question']['ChapterID'] for q in grand['ScopeAdjustedOriginalIDs']); missing=gates['GrandCoverageAdditionalPlanningReserveNotApproved']
    ck(len(covered)==30 and missing==['chap_neural','chap_biodiversity'] and not set(missing)&set(covered),'grand coverage')
    reserve=[{'AssessmentID':grand['AssessmentID'],'MissingChapterID':q,'CurrentHistoricalScopeMemberships':0,'ChapterCoverageFinding':'30_OF_32_CHAPTERS_NEURAL_AND_BIODIVERSITY_EMPTY','RequiredAction':'Audit approved curriculum scope and existing eligible bank for exact chapter/mapping first; quantify blueprint allocation only after mapping and eligibility reconciliation; if verified gap persists, request separately authorized original draft development.','AdditionalAuthoringCount':None,'ReserveApproved':False,'NewDraftsAuthored':0,'CapacityCredit':0} for q in missing]
    both(out,'Grand-Coverage-Reserve-Plan-2',reserve)
    dump(out/'Special-Mode-Recovery-4.json',[{**v,'Action':{'HOLD_PERSONALIZED_MODE':'Define mastery/recovery selector evidence and learner-specific test fixture; no generic pool treated as personalized approval.','HOLD_FULL_SYLLABUS_COVERAGE':'Resolve 2 exact missing chapter IDs and verify full grand blueprint, no inferred approval from 195 historical members.','HOLD_PYQ_PROVENANCE':'Require authenticated exact PYQ and distinct rights disposition before any PYQ-only selection.','HOLD_ROUTE':'Maintain route exclusion; verify official scope and route contract; separate authorization required, no computed shortage for excluded route.'}[v['Disposition']],'Decision':'PENDING_NOT_GRANTED','Activated':False} for v in special.values()])
    regr=historical_regression(official); ck([x['FailureID'] for x in regr]==s['HistoricalFailureIDs'],'failure identity')
    both(out,'Historical-Regression-Recovery-2',regr)
    chain=load(e/'Authority-Chain-7.json')+[{'Checkpoint':s['Checkpoint'],'Directory':G,'ReceiptFile':recipe,'ReceiptSHA256':R,'ManifestSHA256':M,'ManifestRowsVerified':23,'SummarySHA256':rec['SummarySHA256'],'PriorReceiptSHA256':s['PriorAcceptedReceiptSHA256'],'OwnerReceiptStatus':rec['Status'],'AcceptedUnderCTODecision':True}]
    ck(len(chain)==8 and sum(x['ManifestRowsVerified'] for x in chain)==118,'authority count')
    dump(out/'Authority-Chain-8.json',chain)
    # All gates are proposed later steps, not executable release actions.
    gate_defs=[
      ('G01','Preserve authority and explicit scope','CTO / engineering custodian',[],'Verify receipts and immutable source, keep 7H evidence only.','Accepted 7H owner checkpoint and separate CTO authorization for next work.'),
      ('G02','Official syllabus / strict scope','Academic scope lead',['G01'],'Obtain verifiable official applicable syllabus archive, record date/URL/hash; preserve NEET 2026 provisional basis until verified update. Evaluate 14 scope rows and cross-unit/remap boundaries.','Signed scope decisions with exact version and definition IDs; unresolved holds remain.'),
      ('G03','Historical attribution and origin rights','Owner / rights reviewer',['G01'],'Resolve 150 claim records and all 508 version rights records; keep historical claims and draft attributions separate.','Per-version signed origin/rights disposition, primary paper/key for exact PYQ when applicable; uncertainty blocks eligibility.'),
      ('G04','Independent academic quality/diversity','Independent subject experts',['G01','G02'],'Review 342 lineage tasks, alternate versions, 51 exception rows, 8 pairs, 31 clusters; independently solve and assess content, not merely rerun fingerprints.','Fingerprint-specific signed decision and exception disposition; reject/revise/hold explicitly. No AI or CTO technical checkpoint impersonates independent review.'),
      ('G05','Selection decisions and capacity reconciliation','CTO / academic release lead',['G02','G03','G04'],'Select at most one reviewed approved version per lineage; recalculate 31 definition pools and conditional risk membership, preserve counts. Identify actual unique deficit only after held items resolved.','Explicit selection decisions, authorized rights and academic decisions, actual unique deficits; separate authoring authority for any additional drafts.'),
      ('G06','Mappings, routes and special modes','Assessment architect / QA',['G05'],'Plan 9 mapping probes, 4 special-mode checks, 2 missing grand chapter scopes; isolate JEE PCM and NEET-only Biology.','Separate approved mapping/route plan, reproducible selector probe and review of required question counts.'),
      ('G07','Isolated engineering recovery','Android/database/security leads',['G06'],'Use disposable candidate and synthetic fixtures only under separate authorization. Investigate exact two historical assertions; review narrowly scoped deltas, migration, rollback and access/security.','Prior tests unchanged or separately justified/authorized contract-preserving test change; root cause and fresh targeted results, no production mutations.'),
      ('G08','Fresh complete regression and isolation','QA / security',['G07'],'Run full test inventory with exact expected IDs and all existing native/host suites, fresh runtime JEE PCM and NEET isolation including Biology rejection, routes, selection, restore, scoring and permissions.','Fresh accepted all required tests, zero failures/no silent skips, no unresolved historical failure or waiver.'),
      ('G09','Release decision and promotion','CTO / release manager',['G08'],'Review provenance, rights, academic selection, technical evidence and rollback; explicit separate eligibility, activation and production release authorization.','Signed release receipt and scoped promotion decision; no implicit activation.')
    ]
    plan=[{'GateID':gid,'Gate':name,'AccountableRoleProposed':role,'DependsOn':deps,'Action':action,'ClosureEvidence':closure,'Status':'OPEN_NOT_AUTHORIZED','DecisionGranted':False} for gid,name,role,deps,action,closure in gate_defs]
    dump(out/'Approval-Gate-Recovery-Plan.json',plan)
    dump(out/'Decision-Record-Template.json',{'Purpose':'Blank template only; not an approval or authorization. Keep independent decisions separate.','DecisionCategory':None,'GateID':None,'EvidenceID':None,'LogicalQuestionID':None,'QuestionFingerprintSHA256':None,'RelatedExceptionIDs':[],'ReviewerName':None,'ReviewerRoleAndIndependence':None,'Decision':None,'Reason':None,'SupportingArtifactPathsAndSHA256':[],'ScopeAndAssessmentIDs':[],'Timestamp':None,'SignedDecisionEvidenceSHA256':None,'ApprovingAuthority':None,'CapacityCredit':0,'EligibilityAuthorized':False,'Activated':False})
    dump(out/'Outstanding-Gates-From-7G.json',gates)
    (out/'Accepted-6D-Exception-Register-51.csv').write_bytes((e/'Accepted-6D-Exception-Register-51.csv').read_bytes())
    (out/'Accepted-6D-Same-Concept-Clusters-31.json').write_bytes((e/'Accepted-6D-Same-Concept-Clusters-31.json').read_bytes())
    authority(gp,recipe,R,M,23)
    summary={'Checkpoint':CP,'Status':'RECOVERY_PLAN_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','PriorAcceptedReceiptSHA256':R,'PriorManifestSHA256':M,'AcceptedAuthoritiesVerified':8,'PriorArtifactHashesVerified':118,'Prior7GEvidenceFilesRegenerated':18,'AcademicEvidenceRecords':508,'LogicalQuestionSlots':342,'CumulativeOriginalDrafts':91,'HistoricalExceptionRows':51,'ExceptionAffectedLineages':45,'ExceptionTypeCounts':cnt(x['Type'] for x in ex),'ObjectivePairs':8,'SameConceptClusters':31,'VersionRightsActionRows':508,'HistoricalClaimRecoveryRows':150,'HistoricalClaimCategoryCounts':cnt(x['HistoricalProvenance'] for x in claims),'HistoricalWithoutClaim':101,'IndependentReviewQueueLineages':342,'AssessmentDefinitions':31,'AssessmentAllocationRows':862,'RequestedQuestionCountsPreserved':31,'LegacyMappingHolds':9,'SpecialModeHolds':4,'GrandCoverageChaptersRepresented':30,'GrandCoverageMissing':missing,'GrandCoverageReserveApproved':False,'ConditionalConservativeResidualNotUnique':33,'ConditionalResidualDefinitions':16,'ExistingRiskLineagesInResidualDefinitions':20,'AdditionalUniqueDraftRequirementDetermined':False,'MinimumTechnicalShortfallStillOpen':91,'BaselineDraftSlotsNotYetAuthored':0,'NewOriginalDraftsAuthored':0,'ProposedApprovalGates':len(plan),'ApprovalGatesClosed':0,'NewCapacityCredited':0,'AuthenticatedExactPYQ':0,'RightsClearances':0,'IndependentTeacherApprovals':0,'AcademicReleaseApprovals':0,'EligibilityAuthorized':False,'Activated':0,'TrackedCandidateFilesReverified':473,'TrackedCandidateMismatches':0,'JeeSundayStaticSubjects':s['JeeSundayStaticSubjects'],'JeeSundayPaperContractSHA256':s['JeeSundayPaperContractSHA256'],'NewDraftsAssignedToJeeSunday':0,'FreshJeeEndToEndIsolationTestExecuted':False,'TargetedNativeAccepted':503,'HostAccepted':444,'ComprehensivePassed':1600,'ComprehensiveExpected':1602,'HistoricalFailureIDs':s['HistoricalFailureIDs'],'HistoricalFailureCount':2,'HistoricalFailuresResolved':0,'HistoricalFailuresWaived':0,'FreshRegressionExecuted':False,'ComprehensiveRegressionAccepted':False,'ScopeBasis':'Accepted NEET UG 2026 provisional for 2027; no fresh source/official syllabus verification in this planning checkpoint.','RuntimeSourceModified':False,'ProductionDatabaseModified':False,'AssessmentCountChanged':False,'ProductionPromotion':False,'Limits':'Read-only recovery planning, no fresh academic adjudication, external rights determination, teacher approval, root-cause confirmation, authoring, scope decision, eligibility or release. 20 existing risk lineages account for 33 conditional definition memberships, not new unique capacity.'}
    dump(out/'Verification-Summary.json',summary); print(json.dumps(summary,ensure_ascii=True))

if __name__=='__main__':
    p=argparse.ArgumentParser(); p.add_argument('--official',type=Path,required=True); p.add_argument('--kit',type=Path,required=True); p.add_argument('--out',type=Path,required=True); a=p.parse_args(); build(a.official,a.kit,a.out)

