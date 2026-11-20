package com.example.gamifiedroadsafetyawareness.model

import com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelStage2to6.createLevel
import com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelStage2to6.q

/**
 * Stages 3 to 6 builder for the RoadSafe AI 60-Level Knowledge Database:
 * - Stage 3 (Levels 21–30): Traffic Laws and Road Regulations
 * - Stage 4 (Levels 31–40): Applied Driving Knowledge and Defensive Driving
 * - Stage 5 (Levels 41–50): Hazard Recognition and Risk Assessment
 * - Stage 6 (Levels 51–60): Advanced Critical Thinking and Driving Decision-Making
 */
object KnowledgeLevelStage3to6 {

    fun buildStages3to6(): List<KnowledgeLevel> {
        val list = mutableListOf<KnowledgeLevel>()

        // ═══════════════════════════════════════════════════════════════════════════
        // STAGE 3: TRAFFIC LAWS & ROAD REGULATIONS (Levels 21 to 30)
        // ═══════════════════════════════════════════════════════════════════════════

        // Level 21: R.A. 4136 Fundamentals & Driver Licensing
        list.add(createLevel(
            num = 21,
            stage = KnowledgeStage.TRAFFIC_LAWS_REGULATIONS,
            title = "R.A. 4136 & Driver Licensing",
            titleFil = "Batayang R.A. 4136 at Lisensya sa Pagmamaneho",
            obj = "Master the primary statute governing all Philippine motor vehicles and driver's license conditions.",
            objFil = "Alamin ang pangunahing batas sa trapiko sa Pilipinas at mga kondisyon sa lisensya.",
            comp = "Intermediate",
            xp = 140,
            q1 = q(2101, "What is the official title of Republic Act No. 4136?",
                listOf("Land Transportation and Traffic Code of the Philippines", "National Highway Tollway and Vehicle Act", "Philippine Speed Limit and Safety Code", "Comprehensive Motor Vehicle Insurance Act"),
                0, "Ano ang opisyal na titulo ng Republic Act No. 4136?",
                listOf("Batas sa Transportasyon sa Lupa at Trapiko ng Pilipinas (Land Transportation and Traffic Code)", "Pambansang Batas sa Tollway at Sasakyan", "Kodigo sa Speed Limit ng Pilipinas", "Batas sa Seguro ng Sasakyan"),
                "R.A. 4136, enacted in 1964, is the foundational traffic statute of the Republic of the Philippines.",
                "Ang R.A. 4136 ang saligang batas ng trapiko sa Pilipinas mula noong 1964.",
                "All municipal traffic ordinances must conform with the national standards of R.A. 4136.", "Lahat ng ordinansa ng munisipyo ay dapat sumunod sa R.A. 4136.", "R.A. 4136 Section 1"),
            q2 = q(2102, "In legal terms under Philippine law, driving a motor vehicle on public highways is classified as:",
                listOf("A privilege granted by the State subject to reasonable conditions and revocation", "An absolute constitutional right that cannot be restricted", "A commercial transaction between motorists and the municipality", "An unregulated personal liberty"),
                0, "Ayon sa batas ng Pilipinas, ang pagmamaneho sa pampublikong kalsada ay itinuturing na:",
                listOf("Isang pribilehiyo na iginawad ng Estado na maaaring bawiin kung lumabag sa batas", "Isang ganap na karapatan sa Saligang Batas na di puwedeng pigilan", "Isang transaksyong pangnegosyo sa munisipyo", "Isang kalayaang walang regulasyon"),
                "Driving is a privilege, not a right; the State may suspend or revoke licenses for dangerous conduct.",
                "Ang pagmamaneho ay isang pribilehiyo at hindi karapatan, kaya puwede itong bawiin ng gobyerno.",
                "Protect your license by maintaining a clean, violation-free driving record.", "Ingatan ang lisensya sa pamamagitan ng pagiging disiplinado sa kalsada.", "Philippine Supreme Court Jurisprudence"),
            q3 = q(2103, "What is the legal status of driving with an expired driver's license in the Philippines?",
                listOf("It is strictly illegal, treated as driving without a license, and subjects the driver to fines and impoundment", "Permitted as long as the driver carries a photocopy of the expired card", "Allowed for up to two years past expiration without penalty", "Permitted if accompanied by a fully licensed passenger"),
                0, "Ano ang legal na estado ng pagmamaneho gamit ang paso (expired) na lisensya?",
                listOf("Mahigpit na labag sa batas, itinuturing na walang lisensya, may multa at maaaring i-impound ang sasakyan", "Puwede basta may dalang photocopy ng lumang lisensya", "Puwede hanggang dalawang taon nang walang multa", "Puwede kung may kasamang may hawak na lisensya"),
                "Operating a vehicle with an expired license is penalized as driving without a valid license under LTO JAO 2014-01.",
                "Ang pagmamaneho nang paso ang lisensya ay may mabigat na multa ayon sa LTO JAO 2014-01.",
                "Renew your license at least one month before your birthdate expiration.", "Mag-renew ng lisensya bago sumapit ang kaarawan ng pagkapaso nito.", "LTO JAO 2014-01")
        ))

        // Level 22: Anti-Drunk and Drugged Driving Act (R.A. 10586)
        list.add(createLevel(
            num = 22,
            stage = KnowledgeStage.TRAFFIC_LAWS_REGULATIONS,
            title = "Anti-Drunk & Drugged Driving (R.A. 10586)",
            titleFil = "Batas Laban sa Lasing na Pagmamaneho (R.A. 10586)",
            obj = "Understand BAC thresholds, field sobriety tests, breathalyzers, and criminal liabilities under R.A. 10586.",
            objFil = "Matutunan ang mga patakaran sa alcohol limit, breathalyzer, at parusa sa R.A. 10586.",
            comp = "Intermediate",
            xp = 145,
            q1 = q(2201, "Under Republic Act No. 10586, what is the maximum lawful Blood Alcohol Concentration (BAC) for drivers of private passenger cars?",
                listOf("Below 0.05% BAC", "Exactly 0.15% BAC", "Below 0.08% BAC", "There is no limit for private vehicles"),
                0, "Ayon sa R.A. 10586, ano ang pinakamataas na pinahihintulutang Blood Alcohol Concentration (BAC) para sa pribadong kotse?",
                listOf("Mababa sa 0.05% BAC", "Eksaktong 0.15% BAC", "Mababa sa 0.08% BAC", "Walang limitasyon para sa pribado"),
                "For private motorists, driving with a BAC of 0.05% or higher is a criminal offense under R.A. 10586.",
                "Sa pribadong tsuper, ang 0.05% BAC pataas ay labag sa batas at may pananagutang kriminal.",
                "Even a single bottle of beer can put smaller individuals over the legal 0.05% BAC threshold.", "Kahit isang bote ng serbesa ay maaaring maglagay sa iyo sa 0.05% BAC.", "R.A. 10586 Section 3"),
            q2 = q(2202, "What is the lawful Blood Alcohol Concentration (BAC) limit for drivers of commercial trucks, buses, public utility jeepneys, and motorcycles?",
                listOf("Strictly 0.0% BAC (Zero tolerance — any detectable alcohol constitutes a violation)", "Up to 0.05% BAC if off-duty", "Up to 0.03% BAC after meal breaks", "0.08% BAC during daytime hours"),
                0, "Ano ang legal na alcohol limit (BAC) para sa mga tsuper ng truck, bus, jeep, at motorsiklo?",
                listOf("Eksaktong 0.0% BAC (Zero Tolerance — bawal ang kahit katiting na alak)", "Hanggang 0.05% BAC kung di namamasada", "Hanggang 0.03% BAC pagkatapos kumain", "0.08% BAC sa araw"),
                "Section 3 of R.A. 10586 enforces zero tolerance (0.0% BAC) for professional drivers and all motorcyclists.",
                "Zero tolerance o bawal ang kahit anong patak ng alak sa mga pampublikong sasakyan at motorsiklo.",
                "Professional drivers carry the lives of dozens; alcohol and professional driving never mix.", "Ang propesyonal na tsuper ay may hawak na maraming buhay kaya bawal ang alak.", "R.A. 10586 Section 3(a)"),
            q3 = q(2203, "What happens if a driver involved in a vehicular collision refuses to undergo mandatory Field Sobriety Tests or a Breathalyzer?",
                listOf("The driver's license is confiscated and automatically revoked, along with prosecution for driving under the influence", "The enforcer must let the driver go home unconditionally", "The driver receives a simple verbal warning", "The driver is granted bail without court appearance"),
                0, "Ano ang mangyayari kung tumanggi ang tsuper na sumailalim sa breathalyzer o field sobriety test pagkatapos ng banggaan?",
                listOf("Kukumpiskahin at awtomatikong babawiin ang lisensya, at sasampahan ng kasong driving under the influence", "Pauuwiin na lamang ng enforcer ang tsuper", "Bibigyan lamang ng paalala", "Papayagang magpiyansa agad nang walang husgado"),
                "Under Section 8 of R.A. 10586, refusal to undergo testing constitutes automatic license confiscation and revocation.",
                "Ang pagtanggi sa breathalyzer test ay nagreresulta sa agarang pagbawi ng lisensya at kaso sa korte.",
                "If you plan to drink, hire a designated driver, hail a ride, or stay overnight.", "Kung iinom, mag-arkila ng tsuper o sumakay sa pampublikong sasakyan.", "R.A. 10586 Section 8")
        ))

        // Level 23: Anti-Distracted Driving Act (R.A. 10913)
        list.add(createLevel(
            num = 23,
            stage = KnowledgeStage.TRAFFIC_LAWS_REGULATIONS,
            title = "Anti-Distracted Driving (R.A. 10913)",
            titleFil = "Batas Laban sa Naaabalang Pagmamaneho (R.A. 10913)",
            obj = "Learn prohibitions regarding mobile phones, electronic devices, and line-of-sight restrictions under R.A. 10913.",
            objFil = "Alamin ang pagbabawal sa cellphone at mga gadyet habang nagmamaneho ayon sa R.A. 10913.",
            comp = "Intermediate",
            xp = 145,
            q1 = q(2301, "Under Republic Act No. 10913 (Anti-Distracted Driving Act), when is holding and using a mobile phone prohibited?",
                listOf("While the motor vehicle is in motion or temporarily stopped at a red traffic light or intersection", "Only when traveling on national toll expressways above 80 km/h", "Only when operating heavy commercial trailer trucks", "Only during designated school rush hours"),
                0, "Ayon sa R.A. 10913, kailan ipinagbabawal ang paghawak at paggamit ng cellphone habang nagmamaneho?",
                listOf("Habang umaandar ang sasakyan o pansamantalang nakahinto sa pulang ilaw ng trapiko sa kanto", "Kapag nasa expressway lamang na mabilis sa 80 km/h", "Sa malalaking trailer truck lamang", "Tuwing oras lamang ng labasan sa eskuwela"),
                "R.A. 10913 covers both moving vehicles and vehicles temporarily halted at red lights or in traffic congestion.",
                "Bawal humawak ng cellphone kahit nakahinto sa red light o naipit sa trapiko.",
                "Looking down at your phone for 5 seconds at 60 km/h is driving blind for an entire football field.", "Ang 5 segundong pagtingin sa cellphone sa bilis na 60 km/h ay katumbas ng pagpikit sa buong haba ng football field.", "R.A. 10913 Section 4"),
            q2 = q(2302, "Where may a smartphone or GPS navigation device be mounted legally without violating R.A. 10913?",
                listOf("Mounted on the dashboard or windshield below the driver's direct eye-level line of sight, used hands-free", "Held directly in the driver's left hand against the steering wheel", "Balanced on top of the steering wheel airbag cover", "Placed directly on the driver's lap while looking down"),
                0, "Saan maaaring ikabit ang GPS o cellphone nang legal ayon sa R.A. 10913?",
                listOf("Nakatungtong sa dashboard o salamin sa ilalim ng direct line of sight ng tsuper at gamit nang hands-free", "Hawak sa kaliwang kamay sa manibela", "Nakalagay sa ibabaw ng takip ng airbag sa manibela", "Nasa ibabaw ng hita habang nakayuko"),
                "Navigation devices must not obstruct the driver's clear view of the roadway and must be operated hands-free.",
                "Dapat nakakabit ang GPS nang hindi nakaharang sa paningin sa kalsada at ginagamit nang hands-free.",
                "Program your GPS destination before putting the vehicle into gear.", "Itakda ang destinasyon sa GPS bago pa man paandarin ang sasakyan.", "R.A. 10913 Implementing Rules"),
            q3 = q(2303, "What is the sole lawful exception for holding a mobile phone while driving under R.A. 10913?",
                listOf("Making an emergency call to law enforcement, fire department, hospital, or medical rescue authorities", "Checking urgent social media work messages from supervisors", "Accepting food delivery order notifications", "Confirming sports match results while halted at a toll gate"),
                0, "Ano ang tanging legal na eksepsyon sa paghawak ng cellphone ayon sa R.A. 10913?",
                listOf("Pagtawag sa pulis, bumbero, ospital, o rescue dahil sa agarang banta sa buhay o kaligtasan", "Pagsagot sa chat ng boss sa opisina", "Pagtanggap ng delivery ng pagkain", "Pagtingin sa score ng basketball habang nasa tollgate"),
                "Section 5 exempts calls made to emergency authorities during life-threatening crises or criminal emergencies.",
                "Pinapayagan lamang ang pagtawag sa emergency kapag may banta sa buhay o krimen.",
                "Pull over to a safe curb before answering even urgent family phone calls.", "Tumabi sa ligtas na gilid bago sumagot sa mahalagang tawag.", "R.A. 10913 Section 5")
        ))

        // Level 24: Child Safety in Motor Vehicles (R.A. 11229)
        list.add(createLevel(
            num = 24,
            stage = KnowledgeStage.TRAFFIC_LAWS_REGULATIONS,
            title = "Child Safety in Motor Vehicles (R.A. 11229)",
            titleFil = "Kaligtasan ng Bata sa Sasakyan (R.A. 11229)",
            obj = "Learn child restraint system (CRS) requirements, age thresholds, and height limits under R.A. 11229.",
            objFil = "Alamin ang patakaran sa car seat (CRS) para sa mga bata ayon sa R.A. 11229.",
            comp = "Intermediate",
            xp = 150,
            q1 = q(2401, "Under Republic Act No. 11229, what is required for transporting a child aged 12 years and below in a private motor vehicle?",
                listOf("The child must be secured in a properly fitted, certified Child Restraint System (CRS / car seat) in the rear seat", "The child must wear an adult three-point seat belt while seated in the front passenger seat", "The child may be carried on the lap of an adult front-seat passenger", "Children require no restraint if traveling under 40 km/h"),
                0, "Ayon sa R.A. 11229, ano ang kailangan kapag nagbibiyahe ng batang 12 taong gulang pababa?",
                listOf("Dapat nakakabit sa sertipikadong Child Restraint System (car seat) sa likurang upuan", "Dapat magsuot ng pang-matandang seat belt sa harapang upuan", "Maaaring kargahin sa kandungan ng matanda sa harap", "Hindi kailangan ng car seat kung mabagal sa 40 km/h"),
                "R.A. 11229 mandates certified child restraint systems for children 12 and below in the rear passenger compartment.",
                "Iniaatas ng R.A. 11229 ang car seat sa likuran para sa batang 12 taong gulang pababa.",
                "A standard adult seat belt does not properly fit a child under 150 cm and can cause internal organ damage in a crash.", "Ang seat belt ng matanda ay maaaring makapinsala sa leeg at tiyan ng maliit na bata sa banggaan.", "R.A. 11229 Section 4"),
            q2 = q(2402, "When may a child aged 12 years and below be legally exempted from using a Child Restraint System (car seat)?",
                listOf("If the child is at least 150 centimeters (4 feet 11 inches) tall and properly fitted by the vehicle's standard seat belt", "If the vehicle is equipped with working tinted windows", "If the trip is shorter than 5 kilometers", "If the child complains of feeling uncomfortable"),
                0, "Kailan maaaring ma-exempt ang batang 12 taong gulang pababa sa paggamit ng car seat?",
                listOf("Kung ang bata ay may taas na hindi bababa sa 150 sentimetro (4'11\") at lapat sa kanya ang regular na seat belt", "Kung may tint ang salamin ng kotse", "Kung mas maikli sa 5 kilometro ang biyahe", "Kung nagrereklamo ang bata na masikip"),
                "Children reaching 150 cm in height can safely use adult seat belts provided the lap belt fits low across hips and shoulder strap crosses the chest.",
                "Kapag umabot na sa 150 cm ang taas ng bata, ligtas na sa kanya ang karaniwang seat belt.",
                "Check that the shoulder strap never touches the child's neck or throat.", "Tiyaking hindi tumatama sa leeg ng bata ang strap ng seat belt.", "R.A. 11229 Implementing Rules"),
            q3 = q(2403, "What dangerous condition can occur when an infant or young child is left unattended inside a parked vehicle in Philippine tropical heat?",
                listOf("Fatal vehicular heatstroke (Hyperthermia) within minutes due to greenhouse heating of the cabin", "Hypothermia caused by vehicle battery drain", "Loss of passenger seat warranty coverage", "Automatic engagement of vehicle anti-theft immobilizers"),
                0, "Anong nakamamatay na kondisyon ang puwedeng mangyari kapag naiwan ang bata sa nakaparadang kotse sa init ng araw?",
                listOf("Nakamamatay na heatstroke (Hyperthermia) sa loob ng ilang minuto dahil sa matinding kulob na init", "Hypothermia dahil sa baterya", "Mawawala ang warranty ng upuan", "Awtomatikong magla-lock ang makina"),
                "Interior cabin temperatures in tropical Philippine climates can exceed 60°C within 15 minutes, causing fatal organ failure in children.",
                "Ang init sa loob ng kotse ay puwedeng umabot sa 60°C sa loob ng 15 minuto na nakamamatay sa bata.",
                "Never leave a child unattended inside a motor vehicle for even a single minute.", "Huwag kailanman iwan ang bata mag-isa sa kotse kahit sandali lang.", "LTO Child Safety Advisory")
        ))

        // Level 25: Motorcycle Helmet Act (R.A. 10054)
        list.add(createLevel(
            num = 25,
            stage = KnowledgeStage.TRAFFIC_LAWS_REGULATIONS,
            title = "Motorcycle Helmet Act (R.A. 10054)",
            titleFil = "Batas sa Helmet ng Motorsiklo (R.A. 10054)",
            obj = "Master standard protective helmet requirements, PS/ICC marks, and passenger helmet mandates.",
            objFil = "Alamin ang pamantayan sa certified helmet na may ICC/PS mark ayon sa R.A. 10054.",
            comp = "Intermediate",
            xp = 150,
            q1 = q(2501, "Under Republic Act No. 10054 (Motorcycle Helmet Act of 2009), who is mandated to wear a certified protective helmet?",
                listOf("All motorcycle riders, including drivers and backriders, at all times on all roads", "Only the driver; backriders are not required to wear helmets", "Only riders traveling on toll expressways", "Only commercial food and package couriers"),
                0, "Ayon sa R.A. 10054, sino ang iniaatas na magsuot ng standard protective helmet?",
                listOf("Lahat ng sakay ng motorsiklo, rider man o angkas, sa lahat ng oras at kalsada", "Ang nagmamaneho lamang; hindi kailangan sa angkas", "Sa mga expressway lamang", "Sa mga delivery rider lamang"),
                "R.A. 10054 requires both driver and backrider to wear certified motorcycle helmets on all roads without exception.",
                "Iniaatas sa rider at angkas na magsuot ng certified helmet sa lahat ng kalsada.",
                "Fasten your helmet chinstrap securely; an unbuckled helmet flies off during impact.", "I-lock nang maayos ang chinstrap; tumatalsik ang maluwag na helmet sa banggaan.", "R.A. 10054 Section 3"),
            q2 = q(2502, "What official certification stickers must be present on motorcycle helmets sold and used in the Philippines?",
                listOf("Philippine Standard (PS) mark or Import Commodity Clearance (ICC) sticker issued by the DTI", "A local municipal baranggay clearance stamp", "A manufacturer promotional sports racing logo", "An automobile insurance company decal"),
                0, "Anong opisyal na tatak ang dapat makita sa helmet ayon sa pamantayan ng DTI sa Pilipinas?",
                listOf("Philippine Standard (PS) mark o Import Commodity Clearance (ICC) sticker mula sa DTI", "Tatak ng barangay clearance", "Logo ng pangarera", "Sticker ng insurance"),
                "Only helmets bearing verified DTI-issued PS or ICC marks meet crash impact absorption standards.",
                "Ang mga helmet lamang na may PS o ICC sticker ng DTI ang aprubadong ligtas sa aksidente.",
                "Bicycle helmets, construction hardhats, and novelty caps are strictly illegal for motorcycle use.", "Ang helmet ng biseklita at hardhat ay bawal gamitin sa motorsiklo.", "R.A. 10054 Section 4"),
            q3 = q(2503, "Why are full-face helmets strongly recommended over open-face helmets for motorcycle riders?",
                listOf("Full-face helmets protect the chin, jaw, facial bones, and teeth, where over 35% of motorcycle crash impacts occur", "Full-face helmets allow riding without side rear-view mirrors", "Full-face helmets make turn signaling unnecessary", "Full-face helmets are exempt from police checkpoint inspections"),
                0, "Bakit higit na inirerekomenda ang full-face helmet kaysa sa open-face helmet?",
                listOf("Pinoprotektahan nito ang baba, panga, ngipin, at mukha kung saan tumatama ang mahigit 35% ng bagsak sa aksidente", "Puwede nang walang side mirror ang motor", "Hindi na kailangan mag-signal light", "Hindi na sisitahin sa checkpoint"),
                "Facial and mandibular trauma is drastically reduced by full-face chin bar construction.",
                "Naiiwasan ang pagkadurog ng panga at mukha kapag may matibay na chin bar ang helmet.",
                "Replace your helmet immediately if it has suffered a major impact, even if cracks are not visible.", "Palitan agad ang helmet kapag nabagsak na nang malakas kahit walang lamat.", "LTO Motorcycle Safety Standards")
        ))

        // Level 26: Speed Limits by Road Classification
        list.add(createLevel(
            num = 26,
            stage = KnowledgeStage.TRAFFIC_LAWS_REGULATIONS,
            title = "Speed Limits by Road Classification",
            titleFil = "Limitasyon sa Bilis Ayon sa Kalsada",
            obj = "Master statutory speed caps under R.A. 4136 across expressways, highways, municipal streets, and crowded zones.",
            objFil = "Alamin ang bilis sa expressway, national highway, kalsada ng bayan, at matataong lugar.",
            comp = "Advanced",
            xp = 155,
            q1 = q(2601, "Under Section 35 of R.A. 4136, what is the maximum lawful speed limit for passenger cars on open country national roads without blind corners?",
                listOf("80 km/h for passenger cars and motorcycles (50 km/h for motor trucks and buses)", "120 km/h for all passenger vehicles", "100 km/h for heavy six-wheeler trucks", "There is no speed limit on open national highways"),
                0, "Ayon sa R.A. 4136 Seksyon 35, ano ang pinakamataas na bilis ng pampasaherong kotse sa bukas na national highway?",
                listOf("80 km/h para sa kotse at motor (50 km/h para sa truck at bus)", "120 km/h para sa lahat ng sasakyan", "100 km/h para sa malalaking truck", "Walang limitasyon sa bilis sa highway"),
                "R.A. 4136 Section 35(b)(1) caps passenger cars at 80 km/h on open roads, while trucks/buses are capped at 50 km/h.",
                "Nagtatakda ang batas ng 80 km/h sa kotse at 50 km/h sa truck sa bukas na pambansang kalsada.",
                "Speed limits represent the ceiling under ideal conditions; slow down when road surfaces are uneven.", "Ang speed limit ay para sa perpektong panahon; magbawas ng bilis kapag lubak ang daan.", "R.A. 4136 Section 35(b)(1)"),
            q2 = q(2602, "On crowded city and municipal streets with light traffic, what is the maximum statutory speed limit under R.A. 4136?",
                listOf("30 km/h for passenger cars and trucks", "60 km/h for private vehicles", "80 km/h if passing commercial centers", "50 km/h on all municipal backstreets"),
                0, "Sa mataong kalsada ng lungsod o bayan, ano ang itinakdang pinakamataas na bilis ayon sa R.A. 4136?",
                listOf("30 km/h para sa kotse at truck", "60 km/h para sa pribadong sasakyan", "80 km/h kung daraan sa palengke", "50 km/h sa lahat ng eskinita"),
                "Section 35(b)(3) prescribes 30 km/h on city and municipal streets to account for pedestrian density and cross-traffic.",
                "30 km/h lamang ang takbo sa bayan dahil maraming tao at sasakyang biglang lumalabas.",
                "Watch closely for parked tricycles and pedestrians stepping out between stalls in municipal centers.", "Mag-ingat sa mga nakaparadang tricycle at taong tumatawid sa kabayanan.", "R.A. 4136 Section 35(b)(3)"),
            q3 = q(2603, "What are the standard maximum and minimum speed limits on Philippine toll expressways (e.g. NLEX, SLEX, SCTEX, CCLEX)?",
                listOf("Maximum 100 km/h for cars (80–100 km/h for buses), with a strict minimum of 60 km/h", "Maximum 140 km/h with no minimum speed limit", "Maximum 80 km/h with a minimum of 20 km/h", "Maximum 120 km/h with a minimum of 80 km/h"),
                0, "Ano ang karaniwang pinakamataas at pinakamababang bilis sa mga toll expressway sa Pilipinas?",
                listOf("Maximum na 100 km/h sa kotse (80–100 km/h sa bus), at minimum na 60 km/h", "Maximum na 140 km/h nang walang minimum", "Maximum na 80 km/h at minimum na 20 km/h", "Maximum na 120 km/h at minimum na 80 km/h"),
                "Expressways mandate a minimum 60 km/h to prevent dangerous speed differentials while capping passenger cars at 100 km/h.",
                "Dapat hindi bababa sa 60 km/h at hindi lalampas sa 100 km/h ang takbo sa expressway.",
                "Driving below the minimum 60 km/h on an expressway creates a rolling roadblock hazard.", "Ang pagtakbo nang mas mabagal sa 60 km/h sa expressway ay mapanganib sa kasunod.", "TRB Expressway Regulations")
        ))

        // Level 27: Driver's License Classifications & Demerit Points
        list.add(createLevel(
            num = 27,
            stage = KnowledgeStage.TRAFFIC_LAWS_REGULATIONS,
            title = "License Classifications & Demerit System",
            titleFil = "Uri ng Lisensya at Demerit Points",
            obj = "Understand Non-Professional vs Professional licenses, driving codes, and the LTO demerit point system.",
            objFil = "Alamin ang pagkakaiba ng Non-Pro at Pro, driving codes, at sistema ng demerit points.",
            comp = "Advanced",
            xp = 155,
            q1 = q(2701, "What is the primary distinction between a Non-Professional and a Professional Driver's License in the Philippines?",
                listOf("A Professional License authorizes the holder to drive motor vehicles for hire or paid commercial compensation", "A Professional License allows driving at unlimited speeds on all highways", "A Non-Professional License allows driving heavy articulators without restriction", "A Non-Professional License never expires"),
                0, "Ano ang pangunahing pagkakaiba ng Non-Professional at Professional Driver's License?",
                listOf("Ang Professional License ay nagpapahintulot na magmaneho ng sasakyang pampasahero o binabayarang kargamento", "Puwede magmaneho nang walang limit sa bilis ang may Pro license", "Puwede magmaneho ng trailer truck ang may Non-Pro", "Hindi napapaso ang Non-Pro license"),
                "Professional licenses are required whenever driving is performed as an occupation, trade, or paid service.",
                "Kailangan ng Professional license kapag nagmamaneho bilang hanapbuhay o pampasaherong sasakyan.",
                "Driving a commercial for-hire vehicle on a Non-Pro license is an illegal driving violation.", "Bawal mamasada kung Non-Professional lamang ang iyong lisensya.", "R.A. 4136 Section 19"),
            q2 = q(2702, "Under the LTO Demerit Point System, what is the consequence of accumulating 10 to 39 demerit points within a license period?",
                listOf("Suspension of driver's license and mandatory completion of a reorientation road safety course before reinstatement", "Immediate permanent revocation of citizenship", "Automatic confiscation of the driver's private vehicle", "A lifetime ban on owning any bicycle or e-bike"),
                0, "Sa LTO Demerit Point System, ano ang parusa kapag nakaipon ng 10 hanggang 39 demerit points?",
                listOf("Pagsuspinde sa lisensya at obligadong pag-aaral muli ng road safety seminar bago maibalik", "Pagtanggal ng pagkamamamayan", "Kumpiskasyon ng sariling sasakyan", "Panghabambuhay na bawal magbisikleta"),
                "Accumulated demerit points trigger progressive penalties from mandatory safety re-training to full license suspension.",
                "Ang pagkakaipon ng demerit points ay nagreresulta sa pagsuspinde ng lisensya at pag-aaral muli sa LTO.",
                "Drivers with zero demerit points enjoy 10-year validity licenses upon renewal under R.A. 10930.", "Ang mga tsuper na walang huli o demerit point ay nabibigyan ng 10-year validity license.", "R.A. 10930 Implementing Guidelines"),
            q3 = q(2703, "What driver code is required on an LTO license to operate standard passenger cars and SUVs up to 5,000 kg GVW?",
                listOf("Driver's License Code B (formerly Restriction Code 2)", "Driver's License Code A (Motorcycles only)", "Driver's License Code CE (Heavy articulated trailer combinations)", "Driver's License Code D (Commercial passenger buses)"),
                0, "Anong driver code sa bagong lisensya ng LTO ang kailangan para magmaneho ng kotse at SUV hanggang 5,000 kg GVW?",
                listOf("Driver's License Code B (dating Restriction 2)", "Driver's License Code A (Motorsiklo lamang)", "Driver's License Code CE (Malalaking trailer truck)", "Driver's License Code D (Pampasaherong bus)"),
                "Under the new harmonized LTO driver licensing system, Code B covers passenger vehicles up to 5,000 kg GVW with up to 8 passenger seats.",
                "Code B ang bagong tawag sa Restriction 2 para sa mga kotse at SUV.",
                "Always ensure your driving code matches the specific vehicle category you are operating.", "Tiyaking tugma ang code sa iyong lisensya sa sasakyang iyong minamaneho.", "LTO Memorandum Circular on DL Codes")
        ))

        // Level 28: Vehicle Registration, Plates & Clean Air Act (R.A. 8749)
        list.add(createLevel(
            num = 28,
            stage = KnowledgeStage.TRAFFIC_LAWS_REGULATIONS,
            title = "Registration, Plates & Clean Air Act",
            titleFil = "Rehistro, Plaka at Clean Air Act (R.A. 8749)",
            obj = "Master annual motor vehicle registration rules, license plate mounting, and smoke belching standards under R.A. 8749.",
            objFil = "Alamin ang taunang rehistro, tamang pagkabit ng plaka, at patakaran laban sa smoke belching.",
            comp = "Advanced",
            xp = 160,
            q1 = q(2801, "How does a vehicle owner determine the exact monthly registration renewal schedule for their motor vehicle at the LTO?",
                listOf("By checking the last digit (month) and second-to-the-last digit (weekly schedule) of the vehicle license plate", "By the owner's birth month and day", "By the date the driver obtained their driver's license", "By local municipal fiesta dates"),
                0, "Paano nalalaman ng may-ari ng sasakyan ang buwan ng rehistro sa LTO?",
                listOf("Sa pamamagitan ng huling numero (buwan) at pangalawa sa huling numero (linggo) ng plaka", "Sa buwan ng kapanganakan ng may-ari", "Sa petsa ng pagkakuha ng lisensya", "Sa petsa ng piyesta ng bayan"),
                "The LTO plate renewal matrix assigns registration months by the final plate digit (e.g. 1 = Jan, 2 = Feb ... 0 = Oct).",
                "Ang huling numero ng plaka ang nagtatakda ng buwan ng rehistro sa LTO.",
                "Renew your registration early during your designated weekly window to avoid substantial late penalties.", "Magrehistro sa takdang linggo ng iyong plaka upang maiwasan ang multa.", "LTO Motor Vehicle Registration System"),
            q2 = q(2802, "Under Section 34 of R.A. 4136, where and how must official license plates be displayed on a motor vehicle?",
                listOf("One in front and one in the rear, firmly attached, unobstructed by covers, tinted plastics, or decorative frames", "Only inside the rear windshield resting on the parcel shelf", "Stored inside the glove compartment for safekeeping", "Mounted only on the driver's side door"),
                0, "Ayon sa R.A. 4136 Seksyon 34, paano dapat ikabit ang opisyal na plaka sa sasakyan?",
                listOf("Isa sa harap at isa sa likod, matibay na nakakabit, walang takip na tint, plastik, o harang", "Nakahiga lamang sa loob ng salamin sa likod", "Nakatago sa glove compartment", "Nakatakip sa pintuan ng tsuper"),
                "License plates must be clearly visible, illuminated at night, and free from any tinted or defacing accessories.",
                "Dapat malinaw na nababasa ang plaka sa harap at likod nang walang madilim na takip.",
                "Using unauthorized vanity plates or obscured plate covers carries severe fines and plate confiscation.", "Bawal magkabit ng mga palamuti o madilim na cover sa plaka.", "LTO Memorandum on Plate Attachments"),
            q3 = q(2803, "Under Republic Act No. 8749 (Philippine Clean Air Act of 1999), what violation is committed by operating a vehicle emitting excessive dark exhaust smoke?",
                listOf("Smoke Belching, which subjects the vehicle to roadside emission testing, apprehension, and fine", "Excessive engine compression breach", "Exhaust manifold noise violation", "Catalytic converter theft"),
                0, "Ayon sa R.A. 8749 (Clean Air Act), anong paglabag ang ginagawa ng sasakyang nagbubuga ng maitim na usok?",
                listOf("Smoke Belching, na may huli, emission test sa kalsada, at karampatang multa", "Sobrang kompresyon ng makina", "Maingay na tambutso", "Pagnanakaw ng catalytic converter"),
                "Smoke belching releases harmful particulate matter and toxic gases exceeding national environmental quality standards.",
                "Ang smoke belching ay nagpaparumi sa hangin at labag sa batas pangkalikasan.",
                "Regular engine tuning, clean air filters, and proper fuel injectors prevent smoke belching.", "Ang regular na change oil at tono ng makina ay pumipigil sa maitim na usok.", "R.A. 8749 Section 46")
        ))

        // Level 29: Right-of-Way at Uncontrolled Intersections & Rotondas
        list.add(createLevel(
            num = 29,
            stage = KnowledgeStage.TRAFFIC_LAWS_REGULATIONS,
            title = "Right-of-Way: Intersections & Rotondas",
            titleFil = "Karapatan sa Daan: Kanto at Rotonda",
            obj = "Master statutory right-of-way rules under Section 42 of R.A. 4136 for uncontrolled crossings and traffic circles.",
            objFil = "Alamin ang patakaran sa right-of-way sa kanto at rotonda ayon sa R.A. 4136 Seksyon 42.",
            comp = "Advanced",
            xp = 160,
            q1 = q(2901, "Under Section 42(a) of R.A. 4136, when two vehicles enter an uncontrolled intersection at approximately the same time, who has the right-of-way?",
                listOf("The driver of the vehicle on the right", "The driver of the larger and heavier vehicle", "The driver traveling at the higher speed", "The driver who sounds their horn first"),
                0, "Ayon sa R.A. 4136 Seksyon 42(a), kapag sabay na dumating sa kanto ang dalawang sasakyan, sino ang may karapatang mauna?",
                listOf("Ang tsuper ng sasakyan na nasa KANAN", "Ang mas malaki at mas mabigat na sasakyan", "Ang mas mabilis magpatakbo", "Ang unang bumusina nang malakas"),
                "The basic rule of R.A. 4136 mandates that the vehicle on your right has priority at uncontrolled intersections.",
                "Ang sasakyan sa iyong kanan ang may karapatang mauna sa kantong walang ilaw o pulis.",
                "Always yield to the vehicle on your right, but be prepared to stop if they fail to yield.", "Magparaya sa nasa iyong kanan, ngunit mag-ingat kung hindi siya huminto.", "R.A. 4136 Section 42(a)"),
            q2 = q(2902, "When a vehicle is already circulating inside a traffic circle (Rotonda) and another vehicle is approaching to enter, who has right-of-way?",
                listOf("The vehicle already circulating within the roundabout has right-of-way; entering traffic must yield", "The vehicle entering the roundabout has priority", "Vehicles must stop simultaneously and alternate by flashing headlights", "The vehicle exiting the roundabout must reverse"),
                0, "Kapag may sasakyang nasa loob na ng rotonda at may sasakyang papasok pa lamang, sino ang dapat mauna?",
                listOf("Ang sasakyang nasa LOOB na ng rotonda ang may karapatan; dapat magparaya ang papasok", "Ang papasok pa lamang sa rotonda ang mauuna", "Sabay silang hihinto at mag-iilaw", "Dapat umatras ang lalabas ng rotonda"),
                "Circulating traffic holds priority; entering vehicles must wait for a safe gap in the roundabout flow.",
                "Ang nasa loob na ng rotonda ang laging may karapatang mauna kaysa sa papasok pa lang.",
                "Look to your left for circulating traffic before entering any Philippine roundabout.", "Tumingin sa kaliwa bago pumasok sa rotonda upang makita ang mga umiikot na sasakyan.", "DPWH Design Manual for Rotondas"),
            q3 = q(2903, "What is the rule when a vehicle on a private driveway or alley enters a public through highway?",
                listOf("The driver entering from the private driveway must yield right-of-way to all vehicles approaching on the public highway", "The vehicle on the public highway must stop completely to let the driveway car exit", "The driveway car has right-of-way if it honks three times", "Both vehicles have equal priority to merge simultaneously"),
                0, "Ano ang patakaran kapag ang sasakyan ay lalabas mula sa garahe o pribadong daan papunta sa highway?",
                listOf("Ang lalabas mula sa pribadong daan ay dapat magparaya sa LAHAT ng sasakyan sa pampublikong highway", "Ang sasakyan sa highway ang dapat huminto para sa lalabas", "Mauuna ang lalabas kung bubusina ng tatlong beses", "Pantay ang karapatan nilang magsalpukan"),
                "R.A. 4136 Section 43 mandates that drivers emerging from private alleys or driveways yield to all highway traffic.",
                "Laging magbigay-daan sa mga sasakyan sa highway bago lumabas mula sa paradahan o garahe.",
                "Come to a complete stop on the driveway sidewalk apron before edging into the roadway.", "Huminto muna sa bungad ng garahe bago tuluyang sumampa sa kalsada.", "R.A. 4136 Section 43")
        ))

        // Level 30: Overtaking Regulations, Hills, Bridges & Blind Curves
        list.add(createLevel(
            num = 30,
            stage = KnowledgeStage.TRAFFIC_LAWS_REGULATIONS,
            title = "Overtaking: Hills, Bridges & Curves",
            titleFil = "Pag-overtake sa Tulay, Kurbada at Burol",
            obj = "Master statutory prohibitions on overtaking under Section 41 of R.A. 4136.",
            objFil = "Alamin ang mga lugar kung saan mahigpit na bawal mag-overtake ayon sa R.A. 4136 Seksyon 41.",
            comp = "Advanced",
            xp = 165,
            q1 = q(3001, "Under Section 41 of R.A. 4136, where is overtaking or passing another vehicle strictly prohibited by law?",
                listOf("On the crest of a grade (hill), upon a curve where clear view is obstructed, at railway crossings, and on bridges", "On straight four-lane divided national expressways", "When traveling below 40 km/h in dry weather", "During daytime hours on open paved highways"),
                0, "Ayon sa R.A. 4136 Seksyon 41, saan mahigpit na ipinagbabawal ang pag-overtake sa batas?",
                listOf("Sa tuktok ng burol, sa blind curve, sa riles ng tren, at sa ibabaw ng tulay", "Sa diretso at may apat na linyang expressway", "Kapag mabagal sa 40 km/h sa magandang panahon", "Sa araw sa mga sementadong highway"),
                "Section 41 strictly bans passing on hill crests, curves, railway grade crossings, bridges, and intersections.",
                "Bawal mag-overtake sa tulay, kurbada, burol, at tawiran ng riles dahil walang paningin sa salubong.",
                "Never initiate an overtake unless you can see clear, unoccupied road for the entire passing envelope.", "Huwag mag-overtake kung hindi mo tanaw ang buong kalsada sa unahan.", "R.A. 4136 Section 41"),
            q2 = q(3002, "When being overtaken or passed by another vehicle on the left, what is the legal duty of the driver being overtaken?",
                listOf("Give way to the passing vehicle and refrain from increasing vehicle speed until completely passed", "Accelerate immediately to race and prevent the other car from passing", "Veer sharply onto the center line to block the pass", "Activate hazard lights and slam on the emergency brakes"),
                0, "Kapag ikaw ay ino-overtake ng ibang sasakyan sa kaliwa, ano ang iyong legal na obligasyon?",
                listOf("Magparaya sa nag-o-overtake at HUWAG bibilisan ang takbo hanggang sa makalagpas na ito", "Bumilis upang makipagkarera at huwag magpalamang", "Pumunta sa gitna upang harangan siya", "Mag-hazard lights at magpreno nang bigla"),
                "Section 40 of R.A. 4136 forbids the vehicle being overtaken from increasing speed during the passing maneuver.",
                "Bawal bilisan ang takbo kapag may nag-o-overtake sa iyo; dapat magparaya para sa kaligtasan.",
                "Swallow your pride and let the passing car merge back safely ahead of you.", "Magparaya at huwag makipagmatigasan sa kalsada.", "R.A. 4136 Section 40"),
            q3 = q(3003, "When is passing or overtaking on the RIGHT side permitted under Philippine traffic law?",
                listOf("Only on roads with two or more clearly marked lanes in the same direction, or when the overtaken vehicle is making a lawful left turn", "Any time traffic is moving slowly on a national highway", "Whenever using the paved road shoulder to pass traffic", "On one-lane mountain bridges"),
                0, "Kailan lamang pinapayagan ang pag-overtake sa KANAN ayon sa batas trapiko?",
                listOf("Kapag may dalawa o higit pang linyang pareho ang direksyon, o kapag ang sinusundang sasakyan ay lumiliko pakaliwa", "Kahit kailan kapag mabagal ang usad sa highway", "Tuwing dumadaan sa shoulder ng kalsada", "Sa makitid na tulay sa bundok"),
                "Passing on the right is generally unlawful unless on multi-lane carriageways or passing an established left-turning vehicle.",
                "Bawal mag-overtake sa kanan maliban kung marami ang linya o kumakaliwa ang sasakyan sa unahan.",
                "Never use the unpaved emergency shoulder to undertake or pass traffic.", "Huwag dumaan sa bangketa o shoulder para mag-overtake.", "R.A. 4136 Section 39")
        ))

        // Build remaining stages 4 to 6
        list.addAll(KnowledgeLevelStage4to6.buildStages4to6())

        return list
    }
}
