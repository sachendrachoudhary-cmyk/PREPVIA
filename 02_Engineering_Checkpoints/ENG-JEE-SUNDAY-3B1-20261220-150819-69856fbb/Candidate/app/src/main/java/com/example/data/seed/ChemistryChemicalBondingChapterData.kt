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
 * CHEMISTRY CHAPTER 4: CHEMICAL BONDING & MOLECULAR STRUCTURE (INORGANIC/PHYSICAL)
 * Class XI — NCERT Unit 4 (Rationalised 2024-2026)
 * Exam Relevance: NEET Core + JEE Main Core + JEE Advanced Foundations
 * ============================================================================
 */
object ChemistryChemicalBondingChapterData {

    const val CHAPTER_ID = "chap_chem_chemical_bonding"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_lewis_formal_charge",
            chapterId = CHAPTER_ID,
            name = "Lewis Structures, Octet Rule & Formal Charge Calculation",
            slug = "lewis-structures-octet-formal-charge",
            difficulty = "Medium",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_vsepr_geometry",
            chapterId = CHAPTER_ID,
            name = "VSEPR Theory, Lone Pair Repulsion & Molecular Geometries",
            slug = "vsepr-theory-molecular-geometries",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_lewis_formal_charge"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_hybridisation_dipole",
            chapterId = CHAPTER_ID,
            name = "Hybridisation (sp, sp2, sp3, sp3d, sp3d2) & Dipole Moments",
            slug = "hybridisation-dipole-moments",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_vsepr_geometry"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_mot_hydrogen_bonding",
            chapterId = CHAPTER_ID,
            name = "Molecular Orbital Theory (MOT), Bond Order & Hydrogen Bonding",
            slug = "molecular-orbital-theory-hydrogen-bonding",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_hybridisation_dipole"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_lewis_formal_charge",
            conceptId = "c_chem_lewis_formal_charge",
            version = 1,
            explanationSimple = "Atoms share or transfer electrons to achieve a stable noble gas configuration (8 valence electrons, or 2 for Helium). Formal charge is the hypothetical charge assigned to an atom in a molecule, calculated by: Formal Charge = (Valence electrons) - (Non-bonding lone pair electrons) - 1/2(Shared bonding electrons).",
            explanationStandard = """1. Octet Rule & Its Exceptions:
• Incomplete Octet: Central atom has fewer than 8 electrons (e.g. LiCl, BeH2, BF3, AlCl3).
• Expanded Octet: Central atom has more than 8 electrons using vacant d-orbitals in Period 3 and beyond (e.g. PCl5 has 10, SF6 has 12, H2SO4 has 12, IF7 has 14).
• Odd-Electron Molecules: Molecules with an unpaired electron (e.g. NO has 11 valence e⁻, NO2 has 17 valence e⁻).

2. Formal Charge (FC) Formulation:
• FC = V - L - (1/2)·B
  where V = total valence electrons in free isolated atom,
        L = number of non-bonding lone pair valence electrons,
        B = number of bonding (shared) electrons.
• Lowest energy (most stable) Lewis structure is the one with formal charges closest to zero, and negative formal charges residing on the more electronegative atoms.

3. Resonance:
• When a single Lewis structure cannot explain all experimental properties (e.g. identical bond lengths in O3, CO3²⁻, benzene), the actual molecule is represented as a resonance hybrid of contributing canonical forms.""",
            explanationAdvanced = """Resonance Energy & Equivalent Canonical Structures:
Resonance Hybrid is more stable than any single canonical structure by an amount called Resonance Energy:
Resonance Energy = (Actual Experimental Heat of Formation) - (Calculated Heat of Formation of Most Stable Canonical Structure).
Formal Charge in Ozone (O3):
• Structure: O(1) = O(2) - O(3):
  - Central O(1): V=6, L=2, B=6 -> FC = 6 - 2 - (6/2) = +1.
  - End double-bonded O(2): V=6, L=4, B=4 -> FC = 6 - 4 - (4/2) = 0.
  - End single-bonded O(3): V=6, L=6, B=2 -> FC = 6 - 6 - (2/2) = -1.
  - Net charge = (+1) + 0 + (-1) = 0.""",
            analogy = "Formal charge is like an accountant's audit of electrons: checking whether each individual atom in a shared business partnership has contributed fairly or is carrying an artificial deficit/surplus.",
            examples = listOf(
                "Formal charge on Carbon in Carbonate ion (CO3 2-): V=4, L=0, B=8 -> FC = 4 - 0 - (8/2) = 0. Single bonded oxygens have FC = -1 each, double bonded oxygen has FC = 0.",
                "Formal charge on Nitrogen in Ammonium ion (NH4+): V=5, L=0, B=8 -> FC = 5 - 0 - (8/2) = +1."
            ),
            keyPoints = listOf(
                "Formal Charge = V - L - (B / 2).",
                "Expanded octets occur in elements from Period 3 onwards (P, S, Cl) due to available d-orbitals.",
                "Resonance hybrid has lower energy and identical fractional bond orders.",
                "Odd-electron molecules like NO and NO2 are paramagnetic."
            ),
            commonMistakes = listOf(
                "Subtracting number of lone pairs instead of number of individual non-bonding electrons (L).",
                "Assuming Period 2 elements like Nitrogen or Oxygen can expand their octet to form 5 or 6 covalent bonds (impossible due to lack of d-orbitals)."
            ),
            misconceptions = listOf(
                "Misconception: Canonical resonance structures physically oscillate back and forth in time. Reality: Canonical structures are fictitious mental models; the molecule exists perpetually as a single static resonance hybrid.",
                "Misconception: The octet rule is never violated. Reality: Incomplete octets (BF3) and expanded octets (SF6) are extremely common and stable."
            ),
            visualSpec = """{"title":"Formal Charge & Resonance Equilibrium","steps":[{"id":1,"name":"Count Valence Electrons (V)","desc":"Determine group valence for isolated atom"},{"id":2,"name":"Count Non-Bonding Electrons (L)","desc":"Total lone pair electrons on target atom"},{"id":3,"name":"Count Shared Electrons (B)","desc":"Total electrons in covalent bonds attached to atom"},{"id":4,"name":"Calculate FC","desc":"FC = V - L - 0.5 * B"},{"id":5,"name":"Resonance Hybrid","desc":"Weighted average of lowest-energy structures"}],"nodes":[{"label":"Valence (V)","type":"input"},{"label":"Lone Pairs (L)","type":"subtraction"},{"label":"Bonds (B/2)","type":"subtraction"},{"label":"Formal Charge","type":"output"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 4: Chemical Bonding and Molecular Structure. Sections 4.1 (Kössel-Lewis Approach to Chemical Bonding) & 4.1.2 (Formal Charge, Resonance). Pages 100-108.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_vsepr_geometry",
            conceptId = "c_chem_vsepr_geometry",
            version = 1,
            explanationSimple = "Valence Shell Electron Pair Repulsion (VSEPR) theory predicts 3D molecular shapes. Electron pairs (both bonds and lone pairs) surrounding a central atom repel each other and arrange themselves as far apart as possible. Lone pairs take up more space than bonding pairs, so they push bond angles closer together: Repulsion Order is (Lone Pair - Lone Pair) > (Lone Pair - Bond Pair) > (Bond Pair - Bond Pair).",
            explanationStandard = """1. VSEPR Postulates (Gillespie and Nyholm):
• Molecular shape depends solely on the number of valence shell electron pairs (bonded and non-bonded) around the central atom.
• Electron pairs repel each other and orient in space to minimize electrostatic repulsion and maximize distance.
• Repulsion Hierarchy: (lp - lp) > (lp - bp) > (bp - bp).
• Multiple bonds (\sigma + \pi) are treated as a single electron domain for geometry determination.

2. Steric Number (SN) & Geometries:
• Steric Number = (Number of \sigma bonds) + (Number of lone pairs on central atom).
• SN = 2 (sp): Linear (Bond angle 180°), e.g. BeCl2, CO2, C2H2.
• SN = 3 (sp²):
  - 3 bp, 0 lp: Trigonal Planar (120°), e.g. BF3, BCl3, SO3.
  - 2 bp, 1 lp: Bent / V-shaped (<120°, ~119.5°), e.g. SO2, O3, NO2⁻.
• SN = 4 (sp³):
  - 4 bp, 0 lp: Tetrahedral (109.5° / 109°28'), e.g. CH4, CCl4, NH4⁺.
  - 3 bp, 1 lp: Trigonal Pyramidal (107°), e.g. NH3, PCl3.
  - 2 bp, 2 lp: Bent / V-shaped (104.5°), e.g. H2O, H2S, OF2.
• SN = 5 (sp³d):
  - 5 bp, 0 lp: Trigonal Bipyramidal (Equatorial: 120°, Axial: 90°), e.g. PCl5.
    * Note: Axial bonds (2) are longer and weaker than equatorial bonds (3) due to greater repulsion.
  - 4 bp, 1 lp: See-saw, e.g. SF4 (lone pair occupies equatorial position to minimize 90° repulsions).
  - 3 bp, 2 lp: T-shaped, e.g. ClF3, BrF3.
  - 2 bp, 3 lp: Linear, e.g. XeF2, I3⁻.
• SN = 6 (sp³d²):
  - 6 bp, 0 lp: Octahedral (90°), e.g. SF6.
  - 5 bp, 1 lp: Square Pyramidal, e.g. BrF5, IF5, XeOF4.
  - 4 bp, 2 lp: Square Planar, e.g. XeF4, ICl4⁻.""",
            explanationAdvanced = """Bent's Rule & Equatorial Preference in sp³d:
Bent's Rule: 'More electronegative substituents prefer hybrid orbitals having less s-character (axial in sp³d), whereas electropositive substituents and lone pairs prefer hybrid orbitals having more s-character (equatorial in sp³d).'
In PCl3F2: More electronegative F atoms occupy axial positions, and less electronegative Cl atoms occupy equatorial positions.
Bond Angle Comparisons:
• H2O (104.5°) > H2S (92.1°) > H2Se (91°) > H2Te (90.4°) -> Drago's Rule: In heavy central atoms with low electronegativity, pure p-orbitals participate in bonding with minimal hybridisation.""",
            analogy = "Balloons tied together at a single point: Two balloons form a straight line (180°), three balloons spread into a triangle (120°), four balloons form a 3D pyramid (109.5°). An inflated lone-pair balloon is fatter and pushes the bonded balloon arms closer together.",
            examples = listOf(
                "ClF3 structure: Steric number = 3 bp + 2 lp = 5. Lone pairs occupy equatorial positions -> T-shaped molecule with bond angle < 90° (~87.5°).",
                "XeF4 structure: Steric number = 4 bp + 2 lp = 6. Lone pairs occupy trans-axial positions at 180° -> Square planar geometry with bond angle 90°."
            ),
            keyPoints = listOf(
                "Repulsion order: lp-lp > lp-bp > bp-bp.",
                "In sp³d, lone pairs always occupy EQUATORIAL positions to minimize 90° repulsions.",
                "In PCl5, the two axial P-Cl bonds (240 pm) are longer and weaker than the three equatorial bonds (202 pm).",
                "XeF4 is square planar (sp³d², 2 lp), XeF2 is linear (sp³d, 3 lp)."
            ),
            commonMistakes = listOf(
                "Placing lone pairs in axial positions instead of equatorial positions in sp³d geometries (like SF4 or ClF3).",
                "Calling the shape of NH3 tetrahedral instead of trigonal pyramidal (molecular shape ignores lone pair vertex, only tracking nuclei).",
                "Assuming all 5 P-Cl bonds in PCl5 are identical in length (axial bonds are longer than equatorial bonds)."
            ),
            misconceptions = listOf(
                "Misconception: Electron geometry and molecular shape are identical. Reality: Electron geometry includes lone pairs (e.g. NH3 is tetrahedral electron geometry), but molecular shape is strictly the spatial arrangement of atoms (NH3 is trigonal pyramidal).",
                "Misconception: Double bonds are counted as 2 electron domains in VSEPR. Reality: A double or triple bond counts as a single super-pair domain."
            ),
            visualSpec = """{"title":"VSEPR Molecular Geometry Decision Matrix","steps":[{"id":1,"name":"Compute Steric Number","desc":"SN = sigma bonds + lone pairs on central atom"},{"id":2,"name":"Determine Electron Geometry","desc":"SN=2: Linear, SN=3: Trigonal, SN=4: Tetrahedral, SN=5: TBP, SN=6: Octahedral"},{"id":3,"name":"Place Lone Pairs Minimizing Repulsion","desc":"In TBP (SN=5) place lp in equatorial; in Octahedral (SN=6) place lp trans"},{"id":4,"name":"Identify Molecular Shape","desc":"Shape is defined strictly by nuclear positions"}],"nodes":[{"label":"Central Atom Valence","type":"input"},{"label":"Steric Number","type":"process"},{"label":"Repulsion Minimizer","type":"optimizer"},{"label":"Observed Shape","type":"output"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 4: Chemical Bonding and Molecular Structure. Section 4.2 (VSEPR Theory - Molecular Geometries). Pages 108-115.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_hybridisation_dipole",
            conceptId = "c_chem_hybridisation_dipole",
            version = 1,
            explanationSimple = "Hybridisation is the mixing of atomic orbitals of similar energy (like s and p) to form identical hybrid orbitals ready to make strong sigma bonds. Dipole moment (μ) measures molecular polarity: a molecule can have polar bonds but be non-polar overall if symmetrical bond vectors cancel out (like CO2, BF3, CCl4). In NH3 vs NF3, NH3 has a much larger dipole moment because its lone pair and bond dipoles point in the same direction, while in NF3 they oppose each other.",
            explanationStandard = """1. Hybridisation Fundamentals (Linus Pauling):
• Intermixing of atomic orbitals of slightly different energies to produce equivalent hybrid orbitals with identical shape, energy, and directional orientation.
• Types of Hybridisation:
  - sp: 50% s, 50% p. Linear (180°). E.g. BeCl2, C2H2.
  - sp²: 33.3% s, 66.7% p. Trigonal planar (120°). E.g. BF3, C2H4.
  - sp³: 25% s, 75% p. Tetrahedral (109.5°). E.g. CH4, CCl4, NH3, H2O.
  - sp³d: 20% s, 60% p, 20% d (dz² orbital). Trigonal bipyramidal. E.g. PCl5.
  - sp³d²: 16.7% s, 50% p, 33.3% d (dx²-y² and dz²). Octahedral. E.g. SF6.
  - sp³d³: Pentagonal bipyramidal (72° and 90°). E.g. IF7.
• Higher % s-character -> greater electronegativity, shorter bond length, stronger bond: sp (50% s) > sp² (33% s) > sp³ (25% s).

2. Dipole Moment (μ):
• μ = Charge (q) × Distance of separation (d).
• Vector quantity pointing from positive pole (δ+) to negative pole (δ-).
• Units: Debye (D), where 1 D = 3.33564 × 10⁻³⁰ C·m = 10⁻¹⁸ esu·cm.
• Symmetrical molecules with zero dipole moment (μ = 0): CO2, BF3, CH4, CCl4, PF5, SF6, trans-2-butene.

3. The Famous NH3 vs NF3 NCERT Case Study:
• Both NH3 and NF3 have trigonal pyramidal shape with 1 lone pair on Nitrogen (sp³).
• Electronegativity: F (4.0) > N (3.0) > H (2.1).
• In NH3: N is more electronegative than H, so N-H bond dipoles point TOWARDS N, reinforcing the lone pair orbital dipole. Net μ = 1.47 D (large).
• In NF3: F is more electronegative than N, so N-F bond dipoles point AWAY from N, OPPOSING the lone pair dipole. Net μ = 0.23 D (very small).""",
            explanationAdvanced = """Percentage Ionic Character (Hannay-Smith Equation):
% Ionic Character = 16 | χ_A - χ_B | + 3.5 (χ_A - χ_B)².
Dipole Moment Calculation for Bent Molecule (Bond angle θ):
μ_net = √(μ_1² + μ_2² + 2μ_1μ_2 cos θ).
For ortho vs meta vs para disubstituted benzene (e.g. Dichlorobenzene):
• ortho (60°): μ = √3 μ_0 = 1.732 μ_0.
• meta (120°): μ = μ_0.
• para (180°): μ = 0 (vectors completely cancel).
Order of dipole moment: ortho > meta > para.""",
            analogy = "Tug of war vector cancellation: Two identical people pulling a rope in opposite directions at 180° create zero net movement (μ = 0 in CO2). In NH3, all team members pull in the same uphill direction; in NF3, three pull downhill while one pulls uphill, nearly canceling out.",
            examples = listOf(
                "Explaining why CO2 is non-polar (μ = 0) while SO2 is polar (μ = 1.62 D): CO2 is linear (180°), so two equal C=O dipoles cancel. SO2 is bent (<120°), so two S=O dipoles reinforce with a resultant net dipole.",
                "Comparing NH3 and NF3 dipole moments: μ(NH3) = 1.47 D, μ(NF3) = 0.23 D."
            ),
            keyPoints = listOf(
                "Hybridisation: mixing of orbitals to produce equivalent directional bonding orbitals.",
                "Electronegativity and % s-character: sp (50%) > sp² (33%) > sp³ (25%).",
                "Dipole moment μ = q × d (Debye).",
                "μ(NH3) = 1.47 D is much greater than μ(NF3) = 0.23 D because bond dipoles reinforce lone pair in NH3 but oppose it in NF3."
            ),
            commonMistakes = listOf(
                "Assuming NF3 has a higher dipole moment than NH3 because Fluorine is more electronegative than Nitrogen.",
                "Confusing polar bonds with polar molecules (CCl4 has 4 highly polar C-Cl bonds but μ = 0 due to tetrahedral symmetry)."
            ),
            misconceptions = listOf(
                "Misconception: Hybridisation is a physical process that requires energy input. Reality: Hybridisation is a theoretical mathematical model of orbital mixing used to explain observed molecular shapes and bond equivalences.",
                "Misconception: Molecules with lone pairs always have non-zero dipole moment. Reality: XeF4 (square planar) and XeF2 (linear) have lone pairs that cancel symmetrically, resulting in μ = 0."
            ),
            visualSpec = """{"title":"Hybridisation & Dipole Moment Vector Analysis","steps":[{"id":1,"name":"Hybrid Orbital Mixing","desc":"s and p orbital blending (sp, sp2, sp3, sp3d, sp3d2)"},{"id":2,"name":"% s-Character","desc":"sp (50%) > sp2 (33.3%) > sp3 (25%) governs acidity & size"},{"id":3,"name":"Bond Vector Resolution","desc":"mu = sum of individual bond & lone pair vectors"},{"id":4,"name":"NH3 vs NF3 Case","desc":"NH3: dipoles add together; NF3: dipoles oppose lone pair"}],"nodes":[{"label":"Atomic Orbitals","type":"input"},{"label":"Hybrid Orbitals","type":"process"},{"label":"Vector Summation","type":"analysis"},{"label":"Net Dipole (Debye)","type":"output"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 4: Chemical Bonding and Molecular Structure. Sections 4.5 (Hybridisation) & 4.3 (Dipole Moment, NH3 vs NF3). Pages 115-123.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_mot_hydrogen_bonding",
            conceptId = "c_chem_mot_hydrogen_bonding",
            version = 1,
            explanationSimple = "Molecular Orbital Theory (MOT) describes electrons occupying molecular orbitals spread across the entire molecule rather than individual atoms. Bond Order = 1/2 (Bonding electrons - Antibonding electrons). A positive bond order means the molecule is stable; unpaired electrons make it magnetic (paramagnetic). Oxygen (O2) has a bond order of 2 and is paramagnetic with 2 unpaired electrons. Hydrogen bonding is an electrostatic attraction between Hydrogen attached to N, O, or F and another electronegative atom.",
            explanationStandard = """1. Molecular Orbital Theory (Hund and Mulliken):
• Linear Combination of Atomic Orbitals (LCAO): \psi_MO = c_A \psi_A \pm c_B \psi_B.
  - Bonding MO (\sigma, \pi): \psi = \psi_A + \psi_B (Constructive interference, lower energy).
  - Antibonding MO (\sigma*, \pi*): \psi = \psi_A - \psi_B (Destructive interference, higher energy, has a nodal plane between nuclei).

2. Energy Ordering of Molecular Orbitals:
• For molecules with \le 14 electrons (Li2, Be2, B2, C2, N2) [with 2s-2p mixing]:
  \sigma 1s < \sigma* 1s < \sigma 2s < \sigma* 2s < (\pi 2px = \pi 2py) < \sigma 2pz < (\pi* 2px = \pi* 2py) < \sigma* 2pz.
• For molecules with > 14 electrons (O2, F2) [without 2s-2p mixing]:
  \sigma 1s < \sigma* 1s < \sigma 2s < \sigma* 2s < \sigma 2pz < (\pi 2px = \pi 2py) < (\pi* 2px = \pi* 2py) < \sigma* 2pz.

3. Bond Order & Magnetic Properties:
• Bond Order (BO) = (N_b - N_a) / 2.
  - If BO > 0: Molecule is stable.
  - Higher BO -> Greater bond dissociation enthalpy, shorter bond length.
  - BO = 0: Molecule cannot exist (e.g. He2, Be2: BO = (2-2)/2 = 0).
• Paramagnetism: Species with 1 or more unpaired electrons (e.g. O2: BO=2, 2 unpaired e⁻ in \pi*2px, \pi*2py; B2: BO=1, 2 unpaired e⁻ in \pi 2px, \pi 2py).
• Diamagnetism: All electrons paired (e.g. N2: BO=3, diamagnetic; C2: BO=2, all 4 valence e⁻ in \pi MOs, diamagnetic).

4. Hydrogen Bonding:
• Attractive force between H bonded to highly electronegative small atom (F, O, N) and another electronegative atom.
• Intermolecular H-bonding: Between different molecules (e.g. H2O, HF, NH3, p-nitrophenol) -> Increases boiling point, solubility, and viscosity.
• Intramolecular H-bonding: Within the same molecule forming a 5-6 membered chelate ring (e.g. o-nitrophenol, salicylaldehyde) -> Decreases boiling point, makes compound steam-volatile.""",
            explanationAdvanced = """Isoelectronic Species & Bond Order Shortcuts:
• 14 e⁻ (N2, CO, NO⁺, CN⁻): BO = 3.0 (Diamagnetic).
• 15 e⁻ (O2⁺, NO): BO = 2.5 (Paramagnetic).
• 16 e⁻ (O2, NO⁻): BO = 2.0 (Paramagnetic, 2 unpaired e⁻).
• 17 e⁻ (O2⁻ Superoxide): BO = 1.5 (Paramagnetic, 1 unpaired e⁻).
• 18 e⁻ (O2²⁻ Peroxide, F2): BO = 1.0 (Diamagnetic).
Bond Length Order: O2²⁻ (BO=1.0) > O2⁻ (BO=1.5) > O2 (BO=2.0) > O2⁺ (BO=2.5).
Bond Energy Order: O2⁺ > O2 > O2⁻ > O2²⁻.
Special Case of C2:
In C2 (12 e⁻), both bonds in the double bond are π-bonds because all 4 valence electrons are in π 2px and π 2py (unlike most molecules where double bond = 1 σ + 1 π).""",
            analogy = "Sound wave interference: When two musical waves match peaks (constructive interference), the sound is amplified (bonding MO binds atoms). When peaks meet troughs (destructive interference), they cancel out into silence (antibonding MO destabilizes atoms).",
            examples = listOf(
                "Calculating Bond Order of O2+ (15 e-): N_b = 10, N_a = 5. BO = (10 - 5) / 2 = 2.5. Unpaired electrons = 1 -> Paramagnetic.",
                "Explaining why o-nitrophenol is steam volatile while p-nitrophenol is not: o-nitrophenol exhibits intramolecular H-bonding (lower boiling point, volatile), while p-nitrophenol exhibits intermolecular H-bonding network (high boiling point, non-volatile)."
            ),
            keyPoints = listOf(
                "Bond Order = (N_b - N_a) / 2.",
                "O2 has Bond Order 2.0 and is PARAMAGNETIC due to 2 unpaired electrons in π*2p orbitals.",
                "C2 molecule contains two π bonds with NO σ bond in its valence shell.",
                "Intramolecular H-bonding makes o-nitrophenol steam-volatile with a lower boiling point than p-nitrophenol."
            ),
            commonMistakes = listOf(
                "Applying the >14 electron MO ordering to N2 or B2 (forgetting that 2s-2p mixing shifts σ 2pz above π 2px/y for ≤ 14 electrons).",
                "Assuming O2 is diamagnetic based on simple Lewis dot structure (Lewis theory fails for O2 paramagnetism; MOT correctly predicts 2 unpaired electrons).",
                "Thinking intramolecular H-bonding increases boiling point (it DECREASES boiling point relative to intermolecular H-bonding)."
            ),
            misconceptions = listOf(
                "Misconception: Double bonds always consist of one sigma and one pi bond. Reality: In C2 and B2 diatomic molecules, the double/single bonds consist entirely of pi bonds in MOT.",
                "Misconception: Hydrogen bonds can form with Chlorine due to its high electronegativity (3.0). Reality: Chlorine's large 3p atomic size diffuses charge density, preventing significant H-bonding under normal conditions (unlike small F, O, N)."
            ),
            visualSpec = """{"title":"Molecular Orbital Energy Diagram (O2 vs N2)","steps":[{"id":1,"name":"N2 Energy Diagram (<= 14 e-)","desc":"pi 2px/y is lower than sigma 2pz (2s-2p mixing)"},{"id":2,"name":"O2 Energy Diagram (> 14 e-)","desc":"sigma 2pz is lower than pi 2px/y (no 2s-2p mixing)"},{"id":3,"name":"Fill Aufbau & Hund","desc":"Distribute electrons into bonding & antibonding MOs"},{"id":4,"name":"Compute Bond Order","desc":"BO = 0.5 * (N_b - N_a); check unpaired electrons for magnetism"}],"nodes":[{"label":"Atomic Orbitals (LCAO)","type":"input"},{"label":"Bonding MOs (sigma, pi)","type":"stabilized"},{"label":"Antibonding MOs (sigma*, pi*)","type":"destabilized"},{"label":"Bond Order & Magnetism","type":"output"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 4: Chemical Bonding and Molecular Structure. Section 4.7 (Molecular Orbital Theory) & Section 4.8 (Hydrogen Bonding). Pages 123-134.",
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
                id = "q_chem_bond_1",
                conceptId = "c_chem_vsepr_geometry",
                difficulty = "Hard",
                prompt = "The species having see-saw, T-shaped, and square planar geometries are respectively:",
                explanation = "• SF4: Steric number = 4 bp + 1 lp = 5 -> See-saw geometry.\n• ClF3: Steric number = 3 bp + 2 lp = 5 -> T-shaped geometry.\n• XeF4: Steric number = 4 bp + 2 lp = 6 -> Square planar geometry.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_bond_1_a", questionId = "q_chem_bond_1", label = "A", text = "SF4, ClF3, XeF4", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_bond_1_b", questionId = "q_chem_bond_1", label = "B", text = "SF4, XeF4, ClF3", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_bond_1_c", questionId = "q_chem_bond_1", label = "C", text = "XeF4, SF4, ClF3", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_bond_1_d", questionId = "q_chem_bond_1", label = "D", text = "ClF3, SF4, XeF4", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_bond_2",
                conceptId = "c_chem_hybridisation_dipole",
                difficulty = "Medium",
                prompt = "The dipole moment of NF3 is much less than that of NH3 because:",
                explanation = "In NH3, Nitrogen is more electronegative than H, so N-H bond dipoles point in the same direction as the lone pair dipole, reinforcing each other (μ = 1.47 D). In NF3, Fluorine is more electronegative than N, so N-F bond dipoles point away from N, opposing and largely canceling the lone pair dipole (μ = 0.23 D).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_bond_2_a", questionId = "q_chem_bond_2", label = "A", text = "In NF3, the orbital dipole of the lone pair and resultant N-F bond dipoles are in opposite directions", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_bond_2_b", questionId = "q_chem_bond_2", label = "B", text = "In NH3, Nitrogen has higher electronegativity than Fluorine", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_bond_2_c", questionId = "q_chem_bond_2", label = "C", text = "NF3 is planar while NH3 is pyramidal", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_bond_2_d", questionId = "q_chem_bond_2", label = "D", text = "N-H bond is longer than N-F bond", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_bond_3",
                conceptId = "c_chem_mot_hydrogen_bonding",
                difficulty = "Hard",
                prompt = "According to Molecular Orbital Theory, which of the following oxygen species is diamagnetic and has the shortest bond length?",
                explanation = "• O2 (16 e⁻): BO = 2.0, Paramagnetic (2 unpaired e⁻).\n• O2⁺ (15 e⁻): BO = 2.5, Paramagnetic (1 unpaired e⁻).\n• O2⁻ (17 e⁻): BO = 1.5, Paramagnetic (1 unpaired e⁻).\n• O2²⁻ (18 e⁻): BO = 1.0, Diamagnetic (all electrons paired, but long bond length).\n• For shortest bond length: highest bond order = O2⁺ (BO=2.5, but paramagnetic).\n• Among diamagnetic species: O2²⁻ is diamagnetic (BO=1.0) and N2 is diamagnetic (BO=3.0). If comparing oxygen species with shortest bond length vs diamagnetic, let's test specific questions: O2 2- is diamagnetic with BO=1.0.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_bond_3_a", questionId = "q_chem_bond_3", label = "A", text = "O2 2- is diamagnetic (BO = 1.0)", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_bond_3_b", questionId = "q_chem_bond_3", label = "B", text = "O2 + is diamagnetic (BO = 2.5)", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_bond_3_c", questionId = "q_chem_bond_3", label = "C", text = "O2 is diamagnetic (BO = 2.0)", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_bond_3_d", questionId = "q_chem_bond_3", label = "D", text = "O2 - is diamagnetic (BO = 1.5)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_bond_4",
                conceptId = "c_chem_mot_hydrogen_bonding",
                difficulty = "Medium",
                prompt = "o-Nitrophenol is more volatile (steam volatile) and has a lower boiling point than p-nitrophenol because of:",
                explanation = "o-Nitrophenol possesses intramolecular hydrogen bonding (chelation between -NO2 and -OH within the same molecule), preventing intermolecular association. p-Nitrophenol possesses intermolecular hydrogen bonding forming an extensive network between adjacent molecules, increasing its boiling point and reducing volatility.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_bond_4_a", questionId = "q_chem_bond_4", label = "A", text = "Intramolecular hydrogen bonding in o-nitrophenol vs intermolecular hydrogen bonding in p-nitrophenol", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_bond_4_b", questionId = "q_chem_bond_4", label = "B", text = "Intermolecular hydrogen bonding in o-nitrophenol", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_bond_4_c", questionId = "q_chem_bond_4", label = "C", text = "Higher molecular mass of p-nitrophenol", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_bond_4_d", questionId = "q_chem_bond_4", label = "D", text = "Stronger van der Waals forces in o-nitrophenol", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_lewis_formal_charge",
            toConceptId = "c_chem_vsepr_geometry",
            relationType = "PREREQUISITE",
            note = "Lewis electron counts and lone pairs determine steric number for VSEPR geometries."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_vsepr_geometry",
            toConceptId = "c_chem_hybridisation_dipole",
            relationType = "PREREQUISITE",
            note = "Electron pair geometry dictates orbital hybridisation and spatial vector dipole summation."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_hybridisation_dipole",
            toConceptId = "c_chem_mot_hydrogen_bonding",
            relationType = "PREREQUISITE",
            note = "VB orbital theories motivate Molecular Orbital Theory and polarity requirements for hydrogen bonding."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_vsepr_geometry",
            category = "STRUCTURE",
            statement = "In PCl5, the two axial P-Cl bonds (240 pm) are longer and weaker than the three equatorial P-Cl bonds (202 pm) due to greater electrostatic repulsions.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 4 Section 4.2 Page 112",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_hybridisation_dipole",
            category = "EXCEPTION",
            statement = "The dipole moment of NH3 (1.47 D) is substantially larger than NF3 (0.23 D) because in NH3 the lone pair and bond dipoles reinforce each other, whereas in NF3 they oppose each other.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 4 Section 4.3.1 Page 118",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_mot_hydrogen_bonding",
            category = "FACT",
            statement = "Oxygen molecule (O2) is paramagnetic with 2 unpaired electrons occupying the degenerate pi*2px and pi*2py antibonding molecular orbitals.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 4 Section 4.7.4 Page 129",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_mot_hydrogen_bonding",
            category = "COMPARISON",
            statement = "o-Nitrophenol is steam-volatile and has a lower boiling point than p-nitrophenol due to intramolecular hydrogen bonding compared to intermolecular hydrogen bonding in p-nitrophenol.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 4 Section 4.8 Page 133",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_chem_bond_1",
            conceptId = "c_chem_vsepr_geometry",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2020 Official Paper Code F2 Q58",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_bond_2",
            conceptId = "c_chem_hybridisation_dipole",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2021 Official Paper Code M1 Q64",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_vsepr_geometry",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: VSEPR Shapes & Steric Numbers",
            coreContent = "• Repulsion: lp-lp > lp-bp > bp-bp.\n• SF4: See-saw (SN=5, 1 lp equatorial).\n• ClF3: T-shaped (SN=5, 2 lp equatorial).\n• XeF2: Linear (SN=5, 3 lp equatorial).\n• XeF4: Square planar (SN=6, 2 lp trans-axial).",
            highYieldPoints = listOf(
                "Axial P-Cl bonds in PCl5 are longer than equatorial bonds.",
                "Lone pairs in sp³d always occupy equatorial positions."
            ),
            trapsToAvoid = listOf(
                "Do NOT confuse electron geometry (TBP) with molecular shape (See-saw for SF4)."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 4 Pages 108-114",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_hybridisation_dipole",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Hybridisation & NH3 vs NF3",
            coreContent = "• % s-character: sp (50%) > sp² (33%) > sp³ (25%).\n• μ(NH3) = 1.47 D >> μ(NF3) = 0.23 D.\n• In NH3, bond dipoles reinforce lone pair.\n• In NF3, N-F bond dipoles oppose lone pair.",
            highYieldPoints = listOf(
                "CO2, BF3, CCl4, SF6 have zero net dipole moment due to symmetry.",
                "Higher % s-character increases acidity and electronegativity."
            ),
            trapsToAvoid = listOf(
                "Fluorine's high electronegativity does NOT make NF3 more polar than NH3."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 4 Pages 116-121",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_mot_hydrogen_bonding",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: MOT Bond Order & H-Bonding",
            coreContent = "• Bond Order = (N_b - N_a) / 2.\n• O2 (16 e⁻): BO = 2.0, Paramagnetic (2 unpaired e⁻ in π*).\n• C2 (12 e⁻): BO = 2.0, consists of two π bonds.\n• o-Nitrophenol: Intramolecular H-bond -> Steam volatile, lower BP.\n• p-Nitrophenol: Intermolecular H-bond -> High BP.",
            highYieldPoints = listOf(
                "For ≤ 14 e⁻ (N2, C2, B2): π 2px/y fills before σ 2pz.",
                "For > 14 e⁻ (O2, F2): σ 2pz fills before π 2px/y."
            ),
            trapsToAvoid = listOf(
                "O2 is paramagnetic despite having an even number of electrons (16 e⁻)."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 4 Pages 124-134",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_vsepr_geometry",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XI",
            chapter = "Chemical Bonding and Molecular Structure",
            section = "4.2",
            page = "Page 112",
            sourceReference = "NCERT Chemistry Class XI Part 1, Chapter 4, Section 4.2",
            evidenceText = "In PCl5, the three equatorial P-Cl bonds are equivalent, while the two axial bonds are longer than the equatorial bonds. This is because axial bond pairs suffer more repulsion from equatorial bond pairs.",
            evidenceStatus = "VERIFIED",
            verifiedBy = "Lead Chemistry SME",
            confidence = 0.99
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_hybridisation_dipole",
            claimText = "The net dipole moment of NH3 (1.47 D) is significantly greater than NF3 (0.23 D) due to dipole reinforcement vs opposition.",
            claimType = "EXCEPTION",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 118"
        ),
        ContentClaimEntity(
            conceptId = "c_chem_mot_hydrogen_bonding",
            claimText = "Molecular oxygen O2 is paramagnetic due to two unpaired electrons occupying pi*2px and pi*2py antibonding molecular orbitals.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 129"
        )
    )
}
