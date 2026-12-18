package com.example.data

object QuestEncounterData {

    fun stepsForNode(node: JourneyNode): List<StoryStep> {
        return when {
            node.subjectCode.startsWith("BP101") -> listOf(
                StoryStep(
                    "🫀", "Dr. Pulse", "Ward 1 • Homeostasis",
                    "A marathon runner arrives sweating heavily. Which feedback loop stabilizes their body temperature?",
                    listOf("Negative feedback loop", "Positive feedback cascade", "Feed-forward paralysis", "Passive osmosis only"),
                    0, "Negative feedback opposes the change (sweating cools the body back toward 37°C)."
                ),
                StoryStep(
                    "🔬", "Lab Sprite", "Cell Gate",
                    "Which organelle packs newly synthesized proteins into secretory vesicles for export?",
                    listOf("Mitochondria", "Golgi apparatus", "Lysosome", "Peroxisome"),
                    1, "The Golgi apparatus modifies, sorts, and packages proteins — the cell's dispatch pharmacy!"
                ),
                StoryStep(
                    "🩸", "Nurse Tara", "Blood Bank",
                    "A patient has blood group AB+. Which blood type is considered the universal RBC donor in emergencies?",
                    listOf("AB+", "A−", "O−", "B+"),
                    2, "O− lacks A, B, and Rh antigens on RBCs, minimizing acute hemolytic reactions."
                )
            )
            node.subjectCode.startsWith("BP102") -> listOf(
                StoryStep(
                    "🧪", "Prof. Burette", "Titration Bench",
                    "You titrate HCl with standard NaOH. Which indicator turns pale pink sharply at the endpoint (~pH 8.3)?",
                    listOf("Methyl orange", "Phenolphthalein", "Starch solution", "Eriochrome Black T"),
                    1, "Phenolphthalein is colorless in acid and turns pink in basic media around pH 8.2–10."
                ),
                StoryStep(
                    "⚗️", "Lab Sprite", "QC Check",
                    "What is the chelating titrant used to measure total water hardness (Ca²⁺/Mg²⁺)?",
                    listOf("KMnO₄", "Disodium EDTA", "AgNO₃", "Na₂S₂O₃"),
                    1, "EDTA forms stable 1:1 chelate complexes with divalent metal ions like Ca²⁺ and Mg²⁺."
                ),
                StoryStep(
                    "📏", "Prof. Burette", "Accuracy Check",
                    "Two analysts get 99.1%, 99.2%, 99.1% for a standard actually containing 95.0%. Their data is:",
                    listOf("Accurate & precise", "Precise but inaccurate", "Neither accurate nor precise", "Completely random"),
                    1, "Values cluster tightly (high precision) but deviate from the true 95.0% value (systematic error!)."
                )
            )
            node.subjectCode.startsWith("BP103") -> listOf(
                StoryStep(
                    "📜", "Apothecary Leo", "Dispensing Counter",
                    "A prescription reads 'q.i.d. p.c.'. What does this Latin instruction tell the patient?",
                    listOf("Twice daily before food", "Four times daily after meals", "Once nightly at bedtime", "Every alternate morning"),
                    1, "'q.i.d.' = quater in die (4×/day) and 'p.c.' = post cibos (after meals)."
                ),
                StoryStep(
                    "💊", "Apothecary Leo", "Pediatric Dose",
                    "A 6-year-old needs a syrup whose adult dose is 300 mg. Using Young's formula, what is the dose?",
                    listOf("100 mg", "150 mg", "50 mg", "200 mg"),
                    0, "Young's rule: [Age / (Age + 12)] × Adult = [6 / 18] × 300 = 100 mg!"
                ),
                StoryStep(
                    "🧴", "Syrup Scout", "Formulation Shelf",
                    "According to Indian Pharmacopoeia (IP), Simple Syrup contains sucrose at what w/w concentration?",
                    listOf("25% w/w", "45% w/w", "66.7% w/w", "85% w/v"),
                    2, "IP Simple Syrup is 66.7% w/w sucrose — high osmotic pressure makes it self-preserving!"
                )
            )
            node.subjectCode.startsWith("BP104") -> listOf(
                StoryStep(
                    "🧂", "Forge Master", "Limit Test Lab",
                    "In the IP limit test for Chloride, white opalescence forms due to precipitation of:",
                    listOf("BaSO₄", "AgCl", "Fe(SCN)₃", "PbS"),
                    1, "Chloride ions react with AgNO₃ in dilute HNO₃ to produce opalescent AgCl."
                ),
                StoryStep(
                    "🛡️", "Clinic Aid", "Electrolyte Ward",
                    "Why is glucose included alongside NaCl in WHO Oral Rehydration Salts (ORS)?",
                    listOf("Only for sweet taste", "Enhances Na⁺/water co-transport (SGLT-1)", "Lowers stomach pH to 1", "Preserves color"),
                    1, "Glucose drives the SGLT-1 co-transporter in the gut, pulling Na⁺ and water inside!"
                ),
                StoryStep(
                    "🔥", "Forge Master", "Antacid Shelf",
                    "Which antacid pair balances constipation and laxative side effects together?",
                    listOf("Al(OH)₃ + Mg(OH)₂", "NaHCO₃ + CaCl₂", "HCl + NaOH", "FeSO₄ + KCl"),
                    0, "Aluminum salts constipate while Magnesium salts act as laxatives — combined they balance out!"
                )
            )
            node.subjectCode.startsWith("BP201") || node.subjectCode.startsWith("BP204") -> listOf(
                StoryStep(
                    "🧠", "Dr. Synapse", "Neural Bridge",
                    "Which cranial nerve slows the heart rate via parasympathetic acetylcholine release?",
                    listOf("Optic (II)", "Trigeminal (V)", "Vagus (X)", "Hypoglossal (XII)"),
                    2, "The Vagus nerve (CN X) carries major parasympathetic outflow to the heart and gut."
                ),
                StoryStep(
                    "⚡", "Dr. Cell", "Action Potential",
                    "Rapid depolarization of a neuron membrane is primarily caused by opening of:",
                    listOf("Voltage-gated Na⁺ channels", "Cl⁻ leak pumps", "Insulin receptors", "HbO₂ binding"),
                    0, "Influx of positive Na⁺ flips the membrane potential from −70 mV toward +30 mV."
                ),
                StoryStep(
                    "🩺", "Dr. Cell", "Pathology Ward",
                    "Which cardinal sign of acute inflammation is Latin for 'swelling'?",
                    listOf("Rubor", "Calor", "Tumor", "Dolor"),
                    2, "Rubor = redness, Calor = heat, Tumor = swelling (edema), Dolor = pain!"
                )
            )
            node.subjectCode.startsWith("BP202") || node.subjectCode.startsWith("BP301") -> listOf(
                StoryStep(
                    "⬡", "Chem Knight", "Mechanism Arena",
                    "Which substrate reacts fastest by an SN1 mechanism through a stable carbocation?",
                    listOf("Methyl bromide", "1° alkyl halide", "3° alkyl halide", "Vinyl chloride"),
                    2, "Tertiary (3°) carbocations are best stabilized by hyperconjugation and inductive effects."
                ),
                StoryStep(
                    "💍", "Chem Knight", "Benzene Reef",
                    "According to Hückel's rule, how many π-electrons make a planar cyclic ring aromatic?",
                    listOf("4n", "4n + 2", "2n + 1", "Only 8"),
                    1, "Benzene has 6 π-electrons (n = 1 in 4n + 2), granting extra resonance stability!"
                ),
                StoryStep(
                    "⚔️", "Prof. Stereo", "Elimination Gate",
                    "Saytzeff's (Zaitsev's) rule predicts the major alkene product in elimination is the:",
                    listOf("Least substituted", "Most substituted & stable", "Always cis isomer", "Unconjugated radical"),
                    1, "More substituted alkenes are lower in energy and thermodynamically favored."
                )
            )
            node.subjectCode.startsWith("BP203") -> listOf(
                StoryStep(
                    "🔋", "Bio Guide", "Mitochondria Bay",
                    "Which enzyme is the key committed rate-limiting step of glycolysis?",
                    listOf("Hexokinase", "Phosphofructokinase-1 (PFK-1)", "Amylase", "Pepsin"),
                    1, "PFK-1 converts Fructose-6-phosphate to Fructose-1,6-bisphosphate, tightly regulated by ATP/AMP."
                ),
                StoryStep(
                    "🧬", "Bio Guide", "Enzyme Kinetics",
                    "In competitive inhibition, how do apparent Km and Vmax change?",
                    listOf("Km increases, Vmax unchanged", "Km unchanged, Vmax decreases", "Both decrease", "Both increase"),
                    0, "Extra substrate outcompetes the inhibitor, so Vmax is still reached at higher [S] (higher Km)."
                ),
                StoryStep(
                    "⚡", "Bio Guide", "Metabolism Gate",
                    "Where does the Krebs (TCA) cycle take place in eukaryotic cells?",
                    listOf("Cytosol", "Mitochondrial matrix", "Nucleus", "Smooth ER"),
                    1, "All TCA enzymes (except membrane-bound succinate dehydrogenase) reside in the mitochondrial matrix."
                )
            )
            node.subjectCode.startsWith("BP303") -> listOf(
                StoryStep(
                    "🦠", "Micro Scout", "Sterile Lab",
                    "Standard steam sterilization (autoclaving) runs at which condition for 15 minutes?",
                    listOf("100°C, 0 psi", "121°C, 15 psi", "60°C, 5 psi", "250°C, 30 psi"),
                    1, "Moist heat at 121°C under 15 psi kills even heat-resistant bacterial endospores."
                ),
                StoryStep(
                    "🔬", "Micro Scout", "Staining Bench",
                    "After Gram staining, Gram-positive bacteria appear what color under the microscope?",
                    listOf("Pink/Red", "Purple/Violet", "Colorless", "Bright green"),
                    1, "Thick peptidoglycan retains the crystal violet–iodine complex during decolorization."
                ),
                StoryStep(
                    "💨", "Cleanroom Aid", "HEPA Gate",
                    "HEPA filters used in laminar air flow cabinets trap 99.97% of particles down to:",
                    listOf("50 µm", "10 µm", "0.3 µm", "5 mm"),
                    2, "0.3 µm is the most penetrating particle size, captured efficiently by HEPA fibers."
                )
            )
            node.subjectCode.startsWith("BP404") || node.subjectCode.startsWith("BP503") || node.subjectCode.startsWith("BP602") -> listOf(
                StoryStep(
                    "🎯", "Dr. Receptor", "PK/PD Lab",
                    "Which pharmacokinetic parameter quantifies the fraction of unchanged drug reaching systemic circulation?",
                    listOf("Volume of distribution", "Bioavailability (F)", "Potency (EC50)", "Therapeutic index"),
                    1, "IV dosing gives 100% bioavailability (F = 1.0); oral F drops due to absorption/first-pass effect."
                ),
                StoryStep(
                    "💓", "Cardio Chief", "Pulse Ward",
                    "A dry persistent cough is a classic adverse effect of which antihypertensive class?",
                    listOf("Calcium channel blockers", "ACE inhibitors (e.g., Enalapril)", "Thiazide diuretics", "Beta-blockers"),
                    1, "ACE inhibitors block bradykinin breakdown, irritating airways to cause a dry cough."
                ),
                StoryStep(
                    "🛡️", "ID Ranger", "Antibiotic Vault",
                    "Penicillins and cephalosporins kill bacteria mainly by inhibiting:",
                    listOf("30S ribosome", "DNA gyrase", "Peptidoglycan cell wall synthesis", "Folic acid uptake"),
                    2, "Beta-lactams bind PBPs (transpeptidases), weakening bacterial cell walls."
                )
            )
            node.subjectCode.startsWith("BP502") -> listOf(
                StoryStep(
                    "🏭", "Prod. Lead", "Compression Floor",
                    "When the upper crown of a tablet separates horizontally after ejection, the defect is called:",
                    listOf("Mottling", "Capping", "Picking", "Erosion"),
                    1, "Capping is caused by trapped air, excess fines, or overly rapid decompression."
                ),
                StoryStep(
                    "⚙️", "Prod. Lead", "BCS Gate",
                    "A BCS Class II drug exhibits which solubility/permeability profile?",
                    listOf("High sol, High perm", "Low sol, High perm", "High sol, Low perm", "Low sol, Low perm"),
                    1, "BCS II drugs dissolve slowly — dissolution is their rate-limiting step!"
                ),
                StoryStep(
                    "💊", "Capsule Tech", "Shell Room",
                    "Which size empty hard gelatin capsule holds the LARGEST fill volume?",
                    listOf("Size 000", "Size 0", "Size 3", "Size 5"),
                    0, "Capsule numbering runs inversely: 000 is the largest and 5 is the smallest!"
                )
            )
            node.subjectCode.startsWith("BP505") -> listOf(
                StoryStep(
                    "⚖️", "Inspector Rao", "Law Hall",
                    "Under the Drugs & Cosmetics Rules, GMP requirements for factories fall under which Schedule?",
                    listOf("Schedule G", "Schedule H", "Schedule M", "Schedule X"),
                    2, "Schedule M specifies Good Manufacturing Practices (GMP) for pharmaceutical premises."
                ),
                StoryStep(
                    "📋", "Inspector Rao", "Rx Counter",
                    "Which Schedule strictly controls habit-forming psychotropic prescription drugs requiring a locked cabinet?",
                    listOf("Schedule C", "Schedule X", "Schedule P", "Schedule O"),
                    1, "Schedule X drugs need special licensing, locked storage, and duplicate Rx retention."
                ),
                StoryStep(
                    "🏛️", "Inspector Rao", "Ethics Desk",
                    "Which year was the Pharmacy Act passed in India to regulate the profession via PCI?",
                    listOf("1940", "1948", "1955", "1985"),
                    1, "The Pharmacy Act 1948 established the Pharmacy Council of India (PCI)."
                )
            )
            else -> listOf(
                StoryStep(
                    node.emoji, "Prof. Mint", node.subjectCode,
                    "In ${node.shortOrTitle()}, which study habit locks concepts longest for university viva & GPAT?",
                    listOf("Passive highlighting once", "Active recall & spaced flashcards", "Skipping practical records", "Studying only 1 hour before exam"),
                    1, "Active recall strengthens memory pathways far better than re-reading!"
                ),
                StoryStep(
                    "📈", "Lab Captain", "Applied Check",
                    "Which core standard defines official drug purity and test procedures across India?",
                    listOf("Indian Pharmacopoeia (IP)", "Telephone Directory", "Patent Gazette", "Weather Almanac"),
                    0, "The Indian Pharmacopoeia (IPC) sets authoritative quality standards nationwide."
                ),
                StoryStep(
                    "👑", "Apotheca Guide", "Mastery Gate",
                    "What makes a great NEP 2020 pharmacist stand out in clinic & industry?",
                    listOf("Memorizing without context", "Connecting theory, lab skills & patient care", "Ignoring dosage safety", "Avoiding teamwork"),
                    1, "NEP 2020 blends core science, hands-on skills, ethics, and lifelong inquiry!"
                )
            )
        }
    }

    private fun JourneyNode.shortOrTitle(): String = subjectTitle.ifBlank { title }

    fun flashcardsForNode(node: JourneyNode): List<FlashcardItem> {
        return when {
            node.subjectCode.startsWith("BP101") || node.subjectCode.startsWith("BP201") -> listOf(
                FlashcardItem("fc1", "🫀", "Homeostasis", "Dynamic equilibrium maintaining internal body stability (temp, pH, glucose).", "Negative feedback"),
                FlashcardItem("fc2", "🩸", "Universal RBC Donor", "Blood group O negative (O−) — lacks A, B & Rh surface antigens.", "No antigens"),
                FlashcardItem("fc3", "🧠", "Vagus Nerve (CN X)", "Major parasympathetic nerve slowing heart rate & boosting digestion.", "Rest & digest"),
                FlashcardItem("fc4", "🦴", "Osteoblast vs Osteoclast", "Osteoblasts BUILD new bone; Osteoclasts BREAK DOWN/resorb bone.", "B = Build!")
            )
            node.subjectCode.startsWith("BP102") -> listOf(
                FlashcardItem("fc1", "🧪", "Normality (N)", "Gram equivalents of solute per liter of solution (N = Molarity × n-factor).", "Eq / L"),
                FlashcardItem("fc2", "🎨", "Phenolphthalein", "Colorless in acid, pink in base (transition pH 8.2 – 10.0).", "Base indicator"),
                FlashcardItem("fc3", "⚗️", "EDTA Titration", "Complexometric assay forming 1:1 chelates with Ca²⁺, Mg²⁺, Zn²⁺.", "Water hardness"),
                FlashcardItem("fc4", "🎯", "Precision vs Accuracy", "Precision = repeatability; Accuracy = closeness to true value.", "Dartboard analogy")
            )
            node.subjectCode.startsWith("BP103") -> listOf(
                FlashcardItem("fc1", "📜", "b.i.d. / t.i.d. / q.i.d.", "Twice daily (b.i.d.), 3× daily (t.i.d.), 4× daily (q.i.d.).", "Latin Rx codes"),
                FlashcardItem("fc2", "👶", "Young's Formula", "[Age / (Age + 12)] × Adult Dose — used for children aged 1–12 yrs.", "Pediatric posology"),
                FlashcardItem("fc3", "🍯", "Simple Syrup IP", "66.7% w/w sucrose in purified water (self-preserving!).", "Self-preserving"),
                FlashcardItem("fc4", "🧴", "Elixir vs Syrup", "Elixirs are clear hydro-alcoholic; syrups are concentrated aqueous sugar.", "Alcohol content")
            )
            node.subjectCode.startsWith("BP404") || node.subjectCode.startsWith("BP503") || node.subjectCode.startsWith("BP602") -> listOf(
                FlashcardItem("fc1", "🚀", "Bioavailability (F)", "Fraction of unchanged drug reaching systemic circulation (IV = 100%).", "AUC oral / AUC IV"),
                FlashcardItem("fc2", "⏱️", "Half-life (t½)", "0.693 × Vd / Cl — time for plasma drug concentration to drop 50%.", "Steady state in 4–5 t½"),
                FlashcardItem("fc3", "💓", "ACEi Side Effect", "Dry cough, hyperkalemia, angioedema (avoid in pregnancy!).", "Bradykinin build-up"),
                FlashcardItem("fc4", "🛡️", "Bioequivalence", "90% CI of AUC/Cmax ratios must fall within 80% – 125%.", "Generic approval")
            )
            else -> node.topics.mapIndexed { idx, topic ->
                FlashcardItem(
                    id = "${node.id}_fc_$idx",
                    frontEmoji = node.emoji,
                    frontTerm = "${node.subjectCode} • Concept ${idx + 1}",
                    backAnswer = topic,
                    hint = "Tap to check key syllabus topic for ${node.title}"
                )
            }.ifEmpty {
                listOf(
                    FlashcardItem("fc_def", "💊", "NEP 2020 Credit Tip", "1 Theory credit ≈ 1 hr lecture/week; 1 Practical credit ≈ 2 hrs lab/week!", "Stay consistent!")
                )
            }
        }
    }
}
