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
def docs(kit):
    n=kit/'Sources/NMC-NEET-UG-2026-Official-Notice.pdf'; t=kit/'Sources/NTA-NEET-UG-2026-Official-Mirror.pdf'
    ck(sha(n)==NMC and sha(t)==NTA and n.stat().st_size==548542 and t.stat().st_size==873171,'source PDFs exact hashes')
    a=PdfReader(n); b=PdfReader(t); ck(len(a.pages)==17 and len(b.pages)==18,'official PDF page count')
    ax=[norm(p.extract_text() or '') for p in a.pages]; bx=[norm(p.extract_text() or '') for p in b.pages]
    ck('22nddecember,2025' in ax[1] and 'neet(ug)-2026syllabus' in ax[1] and 'syllabusforneet(ug)-2026' in ax[2] and not bx[0],'notice and syllabus title')
    page=[]
    for i in range(17):
        same=ax[i]==bx[i+1]
        if i==0:
            ck(bx[i+1].replace('annexure-i','',1)==ax[i],'cover annexure variation')
        else: ck(same,'normalized paired page mismatch')
        page.append({'NmcPDFPage':i+1,'NtaPDFPage':i+2,'PageType':'NMC_NOTICE' if i<2 else 'SYLLABUS','NmcNormalizedTextSHA256':shat(ax[i]),'NtaNormalizedTextSHA256':shat(bx[i+1]),'NormalizedTextIdentical':same,'Difference':'NTA adds Annexure-I marker' if i==0 else 'NONE'})
    ck(sum(x['NormalizedTextIdentical'] for x in page)==16 and sum(x['PageType']=='SYLLABUS' and x['NormalizedTextIdentical'] for x in page)==15,'page comparison')
    # Verify text anchors relevant to the authored page/unit locators (not a full automated academic opinion).
    anchors={8:['heisenberguncertaintyprinciple','hydrogenbonding','empiricalandmolecularformulae'],9:['molality','henry','electrolyticandgalvaniccells','redoxreactions'],10:['magneticproperties','qualitativeanalysis'],11:['quantitativeanalysis','ethane','benzene','phenols'],12:['phenols','principlesrelatedtopracticalchemistry','detectionofextraelements'],13:['titrimetricexercises','kmno4'],14:['gymnosperms','leguminoceae','insect(frog)','enzymeaction','taxonomy'],15:['plantgrowthanddevelopment','differentiation','neuralcontrolandcoordination'],16:['thalassemia','transcription','translation','immunology'],17:['microbesinhumanwelfare','industrialproduction','biodiversityanditsconservation']}
    for p,aa in anchors.items():
        for term in aa: ck(term in ax[p-1],f'official syllabus anchor missing page {p}: {term}')
    log=load(kit/'Official-Source-Retrieval-Log.json'); ck(log['RetrievalDateIST']=='2026-12-23' and log['NmcURL']=='https://nmc.org.in/whats-new/download/920','retrieval log')
    st={'SourceReview':log,'NmcPDF':{'RelativePath':'Sources/NMC-NEET-UG-2026-Official-Notice.pdf','Bytes':n.stat().st_size,'SHA256':NMC,'Pages':17,'NoticeDate':'2025-12-22','Authority':'NMC UGMEB primary NEET UG 2026'},'NtaPDF':{'RelativePath':'Sources/NTA-NEET-UG-2026-Official-Mirror.pdf','Bytes':t.stat().st_size,'SHA256':NTA,'Pages':18,'NoticeDate':'2026-01-08','CoverReview':'Visual review of scanned first page: NTA states it conducts NEET 2026 using NMC finalized syllabus; no extraction text on cover. Cover not part of paired syllabus pages.','Authority':'NTA official corroborating notice and annexure'},'AuthorityVerification':'OFFICIAL_2026_PDF_BYTES_PINNED_AND_SYLLABUS_PAGES_MATCH','Official2027LocatedInCheckedSources':False,'Official2027PublicationAbsenceProven':False,'BasisFor2027':'NEET UG 2026 PROVISIONAL ONLY','PublisherDigitalSignatureValidated':False,'SyllabusPagesMatched':15,'PairedPagesNormalizedIdentical':16,'NmcNoticeAnnexureMarkerDifference':True,'NtaExtraCoverPage':True,'Normalization':'Unicode NFKC, casefold, remove whitespace; exact normalized text comparison. Raw files are different; no cryptographic signature or visual page identity assertion.'}
    return st,page,ax
def build(official,kit,out):
    hp=official/H; recipe='PREPVIA-3D8C7H-Receipt-'+H+'.json'
    rec,s,mr=auth(hp,recipe,R,M,37); ck(s['Checkpoint']=='ENG-JEE-SUNDAY.3D.8C.7H' and s['HistoricalExceptionRows']==51 and s['AcademicEvidenceRecords']==508 and s['TrackedCandidateFilesReverified']==473 and s['MinimumTechnicalShortfallStillOpen']==91 and s['ConditionalConservativeResidualNotUnique']==33 and s['ApprovalGatesClosed']==0,'7H accepted state')
    a=load(kit/'CTO-Acceptance-7H.json'); ck(a['Checkpoint']==CP and a['AcceptedPriorReceiptSHA256']==R and 'I formally accept ENG-JEE-SUNDAY.3D.8C.7H' in a['OwnerDeclaration'] and '3D.8C.7I' in a['OwnerDeclaration'],'CTO decision')
    # Rebuild 7H from its authenticated script, including its prior evidence checks.
    tmp=Path(tempfile.mkdtemp(prefix='PREPVIA-7I-7H-readonly-',dir=out.parent)); rebuilt=tmp/'Evidence'
    p=subprocess.run([sys.executable,str(hp/'Build-7H-Recovery.py'),'--official',str(official),'--kit',str(hp),'--out',str(rebuilt)],capture_output=True,text=True,encoding='utf-8',errors='replace')
    ck(p.returncode==0,'7H regeneration failed: '+p.stderr[-1800:])
    exfiles=[r for r in mr if r['RelativePath'].startswith('Evidence/')]
    ck(len(exfiles)==32 and len(list(rebuilt.glob('*')))==32,'7H evidence count')
    for z in exfiles:
        f=rebuilt/z['RelativePath'][9:]; ck(f.stat().st_size==int(z['Bytes']) and sha(f)==z['SHA256'],'7H regeneration mismatch '+z['RelativePath'])
    src,pages,ax=docs(kit)
    h=hp/'Evidence'; g=official/G/'Evidence'; ex=load(h/'Exception-Disposition-Plan-51.json'); eb={z['EvidenceID']:z for z in load(g/'Academic-Evidence-508.json')}; lin=load(g/'Logical-Lineage-342.json'); lb={z['LogicalQuestionID']:z for z in lin}; defs=load(g/'Assessment-Reconciliation-31.json'); db={z['AssessmentID']:z for z in defs}; al=rows(g/'Assessment-Allocation-862.csv')
    ck(len(ex)==51 and len(eb)==508 and len(lb)==342 and len(db)==31 and len(al)==862,'prior evidence count')
    scope_types={'SYLLABUS_BOUNDARY','CROSS_UNIT_MAPPING','PROPOSED_CONCEPT_REMAP'}
    relevant={z['ExceptionID']:z for z in ex if z['HistoricalRow']['Type'] in scope_types}; inputs=rows(kit/'Scope-Recommendation-Inputs-30.psv','|')
    ck(len(inputs)==len({x['ExceptionID'] for x in inputs})==len(relevant)==30 and {x['ExceptionID'] for x in inputs}==set(relevant),'exact 30 scope row coverage')
    out.mkdir(parents=True,exist_ok=False); dump(out/'Official-Syllabus-Authority.json',src); both(out,'Official-PDF-Page-Comparison-17',pages)
    result=[]
    for i in inputs:
        z=relevant[i['ExceptionID']]; q=z['HistoricalRow']['QuestionID']; ck(q==i['ExpectedQuestionID'] and q in lb and len(z['EvidencePointers'])==1,'source binding')
        ref=z['EvidencePointers'][0]; orig=eb[ref['OriginalEvidenceID']]; alt=eb[ref['AlternateEvidenceID']] if ref['AlternateEvidenceID'] else None
        ck(orig['FingerprintSHA256']==ref['OriginalSHA256'] and (alt['FingerprintSHA256'] if alt else None)==ref['AlternateSHA256'] and (i['AlternateScope']=='NO_ALTERNATE')==(alt is None),'fingerprint and alternate')
        pgs=[int(x) for x in i['NmcPages'].split(',')]; ck(all(8<=p<=17 for p in pgs),'page number')
        result.append({'ExceptionID':i['ExceptionID'],'HistoricalRow':z['HistoricalRow'],'LogicalQuestionID':q,'OriginalEvidenceID':orig['EvidenceID'],'OriginalFingerprintSHA256':orig['FingerprintSHA256'],'OriginalChapterID':orig['Question']['ChapterID'],'OriginalConceptID':orig['Question']['ConceptID'],'AlternateEvidenceID':alt['EvidenceID'] if alt else None,'AlternateFingerprintSHA256':alt['FingerprintSHA256'] if alt else None,'AlternateChapterID':alt['Question']['ChapterID'] if alt else None,'AlternateConceptID':alt['Question']['ConceptID'] if alt else None,'ProvisionalPrimaryUnit':i['PrimaryUnit'],'ProvisionalSecondaryUnit':i['SecondaryUnit'] or None,'NmcPDFPages':pgs,'NtaPDFPages':[p+1 for p in pgs],'NmcPDFSHA256':NMC,'NtaPDFSHA256':NTA,'OriginalScopeRecommendation':i['OriginalScope'],'AlternateScopeRecommendation':i['AlternateScope'],'ScopeActionProposed':i['Recommendation'],'DeskReviewReason':i['EvidenceReason'],'AffectedAssessmentIDs':z['AssessmentIDs'],'PriorDispositionPreserved':True,'ScopeDecisionAuthorized':False,'TeacherApproved':False,'RightsCleared':False,'EligibilityAuthorized':False,'MappingChanged':False,'CapacityCredit':0,'ReleaseApproved':False})
    ck(cnt(x['HistoricalRow']['Type'] for x in result)=={'CROSS_UNIT_MAPPING':12,'PROPOSED_CONCEPT_REMAP':4,'SYLLABUS_BOUNDARY':14},'scope type counts')
    ids={z['LogicalQuestionID'] for z in result}; ck(len(ids)==28,'distinct scope lineages')
    mapping=[x for x in result if x['HistoricalRow']['Type']=='PROPOSED_CONCEPT_REMAP']
    ck(all(x['AlternateConceptID'] and x['OriginalConceptID']!=x['AlternateConceptID'] for x in mapping),'remap concept identity')
    both(out,'Scope-Exception-Recommendations-30',result)
    both(out,'Scope-Boundary-Recommendations-14',[x for x in result if x['HistoricalRow']['Type']=='SYLLABUS_BOUNDARY'])
    both(out,'Cross-Unit-Mapping-Recommendations-12',[x for x in result if x['HistoricalRow']['Type']=='CROSS_UNIT_MAPPING'])
    both(out,'Concept-Remap-Recommendations-4',mapping)
    remaining=[x for x in ex if x['ExceptionID'] not in relevant]; ck(len(remaining)==21,'non-scope exceptions')
    dump(out/'Non-Scope-Exceptions-Carried-21.json',remaining)
    # Inspect the hash-pinned tracked source and exact static chapter identity.
    inv=official/'PREPVIA-3D8C6A-Handover-20261221-191330-7227637a'/'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'/'Candidate-Tracked-SHA256.csv'
    candidate=official/'ENG-JEE-SUNDAY-3D8A-20261221-171627-bcdee014'/'Candidate'
    ck(sha(inv)==TRACK,'tracked manifest'); tr=rows(inv); ck(len(tr)==len({r['Path'] for r in tr})==473,'tracked rows')
    hashes={r['Path']:r['SHA256'].upper() for r in tr}; texts={}
    for k,v in hashes.items():
        safe(k); f=candidate/k; ck(sha(f)==v,'tracked candidate mismatch')
        if k.startswith('app/src/main/') and k.endswith(('.kt','.java')): texts[k]=f.read_text(encoding='utf-8-sig')
    cpath='app/src/main/java/com/example/data/seed/CurriculumData.kt'; curriculum=texts[cpath]; mp=load(h/'Legacy-Mapping-Recovery-9.json'); mps=[]
    for m in mp:
        aid=m['AssessmentID']; canonical=m['ProposedCanonicalChapterID']; old=m['HistoricalSeedChapterID']; lines=[{'Line':n+1,'Text':ln.strip()} for n,ln in enumerate(curriculum.splitlines()) if re.search(r'ChapterEntity\("'+re.escape(canonical)+r'"',ln)]
        ck(len(lines)==1 and db[aid]['StaticSeed']['ChapterExpression']=='"'+old+'"' and not m['MappingChanged'],'chapter identity evidence')
        mps.append({**m,'CanonicalChapterSourcePath':cpath,'CanonicalChapterSourceSHA256':hashes[cpath],'CanonicalChapterLine':lines[0]['Line'],'CanonicalChapterDeclaration':lines[0]['Text'],'ProvisionalScopeFinding':'Canonical chapter exists in tracked curriculum; historical seed expression unchanged; no runtime probe performed or mapping decision authorized.'})
    ck(len(mps)==9,'legacy mapping count'); both(out,'Legacy-Chapter-Identity-Review-9',mps)
    grand=db['asmt_neet_biology_grand_simulation']; original_ids=set(grand['ScopeAdjustedOriginalIDs']); covered=cnt(eb[lb[q]['OriginalEvidenceID']]['Question']['ChapterID'] for q in original_ids)
    missing=['chap_neural','chap_biodiversity']; ck(len(covered)==30 and not (set(covered)&set(missing)),'grand coverage current')
    related={}
    for q in sorted(original_ids):
        ev=eb[lb[q]['OriginalEvidenceID']]; qq=ev['Question']; concept=qq['ConceptID']
        if re.search(r'action_potential|neural|nerve|biodiversity|hotspot|conservation|extinction',concept,re.I):
            related[q]={'LogicalQuestionID':q,'CurrentChapterID':qq['ChapterID'],'CurrentConceptID':concept,'OriginalEvidenceID':ev['EvidenceID'],'FingerprintSHA256':ev['FingerprintSHA256'],'AlternateEvidenceID':lb[q]['AlternateEvidenceID'],'AssessmentIDs':lb[q]['AssessmentIDs']}
    ck(set(q for q in related if q.startswith('q_nerve_'))=={'q_nerve_1','q_nerve_2','q_nerve_3'} and 'q_lw_sys_1' in related,'related scope candidates')
    reserves=[]
    for q,unit,pg,fit,warning in [('chap_neural','BIO-U5',15,['q_nerve_1','q_nerve_2','q_nerve_3'],'Existing action-potential questions in chap_human_phys are related scope candidates only; same-concept cluster and approved distinct objectives still need review. No automatic remap or grant.'),('chap_biodiversity','BIO-U10',17,['q_lw_sys_1'],'Systematics item uses biodiversity-related concept name but tests systematics, not conservation. Do not infer coverage from name. Full eligible-bank and scope probe still required.')]:
        hits=[{'Path':path,'Line':n+1,'Text':ln.strip(),'FileSHA256':hashes[path]} for path,t in sorted(texts.items()) for n,ln in enumerate(t.splitlines()) if q in ln]
        ck(len(hits)==1 and hits[0]['Path']==cpath and 'ChapterEntity(' in hits[0]['Text'],'missing chapter source references')
        reserves.append({'AssessmentID':grand['AssessmentID'],'MissingCanonicalChapterID':q,'ProvisionalOfficialUnit':unit,'NmcPDFPage':pg,'NtaPDFPage':pg+1,'NmcPDFSHA256':NMC,'Official2026TopicExplicit':True,'CurrentHistoricalAllocationCount':0,'TrackedMainSourceExactIDReferences':hits,'RelatedHistoricalLineageCandidates':[related[x] for x in fit],'Interpretation':warning,'FurtherAction':'Separately authorize mapping/eligible-bank probe; verify full assessment blueprint and distinct approved items. Determine true unique reserve only after rights and academic dispositions.','ReserveApproved':False,'ProposedReserveCount':None,'NewDraftsAuthored':0,'CapacityCredit':0,'EligibilityAuthorized':False})
    both(out,'Grand-Coverage-Scope-Review-2',reserves); dump(out/'Grand-Related-Concept-Inspection.json',related)
    assessments=[]
    for d in defs:
        aid=d['AssessmentID']; qs={z['LogicalQuestionID'] for z in al if z['AssessmentID']==aid}
        hits=[x for x in result if x['LogicalQuestionID'] in qs]
        assessments.append({'AssessmentID':aid,'RequestedCount':int(d['Requested']),'HistoricalScopeCount':int(d['ScopeAdjustedCount']),'DirectDraftCount':d['AssignedNewDraftCount'],'ScopeRecommendationIDs':[x['ExceptionID'] for x in hits],'DistinctScopeReviewLineages':sorted({x['LogicalQuestionID'] for x in hits}),'ExistingDisposition':d['RefinedDisposition'],'ExistingFinding':d['AdditionalFinding'],'ConditionalConservativeResidualNotUnique':d['ConditionalConservativeShortfallNotApproved'],'MinimumTechnicalShortfallStillOpen':d['CurrentTechnicalShortfallStillOpenNoCredit'],'RequestedCountChanged':False,'EligibilityAuthorized':False,'Activated':False,'CapacityCredit':0})
    ck(len(assessments)==31 and sum(z['MinimumTechnicalShortfallStillOpen'] for z in assessments)==91 and sum(z['ConditionalConservativeResidualNotUnique'] or 0 for z in assessments)==33,'assessment reconciliation')
    both(out,'Assessment-Scope-Impact-31',assessments)
    chain=load(h/'Authority-Chain-8.json')+[{'Checkpoint':s['Checkpoint'],'Directory':H,'ReceiptFile':recipe,'ReceiptSHA256':R,'ManifestSHA256':M,'ManifestRowsVerified':37,'SummarySHA256':rec['SummarySHA256'],'PriorReceiptSHA256':s['PriorAcceptedReceiptSHA256'],'OwnerReceiptStatus':rec['Status'],'AcceptedUnderCTODecision':True}]
    ck(len(chain)==9 and sum(x['ManifestRowsVerified'] for x in chain)==155,'chain total'); dump(out/'Authority-Chain-9.json',chain)
    dump(out/'Approval-Gate-Carry-Forward-9.json',load(h/'Approval-Gate-Recovery-Plan.json'))
    dump(out/'Outstanding-Gates-Carry-Forward-7G.json',load(h/'Outstanding-Gates-From-7G.json'))
    for k,v in hashes.items(): ck(sha(candidate/k)==v,'tracked candidate changed')
    auth(hp,recipe,R,M,37)
    summary={'Checkpoint':CP,'Status':'OFFICIAL_2026_AUTHORITY_AND_SCOPE_RECOMMENDATIONS_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','PriorAcceptedReceiptSHA256':R,'PriorManifestSHA256':M,'AcceptedAuthoritiesVerified':9,'PriorArtifactHashesVerified':155,'Prior7HEvidenceFilesRegenerated':32,'OfficialSourcesArchived':2,'NmcPDFSHA256':NMC,'NtaPDFSHA256':NTA,'NmcPDFPages':17,'NtaPDFPages':18,'SyllabusPagesNormalizedIdentical':15,'PairedPagesNormalizedIdentical':16,'Official2027LocatedInCheckedSources':False,'Official2027PublicationAbsenceProven':False,'ProvisionalSyllabus2026For2027':True,'PublisherDigitalSignatureValidated':False,'ScopeExceptionRowsReconciled':30,'DistinctScopeExceptionLineages':28,'SyllabusBoundaryRows':14,'CrossUnitMappingRows':12,'ConceptRemapRows':4,'BoundaryRecommendations':cnt(x['ScopeActionProposed'] for x in result if x['HistoricalRow']['Type']=='SYLLABUS_BOUNDARY'),'NonScopeExceptionRowsPreserved':21,'HistoricalExceptionRows':51,'AcademicEvidenceRecords':508,'LogicalQuestionSlots':342,'CumulativeOriginalDrafts':91,'NewDraftsAuthored':0,'AssessmentDefinitions':31,'AllocationRows':862,'RequestedQuestionCountsPreserved':31,'LegacyMappingHolds':9,'LegacyMappingsChanged':0,'GrandCoverageChaptersRepresented':30,'GrandMissingChapters':missing,'GrandMissingOfficial2026TopicsConfirmed':2,'RelatedNeuralLineagesInOtherChapter':3,'GrandCoverageReserveApproved':False,'ConditionalConservativeResidualNotUnique':33,'ExistingRiskLineagesInResidualDefinitions':20,'AdditionalUniqueDraftRequirementDetermined':False,'MinimumTechnicalShortfallStillOpen':91,'NewCapacityCredited':0,'ApprovalGatesClosed':0,'RightsClearances':0,'AuthenticatedExactPYQ':0,'IndependentTeacherApprovals':0,'AcademicReleaseApprovals':0,'EligibilityAuthorized':False,'Activated':0,'TrackedCandidateFilesBeforeAndAfter':473,'TrackedCandidateMismatches':0,'JeeSundayStaticSubjects':s['JeeSundayStaticSubjects'],'JeeSundayPaperContractSHA256':s['JeeSundayPaperContractSHA256'],'NewDraftsAssignedToJeeSunday':0,'FreshJeeEndToEndIsolationTestExecuted':False,'TargetedNativeAccepted':503,'HostAccepted':444,'ComprehensivePassed':1600,'ComprehensiveExpected':1602,'HistoricalFailureIDs':s['HistoricalFailureIDs'],'HistoricalFailuresResolved':0,'HistoricalFailuresWaived':0,'FreshRegressionExecuted':False,'ComprehensiveRegressionAccepted':False,'ScopeDecisionAuthorized':False,'RuntimeSourceModified':False,'ProductionDatabaseModified':False,'AssessmentCountChanged':False,'ProductionPromotion':False,'Limit':'Verified official 2026 bytes and cross-source text alignment; 2027 publication not located, not disproven. Desk recommendations, not academic release or legal/rights approval; scope mapping and grand reserve remain held.'}
    dump(out/'Verification-Summary.json',summary); print(json.dumps(summary,ensure_ascii=True))
if __name__=='__main__':
    p=argparse.ArgumentParser(); p.add_argument('--official',type=Path,required=True); p.add_argument('--kit',type=Path,required=True); p.add_argument('--out',type=Path,required=True); a=p.parse_args(); build(a.official,a.kit,a.out)
