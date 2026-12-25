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
 * CHEMISTRY CHAPTER 14 (CLASS XII UNIT 4 / 8): d- AND f-BLOCK ELEMENTS
 * Class XII — NCERT Unit 4 (Rationalised 2024-2026)
 * Exam Relevance: NEET Core + JEE Main Core + JEE Advanced
 * ============================================================================
 */
object ChemistryDfBlockChapterData {

    const val CHAPTER_ID = "chap_chem_df_block"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_d_block_trends_properties",
            chapterId = CHAPTER_ID,
            name = "d-Block Elements: Electronic Configurations & Periodic Trends",
            slug = "d-block-configurations-periodic-trends",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_periodic_trends_radii", "c_chem_electronic_configuration"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_d_block_characteristic_properties",
            chapterId = CHAPTER_ID,
            name = "Magnetic Properties, Coloured Ions, Catalysis & Interstitials",
            slug = "d-block-magnetic-colour-catalysis",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_d_block_trends_properties"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_kmno4_k2cr2o7",
            chapterId = CHAPTER_ID,
            name = "Potassium Permanganate (KMnO4) & Potassium Dichromate (K2Cr2O7)",
            slug = "kmno4-k2cr2o7-structures-redox",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_d_block_trends_properties", "c_chem_oxidation_number_rules"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_lanthanoids_contraction",
            chapterId = CHAPTER_ID,
            name = "Lanthanoids & The Lanthanoid Contraction",
            slug = "lanthanoids-lanthanoid-contraction",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_d_block_trends_properties"),
            orderIndex = 4
        ),
        ConceptEntity(
            id = "c_chem_actinoids_comparison",
            chapterId = CHAPTER_ID,
            name = "Actinoids & Comparative Chemistry with Lanthanoids",
            slug = "actinoids-comparative-chemistry",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_lanthanoids_contraction"),
            orderIndex = 5
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_d_block_trends_properties",
            conceptId = "c_chem_d_block_trends_properties",
            version = 1,
            explanationSimple = "The d-block elements (Groups 3 to 12) are called transition elements because they bridge the electropositive s-block and electronegative p-block. A transition element is formally defined as an element having an incompletely filled d-subshell in its ground state or in any common oxidation state. Zinc, Cadmium, and Mercury have completely filled d¹⁰ configurations in both their ground states and common +2 ions, so they are not strictly transition elements.",
            explanationStandard = """1. Definition & Electronic Configuration:
• General valence configuration: (n - 1)d¹⁻¹⁰ ns¹⁻²
• Anomalous 3d series configurations (extra stability of half-filled and fully filled subshells):
  - Chromium (Z = 24): [Ar] 3d⁵ 4s¹ (instead of 3d⁴ 4s²)
  - Copper (Z = 29): [Ar] 3d¹⁰ 4s¹ (instead of 3d⁹ 4s²)
• Non-transition d-block metals: Zn ([Ar] 3d¹⁰ 4s²), Cd ([Kr] 4d¹⁰ 5s²), Hg ([Hg] 5d¹⁰ 6s²).

2. Variable Oxidation States:
• Transition elements exhibit a wide variety of oxidation states because both (n-1)d and ns electrons participate in chemical bonding due to minimal energy difference between them.
• Minimum oxidation state in 3d series = +2 (except Sc which shows only +3, and Cu which shows +1 and +2).
• Maximum oxidation state in 3d series = +7 (Manganese in KMnO4: 3d⁵ 4s² -> all 7 valence electrons shared).
• Highest known oxidation states in transition elements: +8 exhibited by Osmium (OsO4) and Ruthenium (RuO4) in group 8.

3. Atomic & Ionic Radii Trends:
• Along a series (left to right): Radii initially decrease from Sc to Cr (nuclear charge increases), remain nearly constant from Mn to Ni (shielding by added 3d electrons balances nuclear charge), and increase slightly at Cu and Zn (electron-electron repulsions in fully paired d-orbitals).""",
            explanationAdvanced = """Standard Electrode Potentials (E°(M²⁺/M)) in 3d Series:
The E°(M²⁺/M) values show an irregular trend because of the interplay between Sublimation Enthalpy (Δ_sub H), Ionisation Enthalpies (IE1 + IE2), and Hydration Enthalpy (Δ_hyd H):
• M(s) -> M²⁺(aq) + 2e⁻ : Δ_tot H = Δ_sub H + IE1 + IE2 + Δ_hyd H.
• Copper has a POSITIVE standard reduction potential: E°(Cu²⁺/Cu) = +0.34 V.
  Explanation: The high sum of Δ_sub H and (IE1 + IE2) for Copper is NOT balanced by its hydration enthalpy. Consequently, Cu cannot liberate H2 gas from dilute non-oxidising acids like HCl.
• Mn²⁺ ([Ar] 3d⁵) and Zn²⁺ ([Ar] 3d¹⁰) have abnormally negative E° values due to the extra thermodynamic stability of half-filled and completely filled d-subshells in their divalent ions.""",
            analogy = "Imagine transition elements as workers with two tool belts: a small front pocket (4s) and a large inner backpack (3d). Because both belts are easily reachable at similar energy, workers can pull out 2, 3, 4, or up to 7 tools at once to form bonds, unlike s-block elements that only have one tool.",
            examples = listOf(
                "Why Zn is not a transition element: Zn atom has [Ar] 3d¹⁰ 4s² (full d) and Zn²⁺ has [Ar] 3d¹⁰ (full d). Lacking an incomplete d-subshell, it behaves as a typical main-group-like metal.",
                "Why Copper cannot liberate H2 from HCl: E°(Cu²⁺/Cu) is positive (+0.34 V), so Cu cannot reduce H⁺ (E° = 0.00 V) to H2."
            ),
            keyPoints = listOf(
                "Transition metal: partially filled (n-1)d subshell in atomic or common ionic state.",
                "Zn, Cd, Hg are not transition elements (d¹⁰ in elemental and +2 ionic state).",
                "Cr is [Ar]3d⁵4s¹ and Cu is [Ar]3d¹⁰4s¹.",
                "Highest oxidation state in 3d series is +7 (Mn); in all d-block is +8 (OsO4, RuO4).",
                "Cu is the only 3d metal with positive standard reduction potential E°(M²⁺/M) = +0.34 V."
            ),
            commonMistakes = listOf(
                "Classifying Zinc as a transition metal in strict IUPAC nomenclature.",
                "Assuming copper can react with dilute HCl to produce hydrogen gas."
            ),
            misconceptions = listOf(
                "Believing that transition metals have smoothly decreasing atomic radii across the entire period (radii flatten in the middle and expand at the end due to d-electron shielding and repulsion)."
            ),
            visualSpec = """{"type":"d_block_properties_chart","title":"3d Series Oxidation States & E°(M²⁺/M)","elements":[{"symbol":"Sc","states":["+3"],"E0":"-2.08V"},{"symbol":"Ti","states":["+2","+3","+4"],"E0":"-1.63V"},{"symbol":"Cr","states":["+2","+3","+6"],"E0":"-0.90V"},{"symbol":"Mn","states":["+2","+3","+4","+6","+7"],"E0":"-1.18V"},{"symbol":"Cu","states":["+1","+2"],"E0":"+0.34V"},{"symbol":"Zn","states":["+2"],"E0":"-0.76V"}]}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 4 (The d- and f-Block Elements), Section 4.1-4.2, Pages 100-112."
        ),
        ConceptContentEntity(
            id = "cc_chem_d_block_characteristic_properties",
            conceptId = "c_chem_d_block_characteristic_properties",
            version = 1,
            explanationSimple = "Transition metals exhibit striking characteristic properties: they form intensely coloured solutions due to d-d electron transitions, are magnetic due to unpaired electrons, act as industrial catalysts (like Iron in the Haber process), easily form alloys (like brass and bronze), and absorb small non-metal atoms (H, C, N) into their crystal lattices to form hard interstitial compounds.",
            explanationStandard = """1. Magnetic Properties:
• Paramagnetism arises from the presence of unpaired electrons; diamagnetism arises when all electrons are paired.
• Spin-Only Magnetic Moment (μ_s):
  μ_s = √(n(n + 2)) Bohr Magnetons (BM)
  where n is the number of unpaired electrons (1 BM = e·h / (4π m_e) = 9.27 × 10⁻²⁴ J·T⁻¹).
  - n = 1 -> μ = √3 = 1.73 BM (e.g., Ti³⁺ 3d¹, Cu²⁺ 3d⁹)
  - n = 2 -> μ = √8 = 2.83 BM (e.g., V³⁺ 3d², Ni²⁺ 3d⁸)
  - n = 3 -> μ = √15 = 3.87 BM (e.g., Cr³⁺ 3d³, Co²⁺ 3d⁷)
  - n = 4 -> μ = √24 = 4.90 BM (e.g., Fe²⁺ 3d⁶, Cr²⁺ 3d⁴)
  - n = 5 -> μ = √35 = 5.92 BM (e.g., Mn²⁺ 3d⁵, Fe³⁺ 3d⁵)

2. Formation of Coloured Ions:
• When degenerate d-orbitals split into different energy levels in the presence of ligands/water, an electron absorbs visible light photon and jumps from a lower d-orbital to a higher d-orbital (d-d transition).
• Transmitted light is complementary to the absorbed light.
• Species with d⁰ (e.g., Sc³⁺, Ti⁴⁺) or d¹⁰ (e.g., Zn²⁺, Cu⁺) configurations are completely colourless because d-d transitions are impossible.

3. Catalytic Properties:
• Transition metals act as excellent catalysts because of their variable oxidation states, ability to form intermediate coordination complexes, and large surface area for chemisorption.
• Examples: Finely divided Fe (Haber process for NH3), V2O5 (Contact process for H2SO4), Ni (hydrogenation of oils), TiCl4 + Al(C2H5)3 (Ziegler-Natta catalyst for polymerizing ethene).

4. Interstitial Compounds:
• Formed when small non-metal atoms like H, C, B, or N are trapped inside the interstitial voids of transition metal crystal lattices (e.g., TiC, Fe3H, VN).
• Characteristics: Very high melting points (higher than pure metals), extremely hard (some borides approach diamond hardness), retain metallic electrical conductivity, chemically inert.""",
            explanationAdvanced = """Charge-Transfer Spectra vs d-d Transitions:
Ions like MnO4⁻ (Mn in +7, 3d⁰) and Cr2O7²⁻ (Cr in +6, 3d⁰) are intensely coloured (deep purple and bright orange) despite having zero d-electrons.
Their intense color arises from Ligand-to-Metal Charge Transfer (LMCT), where an electron is photo-promoted from oxygen lone-pair molecular orbitals (pπ) to empty metal d-orbitals.
Charge-transfer transitions are Laporte-allowed (Δl = ±1), producing molar extinction coefficients (ε ~ 10⁴ L·mol⁻¹·cm⁻¹) hundreds of times stronger than Laporte-forbidden d-d transitions (ε ~ 10-100).""",
            analogy = "Think of interstitial compounds like filling the spaces between stacked bowling balls with small sand grains and pebbles: the balls can no longer slide past each other, making the entire structure vastly harder and more rigid.",
            examples = listOf(
                "Calculating magnetic moment of Fe²⁺ (Z=26): Fe²⁺ is [Ar] 3d⁶. With 4 unpaired electrons (n = 4), μ = √(4 × 6) = √24 = 4.90 BM.",
                "Why Ti⁴⁺ is colourless while Ti³⁺ is purple: Ti⁴⁺ is 3d⁰ (no d-electron to undergo d-d transition), while Ti³⁺ is 3d¹ (undergoes d-d excitation absorbing yellow-green light and transmitting purple)."
            ),
            keyPoints = listOf(
                "Spin-only magnetic moment μ = √(n(n+2)) BM.",
                "Colour in transition ions is due to d-d transitions (requires partially filled d-orbital, 1 to 9 electrons).",
                "Sc³⁺ (3d⁰) and Zn²⁺ (3d¹⁰) are colourless.",
                "MnO4⁻ and Cr2O7²⁻ are coloured due to Ligand-to-Metal Charge Transfer (LMCT).",
                "Interstitial compounds are very hard, have high melting points, and retain metallic conductivity."
            ),
            commonMistakes = listOf(
                "Assuming MnO4⁻ color is due to d-d transitions (Mn is 3d⁰; color is strictly LMCT charge transfer).",
                "Calculating spin-only magnetic moment using total electrons instead of UNPAIRED electrons n."
            ),
            misconceptions = listOf(
                "Believing interstitial compounds are non-stoichiometric ionic salts (they are non-stoichiometric metallic lattices with trapped covalent/neutral atoms)."
            ),
            visualSpec = """{"type":"transition_properties_visual","title":"d-d Transition vs Interstitial Lattice","d_d_mechanism":"Absorption of hν -> t_2g to e_g promotion -> Complementary colour observed","interstitial_lattice":"Small H/C/N atoms in metal octahedral/tetrahedral voids -> High hardness & metallic conductivity"}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 4 (The d- and f-Block Elements), Section 4.3, Pages 113-118."
        ),
        ConceptContentEntity(
            id = "cc_chem_kmno4_k2cr2o7",
            conceptId = "c_chem_kmno4_k2cr2o7",
            version = 1,
            explanationSimple = "Potassium Permanganate (KMnO4) and Potassium Dichromate (K2Cr2O7) are two vital industrial oxidizing agents. KMnO4 is dark purple and is prepared from pyrolusite ore (MnO2). In acidic solution, permanganate reduces to colourless Mn²⁺, serving as its own indicator in titrations. K2Cr2O7 is bright orange and interconverts reversibly to yellow chromate (CrO4²⁻) depending on pH.",
            explanationStandard = """1. Potassium Dichromate (K2Cr2O7):
• Preparation: From Chromite ore (FeCr2O4)
  1) 4 FeCr2O4 + 8 Na2CO3 + 7 O2 -> 8 Na2CrO4 (yellow) + 2 Fe2O3 + 8 CO2
  2) 2 Na2CrO4 + 2 H⁺ -> Na2Cr2O7 (orange) + 2 Na⁺ + H2O
  3) Na2Cr2O7 + 2 KCl -> K2Cr2O7 (less soluble orange crystals) + 2 NaCl.
• Chromate-Dichromate pH Equilibrium:
  2 CrO4²⁻ (yellow) + 2 H⁺ ⇌ Cr2O7²⁻ (orange) + H2O
  (In acid pH < 7: orange Cr2O7²⁻ dominates; in alkali pH > 7: yellow CrO4²⁻ dominates).
• Structure: Dichromate ion (Cr2O7²⁻) consists of two tetrahedra sharing one oxygen corner. Cr-O-Cr bond angle is 126°, with 6 equivalent terminal Cr-O bonds (163 pm).
• Oxidising Action in Acid Medium (E° = +1.33 V):
  Cr2O7²⁻ + 14 H⁺ + 6 e⁻ -> 2 Cr³⁺ (green) + 7 H2O
  - Oxidises I⁻ to I2; Fe²⁺ to Fe³⁺; H2S to S; Sn²⁺ to Sn⁴⁺; SO3²⁻ to SO4²⁻.

2. Potassium Permanganate (KMnO4):
• Preparation: From Pyrolusite ore (MnO2)
  1) 2 MnO2 + 4 KOH + O2 -> 2 K2MnO4 (dark green potassium manganate) + 2 H2O
  2) 3 MnO4²⁻ + 4 H⁺ -> 2 MnO4⁻ (purple permanganate) + MnO2 + 2 H2O (disproportionation in acid).
• Structures:
  - Manganate (MnO4²⁻): Tetrahedral, green, paramagnetic (1 unpaired electron, 3d¹).
  - Permanganate (MnO4⁻): Tetrahedral, purple, diamagnetic (3d⁰, colour due to LMCT).
• Oxidising Action:
  - In Acid Medium (E° = +1.51 V, n = 5 e⁻): MnO4⁻ + 8 H⁺ + 5 e⁻ -> Mn²⁺ + 4 H2O (Fe²⁺ -> Fe³⁺, C2O4²⁻ -> CO2, I⁻ -> I2, NO2⁻ -> NO3⁻).
  - In Neutral / Faintly Alkaline Medium (Baeyer's Reagent, n = 3 e⁻): MnO4⁻ + 2 H2O + 3 e⁻ -> MnO2 + 4 OH⁻ (I⁻ is oxidised to IO3⁻ Iodate!).
  - In Strongly Alkaline Medium (n = 1 e⁻): MnO4⁻ + e⁻ -> MnO4²⁻.""",
            explanationAdvanced = """Self-Indicator Action & Oxalate Redox Kinetics:
In redox titrations of Mohr's salt (FeSO4·(NH4)2SO4·6H2O) or Oxalic acid (H2C2O4) against KMnO4 in dilute H2SO4:
• No external indicator is needed because the slightest excess drop of MnO4⁻ imparts a persistent faint pink colour (self-indicator).
• Note: Dilute HCl CANNOT be used to acidify KMnO4 because KMnO4 oxidises Cl⁻ to hazardous Cl2 gas. Concentrated HNO3 cannot be used because it is an oxidising acid itself. Only dilute H2SO4 is suitable.
• Autocatalysis: In the titration of oxalic acid at 60 °C, the initial decolorization is slow, but accelerates dramatically as produced Mn²⁺ ions act as an autocatalyst.""",
            analogy = "Think of the chromate-dichromate balance as a color-changing mood ring: dip it in lemon juice (acidic H⁺) and it turns fiery orange (Cr2O7²⁻); dip it in soap water (alkaline OH⁻) and it snaps right back to bright yellow (CrO4²⁻).",
            examples = listOf(
                "Acidic KMnO4 oxidising oxalic acid: 2 MnO4⁻ + 5 C2O4²⁻ + 16 H⁺ -> 2 Mn²⁺ + 10 CO2 + 8 H2O (equivalent weight of KMnO4 in acid = Molar Mass / 5 = 158 / 5 = 31.6 g/eq).",
                "Alkaline KMnO4 oxidising iodide: 2 MnO4⁻ + H2O + I⁻ -> 2 MnO2 + 2 OH⁻ + IO3⁻ (iodide is oxidised to iodate IO3⁻, NOT to I2!)."
            ),
            keyPoints = listOf(
                "Cr2O7²⁻ has Cr-O-Cr bridge angle of 126° with 6 equivalent terminal Cr-O bonds.",
                "Yellow CrO4²⁻ turns orange Cr2O7²⁻ in acid; reverses in alkali.",
                "MnO4⁻ in acid: n-factor = 5 (MnO4⁻ -> Mn²⁺, E° = 1.51 V).",
                "MnO4⁻ in neutral/alkaline: n-factor = 3 (MnO4⁻ -> MnO2; oxidises I⁻ to IO3⁻).",
                "KMnO4 titrations must be acidified with dilute H2SO4 only, NEVER with HCl or HNO3."
            ),
            commonMistakes = listOf(
                "Using dilute HCl to acidify KMnO4 titrations (KMnO4 oxidises Cl⁻ to Cl2, invalidating the titration).",
                "Predicting that alkaline KMnO4 oxidises I⁻ to I2 (it oxidises I⁻ all the way to iodate IO3⁻)."
            ),
            misconceptions = listOf(
                "Thinking MnO4²⁻ and MnO4⁻ have the same magnetic property (manganate MnO4²⁻ is paramagnetic with 1 unpaired electron; permanganate MnO4⁻ is diamagnetic)."
            ),
            visualSpec = """{"type":"redox_reagents_comparison","title":"KMnO4 vs K2Cr2O7 Redox Pathways","KMnO4":{"acid":"MnO4⁻ + 8H⁺ + 5e⁻ -> Mn²⁺ + 4H2O (n=5)","alkaline":"MnO4⁻ + 2H2O + 3e⁻ -> MnO2 + 4OH⁻ (I⁻ to IO3⁻)"},"K2Cr2O7":{"acid":"Cr2O7²⁻ + 14H⁺ + 6e⁻ -> 2Cr³⁺ + 7H2O (n=6)","pH_shift":"2CrO4²⁻ (Yellow) + 2H⁺ ⇌ Cr2O7²⁻ (Orange) + H2O"}}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 4 (The d- and f-Block Elements), Section 4.4, Pages 119-124."
        ),
        ConceptContentEntity(
            id = "cc_chem_lanthanoids_contraction",
            conceptId = "c_chem_lanthanoids_contraction",
            version = 1,
            explanationSimple = "The lanthanoids (Cerium Z=58 to Lutetium Z=71) fill the inner 4f subshell. Because 4f electrons have diffused, poorly shielding shapes, the growing nuclear charge pulls outer electrons inward. This results in a continuous shrinking of atomic and ionic radii across the series known as the Lanthanoid Contraction. As a major consequence, 4d and 5d transition elements in the same vertical group (like Zirconium and Hafnium) have virtually identical sizes and chemical properties.",
            explanationStandard = """1. Electronic Configuration & Oxidation States:
• General configuration: [Xe] 4f¹⁻¹⁴ 5d⁰⁻¹ 6s²
• Lanthanum (La, Z=57): [Xe] 5d¹ 6s² (d-block prototype)
• Cerium (Ce, Z=58): [Xe] 4f¹ 5d¹ 6s²; Lutetium (Lu, Z=71): [Xe] 4f¹⁴ 5d¹ 6s²
• Predominant Oxidation State: +3 (most stable for all lanthanoids in aqueous solutions and solid states).
• Exceptional Oxidation States:
  - Ce⁴⁺: [Xe] 4f⁰ (noble gas configuration, powerful oxidising agent reverting to stable Ce³⁺).
  - Eu²⁺: [Xe] 4f⁷ (half-filled 4f stability, strong reducing agent reverting to Eu³⁺).
  - Yb²⁺: [Xe] 4f¹⁴ (completely filled 4f stability, reducing agent).
  - Tb⁴⁺: [Xe] 4f⁷ (half-filled 4f stability).

2. Cause of Lanthanoid Contraction:
• Across the 4f series, each added electron enters the inner (n-2)f subshell while nuclear charge increases by +1 unit per element.
• The 4f orbitals have highly dispersed shapes and provide very POOR shielding to the outer electrons against nuclear pull.
• Consequently, effective nuclear charge (Z_eff) increases steadily, causing a progressive decrease in atomic and tripositive ionic radii (M³⁺ shrinks smoothly from La³⁺ = 106 pm to Lu³⁺ = 86 pm).

3. Consequences of Lanthanoid Contraction:
• Similarity of 4d and 5d Transition Series Radii: Due to the 14 intervening lanthanoid elements, the expected size expansion from 4d to 5d is canceled out.
  - Zr (4d, r = 160 pm) ≈ Hf (5d, r = 159 pm)
  - Nb (4d, r = 146 pm) ≈ Ta (5d, r = 146 pm)
  - Mo (4d, r = 139 pm) ≈ W (5d, r = 139 pm)
  Zr and Hf occur together in nature and are extremely difficult to separate.
• Difficult Separation of Lanthanoids: Because all Ln³⁺ have identical charge (+3) and nearly identical radii, their chemical properties are virtually indistinguishable. Separation relies on ion-exchange chromatography based on tiny differences in complex stability.
• Basic Strength of Hydroxides: As ionic radius decreases from La³⁺ to Lu³⁺, covalent character of M-OH bond increases (Fajans' rules).
  - La(OH)3 is the MOST basic.
  - Lu(OH)3 is the LEAST basic (most covalent).
• Mischmetall: An alloy containing ~95% lanthanoid metals (primarily Ce ~40%, La ~44%), ~5% iron, and traces of S, C, Ca, Al, used to produce cigarette lighter flints and tracer bullets.""",
            explanationAdvanced = """Relativistic Contraction & Crystal Field Shielding in 4f Orbitals:
The 4f electrons are buried deep within the core (shielded by 5s² and 5p⁶ shells) and do not extend far from the nucleus.
Consequently, crystal field splitting of 4f orbitals is negligible (~100 cm⁻¹ compared to ~20,000 cm⁻¹ in 3d metals).
Their absorption bands in the UV-visible region are extremely sharp and line-like (f-f transitions), unaffected by the chemical environment, and useful for solid-state laser crystals (e.g., Nd:YAG laser).""",
            analogy = "Imagine a teacher (nucleus) trying to watch students in the back row (outer 6s electrons). If the middle row (4f) is filled with tiny, skinny students who fail to block the view (poor shielding), the teacher's commanding eye pulls the back row students much closer to the front desk.",
            examples = listOf(
                "Why Zr and Hf have identical radii: The 14 lanthanoids sitting between Zr (4d) and Hf (5d) exert lanthanoid contraction, shrinking Hf's radius from an expected ~175 pm down to 159 pm, nearly identical to Zr (160 pm).",
                "Comparing basic character: La(OH)3 is more basic than Lu(OH)3 because larger La³⁺ has lower polarizing power, making its hydroxide more ionic and easier to dissociate into OH⁻."
            ),
            keyPoints = listOf(
                "Lanthanoid contraction is caused by poor shielding of 4f electrons.",
                "Common oxidation state is +3; Ce⁴⁺ is an oxidant (4f⁰), Eu²⁺ is a reductant (4f⁷).",
                "Zr (160 pm) and Hf (159 pm) have nearly identical atomic radii.",
                "Basic strength of hydroxides decreases: La(OH)3 (most basic) > Lu(OH)3 (least basic).",
                "Mischmetall is an alloy of ~95% lanthanoid metals and ~5% iron."
            ),
            commonMistakes = listOf(
                "Thinking Eu²⁺ is an oxidising agent (Eu²⁺ has 4f⁷ and wants to be oxidised to the more stable Ln³⁺ state, making it a strong REDUCING agent).",
                "Claiming Lu(OH)3 is the most basic (La(OH)3 is the most basic; basicity decreases across the series)."
            ),
            misconceptions = listOf(
                "Believing that 4f electrons participate strongly in covalent bonding (4f electrons are deeply buried core electrons with negligible ligand overlap)."
            ),
            visualSpec = """{"type":"lanthanoid_contraction_curves","title":"Lanthanoid Contraction & Consequences","curves":[{"label":"M³⁺ Ionic Radii","trend":"Smooth decrease from La³⁺ (106 pm) to Lu³⁺ (86 pm)"},{"label":"Basicity of Ln(OH)3","trend":"Decreases from La(OH)3 (most basic) to Lu(OH)3 (least basic)"}],"pair_radii":{"Zr":"160 pm","Hf":"159 pm"}}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 4 (The d- and f-Block Elements), Section 4.5, Pages 125-129."
        ),
        ConceptContentEntity(
            id = "cc_chem_actinoids_comparison",
            conceptId = "c_chem_actinoids_comparison",
            version = 1,
            explanationSimple = "The actinoids (Actinium Z=89 / Thorium Z=90 to Lawrencium Z=103) fill the 5f subshell and are all radioactive elements. Unlike lanthanoids which stay mostly at +3, actinoids show a wide range of oxidation states (up to +7 in Neptunium and Plutonium) because 5f, 6d, and 7s energy levels are very close to each other. The actinoid contraction is even more pronounced than the lanthanoid contraction due to poorer shielding by 5f electrons.",
            explanationStandard = """1. General Characteristics of Actinoids:
• General electronic configuration: [Rn] 5f¹⁻¹⁴ 6d⁰⁻¹ 7s²
• All actinoids are radioactive; elements beyond Uranium (Z > 92) are man-made synthetic elements called transuranic elements.

2. Oxidation States Comparison:
• Lanthanoids show a predominant +3 state with only few +2 and +4 states.
• Actinoids exhibit a much greater range of oxidation states (+3, +4, +5, +6, +7):
  - Uranium (U): +3, +4, +5, +6 (e.g., UO2²⁺ uranyl ion)
  - Neptunium (Np) and Plutonium (Pu): +3, +4, +5, +6, +7
• Reason: The energy gap between 5f, 6d, and 7s subshells is extremely small, allowing all these orbitals to participate in bonding.

3. Actinoid Contraction:
• The steady decrease in the size of actinoid atoms and M³⁺/M⁴⁺ ions across the series is called Actinoid Contraction.
• Actinoid contraction is GREATER from element to element than lanthanoid contraction because 5f orbitals have poorer shielding efficacy than 4f orbitals.

4. Comparison Summary (Lanthanoids vs Actinoids):
• Binding energy of 4f > 5f (5f electrons are less firmly held).
• Lanthanoid compounds are less basic than actinoid compounds.
• Lanthanoids have lesser tendency to form complexes; actinoids form complexes readily with ligands due to higher charge density and accessible 5f orbitals.
• Most lanthanoid ions are coloured; actinoid ions are also coloured (e.g., U³⁺ red, U⁴⁺ green, UO2²⁺ yellow).""",
            explanationAdvanced = """Magnetic & Spectral Differences of 5f vs 4f Electrons:
Magnetic susceptibilities of actinoids are significantly more complex than those of lanthanoids.
Because 5f electrons extend spatially further out from the nucleus than 4f electrons, they interact strongly with ligand fields.
Consequently, spin-orbit coupling is comparable to crystal field splitting, quenching orbital angular momentum and invalidating simple Hund's rule spin-only formulas.""",
            analogy = "If 4f electrons are like children sitting behind soundproof glass in an inner office, 5f electrons are like children sitting near an open window: they interact much more readily with passersby on the street (ligands) and can easily join the game outside (multiple oxidation states).",
            examples = listOf(
                "Why actinoids exhibit +7 oxidation states: Np and Pu can mobilize electrons from 5f, 6d, and 7s levels simultaneously because the energy levels are nearly degenerate.",
                "Why actinoid contraction is larger: 5f electrons have a broader spatial distribution with more nodes, resulting in worse screening of nuclear charge than 4f electrons."
            ),
            keyPoints = listOf(
                "All actinoids are radioactive; transuranics are synthetic (Z > 92).",
                "Actinoids show wide oxidation states (+3 to +7 in Np, Pu) due to comparable 5f, 6d, 7s energies.",
                "Actinoid contraction is greater than lanthanoid contraction due to poorer 5f shielding.",
                "Actinoids have higher complex-forming tendency than lanthanoids."
            ),
            commonMistakes = listOf(
                "Stating that lanthanoids show up to +7 oxidation state (only actinoids like Np, Pu reach +7).",
                "Assuming 4f shielding is poorer than 5f shielding (5f shielding is POORER than 4f)."
            ),
            misconceptions = listOf(
                "Thinking that only Uranium is radioactive among actinoids (every single actinoid element from Ac to Lr is radioactive)."
            ),
            visualSpec = """{"type":"f_block_comparison_table","title":"Lanthanoids vs Actinoids Comparison","columns":["Feature","Lanthanoids (4f)","Actinoids (5f)"],"rows":[{"Feature":"Oxidation States","Lanthanoids":"Mainly +3 (few +2, +4)","Actinoids":"Wide range (+3, +4, +5, +6, +7)"},{"Feature":"Contraction","Lanthanoids":"Lanthanoid Contraction","Actinoids":"Greater Actinoid Contraction"},{"Feature":"Radioactivity","Lanthanoids":"Only Promethium (Pm)","Actinoids":"ALL are radioactive"},{"Feature":"Complex Formation","Lanthanoids":"Lesser tendency","Actinoids":"Higher tendency"}]}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 4 (The d- and f-Block Elements), Section 4.6, Pages 130-133."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_d_block_trends_properties",
            statement = "Zinc, Cadmium, and Mercury are not regarded as transition elements because they have completely filled d¹⁰ configurations in their ground state as well as in their common +2 oxidation states.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 4, Section 4.1, Page 102",
            category = "EXCEPTION"
        ),
        NcertFactEntity(
            conceptId = "c_chem_d_block_characteristic_properties",
            statement = "The intense purple colour of KMnO4 and bright orange colour of K2Cr2O7 are due to Ligand-to-Metal Charge Transfer (LMCT) and not d-d transitions, as both Mn(VII) and Cr(VI) have 3d⁰ electronic configurations.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 4, Section 4.3, Page 116",
            category = "HIGH_YIELD_FACT"
        ),
        NcertFactEntity(
            conceptId = "c_chem_kmno4_k2cr2o7",
            statement = "In acidic solution, chromate and dichromate exist in dynamic pH-dependent equilibrium: 2 CrO4²⁻ (yellow) + 2 H⁺ ⇌ Cr2O7²⁻ (orange) + H2O.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 4, Section 4.4, Page 120",
            category = "PROPERTY"
        ),
        NcertFactEntity(
            conceptId = "c_chem_lanthanoids_contraction",
            statement = "Due to the lanthanoid contraction, the atomic radii of Zirconium (Zr = 160 pm) and Hafnium (Hf = 159 pm) are virtually identical, making their chemical separation extremely difficult.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 4, Section 4.5, Page 127",
            category = "FACT"
        ),
        NcertFactEntity(
            conceptId = "c_chem_lanthanoids_contraction",
            statement = "Among the lanthanoid hydroxides, La(OH)3 is the most basic while Lu(OH)3 is the least basic because ionic size decreases and covalent character increases from La³⁺ to Lu³⁺.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 4, Section 4.5, Page 128",
            category = "FACT"
        ),
        NcertFactEntity(
            conceptId = "c_chem_actinoids_comparison",
            statement = "Actinoids exhibit a much wider range of oxidation states (+3 to +7 in Np and Pu) than lanthanoids because 5f, 6d, and 7s energy levels are of comparable energies.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 4, Section 4.6, Page 131",
            category = "STRUCTURE"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        Pair(
            QuestionEntity(
                id = "q_chem_df_01",
                conceptId = "c_chem_d_block_characteristic_properties",
                prompt = "What is the calculated spin-only magnetic moment (μ_s) of a divalent transition metal ion M²⁺ with atomic number Z = 25?",
                explanation = """Step-by-step calculation:
1. Atomic number Z = 25 is Manganese (Mn).
2. Ground state electronic configuration: Mn = [Ar] 3d⁵ 4s².
3. Divalent ion Mn²⁺ configuration: Mn²⁺ = [Ar] 3d⁵.
4. In 3d⁵, according to Hund's rule, there are 5 unpaired electrons (n = 5).
5. Spin-only magnetic moment formula:
   • μ_s = √(n(n + 2)) BM
   • μ_s = √(5(5 + 2)) = √(5 × 7) = √35 ≈ 5.92 BM.""",
                difficulty = "Easy",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_df_01", label = "A", text = "3.87 BM", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_df_01", label = "B", text = "4.90 BM", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_df_01", label = "C", text = "5.92 BM", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_df_01", label = "D", text = "6.92 BM", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_df_02",
                conceptId = "c_chem_kmno4_k2cr2o7",
                prompt = "When potassium permanganate (KMnO4) reacts with potassium iodide (KI) in faintly alkaline or neutral medium (Baeyer's reagent), iodide ion is oxidised to:",
                explanation = """According to NCERT Class XII Chemistry:
• In acidic medium, KMnO4 oxidises iodide (I⁻) to iodine (I2):
  2 MnO4⁻ + 10 I⁻ + 16 H⁺ -> 2 Mn²⁺ + 5 I2 + 8 H2O
• In neutral or faintly alkaline medium, KMnO4 is reduced to MnO2 and oxidises iodide (I⁻) completely to Iodate ion (IO3⁻):
  2 MnO4⁻ + H2O + I⁻ -> 2 MnO2 + 2 OH⁻ + IO3⁻.""",
                difficulty = "Medium",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_df_02", label = "A", text = "I2", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_df_02", label = "B", text = "IO3⁻", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_df_02", label = "C", text = "IO4⁻", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_df_02", label = "D", text = "I3⁻", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_df_03",
                conceptId = "c_chem_lanthanoids_contraction",
                prompt = "Which pair of elements has almost identical atomic radii due to the consequence of lanthanoid contraction?",
                explanation = """Due to the filling of 4f subshell before the 5d series (lanthanoids Ce to Lu), the steady accumulation of nuclear charge with poor 4f shielding shrinks the 5d transition elements.
As a result:
• Zirconium (Zr, 4d series, radius = 160 pm) and Hafnium (Hf, 5d series, radius = 159 pm) have virtually identical radii.
• Similarly, Nb ≈ Ta and Mo ≈ W.""",
                difficulty = "Easy",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_df_03", label = "A", text = "Ti and Zr", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_df_03", label = "B", text = "Zr and Hf", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_df_03", label = "C", text = "Fe and Ni", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_df_03", label = "D", text = "Sc and La", isCorrect = false)
            )
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            conceptId = "c_chem_d_block_characteristic_properties",
            questionId = "q_chem_df_01",
            examName = "NEET-UG",
            examYear = "2020",
            sourceReference = "NEET-UG 2020 Phase 1 Q86 (Spin-Only Magnetic Moment of 3d Ion)",
            isVerified = true
        ),
        PyqMappingEntity(
            conceptId = "c_chem_kmno4_k2cr2o7",
            questionId = "q_chem_df_02",
            examName = "NEET-UG",
            examYear = "2021",
            sourceReference = "NEET-UG 2021 Paper Code N2 Q78 (KMnO4 Oxidation of Iodide in Alkaline Medium)",
            isVerified = true
        ),
        PyqMappingEntity(
            conceptId = "c_chem_lanthanoids_contraction",
            questionId = "q_chem_df_03",
            examName = "NEET-UG",
            examYear = "2022",
            sourceReference = "NEET-UG 2022 Phase 1 Q64 (Zr-Hf Lanthanoid Contraction Pair)",
            isVerified = true
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_d_block_trends_properties",
            title = "30s Summary: d-Block Trends & Anomalies",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• (n-1)d¹⁻¹⁰ ns¹⁻²; Cr is 3d⁵4s¹, Cu is 3d¹⁰4s¹\n• Zn, Cd, Hg are NOT transition metals (d¹⁰ in elemental & +2 ions)\n• Highest 3d O.S. is +7 (Mn in KMnO4); overall is +8 (OsO4, RuO4)\n• Cu has positive reduction potential E°(Cu²⁺/Cu) = +0.34 V",
            highYieldPoints = listOf(
                "Cu does not liberate H2 from dilute non-oxidising acids like HCl.",
                "Interstitial compounds retain metallic conductivity and have very high melting points."
            ),
            trapsToAvoid = listOf(
                "Do not classify Zn, Cd, Hg as transition metals."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 102"
        ),
        RevisionCardEntity(
            conceptId = "c_chem_kmno4_k2cr2o7",
            title = "30s Summary: KMnO4 & K2Cr2O7 Redox Actions",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• 2 CrO4²⁻ (yellow) + 2H⁺ ⇌ Cr2O7²⁻ (orange) + H2O\n• KMnO4 in acid: MnO4⁻ -> Mn²⁺ (n = 5 e⁻)\n• KMnO4 in neutral/alkaline: MnO4⁻ -> MnO2 (n = 3 e⁻, I⁻ to IO3⁻)\n• Acidify KMnO4 with dilute H2SO4 ONLY, never HCl",
            highYieldPoints = listOf(
                "MnO4⁻ and Cr2O7²⁻ are coloured due to LMCT charge transfer, not d-d transitions.",
                "Dichromate ion has Cr-O-Cr bridge angle of 126° with 6 equivalent terminal bonds."
            ),
            trapsToAvoid = listOf(
                "Never predict I2 as product when KMnO4 reacts in alkaline medium (it forms IO3⁻ iodate)."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 120"
        ),
        RevisionCardEntity(
            conceptId = "c_chem_lanthanoids_contraction",
            title = "30s Summary: Lanthanoids & Actinoids",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• Lanthanoid contraction: poor 4f shielding shrinks radii\n• Consequences: Zr ≈ Hf (160 pm ≈ 159 pm); La(OH)3 is most basic, Lu(OH)3 least basic\n• Ce⁴⁺ is oxidant (4f⁰); Eu²⁺ is reductant (4f⁷)\n• Actinoids show wider O.S. (+3 to +7) due to close 5f-6d-7s energies",
            highYieldPoints = listOf(
                "Actinoid contraction is greater than lanthanoid contraction due to poorer 5f shielding.",
                "All actinoid elements are radioactive."
            ),
            trapsToAvoid = listOf(
                "Eu²⁺ is a reducing agent (wants to be oxidised to stable Eu³⁺), not an oxidising agent."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 127"
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_d_block_trends_properties",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XII",
            chapter = "The d- and f-Block Elements",
            section = "4.1",
            page = "Page 102",
            sourceReference = "NCERT Chemistry Class XII, Chapter 4, Section 4.1, Page 102",
            evidenceText = "The d-block elements are elements of Group 3-12 in which the d-orbitals are progressively filled... Zn, Cd and Hg of group 12 have full d¹⁰ configuration in their ground state as well as in their common oxidation states and hence, are not regarded as transition metals.",
            confidence = 1.0,
            evidenceStatus = "VERIFIED"
        ),
        SourceEvidenceEntity(
            conceptId = "c_chem_lanthanoids_contraction",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XII",
            chapter = "The d- and f-Block Elements",
            section = "4.5",
            page = "Page 127",
            sourceReference = "NCERT Chemistry Class XII, Chapter 4, Section 4.5, Page 127",
            evidenceText = "The almost identical radii of Zr (160 pm) and Hf (159 pm), a consequence of the lanthanoid contraction, account for their occurrence together in nature and for the difficulty faced in their separation.",
            confidence = 1.0,
            evidenceStatus = "VERIFIED"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_d_block_trends_properties",
            claimText = "Zn, Cd, and Hg are excluded from transition metals under IUPAC definition due to completely filled d¹⁰ subshells in atomic and ionic states.",
            verificationStatus = "SUPPORTED",
            priorityLevel = "P0",
            ncertPageRef = "NCERT Chemistry Class XII, Page 102"
        ),
        ContentClaimEntity(
            conceptId = "c_chem_lanthanoids_contraction",
            claimText = "Lanthanoid contraction induces nearly identical atomic radii for 4d and 5d vertical congeners such as Zr (160 pm) and Hf (159 pm).",
            verificationStatus = "SUPPORTED",
            priorityLevel = "P0",
            ncertPageRef = "NCERT Chemistry Class XII, Page 127"
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_periodic_trends_radii",
            toConceptId = "c_chem_d_block_trends_properties",
            relationType = "PREREQUISITE",
            note = "Periodic table principles and effective nuclear charge underpin transition series trends."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_d_block_trends_properties",
            toConceptId = "c_chem_d_block_characteristic_properties",
            relationType = "PREREQUISITE",
            note = "Electronic configurations dictate magnetic and catalytic behaviors of d-block."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_d_block_trends_properties",
            toConceptId = "c_chem_kmno4_k2cr2o7",
            relationType = "PREREQUISITE",
            note = "Variable oxidation states are prerequisite to understanding oxoanion oxidants."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_d_block_trends_properties",
            toConceptId = "c_chem_lanthanoids_contraction",
            relationType = "PREREQUISITE",
            note = "d-block shielding effects contrast with inner transition 4f-orbital shielding."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_lanthanoids_contraction",
            toConceptId = "c_chem_actinoids_comparison",
            relationType = "PREREQUISITE",
            note = "Lanthanoid characteristics form reference baseline for actinoid comparisons."
        )
    )
}
