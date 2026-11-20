package com.example.gamifiedroadsafetyawareness.model

import com.example.gamifiedroadsafetyawareness.model.lto.LtoQuizDatabase

/**
 * Authoritative 60-Level Knowledge Base for the RoadSafe AI Progressive Mastery System.
 *
 * Grounded in Philippine Traffic Laws, DPWH Highway Safety Standards, and LTO Driver Manuals.
 * Direct 1-to-1 Mapping to the 60 Official Items:
 * - Levels 1–20: 20 Official Items from Easy Module (IDs 1..20)
 * - Levels 21–40: 20 Official Items from Medium Module (IDs 21..40)
 * - Levels 41–60: 20 Official Items from Hard Module (IDs 41..60)
 * Total: Exactly 60 Unique Questions
 *
 * Organized into 6 Progressive Learning Stages:
 * Stage 1 (Levels 1–10): Basic Road Safety Knowledge & Priority Signs
 * Stage 2 (Levels 11–20): Philippine Road Signs, Rules & Signals
 * Stage 3 (Levels 21–30): Traffic Laws & Pavement Markings
 * Stage 4 (Levels 31–40): Applied Driving Knowledge & Defensive Driving
 * Stage 5 (Levels 41–50): Hazard Recognition & Risk Assessment
 * Stage 6 (Levels 51–60): Advanced Critical Thinking & Driving Decision-Making
 */
object KnowledgeLevelDatabase {

    val all60Questions: List<QuizQuestion> by lazy {
        LtoQuizDatabase.easyQuestions + LtoQuizDatabase.mediumQuestions + LtoQuizDatabase.hardQuestions
    }

    private val allLevelsList: List<KnowledgeLevel> by lazy {
        buildAllLevels()
    }

    fun getAllLevels(): List<KnowledgeLevel> = allLevelsList

    fun getLevel(levelNumber: Int): KnowledgeLevel {
        return allLevelsList.firstOrNull { it.levelNumber == levelNumber }
            ?: fallbackLevel(levelNumber)
    }

    fun getQuestionsForLevel(levelNumber: Int): List<QuizQuestion> {
        return getLevel(levelNumber).questions
    }

    fun getStages(): List<KnowledgeStage> = KnowledgeStage.entries

    private fun fallbackLevel(levelNumber: Int): KnowledgeLevel {
        val stage = KnowledgeStage.fromLevel(levelNumber)
        val question = all60Questions.getOrElse(levelNumber - 1) { all60Questions.first() }
        val (title, titleFil, obj, objFil) = getLevelMeta(levelNumber)
        return KnowledgeLevel(
            levelNumber = levelNumber,
            stage = stage,
            title = title,
            titleFil = titleFil,
            learningObjective = obj,
            learningObjectiveFil = objFil,
            complexity = if (levelNumber <= 20) "Foundational" else if (levelNumber <= 40) "Intermediate" else "Advanced",
            xpReward = 80 + (levelNumber * 2),
            questions = listOf(question)
        )
    }

    private fun buildAllLevels(): List<KnowledgeLevel> {
        val list = mutableListOf<KnowledgeLevel>()
        val total = minOf(60, all60Questions.size)

        for (lvl in 1..total) {
            val question = all60Questions[lvl - 1]
            val stage = KnowledgeStage.fromLevel(lvl)
            val (title, titleFil, obj, objFil) = getLevelMeta(lvl)
            val complexity = when {
                lvl <= 20 -> "Foundational"
                lvl <= 40 -> "Intermediate"
                else -> "Advanced"
            }

            list.add(
                KnowledgeLevel(
                    levelNumber = lvl,
                    stage = stage,
                    title = title,
                    titleFil = titleFil,
                    learningObjective = obj,
                    learningObjectiveFil = objFil,
                    complexity = complexity,
                    xpReward = 80 + (lvl * 2),
                    questions = listOf(question),
                    passingScorePercent = 100, // 1 focused competency question per level
                    isPublished = true
                )
            )
        }
        return list
    }

    private data class LevelMeta(
        val title: String,
        val titleFil: String,
        val objective: String,
        val objectiveFil: String
    )

    private fun getLevelMeta(levelNumber: Int): LevelMeta {
        return when (levelNumber) {
            1 -> LevelMeta(
                "Octagonal STOP Regulatory Sign",
                "Octagonal na Karatulang Huminto (STOP)",
                "Master full stop requirements and safety scans at stop lines before proceeding.",
                "Matutunan ang ganap na paghinto sa stop line bago magpatuloy."
            )
            2 -> LevelMeta(
                "Triangular GIVE WAY (Yield) Sign",
                "Karatulang Magbigay-Daan (GIVE WAY)",
                "Understand yield mandates to oncoming traffic and pedestrians on priority roadways.",
                "Maunawaan ang pagbibigay-daan sa mga sasakyan at naglalakad sa pangunahing kalsada."
            )
            3 -> LevelMeta(
                "Circular NO ENTRY Regulatory Sign",
                "Karatulang Bawal Pumasok (NO ENTRY)",
                "Recognize prohibitions against entering restricted one-way or closed streets.",
                "Matukoy ang pagbabawal sa pagpasok sa mga sarado o one-way na lansangan."
            )
            4 -> LevelMeta(
                "NO PARKING Regulatory Sign",
                "Karatulang Bawal Pumarada (NO PARKING)",
                "Differentiate between momentary loading/unloading and illegal vehicular parking.",
                "Ihiwalay ang pansamantalang pagbaba/pagsakay sa bawal na pagparada."
            )
            5 -> LevelMeta(
                "NO U-TURN Regulatory Sign",
                "Karatulang Bawal Mag-U-Turn",
                "Identify illegal 180-degree turn zones to prevent intersection collisions.",
                "Tukuyin ang mga lugar kung saan ipinagbabawal ang pag-U-turn."
            )
            6 -> LevelMeta(
                "NO LEFT TURN Regulatory Sign",
                "Karatulang Bawal Lumiko sa Kaliwa",
                "Adhere to turn restrictions that maintain traffic flow and avoid bottlenecks.",
                "Sundin ang pagbabawal sa pagliko sa kaliwa upang hindi magdulot ng trapiko."
            )
            7 -> LevelMeta(
                "NO RIGHT TURN Regulatory Sign",
                "Karatulang Bawal Lumiko sa Kanan",
                "Understand right-turn prohibitions on one-way or pedestrian-priority corridors.",
                "Maunawaan ang bawal na pagkanan sa mga takdang daan o tawiran."
            )
            8 -> LevelMeta(
                "ONE WAY Directional Sign",
                "Karatulang Daang May Isang Direksyon (ONE WAY)",
                "Navigate unidirectional roadways without committing head-on traffic violations.",
                "Tahakin ang kalsadang iisang direksyon nang maingat at legal."
            )
            9 -> LevelMeta(
                "SPEED LIMIT 60 km/h Sign",
                "Karatulang Takdang Bilis na 60 km/h",
                "Comply with maximum legal speed limits on open national highways and boulevards.",
                "Sumunod sa pinakamataas na bilis na 60 km/h sa pambansang lansangan."
            )
            10 -> LevelMeta(
                "PEDESTRIAN CROSSING Sign",
                "Karatulang Tawiran ng Tao (Pedestrian)",
                "Yield priority to crossing pedestrians in marked crosswalks and zebra lanes.",
                "Magbigay-daan sa mga naglalakad sa markadong tawiran o zebra crossing."
            )
            11 -> LevelMeta(
                "SCHOOL ZONE Warning Sign",
                "Karatulang Babala sa Sonang Paaralan",
                "Exercise heightened caution and reduce speed when driving near active school zones.",
                "Magbawas ng bilis at mag-ingat sa lugar malapit sa paaralan."
            )
            12 -> LevelMeta(
                "HOSPITAL ZONE Regulatory Sign",
                "Karatulang Sonang Ospital (Bawal Bumusina)",
                "Prohibit unnecessary horn sounding and noise pollution near medical institutions.",
                "Bawal bumusina nang walang dahilan malapit sa mga pagamutan o ospital."
            )
            13 -> LevelMeta(
                "Student-Driver Permit Mandate (R.A. 4136)",
                "Alituntunin sa Student Permit (R.A. 4136)",
                "Learn the statutory requirement of driving only with an authorized licensed instructor.",
                "Alamin ang batas na dapat may kasamang lisensyadong drayber ang may student permit."
            )
            14 -> LevelMeta(
                "Mandatory Seat Belt Use (R.A. 8750)",
                "Pagsusuot ng Seat Belt (R.A. 8750)",
                "Master seat belt compliance for driver and front/rear passengers under R.A. 8750.",
                "Sundin ang batas sa mandatoryong pagsusuot ng seat belt sa sasakyan."
            )
            15 -> LevelMeta(
                "Safe Following Distance & 2-Second Rule",
                "Ligtas na Distansya at 2-Second Rule",
                "Calculate adequate stopping gaps to prevent rear-end collisions during emergencies.",
                "Mag-iwan ng sapat na agwat sa sinusundang sasakyan upang maiwasan ang banggaan."
            )
            16 -> LevelMeta(
                "Mandatory Headlight Illumination Hours",
                "Oras ng Pagbubukas ng Ilaw sa Sasakyan",
                "Know the legal hours from dusk to dawn for switching on vehicle headlights.",
                "Alamin ang takdang oras sa pagbubukas ng headlights mula dapit-hapon hanggang bukang-liwayway."
            )
            17 -> LevelMeta(
                "Uncontrolled Intersection Right-of-Way",
                "Karapatan sa Daang Walang Trapikong Senyas",
                "Apply the first-to-arrive and vehicle-on-the-right rule at unsignalized junctions.",
                "Ilapat ang patakaran sa pagbibigay-daan sa sasakyang nasa kanan."
            )
            18 -> LevelMeta(
                "Emergency Vehicle Priority & Right-of-Way",
                "Pagbibigay-Daan sa Ambulansya at Bumbero",
                "Safely pull to the curb and yield to ambulances, fire trucks, and police units.",
                "Pumawi sa gilid at magbigay-daan sa mga sasakyang pang-emerhensiya."
            )
            19 -> LevelMeta(
                "Hand Signals for Mechanical Brake Failure",
                "Senyas ng Kamay sa Paghinto",
                "Demonstrate official driver hand signals when vehicle mechanical brake lamps fail.",
                "Isagawa ang tamang senyas ng kamay kapag pumalya ang brake light."
            )
            20 -> LevelMeta(
                "Rules on Overtaking on the Right Side",
                "Alituntunin sa Pag-overtake sa Kanan",
                "Master legal prohibitions and narrow exceptions for overtaking on the right.",
                "Alamin kung kailan bawal at kailan pinapayagan ang pag-overtake sa kanan."
            )
            21 -> LevelMeta(
                "Roundabout / Rotonda Priority Rules",
                "Karapatan sa Daang Rotonda",
                "Yield to vehicles already circulating inside the rotunda before entering.",
                "Magbigay-daan sa mga sasakyang umiikot na sa loob ng rotonda bago pumasok."
            )
            22 -> LevelMeta(
                "NO OVERTAKING Regulatory Sign",
                "Karatulang Bawal Mag-overtake",
                "Recognize hazardous road sections where passing other vehicles is strictly banned.",
                "Tukuyin ang mga mapanganib na lugar kung saan bawal lumusot o mag-overtake."
            )
            23 -> LevelMeta(
                "Railway Level Crossing Warning Sign",
                "Bantang Tawiran ng Tren",
                "Exercise extreme vigilance, listen, and prepare to stop at railway crossings.",
                "Maging alerto, makinig, at maghandang huminto bago tumawid sa riles ng tren."
            )
            24 -> LevelMeta(
                "Steep Descent Hazard & Low Gear Operation",
                "Matarik na Pababa at Mababang Gear",
                "Use engine compression braking in low gear to avoid hazardous brake overheating.",
                "Gumamit ng mababang gear upang maiwasan ang pag-init ng preno sa matarik na pababa."
            )
            25 -> LevelMeta(
                "Slippery Road Hazard & Hydroplaning",
                "Madulas na Kalsada at Hydroplaning",
                "Adjust speed and braking distance on wet or grease-slicked road surfaces.",
                "Magbawas ng bilis at mag-ingat sa madulas na kalsada kapag umuulan."
            )
            26 -> LevelMeta(
                "Traffic Light Signals: Flashing Modes",
                "Senyas ng Trapiko: Kumikislap na Ilaw",
                "Distinguish between flashing red (full stop) and flashing yellow (caution) signals.",
                "Ihiwalay ang kumikislap na pulang ilaw (huminto) sa dilaw na ilaw (mag-ingat)."
            )
            27 -> LevelMeta(
                "Pedestrian Control Signals (Walk / Don't Walk)",
                "Senyas sa Tawiran ng mga Pedestrian",
                "Understand Walk and flashing Don't Walk rules at pedestrian signal crossings.",
                "Maunawaan ang kahulugan ng mga senyas sa tawiran ng tao."
            )
            28 -> LevelMeta(
                "Two-Way Traffic Flow Warning Sign",
                "Babala sa Salubungang Daloy ng Trapiko",
                "Identify transition from divided expressway to opposing two-lane traffic.",
                "Tukuyin ang paglipat mula sa one-way patungo sa salubungang kalsada."
            )
            29 -> LevelMeta(
                "Narrow Bridge Ahead Warning Sign",
                "Karatulang Makipot na Tulay",
                "Anticipate reduced road width and yield appropriately when crossing bridges.",
                "Magbagal at magbigay-daan kapag papalapit sa makipot na tulay."
            )
            30 -> LevelMeta(
                "Pedestrian Footbridge & Overpass Sign",
                "Tawirang Overpass ng Pedestrian",
                "Prevent jaywalking hazards by recognizing designated grade-separated crossings.",
                "Igalang ang tamang tawirang overpass upang maiwasan ang disgrasya."
            )
            31 -> LevelMeta(
                "Expressway Speed Limit Regulations",
                "Takdang Bilis sa Expressway",
                "Comply with mandatory minimum (60 km/h) and maximum (100 km/h) expressway limits.",
                "Sundin ang minimum at maximum na bilis sa mga expressway."
            )
            32 -> LevelMeta(
                "Solid White Centerline Markings",
                "Puting Guhit sa Gitna ng Kalsada",
                "Understand lane separation and prohibitions on unsafe lane changing.",
                "Maunawaan ang kahulugan ng solidong puting linya sa kalsada."
            )
            33 -> LevelMeta(
                "Double Solid Yellow Centerlines",
                "Dobleng Dilaw na Guhit sa Gitna",
                "Respect absolute prohibitions against crossing double solid yellow lines.",
                "Sundin ang mahigpit na pagbabawal sa pagtawid sa dobleng dilaw na linya."
            )
            34 -> LevelMeta(
                "Anti-Distracted Driving Act (R.A. 10913)",
                "Batas Laban sa Naaabalang Pagmamaneho",
                "Eliminate handheld mobile device use while operating motor vehicles.",
                "Huwag gumamit ng cellphone habang nagmamaneho o nakahinto sa trapiko."
            )
            35 -> LevelMeta(
                "Child Safety on Motorcycles (R.A. 10666)",
                "Kaligtasan ng Bata sa Motorsiklo",
                "Enforce legal conditions for transporting child passengers on public roads.",
                "Alamin ang mga kondisyon bago makasakay ang bata sa motorsiklo."
            )
            36 -> LevelMeta(
                "Anti-Drunk & Drugged Driving (R.A. 10586)",
                "Batas Laban sa Lasing na Pagmamaneho",
                "Learn Blood Alcohol Concentration (BAC) limits and zero-tolerance for commercial drivers.",
                "Alamin ang legal na limitasyon sa alak (BAC) sa pagmamaneho."
            )
            37 -> LevelMeta(
                "Standard Motorcycle Helmet (R.A. 10054)",
                "Tamang Helmet sa Motorsiklo",
                "Verify PS or ICC certified standard protective helmets for riders and pillions.",
                "Tiyakin ang pagsusuot ng sertipikadong helmet na may ICC o PS mark."
            )
            38 -> LevelMeta(
                "Yellow Box Junction & Gridlock Prevention",
                "Patakaran sa Yellow Box Junction",
                "Keep intersection boxes clear to maintain continuous cross-traffic movement.",
                "Huwag pumasok sa yellow box kung hindi makakatawid nang buo."
            )
            39 -> LevelMeta(
                "Highway Breakdown Safety Protocol",
                "Ligtas na Paghinto sa Nasiraan",
                "Execute emergency shoulder parking and hazard flashers activation safely.",
                "Gawin ang tamang hakbang kapag nasiraan ng sasakyan sa highway."
            )
            40 -> LevelMeta(
                "Prohibited Overtaking on Curves & Crests",
                "Bawal Mag-overtake sa Kurbada",
                "Recognize zero-visibility blind spots and crests where passing is illegal.",
                "Huwag mag-overtake sa blind curve o tuktok ng burol dahil walang tanaw."
            )
            41 -> LevelMeta(
                "Mountain Descent & Engine Braking",
                "Preno sa Makina sa Kabundukan",
                "Utilize transmission downshifting to preserve brake pad integrity on long descents.",
                "Gamitin ang engine brake sa mahabang pababa upang di mapudpod ang preno."
            )
            42 -> LevelMeta(
                "Uncontrolled Railway Crossing Protocol",
                "Tawiran ng Riles na Walang Bantay",
                "Stop, look, and listen before committing across unsignaled train tracks.",
                "Huminto, tumingin, at makinig bago tumawid sa riles na walang harang."
            )
            43 -> LevelMeta(
                "NO STOPPING ANYTIME Regulatory Sign",
                "Karatulang Bawal Huminto Kahit Kailan",
                "Observe strict no-stopping restrictions even for brief drop-offs.",
                "Huwag huminto kahit saglit sa mga lugar na may No Stopping sign."
            )
            44 -> LevelMeta(
                "Early Warning Device Placement (LOI 229)",
                "Paglalagay ng Early Warning Device",
                "Deploy reflective triangular EWDs at legal distance (4 meters front and rear).",
                "Ilatag ang EWD nang 4 na metro sa harap at likod ng nakatirik na sasakyan."
            )
            45 -> LevelMeta(
                "Maximum Vehicle Clearance Height Sign",
                "Takdang Taas ng Sasakyan (Clearance)",
                "Prevent bridge and underpass collisions by honoring height limit markings.",
                "Sundin ang takdang taas ng sasakyan bago pumasok sa ilalim ng tulay."
            )
            46 -> LevelMeta(
                "Double Solid Yellow Line Prohibitions",
                "Bawal Tumawid sa Dobleng Dilaw",
                "Know that double solid lines strictly prohibit overtaking under any circumstance.",
                "Alamin na walang pasubali ang pagbabawal sa pag-overtake sa dobleng dilaw."
            )
            47 -> LevelMeta(
                "Complete Brake Failure Emergency Response",
                "Hakbang sa Pagpalya ng Preno",
                "Execute downshifting, emergency brake modulation, and hazard signaling on brake loss.",
                "Mag-downshift at dahan-dahang gamitin ang handbrake kapag nawalan ng preno."
            )
            48 -> LevelMeta(
                "High-Speed Hydroplaning Recovery",
                "Pagbawi sa Dulas ng Hydroplaning",
                "Ease off accelerator and maintain steady steering without abrupt brake stomping.",
                "Dahan-dahang alisin ang paa sa silinyador nang hindi biglang nagbe-preno."
            )
            49 -> LevelMeta(
                "Blind Intersection Defensive Navigation",
                "Pagtawid sa Blind Intersection",
                "Creep forward cautiously to establish line-of-sight before crossing.",
                "Dahan-dahang usad upang makakita sa sulok bago tumawid sa kanto."
            )
            50 -> LevelMeta(
                "ABS Emergency Braking on Loose Gravel",
                "Pagpreno ng ABS sa Mabuhanging Daan",
                "Apply firm, steady pedal pressure without pumping modern ABS brake systems.",
                "Diinan nang tuloy-tuloy ang preno nang hindi pumu-pump sa sasakyang may ABS."
            )
            51 -> LevelMeta(
                "Highway Towing Regulations (R.A. 4136)",
                "Batas sa Paghila ng Sasakyan",
                "Comply with maximum 6-meter tow connection and red flag warning markers.",
                "Sundin ang pinakamahabang 6-metrong tali at pulang bandila sa paghila."
            )
            52 -> LevelMeta(
                "Monsoon Floodwater Safety Thresholds",
                "Ligtas na Antas sa Paglusong sa Baha",
                "Evaluate water depth and avoid proceeding if water exceeds wheel axle height.",
                "Huwag lumusong kung ang baha ay lagpas na sa gitna ng gulong."
            )
            53 -> LevelMeta(
                "Prohibited Passing Near Bridges (R.A. 4136)",
                "Bawal Mag-overtake Malapit sa Tulay",
                "Refrain from overtaking within 30 meters of bridges or railway crossings.",
                "Bawal mag-overtake sa loob ng 30 metro bago ang tulay o riles."
            )
            54 -> LevelMeta(
                "Expressway Overtaking Lane Regulations",
                "Patakaran sa Leftmost Lane sa Expressway",
                "Reserve the extreme left lane strictly for overtaking and passing slower traffic.",
                "Gamitin lamang ang pinakakaliwang linya sa pag-overtake."
            )
            55 -> LevelMeta(
                "Aggressive Tailgater Defensive Response",
                "Pagtugon sa Nakatutok na Sasakyan sa Likod",
                "Increase forward gap and gently yield lane to neutralize rear-end risk.",
                "Dagdagan ang distansya sa harap at magparaya sa nakatutok na sasakyan."
            )
            56 -> LevelMeta(
                "Blinding High-Beam Night Countermeasures",
                "Pagtugon sa Nakakasilaw na High Beam",
                "Focus gaze on the right roadway edge fog line to maintain lane orientation.",
                "Ituon ang tingin sa puting linya sa kanang gilid kapag nasisilaw sa gabi."
            )
            57 -> LevelMeta(
                "Vehicle Electrical Fire Emergency Protocol",
                "Emerhensiya sa Sunog sa Makina",
                "Safely evacuate passengers, turn off ignition, and avoid opening the hood fully.",
                "Iligtas ang pasahero, patayin ang makina, at huwag biglang buksan ang hood."
            )
            58 -> LevelMeta(
                "Sobriety Test Refusal Liability (R.A. 10586)",
                "Parusa sa Pagtanggi sa Sobriety Test",
                "Understand automatic driver's license confiscation and revocation under R.A. 10586.",
                "Alamin ang kaukulang kumpiskasyon ng lisensya kapag tumanggi sa test."
            )
            59 -> LevelMeta(
                "Duty in Road Crash Incidents (R.A. 4136)",
                "Tungkulin sa Oras ng Aksidente",
                "Stop immediately, render aid, and refrain from leaving the scene (hit-and-run).",
                "Huminto agad, tulungan ang nasaktan, at huwag tumakas sa pinangyarihan."
            )
            60 -> LevelMeta(
                "Comprehensive Road Safety Mastery",
                "Kabuuang Kahusayan sa Kaligtasan",
                "Synthesize all Philippine traffic regulations, signage, and risk assessment.",
                "Pag-isahin ang lahat ng batas-trapiko at tamang pagpapasiya sa pagmamaneho."
            )
            else -> LevelMeta(
                "Road Safety Competency Level $levelNumber",
                "Antas $levelNumber: Kaligtasan sa Daan",
                "Master safe driving decision-making and legal compliance.",
                "Sanayin ang ligtas na pagpapasiya at pagsunod sa batas."
            )
        }
    }
}
