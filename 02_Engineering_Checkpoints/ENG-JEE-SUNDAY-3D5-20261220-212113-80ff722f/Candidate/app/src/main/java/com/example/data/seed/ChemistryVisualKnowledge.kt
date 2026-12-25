package com.example.data.seed

import com.example.data.model.ChemistryRevisionSnippet
import com.example.data.model.ChemistrySubDiscipline
import com.example.data.model.ChemistryVisualSpec

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 4D
 * CHEMISTRY VISUAL LEARNING SPECS & MULTI-TIER RAPID REVISION KNOWLEDGE
 *
 * Provides:
 * 1. Rich interactive Visual Specs for standard Chemistry representations
 *    (Electrochemical cells, Arrhenius energy diagrams, First/Zero order plots,
 *    Coordination CFSE splitting, Periodic trend lattices, Raoult's phase diagrams)
 * 2. Multi-Tier Spaced Revision Snippets:
 *    - 30 SECONDS (Formulas, high-yield facts, traps)
 *    - 2 MINUTES (Core structure, rules, mechanism)
 *    - 5 MINUTES (Complete high-yield synthesis, PYQ mastery)
 * ============================================================================
 */
object ChemistryVisualKnowledge {

    val VISUAL_SPECS: List<ChemistryVisualSpec> = listOf(
        ChemistryVisualSpec(
            conceptId = "c_chem_nernst_equation",
            title = "Galvanic (Daniell) Cell & Standard Hydrogen Electrode (SHE)",
            visualType = "ELECTROCHEMICAL_CELL",
            diagramNodes = listOf(
                "Anode (Zn Half-Cell): Zn(s) -> Zn2+(aq) + 2e- (Oxidation, negative polarity)",
                "Cathode (Cu Half-Cell): Cu2+(aq) + 2e- -> Cu(s) (Reduction, positive polarity)",
                "Salt Bridge (KCl in Agar-Agar): Maintains electrical neutrality by ion migration (Cl- to anode, K+ to cathode)",
                "External Circuit: Electrons flow from Anode (Zn) to Cathode (Cu); Conventional current flows Cu to Zn"
            ),
            diagramSteps = listOf(
                "Step 1: Oxidation occurs at Zn anode, releasing electrons into the metal electrode.",
                "Step 2: Electrons travel through the external voltmeter wire toward the Cu cathode.",
                "Step 3: Cu2+ ions from the aqueous solution accept electrons at the cathode surface and deposit as Cu metal.",
                "Step 4: Salt bridge prevents charge accumulation: Cl- neutralizes excess Zn2+, K+ neutralizes depleted SO4(2-)."
            ),
            keyAnnotations = listOf(
                "E0_cell = E0_cathode - E0_anode = +0.34 V - (-0.76 V) = +1.10 V at standard state (1 M, 298 K)",
                "Standard Hydrogen Electrode (SHE): Assigned E0 = 0.00 V at all temperatures, Pt|H2(g, 1 bar)|H+(aq, 1 M)"
            ),
            examCallouts = listOf(
                "NEET High-Yield Trap: Electrons flow Anode -> Cathode, but current flows Cathode -> Anode!",
                "If external counter-EMF > 1.10 V, the cell reverses and operates as an electrolytic cell!"
            )
        ),

        ChemistryVisualSpec(
            conceptId = "c_chem_arrhenius_equation",
            title = "Reaction Coordinate & Arrhenius Activation Energy (Ea) Profile",
            visualType = "ENERGY_DIAGRAM",
            diagramNodes = listOf(
                "Reactants Ground State (Energy E_r)",
                "Transition State / Activated Complex (Peak Energy E_th)",
                "Products Ground State (Energy E_p)",
                "Catalyzed Transition State (Lowered Peak Energy E_th,cat)"
            ),
            diagramSteps = listOf(
                "Step 1: Reactant molecules collide with kinetic energy. Only collisions with E >= E_th and proper orientation react.",
                "Step 2: Activated complex forms at the peak of the potential energy barrier (Activation Energy E_a = E_th - E_r).",
                "Step 3: Transition state breaks down into products, releasing energy. Delta H = E_p - E_r (exothermic if E_p < E_r).",
                "Step 4: Catalyst provides an alternate pathway with lower activation energy (E_a,cat < E_a), increasing rate constant k exponentially."
            ),
            keyAnnotations = listOf(
                "Arrhenius plot: ln k vs 1/T yields a straight line with slope = -E_a / R and intercept = ln A",
                "Catalyst changes BOTH forward and reverse E_a equally; Delta H and equilibrium constant K remain UNCHANGED!"
            ),
            examCallouts = listOf(
                "NEET Rule: A catalyst NEVER alters Delta G, Delta H, or equilibrium constant K!",
                "Higher activation energy means a slower reaction and greater temperature sensitivity."
            )
        ),

        ChemistryVisualSpec(
            conceptId = "c_chem_integrated_rate_laws",
            title = "Zero-Order vs First-Order Kinetics Linearization Graphs",
            visualType = "KINETICS_GRAPH",
            diagramNodes = listOf(
                "Zero Order: [A]_t vs Time (t) -> Straight line with slope = -k and intercept = [A]_0",
                "First Order: ln[A]_t vs Time (t) -> Straight line with slope = -k and intercept = ln[A]_0",
                "First Order: log10[A]_t vs Time (t) -> Straight line with slope = -k/2.303",
                "Half-life plots: Zero order t_1/2 proportional to [A]_0; First order t_1/2 is CONSTANT (independent of [A]_0)"
            ),
            diagramSteps = listOf(
                "Step 1: Check unit of rate constant k (Zero: mol L^-1 s^-1; First: s^-1; Second: L mol^-1 s^-1).",
                "Step 2: Plot reactant concentration versus time to distinguish between linear decline (zero-order) and exponential decay (first-order).",
                "Step 3: Determine half-life: If doubling [A]_0 doubles half-life -> Zero order; If half-life is invariant -> First order."
            ),
            keyAnnotations = listOf(
                "Zero-order: [A]_t = [A]_0 - kt, t_completion = [A]_0 / k",
                "First-order: [A]_t = [A]_0 e^-kt, t_half = 0.693 / k, t_99.9% = 10 x t_half"
            ),
            examCallouts = listOf(
                "NEET Frequent Question: For a 1st order reaction, time required for 99.9% completion is 10 times the half-life (t_99.9% = 10 x t_1/2)!"
            )
        ),

        ChemistryVisualSpec(
            conceptId = "c_chem_crystal_field_theory",
            title = "Crystal Field Splitting: Octahedral (Oh) vs Tetrahedral (Td) Geometries",
            visualType = "COORDINATION_GEOMETRY",
            diagramNodes = listOf(
                "Degenerate d-orbitals in free gaseous ion (dxy, dyz, dxz, dx2-y2, dz2)",
                "Octahedral Splitting (Delta_o): Lower t2g triplet (dxy, dyz, dxz at -0.4 Delta_o), Upper eg doublet (dx2-y2, dz2 at +0.6 Delta_o)",
                "Tetrahedral Splitting (Delta_t): Lower e doublet (dx2-y2, dz2 at -0.6 Delta_t), Upper t2 triplet (dxy, dyz, dxz at +0.4 Delta_t)",
                "Spectrochemical Series: I- < Br- < S2- < Cl- < F- < OH- < C2O4(2-) < H2O < NH3 < en < CN- < CO"
            ),
            diagramSteps = listOf(
                "Step 1: In octahedral field, ligands approach along Cartesian axes (x, y, z), repelling axial dx2-y2 and dz2 orbitals higher into eg.",
                "Step 2: Inter-axial dxy, dyz, dxz orbitals experience less electrostatic repulsion and stabilize into lower energy t2g.",
                "Step 3: Pairing energy (P) comparison: If Delta_o > P (strong field ligands like CN-, CO), pairing occurs -> Low Spin / Inner orbital.",
                "Step 4: If Delta_o < P (weak field ligands like halides, H2O), Hund's rule applies -> High Spin / Outer orbital.",
                "Step 5: Tetrahedral splitting is always weak field (Delta_t = (4/9) Delta_o < P), thus tetrahedral complexes are ALWAYS High Spin."
            ),
            keyAnnotations = listOf(
                "Octahedral CFSE = [-0.4 x n(t2g) + 0.6 x n(eg)] Delta_o + mP",
                "Tetrahedral CFSE = [-0.6 x n(e) + 0.4 x n(t2)] Delta_t",
                "Delta_t = 4/9 Delta_o (tetrahedral complexes NEVER form low spin complexes)"
            ),
            examCallouts = listOf(
                "NEET Must-Know: [Fe(CN)6]3- is low-spin paramagnetic (1 unpaired electron), while [Fe(H2O)6]3+ is high-spin paramagnetic (5 unpaired electrons)!"
            )
        ),

        ChemistryVisualSpec(
            conceptId = "c_chem_raoults_law",
            title = "Vapor Pressure Phase Diagrams & Ideal vs Non-Ideal Solutions",
            visualType = "SOLUTION_PROPERTY",
            diagramNodes = listOf(
                "Ideal Solution: P_total = P_A + P_B = chi_A P0_A + chi_B P0_B (Linear vapor pressure plot, Delta H_mix = 0, Delta V_mix = 0)",
                "Positive Deviation: P_total > Raoult's prediction (A-B interactions < A-A, B-B; Delta H_mix > 0, Delta V_mix > 0; Minimum Boiling Azeotrope)",
                "Negative Deviation: P_total < Raoult's prediction (A-B interactions > A-A, B-B via H-bonding; Delta H_mix < 0, Delta V_mix < 0; Maximum Boiling Azeotrope)"
            ),
            diagramSteps = listOf(
                "Step 1: Pure liquid A has vapor pressure P0_A; pure liquid B has vapor pressure P0_B.",
                "Step 2: Mixing creates A-B intermolecular interactions. If equal to pure components, straight linear Raoult line results (e.g. Benzene + Toluene).",
                "Step 3: If A-B forces are weaker (Ethanol + Acetone), molecules escape more readily into vapor -> Positive deviation.",
                "Step 4: If stronger forces form (Chloroform + Acetone via H-bonding), vapor pressure drops -> Negative deviation."
            ),
            keyAnnotations = listOf(
                "Positive Deviation Examples: Ethanol + Acetone, Ethanol + Water, CS2 + Acetone",
                "Negative Deviation Examples: Chloroform + Acetone, HNO3 + Water (68% HNO3 max boiling azeotrope), HCl + Water"
            ),
            examCallouts = listOf(
                "NEET High-Yield Trap: Minimum boiling azeotrope corresponds to POSITIVE deviation from Raoult's law; Maximum boiling azeotrope corresponds to NEGATIVE deviation!"
            )
        )
    )

    val REVISION_SNIPPETS: List<ChemistryRevisionSnippet> = listOf(
        // Chapter 1: Some Basic Concepts
        ChemistryRevisionSnippet(
            conceptId = "c_chem_mole_concept",
            conceptName = "Mole Concept & Stoichiometry",
            chapterId = ChemistryBasicConceptsChapterData.CHAPTER_ID,
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            rapidRecall30s = listOf(
                "1 mole = 6.022 x 10^23 particles = 22.4 L at STP (1 atm, 273.15 K) or 22.7 L at standard bar STP.",
                "Molarity M = (w_B x 1000)/(M_B x V_mL) [Temperature dependent].",
                "Molality m = (w_B x 1000)/(M_B x W_A) [Temperature independent].",
                "Mole fraction chi_A + chi_B = 1 [Unitless, temp independent]."
            ),
            summary2m = listOf(
                "Limiting Reagent: The reactant consumed completely first in a balanced reaction determines the theoretical yield of products.",
                "To find limiting reagent: Divide given moles by respective stoichiometric coefficients; the smallest value is the limiting reagent.",
                "Mass percent = (Mass of solute / Total mass of solution) x 100.",
                "Parts per million (ppm) = (Mass of component / Total mass of solution) x 10^6."
            ),
            deepReview5m = listOf(
                "Molarity vs Molality conversion: m = (1000 x M) / (1000 x d - M x M_B) where d is density of solution in g/mL.",
                "Law of Definite Proportions (Proust): A compound always contains exact same proportion of elements by mass.",
                "Law of Multiple Proportions (Dalton): When two elements combine to form multiple compounds, masses of one combining with fixed mass of other are in small whole number ratios.",
                "Gay-Lussac's Law: Gaseous reactants and products bear simple whole-number ratios by volume at constant T and P."
            )
        ),

        // Chapter 11: Solutions
        ChemistryRevisionSnippet(
            conceptId = "c_chem_colligative_properties",
            conceptName = "Colligative Properties & van 't Hoff Factor",
            chapterId = ChemistrySolutionsChapterData.CHAPTER_ID,
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            rapidRecall30s = listOf(
                "Colligative properties depend ONLY on number of solute particles, not on their identity.",
                "Four Colligative Properties: RLVP ((P0-P)/P0 = i*chi_B), Boiling Point Elevation (Delta Tb = i*Kb*m), Freezing Point Depression (Delta Tf = i*Kf*m), Osmotic Pressure (pi = i*C*R*T).",
                "van 't Hoff factor: i = 1 + (n - 1)*alpha for dissociation; i = 1 + (1/n - 1)*beta for association.",
                "For non-electrolytes (glucose, urea, sucrose), i = 1."
            ),
            summary2m = listOf(
                "Osmotic Pressure (pi = iCRT) is the BEST method to determine molar masses of polymers and biomolecules because measurements are conducted at room temperature and molarity is used.",
                "Isotonic solutions have equal osmotic pressure (pi_1 = pi_2); Hypertonic causes crenation (cell shrinks), Hypotonic causes hemolysis (cell bursts).",
                "Kb (ebullioscopic) and Kf (cryoscopic) constants depend SOLELY on the solvent, calculated from latent heats of vaporization and fusion."
            ),
            deepReview5m = listOf(
                "Abnormal molar masses: When dissociation occurs, observed particle count increases, colligative property increases, and experimental molar mass is LOWER than calculated.",
                "When association occurs (e.g. Acetic acid dimerizing in benzene via hydrogen bonding, i = 0.5), experimental molar mass is HIGHER.",
                "Reverse Osmosis (Desalination): When hydrostatic pressure applied to solution > osmotic pressure, pure solvent flows from solution to pure solvent through a semipermeable membrane (cellulose acetate)."
            )
        ),

        // Chapter 12: Electrochemistry
        ChemistryRevisionSnippet(
            conceptId = "c_chem_nernst_equation",
            conceptName = "Nernst Equation & Cell Potential",
            chapterId = ChemistryElectrochemistryChapterData.CHAPTER_ID,
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            rapidRecall30s = listOf(
                "E_cell = E0_cell - (0.0591/n) log10 Q at 298 K.",
                "E0_cell = E0_cathode (reduction) - E0_anode (reduction).",
                "Delta G0 = -n F E0_cell = -2.303 R T log10 K_c (F = 96500 C/mol e-).",
                "For spontaneous galvanic cell: E0_cell > 0, Delta G0 < 0."
            ),
            summary2m = listOf(
                "Anode is negative in Galvanic cell (oxidation site), positive in Electrolytic cell.",
                "Kohlrausch's Law: Limiting molar conductivity of an electrolyte is sum of individual ionic contributions: Lambda0_m = nu_+ * lambda0_+ + nu_- * lambda0_-.",
                "Faraday's First Law: Mass deposited w = Z * I * t = (E * I * t) / 96500 where E is equivalent weight = Molar mass / Valency factor."
            ),
            deepReview5m = listOf(
                "Lead Storage Battery: Discharge reaction Pb(s) + PbO2(s) + 2H2SO4(aq) -> 2PbSO4(s) + 2H2O(l). During charging, reactions reverse and H2SO4 is regenerated.",
                "Fuel Cell (H2-O2): High efficiency (70%), pollution free. Anode: 2H2 + 4OH- -> 4H2O + 4e-; Cathode: O2 + 2H2O + 4e- -> 4OH-.",
                "Corrosion of Iron: Rust is hydrated ferric oxide Fe2O3.xH2O. Anode: Fe -> Fe2+ + 2e-; Cathode: O2 + 4H+ + 4e- -> 2H2O. Prevented by galvanization (sacrificial Zn coating)."
            )
        ),

        // Chapter 13: Kinetics
        ChemistryRevisionSnippet(
            conceptId = "c_chem_integrated_rate_laws",
            conceptName = "Chemical Kinetics & Integrated Rate Laws",
            chapterId = ChemistryChemicalKineticsChapterData.CHAPTER_ID,
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            rapidRecall30s = listOf(
                "Zero Order: k unit = mol L^-1 s^-1, [A]_t = [A]_0 - kt, t_1/2 = [A]_0 / (2k).",
                "First Order: k unit = s^-1, k = (2.303/t) log([A]_0/[A]_t), t_1/2 = 0.693 / k [independent of [A]_0].",
                "Arrhenius: log(k2/k1) = (Ea / 2.303R) * ((T2 - T1) / (T1*T2)).",
                "Order is experimental (can be fractional/zero); Molecularity is theoretical for elementary steps (integers 1, 2, 3 only)."
            ),
            summary2m = listOf(
                "Pseudo First Order Reaction: Reaction of higher order behaving as first order when one reactant is in huge excess (e.g. Acid hydrolysis of ethyl acetate: CH3COOC2H5 + H2O -> CH3COOH + C2H5OH, Rate = k'[ester]).",
                "Collision Theory: Rate = Z_AB * e^(-Ea/RT) * P where P is steric/probability orientation factor.",
                "Effect of Temperature: A 10 °C rise in temperature generally doubles or triples the reaction rate constant due to doubling the fraction of molecules with E >= Ea."
            ),
            deepReview5m = listOf(
                "Consecutive and complex reactions: Rate is governed by the SLOWEST step (Rate Determining Step - RDS).",
                "Radioactive decay follows pure first-order kinetics with decay constant lambda = 0.693 / t_half.",
                "Catalyst provides an alternate transition state with lower Ea, accelerating both forward and reverse rates equally without shifting the equilibrium position."
            )
        ),

        // Chapter 15: Coordination Compounds
        ChemistryRevisionSnippet(
            conceptId = "c_chem_crystal_field_theory",
            conceptName = "Coordination Compounds & Crystal Field Theory",
            chapterId = ChemistryCoordinationCompoundsChapterData.CHAPTER_ID,
            subDiscipline = ChemistrySubDiscipline.INORGANIC,
            rapidRecall30s = listOf(
                "IUPAC Nomenclature: Cation named first; ligands in alphabetical order; metal with -ate suffix if complex is anionic; oxidation state in Roman numerals.",
                "Spectrochemical series: Halides (weak) < H2O < NH3 < en < CN- < CO (strongest).",
                "Octahedral: lower t2g (3 orbitals), upper eg (2 orbitals).",
                "Spin-only magnetic moment mu = sqrt(n(n + 2)) BM where n = number of unpaired electrons."
            ),
            summary2m = listOf(
                "Werner's Theory: Primary valency is ionizable (satisfied by anions, equal to oxidation state); Secondary valency is non-ionizable (directional, satisfies coordination number).",
                "Isomerism: Ionization ([Co(NH3)5SO4]Br vs [Co(NH3)5Br]SO4), Linkage (ambidentate ligands NO2-/ONO-, SCN-/NCS-), Coordination, Geometrical (cis/trans), Optical (d/l pairs without plane of symmetry).",
                "Synergic Bonding in Metal Carbonyls: Ligand-to-metal sigma bond via CO lone pair donation + Metal-to-ligand pi back-bonding from filled metal d-orbital into empty pi* orbital of CO strengthens M-C bond and weakens C-O bond."
            ),
            deepReview5m = listOf(
                "Jahn-Teller Distortion: Any non-linear molecule in an electronically degenerate ground state undergoes geometric distortion to lower energy (strongly observed in d9 Cu2+ high spin and d4 Cr2+ high spin causing tetragonal elongation).",
                "Chelate Effect: Complexes formed by bidentate or polydentate chelating ligands (e.g. [Ni(en)3]2+, [Ca(EDTA)]2-) are vastly more stable than unidentate analogs due to favorable increase in entropy (Delta S > 0)."
            )
        )
    )

    fun getVisualSpecForConcept(conceptId: String): ChemistryVisualSpec? =
        VISUAL_SPECS.find { it.conceptId == conceptId }

    fun getRevisionSnippetForConcept(conceptId: String): ChemistryRevisionSnippet? =
        REVISION_SNIPPETS.find { it.conceptId == conceptId }
}
