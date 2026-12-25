import csv,json,hashlib,glob,pathlib,zipfile,collections,re,math
from fractions import Fraction
from itertools import combinations_with_replacement
P=pathlib.Path; out=P('acad_review_intake_3');out.mkdir(exist_ok=True)
def read(f):return list(csv.DictReader(open(f,encoding='utf-8-sig')))
def sha(b):return hashlib.sha256(b).hexdigest()
def verify(d):
 a=read(d/'Artifact-Inventory-SHA256.csv')
 for r in a:
  r={k.lower():v for k,v in r.items()}; p=d/r['path']
  assert p.is_file() and int(r['bytes'])==p.stat().st_size and sha(p.read_bytes())==r['sha256'].lower(),p
 return len(a)
dirs=list(map(P,['accept3_3','acad_review_intake_1','acad_review_intake_2','eng_1s_accepted']))
roots={str(d):verify(d) for d in dirs}
rows={r['review_id']:r for f in glob.glob('accept3_3/distribution/*/Content.csv') for r in read(f)}
idx={r['review_id']:r for r in read('accept3_3/Review-Revision-Index.csv')}
calc=[r for r in read('acad_review_intake_1/AI-Review-Intake-Register.csv') if r['ai_triage']=='CALC']
oldids={r['review_id'] for r in read('acad_review_intake_2/Chemistry-45-Item-Decision-Register.csv')}
assert len(calc)==114 and len({r['review_id'] for r in calc})==114 and not oldids&{r['review_id'] for r in calc}
def native(r):return {'id':r['record_id'],'prompt':r['prompt'],'options':json.loads(r['options_json']),'correct':int(r['correct_index']),'explanation':r['explanation']}
def digest(q):return sha(json.dumps(q,sort_keys=True,ensure_ascii=False).encode())
def F(**kw):return ''.join(k+(str(v) if v!=1 else '') for k,v in sorted(kw.items(),key=lambda kv:(0 if kv[0]=='C' else 1 if kv[0]=='H' else 2,kv[0])) if v)
def nums(s):
 s=s.replace('−','-').replace('–','-').replace('²','2').replace('³','3')
 w={'zero':0,'one':1,'two':2,'three':3,'four':4,'five':5,'six':6,'seven':7,'eight':8,'nine':9,'ten':10,'eighteen':18}
 # Strip units with exponents (rate units), not numbers in the actual choice.
 s=re.sub(r'M\s*s\s*[-−]1','',s)
 ns=re.findall(r'[+-]?\d+(?:\.\d+)?',s)
 if ns:return tuple(float(n) for n in ns)
 words=re.findall(r'[a-z]+',s.lower())
 return tuple(float(w[t]) for t in words if t in w)
def same(a,b):return len(a)==len(b) and all(math.isclose(x,y,rel_tol=0,abs_tol=1e-9) for x,y in zip(a,b))
D=[]; draft=[]; evidence={}
BASE='https://openstax.org/books/organic-chemistry/pages/'
# Entries keyed to preserved sequence AND record suffix; expected answer derived without reading the key.
def check(n,suffix,val,reason,kind='numeric',expr='',flag='',ref=''):
 x=calc[n-1];r=rows[x['review_id']];q=native(r)
 assert r['record_id'].endswith(suffix),(n,suffix,r['record_id'])
 assert q['id']==x['record_id'] and digest(q)==r['revision_sha256']==x['revision_sha256']==idx[x['review_id']]['revision_sha256']
 if kind=='numeric':
  target=tuple(val) if isinstance(val,(tuple,list)) else (val,)
  matched=[i for i,o in enumerate(q['options']) if same(nums(o),target)]
 else:
  matched=[i for i,o in enumerate(q['options']) if o==val]
 assert len(matched)==1,(n,val,q['options'],matched)
 match=matched[0]==q['correct']
 if ref:evidence[ref]=True
 D.append(dict(sequence=n,review_id=x['review_id'],record_id=r['record_id'],revision_sha256=x['revision_sha256'],chapter=r['chapter'],check_kind=kind,calculation_expression=expr,derived_result=str(val),author_derivation=reason,matching_option_index=matched[0],stored_correct_index=q['correct'],stored_answer=q['options'][q['correct']],key_match='YES' if match else 'NO',status='DRAFT_AMENDMENT_REQUIRED_OR_RECOMMENDED' if flag else 'AUTHOR_CALCULATION_OR_STRUCTURE_MATCH',issue=flag,source_reference_as_recorded=r['source_reference'],supplementary_evidence=ref,source_premise_status='TARGETED_CORROBORATION_ONLY' if ref else 'ASSUMED_TEXTBOOK_MODEL_NOT_FRESH_SOURCE_VERIFIED',exam_scope='UNCHANGED_NOT_APPROVED',rights='NOT_CLEARED',academic_approval='NOT_APPROVED',production_eligible='NO',assessment_count=idx[x['review_id']]['assessment_count'],selection_group=idx[x['review_id']]['selection_group']))
def N(n,s,v,reason,expr='',flag='',ref=''):check(n,s,v,reason,'numeric',expr,flag,ref)
def T(n,s,v,reason,expr='',flag='',ref=''):check(n,s,v,reason,'text',expr,flag,ref)
def M(n,s,v,reason,expr='',flag='',ref=''):check(n,s,v,reason,'formula',expr,flag,ref)
# Numeric, ratio, connectivity and formula checks; all input values manually transcribed from exact frozen prompts.
N(1,'sn2_09',.40*.20*.10,'Bimolecular rate law; concentration units cancel to M/s.','0.40*0.20*0.10','OPTIONAL significant-figure precision; 0.0080 communicates two significant figures.')
N(2,'alkanes_10',(2*4//2,6//2),'2 secondary H vs 6 primary H weighted by 4:1; simplify 8:6.','(2*4):(6*1)')
T(3,'metals_05','Hexane','Two straight three-carbon fragments join to make a six-carbon straight chain.','3+3=6')
T(4,'nucleophiles_06','Butanenitrile','The incoming CN carbon becomes a fourth chain carbon.','3+1=4')
T(5,'sn1_06','Doubles','First order in substrate: rate multiplier 2.','2**1')
N(6,'sn1_09',.025*.40,'Rate k[RX], M/s.','0.025*0.40')
N(7,'stereochemistry_02',(50,50),'Equal molar quantities define racemate.','100/2 each')
N(8,'stereochemistry_07',2*min(.80,.20),'Pair the smaller amount with equal major amount.','2*min(0.80,0.20)')
N(9,'stereochemistry_09',abs(80-20),'Excess major minus minor percent.','abs(80-20)')
N(10,'alcohol_class_08',sum(i==2 for i in [1,2,2,1]),'Only the two internal OH carbons have two carbon neighbours.','count([1,2,2,1],2)')
N(11,'bonding_01',(6-2)//2,'Neutral O with two single bonds has four nonbonding electrons.','(6-2)/2')
N(12,'bonding_08',2,'Each C–O single bond is a sigma bond.','1+1')
N(13,'ether_dehydration_09',.80/2*.75,'Two alcohol molecules per ether, then apply fractional yield.','0.80/2*0.75')
N(14,'ether_reactions_09',2*.35,'Complete ideal cleavage gives one ethyl iodide per ethyl group.','2*0.35')
N(15,'hydroboration_10',3,'Three B–H bonds per BH3; ideal single addition per bond.','3*1')
N(16,'integrated_conversions_09',.50*.8*.75,'Multiply successive molar yields.','0.50*0.80*0.75')
N(17,'phenol_ether_class_03',2,'Two ring-attached hydroxyls.','1+1')
N(18,'phenol_ether_class_09',2+1,'1+3 partition: methyl n-propyl and methyl isopropyl; 2+2: diethyl.','2+1')
N(19,'phenol_preparation_09',.75,'Ideal phenol/acetone ratio 1:1.','0.75*1')
N(20,'reduction_09',2,'Two aldehyde carbonyl groups, one H2 each; terminal product groups are CH2OH.','2*1','Explanation CHOH should specify terminal CH2OH.',BASE+'17-4-alcohols-from-carbonyl-compounds-reduction')
N(21,'williamson_09',min(.12,.08)*.90,'Ethyl bromide limits 1:1 model; apply yield.','min(0.12,0.08)*0.90','OPTIONAL specify 0.080 mol and 90.0% if retaining 0.072 mol.')
M(22,'acetals_08',F(C=5+2,H=10+8-2,O=1+2-1),'Two methanol molecules added, one water lost.','C5H10O+2CH4O-H2O')
M(23,'acetals_10',F(C=6+2,H=12+6-2,O=1+2-1),'One ethylene glycol plus ketone less water.','C6H12O+C2H6O2-H2O')
N(24,'acid_decarb_supp_01',2-2,'Both carboxyl carbons depart as CO2 in ideal coupling.','2-2')
N(25,'acid_decarb_supp_05',2,'Each carboxylate oxidation supplies one electron; two radicals couple.','2*1')
T(26,'acid_other_09','Hexanoic acid','Decane corresponds to two five-carbon radicals; add carboxyl carbon.','10/2+1=6')
N(27,'acid_derivatives_07',.40,'One water per symmetrical anhydride in formal condensation.','0.40*1')
M(28,'acid_derivatives_10',F(C=8//2,H=(14+2)//2,O=(3+1)//2),'Reverse water loss, then halve each element.','(C8H14O3+H2O)/2')
M(29,'acid_hvz_supp_07',F(C=6,H=12-1,Br=1,O=2),'Replace one alpha hydrogen with Br.','C6H12O2-H+Br','Explicit alpha-H availability needed; formula alone does not guarantee reaction.',BASE+'22-4-alpha-bromination-of-carboxylic-acids')
M(30,'acid_names_09',F(C=6+1,H=2*(6+1)-2,O=2),'Seven carbons total, one alkene reduces H by two relative to saturated acid.','C7H14O2-H2')
N(31,'acid_other_10',5+1,'Decarboxylation removes one carbon; acid reduction retains all six.','5+1')
N(32,'acid_other_supp_04',2,'Glutaric acid has two carboxyls converted to two alcohols.','2*1')
M(33,'acid_other_supp_05',F(C=7,H=14+2,O=2-1),'COOH becomes CH2OH, losing one O and gaining two H.','C7H14O2+H2-O')
N(34,'acid_physical_05',.30*2,'Two carboxyl acidity equivalents per adipic acid.','0.30*2')
N(35,'acid_physical_07',.12,'One CO2 per monocarboxylic acid with bicarbonate.','0.12*1')
N(36,'acid_physical_09',.10*2/2,'Two acidic H atoms generate one H2 per acid.','0.10*2/2')
M(37,'acid_ring_supp_06',F(C=7,H=6-1,N=1,O=2+2),'One ring H replaced by NO2.','C7H6O2-H+NO2')
N(38,'acid_ring_supp_08',len([{2,6},{3,5},{4}]),'Three symmetry-distinct positions: ortho, meta, para.','len({ortho,meta,para})')
N(39,'acid_routes_09',4+1,'Carbon-end cyanide adds one; hydrolysis retains nitrile carbon.','4+1')
N(40,'acid_uses_supp_08',.20*2+.10,'Add two acid equivalents per adipic acid, one per fatty acid.','0.20*2+0.10')
N(41,'acidity_07',10**(4.2-3.2),'Ka=10^(-pKa).','10**(4.2-3.2)')
N(42,'acidity_09',10**(5-4)/10**(5-6),'Divide the two Henderson-Hasselbalch ratios.','10**(5-4)/10**(5-6)')
M(43,'alcohol_routes_08',F(C=6,H=14-2,O=1),'Secondary alcohol to ketone removes two H.','C6H14O-H2')
N(44,'alcohol_routes_09',.40+.35,'Ideal selective dehydrogenation produces one H2 per OH group.','0.40+0.35')
M(45,'aldol_06',F(C=2*5,H=2*10,O=2),'Addition without dehydration conserves all atoms.','2*C5H10O')
M(46,'aldol_10',F(C=2*6,H=2*12-2,O=2-1),'Combine two molecules then remove H2O.','2*C6H12O-H2O')
N(47,'aromatic_aldehydes_07',(7-7,7-6),'Etard maintains C7; formylation adds one carbon to benzene.','(7-7,7-6)')
N(48,'bonding_09',2+1,'Two alkene and one carbonyl sp2 carbon.','2+1')
N(49,'cannizzaro_07',.60/2,'Disproportionation yields one alcohol from two aldehydes.','0.60/2')
N(50,'cannizzaro_09',3-1,'Carboxyl carbon +3, benzyl alcohol carbon −1, sum +2.','3-1')
N(51,'cannizzaro_10',24.4/122/2,'Given ideal quantitative model and no competition, acid product is half of aldehyde moles.','24.4/122/2')
N(52,'classification_04',2,'Two terminal CHO groups.','1+1')
N(53,'classification_09',1+1,'One C=C and one C=O, no ring.','1+1')
N(54,'classification_10',4,'CHO plus straight, sec, iso or tert butyl group gives four constitutional aldehydes.','4 butyl radicals')
M(55,'cross_aldol_10',F(C=3+2*7,H=6+2*5-2*2,Cl=2,O=1+2-2),'Acetone plus two chlorobenzaldehyde molecules minus two waters.','C3H6O+2*C7H5ClO-2*H2O')
M(56,'cyanohydrin_04',F(C=5+1,H=10+1,N=1,O=1),'Formal net addition HCN.','C5H10O+HCN')
N(57,'grignard_07',5+2,'Ring carbon count plus two-carbon ethyl group, no carbon removed.','5+2')
M(58,'grignard_10',F(C=4+3,H=2*(4+3)+2,O=1),'Seven-carbon saturated acyclic monoalcohol.','C7H(2*7+2)O')
N(59,'haloform_08',3,'Formal replacement of three methyl hydrogens; one I2 per substitution.','3*1')
N(60,'haloform_09',.15*(12+1+3*127),'One mole CHI3 per mole ketone; supplied atomic masses give 394 g/mol.','0.15*(12+1+3*127)','OPTIONAL significant figures: use 0.150 mol if retaining 59.1 g.')
M(61,'nitrogen_09',F(C=6,H=12+3-2,N=1,O=1+1-1),'Ketone plus hydroxylamine minus water.','C6H12O+NH3O-H2O')
N(62,'oxidation_07',.25*2,'Each aldehyde releases two electrons reducing two Ag(I).','0.25*2')
N(63,'oxidation_09',.10*2*2*108,'Two aldehydes per molecule, two silver ions per aldehyde.','0.10*2*2*108','OPTIONAL significant figures: use 0.100 mol if retaining 43.2 g.')
M(64,'reduction_10',F(C=7,H=12+2*2,O=2),'Reduction adds two H atoms per carbonyl.','C7H12O2+2*H2')
N(65,'aliphatic_basicity_04',round(10**(4.6-3.1),1),'Base dissociation constant ratio 10 to the pKb difference.','round(10**(4.6-3.1),1)')
N(66,'aliphatic_basicity_07',14-3.7,'Ideal pKw≈14 at 25°C.','14-3.7')
T(67,'alkylation_acylation_10',F(C=4+2,H=11+3-1,N=1,O=1)+'; tertiary amide','Secondary amine has one H replaced by acetyl, yielding N,N-disubstituted amide.','C4H11N+C2H3O-H')
N(68,'ammonolysis_09',.10+2*.20+3*.05,'Count propyl equivalents in the listed products, excluding other products.','0.10+2*0.20+3*0.05','Clarity: bromopropane supplies propyl groups, not entire molecules incorporated.')
T(69,'aniline_substitution_09',F(C=8,H=9-1,Br=1,N=1,O=1)+' and '+F(C=8-2,H=8-2,Br=1,N=1),'Acetanilide loses ring H for Br; hydrolysis removes net C2H2O.','C8H9NO-H+Br; then -C2H2O')
T(70,'aromatic_basicity_06','The first has 100 times the Kb of the second','Kb ratio is 10^(10.4−8.4), first larger.','10**(10.4-8.4)=100')
T(71,'aromatic_basicity_09','P is about 91% protonated and Q about 1%; Kb(P)/Kb(Q) = 1000','Ratios 10 and 0.01; protonated fractions 10/11≈91% and 0.01/1.01≈1%; Kb ratio 10^3.','(100*10/11,100*.01/1.01,10**3)')
N(72,'azo_coupling_09',(7+8,2,1),'Add carbon counts, retain two N and one O as stipulated.','(7+8,2,1)')
N(73,'azo_coupling_10',.025*2,'Coupling retains two N only in the first portion.','0.025*2')
N(74,'carbylamine_07',3,'Formal material balance: three chlorine atoms in three KCl units.','3*1')
N(75,'carbylamine_09',(.12,.05,.20-.12-.05),'Primary corresponds to positive test, secondary to acylation of remaining amines, tertiary by difference.','(0.12,0.05,0.20-0.12-0.05)')
N(76,'carbylamine_10',(.20,3*.20),'Only primary monoamine contributes in stated ideal model.','(0.20,3*0.20)')
N(77,'classification_07',2,'Two NH2 sites attached to one carbon each; third N has two carbon neighbours.','1+1')
N(78,'classification_09',(1,0,2),'Two tertiary sites account for 6 N–C bonds; remaining N has one.','7-2*3=1')
N(79,'diazonium_preparation_stability_06',.075,'One nitrogen supplied by nitrite per amino site.','0.075*1')
N(80,'diazonium_preparation_stability_09',.10+2*.04,'Formal amino site count, independent reaction stipulated.','0.10+2*0.04')
N(81,'diazonium_replacement_09',.06+.09,'Each replaced diazonium group formally releases one N2.','0.06+0.09')
N(82,'diazonium_replacement_10',7+1,'Cyano carbon remains during hydrolysis.','7+1')
N(83,'hinsberg_identification_10',2+1,'Ideal secondary amines: methyl-n-propyl, methyl-isopropyl, diethyl.','2+1')
N(84,'hofmann_degradation_08',(4,2),'Formal aqueous net equation atom balance: 4 hydroxide equivalents and 2 bromide salts.','(4,2)')
N(85,'integrated_selectivity_10',(.030+.020,.030),'Ordinary N-acylation of primary/secondary; ideal primary-only carbylamine.','(0.030+0.020,0.030)')
N(86,'isomerism_06',2,'Distinct propyl substituents: n-propyl and isopropyl.','1+1')
N(87,'isomerism_08',1,'All twelve H on equivalent methyl groups; no central H.','one symmetry orbit')
N(88,'isomerism_10',4+2+1,'Partitions 1+1+4 (four butyl), 1+2+3 (two propyl), 2+2+2 (one).','4+2+1')
T(89,'multistep_conversions_09','Four carbons, primary amine','Assuming C5 total including nitrile carbon, partial hydrolysis keeps five; Hofmann removes one and gives primary amine.','5-1=4','Ambiguous C5 alkyl nitrile could mean C5 alkyl fragment plus CN; specify total including nitrile carbon.',BASE+'24-6-synthesis-of-amines')
N(90,'nitrile_amide_reduction_06',5+1,'Cyanide adds carbon; nitrile reduction retains it.','5+1')
N(91,'nitrile_amide_reduction_09',(5,5,5-1),'Both complete reductions keep five carbons; Hofmann removes one.','(5,5,5-1)')
N(92,'nitro_reduction_03',4,'Nitro reduction preserves carbon skeleton.','4')
N(93,'nitro_reduction_06',.25*3,'Formal NO2→NH2 with oxygen removed as water uses three H2.','0.25*3')
N(94,'nitro_reduction_09',((.20+2*.15)*3,(.20+2*.15)*2),'Total nitro groups 0.50 mol; H2 and water coefficients 3 and 2.','((0.20+2*0.15)*3,(0.20+2*0.15)*2)')
N(95,'nitrous_acid_08',2,'One initial N plus one added N.','1+1')
N(96,'nitrous_acid_09',.12*2,'Two primary sites per diamine; explicitly exclude secondary amine.','0.12*2')
N(97,'physical_properties_10',(2,3,0),'Two neutral donor amines; all three gain N–H and lack free N lone pair after protonation.','(2,3,0)')
N(98,'structure_04',(1+1,1-1),'Secondary amine starts one N–H, one lone pair; protonation adds bond using lone pair.','(1+1,1-1)')
T(99,'t02_10','Ketohexose, C2','Count carbon atoms 1+1+3+1=6, ketone at second carbon.','1+1+3+1')
N(100,'t03_05',2.5,'Sucrose supplies one glucose per molecule.','2.5*1')
N(101,'t03_06',1,'One glycosidic bond hydrolyses per molecule.','1*1')
N(102,'t03_08',342/342*180,'One mol sucrose gives one mol glucose; supplied molar masses.','342/342*180')
N(103,'t03_10',(.2+.3,.2),'Sucrose contributes glucose/fructose; starch repeat units contribute glucose.','(0.2+0.3,0.2)')
N(104,'t06_02',5+1,'Pyranose ring five carbon atoms and one oxygen.','5+1')
N(105,'t07_06',5-1,'Furanose ring five atoms, one oxygen.','5-1')
N(106,'t08_09',3+2,'One glucose from each sucrose and lactose.','3+2')
N(107,'t13_05',6-1,'Linear chain of six residues has five links.','6-1')
N(108,'t13_10',9+1,'Nine hydrolysed peptide bonds imply ten residues for linear chain.','9+1')
N(109,'t17_05',40-25,'Difference of hypothetical activation barriers.','40-25')
N(110,'t17_07',45-20,'Subtract reactant energy from peak.','45-20')
N(111,'t17_09',100*((90-10)-(42-10))/(90-10),'Compare barriers 80 and 32; relative reduction 60%.','100*((90-10)-(42-10))/(90-10)')
N(112,'t17_10',(45-15,45-5),'Forward and reverse barriers relative to respective start energies.','(45-15,45-5)')
N(113,'t22_09',7-1,'Linear unbranched seven residues give six internucleotide joins.','7-1')
N(114,'t23_09',100-28,'Each remaining G–C pair contains one G across both strands.','100-28')
assert len(D)==114 and all(r['key_match']=='YES' for r in D)
def amend(n,prompt=None,options=None,explanation=None):
 d=D[n-1];r=rows[d['review_id']];q=native(r);q2={**q}
 if prompt:q2['prompt']=prompt
 if options:q2['options']=options
 if explanation:q2['explanation']=explanation
 assert q2!=q and q2['id']==q['id'] and q2['correct']==q['correct'] and len(set(q2['options']))==4
 h=digest(q2); matches=[i['review_id'] for i in idx.values() if i['revision_sha256']==h and i['selection_group']==d['selection_group']]
 pid='ACAD-INTAKE3-CALC-'+str(len(draft)+1).zfill(2);d['proposal_id']=pid
 draft.append(dict(proposal_id=pid,review_id=d['review_id'],parent_revision_sha256=d['revision_sha256'],proposed_revision_sha256=h,selection_group=d['selection_group'],original=q,proposed=q2,rationale=d['issue'],disposition='REUSE_EXISTING_REVISION' if matches else 'NEW_ISOLATED_DRAFT',existing_matching_review_ids=matches,source_premise=d['source_premise_status'],supplementary_evidence=d['supplementary_evidence'],approval='NOT_APPROVED',production_eligible=False,rights_and_exam_scope='PENDING'))
amend(1,options=['0.020 M s−1','0.0080 M s−1','0.080 M s−1','0.040 M s−1'],explanation='The rate is k[RX][Nu] = 0.40 × 0.20 × 0.10 = 0.0080 M s−1, using two significant figures.')
amend(20,explanation='Each terminal aldehyde group –CHO consumes one H₂ in the ideal reduction to –CH₂OH. The two aldehyde groups require 2 mol H₂ per mol of the dialdehyde.')
amend(21,prompt='If 0.12 mol sodium methoxide reacts with 0.080 mol ethyl bromide in a 1:1 substitution model and the ether yield is 90.0% of the theoretical amount from the limiting reagent, what amount of ether is obtained?',explanation='Ethyl bromide limits the 1:1 reaction. The ether amount is 0.080 × 0.900 = 0.072 mol.')
amend(29,prompt='A saturated acyclic monocarboxylic acid with molecular formula C6H12O2 has at least one alpha hydrogen. What is the formula of the acid after one ideal alpha bromination by the HVZ transformation?',explanation='Replacement of one alpha H by Br retains the carbon and oxygen counts, giving C6H11BrO2. The availability of an alpha hydrogen is required for the substitution.')
amend(60,prompt='Assuming complete ideal reaction, what maximum mass of CHI3 arises from 0.150 mol of hexan-2-one? Use atomic masses C = 12, H = 1, I = 127 as exact supplied values.',explanation='One mole of ketone gives one mole of CHI3. Its supplied molar mass is 12 + 1 + 3 × 127 = 394 g/mol, so the mass is 0.150 × 394 = 59.1 g.')
amend(63,prompt='A dialdehyde with two independently oxidisable –CHO groups is completely oxidised by excess Tollens reagent. What mass of Ag is theoretically obtained from 0.100 mol of dialdehyde, taking Ag = 108 g/mol?',explanation='Each of two aldehyde groups reduces two Ag(I) ions, giving 0.100 × 4 = 0.400 mol Ag. With the supplied molar mass the theoretical mass is 43.2 g.')
amend(68,prompt='In an idealised product mixture, 0.10 mol of propylamine, 0.20 mol of dipropylamine and 0.05 mol of tripropylamine are formed from ammonia and 1-bromopropane. How many moles of 1-bromopropane supply the propyl groups incorporated into these three products?',explanation='The listed products contain 0.10 + 2 × 0.20 + 3 × 0.05 = 0.65 mol of propyl groups, each derived from one 1-bromopropane molecule. Other products are excluded.')
amend(89,prompt='A hypothetical saturated alkyl nitrile contains five carbon atoms in total, including its nitrile carbon. It is partially hydrolysed to a primary amide, which then undergoes complete Hofmann degradation in the ideal textbook model. What carbon count and amine class result?',explanation='Partial hydrolysis retains the five carbons, including the original nitrile carbon now in the amide carbonyl. Hofmann degradation removes that carbon to give a four-carbon primary amine.')
for d in D:d.setdefault('proposal_id','')
prior_drafts=json.load(open('acad_review_intake_1/Chemistry-Priority-Candidate-Revisions-DRAFT.json'))+json.load(open('acad_review_intake_2/Chemistry-19-Candidate-Revisions-DRAFT.json'))
assert not ({r['proposed_revision_sha256'] for r in draft} & {r['proposed_revision_sha256'] for r in prior_drafts})
assert roots=={str(d):verify(d) for d in dirs}
def j(n,v):(out/n).write_text(json.dumps(v,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def c(n,rs):
 with open(out/n,'w',encoding='utf-8-sig',newline='') as f:
  w=csv.DictWriter(f,rs[0].keys());w.writeheader();w.writerows(rs)
c('Chemistry-114-Calculation-Decision-Register.csv',D)
j('Chemistry-8-Candidate-Revisions-DRAFT.json',draft)
# Store executable verifier source with package; it requires the separately preserved input inventories.
(out/'Recompute-Intake3.py').write_bytes(P(__file__).read_bytes())
stat=collections.Counter(r['status'] for r in D)
kinds=collections.Counter(r['check_kind'] for r in D)
v=dict(input_inventory_verified_before_and_after=roots,review_id_and_native_payload_hash_matches=len(D),unique_CALC_items=len(D),overlap_with_Intake2=0,duplicate_draft_hashes_against_Intake1_Intake2=0,calculation_or_structure_key_matches=sum(d['key_match']=='YES' for d in D),key_mismatches=0,check_kinds=dict(kinds),status_counts=dict(stat),draft_count=len(draft),new_drafts=sum(d['disposition']=='NEW_ISOLATED_DRAFT' for d in draft),reused_drafts=sum(d['disposition']=='REUSE_EXISTING_REVISION' for d in draft),targeted_reference_items=sum(bool(d['supplementary_evidence']) for d in D),preserved_answer_indices=len(draft),independent_approvals=0,production_imports=0,published=0,new_engineering_regression_run=False,limitation='Numeric/structure results tested using independently transcribed values and rule-based reasoning. Not automatic extraction or a new full source/syllabus/rights validation. No independent expert sign-off.')
j('Verification.json',v)
pc=json.load(open('acad_review_intake_2/Cumulative-Checkpoint.json'))
j('Cumulative-Checkpoint.json',dict(milestone='ACAD-REVIEW-INTAKE.3',status='CALCULATION_AND_STRUCTURE_AUTHOR_CHECK_COMPLETE_DRAFTS_AND_GATES_RETAINED',prior_checkpoint=pc,current_verification=v,remaining_CALC=0,unique_intake2_and3_processed=159,next='ACAD-REVIEW-INTAKE.4 — reconcile VERSION/CUE/PAIR and unresolved launch-critical source/scope or provenance holds; then dedicated JEE Sunday test and practice rotation isolated candidate. No automatic import.'))
(out/'START-HERE.md').write_text('''# PREPVIA — ACAD-REVIEW-INTAKE.3 (20 Dec 2026 IST)
Supplement to Intake.1 and Intake.2; save in 03_Academic_Development. Verify SHA-256 inventory. The register maps all 114 original CALC review IDs and native hashes, with independently derived values, option match and rationale. 114/114 stored keys match the author calculation/structure interpretation; eight have isolated draft proposals for notation, precision, assumptions or clarity. These are not independent approval, exam eligibility, rights clearance, or new publication. The eight proposals preserve old IDs/keys/selection groups. Four optional precision improvements do not represent wrong numerical keys. Three targeted references were consulted, not complete reference verification. Retain unresolved premise/source/scope holds and inherited 31 held definitions. The Python script recomputes the tranche only when the historic input directories are available under the current directory; no installation on Windows required. No production changes or new Gradle test run. ENG-1S remains sealed: historical 1106/1108 regression, 2 known holds, 403 source-only members, Room v15. Owner prefers launch-first V1; retain JEE Sunday gate, 10-set practice rotation requirement and verified pool capacity, production access confirmation. Next Intake.4: VERSION/CUE/PAIR and launch-critical unresolved provenance/academic holds; continue isolated implementation, no premature import.
''',encoding='utf-8')
(out/'Targeted-Source-Evidence.md').write_text('''# Targeted source corroboration — 20 December 2026
The following three OpenStax Organic Chemistry sections support selected chemical premise refinements, not complete reference verification of all 114 items:
- §17.4: https://openstax.org/books/organic-chemistry/pages/17-4-alcohols-from-carbonyl-compounds-reduction — aldehyde reduction yields primary alcohol functionality.
- §22.4: https://openstax.org/books/organic-chemistry/pages/22-4-alpha-bromination-of-carboxylic-acids — alpha substitution via enolization supports explicit alpha hydrogen availability.
- §24.6: https://openstax.org/books/organic-chemistry/pages/24-6-synthesis-of-amines — Hofmann rearrangement converts primary amides to primary amines with one fewer carbon. Nitrile hydrolysis atom retention is author reasoning; no additional source claimed.
Reference lookup is for provenance and factual checking only. Publisher displays noncommercial/share-alike terms and commercial-reuse restrictions for copyrighted material. Do not incorporate textbook text, images, activities or assessments into the commercial app on the strength of these citations. All rights remain pending; no claim of commercial reuse permission.
''',encoding='utf-8')
c('Artifact-Inventory-SHA256.csv',[dict(path=p.name,bytes=p.stat().st_size,sha256=sha(p.read_bytes())) for p in sorted(out.iterdir()) if p.is_file() and p.name!='Artifact-Inventory-SHA256.csv'])
verify(out)
z=P('PREPVIA-ACAD-Review-Intake3-Calculation-20261220.zip')
with zipfile.ZipFile(z,'w',zipfile.ZIP_DEFLATED) as f:
 for p in sorted(out.iterdir()):f.write(p,p.name)
with zipfile.ZipFile(z) as f:
 assert f.testzip() is None
 for r in read(out/'Artifact-Inventory-SHA256.csv'):assert sha(f.read(r['path']))==r['sha256']
print(json.dumps(v,indent=2));print(z,sha(z.read_bytes()),z.stat().st_size)
