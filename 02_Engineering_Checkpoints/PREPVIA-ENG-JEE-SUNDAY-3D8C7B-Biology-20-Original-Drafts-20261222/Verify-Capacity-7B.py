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
TRACKED='06134C97FEB66CBFDF00C1F8220C04BC3B504FEF7AFD7A403287372AFFF1F2DB'
AID='asmt_anatomy_core'; BID='asmt_biomolecules_core'
def authority(p,recipe,rh,mh,n):
    r=p/recipe; m=p/'Artifact-Inventory-SHA256.csv'; ck(sha(r.read_bytes())==rh and sha(m.read_bytes())==mh,'receipt or manifest authority')
    mr=rows(m); ck(len(mr)==n and len({x['RelativePath'] for x in mr})==n,'manifest count')
    actual={f.relative_to(p).as_posix() for f in p.rglob('*') if f.is_file()}; ck(actual=={x['RelativePath'] for x in mr}|{r.name,m.name},'checkpoint coverage')
    for x in mr:
        safe(x['RelativePath']); b=(p/x['RelativePath']).read_bytes(); ck(len(b)==int(x['Bytes']) and sha(b)==x['SHA256'],'manifest mismatch '+x['RelativePath'])
    rec=load(r); ck(rec['Status']=='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE' and rec['GenerationExitCode']==0,'historical receipt')
    s=p/'Evidence/Verification-Summary.json'; ck(sha(s.read_bytes())==rec['SummarySHA256'],'summary hash')
    return rec,load(s)
def build(official,kit,out):
    p6=official/PRIOR6; p7=official/PRIOR7
    r6,s6=authority(p6,'PREPVIA-3D8C6D-Receipt-'+PRIOR6+'.json',R6,M6,17)
    r7,s7=authority(p7,'PREPVIA-3D8C7A-Receipt-'+PRIOR7+'.json',R7,M7,13)
    ck(r7['PriorAcceptedReceiptSHA256']==R6 and s6['Originals']==251 and s6['Drafts']==166 and s6['MinimumTechnicalShortfall']==91 and s7['NewOriginalDrafts']==5 and s7['NewCapacityCredited']==0 and s7['MinimumTechnicalShortfallStillOpen']==91 and not s7['ComprehensiveRegressionAccepted'],'authority boundary')
    owner=load(kit/'CTO-Acceptance-7A.json'); ck(owner['AcceptedPriorReceiptSHA256']==R7 and 'I formally accept ENG-JEE-SUNDAY.3D.8C.7A' in owner['OwnerDeclaration'],'CTO decision')
    impact=load(p6/'Evidence/Assessment-Impact-31-Definitions.json'); ck(len(impact)==31 and sum(int(x['MinimumTechnicalShortfall']) for x in impact)==91,'31 definition impact')
    defs={x['AssessmentID']:x for x in impact}
    con=load(p6/'Evidence/Consolidated-Correction-Register.json'); dr=load(p6/'Evidence/Proposed-Draft-Inventory.json')
    originals={x['QuestionID']:x['Original'] for x in con}; prior_drafts=[x['Draft'] for x in dr]; prior7=load(p7/'Evidence/New-Original-Question-Drafts.json')
    ck(len(con)==len(originals)==251 and len(dr)==166 and len(prior7)==5,'corpus counts')
    for v in con: ck(fp(v['Original'])==v['OriginalFingerprint'],'original fingerprint')
    for v in dr: ck(fp(v['Draft'])==v['ProposedFingerprint'],'6D draft fingerprint')
    for q in prior7: ck(fp(q)==q['FingerprintSHA256'] and q['CapacityCredit']==0 and not q['Activated'] and q['ReplacesQuestionID'] is None,'7A draft fingerprint or boundary')
    structured=list(originals.values())+prior_drafts+prior7; ck(len(structured)==422,'structured comparisons')
    refs=[('6D_ORIGINAL',q['QuestionID'],q['Prompt']) for q in originals.values()]+[('6D_PROPOSED',q['QuestionID'],q['Prompt']) for q in prior_drafts]+[('7A_NEW_ORIGINAL_DRAFT',q['QuestionID'],q['Prompt']) for q in prior7]
    ids={q['QuestionID'] for q in structured}; old_content={content(q) for q in structured}; old_fps={fp(q) for q in structured}
    for aid,ch in [(AID,'chap_anatomy'),(BID,'chap_biomolecules')]:
        d=defs[aid]; ck(int(d['Requested'])==15 and int(d['ScopeAdjustedCount'])==5 and int(d['MinimumTechnicalShortfall'])==10 and len(d['ScopeAdjustedOriginalIDs'])==5 and all(originals[q]['ChapterID']==ch for q in d['ScopeAdjustedOriginalIDs']),'chapter pool '+aid)
    inv=official/'PREPVIA-3D8C6A-Handover-20261221-191330-7227637a'/'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'/'Candidate-Tracked-SHA256.csv'
    ck(sha(inv.read_bytes())==TRACKED,'tracked inventory SHA'); tracker=rows(inv); ck(len(tracker)==len({v['Path'] for v in tracker})==473,'track count')
    candidate=official/'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'/'Candidate'; texts={}
    for row in tracker:
        safe(row['Path']); b=(candidate/row['Path']).read_bytes(); ck(sha(b)==row['SHA256'].upper(),'candidate mismatch '+row['Path'])
        if row['Path'].startswith('app/src/main/') and row['Path'].endswith('.kt'): texts[row['Path']]=b.decode('utf-8-sig')
    seed='app/src/main/java/com/example/data/seed/'; files={'chap_anatomy':'AnatomyChapterData.kt','chap_biomolecules':'BiomoleculesChapterData.kt'}
    asource=texts[seed+'AssessmentSeedData.kt']; legacies={AID:'ch_anatomy_flowering_plants',BID:'ch_biomolecules'}
    for aid,legacy in legacies.items():
        m=re.search(r'id\s*=\s*"'+re.escape(aid)+r'".*?chapterId\s*=\s*"([^"]+)".*?questionCount\s*=\s*(\d+)',asource,re.S); ck(m and m.group(1)==legacy and m.group(2)=='15','historical seed contract '+aid)
    pat=re.compile(r'\bprompt\s*=\s*(?:"""(.*?)"""|"((?:\\.|[^"\\\n])*)")',re.S)
    for path,t in sorted(texts.items()):
        for mx in pat.finditer(t):
            prompt=mx.group(1) if mx.group(1) is not None else mx.group(2)
            refs.append(('TRACKED_KOTLIN_PROMPT_LITERAL',path+':'+str(t.count('\n',0,mx.start())+1),prompt))
    countlit=sum(typ=='TRACKED_KOTLIN_PROMPT_LITERAL' for typ,_,_ in refs)
    raw=rows(kit/'Authored-20-Questions.psv','|'); ck(len(raw)==20 and len({x['ID'] for x in raw})==20 and all(None not in x and all(v is not None and v.strip() for v in x.values()) for x in raw),'authoring schema')
    expected_keys=list('ABCDABCDABCDABCDABCD'); ck([x['Key'] for x in raw]==expected_keys,'separate answer key sequence')
    # Deterministic quantitative cross-checks; other conceptual answers evaluated by desk review.
    ck(8-1==7 and 360//2-84==96 and (360-2*84)//2==96,'numeric answers')
    ck(raw[10]['C']=='7' and raw[17]['B']=='96','numeric key alignment')
    qs=[]
    for x,k in zip(raw,expected_keys):
        chap='chap_anatomy' if x['ID'].startswith('anat_') else 'chap_biomolecules'; aid=AID if chap=='chap_anatomy' else BID; unit='Biology U2: flowering plant tissues and primary anatomy' if chap=='chap_anatomy' else 'Biology U3: biomolecules, enzymes and cell function'
        q={'QuestionID':'q_prepvia_3d8c7b_bio_'+x['ID'],'ChapterID':chap,'ConceptID':x['ConceptID'],'QuestionType':'mcq','Difficulty':x['Difficulty'],'Prompt':x['Prompt'],'Options':[{'Label':l,'Text':x[l],'Correct':l==k} for l in 'ABCD'],'Explanation':x['Explanation'],'LearningObjective':x['Objective'],'SyllabusUnit':unit,'IndependentSolution':x['IndependentSolution'],'DistractorReview':{l:x['Reason'+l] for l in 'ABCD'},'DistinctObjectiveEvidence':x['DistinctObjectiveEvidence'],'ProposedAssessmentIDs':[aid],'Provenance':'New AI-assisted original PREPVIA question authored on 22 Dec 2026 for 7B with new scenario and distractors; no claimed historical exam locator. Not a rights grant.','SupportingBasis':'NMC NEET UG 2026 '+unit+'; manifest-verified '+files[chap]+' canonical concept (read-only).'}
        ck(q['ConceptID']!='c_secondary_growth_wood_periderm','secondary-growth hold')
        qs.append(q)
    ck(collections.Counter(q['ChapterID'] for q in qs)==collections.Counter({'chap_anatomy':10,'chap_biomolecules':10}),'10+10')
    ck(len({norm(q['LearningObjective']) for q in qs})==20,'objective labels distinct')
    stemset=set(); fps=set(); contentset=set(); used=set(); result=[]; screens=[]
    for q,k in zip(qs,expected_keys):
        qi=q['QuestionID']; ch=q['ChapterID']; cid=q['ConceptID']; t=texts[seed+files[ch]]
        ck(qi not in ids and qi not in used and all(qi not in t1 for t1 in texts.values()),'ID collision '+qi)
        ck(re.search(r'\bid\s*=\s*"'+re.escape(cid)+r'"',t) and ch in t,'canonical concept '+qi)
        ck(key(q)==k and q['Difficulty'] in ('Easy','Medium','Hard') and set(q['DistractorReview'])==set('ABCD'),'key or review '+qi)
        ck(not re.search(r'\[(?:NEET|JEE|AIPMT|AIIMS)',q['Prompt'],re.I),'exam branding')
        p=norm(q['Prompt']); ck(p not in stemset and not any(norm(x)==p for _,_,x in refs),'exact stem duplicate '+qi)
        c=content(q); f=fp(q); ck(c not in old_content and c not in contentset and f not in old_fps and f not in fps,'content/fingerprint collision '+qi)
        # Lexical screening includes prior corpus, tracked literal prompts, and all other 7B drafts.
        other=refs+[('7B_SIBLING',z['QuestionID'],z['Prompt']) for z in qs if z['QuestionID']!=qi]
        a=set(re.findall(r'\w+',p)); scoring=[]
        for typ,loc,pr in other:
            b=set(re.findall(r'\w+',norm(pr))); sc=len(a&b)/len(a|b) if a|b else 0
            scoring.append((sc,typ,loc,pr))
        scoring.sort(key=lambda v:(-v[0],v[1],v[2]))
        hits=[{'LexicalTokenJaccard':round(sc,6),'SourceType':typ,'Locator':loc,'Prompt':text} for sc,typ,loc,text in scoring[:3]]
        screens.append({'QuestionID':qi,'ExactPromptMatches':0,'ExactStructuredContentMatches':0,'Top3LexicalScreen':hits,'AcceptedObjectiveContrast':q['DistinctObjectiveEvidence'],'ScreenLimit':'Exact normalization and token Jaccard across supplied structured corpus, sibling drafts and Kotlin prompt literals; not exhaustive semantic, internet or runtime DB uniqueness.'})
        stemset.add(p); fps.add(f); contentset.add(c); used.add(qi)
        result.append({**q,'FingerprintSHA256':f,'CorrectKey':k,'AttributionStatus':'ORIGINAL_AI_ASSISTED_DRAFT_NOT_PYQ','RightsClearance':'PENDING_OWNER_ORIGIN_AND_RIGHTS_DISPOSITION','IndependentTeacherApproval':False,'AcademicReleaseApproval':False,'EligibilityAuthorized':False,'PublicationAuthorized':False,'Activated':False,'CapacityCredit':0,'ReplacesQuestionID':None,'Status':'NEW_ORIGINAL_DRAFT_PENDING_CTO_REVIEW','SourceConceptPath':seed+files[ch]})
    for row in tracker: ck(sha((candidate/row['Path']).read_bytes())==row['SHA256'].upper(),'post-read mismatch '+row['Path'])
    plans=[]
    for d in impact:
        n=int(d['MinimumTechnicalShortfall'])
        if not n: continue
        aid=d['AssessmentID']; prior=5 if aid=='test_chem_batch2_grand_assessment' else 0; new=10 if aid in (AID,BID) else 0
        plans.append({'AssessmentID':aid,'Subject':d['Subject'],'Requested':int(d['Requested']),'ScopeAdjustedOriginalCount':int(d['ScopeAdjustedCount']),'AcceptedMinimumTechnicalShortfall':n,'Prior7ADrafted':prior,'New7BDrafted':new,'CumulativeDrafted':prior+new,'BaselineDraftSlotsNotYetAuthored':n-prior-new,'TechnicalShortfallStillOpenNoCredit':n,'DraftCapacityCredited':0,'RefinedDisposition':d['RefinedDisposition'],'PriorHypotheticalShortfallNotApproved':int(d['HypotheticalShortfallNotApproved'])})
    ck(len(plans)==10 and sum(x['CumulativeDrafted'] for x in plans)==25 and sum(x['BaselineDraftSlotsNotYetAuthored'] for x in plans)==66,'plan reconciliation')
    summary={'Checkpoint':'ENG-JEE-SUNDAY.3D.8C.7B','Status':'20_ORIGINAL_BIOLOGY_DRAFTS_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','PriorAcceptedReceiptSHA256':R7,'PriorManifestSHA256':M7,'Prior6DReceiptSHA256':R6,'Prior6DManifestSHA256':M6,'Prior6DArtifactHashesVerified':17,'Prior7AArtifactHashesVerified':13,'PriorOriginalFingerprintsVerified':251,'PriorCorrectionDraftFingerprintsVerified':166,'Prior7AOriginalDraftFingerprintsVerified':5,'PriorStructuredRecordsCompared':422,'SiblingDraftsComparedPerItem':19,'TrackedCandidateInventorySHA256':TRACKED,'TrackedCandidateFilesBeforeAndAfter':473,'TrackedCandidateMismatches':0,'KotlinMainFilesScanned':len(texts),'KotlinPromptLiteralsScanned':countlit,'NewOriginalDrafts':20,'AnatomyDrafts':10,'BiomoleculesDrafts':10,'CumulativeNewOriginalDrafts':25,'UniqueNewFingerprints':20,'QuestionsWithFourUniqueOptionsOneKey':20,'ExactStemCollisions':0,'ExactStructuredContentCollisions':0,'NewQuestionIDCollisions':0,'AnswerKeyDistribution':dict(collections.Counter(expected_keys)),'MaximumTokenJaccardObserved':max(z['Top3LexicalScreen'][0]['LexicalTokenJaccard'] for z in screens),'MinimumTechnicalShortfallStillOpen':91,'BaselineDraftSlotsNotYetAuthored':66,'RemainingBiologyDraftSlots':66,'NewCapacityCredited':0,'PriorConservativeDefinitionLevelShortfallsNotUnique':124,'GrandCoverageAdditionalPlanningReserveNotApproved':['chap_neural','chap_biodiversity'],'LegacyAssessmentChapterMappingsRemainHeld':legacies,'ScopeBasis':'NEET UG 2026 official Biology U2/U3, provisional for 2027. No 2027 update established at this checkpoint. Avoid legacy secondary-growth details and enzyme kinetic-constant scope holds.','RightsClearances':0,'IndependentTeacherApprovals':0,'AcademicReleaseApprovals':0,'Activated':0,'FreshRegressionExecuted':False,'ComprehensivePassed':1600,'ComprehensiveExpected':1602,'ComprehensiveRegressionAccepted':False,'HistoricalFailureIDs':s6['HistoricalFailureIDs'],'RuntimeSourceModified':False,'AssessmentCountChanged':False,'ProductionPromotion':False,'IndependentCheckLimit':'AI academic desk review, deterministic structure and numeric checks, scoped exact and lexical comparison; not independent teacher review or full bank/internet semantic uniqueness.'}
    out.mkdir(parents=True,exist_ok=False); dump(out/'New-Original-Question-Drafts.json',result); csvwrite(out/'New-Original-Question-Drafts.csv',result)
    dump(out/'Capacity-Plan-10-Deficits.json',plans); csvwrite(out/'Capacity-Plan-10-Deficits.csv',plans)
    dump(out/'Scoped-Duplicate-Screen.json',screens)
    csvwrite(out/'Original-Question-QA-Register.csv',[{'QuestionID':q['QuestionID'],'FingerprintSHA256':q['FingerprintSHA256'],'CorrectKey':q['CorrectKey'],'IndependentSolution':q['IndependentSolution'],'DistractorReview':q['DistractorReview'],'SyllabusUnit':q['SyllabusUnit'],'Provenance':q['Provenance'],'RightsClearance':q['RightsClearance'],'IndependentTeacherApproval':False,'CapacityCredit':0,'AssessmentIDs':q['ProposedAssessmentIDs'],'Objective':q['LearningObjective']} for q in result])
    dump(out/'Verification-Summary.json',summary); print(json.dumps(summary,ensure_ascii=True))
if __name__=='__main__':
    p=argparse.ArgumentParser(); p.add_argument('--official',type=Path,required=True); p.add_argument('--kit',type=Path,required=True); p.add_argument('--out',type=Path,required=True); a=p.parse_args(); build(a.official,a.kit,a.out)
