import argparse,collections,csv,hashlib,json,re,runpy,subprocess,sys,tempfile
from pathlib import Path
from pypdf import PdfReader
CP='ENG-JEE-SUNDAY.3D.8C.7N'
M='ENG-JEE-SUNDAY-3D8C7M-20261223-191130-6f59aac0'
MR='8D8AC39C5CC180E08ABB1AD18D4EE8A8113FA31CE7EA7F16209F75520CF9F106'
MM='5F625290393018F04599D762E5B58E1C6112A235F2E05EEF57DD08D7DAEC5720'
CDN='https://cdnbbsr.s3waas.gov.in/s3f8e59f4b2fe7c5705bf878bbd494ccdf/uploads/'
SOURCES=[
('Notice_20210307224455.pdf','4ED84D2840A53330A63262D187EF9F2BC45F483E815274C83D202979C9DB06BE',78,2021,'FINAL','https://nta.ac.in/Download/Notice/Notice_20210307224455.pdf'),
('2022070665.pdf','5DCC37033205CC69714D08514A9BC7C819CD80700A07C67E3709EABB704C41A4',13,2022,'PROVISIONAL_FINAL',CDN+'2022/07/2022070665.pdf'),
('2022080776.pdf','A6FC2F3D8FBD1BB5A4BBE6C3D20683D1CDDF082A46EC33FC156E7EC1E88FAB32',11,2022,'PROVISIONAL_FINAL',CDN+'2022/08/2022080776.pdf'),
('2023020697.pdf','54D7A2AF9EFC68B3AF26DCE84FC5185B552D922BB5CB1345A2E1B913C261AF0D',12,2023,'FINAL',CDN+'2023/02/2023020697.pdf')]
JEE=[
('q_chem_conc_1',0,3,'24.02.2021','First','English'),
('q_chem_kin_03',0,16,'24.02.2021','Second','English'),
('q_chem_coord_03',1,9,'28.06.2022','1','Not stated'),
('q_chem_sol_04',2,3,'26-07-2022','1','Not stated'),
('q_chem_ec_03',3,3,'24.01.2023','First','Not stated')]
VIS=[
('q_ak_higher_1',9,2,'RELATED_NOT_EXACT','Related trait: adult radial and larval bilateral symmetry in Asterias is one element of a multi-match task. Stored item asks for phylum from a combination of characteristics; task and choices differ.'),
('q_biotech_re_1',21,3,'CROSS_YEAR_RELATED_NOT_EXACT','The 2020 booklet tests the specific EcoRI palindromic recognition sequence. Related restriction-enzyme learning objective only; not an authenticated version of the recorded 2023 question.'),
('q_biomol_5',30,5,'CROSS_YEAR_RELATED_NOT_EXACT','The 2020 multi-match item includes malonate as an inhibitor; the stored 2022 item addresses the competitive inhibition mechanism. Different task and choices.'),
('q_chem_dis_1',80,10,'CROSS_YEAR_RELATED_NOT_EXACT','The 2020 multi-match item includes adrenal gland and Addison disease. The stored 2021 item tests the disease through a symptom and hormone relationship; different task and choices.'),
('q_chem_ec_02',81,10,'UNBOUND_SAME_NUMBER_VARIANT_MISMATCH','The checked English E1 number 81 concerns glucocorticoids and insulin statements, rather than the stored Kohlrausch-law calculation. Recorded claim has no booklet code. This is only a sampled variant mismatch, not a contradiction of every variant.')]
def ck(v,m):
 if not v: raise ValueError(m)
def digest(b):return hashlib.sha256(b).hexdigest().upper()
def sha(p):return digest(p.read_bytes())
def load(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def dump(p,x):p.write_text(json.dumps(x,indent=2,ensure_ascii=False)+'\n',encoding='utf-8')
def both(out,name,x):
 dump(out/(name+'.json'),x)
 with (out/(name+'.csv')).open('w',encoding='utf-8-sig',newline='') as f:
  w=csv.DictWriter(f,fieldnames=list(x[0]));w.writeheader()
  for z in x:w.writerow({k:json.dumps(v,ensure_ascii=False,separators=(',',':')) if isinstance(v,(list,dict)) else v for k,v in z.items()})
def auth(p):
 rn='PREPVIA-3D8C7M-Receipt-'+M+'.json';mp=p/'Artifact-Inventory-SHA256.csv'
 ck(sha(p/rn)==MR and sha(mp)==MM,'7M authority hashes')
 with mp.open(encoding='utf-8-sig',newline='') as f:rs=list(csv.DictReader(f))
 ids={x['RelativePath'] for x in rs}
 ck(len(rs)==len(ids)==24 and {f.relative_to(p).as_posix() for f in p.rglob('*') if f.is_file()}==ids|{rn,mp.name},'7M file coverage')
 for z in rs:
  rel=z['RelativePath'];ck(rel and not re.search(r'(^/|(^|/)\.\.?(/|$)|\\|:)',rel),'unsafe path')
  f=p/rel;ck(f.is_file() and f.stat().st_size==int(z['Bytes']) and sha(f)==z['SHA256'],'prior mismatch '+rel)
 rec=load(p/rn);s=p/'Evidence/Verification-Summary.json'
 ck(rec['Status']=='OWNER_CHECKPOINT_VERIFIED_PENDING_CTO_ACCEPTANCE' and rec['GenerationExitCode']==0 and rec['ManifestSHA256']==MM and rec['ManifestFiles']==24 and rec['SummarySHA256']==sha(s),'7M receipt')
 return load(s),rs
def plan(root,kit,out):
 mp=root/M;prior,rs=auth(mp)
 with tempfile.TemporaryDirectory(prefix='PREPVIA-7N-prior-',dir=out.parent) as td:
  po=Path(td)/'Evidence'
  proc=subprocess.run([sys.executable,str(mp/'Build-7M-RelatedRecovery.py'),'--official',str(root),'--kit',str(mp),'--out',str(po)],capture_output=True,text=True,encoding='utf-8',errors='replace')
  ck(proc.returncode==0,'7M regeneration '+proc.stderr[-4000:])
  expected=[x for x in rs if x['RelativePath'].startswith('Evidence/')]
  ck(len(expected)==16 and len(list(po.rglob('*.*')))==16,'7M evidence count')
  for z in expected:
   p=po/z['RelativePath'][9:];ck(sha(p)==z['SHA256'] and p.stat().st_size==int(z['Bytes']),'7M regeneration '+z['RelativePath'])
 ac=load(kit/'CTO-Acceptance-7M.json')
 ck(ac['AcceptedCheckpoint']=='ENG-JEE-SUNDAY.3D.8C.7M' and ac['AcceptedReceiptSHA256']==MR and ac['AcceptedManifestSHA256']==MM and ac['AuthorizedNextCheckpoint']==CP,'acceptance binding')
 mf=runpy.run_path(str(mp/'Build-7M-RelatedRecovery.py'))
 lp=root/mf['L'];lf=runpy.run_path(str(lp/'Build-7L-PrimaryRecovery.py'))
 claims=load(mp/'Evidence/Historical-Claim-Carry-Forward-150.json')
 ck(len(claims)==len({x['LogicalQuestionID'] for x in claims})==150 and collections.Counter(x['PriorityTier'] for x in claims)=={'P1':28,'P2':50,'P3':72},'tiers')
 p3={x['LogicalQuestionID']:x for x in claims if x['PriorityTier']=='P3'}
 orig={x['LogicalQuestionID']:x for x in load(root/mf['G']/'Evidence/Academic-Evidence-508.json') if x['RecordType']=='HISTORICAL_ORIGINAL'}
 ck(len(orig)==251,'originals')
 for r in claims:ck(orig[r['LogicalQuestionID']]['FingerprintSHA256']==r['FingerprintSHA256'],'fingerprint')
 def disp(q):return p3[q]['Prior7LClaimRecord']['PriorClaimDisposition']
 def bind(q):
  o=orig[q];d=disp(q)
  return {'LogicalQuestionID':q,'EvidenceID':o['EvidenceID'],'FingerprintSHA256':o['FingerprintSHA256'],'RecordedYear':d['RecordedYear'],'RecordedReference':d['RecordedReference']}
 inventory=[];readers=[]
 for f,h,n,y,k,url in SOURCES:
  p=kit/'Sources'/f;ck(sha(p)==h,'source hash '+f);r=PdfReader(p);ck(len(r.pages)==n,'source page count');readers.append(r)
  inventory.append({'File':f,'SHA256':h,'Bytes':p.stat().st_size,'Exam':'JEE Main','Year':y,'PDFPages':n,'KeyStatus':k,'OfficialURL':url,'Acquisition':'OWNER_DOWNLOADED_ORIGINAL_FILENAME','PublisherDigitalSignatureValidated':False})
 js=[]
 for q,i,page,date,shift,lang in JEE:
  f,h,n,y,k,url=SOURCES[i];t=readers[i].pages[page-1].extract_text() or ''
  ck(date in t and re.search(r'Shift\s*:\s*'+shift+r'\b',t) and (lang!='English' or 'Medium : English' in t),'session page '+q)
  ck('NATIONAL TESTING AGENCY' in t and ('PROVISIONAL FINAL KEY' in t if k=='PROVISIONAL_FINAL' else 'FINAL' in t.upper()),'source header')
  ck(str(y)==disp(q)['RecordedYear'] and re.search(r'JEE',disp(q)['RecordedReference'],re.I),'JEE reference')
  js.append({**bind(q),'File':f,'SourceSHA256':h,'PDFPage':page,'PageTextSHA256':digest(t.encode('utf-8')),'ExamDateAsPrinted':date,'ShiftAsPrinted':shift,'Language':lang,'KeyStatus':k,'QuestionIDInRecordedClaim':False,'Finding':'EXAM_SESSION_KEY_RECOVERED_ITEM_ID_UNBOUND','ItemIdentityEstablished':False,'KeyTransferAuthorized':False,'ExactPYQAuthenticated':False})
 keys={}
 for f,h,y,c,n,url in lf['SOURCES']:
  if c=='KEY':
   p=lp/'Sources'/f;ck(sha(p)==h,'key authority');keys[y]=(PdfReader(p),f,h)
 direct=[];unbound=[];locmiss=[]
 for q in p3:
  if q in {x[0] for x in JEE}:continue
  d=disp(q);ref=d['RecordedReference'];y=int(d['RecordedYear']);m=re.search(r'Code\s+([A-Z]\d+)\s+(?:Q|Question\s+)(\d+)\b',ref)
  if m:
   c,n=m[1],int(m[2]);reader,f,h=keys[y]
   try:
    page,entries,th=lf['key_table'](reader,y,c)
   except ValueError as e:
    locmiss.append({**bind(q),'Code':c,'QuestionNumber':n,'Finding':'RECORDED_CODE_NOT_UNIQUELY_RECOVERED','Reason':str(e)})
    continue
   ck(n in entries,'entry missing')
   direct.append({**bind(q),'KeyFile':f,'KeySHA256':h,'KeyPDFPage':page,'KeyPageTextSHA256':th,'Code':c,'QuestionNumber':n,'RawKeyEntry':entries[n],'KeySession':{2019:'2019-05-05',2021:'2021-09-12',2022:'Exam date not stated on page'}[y],'Finding':'RECORDED_LOCATOR_KEY_ONLY_ITEM_NOT_RECOVERED','BookletItemRecovered':False,'KeyTransferAuthorized':False,'ExactPYQAuthenticated':False})
  elif re.search(r'\b(?:Q|Question\s+)\d+\b',ref):unbound.append({**bind(q),'Finding':'RECORDED_NUMBER_WITHOUT_BOOKLET_CODE','ExactPYQAuthenticated':False})
 ck(len(direct)+len(locmiss)==15 and len(unbound)==8,'NEET locator partition')
 book=mp/'Sources/2022021555.pdf';bh='5B6D11DFAA2918E6E638DA7A178CBC41A26573967E76C6D1F0E352D533F715F4'
 ck(sha(book)==bh,'prior E1 English authority');br=PdfReader(book);ck(len(br.pages)==24,'E1 pages')
 vis=[]
 for q,num,page,finding,note in VIS:
  imgs=[digest(im.data) for im in br.pages[page-1].images];ck(len(imgs)==2,'page images')
  vis.append({**bind(q),'BookletFile':book.name,'BookletSHA256':bh,'BookletYear':2020,'Code':'E1','Language':'English','PDFPage':page,'QuestionNumber':num,'EmbeddedImageSHA256':imgs,'Finding':finding,'VisualFinding':note,'ManualDeskComparison':True,'SemanticComparisonIndependentlyReperformed':False,'ExactPYQAuthenticated':False,'KeyTransferAuthorized':False})
 dids={x['LogicalQuestionID'] for x in direct};vids={x['LogicalQuestionID'] for x in vis};jids={x['LogicalQuestionID'] for x in js};eids=dids|vids|jids
 ck(len(jids)==5 and len(vids)==5 and len(eids)==len(dids)+10,'evidence partition')
 carry=[];selected=[]
 for r in claims:
  q=r['LogicalQuestionID'];v=[x for x in vis if x['LogicalQuestionID']==q];d=[x for x in direct if x['LogicalQuestionID']==q];j=[x for x in js if x['LogicalQuestionID']==q]
  f='NOT_P3_CARRIED_WITHOUT_NEW_ADJUDICATION' if q not in p3 else v[0]['Finding'] if v else d[0]['Finding'] if d else j[0]['Finding'] if j else 'NO_NEW_PRIMARY_ITEM_KEY_OR_SESSION_EVIDENCE'
  z={'LogicalQuestionID':q,'EvidenceID':r['EvidenceID'],'FingerprintSHA256':r['FingerprintSHA256'],'PriorityTier':r['PriorityTier'],'Prior7MClaimRecord':r,'NewFinding':f,'VisualEvidence':v,'RecordedLocatorKeyOnlyEvidence':d,'JeeSessionKeyEvidence':j,'UnboundNumberEvidence':[x for x in unbound if x['LogicalQuestionID']==q],'UnrecoveredCodeEvidence':[x for x in locmiss if x['LogicalQuestionID']==q],'ClaimHistoryPreserved':True,'AttributionChanged':False,'ExactPYQAuthenticated':False,'OriginDecisionGranted':False,'RightsCleared':False,'PYQLabelAuthorized':False,'EligibilityAuthorized':False,'CapacityCredit':0,'NextAction':'Recover exact booklet, edition, question ID/number and authoritative key; independent origin/rights/academic decision required.' if q in p3 else r['NextAction']}
  carry.append(z)
  if q in p3:selected.append(z)
 alloc=load(root/mf['K']/'Evidence/Assessment-Allocation-Governance-862.json');imp=[]
 for a in load(mp/'Evidence/Assessment-Impact-31.json'):
  rows=[x for x in alloc if x['AssessmentID']==a['AssessmentID']];ids={x['LogicalQuestionID'] for x in rows}
  imp.append({'AssessmentID':a['AssessmentID'],'RequestedCountUnchanged':a['RequestedCountUnchanged'],'AllocationMemberships':len(rows),'P3Members':len(ids&set(p3)),'NewRecordedKeyOnlyMembers':len(ids&dids),'VisualEvidenceMembers':len(ids&vids),'JeeSessionKeyMembers':len(ids&jids),'P3MembersWithoutNewEvidence':len(ids&(set(p3)-eids)),'PriorAssessmentImpact':a,'ReleaseStatus':'HOLD_NOT_AUTHORIZED','Credits':0})
 ck(len(imp)==31 and sum(x['AllocationMemberships'] for x in imp)==862,'assessment allocation')
 out.mkdir(parents=True,exist_ok=False)
 for name,rows in [('Official-JEE-Source-Inventory-4',inventory),('JEE-Session-Key-Evidence-5',js),('NEET-Recorded-Locator-Key-Only',direct),('NEET-Unbound-Number-8',unbound),('E1-Manual-Visual-Comparisons-5',vis),('Priority3-Reconciliation-72',selected),('Historical-Claim-Carry-Forward-150',carry),('Assessment-Impact-31',imp)]:both(out,name,rows)
 dump(out/'Unrecovered-Code-Locators.json',locmiss)
 dump(out/'Remaining-Source-Holds.json',{'NEET2015-2018':'No newly recovered official CBSE booklet/key. Unconfirmed origin held.','NEET2019-2023':'Prior key authorities reused for code/number evidence only; no new booklet. E1 sample only, no exhaustive variant search.','NEET2022':'Key page date not stated; no session assumption.','JEE2021-2023':'Four official key files, five session bindings. No recorded question IDs; item identity or key transfer unavailable. Two 2022 keys explicitly provisional final.','All':'No historical attribution change; no exact, rights, label, teacher, academic, eligibility or release approval.','P3ClaimYearCounts':dict(sorted(collections.Counter(disp(q)['RecordedYear'] for q in p3).items()))})
 auth(mp)
 drops={'Checkpoint','Status','PriorAcceptedReceiptSHA256','PriorManifestSHA256','AcceptedAuthoritiesVerified','PriorArtifactHashesVerified','Prior7LEvidenceFilesRegenerated','NewOfficialPDFsArchived','NewBilingualBookletsArchived','NewEnglishBookletsArchived','NewOfficialFinalKeysArchived','PriorFinalKeyAuthoritiesReused','Priority2ClaimsReconciled','RelatedItemRouteClaims','SecondaryCorroborationRouteClaims','HistoricalClaimRowsCarried','OtherClaimsCarriedWithoutNewReview','PriorP1ClaimsCarried','PriorP3ClaimsCarried','NewRelatedBookletComparisonRows','EditionSpecificVisualChecks','SameYearRelatedBookletLeads','CrossYearRelatedBookletLeads','NewRecordedLocatorKeyOnlyRows','NewAlternateLocatorKeyOnlyRows','AlternateKeyOnlyLineages','P2LineagesWithNewEvidence','P2WithoutNewPrimaryOrKeyEvidence','Limits'}
 summary={'Checkpoint':CP,'Status':'P3_UNCONFIRMED_CLAIM_RECOVERY_EVIDENCE_READY_PENDING_OWNER_VERIFICATION_AND_CTO_ACCEPTANCE','PriorAcceptedReceiptSHA256':MR,'PriorManifestSHA256':MM,'AcceptedAuthoritiesVerified':prior['AcceptedAuthoritiesVerified']+1,'PriorArtifactHashesVerified':prior['PriorArtifactHashesVerified']+len(rs),'Prior7MEvidenceFilesRegenerated':len(expected),'NewOfficialPDFsArchived':4,'NewOfficialFinalKeysArchived':2,'NewOfficialProvisionalFinalKeysArchived':2,'NewOfficialBookletsArchived':0,'Priority3ClaimsReconciled':len(selected),'P3NEETClaims':67,'P3JEEClaims':5,'HistoricalClaimRowsCarried':len(carry),'OtherClaimsCarriedWithoutNewReview':78,'PriorP1ClaimsCarried':28,'PriorP2ClaimsCarried':50,'NEETRecordedCodeLocators':15,'NewRecordedLocatorKeyOnlyRows':len(direct),'UnrecoveredCodeLocators':len(locmiss),'NEETUnboundNumberLocators':8,'NEETYearOrSessionOnlyClaims':44,'NewVisualComparisons':len(vis),'RelatedBookletLeads':4,'UnboundSameNumberVariantMismatch':1,'NewJEESessionKeyEvidenceRows':len(js),'P3LineagesWithNewItemOrKeyEvidence':len(dids|vids),'P3LineagesWithSessionOnlyEvidence':len(jids),'P3LineagesWithNewEvidence':len(eids),'P3WithoutNewItemKeyOrSessionEvidence':len(p3)-len(eids),**{k:v for k,v in prior.items() if k not in drops},'Limits':'Four related nonexact E1 observations and one unbound same-number E1 mismatch; manual visual judgments not independently reproduced. NEET key-only code/number syntax and JEE session-only key evidence do not identify items. No exhaustive search or exact authentication, key transfer, legal, rights, label, eligibility or release decision.'}
 dump(out/'Verification-Summary.json',summary);print(json.dumps(summary,ensure_ascii=False))
if __name__=='__main__':
 ap=argparse.ArgumentParser();ap.add_argument('--official',required=True,type=Path);ap.add_argument('--kit',required=True,type=Path);ap.add_argument('--out',required=True,type=Path);a=ap.parse_args();plan(a.official,a.kit,a.out)
