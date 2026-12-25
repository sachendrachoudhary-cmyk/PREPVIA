import argparse, collections, csv, functools, hashlib, json, re, runpy, subprocess, sys, tempfile
from pathlib import Path
from pypdf import PdfReader
CP='ENG-JEE-SUNDAY.3D.8C.7M'
L='ENG-JEE-SUNDAY-3D8C7L-20261223-185424-275dd2af'
LR='BDD4DD3F700BA1EB0FC3AF8374CC579A7BFF964B2FF92DB09A4D9697383FA9A6'
LM='824F3197808DF7A200AD0DDBB5984D02912E7592387D55A9443B219079E2BC54'
G='ENG-JEE-SUNDAY-3D8C7G-20261223-122034-c080002e'
K='ENG-JEE-SUNDAY-3D8C7K-20261223-182633-91d9c131'
J='ENG-JEE-SUNDAY-3D8C7J-20261223-131044-870e77ea'
CDN='https://cdnbbsr.s3waas.gov.in/s37bc1ec1d9c3426357e69acd5bf320061/uploads/2022/02/'
BOOKS=[('2022021530.pdf','375A71E294B979FDBBE3837374ED4293A1F2A2D44E7828A24A466F16A49B0D0D',44,'Hindi+English; English column inspected',1,'https://neet.nta.nic.in/document/eng-hindi-set-e1-neet-qp-2020/'),('2022021555.pdf','5B6D11DFAA2918E6E638DA7A178CBC41A26573967E76C6D1F0E352D533F715F4',24,'English',2,'https://neet.nta.nic.in/document/english-set-e1-neet-qp-2020/')]
# Each observation is a manual comparison of two independently archived language editions.
VIS=[
('q_anat_pyq_5',29,8,5,'Same-year related objective: the booklet asks for a false statement about heartwood and sapwood; its false statement concerns sapwood position, whereas the stored item asks about heartwood water conduction. Stem and options differ.','RELATED_NOT_EXACT'),
('q_b1_men_1',54,13,7,'Same-year endocrine objective; the booklet offers high estrogen but not an LH surge. The stored item specifically asks for the immediate ovulation trigger and keys the LH surge. Different options and focus; no key transfer.','RELATED_NOT_EXACT'),
('q_breath_3',19,5,3,'Cross-year lead: booklet tests an incorrect oxygen-transport statement, including pH and carbon dioxide; stored 2019 claim asks for conditions favoring dissociation. Not the same task or choices.','CROSS_YEAR_RELATED_NOT_EXACT'),
('q_morph_flow_1',20,5,3,'Same-year close correspondence. Stored stem specifies sunflower; booklet does not. The last two options are interchanged. Correct concept agrees, but ordered options and wording differ; scientific limitations remain.','CLOSE_NONEXACT'),
('q_plant_king_1',50,12,7,'Same-year close correspondence on floridean starch; common correct compound pair, moved from source position 2 to stored A, different distractors and stem wording.','CLOSE_NONEXACT'),
('q_repro_4',5,2,2,'Cross-year lead: booklet asks which paired methods involve embryo transfer; the stored 2022 claim focuses on the more-than-eight-blastomere transfer category. Different question and choices.','CROSS_YEAR_RELATED_NOT_EXACT')]
# (lineage, source year, code, number, session). These are accepted secondary locators, not item matches.
ALT=[
('q_b2_human_ev_1',2019,'P4',59,'main'),('q_biotech_pcr_1',2021,'M1',127,'main'),('q_biotech_vec_1',2021,'M1',150,'main'),
('q_breath_4',2022,'Q6',155,'unspecified'),('q_excr_pyq_5',2023,'A1',186,'phase2'),
('q_hh_pyq_graft_rejection_neet2019',2019,'Q1',77,'main'),('q_hh_pyq_graft_rejection_neet2019',2019,'P1',162,'main'),
('q_hh_pyq_widal_neet2020',2019,'R3',142,'main'),('q_loco_dis_1',2020,'Z6',79,'phase2'),
('q_loco_sarco_1',2021,'M1',187,'main'),('q_loco_skel_1',2019,'P1',180,'main'),('q_loco_slide_1',2022,'W6',163,'unspecified'),
('q_lw_cat_1',2021,'M1',161,'main'),('q_lw_cat_1',2021,'N3',151,'main'),('q_lw_nom_1',2019,'P1',144,'main'),
('q_morph_aest_1',2023,'F4',128,'main'),('q_morph_fam_1',2023,'F5',121,'main'),('q_pg_eth_1',2023,'G2',124,'main'),
('q_pg_plas_1',2021,'M1',115,'main'),('q_so_conn_1',2023,'E1',168,'main'),('q_so_junc_1',2021,'M1',194,'main'),
('q_so_junc_1',2021,'M1',195,'main'),('q_srp_pyq_perisperm_neet2021',2019,'P1',128,'main')]
DIRECT=[('q_b2_human_ev_1',2019,'Q4',177,'main')]
def ck(v,m):
    if not v: raise ValueError(m)
def digest(b): return hashlib.sha256(b).hexdigest().upper()
def sha(p): return digest(p.read_bytes())
def load(p): return json.loads(p.read_text(encoding='utf-8-sig'))
def dump(p,x): p.write_text(json.dumps(x,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def both(out,name,x):
    dump(out/(name+'.json'),x)
    with (out/(name+'.csv')).open('w',encoding='utf-8-sig',newline='') as f:
        w=csv.DictWriter(f,fieldnames=list(x[0])); w.writeheader()
        for z in x: w.writerow({k:json.dumps(v,ensure_ascii=False,separators=(',',':')) if isinstance(v,(list,dict)) else v for k,v in z.items()})
def auth(p):
    rn='PREPVIA-3D8C7L-Receipt-'+L+'.json'; mp=p/'Artifact-Inventory-SHA256.csv'
    ck(sha(p/rn)==LR and sha(mp)==LM,'prior authority hashes')
    with mp.open(encoding='utf-8-sig',newline='') as f: rs=list(csv.DictReader(f))
    ids={x['RelativePath'] for x in rs}
    ck(len(rs)==len(ids)==33 and {f.relative_to(p).as_posix() for f in p.rglob('*') if f.is_file()}==ids|{rn,mp.name},'prior file coverage')
    for z in rs:
        rel=z['RelativePath']; ck(rel and not re.search(r'(^/|(^|/)\.\.?(/|$)|\\|:)',rel),'unsafe path')
        f=p/rel; ck(f.is_file() and f.stat().st_size==int(z['Bytes']) and sha(f)==z['SHA256'],'prior file mismatch '+rel)
    rec=load(p/rn); s=p/'Evidence/Verification-Summary.json'
    ck(rec['Status']=='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE' and rec['GenerationExitCode']==0 and rec['ManifestSHA256']==LM and rec['ManifestFiles']==33 and rec['SummarySHA256']==sha(s),'prior receipt fields')
    return load(s),rs
def plan(root,kit,out,make_observations=False):
    lp=root/L; prior,mrows=auth(lp)
    # Execute only the manifest-hashed prior builder, which verifies its own accepted chain before use.
    funcs=runpy.run_path(str(lp/'Build-7L-PrimaryRecovery.py'))
    if not make_observations:
        with tempfile.TemporaryDirectory(prefix='PREPVIA-7M-prior-',dir=out.parent) as td:
            po=Path(td)/'Evidence'
            proc=subprocess.run([sys.executable,str(lp/'Build-7L-PrimaryRecovery.py'),'--official',str(root),'--kit',str(lp),'--out',str(po)],capture_output=True,text=True,encoding='utf-8',errors='replace')
            ck(proc.returncode==0,'prior 7L regeneration: '+proc.stderr[-4000:])
            expect=[x for x in mrows if x['RelativePath'].startswith('Evidence/')]
            ck(len(expect)==18 and len(list(po.rglob('*.*')))==18,'prior evidence count')
            for z in expect:
                p=po/z['RelativePath'][9:]; ck(sha(p)==z['SHA256'] and p.stat().st_size==int(z['Bytes']),'prior regeneration '+z['RelativePath'])
    acceptance=load(kit/'CTO-Acceptance-7L.json')
    ck(acceptance['AcceptedCheckpoint']=='ENG-JEE-SUNDAY.3D.8C.7L' and acceptance['AcceptedReceiptSHA256']==LR and acceptance['AcceptedManifestSHA256']==LM and acceptance['AuthorizedNextCheckpoint']==CP,'CTO acceptance binding')
    claims=load(lp/'Evidence/Historical-Claim-Carry-Forward-150.json')
    tiers=collections.Counter(r['PriorityTier'] for r in claims)
    ck(len(claims)==150 and len({r['LogicalQuestionID'] for r in claims})==150 and tiers=={'P1':28,'P2':50,'P3':72},'claim tiers')
    p2={r['LogicalQuestionID']:r for r in claims if r['PriorityTier']=='P2'}
    routes=collections.Counter(r['PriorClaimDisposition']['RecoveryRouteProposed'] for r in p2.values())
    ck(routes=={'ASSESS_RELATED_ITEM_NOT_EXACT':37,'PROMOTE_SECONDARY_EVIDENCE_TO_PRIMARY':13},'P2 route counts')
    orig={x['LogicalQuestionID']:x for x in load(root/G/'Evidence/Academic-Evidence-508.json') if x['RecordType']=='HISTORICAL_ORIGINAL'}
    ck(len(orig)==251,'originals')
    for r in claims: ck(orig[r['LogicalQuestionID']]['FingerprintSHA256']==r['FingerprintSHA256'],'fingerprint '+r['LogicalQuestionID'])
    source_inventory=[]; bookreaders=[]
    def images(pg): return [digest(im.data) for im in pg.images]
    for f,h,n,lang,imgcount,url in BOOKS:
        p=kit/'Sources'/f; ck(sha(p)==h,'source hash '+f); reader=PdfReader(p); ck(len(reader.pages)==n,'source pages '+f)
        cover=images(reader.pages[0]); ck(len(cover)==imgcount,'embedded image count')
        source_inventory.append({'File':f,'SHA256':h,'Bytes':p.stat().st_size,'Exam':'NEET-UG','Year':2020,'Code':'E1','PDFPages':n,'Language':lang,'OfficialURL':CDN+f,'OfficialArchivePage':url,'Acquisition':'OWNER_DOWNLOADED_ORIGINAL_FILENAME','CoverEmbeddedImageSHA256':cover,'PublisherDigitalSignatureValidated':False})
        bookreaders.append(reader)
    keys={}
    for f,h,y,c,n,url in funcs['SOURCES']:
        if c=='KEY':
            p=lp/'Sources'/f; ck(sha(p)==h,'key authority '+f); keys[y]=(PdfReader(p),f,h)
    p=root/J/'Sources'/funcs['KEY20']; ck(sha(p)==funcs['KEY20SHA'],'2020 key authority'); keys[2020]=(PdfReader(p),p.name,funcs['KEY20SHA'])
    @functools.lru_cache(maxsize=None)
    def keypage(y,code,session):
        reader,f,h=keys[y]
        if session=='phase2':
            ck(y in (2020,2023),'unsupported phase')
            match=[]; date='14-10-2020' if y==2020 else '06.06.2023'
            for i,t in enumerate(funcs['extracted_pages'](reader),1):
                m=re.search(r'BOOK\s*:\s*(\w+)' if y==2020 else r'BOOK CODE\s*:\s*(\w+)',t)
                if not m or m[1]!=code or date not in t: continue
                if y==2020:
                    pairs=[(int(a),b) for a,b in re.findall(r'^\s*(\d+)\s+([0-9A-Z]+)\s*$',t,re.M)]
                else:
                    pairs=[]
                    for line in t.splitlines():
                        if line.strip().startswith('|'):
                            vals=[v.strip() for v in line.strip().strip('|').split('|')]
                            if len(vals)==16 and all(vals[k].isdigit() for k in range(0,16,2)): pairs.extend((int(vals[k]),vals[k+1]) for k in range(0,16,2))
                n=180 if y==2020 else 200
                ck(len(pairs)==len(dict(pairs))==n and set(dict(pairs))==set(range(1,n+1)),'phase 2 full key coverage')
                match.append((i,dict(pairs),digest(t.encode('utf-8'))))
            ck(len(match)==1,'unique phase 2 key page'); i,m,th=match[0]; session_label='2020-10-14' if y==2020 else '2023-06-06'
        else:
            ck((y==2022 and session=='unspecified') or (y!=2022 and session=='main'),'session binding')
            i,m,th=funcs['key_table'](reader,y,code); session_label={2019:'2019-05-05',2020:'2020-09-13',2021:'2021-09-12',2022:'2022 key SET header; exam date not stated on page',2023:'2023-05-07'}[y]
        return f,h,i,m,th,session_label
    def lookup(y,c,n,s):
        f,h,i,m,th,session=keypage(y,c,s)
        return {'FinalKeyFile':f,'FinalKeySHA256':h,'FinalKeyPDFPage':i,'FinalKeyPageTextSHA256':th,'FinalKeyCode':c,'FinalKeyQuestionNumber':n,'FinalKeyRawEntry':m[n],'FinalKeySession':session,'KeyTransferAuthorized':False,'KeyAloneCannotEstablishItemIdentity':True}
    def bind(q):
        o=orig[q]; return {'LogicalQuestionID':q,'EvidenceID':o['EvidenceID'],'FingerprintSHA256':o['FingerprintSHA256'],'RecordedYear':p2[q]['PriorClaimDisposition']['RecordedYear'],'OriginalKeyLabels':[i['Label'] for i in o['Question']['Options'] if i['Correct']]}
    vis=[]
    for q,num,bp,ep,note,finding in VIS:
        page=[]
        for spec,reader,idx in zip(BOOKS,bookreaders,(bp,ep)):
            f,h,n,lang,count,url=spec; im=images(reader.pages[idx-1]); ck(len(im)==count,'embedded images '+f)
            page.append({'BookletFile':f,'BookletSHA256':h,'Language':lang,'PDFPage':idx,'EmbeddedImageSHA256':im})
        row={**bind(q),'BookletYear':2020,'BookletCode':'E1','QuestionNumber':num,'Pages':page,'VisualFinding':note,'Finding':finding,'MatchingLocatorInBothCheckedEditions':True,'StemAndOrderedOptionsExact':False,'ManualDeskComparison':True,'SemanticComparisonIndependentlyReperformed':False,**lookup(2020,'E1',num,'main'),'ExactPYQAuthenticated':False,'ClaimChanged':False}
        vis.append(row)
    obs=[{k:r[k] for k in ('LogicalQuestionID','BookletYear','BookletCode','QuestionNumber','Pages','VisualFinding','Finding')} for r in vis]
    if make_observations:
        dump(kit/'Visual-Page-Observations.json',obs); return
    ck(obs==load(kit/'Visual-Page-Observations.json'),'manual page evidence binding')
    def ko(spec,recorded):
        q,y,c,n,s=spec
        claim=p2[q]['PriorClaimDisposition']
        if recorded: ck(str(y)==claim['RecordedYear'] and re.search(r'Code\s+'+c+r'\s+(?:Q|Question\s+)'+str(n)+r'\b',claim['RecordedReference']),'exact recorded locator')
        else:
            ev=claim['HistoricalClaimRecord']['HistoricalEvidence']
            ck(c in ev and str(n) in ev,'secondary locator binding '+q)
        return {**bind(q),'SourceYear':y,'Finding':'RECORDED_LOCATOR_KEY_ONLY' if recorded else 'SECONDARY_ALTERNATE_LOCATOR_KEY_ONLY','CrossYear':str(y)!=claim['RecordedYear'],'BookletItemRecovered':False,'StemMatchEstablished':False,'OrderedOptionsMatchEstablished':False,**lookup(y,c,n,s),'ExactPYQAuthenticated':False,'ClaimChanged':False}
    direct=[ko(x,True) for x in DIRECT]; alt=[ko(x,False) for x in ALT]
    vids={x['LogicalQuestionID'] for x in vis}; dids={x['LogicalQuestionID'] for x in direct}; aids={x['LogicalQuestionID'] for x in alt}; evidence_ids=vids|dids|aids
    ck(len(vis)==len(vids)==6 and len(direct)==1 and len(alt)==23 and len(aids)==20,'evidence coverage')
    carry=[]; selected=[]
    for r in claims:
        q=r['LogicalQuestionID']; v=[x for x in vis if x['LogicalQuestionID']==q]; d=[x for x in direct if x['LogicalQuestionID']==q]; a=[x for x in alt if x['LogicalQuestionID']==q]
        if q not in p2: f='NOT_P2_CARRIED_WITHOUT_NEW_ADJUDICATION'
        elif v: f='RELATED_PRIMARY_BOOKLET_ITEM_OBSERVED_NOT_EXACT'
        elif d: f='RECORDED_LOCATOR_KEY_ONLY_ITEM_NOT_RECOVERED'
        elif a: f='SECONDARY_ALTERNATE_KEY_ONLY_ITEM_NOT_RECOVERED'
        else: f='NO_NEW_PRIMARY_ITEM_OR_KEY_LOCATOR_EVIDENCE'
        z={'LogicalQuestionID':q,'EvidenceID':r['EvidenceID'],'FingerprintSHA256':r['FingerprintSHA256'],'PriorityTier':r['PriorityTier'],'Prior7LClaimRecord':r,'NewFinding':f,'RelatedBookletEvidence':v,'RecordedLocatorKeyOnlyEvidence':d,'AlternateKeyOnlyEvidence':a,'ClaimHistoryPreserved':True,'AttributionChanged':False,'ExactPYQAuthenticated':False,'OriginDecisionGranted':False,'RightsCleared':False,'PYQLabelAuthorized':False,'EligibilityAuthorized':False,'CapacityCredit':0,'NextAction':('Recover exact item/session/language or independently assess source relationship with explicit origin and rights decisions. Preserve existing academic and release holds.' if q in p2 else r['NextAction'])}
        carry.append(z)
        if q in p2: selected.append(z)
    impacts=load(lp/'Evidence/Assessment-Impact-31.json'); alloc=load(root/K/'Evidence/Assessment-Allocation-Governance-862.json')
    impact=[]
    for a in impacts:
        m=[x for x in alloc if x['AssessmentID']==a['AssessmentID']]; ids={x['LogicalQuestionID'] for x in m}
        impact.append({'AssessmentID':a['AssessmentID'],'RequestedCountUnchanged':a['RequestedCountUnchanged'],'AllocationMemberships':len(m),'P2Members':len(ids&set(p2)),'RelatedBookletLeadMembers':len(ids&vids),'RecordedKeyOnlyMembers':len(ids&dids),'AlternateKeyOnlyMembers':len(ids&aids),'P2MembersWithoutNewEvidence':len(ids&(set(p2)-evidence_ids)),'PriorAssessmentImpact':a,'ReleaseStatus':'HOLD_NOT_AUTHORIZED','Credits':0})
    ck(len(impact)==31 and sum(x['AllocationMemberships'] for x in impact)==862,'assessment allocation')
    out.mkdir(parents=True,exist_ok=False)
    both(out,'Official-Source-Inventory-2',source_inventory)
    both(out,'Related-Booklet-Comparisons-6',vis)
    both(out,'Recorded-Locator-Key-Only-1',direct)
    both(out,'Alternate-Locator-Key-Only-23',alt)
    both(out,'Priority2-Reconciliation-50',selected)
    both(out,'Historical-Claim-Carry-Forward-150',carry)
    both(out,'Assessment-Impact-31',impact)
    dump(out/'Remaining-Source-Holds.json',{'2016-2018':'No new official CBSE primary booklet/key acquired; related secondary leads retained.','2019-2023':'Existing official final keys reused for bounded code/number checks; no newly recovered official booklets for years other than 2020 E1. 2022 key pages do not state exam session; no assumption of re-exam applicability.','2024-2025':'Cross-year secondary leads remain secondary; no new primary item comparisons for these years.','2020':'Two E1 editions, six specific related items checked in English wording only. No exhaustive variant or all-paper review. 2020 October and 2023 June key pages explicitly date those sessions.','UnboundLocators':'Question number without booklet code or uncertain alternate session cannot identify an exact question. Code-06 coaching numbers not mapped.','All':'No inferred origin, deletion of historical attribution, label, rights or key transfer. Hold if evidence insufficient.'})
    auth(lp)
    # Carry all established safety and release metrics without representing historical passes as new runs.
    keep=['HistoricalUnclaimedOriginRows','VersionRightsLabelRows','LogicalLineageQueueRows','AssessmentDefinitions','AllocationRows','RequestedQuestionCountsPreserved','PYQSprintRequested','PYQSprintExactApproved','PYQSprintConditionalReleaseGapNotTechnicalCapacity','CurrentVersionsWithLabelWithheld','ActualOriginDeterminationsGranted','HistoricalClaimAttributionChanged','HistoricalExceptionRows','PriorConditionalConservativeResidualNotUnique','MinimumTechnicalShortfallStillOpen','AdditionalUniqueDraftRequirementDetermined','NewDraftsAuthored','NewCapacityCredited','AuthenticatedExactPYQ','RightsClearances','IndependentTeacherApprovals','AcademicReleaseApprovals','ApprovalGatesClosed','ApprovalGatesCarried','EligibilityAuthorized','Activated','TrackedCandidateFilesBeforeAndAfter','TrackedCandidateMismatches','JeeSundayStaticSubjects','JeeSundayPaperContractSHA256','NewDraftsAssignedToJeeSunday','FreshJeeEndToEndIsolationTestExecuted','ProvisionalSyllabus2026For2027','TargetedNativeAccepted','HostAccepted','ComprehensivePassed','ComprehensiveExpected','HistoricalFailureIDs','HistoricalFailuresResolved','HistoricalFailuresWaived','FreshRegressionExecuted','ComprehensiveRegressionAccepted','RuntimeSourceModified','ProductionDatabaseModified','AssessmentCountChanged','ProductionPromotion']
    summary={'Checkpoint':CP,'Status':'P2_RELATED_SOURCE_RECOVERY_EVIDENCE_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','PriorAcceptedReceiptSHA256':LR,'PriorManifestSHA256':LM,'AcceptedAuthoritiesVerified':prior['AcceptedAuthoritiesVerified']+1,'PriorArtifactHashesVerified':prior['PriorArtifactHashesVerified']+len(mrows),'Prior7LEvidenceFilesRegenerated':len(expect),'NewOfficialPDFsArchived':len(source_inventory),'NewBilingualBookletsArchived':1,'NewEnglishBookletsArchived':1,'NewOfficialFinalKeysArchived':0,'PriorFinalKeyAuthoritiesReused':len(keys),'Priority2ClaimsReconciled':len(selected),'RelatedItemRouteClaims':routes['ASSESS_RELATED_ITEM_NOT_EXACT'],'SecondaryCorroborationRouteClaims':routes['PROMOTE_SECONDARY_EVIDENCE_TO_PRIMARY'],'HistoricalClaimRowsCarried':len(carry),'OtherClaimsCarriedWithoutNewReview':100,'PriorP1ClaimsCarried':28,'PriorP3ClaimsCarried':72,'NewRelatedBookletComparisonRows':len(vis),'EditionSpecificVisualChecks':len(vis)*2,'SameYearRelatedBookletLeads':sum(x['RecordedYear']=='2020' for x in vis),'CrossYearRelatedBookletLeads':sum(x['RecordedYear']!='2020' for x in vis),'NewRecordedLocatorKeyOnlyRows':len(direct),'NewAlternateLocatorKeyOnlyRows':len(alt),'AlternateKeyOnlyLineages':len(aids),'P2LineagesWithNewEvidence':len(evidence_ids),'P2WithoutNewPrimaryOrKeyEvidence':len(p2)-len(evidence_ids),'PublisherDigitalSignatureValidated':False,'SemanticComparisonsIndependentlyReperformed':False,**{k:prior[k] for k in keep},'Limits':'Six manual nonexact item comparisons in two E1 language editions, not exhaustive, visual judgments not independently reproduced; key-only evidence is code/number/session syntax, not item identity. No actual origin, rights, academic, label or release decisions. No key transfer.'}
    dump(out/'Verification-Summary.json',summary); print(json.dumps(summary,ensure_ascii=False))
if __name__=='__main__':
    ap=argparse.ArgumentParser(); ap.add_argument('--official',required=True,type=Path); ap.add_argument('--kit',required=True,type=Path); ap.add_argument('--out',required=True,type=Path); a=ap.parse_args(); plan(a.official,a.kit,a.out)

