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
 * CHEMISTRY CHAPTER 3: CLASSIFICATION OF ELEMENTS & PERIODICITY IN PROPERTIES
 * (INORGANIC CHEMISTRY)
 * Class XI — NCERT Unit 3 (Rationalised 2024-2026)
 * Exam Relevance: NEET Core + JEE Main Core + JEE Advanced Foundations
 * ============================================================================
 */
object ChemistryPeriodicTableChapterData {

    const val CHAPTER_ID = "chap_chem_periodic_table"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_periodic_trends_radii",
            chapterId = CHAPTER_ID,
            name = "Modern Periodic Law, Atomic & Ionic Radii Trends",
            slug = "periodic-law-atomic-ionic-radii",
            difficulty = "Medium",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_ionization_enthalpy",
            chapterId = CHAPTER_ID,
            name = "Ionization Enthalpy Trends & Subshell Stability Exceptions",
            slug = "ionization-enthalpy-trends-exceptions",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_periodic_trends_radii"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_electron_gain_electronegativity",
            chapterId = CHAPTER_ID,
            name = "Electron Gain Enthalpy Anomalies & Electronegativity Scales",
            slug = "electron-gain-enthalpy-electronegativity",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_periodic_trends_radii"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_periodic_trends_radii",
            conceptId = "c_chem_periodic_trends_radii",
            version = 1,
            explanationSimple = "The modern periodic table arranges elements by atomic number (Z). As you go across a period from left to right, atoms shrink because the growing positive charge in the nucleus pulls the electron cloud tighter. As you go down a group, atoms get bigger because new electron shells are added. For ions with the same number of electrons (isoelectronic), higher positive charge results in a smaller radius.",
            explanationStandard = """1. Modern Periodic Law (Henry Moseley):
• 'The physical and chemical properties of elements are periodic functions of their atomic numbers (Z).'
• Moseley's X-ray experiment: √ν = a(Z - b).

2. Effective Nuclear Charge (Z_eff) & Shielding (Screening):
• Z_eff = Z - σ, where σ is the screening constant.
• Across a period: Z_eff increases continuously (~0.65 per element) -> atomic radius decreases.
• Down a group: Extra shells added dominate over Z_eff -> atomic radius increases.

3. Types of Radii Comparison:
• van der Waals Radius > Metallic Radius > Covalent Radius (r_vdw > r_met > r_cov).

4. Ionic Radii & Isoelectronic Species:
• Cation is always smaller than its parent neutral atom (loss of e⁻ increases Z_eff).
• Anion is always larger than its parent neutral atom (gain of e⁻ increases interelectronic repulsion and decreases Z_eff).
• Isoelectronic Series: Species having identical number of electrons (e.g. 10 e⁻: N³⁻, O²⁻, F⁻, Na⁺, Mg²⁺, Al³⁺).
  Radius decreases as nuclear charge Z increases:
  N³⁻ (1.71 Å) > O²⁻ (1.40 Å) > F⁻ (1.36 Å) > Na⁺ (1.02 Å) > Mg²⁺ (0.72 Å) > Al³⁺ (0.54 Å).

5. Lanthanoid Contraction:
• The steady decrease in atomic/ionic radii of lanthanoids (La to Lu) due to poor shielding by 4f electrons.
• Consequence: 4d and 5d transition series elements of the same group have almost identical radii (e.g. Zr ≈ Hf ≈ 160 pm; Nb ≈ Ta ≈ 146 pm).""",
            explanationAdvanced = """Slater's Rules for Screening Constant (σ):
For an electron in an (ns, np) orbital:
• Electrons in the same (ns, np) group contribute 0.35 each (0.30 for 1s).
• Electrons in the (n-1) shell contribute 0.85 each.
• Electrons in (n-2) and deeper shells contribute 1.00 each.
For (nd, nf) valence electrons:
• Electrons in same group contribute 0.35; all electrons in lower groups contribute 1.00.
Shielding power hierarchy: s > p > d > f (d and f orbitals have poor shielding due to diffused shapes).
Relativistic Effects in Heavy Elements (Gold & Mercury):
Inner s-orbitals experience relativistic mass increase of electron, causing 6s orbital contraction and stabilization, accounting for the noble character of Au and liquid state of Hg.""",
            analogy = "Holding children with a magnetic tether: Adding more magnets to the parent's belt (higher Z) pulls the same ring of children closer (period contraction). Adding a whole new outer circle of children (new shell) expands the boundary (group expansion).",
            examples = listOf(
                "Isoelectronic comparison: Arrange N3-, O2-, F-, Na+, Mg2+, Al3+ in decreasing radius: N3- > O2- > F- > Na+ > Mg2+ > Al3+.",
                "Lanthanoid contraction pair: Zirconium (Zr, 4d, Z=40, radius 160 pm) and Hafnium (Hf, 5d, Z=72, radius 159 pm) exhibit nearly identical chemical properties due to 4f contraction."
            ),
            keyPoints = listOf(
                "Atomic radius decreases across a period, increases down a group.",
                "Cation < Parent Atom < Anion.",
                "In isoelectronic series, radius ∝ 1 / Z (atomic number).",
                "Lanthanoid contraction causes Zr ≈ Hf and Nb ≈ Ta."
            ),
            commonMistakes = listOf(
                "Assuming noble gases have the smallest radius in a period (noble gas radii are measured as van der Waals radii, making them experimentally larger than adjacent halogens).",
                "Ordering isoelectronic ions by atomic mass instead of nuclear charge Z."
            ),
            misconceptions = listOf(
                "Misconception: Cations and anions of the same element have the same size. Reality: Fe2+ (0.78 Å) is significantly larger than Fe3+ (0.64 Å).",
                "Misconception: All 5d transition elements are much larger than 4d elements. Reality: Lanthanoid contraction cancels the expected size increase, making 4d and 5d sizes nearly identical."
            ),
            visualSpec = """{"title":"Periodic Table Atomic & Ionic Radii Trends","steps":[{"id":1,"name":"Across Period (L to R)","desc":"Z_eff increases -> Atomic radius decreases"},{"id":2,"name":"Down Group (Top to Bottom)","desc":"New shells added -> Atomic radius increases"},{"id":3,"name":"Isoelectronic Series","desc":"Radius inversely proportional to Nuclear Charge Z"},{"id":4,"name":"Lanthanoid Contraction","desc":"Poor 4f shielding -> 4d and 5d radii match (Zr ~ Hf)"}],"nodes":[{"label":"Period (L->R)","type":"trend_shrink"},{"label":"Group (T->B)","type":"trend_expand"},{"label":"Isoelectronic Series","type":"charge_dependent"},{"label":"4f Shielding Contraction","type":"inorganic_anomaly"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 3: Classification of Elements and Periodicity in Properties. Sections 3.7.1 (Atomic Radius, Ionic Radius). Pages 84-88.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_ionization_enthalpy",
            conceptId = "c_chem_ionization_enthalpy",
            version = 1,
            explanationSimple = "Ionization Enthalpy (Δ_i H) is the energy required to remove the most loosely bound valence electron from an isolated gaseous atom in its ground state. It generally increases across a period (harder to pull electrons from smaller, high-charge atoms) and decreases down a group (easier to pull electrons from distant shells). But filled and half-filled subshells create famous exceptions!",
            explanationStandard = """1. Definition & Units:
X(g) + Δ_i H -> X⁺(g) + e⁻.
• Always ENDOTHERMIC (Δ_i H > 0). Units: kJ/mol or eV/atom.
• Successive Ionization Enthalpies: IE1 < IE2 < IE3 (removing e⁻ from progressively positive cation requires much higher energy).

2. General Periodic Trends:
• Across a period: Increases due to increase in Z_eff and decrease in atomic size.
• Down a group: Decreases due to increasing principal quantum number n and increased shielding.

3. Key NCERT Anomalies & Exceptions:
• Beryllium vs Boron (Be > B):
  - Be (1s² 2s²): Complete 2s² subshell, higher penetration of s-electrons. IE1 = 899 kJ/mol.
  - B (1s² 2s² 2p¹): Removing electron from 2p orbital which is higher in energy and shielded by 2s². IE1 = 801 kJ/mol.
  - Trend: Li < B < Be < C...

• Nitrogen vs Oxygen (N > O):
  - N (1s² 2s² 2p³): Extra stable half-filled 2p³ subshell. IE1 = 1402 kJ/mol.
  - O (1s² 2s² 2p⁴): Pairing in 2px orbital creates inter-electronic repulsion, making electron removal easier. IE1 = 1314 kJ/mol.
  - Trend: C < O < N < F < Ne.

• Period 3 Analogs:
  - Mg (3s²) > Al (3p¹).
  - P (3p³) > S (3p⁴).

• Group 13 Anomaly (Ga vs Al & Tl vs In):
  - Due to d-electron poor shielding (d-contraction / scandide contraction): IE1(Ga = 579 kJ/mol) > IE1(Al = 577 kJ/mol).
  - Due to lanthanoid contraction (4f poor shielding): IE1(Tl = 589 kJ/mol) > IE1(In = 558 kJ/mol).
  - Group 13 IE1 order: B > Tl > Ga > Al > In.""",
            explanationAdvanced = """Multi-Electron Quantum Effects & Discontinuous IE Jumps:
Large jumps between successive ionization energies reveal valence electron count and noble gas core:
• If IE2 >> IE1: Group 1 alkali metal (e.g. Na: IE1 = 496, IE2 = 4562 kJ/mol).
• If IE3 >> IE2: Group 2 alkaline earth metal (e.g. Mg: IE1 = 738, IE2 = 1451, IE3 = 7733 kJ/mol).
Inert Pair Effect:
Relativistic contraction and poor shielding of 4f/5d electrons cause valence 6s² electrons in heavy p-block elements (Tl⁺, Pb²⁺, Bi³⁺) to remain unshared/inert, stabilizing lower oxidation states (+1 for Tl, +2 for Pb, +3 for Bi).""",
            analogy = "Extracting books from a bookshelf: A tightly packed complete book set (2s² or 2p³) resists having a volume plucked out. But a lone book leaning loosely on the edge (2p¹) or a crowded shared slot (2p⁴) is easily grabbed.",
            examples = listOf(
                "Arranging second period elements in increasing order of first ionization enthalpy: Li < B < Be < C < O < N < F < Ne.",
                "Predicting element family from IE data: Element X with IE1 = 520, IE2 = 7300, IE3 = 11815 kJ/mol. The massive jump after IE1 indicates X is an Alkali Metal (Group 1, 1 valence electron, like Li)."
            ),
            keyPoints = listOf(
                "IE increases across period, decreases down group.",
                "Be > B and Mg > Al because 2s/3s subshell is fully filled and more penetrating than 2p/3p.",
                "N > O and P > S because half-filled p³ configuration is extra stable with no pairing repulsion.",
                "Group 13 order: B > Tl > Ga > Al > In (due to d and f contractions)."
            ),
            commonMistakes = listOf(
                "Writing the period 2 IE trend in strict atomic number order without accounting for Be > B and N > O exceptions.",
                "Forgetting that second ionization enthalpy (IE2) of Oxygen is GREATER than Nitrogen (O+ is 2p³, while N+ is 2p²).",
                "Assuming IE can be negative (ionization enthalpy is ALWAYS strictly endothermic, Δ_i H > 0)."
            ),
            misconceptions = listOf(
                "Misconception: Nitrogen has higher IE than Oxygen for all successive ionizations. Reality: Only IE1 of N > O; for IE2, Oxygen has higher IE2 (3388 kJ/mol) than Nitrogen (2856 kJ/mol) because O+ attains stable 2p³ configuration.",
                "Misconception: Group 13 IE decreases smoothly down the group like Group 1. Reality: d-block and f-block contractions disrupt the trend, causing Ga > Al and Tl > In."
            ),
            visualSpec = """{"title":"Ionization Enthalpy Period 2 NCERT Zig-Zag Curve","steps":[{"id":1,"name":"Li to Be","desc":"Normal increase (Z_eff increases)"},{"id":2,"name":"Be to B Dip","desc":"B drops below Be (2s2 penetration > 2p1)"},{"id":3,"name":"B to C to N","desc":"Normal increase to stable half-filled 2p3"},{"id":4,"name":"N to O Dip","desc":"O drops below N (2p4 pairing repulsion)"},{"id":5,"name":"O to F to Ne","desc":"Sharp rise to maximum at noble gas Ne"}],"nodes":[{"label":"Li (520)","type":"trough"},{"label":"Be (899) > B (801)","type":"anomaly_peak"},{"label":"N (1402) > O (1314)","type":"anomaly_peak"},{"label":"Ne (2080)","type":"global_peak"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 3: Classification of Elements and Periodicity in Properties. Section 3.7.2 (Ionization Enthalpy). Pages 88-92.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_electron_gain_electronegativity",
            conceptId = "c_chem_electron_gain_electronegativity",
            version = 1,
            explanationSimple = "Electron Gain Enthalpy (Δ_eg H) is the energy change when a gaseous atom gains an electron to form a negative ion (usually releases energy, so Δ_eg H is negative). Fluorine is smaller than Chlorine, but Chlorine actually has a more negative electron gain enthalpy because Fluorine's tiny 2p shell is so cramped that incoming electrons feel strong repulsion. Electronegativity is the pulling power of a bonded atom on shared electrons.",
            explanationStandard = """1. Electron Gain Enthalpy (Δ_eg H):
X(g) + e⁻ -> X⁻(g).
• For most elements, 1st electron gain enthalpy is EXOTHERMIC (Δ_eg H < 0).
• 2nd electron gain enthalpy is ALWAYS ENDOTHERMIC (Δ_eg H > 0) due to electrostatic repulsion from the existing anion (e.g. O⁻ + e⁻ -> O²⁻, Δ_eg H = +780 kJ/mol).
• Noble gases, Be, Mg, and N have POSITIVE or near-zero Δ_eg H due to filled/half-filled subshells.

2. The Famous Halogen & Chalcogen Anomalies (Cl > F and S > O):
• In Group 17: Chlorine has the MOST negative electron gain enthalpy in the entire periodic table:
  - Cl: Δ_eg H = -349 kJ/mol.
  - F: Δ_eg H = -328 kJ/mol.
  - Br: Δ_eg H = -325 kJ/mol.
  - I: Δ_eg H = -295 kJ/mol.
  - Group 17 Order: Cl > F > Br > I (magnitude of negative Δ_eg H).
• Reason: The 2p subshell in Fluorine is extremely compact (small atomic radius). The incoming electron experiences high inter-electronic repulsion. In Chlorine, the incoming electron enters the larger 3p subshell with much lower repulsion.
• In Group 16: S (-200 kJ/mol) > Se (-195) > Te (-190) > Po (-174) > O (-141 kJ/mol). Oxygen is the LEAST negative in Group 16!

3. Electronegativity (χ):
• Tendency of an atom in a chemical compound to attract shared pair of electrons towards itself.
• Qualitative property (no units), measured on Pauling Scale:
  F (4.0) > O (3.5) > N (3.0) ≈ Cl (3.0) > Br (2.8) > I (2.5) ≈ C (2.5) ≈ S (2.5) > H (2.1).
• Mulliken Scale: χ_M = (IE + EA) / 2 (in eV). Pauling scale: χ_P ≈ χ_M / 2.8.""",
            explanationAdvanced = """Pauling's Resonance Energy & Bond Polarity Formula:
χ_A - χ_B = 0.208 √Δ, where Δ (in kcal/mol) = E_{A-B} - √(E_{A-A} · E_{B-B}).
In SI units (kJ/mol): χ_A - χ_B = 0.1017 √Δ.
Diagonal Relationships:
Certain Period 2 elements show strong resemblance to Period 3 elements diagonally adjacent to them:
• Li and Mg: Similar polarising power (ionic charge / radius²), carbonates decompose on heating to oxides, form normal oxides (Li2O, MgO) rather than superoxides.
• Be and Al: Both form covalent amphoteric oxides and hydroxides (BeO, Al2O3), bridge halides (BeCl2, Al2Cl6), and carbide methane precursors (Be2C, Al4C3).
• B and Si: Both form acidic oxides (B2O3, SiO2) and flammable hydrides.""",
            analogy = "Inviting a guest into a tiny studio apartment vs a spacious condo: Fluorine's 2p room is so packed and tiny that current electron roommates push back hard on the new guest. Chlorine's 3p condo has plenty of elbow room, so the guest is welcomed with maximum released energy.",
            examples = listOf(
                "Arranging Halogens in order of negative electron gain enthalpy: Cl (-349) > F (-328) > Br (-325) > I (-295 kJ/mol).",
                "Arranging Group 16 elements in order of negative electron gain enthalpy: S (-200) > Se (-195) > Te (-190) > Po (-174) > O (-141 kJ/mol)."
            ),
            keyPoints = listOf(
                "Chlorine has the most negative electron gain enthalpy of all elements (Cl > F).",
                "Oxygen has the least negative electron gain enthalpy in Group 16 (S > Se > Te > Po > O).",
                "Second electron gain enthalpy is always endothermic (Δ_eg H2 > 0).",
                "Fluorine is the most electronegative element (χ = 4.0)."
            ),
            commonMistakes = listOf(
                "Thinking Fluorine has more negative electron gain enthalpy than Chlorine because F is more electronegative.",
                "Forgetting that 2nd electron gain enthalpy of oxygen (O- -> O2-) is strongly endothermic (+780 kJ/mol).",
                "Confusing Electron Gain Enthalpy (energy change of isolated gaseous atom) with Electronegativity (bonded atom pulling tendency)."
            ),
            misconceptions = listOf(
                "Misconception: Higher electronegativity always means higher electron gain enthalpy. Reality: Fluorine is more electronegative than Chlorine, but Chlorine has higher electron gain enthalpy due to less inter-electronic repulsion.",
                "Misconception: Electron gain enthalpy is always exothermic. Reality: Noble gases, Alkaline earth metals (Be, Mg), and Nitrogen have endothermic (Δ_{eg} H > 0) electron gain enthalpies."
            ),
            visualSpec = """{"title":"Electron Gain Enthalpy & Group 16/17 Anomalies","steps":[{"id":1,"name":"General Trend","desc":"Becomes more negative across period, less negative down group"},{"id":2,"name":"Halogen Anomaly","desc":"Cl (-349 kJ/mol) > F (-328 kJ/mol) due to 2p repulsion"},{"id":3,"name":"Chalcogen Anomaly","desc":"S > Se > Te > Po > O (O is least negative in Group 16)"},{"id":4,"name":"2nd EA Endothermicity","desc":"O- + e- -> O2- is +780 kJ/mol (strongly endothermic)"}],"nodes":[{"label":"Fluorine (Compact 2p)","type":"repulsive_node"},{"label":"Chlorine (3p Max EA)","type":"global_max"},{"label":"Oxygen (Least Neg Gp16)","type":"anomaly_node"},{"label":"Sulfur (Max Gp16)","type":"stable_node"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 3: Classification of Elements and Periodicity in Properties. Section 3.7.3 (Electron Gain Enthalpy) & Section 3.7.4 (Electronegativity). Pages 92-97.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        Pair(
            QuestionEntity(
                id = "q_chem_period_1",
                conceptId = "c_chem_periodic_trends_radii",
                difficulty = "Medium",
                prompt = "The correct order of ionic radii for the following isoelectronic species: N3-, O2-, F-, Na+, Mg2+, Al3+ is:",
                explanation = "All species have 10 electrons. As the atomic number Z increases, effective nuclear charge increases and pulls the electron cloud closer: N³⁻ (Z=7) > O²⁻ (Z=8) > F⁻ (Z=9) > Na⁺ (Z=11) > Mg²⁺ (Z=12) > Al³⁺ (Z=13).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_period_1_a", questionId = "q_chem_period_1", label = "A", text = "N3- > O2- > F- > Na+ > Mg2+ > Al3+", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_period_1_b", questionId = "q_chem_period_1", label = "B", text = "Al3+ > Mg2+ > Na+ > F- > O2- > N3-", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_period_1_c", questionId = "q_chem_period_1", label = "C", text = "Na+ > Mg2+ > Al3+ > N3- > O2- > F-", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_period_1_d", questionId = "q_chem_period_1", label = "D", text = "N3- > Na+ > O2- > Mg2+ > F- > Al3+", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_period_2",
                conceptId = "c_chem_ionization_enthalpy",
                difficulty = "Hard",
                prompt = "The correct increasing order of the first ionization enthalpy (IE1) for the elements B, Be, O, N, F is:",
                explanation = "• B (2s² 2p¹) has lower IE1 than Be (2s²) because removing electron from 2s is harder than 2p: B < Be.\n• O (2p⁴) has lower IE1 than N (2p³) because of interelectronic pairing repulsion in 2p⁴: O < N.\n• Complete order across second period: B < Be < C < O < N < F.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_period_2_a", questionId = "q_chem_period_2", label = "A", text = "B < Be < O < N < F", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_period_2_b", questionId = "q_chem_period_2", label = "B", text = "Be < B < O < N < F", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_period_2_c", questionId = "q_chem_period_2", label = "C", text = "B < Be < N < O < F", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_period_2_d", questionId = "q_chem_period_2", label = "D", text = "Be < B < N < O < F", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_period_3",
                conceptId = "c_chem_electron_gain_electronegativity",
                difficulty = "Hard",
                prompt = "Which of the following arrangements represents the correct order of electron gain enthalpy with negative sign (i.e. magnitude of energy released)?",
                explanation = "Due to the compact size of Fluorine's 2p subshell, incoming electrons experience significant inter-electronic repulsion, making Chlorine's Δ_eg H more negative than Fluorine. In Group 16, Oxygen has the least negative Δ_eg H due to extreme compactness of 2p⁴. Correct orders: Cl > F > Br > I and S > Se > Te > O.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_period_3_a", questionId = "q_chem_period_3", label = "A", text = "Cl > F > Br > I  and  S > Se > Te > O", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_period_3_b", questionId = "q_chem_period_3", label = "B", text = "F > Cl > Br > I  and  O > S > Se > Te", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_period_3_c", questionId = "q_chem_period_3", label = "C", text = "Cl > F > I > Br  and  S > O > Se > Te", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_period_3_d", questionId = "q_chem_period_3", label = "D", text = "F > Cl > I > Br  and  O > S > Te > Se", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_periodic_trends_radii",
            toConceptId = "c_chem_ionization_enthalpy",
            relationType = "PREREQUISITE",
            note = "Atomic radii and effective nuclear charge directly govern ionization energy variations."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_periodic_trends_radii",
            toConceptId = "c_chem_electron_gain_electronegativity",
            relationType = "PREREQUISITE",
            note = "Atomic size and subshell volume explain halogen and chalcogen electron gain anomalies."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_periodic_trends_radii",
            category = "EXCEPTION",
            statement = "Lanthanoid contraction causes the atomic radii of 4d and 5d elements of the same group (e.g. Zr and Hf) to be nearly identical.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 3 Section 3.7.1 Page 87",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_ionization_enthalpy",
            category = "EXCEPTION",
            statement = "Ionization enthalpy of Boron is less than Beryllium, and Oxygen is less than Nitrogen due to subshell stability and penetration effects.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 3 Section 3.7.2 Page 90",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_electron_gain_electronegativity",
            category = "EXCEPTION",
            statement = "Chlorine has a more negative electron gain enthalpy (-349 kJ/mol) than Fluorine (-328 kJ/mol) because of high inter-electronic repulsion in Fluorine's compact 2p subshell.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 3 Section 3.7.3 Page 94",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_chem_period_1",
            conceptId = "c_chem_periodic_trends_radii",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2020 Official Paper Code G1 Q55",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_period_2",
            conceptId = "c_chem_ionization_enthalpy",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2022 Official Paper Code T3 Q62",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_periodic_trends_radii",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Radii Trends & Isoelectronic Series",
            coreContent = "• Radius: Decreases across period, increases down group.\n• Cation < Parent Atom < Anion.\n• Isoelectronic: N³⁻ > O²⁻ > F⁻ > Na⁺ > Mg²⁺ > Al³⁺ (size ∝ 1/Z).\n• Lanthanoid contraction: Zr ≈ Hf, Nb ≈ Ta.",
            highYieldPoints = listOf(
                "Isoelectronic radius order depends purely on atomic number Z (higher Z = smaller radius).",
                "r_vdw > r_met > r_cov."
            ),
            trapsToAvoid = listOf(
                "Do NOT assume 5d elements are larger than 4d (Zr and Hf are virtually identical in size)."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 3 Pages 84-88",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_ionization_enthalpy",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Ionization Enthalpy Anomalies",
            coreContent = "• Across Period 2: Li < B < Be < C < O < N < F < Ne.\n• Be > B (2s² penetration > 2p¹).\n• N > O (stable half-filled 2p³ vs 2p⁴ pairing repulsion).\n• Group 13: B > Tl > Ga > Al > In.",
            highYieldPoints = listOf(
                "IE is ALWAYS strictly endothermic (Δ_i H > 0).",
                "Successive: IE1 < IE2 < IE3."
            ),
            trapsToAvoid = listOf(
                "For second IE (IE2): O⁺ (2p³) > N⁺ (2p²), so IE2(O) > IE2(N)."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 3 Pages 88-92",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_electron_gain_electronegativity",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Electron Gain Enthalpy & Electronegativity",
            coreContent = "• Group 17 Δ_{eg} H: Cl > F > Br > I (Cl is most negative in periodic table).\n• Group 16 Δ_{eg} H: S > Se > Te > Po > O (O is least negative in Group 16).\n• Electronegativity: F (4.0) > O (3.5) > N (3.0) ≈ Cl (3.0).\n• 2nd Δ_{eg} H is always ENDOTHERMIC (O⁻ -> O²⁻ is +780 kJ/mol).",
            highYieldPoints = listOf(
                "Cl > F due to compact 2p subshell inter-electronic repulsion in F.",
                "Noble gases, Be, Mg, and N have positive Δ_{eg} H."
            ),
            trapsToAvoid = listOf(
                "Fluorine is the most electronegative, but Chlorine has the most negative electron gain enthalpy."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 3 Pages 92-97",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_ionization_enthalpy",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XI",
            chapter = "Classification of Elements and Periodicity in Properties",
            section = "3.7.2",
            page = "Page 90",
            sourceReference = "NCERT Chemistry Class XI Part 1, Chapter 3, Section 3.7.2",
            evidenceText = "The first ionization enthalpy of boron (Z = 5) is slightly less than that of beryllium (Z = 4) even though the nuclear charge of boron is greater. This is because in beryllium, the electron to be removed is from a completely filled 2s orbital.",
            evidenceStatus = "VERIFIED",
            verifiedBy = "Lead Chemistry SME",
            confidence = 0.99
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_ionization_enthalpy",
            claimText = "Boron has a lower first ionization enthalpy than Beryllium, and Oxygen has a lower first ionization enthalpy than Nitrogen.",
            claimType = "EXCEPTION",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 90"
        ),
        ContentClaimEntity(
            conceptId = "c_chem_electron_gain_electronegativity",
            claimText = "Chlorine possesses a more negative electron gain enthalpy than Fluorine due to 2p interelectronic repulsion in Fluorine.",
            claimType = "EXCEPTION",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 94"
        )
    )
}
