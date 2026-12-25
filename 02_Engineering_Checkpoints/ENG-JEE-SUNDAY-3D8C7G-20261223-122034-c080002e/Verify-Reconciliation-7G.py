import argparse,csv,hashlib,io,json,re,unicodedata,collections
from pathlib import Path
from struct import pack
def ck(v,m):
    if not v: raise ValueError(m)
def sha(b): return hashlib.sha256(b).hexdigest().upper()
def load(p): return json.loads(p.read_text(encoding='utf-8-sig'))
def rows(p,sep=','): return list(csv.DictReader(io.StringIO(p.read_text(encoding='utf-8-sig')),delimiter=sep))
def dump(p,x): p.write_text(json.dumps(x,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def csvwrite(p,rs):
    with p.open('w',encoding='utf-8-sig',newline='') as f:
        w=csv.DictWriter(f,fieldnames=list(rs[0])); w.writeheader()
        for r in rs: w.writerow({k:json.dumps(v,ensure_ascii=False,separators=(',',':')) if isinstance(v,(dict,list)) else v for k,v in r.items()})
def norm(s): return ' '.join(unicodedata.normalize('NFKC',s).casefold().split())
def content(q): return norm(q['Prompt']),tuple(sorted((norm(o['Text']),o['Correct']) for o in q['Options']))
def fp(q):
    b=bytearray()
    def f(v):
        s=v.encode('utf-8'); b.extend(pack('>i',len(s))); b.extend(s)
    for v in ['PREPVIA-RECOVERY-QUESTION-FINGERPRINT-V1',q['QuestionID'],q['ConceptID'],q['QuestionType'],q['Prompt'],q['Explanation']]: f(v)
    opts=sorted(q['Options'],key=lambda o:o['Label']); b.extend(pack('>i',len(opts)))
    for o in opts: f(o['Label']); f(o['Text']); b.append(int(o['Correct']))
    return sha(b).lower()
def key(q):
    opts=q['Options']; ck(len(opts)==4 and {o['Label'] for o in opts}==set('ABCD') and all(isinstance(o['Correct'],bool) for o in opts),'options '+q['QuestionID'])
    ck(len({norm(o['Text']) for o in opts})==4,'duplicate options '+q['QuestionID']); k=[o['Label'] for o in opts if o['Correct']]; ck(len(k)==1,'answer key'); return k[0]
def safe(s): ck(not s.startswith(('/','\\')) and ':' not in s and '\\' not in s and all(x not in ('','.','..') for x in s.split('/')),'unsafe path')
PRIOR6='ENG-JEE-SUNDAY-3D8C6D-20261222-175749-0b1d80ac'; R6='409C3531241363139305324A5E57F04CB19133D3BE61F5BAB099BAD9A8CCEEE9'; M6='95B76D7038BC6CE0B597AFB5FC4C3735E1BABA72EA07E600258419DDCEAEE493'
PRIOR7='ENG-JEE-SUNDAY-3D8C7A-20261222-181002-579238ef'; R7='E3E6682EC9DED3C02EE9F9E0EB36F29CA3DD18C37AA3AD6A7F3336D16DD44E8F'; M7='4AD9D7E53CD3E009E6F87AB27AE200D7C3C645B84D101D0A56116BBE2E06FD32'
PRIOR7B='ENG-JEE-SUNDAY-3D8C7B-20261222-182541-80b05234'; R7B='86AA5DD1C2EA61C382E3C52F9A2316301E179481709813E460E6548073093EC9'; M7B='5AD2E7137EAD955D4F6E1CE24284BBEFEDD9C6C4F48F06E10604556D6B5316A5'
PRIOR7C='ENG-JEE-SUNDAY-3D8C7C-20261222-184122-62aa8002'; R7C='689E6B024BDDE967ED40E441AC005A783E296FC6B9BD77165455AA65CBE36CD1'; M7C='9745063BCA9E04782BDE190E5BBACF7D7124F5979FCAAF3CA5CE3531D7943650'
PRIOR7D='ENG-JEE-SUNDAY-3D8C7D-20261222-185445-e5d2a0af'; R7D='A546E9CB1FE21D6699757F0C2D1C9FB9B70EDFD69979FDD497BCE9F452383FE7'; M7D='5F70AA4E53930C4A49F73F8E4AF6846AEB5534DC1775222D9E0740FAFD08F7BF'
PRIOR7E='ENG-JEE-SUNDAY-3D8C7E-20261223-114518-9df431cb'; R7E='24EDB0AA7CD14D1B695541A4315AC34E6DE30314034845F6F880744EA5758A47'; M7E='FD1A1E34DCD529F57D9F7D7004B71A5CF9A07EBD70AC99834514F3EC39D87D05'
TRACKED='06134C97FEB66CBFDF00C1F8220C04BC3B504FEF7AFD7A403287372AFFF1F2DB'
AID='asmt_reproductive_health_core'; PRIOR_E_IDS=('asmt_microbes_core','asmt_plant_kingdom_core'); PRIOR_D_IDS=('asmt_excretion_core','asmt_human_health_core'); PRIOR_B_IDS=('asmt_anatomy_core','asmt_biomolecules_core'); PRIOR_C_IDS=('asmt_breathing_core','asmt_cell_cycle_core')
def authority(p,recipe,rh,mh,n):
    r=p/recipe; m=p/'Artifact-Inventory-SHA256.csv'; ck(sha(r.read_bytes())==rh and sha(m.read_bytes())==mh,'receipt or manifest authority')
    mr=rows(m); ck(len(mr)==n and len({x['RelativePath'] for x in mr})==n,'manifest count')
    actual={f.relative_to(p).as_posix() for f in p.rglob('*') if f.is_file()}; ck(actual=={x['RelativePath'] for x in mr}|{r.name,m.name},'checkpoint coverage')
    for x in mr:
        safe(x['RelativePath']); b=(p/x['RelativePath']).read_bytes(); ck(len(b)==int(x['Bytes']) and sha(b)==x['SHA256'],'manifest mismatch '+x['RelativePath'])
    rec=load(r); ck(rec['Status']=='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE' and rec['GenerationExitCode']==0,'historical receipt')
    s=p/'Evidence/Verification-Summary.json'; ck(sha(s.read_bytes())==rec['SummarySHA256'],'summary hash')
    return rec,load(s)

PRIOR7F='ENG-JEE-SUNDAY-3D8C7F-20261223-115353-2b6ad352'; R7F='931AE0AC013328632BCF89036C97441848F0244231486DFC00310510F26168DA'; M7F='D32C87A2C8469BE784E44D6A95399CA81D3D1BCF4F85076A12DA3456C8E2CD8E'
CHECKPOINT='ENG-JEE-SUNDAY.3D.8C.7G'
CHEM='test_chem_batch2_grand_assessment'
JEE='app/src/main/java/com/example/data/repository/JeeSundayPaperContract.java'
JEE_HASH='81B9ADDA663A63E44CDEC222FA4F5A88E5A29661E35F57B63D5C21AFFFA8EE4F'
HOLD='HOLD_NOT_AUTHORIZED'
def countmap(x): return dict(sorted(collections.Counter(x).items()))
def original_key(q):
    opts=q['Options']; ck(len(opts)==4 and {o['Label'] for o in opts}==set('ABCD') and all(isinstance(o['Correct'],bool) for o in opts),'historical option structure '+q['QuestionID'])
    ks=[o['Label'] for o in opts if o['Correct']]; ck(len(ks)==1,'historical key '+q['QuestionID']); return ks[0]
def released(q):
    return any(q.get(x,False) for x in ('EligibilityAuthorized','RuntimeIntegrationAuthorized','IndependentTeacherApproval','AcademicReleaseApproval','PublicationAuthorized','Activated'))
def build(official,kit,out):
    handles=[('6D',PRIOR6,R6,M6,17,0,0),('7A',PRIOR7,R7,M7,13,5,5),('7B',PRIOR7B,R7B,M7B,13,20,25),('7C',PRIOR7C,R7C,M7C,13,20,45),('7D',PRIOR7D,R7D,M7D,13,16,61),('7E',PRIOR7E,R7E,M7E,13,20,81),('7F',PRIOR7F,R7F,M7F,13,10,91)]
    auth=[]; source={}; summaries={}; receiptprev=None
    for tag,dirname,rh,mh,n,batch,cum in handles:
        p=official/dirname; recipe='PREPVIA-3D8C'+tag+'-Receipt-'+dirname+'.json'
        rec,s=authority(p,recipe,rh,mh,n)
        ck(rec['Checkpoint']=='ENG-JEE-SUNDAY.3D.8C.'+tag and rec['ManifestSHA256']==mh and rec['ManifestFiles']==n,'receipt binding '+tag)
        if receiptprev is not None:
            ck(rec['PriorAcceptedReceiptSHA256']==receiptprev and s['PriorAcceptedReceiptSHA256']==receiptprev and s['NewOriginalDrafts']==batch and s.get('CumulativeNewOriginalDrafts',batch if tag=='7A' else None)==cum and s['BaselineDraftSlotsNotYetAuthored']==91-cum and s['MinimumTechnicalShortfallStillOpen']==91 and s['NewCapacityCredited']==0 and s['Activated']==0 and s['RightsClearances']==0 and s['IndependentTeacherApprovals']==0 and s['AcademicReleaseApprovals']==0 and not s['ComprehensiveRegressionAccepted'] and not s['FreshRegressionExecuted'] and not s['RuntimeSourceModified'] and not s['AssessmentCountChanged'] and not s['ProductionPromotion'],'prior stage boundary '+tag)
        auth.append({'Checkpoint':s['Checkpoint'],'Directory':dirname,'ReceiptFile':recipe,'ReceiptSHA256':rh,'ManifestSHA256':mh,'ManifestRowsVerified':n,'SummarySHA256':rec['SummarySHA256'],'PriorReceiptSHA256':receiptprev,'OwnerReceiptStatus':rec['Status'],'AcceptedUnderCTODecision':True})
        source[tag]=p/'Evidence'; summaries[tag]=s; receiptprev=rh
    owner=load(kit/'CTO-Acceptance-7F.json')
    ck(owner['Checkpoint']==CHECKPOINT and owner['AcceptedPrior']=='ENG-JEE-SUNDAY.3D.8C.7F' and owner['AcceptedPriorReceiptSHA256']==R7F and 'I formally accept ENG-JEE-SUNDAY.3D.8C.7F' in owner['OwnerDeclaration'] and '3D.8C.7G' in owner['OwnerDeclaration'],'CTO authorization')
    s6=summaries['6D']; sf=summaries['7F']; p6=source['6D']
    ck(s6['Originals']==251 and s6['Drafts']==166 and s6['RightsClearances']==0 and s6['TeacherApprovals']==0 and s6['AcademicReleaseApprovals']==0 and s6['AuthenticatedExactPYQ']==0 and s6['Activated']==0 and s6['NewCapacityCredited']==0 and sf['BaselineDraftingComplete'] and sf['CumulativeUniqueNewFingerprints']==91 and sf['RemainingBiologyDraftSlots']==0,'baseline authorities')
    c=load(p6/'Consolidated-Correction-Register.json'); d=load(p6/'Proposed-Draft-Inventory.json'); l=load(p6/'Provenance-and-Rights-Ledger.json'); impact=load(p6/'Assessment-Impact-31-Definitions.json')
    exc=rows(p6/'Duplicate-Syllabus-Remap-Exception-Register.csv'); clusters=load(p6/'Same-Concept-Review-Clusters.json')
    ck(len(c)==251 and len(d)==166 and len(l)==251 and len(impact)==31 and len(exc)==51 and len(clusters)==31,'6D counts')
    orig={x['QuestionID']:x for x in c}; drafts={x['Draft']['OriginalQuestionID']:x for x in d}; ledger={x['QuestionID']:x for x in l}; defs={x['AssessmentID']:x for x in impact}
    ck(len(orig)==len(ledger)==251 and set(orig)==set(ledger) and len(drafts)==166 and set(drafts)<=set(orig) and len(defs)==31,'6D identity uniqueness')
    ck(countmap(x['DispositionNormalized'] for x in c)=={'NO_CONTENT_CHANGE':85,'REPLACEMENT_DRAFT':39,'REVISION_DRAFT':127},'dispositions')
    ck(sum(x['RecordedClaim'] for x in l)==150 and countmap(x['NormalizedProvenance'] for x in l)==dict(sorted(s6['NormalizedProvenanceCounts'].items())),'historical provenance')
    exby=collections.defaultdict(list)
    for ex in exc:
        ck(ex['QuestionID'] in orig and (not ex['RelatedQuestionID'] or ex['RelatedQuestionID'] in orig) and ex['EligibilityChangeAuthorized']=='False' and ex['CapacityCredit']=='0','exception boundary')
        exby[ex['QuestionID']].append(ex)
    inv=official/'PREPVIA-3D8C6A-Handover-20261221-191330-7227637a'/'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'/'Candidate-Tracked-SHA256.csv'
    ck(sha(inv.read_bytes())==TRACKED,'tracked inventory authority'); tracked=rows(inv); ck(len(tracked)==len({x['Path'] for x in tracked})==473,'tracked rows')
    candidate=official/'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'/'Candidate'; texts={}; th={}
    for tr in tracked:
        safe(tr['Path']); b=(candidate/tr['Path']).read_bytes(); ck(sha(b)==tr['SHA256'].upper(),'tracked hash '+tr['Path']); th[tr['Path']]=tr['SHA256'].upper()
        if tr['Path'].startswith('app/src/main/') and tr['Path'].endswith('.kt'): texts[tr['Path']]=b.decode('utf-8-sig')
    ck(len(texts)==250,'Kotlin main source count')
    j=(candidate/JEE).read_bytes(); jt=j.decode('utf-8-sig'); jm=re.search(r'enum\s+Subject\s*\{\s*([^}]+)\}',jt); ck(sha(j)==th[JEE]==JEE_HASH and jm and {x.strip() for x in jm.group(1).split(',')}=={'PHYSICS','CHEMISTRY','MATHEMATICS'} and 'Question does not match its section' in jt and 'All PCM subjects required' in jt,'JEE PCM contract')
    seed='app/src/main/java/com/example/data/seed/'
    seedpaths=[seed+'AssessmentSeedData.kt']+[seed+f'ChemistryBatch{i}SeedData.kt' for i in range(1,4)]
    static={}
    def fields(b,k):
        m=re.search(r'\b'+k+r'\s*=\s*([^,\r\n]+)',b)
        return m.group(1).strip() if m else None
    for aid,a in sorted(defs.items()):
        hits=[]
        for sp in seedpaths:
            t=texts[sp]
            m=re.search(r'\bid\s*=\s*"'+re.escape(aid)+r'"\s*,(.*?)(?=\n\s*\)\s*,|\n\s*\)\s*\n)',t,re.S)
            if m: hits.append((sp,m.group(1),t.count('\n',0,m.start())+1))
        ck(len(hits)==1,'one static definition '+aid); sp,b,line=hits[0]; sk={k:fields(b,k) for k in ('subjectId','examType','assessmentType','selectionMode','chapterId','questionCount','isPublished')}
        ck(sk['examType']=='"NEET"' and sk['questionCount']==str(a['Requested']) and sk['isPublished']=='true','static exam/count contract '+aid)
        ck((a['Subject']=='subj_bio' and sk['subjectId']=='"BIOLOGY"') or (a['Subject']=='subj_chem' and sk['subjectId'] in ('SUBJECT_CHEMISTRY.id','ChemistryBatch1SeedData.SUBJECT_CHEMISTRY.id')),'static subject expression '+aid)
        static[aid]={'SourcePath':sp,'SourceSHA256':th[sp],'SourceLine':line,'SubjectExpression':sk['subjectId'],'Exam':'NEET','AssessmentType':sk['assessmentType'],'SelectionMode':sk['selectionMode'],'ChapterExpression':sk['chapterId'],'Requested':int(sk['questionCount']),'HistoricalSeedIsPublished':sk['isPublished']=='true','RuntimeActivationInferred':False}
    legacies=sf['LegacyAssessmentChapterMappingsRemainHeld']; ck(len(legacies)==9 and all(static[aid]['ChapterExpression']=='"'+legacy+'"' and static[aid]['AssessmentType']=='AssessmentType.CHAPTER_TEST.name' and static[aid]['SubjectExpression']=='"BIOLOGY"' for aid,legacy in legacies.items()),'legacy chapter mapping')
    refs=[]; evidence=[]; lineage=[]; rights=[]; new=[]; index=[]; memberships=collections.defaultdict(list); options_duplicate=[]; key_changes=0
    for a in impact:
        ids=a['ScopeAdjustedOriginalIDs']; ck(len(ids)==len(set(ids))==int(a['ScopeAdjustedCount']) and set(ids)<=set(orig),'scope ids '+a['AssessmentID'])
        for qid in ids: memberships[qid].append(a['AssessmentID'])
    def add_ev(kind,logical,q,source_tag,source_file,source_key,source_receipt,fpval,disp,prov,right,origfp,ids,context):
        ev={'EvidenceID':kind+':'+logical,'RecordType':kind,'LogicalQuestionID':logical,'QuestionID':q['QuestionID'],'FingerprintSHA256':fpval,'OriginalFingerprintSHA256':origfp,'SourceCheckpoint':source_tag,'SourceFile':source_file,'SourceRecordKey':source_key,'SourceReceiptSHA256':source_receipt,'Disposition':disp,'ProvenanceDisposition':prov,'RightsDisposition':right,'ProposedOrHistoricalAssessmentIDs':ids,'ReviewContext':context,'Question':q,'NewOriginalSlot':kind=='NEW_ORIGINAL_DRAFT','CapacityCredit':0,'EligibilityAuthorized':False,'RuntimeIntegrationAuthorized':False,'AcademicReleaseApproval':False,'IndependentTeacherApproval':False,'PublicationAuthorized':False,'Activated':False}
        evidence.append(ev)
        index.append({k:v for k,v in ev.items() if k not in ('Question','ReviewContext')}|{'ChapterID':q['ChapterID'],'ConceptID':q['ConceptID'],'CorrectKey':original_key(q),'Difficulty':q['Difficulty']})
        return ev['EvidenceID']
    for qid,x in sorted(orig.items()):
        q=x['Original']; ar=x['AcceptedReview']; le=ledger[qid]; f=fp(q); disp=x['DispositionNormalized']; ids=sorted(memberships[qid]); key0=original_key(q)
        ck(f==x['OriginalFingerprint']==q['RuntimeFingerprintSHA256']==ar['OriginalRuntimeFingerprintSHA256']==le['OriginalFingerprint'] and key0==ar['OriginalKey'] and sorted(ar['AssessmentIDs'])==ids and ar['RecordedPYQClaim']==le['RecordedClaim'] and x['ProvenanceNormalized']==le['NormalizedProvenance'] and not le['ExactOfficialItemKeyAuthenticated'] and not le['ReleaseAuthorized'] and not released(q) and not released(x) and not released(ar) and x['CapacityCredit']==0 and ar.get('CapacityCredit',0)==0,'original evidence '+qid)
        if len({norm(o['Text']) for o in q['Options']})!=4: options_duplicate.append(qid)
        ck((disp=='NO_CONTENT_CHANGE')==(qid not in drafts),'correction existence '+qid)
        e0=add_ev('HISTORICAL_ORIGINAL',qid,q,'ENG-JEE-SUNDAY.3D.8C.6D','Evidence/Consolidated-Correction-Register.json',qid,R6,f,disp,le['NormalizedProvenance'],le['RightsDisposition'],f,ids,{'AcceptedReviewCheckpoint':x['SourceCheckpoint'],'AcceptedReviewReceiptSHA256':x['ReceiptSHA256'],'HistoricalClaimRecorded':le['RecordedClaim'],'HistoricalClaims':le['HistoricalClaims'],'RawProvenance':le['RawProvenance'],'ReviewArtifactSHA256':x['ReviewArtifactSHA256'],'ExceptionTypes':sorted({e['Type'] for e in exby[qid]})})
        refs.append(('HISTORICAL_ORIGINAL',qid,q['Prompt'],q))
        rights.append({'EvidenceID':e0,'LogicalQuestionID':qid,'QuestionID':qid,'FingerprintSHA256':f,'RecordType':'HISTORICAL_ORIGINAL','RecordAttribution':'HISTORICAL_CLAIM_UNVERIFIED' if le['RecordedClaim'] else 'ORIGIN_UNKNOWN','HistoricalClaimRecordedForOriginal':le['RecordedClaim'],'HistoricalClaimsForOriginal':le['HistoricalClaims'],'HistoricalProvenance':le['NormalizedProvenance'],'HistoricalEvidence':le['Evidence'],'HistoricalReference':le['Reference'],'RightsDisposition':le['RightsDisposition'],'RequiredAction':le['RequiredAction'],'AuthenticatedExactPYQ':False,'RightsCleared':False,'TeacherApproved':False,'AcademicReleaseApproved':False,'EligibilityAuthorized':False,'CapacityCredit':0})
        alt=None; altfp=None; altqid=None; altconcept=None; altkey=None
        if qid in drafts:
            z=drafts[qid]; dq=z['Draft']; altfp=fp(dq); altkey=key(dq); altqid=dq['QuestionID']; altconcept=dq['ConceptID']; key_changes+=int(altkey!=key0)
            ck(altfp==z['ProposedFingerprint']==dq['ProposedFingerprintSHA256']==x['ProposedFingerprintCanonical']==ar['ProposedFingerprintSHA256'] and z['OriginalFingerprint']==f==dq['OriginalRuntimeFingerprintSHA256'] and z['OriginalKey']==key0 and z['ProposedKey']==altkey==ar['ProposedKey'] and z['SourceCheckpoint']==x['SourceCheckpoint'] and z['ReceiptSHA256']==x['ReceiptSHA256'] and z['OriginalConceptID']==q['ConceptID'] and dq.get('OriginalConceptID',z['OriginalConceptID'])==q['ConceptID'] and dq['ChapterID']==q['ChapterID'] and altqid==x['ProposedQuestionID'] and altconcept==x['ProposedConceptID'] and (altqid==qid)==(disp=='REVISION_DRAFT') and not released(dq) and dq.get('CapacityCredit',z['CapacityCredit'])==z['CapacityCredit']==0 and dq['AttributionStatus']=='NOT_A_VERIFIED_PYQ','alternate evidence '+qid)
            alt=add_ev('CORRECTION_DRAFT',qid,dq,'ENG-JEE-SUNDAY.3D.8C.6D','Evidence/Proposed-Draft-Inventory.json',qid,R6,altfp,disp,'NOT_A_VERIFIED_PYQ',dq['RightsClearance'],f,ids,{'RawDraftKind':dq['DraftKind'],'OriginalEvidenceID':e0,'HistoricalClaimContextOnly':le['RecordedClaim'],'ConceptRemapProposed':altconcept!=q['ConceptID'],'ExceptionTypes':sorted({e['Type'] for e in exby[qid]})})
            refs.append(('CORRECTION_DRAFT',altqid,dq['Prompt'],dq))
            rights.append({'EvidenceID':alt,'LogicalQuestionID':qid,'QuestionID':altqid,'FingerprintSHA256':altfp,'RecordType':'CORRECTION_DRAFT','RecordAttribution':'NOT_A_VERIFIED_PYQ','HistoricalClaimRecordedForOriginal':le['RecordedClaim'],'HistoricalClaimsForOriginal':le['HistoricalClaims'],'HistoricalProvenance':le['NormalizedProvenance'],'HistoricalEvidence':le['Evidence'],'HistoricalReference':le['Reference'],'RightsDisposition':dq['RightsClearance'],'RequiredAction':'Disposition linked historical origin and proposed draft rights separately; independent review and release required. Never inherit a historical exam attribution.','AuthenticatedExactPYQ':False,'RightsCleared':False,'TeacherApproved':False,'AcademicReleaseApproved':False,'EligibilityAuthorized':False,'CapacityCredit':0})
        lineage.append({'LogicalQuestionID':qid,'RecordKind':'HISTORICAL_LINEAGE','OriginalEvidenceID':e0,'OriginalQuestionID':qid,'OriginalFingerprintSHA256':f,'OriginalConceptID':q['ConceptID'],'OriginalKey':key0,'Disposition':disp,'AlternateEvidenceID':alt,'AlternateQuestionID':altqid,'AlternateFingerprintSHA256':altfp,'AlternateConceptID':altconcept,'AlternateKey':altkey,'ConditionalReviewPointer':alt if alt else e0,'ConditionalPointerIsSelectionAuthorization':False,'AssessmentIDs':ids,'ExceptionTypes':sorted({e['Type'] for e in exby[qid]}),'CountsAsAdditionalDraftSlot':False,'CapacityCredit':0,'ReleaseStatus':HOLD})
    ck(options_duplicate==['q_lw_nom_1'] and any(e['Type']=='ORIGINAL_DUPLICATE_OPTION_TEXT' for e in exby[options_duplicate[0]]) and key_changes==129,'historical accepted exception and key changes')
    perstage={}; assigned=collections.defaultdict(list); stagecounts=collections.Counter(); newby={}; oldids={e['QuestionID'] for e in evidence}; oldfps={e['FingerprintSHA256'] for e in evidence}; oldstems={norm(q[2]) for q in refs}; oldcontents={content(q[3]) for q in refs}
    prior_screens={}
    for tag,dirname,rh,mh,n,batch,cum in handles[1:]:
        qs=load(source[tag]/'New-Original-Question-Drafts.json'); scr=load(source[tag]/'Scoped-Duplicate-Screen.json')
        ck(len(qs)==batch and len(scr)==batch and len({z['QuestionID'] for z in scr})==batch,'draft stage count '+tag)
        screens_by={z['QuestionID']:z for z in scr}; perstage[tag]=batch
        for q in qs:
            qid=q['QuestionID']; f=fp(q); k=key(q); aidlist=q['ProposedAssessmentIDs']; ck(len(aidlist)==1 and aidlist[0] in defs,'single explicit assignment '+qid); aid=aidlist[0]; a=defs[aid]; sid=a['Subject']
            ck(f==q['FingerprintSHA256'] and k==q['CorrectKey'] and qid not in oldids and qid not in newby and f not in oldfps and norm(q['Prompt']) not in oldstems and content(q) not in oldcontents and not released(q) and q['CapacityCredit']==0 and q['ReplacesQuestionID'] is None and q['AttributionStatus']=='ORIGINAL_AI_ASSISTED_DRAFT_NOT_PYQ' and q['RightsClearance']=='PENDING_OWNER_ORIGIN_AND_RIGHTS_DISPOSITION','new draft boundary collision '+qid)
            ck((sid=='subj_bio' and aid in legacies and q['ChapterID'] in {orig[x]['Original']['ChapterID'] for x in a['ScopeAdjustedOriginalIDs']}) or (sid=='subj_chem' and aid==CHEM and q['ChapterID'] in {orig[x]['Original']['ChapterID'] for x in a['ScopeAdjustedOriginalIDs']}),'draft chapter compatibility '+qid)
            if tag in ('7D','7E','7F'): ck(q['ExamScope']=='NEET_ONLY_DRAFT' and q['JeeSundayEligible'] is False,'explicit NEET isolation '+qid)
            ck(qid in screens_by and all(qid not in t for t in texts.values()),'historical screen binding and source ID collision '+qid)
            prior_screens[qid]=screens_by[qid]; newby[qid]=q; assigned[aid].append(qid); stagecounts[(aid,tag)]+=1; oldids.add(qid); oldfps.add(f); oldstems.add(norm(q['Prompt'])); oldcontents.add(content(q))
            isolation='NEET_ONLY_DRAFT_EXPLICIT' if q.get('ExamScope')=='NEET_ONLY_DRAFT' else 'NEET_PROPOSED_DEFINITION_STATIC_ONLY'
            e=add_ev('NEW_ORIGINAL_DRAFT',qid,q,'ENG-JEE-SUNDAY.3D.8C.'+tag,'Evidence/New-Original-Question-Drafts.json',qid,rh,f,'NEW_ORIGINAL_DRAFT',q['AttributionStatus'],q['RightsClearance'],None,[aid],{'IsolationEvidence':isolation,'ProposedAssessmentSubject':sid,'ExplicitExamScope':q.get('ExamScope'),'ExistingJeeSundayEligibleFlag':q.get('JeeSundayEligible'),'ScopeNotExpanded':True})
            new.append({'EvidenceID':e,'OriginCheckpoint':'ENG-JEE-SUNDAY.3D.8C.'+tag,'SourceReceiptSHA256':rh,'ProposedAssessmentID':aid,'Subject':sid,'IsolationEvidence':isolation,'Question':q,'CapacityCredit':0,'ReleaseStatus':HOLD})
            lineage.append({'LogicalQuestionID':qid,'RecordKind':'NEW_ORIGINAL_LINEAGE','OriginalEvidenceID':e,'OriginalQuestionID':qid,'OriginalFingerprintSHA256':f,'OriginalConceptID':q['ConceptID'],'OriginalKey':k,'Disposition':'NEW_ORIGINAL_DRAFT','AlternateEvidenceID':None,'AlternateQuestionID':None,'AlternateFingerprintSHA256':None,'AlternateConceptID':None,'AlternateKey':None,'ConditionalReviewPointer':e,'ConditionalPointerIsSelectionAuthorization':False,'AssessmentIDs':[aid],'ExceptionTypes':[],'CountsAsAdditionalDraftSlot':True,'CapacityCredit':0,'ReleaseStatus':HOLD})
            rights.append({'EvidenceID':e,'LogicalQuestionID':qid,'QuestionID':qid,'FingerprintSHA256':f,'RecordType':'NEW_ORIGINAL_DRAFT','RecordAttribution':q['AttributionStatus'],'HistoricalClaimRecordedForOriginal':False,'HistoricalClaimsForOriginal':[],'HistoricalProvenance':'NO_HISTORICAL_PYQ_CLAIM_NEW_AI_ASSISTED_DRAFT','HistoricalEvidence':q['Provenance'],'HistoricalReference':q['SupportingBasis'],'RightsDisposition':q['RightsClearance'],'RequiredAction':'Establish owner origin and rights disposition, independent teacher review, academic release and eligibility under separate authority.','AuthenticatedExactPYQ':False,'RightsCleared':False,'TeacherApproved':False,'AcademicReleaseApproved':False,'EligibilityAuthorized':False,'CapacityCredit':0})
    ck(len(evidence)==len(index)==len(rights)==508 and len({e['EvidenceID'] for e in evidence})==508 and len({e['FingerprintSHA256'] for e in evidence})==508 and len(lineage)==len({e['LogicalQuestionID'] for e in lineage})==342 and len(new)==len(newby)==91 and len({e['QuestionID'] for e in evidence})==381 and len(assigned)==10,'cumulative identity reconciliation')
    ck(sum(z['Subject']=='subj_chem' for z in new)==5 and sum(z['Subject']=='subj_bio' for z in new)==86,'new subject counts')
    ck(sum(z['Question'].get('ExamScope')=='NEET_ONLY_DRAFT' for z in new)==46,'explicit isolation count')
    oldplan=load(source['7F']/'Capacity-Plan-10-Deficits.json'); plan={p['AssessmentID']:p for p in oldplan}; ck(len(plan)==10 and set(plan)==set(assigned),'7F plan identity')
    lin={e['LogicalQuestionID']:e for e in lineage}; assessments=[]; allocations=[]; mapping=[]
    for aid,a in sorted(defs.items()):
        req=int(a['Requested']); scope=int(a['ScopeAdjustedCount']); short=int(a['MinimumTechnicalShortfall']); nids=sorted(assigned.get(aid,[])); held=set(a['ExceptionRiskIDs']); ids=a['ScopeAdjustedOriginalIDs']; use_route=a['RefinedDisposition']=='HOLD_ROUTE'
        ck(held<=set(ids) and len(held)==a['ExceptionRiskCount'] and all(x in exby for x in held),'accepted exception membership '+aid)
        ck(scope-len(held)==a['HypotheticalPoolAfterExceptionHolds'] and (0 if use_route else max(0,req-scope+len(held)))==a['HypotheticalShortfallNotApproved'] and (0 if use_route else max(0,req-scope))==short,'accepted arithmetic '+aid)
        ck(sum(orig[q]['DispositionNormalized']=='NO_CONTENT_CHANGE' for q in ids)==a['NoContentChange'] and sum(orig[q]['DispositionNormalized']=='REVISION_DRAFT' for q in ids)==a['RevisionDrafts'] and sum(orig[q]['DispositionNormalized']=='REPLACEMENT_DRAFT' for q in ids)==a['ReplacementDrafts'] and sum(ledger[q]['RecordedClaim'] for q in ids)==a['RecordedClaims'] and a['RightsPending']==scope and a['TeacherApproved']==a['ReleaseApproved']==a['AuthenticatedPYQ']==a['NewCapacityCredited']==a['ReleaseEligibleCount']==0 and a['ReleaseStatus']==HOLD and str(a['Activated']).lower()=='false','accepted impact counts '+aid)
        ck(len(nids)==short,'direct baseline draft slots '+aid)
        if short:
            p=plan[aid]; ck(p['Requested']==req and p['ScopeAdjustedOriginalCount']==scope and p['AcceptedMinimumTechnicalShortfall']==short and p['CumulativeDrafted']==short and p['BaselineDraftSlotsNotYetAuthored']==0 and p['TechnicalShortfallStillOpenNoCredit']==short and p['DraftCapacityCredited']==0 and p['RefinedDisposition']==a['RefinedDisposition'] and p['PriorHypotheticalShortfallNotApproved']==a['HypotheticalShortfallNotApproved'],'7F plan preservation '+aid)
            for tag,field in [('7A','Prior7ADrafted'),('7B','Prior7BDrafted'),('7C','Prior7CDrafted'),('7D','Prior7DDrafted'),('7E','Prior7EDrafted'),('7F','New7FDrafted')]: ck(p[field]==stagecounts[(aid,tag)],'batch plan '+aid+' '+tag)
        conditional=scope+len(nids) if not use_route else None
        cautious=scope-len(held)+len(nids) if not use_route else None
        row={**a,'StaticSeed':static[aid],'AssignedNewDraftIDs':nids,'AssignedNewDraftCount':len(nids),'AssignedCorrectionAlternatesNotCapacity':a['RevisionDrafts']+a['ReplacementDrafts'],'BaselineDraftSlotsNotYetAuthored':short-len(nids),'ConditionalCountIfAllAssignedDraftsAndOriginalLineagesEventuallyCleared':conditional,'ConditionalBaselineShortfallNotApproved':None if use_route else max(0,req-conditional),'ConditionalCountIfHistoricalExceptionHoldsRetainedAndAllAssignedDraftsCleared':cautious,'ConditionalConservativeShortfallNotApproved':None if use_route else max(0,req-cautious),'CurrentTechnicalShortfallStillOpenNoCredit':short,'NewDraftCapacityCredited':0,'EffectiveReleaseEligibleCount':0,'AcademicReleaseApproval':False,'EligibilityAuthorized':False,'ActivatedBy7G':False,'ExistingDispositionUnchanged':a['RefinedDisposition'],'ExistingAdditionalFindingUnchanged':a['AdditionalFinding'],'ReleaseStatusUnchanged':HOLD,'PlanningOnlyNoCrossAssignment':True}
        assessments.append(row)
        for qid in ids:
            z=lin[qid]; allocations.append({'AssessmentID':aid,'LogicalQuestionID':qid,'Kind':'HISTORICAL_SCOPE_MEMBER','OriginalEvidenceID':z['OriginalEvidenceID'],'AlternateEvidenceID':z['AlternateEvidenceID'],'ConditionalReviewPointer':z['ConditionalReviewPointer'],'HistoricalExceptionRisk':qid in held,'CapacityCredit':0,'ReleaseEligible':False,'ReleaseStatus':HOLD})
        for qid in nids:
            z=lin[qid]; allocations.append({'AssessmentID':aid,'LogicalQuestionID':qid,'Kind':'DIRECT_NEW_DRAFT_ASSIGNMENT_ONLY','OriginalEvidenceID':z['OriginalEvidenceID'],'AlternateEvidenceID':None,'ConditionalReviewPointer':z['ConditionalReviewPointer'],'HistoricalExceptionRisk':False,'CapacityCredit':0,'ReleaseEligible':False,'ReleaseStatus':HOLD})
        if aid in legacies:
            canon=sorted({newby[qid]['ChapterID'] for qid in nids}); ck(len(canon)==1 and all(orig[q]['Original']['ChapterID']==canon[0] for q in ids),'canonical proposal '+aid)
            mapping.append({'AssessmentID':aid,'HistoricalSeedChapterID':legacies[aid],'ProposedCanonicalChapterID':canon[0],'OriginalScopeCount':scope,'DirectDrafts':len(nids),'Requested':req,'SourcePath':static[aid]['SourcePath'],'SourceSHA256':static[aid]['SourceSHA256'],'Disposition':'HOLD_MAPPING_APPROVAL_AND_RUNTIME_PROBE','MappingChanged':False,'EligibilityAuthorized':False})
    ck(len(allocations)==862 and len({(x['AssessmentID'],x['LogicalQuestionID']) for x in allocations})==862 and sum(x['Kind']=='HISTORICAL_SCOPE_MEMBER' for x in allocations)==771 and len(mapping)==9,'allocation counts')
    ck(sum(x['CurrentTechnicalShortfallStillOpenNoCredit'] for x in assessments)==91 and sum(x['AssignedNewDraftCount'] for x in assessments)==91 and sum(x['BaselineDraftSlotsNotYetAuthored'] for x in assessments)==0 and sum(x['HypotheticalShortfallNotApproved'] for x in assessments)==124 and sum(x['ConditionalConservativeShortfallNotApproved'] or 0 for x in assessments)==33 and all((x['ConditionalBaselineShortfallNotApproved'] or 0)==0 for x in assessments),'scenario accounting')
    pat=re.compile(r'\bprompt\s*=\s*(?:"""(.*?)"""|"((?:\\.|[^"\\\n])*)")',re.S)
    promptrefs=[(typ,loc,pr) for typ,loc,pr,_ in refs]
    for path,t in sorted(texts.items()):
        for mx in pat.finditer(t):
            pr=mx.group(1) if mx.group(1) is not None else mx.group(2)
            promptrefs.append(('TRACKED_KOTLIN_PROMPT_LITERAL',path+':'+str(t.count('\n',0,mx.start())+1),pr))
    litcount=sum(t=='TRACKED_KOTLIN_PROMPT_LITERAL' for t,_,_ in promptrefs); ck(litcount==569,'prompt literal count')
    def ts(s): return set(re.findall(r'\w+',norm(s)))
    indexed=[(typ,loc,pr,norm(pr),ts(pr)) for typ,loc,pr in promptrefs]+[('OTHER_NEW_ORIGINAL_DRAFT',qid,q['Prompt'],norm(q['Prompt']),ts(q['Prompt'])) for qid,q in sorted(newby.items())]
    screen=[]
    for qid,q in sorted(newby.items()):
        a=ts(q['Prompt']); normp=norm(q['Prompt']); scores=[]; exact=0
        for typ,loc,pr,npr,b in indexed:
            if typ=='OTHER_NEW_ORIGINAL_DRAFT' and loc==qid: continue
            exact+=int(normp==npr); score=len(a&b)/len(a|b) if a|b else 0; scores.append((score,typ,loc,pr))
        ck(exact==0,'cumulative exact prompt collision '+qid)
        scores.sort(key=lambda x:(-x[0],x[1],x[2]))
        screen.append({'QuestionID':qid,'FingerprintSHA256':fp(q),'PriorAuthenticatedScreen':prior_screens[qid],'ExactStemMatches':0,'Top3CumulativeLexicalMatches':[{'TokenJaccard':round(sc,6),'SourceType':typ,'Locator':loc,'Prompt':pr} for sc,typ,loc,pr in scores[:3]],'ComparedHistoricalVersions':417,'ComparedNewSiblings':90,'ComparedPromptLiterals':569,'IndependentSemanticReviewRequired':True,'DeduplicationOrEligibilityChangeAuthorized':False})
    for tr in tracked: ck(sha((candidate/tr['Path']).read_bytes())==th[tr['Path']],'tracked post-read hash '+tr['Path'])
    for tag,dirname,rh,mh,n,batch,cum in handles:
        p=official/dirname; ck(sha((p/'Artifact-Inventory-SHA256.csv').read_bytes())==mh and sha((p/('PREPVIA-3D8C'+tag+'-Receipt-'+dirname+'.json')).read_bytes())==rh,'authority post-read '+tag)
        for row in rows(p/'Artifact-Inventory-SHA256.csv'): ck(sha((p/row['RelativePath']).read_bytes())==row['SHA256'],'artifact post-read '+tag+' '+row['RelativePath'])
    gates={'Checkpoint':CHECKPOINT,'Status':HOLD,'ScopeBasisPreservedFrom7F':sf['ScopeBasis'],'ScopeReverificationPerformed':False,'RightsPendingEvidenceRecords':508,'RightsCleared':0,'IndependentTeacherApprovals':0,'AcademicReleaseApprovals':0,'AuthenticatedExactPYQ':0,'RecordedHistoricalClaimsOriginalLineages':150,'WithoutRecordedClaimsOriginalLineages':101,'NewOriginalDraftsNoClaim':91,'HistoricalExceptionRowsPreserved':51,'HistoricalSameConceptClustersPreserved':31,'LegacyMappingsHeld':mapping,'GrandCoverageAdditionalPlanningReserveNotApproved':sf['GrandCoverageAdditionalPlanningReserveNotApproved'],'GrandCoverageFinding':defs['asmt_neet_biology_grand_simulation']['AdditionalFinding'],'SpecialModeHolds':[{'AssessmentID':x['AssessmentID'],'Disposition':x['RefinedDisposition'],'Finding':x['AdditionalFinding']} for x in impact if x['RefinedDisposition'] in ('HOLD_PERSONALIZED_MODE','HOLD_PYQ_PROVENANCE','HOLD_FULL_SYLLABUS_COVERAGE','HOLD_ROUTE')],'BaselineDraftUnAuthored':0,'MinimumTechnicalShortfallStillOpen':91,'ConditionalConservativeDefinitionLevelResidualNotUnique':33,'ConditionalWarning':'33 is arithmetic from prior exception-held counts plus direct baseline drafts only, not a new unique capacity target, automatic waiver, content approval or authorization. Route-excluded assessment is not given a shortage. No cross-assessment pooling.','TargetedNativeAccepted':s6['TargetedNativeAccepted'],'HostAccepted':s6['HostAccepted'],'ComprehensivePassed':1600,'ComprehensiveExpected':1602,'HistoricalFailureIDs':s6['HistoricalFailureIDs'],'ComprehensiveRegressionAccepted':False,'FreshRegressionExecuted':False,'FreshJeeEndToEndIsolationExecuted':False,'NewCapacityCredited':0,'RuntimeSourceModified':False,'ProductionDatabaseModified':False,'AssessmentCountChanged':False,'EligibilityAuthorized':False,'Activated':0,'ProductionPromotion':False,'RequiredNextDecisions':['Independent content review and explicit rights/origin dispositions; verify provisional syllabus and historical claims','Separate authorized mapping/eligibility and assessment integration plan with no requested count reductions','Historical regression investigation and fresh comprehensive and JEE isolation validation','Separate explicit release approval; reserve authoring requires distinct authorization']}
    summary={'Checkpoint':CHECKPOINT,'Status':'CONSOLIDATED_INVENTORY_AND_CONDITIONAL_CAPACITY_RECONCILIATION_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','PriorAcceptedReceiptSHA256':R7F,'PriorManifestSHA256':M7F,'AcceptedAuthoritiesVerified':7,'PriorArtifactHashesVerified':sum(x[4] for x in handles),'AcademicEvidenceRecords':508,'OriginalHistoricalRecords':251,'CorrectionDraftVersions':166,'NoContentChange':85,'RevisionDrafts':127,'ReplacementDrafts':39,'CumulativeOriginalDrafts':91,'LogicalQuestionSlotsForPlanningOnly':342,'DistinctLiteralQuestionIDsAcrossVersions':381,'UniqueEvidenceFingerprints':508,'ChangedKeys':129,'HistoricalDuplicateOptionExceptionsPreserved':options_duplicate,'HistoricalPYQClaims':150,'HistoricalWithoutClaim':101,'AuthenticatedExactPYQ':0,'ChemistryNewDrafts':5,'BiologyNewDrafts':86,'OriginalDraftsByCheckpoint':perstage,'HistoricalExceptionRows':51,'HistoricalSameConceptClusters':31,'AssessmentDefinitions':31,'StaticNEETDefinitionsVerified':31,'StaticRequestedQuestionCountsMatched':31,'HistoricalScopeMembershipRows':771,'DirectNewDraftAssignmentRows':91,'AllocationRows':862,'DefinitionsWithBaselineDeficit':10,'BaselineDraftSlotsNotYetAuthored':0,'ConditionalBaselineShortfallNotApproved':0,'MinimumTechnicalShortfallStillOpen':91,'PriorConservativeDefinitionLevelShortfallsNotUnique':124,'ConditionalConservativeResidualNotUniqueNotApproved':33,'GrandCoverageAdditionalPlanningReserveNotApproved':sf['GrandCoverageAdditionalPlanningReserveNotApproved'],'LegacyMappingsHeld':9,'HistoricalRouteExcludedDefinitions':1,'NewCapacityCredited':0,'RightsClearances':0,'IndependentTeacherApprovals':0,'AcademicReleaseApprovals':0,'ReleaseEligibleCount':0,'Activated':0,'TrackedCandidateInventorySHA256':TRACKED,'TrackedCandidateFilesBeforeAndAfter':473,'TrackedCandidateMismatches':0,'KotlinMainFilesScanned':len(texts),'KotlinPromptLiteralsScanned':litcount,'CumulativeNewDraftsScreened':91,'ExactNewStemCollisions':0,'ExactNewStructuredContentCollisions':0,'NewIDCollisions':0,'MaximumCumulativeTokenJaccardObserved':max(z['Top3CumulativeLexicalMatches'][0]['TokenJaccard'] for z in screen),'JeeSundayPaperContractSHA256':sha(j),'JeeSundayStaticSubjects':['PHYSICS','CHEMISTRY','MATHEMATICS'],'NewDraftsAssignedToJeeSunday':0,'JeeSundayFreshEndToEndIsolationTestExecuted':False,'TargetedNativeAccepted':503,'HostAccepted':444,'ComprehensivePassed':1600,'ComprehensiveExpected':1602,'ComprehensiveRegressionAccepted':False,'HistoricalFailureIDs':s6['HistoricalFailureIDs'],'FreshRegressionExecuted':False,'RuntimeSourceModified':False,'ProductionDatabaseModified':False,'AssessmentCountChanged':False,'ProductionPromotion':False,'Limit':'Static evidence/conditional arithmetic only; no fresh academic review, no global semantic originality proof; no eligibility decision.'}
    out.mkdir(parents=True,exist_ok=False)
    dump(out/'Academic-Evidence-508.json',evidence); csvwrite(out/'Academic-Evidence-Index-508.csv',index)
    dump(out/'Logical-Lineage-342.json',lineage); csvwrite(out/'Logical-Lineage-342.csv',lineage)
    dump(out/'Consolidated-New-Original-Drafts-91.json',new)
    csvwrite(out/'Consolidated-New-Original-Drafts-91.csv',[{**{k:v for k,v in x.items() if k!='Question'},'QuestionID':x['Question']['QuestionID'],'ChapterID':x['Question']['ChapterID'],'ConceptID':x['Question']['ConceptID'],'FingerprintSHA256':x['Question']['FingerprintSHA256'],'CorrectKey':x['Question']['CorrectKey'],'Difficulty':x['Question']['Difficulty'],'Prompt':x['Question']['Prompt'],'Options':x['Question']['Options'],'Explanation':x['Question']['Explanation'],'Objective':x['Question']['LearningObjective']} for x in new])
    dump(out/'Provenance-Rights-Version-Ledger-508.json',rights); csvwrite(out/'Provenance-Rights-Version-Ledger-508.csv',rights)
    dump(out/'Assessment-Reconciliation-31.json',assessments); csvwrite(out/'Assessment-Reconciliation-31.csv',assessments)
    csvwrite(out/'Assessment-Allocation-862.csv',allocations); csvwrite(out/'Legacy-Chapter-Mapping-Holds-9.csv',mapping)
    (out/'Accepted-6D-Exception-Register-51.csv').write_bytes((p6/'Duplicate-Syllabus-Remap-Exception-Register.csv').read_bytes())
    (out/'Accepted-6D-Same-Concept-Clusters-31.json').write_bytes((p6/'Same-Concept-Review-Clusters.json').read_bytes())
    dump(out/'Cumulative-Scoped-Duplicate-Screen-91.json',screen)
    dump(out/'Authority-Chain-7.json',auth); dump(out/'Outstanding-Gates.json',gates); dump(out/'Verification-Summary.json',summary)
    print(json.dumps(summary,ensure_ascii=True))
if __name__=='__main__':
    p=argparse.ArgumentParser(); p.add_argument('--official',type=Path,required=True); p.add_argument('--kit',type=Path,required=True); p.add_argument('--out',type=Path,required=True); a=p.parse_args(); build(a.official,a.kit,a.out)
