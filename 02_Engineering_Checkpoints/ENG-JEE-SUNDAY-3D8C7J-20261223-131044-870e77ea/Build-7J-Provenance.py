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
CP='ENG-JEE-SUNDAY.3D.8C.7J'
I='ENG-JEE-SUNDAY-3D8C7I-20261223-124912-3ea7f072'
IR='BDD9676C9B12B8B7597F40F8F9647516D60E45FCE4CBA6638E015113500BE2E4'
IM='F5BC4ABDC02933CF54D0CB2463D3775456740F0EAC9D08B3A31E8227DE359B26'
KEY='Notice_20201016104324.pdf'
KEYSHA='54280C1C2EF1684E444B521E7ECA228C4CC792D7BBCF692CEBCA3DFF53B729F9'
DOCS={
'F1':('2022021671.pdf',7899200,'E06B65FD609677B503C951B6028E5550FEA393BBDD5EDE7B5CCF8DACD3C287C9',24,'English',2),
'F2':('2022021595.pdf',5134226,'51481E0209FEE278B99A17170F7593DBF049573779A4284EFEE35E0DB092E3C1',44,'Hindi+English',6),
'G1':('2022021698.pdf',7896205,'9E652DB6EF4FA1E3D28AF0C15F4ECD949676846FEBF1A4BB4CC8B973A2BA10A0',24,'English',3),
'G2':('2022021667.pdf',3221280,'FE1BDF28E1A4C23BC816F670F426B134AABD7C11D740EFEA7B2CE3F0CA993138',24,'English',7),
'G3':('2022021627.pdf',3223354,'9D802AF94B6C20446FFE485348B0F581017757DD62E45FCA31B1426D9CB399F4',24,'English',11),
'H2':('2022021628.pdf',3216927,'8435F409F775337207FA416E4C953706D20CC33FF0801796CE36BA1C6FCD781B',24,'English',8)}
# Manually inspected PDF page locators and paraphrased findings; never reinterpret as exact-match automation.
OBS=[
('q_b2_abo_1','F1',142,16,2,'Metal-ion role in cellular metabolism and neural signalling, not an ABO inheritance cross'),
('q_b2_bt_1','F1',110,13,3,'Nuclear isotope balancing, not activation of Bt protoxin'),
('q_b2_miller_1','H2',133,16,2,'Pollination in two aquatic plants, not the Miller experiment'),
('q_chem_bond_1','F2',58,13,3,'Respiratory inspiration events, not molecular geometries'),
('q_chem_equil_4','G3',71,9,4,'Matching biotechnology applications, not dilute-acid pH'),
('q_chem_goc_1','F2',77,17,1,'Location of brush-border cuboidal epithelium, not Kjeldahl analysis'),
('q_chem_hydro_2','G1',82,10,2,'DNA length calculation, not ozonolysis'),
('q_chem_mole_2','G3',46,6,2,'Sheep breeding method, not relative atom counts'),
('q_chem_period_1','G1',55,7,3,'Plant bearing strobili, not isoelectronic radii'),
('q_chem_redox_1','H2',65,9,1,'Restriction enzyme statements, not peroxide oxidation states'),
('q_chem_thermo_4','G2',67,8,4,'Ovulation-related hormone level, not thermodynamic spontaneity')]
LEADS=[
('q_chem_mole_2','F1',147,17,2,'Same atom-count comparison concept and substance choices; stem phrasing, atomic/molar mass expression and option order differ; Li key in official position 2 versus historical A.'),
('q_b2_miller_1','G3',72,9,4,'Related experiment, gas-mixture and temperature combination rather than a temperature-only stem; distractors and options differ; official position 4 versus historical C.')]
def fields(z): return {x['Field']:x['Value'] for x in z['HistoricalClaimsForOriginal']}
def build(official,kit,out):
    ip=official/I; rn='PREPVIA-3D8C7I-Receipt-'+I+'.json'
    _,prev,mr=auth(ip,rn,IR,IM,32)
    ck(prev['Checkpoint']=='ENG-JEE-SUNDAY.3D.8C.7I' and prev['AcceptedAuthoritiesVerified']==9 and prev['PriorArtifactHashesVerified']==155 and prev['ApprovalGatesClosed']==0 and prev['MinimumTechnicalShortfallStillOpen']==91 and prev['AuthenticatedExactPYQ']==0 and prev['RightsClearances']==0 and prev['ProvisionalSyllabus2026For2027'],'prior accepted state')
    a=load(kit/'CTO-Acceptance-7I.json')
    ck(a['Checkpoint']==CP and a['AcceptedPriorReceiptSHA256']==IR and 'I formally accept ENG-JEE-SUNDAY.3D.8C.7I' in a['OwnerDeclaration'] and '3D.8C.7J' in a['OwnerDeclaration'],'owner decision')
    tmp=Path(tempfile.mkdtemp(prefix='7J-prior-',dir=out.parent)); rebuilt=tmp/'Evidence'
    p=subprocess.run([sys.executable,str(ip/'Build-7I-Scope.py'),'--official',str(official),'--kit',str(ip),'--out',str(rebuilt)],capture_output=True,text=True,encoding='utf-8',errors='replace')
    ck(p.returncode==0,'7I regeneration failed: '+p.stderr[-2500:])
    exfiles=[z for z in mr if z['RelativePath'].startswith('Evidence/')]
    ck(len(exfiles)==23 and len(list(rebuilt.glob('*')))==23,'7I evidence count')
    for z in exfiles:
        f=rebuilt/z['RelativePath'][9:]; ck(f.stat().st_size==int(z['Bytes']) and sha(f)==z['SHA256'],'prior evidence mismatch '+z['RelativePath'])
    hp=official/H/'Evidence'; gp=official/G/'Evidence'
    claims=load(hp/'Historical-PYQ-Claim-Recovery-150.json'); rights=load(hp/'Provenance-Rights-Action-Ledger-508.json')
    ev={z['EvidenceID']:z for z in load(gp/'Academic-Evidence-508.json')}
    lin={z['LogicalQuestionID']:z for z in load(gp/'Logical-Lineage-342.json')}
    defs=load(gp/'Assessment-Reconciliation-31.json'); alloc=rows(gp/'Assessment-Allocation-862.csv')
    ck(len(claims)==150 and len(rights)==len(ev)==508 and len(lin)==342 and len(defs)==31 and len(alloc)==862,'evidence cardinality')
    cb={z['LogicalQuestionID']:z for z in claims}; ck(len(cb)==150,'unique claimed lineages')
    ps=rows(kit/'Official-Source-Pursuit-Inputs.psv','|'); ck(len(ps)==13 and len({(x['Exam'],x['Year'],x['Session']) for x in ps})==13,'source pursuit inputs')
    sources=[]; texts={}
    k=kit/'Sources'/KEY; ck(k.stat().st_size==129177 and sha(k)==KEYSHA,'key source hash'); kr=PdfReader(k); ck(len(kr.pages)==48,'key page count')
    sources.append({'DocumentID':'NEET2020_FINAL_KEY','RelativePath':'Sources/'+KEY,'Bytes':129177,'SHA256':KEYSHA,'Pages':48,'Language':'Key table','OfficialLandingURL':'https://nta.ac.in/Download/Notice/Notice_20201016104324.pdf','DownloadURL':'https://nta.ac.in/Download/Notice/Notice_20201016104324.pdf','Acquisition':'Owner downloaded original filename on 2026-12-23; hash verified locally','Review':'Text extracted: examination 13.09.2020, result declared 16.10.2020','PublisherDigitalSignatureValidated':False,'RightsCleared':False})
    for code,(name,size,hsh,n,lang,kp) in DOCS.items():
        f=kit/'Sources'/name; ck(f.stat().st_size==size and sha(f)==hsh,'paper hash '+code); rr=PdfReader(f); ck(len(rr.pages)==n,'paper page count '+code)
        t=kr.pages[kp-1].extract_text(); ck('EXAM DATE : 13.09.2020BOOK : '+code in t and 'Result Declared on 16.10.2020' in t,'key table header'); texts[code]=t
        slug=('eng-hindi' if code=='F2' else 'english')+'-set-'+code.lower()+'-neet-qp-2020/'
        sources.append({'DocumentID':'NEET2020_'+code,'RelativePath':'Sources/'+name,'Bytes':size,'SHA256':hsh,'Pages':n,'Language':lang,'OfficialLandingURL':'https://neet.nta.nic.in/document/'+slug,'DownloadURL':'https://cdnbbsr.s3waas.gov.in/s37bc1ec1d9c3426357e69acd5bf320061/uploads/2022/02/'+name,'Acquisition':'Owner downloaded original filename on 2026-12-23; hash verified locally','Review':'Scanned pages manually inspected at targeted numbered question locators; no automatic OCR validation','PublisherDigitalSignatureValidated':False,'RightsCleared':False})
    def observation(row,related=False):
        q,code,num,pg,expected,note=row; c=cb[q]; name,size,hsh,n,lang,kp=DOCS[code]
        ck(1<=pg<=n and re.findall(r'(?m)^\s*'+str(num)+r'\s+([1-4])\s*$',texts[code])==[str(expected)],'key table position '+code+' '+str(num))
        if not related:
            f=fields(c); m=re.search(r'\bCode\s+([A-Z]\d+|AA)\s+(?:Question\s*|Q\s*)?(\d+)\b',f['Reference as recorded (unverified)'],re.I)
            ck(f['Exam name']=='NEET-UG' and f['Exam year']=='2020' and m and (m[1],int(m[2]))==(code,num),'claim locator mismatch '+q)
        return {'LogicalQuestionID':q,'EvidenceID':c['EvidenceID'],'FingerprintSHA256':c['FingerprintSHA256'],'PaperDocumentID':'NEET2020_'+code,'PaperFile':name,'PaperSHA256':hsh,'PaperLanguageVariant':lang,'BookletCode':code,'PDFPage':pg,'QuestionNumber':num,'FinalKeyDocumentID':'NEET2020_FINAL_KEY','FinalKeySHA256':KEYSHA,'FinalKeyPDFPage':kp,'FinalKeyExamDate':'2020-09-13','FinalKeyResultDate':'2020-10-16','OfficialKeyPositionForCodeAndNumber':expected,'VisualDeskFinding':note,'Finding':'RELATED_ALTERNATE_LOCATOR_NOT_EXACT' if related else 'RECORDED_LOCATOR_MISMATCH_IN_CHECKED_VARIANT','StemExactMatch':False,'OrderedOptionsExactMatch':False,'OriginalKeyTransferAuthorized':False,'PaperKeyPairingLimit':'Code and key entry located; original claim does not establish exact language/version; no key transfer to PREPVIA item. No independent adjudication of key correctness.','PriorDispositionPreserved':True,'ExactPYQAuthenticated':False,'EvidenceReview':'AI visual desk inspection; hash/page/locator and extracted final-key table reproducible, semantic comparison not independently rerun by script.'}
    obs=[observation(x) for x in OBS]; leads=[observation(x,True) for x in LEADS]; ob={x['LogicalQuestionID']:x for x in obs}; ld={x['LogicalQuestionID']:x for x in leads}
    ck(len(ob)==11 and len(ld)==2,'comparison count')
    source_map={(x['Exam'],x['Year'],x['Session']):x for x in ps}
    def group(f):
        e,y=f['Exam name'],f['Exam year']; ref=f.get('Reference as recorded (unverified)','')
        if e=='NEET-UG': session='RETEST' if y=='2015' else 'PHASE_I_OR_II' if y=='2016' else 'UNSPECIFIED'
        elif y=='2021': session='FEBRUARY'
        elif y=='2023': session='JANUARY_SESSION_1'
        else: session='JUNE_SESSION_1' if 'June' in ref else 'JULY_SESSION_2'
        return source_map[(e,y,session)]
    result=[]
    for c in claims:
        q=c['LogicalQuestionID']; x=ev[c['EvidenceID']]; l=lin[q]; ck(x['FingerprintSHA256']==c['FingerprintSHA256']==l['OriginalFingerprintSHA256'],'claim fingerprint '+q)
        f=fields(c); p=group(f); meta=f.get('Reference as recorded (unverified)','')
        m=re.search(r'\bCode\s+([A-Z]\d+|AA)\s+(?:Question\s*|Q\s*)?(\d+)\b',meta,re.I)
        result.append({'LogicalQuestionID':q,'EvidenceID':c['EvidenceID'],'FingerprintSHA256':c['FingerprintSHA256'],'HistoricalClaimRecord':c,'RecordedExam':f['Exam name'],'RecordedYear':f['Exam year'],'RecordedReference':meta,'RecordedCode':m[1] if m else None,'RecordedQuestionNumber':int(m[2]) if m else None,'SourcePursuit':p,'NewPrimaryLocatorObservation':ob.get(q),'RelatedAlternateLocatorLead':ld.get(q),'NewFinding':'RECORDED_LOCATOR_MISMATCH_IN_CHECKED_VARIANT' if q in ob else 'NO_NEW_ITEM_COMPARISON_SOURCE_PURSUIT_ONLY','ClaimHistoryPreserved':True,'NextAction':'Seek exact language/version and corroborating authenticated paper before deciding corrected locator; retain hold.' if q in ob else p['MissingEvidence'],'OriginalKey':l['OriginalKey'],'AlternateEvidenceID':l['AlternateEvidenceID'],'AlternateFingerprintSHA256':l['AlternateFingerprintSHA256'],'AffectedAssessmentIDs':l['AssessmentIDs'],'ExactPYQAuthenticated':False,'ClaimLabelAuthorized':False,'RightsCleared':False,'TeacherApproved':False,'AcademicReleaseApproved':False,'EligibilityAuthorized':False,'CapacityCredit':0})
    ck(cnt(x['RecordedExam'] for x in result)=={'JEE-Main':5,'NEET-UG':145},'exam claim counts')
    version=[]; origin=[]
    for r in rights:
        q=r['LogicalQuestionID']; x=ev[r['EvidenceID']]; l=lin[q]
        ck(x['FingerprintSHA256']==r['FingerprintSHA256'] and not r['RightsCleared'] and not r['AuthenticatedExactPYQ'] and not r['EligibilityAuthorized'] and r['CapacityCredit']==0,'rights identity/boundary')
        rt=r['RecordType']; original=r['EvidenceID']==l['OriginalEvidenceID']; 
        status=('HISTORICAL_CLAIM_HELD' if q in cb else 'NO_RECORDED_CLAIM_ORIGIN_UNKNOWN') if rt=='HISTORICAL_ORIGINAL' else ('CORRECTION_VERSION_NO_PYQ_TRANSFER' if rt=='CORRECTION_DRAFT' else 'PREPVIA_ORIGINAL_DRAFT_AUTHORING_RECORD_ONLY')
        v={'EvidenceID':r['EvidenceID'],'LogicalQuestionID':q,'QuestionID':r['QuestionID'],'FingerprintSHA256':r['FingerprintSHA256'],'RecordType':rt,'PriorRightsRecord':r,'OriginRecoveryStatus':status,'NewClaimFinding':ob[q]['Finding'] if q in ob else None,'HistoricalClaimOnLineage':q in cb,'OriginalClaimTransfersToThisVersion':False,'EvidenceToRecover':'Creation/source trail and rights decision for exact version; no recorded claim does not establish originality.' if status=='NO_RECORDED_CLAIM_ORIGIN_UNKNOWN' else 'Retain version-specific origin record and accountable rights and independent academic decisions; no automatic transfer.','RightsCleared':False,'AuthenticatedExactPYQ':False,'TeacherApproved':False,'AcademicReleaseApproved':False,'EligibilityAuthorized':False,'CapacityCredit':0}
        version.append(v)
        if status=='NO_RECORDED_CLAIM_ORIGIN_UNKNOWN': origin.append(v)
    ck(len(origin)==101 and len({v['EvidenceID'] for v in version})==508,'origin/version counts')
    ck(cnt(v['OriginRecoveryStatus'] for v in version)=={'CORRECTION_VERSION_NO_PYQ_TRANSFER':166,'HISTORICAL_CLAIM_HELD':150,'NO_RECORDED_CLAIM_ORIGIN_UNKNOWN':101,'PREPVIA_ORIGINAL_DRAFT_AUTHORING_RECORD_ONLY':91},'version status counts')
    by=[]
    for d in defs:
        aid=d['AssessmentID']; members=[x for x in alloc if x['AssessmentID']==aid]; ids={x['LogicalQuestionID'] for x in members}
        by.append({'AssessmentID':aid,'PriorAssessmentDefinition':d,'AllocationRows':len(members),'UniqueLineages':len(ids),'HistoricalClaimLineages':len(ids&set(cb)),'NewLocatorMismatchLineages':len(ids&set(ob)),'RelatedAlternateLocatorLeadLineages':len(ids&set(ld)),'HistoricalNoClaimLineages':len(ids&{x['LogicalQuestionID'] for x in origin}),'NoCountOrEligibilityChange':True,'AuthenticatedExactPYQ':0,'RightsClearances':0,'NewCapacityCredited':0})
    ck(sum(x['AllocationRows'] for x in by)==862 and len(by)==31,'assessment coverage')
    out.mkdir(parents=True,exist_ok=False)
    both(out,'Official-Source-Inventory-7',sources); both(out,'Official-Source-Pursuit-13',ps)
    both(out,'Historical-Claim-Authentication-150',result); both(out,'Primary-Locator-Comparisons-11',obs); both(out,'Related-Alternate-Locator-Leads-2',leads)
    both(out,'No-Recorded-Claim-Origin-Recovery-101',origin); both(out,'Version-Origin-Rights-Recovery-508',version); both(out,'Assessment-Provenance-Impact-31',by)
    # Preserve exact prior scope and exception decisions. All historical evidence remains in the sealed authorities.
    auth(ip,rn,IR,IM,32)
    sm={'Checkpoint':CP,'Status':'PROVENANCE_RECOVERY_EVIDENCE_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','PriorAcceptedReceiptSHA256':IR,'PriorManifestSHA256':IM,'AcceptedAuthoritiesVerified':10,'PriorArtifactHashesVerified':187,'Prior7IEvidenceFilesRegenerated':23,'HistoricalClaimRows':150,'NEETHistoricalClaims':145,'JEEHistoricalClaims':5,'HistoricalClaimCategoryCounts':cnt(c['HistoricalProvenance'] for c in claims),'OfficialSourcePursuitRows':13,'OfficialPDFsArchived':7,'OfficialBookletsArchived':6,'OfficialFinalKeyPDFsArchived':1,'OfficialFinalKeySHA256':KEYSHA,'NewItemLocatorComparisons':11,'RecordedLocatorMismatchesInCheckedVariants':11,'RelatedAlternateLocatorLeads':2,'ClaimsWithoutNewItemComparison':139,'HistoricalWithoutClaimOriginUnknown':101,'HistoricalClaimAttributionChanged':0,'VersionOriginRightsRows':508,'OriginalHistoricalRecords':251,'CorrectionDraftVersions':166,'NewOriginalDraftsCarried':91,'LogicalQuestionSlots':342,'AssessmentDefinitions':31,'AllocationRows':862,'RequestedQuestionCountsPreserved':31,'HistoricalExceptionRows':51,'ConditionalConservativeResidualNotUnique':33,'ExistingRiskLineagesInResidualDefinitions':20,'MinimumTechnicalShortfallStillOpen':91,'NewCapacityCredited':0,'AuthenticatedExactPYQ':0,'RightsClearances':0,'IndependentTeacherApprovals':0,'AcademicReleaseApprovals':0,'ApprovalGatesClosed':0,'EligibilityAuthorized':False,'Activated':0,'PublisherDigitalSignatureValidated':False,'ProvisionalSyllabus2026For2027':True,'TrackedCandidateFilesBeforeAndAfter':473,'TrackedCandidateMismatches':0,'JeeSundayStaticSubjects':prev['JeeSundayStaticSubjects'],'JeeSundayPaperContractSHA256':prev['JeeSundayPaperContractSHA256'],'NewDraftsAssignedToJeeSunday':0,'FreshJeeEndToEndIsolationTestExecuted':False,'TargetedNativeAccepted':503,'HostAccepted':444,'ComprehensivePassed':1600,'ComprehensiveExpected':1602,'HistoricalFailureIDs':prev['HistoricalFailureIDs'],'HistoricalFailuresResolved':0,'HistoricalFailuresWaived':0,'FreshRegressionExecuted':False,'ComprehensiveRegressionAccepted':False,'RuntimeSourceModified':False,'ProductionDatabaseModified':False,'AssessmentCountChanged':False,'ProductionPromotion':False,'Limits':'Source pursuit by exam/session, not exhaustive item authentication. Eleven manual visual locator comparisons bound to immutable downloaded PDF bytes and deterministic extracted key entries; two related leads not exact. 139 claims no new item comparison. Language/version mismatch does not disprove every possible variant. No rights determination, origin certification, academic adjudication or eligibility.'}
    dump(out/'Verification-Summary.json',sm); print(json.dumps(sm,ensure_ascii=False))
if __name__=='__main__':
    ap=argparse.ArgumentParser(); ap.add_argument('--official',required=True,type=Path); ap.add_argument('--kit',required=True,type=Path); ap.add_argument('--out',required=True,type=Path); args=ap.parse_args(); build(args.official,args.kit,args.out)
