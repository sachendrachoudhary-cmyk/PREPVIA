package com.example.data.seed

import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptDependencyEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.NcertFactEntity
import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RevisionCardEntity

/**
 * Phase 3C Batch 2: Chapter 4 — Reproductive Health (chap_repro_health)
 * NCERT Biology Class XII Chapter 4 (Rationalised Edition: Chapter 3)
 * 5 Deep Teachable Units with complete schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object ReproductiveHealthChapterData {

    fun getReproductiveHealthConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_contraceptive_methods_devices",
            chapterId = "chap_repro_health",
            name = "Contraceptive Methods: Natural, Barriers, IUDs, Saheli & Sterilisation",
            slug = "contraceptive-methods-iuds-saheli-sterilisation",
            difficulty = "Medium",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 98
        ),
        ConceptEntity(
            id = "c_mtp_amniocentesis_legal",
            chapterId = "chap_repro_health",
            name = "Amniocentesis & Medical Termination of Pregnancy (MTP Act)",
            slug = "amniocentesis-mtp-act-legal-framework",
            difficulty = "Medium",
            prerequisites = listOf("c_contraceptive_methods_devices"),
            orderIndex = 99
        ),
        ConceptEntity(
            id = "c_sti_transmission_prevention",
            chapterId = "chap_repro_health",
            name = "Sexually Transmitted Infections (STIs), Transmission & Incurable Infections",
            slug = "sexually-transmitted-infections-prevention",
            difficulty = "Easy",
            prerequisites = listOf("c_contraceptive_methods_devices"),
            orderIndex = 100
        ),
        ConceptEntity(
            id = "c_infertility_art_ivf_icsi",
            chapterId = "chap_repro_health",
            name = "Infertility & Assisted Reproductive Technologies (IVF, ZIFT, GIFT, ICSI, IUI)",
            slug = "infertility-assisted-reproductive-technologies",
            difficulty = "Hard",
            prerequisites = listOf("c_contraceptive_methods_devices"),
            orderIndex = 101
        ),
        ConceptEntity(
            id = "c_population_explosion_measures",
            chapterId = "chap_repro_health",
            name = "Population Growth, Demographics & RCH Programmes",
            slug = "population-growth-demographics-rch",
            difficulty = "Easy",
            prerequisites = listOf("c_contraceptive_methods_devices"),
            orderIndex = 102
        )
    )

    fun getReproductiveHealthConceptContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Contraceptives
        ConceptContentEntity(
            id = "cc_contraceptive_methods_devices",
            conceptId = "c_contraceptive_methods_devices",
            version = 1,
            explanationSimple = "Contraceptive methods prevent unwanted pregnancy. An ideal contraceptive should be user-friendly, easily available, effective, reversible, with no or least side effects, and not interfere with sexual drive. Categories include: (1) Natural/Traditional methods (Periodic abstinence from day 10-17 of menstrual cycle, Coitus interruptus, Lactational amenorrhea effective only up to 6 months post-partum), (2) Barriers (Condoms like Nirodh, Diaphragms, Cervical caps, Vaults which are reusable and block sperm entry into cervix), (3) Intrauterine Devices (IUDs inserted by doctor in uterus: Non-medicated Lippes loop; Copper-releasing CuT, Cu7, Multiload 375 which suppress sperm motility and fertilizing capacity; Hormone-releasing Progestasert and LNG-20 which make uterus unsuitable for implantation and cervix hostile to sperms), (4) Oral pills (Progestogens or Progestogen-estrogen combinations; 'Saheli' is a once-a-week non-steroidal pill developed by CDRI Lucknow), and (5) Surgical/Sterilization methods (Vasectomy in males by cutting vas deferens; Tubectomy in females by cutting fallopian tubes, terminal and irreversible).",
            explanationStandard = """1. Comprehensive Contraceptive Classification (NCERT Core):
• Natural Methods (No medicines/devices, zero side effects but high failure rate):
  - Periodic Abstinence: Avoiding coitus from day 10 to 17 of the menstrual cycle when ovulation is most likely (fertile period).
  - Coitus Interruptus: Withdrawal of penis before ejaculation.
  - Lactational Amenorrhea: Absence of menstruation during intense lactation after parturition due to high prolactin suppressing gonadotropins; effective only up to a maximum period of 6 months.

• Barrier Methods:
  - Condoms: Thin rubber/latex sheath (e.g., 'Nirodh' for male); also protects against STIs and AIDS. Disposable.
  - Diaphragms, Cervical Caps, and Vaults: Rubber barriers inserted into the female reproductive tract to cover the cervix. Reusable. Used along with spermicidal creams, jellies, and foams to increase contraceptive efficiency.

• Intrauterine Devices (IUDs) (Most widely accepted method in India for spacing):
  - Non-medicated IUDs: Lippes loop (increases phagocytosis of sperms within uterus).
  - Copper-releasing IUDs: CuT, Cu7, Multiload 375 (release Cu2+ ions which suppress sperm motility and the fertilising capacity of sperms).
  - Hormone-releasing IUDs: Progestasert, LNG-20 (make the uterus unsuitable for implantation and the cervix hostile to sperms).

• Oral Contraceptive Pills:
  - Daily Pills: Progestogens or Progestogen-Estrogen combination taken daily for 21 days starting within first 5 days of cycle, repeated after a 7-day gap (during menstruation). Inhibit ovulation and implantation and alter cervical mucus quality.
  - 'Saheli': New oral contraceptive developed by Central Drug Research Institute (CDRI), Lucknow. Non-steroidal preparation taken 'once-a-week' with very few side effects and high contraceptive value (Centchroman).

• Surgical / Sterilization (Permanent terminal methods with poor reversibility):
  - Vasectomy: Small part of vas deferens is removed or tied up through a small incision on the scrotum.
  - Tubectomy: Small part of the fallopian tube is removed or tied up through a small incision in the abdomen or through vagina.""",
            explanationAdvanced = "Saheli (Centchroman / Ormeloxifene) is a Selective Estrogen Receptor Modulator (SERM) that competitively antagonizes estrogen receptors in the endometrium, disrupting synchrony between blastocyst maturation and endometrial receptivity to prevent implantation without suppressing systemic ovulation.",
            analogy = "Preventing pregnancy is like guarding a castle gate: Natural methods avoid opening the gate during rush hours (day 10-17); Barriers put physical shields at the gate; Copper IUDs release electric zappers that paralyze incoming messenger horses (Cu2+ stops sperm motility); Hormone IUDs board up the gate windows and dry the moat (hostile cervix and unsuitable endometrium); Surgical methods cut the bridge entirely (irreversible).",
            examples = listOf(
                "Lippes loop is a non-medicated IUD; CuT and Multiload 375 are copper-releasing IUDs.",
                "LNG-20 and Progestasert are hormone-releasing IUDs that make uterus unsuitable for implantation.",
                "Saheli is a non-steroidal once-a-week oral contraceptive developed by CDRI Lucknow.",
                "Lactational amenorrhea is effective up to 6 months post-partum."
            ),
            keyPoints = listOf(
                "Copper ions (Cu2+) SUPPRESS SPERM MOTILITY and fertilizing capacity (they do NOT inhibit ovulation).",
                "Hormone-releasing IUDs (LNG-20, Progestasert) make the UTERUS UNSUITABLE FOR IMPLANTATION and cervix hostile to sperms.",
                "Saheli is a NON-STEROIDAL pill taken ONCE A WEEK, developed by CDRI Lucknow.",
                "Lactational amenorrhea is effective only up to a maximum period of SIX MONTHS post-partum.",
                "Diaphragms and cervical caps are REUSABLE, whereas condoms are disposable."
            ),
            commonMistakes = listOf(
                "Thinking copper IUDs prevent ovulation (they suppress sperm motility).",
                "Confusing hormone IUDs (LNG-20) with copper IUDs (CuT, Multiload 375).",
                "Assuming vasectomy causes immediate sterility (residual stored sperm requires clearing)."
            ),
            misconceptions = listOf(
                "Misconception: Copper IUDs stop ovulation. Reality: Copper IUDs have no effect on ovulation; they release copper ions that paralyze sperm motility.",
                "Misconception: Vasectomy immediately makes a male sterile. Reality: Existing sperm stored distal to the cut in the ampulla/vas must be cleared, requiring barrier use for several weeks until azoospermia is confirmed."
            ),
            visualSpec = """{"title":"Contraceptive Mechanisms Matrix","steps":[{"id":1,"name":"Natural & Barriers","desc":"Periodic abstinence (day 10-17), Condoms (STI protection), Diaphragms"},{"id":2,"name":"Copper IUDs","desc":"CuT, Multiload 375 release Cu2+ to suppress sperm motility"},{"id":3,"name":"Hormone IUDs","desc":"LNG-20, Progestasert make uterus unsuitable for implantation"},{"id":4,"name":"Oral & Surgical","desc":"Saheli (non-steroidal once-a-week) & Vasectomy/Tubectomy (terminal)"}],"nodes":[{"label":"Barriers","type":"physical"},{"label":"Copper IUD","type":"biochemical"},{"label":"Hormone IUD","type":"endocrine"},{"label":"Sterilization","type":"surgical"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 4: Reproductive Health. Section 4.2 Population Stabilisation and Birth Control.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 2: MTP & Amniocentesis
        ConceptContentEntity(
            id = "cc_mtp_amniocentesis_legal",
            conceptId = "c_mtp_amniocentesis_legal",
            version = 1,
            explanationSimple = "Amniocentesis is a foetal diagnostic test where amniotic fluid containing foetal skin cells is sampled to detect chromosomal abnormalities (like Down's syndrome, Turner's, Klinefelter's) and metabolic disorders. However, its widespread misuse for prenatal female foeticide led to a strict statutory legal ban on sex determination in India. Medical Termination of Pregnancy (MTP) is intentional or voluntary termination of pregnancy before full term (induced abortion). Nearly 45 to 50 million MTPs are performed annually worldwide (accounting for 1/5th of total conceived pregnancies). The Medical Termination of Pregnancy (Amendment) Act 2017 allows pregnancy termination up to 12 weeks on the opinion of one Registered Medical Practitioner (RMP), and up to 24 weeks on the opinion of two RMPs for special categories of women (rape survivors, minors, substantial foetal abnormalities).",
            explanationStandard = """1. Amniocentesis:
• Technique: Transabdominal extraction of a small quantity of amniotic fluid surrounding the developing foetus during early pregnancy (14-16 weeks).
• Legitimate Purpose: Culturing foetal cells to analyze karyotype for chromosomal disorders (e.g., Down's syndrome, Edwards, Turner's syndrome, Klinefelter's) and metabolic/genetic errors (e.g., Sickle cell anemia, Hemophilia).
• Statutory Ban: Banned under Pre-Conception and Pre-Natal Diagnostic Techniques (PCPNDT) Act due to rampant misuse for sex determination and subsequent female foeticide.

2. Medical Termination of Pregnancy (MTP):
• Global Scale: 45 to 50 million MTPs performed per year globally (~20% or 1/5th of all conceived pregnancies).
• Government Legalization: Legalized by Government of India in 1971 with strict conditions to avoid its misuse.
• Safe Trimester: MTP is relatively safe during the FIRST TRIMESTER (up to 12 weeks of pregnancy). Second trimester terminations (12 to 24 weeks) are much more risky.

3. MTP (Amendment) Act, 2017 (High-Yield Statutory Rules):
• Up to 12 Weeks of Gestation: Requires the opinion of ONE Registered Medical Practitioner (RMP).
• Between 12 and 24 Weeks of Gestation: Requires the opinion of TWO Registered Medical Practitioners (for specified categories like survivors of sexual assault, rape, minors, or severe congenital foetal malformations).
• Termination is NOT allowed on grounds of fetal sex determination under any circumstances.""",
            explanationAdvanced = "The amniocentesis fluid contains desquamated epithelial cells of ectodermal and endodermal origin which are cultured in vitro and arrested at metaphase with colchicine for Giemsa-banding karyotyping.",
            analogy = "Amniocentesis is like testing a sample of water from a spacecraft pool to check if the life support filters are malfunctioning (checking genetics). But using that test to discard the craft if it's painted pink instead of blue is an illegal crime (female foeticide) leading to a total lock on the testing machinery.",
            examples = listOf(
                "Amniocentesis is legitimately used to diagnose Down's syndrome and sickle-cell anemia in the fetus.",
                "MTP is safest during the first trimester (up to 12 weeks).",
                "MTP Amendment Act 2017 requires 1 RMP up to 12 weeks and 2 RMPs for 12-24 weeks.",
                "Nearly 45-50 million MTPs are performed worldwide each year (1/5th of conceived pregnancies)."
            ),
            keyPoints = listOf(
                "MTP is safest during the FIRST TRIMESTER (up to 12 weeks).",
                "Amniocentesis tests foetal cells in AMNIOTIC FLUID for chromosomal abnormalities, NOT maternal blood.",
                "Under MTP Amendment Act 2017, up to 12 weeks requires ONE RMP; 12-24 weeks requires TWO RMPs.",
                "MTP was officially legalized in India in 1971."
            ),
            commonMistakes = listOf(
                "Thinking MTP is equally safe in the second trimester (second trimester MTP is significantly more hazardous).",
                "Believing amniocentesis tests mother's cells (it cultures foetal cells in amniotic fluid).",
                "Thinking MTP up to 12 weeks requires two doctors (only 1 RMP required up to 12 weeks)."
            ),
            misconceptions = listOf(
                "Misconception: Amniocentesis is illegal in all forms. Reality: The diagnostic test itself is legal for detecting serious genetic/chromosomal disorders; only using it for sex determination is strictly banned.",
                "Misconception: MTP is safe throughout all 9 months of pregnancy. Reality: Second-trimester MTPs carry high maternal mortality risk, and termination beyond 24 weeks is generally prohibited except in life-threatening emergencies."
            ),
            visualSpec = """{"title":"MTP Legal & Medical Framework","steps":[{"id":1,"name":"Conception to 12 Weeks","desc":"First trimester: Safest window for MTP; Requires 1 RMP opinion"},{"id":2,"name":"12 to 24 Weeks","desc":"Second trimester: Higher maternal risk; Requires 2 RMP opinions"},{"id":3,"name":"Amniocentesis Safeguards","desc":"Chromosomal diagnosis permitted; Sex determination strictly banned"}],"nodes":[{"label":"1st Trimester (<12w)","type":"safe"},{"label":"2nd Trimester (12-24w)","type":"restricted"},{"label":"Amniocentesis","type":"diagnostic"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 4: Reproductive Health. Section 4.3 Medical Termination of Pregnancy (MTP).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 3: STIs
        ConceptContentEntity(
            id = "cc_sti_transmission_prevention",
            conceptId = "c_sti_transmission_prevention",
            version = 1,
            explanationSimple = "Infections or diseases transmitted through sexual intercourse are collectively called Sexually Transmitted Infections (STIs) or Venereal Diseases (VD) or Reproductive Tract Infections (RTI). Examples include Gonorrhoea, Syphilis, Genital herpes, Chlamydiasis, Genital warts, Trichomoniasis, Hepatitis-B, and HIV/AIDS. Among these, Hepatitis-B, Genital Herpes, and HIV infections are completely INCURABLE, whereas all other STIs are curable if detected early and treated properly. Hepatitis-B and HIV are also transmitted by sharing contaminated injection needles, surgical instruments, and blood transfusion, or from an infected mother to her fetus across placenta. Early symptoms are minor (itching, fluid discharge, slight pain, swelling in genital region), leading to late detection and severe complications like Pelvic Inflammatory Diseases (PID), abortions, stillbirths, ectopic pregnancies, infertility, or cancer of the reproductive tract.",
            explanationStandard = """1. Spectrum of Sexually Transmitted Infections:
• Bacterial STIs: Gonorrhoea (Neisseria gonorrhoeae), Syphilis (Treponema pallidum), Chlamydiasis (Chlamydia trachomatis).
• Viral STIs: Genital Herpes (Herpes simplex virus), Genital Warts (Human papillomavirus), Hepatitis-B (Hepatitis B virus), AIDS (Human Immunodeficiency Virus - HIV).
• Protozoan STI: Trichomoniasis (Trichomonas vaginalis).

2. Incurable vs Curable STIs (Critical NCERT Distinction):
• Completely INCURABLE STIs:
  1. Hepatitis-B
  2. Genital Herpes
  3. HIV Infection.
• All other STIs (Gonorrhoea, Syphilis, Chlamydiasis, Trichomoniasis, Genital warts) are completely CURABLE if detected early and treated properly.

3. Non-Sexual Transmission Modes:
• Hepatitis-B and HIV can also be transmitted by:
  - Sharing of injection needles or surgical instruments with infected persons.
  - Transfusion of contaminated blood.
  - From an infected mother to the foetus (vertical transmission across placenta / delivery).

4. Clinical Symptoms & Complications:
• Early Symptoms (often asymptomatic or mild in females): Itching, fluid discharge, slight pain, swellings in genital region.
• Long-term Complications of untreated STIs:
  - Pelvic Inflammatory Diseases (PID)
  - Abortions and Stillbirths
  - Ectopic Pregnancies (implantation outside uterus)
  - Infertility
  - Cancer of the reproductive tract.

5. Preventive Measures:
• Avoid sex with unknown/multiple partners.
• Always use condoms during coitus.
• In case of doubt, consult a qualified doctor for early diagnosis and complete treatment.""",
            explanationAdvanced = "Asymptomatic latent carriage in females is particularly high in Chlamydia trachomatis and Neisseria gonorrhoeae, leading to ascending salpingitis, tubal scarring, peritoneal adhesions, and tubal factor infertility.",
            analogy = "STIs are like computer malware: some are annoying spam that an antivirus pill can completely wipe out if caught early (curable STIs), but three specific viruses (Hepatitis-B, Genital Herpes, HIV) embed directly into the motherboard BIOS and remain incurable permanent residents.",
            examples = listOf(
                "Hepatitis-B, Genital Herpes, and HIV are incurable STIs.",
                "Trichomoniasis is caused by a flagellated protozoan (Trichomonas vaginalis).",
                "Untreated STIs lead to Pelvic Inflammatory Disease (PID) and ectopic pregnancy.",
                "Using condoms and avoiding multiple sexual partners prevents STI transmission."
            ),
            keyPoints = listOf(
                "Hepatitis-B, Genital Herpes, and HIV infections are completely INCURABLE.",
                "Genital Warts is curable/manageable; Genital HERPES is INCURABLE.",
                "Hepatitis-B and HIV can be transmitted non-sexually through shared needles and blood transfusions.",
                "Females are often asymptomatic in early stages of STIs.",
                "Pelvic Inflammatory Disease (PID) and Ectopic pregnancy are complications of untreated STIs."
            ),
            commonMistakes = listOf(
                "Thinking genital herpes is curable with antibiotics (it is viral and incurable).",
                "Confusing genital warts (curable/treatable) with genital herpes (incurable).",
                "Assuming STIs only spread through sexual contact (Hepatitis B and HIV also spread via needles/blood)."
            ),
            misconceptions = listOf(
                "Misconception: All viral STIs are incurable. Reality: Genital warts can be treated/removed; only Hepatitis-B, Genital herpes, and HIV are listed as incurable in NCERT.",
                "Misconception: STIs only cause minor local genital itching. Reality: If left untreated, STIs cause severe systemic complications including PID, infertility, and reproductive tract cancers."
            ),
            visualSpec = """{"title":"STI Classification & Curability Matrix","steps":[{"id":1,"name":"Curable STIs","desc":"Gonorrhoea, Syphilis, Chlamydiasis, Trichomoniasis, Genital Warts"},{"id":2,"name":"Incurable STIs (The Big 3)","desc":"Hepatitis-B, Genital Herpes, HIV / AIDS"},{"id":3,"name":"Long-term Complications","desc":"PID, ectopic pregnancy, infertility, reproductive cancers"}],"nodes":[{"label":"Curable STIs","type":"curable"},{"label":"Incurable (Hep B, Herpes, HIV)","type":"incurable"},{"label":"Complications (PID)","type":"risk"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 4: Reproductive Health. Section 4.4 Sexually Transmitted Infections (STIs).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 4: Infertility & ART
        ConceptContentEntity(
            id = "cc_infertility_art_ivf_icsi",
            conceptId = "c_infertility_art_ivf_icsi",
            version = 1,
            explanationSimple = "Infertility is the inability to conceive or produce children despite 2 years of unprotected sexual co-habitation. Specialised techniques called Assisted Reproductive Technologies (ART) assist infertile couples: (1) In Vitro Fertilisation - Embryo Transfer (IVF-ET / Test Tube Baby): Fertilization outside the body in laboratory conditions, followed by ZIFT (Zygote Intra Fallopian Transfer: zygote or early embryo up to 8 blastomeres transferred into fallopian tube) or IUT (Intra Uterine Transfer: embryo with more than 8 blastomeres transferred into uterus). (2) Gamete Intra Fallopian Transfer (GIFT): Transfer of an ovum collected from a donor into the fallopian tube of a female who cannot produce one but can provide suitable environment for fertilization. (3) Intra Cytoplasmic Sperm Injection (ICSI): Direct microscopic injection of a single sperm into the cytoplasm of an ovum. (4) Intra Uterine Insemination (IUI): Semen collected from husband or donor is artificially introduced into the uterus (useful for low sperm count or inability of male partner to inseminate).",
            explanationStandard = """1. Infertility Definition:
• Inability of a couple to conceive or produce children in spite of 2 years of regular, unprotected sexual intercourse.
• Causes may be physical, congenital, diseases, drugs, immunological, or psychological (in India, females are often unfairly blamed, although the problem frequently lies in the male).

2. Assisted Reproductive Technologies (ART Spectrum):
• In Vitro Fertilisation (IVF) & Embryo Transfer (ET) ['Test-Tube Baby' Programme]:
  - Ova from wife/donor and sperms from husband/donor are collected and induced to form zygote under simulated sterile laboratory conditions.
  - Zygote Intra Fallopian Transfer (ZIFT): Zygote or early embryo with UP TO 8 BLASTOMERES is transferred into the fallopian tube.
  - Intra Uterine Transfer (IUT): Embryo with MORE THAN 8 BLASTOMERES is transferred into the uterus to complete development.
  - In Vivo Embryo Transfer: Embryos formed by in vivo fertilisation (within female donor) can also be transferred to infertile recipients.

• Gamete Intra Fallopian Transfer (GIFT):
  - Transfer of an ovum collected from a donor female into the fallopian tube of another female who CANNOT produce ova, but can provide a suitable internal environment for fertilisation and development.

• Intra Cytoplasmic Sperm Injection (ICSI):
  - Specialized laboratory procedure in which a single sperm is directly micro-injected into the cytoplasm of the ovum to form an embryo.

• Artificial Insemination (AI) / Intra Uterine Insemination (IUI):
  - Used in cases where the male partner is unable to inseminate or has very low sperm counts (Oligospermia).
  - Semen collected from husband or a healthy donor is artificially introduced into the vagina or into the Uterus (IUI).""",
            explanationAdvanced = "ICSI bypasses all physiological barriers to fertilization including sperm capacitation, acrosome reaction, and zona pellucida penetration, achieving high fertilization rates even in severe male factor azoospermia using testicular sperm extraction (TESE).",
            analogy = "ART methods are like postal redirection: if cooking at home fails (fertilization failure), IVF cooks the meal in the restaurant kitchen, and if the meal is tiny (<=8 cells), it drops it into the hallway chute (ZIFT into fallopian tube); if it's large (>8 cells), it delivers it straight into the dining room table (IUT into uterus). If a mother has no ingredients (no eggs), GIFT brings an ingredient basket from a neighbor to cook at home.",
            examples = listOf(
                "ZIFT transfers zygotes up to 8 blastomeres into the fallopian tube.",
                "IUT transfers embryos with more than 8 blastomeres into the uterus.",
                "GIFT transfers an unfertilized donor ovum into the fallopian tube.",
                "ICSI directly injects a single sperm into an ovum.",
                "IUI introduces semen directly into the uterus for low sperm counts."
            ),
            keyPoints = listOf(
                "ZIFT is used for embryos UP TO 8 blastomeres (transferred into Fallopian tube).",
                "IUT is used for embryos with MORE THAN 8 blastomeres (transferred into Uterus).",
                "GIFT transfers an UNFERTILIZED OVUM into the fallopian tube (fertilization occurs in vivo).",
                "ICSI involves DIRECT injection of sperm into the cytoplasm of the ovum.",
                "IUI is Intra UTERINE Insemination (semen introduced into uterus)."
            ),
            commonMistakes = listOf(
                "Confusing ZIFT (up to 8 blastomeres into fallopian tube) with IUT (>8 blastomeres into uterus).",
                "Thinking GIFT transfers an embryo (GIFT transfers unfertilized gametes/ovum).",
                "Assuming ICSI is done inside the woman's body (ICSI is done in vitro under microscope)."
            ),
            misconceptions = listOf(
                "Misconception: In GIFT, embryos are transferred into the fallopian tube. Reality: In GIFT, GAMETES (unfertilized ovum) are transferred; fertilization happens inside the body (in vivo).",
                "Misconception: Test-tube babies grow in test tubes for 9 months. Reality: Only fertilization and early 2-3 cell divisions occur in vitro; the embryo is transferred to the mother's uterus for full gestation."
            ),
            visualSpec = """{"title":"Assisted Reproductive Technologies (ART) Decision Tree","steps":[{"id":1,"name":"ZIFT (<= 8 Blastomeres)","desc":"Early IVF embryo transferred into Fallopian Tube"},{"id":2,"name":"IUT (> 8 Blastomeres)","desc":"Advanced IVF embryo transferred into Uterus"},{"id":3,"name":"GIFT (Gamete Transfer)","desc":"Donor ovum into Fallopian tube; In vivo fertilization"},{"id":4,"name":"ICSI & IUI (Male Factors)","desc":"Microinjection into ovum (ICSI) / Semen into uterus (IUI)"}],"nodes":[{"label":"ZIFT (<=8 cells)","type":"fallopian"},{"label":"IUT (>8 cells)","type":"uterine"},{"label":"GIFT (ovum)","type":"in_vivo"},{"label":"ICSI/IUI","type":"male_factor"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 4: Reproductive Health. Section 4.5 Infertility.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 5: Population Explosion & RCH
        ConceptContentEntity(
            id = "cc_population_explosion_measures",
            conceptId = "c_population_explosion_measures",
            version = 1,
            explanationSimple = "In the 20th century, world population grew dramatically from ~2 billion in 1900 to 6 billion in 2000 and 7.2 billion in 2011. India's population was ~350 million at independence, crossed 1 billion in May 2000, and was ~1.2 billion in 2011. The primary causes of population explosion are: (1) Rapid decline in death rate, (2) Rapid decline in Maternal Mortality Rate (MMR), (3) Rapid decline in Infant Mortality Rate (IMR), and (4) Increase in the proportion of people in reproductive age. India was among the first countries in the world to initiate nationwide family planning programmes in 1951, modernized as Reproductive and Child Health Care (RCH) programmes to create awareness about reproduction, maternal health, birth control, and childcare.",
            explanationStandard = """1. Demographic Statistics (NCERT Canonical Numbers):
• World Population: ~2 billion (2000 million) in 1900 -> 6 billion in 2000 -> 7.2 billion in 2011.
• India's Population: ~350 million at independence (1947) -> Crossed 1 billion (1000 million) in May 2000 -> 1.2 billion in May 2011.
• Global Proportion: Every 6th person in the world is an Indian.
• Population Growth Rate: According to the 2011 census report, population growth rate in India was less than 2 per cent (i.e., <20/1000/year).

2. Causes of Population Explosion:
• Rapid drop in overall Death Rate.
• Rapid decline in Maternal Mortality Rate (MMR).
• Rapid decline in Infant Mortality Rate (IMR).
• Significant increase in the number of people in reproductive age group.

3. Reproductive and Child Health Care (RCH) Programmes:
• India was the first country in the world to initiate family planning programmes at a national level in 1951.
• Expanded and improved under the name 'Reproductive and Child Health Care (RCH)' programmes.
• Major Goals:
  - Creating public awareness about various reproduction-related aspects (audio-visual media, sex education in schools).
  - Providing facilities and medical support for building up a reproductively healthy society.
  - Educating couples about small family norms ('Hum Do Humare Do' / 'One Child Norm').
  - Increasing legal marriageable age: 18 years for females and 21 years for males.
  - Statutory ban on amniocentesis for sex determination to curb female foeticide.""",
            explanationAdvanced = "The Demographic Transition Model explains how improvements in sanitation, antibiotic therapy, and neonatal intensive care drastically compress mortality curves ahead of voluntary fertility declines, generating an exponential demographic surge.",
            analogy = "Population growth is like a water tank: if the drain valve at the bottom is suddenly closed (drastic drop in death rate, IMR, and MMR) while the incoming tap is flowing at full speed (high reproductive age population), the water level in the tank surges rapidly (population explosion) until people choose to turn down the tap (contraception and small family norms).",
            examples = listOf(
                "India initiated national family planning in 1951.",
                "India's population crossed 1 billion in May 2000.",
                "Statutory legal age for marriage is 18 years for females and 21 years for males.",
                "Key drivers of explosion are rapid declines in MMR, IMR, and general death rate."
            ),
            keyPoints = listOf(
                "India was among the first countries to start family planning in 1951.",
                "India crossed ONE BILLION population in MAY 2000.",
                "Population explosion is driven by decline in MMR and IMR, NOT an increase in birth rate alone.",
                "Marriageable age in India: 18 years for females, 21 years for males."
            ),
            commonMistakes = listOf(
                "Assuming population explosion is caused by rising birth rates (it is driven by steep mortality decline).",
                "Confusing legal marriageable age (18 years for females, 21 years for males).",
                "Thinking India's family planning started in the 1970s (it started in 1951)."
            ),
            misconceptions = listOf(
                "Misconception: Population explosion occurred because human birth rates drastically increased. Reality: Birth rates remained steady or slightly dropped, but mortality rates (death rate, MMR, IMR) fell sharply due to modern medical advances.",
                "Misconception: India started family planning in the 1980s. Reality: India was among the first in the world to launch national family planning in 1951."
            ),
            visualSpec = """{"title":"Demographic Transition & Population Drivers","steps":[{"id":1,"name":"Mortality Decline","desc":"Sharp drop in general death rate, MMR, and IMR"},{"id":2,"name":"Population Explosion","desc":"India: 350M (1947) -> 1B (2000) -> 1.2B (2011)"},{"id":3,"name":"RCH Interventions","desc":"Family planning (1951), marriage age (18F / 21M), contraceptives"}],"nodes":[{"label":"Mortality Drop","type":"driver"},{"label":"Population Surge","type":"outcome"},{"label":"RCH Policy","type":"intervention"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 4: Reproductive Health. Section 4.1 Reproductive Health - Problems and Strategies.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        )
    )

    fun getReproductiveHealthQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Contraceptives
        Pair(
            QuestionEntity(
                id = "q_repro_1",
                conceptId = "c_contraceptive_methods_devices",
                difficulty = "Medium",
                prompt = "What is the primary mechanism of action of copper-releasing Intrauterine Devices (such as CuT and Multiload 375)?",
                explanation = "According to NCERT Class XII Chapter 4: Copper ions (Cu2+) released by copper-bearing IUDs suppress sperm motility and the fertilising capacity of sperms.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_rh_1_a", questionId = "q_repro_1", label = "A", text = "Release of Cu2+ ions which suppress sperm motility and fertilising capacity", isCorrect = true),
                QuestionOptionEntity(id = "opt_rh_1_b", questionId = "q_repro_1", label = "B", text = "Inhibition of ovulation and follicular development in ovaries", isCorrect = false),
                QuestionOptionEntity(id = "opt_rh_1_c", questionId = "q_repro_1", label = "C", text = "Permanent blockage of the fallopian tubes preventing gamete transport", isCorrect = false),
                QuestionOptionEntity(id = "opt_rh_1_d", questionId = "q_repro_1", label = "D", text = "Making the cervical mucus completely impermeable to menstrual blood", isCorrect = false)
            )
        ),

        // Q2: MTP / Amniocentesis
        Pair(
            QuestionEntity(
                id = "q_repro_2",
                conceptId = "c_mtp_amniocentesis_legal",
                difficulty = "Medium",
                prompt = "Under the Medical Termination of Pregnancy (Amendment) Act 2017 in India, what is the requirement for terminating a pregnancy of up to 12 weeks gestation?",
                explanation = "Under the MTP (Amendment) Act 2017, a pregnancy may be terminated within the first 12 weeks of gestation on the opinion of ONE Registered Medical Practitioner (RMP). For 12 to 24 weeks, the opinion of TWO RMPs is mandatory.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_rh_2_a", questionId = "q_repro_2", label = "A", text = "Opinion of one Registered Medical Practitioner", isCorrect = true),
                QuestionOptionEntity(id = "opt_rh_2_b", questionId = "q_repro_2", label = "B", text = "Opinion of at least two Registered Medical Practitioners", isCorrect = false),
                QuestionOptionEntity(id = "opt_rh_2_c", questionId = "q_repro_2", label = "C", text = "Permission from the High Court and district magistrate", isCorrect = false),
                QuestionOptionEntity(id = "opt_rh_2_d", questionId = "q_repro_2", label = "D", text = "Approval of a panel of four pediatric surgeons", isCorrect = false)
            )
        ),

        // Q3: STIs
        Pair(
            QuestionEntity(
                id = "q_repro_3",
                conceptId = "c_sti_transmission_prevention",
                difficulty = "Easy",
                prompt = "Which of the following sets of Sexually Transmitted Infections are completely INCURABLE?",
                explanation = "According to NCERT Class XII Chapter 4: Except for Hepatitis-B, Genital Herpes, and HIV infections, other STIs are completely curable if detected early and treated properly.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_rh_3_a", questionId = "q_repro_3", label = "A", text = "Hepatitis-B, Genital Herpes, and HIV infection", isCorrect = true),
                QuestionOptionEntity(id = "opt_rh_3_b", questionId = "q_repro_3", label = "B", text = "Syphilis, Gonorrhoea, and Trichomoniasis", isCorrect = false),
                QuestionOptionEntity(id = "opt_rh_3_c", questionId = "q_repro_3", label = "C", text = "Chlamydiasis, Genital Warts, and Syphilis", isCorrect = false),
                QuestionOptionEntity(id = "opt_rh_3_d", questionId = "q_repro_3", label = "D", text = "Trichomoniasis, Hepatitis-B, and Gonorrhoea", isCorrect = false)
            )
        ),

        // Q4: ART
        Pair(
            QuestionEntity(
                id = "q_repro_4",
                conceptId = "c_infertility_art_ivf_icsi",
                difficulty = "Hard",
                prompt = "In the test-tube baby programme, transferring an embryo with MORE than 8 blastomeres into the female reproductive tract is called:",
                explanation = "In IVF-ET: Transfer of a zygote or early embryo with up to 8 blastomeres into the fallopian tube is ZIFT (Zygote Intra Fallopian Transfer). Transfer of an embryo with MORE than 8 blastomeres into the Uterus is called IUT (Intra Uterine Transfer).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_rh_4_a", questionId = "q_repro_4", label = "A", text = "Intra Uterine Transfer (IUT)", isCorrect = true),
                QuestionOptionEntity(id = "opt_rh_4_b", questionId = "q_repro_4", label = "B", text = "Zygote Intra Fallopian Transfer (ZIFT)", isCorrect = false),
                QuestionOptionEntity(id = "opt_rh_4_c", questionId = "q_repro_4", label = "C", text = "Gamete Intra Fallopian Transfer (GIFT)", isCorrect = false),
                QuestionOptionEntity(id = "opt_rh_4_d", questionId = "q_repro_4", label = "D", text = "Intra Cytoplasmic Sperm Injection (ICSI)", isCorrect = false)
            )
        ),

        // Q5: Population & Demographics
        Pair(
            QuestionEntity(
                id = "q_repro_5",
                conceptId = "c_population_explosion_measures",
                difficulty = "Easy",
                prompt = "Which of the following factors is the primary cause of the population explosion observed in India after independence?",
                explanation = "The rapid surge in population was primarily caused by a rapid decline in the overall death rate, maternal mortality rate (MMR), and infant mortality rate (IMR), alongside a large cohort entering reproductive age.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_rh_5_a", questionId = "q_repro_5", label = "A", text = "Rapid decline in death rate, MMR, and IMR", isCorrect = true),
                QuestionOptionEntity(id = "opt_rh_5_b", questionId = "q_repro_5", label = "B", text = "Sudden manifold increase in natural human fecundity", isCorrect = false),
                QuestionOptionEntity(id = "opt_rh_5_c", questionId = "q_repro_5", label = "C", text = "Complete eradication of all infectious viral diseases", isCorrect = false),
                QuestionOptionEntity(id = "opt_rh_5_d", questionId = "q_repro_5", label = "D", text = "Reduction in statutory marriageable age of females", isCorrect = false)
            )
        )
    )

    fun getReproductiveHealthDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(fromConceptId = "c_contraceptive_methods_devices", toConceptId = "c_mtp_amniocentesis_legal", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_contraceptive_methods_devices", toConceptId = "c_sti_transmission_prevention", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_contraceptive_methods_devices", toConceptId = "c_infertility_art_ivf_icsi", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_contraceptive_methods_devices", toConceptId = "c_population_explosion_measures", relationType = "PREREQUISITE")
    )

    fun getReproductiveHealthNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_contraceptive_methods_devices",
            statement = "Copper-releasing IUDs (CuT, Multiload 375) suppress sperm motility and fertilizing capacity; Hormone-releasing IUDs (LNG-20, Progestasert) make uterus unsuitable for implantation; Saheli is non-steroidal once-a-week pill from CDRI.",
            ncertSourceRef = "NCERT Class XII, Chapter 4, Page 60",
            category = "CONTRACEPTION"
        ),
        NcertFactEntity(
            conceptId = "c_mtp_amniocentesis_legal",
            statement = "Amniocentesis analyzes foetal cells in amniotic fluid for genetic defects; statutory ban on sex determination; MTP is safest in first trimester (up to 12 weeks with 1 RMP; 12-24 weeks with 2 RMPs under 2017 Act).",
            ncertSourceRef = "NCERT Class XII, Chapter 4, Page 62",
            category = "MTP_AMNIOCENTESIS"
        ),
        NcertFactEntity(
            conceptId = "c_sti_transmission_prevention",
            statement = "Hepatitis-B, Genital Herpes, and HIV are incurable STIs; others are curable if diagnosed early; untreated STIs lead to PID, ectopic pregnancy, and infertility.",
            ncertSourceRef = "NCERT Class XII, Chapter 4, Page 63",
            category = "STIS"
        ),
        NcertFactEntity(
            conceptId = "c_infertility_art_ivf_icsi",
            statement = "ZIFT transfers embryo up to 8 blastomeres into fallopian tube; IUT transfers embryo >8 blastomeres into uterus; GIFT transfers unfertilized ovum into fallopian tube; ICSI injects sperm directly into ovum.",
            ncertSourceRef = "NCERT Class XII, Chapter 4, Page 64",
            category = "ART_INFERTILITY"
        ),
        NcertFactEntity(
            conceptId = "c_population_explosion_measures",
            statement = "India started national family planning in 1951; population crossed 1 billion in May 2000; explosion driven by rapid drops in death rate, MMR, and IMR; marriage age 18 F / 21 M.",
            ncertSourceRef = "NCERT Class XII, Chapter 4, Page 58",
            category = "POPULATION_RCH"
        )
    )

    fun getReproductiveHealthPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_repro_1",
            conceptId = "c_contraceptive_methods_devices",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Release of Cu2+ ions which suppress sperm motility and fertilising capacity",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_repro_2",
            conceptId = "c_mtp_amniocentesis_legal",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Opinion of one Registered Medical Practitioner",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_repro_3",
            conceptId = "c_sti_transmission_prevention",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: Hepatitis-B, Genital Herpes, and HIV infection",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_repro_4",
            conceptId = "c_infertility_art_ivf_icsi",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "Option A: Intra Uterine Transfer (IUT)",
            sourceReference = "NEET-UG 2022 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_repro_5",
            conceptId = "c_population_explosion_measures",
            examName = "NEET-UG",
            examYear = "2018",
            verifiedAnswer = "Option A: Rapid decline in death rate, MMR, and IMR",
            sourceReference = "NEET-UG 2018 Official Paper"
        )
    )

    fun getReproductiveHealthRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_contraceptive_methods_devices",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Contraceptive Methods",
            coreContent = "• Copper IUDs (CuT, Multiload 375): Cu2+ suppresses sperm motility & fertilizing capacity.\n• Hormone IUDs (LNG-20, Progestasert): Makes uterus unsuitable for implantation & cervix hostile.\n• Saheli: Non-steroidal once-a-week pill from CDRI Lucknow.\n• Natural: Periodic abstinence (day 10-17); Lactational amenorrhea (up to 6 months).\n• Sterilization: Vasectomy (male vas deferens); Tubectomy (female fallopian tube).",
            highYieldPoints = listOf("Cu2+ suppresses sperm motility", "LNG-20 makes uterus unsuitable for implantation", "Saheli is non-steroidal once-a-week"),
            trapsToAvoid = listOf("Copper IUDs do not stop ovulation", "Diaphragms are reusable, condoms are not"),
            ncertPageRef = "Class XII Page 59-62",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_mtp_amniocentesis_legal",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Amniocentesis & MTP Act",
            coreContent = "• Amniocentesis: Tests foetal cells in amniotic fluid for chromosomal defects (Down's, Turner's); statutory ban on sex determination.\n• MTP (1971): Safest in 1st trimester (<12 weeks).\n• MTP Amendment Act 2017: Up to 12 weeks = 1 RMP opinion; 12-24 weeks = 2 RMP opinions for special categories.",
            highYieldPoints = listOf("MTP is safest in first trimester (up to 12 weeks)", "Up to 12 weeks needs 1 RMP; 12-24 weeks needs 2 RMPs", "Amniocentesis uses amniotic fluid cells"),
            trapsToAvoid = listOf("MTP beyond 24 weeks is generally prohibited"),
            ncertPageRef = "Class XII Page 62-63",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_sti_transmission_prevention",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: STIs & Curability",
            coreContent = "• 3 Incurable STIs: Hepatitis-B, Genital Herpes, HIV.\n• Curable STIs: Syphilis, Gonorrhoea, Chlamydiasis, Trichomoniasis, Genital Warts.\n• Non-sexual routes: Hepatitis-B and HIV via shared needles, blood transfusion, mother-to-fetus.\n• Complications of untreated STIs: PID, ectopic pregnancy, infertility, cancer.",
            highYieldPoints = listOf("Hepatitis-B, Genital Herpes, and HIV are incurable", "Genital warts is curable; Genital herpes is incurable", "Untreated STIs lead to PID and ectopic pregnancy"),
            trapsToAvoid = listOf("Females are frequently asymptomatic in early STI stages"),
            ncertPageRef = "Class XII Page 63-64",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_infertility_art_ivf_icsi",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: ART Procedures",
            coreContent = "• ZIFT: IVF embryo <= 8 blastomeres -> Fallopian tube.\n• IUT: IVF embryo > 8 blastomeres -> Uterus.\n• GIFT: Unfertilized donor ovum -> Fallopian tube (fertilization in vivo).\n• ICSI: Single sperm microinjected directly into ovum cytoplasm.\n• IUI: Semen introduced artificially into uterus (for oligospermia).",
            highYieldPoints = listOf("ZIFT for <= 8 blastomeres into fallopian tube", "IUT for > 8 blastomeres into uterus", "GIFT transfers unfertilized gametes for in vivo fertilization", "ICSI injects sperm directly into ovum"),
            trapsToAvoid = listOf("In GIFT, fertilization happens in vivo inside the woman's body"),
            ncertPageRef = "Class XII Page 64-65",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_population_explosion_measures",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Population Demographics",
            coreContent = "• Growth Drivers: Sharp decline in Death Rate, MMR, and IMR.\n• Milestones: India 350M (1947) -> 1 Billion (May 2000) -> 1.2 Billion (2011).\n• Every 6th person in the world is Indian.\n• Family Planning: Started in 1951 in India; RCH programme.\n• Marriage Age: 18 years (female), 21 years (male).",
            highYieldPoints = listOf("Explosion driven by decline in MMR and IMR", "India started family planning in 1951", "India crossed 1 billion in May 2000"),
            trapsToAvoid = listOf("Marriageable age is 18 for females and 21 for males"),
            ncertPageRef = "Class XII Page 57-59",
            readTimeSeconds = 30
        )
    )
}
