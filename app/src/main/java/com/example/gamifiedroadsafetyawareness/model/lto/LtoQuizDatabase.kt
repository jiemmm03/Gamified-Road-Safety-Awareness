package com.example.gamifiedroadsafetyawareness.model.lto

import com.example.gamifiedroadsafetyawareness.model.QuizQuestion

/**
 * LTO Philippines Driving Quiz - Master Question Bank
 *
 * Fully compliant with:
 *  - R.A. 4136 (Land Transportation and Traffic Code)
 *  - LTO Frontline Driver's Manual Vol. 1 (2nd Ed. 2023)
 *  - DPWH Highway Safety Design Standards (Road Signs & Pavement Markings)
 *  - R.A. 8750 (Seat Belts Use Act)
 *  - R.A. 10586 (Anti-Drunk and Drugged Driving Act)
 *  - R.A. 10913 (Anti-Distracted Driving Act)
 *  - Letter of Instruction (LOI) 229 (Early Warning Device)
 *
 * Strict Structure:
 *  - Easy: Exactly 20 questions (IDs 1..20) -> 12 Unique Dedicated Signage + 8 Basic Rules
 *  - Medium: Exactly 20 questions (IDs 21..40) -> 10 Unique Dedicated Signs/Markings + 10 Scenarios
 *  - Hard: Exactly 20 questions (IDs 41..60) -> 8 Unique Dedicated Signs/Markings + 12 Advanced Scenarios
 *  Total: Exactly 60 Unique Questions
 *  Dedicated Signage Questions: 12 + 10 + 8 = Exactly 30 Distinct Signs (ZERO REPEATS)
 */
object LtoQuizDatabase {

    // =========================================================================
    //  EASY LEVEL (IDs 1..20) - 12 Dedicated Signs + 8 Basic Driving Rules
    // =========================================================================
    val easyQuestions: List<QuizQuestion> = listOf(
        // Q1: Dedicated Sign 1 - STOP
        QuizQuestion(
            id = 1,
            question = "You see an octagonal red STOP sign at an intersection. What must you do?",
            options = listOf(
                "Slow down and proceed if the intersection appears clear",
                "Come to a full, complete halt at the stop line before proceeding when safe",
                "Sound your horn and accelerate quickly through the junction",
                "Stop only if traffic or pedestrians are already crossing"
            ),
            correctAnswerIndex = 1,
            questionFil = "Nakakita ka ng pulang octagonal na STOP sign sa interseksyon. Ano ang dapat mong gawin?",
            optionsFil = listOf(
                "Magbagal at magpatuloy kung mukhang walang sasakyan",
                "Ganap na huminto sa stop line bago magpatuloy kapag ligtas na",
                "Bumusina at bilisan ang pagtawid sa kanto",
                "Huminto lamang kung may tumatawid na tao o sasakyan"
            ),
            imageRes = MasterSignDatabase.SIGN_EASY_01.imageRes,
            imageDescription = "Octagonal red STOP regulatory sign with bold white letters (DPWH R1-1)",
            imageDescriptionFil = "Pulang octagonal na STOP sign na may puting titik",
            explanation = "Under R.A. 4136 and DPWH standards, a STOP sign legally obligates every driver to bring the vehicle to a full, complete standstill at the stop line before proceeding when safe.",
            explanationFil = "Ayon sa R.A. 4136, ang STOP sign ay nag-aatas sa drayber na ganap na huminto sa stop line bago magpatuloy kapag ligtas na.",
            safetyTip = "Never perform a 'rolling stop'. Bring tires to a dead stop and scan left, right, and left again.",
            safetyTipFil = "Huwag magsagawa ng rolling stop. Ganap na ihinto ang gulong at lumingon sa kaliwa at kanan.",
            officialReference = "R.A. 4136 Sec. 42 / DPWH Highway Safety Standards"
        ),
        // Q2: Dedicated Sign 2 - GIVE WAY
        QuizQuestion(
            id = 2,
            question = "An inverted-triangle red-bordered GIVE WAY sign is posted ahead. What does it require?",
            options = listOf(
                "Stop completely in all situations, even with no traffic present",
                "Yield priority to vehicles and pedestrians on the main roadway",
                "Accelerate to merge ahead of oncoming traffic",
                "Maintain speed because you have the legal right-of-way"
            ),
            correctAnswerIndex = 1,
            questionFil = "May nakalagay na GIVE WAY sign (baligtad na tatsulok na may pulang gilid). Ano ang kinakailangan nito?",
            optionsFil = listOf(
                "Ganap na huminto sa lahat ng oras kahit walang trapiko",
                "Magbigay-daan sa mga sasakyan at pedestrian sa pangunahing kalsada",
                "Bilisan para maunahan ang dumarating na sasakyan",
                "Panatilihin ang bilis dahil ikaw ang may karapatan sa daan"
            ),
            imageRes = MasterSignDatabase.SIGN_EASY_02.imageRes,
            imageDescription = "Inverted equilateral triangle GIVE WAY (Yield) sign with red border (DPWH R1-2)",
            imageDescriptionFil = "Baligtad na tatsulok na GIVE WAY sign na may pulang gilid",
            explanation = "A GIVE WAY (Yield) sign instructs drivers to slow down and give priority to all approaching traffic and crossing pedestrians on the major road.",
            explanationFil = "Inaatasan ng GIVE WAY sign ang drayber na magbagal at magbigay-daan sa lahat ng trapiko sa pangunahing kalsada.",
            safetyTip = "Be prepared to stop smoothly if traffic on the priority road prevents safe entry.",
            safetyTipFil = "Maging handang huminto kung hindi pa ligtas pumasok sa pangunahing kalsada.",
            officialReference = "R.A. 4136 Sec. 43 / DPWH Highway Safety Standards"
        ),
        // Q3: Dedicated Sign 3 - NO ENTRY
        QuizQuestion(
            id = 3,
            question = "A circular red sign with a white horizontal bar reads NO ENTRY. What does this sign mean?",
            options = listOf(
                "Parking is not permitted on this street",
                "Vehicles must not enter this road, street, or lane",
                "Road is open only during daytime hours",
                "Entry is permitted for motorcycles and tricycles only"
            ),
            correctAnswerIndex = 1,
            questionFil = "May bilugang pulang karatula na may puting pahalang na bar na nagsasabing NO ENTRY. Ano ang ibig sabihin nito?",
            optionsFil = listOf(
                "Bawal pumarada sa kalsadang ito",
                "Hindi dapat pumasok ang anumang sasakyan sa kalsada o linyang ito",
                "Bukas lamang ang kalsada sa araw",
                "Pinapayagan lamang pumasok ang mga motorsiklo at traysikel"
            ),
            imageRes = MasterSignDatabase.SIGN_EASY_03.imageRes,
            imageDescription = "Circular red NO ENTRY regulatory sign with white horizontal bar (DPWH R2-1)",
            imageDescriptionFil = "Bilog na pulang NO ENTRY sign na may puting pahalang na bar",
            explanation = "A NO ENTRY sign strictly bars all vehicles from entering the thoroughfare, commonly used at one-way street exits to prevent head-on collisions.",
            explanationFil = "Mahigpit na ipinagbabawal ng NO ENTRY sign ang pagpasok ng anumang sasakyan upang maiwasan ang salpukan sa one-way na daan.",
            safetyTip = "Always obey one-way entry restrictions to avoid hazardous opposing traffic flow.",
            safetyTipFil = "Laging sumunod sa bawal pumasok upang maiwasan ang pagsalubong sa trapiko.",
            officialReference = "DPWH Highway Safety Standards / LTO Driver's Manual"
        ),
        // Q4: Dedicated Sign 4 - NO PARKING
        QuizQuestion(
            id = 4,
            question = "A circular sign displaying a red diagonal slash over the letter 'P' means NO PARKING. What does it prohibit?",
            options = listOf(
                "Briefly stopping to load or discharge passengers",
                "Leaving a vehicle stationary and unattended in that area",
                "Driving slower than the posted minimum speed",
                "Making a U-turn along that block"
            ),
            correctAnswerIndex = 1,
            questionFil = "May bilugang karatula na may pulang pahilis sa letrang 'P' na ibig sabihin ay NO PARKING. Ano ang ipinagbabawal nito?",
            optionsFil = listOf(
                "Mabilisang paghinto para magbaba o magsakay ng pasahero",
                "Pag-iwan sa sasakyan na nakaparada nang walang nagbabantay sa lugar na iyon",
                "Pagpapatakbo nang mas mabagal sa itinakdang bilis",
                "Pag-U-turn sa kahabaan ng bloke"
            ),
            imageRes = MasterSignDatabase.SIGN_EASY_04.imageRes,
            imageDescription = "NO PARKING regulatory sign with red circle and diagonal slash across letter P (DPWH R5-1)",
            imageDescriptionFil = "NO PARKING na karatula na may pulang pahilis sa letrang P",
            explanation = "NO PARKING legally prohibits leaving a motor vehicle unattended. Momentary stops exclusively for passenger loading/unloading are allowed unless prohibited by NO STOPPING.",
            explanationFil = "Ipinagbabawal ng NO PARKING ang pag-iwan sa sasakyan nang nakatigil. Pinapayagan ang saglit na pagsakay o pagbaba kung hindi 'No Stopping'.",
            safetyTip = "Keep designated traffic lanes clear to prevent congesting city corridors.",
            safetyTipFil = "Panatilihing malinis ang mga daanan upang hindi magdulot ng pagsisikip ng trapiko.",
            officialReference = "R.A. 4136 Sec. 46 / DPWH Highway Safety Standards"
        ),
        // Q5: Dedicated Sign 5 - NO U-TURN
        QuizQuestion(
            id = 5,
            question = "A circular sign showing a U-shaped arrow crossed by a red diagonal slash means NO U-TURN. What action is illegal here?",
            options = listOf(
                "Turning left into an alley or driveway",
                "Turning completely around to face and travel in the opposite direction",
                "Reversing into a parallel parking bay",
                "Overtaking a slow-moving vehicle on the right"
            ),
            correctAnswerIndex = 1,
            questionFil = "May bilugang karatula na may U-arrow na may pulang slash na ibig sabihin ay NO U-TURN. Anong aksyon ang labag sa batas dito?",
            optionsFil = listOf(
                "Pagliko pakaliwa sa eskinita o driveway",
                "Ganap na pag-ikot upang humarap at magbiyahe sa kasalungat na direksyon",
                "Pag-atras patungo sa paradahan",
                "Pag-overtake sa kanang bahagi ng sasakyan"
            ),
            imageRes = MasterSignDatabase.SIGN_EASY_05.imageRes,
            imageDescription = "NO U-TURN regulatory sign with red border and slash over inverted U-arrow (DPWH R2-4)",
            imageDescriptionFil = "NO U-TURN na karatula na may pulang pahilis sa U-arrow",
            explanation = "A NO U-TURN sign legally forbids a motor vehicle from executing a 180-degree turn to reverse its direction of travel at that opening or junction.",
            explanationFil = "Ipinagbabawal ng NO U-TURN sign ang pag-ikot pabalik sa kasalungat na direksyon sa bahaging iyon ng kalsada.",
            safetyTip = "Proceed to the next authorized U-turn slot or make a loop around the block safely.",
            safetyTipFil = "Magpatuloy sa susunod na legal na U-turn slot o umikot sa paligid ng bloke.",
            officialReference = "DPWH Highway Safety Standards / LTO Driver's Manual"
        ),
        // Q6: Dedicated Sign 6 - NO LEFT TURN
        QuizQuestion(
            id = 6,
            question = "A circular regulatory sign shows a left-pointing arrow with a red diagonal slash. What does it instruct drivers?",
            options = listOf(
                "Turn left only when the opposing traffic light turns yellow",
                "Left turns into the intersecting roadway are strictly prohibited",
                "Left turns are permitted for public utility vehicles only",
                "Stay in the leftmost lane and proceed straight ahead"
            ),
            correctAnswerIndex = 1,
            questionFil = "May regulasyong karatula na nagpapakita ng palaso pakaliwa na may pulang pahilis. Ano ang ipinag-uutos nito sa mga drayber?",
            optionsFil = listOf(
                "Kumaliwa lamang kapag naging dilaw ang ilaw trapiko",
                "Mahigpit na ipinagbabawal ang pagliko pakaliwa sa kanto",
                "Pinapayagan lamang kumaliwa ang mga pampublikong sasakyan",
                "Manatili sa pinakakaliwang linya at dumiretso"
            ),
            imageRes = MasterSignDatabase.SIGN_EASY_06.imageRes,
            imageDescription = "NO LEFT TURN regulatory sign with red circle and diagonal slash across left arrow (DPWH R2-2)",
            imageDescriptionFil = "NO LEFT TURN na regulasyong karatula na may pulang pahilis sa palaso pakaliwa",
            explanation = "A NO LEFT TURN sign mandates that vehicles approaching the intersection must not turn left, reducing gridlock and side-impact collisions.",
            explanationFil = "Inaatasan ng NO LEFT TURN sign ang mga sasakyan na huwag kumaliwa upang maiwasan ang banggaan at traffic.",
            safetyTip = "Use a box turn (three consecutive right turns around the block) to reach your destination legally.",
            safetyTipFil = "Magsagawa ng tatlong sunod-sunod na pakanan sa kanto para marating ang iyong destinasyon.",
            officialReference = "DPWH Highway Safety Standards / LTO Driver's Manual"
        ),
        // Q7: Dedicated Sign 7 - NO RIGHT TURN
        QuizQuestion(
            id = 7,
            question = "You encounter a circular sign showing a right-pointing arrow with a red diagonal slash. What must you do?",
            options = listOf(
                "Turn right only after coming to a full stop",
                "Do not make a right turn at this intersection",
                "Right turns are permitted after 8:00 PM only",
                "Turn right only if driving a two-wheeled vehicle"
            ),
            correctAnswerIndex = 1,
            questionFil = "Nakasalubong mo ang bilugang karatula na may palasong pakanan na may pulang slash. Ano ang dapat mong gawin?",
            optionsFil = listOf(
                "Lumiko pakanan pagkatapos ganap na huminto",
                "Huwag lumiko pakanan sa interseksyong ito",
                "Pinapayagan lamang ang pakanan pagkalipas ng 8:00 PM",
                "Lumiko pakanan kung nakasakay lamang sa dalawang gulong"
            ),
            imageRes = MasterSignDatabase.SIGN_EASY_07.imageRes,
            imageDescription = "NO RIGHT TURN regulatory sign with red circle and diagonal slash across right arrow (DPWH R2-3)",
            imageDescriptionFil = "NO RIGHT TURN na karatula na may pulang pahilis sa palasong pakanan",
            explanation = "A NO RIGHT TURN sign prohibits right turns, frequently placed to prevent entering pedestrian zones, counterflow lanes, or one-way roads.",
            explanationFil = "Ipinagbabawal ng NO RIGHT TURN sign ang pagliko pakanan upang hindi makasalubong sa one-way o pedestrian zone.",
            safetyTip = "Continue straight or turn left if permitted, and locate an authorized right turn corridor.",
            safetyTipFil = "Magpatuloy nang diretso o kumaliwa kung pwede, at humanap ng pinapayagang likuan.",
            officialReference = "DPWH Highway Safety Standards / LTO Driver's Manual"
        ),
        // Q8: Dedicated Sign 8 - ONE WAY
        QuizQuestion(
            id = 8,
            question = "A blue rectangular sign displays a bold white arrow pointing to the right with the words 'ONE WAY'. What does this indicate?",
            options = listOf(
                "You may travel in either direction as long as headlights are on",
                "All vehicles on this street must travel in the direction of the arrow only",
                "Parking is permitted only on the right side of this street",
                "Only one vehicle at a time may enter this roadway"
            ),
            correctAnswerIndex = 1,
            questionFil = "May asul na parihabang karatula na may puting palaso pakanan at may nakasulat na 'ONE WAY'. Ano ang ipinapahiwatig nito?",
            optionsFil = listOf(
                "Maaaring bumiyahe sa magkabilang direksyon basta may ilaw",
                "Lahat ng sasakyan ay dapat tumakbo sa direksyon lamang ng palaso",
                "Pinapayagan lamang pumarada sa kanang bahagi ng kalsada",
                "Isang sasakyan lamang sa bawat pagkakataon ang maaaring pumasok"
            ),
            imageRes = MasterSignDatabase.SIGN_EASY_08.imageRes,
            imageDescription = "ONE WAY directional regulatory sign with bold white arrow on blue background (DPWH R6-1)",
            imageDescriptionFil = "ONE WAY na karatula na may puting palaso sa asul na background",
            explanation = "A ONE WAY sign designates that vehicular traffic is permitted to flow in one single direction along that street or carriageway.",
            explanationFil = "Itinatakda ng ONE WAY sign na ang lahat ng sasakyan ay dapat bumabaybay sa iisang direksyon lamang.",
            safetyTip = "Never reverse against the designated direction on a one-way thoroughfare.",
            safetyTipFil = "Huwag kailanman magpaatras laban sa daloy ng one-way na daan.",
            officialReference = "DPWH Highway Safety Standards / R.A. 4136"
        ),
        // Q9: Dedicated Sign 9 - SPEED LIMIT 60
        QuizQuestion(
            id = 9,
            question = "A circular white sign with a red border displays the black numeral '60'. What does this sign legally mean?",
            options = listOf(
                "You must drive at a minimum speed of 60 km/h at all times",
                "The maximum legal speed under normal conditions is 60 km/h",
                "Average cruising speed should be between 60 and 80 km/h",
                "Speed limit applies only to heavy commercial trucks"
            ),
            correctAnswerIndex = 1,
            questionFil = "May bilugang puting karatula na may pulang gilid at numerong '60'. Ano ang legal na kahulugan nito?",
            optionsFil = listOf(
                "Dapat kang magpatakbo sa pinakamababang bilis na 60 km/h",
                "Ang pinakamataas na legal na bilis sa normal na kondisyon ay 60 km/h",
                "Ang karaniwang takbo ay dapat nasa pagitan ng 60 at 80 km/h",
                "Nalalapat lamang ang speed limit sa mga malalaking trak"
            ),
            imageRes = MasterSignDatabase.SIGN_EASY_09.imageRes,
            imageDescription = "SPEED LIMIT 60 km/h regulatory sign with red border and black numeral 60 (DPWH R4-1)",
            imageDescriptionFil = "SPEED LIMIT 60 km/h na regulasyong karatula na may pulang bilog",
            explanation = "A circular regulatory speed limit sign sets the ceiling speed limit. Exceeding 60 km/h on that roadway is a violation under R.A. 4136 Section 35.",
            explanationFil = "Itinatakda ng karatula ang pinakamataas na bilis. Ang lumampas sa 60 km/h ay labag sa R.A. 4136 Sec. 35.",
            safetyTip = "Reduce speed below 60 km/h during heavy rain, nighttime darkness, or dense road traffic.",
            safetyTipFil = "Magbawas ng bilis sa ilalim ng 60 km/h kapag umuulan, madilim, o maraming tao.",
            officialReference = "R.A. 4136 Sec. 35 / DPWH Highway Safety Standards"
        ),
        // Q10: Dedicated Sign 10 - PEDESTRIAN CROSSING
        QuizQuestion(
            id = 10,
            question = "A blue square sign depicting a pedestrian walking on zebra stripes is posted ahead. What is your obligation as a driver?",
            options = listOf(
                "Sound your horn to alert pedestrians to clear the roadway",
                "Yield and give the right-of-way to any pedestrian on or entering the crosswalk",
                "Accelerate through the crossing before pedestrians reach your lane",
                "Stop only when a uniformed traffic enforcer signals you to halt"
            ),
            correctAnswerIndex = 1,
            questionFil = "May asul na parisukat na karatula na nagpapakita ng taong tumatawid sa zebra stripes. Ano ang obligasyon mo bilang drayber?",
            optionsFil = listOf(
                "Bumusina para palayasin ang mga tumatawid sa kalsada",
                "Magbigay-daan sa sinumang pedestrian na tumatawid o papasok sa tawiran",
                "Bilisan ang takbo bago makarating ang tao sa iyong linya",
                "Huminto lamang kung pinatigil ng unipormadong traffic enforcer"
            ),
            imageRes = MasterSignDatabase.SIGN_EASY_10.imageRes,
            imageDescription = "PEDESTRIAN CROSSING sign showing pedestrian silhouette walking on zebra stripes (DPWH W6-1 / I1-1)",
            imageDescriptionFil = "PEDESTRIAN CROSSING na karatula na nagpapakita ng taong tumatawid",
            explanation = "Under R.A. 4136 Sec. 42(c), pedestrians using a marked crosswalk have absolute right-of-way. Drivers must slow down and halt to allow safe passage.",
            explanationFil = "Ayon sa R.A. 4136 Sec. 42(c), ang mga tumatawid sa pedestrian lane ay may karapatan sa daan. Dapat magbagal at huminto ang sasakyan.",
            safetyTip = "Never overtake a vehicle that has stopped at a pedestrian crossing, as it may be shielding a crossing pedestrian.",
            safetyTipFil = "Huwag mag-overtake sa sasakyang nakahinto sa pedestrian lane; baka may taong tumatawid sa harap nito.",
            officialReference = "R.A. 4136 Sec. 42(c) / DPWH Highway Safety Standards"
        ),
        // Q11: Dedicated Sign 11 - SCHOOL ZONE
        QuizQuestion(
            id = 11,
            question = "A pentagonal fluorescent yellow-green sign shows an adult and a child walking. What should you expect and do?",
            options = listOf(
                "Expect children near the road; slow down to 20 km/h or below and exercise extreme vigilance",
                "Drive at normal highway speed if classes have already started",
                "Honk continuously to keep students on the sidewalk",
                "Overtake school buses while they are letting children down"
            ),
            correctAnswerIndex = 0,
            questionFil = "May pentagonal na kulay dilaw-berdeng karatula na nagpapakita ng nakatatanda at batang naglalakad. Ano ang dapat asahan at gawin?",
            optionsFil = listOf(
                "Mag-ingat sa mga bata; magbagal sa 20 km/h o mas mababa at maging alerto",
                "Panatilihin ang karaniwang bilis kung may klase na sa loob",
                "Bumusina nang tuloy-tuloy para manatili ang mga estudyante sa bangketa",
                "Mag-overtake sa school bus habang nagbababa ito ng mga mag-aaral"
            ),
            imageRes = MasterSignDatabase.SIGN_EASY_11.imageRes,
            imageDescription = "SCHOOL ZONE pentagonal fluorescent yellow-green warning sign with adult and child silhouettes (DPWH W6-2)",
            imageDescriptionFil = "SCHOOL ZONE na pentagonal na karatula na may magulang at bata",
            explanation = "A School Zone sign warns of student pedestrian traffic. Under Philippine speed regulations, drivers must reduce speed to a maximum of 20 km/h in school zones.",
            explanationFil = "Ang School Zone sign ay nagbababala sa mga estudyante. Ang speed limit sa school zone ay hanggang 20 km/h lamang.",
            safetyTip = "Children can be unpredictable. Keep foot hovering over the brake pedal in school zones.",
            safetyTipFil = "Maaaring biglang tumakbo ang mga bata. Ihanda ang paa sa preno habang nasa school zone.",
            officialReference = "R.A. 4136 Sec. 35 / DPWH Highway Safety Standards"
        ),
        // Q12: Dedicated Sign 12 - HOSPITAL
        QuizQuestion(
            id = 12,
            question = "A blue square sign with a bold white letter 'H' marks a HOSPITAL ZONE. What action is strictly prohibited here?",
            options = listOf(
                "Driving below 30 km/h",
                "Unnecessary blowing of horns or creating excessive vehicular noise",
                "Stopping to yield to an ambulance",
                "Using low-beam headlights at night"
            ),
            correctAnswerIndex = 1,
            questionFil = "May asul na parisukat na may puting letrang 'H' na nagmamarka ng HOSPITAL ZONE. Anong aksyon ang mahigpit na ipinagbabawal dito?",
            optionsFil = listOf(
                "Pagpapatakbo nang mas mabagal sa 30 km/h",
                "Hindi kinakailangang pagbusina o paglikha ng labis na ingay ng sasakyan",
                "Paghinto upang magbigay-daan sa ambulansya",
                "Paggamit ng low-beam headlights sa gabi"
            ),
            imageRes = MasterSignDatabase.SIGN_EASY_12.imageRes,
            imageDescription = "HOSPITAL ZONE informative blue square sign with bold white letter H (DPWH I2-1)",
            imageDescriptionFil = "HOSPITAL ZONE na asul na karatula na may puting letrang H",
            explanation = "A Hospital Zone sign alerts drivers to medical facilities. Unnecessary horn blowing and excessive revving are strictly prohibited to maintain patient tranquility.",
            explanationFil = "Nagpapahiwatig ang Hospital Zone ng pagamutan. Bawal bumusina at mag-ingay upang hindi maabala ang mga pasyente.",
            safetyTip = "Anticipate emergency ambulances entering or exiting hospital driveways.",
            safetyTipFil = "Maging alerto sa mga papasok at lalabas na ambulansya sa ospital.",
            officialReference = "DPWH Highway Safety Standards / Local Quiet Zone Regulations"
        ),

        // --- 8 BASIC DRIVING QUESTIONS (IDs 13..20) ---
        // Q13: Basic Rule 1 - Student Driver Permit requirement
        QuizQuestion(
            id = 13,
            question = "Under Philippine law (R.A. 4136), a holder of a Student-Driver's Permit is legally permitted to operate a motor vehicle only when:",
            options = listOf(
                "Accompanied by a duly licensed driver with a valid Non-Professional or Professional Driver's License",
                "Driving during daylight hours between 8:00 AM and 5:00 PM",
                "Carrying an official receipt from an accredited driving school without a companion",
                "Driving a private vehicle with an engine displacement below 1,500 cc"
            ),
            correctAnswerIndex = 0,
            questionFil = "Ayon sa batas ng Pilipinas (R.A. 4136), ang may hawak ng Student Permit ay maaari lamang magmaneho kung:",
            optionsFil = listOf(
                "May kasamang lisensyadong drayber na may hawak na Non-Professional o Professional License",
                "Nagmamaneho sa araw sa pagitan ng 8:00 AM hanggang 5:00 PM",
                "May dalang resibo mula sa driving school kahit walang kasama",
                "Nagmamaneho ng pribadong sasakyan na mas mababa sa 1,500 cc"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Under R.A. 4136 Section 30, a student driver must be accompanied by an authorized licensed driver who is responsible for the student driver's conduct.",
            explanationFil = "Ayon sa R.A. 4136 Sec. 30, dapat laging may kasamang lisensyadong drayber ang student permit holder habang nagmamaneho.",
            safetyTip = "Never drive alone with only a student driver's permit. Doing so carries fines and license suspension.",
            safetyTipFil = "Huwag magmaneho nang mag-isa gamit ang student permit upang maiwasan ang huli at multa.",
            officialReference = "R.A. 4136 Sec. 30 / LTO Driver's Manual Vol. 1"
        ),
        // Q14: Basic Rule 2 - Seat Belt Law R.A. 8750
        QuizQuestion(
            id = 14,
            question = "According to the Seat Belts Use Act of 1999 (R.A. 8750), who is legally mandated to wear seat belts in a moving private vehicle?",
            options = listOf(
                "The driver only",
                "The driver and the front-seat passenger only",
                "The driver and all passengers in both front and rear seats equipped with seat belts",
                "Only passengers traveling on expressways"
            ),
            correctAnswerIndex = 2,
            questionFil = "Ayon sa Seat Belts Use Act (R.A. 8750), sino ang obligadong magsuot ng seat belt sa pribadong sasakyan?",
            optionsFil = listOf(
                "Ang drayber lamang",
                "Ang drayber at ang katabing pasahero sa unahan lamang",
                "Ang drayber at lahat ng pasahero sa harap at likurang may seat belt",
                "Ang mga pasahero lamang na bumabagtas sa expressway"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "R.A. 8750 Section 4 mandates that both the driver and front/rear passengers of private motor vehicles must wear their respective seat belt devices at all times while the engine is running.",
            explanationFil = "Itinatakda ng R.A. 8750 na ang drayber at lahat ng pasahero sa unahan at likuran ay dapat mag-seat belt habang tumatakbo ang sasakyan.",
            safetyTip = "Seat belts reduce crash fatality risk by nearly 50%. Buckle up before starting the engine.",
            safetyTipFil = "Ikinakabit ang seat belt bago pa man paandarin ang makina para sa kaligtasan.",
            officialReference = "R.A. 8750 Sec. 4 / LTO Frontline Driver's Manual"
        ),
        // Q15: Basic Rule 3 - Two-Second Following Distance Rule
        QuizQuestion(
            id = 15,
            question = "When driving behind another vehicle in ideal weather conditions, what is the minimum safe following distance rule recommended by the LTO?",
            options = listOf(
                "One-half second rule",
                "Two-second rule",
                "Ten-second rule",
                "One car length regardless of speed"
            ),
            correctAnswerIndex = 1,
            questionFil = "Kapag sumusunod sa isa pang sasakyan sa magandang panahon, ano ang pinakamababang ligtas na distansya ayon sa LTO?",
            optionsFil = listOf(
                "Kalahating segundong distansya",
                "Dalawang segundong distansya (Two-second rule)",
                "Sampung segundong distansya",
                "Isang sukat ng kotse anuman ang bilis"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "The two-second rule provides adequate reaction and braking time behind the leading vehicle under normal dry driving conditions. Double this to 4 seconds during rain.",
            explanationFil = "Ang two-second rule ay nagbibigay ng sapat na oras upang makapagpreno sakaling biglang huminto ang nasa unahan.",
            safetyTip = "Pick a stationary roadside object; count 'one-thousand-and-one, one-thousand-and-two' after the leading car passes it before you reach it.",
            safetyTipFil = "Pumili ng nakapirming bagay sa gilid ng daan at magbilang ng 2 segundo para matiyak ang ligtas na distansya.",
            officialReference = "LTO Frontline Driver's Manual Vol. 1 (Defensive Driving)"
        ),
        // Q16: Basic Rule 4 - Headlight usage at dusk
        QuizQuestion(
            id = 16,
            question = "Under R.A. 4136, when are motor vehicle drivers legally required to switch on their headlights?",
            options = listOf(
                "From sunset to sunrise, and whenever visibility is insufficient due to weather conditions",
                "Only after 8:00 PM until 4:00 AM",
                "Only when driving outside city limits on unlighted highways",
                "Only when flashing high beams to warn approaching vehicles"
            ),
            correctAnswerIndex = 0,
            questionFil = "Ayon sa R.A. 4136, kailan legal na kinakailangang buksan ng drayber ang mga headlight ng sasakyan?",
            optionsFil = listOf(
                "Mula paglubog hanggang pagsikat ng araw, at tuwing mahina ang paningin dahil sa panahon",
                "Mula 8:00 PM hanggang 4:00 AM lamang",
                "Kapag nasa labas lamang ng lungsod sa madidilim na highway",
                "Kapag nagpa-flash lamang ng high beam para magbabala"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "R.A. 4136 Section 34(c) prescribes that headlights must be activated from half an hour after sunset to half an hour before sunrise, and at any other time atmospheric conditions render visibility poor.",
            explanationFil = "Ayon sa batas, dapat buksan ang headlight mula paglubog hanggang pagsikat ng araw at kapag madilim dahil sa ulan o hamog.",
            safetyTip = "Turn on low beams during dusk or heavy rain not only to see, but so other motorists can clearly see you.",
            safetyTipFil = "Buksan ang low beam sa dapit-hapon upang mas madali kang makita ng ibang motorista.",
            officialReference = "R.A. 4136 Sec. 34(c) / LTO Driver's Manual"
        ),
        // Q17: Basic Rule 5 - Right-of-way at uncontrolled intersections
        QuizQuestion(
            id = 17,
            question = "When two vehicles approach an uncontrolled intersection of equal importance from different highways at approximately the same time, who has the right-of-way?",
            options = listOf(
                "The vehicle on the left",
                "The vehicle on the right",
                "The heavier or larger vehicle",
                "The vehicle traveling at a higher speed"
            ),
            correctAnswerIndex = 1,
            questionFil = "Kapag may dalawang sasakyang sabay na dumating sa interseksyon na walang traffic lights o signs, sino ang may karapatan sa daan?",
            optionsFil = listOf(
                "Ang sasakyang nasa kaliwa",
                "Ang sasakyang nasa kanan",
                "Ang mas malaki o mas mabigat na sasakyan",
                "Ang sasakyang mas mabilis ang takbo"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Under R.A. 4136 Section 42(a), when two vehicles enter an uncontrolled intersection at approximately the same time, the driver of the vehicle on the left must yield the right-of-way to the vehicle on the right.",
            explanationFil = "Ayon sa batas, dapat magbigay-daan ang sasakyang nasa kaliwa sa sasakyang nasa kanyang kanan.",
            safetyTip = "Never assume the other driver knows or will grant the right-of-way. Always slow down and cover your brakes.",
            safetyTipFil = "Huwag umasa na alam ng kabilang drayber ang patakaran; laging magbagal bago pumasok sa kanto.",
            officialReference = "R.A. 4136 Sec. 42(a) / LTO Frontline Driver's Manual"
        ),
        // Q18: Basic Rule 6 - Emergency vehicle right-of-way
        QuizQuestion(
            id = 18,
            question = "Upon the immediate approach of an authorized emergency vehicle (ambulance, fire truck, police) sounding an audible siren and flashing red lights, what must you do?",
            options = listOf(
                "Accelerate ahead of the emergency vehicle to lead the way",
                "Pull over immediately as close as possible to the right edge of the road and stop until it passes",
                "Stop immediately in the center of your lane and activate hazard lights",
                "Continue at your current speed and hold your lane"
            ),
            correctAnswerIndex = 1,
            questionFil = "Kapag may paparating na ambulansya, bumbero, o sasakyan ng pulis na may sirena at kumikislap na ilaw, ano ang dapat mong gawin?",
            optionsFil = listOf(
                "Bilisan para maunahan ang ambulansya at tulungang hawanin ang daan",
                "Agad tumabi sa kanang gilid ng kalsada at huminto hanggang sa makalampas ito",
                "Huminto kaagad sa gitna ng iyong linya at buksan ang hazard lights",
                "Magpatuloy sa dating bilis nang hindi lumilipat ng linya"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Under R.A. 4136 Section 43(b), every driver must yield right-of-way to emergency vehicles by driving to the rightmost edge of the roadway and remaining stationary until passed.",
            explanationFil = "Ayon sa R.A. 4136 Sec. 43(b), dapat agad tumabi sa kanan at huminto upang bigyang-daan ang mga sasakyang pang-emergency.",
            safetyTip = "Always check your side mirrors before steering towards the right shoulder.",
            safetyTipFil = "Tumingin muna sa kanang salamin bago tumabi upang hindi mabangga ang mga motorsiklo sa gilid.",
            officialReference = "R.A. 4136 Sec. 43(b) / LTO Frontline Driver's Manual"
        ),
        // Q19: Basic Rule 7 - Hand signal for stop/slow down
        QuizQuestion(
            id = 19,
            question = "If your vehicle's mechanical brake lights fail, what is the proper driver's manual hand signal to indicate you are stopping or slowing down?",
            options = listOf(
                "Extend left arm straight outward horizontally",
                "Extend left arm upward at a 90-degree right angle",
                "Extend left arm downward with the palm facing backward",
                "Wave hand vigorously in a circular motion"
            ),
            correctAnswerIndex = 2,
            questionFil = "Kung pumalya ang brake lights ng sasakyan, ano ang tamang senyas ng kamay upang ipaalam na ikaw ay hihinto o magbabagal?",
            optionsFil = listOf(
                "Iunat ang kaliwang braso nang diretso pahalang",
                "Iunat ang kaliwang braso pataas sa 90-degree na anggulo",
                "Iunat ang kaliwang braso pababa na ang palad ay nakaharap sa likod",
                "Ikaway ang kamay nang pabilog sa labas ng bintana"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Under R.A. 4136 Section 44, extending the left arm downward with the palm facing backward signals to trailing motorists that you intend to slow down or come to a full stop.",
            explanationFil = "Ayon sa batas, ang pag-unat ng kaliwang braso pababa na nakaharap ang palad sa likod ay hudyat ng paghinto o pagbagal.",
            safetyTip = "Have your brake light bulbs and fuses repaired immediately, as driving with inoperable brake lights is a traffic violation.",
            safetyTipFil = "Ipaayos agad ang pundidong brake lights dahil ito ay labag sa batas.",
            officialReference = "R.A. 4136 Sec. 44 / LTO Driver's Manual"
        ),
        // Q20: Basic Rule 8 - Overtaking on the right prohibition
        QuizQuestion(
            id = 20,
            question = "Under normal conditions on a standard two-lane, two-way Philippine national road, overtaking a vehicle on its right side is:",
            options = listOf(
                "Strictly prohibited by law",
                "Permitted at any time if you sound your horn",
                "Permitted if the leading car is driving below 30 km/h",
                "Permitted on unpaved gravel shoulders"
            ),
            correctAnswerIndex = 0,
            questionFil = "Sa karaniwang two-lane national road sa Pilipinas, ang pag-overtake sa kanang bahagi ng sasakyan ay:",
            optionsFil = listOf(
                "Mahigpit na ipinagbabawal ng batas",
                "Pinapayagan basta bumusina muna",
                "Pinapayagan kung ang nasa harap ay mabagal magpatakbo",
                "Pinapayagan sa gilid o shoulder ng kalsada"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Under R.A. 4136 Section 39, overtaking must be done on the left side. Passing on the right shoulder is illegal and extremely dangerous due to pedestrians, bicycles, and stalled obstacles.",
            explanationFil = "Ayon sa R.A. 4136 Sec. 39, dapat sa kaliwa lamang mag-overtake. Bawal dumaan sa kanang shoulder.",
            safetyTip = "Never use the road shoulder to pass traffic; shoulders are reserved for emergencies and pedestrian foot traffic.",
            safetyTipFil = "Huwag gamitin ang shoulder para mag-overtake; ito ay para sa emergency at naglalakad.",
            officialReference = "R.A. 4136 Sec. 39 / LTO Frontline Driver's Manual"
        )
    )

    // =========================================================================
    //  MEDIUM LEVEL (IDs 21..40) - 10 Dedicated Signs/Markings + 10 Driving Scenarios
    // =========================================================================
    val mediumQuestions: List<QuizQuestion> = listOf(
        // Q21: Dedicated Sign 13 - NO OVERTAKING
        QuizQuestion(
            id = 21,
            question = "A circular regulatory sign shows two cars side-by-side, with the passing car painted red. What does this sign strictly forbid?",
            options = listOf(
                "Following another vehicle at less than 50 meters",
                "Passing or overtaking any vehicle moving in the same direction along this stretch",
                "Parking along the road shoulder",
                "Driving side-by-side on a multi-lane expressway"
            ),
            correctAnswerIndex = 1,
            questionFil = "May bilugang karatula na may dalawang kotse kung saan ang isa ay pula. Ano ang mahigpit na ipinagbabawal nito?",
            optionsFil = listOf(
                "Pagsunod nang mas mababa sa 50 metro",
                "Pag-overtake o paglampas sa anumang sasakyang kasabay sa direksyong iyon",
                "Pagparada sa gilid ng kalsada",
                "Pagmamaneho nang magkatabi sa expressway"
            ),
            imageRes = MasterSignDatabase.SIGN_MEDIUM_13.imageRes,
            imageDescription = "NO OVERTAKING regulatory sign showing two cars with the overtaking vehicle in red (DPWH R3-1)",
            imageDescriptionFil = "NO OVERTAKING na karatula na may dalawang kotse",
            explanation = "A NO OVERTAKING sign prohibits overtaking other vehicles, posted on road sections with blind crests, curves, or hazardous narrow bridges.",
            explanationFil = "Ipinagbabawal ng NO OVERTAKING sign ang paglampas sa ibang sasakyan dahil sa mapanganib na kurbada o tulay.",
            safetyTip = "Stay patiently in your lane until you pass an 'End of Prohibition' sign or road markings permit safe passing.",
            safetyTipFil = "Manatili sa iyong linya hanggang sa payagan na muli ang ligtas na pag-overtake.",
            officialReference = "DPWH Highway Safety Standards / R.A. 4136 Sec. 39"
        ),
        // Q22: Dedicated Sign 14 - SLIPPERY ROAD
        QuizQuestion(
            id = 22,
            question = "A yellow diamond warning sign depicts an automobile with wavy skid marks. What should you immediately do when you see this sign?",
            options = listOf(
                "Brake firmly to test your stopping distance",
                "Reduce speed smoothly and avoid harsh braking, sudden acceleration, or sharp steering maneuvers",
                "Shift into neutral and coast across the wet stretch",
                "Accelerate quickly to clear the slick road section before losing grip"
            ),
            correctAnswerIndex = 1,
            questionFil = "May dilaw na diamond warning sign na nagpapakita ng kotseng dumudulas. Ano ang dapat mong gawin agad?",
            optionsFil = listOf(
                "Magpreno nang malakas para subukan ang kapit ng gulong",
                "Dahan-dahang magbawas ng bilis at iwasan ang biglaang pagpreno, pagbilis, o matalim na pagliko",
                "I-neutral ang kambyo at mag-coast sa madulas na daan",
                "Bilisan ang takbo para mabilis na makalagpas sa madulas na kalsada"
            ),
            imageRes = MasterSignDatabase.SIGN_MEDIUM_14.imageRes,
            imageDescription = "SLIPPERY ROAD yellow diamond warning sign with skid tracks (DPWH W4-1)",
            imageDescriptionFil = "SLIPPERY ROAD na dilaw na babalang karatula",
            explanation = "A Slippery Road sign alerts drivers to poor pavement grip when wet or muddy. Sudden steering or abrupt braking can induce loss of directional control or spinouts.",
            explanationFil = "Nagbababala ito na madulas ang kalsada kapag basa o maputik. Ang biglaang pagpreno ay maaaring magdulot ng pag-ikot ng sasakyan.",
            safetyTip = "Increase following distance to at least 4 seconds and brake gently in a straight line.",
            safetyTipFil = "Dagdagan ang distansya sa 4 na segundo at marahang magpreno nang tuwid.",
            officialReference = "DPWH Highway Safety Standards / LTO Defensive Driving"
        ),
        // Q23: Dedicated Sign 15 - ROAD WORKS AHEAD
        QuizQuestion(
            id = 23,
            question = "A diamond warning sign displays a worker digging with a shovel. What is the expected driver response?",
            options = listOf(
                "Maintain posted speed limit unless workers wave at you",
                "Slow down, obey flaggers or traffic marshals, and prepare for uneven pavement or lane closures",
                "Turn hazard lights on and pass on the opposing lane at high speed",
                "Sound horn continuously to ensure road workers clear your lane"
            ),
            correctAnswerIndex = 1,
            questionFil = "May dilaw/kahel na diamond sign na nagpapakita ng manggagawang naghuhukay. Ano ang tamang tugon ng drayber?",
            optionsFil = listOf(
                "Panatilihin ang dating bilis maliban kung kumaway ang manggagawa",
                "Magbagal, sumunod sa mga flagger o enforcer, at maghanda sa lubak o saradong linya",
                "Buksan ang hazard lights at mabilis na dumaan sa kasalubong na linya",
                "Bumusina nang tuloy-tuloy para tumabi ang mga manggagawa"
            ),
            imageRes = MasterSignDatabase.SIGN_MEDIUM_15.imageRes,
            imageDescription = "ROAD WORKS AHEAD warning sign depicting worker with shovel silhouette (DPWH T1-1)",
            imageDescriptionFil = "ROAD WORKS AHEAD na babalang karatula na may manggagawa",
            explanation = "A Road Works sign indicates highway maintenance ahead. Drivers must lower speed, watch for personnel and machinery, and follow detour arrows.",
            explanationFil = "Nagbababala ito sa ginagawang kalsada. Dapat magbagal at sumunod sa mga pansamantalang babala at flagger.",
            safetyTip = "Construction zones often contain loose gravel and sharp debris. Reduce speed to prevent throwing rocks.",
            safetyTipFil = "Magbagal upang hindi tumalsik ang mga maliliit na bato sa ginagawang kalsada.",
            officialReference = "DPWH Road Work Safety Standards / LTO Manual"
        ),
        // Q24: Dedicated Sign 16 - MANDATORY KEEP LEFT
        QuizQuestion(
            id = 24,
            question = "A circular blue sign with a bold white arrow pointing downward to the left means KEEP LEFT. Where must your vehicle pass?",
            options = listOf(
                "Turn left into the upcoming side street",
                "Pass exclusively to the left side of the traffic island, median barrier, or roadway obstacle",
                "Move to the left lane and park against the curb",
                "Yield to traffic coming from your right side"
            ),
            correctAnswerIndex = 1,
            questionFil = "May asul na bilugang karatula na may puting palasong nakaturo pababa pakaliwa na nagsasabing KEEP LEFT. Saan dapat dumaan ang iyong sasakyan?",
            optionsFil = listOf(
                "Kumaliwa sa papasok na eskinita",
                "Dumaan lamang sa kaliwang bahagi ng island, median barrier, o harang sa kalsada",
                "Pumunta sa kaliwang linya at pumarada",
                "Magbigay-daan sa trapiko mula sa kanan"
            ),
            imageRes = MasterSignDatabase.SIGN_MEDIUM_16.imageRes,
            imageDescription = "MANDATORY KEEP LEFT circular blue regulatory sign with downward-left white arrow (DPWH R6-2)",
            imageDescriptionFil = "MANDATORY KEEP LEFT na asul na karatula na may palaso pakaliwa",
            explanation = "A Mandatory Keep Left sign instructs drivers to steer to the left side of an obstruction, pedestrian refuge island, or channelizing median divider.",
            explanationFil = "Inaatasan ng KEEP LEFT sign ang mga sasakyan na dumaan sa kaliwang bahagi ng harang o median island.",
            safetyTip = "Position vehicle early before reaching the median nose to avoid last-second swerving.",
            safetyTipFil = "Pumuwesto nang maaga sa kaliwa bago makarating sa dulo ng harang.",
            officialReference = "DPWH Highway Safety Standards / LTO Driver's Manual"
        ),
        // Q25: Dedicated Sign 17 - STRAIGHT AHEAD ONLY
        QuizQuestion(
            id = 25,
            question = "A circular blue sign displays a single vertical white arrow pointing upwards. What is the driver permitted to do?",
            options = listOf(
                "Turn left or right if no traffic is approaching",
                "Proceed straight ahead only; turning left or right from this lane is prohibited",
                "Make a U-turn if the intersection is clear",
                "Stop and wait for a directional green arrow signal"
            ),
            correctAnswerIndex = 1,
            questionFil = "May asul na bilugang karatula na may patayong puting palaso pataas. Ano ang pinapayagang gawin ng drayber?",
            optionsFil = listOf(
                "Kumaliwa o kumanan kung walang paparating na sasakyan",
                "Magpatuloy nang diretso lamang; bawal lumiko pakaliwa o pakanan mula sa linyang ito",
                "Mag-U-turn kung malinis ang kanto",
                "Huminto at maghintay ng green arrow signal"
            ),
            imageRes = MasterSignDatabase.SIGN_EASY_08.imageRes.let { MasterSignDatabase.SIGN_MEDIUM_17.imageRes },
            imageDescription = "STRAIGHT AHEAD ONLY mandatory circular blue sign with vertical white arrow (DPWH R6-3)",
            imageDescriptionFil = "STRAIGHT AHEAD ONLY na asul na karatula na may patayong palaso",
            explanation = "A Mandatory Straight Ahead sign legally restricts motorists in that lane to proceed straight forward. Turning maneuvers are forbidden.",
            explanationFil = "Inaatasan ng karatula na ito na dumiretso lamang at ipinagbabawal ang pagliko pakaliwa o pakanan.",
            safetyTip = "If you need to make a turn, change lanes well in advance before arriving at the mandatory lane restriction.",
            safetyTipFil = "Lumipat ng linya nang maaga kung kailangang lumiko bago marating ang linyang ito.",
            officialReference = "DPWH Highway Safety Standards / LTO Driver's Manual"
        ),
        // Q26: Dedicated Sign 18 - CHILDREN CROSSING
        QuizQuestion(
            id = 26,
            question = "A yellow diamond warning sign illustrates running children silhouettes. What hazard is indicated ahead?",
            options = listOf(
                "A school playground, park, or residential zone where children may dart into the road unexpectedly",
                "An authorized pedestrian highway overpass",
                "A daycare drop-off zone where parking on the roadway is permitted",
                "A public sports stadium with mandatory police checkpoints"
            ),
            correctAnswerIndex = 0,
            questionFil = "May dilaw na diamond warning sign na nagpapakita ng tumatakbong mga bata. Anong panganib ang ipinapahiwatig sa unahan?",
            optionsFil = listOf(
                "Palaruan, parke, o komunidad kung saan maaaring biglang tumawid ang mga bata",
                "Tawiran o overpass ng mga pedestrian sa highway",
                "Lugar ng daycare kung saan pwede pumarada sa kalsada",
                "Stadium ng palakasan na may checkpoint ng pulis"
            ),
            imageRes = MasterSignDatabase.SIGN_MEDIUM_18.imageRes,
            imageDescription = "CHILDREN CROSSING yellow diamond warning sign showing running children silhouettes (DPWH W6-3)",
            imageDescriptionFil = "CHILDREN CROSSING na dilaw na babalang karatula",
            explanation = "This warning sign alerts motorists that children frequently cross or play near the roadway, requiring lower speed and prepared emergency braking.",
            explanationFil = "Nagbababala ito na madalas tumawid o maglaro ang mga bata sa paligid, kaya dapat magbagal at maging alerto.",
            safetyTip = "Scan sidewalks between parked cars where children's shorter profiles may be hidden.",
            safetyTipFil = "Tumingin sa pagitan ng mga nakaparadang kotse kung saan maaaring nakakubli ang mga bata.",
            officialReference = "DPWH Highway Safety Standards / LTO Driver's Manual"
        ),
        // Q27: Dedicated Sign 19 - NO BLOWING OF HORN
        QuizQuestion(
            id = 27,
            question = "A circular regulatory sign shows a vehicle acoustic horn crossed with a red diagonal line. What does this sign require?",
            options = listOf(
                "Test horn volume before continuing",
                "Do not blow your vehicle horn, except in immediate emergency situations to avert a crash",
                "Sound horn at every blind intersection",
                "Disconnect mechanical horns within city limits"
            ),
            correctAnswerIndex = 1,
            questionFil = "May bilugang karatula na may busina na may pulang ekis o pahilis. Ano ang ipinag-uutos nito?",
            optionsFil = listOf(
                "Subukan ang lakas ng busina bago magpatuloy",
                "Huwag bumusina, maliban na lamang kung may matinding panganib ng banggaan",
                "Bumusina sa bawat kanto na hindi kita ang kasalubong",
                "Baklasin ang busina sa loob ng lungsod"
            ),
            imageRes = MasterSignDatabase.SIGN_MEDIUM_19.imageRes,
            imageDescription = "NO BLOWING OF HORN regulatory sign with crossed acoustic horn symbol (DPWH R5-2)",
            imageDescriptionFil = "NO BLOWING OF HORN na karatula na may ekis sa busina",
            explanation = "A NO HORN sign is installed near hospitals, schools, and courts to minimize noise pollution. Use of horns is prohibited except to prevent an imminent accident.",
            explanationFil = "Inilalagay ito malapit sa ospital, eskwelahan, at hukuman. Bawal bumusina maliban sa tunay na emergency.",
            safetyTip = "Rely on defensive driving, safe following distances, and courteous yielding instead of the horn.",
            safetyTipFil = "Umasa sa maingat na pagpapatakbo at ligtas na distansya kaysa sa pagbusina.",
            officialReference = "DPWH Highway Safety Standards / Local Anti-Noise Ordinances"
        ),
        // Q28: Dedicated Sign 20 - PARKING PERMITTED
        QuizQuestion(
            id = 28,
            question = "A blue square informative sign displays a prominent white letter 'P'. What does this sign convey to drivers?",
            options = listOf(
                "Pedestrian priority lane",
                "Authorized parking area where vehicles may park in accordance with designated bays and local rules",
                "Police station ahead",
                "Public utility vehicle terminal with passenger loading only"
            ),
            correctAnswerIndex = 1,
            questionFil = "May asul na parisukat na may puting letrang 'P'. Ano ang ipinapahiwatig nito sa mga drayber?",
            optionsFil = listOf(
                "Linya para sa pedestrian lamang",
                "Itinalagang lugar ng paradahan kung saan maaaring pumarada sa loob ng linya",
                "Estasyon ng pulis sa unahan",
                "Terminal ng sasakyang pampubliko para sa sakayan lamang"
            ),
            imageRes = MasterSignDatabase.SIGN_MEDIUM_20.imageRes,
            imageDescription = "PARKING PERMITTED blue square informative sign with bold white letter P (DPWH I3-1)",
            imageDescriptionFil = "PARKING PERMITTED na asul na karatula na may letrang P",
            explanation = "A Parking Permitted informative sign indicates an authorized parking bay or facility where motor vehicles may lawfully park.",
            explanationFil = "Nagpapakita ito ng awtorisadong paradahan kung saan legal na makakapagparada ang mga sasakyan.",
            safetyTip = "Always park within the marked stall lines and avoid encroaching onto sidewalks or accessibility ramps.",
            safetyTipFil = "Pumarada sa loob ng mga linya at huwag humarang sa rampa ng may kapansanan.",
            officialReference = "DPWH Highway Safety Standards / LTO Driver's Manual"
        ),
        // Q29: Dedicated Sign 21 - ROUNDABOUT AHEAD
        QuizQuestion(
            id = 29,
            question = "A yellow diamond warning sign shows circular arrows arranged in a clockwise rotary loop. What does it warn of?",
            options = listOf(
                "A continuous sharp curve requiring a U-turn",
                "A roundabout (rotunda) ahead where entering traffic must yield to vehicles already inside the circulatory roadway",
                "A multi-lane detour through a construction bypass",
                "A winding mountain pass with falling rocks"
            ),
            correctAnswerIndex = 1,
            questionFil = "May dilaw na diamond warning sign na may pabilog na mga palaso. Saan ito nagbababala?",
            optionsFil = listOf(
                "Tuluy-tuloy na kurbada kung saan kailangang mag-U-turn",
                "Rotunda (roundabout) sa unahan kung saan ang papasok ay dapat magbigay-daan sa mga nasa loob na ng rotonda",
                "Pansamantalang detour sa ginagawang kalsada",
                "Paliko-likong daan sa bundok na may bumabagsak na bato"
            ),
            imageRes = MasterSignDatabase.SIGN_MEDIUM_21.imageRes,
            imageDescription = "ROUNDABOUT AHEAD yellow diamond warning sign with circular arrows (DPWH W2-5)",
            imageDescriptionFil = "ROUNDABOUT AHEAD na dilaw na babalang karatula na may pabilog na palaso",
            explanation = "A Roundabout Ahead sign prepares drivers to slow down and observe the rotary rule: traffic entering the rotunda must yield to circulating traffic on the left.",
            explanationFil = "Nagbababala ito sa darating na rotunda. Ang mga papasok pa lamang ay dapat magbigay-daan sa mga umiikot na sa loob.",
            safetyTip = "Choose your entry lane before reaching the roundabout based on your desired exit.",
            safetyTipFil = "Pumili ng tamang linya bago pumasok sa rotunda depende sa iyong lalabasan.",
            officialReference = "DPWH Highway Safety Standards / LTO Frontline Driver's Manual"
        ),
        // Q30: Dedicated Sign 22 - SOLID CENTERLINE
        QuizQuestion(
            id = 30,
            question = "You are driving on a two-way provincial highway and observe a SOLID SINGLE WHITE OR YELLOW CENTERLINE painted on the pavement. What is the rule?",
            options = listOf(
                "Overtaking across the solid centerline is strictly prohibited",
                "Overtaking is permitted at any time if you flash high beams",
                "You may cross the line freely to overtake tricycles or agricultural vehicles",
                "The line indicates a designated bicycle lane"
            ),
            correctAnswerIndex = 0,
            questionFil = "Nagmamaneho ka sa provincial highway at nakakita ng SOLID SINGLE CENTERLINE sa kalsada. Ano ang patakaran?",
            optionsFil = listOf(
                "Mahigpit na ipinagbabawal ang pag-overtake o pagtawid sa linyang ito",
                "Pinapayagan ang pag-overtake basta mag-flash ng high beam",
                "Maaaring tumawid para mag-overtake sa traysikel o kuliglig",
                "Ipinapahiwatig nito na linya ito para sa bisikleta"
            ),
            imageRes = MasterSignDatabase.SIGN_MEDIUM_22.imageRes,
            imageDescription = "SOLID SINGLE CENTERLINE pavement marking on two-lane roadway (DPWH PM-1)",
            imageDescriptionFil = "SOLID SINGLE CENTERLINE na guhit sa kalsada",
            explanation = "Under DPWH Pavement Marking Standards and R.A. 4136, a solid single centerline indicates that crossing over the line to overtake another vehicle is illegal due to sight restrictions.",
            explanationFil = "Ayon sa pamantayan ng DPWH, bawal tumawid o mag-overtake kapag buo ang guhit sa gitna ng kalsada dahil delikado ang paningin sa kasalubong.",
            safetyTip = "Wait until the pavement marking transitions into a broken line before considering an overtaking maneuver.",
            safetyTipFil = "Maghintay hanggang sa maging putol-putol ang linya bago mag-overtake.",
            officialReference = "DPWH Pavement Marking Manual / R.A. 4136 Sec. 39"
        ),

        // --- 10 DRIVING SCENARIOS (IDs 31..40) ---
        // Q31: Driving Scenario 1 - Rotary / Roundabout navigation
        QuizQuestion(
            id = 31,
            question = "You are approaching a busy rotunda (roundabout) in a city. Another car is already circling inside the roundabout directly ahead of your entry point. What is the correct defensive driving action?",
            options = listOf(
                "Accelerate into the roundabout so the other vehicle is forced to yield to you",
                "Slow down or stop before entering, yielding to the circulating vehicle on your left",
                "Honk loudly and enter side-by-side with the circulating vehicle",
                "Turn right immediately onto the pedestrian sidewalk"
            ),
            correctAnswerIndex = 1,
            questionFil = "Papalapit ka sa abalang rotunda. May kotseng umiikot na sa loob sa tapat ng papasukan mo. Ano ang tamang aksyon?",
            optionsFil = listOf(
                "Bilisan ang pagpasok para mapilitan itong magbigay-daan sa iyo",
                "Magbagal o huminto bago pumasok, at magbigay-daan sa sasakyang nasa loob na sa iyong kaliwa",
                "Bumusina nang malakas at sumabay sa tabi ng umiikot na sasakyan",
                "Kumaliwa agad at dumaan sa bangketa ng pedestrian"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "In Philippine traffic law and standard roundabout rules, vehicles entering the rotunda must yield right-of-way to vehicles already circulating within the roundabout.",
            explanationFil = "Sa patakaran ng rotunda, ang papasok pa lamang ay dapat magbigay-daan sa mga sasakyang umiikot na sa loob.",
            safetyTip = "Never stop inside a rotunda once entered; keep moving smoothly until your exit.",
            safetyTipFil = "Huwag huminto sa loob ng rotunda kapag nakapasok na; tuluy-tuloy na umikot hanggang sa lalabasan.",
            officialReference = "LTO Frontline Driver's Manual Vol. 1 (Roundabout Rules)"
        ),
        // Q32: Driving Scenario 2 - Merging onto expressways
        QuizQuestion(
            id = 32,
            question = "You are entering an expressway via an on-ramp and acceleration lane. How should you merge into the mainline traffic stream?",
            options = listOf(
                "Come to a complete stop at the end of the ramp and wait for an empty highway",
                "Use the acceleration lane to match the cruising speed of expressway traffic, check mirrors and blind spots, signal, and merge smoothly into an open gap",
                "Cut abruptly across the painted gore area directly into the fast lane",
                "Force your way into the travel lane because merging vehicles have right-of-way"
            ),
            correctAnswerIndex = 1,
            questionFil = "Papasok ka sa expressway sa pamamagitan ng acceleration lane. Paano ka dapat sumama sa daloy ng trapiko?",
            optionsFil = listOf(
                "Ganap na huminto sa dulo ng rampa at maghintay hanggang maubos ang sasakyan",
                "Gamitin ang acceleration lane upang itugma ang bilis, tingnan ang salamin at blind spot, mag-signal, at maayos na pumasok sa bakanteng espasyo",
                "Biglang tumawid sa painted gore patungo sa pinakamabilis na linya",
                "Ipagpilitan ang pagpasok dahil ang papasok ang may karapatan sa daan"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Acceleration lanes exist to allow entering vehicles to match highway speed before merging safely into through traffic without causing braking behind.",
            explanationFil = "Ang acceleration lane ay ginawa para mapantayan ang bilis ng mga sasakyan sa expressway bago ligtas na lumipat ng linya.",
            safetyTip = "Avoid coming to a dead stop in the acceleration lane unless blocked by bumper-to-bumper gridlock.",
            safetyTipFil = "Iwasang huminto nang tuluyan sa acceleration lane upang hindi mabangga sa likod.",
            officialReference = "DPWH Expressway Design Guidelines / LTO Driver's Manual"
        ),
        // Q33: Driving Scenario 3 - Driving in sudden tropical downpour
        QuizQuestion(
            id = 33,
            question = "While driving at 60 km/h, a sudden heavy tropical downpour begins, causing deep puddles and zero visibility. What is the safest course of action?",
            options = listOf(
                "Turn on your four-way hazard flashers and continue driving at 60 km/h",
                "Gradually reduce speed, turn on low-beam headlights, increase following distance to at least 4 seconds, and pull over safely if visibility drops below safe levels",
                "Brake aggressively and stop immediately in the middle of the travel lane",
                "Switch on high beams to penetrate through the falling rain sheets"
            ),
            correctAnswerIndex = 1,
            questionFil = "Habang tumatakbo sa 60 km/h, biglang bumuhos ang napakalakas na ulan na nagdulot ng baha at kawalan ng paningin. Ano ang pinakaligtas na gawin?",
            optionsFil = listOf(
                "Buksan ang hazard lights at ipagpatuloy ang takbong 60 km/h",
                "Dahan-dahang magbawas ng bilis, buksan ang low beam, dagdagan ang distansya sa 4 na segundo, at ligtas na tumabi kung zero visibility na",
                "Biglang magpreno at huminto sa gitna mismo ng linya",
                "Buksan ang high beam upang tagusin ang malakas na ulan"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Rain reduces tire friction and increases stopping distances. Using low beams illuminates the road without blinding reflective glare. Never use hazard lights while moving as it disables turn signals.",
            explanationFil = "Nagdudulot ng madulas na kalsada ang ulan. Gamitin ang low beam at huwag gamitin ang hazard lights habang umaandar.",
            safetyTip = "Hazard lights while moving create confusion and conceal turn signals. Reserve them for stationary emergencies.",
            safetyTipFil = "Ang hazard lights ay para lamang sa nakatigil na emergency, hindi habang umaandar sa ulan.",
            officialReference = "LTO Frontline Driver's Manual (Severe Weather Driving)"
        ),
        // Q34: Driving Scenario 4 - Responding to a yellow traffic light
        QuizQuestion(
            id = 34,
            question = "You are approaching an intersection at 40 km/h and the steady green traffic signal changes to STEADY YELLOW. What is the legally correct action under Philippine traffic rules?",
            options = listOf(
                "Step hard on the accelerator to beat the red light",
                "Come to a safe, controlled stop before the stop line, unless you are already too close to stop safely without risking a rear-end collision",
                "Sound your horn and swerve into the pedestrian crosswalk",
                "Immediately engage the handbrake while maintaining accelerator pressure"
            ),
            correctAnswerIndex = 1,
            questionFil = "Papalapit ka sa interseksyon sa 40 km/h at ang berdeng ilaw ay naging DILAW. Ano ang tamang legal na aksyon?",
            optionsFil = listOf(
                "Apakan nang madiin ang silinyador para maunahan ang pulang ilaw",
                "Ligtas at maayos na huminto bago ang stop line, maliban na lamang kung masyado nang malapit at magdudulot ng banggaan sa likod kapag nagpreno",
                "Bumusina at lumihis papunta sa pedestrian lane",
                "Agad hilain ang handbrake habang nakaapak sa silinyador"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "A steady yellow signal warns that the red light is imminent. Drivers must stop before the line unless stopping cannot be accomplished with safety.",
            explanationFil = "Ang dilaw na ilaw ay nagbabala na magpupula na. Dapat huminto bago ang linya kung kakayanin nang ligtas.",
            safetyTip = "Never accelerate on yellow. If you have crossed the stop line when the light changes, proceed through the junction steadily.",
            safetyTipFil = "Huwag bilisan sa dilaw na ilaw. Kung nakatawid na sa linya, tuluy-tuloy na lumabas sa kanto.",
            officialReference = "DPWH Traffic Signal Regulations / R.A. 4136"
        ),
        // Q35: Driving Scenario 5 - Handling a front-tire blowout
        QuizQuestion(
            id = 35,
            question = "While cruising at 80 km/h on an open highway, your front right tire suddenly blows out with a loud bang. What should you do to maintain control?",
            options = listOf(
                "Slam on the brakes with maximum force and jerk the wheel to the left",
                "Grip the steering wheel firmly with both hands, ease off the accelerator smoothly, avoid hard braking, and steer gently to the shoulder once the vehicle slows",
                "Shift the transmission immediately into Reverse or Park",
                "Pull the emergency handbrake as hard as possible"
            ),
            correctAnswerIndex = 1,
            questionFil = "Habang tumatakbo sa 80 km/h sa highway, biglang sumabog ang kanang gulong sa harap. Ano ang dapat gawin upang mapanatili ang kontrol?",
            optionsFil = listOf(
                "Magpreno nang buong lakas at biglang kabigin ang manibela pakaliwa",
                "Hawakan nang mahigpit ang manibela ng dalawang kamay, marahang alisin ang paa sa silinyador, iwasan ang biglaang pagpreno, at dahan-dahang tumabi sa shoulder",
                "Agad ikambyo sa Reverse o Park",
                "Hilain ang handbrake nang buong lakas"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Hard braking during a blowout pulls the vehicle uncontrollably toward the side of the blown tire. Grip the steering wheel firmly, coast down in speed, and brake gently only after control is stable.",
            explanationFil = "Ang biglang pagpreno kapag sumabog ang gulong ay magpapakabig sa sasakyan. Mahigpit na hawakan ang manibela at dahan-dahang magbagal.",
            safetyTip = "Maintain correct tire pressure weekly to prevent catastrophic sidewall blowouts from under-inflation.",
            safetyTipFil = "Suriin ang hangin ng gulong linggu-linggo upang maiwasan ang pagsabog nito sa biyahe.",
            officialReference = "LTO Frontline Driver's Manual (Emergency Procedures)"
        ),
        // Q36: Driving Scenario 6 - Uphill parking with a curb
        QuizQuestion(
            id = 36,
            question = "When parking your manual or automatic vehicle facing UPHILL along a street with an elevated concrete curb, how should you orient your front wheels?",
            options = listOf(
                "Turn front wheels toward the curb (to the right)",
                "Turn front wheels away from the curb (to the left), letting the back of the tire rest gently against the curb",
                "Keep front wheels pointed perfectly straight ahead",
                "Turn wheels back and forth until the steering lock engages"
            ),
            correctAnswerIndex = 1,
            questionFil = "Kapag pumarada nang PAAKYAT (uphill) sa kalsadang may mataas na bangketa (curb), paano mo dapat ipihit ang gulong sa unahan?",
            optionsFil = listOf(
                "Ipihit ang gulong papunta sa bangketa (pakanan)",
                "Ipihit ang gulong palayo sa bangketa (pakaliwa), upang sumandal ang likod ng gulong sa bangketa kung sakaling umatras",
                "Panatilihing diretso ang mga gulong",
                "Ipihit nang pabalik-balik hanggang mag-lock ang manibela"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "When parked facing uphill with a curb, turn wheels away from the curb (left). If brakes slip, the rolling vehicle's front tire will catch the curb and prevent rolling backward down the hill.",
            explanationFil = "Kapag paakyat at may bangketa, ipihit ang gulong palayo sa bangketa (pakaliwa) para sumabit ang gulong kapag nagkaaberya ang preno.",
            safetyTip = "Always engage the parking brake firmly and leave manual transmissions in 1st gear (or Park in automatics).",
            safetyTipFil = "Laging gamitin ang handbrake at iwan sa 1st gear o Park ang kambyo.",
            officialReference = "R.A. 4136 Sec. 46 / LTO Driver's Manual"
        ),
        // Q37: Driving Scenario 7 - Night driving high-beam courtesy
        QuizQuestion(
            id = 37,
            question = "You are driving at night with your high-beam headlights on. An oncoming vehicle approaches within 200 meters. What does Philippine traffic courtesy and law require?",
            options = listOf(
                "Keep high beams on so you can clearly see the road center",
                "Dim headlights to low beam immediately to avoid dazzling and temporarily blinding the oncoming driver",
                "Flash high beams rapidly until the other car pulls over",
                "Turn off headlights and use hazard lights only"
            ),
            correctAnswerIndex = 1,
            questionFil = "Nagmamaneho ka sa gabi na nakabukas ang high beam. May paparating na sasakyan sa loob ng 200 metro. Ano ang hinihingi ng batas at tamang asal?",
            optionsFil = listOf(
                "Panatilihin ang high beam para malinaw mong makita ang daan",
                "Agad ibaba sa low beam ang ilaw upang hindi masilaw at mabulag ang kasalubong na drayber",
                "Mag-flash nang mabilis hanggang sa tumabi ang kabilang sasakyan",
                "Patayin ang headlight at mag-hazard na lamang"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Under R.A. 4136, drivers must dim high beams to low beams when within 200 meters of oncoming traffic, as well as when following closely behind another car.",
            explanationFil = "Ayon sa batas, dapat ibaba sa low beam ang ilaw kapag may kasalubong sa loob ng 200 metro upang hindi makasilaw.",
            safetyTip = "If an oncoming driver fails to dim their lights, look down toward the right fog line rather than staring into their beams.",
            safetyTipFil = "Kung hindi nagbaba ng ilaw ang kasalubong, tumingin sa kanang puting guhit ng kalsada para hindi masilaw.",
            officialReference = "R.A. 4136 Sec. 34(c) / LTO Frontline Driver's Manual"
        ),
        // Q38: Driving Scenario 8 - Navigating a multi-lane intersection left turn
        QuizQuestion(
            id = 38,
            question = "You intend to turn left at an upcoming multi-lane signalized intersection. When should you position your vehicle in the designated left-turn lane?",
            options = listOf(
                "Swerve across from the rightmost lane at the last 5 meters",
                "Signal your intention and move safely into the designated left-turn lane at least 30 meters before the intersection",
                "Wait in the straight-through center lane and turn left when the light goes green",
                "Overtake turning traffic on the left shoulder before turning"
            ),
            correctAnswerIndex = 1,
            questionFil = "Balak mong kumaliwa sa darating na malaking interseksyon. Kailan ka dapat pumuwesto sa linyang pakaliwa?",
            optionsFil = listOf(
                "Biglang lumipat mula sa kanang linya sa huling 5 metro",
                "Mag-signal at ligtas na lumipat sa linyang pakaliwa nang hindi bababa sa 30 metro bago ang kanto",
                "Maghintay sa gitnang linya at biglang kumaliwa kapag nag-green ang ilaw",
                "Mag-overtake sa kaliwang bangketa bago kumaliwa"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Under R.A. 4136 Section 44, drivers planning to turn must signal and position their vehicles in the proper turning lane at least 30 to 50 meters prior to the intersection.",
            explanationFil = "Dapat mag-signal at pumuwesto sa tamang linya nang hindi bababa sa 30 metro bago ang kanto upang maging maayos ang daloy.",
            safetyTip = "Never cut across multiple lanes at the last second. If you miss your lane, proceed straight and make a safe U-turn.",
            safetyTipFil = "Huwag biglang kumabig sa huling sandali. Dumiretso na lamang at mag-U-turn kung lumampas.",
            officialReference = "R.A. 4136 Sec. 44 / DPWH Highway Safety Standards"
        ),
        // Q39: Driving Scenario 9 - Approaching a broken-down vehicle with an EWD
        QuizQuestion(
            id = 39,
            question = "Ahead on the highway shoulder, you spot a stationary truck with an Early Warning Device (reflective triangle) set up behind it. How should you react?",
            options = listOf(
                "Speed up to pass before the truck moves",
                "Slow down, move away from the disabled vehicle by shifting lanes if clear, and watch for mechanics or passengers on foot",
                "Stop directly behind the triangle and wait",
                "Honk repeatedly while passing inches from the truck"
            ),
            correctAnswerIndex = 1,
            questionFil = "Sa unahan sa shoulder ng highway, may nakitang sirang trak na may nakatayong Early Warning Device (tatsulok) sa likod. Paano ka dapat tumugon?",
            optionsFil = listOf(
                "Bilisan para maunahan bago gumalaw ang trak",
                "Magbagal, lumayo sa sirang sasakyan sa pamamagitan ng paglipat ng linya kung libre, at magmatyag sa mga taong nagkukumpuni sa paligid",
                "Huminto sa mismong likod ng tatsulok at maghintay",
                "Bumusina nang paulit-ulit habang dumidikit sa trak"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "The presence of an Early Warning Device signals a hazardous disabled vehicle with people potentially working nearby. Drivers must reduce speed and provide a safe lateral buffer.",
            explanationFil = "Ang pagkakaroon ng EWD ay hudyat na may sirang sasakyan at mga taong nag-aayos. Magbagal at magbigay ng ligtas na espasyo.",
            safetyTip = "Give disabled vehicles at least 1 meter of side clearance to protect pedestrians on the roadside.",
            safetyTipFil = "Mag-iwan ng hindi bababa sa 1 metrong distansya sa gilid ng sirang sasakyan.",
            officialReference = "LOI 229 / LTO Frontline Driver's Manual"
        ),
        // Q40: Driving Scenario 10 - Rural pedestrian and livestock caution
        QuizQuestion(
            id = 40,
            question = "Driving through an unlit rural barangay road at dusk, you notice people walking on the unpaved shoulder without reflective clothing. What is your best defensive response?",
            options = listOf(
                "Rely solely on high beams and sound horn every 10 seconds",
                "Reduce speed to a pace that permits stopping well within your clear headlight range, and maintain a generous lateral safety cushion",
                "Overtake on the left side at high speed to clear the rural area quickly",
                "Drive in the center of the road and ignore the pedestrians"
            ),
            correctAnswerIndex = 1,
            questionFil = "Bumabagtas ka sa madilim na kalsada sa barangay sa dapit-hapon at may nakitang mga naglalakad sa tabi na walang reflector. Ano ang pinakamahusay na tugon?",
            optionsFil = listOf(
                "Umasa sa high beam at bumusina bawat 10 segundo",
                "Magbagal sa bilis na kayang huminto sa abot ng iyong ilaw, at magpanatili ng malaking puwang sa pagitan mo at ng mga naglalakad",
                "Mabilis na mag-overtake sa kaliwa para makaalis agad sa lugar",
                "Pumunta sa gitna ng daan at balewalain ang mga naglalakad"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Rural roads frequently lack sidewalks and street lighting. Drivers must never 'outrun their headlights'—speed must allow a full stop within the visible illuminated roadway.",
            explanationFil = "Kadalasan ay walang bangketa sa mga baryo. Ang bilis ay dapat sapat lamang upang makahinto sa abot ng liwanag ng headlight.",
            safetyTip = "Expect farm animals, bicycles without lights, and pedestrians on rural roads after dark.",
            safetyTipFil = "Mag-ingat sa mga hayop, bisikletang walang ilaw, at taong naglalakad sa gabi sa probinsya.",
            officialReference = "LTO Frontline Driver's Manual (Rural Road Safety)"
        )
    )

    // =========================================================================
    //  HARD LEVEL (IDs 41..60) - 8 Dedicated Signs/Markings + 12 Advanced Scenarios
    // =========================================================================
    val hardQuestions: List<QuizQuestion> = listOf(
        // Q41: Dedicated Sign 23 - SHARP CURVE
        QuizQuestion(
            id = 41,
            question = "A yellow diamond warning sign depicts a 90-degree sharply angled arrow to the right. What critical action must you execute?",
            options = listOf(
                "Maintain cruising speed and brake while in the sharpest apex of the bend",
                "Brake and decelerate to a safe cornering speed BEFORE entering the curve, then gently accelerate through the exit",
                "Shift into neutral and let gravity carry the vehicle through the curve",
                "Swerve into the opposing lane to straighten out the curve"
            ),
            correctAnswerIndex = 1,
            questionFil = "May dilaw na diamond warning sign na may matalim na 90-degree na palasong pakanan. Anong kritikal na aksyon ang dapat gawin?",
            optionsFil = listOf(
                "Panatilihin ang bilis at magpreno sa mismong gitna ng kurbada",
                "Magpreno at magbagal sa ligtas na bilis BAGO pumasok sa kurbada, saka dahan-dahang mag-gas palabas sa kanto",
                "I-neutral ang kambyo at hayaan ang gravity na magpaliko sa sasakyan",
                "Lumipat sa kabilang linya para ituwid ang kurbada"
            ),
            imageRes = MasterSignDatabase.SIGN_HARD_23.imageRes,
            imageDescription = "SHARP CURVE TO RIGHT yellow diamond warning sign with 90-degree arrow (DPWH W1-1)",
            imageDescriptionFil = "SHARP CURVE na dilaw na babalang karatula",
            explanation = "Under DPWH and LTO standards, braking hard inside a sharp curve generates extreme lateral inertia, risking tire slip or rollover. Always scrub speed before entry.",
            explanationFil = "Ang pagpreno sa gitna ng matalim na kurbada ay nagdudulot ng pagdulas o pagbaligtad. Laging magbawas ng bilis bago pumasok sa kurbada.",
            safetyTip = "Slow in, smooth out. Never cross into the opposing lane on blind curves.",
            safetyTipFil = "Mabagal sa pagpasok, banayad sa paglabas. Huwag kailanman lumampas sa kabilang linya.",
            officialReference = "DPWH Highway Safety Standards / LTO Advanced Driving Manual"
        ),
        // Q42: Dedicated Sign 24 - ROAD NARROWS AHEAD
        QuizQuestion(
            id = 42,
            question = "A yellow diamond warning sign illustrates two road boundary lines angling inward from both sides. What does this warn?",
            options = listOf(
                "The road ahead splits into two separate dual highways",
                "The carriageway ahead narrows significantly; drivers must adjust lateral positioning and prepare to yield or merge safely",
                "A bridge ahead has no weight limit restrictions",
                "Passing lanes are being added on both sides"
            ),
            correctAnswerIndex = 1,
            questionFil = "May dilaw na diamond warning sign na nagpapakita ng dalawang linyang papakipot mula sa magkabilang gilid. Ano ang babala nito?",
            optionsFil = listOf(
                "Ang kalsada ay mahahati sa dalawang magkahiwalay na highway",
                "Kikipot ang kalsada sa unahan; dapat mag-ingat sa puwesto at maghandang magbigay-daan o sumama sa linya",
                "Ang tulay sa unahan ay walang limitasyon sa bigat",
                "Magkakaroon ng karagdagang linya sa magkabilang gilid"
            ),
            imageRes = MasterSignDatabase.SIGN_HARD_24.imageRes,
            imageDescription = "ROAD NARROWS AHEAD yellow diamond warning sign with tapering side borders (DPWH W3-1)",
            imageDescriptionFil = "ROAD NARROWS AHEAD na dilaw na babalang karatula",
            explanation = "A Road Narrows sign warns that pavement width will contract ahead, requiring drivers to merge, decrease speed, and avoid side-by-side driving.",
            explanationFil = "Nagbababala ito na kikipot ang lapad ng kalsada, kaya dapat magbagal at huwag magpatakbo nang magkatabi.",
            safetyTip = "Do not attempt an overtaking maneuver when approaching a narrowed roadway or bottleneck.",
            safetyTipFil = "Huwag magtangkang mag-overtake bago pumasok sa kumikipot na kalsada.",
            officialReference = "DPWH Highway Safety Standards / LTO Driver's Manual"
        ),
        // Q43: Dedicated Sign 25 - STEEP DESCENT (HILL)
        QuizQuestion(
            id = 43,
            question = "A yellow diamond warning sign shows a truck silhouette descending a steep incline. What is the most critical driving technique to prevent brake fade?",
            options = listOf(
                "Rely solely on foot brakes while keeping transmission in high gear",
                "Downshift to a lower gear to utilize engine braking, and apply foot brakes intermittently rather than riding them continuously",
                "Turn off the engine to reduce vehicle momentum",
                "Shift into neutral and pump the brake pedal continuously"
            ),
            correctAnswerIndex = 1,
            questionFil = "May dilaw na diamond sign na nagpapakita ng trak na pababa sa matarik na kalsada. Ano ang pinakamahalagang pamamaraan para hindi mawalan ng preno (brake fade)?",
            optionsFil = listOf(
                "Umasa lamang sa preno sa paa habang nasa mataas na kambyo",
                "Mag-downshift sa mababang kambyo upang gamitin ang engine brake, at magpreno lamang nang paulit-ulit imbes na ibabad ang paa sa preno",
                "Patayin ang makina para mabawasan ang takbo",
                "I-neutral ang kambyo at paulit-ulit na bombahin ang preno"
            ),
            imageRes = MasterSignDatabase.SIGN_HARD_25.imageRes,
            imageDescription = "STEEP DESCENT yellow diamond warning sign depicting truck on steep downward gradient (DPWH W5-1)",
            imageDescriptionFil = "STEEP DESCENT na dilaw na babalang karatula na may trak sa pababang daan",
            explanation = "Riding foot brakes down long mountain descents overheats brake fluid and pads, causing total brake fade. Shifting into low gear utilizes engine compression braking to maintain safe speed.",
            explanationFil = "Ang pagbabad sa preno pababa ng bundok ay nagiging sanhi ng sobrang init at pagkawala ng preno (brake fade). Gamitin ang mababang kambyo para sa engine brake.",
            safetyTip = "Engage low gear before starting down the steep slope, not midway down when speed is already excessive.",
            safetyTipFil = "Magkambyo sa mababang gear bago pa man simulan ang pagbaba sa matarik na daan.",
            officialReference = "DPWH Highway Safety Standards / LTO Mountain Driving Guidelines"
        ),
        // Q44: Dedicated Sign 26 - RAILWAY LEVEL CROSSING
        QuizQuestion(
            id = 44,
            question = "A yellow diamond warning sign shows a steam locomotive silhouette. What is required when approaching an uncontrolled railway crossing?",
            options = listOf(
                "Speed up to cross tracks quickly before the train gate lowers",
                "Slow down, look in both directions, listen for train whistles, and stop if a train is approaching within sight or sound",
                "Stop directly on top of the tracks to check both directions",
                "Honk loudly and proceed across without slowing down"
            ),
            correctAnswerIndex = 1,
            questionFil = "May dilaw na diamond warning sign na nagpapakita ng tren. Ano ang kinakailangan kapag papalapit sa tawiran ng riles na walang bantay?",
            optionsFil = listOf(
                "Bilisan para makatawid bago bumaba ang harang",
                "Magbagal, lumingon sa magkabilang direksyon, makinig sa pito ng tren, at huminto kung may paparating na tren",
                "Huminto sa mismong ibabaw ng riles para tumingin",
                "Bumusina nang malakas at dumiretso nang hindi nagbabagal"
            ),
            imageRes = MasterSignDatabase.SIGN_HARD_26.imageRes,
            imageDescription = "RAILWAY LEVEL CROSSING yellow diamond warning sign with train engine silhouette (DPWH W7-1)",
            imageDescriptionFil = "RAILWAY LEVEL CROSSING na dilaw na babalang karatula na may tren",
            explanation = "Under R.A. 4136 Section 42(d), drivers approaching a railway grade crossing must bring their vehicles to a complete halt if a train gives warning signals or is in hazardous proximity.",
            explanationFil = "Ayon sa R.A. 4136 Sec. 42(d), dapat huminto ang sasakyan kapag may paparating na tren bago tumawid sa riles.",
            safetyTip = "Never stop on the tracks. Ensure there is enough space on the other side of the crossing for your entire vehicle before entering.",
            safetyTipFil = "Huwag kailanman huminto sa ibabaw ng riles. Siguraduhing may espasyo sa kabila bago tumawid.",
            officialReference = "R.A. 4136 Sec. 42(d) / DPWH Highway Safety Standards"
        ),
        // Q45: Dedicated Sign 27 - NO STOPPING ANYTIME
        QuizQuestion(
            id = 45,
            question = "A circular sign features a blue disc surrounded by a red border with a bold RED DIAGONAL CROSS (X). What does this sign strictly mandate?",
            options = listOf(
                "Parking is allowed for 15 minutes only",
                "No stopping at any time for any reason, including loading or unloading passengers or cargo",
                "Stopping is permitted during nighttime hours only",
                "Yield right-of-way to crossing pedestrian traffic"
            ),
            correctAnswerIndex = 1,
            questionFil = "May bilugang asul na karatula na may pulang gilid at may PULANG EKIS (X) sa gitna. Ano ang mahigpit na ipinag-uutos nito?",
            optionsFil = listOf(
                "Maaaring pumarada nang 15 minuto lamang",
                "Bawal huminto sa anumang oras sa anumang dahilan, kabilang ang pagbaba o pagsakay ng pasahero",
                "Pinapayagan ang paghinto sa gabi lamang",
                "Magbigay-daan sa mga tumatawid na pedestrian"
            ),
            imageRes = MasterSignDatabase.SIGN_HARD_27.imageRes,
            imageDescription = "NO STOPPING ANYTIME circular regulatory sign with red border and red diagonal cross X (DPWH R5-3)",
            imageDescriptionFil = "NO STOPPING ANYTIME na bilog na karatula na may pulang ekis",
            explanation = "A NO STOPPING sign is more restrictive than NO PARKING. Even bringing a vehicle to a momentary standstill to drop off a passenger is a violation.",
            explanationFil = "Ang NO STOPPING ay mas mahigpit kaysa No Parking. Kahit saglitang pagbaba ng pasahero ay mahigpit na ipinagbabawal dito.",
            safetyTip = "Never stop in a No Stopping zone to pick up hitchhikers or answer phone calls; pull into an authorized parking bay.",
            safetyTipFil = "Huwag huminto sa No Stopping zone upang sagutin ang telepono; humanap ng tamang paradahan.",
            officialReference = "DPWH Highway Safety Standards / R.A. 4136 Sec. 46"
        ),
        // Q46: Dedicated Sign 28 - EARLY WARNING DEVICE (EWD)
        QuizQuestion(
            id = 46,
            question = "Under Philippine Letter of Instruction No. 229, when your motor vehicle breaks down or is stalled on a public highway, where must you position your Early Warning Devices (EWD)?",
            options = listOf(
                "Directly on the vehicle's roof and hood",
                "At least 4 meters in front of and at least 4 meters behind the stalled vehicle (extended to 50–100 m on high-speed expressways)",
                "Inside the vehicle's rear windshield",
                "At least 500 meters down the highway"
            ),
            correctAnswerIndex = 1,
            questionFil = "Ayon sa LOI 229 sa Pilipinas, kapag nasiraan ang sasakyan sa highway, saan dapat ilagay ang Early Warning Device (EWD)?",
            optionsFil = listOf(
                "Sa mismong bubong at hood ng sasakyan",
                "Hindi bababa sa 4 na metro sa harap at 4 na metro sa likod ng sasakyan (50 hanggang 100 metro sa expressways)",
                "Sa loob sa likod ng salamin",
                "Nasa 500 metro ang layo sa kalsada"
            ),
            imageRes = MasterSignDatabase.SIGN_HARD_28.imageRes,
            imageDescription = "EARLY WARNING DEVICE (EWD) triangular reflective safety warning device (LOI 229 / LTO)",
            imageDescriptionFil = "EARLY WARNING DEVICE (EWD) na tatsulok na reflectorized warning sign",
            explanation = "LOI 229 mandates that all motor vehicles carry a pair of triangular Early Warning Devices, placed at least 4 meters in front and rear of stalled vehicles to alert oncoming traffic.",
            explanationFil = "Inaatas ng LOI 229 ang paglalagay ng EWD nang hindi bababa sa 4 na metro sa harap at likod ng sirang sasakyan upang magbigay-babala sa iba.",
            safetyTip = "On high-speed expressways, set the rear triangle 50 to 100 meters back to account for highway stopping distances.",
            safetyTipFil = "Sa expressway, ilagay ang tatsulok nang 50 hanggang 100 metro sa likod dahil mabilis ang takbo ng mga sasakyan.",
            officialReference = "Letter of Instruction No. 229 / LTO Administrative Order"
        ),
        // Q47: Dedicated Sign 29 - HEIGHT RESTRICTION
        QuizQuestion(
            id = 47,
            question = "A circular regulatory sign with a red border features top and bottom inward-pointing black triangles flanking '4.2 m'. What does this sign indicate?",
            options = listOf(
                "The minimum speed is 42 km/h",
                "Vehicles with a total loaded height exceeding 4.2 meters are prohibited from passing under this overhead obstruction",
                "The road width is restricted to 4.2 meters",
                "Overpass bridge weight is limited to 4.2 metric tons"
            ),
            correctAnswerIndex = 1,
            questionFil = "May bilugang karatula na may pulang gilid na may tatsulok sa itaas at ibaba na nakatutok sa '4.2 m'. Ano ang ibig sabihin nito?",
            optionsFil = listOf(
                "Ang pinakamababang bilis ay 42 km/h",
                "Bawal dumaan ang sasakyang may kabuuang taas na lampas sa 4.2 metro sa ilalim ng tulay o overpass",
                "Ang lapad ng kalsada ay 4.2 metro lamang",
                "Ang bigat ng tulay ay limitado sa 4.2 metric tons"
            ),
            imageRes = MasterSignDatabase.SIGN_HARD_29.imageRes,
            imageDescription = "HEIGHT RESTRICTION regulatory sign with red border and vertical measurement 4.2m (DPWH R4-2)",
            imageDescriptionFil = "HEIGHT RESTRICTION na bilog na karatula na may sukat na 4.2m",
            explanation = "A Height Restriction regulatory sign prohibits vehicles whose vertical height (including cargo) exceeds the indicated clearance from entering tunnels, bridges, or overpasses.",
            explanationFil = "Ipinagbabawal ng karatula ang pagdaan ng sasakyang mas mataas kaysa sa nakasaad na sukat upang hindi sumabit sa tulay o kable.",
            safetyTip = "Always verify the height of roof racks, loaded furniture, or commercial containers before driving under low clearances.",
            safetyTipFil = "Alamin ang eksaktong taas ng iyong kargada bago dumaan sa ilalim ng mga tulay at overpass.",
            officialReference = "DPWH Highway Safety Standards / LTO Regulations"
        ),
        // Q48: Dedicated Sign 30 - DOUBLE SOLID YELLOW LINES
        QuizQuestion(
            id = 48,
            question = "You are driving along a multi-curve mountain highway marked with DOUBLE SOLID YELLOW CENTERLINES. Under what circumstances are you legally permitted to cross these lines to overtake a slow vehicle?",
            options = listOf(
                "When the vehicle ahead is traveling below 20 km/h",
                "Never; crossing double solid yellow centerlines to overtake is strictly prohibited in both directions at all times",
                "Only during daylight hours when you have at least 100 meters of clear sightline",
                "When following slow-moving agricultural machinery"
            ),
            correctAnswerIndex = 1,
            questionFil = "Bumabagtas ka sa kalsada na may DOUBLE SOLID YELLOW CENTERLINES. Kailan ka pinapayagang tumawid para mag-overtake?",
            optionsFil = listOf(
                "Kapag ang sasakyan sa unahan ay mabagal sa 20 km/h",
                "Hinding-hindi kailanman; ang pagtawid sa double yellow lines ay mahigpit na ipinagbabawal sa magkabilang direksyon sa lahat ng pagkakataon",
                "Sa araw lamang kung may 100 metrong malinaw na paningin",
                "Kapag sumusunod sa mabagal na kuliglig o traktora"
            ),
            imageRes = MasterSignDatabase.SIGN_HARD_30.imageRes,
            imageDescription = "DOUBLE SOLID YELLOW CENTERLINES road pavement marking prohibiting overtaking in both directions (DPWH PM-2)",
            imageDescriptionFil = "DOUBLE SOLID YELLOW CENTERLINES na guhit sa kalsada",
            explanation = "Under DPWH Pavement Marking Standards and R.A. 4136 Section 39, double solid yellow lines represent an absolute barrier; overtaking across them is strictly illegal for both directions.",
            explanationFil = "Ayon sa DPWH at R.A. 4136, ang double solid yellow line ay mahigpit na nagbabawal sa pag-overtake sa magkabilang direksyon nang walang eksepsyon.",
            safetyTip = "Violating double yellow lines is a leading cause of fatal head-on collisions in Philippine mountain corridors.",
            safetyTipFil = "Ang pag-overtake sa double yellow line ang pangunahing sanhi ng salpukan sa mga kalsada sa bundok.",
            officialReference = "DPWH Pavement Marking Standards / R.A. 4136 Sec. 39"
        ),

        // --- 12 ADVANCED DRIVING SCENARIOS (IDs 49..60) ---
        // Q49: Advanced Scenario 1 - Total hydraulic brake failure on descent
        QuizQuestion(
            id = 49,
            question = "While descending a mountain highway at 60 km/h, your foot brake pedal drops completely to the floorboard with zero resistance. What is the correct sequence to stop the vehicle?",
            options = listOf(
                "Turn off the ignition, shift into neutral, and jump out of the moving car",
                "Rapidly pump the brake pedal, progressively downshift through lower gears, carefully modulate the parking brake, and look for an escape ramp or uphill roadside bank",
                "Immediately yank the emergency handbrake at full force while in high gear",
                "Accelerate to clear the mountain descent as quickly as possible"
            ),
            correctAnswerIndex = 1,
            questionFil = "Habang bumababa sa bundok sa 60 km/h, biglang lumubog ang preno sa sahig at walang kapit. Ano ang tamang pagkakasunod-sunod ng aksyon para ihinto ang sasakyan?",
            optionsFil = listOf(
                "Patayin ang susi, i-neutral, at tumalon sa umaandar na kotse",
                "Mabilisang bombahin ang preno, sunod-sunod na magbaba ng kambyo (downshift), marahang gamitin ang handbrake, at maghanap ng pataas na gilid ng daan o escape ramp",
                "Biglang hilain nang todo ang handbrake habang nasa mataas na kambyo",
                "Bilisan para agad makababa sa bundok"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Pumping may restore residual hydraulic pressure. Downshifting utilizes engine compression to decelerate. Modulating the parking brake prevents rear-wheel lockup and spinouts.",
            explanationFil = "Ang pagbomba ay maaaring magbalik ng presyon. Ang pag-downshift ay nagpapabagal gamit ang makina, at ang maingat na handbrake ay umiiwas sa pag-ikot.",
            safetyTip = "Never turn off the ignition while moving, as it locks the steering column and removes power assist.",
            safetyTipFil = "Huwag kailanman patayin ang susi habang umaandar dahil magla-lock ang manibela.",
            officialReference = "LTO Frontline Driver's Manual (Severe Emergency Protocols)"
        ),
        // Q50: Advanced Scenario 2 - Severe hydroplaning skid control
        QuizQuestion(
            id = 50,
            question = "At 70 km/h on an expressway during rain, your steering wheel suddenly feels feather-light and the vehicle fails to respond to gentle steering (hydroplaning). How do you regain traction?",
            options = listOf(
                "Slam on the brakes hard and turn the steering wheel sharply back and forth",
                "Ease your foot off the accelerator smoothly, keep the steering wheel pointed in your intended direction of travel, and do not brake until tires regain contact with the pavement",
                "Pull the emergency handbrake instantly",
                "Shift into reverse to counter vehicle momentum"
            ),
            correctAnswerIndex = 1,
            questionFil = "Sa 70 km/h sa expressway habang umuulan, biglang gumaan ang manibela at hindi kumakapit ang gulong (hydroplaning). Paano maibabalik ang kapit sa kalsada?",
            optionsFil = listOf(
                "Biglang apakan ang preno at kabigin ang manibela nang mabilis",
                "Dahan-dahang alisin ang paa sa silinyador, panatilihing nakatutok ang manibela sa tamang direksyon, at huwag magpreno hanggang sa muling kumapit ang gulong sa semento",
                "Agad hilain ang emergency handbrake",
                "Ikambyo sa reverse para kontrahin ang takbo"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Hydroplaning occurs when water lifts the tires off the pavement. Hard braking or sharp steering while tires are riding on a water film will cause an uncontrollable violent spinout.",
            explanationFil = "Nangyayari ang hydroplaning kapag lumutang ang gulong sa tubig. Ang biglang pagpreno habang lumulutang ay magdudulot ng matinding pag-ikot.",
            safetyTip = "Check tire tread depths regularly. Worn tread grooves cannot channel standing water away from the contact patch.",
            safetyTipFil = "Siguraduhing makapal ang ukit ng gulong upang maitaboy nito ang tubig sa baha.",
            officialReference = "LTO Frontline Driver's Manual (Defensive Driving / Aquaplaning)"
        ),
        // Q51: Advanced Scenario 3 - Blind intersection with obstructed corners
        QuizQuestion(
            id = 51,
            question = "You are approaching an uncontrolled intersection where high walls and parked delivery vans completely block your view of cross-traffic. How must you proceed?",
            options = listOf(
                "Sound your horn and accelerate across before oncoming cross-traffic arrives",
                "Stop before the line, then inch forward centimeter-by-centimeter (creep and peep) until your sightline is clear before committing to proceed",
                "Enter in high gear to cross the danger zone as rapidly as possible",
                "Rely on crossing pedestrians to wave you through"
            ),
            correctAnswerIndex = 1,
            questionFil = "Papalapit ka sa interseksyon kung saan may mataas na pader at nakaparadang delivery van na ganap na humaharang sa iyong paningin. Paano ka dapat magpatuloy?",
            optionsFil = listOf(
                "Bumusina at bilisan ang pagtawid bago may dumating na sasakyan",
                "Huminto bago ang linya, saka dahan-dahang umusad nang patingin-tingin (creep and peep) hanggang sa makita nang malinaw ang kalsada bago tuluyang tumawid",
                "Bumilis sa mataas na kambyo para agad makalampas sa mapanganib na lugar",
                "Umasa sa kaway ng mga naglalakad sa kalsada"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "At blind corners, drivers must bring their vehicle to a standstill, then creep forward slowly with foot on the brake until oncoming traffic can be clearly observed.",
            explanationFil = "Sa mga blind corner, dapat huminto muna saka dahan-dahang umusad nang may paa sa preno hanggang sa makita ang paparating na sasakyan.",
            safetyTip = "Roll down front windows slightly to listen for approaching vehicle engine sounds or sirens.",
            safetyTipFil = "Ibaba nang bahagya ang bintana para marinig kung may dumarating na sasakyan.",
            officialReference = "LTO Frontline Driver's Manual (Intersection Safety)"
        ),
        // Q52: Advanced Scenario 4 - ABS braking on loose gravel
        QuizQuestion(
            id = 52,
            question = "While driving a modern vehicle equipped with Anti-Lock Braking System (ABS) on an unpaved road with loose gravel, an emergency requires maximum stopping power. How should you brake?",
            options = listOf(
                "Pump the brake pedal rapidly with your foot",
                "Stomp firmly on the brake pedal and maintain continuous maximum pressure, allowing the ABS system to pulsate while you steer around hazards",
                "Pump the parking handbrake while steering with one hand",
                "Turn off the ABS switch before braking"
            ),
            correctAnswerIndex = 1,
            questionFil = "Habang nagmamaneho ng sasakyang may Anti-Lock Braking System (ABS) sa mabatong kalsada, kinakailangan mong magpreno nang biglaan. Paano ka dapat magpreno?",
            optionsFil = listOf(
                "Paulit-ulit na bombahin ang preno gamit ang paa",
                "Madiing apakan ang preno at panatilihin ang tuluy-tuloy na diin, hayaan ang ABS na mag-pulsate habang kinokontrol ang manibela palayo sa peligro",
                "Bombahin ang handbrake habang nagmamanibela gamit ang isang kamay",
                "Patayin ang ABS switch bago magpreno"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "ABS automatically pumps the brakes up to 20 times per second to prevent wheel lockup. Drivers must stomp and stay on the pedal, maintaining steering control. Manually pumping cancels ABS effectiveness.",
            explanationFil = "Kusang pumuputol-putol ang ABS para hindi mag-lock ang gulong. Apakan lamang nang madiin at manibela palayo sa sagabal.",
            safetyTip = "Do not be alarmed by the loud vibrating pulsation and noise from the brake pedal; this confirms the ABS is functioning properly.",
            safetyTipFil = "Huwag matakot kapag nanginig o tumunog ang preno; senyales ito na gumagana ang ABS.",
            officialReference = "LTO Frontline Driver's Manual (Vehicle Safety Systems)"
        ),
        // Q53: Advanced Scenario 5 - Towing another vehicle under R.A. 4136
        QuizQuestion(
            id = 53,
            question = "Under Philippine Law (R.A. 4136 Section 45), when a motor vehicle is towing another motor vehicle on a public highway, what is the maximum permissible length of the tow connection?",
            options = listOf(
                "Not more than 3 meters",
                "Not more than 5 meters, with a white cloth or flag at least 30 cm square displayed in the middle",
                "Not more than 10 meters",
                "Any length as long as both vehicles have hazard lights flashing"
            ),
            correctAnswerIndex = 1,
            questionFil = "Ayon sa R.A. 4136 Sec. 45, kapag may hihilahing sasakyan sa pampublikong daan, ano ang legal na limitasyon sa haba ng tali o tow connection?",
            optionsFil = listOf(
                "Hindi lalampas sa 3 metro",
                "Hindi lalampas sa 5 metro, at may nakataling puting tela o bandila na hindi bababa sa 30 cm kuwadrado sa gitna",
                "Hindi lalampas sa 10 metro",
                "Kahit anong haba basta bukas ang hazard lights ng parehong sasakyan"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "R.A. 4136 Section 45 mandates that the tow line connecting two vehicles must not exceed 5 meters in length, and a substantial white cloth or flag at least 30 cm square must be affixed to the center.",
            explanationFil = "Ayon sa batas, ang lubid o tali ay hindi dapat lumampas sa 5 metro at dapat may nakataling puting tela sa gitna para makita ng iba.",
            safetyTip = "Maintain gentle acceleration and braking when towing to prevent severe shock loads on the tow connection.",
            safetyTipFil = "Dahan-dahan sa pag-arangkada at pagpreno habang may hila upang hindi mapatid ang lubid.",
            officialReference = "R.A. 4136 Sec. 45 / LTO Regulations"
        ),
        // Q54: Advanced Scenario 6 - Judging flash flood depth on roads
        QuizQuestion(
            id = 54,
            question = "During severe monsoon rain, you encounter a flooded roadway section with murky standing water. What is the established safety threshold regarding floodwaters?",
            options = listOf(
                "Drive through at top speed so water does not seep inside the doors",
                "If water depth reaches the center hub of your wheels (or approx. 6 inches / 15 cm) and moving water is present, turn around; do not attempt to cross",
                "Follow closely behind the bumper of a passing passenger bus",
                "Shift into high gear and accelerate to keep the exhaust pipe clear"
            ),
            correctAnswerIndex = 1,
            questionFil = "Sa malakas na habagat, nakasalubong mo ang bahang kalsada na malabo ang tubig. Ano ang pamantayan sa kaligtasan sa baha?",
            optionsFil = listOf(
                "Mabilis na dumaan para hindi makapasok ang tubig sa pinto",
                "Kung ang lalim ng tubig ay umabot na sa gitna ng gulong (humigit-kumulang 6 pulgada) o umaagos ang baha, huwag nang ituloy at humanap ng ibang daan",
                "Dumikit nang husto sa likod ng malaking bus para sumunod",
                "Magpatakbo sa mataas na kambyo at bilisan"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Just 15 cm (6 inches) of moving water can reach the bottom of passenger cars, stalling engines and inducing floating. Six inches can also hide washed-away manhole covers and submerged road debris.",
            explanationFil = "Kahit 6 na pulgadang umaagos na baha ay kayang magpalutang ng kotse at pumasok sa tambutso o air intake ng makina.",
            safetyTip = "Turn Around, Don't Drown. Water depth is deceptive and roads beneath can be completely washed away.",
            safetyTipFil = "Huwag sumugal sa baha; maaaring may bumagsak na kalsada o open manhole sa ilalim nito.",
            officialReference = "LTO Frontline Driver's Manual (Flood Safety Guidelines)"
        ),
        // Q55: Advanced Scenario 7 - Overtaking near narrow bridges
        QuizQuestion(
            id = 55,
            question = "Under R.A. 4136 Section 41, overtaking or passing another vehicle moving in the same direction is strictly prohibited within how many meters of a bridge or highway railway crossing?",
            options = listOf(
                "Within 10 meters",
                "Within 50 meters, or upon approaching the crest of a grade or curve where view is obstructed within 500 feet",
                "Only on the bridge itself",
                "Within 200 meters"
            ),
            correctAnswerIndex = 1,
            questionFil = "Ayon sa R.A. 4136 Sec. 41, ang pag-overtake sa kasabay na sasakyan ay mahigpit na ipinagbabawal sa loob ng ilang metro bago ang tulay o tawiran ng riles?",
            optionsFil = listOf(
                "Sa loob ng 10 metro",
                "Sa loob ng 50 metro, o kapag papalapit sa taluktok ng kalsada o kurbada kung saan limitado ang paningin",
                "Sa mismong ibabaw lamang ng tulay",
                "Sa loob ng 200 metro"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "R.A. 4136 Section 41 explicitly forbids overtaking when approaching within 50 meters of any bridge, viaduct, tunnel, railway crossing, or intersection.",
            explanationFil = "Ayon sa batas, bawal mag-overtake sa loob ng 50 metro papalapit sa tulay, riles, o interseksyon dahil limitado ang espasyo at paningin.",
            safetyTip = "Wait until you have crossed the bridge and passed beyond solid road markings before initiating any pass.",
            safetyTipFil = "Maghintay hanggang sa makalampas sa tulay at maging putol-putol ang linya bago mag-overtake.",
            officialReference = "R.A. 4136 Sec. 41(b) / DPWH Highway Safety Standards"
        ),
        // Q56: Advanced Scenario 8 - Expressway minimum speed limit and lane discipline
        QuizQuestion(
            id = 56,
            question = "When driving on Philippine expressways (such as NLEX, SLEX, SCTEX, or CCLEX), which of the following rules strictly applies to the extreme leftmost lane?",
            options = listOf(
                "It is a cruising lane where any vehicle may travel indefinitely at the minimum speed of 60 km/h",
                "It is designated strictly as an overtaking lane; lingering or cruising in the leftmost lane when not overtaking is a traffic violation",
                "It is reserved for heavy trucks and buses carrying hazardous chemicals",
                "It has no speed limit whatsoever"
            ),
            correctAnswerIndex = 1,
            questionFil = "Kapag nagmamaneho sa mga expressway sa Pilipinas, ano ang mahigpit na patakaran para sa pinakakaliwang linya (leftmost lane)?",
            optionsFil = listOf(
                "Ito ay linya para sa mabagal na takbo sa 60 km/h",
                "Ito ay linyang pang-overtake lamang; ang pananatili rito nang hindi nag-o-overtake ay paglabag sa batas trapiko",
                "Nakatakda ito para sa mga trak at bus na may kargang kemikal",
                "Walang speed limit sa linyang ito"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Under expressway regulations and LTO administrative orders, the leftmost lane is exclusively for overtaking. Cruising in the overtaking lane disrupts traffic flow and carries penalties.",
            explanationFil = "Ang pinakakaliwang linya ay para sa pag-overtake lamang. Ang pagbabad dito nang hindi nag-o-overtake ay bawal.",
            safetyTip = "Pass on the left, then safely indicate and return to the center cruising lane once clear.",
            safetyTipFil = "Mag-overtake sa kaliwa, saka mag-signal at bumalik sa gitnang linya kapag nakalampas na.",
            officialReference = "TRB / DPWH Expressway Regulations / LTO Driver's Manual"
        ),
        // Q57: Advanced Scenario 9 - Handling aggressive tailgaters defensively
        QuizQuestion(
            id = 57,
            question = "You are driving at the legal maximum speed limit on a single-lane rural highway, and a vehicle behind is aggressively tailgating you inches from your rear bumper. What is the safest defensive response?",
            options = listOf(
                "Slam on your brakes suddenly ('brake check') to teach the tailgater a lesson",
                "Maintain your composure, do not accelerate beyond legal limits, gently increase your distance to any vehicle in front, and smoothly pull to the right shoulder when safe to let them pass",
                "Slow down to 10 km/h and wave a hand gesture out the window",
                "Switch on rear fog lights and spray windshield washer fluid"
            ),
            correctAnswerIndex = 1,
            questionFil = "Tumatakbo ka sa legal na speed limit at may sasakyang nakadikit nang napakalapit sa iyong likurang bumper (tailgater). Ano ang pinakaligtas na tugon?",
            optionsFil = listOf(
                "Biglang magpreno ('brake check') para magtanda ang nakabuntot",
                "Manatiling kalmado, huwag lumampas sa speed limit, luwagan ang distansya sa sasakyan sa unahan, at maingat na tumabi sa kanan kapag ligtas para paunahin sila",
                "Magbagal sa 10 km/h at magsenyas ng bastos sa bintana",
                "Buksan ang rear fog lights at mag-spray ng tubig sa salamin"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Brake checking a tailgater almost always causes catastrophic rear-end crashes. Defensive drivers increase forward clearance to allow gentle braking and facilitate a safe pass for aggressive drivers.",
            explanationFil = "Ang biglang pagpreno kapag may nakadikit sa likod ay nagdudulot ng banggaan. Luwagan ang espasyo sa harap at hayaan silang mauna kapag ligtas.",
            safetyTip = "Never allow another driver's road rage or aggression to dictate your driving behavior.",
            safetyTipFil = "Huwag hayaang maapektuhan ang iyong pagmamaneho ng galit ng ibang motorista.",
            officialReference = "LTO Frontline Driver's Manual (Defensive Driving & Road Courtesy)"
        ),
        // Q58: Advanced Scenario 10 - Recovering from oncoming high-beam glare
        QuizQuestion(
            id = 58,
            question = "On an unlit highway at night, an oncoming truck driver refuses to dim their blinding high beams. What should you do to maintain your lane safely?",
            options = listOf(
                "Stare directly into the oncoming headlights to monitor the truck's exact position",
                "Avert your eyes from the glare, look down towards the white fog line on the right edge of your lane, and use your peripheral vision to steer safely",
                "Turn on your high beams and steer toward the center of the road",
                "Close both eyes momentarily until the truck passes"
            ),
            correctAnswerIndex = 1,
            questionFil = "Sa madilim na highway sa gabi, ayaw ibaba ng kasalubong na trak ang nakabubulag nitong high beam. Paano ka mananatili sa linya nang ligtas?",
            optionsFil = listOf(
                "Tumingin nang diretso sa ilaw ng trak para bantayan ang puwesto nito",
                "Ilihis ang tingin sa nakakasilaw na ilaw, tumingin sa kanang puting guhit sa gilid ng iyong linya, at gamitin ang peripheral vision sa pagmamaneho",
                "Buksan ang iyong high beam at lumapit sa gitna ng daan",
                "Ipikit ang mga mata nang panandalian hanggang sa makalampas ang trak"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Direct glare bleaches retinal rhodopsin, causing flash blindness that lasts up to 7 seconds. Looking at the right edge line keeps you centered while preserving night vision.",
            explanationFil = "Ang direktang pagtingin sa high beam ay nakabubulag nang hanggang 7 segundo. Tumingin sa kanang puting linya ng daan para manatili sa tamang puwesto.",
            safetyTip = "Never retaliate with high beams, as two blinded drivers heading toward each other at highway speed guarantees tragedy.",
            safetyTipFil = "Huwag gantihan ng high beam ang kasalubong; dalawang bulag na drayber ang magreresulta sa salpukan.",
            officialReference = "LTO Frontline Driver's Manual (Night Driving Safety)"
        ),
        // Q59: Advanced Scenario 11 - Engine compartment fire emergency
        QuizQuestion(
            id = 59,
            question = "While driving, you smell burning wire, see thick black smoke pouring from under your vehicle's hood, and the engine begins hesitating. What must you immediately do?",
            options = listOf(
                "Speed up to an auto-repair shop 5 kilometers away",
                "Signal, pull over safely onto the shoulder away from dry grass or buildings, turn off the ignition, evacuate all passengers immediately, and do not fully open the hood if flames are visible",
                "Open the hood wide immediately and pour cold bottled water over the engine block",
                "Pump the accelerator pedal repeatedly while engaging hazard lights"
            ),
            correctAnswerIndex = 1,
            questionFil = "Habang nagmamaneho, nakaamoy ka ng nasusunog na kable at may maitim na usok na lumalabas sa ilalim ng hood ng makina. Ano ang dapat gawin agad?",
            optionsFil = listOf(
                "Bilisan ang takbo patungo sa talyer na may 5 kilometro ang layo",
                "Mag-signal, ligtas na tumabi sa shoulder malayo sa tuyong damo o gusali, patayin ang susi, agad pababain ang lahat ng pasahero, at huwag buksan nang todo ang hood kung may apoy",
                "Agad buksan nang todo ang hood at buhusan ng inuming tubig ang makina",
                "Bombahin ang silinyador habang nakabukas ang hazard lights"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Opening the hood fully feeds oxygen to the engine fire, causing a dangerous backdraft fireball. Evacuate passengers away from the vehicle and use a fire extinguisher through the grille gap.",
            explanationFil = "Ang pagbukas nang todo sa hood ay magpapasok ng hangin at magpapasiklab sa apoy. Agad lumayo at pababain ang mga pasahero.",
            safetyTip = "Carry an automotive ABC-rated dry chemical fire extinguisher securely mounted inside the passenger cabin.",
            safetyTipFil = "Magdala ng pamatay-sunog (fire extinguisher) na angkop sa sasakyan sa loob ng cabin.",
            officialReference = "LTO Frontline Driver's Manual (Vehicle Fire Safety)"
        ),
        // Q60: Advanced Scenario 12 - Anti-Drunk and Drugged Driving Act (R.A. 10586)
        QuizQuestion(
            id = 60,
            question = "Under the Anti-Drunk and Drugged Driving Act of 2013 (R.A. 10586), what are the legal consequences for a driver who refuses to undergo mandatory Field Sobriety Tests or Chemical Tests when lawfully required by a law enforcer?",
            options = listOf(
                "A verbal warning with no points deducted",
                "Automatic confiscation and revocation of the driver's license, in addition to statutory fines and potential criminal prosecution",
                "A mandatory 24-hour community service assignment",
                "A small spot fine payable within 30 business days"
            ),
            correctAnswerIndex = 1,
            questionFil = "Ayon sa Anti-Drunk and Drugged Driving Act (R.A. 10586), ano ang legal na kahihinatnan ng drayber na tatangging sumailalim sa Field Sobriety Test kapag inutos ng enforcer?",
            optionsFil = listOf(
                "Babala lamang nang walang bawas sa lisensya",
                "Awtomatikong pagkumpiska at pagbawi (revocation) sa lisensya ng drayber, bukod pa sa kaukulang multa at posibleng kasong kriminal",
                "Pagkakaroon ng 24 oras na community service",
                "Maliit na multa na babayaran sa loob ng 30 araw"
            ),
            imageRes = null,
            imageDescription = "",
            explanation = "Under R.A. 10586 Section 8, any driver who refuses to undergo the mandatory field sobriety tests or confirmatory breathalyzer tests shall have their driver's license automatically confiscated and revoked.",
            explanationFil = "Ayon sa R.A. 10586 Sec. 8, ang pagtanggi sa sobriety test ay may parusang agarang pagkumpiska at pagbawi sa lisensya bukod sa multa.",
            safetyTip = "Designate a sober driver, take a taxi, or use ride-hailing services if consuming alcoholic beverages. Never drink and drive.",
            safetyTipFil = "Mag-commute o humanap ng designated driver kung iinom. Huwag kailanman magmaneho nang nakainom.",
            officialReference = "R.A. 10586 Sec. 8 / LTO Frontline Driver's Manual Vol. 1"
        )
    )

    fun getQuestionsForLevel(level: QuizDifficultyLevel): List<QuizQuestion> {
        return when (level) {
            QuizDifficultyLevel.EASY -> easyQuestions
            QuizDifficultyLevel.MEDIUM -> mediumQuestions
            QuizDifficultyLevel.HARD -> hardQuestions
            QuizDifficultyLevel.LEARNING_ONLY -> emptyList()
        }
    }

    val allQuestions: List<QuizQuestion> by lazy {
        easyQuestions + mediumQuestions + hardQuestions
    }

    /**
     * Automated Quality Assurance Verification Suite
     */
    fun runIntegrityVerification(): Boolean {
        // 1. Check Master Sign Database first
        MasterSignDatabase.validateMasterSignDatabase()

        // 2. Exact counts per level
        check(easyQuestions.size == 20) { "Easy must have 20 questions, found ${easyQuestions.size}" }
        check(mediumQuestions.size == 20) { "Medium must have 20 questions, found ${mediumQuestions.size}" }
        check(hardQuestions.size == 20) { "Hard must have 20 questions, found ${hardQuestions.size}" }

        val allQuestions = easyQuestions + mediumQuestions + hardQuestions
        check(allQuestions.size == 60) { "Total questions must be exactly 60, found ${allQuestions.size}" }

        // 3. Unique IDs 1..60
        val ids = allQuestions.map { it.id }.toSet()
        check(ids.size == 60) { "All question IDs must be unique, found ${ids.size}" }
        check(ids == (1..60).toSet()) { "Question IDs must exactly cover range 1..60" }

        // 4. Verify distribution
        val easySignageCount = easyQuestions.count { it.imageRes != null }
        check(easySignageCount == 12) { "Easy must have 12 signage questions, found $easySignageCount" }
        val easyBasicCount = easyQuestions.count { it.imageRes == null }
        check(easyBasicCount == 8) { "Easy must have 8 basic driving questions, found $easyBasicCount" }

        val mediumSignageCount = mediumQuestions.count { it.imageRes != null }
        check(mediumSignageCount == 10) { "Medium must have 10 signage/marking questions, found $mediumSignageCount" }
        val mediumScenarioCount = mediumQuestions.count { it.imageRes == null }
        check(mediumScenarioCount == 10) { "Medium must have 10 scenario questions, found $mediumScenarioCount" }

        val hardSignageCount = hardQuestions.count { it.imageRes != null }
        check(hardSignageCount == 8) { "Hard must have 8 signage/marking questions, found $hardSignageCount" }
        val hardScenarioCount = hardQuestions.count { it.imageRes == null }
        check(hardScenarioCount == 12) { "Hard must have 12 scenario questions, found $hardScenarioCount" }

        // 5. Total dedicated signage questions across all levels = 12 + 10 + 8 = 30
        val totalDedicatedSignage = allQuestions.mapNotNull { it.imageRes }
        check(totalDedicatedSignage.size == 30) {
            "Total dedicated signage questions must be exactly 30, found ${totalDedicatedSignage.size}"
        }

        // 6. STRICT NO-REPEATING SIGNAGE RULE: All 30 images must be 100% unique!
        val uniqueImages = totalDedicatedSignage.toSet()
        check(uniqueImages.size == 30) {
            "VIOLATION: Signage images repeated across dedicated questions! Found ${uniqueImages.size} unique out of 30."
        }

        // 7. Verify options integrity (4 choices each, valid correct index)
        allQuestions.forEach { q ->
            check(q.options.size == 4) { "Question #${q.id} must have exactly 4 choices, found ${q.options.size}" }
            check(q.correctAnswerIndex in 0..3) { "Question #${q.id} correctAnswerIndex must be in 0..3, found ${q.correctAnswerIndex}" }
            check(q.question.isNotBlank()) { "Question #${q.id} question text cannot be blank" }
            check(q.explanation.isNotBlank()) { "Question #${q.id} explanation cannot be blank" }
        }

        // 8. No duplicate question text
        val uniqueQuestionTexts = allQuestions.map { it.question.trim().lowercase() }.toSet()
        check(uniqueQuestionTexts.size == 60) {
            "Duplicate question text detected! Unique count is ${uniqueQuestionTexts.size}"
        }

        return true
    }
}
