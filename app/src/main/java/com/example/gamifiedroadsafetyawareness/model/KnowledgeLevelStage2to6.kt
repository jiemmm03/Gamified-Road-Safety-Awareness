package com.example.gamifiedroadsafetyawareness.model

/**
 * Stages 2 to 6 builder for the RoadSafe AI 60-Level Knowledge Database:
 * - Stage 2 (Levels 11–20): Philippine Road Signs and Traffic Signals
 * - Stage 3 (Levels 21–30): Traffic Laws and Road Regulations
 * - Stage 4 (Levels 31–40): Applied Driving Knowledge and Defensive Driving
 * - Stage 5 (Levels 41–50): Hazard Recognition and Risk Assessment
 * - Stage 6 (Levels 51–60): Advanced Critical Thinking and Driving Decision-Making
 */
object KnowledgeLevelStage2to6 {

    fun buildStages2to6(): List<KnowledgeLevel> {
        val list = mutableListOf<KnowledgeLevel>()

        // ═══════════════════════════════════════════════════════════════════════════
        // STAGE 2: PHILIPPINE ROAD SIGNS & TRAFFIC SIGNALS (Levels 11 to 20)
        // ═══════════════════════════════════════════════════════════════════════════

        // Level 11: Priority & Right-of-Way Signs (Stop, Yield)
        list.add(createLevel(
            num = 11,
            stage = KnowledgeStage.ROAD_SIGNS_SIGNALS,
            title = "Priority Signs: Stop & Yield",
            titleFil = "Mga Senyas sa Karapatan: Stop at Yield",
            obj = "Identify regulatory shapes and obligations of octagonal Stop and inverted triangular Yield signs.",
            objFil = "Alamin ang hugis at kahulugan ng Stop sign at Yield sign.",
            comp = "Intermediate",
            xp = 110,
            q1 = q(1101, "What shape is exclusively reserved for the regulatory 'STOP' sign in the Philippines?",
                listOf("An eight-sided regular octagon with a red background and white lettering", "A yellow diamond with a black border", "An equilateral triangle with point facing up", "A blue circular disc"),
                0, "Anong hugis ang eksklusibo para sa 'STOP' sign sa Pilipinas?",
                listOf("Walong-sulok na octagon na may pulang kulay at puting titik", "Dilaw na diamond na may itim na gilid", "Tatsulok na nakaturo paitaas", "Asul na bilog"),
                "The octagonal shape is globally unique to Stop signs so drivers recognize it even from the back.",
                "Ang octagon ay para lamang sa Stop sign upang makilala ito kahit mula sa likod.",
                "Stop completely at the line; a rolling stop is an illegal violation.", "Laging huminto nang buo at huwag mag-'rolling stop'.", "DPWH Road Signs Manual"),
            q2 = q(1102, "When facing an inverted triangular 'GIVE WAY' (Yield) sign, what does Philippine traffic law require?",
                listOf("Slow down and yield right-of-way to all vehicles and pedestrians on the priority road", "Maintain your speed and sound the horn to alert cross-traffic", "Stop completely only if an enforcement officer is stationed there", "Accelerate rapidly to enter the main road before oncoming traffic arrives"),
                0, "Ano ang ibig sabihin ng baligtad na tatsulok na 'GIVE WAY' (Yield) sign?",
                listOf("Magbawas ng bilis at magbigay-daan sa lahat ng sasakyan at tao sa pangunahing kalsada", "Panatilihin ang bilis at bumusina", "Huminto lamang kung may pulis", "Pabilisin ang takbo upang maunang pumasok sa kalsada"),
                "Yielding requires giving priority to vehicles on the through street and stopping if necessary.",
                "Ang Yield sign ay nag-aatas na magparaya sa mga sasakyan sa pangunahing kalsada.",
                "Never force your entry into an intersection guarded by a Give Way sign.", "Huwag kailanman sumingit sa kalsadang may Give Way sign.", "DPWH Signs Manual Section 3.1"),
            q3 = q(1103, "What is the difference in driver obligation between a STOP sign and a GIVE WAY sign?",
                listOf("A STOP sign mandates a 100% complete cessation of movement, whereas GIVE WAY permits proceeding without stopping if clear", "Both require continuous acceleration", "A STOP sign is optional on weekends, while GIVE WAY is permanent", "GIVE WAY applies only to large delivery trucks"),
                0, "Ano ang pagkakaiba ng STOP sign at GIVE WAY sign sa obligasyon ng tsuper?",
                listOf("Ang STOP sign ay nag-aatas ng ganap na paghinto, samantalang ang GIVE WAY ay puwedeng umusad kung walang dumarating", "Pareho silang nag-aatas ng pagbilis", "Opsyonal ang STOP sign kapag Sabado at Linggo", "Ang GIVE WAY ay para lamang sa malalaking truck"),
                "A Stop sign requires wheels to completely stop moving before the white line under all circumstances.",
                "Sa Stop sign, dapat huminto nang buo ang gulong bago ang puting linya.",
                "Check left, right, and left again before proceeding from a complete stop.", "Tumingin sa kaliwa, kanan, at kaliwa muli bago umusad mula sa paghinto.", "LTO Driver's Manual Vol 1")
        ))

        // Level 12: Prohibitory & Restriction Signs
        list.add(createLevel(
            num = 12,
            stage = KnowledgeStage.ROAD_SIGNS_SIGNALS,
            title = "Prohibitory & Restriction Signs",
            titleFil = "Mga Senyas ng Pagbabawal at Limitasyon",
            obj = "Decode circular regulatory signs with red borders indicating prohibitions under DPWH standards.",
            objFil = "Matutunan ang mga bilog na senyas na may pulang gilid na nagbabawal ng kilos.",
            comp = "Intermediate",
            xp = 115,
            q1 = q(1201, "What does a circular white sign with a red border and a diagonal red slash across a right-turning arrow mean?",
                listOf("No Right Turn permitted at this intersection", "Right turn is mandatory for all vehicles", "Right turn allowed only for public utility jeepneys", "Curve to the right ahead"),
                0, "Ano ang ibig sabihin ng bilog na karatula na may pulang kurus sa palasong pakanan?",
                listOf("Bawal Kumaliwa o Lumiko Pakanan sa interseksyong ito", "Kailangang lumiko pakanan ang lahat", "Pakanan lamang para sa mga pampasaherong jeep", "Panganib na kurbada pakanan sa unahan"),
                "A red circle with a slash is a strict regulatory prohibition sign forbidding the depicted movement.",
                "Ang pulang bilog na may slash ay mahigpit na nagbabawal sa iginuhit na direksyon.",
                "Obey turn prohibitions even when no oncoming vehicles are visible.", "Sundin ang bawal lumiko kahit walang ibang sasakyan sa daan.", "DPWH Manual Section 3.2"),
            q2 = q(1202, "What is indicated by a red circle displaying '50' with the letters 'MAX' in black?",
                listOf("Maximum legal speed limit of 50 km/h on that roadway segment", "Minimum speed limit of 50 km/h on all lanes", "Distance of 50 kilometers to the next provincial toll plaza", "Maximum vehicle weight capacity of 50 metric tons"),
                0, "Ano ang ibig sabihin ng pulang bilog na may nakasulat na '50 MAX'?",
                listOf("Pinakamataas na legal na bilis na 50 km/h sa bahaging iyon ng kalsada", "Pinakamababang bilis na 50 km/h", "Layo na 50 kilometro papuntang tollgate", "Timbang ng kargada na 50 tonelada"),
                "Speed limit signs set the maximum lawful speed under ideal dry conditions.",
                "Ang speed limit sign ang nagtatakda ng pinakamataas na pinahihintulutang bilis.",
                "Adverse weather requires driving significantly below posted maximum speed limits.", "Sa masamang panahon, dapat magpatakbo nang mas mabagal kaysa sa nakapaskil na limitasyon.", "R.A. 4136 Section 35"),
            q3 = q(1203, "What does a solid red circle with a horizontal white bar across the center represent?",
                listOf("NO ENTRY for all vehicular traffic", "Mandatory entry for emergency vehicles only", "Dead end ahead with turnaround bay", "Railway crossing without gates"),
                0, "Ano ang ibig sabihin ng pulang bilog na may puting pahigang bar sa gitna?",
                listOf("BAWAL PUMASOK (No Entry) sa lahat ng sasakyan", "Daanan lamang ng ambulansya at bumbero", "Bara sa unahan na may ikutan", "Riles ng tren na walang harang"),
                "The classic No Entry sign prohibits traffic from entering the roadway from that direction.",
                "Ang No Entry sign ay nagbabawal sa pagpasok ng anumang sasakyan mula sa direksyong iyon.",
                "Entering a No Entry roadway is driving against traffic (counter-flowing) and carries severe penalties.", "Ang pagpasok sa No Entry ay counter-flow at may mabigat na kaparusahan.", "DPWH Signs Manual")
        ))

        // Level 13: Mandatory Directional Signs
        list.add(createLevel(
            num = 13,
            stage = KnowledgeStage.ROAD_SIGNS_SIGNALS,
            title = "Mandatory Directional Signs",
            titleFil = "Mga Senyas na Nag-uutos ng Direksyon",
            obj = "Recognize circular blue or rectangular regulatory signs commanding positive driving actions.",
            objFil = "Alamin ang mga asul o puting senyas na nag-uutos ng tamang direksyon sa daan.",
            comp = "Intermediate",
            xp = 115,
            q1 = q(1301, "What does a circular blue sign containing a straight white arrow pointing upwards signify?",
                listOf("Mandatory Straight Ahead: vehicles must proceed straight and are prohibited from turning", "Elevated highway bridge ahead", "One-way street ending in 100 meters", "Uphill grade requiring low gear"),
                0, "Ano ang kahulugan ng asul na bilog na may puting palaso na nakaturo paitaas?",
                listOf("Dapat Dumiretso Lamang: bawal lumiko pakaliwa o pakanan", "Mataas na tulay sa unahan", "Magtatapos ang one-way sa 100 metro", "Matarik na paakyat na kalsada"),
                "Circular blue signs are mandatory signs; drivers must follow the designated directional path.",
                "Ang mga asul na bilog ay mandatory signs na nag-uutos kung saan lamang dapat dumaan ang sasakyan.",
                "Align your vehicle in the correct lane before reaching mandatory directional zones.", "Pumunta sa tamang linya bago sumapit sa mga kantong may mandatory sign.", "DPWH Signs Manual"),
            q2 = q(1302, "What does a regulatory rectangular sign reading 'KEEP RIGHT' with a diagonal downward arrow instruct?",
                listOf("Drivers must pass to the right of an approaching traffic island, median, or obstruction", "Vehicles must immediately pull over onto the grass shoulder", "Only right turns are permitted at the next junction", "Right lane is exclusive to slow-moving animal-drawn carts"),
                0, "Ano ang ibig sabihin ng karatulang 'KEEP RIGHT' na may palasong nakaturo pakanan sa ibaba?",
                listOf("Dapat dumaan ang sasakyan sa kanan ng isla, median, o harang sa kalsada", "Tumabi agad sa damuhan", "Kanan lamang ang puwedeng likuan sa susunod na kanto", "Para lamang sa kalesa ang kanang linya"),
                "Keep Right signs prevent head-on collisions with medians, dividing barriers, or road work.",
                "Ang Keep Right sign ay nag-uutos na lumihis pakanan upang huwag bumangga sa isla ng kalsada.",
                "Observe median dividers early, especially at night or in poorly lit intersections.", "Bantayan ang mga isla ng kalsada lalo na kapag madilim ang paligid.", "LTO Frontline Driver's Manual Vol 1"),
            q3 = q(1303, "What does a sign reading 'ONE WAY' with an arrow pointing to the left mean?",
                listOf("Traffic flows only to the left; turning right into this road constitutes counter-flowing", "All lanes will merge into the left lane in 50 meters", "The street is open to two-way traffic after 8:00 PM", "Pedestrians walk exclusively on the left side"),
                0, "Ano ang ibig sabihin ng 'ONE WAY' sign na may palasong nakaturo pakaliwa?",
                listOf("Pakaliwa lamang ang daloy ng trapiko; bawal pumasok mula sa kanan dahil ito ay counter-flow", "Magsasanib ang mga linya sa kaliwa sa 50 metro", "Bukas sa salubungan ang kalsada paglampas ng alas-otso ng gabi", "Sa kaliwa lamang naglalakad ang mga tao"),
                "One-way signs define unidirectional traffic; driving the opposite way is illegal and dangerous.",
                "Isang direksyon lamang ang daloy ng sasakyan ayon sa itinuturo ng palaso.",
                "Check for One Way signs before initiating turns into unfamiliar municipal streets.", "Laging tiyakin kung One Way ang kalyeng lilikuan sa di-pamilyar na bayan.", "R.A. 4136 Section 52")
        ))

        // Level 14: Warning Signs: Alignment & Curves
        list.add(createLevel(
            num = 14,
            stage = KnowledgeStage.ROAD_SIGNS_SIGNALS,
            title = "Warning Signs: Curves & Alignment",
            titleFil = "Mga Senyas ng Babala: Kurbada at Daan",
            obj = "Interpret triangular and diamond warning signs warning of sharp bends, hairpin curves, and winding roads.",
            objFil = "Maunawaan ang mga tatsulok na babala sa matatarik at paliku-likong kurbada.",
            comp = "Intermediate",
            xp = 120,
            q1 = q(1401, "What does a triangular warning sign with a red border showing a sharp 90-degree bent arrow signify?",
                listOf("Sharp Sharp Bend ahead requiring substantial speed reduction before entry", "Gentle curve that can be taken at full expressway speed", "U-turn slot ahead with traffic lights", "Right-angle parking zone ahead"),
                0, "Ano ang ibig sabihin ng tatsulok na may pulang gilid na may baluktot na palaso?",
                listOf("Matarik na Kurbada sa unahan na nangangailangan ng maagang pagbagal bago pumasok", "Banayad na kurbada na puwedeng mabilis", "U-turn slot na may ilaw trapiko", "Paradahan sa kanto"),
                "Sharp bend warning signs alert drivers that centrifugal force will act strongly on the vehicle.",
                "Nagbababala ito na malakas ang puwersang hihila sa sasakyan palabas ng kurbada.",
                "Brake before entering the curve, not while in the middle of steering through it.", "Magpreno bago pumasok sa kurbada, hindi habang kumakabig sa loob nito.", "DPWH Warning Signs Standards"),
            q2 = q(1402, "What does a warning sign showing a 180-degree curved arrow pointing back down represent?",
                listOf("Hairpin Curve (Winding Curve reversing direction by nearly 180 degrees)", "Dead end street with no exit", "Circular roundabout ahead", "Mandatory turnaround slot for commercial trucks"),
                0, "Ano ang ibig sabihin ng babalang may palasong bumabalik nang halos 180 digri?",
                listOf("Hairpin Curve (Napakatarik na palikong kurbada pabalik sa kabilang direksyon)", "Kalyeng walang labasan", "Rotonda sa unahan", "Ikutan lamang ng malalaking truck"),
                "Hairpin curves require very low speeds (often 20–30 km/h) to prevent rollover or crossing the centerline.",
                "Ang Hairpin Curve ay nangangailangan ng napakababang bilis upang maiwasan ang pagtapon sa bangin o salubong.",
                "Stay entirely within your lane; cutting the inside corner risks a blind head-on collision.", "Manatili sa sariling linya at huwag sumakop sa salubong sa kurbada.", "DPWH Manual Section 4.2"),
            q3 = q(1403, "What does a sign showing a continuous snake-like zigzag arrow indicate?",
                listOf("Winding Road: a series of three or more successive curves ahead", "Slippery wet asphalt caused by oil spillage", "Rumble strips installed on the pavement", "A pedestrian detour path"),
                0, "Ano ang ibig sabihin ng karatulang may zigzag na palaso na parang ahas?",
                listOf("Paliku-likong Kalsada: sunod-sunod na tatlo o higit pang kurbada sa unahan", "Madulas na kalsada dahil sa langis", "Rumble strips sa semento", "Daanan ng naglalakad"),
                "Winding road signs alert drivers to multiple upcoming direction shifts requiring steady speed.",
                "Nagbababala ito na magkakasunod ang mga kurbada sa darating na daan.",
                "Shift to a lower gear on downhill winding mountain passes to engage engine braking.", "Mag-kambiyo sa mababang gear sa paliku-likong kalsada sa bundok.", "LTO Driver's Manual Vol 1")
        ))

        // Level 15: Warning Signs: Intersections & Narrowing
        list.add(createLevel(
            num = 15,
            stage = KnowledgeStage.ROAD_SIGNS_SIGNALS,
            title = "Warning Signs: Junctions & Narrowing",
            titleFil = "Mga Babala sa Kanto at Pagsikip ng Daan",
            obj = "Identify warnings for cross junctions, T-intersections, roundabouts, and lane convergence.",
            objFil = "Alamin ang mga babala sa kanto, T-junction, rotonda, at pagsikip ng kalsada.",
            comp = "Intermediate",
            xp = 120,
            q1 = q(1501, "What does a triangular warning sign with a black '+' symbol in the center indicate?",
                listOf("Four-way Crossroads intersection ahead where cross-traffic may enter or cross your path", "A red cross emergency hospital ahead", "A cemetery or memorial zone", "A road closed ahead for religious parade"),
                0, "Ano ang ibig sabihin ng tatsulok na babala na may itim na '+' sa gitna?",
                listOf("Krus na Daan (Crossroads) sa unahan kung saan may sasalubong o tatawid na sasakyan", "Ospital sa unahan", "Sementeryo sa tabi ng kalsada", "Saradong kalsada dahil sa parada"),
                "Crossroads warning signs alert motorists that cross-traffic may pull out from blind side streets.",
                "Nagbababala ito ng kantong may mga sasakyang maaaring tumawid mula sa kaliwa o kanan.",
                "Cover your brake pedal and scan both left and right approaches as you near the crossroads.", "Ihanda ang paa sa preno at lumingon sa magkabilang kanto.", "DPWH Signs Manual Section 4.3"),
            q2 = q(1502, "What does a sign showing one side of the road tapering inward toward the center indicate?",
                listOf("Road Narrows ahead on the tapered side; merge smoothly into the through lane", "Road widening to four lanes ahead", "Exit ramp leading to municipal parking", "Designated emergency stopping shoulder ahead"),
                0, "Ano ang ibig sabihin ng babala kung saan ang isang gilid ng linya ay sumisikip papasok?",
                listOf("Pagsikip ng Kalsada sa bahaging iyon; magsanib nang maayos sa bukas na linya", "Lalawak ang kalsada sa apat na linya", "Labasan papuntang paradahan", "Ligtas na paradahan sa emergency"),
                "Road narrows signs warn of disappearing lanes, requiring zipper merging and lane discipline.",
                "Nagbababala ito na mawawala ang isang linya kaya kailangang magparaya sa pagsasanib ng takbo.",
                "Do not accelerate to cut off vehicles already established in the continuous lane.", "Huwag makipag-unahan sa sasakyang dati nang nasa bukas na linya.", "DPWH Pavement Design Guidelines"),
            q3 = q(1503, "What does a triangular warning sign featuring three arrows arranged in a clockwise circle signify?",
                listOf("Roundabout (Rotonda) ahead; prepare to yield to circulating traffic on your left", "Tire recycling center ahead", "Underground vehicular tunnel ahead", "Mandatory continuous horn sounding zone"),
                0, "Ano ang kahulugan ng tatsulok na may tatlong palaso na paikot sa direksyong pakanan?",
                listOf("Rotonda (Roundabout) sa unahan; maghandang magbigay-daan sa mga sasakyang nasa loob na nito", "Pagawaan ng gulong", "Lagusan sa ilalim ng lupa", "Lugar na dapat bumusina"),
                "Roundabout warning signs inform motorists to slow down and prepare to yield to vehicles already in the circle.",
                "Nagbibigay-hudyat ito na pumasok nang may pag-iingat at magbigay sa mga umiikot na sa rotonda.",
                "In Philippine roundabouts, vehicles already circulating have statutory priority over entering vehicles.", "Ang mga sasakyang nasa loob na ng rotonda ang may karapatang mauna kaysa sa papasok pa lamang.", "DPWH Manual Section 4.5")
        ))

        // Level 16: Informative & Guide Signs
        list.add(createLevel(
            num = 16,
            stage = KnowledgeStage.ROAD_SIGNS_SIGNALS,
            title = "Informative & Guide Signs",
            titleFil = "Mga Karatulang Nagbibigay-Kaalaman at Gabay",
            obj = "Read green, blue, and brown informative signs, exit markers, and kilometer post navigation.",
            objFil = "Matutunan ang mga berdeng karatula sa expressway, exit signs, at kilometer posts.",
            comp = "Intermediate",
            xp = 125,
            q1 = q(1601, "What do large green rectangular guide signs along Philippine highways and expressways provide?",
                listOf("Directional, destination, and distance guidance to cities, exits, and major interchanges", "Mandatory speed prohibitions with automatic camera fines", "Temporary construction zone speed penalties", "Tourist scenic viewpoint reservations"),
                0, "Ano ang ibinibigay na impormasyon ng malalaking berdeng karatula sa highway?",
                listOf("Gabay sa direksyon, destinasyon, at distansya papunta sa mga lungsod at exit", "Mga bawal na bilis na may awtomatikong multa", "Babala sa ginagawang kalsada", "Pasyalan para sa turista"),
                "Green guide signs assist drivers in strategic navigation, lane choices, and route selection well in advance.",
                "Ang mga berdeng karatula ay gabay sa tamang lilikuan patungo sa iba't ibang bayan.",
                "Change into the proper exit lane several kilometers before your targeted expressway interchange.", "Lumipat sa tamang linya ilang kilometro bago ang iyong exit ramp.", "DPWH Guidelines for Guide Signs"),
            q2 = q(1602, "In the Philippines, what is the significance of the national 'Kilometer Zero' (KM 0) marker?",
                listOf("It is the benchmark reference point in Luneta (Rizal Park), Manila, from which all highway distances on Luzon are measured", "The point where vehicle speed limits drop to zero kilometers per hour", "The geographic center of the entire Philippine archipelago", "The location of the central national Land Transportation Office headquarters"),
                0, "Ano ang kahalagahan ng 'Kilometer Zero' (KM 0) marker sa Luneta, Maynila?",
                listOf("Ito ang batayan kung saan sinusukat ang distansya ng lahat ng kalsada sa Luzon", "Lugar kung saan dapat huminto ang takbo sa zero km/h", "Eksaktong gitna ng kapuluan ng Pilipinas", "Kinalalagyan ng punong tanggapan ng LTO"),
                "Kilometer posts along national highways show the exact distance in kilometers from Kilometer Zero in Manila (or provincial capitals).",
                "Ang mga kilometer post sa tabi ng highway ay nagpapakita ng layo mula sa Kilometer Zero.",
                "Kilometer posts are invaluable for reporting exact emergency locations to rescue teams.", "Gamitin ang numero sa kilometer post upang sabihin ang eksaktong lokasyon sa rescue.", "DPWH National Road Atlas"),
            q3 = q(1603, "What does a blue rectangular sign displaying a white 'H' symbol indicate?",
                listOf("Hospital or medical emergency facility nearby", "Helicopter landing pad alongside the road", "High-speed expressway entry gate", "Hotel and accommodation lodge"),
                0, "Ano ang ibig sabihin ng asul na karatula na may puting letrang 'H'?",
                listOf("Ospital o pagamutan na malapit sa kalsada", "Lapagan ng helicopter sa tabi ng daan", "Pasukan ng mabilis na expressway", "Otél o tuluyan"),
                "A blue 'H' sign designates hospital facilities where drivers must minimize horn noise and yield to ambulances.",
                "Ang letrang 'H' ay nagpapakita na may ospital sa paligid at dapat iwasan ang pagbusina.",
                "Drive quietly and be prepared for exiting ambulances near hospital zones.", "Magpatakbo nang tahimik at mag-ingat sa mga lumalabas na ambulansya.", "DPWH Service Signs Standards")
        ))

        // Level 17: Pavement Markings: Solid vs Broken Lines
        list.add(createLevel(
            num = 17,
            stage = KnowledgeStage.ROAD_SIGNS_SIGNALS,
            title = "Pavement Markings: Solid & Broken Lines",
            titleFil = "Marka sa Kalsada: Putol-putol at Buong Linya",
            obj = "Master the legal rules of single solid white, broken white, and broken yellow longitudinal lines.",
            objFil = "Alamin ang patakaran sa putol-putol at buong linyang puti at dilaw sa kalsada.",
            comp = "Intermediate",
            xp = 125,
            q1 = q(1701, "What does a single broken (dashed) white line separating lanes traveling in the same direction permit?",
                listOf("Lane changing and overtaking are allowed when conditions are safe and clear", "Vehicles must straddle the line to maintain equal lane spacing", "The road is converted to a two-way traffic zone", "Stopping and parking directly on the dashes are permitted"),
                0, "Ano ang pinahihintulutan ng putol-putol na puting linya sa parehong direksyon ng kalsada?",
                listOf("Maaaring lumipat ng linya o mag-overtake kapag ligtas at walang sagabal", "Dapat yapakan ng gulong ang linya upang maging pantay", "Naging salubungan ang kalsada", "Puwede pumarada sa ibabaw ng linya"),
                "Broken lines permit lane changes when clear; drivers must always signal and check mirrors first.",
                "Ang putol-putol na linya ay nagpapahintulot ng paglipat ng linya kapag ligtas ang daan.",
                "Never weave between broken lines without signaling.", "Huwag palipat-lipat ng linya nang walang senyas.", "DPWH Pavement Markings Manual Section 2.1"),
            q2 = q(1702, "What does a single solid white line separating lanes traveling in the same direction indicate?",
                listOf("Discourages or prohibits lane changing; drivers should remain in their designated lane", "The lane is reserved exclusively for high-speed overtaking", "Vehicles may change lanes freely at any time", "Pedestrians have right-of-way to walk along the center line"),
                0, "Ano ang ibig sabihin ng buong puting linya sa pagitan ng mga linyang pareho ang direksyon?",
                listOf("Ipinagbabawal o hindi hinihikayat ang paglipat ng linya; manatili sa sariling linya", "Para lamang sa matulin na pag-overtake ang linya", "Malaya ang pagpalit-palit ng linya anumang oras", "Daanan ng mga naglalakad ang gitna"),
                "Solid lines indicate hazardous transition zones such as tunnel approaches or intersection approaches where lane changing is unsafe.",
                "Ang buong linya ay nagbabawal lumipat dahil mapanganib ang kanto o tulay sa unahan.",
                "Pick your lane early before reaching solid white line approaches to traffic lights.", "Pumili ng linya bago pa umabot sa buong puting linya sa kanto.", "LTO Driver's Manual Vol 1"),
            q3 = q(1703, "What does a broken yellow center line on a two-lane undivided highway signify?",
                listOf("Separates opposing traffic lanes; overtaking is permitted across the line if the oncoming lane is clear", "Indicates a one-way street with fast and slow lanes", "Prohibits all overtaking under penalty of license confiscation", "Designates an exclusive bicycle and motorcycle lane"),
                0, "Ano ang ibig sabihin ng putol-putol na dilaw na linya sa gitna ng dalawahang kalsada?",
                listOf("Naghahati sa magkasalubong na trapiko; pinapayagan ang pag-overtake kung malinis ang salubong", "One-way na kalsada na may mabilis at mabagal na linya", "Mahigpit na bawal mag-overtake", "Linya para sa biseklita at motor lamang"),
                "Yellow center lines separate opposing directions; dashes mean overtaking is permissible when oncoming traffic is clear.",
                "Dilaw ang kulay kapag salubungan; putol-putol ito kapag puwedeng mag-overtake nang may pag-iingat.",
                "Ensure you have a massive clear visual distance before overtaking into the oncoming yellow lane.", "Tiyaking napakalayo pa ng kasalubong bago sumakop sa kabilang linya.", "DPWH Manual Section 2.3")
        ))

        // Level 18: Pavement Markings: Double Yellow & Rumble Strips
        list.add(createLevel(
            num = 18,
            stage = KnowledgeStage.ROAD_SIGNS_SIGNALS,
            title = "Double Yellow Lines & Rumble Strips",
            titleFil = "Kambal na Dilaw na Linya at Rumble Strips",
            obj = "Understand absolute prohibitions of double solid yellow lines and tactical uses of rumble strips.",
            objFil = "Alamin ang mahigpit na pagbabawal sa dobleng dilaw na linya at gamit ng rumble strips.",
            comp = "Intermediate",
            xp = 130,
            q1 = q(1801, "What does a DOUBLE SOLID YELLOW LINE painted along the center of the road strictly mean?",
                listOf("ABSOLUTELY NO OVERTAKING from either direction; vehicles must never cross this line", "Overtaking is allowed if the vehicle ahead travels below 30 km/h", "Vehicles may use the center for continuous driving during traffic jams", "Left turns are mandatory at all breaks in the pavement"),
                0, "Ano ang mahigpit na kahulugan ng DOBLE O KAMBAL NA BUONG DILAW NA LINYA sa gitna ng daan?",
                listOf("MAHIGPIT NA BAWAL MAG-OVERTAKE mula sa magkabilang direksyon; bawal tumawid sa linyang ito", "Puwede mag-overtake kung mabagal sa 30 km/h ang sinusundan", "Puwede daanan ang gitna kapag matindi ang trapiko", "Kailangang lumiko pakaliwa"),
                "Double solid yellow lines are painted on blind curves, hill crests, and crash-prone corridors where crossing is lethal.",
                "Inilalagay ang kambal na dilaw sa mga blind curve at tulay kung saan nakamamatay ang sumalubong.",
                "Never cross double solid yellow lines for any passing maneuver.", "Huwag kailanman lumampas sa dobleng dilaw na linya para mag-overtake.", "R.A. 4136 Section 41"),
            q2 = q(1802, "If a road center line consists of a SOLID YELLOW LINE beside a BROKEN YELLOW LINE, who is allowed to overtake?",
                listOf("Only traffic traveling on the side of the broken line may overtake when safe; traffic on the solid line side is strictly prohibited", "Traffic on the solid line side has priority to overtake", "Neither side may overtake under any condition", "Both directions may overtake simultaneously"),
                0, "Kung ang linya sa gitna ay may BUONG DILAW sa isang tabi at PUTOL-PUTOL sa kabilang tabi, sino ang puwedeng mag-overtake?",
                listOf("Ang mga sasakyan lamang sa tabi ng PUTOL-PUTOL na linya ang puwedeng mag-overtake; bawal sa tabi ng buong linya", "Ang nasa tabi ng buong linya ang puwedeng mag-overtake", "Bawal mag-overtake ang magkabilang panig", "Puwede magsabay mag-overtake ang dalawang panig"),
                "The line closest to your vehicle dictates your rule: broken means passing permitted, solid means forbidden.",
                "Kung ang katabi mong linya ay putol-putol, puwede kang mag-overtake; kung buo, bawal.",
                "If approaching a blind curve, the broken line will transition to a solid line—abort passes early.", "Bumalik agad sa linya kapag nagiging buo na ang putol-putol na linya.", "DPWH Pavement Standards"),
            q3 = q(1803, "What is the purpose of raised transverse pavement ridges known as 'Rumble Strips'?",
                listOf("To generate audible vibration alerting inattentive drivers to slow down before hazardous curves or toll plazas", "To clean mud and gravel from vehicle tire treads", "To serve as speed measurement tracks for traffic police radar", "To indicate designated pedestrian parking spaces"),
                0, "Ano ang layunin ng mga alon-alon o magaspang na guhit sa kalsada na tinatawag na 'Rumble Strips'?",
                listOf("Lumikha ng tunog at nginig upang gisingin at pabagalin ang tsuper bago ang mapanganib na kurbada o tollgate", "Maglinis ng putik sa gulong", "Sukatin ang bilis ng sasakyan para sa radar ng pulis", "Maging paradahan ng mga naglalakad"),
                "Rumble strips provide tactile and auditory feedback to snap drowsy or distracted drivers back to alertness.",
                "Ang panginginig at ugong ng rumble strips ay nagbibigay-babala sa tsuper na magbawas ng bilis.",
                "When you feel rumble strips, immediately ease off the throttle and check for hazards ahead.", "Kapag naramdaman ang rumble strips, magbawas agad ng bilis at magmasid sa unahan.", "DPWH Highway Safety Guidelines")
        ))

        // Level 19: Traffic Light Signals & Blinking Lights
        list.add(createLevel(
            num = 19,
            stage = KnowledgeStage.ROAD_SIGNS_SIGNALS,
            title = "Traffic Lights & Blinking Signals",
            titleFil = "Mga Ilaw Trapiko at Kumikislap na Senyas",
            obj = "Decode standard 3-lens traffic signals, green turn arrows, and flashing red/yellow protocols.",
            objFil = "Matutunan ang kahulugan ng mga ilaw trapiko at kumikislap na pulang/dilaw na ilaw.",
            comp = "Intermediate",
            xp = 130,
            q1 = q(1901, "What does a FLASHING RED traffic light at an intersection command a driver to do?",
                listOf("Come to a complete stop before the stop line, yield to all cross-traffic and pedestrians, then proceed when safe (acts as a Stop sign)", "Maintain continuous high speed because the light is broken", "Slow down slightly without stopping and proceed immediately", "Turn around and find an alternative detour route"),
                0, "Ano ang dapat gawin ng tsuper kapag nakatagpo ng KUMIKISLAP NA PULANG ILAW (Flashing Red)?",
                listOf("Ganap na huminto bago ang stop line, magbigay-daan sa mga tumatawid at sasakyan, saka umusad kapag ligtas (katulad ng Stop sign)", "Magpatuloy nang mabilis dahil sira ang ilaw", "Bumagal nang kaunti nang hindi humihinto", "Bumalik at maghanap ng ibang daan"),
                "Flashing Red operates exactly like an octagonal Stop sign: full stop required, proceed only when clear.",
                "Ang kumikislap na pulang ilaw ay itinuturing na Stop sign: kailangang huminto nang buo bago tumawid.",
                "Never roll through a flashing red light without stopping first.", "Huwag tumagos sa flashing red nang hindi humihinto nang ganap.", "DPWH Traffic Signal Guidelines Section 5"),
            q2 = q(1902, "What does a FLASHING YELLOW traffic light at an intersection instruct motorists to do?",
                listOf("Proceed with caution through the intersection, slowing down and scanning for potential hazards", "Stop completely and wait until the light turns solid green", "Accelerate rapidly to clear the crossing before the light turns red", "Pull over onto the sidewalk and shut down the engine"),
                0, "Ano ang ibig sabihin ng KUMIKISLAP NA DILAW NA ILAW (Flashing Yellow)?",
                listOf("Magpatuloy nang may pag-iingat sa interseksyon, magbawas ng bilis at magmasid sa paligid", "Ganap na huminto at maghintay hanggang maging berde", "Bumilis upang makatawid agad bago maging pula", "Pumara sa bangketa at patayin ang makina"),
                "Flashing Yellow warns of potential conflicting movements; drivers may proceed without stopping if clear.",
                "Ang flashing yellow ay hudyat ng pag-iingat at pagbagal, ngunit hindi kailangang huminto kung walang sagabal.",
                "Look both ways at flashing yellow intersections even if you have clear vision.", "Lumingon sa magkabilang kanto kahit naka-flashing yellow ang ilaw.", "LTO Frontline Driver's Manual Vol 1"),
            q3 = q(1903, "What does a SOLID GREEN ARROW illuminated simultaneously with a SOLID RED BALL mean?",
                listOf("Protected turn: vehicles may safely make the turn indicated by the arrow; through traffic must remain stopped", "All vehicles in all lanes must come to a complete halt", "The traffic light computer has malfunctioned and must be ignored", "Pedestrians are granted exclusive crossing across that lane"),
                0, "Ano ang ibig sabihin kapag may BERDENG PALASO habang may kasabay na PULANG BILOG na ilaw?",
                listOf("Protected Turn: puwedeng lumiko ang sasakyan ayon sa palaso; ang mga didiretso ay dapat manatiling nakahinto", "Lahat ng sasakyan sa lahat ng linya ay dapat huminto", "Sira ang computer ng traffic light", "Para sa mga naglalakad lamang ang kalsada"),
                "A green arrow grants a protected turn where oncoming traffic is held by a red signal.",
                "Ang berdeng palaso ay nagpapahintulot ng ligtas na pagliko dahil nakapula ang kasalubong.",
                "Turn only from the lane designated for that arrow.", "Lumiko lamang mula sa linyang nakalaan para sa palasong iyon.", "DPWH Signal Standards")
        ))

        // Level 20: Traffic Enforcer Hand Signals & Command Hierarchy
        list.add(createLevel(
            num = 20,
            stage = KnowledgeStage.ROAD_SIGNS_SIGNALS,
            title = "Enforcer Hand Signals & Hierarchy",
            titleFil = "Senyas ng Kamay ng Enforcer at Hirarkiya",
            obj = "Master the legal hierarchy between traffic police hand signals, electronic lights, road signs, and pavement markings.",
            objFil = "Alamin ang hirarkiya: pulis o enforcer, ilaw trapiko, karatula, at marka sa kalsada.",
            comp = "Intermediate",
            xp = 135,
            q1 = q(2001, "In the legal hierarchy of traffic control, whose commands supersede all electronic traffic lights and painted signs?",
                listOf("A uniformed police officer or designated traffic enforcer actively directing traffic", "The electronic computerized traffic light system", "The painted double solid yellow line on the asphalt", "The driver of the largest commercial truck"),
                0, "Sa batas trapiko, aling utos o hudyat ang nangingibabaw sa lahat ng ilaw at karatula?",
                listOf("Ang senyas ng nakaunipormeng pulis o traffic enforcer na nagpapadaloy ng trapiko", "Ang electronic na ilaw trapiko", "Ang nakapintang linyang dilaw sa kalsada", "Ang tsuper ng pinakamalaking truck"),
                "A human traffic officer's hand directions override automated lights, signs, and pavement rules during emergencies or gridlock.",
                "Nangingibabaw ang senyas ng tao o pulis sa ibabaw ng ilaw trapiko kapag may aberya.",
                "Always obey enforcer hand signals even if the automated traffic signal shows red or green.", "Sundin ang pulis kahit salungat ang sinasabi ng ilaw sa poste.", "R.A. 4136 Section 53"),
            q2 = q(2002, "When a traffic enforcer stands facing your vehicle with their palm raised flat outward toward you, what does this signal mean?",
                listOf("STOP completely and remain stationary", "Proceed forward through the intersection", "Turn right immediately onto the sidewalk", "Accelerate to clear the crossing"),
                0, "Kapag nakaharap ang traffic enforcer sa iyo habang nakabuka at nakataas ang palad sa iyong direksyon, ano ang ibig sabihin nito?",
                listOf("HUMINTO nang ganap at huwag umusad", "Magpatuloy sa pag-abante", "Lumiko pakanan sa bangketa", "Bumilis upang makalagpas"),
                "A raised outward palm facing traffic is the universal manual command for a complete stop.",
                "Ang nakataas na palad na nakaharap sa motorista ay nangangahulugang huminto.",
                "Wait for the enforcer to beckon you forward before putting the car into gear.", "Maghintay hanggang sumenyas ang enforcer na lumakad bago umabante.", "PNP Traffic Management Manual"),
            q3 = q(2003, "If a traffic enforcer stands with side facing you and waves their forearm repeatedly across their chest toward themselves, what is the instruction?",
                listOf("PROCEED forward or execute the indicated movement through the intersection", "Stop and shut down the vehicle engine", "Reverse immediately back down the street", "Yield right-of-way to parking vehicles"),
                0, "Kapag nakatagilid ang enforcer at ikinakaway ang braso papunta sa kanyang dibdib, ano ang ibig sabihin nito?",
                listOf("TUMULOY o umusad sa interseksyon ayon sa kanyang senyas", "Huminto at patayin ang makina", "Umatras agad sa kalsada", "Magparaya sa mga pumaparada"),
                "A beckoning arm motion directed past the officer signifies permission to proceed through.",
                "Ang pagkaway ng braso papasok ay hudyat na pinapadaan na ang iyong linya.",
                "Proceed at moderate speed; do not launch aggressively from a stop.", "Umusad sa katamtamang bilis at huwag rumatrat nang bigla.", "LTO Driver's Manual Vol 1")
        ))

        // Build remaining stages 3 to 6
        list.addAll(KnowledgeLevelStage3to6.buildStages3to6())

        return list
    }

    // Helper functions to construct levels concisely
    fun createLevel(
        num: Int,
        stage: KnowledgeStage,
        title: String,
        titleFil: String,
        obj: String,
        objFil: String,
        comp: String,
        xp: Int,
        q1: QuizQuestion,
        q2: QuizQuestion,
        q3: QuizQuestion
    ): KnowledgeLevel {
        return KnowledgeLevel(
            levelNumber = num,
            stage = stage,
            title = title,
            titleFil = titleFil,
            learningObjective = obj,
            learningObjectiveFil = objFil,
            complexity = comp,
            xpReward = xp,
            questions = listOf(q1, q2, q3)
        )
    }

    fun q(
        id: Int,
        qText: String,
        opts: List<String>,
        cIdx: Int,
        qFil: String,
        optsFil: List<String>,
        exp: String,
        expFil: String,
        tip: String,
        tipFil: String,
        ref: String
    ): QuizQuestion {
        return QuizQuestion(
            id = id,
            question = qText,
            options = opts,
            correctAnswerIndex = cIdx,
            questionFil = qFil,
            optionsFil = optsFil,
            explanation = exp,
            explanationFil = expFil,
            safetyTip = tip,
            safetyTipFil = tipFil,
            officialReference = ref
        )
    }
}
