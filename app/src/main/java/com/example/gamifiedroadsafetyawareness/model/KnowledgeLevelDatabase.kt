package com.example.gamifiedroadsafetyawareness.model

/**
 * Authoritative 60-Level Knowledge Base for the RoadSafe AI Progressive Mastery System.
 *
 * Grounded in Philippine Traffic Laws, DPWH Highway Safety Standards, and LTO Driver Manuals:
 * - R.A. 4136: Land Transportation and Traffic Code of the Philippines
 * - R.A. 8750: Seat Belts Use Act of 1999
 * - R.A. 10586: Anti-Drunk and Drugged Driving Act of 2013
 * - R.A. 10913: Anti-Distracted Driving Act
 * - R.A. 10666: Children's Safety on Motorcycles Act of 2015
 * - R.A. 11229: Child Safety in Motor Vehicles Act
 * - R.A. 10054: Motorcycle Helmet Act of 2009
 * - DPWH Road Safety Design Manual & Pavement Marking Standards
 * - LTO Frontline Driver's Manual Vol. 1 & 2
 *
 * Organized into 6 Progressive Learning Stages:
 * Stage 1 (Levels 1–10): Basic Road Safety Knowledge
 * Stage 2 (Levels 11–20): Philippine Road Signs and Traffic Signals
 * Stage 3 (Levels 21–30): Traffic Laws and Road Regulations
 * Stage 4 (Levels 31–40): Applied Driving Knowledge and Defensive Driving
 * Stage 5 (Levels 41–50): Hazard Recognition and Risk Assessment
 * Stage 6 (Levels 51–60): Advanced Critical Thinking and Driving Decision-Making
 */
object KnowledgeLevelDatabase {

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
        return KnowledgeLevel(
            levelNumber = levelNumber,
            stage = stage,
            title = "Level $levelNumber: Road Safety Competency",
            titleFil = "Antas $levelNumber: Kakayahan sa Kaligtasan sa Daan",
            learningObjective = "Master safe driving decision-making and legal compliance.",
            learningObjectiveFil = "Sanayin ang ligtas na pagpapasiya at pagsunod sa batas.",
            complexity = if (levelNumber <= 10) "Foundational" else if (levelNumber <= 30) "Intermediate" else "Advanced",
            xpReward = 80 + (levelNumber * 2),
            questions = listOf(
                QuizQuestion(
                    id = levelNumber * 100 + 1,
                    question = "Under Philippine road safety rules, what is the golden rule of defensive driving?",
                    options = listOf(
                        "Expect the unexpected and prioritize human life above right-of-way",
                        "Drive as fast as possible to avoid lingering in traffic",
                        "Sound your horn continuously to force other vehicles to yield",
                        "Always claim your legal right-of-way regardless of hazards"
                    ),
                    correctAnswerIndex = 0,
                    questionFil = "Ayon sa mga panuntunan sa kaligtasan sa daan, ano ang gintong alituntunin ng defensive driving?",
                    optionsFil = listOf(
                        "Laging asahan ang di-inaasahan at unahin ang buhay bago ang karapatan sa daan",
                        "Magmaneho nang pinakamabilis upang di maabutan ng trapiko",
                        "Bumusina nang tuloy-tuloy para pagbigyan ng ibang sasakyan",
                        "Palaging ipilit ang legal na karapatan kahit may panganib"
                    ),
                    explanation = "Defensive driving requires anticipating hazards and yielding right-of-way if it prevents a collision.",
                    explanationFil = "Ang defensive driving ay nangangailangan ng pag-asa sa panganib at pagpaparaya para maiwasan ang banggaan.",
                    safetyTip = "Safety and human life always supersede legal right-of-way.",
                    safetyTipFil = "Ang kaligtasan at buhay ng tao ay laging nauuna kaysa sa karapatan sa daan.",
                    officialReference = "LTO Defensive Driving Manual"
                )
            )
        )
    }

    private fun buildAllLevels(): List<KnowledgeLevel> {
        val list = mutableListOf<KnowledgeLevel>()

        // ═══════════════════════════════════════════════════════════════════════════
        // STAGE 1: BASIC ROAD SAFETY KNOWLEDGE (Levels 1 to 10)
        // ═══════════════════════════════════════════════════════════════════════════

        // Level 1: Core Principles of Road Safety
        list.add(
            KnowledgeLevel(
                levelNumber = 1,
                stage = KnowledgeStage.BASIC_ROAD_SAFETY,
                title = "Core Principles of Road Safety",
                titleFil = "Pangunahing Alituntunin sa Kaligtasan sa Daan",
                learningObjective = "Understand the fundamental definition of road safety, road user hierarchy, and mutual responsibility.",
                learningObjectiveFil = "Maunawaan ang kahulugan ng kaligtasan sa daan at pananagutan ng bawat motorista.",
                complexity = "Foundational",
                xpReward = 75,
                questions = listOf(
                    QuizQuestion(
                        id = 101,
                        question = "What is the primary objective of road traffic education in the Philippines?",
                        options = listOf(
                            "To preserve human life and prevent vehicular collisions through disciplined driving",
                            "To ensure drivers can travel at maximum speed without police apprehension",
                            "To generate revenue for the local government through fines and citations",
                            "To prioritize motor vehicles over pedestrians and cyclists"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ano ang pangunahing layunin ng edukasyon sa trapiko sa Pilipinas?",
                        optionsFil = listOf(
                            "Pangalagaan ang buhay at maiwasan ang mga aksidente sa pamamagitan ng disiplinadong pagmamaneho",
                            "Tiyakin na makapagmaneho nang mabilis nang hindi nahuhuli ng pulis",
                            "Makalikom ng pondo ang pamahalaan mula sa mga multa",
                            "Pahalagahan ang mga sasakyan kaysa sa mga naglalakad at nagbibisikleta"
                        ),
                        explanation = "Road safety education focuses on accident prevention, discipline, and preserving human life.",
                        explanationFil = "Ang edukasyon sa kaligtasan ay nakatuon sa pagpigil sa aksidente at pagprotekta sa buhay.",
                        safetyTip = "Driving is a privilege with heavy social responsibility.",
                        safetyTipFil = "Ang pagmamaneho ay isang pribilehiyo na may kaakibat na pananagutan sa kapwa.",
                        officialReference = "R.A. 4136 Section 2"
                    ),
                    QuizQuestion(
                        id = 102,
                        question = "In the hierarchy of vulnerable road users, who among the following must be given highest protection?",
                        options = listOf(
                            "Pedestrians, children, the elderly, and persons with disabilities",
                            "Drivers of heavy commercial six-wheeler trucks",
                            "Private SUV motorists on national highways",
                            "Public utility jeepney drivers during rush hours"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Sa hanay ng mga gumagamit ng kalsada, sino ang dapat bigyan ng pinakamataas na proteksyon?",
                        optionsFil = listOf(
                            "Mga taong naglalakad, bata, matatanda, at may kapansanan",
                            "Mga tsuper ng malalaking truck",
                            "Mga motorista ng pribadong SUV sa highway",
                            "Mga tsuper ng pampasaherong jeep sa rush hour"
                        ),
                        explanation = "Pedestrians and vulnerable individuals have no exterior chassis protection and require supreme care.",
                        explanationFil = "Ang mga pedestrian at bulnerableng tao ay walang proteksyon ng bakal kaya dapat silang unahin.",
                        safetyTip = "Always slow down when pedestrians are near the roadway.",
                        safetyTipFil = "Laging magbawas ng bilis kapag may mga naglalakad malapit sa kalsada.",
                        officialReference = "DPWH Road Safety Policy"
                    ),
                    QuizQuestion(
                        id = 103,
                        question = "What should a driver do when their physical or mental condition is impaired by fatigue or illness?",
                        options = listOf(
                            "Refrain from operating any motor vehicle until fully fit and alert",
                            "Drink excessive energy drinks and continue driving at high speed",
                            "Drive with hazard lights blinking on the shoulder lane",
                            "Increase vehicle stereo volume to force alertness"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ano ang dapat gawin ng tsuper kapag siya ay pagod o may karamdaman?",
                        optionsFil = listOf(
                            "Huwag magmaneho ng anumang sasakyan hangga't hindi pa ganap na maayos ang pakiramdam",
                            "Uminom ng maraming energy drink at magpatuloy sa mabilis na pagtakbo",
                            "Magmaneho sa gilid habang naka-hazard lights",
                            "Lakasan ang radyo upang manatiling gising"
                        ),
                        explanation = "Driving under severe fatigue impairs reaction time similarly to alcohol intoxication.",
                        explanationFil = "Ang pagod sa pagmamaneho ay nagpapabagal sa reaksyon katulad ng kalasingan.",
                        safetyTip = "Pull over at a safe service bay or rest stop if feeling drowsy.",
                        safetyTipFil = "Pumara sa ligtas na lugar kapag nakakaramdam ng antok.",
                        officialReference = "LTO Driver's Manual Vol 1"
                    )
                )
            )
        )

        // Level 2: Seat Belt Compliance (R.A. 8750)
        list.add(
            KnowledgeLevel(
                levelNumber = 2,
                stage = KnowledgeStage.BASIC_ROAD_SAFETY,
                title = "Seat Belt Compliance (R.A. 8750)",
                titleFil = "Paggamit ng Seat Belt (R.A. 8750)",
                learningObjective = "Master the legal requirements and life-saving physics of the Seat Belts Use Act of 1999.",
                learningObjectiveFil = "Matutunan ang mga legal na kahilingan ng Seat Belts Use Act of 1999.",
                complexity = "Foundational",
                xpReward = 80,
                questions = listOf(
                    QuizQuestion(
                        id = 201,
                        question = "Under Republic Act No. 8750 (Seat Belts Use Act of 1999), who are strictly required to wear seat belts?",
                        options = listOf(
                            "Both the driver and front-seat passengers at all times, with rear passengers in private cars",
                            "Only the driver when traveling on toll expressways",
                            "Only passengers sitting in the back seat of passenger vans",
                            "Only commercial bus drivers during long provincial trips"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ayon sa R.A. 8750, sino ang mahigpit na iniaatas na magsuot ng seat belt?",
                        optionsFil = listOf(
                            "Ang tsuper at mga pasahero sa harap sa lahat ng oras, pati pasahero sa likod sa pribadong sasakyan",
                            "Ang tsuper lamang kapag nasa expressway",
                            "Ang mga pasahero lamang sa likurang upuan ng van",
                            "Ang mga tsuper lamang ng pampasaherong bus sa malayong biyahe"
                        ),
                        explanation = "R.A. 8750 mandates seat belt use for drivers and front-seat passengers in all vehicles.",
                        explanationFil = "Iniaatas ng R.A. 8750 ang paggamit ng seat belt sa tsuper at mga pasahero sa unahan.",
                        safetyTip = "Buckle up before even turning the ignition key.",
                        safetyTipFil = "Isuot ang seat belt bago pa man paandarin ang makina.",
                        officialReference = "R.A. 8750 Section 4"
                    ),
                    QuizQuestion(
                        id = 202,
                        question = "Under R.A. 8750, infants and children aged 6 years and below are strictly prohibited from:",
                        options = listOf(
                            "Sitting in the front passenger seat of any running motor vehicle",
                            "Riding inside private vehicles unless escorted by traffic police",
                            "Wearing three-point diagonal seat belt straps",
                            "Traveling during daytime hours on national roads"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ayon sa R.A. 8750, ang mga sanggol at batang may edad 6 pababa ay mahigpit na ipinagbabawal na:",
                        optionsFil = listOf(
                            "Umupo sa unahang upuan ng sasakyan habang tumatakbo",
                            "Sumakay sa pribadong sasakyan nang walang escort na pulis",
                            "Magsuot ng three-point seat belt",
                            "Bumiyahe sa araw sa mga pambansang kalsada"
                        ),
                        explanation = "Children 6 and below must not sit in the front passenger seat due to airbag deployment hazards.",
                        explanationFil = "Bawal umupo sa harap ang batang 6 pababa dahil sa peligro ng pagbuka ng airbag.",
                        safetyTip = "Airbags deploy at over 200 km/h and can severely injure an unrestrained child.",
                        safetyTipFil = "Ang airbag ay bumubuka nang napakabilis at maaaring makasugat sa bata.",
                        officialReference = "R.A. 8750 Section 5"
                    ),
                    QuizQuestion(
                        id = 203,
                        question = "How does a three-point seat belt protect an occupant during a frontal collision?",
                        options = listOf(
                            "It restrains the torso and pelvis, dispersing impact forces across strong skeletal bones",
                            "It pushes the occupant sideways away from the driver's steering wheel",
                            "It releases instantly to let the occupant jump out of the vehicle",
                            "It tightens around the throat to prevent head movement"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Paano pinoprotektahan ng three-point seat belt ang sakay sa banggaan?",
                        optionsFil = listOf(
                            "Pinipigilan nito ang katawan at balakang, at ikinakalat ang puwersa sa matitibay na buto",
                            "Itinutulak nito ang sakay patagilid palayo sa manibela",
                            "Kusa itong bumubukas upang makalundag palabas ang sakay",
                            "Humihigpit ito sa leeg upang di gumalaw ang ulo"
                        ),
                        explanation = "Three-point belts distribute deceleration forces across the pelvis and rib cage, preventing secondary impact with windshields.",
                        explanationFil = "Ikinakalat ng seat belt ang puwersa sa balakang at dibdib upang maiwasan ang paghampas sa windshield.",
                        safetyTip = "Ensure the lap belt rests low across your pelvic hips, never across your soft stomach.",
                        safetyTipFil = "Tiyaking ang lap belt ay nakalapat sa balakang at hindi sa tiyan.",
                        officialReference = "LTO Frontline Manual Vol 1"
                    )
                )
            )
        )

        // Level 3: Pedestrian Crossings & Zebra Lines
        list.add(
            KnowledgeLevel(
                levelNumber = 3,
                stage = KnowledgeStage.BASIC_ROAD_SAFETY,
                title = "Pedestrian Crossings & Zebra Lines",
                titleFil = "Tawiran ng Tao at Zebra Crossing",
                learningObjective = "Learn statutory right-of-way obligations when approaching painted pedestrian crossings.",
                learningObjectiveFil = "Malaman ang legal na obligasyon sa pagbibigay-daan sa mga tawiran ng pedestrian.",
                complexity = "Foundational",
                xpReward = 85,
                questions = listOf(
                    QuizQuestion(
                        id = 301,
                        question = "When approaching an unsignalized marked pedestrian crossing with people waiting to cross, a driver must:",
                        options = listOf(
                            "Yield right-of-way by slowing down and stopping completely before the crosswalk lines",
                            "Accelerate and sound the horn loudly to force pedestrians to stay on the curb",
                            "Flash headlights repeatedly and maneuver around crossing pedestrians",
                            "Stop only if an enforcer is actively waving a hand citation"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Kapag papalapit sa tawirang may taong tumatawid, ano ang dapat gawin ng tsuper?",
                        optionsFil = listOf(
                            "Magbigay-daan sa pamamagitan ng pagbagal at ganap na paghinto bago ang tawiran",
                            "Bumilis at bumusina nang malakas upang huwag tumawid ang tao",
                            "Mag-flash ng ilaw at iwasan ang mga tumatawid na tao",
                            "Huminto lamang kung may enforcer na sumisenyas"
                        ),
                        explanation = "Under R.A. 4136, drivers must yield to pedestrians legally crossing upon any marked crosswalk.",
                        explanationFil = "Ayon sa R.A. 4136, dapat magbigay-daan ang sasakyan sa mga taong tumatawid sa zebra crossing.",
                        safetyTip = "Never overtake a vehicle that has stopped at a crosswalk; they may be yielding to an unseen pedestrian.",
                        safetyTipFil = "Huwag mag-overtake sa sasakyang nakahinto sa tawiran; baka may tumatawid na di mo nakikita.",
                        officialReference = "R.A. 4136 Section 42(c)"
                    ),
                    QuizQuestion(
                        id = 302,
                        question = "Why is overtaking another vehicle within or approaching a pedestrian crosswalk strictly prohibited?",
                        options = listOf(
                            "The stopped vehicle creates a blind spot concealing pedestrians crossing from the curb",
                            "Crosswalks are reserved only for heavy trucks and buses",
                            "Overtaking damages the thermal paint of the pavement markings",
                            "Pedestrians walk faster than motor vehicles in crosswalk zones"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Bakit mahigpit na ipinagbabawal ang pag-overtake malapit sa tawiran ng tao?",
                        optionsFil = listOf(
                            "Tinatabingan ng nakahintong sasakyan ang mga tumatawid na pedestrian",
                            "Ang tawiran ay para lamang sa malalaking truck",
                            "Nasisira ng pag-overtake ang pintura ng kalsada",
                            "Mas mabilis maglakad ang tao kaysa sa takbo ng sasakyan"
                        ),
                        explanation = "Passing a stopped car at a crosswalk is one of the leading causes of fatal pedestrian strikes.",
                        explanationFil = "Ang pag-overtake sa tawiran ang isa sa pangunahing sanhi ng nakamamatay na pagsalpok sa tao.",
                        safetyTip = "Assume every car stopped before a crosswalk is letting someone cross.",
                        safetyTipFil = "Laging isipin na may tumatawid kapag may nakahintong sasakyan sa tawiran.",
                        officialReference = "DPWH Road Safety Guidelines"
                    ),
                    QuizQuestion(
                        id = 303,
                        question = "At night or during heavy rain, how should a driver adjust their approach to zebra crossings?",
                        options = listOf(
                            "Reduce speed well in advance and look for pedestrian movement beyond headlight beams",
                            "Drive with hazard lights and maintain maximum speed",
                            "Turn off headlights to avoid blinding pedestrians on the sidewalk",
                            "Sound the horn at every second without slowing down"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Sa gabi o malakas na ulan, paano dapat lumapit sa tawiran ng pedestrian?",
                        optionsFil = listOf(
                            "Bumagal nang maaga at magmasid sa mga tumatawid kahit madilim",
                            "Mag-hazard lights at panatilihin ang mabilis na takbo",
                            "Patayin ang headlight upang di masilaw ang naglalakad",
                            "Bumusina bawat segundo nang hindi bumabagal"
                        ),
                        explanation = "Rain and darkness cut pedestrian visibility by over 60%; early deceleration gives stopping margin.",
                        explanationFil = "Bumababa ang linaw ng paningin sa ulan at dilim kaya mahalagang magbawas ng bilis nang maaga.",
                        safetyTip = "Wet asphalt reflects glare and increases stopping distances by up to 50%.",
                        safetyTipFil = "Ang basang kalsada ay nagpapahaba ng preno nang hanggang 50 porsyento.",
                        officialReference = "LTO Defensive Driving Manual"
                    )
                )
            )
        )

        // Level 4: School Zones & Child Safety (R.A. 10666)
        list.add(
            KnowledgeLevel(
                levelNumber = 4,
                stage = KnowledgeStage.BASIC_ROAD_SAFETY,
                title = "School Zones & Child Safety (R.A. 10666)",
                titleFil = "School Zone at Kaligtasan ng Bata (R.A. 10666)",
                learningObjective = "Learn statutory speed limits in school zones and child motorcycle safety rules under R.A. 10666.",
                learningObjectiveFil = "Malaman ang speed limit sa school zone at kaligtasan ng bata sa motorsiklo ayon sa R.A. 10666.",
                complexity = "Foundational",
                xpReward = 85,
                questions = listOf(
                    QuizQuestion(
                        id = 401,
                        question = "Under R.A. 4136, what is the maximum lawful speed limit when passing through school zones?",
                        options = listOf(
                            "20 km/h (or 30 km/h where posted by local ordinance)",
                            "60 km/h on two-lane national highways",
                            "80 km/h as long as no students are touching the roadway",
                            "There is no legal speed limit in school zones"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ayon sa R.A. 4136, ano ang pinakamataas na bilis kapag dumaraan sa school zone?",
                        optionsFil = listOf(
                            "20 km/h (o 30 km/h ayon sa ordinansa ng munisipyo)",
                            "60 km/h sa dalawahang linyang highway",
                            "80 km/h basta walang estudyanteng nakatapak sa daan",
                            "Walang limitasyon sa bilis sa school zone"
                        ),
                        explanation = "R.A. 4136 Section 35(b)(4) sets 20 km/h for passing school zones, crowded intersections, and hospitals.",
                        explanationFil = "Nagtatakda ang R.A. 4136 ng 20 km/h na bilis sa school zone, ospital, at matataong tawiran.",
                        safetyTip = "Children can be unpredictable; always drive at walking speeds near school gates.",
                        safetyTipFil = "Ang mga bata ay biglang tumatakbo; magpatakbo nang kasing-bagal ng lakad malapit sa paaralan.",
                        officialReference = "R.A. 4136 Section 35(b)(4)"
                    ),
                    QuizQuestion(
                        id = 402,
                        question = "Under Republic Act No. 10666 (Children's Safety on Motorcycles Act), when is a child permitted as a backrider?",
                        options = listOf(
                            "Only if the child's feet can comfortably reach the footpegs, can wrap arms around the driver's waist, and wears a standard helmet",
                            "Any child can ride as long as seated between two adult passengers",
                            "Children of any age can ride if the motorcycle has side mirrors",
                            "Only if the motorcycle travels strictly on the emergency lane"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ayon sa R.A. 10666, kailan lamang pinapayagang umangkas ang bata sa motorsiklo?",
                        optionsFil = listOf(
                            "Kung ang mga paa ay nakaabot sa tapakan, nakayakap ang braso sa baywang ng rider, at may suot na standard helmet",
                            "Kahit sinong bata basta't napapagitnaan ng dalawang matanda",
                            "Kahit anong edad basta may side mirror ang motor",
                            "Kung sa emergency lane lamang dadaan ang motorsiklo"
                        ),
                        explanation = "R.A. 10666 prohibits children unless their feet rest on pegs, hands reach waist, and they wear certified helmets.",
                        explanationFil = "Bawal umangkas ang bata maliban kung abot ang tapakan, nakayakap sa rider, at may suot na helmet.",
                        safetyTip = "Never transport infants or toddlers on two-wheeled motorcycles.",
                        safetyTipFil = "Huwag kailanman magsakay ng sanggol o paslit sa motorsiklo.",
                        officialReference = "R.A. 10666 Section 4"
                    ),
                    QuizQuestion(
                        id = 403,
                        question = "What is the only medical exception allowed under R.A. 10666 for transporting a child on a motorcycle?",
                        options = listOf(
                            "When transporting the child to an emergency medical facility for immediate life-saving care",
                            "When the child is late for an elementary school examination",
                            "When public utility transport is striking or unavailable",
                            "When rain begins to fall heavily on the highway"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ano ang tanging medikal na eksepsyon sa ilalim ng R.A. 10666 para sa pagsasakay ng bata?",
                        optionsFil = listOf(
                            "Kapag dinadala ang bata sa ospital dahil sa agarang banta sa buhay o emergency",
                            "Kapag mahuhuli na ang bata sa pagsusulit sa eskuwela",
                            "Kapag may welga ang mga pampasaherong jeep",
                            "Kapag biglang umulan nang malakas sa kalsada"
                        ),
                        explanation = "Section 5 of R.A. 10666 permits exemption only when transporting a child requiring immediate medical attention.",
                        explanationFil = "Pinapayagan lamang ang eksepsyon kapag dadalhin sa ospital ang bata dahil sa medikal na emergency.",
                        safetyTip = "Even in medical emergencies, exercise extreme care and activate headlights.",
                        safetyTipFil = "Kahit sa emergency, mag-ingat nang husto at buksan ang headlight.",
                        officialReference = "R.A. 10666 Section 5"
                    )
                )
            )
        )

        // Level 5: Bicycle, E-Bike & Micromobility Rules
        list.add(
            KnowledgeLevel(
                levelNumber = 5,
                stage = KnowledgeStage.BASIC_ROAD_SAFETY,
                title = "Bicycle & Micromobility Rules",
                titleFil = "Biseklita at Micromobility sa Kalsada",
                learningObjective = "Master safe sharing of public roads with bicycles, e-bikes, and micromobility devices under LTO AO 2021-039.",
                learningObjectiveFil = "Alamin ang patakaran sa pagbabahagi ng kalsada sa biseklita at e-bike ayon sa LTO AO 2021-039.",
                complexity = "Foundational",
                xpReward = 90,
                questions = listOf(
                    QuizQuestion(
                        id = 501,
                        question = "When passing or overtaking a cyclist on a road without dedicated bike lanes, what minimum lateral clearance must be given?",
                        options = listOf(
                            "At least 1.5 meters of clear lateral safety distance",
                            "10 centimeters so the cyclist stays on the curb",
                            "No distance is required; cyclists must yield to all cars",
                            "Sound the horn continuously within 1 meter"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Kapag nag-o-overtake sa nagbibisikleta, ano ang minimum na ligtas na layo na dapat ibigay?",
                        optionsFil = listOf(
                            "Hindi bababa sa 1.5 metro na ligtas na distansya sa gilid",
                            "10 sentimetro upang tumabi ang biseklita",
                            "Walang distansyang kailangan; biseklita ang dapat magparaya",
                            "Bumusina nang tuloy-tuloy sa layong 1 metro"
                        ),
                        explanation = "DPWH and international road safety guidelines prescribe at least 1.5 meters lateral clearance when passing cyclists.",
                        explanationFil = "Itinatakda ng DPWH ang hindi bababa sa 1.5 metrong distansya kapag nag-o-overtake sa biseklita.",
                        safetyTip = "Wind gusts from passing cars can easily knock a cyclist off balance.",
                        safetyTipFil = "Ang hangin mula sa humahagibis na kotse ay maaaring magpatumba sa siklista.",
                        officialReference = "DPWH Guidelines on Shared Road Infrastructure"
                    ),
                    QuizQuestion(
                        id = 502,
                        question = "Under LTO Administrative Order 2021-039, where are lightweight electric kick scooters and e-bikes prohibited from operating?",
                        options = listOf(
                            "Main carriageways of national highways and expressways unless within designated segregated bike lanes",
                            "Barangay roads and private residential subdivisions",
                            "Dedicated barangay municipal bicycle paths",
                            "Designated eco-tourism park routes"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ayon sa LTO AO 2021-039, saan ipinagbabawal dumaan ang mga electric kick scooter at e-bike?",
                        optionsFil = listOf(
                            "Sa pangunahing linyang daanan ng national highway at expressway maliban kung may nakahiwalay na bike lane",
                            "Sa mga kalsada ng barangay at subdivision",
                            "Sa mga designated bike path ng munisipyo",
                            "Sa mga parke at pasyalan"
                        ),
                        explanation = "Low-speed micromobility devices cannot mix with high-speed national highway traffic without protected lanes.",
                        explanationFil = "Bawal sumabay ang mababagal na e-scooter sa mabilis na trapiko sa national highway nang walang hiwalay na lane.",
                        safetyTip = "Always wear protective helmets and high-visibility vests on micromobility devices.",
                        safetyTipFil = "Laging magsuot ng helmet at maliwanag na vest kapag nag-e-scooter.",
                        officialReference = "LTO AO 2021-039"
                    ),
                    QuizQuestion(
                        id = 503,
                        question = "What does a green-painted road lane with white bicycle stencils indicate to motor vehicle drivers?",
                        options = listOf(
                            "A dedicated bicycle lane; motor vehicles must not drive, stop, or park inside it",
                            "A fast overtaking lane reserved for motorcycles and tricycles",
                            "An open parking bay for private passenger cars",
                            "A heavy truck loading and unloading zone"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ano ang ibig sabihin ng berdeng lane sa kalsada na may imahe ng biseklita?",
                        optionsFil = listOf(
                            "Nakalaang bike lane; bawal daanan, hintuan, o paradahan ng mga de-makinang sasakyan",
                            "Mabilis na linyang pang-overtake ng motorsiklo at tricycle",
                            "Paradahan para sa pribadong kotse",
                            "Kargahan at babaan ng malalaking truck"
                        ),
                        explanation = "Dedicated bike lanes are exclusive for non-motorized and designated micromobility transport.",
                        explanationFil = "Ang mga bike lane ay eksklusibo sa biseklita at bawal harangan ng kotse o motor.",
                        safetyTip = "Check side mirrors for cyclists before opening vehicle doors on the roadside.",
                        safetyTipFil = "Tumingin sa side mirror bago magbukas ng pinto ng kotse upang di mahagip ang siklista.",
                        officialReference = "DPWH Road Safety Infrastructure Standards"
                    )
                )
            )
        )

        // Level 6: Vehicle Pre-Trip Inspection (BLOWBAGETS)
        list.add(
            KnowledgeLevel(
                levelNumber = 6,
                stage = KnowledgeStage.BASIC_ROAD_SAFETY,
                title = "Vehicle Inspection (BLOWBAGETS)",
                titleFil = "Pagsusuri ng Sasakyan (BLOWBAGETS)",
                learningObjective = "Master the standard Philippine LTO pre-trip inspection mnemonic: Battery, Lights, Oil, Water, Brakes, Air, Gas, Engine, Tire, Self.",
                learningObjectiveFil = "Kabisaduhin ang pagsusuri ng sasakyan gamit ang BLOWBAGETS bago bumiyahe.",
                complexity = "Foundational",
                xpReward = 90,
                questions = listOf(
                    QuizQuestion(
                        id = 601,
                        question = "What does the standard Philippine driver inspection acronym 'BLOWBAGETS' stand for?",
                        options = listOf(
                            "Battery, Lights, Oil, Water, Brakes, Air, Gas, Engine, Tire, Self",
                            "Bumper, License, Odometer, Windshield, Belts, Alternator, Gearbox, Exhaust, Transmission, Speed",
                            "Brakes, Lanterns, Oil, Wipers, Battery, Acceleration, Gauges, Exhaust, Torque, Suspension",
                            "Battery, Lubricant, Oxygen, Wheels, Bumper, Alignment, Gasoline, Emission, Temperature, Siren"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ano ang kahulugan ng acronym na 'BLOWBAGETS' na itinuturo ng LTO bago bumiyahe?",
                        optionsFil = listOf(
                            "Battery, Lights, Oil, Water, Brakes, Air, Gas, Engine, Tire, Self",
                            "Bumper, License, Odometer, Windshield, Belts, Alternator, Gearbox, Exhaust, Transmission, Speed",
                            "Brakes, Lanterns, Oil, Wipers, Battery, Acceleration, Gauges, Exhaust, Torque, Suspension",
                            "Battery, Lubricant, Oxygen, Wheels, Bumper, Alignment, Gasoline, Emission, Temperature, Siren"
                        ),
                        explanation = "BLOWBAGETS is the official LTO preventive maintenance checklist before operating any motor vehicle.",
                        explanationFil = "Ang BLOWBAGETS ang opisyal na checklist ng LTO bago paandarin ang sasakyan.",
                        safetyTip = "Five minutes of pre-trip inspection prevents catastrophic roadside breakdowns.",
                        safetyTipFil = "Ang limang minutong pagsusuri ay nagliligtas sa pagkasira sa gitna ng daan.",
                        officialReference = "LTO Frontline Driver's Manual Vol 1"
                    ),
                    QuizQuestion(
                        id = 602,
                        question = "In the BLOWBAGETS protocol, what does the critical letter 'S' represent?",
                        options = listOf(
                            "Self — assessing whether the driver is physically fit, emotionally calm, well-rested, and sober",
                            "Speed — ensuring the vehicle can reach its top legal velocity",
                            "Stereo — verifying that in-car entertainment is functioning",
                            "Suspension — checking that shock absorbers are stiffened"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Sa BLOWBAGETS, ano ang kinakatawan ng letrang 'S'?",
                        optionsFil = listOf(
                            "Self — pagsusuri kung ang tsuper ay malusog, kalmado, sapat ang tulog, at hindi nakainom",
                            "Speed — pagtiyak na kayang tumakbo nang napakabilis ng sasakyan",
                            "Stereo — pagsubok kung gumagana ang tugtugan sa kotse",
                            "Suspension — pagtiyak na matigas ang spring ng sasakyan"
                        ),
                        explanation = "A mechanically perfect car is still dangerous if the driver ('Self') is exhausted, angry, or intoxicated.",
                        explanationFil = "Kahit maayos ang kotse, delikado pa rin kung ang tsuper ay puyat, galit, o nakainom.",
                        safetyTip = "Never get behind the wheel when distressed, sleep-deprived, or emotionally overwhelmed.",
                        safetyTipFil = "Huwag magmaneho kung labis ang galit, puyat, o may matinding emosyon.",
                        officialReference = "LTO Driver's Manual Vol 1"
                    ),
                    QuizQuestion(
                        id = 603,
                        question = "When checking 'B' (Brakes) during pre-trip inspection, what symptom indicates potential brake hydraulic failure?",
                        options = listOf(
                            "The brake pedal feels spongy and sinks gradually all the way to the floorboard under steady pressure",
                            "The brake pedal feels firm and arrests motion within standard travel distance",
                            "The handbrake indicator light illuminates only when the lever is engaged",
                            "The vehicle stops in a straight line without squealing"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Sa pagsusuri ng Brakes (Preno), anong palatandaan ang nagpapahiwatig ng pagtagas o pagpalya ng preno?",
                        optionsFil = listOf(
                            "Malambot o lumulubog ang pedal ng preno hanggang sa sahig kapag inapakan",
                            "Matigas at mabilis kumagat ang preno sa tamang tapak",
                            "Umiilaw ang handbrake light kapag nakataas ang preno sa kamay",
                            "Humihinto nang diretso ang sasakyan nang walang ingay"
                        ),
                        explanation = "A sinking or spongy brake pedal indicates air in the lines, fluid leakage, or master cylinder failure.",
                        explanationFil = "Ang lumulubog na pedal ay hudyat ng tagas ng langis o hanging nakapasok sa preno.",
                        safetyTip = "Never drive a car with spongy brakes; tow it directly to a certified technician.",
                        safetyTipFil = "Huwag kailanman imaneho ang kotseng lumulubog ang preno.",
                        officialReference = "LTO Roadworthiness Guidelines"
                    )
                )
            )
        )

        // Level 7: Mirror Adjustment & Eliminating Blind Spots
        list.add(
            KnowledgeLevel(
                levelNumber = 7,
                stage = KnowledgeStage.BASIC_ROAD_SAFETY,
                title = "Mirrors & Eliminating Blind Spots",
                titleFil = "Salamin at Pag-alis ng Blind Spot",
                learningObjective = "Master BGE (Blind Spot / Glare Elimination) mirror calibration and head check protocols.",
                learningObjectiveFil = "Matutunan ang tamang anggulo ng salamin at paglingon para sa blind spot.",
                complexity = "Foundational",
                xpReward = 95,
                questions = listOf(
                    QuizQuestion(
                        id = 701,
                        question = "What is a vehicular 'blind spot'?",
                        options = listOf(
                            "An area around the vehicle that cannot be directly seen by the driver in rear-view or side mirrors",
                            "A dirty spot on the front windshield obstructing wiper blades",
                            "The shadow cast by an overhead street light at night",
                            "A dark roadway section lacking street lighting"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ano ang tinatawag na 'blind spot' sa sasakyan?",
                        optionsFil = listOf(
                            "Lugar sa paligid ng sasakyan na hindi direktang nakikita sa mga salamin ng tsuper",
                            "Maruming bahagi ng salamin sa unahan na natatakpan ng wiper",
                            "Anino ng poste ng ilaw sa kalsada sa gabi",
                            "Madilim na bahagi ng kalsada na walang ilaw"
                        ),
                        explanation = "Blind spots are danger zones over the rear quarters of a vehicle where motorcycles and cars disappear from mirrors.",
                        explanationFil = "Ang blind spot ay mga sulok sa likod at tagiliran kung saan naglalaho ang ibang sasakyan sa salamin.",
                        safetyTip = "Always perform a physical head check (shoulder check) before changing lanes.",
                        safetyTipFil = "Laging sumulyap sa balikat (shoulder check) bago lumipat ng linya.",
                        officialReference = "LTO Defensive Driving Manual"
                    ),
                    QuizQuestion(
                        id = 702,
                        question = "How should the left side exterior mirror be adjusted to minimize blind spots?",
                        options = listOf(
                            "Lean head against the driver window and adjust the mirror until the car's flank barely disappears",
                            "Tilt it completely inward so half of your own car's side door is reflected",
                            "Tilt it all the way upward toward the sky to watch for signs",
                            "Position it directly toward the front tire to monitor tread wear"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Paano dapat i-adjust ang kaliwang side mirror upang mabawasan ang blind spot?",
                        optionsFil = listOf(
                            "Ihilig ang ulo sa salamin ng pinto at itutok ang salamin hanggang sa halos mawala ang gilid ng sariling kotse",
                            "Itutok paloob upang kalahati ng salamin ay ang pintuan ng sariling sasakyan",
                            "Itutok paitaas sa langit upang makita ang mga karatula",
                            "Itapat sa unahang gulong upang makita ang gasgas"
                        ),
                        explanation = "The BGE (Blindspot and Glare Elimination) method expands peripheral vision outward onto adjacent traffic lanes.",
                        explanationFil = "Ang BGE method ay nagpapalawak ng sakop ng salamin upang makita agad ang paparating na sasakyan.",
                        safetyTip = "Mirrors should show the road behind and beside you, not the paint on your own doors.",
                        safetyTipFil = "Dapat kalsada ang makikita sa salamin at hindi ang sariling pinto ng kotse.",
                        officialReference = "DPWH Road Safety Guidelines"
                    ),
                    QuizQuestion(
                        id = 703,
                        question = "Why should drivers never rely solely on vehicle side mirrors when reversing or backing up?",
                        options = listOf(
                            "Mirrors leave a wide blind zone directly behind the bumper where small children or animals may be located",
                            "Mirrors reverse left and right images and disable the steering wheel",
                            "Reversing while looking at mirrors burns out electrical fuses",
                            "Mirrors are calibrated only for speeds exceeding 40 km/h"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Bakit hindi dapat umasa lamang sa salamin kapag umaatras (backing up)?",
                        optionsFil = listOf(
                            "May malaking blind zone sa likod ng bumper kung saan maaaring may bata o hayop",
                            "Bumabaliktad ang manibela kapag tumingin sa salamin habang umaatras",
                            "Nasusunog ang piyus ng kotse kapag tumingin sa salamin",
                            "Ang salamin ay para lamang sa matutulin na takbo"
                        ),
                        explanation = "Direct visual inspection and backing cameras help detect children, pets, or low obstacles directly behind the vehicle.",
                        explanationFil = "Kailangang lumingon nang personal upang makita ang mga bata o mabababang bagay sa likod.",
                        safetyTip = "Walk completely around the rear of your car before reversing out of a driveway.",
                        safetyTipFil = "Maglakad paikot sa likod ng sasakyan bago umatras palabas ng garahe.",
                        officialReference = "LTO Frontline Driver's Manual Vol 1"
                    )
                )
            )
        )

        // Level 8: Following Distance & 3-Second Rule
        list.add(
            KnowledgeLevel(
                levelNumber = 8,
                stage = KnowledgeStage.BASIC_ROAD_SAFETY,
                title = "Following Distance & The 3-Second Rule",
                titleFil = "Ligtas na Distansya at 3-Second Rule",
                learningObjective = "Understand reaction times, stopping distances, and the application of the 3-second following rule.",
                learningObjectiveFil = "Maunawaan ang reaction time at ang paggamit ng 3-second rule sa pagmamaneho.",
                complexity = "Foundational",
                xpReward = 95,
                questions = listOf(
                    QuizQuestion(
                        id = 801,
                        question = "How is the 'Three-Second Rule' applied when following another vehicle under normal, dry conditions?",
                        options = listOf(
                            "When the vehicle ahead passes a fixed landmark, count 'one-thousand-one, one-thousand-two, one-thousand-three'; your vehicle should not reach that landmark before finishing",
                            "Always maintain exactly three meters distance between front and rear bumpers regardless of speed",
                            "Look away from the road for three seconds every minute to relax eye muscles",
                            "Brake every three seconds to prevent brake fluid overheating"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Paano ginagamit ang 'Three-Second Rule' sa pagsunod sa ibang sasakyan sa tuyong kalsada?",
                        optionsFil = listOf(
                            "Kapag dumaan ang nauunang sasakyan sa isang poste, magbilang ng tatlong segundo; hindi ka dapat umabot doon bago matapos ang bilang",
                            "Laging magpanatili ng eksaktong tatlong metro sa pagitan ng sasakyan kahit gaano kabilis",
                            "Pumikit o lumingon sa iba ng tatlong segundo bawat minuto",
                            "Magpreno bawat tatlong segundo upang di mag-init ang preno"
                        ),
                        explanation = "The 3-second rule provides adequate reaction time (1.5s perception/reaction + 1.5s braking) under dry conditions.",
                        explanationFil = "Ang 3-second rule ay nagbibigay ng sapat na oras upang makapag-isip at makapreno nang ligtas.",
                        safetyTip = "Tailgating deprives you of reaction time and almost guarantees a rear-end collision if the leader stops.",
                        safetyTipFil = "Ang pagtutok sa sinusundang sasakyan ay walang iiwang oras sa pagpreno kapag bigla itong huminto.",
                        officialReference = "LTO Defensive Driving Manual"
                    ),
                    QuizQuestion(
                        id = 802,
                        question = "Under adverse weather such as heavy tropical rain or wet asphalt, the 3-second following rule should be expanded to at least:",
                        options = listOf(
                            "5 to 6 seconds",
                            "1 second, because rain cools the brake pads",
                            "Exactly 2 seconds at maximum highway speed",
                            "No change is necessary if the vehicle has new tires"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Sa panahon ng malakas na ulan o basang kalsada, ang 3-second rule ay dapat palawigin sa hindi bababa sa:",
                        optionsFil = listOf(
                            "5 hanggang 6 na segundo",
                            "1 segundo lamang dahil lumalamig ang preno",
                            "Eksaktong 2 segundo sa expressway",
                            "Walang pagbabago kung bago ang gulong"
                        ),
                        explanation = "Wet roads double braking distance and reduce tire grip, demanding at least 5 to 6 seconds of headway.",
                        explanationFil = "Doble ang haba ng preno sa basang kalsada kaya dapat 5 hanggang 6 na segundo ang layo.",
                        safetyTip = "Slow down and stretch your cushion of space in wet weather.",
                        safetyTipFil = "Magbawas ng bilis at lakihan ang pagitan sa basang kalsada.",
                        officialReference = "DPWH Road Safety Manual"
                    ),
                    QuizQuestion(
                        id = 803,
                        question = "What constitutes 'Total Stopping Distance' of a motor vehicle?",
                        options = listOf(
                            "Perception Distance + Reaction Distance + Braking Distance",
                            "Only the distance the vehicle travels while the driver presses the brake pedal",
                            "The length of the vehicle multiplied by its axle count",
                            "The total distance between the starting point and the destination"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ano ang bumubuo sa 'Total Stopping Distance' ng isang sasakyan?",
                        optionsFil = listOf(
                            "Oras ng Pagpuna (Perception) + Oras ng Pagkilos (Reaction) + Pagtigil ng Gulong (Braking)",
                            "Ang distansya lamang habang nakatapak ang paa sa preno",
                            "Haba ng sasakyan na pinarami sa bilang ng gulong",
                            "Layo mula sa pinanggalingan hanggang sa destinasyon"
                        ),
                        explanation = "Total stopping distance includes thinking time, foot movement to pedal, and mechanical tire braking friction.",
                        explanationFil = "Kasama sa stopping distance ang oras ng pagpuna, pagtapak sa preno, at pag-slide o paghinto ng gulong.",
                        safetyTip = "At 80 km/h, your car travels over 22 meters every single second before your foot even touches the brake.",
                        safetyTipFil = "Sa bilis na 80 km/h, ang sasakyan ay tumatakbo ng 22 metro bawat segundo bago ka pa makatapak sa preno.",
                        officialReference = "LTO Frontline Driver's Manual Vol 1"
                    )
                )
            )
        )

        // Level 9: Proper Signaling, Turning Protocols & Horn Usage
        list.add(
            KnowledgeLevel(
                levelNumber = 9,
                stage = KnowledgeStage.BASIC_ROAD_SAFETY,
                title = "Signaling, Turning & Horn Usage",
                titleFil = "Pagsenyas, Pagliko at Paggamit ng Busina",
                learningObjective = "Master statutory turn signaling distances under R.A. 4136 and legal etiquette for vehicle horn use.",
                learningObjectiveFil = "Alamin ang tamang distansya ng pagsenyas ayon sa R.A. 4136 at tamang pagbusina.",
                complexity = "Foundational",
                xpReward = 100,
                questions = listOf(
                    QuizQuestion(
                        id = 901,
                        question = "Under Section 44 of R.A. 4136, at what minimum distance prior to turning must a driver activate their turn signal?",
                        options = listOf(
                            "At least 30 meters (100 feet) before executing the intended turn or lane change",
                            "Exactly 1 meter before turning the steering wheel",
                            "Only after the vehicle has entered the intersection curve",
                            "Signaling is optional if no traffic police officer is present"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ayon sa R.A. 4136 Seksyon 44, ilang metro bago lumiko dapat buksan ang signal light?",
                        optionsFil = listOf(
                            "Hindi bababa sa 30 metro (100 talampakan) bago lumiko o lumipat ng linya",
                            "1 metro lamang bago pihitin ang manibela",
                            "Pagkapasok na lamang sa gitna ng kanto",
                            "Hindi kailangan mag-signal kung walang pulis"
                        ),
                        explanation = "R.A. 4136 Section 44 requires activating directional signals at least 30 meters prior to any turn.",
                        explanationFil = "Iniaatas ng batas na sumenyas 30 metro bago lumiko upang mabigyan ng babala ang mga kasunod.",
                        safetyTip = "Signaling does not grant immediate right-of-way; wait for a safe clearance gap.",
                        safetyTipFil = "Ang pagsenyas ay babala lamang at hindi lisensya upang mang-ipit sa kalsada.",
                        officialReference = "R.A. 4136 Section 44"
                    ),
                    QuizQuestion(
                        id = 902,
                        question = "What is the primary and lawful function of a motor vehicle horn under Philippine traffic standards?",
                        options = listOf(
                            "A safety warning device to alert other road users of imminent danger or presence",
                            "A tool to express irritation, impatience, and anger in congested traffic",
                            "An alarm to demand that pedestrians hurry across crosswalks",
                            "A greeting mechanism when passing friends on residential sidewalks"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ano ang pangunahin at tamang gamit ng busina ayon sa mga batas trapiko sa Pilipinas?",
                        optionsFil = listOf(
                            "Pangkaligtasang babala upang magbigay-hudyat sa kapwa motorista kung may bantang panganib",
                            "Gamit upang magpahayag ng galit at inis kapag ma-trapik",
                            "Pangmadali sa mga naglalakad na tumatawid sa kalsada",
                            "Pambati sa mga kakilala sa tabi ng kalsada"
                        ),
                        explanation = "A horn is exclusively a safety audible warning device to avert collisions and warn blind approachers.",
                        explanationFil = "Ang busina ay para lamang sa pagbibigay ng babala upang maiwasan ang disgrasya.",
                        safetyTip = "A light tap on the horn is polite; prolonged blaring creates panic and noise pollution.",
                        safetyTipFil = "Maikling tapik lang sa busina ang kailangan; ang matagal na pagpindot ay nagdudulot ng gulat at ingay.",
                        officialReference = "R.A. 4136 Section 34(f)"
                    ),
                    QuizQuestion(
                        id = 903,
                        question = "Where is sounding the vehicle horn strictly prohibited under traffic ordinances?",
                        options = listOf(
                            "In designated quiet zones near hospitals, schools, churches, and residential zones at late hours",
                            "On rural mountain passes and blind curves",
                            "When overtaking a farm tractor on a national highway",
                            "Inside open multi-story parking structures"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Saan mahigpit na ipinagbabawal ang pagbusina ayon sa mga ordinansa?",
                        optionsFil = listOf(
                            "Sa mga quiet zone malapit sa ospital, paaralan, simbahan, at tahimik na lugar sa gabi",
                            "Sa mga kurbada sa bundok",
                            "Kapag nag-o-overtake sa traktora sa highway",
                            "Sa loob ng mga gusaling paradahan"
                        ),
                        explanation = "Hospital zones and school areas prohibit unnecessary horn honking to protect patient recovery and learning.",
                        explanationFil = "Bawal bumusina sa tapat ng ospital upang hindi maabala ang mga pasyente.",
                        safetyTip = "Respect 'No Honking' signs posted outside medical and educational facilities.",
                        safetyTipFil = "Sundin ang mga karatulang 'No Blowing of Horn' malapit sa pagamutan.",
                        officialReference = "LTO Frontline Driver's Manual Vol 1"
                    )
                )
            )
        )

        // Level 10: Basic Parking Rules, Curbs & Yellow Box Markings
        list.add(
            KnowledgeLevel(
                levelNumber = 10,
                stage = KnowledgeStage.BASIC_ROAD_SAFETY,
                title = "Parking Rules, Curbs & Yellow Boxes",
                titleFil = "Paradahan, Bangketa at Yellow Box",
                learningObjective = "Master parking regulations under Section 46 of R.A. 4136 and intersection yellow box protocols.",
                learningObjectiveFil = "Alamin ang tamang paradahan ayon sa R.A. 4136 at patakaran sa yellow box sa interseksyon.",
                complexity = "Foundational",
                xpReward = 100,
                questions = listOf(
                    QuizQuestion(
                        id = 1001,
                        question = "What is the strict rule when approaching an intersection painted with a 'Yellow Box' pavement marking?",
                        options = listOf(
                            "Never enter the yellow box unless your exit lane is completely clear so you do not block cross-traffic",
                            "Stop directly inside the yellow box to ensure your vehicle gets through the next light cycle",
                            "Use the yellow box as an exclusive U-turn bay at all hours",
                            "Speed up to beat red lights regardless of gridlock on the far side"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ano ang mahigpit na patakaran kapag papalapit sa interseksyon na may 'Yellow Box' marking?",
                        optionsFil = listOf(
                            "Huwag pumasok sa yellow box kung hindi bukas ang labasan upang hindi maharangan ang trapiko",
                            "Huminto sa loob ng yellow box upang mauna sa susunod na ilaw",
                            "Gawing U-turn slot ang yellow box kahit anong oras",
                            "Bumilis kahit barado ang kalsada sa kabila"
                        ),
                        explanation = "A Yellow Box must remain clear at all times; stopping inside it causes gridlock and is a severe citation.",
                        explanationFil = "Dapat laging malinis ang Yellow Box; ang pagharang dito ay nagdudulot ng buhol-buhol na trapiko.",
                        safetyTip = "Wait behind the white stop line until you see enough clear road on the far side of the box.",
                        safetyTipFil = "Maghintay bago ang stop line hanggang sa may bakanteng espasyo na sa kabilang kanto.",
                        officialReference = "DPWH Road Signs and Pavement Markings Manual"
                    ),
                    QuizQuestion(
                        id = 1002,
                        question = "Under Section 46 of R.A. 4136, parking a motor vehicle is explicitly prohibited within how many meters of a fire hydrant?",
                        options = listOf(
                            "Within 4 meters of a fire hydrant",
                            "Within 50 meters of a fire hydrant",
                            "Directly on top of the fire hydrant hose only",
                            "Parking is allowed as long as someone stays in the driver seat"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Ayon sa R.A. 4136 Seksyon 46, ilang metro mula sa fire hydrant ipinagbabawal pumarada?",
                        optionsFil = listOf(
                            "Sa loob ng 4 na metro mula sa fire hydrant",
                            "Sa loob ng 50 metro mula sa fire hydrant",
                            "Kahit saan basta't may naiwang nakaupo sa manibela",
                            "Bawal lamang kung nakaharang sa mismong hose"
                        ),
                        explanation = "R.A. 4136 Section 46 prohibits parking within 4 meters of a fire hydrant to ensure emergency fire engine access.",
                        explanationFil = "Ipinagbabawal ang pagparada 4 na metro mula sa bumbero upang mabilis makakabit ng tubig kapag may sunog.",
                        safetyTip = "Never block fire hydrants; seconds count when saving lives during structure fires.",
                        safetyTipFil = "Huwag harangan ang fire hydrant; bawat segundo ay mahalaga sa pagpatay ng sunog.",
                        officialReference = "R.A. 4136 Section 46(c)"
                    ),
                    QuizQuestion(
                        id = 1003,
                        question = "When parking downhill on a two-way street with a raised curb, which way should the vehicle's front wheels be turned?",
                        options = listOf(
                            "Turn wheels sharply toward the curb (to the right) so the tire will roll into the curb if brakes fail",
                            "Turn wheels away from the curb (toward the center of the road)",
                            "Leave wheels straight ahead to make departure faster",
                            "Turn wheels toward the oncoming traffic lane"
                        ),
                        correctAnswerIndex = 0,
                        questionFil = "Kapag pumaparada sa pababang kalsada na may bangketa (curb), saan dapat nakatutok ang unahang gulong?",
                        optionsFil = listOf(
                            "Ipihit ang gulong pakanan patungo sa bangketa upang sumampa sa curb sakaling bumigay ang preno",
                            "Ipihit palayo sa bangketa patungo sa gitna ng daan",
                            "Iwanang diretso ang manibela upang mabilis makaalis",
                            "Ipihit pakaliwa sa linyang salubong"
                        ),
                        explanation = "Turning wheels toward the curb on a downhill slope prevents the vehicle from rolling into active traffic if the parking brake slips.",
                        explanationFil = "Ang pagpihit ng gulong sa bangketa ay pumipigil sa pag-andar ng kotse pababa kapag pumalya ang handbrake.",
                        safetyTip = "Engage the parking brake fully and leave manual transmissions in Reverse or automatics in Park.",
                        safetyTipFil = "Itaas nang husto ang handbrake at ilagay ang kambiyo sa Park o Reverse.",
                        officialReference = "LTO Frontline Driver's Manual Vol 1"
                    )
                )
            )
        )

        // Build remaining stages 2 to 6
        list.addAll(KnowledgeLevelStage2to6.buildStages2to6())

        return list
    }
}
