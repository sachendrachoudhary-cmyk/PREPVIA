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
def build(official,kit,out):
    p6=official/PRIOR6; p7=official/PRIOR7; p7b=official/PRIOR7B; p7c=official/PRIOR7C; p7d=official/PRIOR7D; p7e=official/PRIOR7E
    r6,s6=authority(p6,'PREPVIA-3D8C6D-Receipt-'+PRIOR6+'.json',R6,M6,17)
    r7,s7=authority(p7,'PREPVIA-3D8C7A-Receipt-'+PRIOR7+'.json',R7,M7,13)
    r7b,s7b=authority(p7b,'PREPVIA-3D8C7B-Receipt-'+PRIOR7B+'.json',R7B,M7B,13)
    r7c,s7c=authority(p7c,'PREPVIA-3D8C7C-Receipt-'+PRIOR7C+'.json',R7C,M7C,13)
    r7d,s7d=authority(p7d,'PREPVIA-3D8C7D-Receipt-'+PRIOR7D+'.json',R7D,M7D,13)
    r7e,s7e=authority(p7e,'PREPVIA-3D8C7E-Receipt-'+PRIOR7E+'.json',R7E,M7E,13)
    ck(r7e['PriorAcceptedReceiptSHA256']==R7D and s7e['NewOriginalDrafts']==20 and s7e['CumulativeNewOriginalDrafts']==81 and s7e['BaselineDraftSlotsNotYetAuthored']==10 and s7e['NewCapacityCredited']==0 and s7e['MinimumTechnicalShortfallStillOpen']==91 and not s7e['ComprehensiveRegressionAccepted'] and s7e['JeeSundayEligibleDrafts']==0 and s7e['NeetOnlyDrafts']==20 and s7e['Activated']==0,'7E authority boundary')
    ck(r7d['PriorAcceptedReceiptSHA256']==R7C and s7d['NewOriginalDrafts']==16 and s7d['CumulativeNewOriginalDrafts']==61 and s7d['BaselineDraftSlotsNotYetAuthored']==30 and s7d['NewCapacityCredited']==0 and s7d['MinimumTechnicalShortfallStillOpen']==91 and not s7d['ComprehensiveRegressionAccepted'] and s7d['JeeSundayEligibleDrafts']==0 and s7d['NeetOnlyDrafts']==16 and s7d['Activated']==0,'7D authority boundary')
    ck(r7c['PriorAcceptedReceiptSHA256']==R7B and s7c['NewOriginalDrafts']==20 and s7c['CumulativeNewOriginalDrafts']==45 and s7c['BaselineDraftSlotsNotYetAuthored']==46 and s7c['NewCapacityCredited']==0 and s7c['MinimumTechnicalShortfallStillOpen']==91 and not s7c['ComprehensiveRegressionAccepted'],'7C authority boundary')
    ck(r7b['PriorAcceptedReceiptSHA256']==R7 and s7b['NewOriginalDrafts']==20 and s7b['CumulativeNewOriginalDrafts']==25 and s7b['BaselineDraftSlotsNotYetAuthored']==66 and s7b['NewCapacityCredited']==0 and s7b['MinimumTechnicalShortfallStillOpen']==91 and not s7b['ComprehensiveRegressionAccepted'],'7B authority boundary')
    ck(r7['PriorAcceptedReceiptSHA256']==R6 and s6['Originals']==251 and s6['Drafts']==166 and s6['MinimumTechnicalShortfall']==91 and s7['NewOriginalDrafts']==5 and s7['NewCapacityCredited']==0 and s7['MinimumTechnicalShortfallStillOpen']==91 and not s7['ComprehensiveRegressionAccepted'],'authority boundary')
    owner=load(kit/'CTO-Acceptance-7E.json'); ck(owner['AcceptedPriorReceiptSHA256']==R7E and owner['AcceptedPrior']=='ENG-JEE-SUNDAY.3D.8C.7E' and 'I formally accept ENG-JEE-SUNDAY.3D.8C.7E' in owner['OwnerDeclaration'] and 'ENG-JEE-SUNDAY.3D.8C.7F' in owner['OwnerDeclaration'] and 'Reproductive Health' in owner['OwnerDeclaration'],'CTO decision')
    impact=load(p6/'Evidence/Assessment-Impact-31-Definitions.json'); ck(len(impact)==31 and sum(int(x['MinimumTechnicalShortfall']) for x in impact)==91,'31 definition impact')
    defs={x['AssessmentID']:x for x in impact}
    con=load(p6/'Evidence/Consolidated-Correction-Register.json'); dr=load(p6/'Evidence/Proposed-Draft-Inventory.json')
    originals={x['QuestionID']:x['Original'] for x in con}; prior_drafts=[x['Draft'] for x in dr]; prior7=load(p7/'Evidence/New-Original-Question-Drafts.json'); prior7b=load(p7b/'Evidence/New-Original-Question-Drafts.json'); prior7c=load(p7c/'Evidence/New-Original-Question-Drafts.json'); prior7d=load(p7d/'Evidence/New-Original-Question-Drafts.json'); prior7e=load(p7e/'Evidence/New-Original-Question-Drafts.json')
    ck(len(con)==len(originals)==251 and len(dr)==166 and len(prior7)==5 and len(prior7b)==20 and len(prior7c)==20 and len(prior7d)==16 and len(prior7e)==20,'corpus counts')
    for v in con: ck(fp(v['Original'])==v['OriginalFingerprint'],'original fingerprint')
    for v in dr: ck(fp(v['Draft'])==v['ProposedFingerprint'],'6D draft fingerprint')
    for q in prior7: ck(fp(q)==q['FingerprintSHA256'] and q['CapacityCredit']==0 and not q['Activated'] and q['ReplacesQuestionID'] is None,'7A draft fingerprint or boundary')
    for q in prior7b: ck(fp(q)==q['FingerprintSHA256'] and q['CapacityCredit']==0 and not q['Activated'] and q['ReplacesQuestionID'] is None and not q['EligibilityAuthorized'] and not q['AcademicReleaseApproval'],'7B draft fingerprint or boundary')
    for q in prior7c: ck(fp(q)==q['FingerprintSHA256'] and q['CapacityCredit']==0 and not q['Activated'] and q['ReplacesQuestionID'] is None and not q['EligibilityAuthorized'] and not q['AcademicReleaseApproval'],'7C draft fingerprint or boundary')
    for q in prior7d: ck(fp(q)==q['FingerprintSHA256'] and q['CapacityCredit']==0 and not q['Activated'] and q['ReplacesQuestionID'] is None and not q['EligibilityAuthorized'] and not q['AcademicReleaseApproval'] and q['ExamScope']=='NEET_ONLY_DRAFT' and not q['JeeSundayEligible'],'7D draft fingerprint or boundary')
    for q in prior7e: ck(fp(q)==q['FingerprintSHA256'] and q['CapacityCredit']==0 and not q['Activated'] and q['ReplacesQuestionID'] is None and not q['EligibilityAuthorized'] and not q['AcademicReleaseApproval'] and q['ExamScope']=='NEET_ONLY_DRAFT' and not q['JeeSundayEligible'],'7E draft fingerprint or boundary')
    priornew=prior7+prior7b+prior7c+prior7d+prior7e
    ck(len(priornew)==81 and len({q['QuestionID'] for q in priornew})==81 and len({fp(q) for q in priornew})==81 and all(q['CapacityCredit']==0 and not q['Activated'] and not q['PublicationAuthorized'] and not q['EligibilityAuthorized'] and not q['IndependentTeacherApproval'] and not q['AcademicReleaseApproval'] and q['ReplacesQuestionID'] is None for q in priornew),'81 prior original drafts boundary')
    structured=list(originals.values())+prior_drafts+priornew; ck(len(structured)==498,'structured comparisons')
    refs=[('6D_ORIGINAL',q['QuestionID'],q['Prompt']) for q in originals.values()]+[('6D_PROPOSED',q['QuestionID'],q['Prompt']) for q in prior_drafts]+[('7A_NEW_ORIGINAL_DRAFT',q['QuestionID'],q['Prompt']) for q in prior7]+[('7B_NEW_ORIGINAL_DRAFT',q['QuestionID'],q['Prompt']) for q in prior7b]+[('7C_NEW_ORIGINAL_DRAFT',q['QuestionID'],q['Prompt']) for q in prior7c]+[('7D_NEW_ORIGINAL_DRAFT',q['QuestionID'],q['Prompt']) for q in prior7d]+[('7E_NEW_ORIGINAL_DRAFT',q['QuestionID'],q['Prompt']) for q in prior7e]
    ids={q['QuestionID'] for q in structured}; old_content={content(q) for q in structured}; old_fps={fp(q) for q in structured}
    for aid,ch,n0 in [(AID,'chap_repro_health',5)]:
        d=defs[aid]; ck(int(d['Requested'])==15 and int(d['ScopeAdjustedCount'])==n0 and int(d['MinimumTechnicalShortfall'])==15-n0 and len(d['ScopeAdjustedOriginalIDs'])==n0 and all(originals[q]['ChapterID']==ch for q in d['ScopeAdjustedOriginalIDs']),'chapter pool '+aid)
    inv=official/'PREPVIA-3D8C6A-Handover-20261221-191330-7227637a'/'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'/'Candidate-Tracked-SHA256.csv'
    ck(sha(inv.read_bytes())==TRACKED,'tracked inventory SHA'); tracker=rows(inv); ck(len(tracker)==len({v['Path'] for v in tracker})==473,'track count')
    candidate=official/'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'/'Candidate'; texts={}
    for row in tracker:
        safe(row['Path']); b=(candidate/row['Path']).read_bytes(); ck(sha(b)==row['SHA256'].upper(),'candidate mismatch '+row['Path'])
        if row['Path'].startswith('app/src/main/') and row['Path'].endswith('.kt'): texts[row['Path']]=b.decode('utf-8-sig')
    seed='app/src/main/java/com/example/data/seed/'; files={'chap_repro_health':'ReproductiveHealthChapterData.kt'}
    asource=texts[seed+'AssessmentSeedData.kt']; legacies={AID:'ch_reproductive_health'}
    for aid,legacy in legacies.items():
        m=re.search(r'id\s*=\s*"'+re.escape(aid)+r'".*?chapterId\s*=\s*"([^"]+)".*?questionCount\s*=\s*(\d+)',asource,re.S); ck(m and m.group(1)==legacy and m.group(2)=='15','historical seed contract '+aid)
    # Read-only exam isolation: authenticate target NEET chapter definitions and sealed JEE PCM contract.
    exam_ids=list(PRIOR_B_IDS)+list(PRIOR_C_IDS)+list(PRIOR_D_IDS)+list(PRIOR_E_IDS)+[AID]
    exam_checks={}
    for aid in exam_ids:
        m=re.search(r'id\s*=\s*"'+re.escape(aid)+r'".*?subjectId\s*=\s*"([^"]+)".*?examType\s*=\s*"([^"]+)".*?assessmentType\s*=\s*AssessmentType\.([A-Z_]+)\.name',asource,re.S)
        ck(m is not None and m.groups()==('BIOLOGY','NEET','CHAPTER_TEST'),'NEET-only seed definition '+aid)
        exam_checks[aid]={'Subject':'BIOLOGY','Exam':'NEET','AssessmentType':'CHAPTER_TEST'}
    for q in prior7b+prior7c+prior7d+prior7e: ck(all(a in exam_checks for a in q['ProposedAssessmentIDs']),'prior NEET draft mapping')
    jpath='app/src/main/java/com/example/data/repository/JeeSundayPaperContract.java'
    jrow=next((r for r in tracker if r['Path']==jpath),None); ck(jrow is not None,'tracked JEE paper contract')
    jb=(candidate/jpath).read_bytes(); ck(sha(jb)==jrow['SHA256'].upper(),'JEE contract hash')
    jt=jb.decode('utf-8-sig'); jm=re.search(r'enum\s+Subject\s*\{\s*([^}]+)\}',jt)
    ck(jm is not None and {x.strip() for x in jm.group(1).split(',')}=={'PHYSICS','CHEMISTRY','MATHEMATICS'},'JEE PCM-only subject enum')
    ck('Question does not match its section' in jt and 'All PCM subjects required' in jt,'JEE section isolation checks present')
    pat=re.compile(r'\bprompt\s*=\s*(?:"""(.*?)"""|"((?:\\.|[^"\\\n])*)")',re.S)
    for path,t in sorted(texts.items()):
        for mx in pat.finditer(t):
            prompt=mx.group(1) if mx.group(1) is not None else mx.group(2)
            refs.append(('TRACKED_KOTLIN_PROMPT_LITERAL',path+':'+str(t.count('\n',0,mx.start())+1),prompt))
    countlit=sum(typ=='TRACKED_KOTLIN_PROMPT_LITERAL' for typ,_,_ in refs)
    raw=rows(kit/'Authored-10-Questions.psv','|'); ck(len(raw)==10 and len({x['ID'] for x in raw})==10 and all(None not in x and all(v is not None and v.strip() for v in x.values()) for x in raw),'authoring schema')
    expected_keys=list('BDACBADCBA'); ck([x['Key'] for x in raw]==expected_keys,'separate answer key sequence'); ck(all(x['Reason'+k].startswith('Correct:') and all(not x['Reason'+l].startswith('Correct:') for l in 'ABCD' if l!=k) for x,k in zip(raw,expected_keys)),'distractor rationale key alignment'); ck(all(re.fullmatch(r'rh_0(?:0[1-9]|10)',x['ID']) for x in raw),'ID namespace')
    # Conceptual questions only; no quantitative clinical thresholds or procedural guidance.
    qs=[]
    for x,k in zip(raw,expected_keys):
        chap='chap_repro_health'; aid=AID; unit='Biology U6: reproductive health'
        q={'QuestionID':'q_prepvia_3d8c7f_bio_'+x['ID'],'ChapterID':chap,'ConceptID':x['ConceptID'],'QuestionType':'mcq','Difficulty':x['Difficulty'],'Prompt':x['Prompt'],'Options':[{'Label':l,'Text':x[l],'Correct':l==k} for l in 'ABCD'],'Explanation':x['Explanation'],'LearningObjective':x['Objective'],'SyllabusUnit':unit,'IndependentSolution':x['IndependentSolution'],'DistractorReview':{l:x['Reason'+l] for l in 'ABCD'},'DistinctObjectiveEvidence':x['DistinctObjectiveEvidence'],'ProposedAssessmentIDs':[aid],'ExamScope':'NEET_ONLY_DRAFT','JeeSundayEligible':False,'Provenance':'New AI-assisted original PREPVIA question authored on 23 Dec 2026 for 7F with new scenario and distractors; no claimed historical exam locator. Not a rights grant.','SupportingBasis':'NMC NEET UG 2026 '+unit+'; manifest-verified '+files[chap]+' canonical concept (read-only); NCERT Class XII Reproductive Health, 2026-27 reprint, https://ncert.nic.in/textbook/pdf/lebo103.pdf. Prior legal and clinical assertions remain held.'}
        qs.append(q)
    ck(collections.Counter(q['ChapterID'] for q in qs)==collections.Counter({'chap_repro_health':10}),'10 reproductive health drafts')
    ck(len({norm(q['LearningObjective']) for q in qs})==10,'objective labels distinct')
    stemset=set(); fps=set(); contentset=set(); used=set(); result=[]; screens=[]
    for q,k in zip(qs,expected_keys):
        qi=q['QuestionID']; ch=q['ChapterID']; cid=q['ConceptID']; t=texts[seed+files[ch]]
        ck(qi not in ids and qi not in used and all(qi not in t1 for t1 in texts.values()),'ID collision '+qi)
        ck(re.search(r'\bid\s*=\s*"'+re.escape(cid)+r'"',t) and ch in t,'canonical concept '+qi)
        ck(key(q)==k and q['Difficulty'] in ('Easy','Medium','Hard') and set(q['DistractorReview'])==set('ABCD'),'key or review '+qi)
        ck(not re.search(r'\[(?:NEET|JEE|AIPMT|AIIMS)',q['Prompt'],re.I),'exam branding')
        p=norm(q['Prompt']); ck(p not in stemset and not any(norm(x)==p for _,_,x in refs),'exact stem duplicate '+qi)
        c=content(q); f=fp(q); ck(c not in old_content and c not in contentset and f not in old_fps and f not in fps,'content/fingerprint collision '+qi)
        # Lexical screening includes prior corpus, tracked literal prompts, and all other 7F drafts.
        other=refs+[('7F_SIBLING',z['QuestionID'],z['Prompt']) for z in qs if z['QuestionID']!=qi]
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
    # Reconcile final baseline plan against the immutable 6D definitions and exact previous 7E plan.
    oldplan=load(p7e/'Evidence/Capacity-Plan-10-Deficits.json')
    ck(len(oldplan)==10 and len({p['AssessmentID'] for p in oldplan})==10 and sum(p['BaselineDraftSlotsNotYetAuthored'] for p in oldplan)==10,'7E baseline plan')
    allnew=priornew+result
    ck(len(allnew)==91 and len({q['QuestionID'] for q in allnew})==91 and len({fp(q) for q in allnew})==91 and len({norm(q['Prompt']) for q in allnew})==91 and len({content(q) for q in allnew})==91,'cumulative original distinctness')
    ck(all(len(q['ProposedAssessmentIDs'])==1 for q in allnew),'single baseline draft slot')
    priorcounts=collections.Counter(q['ProposedAssessmentIDs'][0] for q in priornew)
    counts=collections.Counter(q['ProposedAssessmentIDs'][0] for q in allnew)
    ck(len(counts)==10 and counts[AID]==10 and counts['test_chem_batch2_grand_assessment']==5 and sum(counts[a] for a in exam_ids)==86,'91-slot mapping')
    plans=[]
    for p in oldplan:
        aid=p['AssessmentID']; d=defs[aid]; n=int(d['MinimumTechnicalShortfall']); inc=10 if aid==AID else 0
        ck(n==p['AcceptedMinimumTechnicalShortfall'] and p['Requested']==int(d['Requested']) and p['ScopeAdjustedOriginalCount']==int(d['ScopeAdjustedCount']) and p['CumulativeDrafted']==priorcounts[aid] and p['TechnicalShortfallStillOpenNoCredit']==n and p['DraftCapacityCredited']==0 and p['BaselineDraftSlotsNotYetAuthored']==inc,'prior plan boundary '+aid)
        q={**p,'Prior7EDrafted':p['New7EDrafted'],'New7FDrafted':inc,'CumulativeDrafted':p['CumulativeDrafted']+inc,'BaselineDraftSlotsNotYetAuthored':p['BaselineDraftSlotsNotYetAuthored']-inc}; del q['New7EDrafted']
        ck(q['CumulativeDrafted']==counts[aid]==n and q['BaselineDraftSlotsNotYetAuthored']==0,'final baseline plan '+aid); plans.append(q)
    ck(len(plans)==10 and sum(x['CumulativeDrafted'] for x in plans)==91 and sum(x['BaselineDraftSlotsNotYetAuthored'] for x in plans)==0 and sum(x['TechnicalShortfallStillOpenNoCredit'] for x in plans)==91,'plan reconciliation')
    summary={'Checkpoint':'ENG-JEE-SUNDAY.3D.8C.7F','Status':'10_NEET_ONLY_ORIGINAL_BIOLOGY_DRAFTS_AND_BASELINE_DRAFTING_COMPLETE_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','PriorAcceptedReceiptSHA256':R7E,'PriorManifestSHA256':M7E,'Prior7DReceiptSHA256':R7D,'Prior7DManifestSHA256':M7D,'Prior7CReceiptSHA256':R7C,'Prior7CManifestSHA256':M7C,'Prior7BReceiptSHA256':R7B,'Prior7BManifestSHA256':M7B,'Prior7AReceiptSHA256':R7,'Prior7AManifestSHA256':M7,'Prior6DReceiptSHA256':R6,'Prior6DManifestSHA256':M6,'Prior6DArtifactHashesVerified':17,'Prior7AArtifactHashesVerified':13,'Prior7BArtifactHashesVerified':13,'Prior7CArtifactHashesVerified':13,'Prior7DArtifactHashesVerified':13,'Prior7EArtifactHashesVerified':13,'PriorOriginalFingerprintsVerified':251,'PriorCorrectionDraftFingerprintsVerified':166,'Prior7AOriginalDraftFingerprintsVerified':5,'Prior7BOriginalDraftFingerprintsVerified':20,'Prior7COriginalDraftFingerprintsVerified':20,'Prior7DOriginalDraftFingerprintsVerified':16,'Prior7EOriginalDraftFingerprintsVerified':20,'PriorStructuredRecordsCompared':498,'SiblingDraftsComparedPerItem':9,'TrackedCandidateInventorySHA256':TRACKED,'TrackedCandidateFilesBeforeAndAfter':473,'TrackedCandidateMismatches':0,'KotlinMainFilesScanned':len(texts),'KotlinPromptLiteralsScanned':countlit,'NewOriginalDrafts':10,'ReproductiveHealthDrafts':10,'CumulativeNewOriginalDrafts':91,'CumulativeUniqueNewFingerprints':91,'CumulativeChemistryDrafts':5,'CumulativeBiologyDrafts':86,'BaselineDraftingComplete':True,'UniqueNewFingerprints':10,'QuestionsWithFourUniqueOptionsOneKey':10,'NeetOnlyDrafts':10,'DistractorRationaleKeyAlignments':10,'DifficultyDistribution':dict(collections.Counter(q['Difficulty'] for q in qs)),'JeeSundayEligibleDrafts':0,'NeetOnlyAssessmentSeedChecks':exam_checks,'JeeSundayPaperContractPath':jpath,'JeeSundayPaperContractSHA256':sha(jb),'JeeSundayStaticSubjects':['PHYSICS','CHEMISTRY','MATHEMATICS'],'JeeSundayFreshEndToEndIsolationTestExecuted':False,'ExactStemCollisions':0,'ExactStructuredContentCollisions':0,'NewQuestionIDCollisions':0,'AnswerKeyDistribution':dict(collections.Counter(expected_keys)),'MaximumTokenJaccardObserved':max(z['Top3LexicalScreen'][0]['LexicalTokenJaccard'] for z in screens),'MinimumTechnicalShortfallStillOpen':91,'BaselineDraftSlotsNotYetAuthored':0,'RemainingBiologyDraftSlots':0,'NewCapacityCredited':0,'PriorConservativeDefinitionLevelShortfallsNotUnique':124,'GrandCoverageAdditionalPlanningReserveNotApproved':['chap_neural','chap_biodiversity'],'LegacyAssessmentChapterMappingsRemainHeld':{**s7e['LegacyAssessmentChapterMappingsRemainHeld'],**legacies},'ScopeBasis':'NEET UG 2026 official Biology U6, provisional for 2027. NMC official notice 22 Dec 2025, https://nmc.org.in/whats-new/download/920; no official 2027 update established in 23 Dec 2026 search. NCERT Class XII Reproductive Health (2026-27 reprint), https://ncert.nic.in/textbook/pdf/lebo103.pdf; elementary concepts only, no legal thresholds, diagnostic or treatment advice, ART clinical procedures or new scope decisions.','RightsClearances':0,'IndependentTeacherApprovals':0,'AcademicReleaseApprovals':0,'Activated':0,'FreshRegressionExecuted':False,'ComprehensivePassed':1600,'ComprehensiveExpected':1602,'ComprehensiveRegressionAccepted':False,'HistoricalFailureIDs':s6['HistoricalFailureIDs'],'RuntimeSourceModified':False,'AssessmentCountChanged':False,'ProductionPromotion':False,'IndependentCheckLimit':'AI academic desk review, deterministic structure and alignment checks, scoped exact and lexical comparison; not independent teacher review or full bank/internet semantic uniqueness.'}
    out.mkdir(parents=True,exist_ok=False); dump(out/'New-Original-Question-Drafts.json',result); csvwrite(out/'New-Original-Question-Drafts.csv',result)
    dump(out/'Capacity-Plan-10-Deficits.json',plans); csvwrite(out/'Capacity-Plan-10-Deficits.csv',plans)
    dump(out/'Scoped-Duplicate-Screen.json',screens)
    csvwrite(out/'Original-Question-QA-Register.csv',[{'QuestionID':q['QuestionID'],'FingerprintSHA256':q['FingerprintSHA256'],'CorrectKey':q['CorrectKey'],'IndependentSolution':q['IndependentSolution'],'DistractorReview':q['DistractorReview'],'SyllabusUnit':q['SyllabusUnit'],'Provenance':q['Provenance'],'RightsClearance':q['RightsClearance'],'IndependentTeacherApproval':False,'CapacityCredit':0,'AssessmentIDs':q['ProposedAssessmentIDs'],'ExamScope':q['ExamScope'],'JeeSundayEligible':q['JeeSundayEligible'],'Objective':q['LearningObjective']} for q in result])
    dump(out/'Verification-Summary.json',summary); print(json.dumps(summary,ensure_ascii=True))
if __name__=='__main__':
    p=argparse.ArgumentParser(); p.add_argument('--official',type=Path,required=True); p.add_argument('--kit',type=Path,required=True); p.add_argument('--out',type=Path,required=True); a=p.parse_args(); build(a.official,a.kit,a.out)
