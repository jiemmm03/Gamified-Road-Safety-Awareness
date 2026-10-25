package com.example.gamifiedroadsafetyawareness.model

/**
 * Road Signage Quiz – RoadSafe AI (Municipality of Dagami, Leyte)
 *
 * 60 questions grounded in:
 *   R.A. 4136 (Land Transportation and Traffic Code)
 *   LTO Frontline Driver's Manual Vol. 1 2nd Ed. (2023)
 *   DPWH Road-Sign and Pavement-Marking Standards
 *
 * Each quiz pool contains exactly 20 questions.
 * QuizRandomizationEngine shuffles question order AND answer-choice order
 * independently on every new attempt session seed, so every retake feels
 * different while preserving answer integrity.
 */
object QuizData {

    // =========================================================================
    //  EASY  20 Questions  Basic sign recognition and meaning
    // =========================================================================
    val quiz_easy = Quiz(
        id = "quiz_easy",
        title = "Easy Quiz - Road Sign Recognition",
        moduleType = ModuleType.EASY,
        questions = listOf(
            QuizQuestion(
                id = 1,
                question = "You see an octagonal red STOP sign at an intersection. What must you do?",
                options = listOf("Slow down and proceed if clear","Come to a complete stop, then go when safe","Sound your horn and continue","Accelerate through the intersection"),
                correctAnswerIndex = 1,
                questionFil = "Nakakita ka ng pulang octagonal na STOP sign sa interseksyon. Ano ang dapat mong gawin?",
                optionsFil = listOf("Magbagal at magpatuloy kung malinis","Ganap na huminto, saka pumunta kapag ligtas","Bumusina at magpatuloy","Bilisan ang takbo sa interseksyon")
            ),
            QuizQuestion(
                id = 2,
                question = "An inverted-triangle red-bordered GIVE WAY sign is posted ahead. What does it require?",
                options = listOf("Stop completely in all situations","Yield priority to traffic on the main road","Overtake the vehicle in front","Increase speed to merge quickly"),
                correctAnswerIndex = 1,
                questionFil = "May nakalagay na GIVE WAY sign (pababang tatsulok na may pulang hangganan). Ano ang kinakailangan nito?",
                optionsFil = listOf("Ganap na huminto sa lahat ng sitwasyon","Magbigay-daan sa trapiko sa pangunahing kalsada","I-overtake ang sasakyan sa harap","Bilisan para mabilis na makapasok")
            ),
            QuizQuestion(
                id = 3,
                question = "A round red sign with a white horizontal bar reads NO ENTRY. What does this sign mean?",
                options = listOf("Parking is not allowed here","Vehicles must not enter this road or lane","The road is under construction","Overtaking is prohibited"),
                correctAnswerIndex = 1,
                questionFil = "May bilugang pulang palatandaan na may puting pahalang na bar na nagsasabing NO ENTRY. Ano ang ibig sabihin nito?",
                optionsFil = listOf("Hindi pinapayagan ang pagparada dito","Hindi dapat pumasok ang mga sasakyan sa kalsadang ito","Nasa ilalim ng konstruksiyon ang kalsada","Ipinagbabawal ang pag-overtake")
            ),
            QuizQuestion(
                id = 4,
                question = "A round sign with a crossed-out P means NO PARKING. What must a driver do?",
                options = listOf("Park for a maximum of 5 minutes only","Park only during nighttime","Not park in that location at all","Park on the left side of the road instead"),
                correctAnswerIndex = 2,
                questionFil = "May bilugang palatandaan na may X sa letra P na ibig sabihin ay NO PARKING. Ano ang dapat gawin ng driver?",
                optionsFil = listOf("Pumarada nang hanggang 5 minuto lamang","Pumarada sa gabi lamang","Huwag pumarada sa lugar na iyon","Pumarada sa kaliwang bahagi ng kalsada")
            ),
            QuizQuestion(
                id = 5,
                question = "A round sign showing a U-shaped arrow with a red slash means NO U-TURN. What does this sign prohibit?",
                options = listOf("Turning right at the intersection","Making a U-turn at that location","Slowing down on the road","Stopping to pick up a passenger"),
                correctAnswerIndex = 1,
                questionFil = "May bilugang palatandaan na nagpapakita ng U-shaped arrow na may pulang linya na ibig sabihin ay NO U-TURN. Ano ang ipinagbabawal?",
                optionsFil = listOf("Kumanan sa interseksyon","Gumawa ng U-turn sa lugar na iyon","Magbagal sa daan","Huminto para sumasakay")
            ),
            QuizQuestion(
                id = 6,
                question = "A round sign with a left-pointing arrow crossed by a red slash means NO LEFT TURN. What does it prohibit?",
                options = listOf("Driving on the left lane","Parking on the left side","Turning left at that junction","Passing another vehicle on the left"),
                correctAnswerIndex = 2,
                questionFil = "May bilugang palatandaan na may kaliwang arrow na may pulang linya na ibig sabihin ay NO LEFT TURN. Ano ang ipinagbabawal nito?",
                optionsFil = listOf("Magmaneho sa kaliwang linya","Pumarada sa kaliwang bahagi","Kumaliwa sa junction na iyon","Lumampas sa kaliwa ng isa pang sasakyan")
            ),
            QuizQuestion(
                id = 7,
                question = "A round sign with a right-pointing arrow crossed by a red slash means NO RIGHT TURN. What action does it forbid?",
                options = listOf("Driving on the right side of the road","Overtaking on the right","Turning right at that junction","Parking on the right"),
                correctAnswerIndex = 2,
                questionFil = "May bilugang palatandaan na may kanang arrow na may pulang linya na ibig sabihin ay NO RIGHT TURN. Anong aksyon ang ipinagbabawal nito?",
                optionsFil = listOf("Magmaneho sa kanang bahagi ng kalsada","Mag-overtake sa kanan","Kumanan sa junction na iyon","Pumarada sa kanan")
            ),
            QuizQuestion(
                id = 8,
                question = "A rectangular blue sign with a white arrow pointing in one direction shows ONE WAY. What does it mean?",
                options = listOf("Vehicles may travel in both directions","Only pedestrians may use this road","Traffic must travel only in the direction shown","The road is closed to all vehicles"),
                correctAnswerIndex = 2,
                questionFil = "May parihaba na asul na palatandaan na may puting arrow na nakaturo sa isang direksyon na nagpapakita ng ONE WAY. Ano ang ibig sabihin nito?",
                optionsFil = listOf("Maaaring maglakbay ang mga sasakyan sa magkabilang direksyon","Sa pedestrian lamang ang kalsadang ito","Ang trapiko ay dapat maglakbay lamang sa direksyong ipinapakita","Sarado ang kalsada sa lahat ng sasakyan")
            ),
            QuizQuestion(
                id = 9,
                question = "A round sign with a red border showing the number 40 is a SPEED LIMIT sign. What does it tell you?",
                options = listOf("You must drive at exactly 40 km/h","The minimum speed on this road is 40 km/h","The maximum permitted speed is 40 km/h","The road is 40 meters wide"),
                correctAnswerIndex = 2,
                questionFil = "May bilugang palatandaan na may pulang hangganan na nagpapakita ng bilang na 40 ay SPEED LIMIT sign. Ano ang sinasabi nito sa iyo?",
                optionsFil = listOf("Dapat kang magmaneho nang eksakto sa 40 km/h","Ang pinakamababang bilis sa kalsadang ito ay 40 km/h","Ang pinakamataas na pinapayagang bilis ay 40 km/h","Ang kalsada ay 40 metro ang lapad")
            ),
            QuizQuestion(
                id = 10,
                question = "A warning sign showing a pedestrian figure is posted before a crosswalk. What should you do?",
                options = listOf("Honk your horn to warn pedestrians","Speed up to pass before pedestrians cross","Slow down and be ready to stop for pedestrians","Drive on the opposite lane to avoid the crossing"),
                correctAnswerIndex = 2,
                questionFil = "May babalang palatandaan na nagpapakita ng pedestrian figure na nakalagay bago ang crosswalk. Ano ang dapat mong gawin?",
                optionsFil = listOf("Bumusina para babalaan ang mga pedestrian","Bilisan para makalagpas bago tumawid ang mga pedestrian","Magbagal at maging handa na huminto para sa mga pedestrian","Magmaneho sa kabilang linya para maiwasan ang tawiran")
            ),
            QuizQuestion(
                id = 11,
                question = "A yellow warning sign showing two children and the words SCHOOL ZONE is posted. What does this sign require?",
                options = listOf("Stop the vehicle and wait for the school bell","Reduce speed and watch for children near the road","Honk twice before passing the school","Drive on the rightmost lane only"),
                correctAnswerIndex = 1,
                questionFil = "May dilaw na babalang palatandaan na nagpapakita ng dalawang bata at ang mga salitang SCHOOL ZONE. Ano ang kinakailangan ng palatandaang ito?",
                optionsFil = listOf("Ihinto ang sasakyan at hintayin ang kampana ng paaralan","Bawasan ang bilis at bantayan ang mga batang malapit sa kalsada","Bumusina nang dalawang beses bago dumaan sa paaralan","Magmaneho sa pinakakanang linya lamang")
            ),
            QuizQuestion(
                id = 12,
                question = "A sign showing a red cross or the word HOSPITAL is posted on the road. What must a driver do?",
                options = listOf("Drive faster to pass quickly and avoid disturbing patients","Avoid sounding the horn and reduce speed in the area","Park directly in front of the hospital entrance","Use hazard lights while passing the hospital"),
                correctAnswerIndex = 1,
                questionFil = "May palatandaan na nagpapakita ng pulang krus o ang salitang HOSPITAL sa kalsada. Ano ang dapat gawin ng driver?",
                optionsFil = listOf("Magmaneho nang mas mabilis para mabilis na makalagpas","Iwasang bumusina at bawasan ang bilis sa lugar","Pumarada mismo sa harap ng pintuan ng ospital","Gamitin ang hazard lights habang dumadaan sa ospital")
            ),
            QuizQuestion(
                id = 13,
                question = "A round sign showing two cars side by side with a red slash means NO OVERTAKING. What does this prohibit?",
                options = listOf("Driving two vehicles at the same time","Parking next to another vehicle","Passing or overtaking another vehicle in that zone","Using the horn while another vehicle is beside you"),
                correctAnswerIndex = 2,
                questionFil = "May bilugang palatandaan na nagpapakita ng dalawang sasakyan na magkasiping na may pulang linya na ibig sabihin ay NO OVERTAKING. Ano ang ipinagbabawal nito?",
                optionsFil = listOf("Pagmamaneho ng dalawang sasakyan nang sabay","Pagparada sa tabi ng isa pang sasakyan","Paglagpas o pag-overtake sa isa pang sasakyan sa zone na iyon","Paggamit ng busina habang may sasakyan sa tabi mo")
            ),
            QuizQuestion(
                id = 14,
                question = "A triangular yellow warning sign showing a skidding car means SLIPPERY ROAD. What should you do when you see this sign?",
                options = listOf("Accelerate to get through the slippery section faster","Drive in the center of the road","Reduce speed and avoid sudden braking or sharp steering","Switch on your hazard lights and stop immediately"),
                correctAnswerIndex = 2,
                questionFil = "May tatsulok na dilaw na babalang palatandaan na nagpapakita ng isang sasakyan na nagsa-skid na ibig sabihin ay SLIPPERY ROAD. Ano ang dapat mong gawin?",
                optionsFil = listOf("Bilisan para mabilis na makalagpas sa madulas na seksyon","Magmaneho sa gitna ng kalsada","Bawasan ang bilis at iwasang biglang magpreno o biglang kumabig","I-on ang hazard lights at huminto agad")
            ),
            QuizQuestion(
                id = 15,
                question = "A triangular warning sign showing a worker with a shovel means ROAD WORKS AHEAD. What is the correct response?",
                options = listOf("Speed up to pass the work zone quickly","Reduce speed and follow any temporary signs or flaggers","Honk repeatedly to warn the workers","Drive on the sidewalk to avoid the work zone"),
                correctAnswerIndex = 1,
                questionFil = "May tatsulok na babalang palatandaan na nagpapakita ng manggagawa na may pala na ibig sabihin ay ROAD WORKS AHEAD. Ano ang tamang tugon?",
                optionsFil = listOf("Bilisan para mabilis na makalagpas sa lugar ng trabaho","Bawasan ang bilis at sundin ang anumang pansamantalang palatandaan o flagger","Bumusina nang paulit-ulit para babalaan ang mga manggagawa","Magmaneho sa bangketa para maiwasan ang work zone")
            ),
            QuizQuestion(
                id = 16,
                question = "A round blue sign with a white arrow pointing to the left of an obstacle means KEEP LEFT. What must you do?",
                options = listOf("Make a left turn at the next intersection","Drive to the left side of the road at all times","Pass the obstacle or island on its left side","Park your vehicle on the left"),
                correctAnswerIndex = 2,
                questionFil = "May bilugang asul na palatandaan na may puting arrow na nakaturo sa kaliwa ng isang hadlang na ibig sabihin ay KEEP LEFT. Ano ang dapat mong gawin?",
                optionsFil = listOf("Kumaliwa sa susunod na interseksyon","Magmaneho sa kaliwang bahagi ng kalsada sa lahat ng oras","Lampasan ang hadlang o island sa kaliwang bahagi nito","Iparada ang iyong sasakyan sa kaliwa")
            ),
            QuizQuestion(
                id = 17,
                question = "A round blue sign with a white upward arrow means STRAIGHT AHEAD ONLY. What must you do at this point?",
                options = listOf("You may turn left or right as preferred","You must continue straight; no turns are permitted here","Stop and wait for a green light","Reverse the vehicle"),
                correctAnswerIndex = 1,
                questionFil = "May bilugang asul na palatandaan na may puting arrow na nakaturo pataas na ibig sabihin ay STRAIGHT AHEAD ONLY. Ano ang dapat mong gawin sa puntong ito?",
                optionsFil = listOf("Maaari kang kumaliwa o kumanan ayon sa kagustuhan","Dapat kang dumiretso; hindi pinapayagan ang anumang pagliko dito","Huminto at maghintay ng berdeng ilaw","I-reverse ang sasakyan")
            ),
            QuizQuestion(
                id = 18,
                question = "A triangular yellow sign showing two children figures near a road edge warns of children crossing. What should you do?",
                options = listOf("Flash your headlights to warn the children","Slow down significantly and be prepared to stop","Continue at normal speed since children should know the rules","Sound your horn continuously until past the area"),
                correctAnswerIndex = 1,
                questionFil = "May tatsulok na dilaw na palatandaan na nagpapakita ng dalawang bata malapit sa gilid ng kalsada na nagbababala ng mga bata na tumatawid. Ano ang dapat mong gawin?",
                optionsFil = listOf("I-flash ang iyong headlights para babalaan ang mga bata","Magbagal nang malaki at maging handa na huminto","Magpatuloy sa normal na bilis dahil dapat malaman ng mga bata ang mga patakaran","Bumusina nang tuloy-tuloy hanggang makalagpas sa lugar")
            ),
            QuizQuestion(
                id = 19,
                question = "A round sign showing a horn symbol crossed by a red slash means NO HORN. Where is this sign commonly posted?",
                options = listOf("On expressways where high speed is required","Near hospitals, schools, or quiet zones","At bus terminals where passengers board","On mountain roads to reduce echo"),
                correctAnswerIndex = 1,
                questionFil = "May bilugang palatandaan na nagpapakita ng simbolo ng busina na may pulang linya na ibig sabihin ay NO HORN. Saan karaniwang nakapaskil ang palatandaang ito?",
                optionsFil = listOf("Sa mga expressway kung saan kailangan ng mataas na bilis","Malapit sa mga ospital, paaralan, o tahimik na lugar","Sa mga terminal ng bus kung saan sumasakay ang mga pasahero","Sa mga bundok na kalsada para mabawasan ang alingawngaw")
            ),
            QuizQuestion(
                id = 20,
                question = "A blue square sign with a white letter P means PARKING PERMITTED. What does this sign allow?",
                options = listOf("Permanent residence in your vehicle at that spot","Parking your vehicle in the designated area","Parking for motorcycles only","Loading and unloading of goods only"),
                correctAnswerIndex = 1,
                questionFil = "May parihabang asul na palatandaan na may puting letra P na ibig sabihin ay PARKING PERMITTED. Ano ang pinapayagan ng palatandaang ito?",
                optionsFil = listOf("Permanenteng paninirahan sa iyong sasakyan sa lugar na iyon","Pagparada ng iyong sasakyan sa itinalagang lugar","Pagparada para sa mga motorsiklo lamang","Paglulan at pagbaba ng mga kalakal lamang")
            )
        )
    )

    // =========================================================================
    //  MEDIUM  20 Questions  Practical interpretation and driving decisions
    // =========================================================================
    val quiz_medium = Quiz(
        id = "quiz_medium",
        title = "Medium Quiz - Applied Road Sign Knowledge",
        moduleType = ModuleType.MEDIUM,
        questions = listOf(
            QuizQuestion(
                id = 1,
                question = "You are on a minor road approaching a T-junction with a GIVE WAY sign. A vehicle is travelling on the main road. What must you do?",
                options = listOf("Sound your horn and proceed without stopping","Yield and wait until the main road is clear before entering","Enter the main road quickly to keep traffic flowing","Flash your headlights and proceed"),
                correctAnswerIndex = 1,
                questionFil = "Nasa maliit na kalsada ka na papalapit sa T-junction na may GIVE WAY sign. May sasakyan na nagmamaneho sa pangunahing kalsada. Ano ang dapat mong gawin?",
                optionsFil = listOf("Bumusina at magpatuloy nang hindi humihinto","Magbigay-daan at maghintay hanggang malinis ang pangunahing kalsada bago pumasok","Pumasok nang mabilis sa pangunahing kalsada para mapanatili ang daloy ng trapiko","I-flash ang iyong headlights at magpatuloy")
            ),
            QuizQuestion(
                id = 2,
                question = "You are driving at 35 km/h and enter a SCHOOL ZONE where a sign shows a 20 km/h speed limit. What should you do immediately?",
                options = listOf("Maintain 35 km/h as it is already below the national highway limit","Slow down to 20 km/h and watch carefully for children","Slow down only if you see children on the road","Drive through quickly to spend less time near the school"),
                correctAnswerIndex = 1,
                questionFil = "Nagmamaneho ka sa 35 km/h at pumapasok ka sa SCHOOL ZONE kung saan nagpapakita ang palatandaan ng 20 km/h na speed limit. Ano ang dapat mong gawin agad?",
                optionsFil = listOf("Panatilihin ang 35 km/h dahil mababa na ito sa national highway limit","Magbagal sa 20 km/h at maingat na bantayan ang mga bata","Magbagal lamang kung makakita ng mga bata sa kalsada","Mabilis na dumaan para mas kaunting oras sa malapit ng paaralan")
            ),
            QuizQuestion(
                id = 3,
                question = "You approach a marked pedestrian crossing and see a person waiting at the kerb to cross. There is no traffic light. What is the correct action?",
                options = listOf("Continue at your current speed; pedestrians must wait for a gap","Sound your horn to signal the pedestrian to wait","Slow down and stop to allow the pedestrian to cross safely","Flash your headlights and continue"),
                correctAnswerIndex = 2,
                questionFil = "Papalapit ka sa minarkahang pedestrian crossing at nakakita ng isang tao na naghihintay sa gilid para tumawid. Walang traffic light. Ano ang tamang aksyon?",
                optionsFil = listOf("Magpatuloy sa iyong kasalukuyang bilis; ang mga pedestrian ay dapat maghintay ng pagkakataon","Bumusina para i-signal ang pedestrian na maghintay","Magbagal at huminto para payagan ang pedestrian na tumawid nang ligtas","I-flash ang iyong headlights at magpatuloy")
            ),
            QuizQuestion(
                id = 4,
                question = "You turn into a road and see a ONE WAY sign with an arrow pointing to the right. What does this tell you?",
                options = listOf("You may drive in either direction on this road","You must drive only in the direction the arrow indicates","The right lane is reserved for buses only","You must make a right turn at the next junction"),
                correctAnswerIndex = 1,
                questionFil = "Lumiko ka sa isang kalsada at nakakita ng ONE WAY sign na may arrow na nakaturo sa kanan. Ano ang sinasabi nito sa iyo?",
                optionsFil = listOf("Maaari kang magmaneho sa alinmang direksyon sa kalsadang ito","Dapat kang magmaneho lamang sa direksyong itinuturo ng arrow","Ang kanang linya ay nakalaan para sa mga bus lamang","Dapat kang kumanan sa susunod na junction")
            ),
            QuizQuestion(
                id = 5,
                question = "You are in a NO OVERTAKING zone and it is raining heavily, reducing visibility. A slow vehicle is ahead. What should you do?",
                options = listOf("Overtake quickly because the rain makes it hard for others to see you","Stay behind the slow vehicle and respect the no-overtaking restriction","Overtake if you think no vehicle is coming from the opposite direction","Drive on the shoulder to pass the slow vehicle"),
                correctAnswerIndex = 1,
                questionFil = "Nasa NO OVERTAKING zone ka at malakas ang ulan, na nagpapababa ng visibility. May mabagal na sasakyan sa harap. Ano ang dapat mong gawin?",
                optionsFil = listOf("Mag-overtake nang mabilis dahil mahirap kang makita ng iba sa ulan","Manatili sa likod ng mabagal na sasakyan at respetuhin ang no-overtaking na pagbabawal","Mag-overtake kung sa tingin mo walang paparating na sasakyan","Magmaneho sa shoulder para malagpasan ang mabagal na sasakyan")
            ),
            QuizQuestion(
                id = 6,
                question = "A ROAD WORKS sign is posted, followed by a temporary speed limit sign showing 30 km/h. You are travelling at 60 km/h. What must you do?",
                options = listOf("Keep at 60 km/h since it is the normal road limit","Reduce to 30 km/h before reaching the work zone","Slow down only if workers are visible","Sound your horn and pass at your current speed"),
                correctAnswerIndex = 1,
                questionFil = "May nakalagay na ROAD WORKS sign, kasunod ng pansamantalang speed limit sign na nagpapakita ng 30 km/h. Nagmamaneho ka sa 60 km/h. Ano ang dapat mong gawin?",
                optionsFil = listOf("Manatili sa 60 km/h dahil iyon ang normal na limit ng kalsada","Bawasan sa 30 km/h bago maabot ang work zone","Magbagal lamang kung nakikita ang mga manggagawa","Bumusina at dumaan sa iyong kasalukuyang bilis")
            ),
            QuizQuestion(
                id = 7,
                question = "A warning sign shows a sharp right curve ahead. You are approaching at 70 km/h. What is the correct action?",
                options = listOf("Accelerate into the curve to maintain control through momentum","Brake hard inside the curve to slow down","Slow down before reaching the curve to a safe speed","Move to the opposite lane for a wider turning arc"),
                correctAnswerIndex = 2,
                questionFil = "Isang babalang palatandaan ang nagpapakita ng matalas na kurbada sa kanan sa unahan. Papalapit ka sa 70 km/h. Ano ang tamang aksyon?",
                optionsFil = listOf("Bilisan ang pagpasok sa kurbada para mapanatili ang kontrol sa pamamagitan ng momentum","Biglang magpreno sa loob ng kurbada para magbagal","Magbagal bago maabot ang kurbada sa ligtas na bilis","Lumipat sa kabilang linya para sa mas malawak na kurba")
            ),
            QuizQuestion(
                id = 8,
                question = "A warning sign shows that the road narrows ahead and an oncoming vehicle is approaching. What should you do?",
                options = listOf("Speed up to reach the narrow section first and claim priority","Sound your horn and proceed without slowing","Slow down, keep left, and be ready to give way if needed","Drive in the centre of the road to stay visible"),
                correctAnswerIndex = 2,
                questionFil = "Isang babalang palatandaan ang nagpapakita na ang kalsada ay magkikitid sa unahan at may paparating na sasakyan. Ano ang dapat mong gawin?",
                optionsFil = listOf("Bilisan para maabot nang una ang makitid na seksyon at mag-angkin ng priyoridad","Bumusina at magpatuloy nang hindi nagbabagal","Magbagal, manatiling kaliwa, at maging handang magbigay-daan kung kailangan","Magmaneho sa gitna ng kalsada para manatiling nakikita")
            ),
            QuizQuestion(
                id = 9,
                question = "The road has a solid white centre line along with a NO OVERTAKING sign. A slow-moving vehicle is directly ahead. What must you do?",
                options = listOf("Overtake the slow vehicle since it is causing a road hazard","Cross the solid line carefully if you can see the road is clear","Stay behind the slow vehicle and do not cross the solid line","Use the shoulder to pass when no pedestrians are present"),
                correctAnswerIndex = 2,
                questionFil = "Ang kalsada ay may matibay na puting centre line kasama ang NO OVERTAKING sign. May mabagal na sasakyan sa harap. Ano ang dapat mong gawin?",
                optionsFil = listOf("I-overtake ang mabagal na sasakyan dahil nagdudulot ito ng panganib sa kalsada","Tumawid sa matibay na linya nang maingat kung makikita mong malinis ang kalsada","Manatili sa likod ng mabagal na sasakyan at huwag tumawid sa matibay na linya","Gamitin ang shoulder para makalagpas kapag walang pedestrian")
            ),
            QuizQuestion(
                id = 10,
                question = "You see a railway crossing warning sign and hear a bell ringing. The boom barrier is lowering. What must you do?",
                options = listOf("Speed up to cross before the barrier comes fully down","Overtake vehicles stopping at the crossing to check if a train is coming","Stop well before the barrier and wait until the train passes and the barrier rises","Drive around the barrier on the shoulder if your vehicle is small enough"),
                correctAnswerIndex = 2,
                questionFil = "Nakakakita ka ng railway crossing warning sign at nakakarinig ng kampana. Bumababa ang boom barrier. Ano ang dapat mong gawin?",
                optionsFil = listOf("Bilisan para makatawid bago bumagsak ang barrier","I-overtake ang mga sasakyang humihinto sa tawiran para suriin kung may paparating na tren","Huminto nang malayo bago ang barrier at maghintay hanggang makalagpas ang tren at umakyat ang barrier","Magmaneho sa paligid ng barrier sa shoulder kung sapat ang liit ng iyong sasakyan")
            ),
            QuizQuestion(
                id = 11,
                question = "A sign at a bridge shows a height restriction of 3.5 m. Your truck is 3.8 m tall. What should you do?",
                options = listOf("Proceed slowly; the sign is approximate","Do not enter; find an alternative route","Partially deflate your tyres to lower the vehicle height","Flash your headlights and drive through carefully"),
                correctAnswerIndex = 1,
                questionFil = "Isang palatandaan sa isang tulay ang nagpapakita ng height restriction na 3.5 m. Ang iyong truck ay 3.8 m ang taas. Ano ang dapat mong gawin?",
                optionsFil = listOf("Magpatuloy nang dahan-dahan; ang palatandaan ay tinatayang halaga lamang","Huwag pumasok; humanap ng alternatibong ruta","Bahagyang tanggalin ang hangin ng iyong mga gulong para mapababa ang taas ng sasakyan","I-flash ang iyong headlights at maingat na dumaan")
            ),
            QuizQuestion(
                id = 12,
                question = "You enter a road posted with a SLIPPERY ROAD sign after heavy rain. How does this affect your braking distance?",
                options = listOf("Braking distance is shorter because rain cleans the tyres","Braking distance is the same as on a dry road","Braking distance increases significantly on a wet surface","Braking distance decreases because the road is smooth when wet"),
                correctAnswerIndex = 2,
                questionFil = "Pumapasok ka sa isang kalsada na may nakalagay na SLIPPERY ROAD sign pagkatapos ng malakas na ulan. Paano nito naaapektuhan ang iyong braking distance?",
                optionsFil = listOf("Ang braking distance ay mas maikli dahil nilinis ng ulan ang mga gulong","Ang braking distance ay katulad ng sa tuyong kalsada","Ang braking distance ay malaki ang pagtaas sa basang ibabaw","Ang braking distance ay bumababa dahil maayos ang kalsada kapag basa")
            ),
            QuizQuestion(
                id = 13,
                question = "At an intersection, lane arrows show that the left lane points only right. You want to go straight. What should you do?",
                options = listOf("Use the left lane and go straight anyway","Move to a lane whose arrow permits going straight","Straddle both lanes to maintain your options","Make a U-turn and find another route"),
                correctAnswerIndex = 1,
                questionFil = "Sa isang interseksyon, ang mga arrow ng linya ay nagpapakita na ang kaliwang linya ay nakaturo lamang sa kanan. Gusto mong dumiretso. Ano ang dapat mong gawin?",
                optionsFil = listOf("Gamitin ang kaliwang linya at dumiretso naman","Lumipat sa isang linya na ang arrow ay nagpapahintulot na dumiretso","Sumakay sa magkabilang linya para mapanatili ang iyong mga pagpipilian","Gumawa ng U-turn at humanap ng ibang ruta")
            ),
            QuizQuestion(
                id = 14,
                question = "The posted speed limit on a highway is 80 km/h. During a heavy rainstorm, visibility drops sharply. What is the appropriate action?",
                options = listOf("Drive at exactly 80 km/h as it is the legal limit","Increase speed to 100 km/h to pass through the storm faster","Reduce speed well below 80 km/h to suit the poor conditions","Stop on the highway shoulder and wait for the storm to end"),
                correctAnswerIndex = 2,
                questionFil = "Ang nakalagay na speed limit sa highway ay 80 km/h. Sa panahon ng malakas na bagyo, mababang-mababa ang visibility. Ano ang angkop na aksyon?",
                optionsFil = listOf("Magmaneho nang eksakto sa 80 km/h dahil iyon ang legal na limit","Dagdagan ang bilis sa 100 km/h para mas mabilis na makalabas ng bagyo","Bawasan ang bilis nang malayo sa ibaba ng 80 km/h para angkop sa masamang kondisyon","Huminto sa shoulder ng highway at maghintay hanggang matapos ang bagyo")
            ),
            QuizQuestion(
                id = 15,
                question = "You are on a ONE WAY road and missed your turn-off. Can you make a U-turn here to go back?",
                options = listOf("Yes, U-turns are always allowed if no vehicle is coming","Yes, but only if you do it quickly","No, making a U-turn on a one-way road is prohibited","Only if a traffic officer signals you to do so"),
                correctAnswerIndex = 2,
                questionFil = "Nasa ONE WAY road ka at nalampasan mo ang iyong turn. Maaari ka bang gumawa ng U-turn dito para bumalik?",
                optionsFil = listOf("Oo, ang mga U-turn ay palaging pinapayagan kung walang paparating na sasakyan","Oo, ngunit mabilis lamang kung gagawin mo ito","Hindi, ang paggawa ng U-turn sa isang one-way road ay ipinagbabawal","Lamang kung ang isang traffic officer ay nagsi-signal sa iyo na gawin ito")
            ),
            QuizQuestion(
                id = 16,
                question = "A NO PARKING sign is posted on both sides of the road. You need to drop off a passenger quickly. What is permitted?",
                options = listOf("Park for up to 10 minutes on either side","Double-park temporarily with hazard lights on","Brief stopping to drop off a passenger without obstructing traffic may be allowed, but check local rules","Ignore the sign since the stop will be very short"),
                correctAnswerIndex = 2,
                questionFil = "May nakalagay na NO PARKING sign sa magkabilang bahagi ng kalsada. Kailangan mong magbaba ng pasahero nang mabilis. Ano ang pinapayagan?",
                optionsFil = listOf("Pumarada nang hanggang 10 minuto sa alinmang bahagi","Double-park pansamantala na may nakabukas na hazard lights","Ang maikling paghinto para magbaba ng pasahero nang hindi humaharang sa trapiko ay maaaring pinapayagan, ngunit suriin ang lokal na patakaran","Huwag pansinin ang palatandaan dahil magiging napakaikli ng paghinto")
            ),
            QuizQuestion(
                id = 17,
                question = "Road works signs indicate that the right lane is closed ahead and a merge-left sign is posted. What must you do?",
                options = listOf("Stay in the right lane and force your way through the work zone","Merge safely into the left lane before the closure point","Stop in the right lane and wait for the workers to clear the lane","Drive on the road shoulder to bypass both lanes"),
                correctAnswerIndex = 1,
                questionFil = "Ang mga road works sign ay nagpapahiwatig na ang kanang linya ay sarado sa unahan at isang merge-left sign ang nakalagay. Ano ang dapat mong gawin?",
                optionsFil = listOf("Manatili sa kanang linya at pilitin ang pagdaan sa work zone","Ligtas na pagsasamahin sa kaliwang linya bago ang closure point","Huminto sa kanang linya at maghintay para malinis ng mga manggagawa ang linya","Magmaneho sa shoulder ng kalsada para lampasan ang magkabilang linya")
            ),
            QuizQuestion(
                id = 18,
                question = "You approach a roundabout and see a GIVE WAY sign at the entry. Another vehicle is already circulating inside. Who has priority?",
                options = listOf("You, because you arrived at the same time","The vehicle already circulating inside the roundabout","The larger vehicle regardless of position","Whoever honks first"),
                correctAnswerIndex = 1,
                questionFil = "Papalapit ka sa isang roundabout at nakakita ng GIVE WAY sign sa entry. Mayroong isa pang sasakyan na umiikot sa loob ng roundabout. Sino ang may priyoridad?",
                optionsFil = listOf("Ikaw, dahil halos sabay kayong dumating","Ang sasakyan na umiikot na sa loob ng roundabout","Ang mas malaking sasakyan anuman ang posisyon","Kung sino ang unang bumusina")
            ),
            QuizQuestion(
                id = 19,
                question = "A dashed white centre line and no NO OVERTAKING sign are posted. The road ahead is clear for 300 m. Is it safe and legal to overtake?",
                options = listOf("No, overtaking is always prohibited on two-lane roads","Yes, provided you can complete the manoeuvre safely within the clear distance","Only if you are driving a motorcycle","Only at night when traffic is minimal"),
                correctAnswerIndex = 1,
                questionFil = "Isang naka-dash na puting centre line at walang NO OVERTAKING sign ang nakalagay. Ang kalsada sa unahan ay malinis para sa 300 m. Ligtas at legal ba na mag-overtake?",
                optionsFil = listOf("Hindi, ang pag-overtake ay palaging ipinagbabawal sa dalawang linya na kalsada","Oo, basta makumpleto mo ang manoeuvre nang ligtas sa loob ng malinaw na distansya","Lamang kung nagmamaneho ka ng motorsiklo","Lamang sa gabi kapag minimal ang trapiko")
            ),
            QuizQuestion(
                id = 20,
                question = "The traffic light for vehicles turns green, but a pedestrian is still crossing on the marked crosswalk. What must you do?",
                options = listOf("Proceed because you now have the green light","Honk to alert the pedestrian to hurry","Wait for the pedestrian to finish crossing before proceeding","Slowly drive around the pedestrian"),
                correctAnswerIndex = 2,
                questionFil = "Naging berde ang traffic light para sa mga sasakyan, ngunit may pedestrian pa ring tumatawid sa minarkahang crosswalk. Ano ang dapat mong gawin?",
                optionsFil = listOf("Magpatuloy dahil mayroon ka nang berdeng ilaw","Bumusina para alertuhin ang pedestrian na magmadali","Maghintay para matapos ng pedestrian ang pagtawid bago magpatuloy","Dahan-dahang magmaneho sa paligid ng pedestrian")
            )
        )
    )

    // =========================================================================
    //  HARD  20 Questions  Advanced decision-making with complex scenarios
    // =========================================================================
    val quiz_hard = Quiz(
        id = "quiz_hard",
        title = "Hard Quiz - Advanced Road Sign Decision-Making",
        moduleType = ModuleType.HARD,
        questions = listOf(
            QuizQuestion(
                id = 1,
                question = "You reach an intersection with a STOP sign, a NO LEFT TURN sign, and pedestrians crossing ahead. What must you do first?",
                options = listOf("Slow down, check pedestrians, then turn left quickly before they finish","Come to a complete stop, yield to all pedestrians, then proceed straight or right only","Sound your horn to clear the pedestrians, then turn left","Ignore the STOP sign since pedestrians already have priority"),
                correctAnswerIndex = 1,
                questionFil = "Nakarating ka sa isang interseksyon kung saan mayroong STOP sign, NO LEFT TURN sign, at mga pedestrian na tumatawid sa unahan. Ano ang dapat mong gawin muna?",
                optionsFil = listOf("Magbagal, suriin ang mga pedestrian, pagkatapos kumaliwa nang mabilis bago matapos ang pagtawid","Ganap na huminto, magbigay-daan sa lahat ng pedestrian, pagkatapos magpatuloy nang diretso o kumanan lamang","Bumusina para palayasin ang mga pedestrian, pagkatapos kumaliwa","Huwag pansinin ang STOP sign dahil may priyoridad na ang mga pedestrian")
            ),
            QuizQuestion(
                id = 2,
                question = "It is night-time. You are in a NO OVERTAKING zone on a rural road. The vehicle ahead is moving at 20 km/h and you need to reach your destination urgently. What should you do?",
                options = listOf("Overtake using your high-beam headlights to see far ahead","Sound your horn repeatedly until the slow driver gives way","Stay behind the slow vehicle and respect the no-overtaking restriction","Drive on the road shoulder to pass the vehicle at a safe gap"),
                correctAnswerIndex = 2,
                questionFil = "Gabi na. Nasa NO OVERTAKING zone ka sa isang rural na kalsada. Ang sasakyan sa unahan ay gumagalaw sa 20 km/h at kailangan mong maabot ang iyong destinasyon nang agaraan. Ano ang dapat mong gawin?",
                optionsFil = listOf("Mag-overtake gamit ang iyong high-beam headlights para matiyak na makita mo nang malayo sa unahan","Bumusina nang paulit-ulit hanggang magbigay-daan ang mabagal na driver","Manatili sa likod ng mabagal na sasakyan at respetuhin ang no-overtaking na pagbabawal","Magmaneho sa shoulder ng kalsada para malagpasan ang sasakyan sa isang ligtas na agwat")
            ),
            QuizQuestion(
                id = 3,
                question = "A road works zone has a TEMPORARY ONE WAY sign, but a flagger is waving you to stop. The road appears clear in your direction. What takes priority?",
                options = listOf("The ONE WAY sign - proceed because the road is clear","Your own judgment - proceed slowly","The flagger's instruction - stop and wait until signalled to go","Sound your horn and proceed at 10 km/h"),
                correctAnswerIndex = 2,
                questionFil = "May TEMPORARY ONE WAY sign sa isang road works zone, ngunit may flagger na kumakaway sa iyo na huminto. Ang kalsada ay mukhang malinis sa iyong direksyon. Ano ang may priyoridad?",
                optionsFil = listOf("Ang ONE WAY sign - magpatuloy dahil malinis ang kalsada","Ang iyong sariling pagpapasya - magpatuloy nang dahan-dahan","Ang instruksyon ng flagger - huminto at maghintay hanggang ma-signal na lumakad","Bumusina at magpatuloy sa 10 km/h")
            ),
            QuizQuestion(
                id = 4,
                question = "A SHARP CURVE sign and a SLIPPERY ROAD sign are posted before a bend. The road is wet from rain. You are approaching at the posted 60 km/h limit. What should you do?",
                options = listOf("Maintain 60 km/h since that is the legal speed limit","Accelerate slightly to maintain control through the curve","Brake sharply inside the curve to slow down","Slow down before the curve to well below 60 km/h given the wet conditions"),
                correctAnswerIndex = 3,
                questionFil = "Isang SHARP CURVE sign at isang SLIPPERY ROAD sign ang nakalagay bago ang isang kurbada. Ang kalsada ay basa mula sa ulan. Papalapit ka sa nakalagay na 60 km/h na limit. Ano ang dapat mong gawin?",
                optionsFil = listOf("Panatilihin ang 60 km/h dahil iyon ang legal na speed limit","Bilisan nang bahagya para mapanatili ang kontrol sa kurbada","Biglang magpreno sa loob ng kurbada para magbagal","Magbagal bago ang kurbada sa mas mababa sa 60 km/h dahil sa basang kondisyon")
            ),
            QuizQuestion(
                id = 5,
                question = "You see a ROAD CLOSED sign blocking your route and a DETOUR sign with an arrow pointing right. What is the correct action?",
                options = listOf("Drive around the barriers if the closure looks temporary","Wait in front of the barrier until workers remove it","Follow the DETOUR sign arrow to the right and use the alternative route","Reverse on the road until you find a different turning point"),
                correctAnswerIndex = 2,
                questionFil = "Nakakita ka ng ROAD CLOSED sign na humaharang sa iyong ruta at isang DETOUR sign na may arrow na nakaturo sa kanan. Ano ang tamang aksyon?",
                optionsFil = listOf("Magmaneho sa paligid ng mga hadlang kung mukhang pansamantala ang closure","Maghintay sa harap ng hadlang hanggang alisin ng mga manggagawa","Sundin ang DETOUR sign arrow papunta sa kanan at gamitin ang alternatibong ruta","Mag-reverse sa kalsada hanggang makahanap ng ibang turning point")
            ),
            QuizQuestion(
                id = 6,
                question = "A pedestrian is crossing on a marked crosswalk in a zone posted with NO STOPPING signs. What must you do?",
                options = listOf("Drive through carefully because the NO STOPPING sign gives you priority","Stop and yield to the pedestrian; pedestrian safety overrides the no-stopping restriction in this context","Honk twice and proceed since stopping is prohibited","Swerve around the pedestrian without stopping"),
                correctAnswerIndex = 1,
                questionFil = "May isang pedestrian na tumatawid sa minarkahang crosswalk sa isang zone na may nakalagay na NO STOPPING sign. Ano ang dapat mong gawin?",
                optionsFil = listOf("Maingat na magmaneho dahil ang NO STOPPING sign ay nagbibigay sa iyo ng priyoridad","Huminto at magbigay-daan sa pedestrian; ang kaligtasan ng pedestrian ay nangingibabaw sa no-stopping na pagbabawal sa kontekstong ito","Bumusina nang dalawang beses at magpatuloy dahil ipinagbabawal ang paghinto","Lumiko sa paligid ng pedestrian nang hindi humihinto")
            ),
            QuizQuestion(
                id = 7,
                question = "A FLOOD PRONE AREA sign is posted and you can see water across the road ahead. The depth is unknown. What is the safest action?",
                options = listOf("Drive through slowly in first gear","Accelerate quickly to reduce time in the water","Do not enter; turn around and find a safe alternative route","Sound your horn and proceed at normal speed"),
                correctAnswerIndex = 2,
                questionFil = "May nakalagay na FLOOD PRONE AREA sign at makikita mo ang tubig sa kalsada sa unahan. Ang lalim ay hindi alam. Ano ang pinakaligtas na aksyon?",
                optionsFil = listOf("Magmaneho nang dahan-dahan sa first gear","Bilisan nang mabilis para mabawasan ang oras sa tubig","Huwag pumasok; bumalik at humanap ng ligtas na alternatibong ruta","Bumusina at magpatuloy sa normal na bilis")
            ),
            QuizQuestion(
                id = 8,
                question = "A bridge has a clearance sign showing 4.0 m. Your bus is also exactly 4.0 m tall. Is it safe to proceed?",
                options = listOf("Yes, because your vehicle height equals the posted clearance exactly","No, because your bus could still be unsafe due to load shift or tyre pressure variations","Yes, but only at very low speed","Only if no other vehicle is on the bridge at the same time"),
                correctAnswerIndex = 1,
                questionFil = "Ang isang tulay ay may clearance sign na nagpapakita ng 4.0 m. Ang iyong bus ay eksakto ring 4.0 m ang taas. Ligtas ba na magpatuloy?",
                optionsFil = listOf("Oo, dahil ang taas ng iyong sasakyan ay katumbas ng nakalagay na clearance","Hindi, dahil ang iyong bus ay maaaring hindi pa rin ligtas dahil sa pagbabago ng load o presyon ng gulong","Oo, ngunit sa napakababang bilis lamang","Lamang kung walang ibang sasakyan sa tulay nang sabay")
            ),
            QuizQuestion(
                id = 9,
                question = "At an intersection you see: a GIVE WAY sign, a ONE WAY sign pointing left, and a NO U-TURN sign. Which manoeuvres are permitted after yielding to traffic?",
                options = listOf("Go straight, turn right, or make a U-turn","Travel only in the direction the ONE WAY sign indicates (left); U-turns are prohibited","Turn right or make a U-turn only","Any direction since you are on a minor road"),
                correctAnswerIndex = 1,
                questionFil = "Sa isang interseksyon nakikita mo: isang GIVE WAY sign, isang ONE WAY sign na nakaturo sa kaliwa, at isang NO U-TURN sign. Aling mga manoeuvre ang pinapayagan pagkatapos magbigay-daan sa trapiko?",
                optionsFil = listOf("Dumiretso, kumanan, o gumawa ng U-turn","Maglakbay lamang sa direksyong itinuturo ng ONE WAY sign (kaliwa); ang mga U-turn ay ipinagbabawal","Kumanan o gumawa ng U-turn lamang","Anumang direksyon dahil nasa maliit na kalsada ka")
            ),
            QuizQuestion(
                id = 10,
                question = "Thick fog reduces visibility to 30 m. You are in a NO OVERTAKING zone. The vehicle in front is doing only 15 km/h. You are running late. What is the correct decision?",
                options = listOf("Overtake using your hazard lights so other drivers can see you","Remain behind the slow vehicle; do not overtake in restricted and low-visibility conditions","Overtake on the left shoulder since there is no oncoming traffic visible","Flash your headlights until the slow driver moves aside"),
                correctAnswerIndex = 1,
                questionFil = "Ang makapal na hamog ay nagpapababa ng visibility sa 30 m. Nasa NO OVERTAKING zone ka. Ang sasakyan sa harap ay gumagalaw lamang sa 15 km/h. Nahuhuli ka na. Ano ang tamang desisyon?",
                optionsFil = listOf("Mag-overtake gamit ang iyong hazard lights para makita ka ng ibang mga driver","Manatili sa likod ng mabagal na sasakyan; huwag mag-overtake sa restricted at mababang-visibility na kondisyon","Mag-overtake sa kaliwang shoulder dahil walang nakikitang paparating na trapiko","I-flash ang iyong headlights hanggang lumayo ang mabagal na driver")
            ),
            QuizQuestion(
                id = 11,
                question = "Three signs are posted together: SCHOOL ZONE, CHILDREN CROSSING, and SPEED LIMIT 20 km/h. It is dismissal time. Children are on the pavement. What is the appropriate speed?",
                options = listOf("40 km/h because the road is wide","30 km/h as a compromise between the signs and road width","20 km/h or slower, as required by the posted school zone limit","Any speed as long as you avoid hitting the children"),
                correctAnswerIndex = 2,
                questionFil = "Tatlong palatandaan ang nakalagay nang magkasama: SCHOOL ZONE, CHILDREN CROSSING, at SPEED LIMIT 20 km/h. Oras ng uwian. May mga bata sa bangketa. Ano ang angkop na bilis?",
                optionsFil = listOf("40 km/h dahil malawak ang kalsada","30 km/h bilang kompromiso sa pagitan ng mga palatandaan at lapad ng kalsada","20 km/h o mas mabagal, ayon sa nakalagay na school zone limit","Anumang bilis basta iwasang tamaan ang mga bata")
            ),
            QuizQuestion(
                id = 12,
                question = "The posted limit is 60 km/h. Signs warn of a sharp left curve and a slippery road ahead. It is raining. You are travelling at 50 km/h. What should you do before the curve?",
                options = listOf("Maintain 50 km/h since it is already below the limit","Accelerate to 60 km/h to maintain stability","Reduce speed further and avoid braking harshly once in the curve","Stop on the road shoulder and wait for the rain to stop"),
                correctAnswerIndex = 2,
                questionFil = "Ang nakalagay na limit ay 60 km/h. Ang mga palatandaan ay nagbababala ng matalas na kaliwang kurbada at madulas na kalsada sa unahan. Umuulan. Nagmamaneho ka sa 50 km/h. Ano ang dapat mong gawin bago ang kurbada?",
                optionsFil = listOf("Panatilihin ang 50 km/h dahil mas mababa na ito sa limit","Bilisan sa 60 km/h para mapanatili ang katatagan","Bawasan pa ang bilis at iwasang magpreno nang marahas kapag nasa kurbada na","Huminto sa road shoulder at maghintay na tumigil ang ulan")
            ),
            QuizQuestion(
                id = 13,
                question = "A LANE ENDS sign indicates your lane is merging with the adjacent lane. Vehicles are travelling in the adjacent lane. Who must yield?",
                options = listOf("The vehicle in the adjacent (continuing) lane must yield to you","You must yield and merge safely into the continuing lane","Both vehicles must stop and negotiate","The smaller vehicle yields to the larger vehicle"),
                correctAnswerIndex = 1,
                questionFil = "Isang LANE ENDS sign ang nagpapahiwatig na ang iyong linya ay nagsasama sa katabi na linya. Ang mga sasakyan ay nagmamaneho sa katabi na linya. Sino ang dapat magbigay-daan?",
                optionsFil = listOf("Ang sasakyan sa katabi na (nagpapatuloy na) linya ay dapat magbigay-daan sa iyo","Dapat kang magbigay-daan at ligtas na pagsasamahin sa nagpapatuloy na linya","Ang parehong sasakyan ay dapat huminto at makipag-usap","Ang mas maliit na sasakyan ay nagbibigay-daan sa mas malaking sasakyan")
            ),
            QuizQuestion(
                id = 14,
                question = "At night, your vehicle breaks down in a NO PARKING zone. You cannot move the car. What is the correct action?",
                options = listOf("Leave the vehicle without any warning devices since parking is prohibited","Turn on hazard lights, place warning triangles if available, and call for assistance","Push the vehicle onto the pavement to clear the road","Leave the vehicle and return during daylight to recover it"),
                correctAnswerIndex = 1,
                questionFil = "Sa gabi, ang iyong sasakyan ay nasiraan sa isang NO PARKING zone. Hindi mo maaalis ang kotse. Ano ang tamang aksyon?",
                optionsFil = listOf("Iwanan ang sasakyan nang walang anumang warning device dahil ipinagbabawal ang pagparada","I-on ang hazard lights, maglagay ng mga warning triangle kung mayroon, at tumawag para sa tulong","Itulak ang sasakyan papunta sa bangketa para malinis ang kalsada","Iwanan ang sasakyan at bumalik sa magandang liwanag para bawiin ito")
            ),
            QuizQuestion(
                id = 15,
                question = "A railway crossing gate is closed. Two vehicles are queuing ahead of you. You think the train has passed but the gate has not risen yet. May you overtake the queuing vehicles to check?",
                options = listOf("Yes, carefully drive alongside the queuing vehicles to see if the gate is rising","Yes, if you cannot hear a train sound","No, overtaking at a railway crossing is prohibited; wait for the gate to rise","Only if your vehicle is shorter than the queuing vehicles"),
                correctAnswerIndex = 2,
                questionFil = "Sarado ang gate ng isang railway crossing. Dalawang sasakyan na ang naka-queue sa unahan mo. Sa tingin mo ay nakalagpas na ang tren ngunit hindi pa bumabangon ang gate. Maaari ka bang mag-overtake ng mga nakapaila na sasakyan para suriin?",
                optionsFil = listOf("Oo, maingat na magmaneho kasabay ng mga nakapaila na sasakyan para makita kung bumabangon ang gate","Oo, kung hindi ka marinig ng tunog ng tren","Hindi, ang pag-overtake sa isang railway crossing ay ipinagbabawal; maghintay hanggang bumangon ang gate","Lamang kung mas maikli ang iyong sasakyan kaysa sa mga nakapaila na sasakyan")
            ),
            QuizQuestion(
                id = 16,
                question = "Inside a road works zone, a temporary sign shows SPEED LIMIT 20 km/h and workers are visible on the road. The normal road limit is 60 km/h. What speed must you observe?",
                options = listOf("60 km/h because that is the permanent limit","40 km/h as a compromise","20 km/h as posted by the temporary sign","Any speed below 60 km/h"),
                correctAnswerIndex = 2,
                questionFil = "Sa loob ng isang road works zone, isang pansamantalang palatandaan ang nagpapakita ng SPEED LIMIT 20 km/h at ang mga manggagawa ay nakikita sa kalsada. Ang normal na limit ng kalsada ay 60 km/h. Anong bilis ang dapat mong sundin?",
                optionsFil = listOf("60 km/h dahil iyon ang permanenteng limit","40 km/h bilang kompromiso","20 km/h ayon sa nakalagay na pansamantalang palatandaan","Anumang bilis na mas mababa sa 60 km/h")
            ),
            QuizQuestion(
                id = 17,
                question = "You accidentally enter a ONE WAY road in the wrong direction and see a NO ENTRY sign facing you. What is the safest action?",
                options = listOf("Continue driving quickly until you reach the end of the road","Stop immediately, switch on hazard lights, then reverse carefully to exit","Drive on the pavement to avoid oncoming traffic","Sound your horn and force oncoming vehicles to stop"),
                correctAnswerIndex = 1,
                questionFil = "Nagkamaling pumasok ka sa isang ONE WAY road sa maling direksyon at nakakita ng NO ENTRY sign na nakaharap sa iyo. Ano ang pinakaligtas na aksyon?",
                optionsFil = listOf("Magpatuloy nang mabilis hanggang marating ang dulo ng kalsada","Huminto agad, i-on ang hazard lights, pagkatapos maingat na mag-reverse para lumabas","Magmaneho sa bangketa para maiwasan ang paparating na trapiko","Bumusina at pilitin ang mga paparating na sasakyan na huminto")
            ),
            QuizQuestion(
                id = 18,
                question = "At a T-junction you see a STOP sign and a NO RIGHT TURN sign. After stopping and yielding, which direction(s) can you go?",
                options = listOf("Right only","Straight only (if the road continues) or left only","Any direction because you have already stopped","Right and U-turn are both permitted"),
                correctAnswerIndex = 1,
                questionFil = "Sa isang T-junction nakakita ka ng STOP sign at isang NO RIGHT TURN sign. Pagkatapos huminto at magbigay-daan, sa aling direksyon(es) ka maaaring pumunta?",
                optionsFil = listOf("Kanan lamang","Diretso lamang (kung nagpapatuloy ang kalsada) o kaliwa lamang","Anumang direksyon dahil huminto ka na","Ang kanan at U-turn ay parehong pinapayagan")
            ),
            QuizQuestion(
                id = 19,
                question = "You face three simultaneous hazards: a FLOOD PRONE AREA sign with water visible, a NARROW ROAD sign, and pedestrians walking on the road edge. What is the correct approach?",
                options = listOf("Speed up to pass all hazards quickly","Assess whether it is safe to proceed; if continuing, slow to a very low speed, give maximum space to pedestrians, and be ready to stop if the road is flooded","Honk continuously to warn pedestrians, then drive through the flood","Stop only for the flooding; pedestrians on road edges are not a concern"),
                correctAnswerIndex = 1,
                questionFil = "Nahaharap ka sa tatlong sabay-sabay na panganib: isang FLOOD PRONE AREA sign na may nakikitang tubig, isang NARROW ROAD sign, at mga pedestrian na naglalakad sa gilid ng kalsada. Ano ang tamang diskarte?",
                optionsFil = listOf("Bilisan para mabilis na malagpasan ang lahat ng panganib","Suriin kung ligtas na magpatuloy; kung magpapatuloy, magbagal sa napakababang bilis, magbigay ng maximum na espasyo sa mga pedestrian, at maging handa na huminto kung ang kalsada ay nabaha","Bumusina nang tuloy-tuloy para babalaan ang mga pedestrian, pagkatapos dumaan sa baha","Huminto lamang para sa pagbaha; ang mga pedestrian sa gilid ng kalsada ay hindi alalahanin")
            ),
            QuizQuestion(
                id = 20,
                question = "A permanent sign shows SPEED LIMIT 60 km/h. A temporary road works sign shows SPEED LIMIT 30 km/h. Workers are visible. Which limit applies?",
                options = listOf("60 km/h - permanent signs always override temporary signs","30 km/h - the temporary sign applies within the road works zone and takes precedence there","45 km/h - average of both signs","Any speed below 60 km/h since both signs are advisory"),
                correctAnswerIndex = 1,
                questionFil = "Isang permanenteng palatandaan ay nagpapakita ng SPEED LIMIT 60 km/h. Isang pansamantalang road works sign ay nagpapakita ng SPEED LIMIT 30 km/h. Nakikita ang mga manggagawa. Aling limit ang naaangkop?",
                optionsFil = listOf("60 km/h - ang mga permanenteng palatandaan ay palaging nangingibabaw sa mga pansamantalang palatandaan","30 km/h - ang pansamantalang palatandaan ay naaangkop sa loob ng road works zone at ito ang nangingibabaw doon","45 km/h - average ng parehong palatandaan","Anumang bilis na mas mababa sa 60 km/h dahil advisory lamang ang parehong palatandaan")
            )
        )
    )
}
