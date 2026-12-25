package com.rrb.groupdmission.data.local

import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.DifficultyLevel
import com.rrb.groupdmission.data.local.entity.NoteCategory
import com.rrb.groupdmission.data.local.entity.NoteEntity
import com.rrb.groupdmission.data.local.entity.QuestionEntity
import com.rrb.groupdmission.data.local.entity.SubjectEntity
import com.rrb.groupdmission.data.local.entity.SubjectId

object SeedData {

    fun subjects(): List<SubjectEntity> = listOf(
        SubjectEntity(
            id = SubjectId.MATHEMATICS.code,
            nameEn = "Mathematics",
            nameBn = "গণিত",
            targetQuestions = 2500,
            sortOrder = 1
        ),
        SubjectEntity(
            id = SubjectId.REASONING.code,
            nameEn = "General Intelligence & Reasoning",
            nameBn = "সাধারণ বুদ্ধিমত্তা ও রিজনিং",
            targetQuestions = 2500,
            sortOrder = 2
        ),
        SubjectEntity(
            id = SubjectId.SCIENCE.code,
            nameEn = "General Science",
            nameBn = "সাধারণ বিজ্ঞান",
            targetQuestions = 9000,
            sortOrder = 3
        ),
        SubjectEntity(
            id = SubjectId.GENERAL_AWARENESS.code,
            nameEn = "General Awareness & Current Affairs",
            nameBn = "সাধারণ জ্ঞান ও সাম্প্রতিক ঘটনাবলি",
            targetQuestions = 2000,
            sortOrder = 4
        )
    )

    fun chapters(): List<ChapterEntity> {
        val list = mutableListOf<ChapterEntity>()
        var order = 1

        // A. Mathematics (26 official RRB Group D chapters from Section 7)
        val mathChapters = listOf(
            Triple("Number System", "সংখ্যা পদ্ধতি", "Natural, whole, prime, divisibility rules, remainder & unit digit"),
            Triple("BODMAS", "সরলীকরণ (BODMAS)", "Order of operations, brackets, algebraic simplifications"),
            Triple("LCM & HCF", "ল.সা.গু ও গ.সা.গু", "Prime factorization, ratio-based LCM/HCF & bell/remainder problems"),
            Triple("Fractions", "ভগ্নাংশ", "Comparison, recurring decimals to fractions, mixed operations"),
            Triple("Decimals", "দশমিক ভগ্নাংশ", "Decimal arithmetic, rounding & place value"),
            Triple("Percentage", "শতকরা", "Percentage change, successive percentage & election/population problems"),
            Triple("Ratio and Proportion", "অনুপাত ও সমানুপাত", "Compound ratio, mixture sharing & mean/third proportion"),
            Triple("Average", "গড়", "Weighted average, replacement & consecutive number averages"),
            Triple("Profit & Loss", "লাভ ও ক্ষতি", "Cost price, selling price, false weight & successive transactions"),
            Triple("Discount", "ছাড় (Discount)", "Marked price, successive discounts & net selling price"),
            Triple("Simple Interest", "সরল সুদ", "Principal, rate, time, installments & doubling cases"),
            Triple("Compound Interest", "চক্রবৃদ্ধি সুদ", "Annual/half-yearly/quarterly compounding & CI-SI difference"),
            Triple("Time & Work", "সময় ও কার্য", "Efficiency, alternate days, men-days-hours & wages"),
            Triple("Pipes & Cisterns", "নল ও চৌবাচ্চা", "Inlet/outlet pipes, partial filling & leak rates"),
            Triple("Time & Distance", "সময় ও দূরত্ব", "Average speed, relative speed & stoppages"),
            Triple("Trains", "ট্রেন সংক্রান্ত অঙ্ক", "Crossing poles, platforms, moving trains & tunnel length"),
            Triple("Boats & Streams", "নৌকা ও স্রোত", "Upstream, downstream, still water & stream velocity"),
            Triple("Age", "বয়স সংক্রান্ত অঙ্ক", "Present, past & future age ratios"),
            Triple("Algebra", "বীজগণিত", "Linear/quadratic equations, identities & surds"),
            Triple("Geometry", "জ্যামিতি", "Lines, angles, triangles, circles & congruence theorems"),
            Triple("Mensuration", "পরিমিতি", "2D area/perimeter & 3D volume/surface area"),
            Triple("Trigonometry", "ত্রিকোণমিতি", "Ratios, standard angles, identities & heights and distances"),
            Triple("Statistics", "পরিসংখ্যান", "Mean, median, mode, range, standard deviation & DI"),
            Triple("Square Roots", "বর্গমূল ও ঘনমূল", "Perfect squares, cubes, estimation & rationalization"),
            Triple("Calendar", "ক্যালেন্ডার", "Odd days, leap years & day of week calculation"),
            Triple("Clock", "ঘড়ি", "Angle between hands, coincide, opposite & faulty clocks")
        )
        mathChapters.forEachIndexed { idx, (en, bn, desc) ->
            list += ChapterEntity(
                id = "math_${idx + 1}",
                subjectId = SubjectId.MATHEMATICS.code,
                subCategory = "Mathematics",
                nameEn = en,
                nameBn = bn,
                description = desc,
                sortOrder = order++
            )
        }

        // B. Reasoning (20 chapters from Section 8)
        val reasoningChapters = listOf(
            Triple("Analogy", "সাদৃশ্য (Analogy)", "Word, number & letter relationship analogies"),
            Triple("Classification", "শ্রেণিবিভাগ (Odd One Out)", "Identifying odd word, number or letter group"),
            Triple("Number Series", "সংখ্যা শ্রেণি", "Arithmetic, geometric, square/cube & alternating patterns"),
            Triple("Alphabet Series", "বর্ণমালা শ্রেণি", "Positional shifts, reverse alphabets & continuous patterns"),
            Triple("Coding-Decoding", "কোডিং-ডিকোডিং", "Letter shifting, symbol coding & Chinese/sentence coding"),
            Triple("Blood Relations", "রক্তের সম্পর্ক", "Family tree, coded relations & pointing problems"),
            Triple("Direction", "দিক নির্ণয়", "Cardinal directions, shadows, turns & shortest distance"),
            Triple("Ranking", "ক্রমবিন্যাস ও অবস্থান", "Row ranking, position interchange & total count"),
            Triple("Syllogism", "ন্যায় অনুমান (Syllogism)", "Statements with all, some, no, possibility & either-or"),
            Triple("Venn Diagram", "ভেন ডায়াগ্রাম", "Logical set representation & analytical diagram counts"),
            Triple("Mathematical Operations", "গাণিতিক প্রক্রিয়া", "Symbol substitution & balancing equations"),
            Triple("Missing Numbers", "লুপ্ত সংখ্যা নির্ণয়", "Matrix, circle & figure-based missing number puzzles"),
            Triple("Calendar", "ক্যালেন্ডার (রিজনিং)", "Date-to-day reasoning & calendar repetition"),
            Triple("Clock", "ঘড়ি (রিজনিং)", "Mirror/water image of clock & angular reasoning"),
            Triple("Statement and Conclusion", "বিবৃতি ও সিদ্ধান্ত", "Arguments, assumptions, courses of action & inferences"),
            Triple("Seating Arrangement", "বসার বিন্যাস", "Linear, circular & square table arrangements"),
            Triple("Puzzle", "ধাঁধা (Puzzle)", "Floor, box, day/month scheduling puzzles"),
            Triple("Jumbling", "বর্ণ/শব্দ পুনর্বিন্যাস", "Logical sequence of words & jumbled letters"),
            Triple("Similarities and Differences", "সাদৃশ্য ও বৈসাদৃশ্য", "Visual & conceptual comparison"),
            Triple("Data Sufficiency", "তথ্যের পর্যাপ্ততা", "Determining whether given statements suffice to answer")
        )
        reasoningChapters.forEachIndexed { idx, (en, bn, desc) ->
            list += ChapterEntity(
                id = "reas_${idx + 1}",
                subjectId = SubjectId.REASONING.code,
                subCategory = "Reasoning",
                nameEn = en,
                nameBn = bn,
                description = desc,
                sortOrder = order++
            )
        }

        // C. General Science (Physics, Chemistry, Biology — Class 10 NCERT level for RRB Group D)
        val physicsChapters = listOf(
            Triple("Units, Measurements & Motion", "একক, পরিমাপ ও গতি", "SI units, scalar/vector, equations of motion & projectile"),
            Triple("Force & Laws of Motion", "বল ও গতির সূত্র", "Newton's laws, momentum, impulse & friction"),
            Triple("Work, Energy & Power", "কার্য, শক্তি ও ক্ষমতা", "Kinetic/potential energy, conservation & commercial unit kWh"),
            Triple("Gravitation", "মহাকর্ষ", "g vs G, free fall, orbital velocity, buoyancy & Archimedes"),
            Triple("Light & Optics", "আলোকবিজ্ঞান", "Reflection, refraction, mirrors, lenses, human eye & defects"),
            Triple("Electricity & Magnetism", "তড়িৎ ও চুম্বকত্ব", "Ohm's law, series/parallel circuits, heating effect & Fleming rules"),
            Triple("Sound & Waves", "শব্দ ও তরঙ্গ", "Longitudinal/transverse waves, echo, sonar & Doppler"),
            Triple("Heat & Thermodynamics", "তাপ ও তাপগতিবিদ্যা", "Temperature scales, specific heat, latent heat & heat transfer")
        )
        physicsChapters.forEachIndexed { idx, (en, bn, desc) ->
            list += ChapterEntity(
                id = "sci_phy_${idx + 1}",
                subjectId = SubjectId.SCIENCE.code,
                subCategory = "Physics",
                nameEn = en,
                nameBn = bn,
                description = desc,
                sortOrder = order++
            )
        }

        val chemistryChapters = listOf(
            Triple("Matter & Atomic Structure", "পদার্থ ও পরমাণুর গঠন", "States of matter, isotopes, isobars, Rutherford & Bohr model"),
            Triple("Periodic Classification", "পর্যায় সারণি", "Mendeleev & Modern periodic table trends, groups & periods"),
            Triple("Acids, Bases & Salts", "অ্যাসিড, ক্ষার ও লবণ", "pH scale, indicators, neutralization, baking/washing soda & POP"),
            Triple("Metals & Non-Metals", "ধাতু ও অধাতু", "Reactivity series, alloys, ores, corrosion & extraction"),
            Triple("Chemical Reactions", "রাসায়নিক বিক্রিয়া", "Combination, decomposition, displacement, redox & catalysts"),
            Triple("Carbon & Its Compounds", "কার্বন ও তার যৌগ", "Allotropes, hydrocarbons, functional groups & soaps")
        )
        chemistryChapters.forEachIndexed { idx, (en, bn, desc) ->
            list += ChapterEntity(
                id = "sci_chem_${idx + 1}",
                subjectId = SubjectId.SCIENCE.code,
                subCategory = "Chemistry",
                nameEn = en,
                nameBn = bn,
                description = desc,
                sortOrder = order++
            )
        }

        val biologyChapters = listOf(
            Triple("Cell & Tissues", "কোষ ও কলা", "Cell organelles, mitosis/meiosis, plant & animal tissues"),
            Triple("Human Physiology", "মানবদেহের তন্ত্র", "Digestive, respiratory, circulatory, nervous & excretory systems"),
            Triple("Nutrition, Vitamins & Diseases", "পুষ্টি, ভিটামিন ও রোগ", "Deficiency diseases, bacterial/viral/protozoan diseases & vaccines"),
            Triple("Plant Kingdom & Photosynthesis", "উদ্ভিদজগৎ ও সালোকসংশ্লেষ", "Plant classification, hormones, xylem/phloem & transpiration"),
            Triple("Genetics, Reproduction & Evolution", "বংশগতি ও বিবর্তন", "Mendel's laws, DNA/RNA, blood groups & homologous organs"),
            Triple("Ecology & Environment", "বাস্তুবিদ্যা ও পরিবেশ", "Food chain, biodiversity, ozone depletion & pollution")
        )
        biologyChapters.forEachIndexed { idx, (en, bn, desc) ->
            list += ChapterEntity(
                id = "sci_bio_${idx + 1}",
                subjectId = SubjectId.SCIENCE.code,
                subCategory = "Biology",
                nameEn = en,
                nameBn = bn,
                description = desc,
                sortOrder = order++
            )
        }

        // D. General Awareness & Current Affairs (13 categories from Section 13)
        val gaChapters = listOf(
            Triple("Indian History", "ভারতের ইতিহাস", "Ancient, Medieval, Modern freedom struggle & art/culture"),
            Triple("Geography", "ভূগোল", "Indian rivers, mountains, soil, monsoon, national parks & world geography"),
            Triple("Indian Polity", "ভারতের সংবিধান ও রাজনীতি", "Articles, schedules, fundamental rights, Parliament & Panchayati Raj"),
            Triple("Economics", "অর্থনীতি", "Five-year plans, RBI, banking, fiscal policy, GDP & budget"),
            Triple("General Knowledge", "সাধারণ জ্ঞান", "Firsts in India/world, headquarters, capitals & static GK"),
            Triple("Science & Technology", "বিজ্ঞান ও প্রযুক্তি", "ISRO/DRDO missions, satellites, nuclear/defense tech & IT"),
            Triple("Sports", "খেলাধুলা", "Olympics, Cricket, Football, Asian Games, trophies & terms"),
            Triple("Awards", "পুরস্কার ও সম্মাননা", "Padma awards, Bharat Ratna, Nobel, Sahitya Akademi & sports awards"),
            Triple("Books and Authors", "বই ও লেখক", "Classical, historical & recent notable books"),
            Triple("Important Days", "গুরুত্বপূর্ণ দিবস", "National and international observance days & themes"),
            Triple("Government Schemes", "সরকারি প্রকল্প", "Central welfare, employment, health & infrastructure schemes"),
            Triple("Railway GK", "রেলওয়ে সাধারণ জ্ঞান", "Indian Railways zones, headquarters, trains, history & gauges"),
            Triple("Current Affairs", "সাম্প্রতিক ঘটনাবলি", "User-logged dated national/international current events")
        )
        gaChapters.forEachIndexed { idx, (en, bn, desc) ->
            list += ChapterEntity(
                id = "ga_${idx + 1}",
                subjectId = SubjectId.GENERAL_AWARENESS.code,
                subCategory = en,
                nameEn = en,
                nameBn = bn,
                description = desc,
                sortOrder = order++
            )
        }

        return list
    }

    fun starterNotes(): List<NoteEntity> = listOf(
        NoteEntity(
            category = NoteCategory.MATH_FORMULAS,
            title = "Algebraic Identities & Percentage Basics",
            content = """
                • (a + b)² = a² + 2ab + b²
                • (a - b)² = a² - 2ab + b²
                • a² - b² = (a + b)(a - b)
                • a³ + b³ = (a + b)(a² - ab + b²)
                • Successive % change: x + y + (xy / 100)%
                • লাভ % = (লাভ / ক্রয়মূল্য) × 100
            """.trimIndent(),
            isBookmarked = true
        ),
        NoteEntity(
            category = NoteCategory.MATH_FORMULAS,
            title = "Speed, Time, Boats & Mensuration",
            content = """
                • km/h → m/s: multiply by 5/18 | m/s → km/h: multiply by 18/5
                • Average Speed (equal distance) = 2xy / (x + y)
                • Boat in still water u = (Downstream + Upstream) / 2
                • Cylinder Volume = πr²h | Cone Volume = (1/3)πr²h
                • Sphere Volume = (4/3)πr³ | Surface Area = 4πr²
            """.trimIndent()
        ),
        NoteEntity(
            category = NoteCategory.PHYSICS_FORMULAS,
            title = "Motion, Force, Electricity & Optics",
            content = """
                • v = u + at | s = ut + ½at² | v² = u² + 2as
                • F = ma | Momentum p = mv | Impulse = F × Δt
                • Kinetic Energy = ½mv² | Potential Energy = mgh
                • Ohm's Law: V = IR | Power P = VI = I²R = V²/R
                • 1 kWh = 3.6 × 10⁶ Joule
                • Mirror Formula: 1/f = 1/v + 1/u | Lens Power P = 1/f (in meters, Dioptre)
            """.trimIndent(),
            isBookmarked = true
        ),
        NoteEntity(
            category = NoteCategory.CHEMISTRY_NOTES,
            title = "Common Chemicals, pH & Alloys",
            content = """
                • Baking Soda: NaHCO₃ | Washing Soda: Na₂CO₃·10H₂O
                • Plaster of Paris: CaSO₄·½H₂O | Gypsum: CaSO₄·2H₂O
                • Bleaching Powder: CaOCl₂ | Quick Lime: CaO
                • pH < 7 Acidic (Gastric juice ~1.2, Vinegar ~2.4), pH = 7 Neutral, pH > 7 Basic (Blood ~7.4)
                • Brass = Cu + Zn | Bronze = Cu + Sn | Solder = Pb + Sn
            """.trimIndent()
        ),
        NoteEntity(
            category = NoteCategory.BIOLOGY_FACTS,
            title = "Vitamins, Blood & Cell Organelles",
            content = """
                • Mitochondria: Powerhouse of cell (ATP) | Ribosome: Protein synthesis
                • Lysosome: Suicidal bag | Universal Donor: O- | Universal Recipient: AB+
                • Vitamin A (Retinol) – Night blindness | B1 (Thiamine) – Beriberi
                • Vitamin C (Ascorbic Acid) – Scurvy | D (Calciferol) – Rickets
                • Vitamin K – Blood clotting (ব্লাড ক্লটিংয়ে সাহায্য করে)
            """.trimIndent()
        ),
        NoteEntity(
            category = NoteCategory.HISTORY_NOTES,
            title = "Modern Indian Freedom Movement Milestones",
            content = """
                • 1885: Indian National Congress founded (W.C. Bonnerjee, Mumbai)
                • 1905: Partition of Bengal (Lord Curzon) & Swadeshi Movement
                • 1919: Jallianwala Bagh Massacre (13 April) & Rowlatt Act
                • 1930: Dandi March (12 March – 6 April) – Civil Disobedience
                • 1942: Quit India Movement (August Kranti)
            """.trimIndent()
        ),
        NoteEntity(
            category = NoteCategory.GEOGRAPHY_NOTES,
            title = "Indian Rivers & Mountain Passes",
            content = """
                • Longest River of India: Ganga (2525 km) | Peninsular Longest: Godavari (Dakshin Ganga)
                • West-flowing rivers (Estuary): Narmada, Tapi, Mahi
                • Zoji La: Srinagar–Leh | Nathu La: Sikkim | Shipki La: Himachal Pradesh
                • Tropic of Cancer (23.5°N) passes through 8 Indian states (including West Bengal).
            """.trimIndent()
        ),
        NoteEntity(
            category = NoteCategory.POLITY_NOTES,
            title = "Important Constitutional Articles & Schedules",
            content = """
                • Art 14: Equality before law | Art 17: Abolition of Untouchability
                • Art 21A: Right to Education (86th Amendment 2002)
                • Art 32: Constitutional Remedies (Heart & Soul - Dr. Ambedkar)
                • Art 40: Gram Panchayats | Art 51A: Fundamental Duties (42nd Amendment, 1976)
                • 7th Schedule: Union, State & Concurrent Lists | 8th Schedule: 22 Languages
            """.trimIndent()
        )
    )

    /**
     * Starter practice bank across all 4 subjects so Practice, Science MCQ, GK, and Mock Tests
     * work offline out-of-the-box without fabricating fake completion. Users can import thousands
     * more questions via CSV/JSON toward the 9,000 Science target.
     */
    fun starterQuestions(): List<QuestionEntity> = listOf(
        // --- SCIENCE: PHYSICS ---
        QuestionEntity(
            uniqueId = "SCI-PHY-001",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Physics",
            chapterId = "sci_phy_1",
            chapterName = "Units, Measurements & Motion",
            questionText = "What is the SI unit of electrical resistance?",
            optionA = "Volt",
            optionB = "Ohm",
            optionC = "Ampere",
            optionD = "Watt",
            correctOption = 1,
            explanation = "Electrical resistance is measured in Ohm (Ω), defined as 1 Volt per Ampere (R = V/I).",
            difficulty = DifficultyLevel.EASY,
            source = "RRB Group D PYQ Reference",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "SCI-PHY-002",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Physics",
            chapterId = "sci_phy_5",
            chapterName = "Light & Optics",
            questionText = "Which type of mirror is used by dentists to see an enlarged image of teeth?",
            optionA = "Convex mirror",
            optionB = "Plane mirror",
            optionC = "Concave mirror",
            optionD = "Cylindrical mirror",
            correctOption = 2,
            explanation = "A concave mirror forms a virtual, erect, and magnified image when the object is placed between the pole and focus.",
            difficulty = DifficultyLevel.EASY,
            source = "RRB Group D PYQ Reference",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "SCI-PHY-003",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Physics",
            chapterId = "sci_phy_3",
            chapterName = "Work, Energy & Power",
            questionText = "1 kilowatt-hour (1 kWh) is equal to how many Joules?",
            optionA = "3.6 × 10⁵ J",
            optionB = "3.6 × 10⁶ J",
            optionC = "3.6 × 10⁷ J",
            optionD = "3.6 × 10⁴ J",
            correctOption = 1,
            explanation = "1 kWh = 1000 W × 3600 s = 3,600,000 J = 3.6 × 10⁶ Joules.",
            difficulty = DifficultyLevel.MEDIUM,
            source = "NCERT Class 9",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "SCI-PHY-004",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Physics",
            chapterId = "sci_phy_2",
            chapterName = "Force & Laws of Motion",
            questionText = "Newton's first law of motion is also known as the law of:",
            optionA = "Momentum",
            optionB = "Gravitation",
            optionC = "Inertia",
            optionD = "Action-Reaction",
            correctOption = 2,
            explanation = "Newton's first law states that an object remains at rest or uniform motion unless acted upon by an external unbalanced force, which defines inertia.",
            difficulty = DifficultyLevel.EASY,
            source = "NCERT Class 9",
            isPyq = false
        ),
        QuestionEntity(
            uniqueId = "SCI-PHY-005",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Physics",
            chapterId = "sci_phy_6",
            chapterName = "Electricity & Magnetism",
            questionText = "If three resistors of 6 Ω each are connected in parallel, what is the equivalent resistance?",
            optionA = "18 Ω",
            optionB = "3 Ω",
            optionC = "2 Ω",
            optionD = "1 Ω",
            correctOption = 2,
            explanation = "1/R_eq = 1/6 + 1/6 + 1/6 = 3/6 = 1/2, so R_eq = 2 Ω.",
            difficulty = DifficultyLevel.MEDIUM,
            source = "RRB Practice",
            isPyq = true
        ),

        // --- SCIENCE: CHEMISTRY ---
        QuestionEntity(
            uniqueId = "SCI-CHEM-001",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Chemistry",
            chapterId = "sci_chem_3",
            chapterName = "Acids, Bases & Salts",
            questionText = "What is the chemical formula of Plaster of Paris?",
            optionA = "CaSO₄ · 2H₂O",
            optionB = "CaSO₄ · ½H₂O",
            optionC = "CaCO₃",
            optionD = "Ca(OH)₂",
            correctOption = 1,
            explanation = "Plaster of Paris is calcium sulphate hemihydrate (CaSO₄·½H₂O), obtained by heating gypsum at 373 K.",
            difficulty = DifficultyLevel.EASY,
            source = "RRB Group D PYQ Reference",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "SCI-CHEM-002",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Chemistry",
            chapterId = "sci_chem_2",
            chapterName = "Periodic Classification",
            questionText = "In the Modern Periodic Table, which group contains the noble gases?",
            optionA = "Group 1",
            optionB = "Group 17",
            optionC = "Group 18",
            optionD = "Group 2",
            correctOption = 2,
            explanation = "Group 18 elements (He, Ne, Ar, Kr, Xe, Rn) have completely filled valence shells and are known as noble gases.",
            difficulty = DifficultyLevel.EASY,
            source = "NCERT Class 10",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "SCI-CHEM-003",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Chemistry",
            chapterId = "sci_chem_4",
            chapterName = "Metals & Non-Metals",
            questionText = "Which non-metal is liquid at room temperature?",
            optionA = "Mercury",
            optionB = "Bromine",
            optionC = "Iodine",
            optionD = "Chlorine",
            correctOption = 1,
            explanation = "Bromine is the only non-metal that exists as a liquid at room temperature. Mercury is a liquid metal.",
            difficulty = DifficultyLevel.EASY,
            source = "RRB Group D PYQ Reference",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "SCI-CHEM-004",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Chemistry",
            chapterId = "sci_chem_6",
            chapterName = "Carbon & Its Compounds",
            questionText = "What is the general formula of alkanes?",
            optionA = "CₙH₂ₙ",
            optionB = "CₙH₂ₙ₋₂",
            optionC = "CₙH₂ₙ₊₂",
            optionD = "CₙH₂ₙ₊₁",
            correctOption = 2,
            explanation = "Alkanes are saturated hydrocarbons with single bonds and follow the general formula CₙH₂ₙ₊₂.",
            difficulty = DifficultyLevel.MEDIUM,
            source = "NCERT Class 10",
            isPyq = false
        ),

        // --- SCIENCE: BIOLOGY ---
        QuestionEntity(
            uniqueId = "SCI-BIO-001",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Biology",
            chapterId = "sci_bio_1",
            chapterName = "Cell & Tissues",
            questionText = "Which cell organelle is known as the 'Powerhouse of the Cell'?",
            optionA = "Golgi Apparatus",
            optionB = "Ribosome",
            optionC = "Mitochondria",
            optionD = "Lysosome",
            correctOption = 2,
            explanation = "Mitochondria generate most of the cell's supply of adenosine triphosphate (ATP), used as a source of chemical energy.",
            difficulty = DifficultyLevel.EASY,
            source = "NCERT Class 9",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "SCI-BIO-002",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Biology",
            chapterId = "sci_bio_3",
            chapterName = "Nutrition, Vitamins & Diseases",
            questionText = "Deficiency of which vitamin causes Scurvy (bleeding gums)?",
            optionA = "Vitamin A",
            optionB = "Vitamin B12",
            optionC = "Vitamin C",
            optionD = "Vitamin D",
            correctOption = 2,
            explanation = "Scurvy is caused by deficiency of Vitamin C (ascorbic acid).",
            difficulty = DifficultyLevel.EASY,
            source = "RRB Group D PYQ Reference",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "SCI-BIO-003",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Biology",
            chapterId = "sci_bio_4",
            chapterName = "Plant Kingdom & Photosynthesis",
            questionText = "Which plant tissue is responsible for transporting water from roots to leaves?",
            optionA = "Phloem",
            optionB = "Xylem",
            optionC = "Parenchyma",
            optionD = "Collenchyma",
            correctOption = 1,
            explanation = "Xylem conducts water and dissolved minerals upward from the roots to the rest of the plant; phloem transports food.",
            difficulty = DifficultyLevel.EASY,
            source = "NCERT Class 9",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "SCI-BIO-004",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Biology",
            chapterId = "sci_bio_2",
            chapterName = "Human Physiology",
            questionText = "Which gland in the human body secretes insulin?",
            optionA = "Thyroid",
            optionB = "Pituitary",
            optionC = "Pancreas",
            optionD = "Adrenal",
            correctOption = 2,
            explanation = "Beta cells in the Islets of Langerhans of the pancreas secrete insulin to regulate blood glucose levels.",
            difficulty = DifficultyLevel.EASY,
            source = "NCERT Class 10",
            isPyq = true
        ),

        // --- MATHEMATICS ---
        QuestionEntity(
            uniqueId = "MATH-001",
            subjectId = SubjectId.MATHEMATICS.code,
            subCategory = "Mathematics",
            chapterId = "math_6",
            chapterName = "Percentage",
            questionText = "If the price of sugar increases by 25%, by what percentage must a family reduce consumption so expenditure remains unchanged?",
            optionA = "25%",
            optionB = "20%",
            optionC = "16.67%",
            optionD = "15%",
            correctOption = 1,
            explanation = "Reduction % = [25 / (100 + 25)] × 100 = (25/125) × 100 = 20%.",
            difficulty = DifficultyLevel.EASY,
            source = "RRB Practice",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "MATH-002",
            subjectId = SubjectId.MATHEMATICS.code,
            subCategory = "Mathematics",
            chapterId = "math_13",
            chapterName = "Time & Work",
            questionText = "A can complete a work in 12 days and B in 15 days. Working together, in how many days will they finish the work?",
            optionA = "6 2/3 days",
            optionB = "7 days",
            optionC = "8 1/2 days",
            optionD = "5 1/3 days",
            correctOption = 0,
            explanation = "Total work = LCM(12, 15) = 60 units. A = 5 units/day, B = 4 units/day. Together = 60 / 9 = 20/3 = 6 2/3 days.",
            difficulty = DifficultyLevel.EASY,
            source = "RRB Practice",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "MATH-003",
            subjectId = SubjectId.MATHEMATICS.code,
            subCategory = "Mathematics",
            chapterId = "math_16",
            chapterName = "Trains",
            questionText = "A train 150 m long is running at 54 km/h. How much time will it take to cross an electric pole?",
            optionA = "8 seconds",
            optionB = "10 seconds",
            optionC = "12 seconds",
            optionD = "15 seconds",
            correctOption = 1,
            explanation = "Speed = 54 × (5/18) = 15 m/s. Time = Distance / Speed = 150 / 15 = 10 seconds.",
            difficulty = DifficultyLevel.EASY,
            source = "RRB Group D PYQ Reference",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "MATH-004",
            subjectId = SubjectId.MATHEMATICS.code,
            subCategory = "Mathematics",
            chapterId = "math_12",
            chapterName = "Compound Interest",
            questionText = "What is the difference between Compound Interest and Simple Interest on ₹10,000 at 10% per annum for 2 years?",
            optionA = "₹50",
            optionB = "₹100",
            optionC = "₹150",
            optionD = "₹200",
            correctOption = 1,
            explanation = "For 2 years, CI - SI = P(R/100)² = 10000 × (10/100)² = 10000 × 0.01 = ₹100.",
            difficulty = DifficultyLevel.MEDIUM,
            source = "RRB Practice",
            isPyq = false
        ),
        QuestionEntity(
            uniqueId = "MATH-005",
            subjectId = SubjectId.MATHEMATICS.code,
            subCategory = "Mathematics",
            chapterId = "math_3",
            chapterName = "LCM & HCF",
            questionText = "The HCF and LCM of two numbers are 12 and 144 respectively. If one number is 36, find the other number.",
            optionA = "42",
            optionB = "48",
            optionC = "54",
            optionD = "60",
            correctOption = 1,
            explanation = "Product of two numbers = HCF × LCM → 36 × x = 12 × 144 → x = 48.",
            difficulty = DifficultyLevel.EASY,
            source = "RRB Practice",
            isPyq = true
        ),

        // --- REASONING ---
        QuestionEntity(
            uniqueId = "REAS-001",
            subjectId = SubjectId.REASONING.code,
            subCategory = "Reasoning",
            chapterId = "reas_3",
            chapterName = "Number Series",
            questionText = "Find the missing number in the series: 3, 7, 15, 31, 63, ?",
            optionA = "125",
            optionB = "127",
            optionC = "129",
            optionD = "131",
            correctOption = 1,
            explanation = "Each term follows (previous × 2) + 1: 63 × 2 + 1 = 127.",
            difficulty = DifficultyLevel.EASY,
            source = "RRB Practice",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "REAS-002",
            subjectId = SubjectId.REASONING.code,
            subCategory = "Reasoning",
            chapterId = "reas_5",
            chapterName = "Coding-Decoding",
            questionText = "If RAIL is coded as SBJM, how will TRAIN be coded in the same language?",
            optionA = "USBJO",
            optionB = "USBJP",
            optionC = "TRBJO",
            optionD = "VSBJO",
            correctOption = 0,
            explanation = "Each letter is shifted +1 forward: T→U, R→S, A→B, I→J, N→O → USBJO.",
            difficulty = DifficultyLevel.EASY,
            source = "RRB Practice",
            isPyq = false
        ),
        QuestionEntity(
            uniqueId = "REAS-003",
            subjectId = SubjectId.REASONING.code,
            subCategory = "Reasoning",
            chapterId = "reas_1",
            chapterName = "Analogy",
            questionText = "Thermometer : Temperature :: Hygrometer : ?",
            optionA = "Pressure",
            optionB = "Humidity",
            optionC = "Wind Speed",
            optionD = "Rainfall",
            correctOption = 1,
            explanation = "A thermometer measures temperature; similarly, a hygrometer measures humidity.",
            difficulty = DifficultyLevel.EASY,
            source = "RRB Group D PYQ Reference",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "REAS-004",
            subjectId = SubjectId.REASONING.code,
            subCategory = "Reasoning",
            chapterId = "reas_7",
            chapterName = "Direction",
            questionText = "Ravi walks 10 m North, turns right and walks 10 m, then turns right and walks 10 m. In which direction is he from his starting point?",
            optionA = "North",
            optionB = "South",
            optionC = "East",
            optionD = "West",
            correctOption = 2,
            explanation = "Walking 10m N, 10m E, then 10m S leaves Ravi 10m East of the starting point.",
            difficulty = DifficultyLevel.EASY,
            source = "RRB Practice",
            isPyq = false
        ),
        QuestionEntity(
            uniqueId = "REAS-005",
            subjectId = SubjectId.REASONING.code,
            subCategory = "Reasoning",
            chapterId = "reas_14",
            chapterName = "Clock",
            questionText = "What is the angle between the hour hand and minute hand of a clock at 3:30?",
            optionA = "60°",
            optionB = "75°",
            optionC = "90°",
            optionD = "105°",
            correctOption = 1,
            explanation = "Angle = |30H - 5.5M| = |30×3 - 5.5×30| = |90 - 165| = 75°.",
            difficulty = DifficultyLevel.MEDIUM,
            source = "RRB Practice",
            isPyq = true
        ),

        // --- GENERAL AWARENESS ---
        QuestionEntity(
            uniqueId = "GA-001",
            subjectId = SubjectId.GENERAL_AWARENESS.code,
            subCategory = "Railway GK",
            chapterId = "ga_12",
            chapterName = "Railway GK",
            questionText = "Where is the headquarters of Eastern Railway Zone located?",
            optionA = "Howrah",
            optionB = "Kolkata",
            optionC = "Malda",
            optionD = "Asansol",
            correctOption = 1,
            explanation = "Eastern Railway (ER) is headquartered at Fairlie Place, Kolkata.",
            difficulty = DifficultyLevel.EASY,
            source = "Indian Railways Static GK",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "GA-002",
            subjectId = SubjectId.GENERAL_AWARENESS.code,
            subCategory = "Indian Polity",
            chapterId = "ga_3",
            chapterName = "Indian Polity",
            questionText = "Which Article of the Indian Constitution abolishes 'Untouchability'?",
            optionA = "Article 14",
            optionB = "Article 15",
            optionC = "Article 17",
            optionD = "Article 21",
            correctOption = 2,
            explanation = "Article 17 of the Constitution of India abolishes untouchability and forbids its practice in any form.",
            difficulty = DifficultyLevel.EASY,
            source = "Constitution of India",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "GA-003",
            subjectId = SubjectId.GENERAL_AWARENESS.code,
            subCategory = "Indian History",
            chapterId = "ga_1",
            chapterName = "Indian History",
            questionText = "Who was the first President of the Indian National Congress (1885)?",
            optionA = "A. O. Hume",
            optionB = "Dadabhai Naoroji",
            optionC = "Womesh Chunder Bonnerjee",
            optionD = "Surendranath Banerjee",
            correctOption = 2,
            explanation = "W. C. Bonnerjee presided over the first session of the Indian National Congress in Bombay in December 1885.",
            difficulty = DifficultyLevel.EASY,
            source = "Modern Indian History",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "GA-004",
            subjectId = SubjectId.GENERAL_AWARENESS.code,
            subCategory = "Geography",
            chapterId = "ga_2",
            chapterName = "Geography",
            questionText = "Which river is known as 'Dakshin Ganga' (Ganga of the South)?",
            optionA = "Krishna",
            optionB = "Kaveri",
            optionC = "Godavari",
            optionD = "Mahanadi",
            correctOption = 2,
            explanation = "Godavari is the largest peninsular river in India and is called Dakshin Ganga.",
            difficulty = DifficultyLevel.EASY,
            source = "NCERT Geography",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "GA-005",
            subjectId = SubjectId.GENERAL_AWARENESS.code,
            subCategory = "Important Days",
            chapterId = "ga_10",
            chapterName = "Important Days",
            questionText = "National Science Day in India is celebrated every year on:",
            optionA = "15 January",
            optionB = "28 February",
            optionC = "22 April",
            optionD = "5 June",
            correctOption = 1,
            explanation = "National Science Day is celebrated on 28 February to commemorate C. V. Raman's discovery of the Raman Effect in 1928.",
            difficulty = DifficultyLevel.EASY,
            source = "Static GK",
            isPyq = true
        ),

        // --- BENGALI MEDIUM STARTER QUESTIONS ---
        QuestionEntity(
            uniqueId = "SCI-BN-001",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Physics",
            chapterId = "sci_phy_2",
            chapterName = "বল ও গতির সূত্র",
            questionText = "বলের (Force) SI একক কী?",
            optionA = "জুল",
            optionB = "নিউটন",
            optionC = "ওয়াট",
            optionD = "পাস্কাল",
            correctOption = 1,
            explanation = "বলের SI একক নিউটন (N), যেখানে 1 N = 1 kg·m/s²।",
            difficulty = DifficultyLevel.EASY,
            source = "NCERT বাংলা",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "SCI-BN-002",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Biology",
            chapterId = "sci_bio_2",
            chapterName = "মানবদেহের তন্ত্র",
            questionText = "মানবদেহের কোন অঙ্গ পিত্তরস (Bile) উৎপাদন করে?",
            optionA = "অগ্ন্যাশয়",
            optionB = "যকৃত (Liver)",
            optionC = "প্লীহা",
            optionD = "পাকস্থলী",
            correctOption = 1,
            explanation = "যকৃত (Liver) পিত্তরস উৎপাদন করে যা পিত্তথলিতে জমা থাকে এবং চর্বি পরিপাকে সাহায্য করে।",
            difficulty = DifficultyLevel.EASY,
            source = "NCERT বাংলা",
            isPyq = true
        ),
        QuestionEntity(
            uniqueId = "MATH-BN-001",
            subjectId = SubjectId.MATHEMATICS.code,
            subCategory = "Mathematics",
            chapterId = "math_9",
            chapterName = "লাভ ও ক্ষতি",
            questionText = "একটি দ্রব্য ₹৪০০ টাকায় কিনে ₹৪৮০ টাকায় বিক্রি করলে শতকরা লাভ কত?",
            optionA = "১৫%",
            optionB = "২০%",
            optionC = "২৫%",
            optionD = "১৮%",
            correctOption = 1,
            explanation = "লাভ = ৮০ টাকা। শতকরা লাভ = (৮০ / ৪০০) × ১০০ = ২০%।",
            difficulty = DifficultyLevel.EASY,
            source = "RRB বাংলা অনুশীলন",
            isPyq = false
        ),
        QuestionEntity(
            uniqueId = "GA-BN-001",
            subjectId = SubjectId.GENERAL_AWARENESS.code,
            subCategory = "Railway GK",
            chapterId = "ga_12",
            chapterName = "রেলওয়ে সাধারণ জ্ঞান",
            questionText = "ভারতে প্রথম যাত্রীবাহী রেল কবে চালু হয়েছিল?",
            optionA = "১৬ এপ্রিল ১৮৫৩",
            optionB = "১৫ আগস্ট ১৮৫৪",
            optionC = "১০ মে ১৮৫৭",
            optionD = "১ জানুয়ারি ১৮৫০",
            correctOption = 0,
            explanation = "ভারতে প্রথম যাত্রীবাহী রেল ১৬ এপ্রিল ১৮৫৩ সালে বোম্বে (বোরি বন্দর) থেকে থানে পর্যন্ত ৩৪ কিমি পথে চালু হয়।",
            difficulty = DifficultyLevel.EASY,
            source = "Indian Railways GK",
            isPyq = true
        )
    )
}
