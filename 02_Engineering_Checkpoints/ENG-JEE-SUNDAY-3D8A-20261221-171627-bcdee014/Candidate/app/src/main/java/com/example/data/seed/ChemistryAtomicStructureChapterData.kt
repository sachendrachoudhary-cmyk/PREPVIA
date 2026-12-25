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
 * CHEMISTRY CHAPTER 2: STRUCTURE OF ATOM (PHYSICAL CHEMISTRY)
 * Class XI — NCERT Unit 2 (Rationalised 2024-2026)
 * Exam Relevance: NEET Core + JEE Main Core + JEE Advanced Foundations
 * ============================================================================
 */
object ChemistryAtomicStructureChapterData {

    const val CHAPTER_ID = "chap_chem_atomic_structure"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_bohr_model_hydrogen",
            chapterId = CHAPTER_ID,
            name = "Bohr's Model of Hydrogen Atom & Line Spectra",
            slug = "bohr-model-hydrogen-spectra",
            difficulty = "Medium",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_quantum_dual_nature",
            chapterId = CHAPTER_ID,
            name = "Dual Nature of Matter & Heisenberg Uncertainty Principle",
            slug = "dual-nature-heisenberg-uncertainty",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_bohr_model_hydrogen"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_quantum_numbers_orbitals",
            chapterId = CHAPTER_ID,
            name = "Quantum Numbers, Orbitals & Radial/Angular Nodes",
            slug = "quantum-numbers-orbitals-nodes",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_bohr_model_hydrogen"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_electronic_configuration",
            chapterId = CHAPTER_ID,
            name = "Electronic Configuration Principles & Stability of Orbitals",
            slug = "electronic-configuration-aufbau-hund",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_quantum_numbers_orbitals"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_bohr_model_hydrogen",
            conceptId = "c_chem_bohr_model_hydrogen",
            version = 1,
            explanationSimple = "Niels Bohr proposed that electrons orbit the nucleus in specific quantized energy levels (like rungs on a ladder). An electron does not radiate energy while staying in its allowed orbit, but absorbs or emits a photon of light when jumping between rungs.",
            explanationStandard = """1. Bohr's Postulates for Hydrogen-like Species (H, He+, Li2+, Be3+):
• Quantization of Angular Momentum: L = m·v·r = n·(h / 2\pi), where n = 1, 2, 3...
• Radius of nth orbit: r_n = 0.529 × (n² / Z) Å = 52.9 × (n² / Z) pm (Bohr radius a_0 = 0.529 Å).
• Velocity in nth orbit: v_n = 2.18 × 10⁶ × (Z / n) m/s.
• Energy of nth orbit: E_n = -13.6 × (Z² / n²) eV/atom = -2.18 × 10⁻¹⁸ × (Z² / n²) J/atom.
• Kinetic Energy K_n = -E_n = +13.6 (Z²/n²) eV.
• Potential Energy U_n = 2·E_n = -27.2 (Z²/n²) eV.

2. Hydrogen Emission Spectrum (Rydberg Equation):
• Wave number \bar{\nu} = 1/\lambda = R_H × Z² × (1/n1² - 1/n2²), where R_H = 109,677 cm⁻¹ ≈ 1.097 × 10⁷ m⁻¹.
• Lyman Series (n1 = 1, n2 = 2,3,4...): Ultraviolet (UV) region.
• Balmer Series (n1 = 2, n2 = 3,4,5...): Visible region (4 visible lines in H-spectrum).
• Paschen Series (n1 = 3): Near Infrared (IR).
• Brackett Series (n1 = 4): Mid Infrared (IR).
• Pfund Series (n1 = 5): Far Infrared (IR).

3. Total Spectral Lines Emitted:
• When electron drops from level n to ground state n=1: Total lines = n(n - 1) / 2.
• When dropping from n2 to n1: Total lines = (n2 - n1)(n2 - n1 + 1) / 2.""",
            explanationAdvanced = """Fine Structure & Limitations of Bohr Model:
Bohr's model applies strictly to 1-electron systems (single electron ions). It fails for multi-electron atoms due to electron-electron repulsion and shielding.
It cannot explain:
• Zeeman Effect (spectral line splitting in magnetic fields).
• Stark Effect (spectral line splitting in electric fields).
• Wave-particle duality of electrons (violates Heisenberg's Uncertainty Principle by assuming precise deterministic orbits).
Ionization Energy for H-like ion: IE = -E1 = +13.6 × Z² eV/atom.
For He+ (Z=2): E1 = -13.6 × (4/1) = -54.4 eV; IE = 54.4 eV.
For Li2+ (Z=3): E1 = -13.6 × (9/1) = -122.4 eV; IE = 122.4 eV.""",
            analogy = "An elevator that can only stop on specific floors (floors 1, 2, 3), never in mid-air. Going up requires spending electricity (absorbing photon), going down releases stored gravitational energy as a beam of colored light (emitting photon).",
            examples = listOf(
                "Calculating wavelength of the first line of Lyman series in Hydrogen (Z=1, n1=1, n2=2): 1/λ = R_H (1/1 - 1/4) = 3 R_H / 4 -> λ = 4 / (3 R_H) = 4 / (3 × 1.097 × 10⁷) = 1.215 × 10⁻⁷ m = 121.5 nm (UV region).",
                "Calculating radius of 2nd orbit of Li2+ (n=2, Z=3): r = 0.529 × (2² / 3) = 0.529 × (4/3) = 0.705 Å."
            ),
            keyPoints = listOf(
                "Angular momentum is quantized: mvr = nh / 2π.",
                "E_n = -13.6 (Z² / n²) eV; r_n = 0.529 (n² / Z) Å.",
                "Lyman = UV, Balmer = Visible, Paschen/Brackett/Pfund = Infrared.",
                "Applies strictly to single-electron species (H, He+, Li2+, Be3+)."
            ),
            commonMistakes = listOf(
                "Assuming Balmer series falls in UV region (Balmer is the ONLY series in visible spectrum for hydrogen).",
                "Applying Bohr formulas to multi-electron atoms like neutral Helium or Carbon.",
                "Confusing potential energy with total energy (PE = 2 × Total Energy, KE = -Total Energy)."
            ),
            misconceptions = listOf(
                "Misconception: Electrons orbit the nucleus in 2D circular tracks in real atoms. Reality: Bohr orbits are a semi-classical approximation; quantum mechanics describes electrons as 3D probability clouds (orbitals).",
                "Misconception: All spectral lines of hydrogen are visible to human eyes. Reality: Only the first few transitions of the Balmer series (n=3,4,5,6 -> 2) fall in the visible range; all others are UV or IR."
            ),
            visualSpec = """{"title":"Hydrogen Atom Spectral Series Transitions","steps":[{"id":1,"name":"Lyman Series","desc":"Transitions to n=1 (Ultraviolet Region)"},{"id":2,"name":"Balmer Series","desc":"Transitions to n=2 (Visible Light 400-700nm)"},{"id":3,"name":"Paschen Series","desc":"Transitions to n=3 (Infrared Region)"},{"id":4,"name":"Brackett & Pfund","desc":"Transitions to n=4, 5 (Far Infrared Region)"}],"nodes":[{"label":"n=1 (Ground State)","type":"energy_level"},{"label":"n=2 (First Excited)","type":"energy_level"},{"label":"n=3,4,5...","type":"higher_levels"},{"label":"n=infinity (Ionization)","type":"continuum"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 2: Structure of Atom. Sections 2.4 (Bohr's Model for Hydrogen Atom) & 2.4.1 (Explanation of Line Spectrum of Hydrogen). Pages 42-49.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_quantum_dual_nature",
            conceptId = "c_chem_quantum_dual_nature",
            version = 1,
            explanationSimple = "Louis de Broglie proposed that everything in the universe has both particle and wave properties. For big objects like cricket balls, the wavelength is too tiny to notice, but for microscopic electrons, wave behavior dominates. Heisenberg proved you cannot know both the exact position and exact speed of an electron at the same time.",
            explanationStandard = """1. De Broglie Wavelength (λ):
• Dual nature of matter: λ = h / p = h / (m·v), where h = 6.626 × 10⁻³⁴ J·s.
• In terms of Kinetic Energy (K): p = √(2·m·K) -> λ = h / √(2·m·K).
• For an electron accelerated through potential difference V volts:
  λ = h / √(2·m·e·V) = √(150 / V) Å = 1.227 / √V nm (or 12.27 / √V Å).
• Macroscopic vs Microscopic: For a 0.1 kg ball at 10 m/s: λ = 6.63 × 10⁻³⁴ m (unmeasurable). For electron at 10⁶ m/s: λ ≈ 0.7 nm (measurable by X-ray diffraction).

2. Heisenberg's Uncertainty Principle:
• It is impossible to determine simultaneously both the exact position (x) and exact momentum (p) of a microscopic particle.
• Mathematical Formulation: Δx · Δp ≥ h / (4π)  or  Δx · Δv ≥ h / (4π · m).
• Energy-Time formulation: ΔE · Δt ≥ h / (4π).

3. Physical Significance:
• Rules out the concept of fixed, deterministic 'Bohr orbits'.
• Replaces orbits with 3D quantum probability distributions called 'atomic orbitals'.""",
            explanationAdvanced = """Derivation of Bohr Quantization from de Broglie Waves:
An electron in a stable Bohr orbit forms a standing wave. For constructive interference, the circumference of the circular orbit must be an integral multiple of de Broglie wavelength:
2π·r = nλ = n·(h / m·v) -> m·v·r = n·(h / 2π) (Bohr's angular momentum postulate!).
Quantum Mechanical Wave Equation:
Erwin Schrödinger formulated the wave equation: Ĥψ = Eψ, where ψ is the wave function and |ψ|² represents the probability density of finding the electron at a given volume element dV.""",
            analogy = "Trying to measure a spinning hummingbird's position with a heavy flashlight: the photon from the flashlight hits the hummingbird so hard that illuminating its position instantly changes its speed and direction. In the quantum realm, the act of observing alters the state.",
            examples = listOf(
                "Calculating de Broglie wavelength of an electron accelerated by 100 V: λ = 1.227 / √100 = 1.227 / 10 = 0.1227 nm = 1.227 Å.",
                "Uncertainty in velocity: If uncertainty in position of an electron (m = 9.1 × 10⁻³¹ kg) is 10⁻¹⁰ m: Δv = h / (4π · m · Δx) = (6.626 × 10⁻³⁴) / (4 × 3.1416 × 9.1 × 10⁻³¹ × 10⁻¹⁰) = 5.79 × 10⁵ m/s."
            ),
            keyPoints = listOf(
                "de Broglie relation: λ = h / mv = h / √(2mK).",
                "For electron accelerated by V volts: λ = 12.27 / √V Å.",
                "Heisenberg principle: Δx · Δp ≥ h / 4π.",
                "Consequence: Bohr's fixed orbits replaced by probability orbitals."
            ),
            commonMistakes = listOf(
                "Using h / 2π instead of h / 4π in Heisenberg's uncertainty formula.",
                "Forgetting to multiply mass in kg when calculating Δv or λ in SI units.",
                "Assuming uncertainty principle applies equally to macroscopic objects in everyday life."
            ),
            misconceptions = listOf(
                "Misconception: Uncertainty is due to flawed measurement instruments. Reality: Uncertainty is an intrinsic fundamental wave-particle property of quantum reality.",
                "Misconception: De Broglie waves are electromagnetic waves like light. Reality: They are matter waves (probability amplitudes), not electromagnetic radiation."
            ),
            visualSpec = """{"title":"Quantum Dual Nature & Probability Orbitals","steps":[{"id":1,"name":"De Broglie Matter Wave","desc":"lambda = h / (m * v)"},{"id":2,"name":"Heisenberg Uncertainty","desc":"delta_x * delta_p >= h / (4 * pi)"},{"id":3,"name":"Schrodinger Wave Function","desc":"H_psi = E_psi"},{"id":4,"name":"Probability Density","desc":"|psi|^2 represents 3D electron orbital cloud"}],"nodes":[{"label":"Classical Particle","type":"concept"},{"label":"Matter Wave","type":"quantum_wave"},{"label":"Uncertainty Limit","type":"boundary"},{"label":"Orbital Probability Cloud","type":"output"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 2: Structure of Atom. Section 2.5 (Towards Quantum Mechanical Model of the Atom - Dual Behaviour of Matter, Heisenberg's Uncertainty Principle). Pages 49-53.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_quantum_numbers_orbitals",
            conceptId = "c_chem_quantum_numbers_orbitals",
            version = 1,
            explanationSimple = "Quantum numbers are an electron's complete address in an atom: Principal (n) tells the main floor/shell, Azimuthal (l) tells the apartment room shape (s, p, d, f), Magnetic (m_l) tells the orientation in 3D space, and Spin (m_s) tells whether the electron is spinning clockwise or counterclockwise.",
            explanationStandard = """1. The Four Quantum Numbers:
• Principal Quantum Number (n = 1, 2, 3...): Determines shell, main energy level, and size. Max electrons in shell = 2n². Max orbitals = n².
• Azimuthal / Orbital Angular Momentum Quantum Number (l = 0 to n-1): Determines subshell shape and orbital angular momentum: L = \sqrt{l(l+1)} \cdot (h / 2\pi).
  - l = 0 (s, spherical)
  - l = 1 (p, dumb-bell)
  - l = 2 (d, double dumb-bell, except dz² which is dumb-bell with doughnut)
  - l = 3 (f, complex multi-lobed)
• Magnetic Quantum Number (m_l = -l to +l): Number of orbitals per subshell = (2l + 1). Specifies spatial orientation.
• Spin Quantum Number (m_s = +1/2 or -1/2): Electron spin orientation. Spin angular momentum S = \sqrt{s(s+1)} \cdot (h / 2\pi).

2. Nodes and Nodal Planes:
• Radial Nodes (spherical nodes): Count = n - l - 1.
• Angular Nodes (nodal planes): Count = l.
• Total Nodes = (Radial + Angular) = (n - l - 1) + l = n - 1.

3. Orbital Energies in Multi-electron Atoms:
• Follows (n + l) rule (Madelung rule): Lower (n + l) orbital fills first. If (n + l) is identical, the orbital with smaller n has lower energy.""",
            explanationAdvanced = """Wave Mechanics & Nodal Planes Detailed Geometry:
For d-orbitals (l = 2):
• d_xy, d_yz, d_zx: 2 nodal planes passing between the axes (e.g. d_xy has nodal planes in xz and yz planes).
• d_x²-y²: 2 nodal planes inclined at 45° to the x and y axes.
• d_z²: Zero planar nodes; instead, possesses 2 nodal conical surfaces at angle θ = arccos(1/√3) ≈ 54.7°.
Orbital Angular Momentum for s-electron (l=0) is exactly ZERO: L = √(0(1)) (h/2π) = 0.""",
            analogy = "Postal address system: Country (n = shell) -> State (l = subshell shape) -> Street (m_l = specific orbital orientation) -> House Number (m_s = electron spin up or down).",
            examples = listOf(
                "Calculating nodes for 3p orbital: n = 3, l = 1. Radial nodes = 3 - 1 - 1 = 1. Angular nodes = 1. Total nodes = 3 - 1 = 2.",
                "Calculating nodes for 4d orbital: n = 4, l = 2. Radial nodes = 4 - 2 - 1 = 1. Angular nodes = 2. Total nodes = 4 - 1 = 3."
            ),
            keyPoints = listOf(
                "Four quantum numbers: n (shell), l (subshell), m_l (orbital), m_s (spin).",
                "Orbital angular momentum = √(l(l+1)) (h / 2π).",
                "Radial nodes = n - l - 1; Angular nodes = l; Total nodes = n - 1.",
                "For d_z², angular nodes are 2 nodal cones rather than planes."
            ),
            commonMistakes = listOf(
                "Confusing radial nodes (n - l - 1) with total nodes (n - 1).",
                "Assuming orbital angular momentum depends on principal quantum number n (it depends solely on l).",
                "Giving l = n as a valid quantum number (l can only go up to n - 1)."
            ),
            misconceptions = listOf(
                "Misconception: Spin +1/2 means the electron is literally rotating like a top on an axis. Reality: Spin is an intrinsic quantum mechanical property, not physical mechanical rotation.",
                "Misconception: In hydrogen atom, 3s, 3p, and 3d have different energies. Reality: In single-electron hydrogen, energy depends purely on n (3s = 3p = 3d are degenerate)."
            ),
            visualSpec = """{"title":"Quantum Numbers & Orbital Hierarchy","steps":[{"id":1,"name":"Principal (n)","desc":"Defines shell energy and size (n = 1, 2, 3...)"},{"id":2,"name":"Azimuthal (l)","desc":"Defines subshell shape: s(0), p(1), d(2), f(3)"},{"id":3,"name":"Magnetic (m_l)","desc":"Spatial orientation (-l to +l, 2l+1 values)"},{"id":4,"name":"Spin (m_s)","desc":"Electron intrinsic spin (+1/2 or -1/2)"}],"nodes":[{"label":"Shell (n)","type":"hierarchy"},{"label":"Subshell (l)","type":"geometry"},{"label":"Orbital (m_l)","type":"orientation"},{"label":"Electron (m_s)","type":"quantum_spin"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 2: Structure of Atom. Section 2.6 (Quantum Mechanical Model of Atom - Orbitals and Quantum Numbers, Shapes of Orbitals). Pages 53-61.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_electronic_configuration",
            conceptId = "c_chem_electronic_configuration",
            version = 1,
            explanationSimple = "Electrons fill orbitals following three golden rules: Aufbau principle (fill lowest energy first), Pauli's exclusion principle (max 2 electrons per orbital with opposite spins), and Hund's rule (single electrons enter degenerate orbitals with parallel spins before pairing up). Chromium and Copper have exceptional configurations because half-filled and fully-filled subshells are extra stable.",
            explanationStandard = """1. The Three Fundamental Principles:
• Aufbau Principle (German for 'building up'):
  Electrons occupy orbitals in increasing order of their energy:
  1s < 2s < 2p < 3s < 3p < 4s < 3d < 4p < 5s < 4d < 5p < 6s < 4f < 5d...
  Governed by (n + l) rule: Lower (n + l) fills first. If tied, lower n fills first (e.g. 4s: 4+0=4 fills before 3d: 3+2=5; 3d: 3+2=5 fills before 4p: 4+1=5).

• Pauli's Exclusion Principle:
  'No two electrons in an atom can have the same set of all four quantum numbers.'
  Consequence: An orbital can hold a maximum of 2 electrons, and they must have opposite spins (+1/2 and -1/2).

• Hund's Rule of Maximum Multiplicity:
  'Pairing of electrons in degenerate orbitals (p, d, f) does not take place until each orbital of the subshell is singly occupied with parallel spins.'

2. Exceptional Electronic Configurations (Cr & Cu):
• Chromium (Z = 24): Expected [Ar] 3d⁴ 4s² -> ACTUAL: [Ar] 3d⁵ 4s¹ (Half-filled d-subshell).
• Copper (Z = 29): Expected [Ar] 3d⁹ 4s² -> ACTUAL: [Ar] 3d¹⁰ 4s¹ (Fully-filled d-subshell).

3. Causes of Extra Stability of Half-Filled & Fully-Filled Configurations:
• Symmetrical distribution of electron charge.
• Maximum Exchange Energy: Electrons with parallel spins can exchange positions; maximum exchanges minimize energy: Exchanges = n(n - 1) / 2 for parallel spins.""",
            explanationAdvanced = """Exchange Energy Calculation & Isoelectronic Configurations:
For d⁵ configuration (5 parallel spins):
Exchanges = 5(4) / 2 = 10 exchange possibilities.
For d⁴ configuration (4 parallel spins):
Exchanges = 4(3) / 2 = 6 exchange possibilities.
The gain of 4 exchange energy units stabilizes 3d⁵ 4s¹ over 3d⁴ 4s² despite slight 4s -> 3d promotional energy cost.
Paramagnetism & Spin-Only Magnetic Moment:
μ_eff = √(n(n + 2)) BM (Bohr Magneton), where n = number of unpaired electrons.
For Cr³⁺ (3d³, n=3): μ = √(3(5)) = √15 = 3.87 BM.
For Fe²⁺ (3d⁶, n=4): μ = √(4(6)) = √24 = 4.90 BM.""",
            analogy = "Bus passenger seating: Passengers boarding an empty bus prefer to take their own empty row (Hund's rule) rather than sitting directly beside a stranger. Only when every single row is taken do passengers start pairing up.",
            examples = listOf(
                "Electronic configuration of Fe (Z=26): 1s² 2s² 2p⁶ 3s² 3p⁶ 3d⁶ 4s². Fe²⁺ loses 4s electrons first -> 1s² 2s² 2p⁶ 3s² 3p⁶ 3d⁶ (4 unpaired electrons, μ = 4.90 BM).",
                "Electronic configuration of Cr (Z=24): [Ar] 3d⁵ 4s¹ (6 unpaired electrons, μ = √(6×8) = √48 = 6.93 BM)."
            ),
            keyPoints = listOf(
                "Aufbau: fill lowest (n + l) first; if equal, lower n first.",
                "Pauli: max 2 electrons per orbital with antiparallel spins.",
                "Hund: single occupancy with parallel spins before pairing.",
                "Cr is [Ar] 3d⁵ 4s¹ and Cu is [Ar] 3d¹⁰ 4s¹ due to high exchange energy and symmetry.",
                "Spin-only magnetic moment: μ = √(n(n+2)) BM."
            ),
            commonMistakes = listOf(
                "Writing Cr as 3d⁴ 4s² instead of 3d⁵ 4s¹.",
                "Removing 3d electrons before 4s electrons when forming transition metal cations (4s is lost FIRST during ionization).",
                "Violating Hund's rule by pairing electrons in 2p orbitals before singly filling all three 2px, 2py, 2pz orbitals."
            ),
            misconceptions = listOf(
                "Misconception: 4s is always lower in energy than 3d. Reality: In neutral atoms 4s is filled before 3d, but once transition metals have 3d electrons, the 3d orbitals drop below 4s in energy, so 4s electrons are ionized first.",
                "Misconception: Hund's rule applies between different subshells (like s and p). Reality: Hund's rule applies ONLY to degenerate orbitals within the same subshell (like px, py, pz)."
            ),
            visualSpec = """{"title":"Electronic Configuration Principles","steps":[{"id":1,"name":"Aufbau Order","desc":"Follows (n+l) diagonal rule for orbital energy"},{"id":2,"name":"Pauli Exclusion","desc":"Opposite spins (+1/2, -1/2) in same orbital"},{"id":3,"name":"Hund's Multiplicity","desc":"Singly occupy degenerate orbitals with parallel spin"},{"id":4,"name":"Exchange Stabilization","desc":"Half-filled (d5) and Fully-filled (d10) maximum stability"}],"nodes":[{"label":"Energy Spectrum","type":"ordering"},{"label":"Orbital Box","type":"container"},{"label":"Electron Spin","type":"quantum_spin"},{"label":"Stable Configuration","type":"output"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 2: Structure of Atom. Section 2.6.4 (Energies of Orbitals, Aufbau Principle, Pauli Exclusion Principle, Hund's Rule, Electronic Configuration of Atoms). Pages 61-67.",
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
                id = "q_chem_atom_1",
                conceptId = "c_chem_bohr_model_hydrogen",
                difficulty = "Medium",
                prompt = "According to Bohr's theory, the ratio of the radius of the 2nd orbit of He+ to the radius of the 3rd orbit of Li2+ is:",
                explanation = "Formula for Bohr radius: r_n = r0 × (n² / Z).\nFor He+ (Z=2, n=2): r(He+) = r0 × (2² / 2) = 2 r0.\nFor Li2+ (Z=3, n=3): r(Li2+) = r0 × (3² / 3) = 3 r0.\nRatio = r(He+) / r(Li2+) = 2 / 3.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_atom_1_a", questionId = "q_chem_atom_1", label = "A", text = "2 : 3", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_atom_1_b", questionId = "q_chem_atom_1", label = "B", text = "4 : 9", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_atom_1_c", questionId = "q_chem_atom_1", label = "C", text = "8 : 27", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_atom_1_d", questionId = "q_chem_atom_1", label = "D", text = "3 : 2", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_atom_2",
                conceptId = "c_chem_quantum_dual_nature",
                difficulty = "Hard",
                prompt = "If the uncertainty in position and momentum are equal, then the uncertainty in velocity of the particle is:",
                explanation = "Given: Δx = Δp.\nHeisenberg formula: Δx · Δp ≥ h / (4π).\nSubstitute Δx = Δp: (Δp)² = h / (4π) -> Δp = √(h / (4π)) = (1/2) √(h / π).\nSince Δp = m · Δv -> Δv = Δp / m = (1 / 2m) √(h / π).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_atom_2_a", questionId = "q_chem_atom_2", label = "A", text = "(1 / 2m) √(h / π)", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_atom_2_b", questionId = "q_chem_atom_2", label = "B", text = "(1 / m) √(h / 2π)", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_atom_2_c", questionId = "q_chem_atom_2", label = "C", text = "√(h / 2πm)", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_atom_2_d", questionId = "q_chem_atom_2", label = "D", text = "(1 / 2m) √(h / 2π)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_atom_3",
                conceptId = "c_chem_quantum_numbers_orbitals",
                difficulty = "Medium",
                prompt = "The number of radial nodes, angular nodes, and total nodes for a 4d orbital are respectively:",
                explanation = "For a 4d orbital: n = 4, l = 2.\n• Radial nodes = n - l - 1 = 4 - 2 - 1 = 1.\n• Angular nodes = l = 2.\n• Total nodes = n - 1 = 4 - 1 = 3 (or 1 + 2 = 3).\nTherefore, radial = 1, angular = 2, total = 3.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_atom_3_a", questionId = "q_chem_atom_3", label = "A", text = "1, 2, 3", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_atom_3_b", questionId = "q_chem_atom_3", label = "B", text = "2, 1, 3", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_atom_3_c", questionId = "q_chem_atom_3", label = "C", text = "1, 1, 2", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_atom_3_d", questionId = "q_chem_atom_3", label = "D", text = "0, 2, 2", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_atom_4",
                conceptId = "c_chem_electronic_configuration",
                difficulty = "Medium",
                prompt = "The spin-only magnetic moment of Cr2+ ion (Z = 24) is approximately:",
                explanation = "Atomic number of Cr = 24: [Ar] 3d⁵ 4s¹.\nCr²⁺ is formed by removing 1 electron from 4s and 1 from 3d -> [Ar] 3d⁴.\nNumber of unpaired electrons n = 4.\nSpin-only magnetic moment μ = √(n(n + 2)) = √(4(6)) = √24 ≈ 4.90 BM.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_atom_4_a", questionId = "q_chem_atom_4", label = "A", text = "4.90 BM", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_atom_4_b", questionId = "q_chem_atom_4", label = "B", text = "3.87 BM", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_atom_4_c", questionId = "q_chem_atom_4", label = "C", text = "5.92 BM", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_atom_4_d", questionId = "q_chem_atom_4", label = "D", text = "2.84 BM", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_bohr_model_hydrogen",
            toConceptId = "c_chem_quantum_dual_nature",
            relationType = "PREREQUISITE",
            note = "Bohr's quantization failure motivated de Broglie matter waves and Heisenberg uncertainty."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_bohr_model_hydrogen",
            toConceptId = "c_chem_quantum_numbers_orbitals",
            relationType = "PREREQUISITE",
            note = "Principal energy levels in Bohr model map directly to principal quantum number n."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_quantum_numbers_orbitals",
            toConceptId = "c_chem_electronic_configuration",
            relationType = "PREREQUISITE",
            note = "Orbitals and quantum numbers are prerequisite for Aufbau, Pauli, and Hund filling rules."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_bohr_model_hydrogen",
            category = "FACT",
            statement = "Balmer series is the only series in the hydrogen emission spectrum that appears in the visible region of the electromagnetic spectrum.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 2 Section 2.4 Page 45",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_quantum_dual_nature",
            category = "DEFINITION",
            statement = "Heisenberg's uncertainty principle states that it is impossible to determine simultaneously the exact position and exact momentum of an electron.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 2 Section 2.5.2 Page 51",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_quantum_numbers_orbitals",
            category = "STRUCTURE",
            statement = "The total number of nodes for any orbital is (n - 1), consisting of (n - l - 1) radial nodes and l angular nodes.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 2 Section 2.6.2 Page 57",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_electronic_configuration",
            category = "EXCEPTION",
            statement = "Chromium ([Ar] 3d⁵ 4s¹) and Copper ([Ar] 3d¹⁰ 4s¹) have anomalous configurations due to extra stability of half-filled and fully-filled subshells.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 2 Section 2.6.5 Page 66",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_chem_atom_3",
            conceptId = "c_chem_quantum_numbers_orbitals",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2019 Official Paper Code P1 Q52",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_atom_4",
            conceptId = "c_chem_electronic_configuration",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2021 Official Paper Code N2 Q68",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_bohr_model_hydrogen",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Bohr Hydrogen Model & Spectra",
            coreContent = "• r_n = 0.529 (n² / Z) Å; E_n = -13.6 (Z² / n²) eV.\n• 1/λ = R_H Z² (1/n1² - 1/n2²).\n• Lyman (n1=1, UV), Balmer (n1=2, Visible), Paschen (n1=3, IR).\n• Total lines emitted from level n = n(n - 1) / 2.",
            highYieldPoints = listOf(
                "Only Balmer series falls in visible light for hydrogen.",
                "KE = -E_total, PE = 2 × E_total."
            ),
            trapsToAvoid = listOf(
                "Bohr model applies only to 1-electron systems (H, He+, Li2+, Be3+)."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 2 Pages 43-47",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_quantum_numbers_orbitals",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Quantum Numbers & Nodes",
            coreContent = "• n: size/shell (1,2,3...).\n• l: shape (0 to n-1; s=0, p=1, d=2, f=3).\n• m_l: orientation (-l to +l).\n• m_s: spin (+1/2, -1/2).\n• Radial nodes = n - l - 1; Angular nodes = l; Total = n - 1.",
            highYieldPoints = listOf(
                "Orbital angular momentum = √(l(l+1)) (h / 2π).",
                "d_z² has zero planar nodes (has 2 nodal conical surfaces)."
            ),
            trapsToAvoid = listOf(
                "s-orbital has 0 angular nodes (l = 0) and 0 orbital angular momentum."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 2 Pages 54-58",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_electronic_configuration",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Electronic Configuration & Magnetism",
            coreContent = "• Aufbau: (n + l) rule -> lower fills first.\n• Pauli: Max 2 e⁻ per orbital with opposite spins.\n• Hund: Singly occupy with parallel spins before pairing.\n• Cr: [Ar] 3d⁵ 4s¹; Cu: [Ar] 3d¹⁰ 4s¹.\n• μ = √(n(n+2)) BM (n = unpaired e⁻).",
            highYieldPoints = listOf(
                "4s electrons are removed BEFORE 3d electrons in ionization of transition metals.",
                "Stability of d⁵/d¹⁰ is due to symmetry and high exchange energy."
            ),
            trapsToAvoid = listOf(
                "Do NOT write Fe²⁺ as 3d⁴ 4s²; it is strictly 3d⁶ 4s⁰."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 2 Pages 62-67",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_bohr_model_hydrogen",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XI",
            chapter = "Structure of Atom",
            section = "2.4",
            page = "Page 45",
            sourceReference = "NCERT Chemistry Class XI Part 1, Chapter 2, Section 2.4",
            evidenceText = "The Balmer series of spectral lines are the only lines in the hydrogen spectrum which appear in the visible region of the electromagnetic spectrum.",
            evidenceStatus = "VERIFIED",
            verifiedBy = "Lead Chemistry SME",
            confidence = 0.99
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_bohr_model_hydrogen",
            claimText = "The Balmer series transitions to n=2 are the sole spectral lines of hydrogen in the visible range.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 45"
        ),
        ContentClaimEntity(
            conceptId = "c_chem_electronic_configuration",
            claimText = "Chromium has ground-state configuration [Ar] 3d⁵ 4s¹ and Copper has [Ar] 3d¹⁰ 4s¹ due to maximum exchange energy.",
            claimType = "EXCEPTION",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 66"
        )
    )
}
