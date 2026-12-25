import argparse,csv,hashlib,io,json,re,struct,zipfile,collections as C,unicodedata
from pathlib import Path
def ck(v,m):
    if not v: raise ValueError(m)
def sha(b): return hashlib.sha256(b).hexdigest().upper()
def txt(b): return b.decode('utf-8-sig')
def js(b): return json.loads(txt(b))
def rows(b,sep=','): return list(csv.DictReader(io.StringIO(txt(b)),delimiter=sep))
def one(xs,f):
    r=[x for x in xs if f(x)]; ck(len(r)==1,'Expected one: '+str(r)); return r[0]
def pick(d,end): return d[one(d,lambda k:k.endswith(end))]
def unique(xs,k):
    d={}
    for x in xs: ck(x[k] not in d,'Duplicate '+str(x[k])); d[x[k]]=x
    return d
def unzip(b):
    d={}
    with zipfile.ZipFile(io.BytesIO(b)) as z:
        for i in z.infolist():
            if i.is_dir(): continue
            k=i.filename.replace(chr(92),'/'); ck(k not in d and not k.startswith('/') and ':' not in k and all(s not in ('','.','..') for s in k.split('/')),'unsafe ZIP member'); d[k]=z.read(i)
    return d
def manifest(d,col,n):
    m=rows(d['Artifact-Inventory-SHA256.csv']); ck(len(m)==n and set(unique(m,col))==set(d)-{'Artifact-Inventory-SHA256.csv'},'manifest coverage')
    for x in m: ck(sha(d[x[col]])==x['SHA256'].upper() and len(d[x[col]])==int(x['Bytes']),'manifest mismatch '+x[col])
def fingerprint(q):
    b=bytearray()
    def field(s):
        x=s.encode('utf-8'); b.extend(struct.pack('>i',len(x))); b.extend(x)
    for s in ['PREPVIA-RECOVERY-QUESTION-FINGERPRINT-V1',q['QuestionID'],q['ConceptID'],q['QuestionType'],q['Prompt'],q['Explanation']]: field(s)
    opts=sorted(q['Options'],key=lambda o:o['Label']); b.extend(struct.pack('>i',len(opts)))
    for o in opts: field(o['Label']); field(o['Text']); b.append(int(o['Correct']))
    return sha(b).lower()
def key(q):
    opts=q['Options']; ck(len(opts)==4 and {o['Label'] for o in opts}==set('ABCD') and all(isinstance(o['Correct'],bool) for o in opts),'options '+q['QuestionID'])
    return one(opts,lambda o:o['Correct'])['Label']
def norm(s): return ' '.join(unicodedata.normalize('NFKC',s).casefold().split())
def content(q): return (norm(q['Prompt']),tuple(sorted((norm(o['Text']),o['Correct']) for o in q['Options'])))
def dj(p,x): p.write_text(json.dumps(x,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def dc(p,x):
    with p.open('w',encoding='utf-8-sig',newline='') as f:
        w=csv.DictWriter(f,fieldnames=list(x[0])); w.writeheader()
        for r in x: w.writerow({k:json.dumps(v,ensure_ascii=False,separators=(',',':')) if isinstance(v,(list,dict)) else v for k,v in r.items()})
HASH='692ED817187124161B0592EC0EDDD2BB807BC6375E2666EC57EE8791BEA2732C'
PROV={'NO_RECORDED_CLAIM_ORIGIN_UNVERIFIED':'NO_RECORDED_CLAIM_ORIGIN_UNKNOWN','NO_RECORDED_PYQ_CLAIM':'NO_RECORDED_CLAIM_ORIGIN_UNKNOWN','NO_RECORDED_PYQ_CLAIM_ORIGIN_UNVERIFIED':'NO_RECORDED_CLAIM_ORIGIN_UNKNOWN','PAPER_CORROBORATION_UNVERIFIED':'SECONDARY_CORROBORATION_NOT_AUTHENTICATED','SECONDARY_CORROBORATION_UNVERIFIED':'SECONDARY_CORROBORATION_NOT_AUTHENTICATED','RECORDED_REFERENCE_CONFLICT_SECONDARY':'SECONDARY_LOCATOR_CONFLICT','RECORDED_YEAR_CONFLICT_SECONDARY':'SECONDARY_YEAR_CONFLICT','RECORDED_REFERENCE_CONTRADICTED':'RECORDED_REFERENCE_CONTRADICTION','RECORDED_REFERENCE_UNVERIFIED':'CLAIM_UNCONFIRMED','RECORDED_REFERENCE_UNVERIFIED_PAPER_LOCATED':'PAPER_LOCATED_ITEM_NOT_AUTHENTICATED','RELATED_PAPER_ITEM_NOT_EXACT':'RELATED_ITEM_NOT_EXACT'}
DISP={'NO_CONTENT_CHANGE':'NO_CONTENT_CHANGE','REVISE_DRAFT':'REVISION_DRAFT','REVISION_DRAFT':'REVISION_DRAFT','REPLACE_DRAFT':'REPLACEMENT_DRAFT','REPLACEMENT_DRAFT':'REPLACEMENT_DRAFT'}
def build(archive,out,official):
    b=archive.read_bytes(); ck(sha(b)==HASH,'outer ZIP'); z=unzip(b); manifest(z,'RelativePath',86)
    acc=js(z['CTO-Acceptance-Record.json']); ck(acc['AcceptedCheckpoint']=='ENG-JEE-SUNDAY.3D.8C.6C.7' and acc['NextCheckpoint']=='ENG-JEE-SUNDAY.3D.8C.6D' and not acc['ComprehensiveRegressionAccepted'],'CTO decision')
    a=pick(z,'6A-Accepted-Handover-20261221-191330-7227637a.zip'); ck(sha(a)=='57E1261E3B01430A875994126DF76963D4375102C5B7CD0506FDCDB2E293B2D1','6A ZIP'); a=unzip(a); manifest(a,'RelativePath',33)
    p=pick(a,'3D7C-Accepted-Handover-20261221.zip'); ck(sha(p)=='926DDEEAFFAA32456AC144802A02C64EE44605D1A9A2367D0FFEE73F128A37EF','7C ZIP'); p=unzip(p); manifest(p,'Path',15)
    r=pick(p,'3D7C-Controlled-Orchestration-20261221-R1.zip'); ck(sha(r)=='EF0025254622695839EDFBD2BEE3ADE2AC15DFCD9933485F1C842F757382A6C8','R1'); r=unzip(r); manifest(r,'Path',225)
    s=pick(a,'SourceOnly-20261219-223451-807e8d52.zip'); ck(sha(s)=='5B2DB4C37DB9B71754B65E57F197B3128FB1B619840BF5F3D1829A37CA133C78','source seal'); s=unzip(s)
    base=unique(rows(r['Accepted-Source-Expected-Inventory.csv']),'Path'); delta=unique(rows(r['Candidate-Delta-Ledger.csv']),'Path')
    ck(len(s)==len(base)==403 and set(s)==set(base) and len(delta)==84,'source inventory')
    expected={k:sha(v).lower() for k,v in s.items()}
    for k,v in base.items(): ck(expected[k]==v['ExpectedSHA256'].lower(),'sealed source '+k)
    for k,v in delta.items(): ck(expected.get(k,'ABSENT').upper()==v['RequiredPreimage'].upper(),'delta preimage '+k); expected[k]=v['CandidateSHA256'].lower()
    tracked=unique(rows(pick(a,'Candidate-Tracked-SHA256.csv')),'Path')
    ck(len(tracked)==len(expected)==473 and {k:v['SHA256'].lower() for k,v in tracked.items()}==expected,'tracked snapshot')
    ck(sum(v['RequiredPreimage']=='ABSENT' for v in delta.values())==70,'delta additions')
    e=js(p['Evidence/Receipt-Verification.json']); ck(e['NativePassed']==503 and e['HostPassed']==444 and e['NoProductionPromotion'],'engineering receipt')
    results=rows(a[one(a,lambda k:'3D8C2-' in k and k.endswith('Comprehensive-Verified-Test-Results.csv'))]); holds=sorted(x['Class']+'::'+x['Test'] for x in results if x['Outcome']!='PASS')
    ck(len(results)==1602 and len(set(x['Class']+'::'+x['Test'] for x in results))==1602 and len(holds)==2 and all(x['Outcome']=='FAIL' for x in results if x['Outcome']!='PASS'),'regression')
    ck(len([k for k in a if 'Synthetic-Fixture-Copies/' in k])==5,'fixtures')
    cb=pick(a,'Exact-251-Question-Academic-Review-Corpus.json'); ck(sha(cb)=='35C22E4A9A75343AF057E5E7145588BDECF5A741C07343DCFE93E9819212340E','corpus')
    rr=pick(a,'3D8C6A-Receipt-20261221-190359-a645d326.json'); ck(sha(rr)=='8AD3DA4285BFBD4F12A355E01D013403D62FBEBF5BA4FF7A7D53F4B85730BA79','6A receipt')
    corpus=unique(js(cb),'QuestionID'); control=unique(rows(pick(a,'Academic-Review-Control-Ledger.csv')),'QuestionID'); ck(len(corpus)==251 and set(corpus)==set(control),'control')
    scope=rows(pick(a,'Scope-Adjusted-Question-Candidates.tsv'),'\t'); defs=unique(rows(pick(a,'Refined-Assessment-Recovery.csv')),'AssessmentID')
    ck(len(scope)==771 and len(rows(pick(a,'Assessment-Question-Candidates.tsv'),'\t'))==883 and len(defs)==31,'scope')
    member=C.defaultdict(set); pools=C.defaultdict(set)
    for x in scope:
        q=corpus[x['QuestionID']]; ck(x['ContentFingerprintSHA256'].lower()==q['RuntimeFingerprintSHA256'].lower() and x['AssessmentID'] in defs and x['QuestionID'] not in pools[x['AssessmentID']],'scope fingerprint/member')
        pools[x['AssessmentID']].add(x['QuestionID']); member[x['QuestionID']].add(x['AssessmentID'])
    chain=rows(z['Accepted-Review-Authority-Chain.csv']); ck(len(chain)==8,'chain')
    con={}; drafts={}; refs=[]; ids=set()
    for ch in chain:
        folder=ch['Directory']; d={k.split('/',2)[2]:v for k,v in z.items() if k.startswith('Review-Checkpoints/'+folder+'/')}
        receipt=d[ch['Receipt']]; ck(sha(receipt)==ch['ReceiptSHA256'] and sha(d['Artifact-Inventory-SHA256.csv'])==ch['ManifestSHA256'] and sha((official/folder/ch['Receipt']).read_bytes())==ch['ReceiptSHA256'],'review receipt/manifest')
        m=rows(d['Artifact-Inventory-SHA256.csv']); col=next(k for k in m[0] if k in ('RelativePath','Path','File'))
        for x in m: ck(sha(d[x[col]])==x['SHA256'].upper() and len(d[x[col]])==int(x['Bytes']),'review artifact '+x[col])
        rev=unique(js(pick(d,'Item-Level-Review.json')),'QuestionID'); ds=unique(js(pick(d,'Proposed-Drafts.json')),'OriginalQuestionID'); crs=unique(rows(pick(d,'Review-Register.csv')),'QuestionID'); pvs=unique(rows(pick(d,'Provenance-and-Rights.csv')),'QuestionID')
        ck(set(rev)==set(crs)==set(pvs) and len(rev)==int(ch['ReviewRecords']),'mirrors')
        refs.append({'Checkpoint':ch['Checkpoint'],'ReceiptSHA256':ch['ReceiptSHA256'],'ReferenceIndex':txt(d['Reference-Index.md']),'ReviewReport':txt(d['Academic-Review-Report.md'])})
        counts=C.Counter()
        for qid,v in rev.items():
            ck(qid not in con,'duplicate review '+qid); q=corpus[qid]; c=control[qid]; cr=crs[qid]; pv=pvs[qid]
            orig=fingerprint(q); ck(orig==q['RuntimeFingerprintSHA256'].lower()==v['OriginalRuntimeFingerprintSHA256'].lower()==c['RuntimeFingerprintSHA256'].lower(),'original fp '+qid)
            for field,source in [('OriginalPrompt','Prompt'),('OriginalOptions','Options'),('OriginalExplanation','Explanation'),('OriginalDifficulty','Difficulty'),('ConceptID','ConceptID'),('ChapterID','ChapterID'),('OriginalHistoricalReviewSHA256','HistoricalReviewSHA256'),('AttributionClaims','AttributionClaims')]: ck(v[field]==q[source],qid+' '+field)
            ck(v['RecordedPYQClaim']==q['HistoricalAttribution'] and set(v['AssessmentIDs'])==member[qid],'claim/member '+qid)
            ck(key(q)==v['OriginalKey']==cr['OriginalKey'] and cr['ProposedKey']==v['ProposedKey'],'key '+qid)
            for field in ['ReviewDisposition','ProvenanceDisposition','RightsClearance']: ck(cr[field]==v[field],qid+' CSV '+field)
            ck(pv['ProvenanceDisposition']==v['ProvenanceDisposition'] and pv['RightsClearance']==v['RightsClearance']=='PENDING','provenance '+qid)
            nd=DISP[v['ReviewDisposition']]; counts[nd]+=1; draft=v['Draft']; proposed=q; ph=orig
            if nd!='NO_CONTENT_CHANGE':
                ck(draft==ds[qid] and draft['OriginalQuestionID']==qid and draft['OriginalRuntimeFingerprintSHA256'].lower()==orig,'draft mirror '+qid)
                ph=fingerprint(draft); ck(ph==draft['ProposedFingerprintSHA256'].lower()==v['ProposedFingerprintSHA256'].lower() and ph!=orig,'draft fp '+qid)
                dp=draft['QuestionID']; ck(dp not in ids and (dp==qid if nd=='REVISION_DRAFT' else dp not in corpus),'identity '+qid); ids.add(dp)
                ck(key(draft)==v['ProposedKey'] and draft['RightsClearance']=='PENDING_ORIGIN_AND_RIGHTS_REVIEW' and draft['AttributionStatus']=='NOT_A_VERIFIED_PYQ' and not draft['Activated'] and not draft['PublicationAuthorized'],'draft key/hold '+qid)
                proposed=draft; drafts[qid]={'SourceCheckpoint':ch['Checkpoint'],'ReceiptSHA256':ch['ReceiptSHA256'],'OriginalKey':v['OriginalKey'],'ProposedKey':v['ProposedKey'],'OriginalConceptID':q['ConceptID'],'OriginalFingerprint':orig,'ProposedFingerprint':ph,'CapacityCredit':0,'Draft':draft}
            else: ck(draft is None and qid not in ds and v['ProposedFingerprintSHA256'] in (None,'',orig) and v['ProposedKey']==v['OriginalKey'],'unchanged '+qid)
            ck(not v['IndependentTeacherApproval'] and not v['PublicationAuthorized'] and not v['Activated'],'review hold')
            con[qid]={'QuestionID':qid,'SourceCheckpoint':ch['Checkpoint'],'ReceiptSHA256':ch['ReceiptSHA256'],'ReviewArtifactSHA256':sha(pick(d,'Item-Level-Review.json')),'DispositionRaw':v['ReviewDisposition'],'DispositionNormalized':nd,'OriginalFingerprint':orig,'ProposedFingerprintCanonical':ph,'ProposedFingerprintRaw':v['ProposedFingerprintSHA256'],'ProposedQuestionID':proposed['QuestionID'],'ProposedConceptID':proposed['ConceptID'],'ProvenanceNormalized':PROV[v['ProvenanceDisposition']],'RightsStatus':'HOLD_ORIGIN_AND_RIGHTS_PENDING','IndependentTeacherApproval':False,'AcademicReleaseApproval':False,'EligibilityAuthorized':False,'RuntimeIntegrationAuthorized':False,'CapacityCredit':0,'Original':q,'AcceptedReview':v}
        ck(len(ds)==counts['REVISION_DRAFT']+counts['REPLACEMENT_DRAFT'] and counts==C.Counter({'NO_CONTENT_CHANGE':int(ch['NoContentChange']),'REVISION_DRAFT':int(ch['RevisionDrafts']),'REPLACEMENT_DRAFT':int(ch['ReplacementDrafts'])}),'tranche totals')
    ck(set(con)==set(corpus) and len(drafts)==166 and len({v['ProposedQuestionID'] for v in con.values()})==251 and len({v['ProposedFingerprintCanonical'] for v in con.values()})==251 and sum(v['HistoricalAttribution'] for v in corpus.values())==150,'final coverage')
    groups=[C.defaultdict(list) for _ in range(4)]
    for qid,q in corpus.items():
        d=drafts[qid]['Draft'] if qid in drafts else q
        for g,k in zip(groups,[content(q),content(d),norm(q['Prompt']),norm(d['Prompt'])]): g[k].append(qid)
    exceptions=[]
    def ex(t,q,related,evidence,action): exceptions.append({'Type':t,'QuestionID':q,'RelatedQuestionID':related,'SourceCheckpoint':con[q]['SourceCheckpoint'],'Evidence':evidence,'Disposition':action,'EligibilityChangeAuthorized':False,'CapacityCredit':0})
    for t,g in zip(['ORIGINAL_EXACT_CONTENT','PROPOSED_EXACT_CONTENT','ORIGINAL_EXACT_STEM','PROPOSED_EXACT_STEM'],groups):
        for qids in g.values():
            if len(qids)>1:
                for q in sorted(qids): ex(t,q,';'.join(sorted(set(qids)-{q})),'NFKC/case/whitespace normalized; ID-independent; content comparator ignores option order','HOLD_DUPLICATE_RESOLUTION')
    strict={'q_chem_ec_03','q_chem_hydro_4','q_chem_hydro_5','q_anat_pyq_5','q_biomol_5','q_b2_sickle_1','q_hh_pyq_graft_rejection_neet2019','q_lw_aid_1','q_morph_fam_1','q_pg_photo_1','q_pg_plas_1','q_plant_king_5','q_enz_1','q_so_cock_1'}
    mapping_flags={'q_chem_atom_4','q_chem_conc_1','q_chem_redox_3','q_chem_sol_02','q_anat_pyq_1','q_enz_2','q_chem_emp_1','q_chem_bond_4','q_chem_goc_1','q_chem_goc_5','q_chem_redox_2'}
    for q,v in sorted(con.items()):
        rv=v['AcceptedReview']; note=rv['NEET2026UnitAndScope']; dup=rv.get('DuplicationAssessment','')
        if q in strict or re.search(r'boundary|eligibility.review.required|hold for scope|hold from strict|borderline|not explicitly named|not explicitly enumerated|not expressly listed|not expressly enumerated',note,re.I):
            strict.add(q); ex('SYLLABUS_BOUNDARY',q,'',note,'HOLD_SCOPE_CONFIRMATION')
        elif q in mapping_flags or re.search(r'cross.unit|mapping review|placement.*mapping|placement.*unit',note,re.I):
            mapping_flags.add(q); ex('CROSS_UNIT_MAPPING',q,'',note,'REVIEW_MAPPING_NO_AUTOMATIC_EXCLUSION')
        if v['Original']['ConceptID']!=v['ProposedConceptID']: ex('PROPOSED_CONCEPT_REMAP',q,'',v['Original']['ConceptID']+' -> '+v['ProposedConceptID'],'HOLD_REMAP_APPROVAL')
        if dup and re.search(r'near.duplicate|near.identical learning task|cross.tranche overlap|substantially duplicat|same objective|duplicate objective|overlap with q_|duplicates q_|duplicate learning|already covers',dup,re.I): ex('ACCEPTED_OBJECTIVE_OVERLAP',q,';'.join(sorted(set(re.findall(r'\bq_[a-z0-9_]+',dup.split('Distinct from')[0]))-{q})),dup,'HOLD_DIVERSITY_RECONCILIATION')
    pairs=[('q_anat_pyq_2','q_anat_pyq_4'),('q_b1_prot_1','q_bc_pro_1'),('q_b1_vir_1','q_bc_vir_1'),('q_b1_whit_1','q_bc_fivek_1'),('q_b2_rnai_1','q_biotech_vec_4'),('q_cell_cyc_3','q_cell_1'),('q_cell_cyc_1','q_cell_2'),('q_b1_zs_1','q_photo_1')]
    for keep,replace in pairs:
        ck(keep in corpus and replace in corpus,'objective pair'); ex('ACCEPTED_OBJECTIVE_PAIR',replace,keep,'Accepted original objective overlap; draft requires diversity confirmation','HOLD_DIVERSITY_RECONCILIATION')
    for q,v in sorted(con.items()):
        for version,record in [('ORIGINAL',v['Original']),('PROPOSED',drafts[q]['Draft'] if q in drafts else v['Original'])]:
            options=[norm(o['Text']) for o in record['Options']]
            if len(set(options))!=len(options):
                ex(version+'_DUPLICATE_OPTION_TEXT',q,'','Case/whitespace/NFKC-normalized option strings repeat; accepted review/draft retained','HOLD_DISTRACTOR_VERIFICATION')
    concepts=C.defaultdict(list)
    for q,v in con.items(): concepts[v['ProposedConceptID']].append(q)
    clusters=[{'ConceptID':c,'QuestionIDs':sorted(q),'Count':len(q),'Interpretation':'Shared concept only; not proof of duplicate objective'} for c,q in sorted(concepts.items()) if len(q)>1]
    replacements=[v['ProposedQuestionID'] for v in con.values() if v['DispositionNormalized']=='REPLACEMENT_DRAFT']
    for rid in replacements:
        t=rid.encode(); hits=[k for k,v in s.items() if t in v]+[k for k,v in r.items() if k.endswith(('.kt','.json','.xml','.sql','.csv','.tsv')) and t in v]; ck(not hits,'replacement ID collision '+rid+' '+str(hits))
    ck(all(not re.search(r'\[(?:NEET|AIPMT|AIIMS|JEE)',v['Draft']['Prompt'],re.I) for v in drafts.values()),'Embedded exam label in proposed draft')
    remaps={q for q,v in con.items() if v['Original']['ConceptID']!=v['ProposedConceptID']}
    riskset=strict|mapping_flags|remaps|{y for x,y in pairs}
    for g in groups[0].values():
        if len(g)>1:riskset.update(sorted(g)[1:])
    impact=[]
    for aid,d in sorted(defs.items()):
        ps=pools[aid]; ck(len(ps)==int(d['ScopeAdjustedCount']),'pool '+aid); req=int(d['Requested']); n=len(ps); risk=sorted(ps&riskset); count=C.Counter(con[q]['DispositionNormalized'] for q in ps)
        hyp=max(0,req-(n-len(risk))) if d['RefinedDisposition']!='HOLD_ROUTE' else 0
        impact.append({**d,'NoContentChange':count['NO_CONTENT_CHANGE'],'RevisionDrafts':count['REVISION_DRAFT'],'ReplacementDrafts':count['REPLACEMENT_DRAFT'],'RecordedClaims':sum(corpus[q]['HistoricalAttribution'] for q in ps),'RightsPending':n,'TeacherApproved':0,'ReleaseApproved':0,'AuthenticatedPYQ':0,'NewCapacityCredited':0,'ExceptionRiskIDs':risk,'ExceptionRiskCount':len(risk),'HypotheticalPoolAfterExceptionHolds':n-len(risk),'HypotheticalShortfallNotApproved':hyp,'UnchangedTechnicalShortfall':int(d['MinimumTechnicalShortfall']),'ReleaseEligibleCount':0,'ReleaseStatus':'HOLD_NOT_AUTHORIZED','ScopeAdjustedOriginalIDs':sorted(ps)})
    ck(sum(int(x['MinimumTechnicalShortfall']) for x in impact)==91,'shortfall')
    summary={'Checkpoint':'ENG-JEE-SUNDAY.3D.8C.6D','Status':'CONSOLIDATED_EVIDENCE_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','HandoverSHA256':HASH,'OuterManifestRows':86,'Prior6AManifestRows':33,'Prior3D7CManifestRows':15,'R1ManifestRows':225,'SourceSealMembers':403,'TrackedSourceRecords':473,'Deltas':84,'SyntheticFixtures':5,'TargetedNativeAccepted':503,'HostAccepted':444,'ComprehensivePassed':1600,'ComprehensiveExpected':1602,'HistoricalFailureIDs':holds,'ComprehensiveRegressionAccepted':False,'Originals':251,'Drafts':166,'Dispositions':dict(C.Counter(v['DispositionNormalized'] for v in con.values())),'OriginalKeyDistribution':dict(C.Counter(key(q) for q in corpus.values())),'ProposedKeyDistribution':dict(C.Counter(v['AcceptedReview']['ProposedKey'] for v in con.values())),'ChangedKeys':sum(v['AcceptedReview']['OriginalKey']!=v['AcceptedReview']['ProposedKey'] for v in con.values()),'RecordedClaims':150,'NoRecordedClaim':101,'RawProvenanceCounts':dict(C.Counter(v['AcceptedReview']['ProvenanceDisposition'] for v in con.values())),'NormalizedProvenanceCounts':dict(C.Counter(v['ProvenanceNormalized'] for v in con.values())),'AuthenticatedExactPYQ':0,'RightsClearances':0,'TeacherApprovals':0,'AcademicReleaseApprovals':0,'Activated':0,'NewCapacityCredited':0,'ConceptRemaps':sorted(remaps),'ScopeBoundaryIDs':sorted(strict),'CrossUnitMappingIDs':sorted(mapping_flags),'ObjectivePairs':pairs,'OriginalExactContentGroups':sum(len(g)>1 for g in groups[0].values()),'ProposedExactContentGroups':sum(len(g)>1 for g in groups[1].values()),'OriginalExactStemGroups':sum(len(g)>1 for g in groups[2].values()),'ProposedExactStemGroups':sum(len(g)>1 for g in groups[3].values()),'SameConceptClusters':len(clusters),'ExceptionRows':len(exceptions),'AssessmentDefinitions':31,'ScopeAdjustedRows':771,'MinimumTechnicalShortfall':91,'HypotheticalAffectedDefinitionShortfalls':sum(x['HypotheticalShortfallNotApproved'] for x in impact),'HypotheticalScenarioWarning':'Sum across definitions may double-count shared questions; mapping items hypothetically held; not an additional unique capacity requirement or eligibility change. Rights/teacher holds separate.','GrandCoverageMissing':['chap_neural','chap_biodiversity'],'FreshRegressionExecuted':False,'LiveCandidateRehashed':False,'RuntimeSourceModified':False,'DeviceWrites':False,'ProductionPromotion':False}
    out.mkdir(parents=True,exist_ok=False); vals=[con[k] for k in sorted(con)]; dj(out/'Consolidated-Correction-Register.json',vals)
    corr=[]; provenance=[]
    for v in vals:
        r=v['AcceptedReview']; q=v['Original']
        corr.append({k:v[k] for k in ['QuestionID','SourceCheckpoint','ReceiptSHA256','ReviewArtifactSHA256','DispositionRaw','DispositionNormalized','OriginalFingerprint','ProposedFingerprintCanonical','ProposedFingerprintRaw','ProposedQuestionID','ProposedConceptID','ProvenanceNormalized','RightsStatus','IndependentTeacherApproval','AcademicReleaseApproval','EligibilityAuthorized','RuntimeIntegrationAuthorized','CapacityCredit']}|{'OriginalConceptID':q['ConceptID'],'ChapterID':q['ChapterID'],'OriginalKey':r['OriginalKey'],'ProposedKey':r['ProposedKey'],'ScopeFinding':r['NEET2026UnitAndScope'],'DuplicationFinding':r.get('DuplicationAssessment',''),'ExplanationFinding':r['ExplanationFinding'],'RevisionRationale':r['RevisionRationale'],'AffectedAssessmentIDs':sorted(member[v['QuestionID']])})
        provenance.append({'QuestionID':v['QuestionID'],'Checkpoint':v['SourceCheckpoint'],'ReceiptSHA256':v['ReceiptSHA256'],'OriginalFingerprint':v['OriginalFingerprint'],'RecordedClaim':r['RecordedPYQClaim'],'HistoricalClaims':r['AttributionClaims'],'RawProvenance':r['ProvenanceDisposition'],'NormalizedProvenance':v['ProvenanceNormalized'],'Evidence':r['ProvenanceEvidence'],'Reference':r['ProvenanceReference'],'ExactOfficialItemKeyAuthenticated':False,'DraftAttribution':r['Draft']['AttributionStatus'] if r['Draft'] else 'ORIGINAL_EVIDENCE_PRESERVED_NOT_PYQ_AUTHORIZED','RightsRaw':r['RightsClearance'],'RightsDisposition':v['RightsStatus'],'RequiredAction':'Establish creation/source record, authenticate official locator/key if claimed and obtain explicit rights disposition; no automatic grant','ReleaseAuthorized':False})
    dc(out/'Consolidated-Correction-Register.csv',corr)
    dj(out/'Proposed-Draft-Inventory.json',[drafts[k] for k in sorted(drafts)])
    dc(out/'Proposed-Draft-Inventory.csv',[{k:v[k] for k in v if k!='Draft'}|{'OriginalQuestionID':q,'ProposedQuestionID':v['Draft']['QuestionID'],'ProposedConceptID':v['Draft']['ConceptID'],'DraftKind':v['Draft']['DraftKind'],'Prompt':v['Draft']['Prompt'],'Options':v['Draft']['Options'],'Explanation':v['Draft']['Explanation'],'RightsClearance':v['Draft']['RightsClearance']} for q,v in sorted(drafts.items())])
    dc(out/'Provenance-and-Rights-Ledger.csv',provenance); dj(out/'Provenance-and-Rights-Ledger.json',provenance)
    dc(out/'Duplicate-Syllabus-Remap-Exception-Register.csv',exceptions); dj(out/'Same-Concept-Review-Clusters.json',clusters)
    dc(out/'Assessment-Impact-31-Definitions.csv',impact); dj(out/'Assessment-Impact-31-Definitions.json',impact)
    dj(out/'Source-Reference-and-Review-Evidence.json',refs); dj(out/'Provenance-Label-Mapping.json',PROV); dj(out/'Verification-Summary.json',summary)
    print(json.dumps(summary,ensure_ascii=True))
if __name__=='__main__':
    p=argparse.ArgumentParser(); p.add_argument('--archive',type=Path,required=True); p.add_argument('--out',type=Path,required=True); p.add_argument('--official',type=Path,required=True); a=p.parse_args(); build(a.archive,a.out,a.official)


