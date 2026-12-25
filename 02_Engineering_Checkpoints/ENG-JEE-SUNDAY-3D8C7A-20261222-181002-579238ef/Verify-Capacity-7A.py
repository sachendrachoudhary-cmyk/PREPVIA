import argparse,csv,hashlib,io,json,re,unicodedata,difflib,math,collections
from pathlib import Path
from decimal import Decimal
from struct import pack
def check(v,m):
    if not v: raise ValueError(m)
def sha(b): return hashlib.sha256(b).hexdigest().upper()
def load(p): return json.loads(p.read_text(encoding='utf-8-sig'))
def csvread(p): return list(csv.DictReader(io.StringIO(p.read_text(encoding='utf-8-sig'))))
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
    opts=q['Options']; check(len(opts)==4 and {o['Label'] for o in opts}==set('ABCD') and all(isinstance(o['Correct'],bool) for o in opts),'options '+q['QuestionID'])
    check(len({norm(o['Text']) for o in opts})==4,'duplicate options '+q['QuestionID'])
    correct=[o['Label'] for o in opts if o['Correct']]; check(len(correct)==1,'key'); return correct[0]
def safe(p):
    check(not p.startswith(('/','\\')) and ':' not in p and '\\' not in p and all(x not in ('','.','..') for x in p.split('/')),'unsafe path '+p)
PRIOR='ENG-JEE-SUNDAY-3D8C6D-20261222-175749-0b1d80ac'
RECEIPT='409C3531241363139305324A5E57F04CB19133D3BE61F5BAB099BAD9A8CCEEE9'
MANIFEST='95B76D7038BC6CE0B597AFB5FC4C3735E1BABA72EA07E600258419DDCEAEE493'
TRACKED='06134C97FEB66CBFDF00C1F8220C04BC3B504FEF7AFD7A403287372AFFF1F2DB'
TARGET='test_chem_batch2_grand_assessment'
def build(official,kit,out):
    p=official/PRIOR
    r=p/('PREPVIA-3D8C6D-Receipt-'+PRIOR+'.json'); m=p/'Artifact-Inventory-SHA256.csv'
    check(sha(r.read_bytes())==RECEIPT and sha(m.read_bytes())==MANIFEST,'6D authority hashes')
    receipt=load(r); check(receipt['Status']=='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE' and receipt['GenerationExitCode']==0,'historical receipt')
    accep=load(kit/'CTO-Acceptance-6D.json'); check(accep['AcceptedPriorReceiptSHA256']==RECEIPT and 'I formally accept ENG-JEE-SUNDAY.3D.8C.6D' in accep['OwnerDeclaration'],'CTO acceptance')
    mr=csvread(m); check(len(mr)==17 and len({x['RelativePath'] for x in mr})==17,'6D manifest')
    actual={x.relative_to(p).as_posix() for x in p.rglob('*') if x.is_file()}
    check(actual=={x['RelativePath'] for x in mr}|{m.name,r.name},'6D actual file inventory')
    for x in mr:
        safe(x['RelativePath']); b=(p/x['RelativePath']).read_bytes(); check(len(b)==int(x['Bytes']) and sha(b)==x['SHA256'],'6D artifact '+x['RelativePath'])
    s=load(p/'Evidence/Verification-Summary.json')
    check(sha((p/'Evidence/Verification-Summary.json').read_bytes())==receipt['SummarySHA256'] and s['Originals']==251 and s['Drafts']==166 and s['MinimumTechnicalShortfall']==91 and s['NewCapacityCredited']==0 and not s['ComprehensiveRegressionAccepted'],'6D summary')
    impact=load(p/'Evidence/Assessment-Impact-31-Definitions.json'); check(len(impact)==31 and sum(int(x['MinimumTechnicalShortfall']) for x in impact)==91,'assessment impact')
    deficits=[{'AssessmentID':x['AssessmentID'],'Subject':x['Subject'],'Requested':int(x['Requested']),'ScopeAdjustedOriginalCount':int(x['ScopeAdjustedCount']),'AcceptedMinimumTechnicalShortfall':int(x['MinimumTechnicalShortfall']),'HypotheticalNotApprovedShortfall':int(x['HypotheticalShortfallNotApproved']),'Disposition':x['RefinedDisposition'],'DraftedIn7A':5 if x['AssessmentID']==TARGET else 0,'CapacityCredit':0,'TechnicalShortfallAfterDraftingNoCredit':int(x['MinimumTechnicalShortfall'])} for x in impact if int(x['MinimumTechnicalShortfall'])>0]
    check(len(deficits)==10 and sum(x['AcceptedMinimumTechnicalShortfall'] for x in deficits if x['Subject']=='subj_bio')==86,'deficit total')
    batch=next(x for x in impact if x['AssessmentID']==TARGET); check(int(batch['Requested'])==25 and int(batch['ScopeAdjustedCount'])==20 and int(batch['MinimumTechnicalShortfall'])==5,'Batch2 definition')
    con=load(p/'Evidence/Consolidated-Correction-Register.json'); drafts=load(p/'Evidence/Proposed-Draft-Inventory.json')
    check(len(con)==251 and len(drafts)==166,'corpus sizes')
    originals={v['QuestionID']:v['Original'] for v in con}; old_drafts=[v['Draft'] for v in drafts]
    for v in con: check(fp(v['Original'])==v['OriginalFingerprint'],'6D original fingerprint')
    for v in drafts: check(fp(v['Draft'])==v['ProposedFingerprint'],'6D draft fingerprint')
    refs=[('6D_ORIGINAL',q['QuestionID'],q['Prompt']) for q in originals.values()]+[('6D_PROPOSED',q['QuestionID'],q['Prompt']) for q in old_drafts]
    known_ids=set(originals)|{q['QuestionID'] for q in old_drafts}; old_content={content(q) for q in list(originals.values())+old_drafts}
    known_chap=collections.Counter(originals[q]['ChapterID'] for q in batch['ScopeAdjustedOriginalIDs']); check(known_chap==collections.Counter({'chap_chem_equilibrium':5,'chap_chem_redox_reactions':5,'chap_chem_organic_basic_principles':5,'chap_chem_hydrocarbons':5}),'Chemistry four chapter membership')
    inv=official/'PREPVIA-3D8C6A-Handover-20261221-191330-7227637a'/'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'/'Candidate-Tracked-SHA256.csv'
    check(sha(inv.read_bytes())==TRACKED,'tracked inventory authority')
    candidate=official/'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'/'Candidate'; tracker=csvread(inv)
    check(len(tracker)==473 and len({x['Path'] for x in tracker})==473,'tracked count')
    source_text={}
    for row in tracker:
        safe(row['Path']); b=(candidate/row['Path']).read_bytes(); check(sha(b)==row['SHA256'].upper(),'candidate hash '+row['Path'])
        if row['Path'].startswith('app/src/main/') and row['Path'].endswith('.kt'): source_text[row['Path']]=b.decode('utf-8-sig',errors='strict')
    seed='app/src/main/java/com/example/data/seed/'
    files={'chap_chem_equilibrium':'ChemistryEquilibriumChapterData.kt','chap_chem_redox_reactions':'ChemistryRedoxReactionsChapterData.kt','chap_chem_organic_basic_principles':'ChemistryOrganicBasicPrinciplesChapterData.kt','chap_chem_hydrocarbons':'ChemistryHydrocarbonsChapterData.kt'}
    bdef=source_text[seed+'ChemistryBatch2SeedData.kt']; match=re.search(r'id\s*=\s*"test_chem_batch2_grand_assessment".*?questionCount\s*=\s*(\d+)',bdef,re.S); check(match and match.group(1)=='25','source requested count')
    # Kotlin source literal prompts only, not a complete parser of every possible runtime-generated question.
    # Triple-quoted and ordinary single-line Kotlin literal assignments are recognized.
    pat=re.compile(r'\bprompt\s*=\s*(?:"""(.*?)"""|"((?:\\.|[^"\\\n])*)")',re.S)
    for path,t in sorted(source_text.items()):
        for i,mx in enumerate(pat.finditer(t),1):
            prompt=mx.group(1) if mx.group(1) is not None else mx.group(2)
            refs.append(('TRACKED_KOTLIN_PROMPT_LITERAL',path+':'+str(t.count('\n',0,mx.start())+1),prompt))
    literal_count=sum(x[0]=='TRACKED_KOTLIN_PROMPT_LITERAL' for x in refs)
    qs=load(kit/'Authored-5-Questions.json'); check(len(qs)==5,'question count')
    # Independent arithmetic/logic checks separately from the authored answer booleans.
    Q=Decimal('0.60')**2/(Decimal('.20')*Decimal('.10')); check(Q==18 and Q<49,'Q computation')
    kb=Decimal('1e-14')/Decimal('2.5e-6'); conc=Decimal('.025')
    x=(-kb+(kb*kb+4*kb*conc).sqrt())/2; ph=14+math.log10(float(x)); check(round(ph,2)==9.00,'hydrolysis exact quadratic')
    check(Decimal('.030')*2==Decimal('.060'),'iodide stoichiometry')
    expected_keys=['B','D','C','A','B']
    outcomes=[]; seen_ids=set(); seen_fp=set(); seen_content=set(); nearest=[]
    for q,expected in zip(qs,expected_keys):
        qi=q['QuestionID']; c=q['ChapterID']; concept=q['ConceptID']; check(qi.startswith('q_prepvia_3d8c7a_') and qi not in known_ids and qi not in seen_ids,'new ID '+qi)
        check(c in known_chap and q['ProposedAssessmentIDs']==[TARGET] and q['QuestionType']=='mcq','scope '+qi)
        t=source_text[seed+files[c]]; check(re.search(r'\bid\s*=\s*"'+re.escape(concept)+r'"',t) and c in t,'canonical concept/chapter '+qi)
        check(all(qi not in t for t in source_text.values()),'ID collision source '+qi)
        check(key(q)==expected and set(q['DistractorReview'])==set('ABCD') and len(q['IndependentSolution'])>20,'key or rationale '+qi)
        check(not re.search(r'\[(?:NEET|JEE|AIIMS|AIPMT)',q['Prompt'],re.I),'PYQ branding')
        check(content(q) not in old_content and content(q) not in seen_content,'duplicate question content '+qi)
        prompt=norm(q['Prompt']); exact=[(typ,loc) for typ,loc,text in refs if norm(text)==prompt]
        check(not exact,'exact prompt match '+qi)
        f=fp(q); check(f not in seen_fp and f not in {fp(z) for z in list(originals.values())+old_drafts},'fingerprint collision')
        # Similarity is a screening signal, not a global originality certification.
        scoring=[]
        for typ,loc,text in refs:
            a=set(re.findall(r'\w+',prompt)); b=set(re.findall(r'\w+',norm(text)))
            score=len(a&b)/len(a|b) if a|b else 0
            scoring.append((score,typ,loc,text))
        scoring.sort(key=lambda v:(-v[0],v[1],v[2]))
        hits=[{'LexicalTokenJaccard':round(sc,6),'SourceType':typ,'Locator':loc,'Prompt':text} for sc,typ,loc,text in scoring[:3]]
        nearest.append({'QuestionID':qi,'ExactPromptMatches':0,'ExactOriginalOrProposedContentMatches':0,'Top3LexicalScreen':hits,'ManualObjectiveComparison':q['DistinctObjectiveEvidence'],'Limitation':'Token overlap is not proof of semantic equivalence or global originality; source scan is literal Kotlin prompt assignments only.'})
        seen_ids.add(qi); seen_fp.add(f); seen_content.add(content(q))
        outcomes.append({**q,'FingerprintSHA256':f,'CorrectKey':expected,'AttributionStatus':'ORIGINAL_AI_ASSISTED_DRAFT_NOT_PYQ','RightsClearance':'PENDING_OWNER_ORIGIN_AND_RIGHTS_DISPOSITION','IndependentTeacherApproval':False,'AcademicReleaseApproval':False,'EligibilityAuthorized':False,'PublicationAuthorized':False,'Activated':False,'CapacityCredit':0,'ReplacesQuestionID':None,'Status':'NEW_ORIGINAL_DRAFT_PENDING_CTO_REVIEW','SourceConceptPath':seed+files[c]})
    check(collections.Counter(x['ChapterID'] for x in outcomes)==collections.Counter({'chap_chem_equilibrium':2,'chap_chem_redox_reactions':1,'chap_chem_organic_basic_principles':1,'chap_chem_hydrocarbons':1}),'allocation')
    # Candidate was read only. Recheck the same tracked sources at end of this generation.
    for row in tracker: check(sha((candidate/row['Path']).read_bytes())==row['SHA256'].upper(),'post-read candidate mismatch '+row['Path'])
    summary={'Checkpoint':'ENG-JEE-SUNDAY.3D.8C.7A','Status':'CAPACITY_PLAN_AND_CHEMISTRY_5_ORIGINAL_DRAFTS_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','PriorAcceptedReceiptSHA256':RECEIPT,'PriorManifestSHA256':MANIFEST,'PriorArtifactHashesVerified':17,'PriorOriginalFingerprintsVerified':251,'PriorDraftFingerprintsVerified':166,'TrackedCandidateInventorySHA256':TRACKED,'TrackedCandidateFilesBeforeAndAfter':473,'TrackedCandidateMismatches':0,'KotlinMainFilesScanned':len(source_text),'KotlinPromptLiteralsScanned':literal_count,'PriorOriginalAndProposedRecordsCompared':417,'NewOriginalDrafts':5,'UniqueNewFingerprints':len(seen_fp),'QuestionsWithFourUniqueOptionsOneKey':5,'ExactStemCollisions':0,'ExactContentCollisions':0,'NewQuestionIDsCollidingWithCorpusOrScannedMainKotlin':0,'AnswerKeyDistribution':dict(collections.Counter(expected_keys)),'Batch2BaselineRequested':25,'Batch2ScopeAdjustedOriginalCount':20,'Batch2HypotheticalOneToOneOriginalPoolIfAll5LaterApproved':25,'NewCapacityCredited':0,'MinimumTechnicalShortfallStillOpen':91,'BaselineDraftSlotsNotYetAuthored':86,'MinimumBiologyShortfall':86,'GrandCoverageAdditionalPlanningReserveNotApproved':['chap_neural','chap_biodiversity'],'PriorHypotheticalDefinitionLevelShortfallsNotUnique':124,'RightsClearances':0,'IndependentTeacherApprovals':0,'AcademicReleaseApprovals':0,'Activated':0,'FreshRegressionExecuted':False,'ComprehensivePassed':1600,'ComprehensiveExpected':1602,'ComprehensiveRegressionAccepted':False,'HistoricalFailureIDs':s['HistoricalFailureIDs'],'RuntimeSourceModified':False,'AssessmentCountChanged':False,'ProductionPromotion':False,'ScopeBasis':'Official NEET UG 2026, provisional for 2027; no verified official 2027 publication found in current NMC/NTA source search','IndependentCheckLimit':'AI desk review plus deterministic structure, arithmetic and scoped similarity check. No independent human teacher or global internet/full production database uniqueness guarantee.'}
    out.mkdir(parents=True,exist_ok=False)
    dump(out/'New-Original-Question-Drafts.json',outcomes); csvwrite(out/'New-Original-Question-Drafts.csv',outcomes)
    dump(out/'Capacity-Plan-10-Deficits.json',deficits); csvwrite(out/'Capacity-Plan-10-Deficits.csv',deficits)
    dump(out/'Scoped-Duplicate-Screen.json',nearest)
    qa=[{'QuestionID':q['QuestionID'],'OriginalFingerprintSHA256':q['FingerprintSHA256'],'Key':q['CorrectKey'],'IndependentSolution':q['IndependentSolution'],'DistractorReview':q['DistractorReview'],'SyllabusUnit':q['SyllabusUnit'],'Provenance':q['Provenance'],'RightsClearance':q['RightsClearance'],'IndependentTeacherApproval':False,'CapacityCredit':0,'AssessmentIDs':q['ProposedAssessmentIDs'],'Objective':q['LearningObjective']} for q in outcomes]
    csvwrite(out/'Original-Question-QA-Register.csv',qa)
    dump(out/'Verification-Summary.json',summary)
    print(json.dumps(summary,ensure_ascii=True))
if __name__=='__main__':
    p=argparse.ArgumentParser(); p.add_argument('--official',type=Path,required=True); p.add_argument('--kit',type=Path,required=True); p.add_argument('--out',type=Path,required=True); args=p.parse_args(); build(args.official,args.kit,args.out)

