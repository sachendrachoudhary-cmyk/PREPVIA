import argparse, collections, csv, functools, hashlib, io, json, re, runpy, subprocess, sys, tempfile
from pathlib import Path
from pypdf import PdfReader
CP='ENG-JEE-SUNDAY.3D.8C.7L'
K='ENG-JEE-SUNDAY-3D8C7K-20261223-182633-91d9c131'
KR='2B9FF4048F1EA1A64FC722E48F34A58E6BEB6FC6D2EAA99D08D79DC064D6AAD5'
KM='31222F210A0DA19437C1A02B12A7A1D90A216AAB49AE7D737587BA41566209DB'
G='ENG-JEE-SUNDAY-3D8C7G-20261223-122034-c080002e'
J='ENG-JEE-SUNDAY-3D8C7J-20261223-131044-870e77ea'
KEY20='Notice_20201016104324.pdf'
KEY20SHA='54280C1C2EF1684E444B521E7ECA228C4CC792D7BBCF692CEBCA3DFF53B729F9'
CDN='https://cdnbbsr.s3waas.gov.in/s37bc1ec1d9c3426357e69acd5bf320061/uploads/'
SOURCES=[
('2022021551.pdf','3CCC62FAF37ECC6FC59EFF6FFB2363B8EC9894372A0A4301087B79AA9C96CA7D',2020,'F1',44,CDN+'2022/02/2022021551.pdf'),
('2022021572.pdf','FBADAC25AB0FB495845E5D34E9938DFC3F9D5FE133FDFE98F72710EB8A73CA2E',2020,'G1',44,CDN+'2022/02/2022021572.pdf'),
('2022021577.pdf','449FDA0464DC903CE761D642F7A495A9A617E0F2E66584D7128BC5DE89B4690C',2020,'G2',44,CDN+'2022/02/2022021577.pdf'),
('2022021540.pdf','75166C09CE82B74B80B8886DFA2AF516EAC8D088791D746DA03450B2AD29CB32',2020,'G3',44,CDN+'2022/02/2022021540.pdf'),
('2022021597.pdf','9E8054FFE2F8979D437BCAB6348E59148260833662494BB2E187FCBF81C72654',2020,'H2',44,CDN+'2022/02/2022021597.pdf'),
('20190605125750.pdf','FDB593F365502C8E1AFF61901EAFBB2DDD235879D0CA651EB7ECD481B0275769',2019,'KEY',40,'https://nta.ac.in/Download/Notice/20190605125750.pdf'),
('Notice_20211101205130.pdf','838E0BA080EB6B9639F12A1DCFB7F36CD8FE80DD5BE11EE0BE6D725E4C6F3CA9',2021,'KEY',24,'https://nta.ac.in/Download/Notice/Notice_20211101205130.pdf'),
('2022090743.pdf','7C9A0BB06AADC1A23C3171524580A7AE2C2623729C891E3183596FCB4E58F1BB',2022,'KEY',32,CDN+'2022/09/2022090743.pdf'),
('Notice_20230615172159.pdf','04ED02FD571F5596878F98C1B11AE33C3072F9748BAB2AEDEDA2F12E694994CA',2023,'KEY',48,'https://nta.ac.in/Download/Notice/Notice_20230615172159.pdf')]
VIS=[
('q_b2_abo_1','F1',142,31,'Metal ion supporting metabolism and neural signalling, rather than ABO inheritance.'),
('q_b2_bt_1','F1',110,25,'Nuclear isotope balance, rather than activation of Bt protoxin.'),
('q_b2_miller_1','H2',133,30,'Pollination in water hyacinth and water lily, rather than Miller experiment temperature.'),
('q_chem_equil_4','G3',71,16,'Biotechnology matching exercise, rather than dilute acid pH.'),
('q_chem_hydro_2','G1',82,19,'DNA length computation, rather than alkene ozonolysis.'),
('q_chem_mole_2','G3',46,10,'Sheep breeding method, rather than comparing atom counts.'),
('q_chem_period_1','G1',55,13,'Plant group bearing strobili or cones, rather than ionic radii.'),
('q_chem_redox_1','H2',65,16,'Restriction enzyme statements, rather than oxidation states.'),
('q_chem_thermo_4','G2',67,15,'Hormonal levels associated with ovulation, rather than thermodynamic spontaneity.')]
ALT=[
('q_chem_mole_2','F1',147,33,'Same atom-count objective and same four types of samples, but source order differs: oxygen, lithium, silver, magnesium; stored item ordering/text differs.'),
('q_b2_miller_1','G3',72,16,'Related Miller experiment: combined gas mixture and temperature choices, not a temperature-only item.')]
KEYONLY=[
('q_b2_nucl_1',2019,'P1',128),('q_b2_rnai_1',2019,'P1',160),
('q_b2_poly_1',2021,'M5',145),('q_b2_pop_gr_1',2021,'O3',149),('q_b2_sickle_1',2021,'N2',154),
('q_b2_lac_1',2022,'S1',180),('q_b2_link_1',2022,'R2',167),('q_b2_pgr_1',2022,'T6',122),
('q_b2_hardy_1',2023,'G2',162),('q_b2_ins_1',2023,'E3',139),('q_b2_mes_1',2023,'E3',170)]
ALTKEY=[('q_anat_pyq_2',2019,'P1',93),('q_pg_photo_1',2019,'P1',143),('q_pg_photo_1',2021,'M1',114),('q_b2_link_1',2022,'R2',197),('q_b1_c3_1',2023,'G1',115)]
def ck(v,m):
    if not v: raise ValueError(m)
def sha(p): return hashlib.sha256(p.read_bytes()).hexdigest().upper()
def digest(b): return hashlib.sha256(b).hexdigest().upper()
def load(p): return json.loads(p.read_text(encoding='utf-8-sig'))
def dump(p,x): p.write_text(json.dumps(x,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def both(out,name,x):
    dump(out/(name+'.json'),x)
    with (out/(name+'.csv')).open('w',encoding='utf-8-sig',newline='') as f:
        w=csv.DictWriter(f,fieldnames=list(x[0])); w.writeheader()
        for z in x: w.writerow({k:json.dumps(v,ensure_ascii=False,separators=(',',':')) if isinstance(v,(list,dict)) else v for k,v in z.items()})
@functools.lru_cache(maxsize=8)
def extracted_pages(reader): return tuple(page.extract_text() for page in reader.pages)
def key_table(reader,year,code):
    matches=[]
    for i,t in enumerate(extracted_pages(reader),1):
        if year==2019:
            match=re.search(r'Book Code\s*:\s*(\w+)',t)
            if not match or match[1]!=code or '05.05.2019' not in t: continue
        elif year==2020:
            match=re.search(r'BOOK\s*:\s*(\w+)',t)
            if not match or match[1]!=code or '13.09.2020' not in t: continue
        elif year==2021:
            match=re.search(r'BOOK\s*:\s*(\w+)',t)
            if not match or match[1]!=code or '12.09.2021' not in t: continue
        elif year==2022:
            match=re.search(r'SET\s*:\s*(\w+)',t)
            if not match or match[1]!=code: continue
        elif year==2023:
            match=re.search(r'BOOK CODE\s*:\s*(\w+)',t)
            if not match or match[1]!=code or '07.05.2023' not in t: continue
        else: raise ValueError(year)
        if year<=2021:
            pairs=[(int(a),b) for a,b in re.findall(r'^\s*(\d+)\s+([0-9A-Z]+)\s*$',t,re.M)]
        elif year==2022:
            lines=[x.strip() for x in t.splitlines()]
            start=next(k for k,x in enumerate(lines) if x.isdigit()); vals=lines[start:start+400]
            ck(len(vals)==400,'2022 rows')
            pairs=[(int(vals[k]),vals[k+1]) for k in range(0,len(vals),2)]
        else:
            pairs=[]
            for line in t.splitlines():
                if not line.strip().startswith('|'): continue
                vals=[v.strip() for v in line.strip().strip('|').split('|')]
                if len(vals)==16 and all(vals[k].isdigit() for k in range(0,16,2)):
                    pairs.extend((int(vals[k]),vals[k+1]) for k in range(0,16,2))
        n=180 if year<=2020 else 200
        ck(len(pairs)==len(dict(pairs))==n and set(dict(pairs))==set(range(1,n+1)),f'key full coverage {year}/{code}/{i}')
        matches.append((i,dict(pairs),digest(t.encode('utf-8'))))
    ck(len(matches)==1,f'unique key page {year}/{code}: {len(matches)}')
    return matches[0]
def plan(root,kit,out):
    kp=root/K; rn=f'PREPVIA-3D8C7K-Receipt-{K}.json'
    ck(sha(kp/rn)==KR and sha(kp/'Artifact-Inventory-SHA256.csv')==KM,'prior authority pins before execution')
    with (kp/'Artifact-Inventory-SHA256.csv').open(encoding='utf-8-sig',newline='') as f: pre=list(csv.DictReader(f))
    scriptrow=[r for r in pre if r['RelativePath']=='Build-7K-OriginRights.py']
    ck(len(scriptrow)==1 and sha(kp/'Build-7K-OriginRights.py')==scriptrow[0]['SHA256'],'prior builder pin before execution')
    funcs=runpy.run_path(str(kp/'Build-7K-OriginRights.py'))
    auth=funcs['auth']; _,prior,mrows=auth(kp,rn,KR,KM,25)
    # Reconstruct the accepted authority before consuming its evidence.
    with tempfile.TemporaryDirectory(prefix='PREPVIA-7L-prior-',dir=out.parent) as td:
        prior_out=Path(td)/'Evidence'
        proc=subprocess.run([sys.executable,str(kp/'Build-7K-OriginRights.py'),'--official',str(root),'--kit',str(kp),'--out',str(prior_out)],capture_output=True,text=True,encoding='utf-8',errors='replace')
        ck(proc.returncode==0,'prior 7K regeneration: '+proc.stderr[-4000:])
        expect=[x for x in mrows if x['RelativePath'].startswith('Evidence/')]
        ck(len(expect)==20 and len(list(prior_out.rglob('*.*')))==20,'prior evidence count')
        for z in expect:
            p=prior_out/z['RelativePath'][9:]; ck(sha(p)==z['SHA256'] and p.stat().st_size==int(z['Bytes']),'prior regeneration: '+z['RelativePath'])
    acceptance=load(kit/'CTO-Acceptance-7K.json')
    ck(acceptance['AcceptedCheckpoint']=='ENG-JEE-SUNDAY.3D.8C.7K' and acceptance['AcceptedReceiptSHA256']==KR and acceptance['AuthorizedNextCheckpoint']==CP,'acceptance authority')
    claims=load(kp/'Evidence/Historical-Claim-Disposition-150.json')
    p1={r['LogicalQuestionID']:r for r in claims if r['PriorityTierProposed']=='P1'}
    ck(len(claims)==150 and len(p1)==28,'claim coverage')
    original={x['LogicalQuestionID']:x for x in load(root/G/'Evidence/Academic-Evidence-508.json') if x['RecordType']=='HISTORICAL_ORIGINAL'}
    ck(len(original)==251,'original lineage coverage')
    for q,r in p1.items(): ck(original[q]['FingerprintSHA256']==r['FingerprintSHA256'],'original binding '+q)
    source_inventory=[]; books={}; keys={}
    for file,h,year,code,n,url in SOURCES:
        p=kit/'Sources'/file; ck(sha(p)==h,'source hash '+file)
        reader=PdfReader(p); ck(len(reader.pages)==n,'source page count')
        row={'File':file,'SHA256':h,'Bytes':p.stat().st_size,'Exam':'NEET-UG','Year':year,'Code':code,'PDFPages':n,'SourceType':'OFFICIAL_BOOKLET_HINDI_ENGLISH' if code!='KEY' else 'OFFICIAL_FINAL_KEY','OfficialURL':url,'Acquisition':'OWNER_DOWNLOADED_ORIGINAL_FILENAME','PublisherDigitalSignatureValidated':False,'CoverPageImageSHA256':digest(reader.pages[0].images[0].data) if code!='KEY' else None}
        source_inventory.append(row)
        if code=='KEY': keys[year]=(reader,file,h)
        else: books[code]=(reader,file,h)
    oldkey=root/J/'Sources'/KEY20; ck(sha(oldkey)==KEY20SHA,'prior 2020 key hash')
    keys[2020]=(PdfReader(oldkey),KEY20,KEY20SHA)
    def lookup(year,code,q):
        reader,file,h=keys[year]; idx,m,th=key_table(reader,year,code)
        return {'FinalKeyFile':file,'FinalKeySHA256':h,'FinalKeyPDFPage':idx,'FinalKeyPageTextSHA256':th,'FinalKeyCode':code,'FinalKeyQuestionNumber':q,'FinalKeyRawEntry':m[q],'FinalKeySession':{2019:'2019-05-05',2020:'2020-09-13',2021:'2021-09-12',2022:'2022 key SET header; session not stated on selected page',2023:'2023-05-07'}[year],'KeyOnlyCannotEstablishItemIdentity':True,'KeyTransferAuthorized':False}
    def binding(q):
        o=original[q]; return {'LogicalQuestionID':q,'EvidenceID':o['EvidenceID'],'FingerprintSHA256':o['FingerprintSHA256'],'OriginalKeyLabels':[i['Label'] for i in o['Question']['Options'] if i['Correct']]}
    def visual(row,alternate):
        q,code,num,page,finding=row; reader,file,h=books[code]; pg=reader.pages[page-1]; ck(len(pg.images)==1,'scanned page image count')
        return {**binding(q),'BookletYear':2020,'BookletCode':code,'BookletLanguage':'Hindi+English; English column visually inspected','BookletFile':file,'BookletSHA256':h,'PDFPage':page,'PageEmbeddedImageSHA256':digest(pg.images[0].data),'QuestionNumber':num,'VisualFinding':finding,'Finding':'RELATED_ALTERNATE_NOT_EXACT' if alternate else 'RECORDED_LOCATOR_MISMATCH_IN_CHECKED_BILINGUAL_VARIANT','StemAndOrderedOptionsExact':False,'IndependentTeacherReview':False,'SemanticComparisonRecomputedByScript':False,'KeyVariantApplicabilityConfirmed':False,**lookup(2020,code,num),'ExactPYQAuthenticated':False,'PriorClaimPreserved':True}
    v=[visual(r,False) for r in VIS]; av=[visual(r,True) for r in ALT]
    ob=load(kit/'Visual-Page-Observations.json')
    ck(ob==[{k:r[k] for k in ('LogicalQuestionID','BookletCode','QuestionNumber','PDFPage','BookletSHA256','PageEmbeddedImageSHA256','VisualFinding','Finding')} for r in v+av],'visual bindings changed')
    for z in v:
        p=p1[z['LogicalQuestionID']]['PrimaryObservation']
        ck(p and p['BookletCode']==z['BookletCode'] and p['QuestionNumber']==z['QuestionNumber'],'prior recorded locator binding')
    def keyonly(row,alternate):
        q,y,code,num=row
        return {**binding(q),'Year':y,'Finding':'SECONDARY_ALTERNATE_LEAD_KEY_ENTRY_ONLY' if alternate else 'RECORDED_LOCATOR_FINAL_KEY_ENTRY_ONLY','OfficialQuestionBookletLocatedInThisStage':False,'StemMatchEstablished':False,'OrderedOptionsMatchEstablished':False,**lookup(y,code,num),'ExactPYQAuthenticated':False,'ClaimChanged':False}
    ko=[keyonly(r,False) for r in KEYONLY]; ak=[keyonly(r,True) for r in ALTKEY]
    for z in ko:
        r=p1[z['LogicalQuestionID']]
        ck(str(z['Year'])==r['RecordedYear'] and re.search(r'Code\s+'+z['FinalKeyCode']+r'\s+(?:Q|Question\s+)'+str(z['FinalKeyQuestionNumber'])+r'\b',r['RecordedReference']),'recorded key locator binding')
    direct={r['LogicalQuestionID']:r for r in v+ko}; ck(len(direct)==20,'new direct coverage')
    carry=[]; p1out=[]
    for r in claims:
        q=r['LogicalQuestionID']; selected=q in p1
        if q in direct: finding=direct[q]['Finding']
        elif selected and r['RecordedYear']=='2020': finding='PRIOR_F2_BILINGUAL_MISMATCH_CARRIED_NO_NEW_VARIANT'
        elif selected: finding='NO_NEW_DIRECT_LOCATOR_COMPARISON_MISSING_EXACT_PAPER_OR_LOCATOR'
        else: finding='NOT_P1_CARRIED_WITHOUT_NEW_ADJUDICATION'
        z={'LogicalQuestionID':q,'EvidenceID':r['EvidenceID'],'FingerprintSHA256':r['FingerprintSHA256'],'PriorityTier':r['PriorityTierProposed'],'PriorClaimDisposition':r,'NewFinding':finding,'NewDirectEvidence':direct.get(q),'AlternateEvidence':[x for x in av+ak if x['LogicalQuestionID']==q],'ClaimHistoryPreserved':True,'AttributionChanged':False,'ExactPYQAuthenticated':False,'OriginDecisionGranted':False,'RightsCleared':False,'PYQLabelAuthorized':False,'EligibilityAuthorized':False,'CapacityCredit':0,'NextAction':'Recover exact primary booklet/session/language and independently reconcile stem, ordered options and correct-option identity; retain hold until origin, rights, scope, teacher and release decisions.'}
        carry.append(z)
        if selected: p1out.append(z)
    ck(len(p1out)==28 and len(v)==9 and len(ko)==11 and len(av)==2 and len(ak)==5,'evidence counts')
    impacts=load(kp/'Evidence/Assessment-Rights-Label-Impact-31.json')
    alloc=load(kp/'Evidence/Assessment-Allocation-Governance-862.json')
    impact=[]
    for a in impacts:
        m=[x for x in alloc if x['AssessmentID']==a['AssessmentID']]
        ids={x['LogicalQuestionID'] for x in m}
        impact.append({'AssessmentID':a['AssessmentID'],'RequestedCountUnchanged':a['RequestedCountUnchanged'],'AllocationMemberships':len(m),'P1Members':len(ids&set(p1)),'NewBilingualMismatchMembers':len(ids&{x['LogicalQuestionID'] for x in v}),'NewKeyOnlyMembers':len(ids&{x['LogicalQuestionID'] for x in ko}),'PriorAssessmentImpact':a,'ReleaseStatus':'HOLD_NOT_AUTHORIZED','Credits':0})
    ck(len(impact)==31 and sum(x['AllocationMemberships'] for x in impact)==862,'definitions/allocations')
    out.mkdir(parents=True,exist_ok=False)
    both(out,'Official-Source-Inventory-9',source_inventory)
    both(out,'New-Bilingual-Locator-Comparisons-9',v); both(out,'Related-Alternate-Booklet-Leads-2',av)
    both(out,'Recorded-Locator-Key-Only-Comparisons-11',ko); both(out,'Alternate-Locator-Key-Only-Leads-5',ak)
    both(out,'Priority1-Conflict-Reconciliation-28',p1out); both(out,'Historical-Claim-Carry-Forward-150',carry); both(out,'Assessment-Impact-31',impact)
    dump(out/'Remaining-Source-Holds.json',{'2018':'No new official CBSE booklet or final key archived. Preserve four P1 claims.','2019-2023':'Final keys recovered for 2019, 2021, 2022, 2023; primary question paper not recovered for these P1 recorded locators.','2020-F2':'Two 7J bilingual observations retained; no new alternate variant here.','All':'No inferred origin, no label or rights authorization. Alternate leads do not replace historical locator. 2022 selected key pages do not state exam date, exact session not inferred.'})
    auth(kp,rn,KR,KM,25)
    summary={k:prior[k] for k in ['HistoricalUnclaimedOriginRows','VersionRightsLabelRows','LogicalLineageQueueRows','AssessmentDefinitions','AllocationRows','RequestedQuestionCountsPreserved','PYQSprintRequested','PYQSprintExactApproved','PYQSprintConditionalReleaseGapNotTechnicalCapacity','CurrentVersionsWithLabelWithheld','ActualOriginDeterminationsGranted','HistoricalClaimAttributionChanged','PriorRecordedLocatorMismatches','PriorRelatedAlternateLeads','PriorClaimsWithoutNewItemComparison','HistoricalExceptionRows','PriorConditionalConservativeResidualNotUnique','MinimumTechnicalShortfallStillOpen','AdditionalUniqueDraftRequirementDetermined','NewDraftsAuthored','NewCapacityCredited','AuthenticatedExactPYQ','RightsClearances','IndependentTeacherApprovals','AcademicReleaseApprovals','ApprovalGatesClosed','ApprovalGatesCarried','EligibilityAuthorized','Activated','TrackedCandidateFilesBeforeAndAfter','TrackedCandidateMismatches','JeeSundayStaticSubjects','JeeSundayPaperContractSHA256','NewDraftsAssignedToJeeSunday','FreshJeeEndToEndIsolationTestExecuted','ProvisionalSyllabus2026For2027','TargetedNativeAccepted','HostAccepted','ComprehensivePassed','ComprehensiveExpected','HistoricalFailureIDs','HistoricalFailuresResolved','HistoricalFailuresWaived','FreshRegressionExecuted','ComprehensiveRegressionAccepted','RuntimeSourceModified','ProductionDatabaseModified','AssessmentCountChanged','ProductionPromotion']}
    summary={'Checkpoint':CP,'Status':'P1_PRIMARY_SOURCE_RECOVERY_EVIDENCE_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','PriorAcceptedReceiptSHA256':KR,'PriorManifestSHA256':KM,'AcceptedAuthoritiesVerified':12,'PriorArtifactHashesVerified':242,'Prior7KEvidenceFilesRegenerated':20,'NewOfficialPDFsArchived':9,'NewBilingualBookletsArchived':5,'NewOfficialFinalKeysArchived':4,'Priority1ClaimsReconciled':28,'HistoricalClaimRowsCarried':150,'OtherClaimsCarriedWithoutNewReview':122,'NewDirectRecordedLocatorEvidenceRows':20,'NewBilingualRecordedLocatorMismatches':9,'NewRecordedLocatorKeyOnlyRows':11,'NewRelatedAlternateBookletLeads':2,'NewAlternateKeyOnlyLeads':5,'Priority1WithoutNewDirectEvidence':8,'Priority1PriorF2MismatchCarried':2,'Priority1OtherDirectLocatorHolds':6,'PublisherDigitalSignatureValidated':False,'SemanticComparisonsIndependentlyReperformed':False,**summary,'Limits':'Manual visual desk inspection bound to source/page image bytes. Deterministic key extraction verifies code and question position, not stem, variant applicability or key transfer. No primary booklets for 2019/2021/2022/2023 recorded locators, no new 2018 key, two prior F2 observations carried. No exhaustive variant search; no actual origin, rights, label, eligibility, academic or release decision.'}
    dump(out/'Verification-Summary.json',summary); print(json.dumps(summary,ensure_ascii=False))
if __name__=='__main__':
    ap=argparse.ArgumentParser(); ap.add_argument('--official',required=True,type=Path); ap.add_argument('--kit',required=True,type=Path); ap.add_argument('--out',required=True,type=Path); a=ap.parse_args(); plan(a.official,a.kit,a.out)
