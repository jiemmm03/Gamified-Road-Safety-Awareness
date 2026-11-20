package com.example.gamifiedroadsafetyawareness.model

import com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelStage2to6.createLevel
import com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelStage2to6.q

/**
 * Stages 4 to 6 builder for the RoadSafe AI 60-Level Knowledge Database:
 * - Stage 4 (Levels 31–40): Applied Driving Knowledge and Defensive Driving
 * - Stage 5 (Levels 41–50): Hazard Recognition and Risk Assessment
 * - Stage 6 (Levels 51–60): Advanced Critical Thinking and Driving Decision-Making
 */
object KnowledgeLevelStage4to6 {

    fun buildStages4to6(): List<KnowledgeLevel> {
        val list = mutableListOf<KnowledgeLevel>()

        // ═══════════════════════════════════════════════════════════════════════════
        // STAGE 4: APPLIED DRIVING KNOWLEDGE & DEFENSIVE DRIVING (Levels 31 to 40)
        // ═══════════════════════════════════════════════════════════════════════════

        // Level 31: The SIPDE Defensive Driving Framework
        list.add(createLevel(
            num = 31,
            stage = KnowledgeStage.APPLIED_DEFENSIVE_DRIVING,
            title = "The SIPDE Defensive Driving Framework",
            titleFil = "Ang SIPDE Framework sa Defensive Driving",
            obj = "Master the 5-step cognitive driving cycle: Scan, Identify, Predict, Decide, Execute.",
            objFil = "Kabisaduhin ang limang hakbang ng SIPDE: Scan, Identify, Predict, Decide, Execute.",
            comp = "Advanced",
            xp = 170,
            q1 = q(3101, "What does the internationally recognized defensive driving acronym 'SIPDE' stand for?",
                listOf("Scan, Identify, Predict, Decide, Execute", "Speed, Inspect, Pass, Drive, Evade", "Steer, Indicate, Position, Decelerate, Exit", "Stop, Inquire, Park, Depart, Escape"),
                0, "Ano ang ibig sabihin ng acronym na 'SIPDE' sa defensive driving?",
                listOf("Scan, Identify, Predict, Decide, Execute (Magmasid, Tukuyin, Hulaan, Magpasiya, Isagawa)", "Speed, Inspect, Pass, Drive, Evade", "Steer, Indicate, Position, Decelerate, Exit", "Stop, Inquire, Park, Depart, Escape"),
                "SIPDE is a continuous cognitive process that trains drivers to foresee hazards 12–15 seconds ahead.",
                "Ang SIPDE ay proseso ng pag-iisip upang makita at mapaghandaan ang panganib 12 hanggang 15 segundo bago dumating.",
                "Keep your eyes constantly moving; never fixate on a single spot for more than 2 seconds.", "Panatilihing gumagalaw ang paningin; huwag tumitig sa iisang lugar nang matagal.", "LTO Defensive Driving Manual"),
            q2 = q(3102, "In the 'Predict' phase of SIPDE, what should a driver mentally anticipate when seeing a child standing on the curb?",
                listOf("Predict that the child might suddenly dash out into the street chasing a ball or companion", "Predict that the child will remain completely motionless indefinitely", "Predict that the child will wave at the vehicle", "Predict that the child has full understanding of stopping distances"),
                0, "Sa 'Predict' (Hulaan) na bahagi ng SIPDE, ano ang dapat asahan kapag may nakitang bata sa bangketa?",
                listOf("Asahan na maaaring biglang tumakbo ang bata patawid sa kalsada", "Asahan na hindi gagalaw ang bata kahit kailan", "Asahan na kakaway ang bata sa kotse", "Asahan na alam ng bata ang distansya ng preno"),
                "Defensive drivers always anticipate worst-case scenarios from unpredictable road users like children.",
                "Laging asahan ang pinakamasamang sitwasyon kapag may mga bata malapit sa kalsada.",
                "Slow down immediately and cover the brake pedal whenever children are spotted near the curb.", "Magbawas agad ng bilis at ihanda ang preno kapag may nakitang bata sa tabi.", "DPWH Road Safety Guidelines"),
            q3 = q(3103, "What is the recommended visual lead time when scanning the highway ahead during high-speed driving?",
                listOf("At least 12 to 15 seconds ahead down the road (about 1 to 2 city blocks ahead)", "1 to 2 seconds directly in front of your front bumper", "Exclusively looking at the taillights of the car directly in front", "Checking rearview mirrors every 30 seconds with eyes fixed on the hood"),
                0, "Gaano kalayo sa unahan ang dapat tinitingnan habang nagpapatakbo sa mabilis na kalsada?",
                listOf("Hindi bababa sa 12 hanggang 15 segundo sa unahan (tinatayang 1 hanggang 2 kanto)", "1 hanggang 2 segundo lamang sa tapat ng bumper", "Nakatitig lamang sa ilaw ng nauunang kotse", "Nakatitig sa hood ng sariling sasakyan"),
                "Looking 12–15 seconds ahead gives you ample time to detect brake lights, construction, or stopped cars early.",
                "Ang pagtingin nang 12 hanggang 15 segundo sa unahan ay nagbibigay ng maagang babala sa mga sagabal.",
                "Look far down the road, not just at the bumper immediately ahead of you.", "Tumingin sa malayo at huwag lamang sa bumper ng sinusundan.", "LTO Frontline Driver's Manual Vol 1")
        ))

        // Level 32: Wet Weather Driving, Hydroplaning & Traction Loss
        list.add(createLevel(
            num = 32,
            stage = KnowledgeStage.APPLIED_DEFENSIVE_DRIVING,
            title = "Wet Roads, Hydroplaning & Traction",
            titleFil = "Basang Kalsada, Hydroplaning at Kapit ng Gulong",
            obj = "Understand the physics of hydroplaning, water film detachment, and proper recovery maneuvers.",
            objFil = "Maunawaan ang sanhi ng hydroplaning at tamang pagkontrol kapag dumausdos ang sasakyan sa tubig.",
            comp = "Advanced",
            xp = 170,
            q1 = q(3201, "What dangerous phenomenon is known as 'Hydroplaning' (Aquaplaning)?",
                listOf("When a layer of water builds up between vehicle tires and the road surface, causing complete loss of traction and steering control", "When water leaks into the vehicle radiator causing engine stall", "When rain cleans the asphalt to provide extra tire grip", "When windshield wipers fail due to electrical overload"),
                0, "Ano ang mapanganib na kondisyon na tinatawag na 'Hydroplaning'?",
                listOf("Kapag pumasok ang tubig sa pagitan ng gulong at kalsada, na nagdudulot ng paglutang at kawalan ng kontrol sa manibela", "Kapag pumasok ang tubig sa radiator ng makina", "Kapag lumalakas ang kapit ng gulong dahil sa ulan", "Kapag nasira ang wiper ng salamin"),
                "Hydroplaning occurs when water cannot be channeled away by tire sipes fast enough, lifting the car onto a cushion of water.",
                "Naglulutang ang gulong sa ibabaw ng tubig kaya nawawalan ng kontrol sa preno at manibela.",
                "Maintain minimum 3 mm tire tread depth to channel water effectively during monsoon rain.", "Tiyaking malalim ang uka ng gulong upang maitapon ang tubig kapag umuulan.", "LTO Roadworthiness Standards"),
            q2 = q(3202, "If your vehicle begins to hydroplane and skid on standing water, what should you immediately do?",
                listOf("Ease your foot gently off the accelerator, hold the steering wheel straight and steady, and avoid slamming the brakes", "Slam on the brake pedal with maximum force immediately", "Yank the emergency handbrake as hard as possible", "Turn the steering wheel rapidly back and forth"),
                0, "Kapag nagsimulang mag-hydroplane o lumutang ang kotse sa tubig, ano ang dapat gawin?",
                listOf("Marahang alisin ang tapak sa silinyador, hawakang tuwid at matatag ang manibela, at HUWAG magpreno nang bigla", "Apakan ang preno nang buong lakas agad-agad", "Hilahin ang handbrake nang buong lakas", "Pihitin ang manibela pakaliwa't pakanan nang mabilis"),
                "Panic braking while hydroplaning locks the tires and causes an uncontrollable spin as soon as any tire regains asphalt contact.",
                "Ang biglang pagpreno habang lumulutang ay nagdudulot ng biglaang pag-ikot kapag sumayad ang gulong.",
                "Do not brake or steer violently; allow the vehicle's rolling resistance to naturally slow you down.", "Huwag biglang magpreno o kumabig; hayaang bumagal kusa ang kotse.", "LTO Defensive Driving Manual"),
            q3 = q(3203, "Why are roads exceptionally slippery during the FIRST 15 to 30 minutes after rain begins to fall?",
                listOf("Rain mixes with accumulated roadway engine oil, grease, and rubber dust, forming a slick, soapy lubricating emulsion", "Rainwater melts the asphalt bitumen instantaneously", "Vehicle brake fluid dissolves into the rainwater", "Tire rubber hardens when cold water touches it"),
                0, "Bakit napakadulas ng kalsada sa UNANG 15 hanggang 30 minuto ng pag-ulan?",
                listOf("Naghahalo ang patak ng ulan sa natipong langis, grasa, at dumi sa kalsada kaya nagiging madulas na parang sabon", "Natutunaw ang aspalto sa tubig-ulan", "Natutunaw ang langis ng preno sa tubig", "Tumatigas ang goma ng gulong sa lamig"),
                "The initial rain lifts road grime into a greasy film; only prolonged heavy downpours wash this emulsion into the gutters.",
                "Sa simula ng ulan, lumulutang ang natipong langis at dumi kaya parang may sabon ang daan.",
                "Exercise extreme caution and reduce speed the very moment raindrops appear on your windshield.", "Magbawas agad ng bilis sa sandaling pumatak ang unang ulan.", "DPWH Highway Safety Guidelines")
        ))

        // Level 33: Night Driving, Headlights & Glare Recovery
        list.add(createLevel(
            num = 33,
            stage = KnowledgeStage.APPLIED_DEFENSIVE_DRIVING,
            title = "Night Driving & Glare Recovery",
            titleFil = "Pagmamaneho sa Gabi at Nakakasilaw na Ilaw",
            obj = "Master low-beam vs high-beam protocols under Section 34 of R.A. 4136 and recovery from headlight glare.",
            objFil = "Alamin ang tamang gamit ng low beam at high beam at pag-iwas sa silaw sa gabi.",
            comp = "Advanced",
            xp = 175,
            q1 = q(3301, "Under Section 34 of R.A. 4136, when an oncoming vehicle approaches within what distance must you dim your high-beam headlights to low-beam?",
                listOf("Within at least 200 meters (or 500 feet) of the oncoming vehicle", "Within 5 meters of the oncoming bumper", "High beams should never be dimmed under any circumstances", "Dimming is required only if the oncoming car blinks first"),
                0, "Ayon sa R.A. 4136 Seksyon 34, sa anong layo dapat ibaba sa low-beam ang ilaw kapag may kasalubong?",
                listOf("Hindi bababa sa 200 metro (500 talampakan) bago magkasalubong", "5 metro bago magkatabi ang bumper", "Bawal ibaba ang high-beam kahit kailan", "Kung mag-iilaw lamang ang kasalubong"),
                "High beams blind oncoming drivers, causing temporary flash blindness and creating head-on collision risks.",
                "Nakasusugat sa paningin at nakakabulag ang high-beam sa kasalubong kaya dapat ibaba sa low-beam.",
                "Dim your lights also when following within 100 meters behind another vehicle to avoid mirror glare.", "I-low beam din ang ilaw kapag sumusunod sa ibang kotse upang di masilaw ang salamin niya.", "R.A. 4136 Section 34(c)"),
            q2 = q(3302, "If an oncoming vehicle fails to dim its high-beam headlights, where should you direct your gaze to avoid being blinded?",
                listOf("Look toward the right edge of your lane or the white edge line (fog line) while tracking the road via peripheral vision", "Stare directly into the oncoming headlights to see past them", "Close both eyes until the oncoming car passes", "Switch on your interior cabin dome light"),
                0, "Kung ayaw patayin ng kasalubong ang kanyang nakakasilaw na high-beam, saan mo dapat itingin ang iyong mata?",
                listOf("Tumingin sa kanang gilid ng iyong linya o sa puting guhit sa gilid habang ginagamit ang peripheral vision", "Titigan ang nakakasilaw na ilaw upang masanay ang mata", "Pumikit hanggang sa makalagpas ang sasakyan", "Buksan ang ilaw sa loob ng kotse"),
                "Looking toward the right road shoulder prevents the high beam from burning out your retinal photoreceptors.",
                "Ang pagtingin sa kanang gilid ng kalsada ay pumipigil sa pagkasira ng paningin mula sa nakakasilaw na ilaw.",
                "Do not retaliate by flashing high beams; two blinded drivers heading toward each other is a recipe for disaster.", "Huwag gumanti ng high-beam; delikado kapag parehong nabulag ang nagkasalubong.", "LTO Defensive Driving Manual"),
            q3 = q(3303, "What dangerous condition is known as 'Overdriving Your Headlights'?",
                listOf("Driving so fast that your total stopping distance is greater than the distance illuminated by your vehicle headlights", "Installing bulbs with wattage exceeding statutory vehicle electrical limits", "Driving continuously with headlights on during broad daylight", "Leaving headlights illuminated while parked with engine off"),
                0, "Ano ang ibig sabihin ng 'Overdriving Your Headlights'?",
                listOf("Napakabilis magpatakbo kung saan mas mahaba ang distansya ng preno kaysa sa abot ng liwanag ng ilaw sa unahan", "Paggamit ng bumbilyang labis ang lakas sa kuryente", "Pagbubukas ng ilaw sa katirikan ng araw", "Pag-iwan sa ilaw habang nakapatay ang makina"),
                "If you cannot stop within the distance lit by your headlights, any obstacle suddenly illuminated will be struck before you can halt.",
                "Kung mas mabilis ka sa abot ng iyong ilaw, mababangga mo ang anumang sagabal bago ka pa makatigil.",
                "Standard low-beam headlights illuminate about 45 meters; adjust your speed so you can stop within that visual cone.", "Umaabot lamang ng 45 metro ang low-beam; iakma ang bilis upang makatigil sa loob ng distansyang iyon.", "LTO Frontline Driver's Manual Vol 1")
        ))

        // Level 34: Driving in Fog, Heavy Rain & Reduced Visibility
        list.add(createLevel(
            num = 34,
            stage = KnowledgeStage.APPLIED_DEFENSIVE_DRIVING,
            title = "Driving in Fog & Heavy Rain",
            titleFil = "Pagmamaneho sa Ulap, Hamog at Malakas na Ulan",
            obj = "Understand fog light usage, low beams, and why hazard lights should NEVER be used while in motion.",
            objFil = "Alamin ang tamang ilaw sa hamog at kung bakit BAWAL mag-hazard lights habang umaandar.",
            comp = "Advanced",
            xp = 175,
            q1 = q(3401, "Why should drivers NEVER activate hazard warning lights (four-way flashers) while driving in heavy rain or fog?",
                listOf("Hazard lights disable turn signals, mislead following drivers into thinking you are a stationary broken-down vehicle, and cause blinding reflections", "Hazard lights drain the vehicle alternator within 2 minutes", "Hazard lights cause moisture to condense inside engine spark plugs", "Hazard lights automatically activate the anti-lock braking system"),
                0, "Bakit BAWAL mag-hazard lights habang tumatakbo sa malakas na ulan o hamog?",
                listOf("Nawawalan ng silbi ang signal light, napagkakamalang nakatigil na sasakyan, at nakakasilaw sa kasunod", "Nauubos ang kuryente ng alternator sa 2 minuto", "Bumabasa ito sa spark plug ng makina", "Awtomatikong nagpepreno ang kotse"),
                "Hazard lights are strictly for stationary, disabled, or emergency-halted vehicles under LTO regulations.",
                "Ang hazard lights ay para lamang sa sasakyang nakahinto dahil sa sira o emergency.",
                "Turn on your low-beam headlights and taillights in heavy rain; never use hazard flashers while rolling.", "Buksan ang low-beam headlights sa ulan; huwag mag-hazard habang umaandar.", "LTO Advisory on Hazard Light Misuse"),
            q2 = q(3402, "Why should HIGH-BEAM headlights NEVER be used when driving through dense mountain fog or heavy downpours?",
                listOf("The high-angled light reflects off suspended water droplets straight back into the driver's eyes, creating an impenetrable blinding white wall", "High beams overheat and crack the glass windshield in cold rain", "Fog extinguishes the electric arc of halogen headlamps", "High beams draw air away from the engine turbocharger"),
                0, "Bakit BAWAL gamitin ang HIGH-BEAM sa makapal na hamog (fog) o napakalakas na buhos ng ulan?",
                listOf("Tumatama ang liwanag sa patak ng hamog at tumatalbog pabalik sa mata ng tsuper na parang puting pader", "Nasisira ang salamin ng kotse sa lamig ng ulan", "Namamatay ang kuryente ng ilaw sa hamog", "Nauubusan ng hangin ang makina"),
                "High beams reflect off millions of suspended fog droplets; low beams direct light down onto the road pavement surface.",
                "Tumatalbog ang high-beam sa hamog pabalik sa iyong mata kaya lalong walang makikita.",
                "Use low beams or dedicated low-mounted fog lamps designed to cut beneath the fog bank.", "Gamitin ang low-beam o fog lights na nakatutok sa mismong semento.", "DPWH Highway Safety Guidelines"),
            q3 = q(3403, "If visibility in torrential rain drops so severely that lane markings cannot be seen, what is the safest course of action?",
                listOf("Pull completely off the travel lanes onto a safe elevated service station or rest area, activate hazard lights, and wait out the storm", "Stop directly in the active center lane and sound the horn continuously", "Accelerate to escape the rain cloud as quickly as possible", "Drive on the wrong side of the road to follow oncoming headlights"),
                0, "Kung sa lakas ng ulan ay hindi na makita ang kalsada o linya, ano ang pinakaligtas na hakbang?",
                listOf("Pumara nang tuluyan sa labas ng kalsada sa isang gasolinahan o ligtas na parking, mag-hazard lights, at magpatila", "Huminto sa gitna ng kalsada at bumusina", "Bumilis upang makatakas agad sa ulan", "Lumipat sa kabilang linya at sundan ang kasalubong"),
                "When visibility reaches near-zero, remaining on the travel carriageway invites high-speed rear-end strikes.",
                "Kapag zero visibility na, delikadong manatili sa kalsada; lumabas sa ligtas na paradahan hanggang tumila.",
                "Ensure your vehicle is completely beyond the white shoulder line when pulling off.", "Tiyaking nakalabas nang husto sa kalsada ang kotse kapag tumabi.", "LTO Driver's Manual Vol 1")
        ))

        // Level 35: Mountain Driving, Engine Braking & Brake Fade
        list.add(createLevel(
            num = 35,
            stage = KnowledgeStage.APPLIED_DEFENSIVE_DRIVING,
            title = "Mountain Driving & Engine Braking",
            titleFil = "Pagmamaneho sa Bundok at Engine Braking",
            obj = "Master low-gear selection, descent control, and preventing catastrophic brake fade on steep grades.",
            objFil = "Alamin ang tamang pag-kambiyo sa pababa sa bundok upang maiwasan ang pagkawala ng preno (brake fade).",
            comp = "Advanced",
            xp = 180,
            q1 = q(3501, "What dangerous mechanical failure occurs when a driver continuously rides the footbrake pedal down a long mountain descent?",
                listOf("Brake Fade — excessive friction boils the brake fluid and glazes brake pads, causing complete loss of braking ability", "Engine piston seizure due to excessive backpressure", "Steering wheel column lockup", "Automatic tire deflation from cold mountain air"),
                0, "Anong mapanganib na aberya ang nangyayari kapag tuloy-tuloy na inapakan ang preno sa mahabang pababa sa bundok?",
                listOf("Brake Fade — labis na init na nagpapakulo sa brake fluid at nagpapadulas sa pad, na nagiging sanhi ng pagkawala ng preno", "Pagkasira ng makina sa backpressure", "Pagkaipit ng manibela", "Pagkalambot ng gulong sa lamig"),
                "Continuous braking generates temperatures exceeding 400°C, causing hydraulic vaporization and total pedal failure.",
                "Ang tuloy-tuloy na pagtapak sa preno ay nagpapainit nang labis sa preno hanggang sa mawalan ito ng kapit.",
                "Never 'ride' your brakes on long descents; use transmission engine braking to control speed.", "Huwag ibabad ang paa sa preno sa pababa; gamitin ang engine brake ng kambiyo.", "LTO Commercial Drivers Guidelines"),
            q2 = q(3502, "How should a driver use 'Engine Braking' when descending steep mountain roads (e.g. Kennon Road, Marilaque)?",
                listOf("Shift to a lower gear (2nd or Low gear in manuals; L, 2, or Sport mode in automatics) to let engine compression control speed", "Shift into Neutral (N) to coast freely and cool the transmission", "Turn off the engine ignition switch while rolling downhill", "Pump the accelerator pedal repeatedly while engaging the parking brake"),
                0, "Paano ginagamit ang 'Engine Braking' kapag bumababa sa matatarik na kalsada sa bundok?",
                listOf("Mag-kambiyo sa mababang gear (2nd o L sa manual; L o 2 sa automatic) upang kompresyon ng makina ang pumigil sa bilis", "Ilagay sa Neutral (N) upang lumusong nang kusa", "Patayin ang susi ng makina habang umaandar pababa", "Bombahin ang silinyador habang nakahila ang handbrake"),
                "Lower gears force the wheels to turn against engine vacuum compression, braking the vehicle naturally without heating the wheel brakes.",
                "Ang mababang gear ang nagpapabagal sa sasakyan gamit ang makina upang hindi mapagod ang preno sa gulong.",
                "Rule of thumb: use the same low gear to descend a hill that you would use to climb it.", "Tuntunin: kung anong mababang gear ang ginamit mo paakyat, iyon din ang gamitin mo pababa.", "LTO Frontline Driver's Manual Vol 1"),
            q3 = q(3503, "Why is coasting downhill in NEUTRAL (N) or with the clutch disengaged strictly illegal and dangerous?",
                listOf("The vehicle disconnects from engine braking, gathers uncontrolled momentum, and limits steering control while overheating brakes", "Neutral shifts the vehicle into reverse gear at high speeds", "Coasting in neutral drains the motor oil sump within seconds", "Neutral disables all exterior running lights"),
                0, "Bakit bawal at labis na mapanganib ang paglusong sa pababa habang naka-Neutral o nakatapak sa clutch?",
                listOf("Nawawala ang engine braking, bumibilis nang walang kontrol ang kotse, at madaling masunog ang preno sa paa", "Papasok ang sasakyan sa reverse gear", "Mauubos ang langis ng makina", "Mawawalan ng ilaw ang sasakyan"),
                "R.A. 4136 explicitly prohibits coasting in neutral on downgrades; it deprives the driver of instant acceleration and engine retardation.",
                "Ipinagbabawal sa batas ang paglusong nang naka-neutral dahil nawawalan ng kontrol sa bilis ang tsuper.",
                "Always remain in gear while driving on any downgrade.", "Laging manatiling nakakambiyo kapag bumababa sa kalsada.", "R.A. 4136 Section 50")
        ))

        // Level 36: Expressway Driving, Merging & Deceleration
        list.add(createLevel(
            num = 36,
            stage = KnowledgeStage.APPLIED_DEFENSIVE_DRIVING,
            title = "Expressway Merging & Deceleration",
            titleFil = "Pagsanib sa Expressway at Paglabas sa Exit",
            obj = "Master acceleration lanes, zipper merging at expressway speeds, and deceleration protocols.",
            objFil = "Alamin ang tamang pagpabilis sa acceleration lane at maayos na pagsanib sa expressway.",
            comp = "Advanced",
            xp = 180,
            q1 = q(3601, "What is the proper procedure when entering an expressway via an acceleration on-ramp?",
                listOf("Use the length of the acceleration lane to match cruising expressway traffic speed, check blind spots, signal, and merge smoothly into an open gap", "Stop completely at the beginning of the ramp and wait for zero traffic in all lanes", "Drive at 20 km/h onto the travel lane and force express traffic to brake", "Cut across all painted chevron gore markings directly into the fast lane"),
                0, "Ano ang tamang paraan ng pagpasok sa expressway mula sa acceleration on-ramp?",
                listOf("Gamitin ang acceleration lane upang tapatan ang bilis ng trapiko sa expressway, sumenyas, at maayos na sumingit sa bakanteng puwang", "Huminto agad sa bungad ng rampa at maghintay mawalan ng sasakyan", "Pumasok sa bilis na 20 km/h at pahintuin ang matutulin na sasakyan", "Tumawid sa mga guhit papunta agad sa pinakamabilis na linya"),
                "Acceleration ramps exist so vehicles achieve matching 60–80 km/h velocity before merging, preventing speed shock to flowing traffic.",
                "Ang acceleration lane ay ginawa para pabilisin ang takbo upang makasabay sa bilis ng trapiko bago sumama sa linya.",
                "Never stop at the end of an acceleration ramp unless physically blocked by gridlock.", "Huwag hihinto sa dulo ng acceleration ramp maliban kung may bara.", "TRB Expressway Safety Rules"),
            q2 = q(3602, "On Philippine multi-lane toll expressways, what is the lawful purpose of the outermost LEFT lane (Lane 1)?",
                listOf("Passing and overtaking ONLY; vehicles must return to the middle or right lane after completing the pass", "Continuous cruising at the maximum posted speed limit for hours", "Exclusively reserved for heavy cargo container trucks", "Designated emergency stopping zone for flat tires"),
                0, "Sa mga expressway sa Pilipinas, ano ang tamang gamit ng pinakakaliwang linya (Lane 1)?",
                listOf("Para lamang sa PAG-OVERTAKE; dapat bumalik sa gitna o kanang linya kapag nakalagpas na", "Tuloy-tuloy na pagbababad sa maximum speed", "Para lamang sa malalaking container truck", "Paradahan kapag na-flat ang gulong"),
                "The left lane is designated for passing; continuous hogging of the left lane is illegal under anti-lane hogging expressway regulations.",
                "Ang kaliwang linya ay para lamang sa pag-overtake; bawal magbabad sa kaliwa kapag tapos nang mag-overtake.",
                "Keep right except when overtaking.", "Manatili sa kanan maliban kung nag-o-overtake.", "LTO & TRB Lane Discipline Guidelines"),
            q3 = q(3603, "When preparing to exit an expressway via an off-ramp, where should a driver begin slowing down?",
                listOf("Only AFTER steering entirely inside the deceleration exit lane", "Braking heavily in the middle expressway lane 500 meters before the exit", "Stopping on the right travel lane to read the exit billboard", "Coasting in neutral on the inner express lane"),
                0, "Kapag lalabas sa exit ramp ng expressway, saan dapat magsimulang magbawas ng bilis?",
                listOf("KAPAG NAKAPASOK NA NANG BUO sa deceleration lane para sa labasan", "Magpreno nang malakas sa gitna ng highway 500 metro bago ang exit", "Huminto sa kalsada upang basahin ang karatula", "Mag-neutral sa mabilis na linya"),
                "Braking while still on the high-speed through lanes forces following traffic to decelerate violently, risking rear-end pileups.",
                "Bawal magpreno sa mismong takbuhan ng expressway; pumasok muna sa deceleration lane bago magbawas ng bilis.",
                "Signal your exit at least 200 meters before entering the deceleration lane.", "Mag-signal light 200 metro bago pumasok sa exit lane.", "DPWH Expressway Design Standards")
        ))

        // Level 37: Driving Near Heavy Commercial Vehicles (Trucks & Buses)
        list.add(createLevel(
            num = 37,
            stage = KnowledgeStage.APPLIED_DEFENSIVE_DRIVING,
            title = "Sharing Roads with Heavy Trucks & Buses",
            titleFil = "Pakikisama sa Malalaking Truck at Bus",
            obj = "Identify the 'No-Zones' (massive blind spots) and extended stopping distances of heavy articulated rigs.",
            objFil = "Alamin ang 'No-Zones' o malalaking blind spot ng trailer truck at mahabang distansya sa preno.",
            comp = "Advanced",
            xp = 185,
            q1 = q(3701, "What are the 'No-Zones' of a large commercial 18-wheeler trailer truck?",
                listOf("Massive blind spots directly in front, directly behind, and on both sides where smaller cars and motorcycles are completely invisible", "Designated weigh station inspection lanes", "Emergency highway bypass routes", "Exclusive parking spaces for truck drivers"),
                0, "Ano ang tinatawag na 'No-Zones' ng isang malaking 18-wheeler trailer truck?",
                listOf("Nalalaking blind spot sa tapat ng harap, diretso sa likod, at sa magkabilang tagiliran kung saan di nakikita ang maliit na sasakyan", "Timbangan ng truck sa highway", "Daanang pang-emergency", "Paradahan ng mga tsuper ng truck"),
                "Trucks have vast blind spots; if you cannot see the truck driver's face in their side mirror, they cannot see you.",
                "Kung hindi mo nakikita ang mukha ng tsuper sa kanyang side mirror, tiyak na hindi ka rin niya nakikita.",
                "Never linger alongside a heavy truck's right-hand flank.", "Huwag tumambay sa kanang tagiliran ng malaking truck.", "LTO Heavy Vehicle Safety Guidelines"),
            q2 = q(3702, "Why do large articulated trucks often swing wide to the LEFT before executing a RIGHT turn at intersections?",
                listOf("To prevent their rear trailer wheels from tracking over the curb, crushing sidewalk infrastructure, or hitting pedestrians", "To show off driving skill to other motorists", "Because truck front wheels cannot turn to the right", "To block small passenger cars from overtaking"),
                0, "Bakit kailangang kumabig pakaliwa muna ang mahabang trailer bago lumiko pakanan sa kanto?",
                listOf("Upang hindi sumampa sa bangketa o makasagasa ng tao ang gulong sa likod ng trailer (off-tracking)", "Para magpasikat sa kalsada", "Dahil hindi lumiliko pakanan ang unahang gulong", "Para harangan ang ibang sasakyan"),
                "The phenomenon of 'off-tracking' causes trailer rear wheels to follow a much shorter radius than the front cab.",
                "Ang gulong sa likod ng trailer ay pumuputol papasok sa kurbada kaya kailangang lumawak ang ikot ng truck sa kanto.",
                "Never squeeze into the open space on the right of a truck indicating a right turn.", "Huwag sumingit sa kanang puwang ng truck na kakabig pakanan sa kanto.", "DPWH Intersection Safety Manual"),
            q3 = q(3703, "How does the stopping distance of a fully loaded 40-ton commercial truck compare to a standard passenger car at 80 km/h?",
                listOf("The heavy truck requires almost DOUBLE the stopping distance of a passenger car", "The heavy truck stops in half the distance due to larger brake drums", "Both vehicles stop in the exact same distance", "The truck stops instantaneously because it has air brakes"),
                0, "Gaano kalaki ang pagkakaiba sa distansya ng preno ng 40-toneladang truck kumpara sa kotse sa bilis na 80 km/h?",
                listOf("Halos DOBLE ang haba ng distansya bago huminto ang malaking truck kumpara sa kotse", "Kalahati lamang ang layo dahil malaki ang preno ng truck", "Eksaktong pareho ang layo ng preno", "Agad-agad humihinto ang truck dahil air brake"),
                "Enormous vehicle mass creates immense momentum; a loaded truck requires up to 100 meters to halt from highway speeds.",
                "Napakabigat ng truck kaya kailangan nito ng halos 100 metro bago tuluyang tumigil mula sa mabilis na takbo.",
                "Never cut sharply in front of a heavy truck and immediately brake.", "Huwag kailanman sisingit sa unahan ng malaking truck sabay preno.", "LTO Commercial Drivers Manual")
        ))

        // Level 38: Sharing Roads with Motorcycles, Tricycles & PUVs
        list.add(createLevel(
            num = 38,
            stage = KnowledgeStage.APPLIED_DEFENSIVE_DRIVING,
            title = "Sharing Roads with Motorcycles & PUVs",
            titleFil = "Pakikisama sa Motorsiklo, Tricycle at PUV",
            obj = "Master defensive expectations regarding frequent stops, lane splitting, and passenger boarding blind spots.",
            objFil = "Alamin ang pag-iingat sa biglang paghinto ng jeep, pagsingit ng motor, at tricycle.",
            comp = "Advanced",
            xp = 185,
            q1 = q(3801, "When following a Public Utility Jeepney (PUJ) or UV Express on city streets, what defensive driving precaution is critical?",
                listOf("Maintain extra following distance and expect sudden, unsignaled stops for passenger boarding and alighting", "Tailgate closely to prevent passengers from jumping out", "Sound your horn continuously to force the jeepney to stay in motion", "Overtake on the right sidewalk curb"),
                0, "Kapag sumusunod sa pampasaherong jeepney (PUJ), anong pag-iingat ang dapat laging gawin?",
                listOf("Lakihan ang distansya dahil maaaring biglang huminto nang walang senyas para magsakay o magbaba ng pasahero", "Tumutok nang husto upang di makababa ang pasahero", "Bumusina nang tuloy-tuloy para di huminto ang jeep", "Mag-overtake sa kanang bangketa"),
                "PUVs frequently make abrupt stops; keeping a 4-to-5-second following buffer gives you room to stop without rear-ending them.",
                "Kadalasan ay biglang humihinto ang mga jeep; ang malaking pagitan ay nagpoprotekta laban sa salpukan.",
                "Watch the front wheels and passenger silhouettes inside the jeepney for clues of impending stops.", "Tingnan ang gulong at pasahero sa loob upang malaman kung hihinto ang jeep.", "LTO Defensive Driving Guidelines"),
            q2 = q(3802, "Why do motorcycles appear to travel faster or closer than they actually are, or conversely, get overlooked entirely at intersections?",
                listOf("Their narrow profile creates an optical illusion of greater distance and causes drivers' eyes to look through them (inattentional blindness)", "Motorcycles emit invisible radar frequencies that confuse human vision", "All motorcycles travel at speeds exceeding 150 km/h", "Motorcycle riders wear camouflage gear intentionally"),
                0, "Bakit madalas napagkakamalang malayo pa o kaya'y hindi napapansin ang motorsiklo sa kanto?",
                listOf("Dahil sa makitid nilang profile, nagkakaroon ng optical illusion sa distansya at madaling lumusot sa paningin (inattentional blindness)", "May radar na pampalito ang motor", "Mabilis sa 150 km/h ang lahat ng motor", "Naka-camouflage ang mga rider"),
                "The narrow visual cross-section of a motorcycle makes judgment of approaching speed notoriously difficult for other drivers.",
                "Maliit ang harap ng motorsiklo kaya mahirap tantiyahin ang bilis at layo nito kapag papalapit.",
                "Look twice before turning across lanes: 'Look Twice, Save a Life'.", "Tumingin nang dalawang beses bago tumawid sa kabilang linya.", "DPWH Motorcycle Safety Campaign"),
            q3 = q(3803, "On national highways where slow-moving motorized tricycles travel in the right lane, what is the proper passing procedure?",
                listOf("Check oncoming traffic, signal left, move entirely into the passing lane, pass with generous clearance, and signal return to lane", "Squeeze past the tricycle while remaining within the same lane, passing within inches", "Force the tricycle onto the dirt shoulder using your vehicle bumper", "Sound a loud air horn right beside the tricycle driver's ear"),
                0, "Sa highway kung saan may mabagal na tricycle sa kanan, ano ang tamang paraan ng paglampas?",
                listOf("Tumingin sa kasalubong, mag-signal sa kaliwa, lumipat nang buo sa kabilang linya, magbigay ng malaking espasyo bago bumalik", "Sumiksik sa parehong linya na halos magdikit ang manibela", "Itulak ang tricycle sa damuhan gamit ang bumper", "Bumusina nang malakas sa mismong tainga ng tsuper ng tricycle"),
                "Tricycles are light and can be destabilized by vehicular air turbulence; treat them with full lane-change courtesy.",
                "Magaan ang tricycle kaya puwede itong mawalan ng balanse sa hangin kapag dinikitan ng mabilis na kotse.",
                "Give tricycles the same full lane clearance you would provide to a full-sized automobile.", "Bigyan ang tricycle ng buong espasyo ng linya tulad ng regular na kotse.", "LTO Road Safety Advisory")
        ))

        // Level 39: Eco-Driving & Fuel Conservation
        list.add(createLevel(
            num = 39,
            stage = KnowledgeStage.APPLIED_DEFENSIVE_DRIVING,
            title = "Eco-Driving & Fuel Conservation",
            titleFil = "Matipid at Maka-kalikasang Pagmamaneho",
            obj = "Master smooth throttle modulation, anticipating stops, tire pressure efficiency, and reducing carbon emissions.",
            objFil = "Alamin ang wastong pagtitipid sa gasolina, maayos na pag-apak sa silinyador, at tamang hangin sa gulong.",
            comp = "Advanced",
            xp = 190,
            q1 = q(3901, "Which driving technique produces the greatest improvement in vehicle fuel efficiency and reduces carbon emissions?",
                listOf("Smooth, gradual acceleration and anticipating traffic flow to avoid sudden heavy braking and restarts", "Jackrabbit starts away from every green traffic light", "Driving continuously in 1st gear at high engine RPM", "Weaving aggressively between traffic lanes to find open space"),
                0, "Aling estilo ng pagmamaneho ang nagdudulot ng pinakamalaking tipid sa krudo o gasolina at nagpapababa ng usok?",
                listOf("Pino at banayad na pag-apak sa silinyador at maagang pagtingin sa daloy ng trapiko upang maiwasan ang biglaang preno", "Paharurot na pag-arangkada sa bawat berdeng ilaw", "Pagbabad sa primera o mababang gear sa mataas na RPM", "Palipat-lipat ng linya upang sumingit sa masikip"),
                "Aggressive acceleration and hard braking waste up to 33% of a vehicle's fuel economy on highways.",
                "Ang pabigla-biglang pagharurot at pagpreno ay nag-aaksaya ng hanggang 33% ng gasolina sa biyahe.",
                "Drive as if you have an open cup of hot coffee sitting on your dashboard.", "Magpatakbo na parang may bukas na tasang kape sa dashboard na ayaw mong tumapon.", "LTO Eco-Driving Guidelines"),
            q2 = q(3902, "How does maintaining correct tire inflation pressure affect vehicle safety and operating costs?",
                listOf("Under-inflated tires increase rolling resistance, increase fuel consumption by up to 5%, cause uneven tread wear, and risk tire blowouts", "Under-inflated tires make the car travel faster on expressways", "Over-inflated tires double vehicle horsepower output", "Tire pressure has no measurable relationship to fuel economy"),
                0, "Paano nakakaapekto ang tamang hangin sa gulong sa kaligtasan at konsumo ng gasolina?",
                listOf("Ang kulang sa hanging gulong ay nagpapataas ng konsumo ng gasolina ng hanggang 5%, mabilis mapudpod, at pumuputok sa init", "Mas mabilis tumakbo ang kotseng malambot ang gulong", "Doble ang lakas ng makina kapag sobra ang hangin", "Walang kinalaman ang hangin sa gulong sa gasolina"),
                "Low tire pressure increases contact patch friction, generates extreme destructive internal tire heat, and burns excess fuel.",
                "Kapag kulang sa hangin ang gulong, mabigat itong paikutin kaya malakas sa gasolina at puwedeng pumutok sa init.",
                "Check tire pressures monthly when tires are cold (before driving more than 1 km).", "Suriin ang hangin sa gulong buwan-buwan bago pa ito bumiyahe o uminit.", "LTO Vehicle Maintenance Standards"),
            q3 = q(3903, "What is the fuel consumption impact of carrying unnecessary heavy cargo or leaving empty roof racks on a vehicle?",
                listOf("Extra weight and aerodynamic aerodynamic drag increase fuel consumption significantly, especially at expressway speeds", "Roof racks generate electricity that recharges the vehicle battery", "Heavy weight improves vehicle fuel economy by smoothing out bumps", "Cargo weight only affects vehicle horn volume"),
                0, "Ano ang epekto sa gasolina ng pagdadala ng mabibigat na gamit o walang lamang roof rack sa bubong?",
                listOf("Ang dagdag na bigat at salubong sa hangin ay nagpapalakas nang malaki sa konsumo ng gasolina", "Nagbibigay ng kuryente sa baterya ang roof rack", "Nakatitipid sa gasolina ang mabigat na karga", "Tono lamang ng busina ang naaapektuhan"),
                "Aerodynamic drag from roof accessories increases exponentially with speed, wasting fuel over long distances.",
                "Ang harang sa hangin sa bubong ay nagpapabagal sa kotse at nagwawaldas ng gasolina sa highway.",
                "Remove rooftop carriers and clear trunk clutter when not actively needed for travel.", "Tanggalin ang roof rack at linisin ang compartment sa likod kapag di kailangan.", "DPWH Energy Efficiency Manual")
        ))

        // Level 40: Emergency Vehicle Right-of-Way
        list.add(createLevel(
            num = 40,
            stage = KnowledgeStage.APPLIED_DEFENSIVE_DRIVING,
            title = "Emergency Vehicles & Siren Protocols",
            titleFil = "Mga Sasakyang Pang-Emergency at Sirena",
            obj = "Master statutory obligations under Section 43 of R.A. 4136 when ambulances, fire engines, or police vehicles approach.",
            objFil = "Alamin ang tamang pagpaparaya sa ambulansya, bumbero, at pulis ayon sa R.A. 4136 Seksyon 43.",
            comp = "Advanced",
            xp = 190,
            q1 = q(4001, "Under Section 43 of R.A. 4136, upon the immediate approach of an authorized emergency vehicle (ambulance, fire truck, police cruiser) sounding an audible siren or bell, a driver must:",
                listOf("Immediately drive to a position parallel and as close as possible to the right-hand edge or curb of the road, clear of any intersection, and STOP until the vehicle passes", "Accelerate rapidly and race ahead of the ambulance to clear the way", "Stop immediately dead in the center of the active traffic lane", "Tailgate closely behind the ambulance to bypass heavy traffic"),
                0, "Ayon sa R.A. 4136 Seksyon 43, ano ang dapat gawin kapag may paparating na ambulansya o bumbero na may sirena?",
                listOf("Tumabi agad sa pinakakanang gilid ng kalsada, lumayo sa kanto, at ganap na HUMINTO hanggang makalagpas ito", "Bumilis upang maunahan ang ambulansya", "Huminto agad sa gitna ng linya nang walang kabi-kabig", "Tumutok sa likod ng ambulansya upang makalusot sa trapiko"),
                "Section 43 explicitly mandates pulling over to the extreme right-hand edge of the highway and halting.",
                "Obligasyon sa batas na tumabi pakanan at huminto upang bigyang-daan ang mga sumasagip ng buhay.",
                "Seconds lost in traffic can mean the difference between life and death for patients inside an ambulance.", "Bawat segundong naaantala sa trapiko ay buhay ng tao ang nakasalalay sa loob ng ambulansya.", "R.A. 4136 Section 43"),
            q2 = q(4002, "Why is following or tailgating within 150 meters (500 feet) behind an active emergency vehicle strictly illegal?",
                listOf("Emergency vehicles may stop abruptly or execute sudden turns, and tailgaters blindside other vehicles entering behind the emergency unit", "Sirens disable the tailgating car's engine spark plugs", "Emergency vehicles spray dangerous chemical fire foam continuously onto the pavement", "It reduces the ambulance's medical oxygen supply"),
                0, "Bakit bawal sumunod o tumutok sa likod ng rumaragasang ambulansya o bumbero sa layong 150 metro?",
                listOf("Maaaring biglang huminto o kumabig ang ambulansya, at mabubulaga ang mga tumatawid sa kanto paglagpas nito", "Nasisira ang spark plug ng sumusunod na kotse", "Nagtatapon ng kemikal ang bumbero sa kalsada", "Nabawasan ang oxygen sa loob ng ambulansya"),
                "Motorists yielding to the ambulance often pull back onto the road immediately after it passes, striking illegal tailgaters.",
                "Ang mga nagparayang sasakyan ay agad bumabalik sa linya at puwedeng mabangga ang sumusunod na pasaway na motorista.",
                "Never exploit an emergency vehicle to cheat traffic congestion.", "Huwag kailanman gamitin ang ambulansya para sumingit sa trapiko.", "R.A. 4136 Section 43(b)"),
            q3 = q(4003, "If you are stopped inside an intersection waiting to make a turn when an emergency vehicle approaches from behind with sirens blaring, what should you do?",
                listOf("Safely clear the intersection by proceeding forward and pulling to the right as soon as past the crossing", "Put your vehicle in reverse and back up blindly into the vehicles behind you", "Remain stationary inside the middle of the intersection blocking all quadrants", "Abandon the vehicle and run to the sidewalk"),
                0, "Kung ikaw ay naipit sa gitna ng kanto habang papalapit ang ambulansya na may sirena, ano ang dapat gawin?",
                listOf("Maingat na tumagos palabas ng kanto at tumabi pakanan sa kabilang kalsada upang mabakante ang interseksyon", "Umatras nang pikit-mata sa likod kahit may ibang sasakyan", "Huwag gumalaw at manatiling nakabara sa gitna ng kanto", "Iwan ang kotse at tumakbo sa bangketa"),
                "Never stop inside an intersection; exit the conflict point safely and immediately pull over to the right shoulder.",
                "Huwag hihinto sa gitna ng kanto; tumawid muna sa ligtas na panig saka tumabi sa kanan.",
                "Check for pedestrians before clearing the intersection.", "Tumingin sa mga pedestrian bago lumusot palabas ng kanto.", "LTO Defensive Driving Manual")
        ))

        // Build remaining stages 5 and 6
        list.addAll(KnowledgeLevelStage5to6.buildStages5to6())

        return list
    }
}
