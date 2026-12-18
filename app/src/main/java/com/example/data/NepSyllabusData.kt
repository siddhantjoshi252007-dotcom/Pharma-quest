package com.example.data

object NepSyllabusData {

    val realms: List<SemesterRealm> = listOf(
        SemesterRealm(
            semester = 1,
            realmName = "Apothecary Meadow",
            emoji = "🌿",
            tagline = "Begin your pharmacy quest with anatomy, analysis & first compounding labs!",
            accentHex = 0xFF0E9F6E,
            softBgHex = 0xFFEEF9F4,
            totalCredits = 27,
            subjects = listOf(
                SyllabusSubject(
                    code = "BP101T",
                    title = "Human Anatomy & Physiology I",
                    shortTitle = "HAP I",
                    emoji = "🫀",
                    semester = 1,
                    credits = 4,
                    category = CourseCategory.CORE,
                    accentHex = 0xFFFF6B4A,
                    units = listOf(
                        JourneyNode(
                            id = "sem1_bp101t_u1", semester = 1, subjectCode = "BP101T",
                            subjectTitle = "HAP I", title = "Cell City & Tissues",
                            subtitle = "Unit I • Cellular Transport", emoji = "🔬", kind = NodeKind.LESSON,
                            topics = listOf("Human body homeostasis", "Cell organelles & plasma membrane", "Active vs passive transport", "Four basic tissue types"),
                            xpReward = 60, coinReward = 20
                        ),
                        JourneyNode(
                            id = "sem1_bp101t_u2", semester = 1, subjectCode = "BP101T",
                            subjectTitle = "HAP I", title = "Bones & Blood Trail",
                            subtitle = "Unit II-III • Skeletal & Blood", emoji = "🦴", kind = NodeKind.LESSON,
                            topics = listOf("Integumentary skin layers", "Axial & appendicular skeleton", "RBC, WBC & hemostasis cascade", "ABO blood grouping & Rh factor"),
                            xpReward = 70, coinReward = 25
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP102T",
                    title = "Pharmaceutical Analysis I",
                    shortTitle = "Analysis I",
                    emoji = "🧪",
                    semester = 1,
                    credits = 4,
                    category = CourseCategory.CORE,
                    accentHex = 0xFF0891B2,
                    units = listOf(
                        JourneyNode(
                            id = "sem1_bp102t_chest", semester = 1, subjectCode = "BP102T",
                            subjectTitle = "Analysis I", title = "Meadow Supply Chest",
                            subtitle = "Bonus • Titration Stash", emoji = "🎁", kind = NodeKind.TREASURE,
                            topics = listOf("Claim +60 Coins & +40 XP bonus!"),
                            xpReward = 40, coinReward = 60
                        ),
                        JourneyNode(
                            id = "sem1_bp102t_u1", semester = 1, subjectCode = "BP102T",
                            subjectTitle = "Analysis I", title = "Acid-Base Lab Duel",
                            subtitle = "Lab • Volumetric Titration", emoji = "⚗️", kind = NodeKind.LAB,
                            topics = listOf("Molarity, normality & ppm prep", "Errors & pharmacopoeia limits", "Acid-base neutralization curves", "Complexometric EDTA titration"),
                            xpReward = 80, coinReward = 30
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP103T",
                    title = "Pharmaceutics I",
                    shortTitle = "Pharmaceutics I",
                    emoji = "💊",
                    semester = 1,
                    credits = 4,
                    category = CourseCategory.CORE,
                    accentHex = 0xFF7C5CFC,
                    units = listOf(
                        JourneyNode(
                            id = "sem1_bp103t_u1", semester = 1, subjectCode = "BP103T",
                            subjectTitle = "Pharmaceutics I", title = "Dosage Craft Gate",
                            subtitle = "Unit I-II • Prescriptions", emoji = "📜", kind = NodeKind.LESSON,
                            topics = listOf("History of Indian Pharmacopoeia", "Parts of a valid prescription", "Posology dose formulas (Young's, Clark's)", "Powders, syrups & elixirs"),
                            xpReward = 75, coinReward = 25
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP104T",
                    title = "Pharmaceutical Inorganic Chemistry",
                    shortTitle = "Inorganic Chem",
                    emoji = "🧂",
                    semester = 1,
                    credits = 4,
                    category = CourseCategory.CORE,
                    accentHex = 0xFFF59E0B,
                    units = listOf(
                        JourneyNode(
                            id = "sem1_bp104t_u1", semester = 1, subjectCode = "BP104T",
                            subjectTitle = "Inorganic Chem", title = "Limit Test Forge",
                            subtitle = "Unit I-III • Impurities", emoji = "🧫", kind = NodeKind.LESSON,
                            topics = listOf("Limit tests for Cl, SO4, Fe & As", "Buffers & isotonic solutions", "Antacids & acidifying agents", "Electrolyte replacement (ORS)"),
                            xpReward = 70, coinReward = 25
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP105T",
                    title = "Communication Skills (NEP AEC)",
                    shortTitle = "Comm Skills",
                    emoji = "🗣️",
                    semester = 1,
                    credits = 2,
                    category = CourseCategory.NEP_AEC,
                    accentHex = 0xFF65A30D,
                    units = listOf(
                        JourneyNode(
                            id = "sem1_bp105t_boss", semester = 1, subjectCode = "BP105T",
                            subjectTitle = "Meadow Viva Boss", title = "Prof. Mint's Viva Trial",
                            subtitle = "Boss • Sem 1 Capstone", emoji = "🐉", kind = NodeKind.BOSS,
                            topics = listOf("Patient communication barriers", "Active listening in dispensing", "Sem 1 combined rapid viva", "Earn Meadow Crown Trophy!"),
                            xpReward = 140, coinReward = 65
                        )
                    )
                )
            )
        ),
        SemesterRealm(
            semester = 2,
            realmName = "Elixir Valley",
            emoji = "⚗️",
            tagline = "Master organic reactions, metabolic pathways & body control systems!",
            accentHex = 0xFFFF6B4A,
            softBgHex = 0xFFFFEFE8,
            totalCredits = 29,
            subjects = listOf(
                SyllabusSubject(
                    code = "BP201T", title = "Human Anatomy & Physiology II", shortTitle = "HAP II",
                    emoji = "🧠", semester = 2, credits = 4, category = CourseCategory.CORE, accentHex = 0xFFDB2777,
                    units = listOf(
                        JourneyNode(
                            id = "sem2_bp201t_u1", semester = 2, subjectCode = "BP201T",
                            subjectTitle = "HAP II", title = "Neural Spark Bridge",
                            subtitle = "Unit I • Nervous System", emoji = "⚡", kind = NodeKind.LESSON,
                            topics = listOf("Neuron action potential", "Brain lobes & meninges", "12 Cranial nerves mnemonics", "Reflex arc & neurotransmitters"),
                            xpReward = 75, coinReward = 25
                        ),
                        JourneyNode(
                            id = "sem2_bp201t_u2", semester = 2, subjectCode = "BP201T",
                            subjectTitle = "HAP II", title = "Endocrine & Renal",
                            subtitle = "Unit IV-V • Hormones", emoji = "🫁", kind = NodeKind.LESSON,
                            topics = listOf("Pituitary, thyroid & adrenal axes", "Nephron urine formation", "Digestion enzymes & liver bile", "Gametogenesis overview"),
                            xpReward = 75, coinReward = 25
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP202T", title = "Pharmaceutical Organic Chemistry I", shortTitle = "POC I",
                    emoji = "⬡", semester = 2, credits = 4, category = CourseCategory.CORE, accentHex = 0xFF7C5CFC,
                    units = listOf(
                        JourneyNode(
                            id = "sem2_bp202t_u1", semester = 2, subjectCode = "BP202T",
                            subjectTitle = "POC I", title = "SN1 vs SN2 Arena",
                            subtitle = "Unit II-III • Mechanisms", emoji = "⚔️", kind = NodeKind.LAB,
                            topics = listOf("IUPAC nomenclature basics", "Markovnikov & Saytzeff rules", "SN1 vs SN2 stereochemistry", "E1 vs E2 elimination duels"),
                            xpReward = 85, coinReward = 30
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP203T", title = "Biochemistry", shortTitle = "Biochemistry",
                    emoji = "🧬", semester = 2, credits = 4, category = CourseCategory.CORE, accentHex = 0xFF0E9F6E,
                    units = listOf(
                        JourneyNode(
                            id = "sem2_bp203t_chest", semester = 2, subjectCode = "BP203T",
                            subjectTitle = "Biochemistry", title = "ATP Treasure Vault",
                            subtitle = "Bonus • Energy Gem Stash", emoji = "🎁", kind = NodeKind.TREASURE,
                            topics = listOf("Claim +70 Coins & +45 XP bonus!"),
                            xpReward = 45, coinReward = 70
                        ),
                        JourneyNode(
                            id = "sem2_bp203t_u1", semester = 2, subjectCode = "BP203T",
                            subjectTitle = "Biochemistry", title = "Glycolysis & Krebs",
                            subtitle = "Unit II • Bioenergetics", emoji = "🔋", kind = NodeKind.LESSON,
                            topics = listOf("Glycolysis rate-limiting steps", "TCA cycle ATP yield", "Beta-oxidation of fatty acids", "Enzyme inhibition (Km & Vmax)"),
                            xpReward = 80, coinReward = 30
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP204T", title = "Pathophysiology", shortTitle = "Pathophysiology",
                    emoji = "🩺", semester = 2, credits = 4, category = CourseCategory.CORE, accentHex = 0xFFEA580C,
                    units = listOf(
                        JourneyNode(
                            id = "sem2_bp204t_boss", semester = 2, subjectCode = "BP204T",
                            subjectTitle = "Elixir Viva Boss", title = "Dr. Cell's Pathology Boss",
                            subtitle = "Boss • Sem 2 Capstone", emoji = "🐉", kind = NodeKind.BOSS,
                            topics = listOf("Inflammation mediators & edema", "Hypertension & atherosclerosis", "Diabetes mellitus pathogenesis", "Asthma & peptic ulcer"),
                            xpReward = 150, coinReward = 75
                        )
                    )
                )
            )
        ),
        SemesterRealm(
            semester = 3,
            realmName = "Molecule Cove",
            emoji = "🧪",
            tagline = "Sail through stereochemistry, microbes & pharmaceutical engineering!",
            accentHex = 0xFF0891B2,
            softBgHex = 0xFFE3F9FC,
            totalCredits = 24,
            subjects = listOf(
                SyllabusSubject(
                    code = "BP301T", title = "Pharm Organic Chemistry II", shortTitle = "POC II",
                    emoji = "💍", semester = 3, credits = 4, category = CourseCategory.CORE, accentHex = 0xFF7C5CFC,
                    units = listOf(
                        JourneyNode(
                            id = "sem3_bp301t_u1", semester = 3, subjectCode = "BP301T",
                            subjectTitle = "POC II", title = "Benzene Reef",
                            subtitle = "Unit I-II • Aromaticity", emoji = "🌊", kind = NodeKind.LESSON,
                            topics = listOf("Hückel's 4n+2 rule", "Ortho/para vs meta directors", "Phenols, amines & acidity", "Fats, oils & saponification value"),
                            xpReward = 80, coinReward = 30
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP302T", title = "Physical Pharmaceutics I", shortTitle = "Physical Pharm I",
                    emoji = "⚖️", semester = 3, credits = 4, category = CourseCategory.CORE, accentHex = 0xFF0891B2,
                    units = listOf(
                        JourneyNode(
                            id = "sem3_bp302t_u1", semester = 3, subjectCode = "BP302T",
                            subjectTitle = "Physical Pharm I", title = "HLB & Solubility Bay",
                            subtitle = "Unit I-IV • Interfaces", emoji = "🫧", kind = NodeKind.LAB,
                            topics = listOf("Raoult's law & partition coeff", "Surfactants & HLB scale", "Complexation & buffers", "pH & protein binding"),
                            xpReward = 85, coinReward = 30
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP303T", title = "Pharmaceutical Microbiology", shortTitle = "Microbiology",
                    emoji = "🦠", semester = 3, credits = 4, category = CourseCategory.CORE, accentHex = 0xFF65A30D,
                    units = listOf(
                        JourneyNode(
                            id = "sem3_bp303t_chest", semester = 3, subjectCode = "BP303T",
                            subjectTitle = "Microbiology", title = "Sterile Supply Chest",
                            subtitle = "Bonus • Lab Coin Stash", emoji = "🎁", kind = NodeKind.TREASURE,
                            topics = listOf("Claim +75 Coins & +50 XP bonus!"),
                            xpReward = 50, coinReward = 75
                        ),
                        JourneyNode(
                            id = "sem3_bp303t_boss", semester = 3, subjectCode = "BP303T",
                            subjectTitle = "Microbiology Boss", title = "Autoclave Guardian",
                            subtitle = "Boss • Sterilization Viva", emoji = "🐉", kind = NodeKind.BOSS,
                            topics = listOf("Gram staining steps", "Moist heat (121°C, 15 psi)", "Laminar air flow HEPA specs", "Microbial assay methods"),
                            xpReward = 155, coinReward = 80
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP305V", title = "Indian Knowledge System (NEP VAC)", shortTitle = "IKS Ayurveda",
                    emoji = "🪷", semester = 3, credits = 2, category = CourseCategory.NEP_AEC, accentHex = 0xFFF59E0B,
                    units = listOf(
                        JourneyNode(
                            id = "sem3_bp305v_u1", semester = 3, subjectCode = "BP305V",
                            subjectTitle = "IKS Ayurveda", title = "Botanical Heritage",
                            subtitle = "NEP VAC • Traditional Rx", emoji = "🌿", kind = NodeKind.LESSON,
                            topics = listOf("Ayurveda, Siddha & Unani roots", "Charaka & Sushruta highlights", "Ethnopharmacology & Ashwagandha", "Sustainable herbal harvesting"),
                            xpReward = 65, coinReward = 25
                        )
                    )
                )
            )
        ),
        SemesterRealm(
            semester = 4,
            realmName = "Capsule Ridge",
            emoji = "💊",
            tagline = "Climb the heights of Pharmacology I, Medicinal Chem & Pharmacognosy!",
            accentHex = 0xFF7C5CFC,
            softBgHex = 0xFFF3EFFF,
            totalCredits = 28,
            subjects = listOf(
                SyllabusSubject(
                    code = "BP402T", title = "Medicinal Chemistry I", shortTitle = "Med Chem I",
                    emoji = "💠", semester = 4, credits = 4, category = CourseCategory.CORE, accentHex = 0xFF7C5CFC,
                    units = listOf(
                        JourneyNode(
                            id = "sem4_bp402t_u1", semester = 4, subjectCode = "BP402T",
                            subjectTitle = "Med Chem I", title = "SAR Peak Trail",
                            subtitle = "Unit I-II • Physicochemical", emoji = "⛰️", kind = NodeKind.LESSON,
                            topics = listOf("Bioisosterism & log P", "Phase I & II drug metabolism", "Adrenergic SAR (catechol ring)", "Cholinergic agonist structure"),
                            xpReward = 90, coinReward = 35
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP404T", title = "Pharmacology I", shortTitle = "Pharmacology I",
                    emoji = "🎯", semester = 4, credits = 4, category = CourseCategory.CORE, accentHex = 0xFFFF6B4A,
                    units = listOf(
                        JourneyNode(
                            id = "sem4_bp404t_chest", semester = 4, subjectCode = "BP404T",
                            subjectTitle = "Pharmacology I", title = "Receptor Relic Chest",
                            subtitle = "Bonus • Ridge Stash", emoji = "🎁", kind = NodeKind.TREASURE,
                            topics = listOf("Claim +85 Coins & +55 XP bonus!"),
                            xpReward = 55, coinReward = 85
                        ),
                        JourneyNode(
                            id = "sem4_bp404t_u1", semester = 4, subjectCode = "BP404T",
                            subjectTitle = "Pharmacology I", title = "ADME & ANS Summit",
                            subtitle = "Unit I-IV • Core PK/PD", emoji = "🚀", kind = NodeKind.LESSON,
                            topics = listOf("ADME pharmacokinetics basics", "First-order vs zero-order", "GPCR & ion-channel receptors", "Beta-blockers vs muscarinics"),
                            xpReward = 95, coinReward = 35
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP405T", title = "Pharmacognosy I", shortTitle = "Cognosy I",
                    emoji = "🌱", semester = 4, credits = 4, category = CourseCategory.CORE, accentHex = 0xFF65A30D,
                    units = listOf(
                        JourneyNode(
                            id = "sem4_bp405t_boss", semester = 4, subjectCode = "BP405T",
                            subjectTitle = "Capsule Ridge Boss", title = "Grand Receptor Trial",
                            subtitle = "Boss • Sem 4 Capstone", emoji = "🐉", kind = NodeKind.BOSS,
                            topics = listOf("Crude drug classification", "Adulteration detection methods", "CNS sedatives & anticonvulsants", "General anesthetics MOA"),
                            xpReward = 170, coinReward = 90
                        )
                    )
                )
            )
        ),
        SemesterRealm(
            semester = 5,
            realmName = "Synthesis Spire",
            emoji = "🔬",
            tagline = "Scale up into Industrial Pharmacy, Med Chem II & Drug Laws!",
            accentHex = 0xFFDB2777,
            softBgHex = 0xFFFCE8F3,
            totalCredits = 26,
            subjects = listOf(
                SyllabusSubject(
                    code = "BP502T", title = "Industrial Pharmacy I", shortTitle = "Ind. Pharm I",
                    emoji = "🏭", semester = 5, credits = 4, category = CourseCategory.CORE, accentHex = 0xFFEA580C,
                    units = listOf(
                        JourneyNode(
                            id = "sem5_bp502t_u1", semester = 5, subjectCode = "BP502T",
                            subjectTitle = "Ind. Pharm I", title = "Tablet Punch Tower",
                            subtitle = "Unit II • Compression", emoji = "⚙️", kind = NodeKind.LAB,
                            topics = listOf("Preformulation BCS classes", "Wet vs dry granulation", "Tablet defects (capping, sticking)", "Hard vs soft gelatin capsules"),
                            xpReward = 95, coinReward = 35
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP503T", title = "Pharmacology II", shortTitle = "Pharmacology II",
                    emoji = "❤️", semester = 5, credits = 4, category = CourseCategory.CORE, accentHex = 0xFFFF6B4A,
                    units = listOf(
                        JourneyNode(
                            id = "sem5_bp503t_u1", semester = 5, subjectCode = "BP503T",
                            subjectTitle = "Pharmacology II", title = "Cardio Pulse Hall",
                            subtitle = "Unit I-II • CVS Drugs", emoji = "💓", kind = NodeKind.LESSON,
                            topics = listOf("Antihypertensive classes (ACEi, ARB)", "Antiarrhythmic Vaughan-Williams", "Loop vs thiazide diuretics", "NSAIDs & COX-2 selectivity"),
                            xpReward = 95, coinReward = 35
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP505T", title = "Pharmaceutical Jurisprudence", shortTitle = "Jurisprudence",
                    emoji = "⚖️", semester = 5, credits = 4, category = CourseCategory.CORE, accentHex = 0xFFF59E0B,
                    units = listOf(
                        JourneyNode(
                            id = "sem5_bp505t_boss", semester = 5, subjectCode = "BP505T",
                            subjectTitle = "Spire Law Boss", title = "Schedule X Tribunal",
                            subtitle = "Boss • Drug Acts Viva", emoji = "🐉", kind = NodeKind.BOSS,
                            topics = listOf("Drugs & Cosmetics Act 1940", "Schedule H, H1, X, M & Y", "NDPS Act & Pharmacy Act 1948", "DPCO & Intellectual Property"),
                            xpReward = 175, coinReward = 95
                        )
                    )
                )
            )
        ),
        SemesterRealm(
            semester = 6,
            realmName = "Clinic Crossing",
            emoji = "🏥",
            tagline = "Battle infections with antibiotics, master Biopharmaceutics & QA!",
            accentHex = 0xFFF59E0B,
            softBgHex = 0xFFFFF6DB,
            totalCredits = 30,
            subjects = listOf(
                SyllabusSubject(
                    code = "BP602T", title = "Pharmacology III", shortTitle = "Pharmacology III",
                    emoji = "🦠", semester = 6, credits = 4, category = CourseCategory.CORE, accentHex = 0xFF0E9F6E,
                    units = listOf(
                        JourneyNode(
                            id = "sem6_bp602t_u1", semester = 6, subjectCode = "BP602T",
                            subjectTitle = "Pharmacology III", title = "Antibiotic Shield",
                            subtitle = "Unit II-III • Chemotherapy", emoji = "🛡️", kind = NodeKind.LESSON,
                            topics = listOf("Cell wall vs protein inhibitors", "Beta-lactamase resistance", "Anti-TB RIPE regimen", "Anticancer toxicity basics"),
                            xpReward = 100, coinReward = 40
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP604T", title = "Biopharmaceutics & PK", shortTitle = "Biopharmaceutics",
                    emoji = "📈", semester = 6, credits = 4, category = CourseCategory.CORE, accentHex = 0xFF0891B2,
                    units = listOf(
                        JourneyNode(
                            id = "sem6_bp604t_chest", semester = 6, subjectCode = "BP604T",
                            subjectTitle = "Biopharmaceutics", title = "AUC Golden Chest",
                            subtitle = "Bonus • Clinic Stash", emoji = "🎁", kind = NodeKind.TREASURE,
                            topics = listOf("Claim +95 Coins & +60 XP bonus!"),
                            xpReward = 60, coinReward = 95
                        ),
                        JourneyNode(
                            id = "sem6_bp604t_boss", semester = 6, subjectCode = "BP604T",
                            subjectTitle = "Clinic Boss", title = "Bioavailability Duel",
                            subtitle = "Boss • PK Curves Viva", emoji = "🐉", kind = NodeKind.BOSS,
                            topics = listOf("AUC, Cmax & Tmax curves", "Absolute vs relative F", "Half-life t1/2 & clearance", "Bioequivalence 80–125% rule"),
                            xpReward = 180, coinReward = 100
                        )
                    )
                )
            )
        ),
        SemesterRealm(
            semester = 7,
            realmName = "Formulation Citadel",
            emoji = "🏭",
            tagline = "Unlock HPLC, Novel Drug Delivery & Clinical Pharmacy Practice!",
            accentHex = 0xFF65A30D,
            softBgHex = 0xFFF1FAD7,
            totalCredits = 24,
            subjects = listOf(
                SyllabusSubject(
                    code = "BP701T", title = "Instrumental Methods of Analysis", shortTitle = "Instrumental Analysis",
                    emoji = "🌈", semester = 7, credits = 4, category = CourseCategory.CORE, accentHex = 0xFF7C5CFC,
                    units = listOf(
                        JourneyNode(
                            id = "sem7_bp701t_u1", semester = 7, subjectCode = "BP701T",
                            subjectTitle = "Instrumental Analysis", title = "UV & HPLC Spectra",
                            subtitle = "Unit I-IV • Chromatography", emoji = "📊", kind = NodeKind.LAB,
                            topics = listOf("Beer-Lambert law deviations", "IR functional group peaks", "HPLC detectors & columns", "Gas chromatography retention"),
                            xpReward = 105, coinReward = 40
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP704T", title = "Novel Drug Delivery Systems", shortTitle = "NDDS",
                    emoji = "🎯", semester = 7, credits = 4, category = CourseCategory.CORE, accentHex = 0xFF0E9F6E,
                    units = listOf(
                        JourneyNode(
                            id = "sem7_bp704t_boss", semester = 7, subjectCode = "BP704T",
                            subjectTitle = "Citadel Boss", title = "Nanocarrier Master",
                            subtitle = "Boss • Targeted DDS", emoji = "🐉", kind = NodeKind.BOSS,
                            topics = listOf("Controlled release matrix systems", "Liposomes & niosomes", "Transdermal patch layers", "Ocular & mucoadhesive DDS"),
                            xpReward = 190, coinReward = 110
                        )
                    )
                )
            )
        ),
        SemesterRealm(
            semester = 8,
            realmName = "Grand Apotheca Summit",
            emoji = "🎓",
            tagline = "Conquer Biostatistics, Public Health & your final Project Viva!",
            accentHex = 0xFFEA580C,
            softBgHex = 0xFFFFF0E0,
            totalCredits = 22,
            subjects = listOf(
                SyllabusSubject(
                    code = "BP801T", title = "Biostatistics & Research", shortTitle = "Biostats",
                    emoji = "📐", semester = 8, credits = 4, category = CourseCategory.CORE, accentHex = 0xFF0891B2,
                    units = listOf(
                        JourneyNode(
                            id = "sem8_bp801t_u1", semester = 8, subjectCode = "BP801T",
                            subjectTitle = "Biostats", title = "p-Value Observatory",
                            subtitle = "Unit I-III • Clinical Trials", emoji = "🔭", kind = NodeKind.LESSON,
                            topics = listOf("Mean, SD, variance & SEM", "t-test, ANOVA & chi-square", "Null hypothesis & p < 0.05", "Phase I–IV clinical design"),
                            xpReward = 110, coinReward = 45
                        )
                    )
                ),
                SyllabusSubject(
                    code = "BP813PW", title = "Major Project & Final Viva", shortTitle = "Capstone Viva",
                    emoji = "🏆", semester = 8, credits = 6, category = CourseCategory.PROJECT, accentHex = 0xFFF59E0B,
                    units = listOf(
                        JourneyNode(
                            id = "sem8_bp813pw_boss", semester = 8, subjectCode = "BP813PW",
                            subjectTitle = "Grand Finale", title = "Crown of B.Pharm!",
                            subtitle = "Final Boss • GPAT & Viva", emoji = "👑", kind = NodeKind.BOSS,
                            topics = listOf("Literature review & objectives", "Methodology & ethics approval", "Thesis defense & publication", "Celebrate your B.Pharm Degree!"),
                            xpReward = 250, coinReward = 150
                        )
                    )
                )
            )
        )
    )

    fun realmFor(semester: Int): SemesterRealm = realms.firstOrNull { it.semester == semester } ?: realms.first()

    fun allSubjects(): List<SyllabusSubject> = realms.flatMap { it.subjects }

    fun allNodes(): List<JourneyNode> = realms.flatMap { it.journeyNodes }
}
