package com.example.data.seed

import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptDependencyEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.ContentClaimEntity
import com.example.data.model.NcertFactEntity
import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RevisionCardEntity
import com.example.data.model.SourceEvidenceEntity

/**
 * ============================================================================
 * CHEMISTRY CHAPTER 15 (CLASS XII UNIT 5 / 9): COORDINATION COMPOUNDS
 * Class XII — NCERT Unit 5 (Rationalised 2024-2026)
 * Exam Relevance: NEET Core + JEE Main Core + JEE Advanced
 * ============================================================================
 */
object ChemistryCoordinationCompoundsChapterData {

    const val CHAPTER_ID = "chap_chem_coordination_compounds"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_werners_theory_ligands",
            chapterId = CHAPTER_ID,
            name = "Werner's Theory, Ligands & IUPAC Nomenclature",
            slug = "werners-theory-ligands-nomenclature",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_d_block_trends_properties", "c_chem_lewis_formal_charge"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_coordination_isomerism",
            chapterId = CHAPTER_ID,
            name = "Isomerism: Structural & Stereoisomerism (Geometrical/Optical)",
            slug = "coordination-isomerism-geometrical-optical",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_werners_theory_ligands"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_vbt_cft_bonding",
            chapterId = CHAPTER_ID,
            name = "Valence Bond Theory (VBT) & Crystal Field Theory (CFT)",
            slug = "vbt-cft-bonding-spectrochemical",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_werners_theory_ligands"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_coordination_stability_biology",
            chapterId = CHAPTER_ID,
            name = "Complex Stability, Chelation & Biological Applications",
            slug = "complex-stability-chelation-biology",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_vbt_cft_bonding"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_werners_theory_ligands",
            conceptId = "c_chem_werners_theory_ligands",
            version = 1,
            explanationSimple = "Coordination compounds consist of a central metal atom or ion bonded to surrounding electron-donating molecules or ions called ligands via coordinate covalent bonds. Alfred Werner proposed that metals have two types of valency: Primary Valency (ionisable, satisfies oxidation state) and Secondary Valency (non-ionisable, directional, satisfies coordination number and dictates the 3D shape). IUPAC nomenclature systematically names the ligands alphabetically before the metal, indicating the metal's oxidation state in Roman numerals.",
            explanationStandard = """1. Werner's Coordination Theory:
• Primary Valency: Ionisable, satisfied by negative ions, corresponds to the Oxidation State of the metal.
• Secondary Valency: Non-ionisable, satisfied by neutral molecules or negative ions, corresponds to the Coordination Number (CN).
  Secondary valencies have fixed directional spatial orientations, determining the geometry of the complex (e.g., CN = 6 is Octahedral; CN = 4 is Tetrahedral or Square Planar).
• Classic experiment: Reaction of CoCl3·xNH3 with excess AgNO3:
  - CoCl3·6NH3: [Co(NH3)6]Cl3 -> 3 AgCl precipitated per formula unit (3 ionisable Cl⁻).
  - CoCl3·5NH3: [Co(NH3)5Cl]Cl2 -> 2 AgCl precipitated per formula unit (2 ionisable Cl⁻).
  - CoCl3·4NH3: [Co(NH3)4Cl2]Cl -> 1 AgCl precipitated per formula unit (1 ionisable Cl⁻).
  - CoCl3·3NH3: [Co(NH3)3Cl3] -> 0 AgCl precipitated (neutral complex, non-electrolyte).

2. Ligands & Denticity:
• Unidentate: Binds through single donor atom (e.g., H2O, NH3, Cl⁻, CN⁻, OH⁻).
• Didentate (Bidentate): Binds through two donor atoms (e.g., Ethane-1,2-diamine 'en', Oxalate 'ox²⁻' = C2O4²⁻).
• Polydentate: Hexadentate EDTA⁴⁻ (Ethylenediaminetetraacetate ion, binds through 2 N and 4 O atoms).
• Ambidentate Ligands: Unidentate ligands possessing two different donor atoms that can coordinate through either atom (e.g., NO2⁻ / ONO⁻, SCN⁻ / NCS⁻).
• Chelate Ligands: Di- or polydentate ligands forming 5- or 6-membered closed ring structures with the metal, imparting extraordinary thermodynamic stability (Chelate Effect).

3. IUPAC Nomenclature Rules:
• Cation is named first in both positively and negatively charged coordination entities.
• Ligands are named in alphabetical order before the central metal name.
• Anionic ligands end in '-ido' (chlorido, cyanido, hydroxido, oxalato), neutral ligands retain special names (aqua for H2O, ammine for NH3, carbonyl for CO, nitrosyl for NO).
• Prefixes di-, tri-, tetra- are used for simple ligands; bis-, tris-, tetrakis- for ligands already containing numerical prefixes (e.g., tris(ethane-1,2-diamine)cobalt(III)).
• If the complex entity is an ANION, the metal name ends in the suffix '-ate' (e.g., Ferrate for Fe, Cobaltate for Co, Platinate for Pt, Cuprate for Cu, Argentate for Ag).
• Metal oxidation state is indicated by Roman numeral in parentheses directly after the metal name.""",
            explanationAdvanced = """Effective Atomic Number (EAN / Sidgwick Rule):
EAN = (Atomic Number Z of Metal) - (Oxidation State) + 2 × (Coordination Number).
Many stable transition metal carbonyls and complexes obey the 18-electron / EAN rule by matching the next noble gas electron count:
• For [Fe(CO)5]: EAN = 26 - 0 + 2(5) = 36 (Krypton).
• For [Co(NH3)6]³⁺: EAN = 27 - 3 + 2(6) = 36 (Krypton).
Complexes obeying the 18-electron rule exhibit marked thermodynamic and kinetic stability against ligand substitution.""",
            analogy = "Think of the metal atom as an octopus holding hands with divers (ligands). A mono-handed diver holds one tentacle (unidentate), while a diver holding two tentacles with both hands forms a locked loop (chelate ring) that is virtually impossible to pull apart.",
            examples = listOf(
                "IUPAC name of [Co(NH3)5(CO3)]Cl: Pentaamminecarbonatocobalt(III) chloride.",
                "IUPAC name of K3[Fe(CN)6]: Potassium hexacyanidoferrate(III)."
            ),
            keyPoints = listOf(
                "Primary valency is ionisable (oxidation state); secondary valency is directional (coordination number).",
                "Ambidentate ligands (NO2⁻/ONO⁻, SCN⁻/NCS⁻) bind through two different donor atoms.",
                "EDTA⁴⁻ is a hexadentate chelating ligand (binds via 2 N and 4 O).",
                "Anionic complex requires metal suffix '-ate' (e.g. hexacyanidoferrate(III)).",
                "Chelate complexes are exceptionally stable due to entropy increase upon ligand substitution."
            ),
            commonMistakes = listOf(
                "Spelling ammine with a single 'm' (ammine has 'mm' for NH3 ligand, whereas organic amine has single 'm').",
                "Forgetting the '-ate' suffix when the coordination sphere is an anion (e.g., writing potassium hexacyanidoiron instead of potassium hexacyanidoferrate)."
            ),
            misconceptions = listOf(
                "Believing that all 3 chlorines in [Co(NH3)4Cl2]Cl precipitate with AgNO3 (only the single counter-ion Cl⁻ outside the bracket precipitates as AgCl)."
            ),
            visualSpec = """{"type":"werners_agcl_table","title":"Werner's Formulations & AgCl Precipitation","rows":[{"formula":"[Co(NH3)6]Cl3","moles_agcl":"3 mol AgCl","ions_in_solution":4},{"formula":"[Co(NH3)5Cl]Cl2","moles_agcl":"2 mol AgCl","ions_in_solution":3},{"formula":"[Co(NH3)4Cl2]Cl","moles_agcl":"1 mol AgCl","ions_in_solution":2},{"formula":"[Co(NH3)3Cl3]","moles_agcl":"0 mol AgCl","ions_in_solution":1}]}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 5 (Coordination Compounds), Section 5.1-5.3, Pages 138-147."
        ),
        ConceptContentEntity(
            id = "cc_chem_coordination_isomerism",
            conceptId = "c_chem_coordination_isomerism",
            version = 1,
            explanationSimple = "Isomers are coordination compounds that have the same chemical formula but different structural arrangements or 3D spatial orientations. Structural isomers differ in which bonds are connected (like switching an ion inside vs outside the coordination sphere). Stereoisomers have the same chemical bonds but differ in 3D geometry (cis/trans and fac/mer geometrical isomers) or form non-superimposable mirror images (optical enantiomers that rotate plane-polarized light).",
            explanationStandard = """1. Structural Isomerism:
• Ionisation Isomerism: Exchange of an ion inside the coordination sphere with an ion outside:
  - [Co(NH3)5SO4]Br (red, gives precipitate with AgNO3) vs [Co(NH3)5Br]SO4 (violet, gives white BaSO4 ppt with BaCl2).
• Linkage Isomerism: Arises when an ambidentate ligand binds through different donor atoms:
  - [Co(NH3)5(NO2)]Cl2 (yellow, nitro isomer, N-bonded) vs [Co(NH3)5(ONO)]Cl2 (red, nitrito isomer, O-bonded).
• Coordination Isomerism: Interchange of ligands between cationic and anionic coordination entities:
  - [Co(NH3)6][Cr(CN)6] vs [Cr(NH3)6][Co(CN)6].
• Solvate / Hydrate Isomerism: Water acts as a ligand or as crystal lattice water of crystallization:
  - [Cr(H2O)6]Cl3 (violet) vs [Cr(H2O)5Cl]Cl2·H2O (grey-green) vs [Cr(H2O)4Cl2]Cl·2H2O (dark green).

2. Stereoisomerism — Geometrical Isomerism:
• In Square Planar Complexes [MA2B2]:
  - cis-[Pt(NH3)2Cl2] (Cisplatin, adjacent identical ligands, anticancer agent) vs trans-[Pt(NH3)2Cl2] (opposite ligands, inactive).
  - Note: Tetrahedral complexes [MA4, MA3B, MA2B2, MABCD] NEVER exhibit geometrical isomerism because all 4 positions are symmetrically adjacent to each other!
• In Octahedral Complexes [MA4B2]:
  - cis-[Co(NH3)4Cl2]⁺ (violet, adjacent Cl⁻) vs trans-[Co(NH3)4Cl2]⁺ (green, opposite Cl⁻).
• In Octahedral Complexes [MA3B3] (Facial & Meridional):
  - Facial (fac) isomer: 3 identical ligands occupy the corners of a single triangular face of the octahedron (e.g., fac-[Co(NH3)3(NO2)3]).
  - Meridional (mer) isomer: 3 identical ligands occupy positions around an equatorial meridian/plane.

3. Stereoisomerism — Optical Isomerism (Chirality):
• Optical isomers (enantiomers) are non-superimposable mirror images that rotate plane-polarized light in opposite directions (dextro '+' and levo '-').
• Common in octahedral complexes containing didentate ligands:
  - [Co(en)3]³⁺: Exists as non-superimposable d- and l-enantiomers.
  - cis-[Co(en)2Cl2]⁺: Chiral, lacks a plane of symmetry, exists as d- and l-enantiomers.
  - trans-[Co(en)2Cl2]⁺: Achiral and optically INACTIVE because it possesses a plane of symmetry (internal plane of reflection).""",
            explanationAdvanced = """Symmetry Elements & Dissymmetry Criterion:
A molecule exhibits optical activity if and only if it lacks an improper rotation axis (S_n), which encompasses a centre of inversion (i = S2) and a plane of symmetry (σ = S1).
In square planar [M(en)2]²⁺, the horizontal molecular plane (σ_h) renders all square planar complexes optically inactive, regardless of chelation.
In octahedral [M(AA)2B2], the cis-isomer belongs to point group C2 (chiral, optically active) while the trans-isomer belongs to D2h (centrosymmetric, optically inactive).""",
            analogy = "Think of cis and trans like sitting next to your best friend on a sofa (cis) versus sitting on opposite ends of a long dining table (trans). Optical isomers are like your left and right shoes: identical in materials and design, but your left shoe will never superimpose cleanly onto your right foot.",
            examples = listOf(
                "Identifying linkage isomerism: The pair [Cr(H2O)5(SCN)]²⁺ and [Cr(H2O)5(NCS)]²⁺ exhibit linkage isomerism because thiocyanate (SCN⁻) can bind through Sulfur or Nitrogen.",
                "Why trans-[Co(en)2Cl2]⁺ is optically inactive: It has a center of inversion and a horizontal plane of symmetry, so its mirror image is perfectly superimposable upon itself."
            ),
            keyPoints = listOf(
                "Linkage isomerism requires ambidentate ligands (NO2⁻, SCN⁻).",
                "Tetrahedral complexes do not show geometrical isomerism.",
                "fac/mer isomerism occurs in octahedral [MA3B3] complexes.",
                "cis-[Co(en)2Cl2]⁺ is optically active (chiral); trans-[Co(en)2Cl2]⁺ is optically inactive (has plane of symmetry).",
                "Cisplatin is cis-[Pt(NH3)2Cl2] and is used in cancer chemotherapy."
            ),
            commonMistakes = listOf(
                "Claiming trans-[Co(en)2Cl2]⁺ is optically active (it is completely inactive due to internal plane of symmetry).",
                "Searching for geometrical isomers in tetrahedral complexes (tetrahedral complexes have no cis/trans positions)."
            ),
            misconceptions = listOf(
                "Thinking that all coordination compounds with 6 ligands are optically active (only complexes lacking an improper axis of symmetry, such as cis-chelated complexes, are optically active)."
            ),
            visualSpec = """{"type":"isomerism_classification_tree","title":"Coordination Isomerism Classification Tree","structural":["Ionisation: [Co(NH3)5SO4]Br vs [Co(NH3)5Br]SO4","Linkage: -NO2 (nitro) vs -ONO (nitrito)","Coordination: [Co(NH3)6][Cr(CN)6]","Hydrate: [Cr(H2O)6]Cl3 vs [Cr(H2O)5Cl]Cl2·H2O"],"stereoisomerism":["Geometrical: cis/trans in MA2B2 and MA4B2; fac/mer in MA3B3","Optical: d- and l-enantiomers in [Co(en)3]³⁺ and cis-[Co(en)2Cl2]⁺"]}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 5 (Coordination Compounds), Section 5.4, Pages 148-154."
        ),
        ConceptContentEntity(
            id = "cc_chem_vbt_cft_bonding",
            conceptId = "c_chem_vbt_cft_bonding",
            version = 1,
            explanationSimple = "Valence Bond Theory (VBT) explains bonding as hybridization of empty metal orbitals with ligand electron pairs, distinguishing between inner-orbital (d²sp³, low-spin) and outer-orbital (sp³d², high-spin) complexes. Crystal Field Theory (CFT) treats ligands as point negative charges that split the degenerate d-orbitals into lower and higher energy sets. Strong field ligands cause large splitting (Δ_o > Pairing energy P), forcing electrons to pair up (low-spin), while weak field ligands cause small splitting (Δ_o < P), keeping electrons unpaired (high-spin).",
            explanationStandard = """1. Valence Bond Theory (VBT):
• Inner Orbital Complexes: Use inner (n-1)d orbitals -> d²sp³ hybridization (Octahedral, low-spin/diamagnetic, e.g., [Co(NH3)6]³⁺, [Fe(CN)6]⁴⁻).
• Outer Orbital Complexes: Use outer nd orbitals -> sp³d² hybridization (Octahedral, high-spin/paramagnetic, e.g., [CoF6]³⁻, [Fe(H2O)6]³⁺).
• 4-Coordinate Geometries:
  - sp³ hybridization -> Tetrahedral (e.g., [NiCl4]²⁻, paramagnetic with 2 unpaired electrons).
  - dsp² hybridization -> Square Planar (e.g., [Ni(CN)4]²⁻, diamagnetic with 0 unpaired electrons).
• Limitations of VBT: Cannot explain the colour/spectra of complexes, cannot distinguish between weak and strong ligands, or quantitatively explain magnetic temperature dependence.

2. Crystal Field Theory (CFT) — Octahedral Splitting (Δ_o):
• In an octahedral field, the 5 degenerate d-orbitals split into two sets:
  - t_2g set (lower energy, stabilized by -0.4 Δ_o): d_xy, d_yz, d_zx (directed between the axes).
  - e_g set (higher energy, destabilized by +0.6 Δ_o): d_x²-y², d_z² (directed along the axes, facing ligand lone pairs directly).
• Spectrochemical Series (Increasing Crystal Field Splitting Δ_o):
  I⁻ < Br⁻ < S²⁻ < Cl⁻ < NO3⁻ < F⁻ < OH⁻ < C2O4²⁻ < H2O < NCS⁻ < EDTA⁴⁻ < NH3 < en < CN⁻ < CO
• Strong Field Ligands (CO, CN⁻, en, NH3): Δ_o > P (Pairing Energy) -> Electrons pair up in t_2g before filling e_g (Low-Spin complexes).
  - Example: d⁶ ion (Co³⁺ in [Co(NH3)6]³⁺) -> t_2g⁶ e_g⁰, CFSE = -2.4 Δ_o + 2P, diamagnetic (0 unpaired e⁻).
• Weak Field Ligands (I⁻, Br⁻, Cl⁻, F⁻, H2O): Δ_o < P -> Electrons singly occupy e_g before pairing in t_2g (High-Spin complexes).
  - Example: d⁶ ion (Co³⁺ in [CoF6]³⁻) -> t_2g⁴ e_g², CFSE = -0.4 Δ_o, paramagnetic (4 unpaired e⁻).

3. Crystal Field Theory — Tetrahedral Splitting (Δ_t):
• In a tetrahedral field, orbital inversion occurs:
  - e set (lower energy, -0.6 Δ_t): d_x²-y², d_z²
  - t_2 set (higher energy, +0.4 Δ_t): d_xy, d_yz, d_zx
• Relationship: Δ_t = (4/9) Δ_o.
• Because Δ_t is always much smaller than pairing energy (Δ_t < P), tetrahedral complexes are ALMOST ALWAYS HIGH-SPIN.""",
            explanationAdvanced = """Jahn-Teller Distortion & Origin of Color:
• Jahn-Teller Theorem: Any non-linear molecule with a degenerate electronic ground state undergoes geometrical distortion to remove the degeneracy and lower its energy.
  - High-spin d⁴ (Cr²⁺), low-spin d⁷ (Co²⁺), and d⁹ (Cu²⁺ in [Cu(H2O)6]²⁺) have an unevenly filled e_g level (e_g³ in Cu²⁺), causing tetragonal elongation (two long axial Cu-O bonds and four short equatorial bonds).
• Origin of Color: When white light strikes a coordination complex, an electron absorbs energy equal to Δ_o and undergoes a d-d transition from t_2g to e_g. The transmitted light gives the observed complementary color (e.g., [Ti(H2O)6]³⁺ with 3d¹ absorbs yellow-green light and appears purple).""",
            analogy = "Think of crystal field splitting like a theater with two ticket prices: ground floor seats (t_2g) and expensive balcony seats (e_g). With weak field ligands, the balcony is cheap (small Δ_o), so people prefer sitting alone on both floors (high spin). With strong field ligands, the balcony ticket is ridiculously expensive (huge Δ_o), so everyone jams together and shares seats on the ground floor (low spin pairing).",
            examples = listOf(
                "Predicting magnetic character: [Fe(CN)6]³⁻: Fe³⁺ is 3d⁵. CN⁻ is strong field (Δ_o > P), configuration is t_2g⁵ e_g⁰ (1 unpaired electron -> paramagnetic with μ = 1.73 BM).",
                "High spin vs low spin: [Fe(H2O)6]³⁺: Fe³⁺ is 3d⁵. H2O is weak field (Δ_o < P), configuration is t_2g³ e_g² (5 unpaired electrons -> paramagnetic with μ = 5.92 BM)."
            ),
            keyPoints = listOf(
                "Octahedral CFT: splits into lower t_2g (-0.4 Δ_o) and higher e_g (+0.6 Δ_o).",
                "Tetrahedral CFT: Δ_t = (4/9) Δ_o (almost always high spin).",
                "Strong field ligands (CN⁻, CO) have Δ_o > P -> Low spin / paired.",
                "Weak field ligands (F⁻, Cl⁻, H2O) have Δ_o < P -> High spin / unpaired.",
                "[Ni(CN)4]²⁻ is square planar (dsp², diamagnetic); [NiCl4]²⁻ is tetrahedral (sp³, paramagnetic)."
            ),
            commonMistakes = listOf(
                "Assuming [Ni(CN)4]²⁻ is tetrahedral (CN⁻ is strong field, forcing d-electrons to pair up into dsp² square planar).",
                "Using 'g' subscript for tetrahedral terms (tetrahedral complexes lack a center of inversion, so they are labeled 'e' and 't_2', NOT 'e_g' and 't_2g')."
            ),
            misconceptions = listOf(
                "Believing that CO is a weak ligand because it is neutral (CO is the strongest field ligand in the entire spectrochemical series due to synergistic back-bonding)."
            ),
            visualSpec = """{"type":"cft_splitting_diagram","title":"Crystal Field Splitting: Octahedral vs Tetrahedral","octahedral":{"lower":"t_2g (d_xy, d_yz, d_zx) [-0.4 Δ_o]","upper":"e_g (d_x2-y2, d_z2) [+0.6 Δ_o]"},"tetrahedral":{"lower":"e (d_x2-y2, d_z2) [-0.6 Δ_t]","upper":"t_2 (d_xy, d_yz, d_zx) [+0.4 Δ_t]","relationship":"Δ_t = (4/9) Δ_o"}}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 5 (Coordination Compounds), Section 5.5, Pages 155-164."
        ),
        ConceptContentEntity(
            id = "cc_chem_coordination_stability_biology",
            conceptId = "c_chem_coordination_stability_biology",
            version = 1,
            explanationSimple = "Coordination complexes play fundamental roles in living organisms, analytical chemistry, and medicine. The stability of a complex depends on the charge density of the metal, basicity of ligands, and chelation (the ring-forming chelate effect). In nature, chlorophyll is a magnesium complex that captures sunlight, hemoglobin is an iron complex that transports oxygen, and vitamin B12 is a cobalt complex essential for nerve function. In medicine, Cisplatin is a potent anti-cancer drug.",
            explanationStandard = """1. Thermodynamic Stability of Coordination Complexes:
• Stepwise (K1, K2, K3, K4) vs Overall Formation Constant (β4):
  β_n = K1 × K2 × ... × K_n
  log β_n = log K1 + log K2 + ... + log K_n
• Factors Affecting Stability:
  - Charge-to-radius ratio of central metal ion (Irving-Williams series for divalent 3d ions: Ba²⁺ < Sr²⁺ < Ca²⁺ < Mg²⁺ < Mn²⁺ < Fe²⁺ < Co²⁺ < Ni²⁺ < Cu²⁺ > Zn²⁺; Cu²⁺ forms the most stable complexes).
  - Basicity of ligand (more basic ligands donate lone pairs more readily).
  - Chelate Effect: Polydentate ligands form stable 5- or 6-membered chelate rings, increasing thermodynamic stability due to positive entropy change (ΔS > 0).

2. Biological Coordination Complexes:
• Chlorophyll: Coordination compound of Magnesium (Mg²⁺), essential for photosynthetic light harvesting in plants.
• Hemoglobin: Coordination complex of Iron (Fe²⁺ in heme protoporphyrin ring), responsible for O2 transport in red blood cells.
• Vitamin B12 (Cyanocobalamin): Coordination complex of Cobalt (Co³⁺), essential for red blood cell maturation and DNA synthesis.
• Carbonic Anhydrase & Carboxypeptidase-A: Zinc (Zn²⁺) metalloenzymes that catalyze respiration and protein digestion.

3. Medicinal & Industrial Applications:
• Cisplatin (cis-[Pt(NH3)2Cl2]): Widely used anti-cancer drug that binds and cross-links cancer cell DNA, inhibiting replication.
• Chelation Therapy:
  - EDTA⁴⁻: Used in the treatment of Lead (Pb²⁺) poisoning (forms soluble non-toxic [Pb(EDTA)]²⁻ excreted in urine).
  - D-Penicillamine & Desferrioxamine B: Used to remove excess copper in Wilson's disease and excess iron in thalassemia.
• Analytical Chemistry: Qualitative detection of Ni²⁺ using Dimethylglyoxime (DMG) in ammoniacal solution, producing a scarlet red chelate precipitate [Ni(DMG)2].""",
            explanationAdvanced = """Metal-Carbonyl Synergistic π-Backbonding:
In homoleptic transition metal carbonyls (e.g., Ni(CO)4, Fe(CO)5, Cr(CO)6):
1. σ-Bond: Lone pair donation from carbon of CO into an empty metal hybrid orbital (M <- C≡O).
2. π-Backbond: Donation of electron density from a filled metal d-orbital into the empty antibonding π* orbital of CO (M -> C≡O).
This Synergistic Effect strengthens the M-C bond while simultaneously weakening and lengthening the C-O triple bond, decreasing the C-O stretching vibrational frequency (ν_CO) in infrared spectroscopy.""",
            analogy = "Chelation therapy is like sending a molecular handcuff (EDTA) into the bloodstream: it snaps tightly around toxic heavy metals like lead and safely carries them out through the kidneys before they can damage internal organs.",
            examples = listOf(
                "Analytical detection of Nickel: Ni²⁺ + 2 DMG + 2 NH4OH -> [Ni(DMG)2] (Rosy red precipitate stabilized by intramolecular hydrogen bonding) + 2 NH4⁺ + 2 H2O.",
                "Overall formation constant calculation: If K1 = 10⁴, K2 = 10³, K3 = 10², K4 = 10¹, overall formation constant β4 = 10⁴ × 10³ × 10² × 10¹ = 10¹⁰ (log β4 = 10)."
            ),
            keyPoints = listOf(
                "Chlorophyll contains Mg; Hemoglobin contains Fe; Vitamin B12 contains Co.",
                "Cisplatin (cis-[Pt(NH3)2Cl2]) is an effective anti-tumor / anti-cancer agent.",
                "EDTA is used in chelation therapy for lead poisoning.",
                "Chelate effect imparts high thermodynamic stability via positive entropy (ΔS > 0).",
                "Metal-carbonyls exhibit synergistic σ-donation and π-backbonding."
            ),
            commonMistakes = listOf(
                "Confusing the metal in chlorophyll (Mg) with the metal in hemoglobin (Fe) or vitamin B12 (Co).",
                "Assuming trans-platin has anticancer activity (only CISPLATIN cis-[Pt(NH3)2Cl2] is clinically active)."
            ),
            misconceptions = listOf(
                "Believing that metal carbonyl bonds are purely electrostatic (they possess strong covalent synergistic σ-donor and π-acceptor backbonding)."
            ),
            visualSpec = """{"type":"bio_complexes_grid","title":"Biological Metal Complexes & Medicinal Applications","complexes":[{"name":"Chlorophyll","metal":"Mg²⁺","function":"Photosynthesis"},{"name":"Hemoglobin","metal":"Fe²⁺","function":"Oxygen transport"},{"name":"Vitamin B12","metal":"Co³⁺","function":"Pernicious anemia prevention"},{"name":"Cisplatin","metal":"Pt²⁺","function":"Cancer chemotherapy"}]}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 5 (Coordination Compounds), Section 5.6-5.7, Pages 165-170."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_werners_theory_ligands",
            statement = "According to Werner's theory, primary valency is ionisable and corresponds to the oxidation state, whereas secondary valency is non-ionisable, directional, and corresponds to the coordination number.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 5, Section 5.1, Page 140",
            category = "LAW"
        ),
        NcertFactEntity(
            conceptId = "c_chem_coordination_isomerism",
            statement = "Tetrahedral complexes do not show geometrical isomerism because the relative positions of the unidentate ligands attached to the central metal atom are the same with respect to each other.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 5, Section 5.4, Page 150",
            category = "EXCEPTION"
        ),
        NcertFactEntity(
            conceptId = "c_chem_coordination_isomerism",
            statement = "cis-[Co(en)2Cl2]⁺ is chiral and optically active (exists as d and l enantiomers), whereas trans-[Co(en)2Cl2]⁺ possesses a plane of symmetry and is optically inactive.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 5, Section 5.4, Page 153",
            category = "HIGH_YIELD_FACT"
        ),
        NcertFactEntity(
            conceptId = "c_chem_vbt_cft_bonding",
            statement = "In an octahedral crystal field, d-orbitals split into a lower energy t_2g set (-0.4 Δ_o) and a higher energy e_g set (+0.6 Δ_o), where Δ_t = (4/9) Δ_o in tetrahedral fields.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 5, Section 5.5, Page 158",
            category = "PROPERTY"
        ),
        NcertFactEntity(
            conceptId = "c_chem_coordination_stability_biology",
            statement = "Chlorophyll is a coordination compound of magnesium, hemoglobin is a coordination compound of iron, vitamin B12 is a coordination compound of cobalt, and cisplatin is cis-[Pt(NH3)2Cl2] used as an anticancer drug.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 5, Section 5.7, Page 168",
            category = "APPLICATION"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        Pair(
            QuestionEntity(
                id = "q_chem_coord_01",
                conceptId = "c_chem_werners_theory_ligands",
                prompt = "When 0.1 mol of CoCl3·5NH3 is treated with excess of AgNO3 solution, how many moles of AgCl precipitate will be formed?",
                explanation = """Step-by-step reasoning:
1. Formulation according to Werner's Coordination Theory:
   • Cobalt(III) exhibits a constant secondary valency (coordination number) of 6.
   • With 5 NH3 molecules available, 1 Chloride ion must enter the coordination sphere to complete CN = 6:
   • Complex formula = [Co(NH3)5Cl]Cl2.
2. Ionisation in aqueous solution:
   • [Co(NH3)5Cl]Cl2(aq) -> [Co(NH3)5Cl]²⁺ + 2 Cl⁻
   • Only the 2 ionisable chloride counter-ions outside the bracket precipitate with Ag⁺ as AgCl.
3. Quantity of AgCl precipitated:
   • 1 mole of complex produces 2 moles of AgCl.
   • Therefore, 0.1 mol of complex produces 0.1 × 2 = 0.2 mol of AgCl precipitate.""",
                difficulty = "Medium",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_coord_01", label = "A", text = "0.1 mol", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_coord_01", label = "B", text = "0.2 mol", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_coord_01", label = "C", text = "0.3 mol", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_coord_01", label = "D", text = "0.0 mol", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_coord_02",
                conceptId = "c_chem_coordination_isomerism",
                prompt = "Which of the following coordination complexes is chiral and exhibits optical isomerism (enantiomerism)?",
                explanation = """Detailed optical activity analysis:
• trans-[Co(en)2Cl2]⁺: Has a horizontal plane of symmetry passing through Co and the 4 equatorial atoms, and a center of inversion. It is achiral and optically inactive.
• [Co(NH3)4Cl2]⁺: Octahedral complex with unidentate ligands only ([MA4B2]), possesses multiple planes of symmetry in both cis and trans forms.
• cis-[Pt(NH3)2Cl2]: Square planar complex, possesses a molecular plane of symmetry (all square planar complexes are achiral).
• cis-[Co(en)2Cl2]⁺: Possesses C2 axis only and lacks an improper axis of symmetry / plane of symmetry (it is dissymmetric/chiral). Hence, it exists as non-superimposable d- and l-enantiomers and is optically active.""",
                difficulty = "Medium",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_coord_02", label = "A", text = "trans-[Co(en)2Cl2]⁺", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_coord_02", label = "B", text = "cis-[Co(en)2Cl2]⁺", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_coord_02", label = "C", text = "trans-[Pt(NH3)2Cl2]", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_coord_02", label = "D", text = "[Co(NH3)4Cl2]⁺", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_coord_03",
                conceptId = "c_chem_vbt_cft_bonding",
                prompt = "According to Crystal Field Theory, what is the electronic configuration and spin-only magnetic moment of [CoF6]³⁻? (Atomic number of Co = 27, F⁻ is a weak field ligand)",
                explanation = """Step-by-step CFT solution:
1. Oxidation state of Cobalt:
   • x + 6(-1) = -3 ===> x = +3 (Co³⁺).
2. Electronic configuration of Co³⁺:
   • Co = [Ar] 3d⁷ 4s²  ===> Co³⁺ = [Ar] 3d⁶.
3. Ligand field strength:
   • Fluoride (F⁻) is a weak field ligand from the spectrochemical series.
   • Splitting energy is less than pairing energy: Δ_o < P (High-Spin complex).
4. Electron distribution:
   • Electrons occupy orbitals singly before pairing: t_2g⁴ e_g².
5. Number of unpaired electrons (n):
   • In t_2g (3 orbitals): 1 paired, 2 unpaired.
   • In e_g (2 orbitals): 2 unpaired.
   • Total unpaired electrons n = 4.
6. Spin-only magnetic moment:
   • μ_s = √(4(4 + 2)) = √24 ≈ 4.90 BM (paramagnetic).""",
                difficulty = "Hard",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_coord_03", label = "A", text = "t_2g⁶ e_g⁰ and μ = 0.0 BM", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_coord_03", label = "B", text = "t_2g⁴ e_g² and μ = 4.90 BM", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_coord_03", label = "C", text = "t_2g⁵ e_g¹ and μ = 2.83 BM", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_coord_03", label = "D", text = "t_2g³ e_g³ and μ = 3.87 BM", isCorrect = false)
            )
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            conceptId = "c_chem_werners_theory_ligands",
            questionId = "q_chem_coord_01",
            examName = "NEET-UG",
            examYear = "2021",
            sourceReference = "NEET-UG 2021 Paper Code P2 Q83 (Werner's Theory AgCl Precipitation)",
            isVerified = true
        ),
        PyqMappingEntity(
            conceptId = "c_chem_coordination_isomerism",
            questionId = "q_chem_coord_02",
            examName = "NEET-UG",
            examYear = "2020",
            sourceReference = "NEET-UG 2020 Phase 1 Q89 (Optical Isomerism in Octahedral Complexes)",
            isVerified = true
        ),
        PyqMappingEntity(
            conceptId = "c_chem_vbt_cft_bonding",
            questionId = "q_chem_coord_03",
            examName = "JEE-Main",
            examYear = "2022",
            sourceReference = "JEE-Main 2022 June 28 Shift 1 (CFT High Spin [CoF6]3- Configuration)",
            isVerified = true
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_werners_theory_ligands",
            title = "30s Summary: Werner's Theory & Nomenclature",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• Primary valency: Ionisable (Oxidation State)\n• Secondary valency: Non-ionisable, directional (Coordination Number)\n• Ambidentate ligands: NO2⁻/ONO⁻, SCN⁻/NCS⁻\n• Chelate effect: Polydentate ligands form stable rings (ΔS > 0)",
            highYieldPoints = listOf(
                "Hexadentate EDTA⁴⁻ binds via 2 N and 4 O atoms.",
                "Metal name ends in '-ate' if coordination sphere is an anion."
            ),
            trapsToAvoid = listOf(
                "Only the chloride ions OUTSIDE square brackets precipitate with aqueous AgNO3."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 140"
        ),
        RevisionCardEntity(
            conceptId = "c_chem_coordination_isomerism",
            title = "30s Summary: Isomerism in Complexes",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• Linkage: Ambidentate ligands (nitro vs nitrito)\n• Ionisation: Exchange of inside vs outside ions\n• Tetrahedral complexes NEVER show geometrical isomerism\n• cis-[Co(en)2Cl2]⁺ is optically active; trans isomer is optically inactive",
            highYieldPoints = listOf(
                "fac/mer isomerism occurs in [MA3B3] octahedral complexes.",
                "Cisplatin (cis-[Pt(NH3)2Cl2]) is an anticancer agent."
            ),
            trapsToAvoid = listOf(
                "trans-[Co(en)2Cl2]⁺ has an internal plane of symmetry and is completely achiral."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 150"
        ),
        RevisionCardEntity(
            conceptId = "c_chem_vbt_cft_bonding",
            title = "30s Summary: VBT vs CFT Splitting",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• Octahedral: Lower t_2g (-0.4Δ_o), Higher e_g (+0.6Δ_o)\n• Tetrahedral: Lower e, Higher t_2 (Δ_t = 4/9 Δ_o, always high-spin)\n• Strong field (CN⁻, CO): Δ_o > P -> Low spin / paired\n• Weak field (F⁻, H2O): Δ_o < P -> High spin / unpaired",
            highYieldPoints = listOf(
                "[Ni(CN)4]²⁻ is dsp² square planar (diamagnetic); [NiCl4]²⁻ is sp³ tetrahedral (paramagnetic).",
                "Chlorophyll has Mg²⁺; Hemoglobin has Fe²⁺; Vitamin B12 has Co³⁺."
            ),
            trapsToAvoid = listOf(
                "Do not use subscript 'g' for tetrahedral crystal field terms."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 158"
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_coordination_isomerism",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XII",
            chapter = "Coordination Compounds",
            section = "5.4",
            page = "Page 150",
            sourceReference = "NCERT Chemistry Class XII, Chapter 5, Section 5.4, Page 150",
            evidenceText = "Geometrical isomerism is very common in coordination compounds with coordination numbers 4 and 6. In square planar complexes of formula [MX2L2]... Tetrahedral complexes do not show geometrical isomerism.",
            confidence = 1.0,
            evidenceStatus = "VERIFIED"
        ),
        SourceEvidenceEntity(
            conceptId = "c_chem_coordination_stability_biology",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XII",
            chapter = "Coordination Compounds",
            section = "5.7",
            page = "Page 168",
            sourceReference = "NCERT Chemistry Class XII, Chapter 5, Section 5.7, Page 168",
            evidenceText = "Chlorophyll is a coordination compound of magnesium, haemoglobin is a coordination compound of iron and vitamin B12 is a coordination compound of cobalt... Cis-platin is used as an anti-cancer agent.",
            confidence = 1.0,
            evidenceStatus = "VERIFIED"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_coordination_isomerism",
            claimText = "Tetrahedral coordination geometry precludes geometrical isomerism because all four ligand positions are mutually adjacent and equivalent.",
            verificationStatus = "SUPPORTED",
            priorityLevel = "P0",
            ncertPageRef = "NCERT Chemistry Class XII, Page 150"
        ),
        ContentClaimEntity(
            conceptId = "c_chem_vbt_cft_bonding",
            claimText = "In octahedral crystal field splitting, strong field ligands enforce low-spin pairing (Δ_o > P) while weak field ligands enforce high-spin distribution (Δ_o < P).",
            verificationStatus = "SUPPORTED",
            priorityLevel = "P0",
            ncertPageRef = "NCERT Chemistry Class XII, Page 158"
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_d_block_trends_properties",
            toConceptId = "c_chem_werners_theory_ligands",
            relationType = "PREREQUISITE",
            note = "Transition metal d-orbitals form the acceptor center for Werner complexation."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_werners_theory_ligands",
            toConceptId = "c_chem_coordination_isomerism",
            relationType = "PREREQUISITE",
            note = "Primary and secondary valency concepts govern geometric and optical ligand arrangements."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_werners_theory_ligands",
            toConceptId = "c_chem_vbt_cft_bonding",
            relationType = "PREREQUISITE",
            note = "Coordination sphere definitions are required before applying crystal field splitting models."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_vbt_cft_bonding",
            toConceptId = "c_chem_coordination_stability_biology",
            relationType = "PREREQUISITE",
            note = "CFSE thermodynamic stabilization explains chelate stability and bio-coordination roles."
        )
    )
}
