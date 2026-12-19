package com.example.gamifiedroadsafetyawareness.model

/**
 * Complete 20-Item Visual Driving Hazard Simulation Scenarios localized for the
 * Municipality of Dagami, Leyte (municipal poblacion streets, barangay farm-to-market roads,
 * school zones, and Leyte provincial highways).
 *
 * Difficulty Distribution:
 * - Easy: 01 to 05 (5 items)
 * - Medium: 06 to 15 (10 items)
 * - Hard: 16 to 20 (5 items)
 */
object ChatScenarios {

    val scenario01 = SimulationScenario(
        id = "sim_01",
        scenarioNumber = 1,
        simId = "SIM-001",
        title = "01 — Pedestrian Crosswalk Near Dagami Public Market",
        difficulty = SimulationDifficulty.EASY,
        weather = "Clear Daylight",
        roadGripReduction = "0% Friction Loss (Dry Concrete)",
        aiMode = "Market Crosswalk & Pedestrian Priority Monitor Active",
        description = "You are driving along the main thoroughfare approaching the Dagami Public Market at 30 km/h. An elderly vendor carrying baskets steps onto a marked pedestrian crosswalk ahead while tricycles are parked near the curb.",
        hazards = listOf(
            "⚠️ Hazard 1: Elderly vendor carrying baskets stepping onto marked crosswalk",
            "⚠️ Hazard 2: Parked tricycles near the curb obstructing lateral sightlines"
        ),
        prompt = "What is the safest and legally required action?",
        options = listOf(
            DecisionOption(
                id = "s01_a",
                label = "Option A",
                description = "Sound the horn continuously and swerve around the pedestrian to maintain speed.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Continuous honking and swerving around a pedestrian in a marked crosswalk violates R.A. 4136, Sec. 42(c) and risks striking the elderly vendor or oncoming traffic."
            ),
            DecisionOption(
                id = "s01_b",
                label = "Option B (Recommended)",
                description = "Decelerate smoothly, come to a complete stop before the crosswalk line, and wait until the pedestrian fully crosses.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Under R.A. 4136, Sec. 42(c), drivers must yield the right-of-way to pedestrians crossing within a marked crosswalk by stopping completely behind the crosswalk line.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s01_c",
                label = "Option C",
                description = "Slow down slightly to 15 km/h and pass behind the pedestrian while they are still walking.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "Rolling through an occupied crosswalk while an elderly vendor is still walking leaves zero margin if they hesitate, drop an item, or step back."
            ),
            DecisionOption(
                id = "s01_d",
                label = "Option D",
                description = "Flash headlights to warn the pedestrian to hurry across the lane.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Intimidating a pedestrian with flashing headlights fails to yield legal right-of-way and can startle an elderly person carrying heavy baskets."
            )
        ),
        timeLimitSeconds = 20,
        xpReward = 0,
        hazardIdentified = "Elderly market vendor stepping onto marked crosswalk with curb sightlines obstructed by parked tricycles.",
        safetyPrinciple = "R.A. 4136, Sec. 42(c) — Right-of-Way of Pedestrians: Drivers must yield the right-of-way to pedestrians crossing within any marked crosswalk or unmarked intersection.",
        recommendedAction = "High-foot-traffic municipal markets have obstructed sightlines due to parked tricycles. Always cover the brake pedal and expect sudden pedestrian emergence.",
        topicTag = "Pedestrian Safety & Crosswalks",
        legalReference = "R.A. 4136, Sec. 42(c) — Right-of-Way of Pedestrians: Drivers must yield the right-of-way to pedestrians crossing within any marked crosswalk or unmarked intersection."
    )

    val scenario02 = SimulationScenario(
        id = "sim_02",
        scenarioNumber = 2,
        simId = "SIM-002",
        title = "02 — The Amber (Yellow) Traffic Light Dilemma at Poblacion Intersection",
        difficulty = SimulationDifficulty.EASY,
        weather = "Clear Daylight",
        roadGripReduction = "0% Friction Loss (Dry Asphalt)",
        aiMode = "Poblacion Signal Timing & Dilemma Zone Monitor Active",
        description = "Approaching a signalized intersection in Poblacion at 40 km/h, the traffic light turns from green to steady amber (yellow) when you are 35 meters away from the stop line, with no vehicles closely tailgating behind you.",
        hazards = listOf(
            "⚠️ Hazard 1: Steady amber signal warning of imminent red phase",
            "⚠️ Hazard 2: Cross-traffic preparing to enter Poblacion intersection"
        ),
        prompt = "What is the safest and most legally compliant action?",
        options = listOf(
            DecisionOption(
                id = "s02_a",
                label = "Option A",
                description = "Accelerate abruptly to 65 km/h to beat the red light before it changes.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Accelerating to 65 km/h in a municipal Poblacion junction to beat a yellow light creates extreme T-bone collision danger as cross-traffic enters."
            ),
            DecisionOption(
                id = "s02_b",
                label = "Option B (Recommended)",
                description = "Apply gradual, controlled braking to come to a complete stop behind the white stop line.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "At 40 km/h with 35 meters of clear dry asphalt and no tailgater behind you, gradual controlled braking brings you safely to a full stop behind the stop line.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s02_c",
                label = "Option C",
                description = "Maintain 40 km/h and coast through the intersection hoping the light holds.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "At 40 km/h (11.1 m/s), covering 35 meters takes over 3 seconds—meaning the light will turn red before you clear the junction."
            ),
            DecisionOption(
                id = "s02_d",
                label = "Option D",
                description = "Slam the brakes hard at the last meter, stopping inside the pedestrian crosswalk.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "Delayed harsh braking overshoots the stop line and blocks the pedestrian crosswalk, endangering crossing pedestrians."
            )
        ),
        timeLimitSeconds = 15,
        xpReward = 0,
        hazardIdentified = "Steady amber signal 35 meters ahead at Poblacion intersection requiring timely deceleration.",
        safetyPrinciple = "R.A. 4136 & LTO Traffic Signal Standards — A steady yellow light warns that the red signal is about to appear; drivers must stop safely if they can do so before entering the crosswalk.",
        recommendedAction = "Establish a 'point of no return' based on your speed. At 40 km/h with 35 meters of clearance, stopping safely is mandatory and prevents T-bone collisions.",
        topicTag = "Traffic Signals & Intersections",
        legalReference = "R.A. 4136 & LTO Traffic Signal Standards — A steady yellow light warns that the red signal is about to appear; drivers must stop safely if they can do so before entering the crosswalk."
    )

    val scenario03 = SimulationScenario(
        id = "sim_03",
        scenarioNumber = 3,
        simId = "SIM-009",
        title = "03 — Active School Zone Dismissal at Dagami Central School",
        difficulty = SimulationDifficulty.EASY,
        weather = "Clear Daylight",
        roadGripReduction = "0% Friction Loss (Dry Concrete)",
        aiMode = "School Zone 20 km/h Enforcement & Child Safety Monitor Active",
        description = "At 11:45 AM, you pass a blue regulatory 'School Zone / Children Crossing' sign near Dagami Central School. Students are exiting the gate and parents are loading children onto motorcycles along the shoulder.",
        hazards = listOf(
            "⚠️ Hazard 1: Elementary students exiting Dagami Central School gate at dismissal",
            "⚠️ Hazard 2: Parents loading children onto motorcycles along both shoulders"
        ),
        prompt = "What is the safest and legally mandated driving action?",
        options = listOf(
            DecisionOption(
                id = "s03_a",
                label = "Option A (Recommended)",
                description = "Reduce speed to 20 km/h or below, scan both shoulders continuously, and prepare for sudden stops.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "R.A. 4136, Sec. 35(b) mandates a strict 20 km/h maximum speed in school zones so you can stop instantaneously if a child steps out.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s03_b",
                label = "Option B",
                description = "Maintain 40 km/h since no student is currently standing in the middle of your lane.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Driving at 40 km/h doubles the statutory 20 km/h school zone limit and leaves insufficient stopping distance if a child darts from behind a motorcycle."
            ),
            DecisionOption(
                id = "s03_c",
                label = "Option C",
                description = "Slow to 30 km/h and use the opposite lane to bypass parked motorcycles.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "30 km/h still violates the 20 km/h school zone limit, and encroaching into the opposing lane risks colliding with oncoming school transport."
            ),
            DecisionOption(
                id = "s03_d",
                label = "Option D",
                description = "Honk repeatedly at 35 km/h to keep students from stepping onto the pavement.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "Speeding at 35 km/h while honking near a school creates noise panic among young students and violates statutory school zone speed limits."
            )
        ),
        timeLimitSeconds = 20,
        xpReward = 0,
        hazardIdentified = "Active noon dismissal at Dagami Central School with children and motorcycles crowding the roadside.",
        safetyPrinciple = "R.A. 4136, Sec. 35(b) — Maximum Allowable Speeds: Crowded streets, intersections, and school zones require a strict maximum speed limit of 20 km/h.",
        recommendedAction = "Children often dart between parked vehicles without checking for traffic. Keep your foot hovering over the brake throughout the entire school zone.",
        topicTag = "School Zones & Child Safety",
        legalReference = "R.A. 4136, Sec. 35(b) — Maximum Allowable Speeds: Crowded streets, intersections, and school zones require a strict maximum speed limit of 20 km/h."
    )

    val scenario04 = SimulationScenario(
        id = "sim_04",
        scenarioNumber = 4,
        title = "04 — Four-Way Uncontrolled Barangay Intersection Stop Sign",
        difficulty = SimulationDifficulty.EASY,
        weather = "Clear Daylight",
        roadGripReduction = "5% Friction Loss (Dusty Concrete)",
        aiMode = "Barangay Junction Right-of-Way Monitor Active",
        description = "You reach an octagonal red 'STOP' sign at a barangay road junction at the exact same moment a passenger multicab approaches from the cross street to your right.",
        hazards = listOf(
            "⚠️ Hazard 1: Simultaneous arrival with passenger multicab on the right",
            "⚠️ Hazard 2: Octagonal STOP sign requiring a mandatory full wheel stop"
        ),
        prompt = "How must you apply the STOP sign and right-of-way rules?",
        options = listOf(
            DecisionOption(
                id = "s04_a",
                label = "Option A",
                description = "Perform a rolling slow-down and accelerate quickly ahead of the multicab.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Rolling through an octagonal STOP sign and cutting off a vehicle on your right violates R.A. 4136, Sec. 42(a) and triggers a T-bone collision."
            ),
            DecisionOption(
                id = "s04_b",
                label = "Option B (Recommended)",
                description = "Come to a full stop, yield the right-of-way to the multicab on your right, and proceed only when clear.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Making a complete stop and yielding to the vehicle on your right fulfills both the regulatory STOP sign mandate and R.A. 4136, Sec. 42(a).",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s04_c",
                label = "Option C",
                description = "Come to a full stop, then immediately proceed first because you are driving a private car.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Private vehicles hold no priority over public utility multicabs; when arriving simultaneously, the vehicle on the left must yield to the vehicle on the right."
            ),
            DecisionOption(
                id = "s04_d",
                label = "Option D",
                description = "Stop and wave the multicab through while creeping forward into the intersection.",
                isCorrect = false,
                riskLevel = "Suboptimal Safe Choice",
                explanation = "While yielding to the multicab avoids immediate impact, creeping forward past the stop line while waving creates right-of-way confusion; stay fully stopped behind the line until clear.",
                tier = SimulationTier.SAFE_DECISION
            )
        ),
        timeLimitSeconds = 20,
        xpReward = 0,
        hazardIdentified = "Simultaneous intersection arrival with a passenger multicab approaching from the right at a STOP sign.",
        safetyPrinciple = "R.A. 4136, Sec. 42(a) — Right-of-Way Rule: When two vehicles approach or enter an intersection at approximately the same time, the driver on the left shall yield the right-of-way to the vehicle on the right.",
        recommendedAction = "Always make a complete wheel stop at octagonal STOP signs, look left-right-left, and establish eye contact with the other driver before moving.",
        topicTag = "Intersection Safety & Right-of-Way",
        legalReference = "R.A. 4136, Sec. 42(a) — Right-of-Way Rule: When two vehicles approach or enter an intersection at approximately the same time, the driver on the left shall yield the right-of-way to the vehicle on the right."
    )

    val scenario05 = SimulationScenario(
        id = "sim_05",
        scenarioNumber = 5,
        title = "05 — Right Turn Across a Barangay Bicycle & Motorcycle Lane",
        difficulty = SimulationDifficulty.EASY,
        weather = "Clear Daylight",
        roadGripReduction = "0% Friction Loss (Dry Asphalt)",
        aiMode = "Right-Hook Two-Wheeler Blind Zone Monitor Active",
        description = "You intend to turn right onto a municipal side street. Looking in your side mirror, you notice a cyclist and an underbone motorcycle riding straight along the rightmost edge of the road.",
        hazards = listOf(
            "⚠️ Hazard 1: Cyclist and underbone motorcycle traveling straight on the right edge",
            "⚠️ Hazard 2: High danger of a 'right-hook' side-impact collision across their path"
        ),
        prompt = "What is the proper defensive procedure to execute your right turn?",
        options = listOf(
            DecisionOption(
                id = "s05_a",
                label = "Option A",
                description = "Turn on your right signal light and immediately turn right ahead of the cyclist.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Activating a turn signal does not grant instant right-of-way to cut across a straight-moving cyclist's path."
            ),
            DecisionOption(
                id = "s05_b",
                label = "Option B (Recommended)",
                description = "Signal 30 meters early, check mirrors and blind spot, yield to the straight-going cyclist and motorcycle, then execute the right turn.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Signaling at least 30 meters ahead and letting straight-going two-wheeled riders clear your right flank prevents right-hook collisions under R.A. 4136, Sec. 44 & 45.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s05_c",
                label = "Option C",
                description = "Speed up to overtake the motorcycle, then cut sharply right across their path.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Overtaking a two-wheeler only to turn sharply across their front wheel causes severe right-hook crashes."
            ),
            DecisionOption(
                id = "s05_d",
                label = "Option D",
                description = "Signal right and stop abruptly in the middle of the main lane without pulling toward the curb.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "Stopping abruptly in the center of the travel lane invites rear-end collisions and leaves space on the right for more motorcycles to filter past unexpectedly."
            )
        ),
        timeLimitSeconds = 20,
        xpReward = 0,
        hazardIdentified = "Straight-going cyclist and underbone motorcycle along the right road edge across your intended right-turn trajectory.",
        safetyPrinciple = "R.A. 4136, Sec. 44 & Sec. 45 — Signals on Starting, Stopping, or Turning: Drivers must ascertain that a turn can be made safely and give an appropriate signal at least 30 meters before turning.",
        recommendedAction = "Avoid the 'right-hook' collision: never overtake a two-wheeled rider just to turn immediately across their front wheel.",
        topicTag = "Turning & Two-Wheeler Coexistence",
        legalReference = "R.A. 4136, Sec. 44 & Sec. 45 — Signals on Starting, Stopping, or Turning: Drivers must ascertain that a turn can be made safely and give an appropriate signal at least 30 meters before turning."
    )

    val scenario06 = SimulationScenario(
        id = "sim_06",
        scenarioNumber = 6,
        simId = "SIM-017",
        title = "06 — Aggressive Tailgating on the Dagami–Tanauan Provincial Road",
        difficulty = SimulationDifficulty.MEDIUM,
        weather = "Clear Daylight",
        roadGripReduction = "0% Friction Loss (Dry Asphalt)",
        aiMode = "Rear Tailgate De-Escalation & Space Cushion AI Active",
        description = "You are driving at the legal 60 km/h limit on a two-lane provincial road. A delivery van closes to less than one car-length behind your rear bumper, flashing its headlights repeatedly.",
        hazards = listOf(
            "⚠️ Hazard 1: Delivery van tailgating less than one car-length behind at 60 km/h",
            "⚠️ Hazard 2: Zero rear stopping buffer if forward traffic slows unexpectedly"
        ),
        prompt = "How should you handle this aggressive tailgater safely?",
        options = listOf(
            DecisionOption(
                id = "s06_a",
                label = "Option A",
                description = "Tap your brakes sharply ('brake-check') to force the van driver to back off.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Brake-checking a vehicle less than one car-length behind at 60 km/h almost guarantees a high-speed rear-end collision and escalates road rage."
            ),
            DecisionOption(
                id = "s06_b",
                label = "Option B",
                description = "Accelerate to 85 km/h to outrun the tailgater.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Allowing an aggressive driver to push you 25 km/h over the legal speed limit puts you in violation of R.A. 4136 and increases crash severity."
            ),
            DecisionOption(
                id = "s06_c",
                label = "Option C (Recommended)",
                description = "Maintain steady speed, increase your following distance ahead, signal right, and safely pull slightly to the shoulder when clear so the van can pass.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Expanding your forward cushion and courteously giving way to the right when clear removes the threat behind you safely under R.A. 4136, Sec. 41(a).",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s06_d",
                label = "Option D",
                description = "Slow down to 25 km/h in the center of the lane to frustrate the driver behind you.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "Deliberately obstructing the lane provokes dangerous blind overtaking maneuvers on a two-lane provincial highway."
            )
        ),
        timeLimitSeconds = 20,
        xpReward = 0,
        hazardIdentified = "Aggressive delivery van tailgating within one car-length and flashing headlights at 60 km/h.",
        safetyPrinciple = "R.A. 4136, Sec. 41(a) — Restrictions on Overtaking & Defensive Courtesy: Slower or harassed vehicles should give way safely to the right when overtaken by faster traffic.",
        recommendedAction = "Increasing your forward gap gives you extra time to brake gently if traffic ahead stops, protecting you from being rear-ended by the tailgater.",
        topicTag = "Tailgating & Road Rage De-escalation",
        legalReference = "R.A. 4136, Sec. 41(a) — Restrictions on Overtaking & Defensive Courtesy: Slower or harassed vehicles should give way safely to the right when overtaken by faster traffic."
    )

    val scenario07 = SimulationScenario(
        id = "sim_07",
        scenarioNumber = 7,
        simId = "SIM-005",
        title = "07 — Sudden Tropical Monsoon Downpour on Worn Asphalt",
        difficulty = SimulationDifficulty.MEDIUM,
        weather = "Heavy Monsoon Rain",
        roadGripReduction = "25% Friction Loss (Wet & Oily Asphalt)",
        aiMode = "Wet-Surface Traction & Visibility Adaptation AI Active",
        description = "After weeks of dry weather, a sudden heavy monsoon rain begins falling in Dagami. Oil residue mixes with water on the asphalt, creating a slick surface while visibility drops.",
        hazards = listOf(
            "⚠️ Hazard 1: Lifted oil residue mixing with initial monsoon rain (25% grip loss)",
            "⚠️ Hazard 2: Rapidly dropping visibility across two-lane asphalt"
        ),
        prompt = "What adjustments must you immediately make?",
        options = listOf(
            DecisionOption(
                id = "s07_a",
                label = "Option A",
                description = "Turn on hazard blinkers while driving at normal 60 km/h highway speed.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Maintaining dry-weather speed on oily wet asphalt risks skidding, and driving with hazard lights on disables your turn signals and confuses trailing drivers into thinking you are stopped."
            ),
            DecisionOption(
                id = "s07_b",
                label = "Option B (Recommended)",
                description = "Switch on low-beam headlights and wipers, reduce speed by at least 20–30%, and double your following distance to 4+ seconds.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Low-beam headlights improve visibility without rain backscatter, while a 20–30% speed drop and 4+ second buffer compensate for the slick oil-water film under R.A. 4136, Sec. 35(a).",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s07_c",
                label = "Option C",
                description = "Turn on high-beam headlights to pierce through the heavy rain.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "High-beam light reflects directly off dense raindrops back into your eyes, worsening glare and blinding oncoming motorists."
            ),
            DecisionOption(
                id = "s07_d",
                label = "Option D",
                description = "Drive at 45 km/h with parking lights only to save battery power.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "Parking lights do not illuminate the wet road ahead and are too dim for oncoming traffic to judge your distance during a downpour."
            )
        ),
        timeLimitSeconds = 20,
        xpReward = 0,
        hazardIdentified = "Slick oil-and-water film during the first minutes of heavy monsoon rain combined with low visibility.",
        safetyPrinciple = "R.A. 4136, Sec. 35(a) — Restriction as to Speed: Every driver must drive at a careful and prudent speed not greater than is reasonable and proper with due regard to weather and road surface.",
        recommendedAction = "The first 15 minutes of rain after a dry spell are the most slippery due to lifted road oils. Never use hazard lights while moving, as it disables turn signals.",
        topicTag = "Adverse Weather & Wet Roads",
        legalReference = "R.A. 4136, Sec. 35(a) — Restriction as to Speed: Every driver must drive at a careful and prudent speed not greater than is reasonable and proper with due regard to weather and road surface."
    )

    val scenario08 = SimulationScenario(
        id = "sim_08",
        scenarioNumber = 8,
        simId = "SIM-025",
        title = "08 — Emergency Braking Behind a Jeepney Stopping Without Signals",
        difficulty = SimulationDifficulty.MEDIUM,
        weather = "Wet Asphalt",
        roadGripReduction = "15% Friction Loss (Damp Concrete)",
        aiMode = "PUV Sudden Stop & Threshold Braking AI Active",
        description = "A passenger jeepney 25 meters ahead of you suddenly swerves toward the curb and slams its brakes to pick up a passenger without working brake lights or turn signals.",
        hazards = listOf(
            "⚠️ Hazard 1: Unsignaled abrupt stop by passenger jeepney 25 meters ahead",
            "⚠️ Hazard 2: Damp concrete pavement reducing braking traction by 15%"
        ),
        prompt = "What is the safest immediate braking response?",
        options = listOf(
            DecisionOption(
                id = "s08_a",
                label = "Option A (Recommended)",
                description = "Apply firm, progressive threshold braking (or steady ABS pressure), check mirrors, and come to a controlled stop behind the jeepney.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Straight-line progressive threshold braking (or firm ABS braking) maximizes stopping power on damp concrete without skidding or swerving into oncoming lanes.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s08_b",
                label = "Option B",
                description = "Swerve immediately into the oncoming lane without checking for approaching vehicles.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Blindly swerving left around a stopping jeepney directly exposes you to a catastrophic head-on collision with oncoming traffic."
            ),
            DecisionOption(
                id = "s08_c",
                label = "Option C",
                description = "Lock the wheels by stomping the brake pedal and hold the steering wheel rigidly without releasing.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "On non-ABS vehicles, locking all four wheels on damp pavement causes an uncontrolled straight-line slide and extends stopping distance."
            ),
            DecisionOption(
                id = "s08_d",
                label = "Option D",
                description = "Accelerate and squeeze past the jeepney on its narrow right shoulder.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Passing a stopping jeepney on the right curb will strike the boarding passenger waiting on the roadside."
            )
        ),
        timeLimitSeconds = 15,
        xpReward = 0,
        hazardIdentified = "Passenger jeepney stopping abruptly without brake lights or turn signals on damp concrete.",
        safetyPrinciple = "R.A. 4136, Sec. 46 — Loading and Unloading Passengers & Defensive Space Cushion: Drivers must maintain assured clear distance ahead to stop safely within visible range.",
        recommendedAction = "Always maintain a minimum 3-second following rule behind public utility vehicles (PUVs), as they frequently stop on impulse for passengers.",
        topicTag = "Following Distance & Emergency Braking",
        legalReference = "R.A. 4136, Sec. 46 — Loading and Unloading Passengers & Defensive Space Cushion: Drivers must maintain assured clear distance ahead to stop safely within visible range."
    )

    val scenario09 = SimulationScenario(
        id = "sim_09",
        scenarioNumber = 9,
        simId = "SIM-008",
        title = "09 — Overtaking a Slow-Moving Cargo Truck on a Two-Lane Highway",
        difficulty = SimulationDifficulty.MEDIUM,
        weather = "Clear Daylight",
        roadGripReduction = "0% Friction Loss (Dry Asphalt)",
        aiMode = "No-Passing Zone & Sight-Distance Assessment AI Active",
        description = "You are trailing a loaded palay (rice) truck moving at 30 km/h on a straight stretch with a broken white center line. Ahead, a solid yellow line begins 120 meters away before a slight rise.",
        hazards = listOf(
            "⚠️ Hazard 1: Solid yellow no-passing zone starting just 120 meters ahead",
            "⚠️ Hazard 2: Hill crest obscuring fast oncoming vehicles in the opposing lane"
        ),
        prompt = "Should you overtake the palay truck now?",
        options = listOf(
            DecisionOption(
                id = "s09_a",
                label = "Option A",
                description = "Initiate overtaking immediately and complete the pass across the solid yellow line on the hill.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Crossing into a solid yellow no-passing zone approaching a hill crest violates R.A. 4136, Sec. 41(b) and invites a blind head-on collision."
            ),
            DecisionOption(
                id = "s09_b",
                label = "Option B (Recommended)",
                description = "Hold your position behind the truck, remain in your lane, and wait until the road clears past the solid yellow zone.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "120 meters is far too short to safely pass a long cargo truck before the hill crest; staying in your lane until a full legal passing zone opens prevents head-on crashes.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s09_c",
                label = "Option C",
                description = "Tailgate the truck closely to peek around its left side while straddling the center line.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "Tailgating a wide cargo truck blocks your forward sightline and exposes your left fender to fast oncoming traffic."
            ),
            DecisionOption(
                id = "s09_d",
                label = "Option D",
                description = "Overtake the truck on its right unpaved shoulder.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Overtaking off the pavement on an unpaved shoulder is illegal, causes gravel skids, and endangers roadside pedestrians."
            )
        ),
        timeLimitSeconds = 20,
        xpReward = 0,
        hazardIdentified = "Insufficient passing distance (120m) behind a long palay truck before a solid yellow line and hill crest.",
        safetyPrinciple = "R.A. 4136, Sec. 41(b) & DPWH Pavement Markings — Overtaking is strictly prohibited where a solid yellow line is marked or when approaching the crest of a grade with obstructed view.",
        recommendedAction = "120 meters is insufficient distance to safely overtake a long truck and return to your lane before a no-passing zone begins. Patience prevents head-on crashes.",
        topicTag = "Safe Overtaking & Road Markings",
        legalReference = "R.A. 4136, Sec. 41(b) & DPWH Pavement Markings — Overtaking is strictly prohibited where a solid yellow line is marked or when approaching the crest of a grade with obstructed view."
    )

    val scenario10 = SimulationScenario(
        id = "sim_10",
        scenarioNumber = 10,
        simId = "SIM-018",
        title = "10 — Sudden Jaywalker Emerging Behind a Parked Bus",
        difficulty = SimulationDifficulty.MEDIUM,
        weather = "Clear Daylight",
        roadGripReduction = "0% Friction Loss (Dry Concrete)",
        aiMode = "Occluded Pedestrian & Under-Vehicle Shadow Scan Active",
        description = "Passing a stopped provincial bus loading cargo on the roadside, you spot feet visible beneath the front bumper of the bus—a pedestrian is about to step out blindly into your lane.",
        hazards = listOf(
            "⚠️ Hazard 1: Pedestrian feet spotted beneath front bumper of stopped provincial bus",
            "⚠️ Hazard 2: Zero line-of-sight between the pedestrian and your approaching car"
        ),
        prompt = "What immediate defensive action must you take?",
        options = listOf(
            DecisionOption(
                id = "s10_a",
                label = "Option A",
                description = "Maintain speed and blast your horn hoping the pedestrian jumps backward.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Relying on a startled pedestrian to jump backward while maintaining speed violates your statutory duty of care under R.A. 4136, Sec. 48."
            ),
            DecisionOption(
                id = "s10_b",
                label = "Option B (Recommended)",
                description = "Brake immediately, sound a brief warning tap on the horn, and prepare to stop completely before reaching the bus front.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Immediate braking combined with a brief warning horn tap alerts the hidden pedestrian and stops your vehicle safely before the conflict point.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s10_c",
                label = "Option C",
                description = "Swerve sharply across the double yellow line into oncoming traffic.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Violently swerving across a double yellow line trades one hazard for a high-speed head-on collision."
            ),
            DecisionOption(
                id = "s10_d",
                label = "Option D",
                description = "Speed up to pass the front of the bus before the pedestrian steps out.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Accelerating past an occluded hazard increases kinetic impact energy if the pedestrian takes one more step forward."
            )
        ),
        timeLimitSeconds = 15,
        xpReward = 0,
        hazardIdentified = "Hidden jaywalker about to emerge blindly from in front of a stopped provincial bus.",
        safetyPrinciple = "R.A. 4136, Sec. 48 — Reckless Driving & Duty of Care: Drivers must exercise due diligence to avoid colliding with any pedestrian upon any roadway regardless of crosswalk markings.",
        recommendedAction = "Scanning beneath parked vehicles for shadows or feet gives you a critical 1-second head start before a jaywalker enters your path.",
        topicTag = "Occluded Pedestrians & Hazard Scanning",
        legalReference = "R.A. 4136, Sec. 48 — Reckless Driving & Duty of Care: Drivers must exercise due diligence to avoid colliding with any pedestrian upon any roadway regardless of crosswalk markings."
    )

    val scenario11 = SimulationScenario(
        id = "sim_11",
        scenarioNumber = 11,
        simId = "SIM-012",
        title = "11 — Blinding High-Beam Glare on an Unlit Barangay Road at Night",
        difficulty = SimulationDifficulty.MEDIUM,
        weather = "Clear Night (Unlit Road)",
        roadGripReduction = "5% Friction Loss (Night Dew)",
        aiMode = "Night Glare Protection & Edge-Line Tracking AI Active",
        description = "Driving at night along an unlit stretch connecting barangays in Dagami, an oncoming SUV approaches with blinding high-beam headlights and refuses to dim them despite your brief flash.",
        hazards = listOf(
            "⚠️ Hazard 1: Blinding oncoming SUV high-beam glare causing temporary night blindness",
            "⚠️ Hazard 2: Unlit rural road shoulders where pedestrians or cyclists may be present"
        ),
        prompt = "What is the safest way to maintain lane control and night vision?",
        options = listOf(
            DecisionOption(
                id = "s11_a",
                label = "Option A",
                description = "Switch your own headlights to high beam and leave them on in retaliation.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Retaliatory high beams violate R.A. 4136, Sec. 34(c) and leave BOTH drivers blinded as they pass each other on a narrow barangay road."
            ),
            DecisionOption(
                id = "s11_b",
                label = "Option B (Recommended)",
                description = "Keep your headlights on low beam, reduce speed, and avert your gaze toward the white edge line on the right side of the road.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Keeping low beams on, slowing down, and tracking the right white edge line preserves retinal night adaptation and keeps your car safely positioned.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s11_c",
                label = "Option C",
                description = "Stare directly at the oncoming headlights to judge the SUV's exact lane position.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Staring into high-intensity LED/halogen high beams bleaches your retina, leaving you blind for 3–5 seconds after the SUV passes."
            ),
            DecisionOption(
                id = "s11_d",
                label = "Option D",
                description = "Close one eye and maintain 60 km/h until the vehicle passes.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "Closing one eye eliminates depth perception while maintaining 60 km/h on an unlit barangay road."
            )
        ),
        timeLimitSeconds = 20,
        xpReward = 0,
        hazardIdentified = "Refusal of oncoming SUV to dim blinding high-beam headlights on an unlit Dagami barangay road.",
        safetyPrinciple = "R.A. 4136, Sec. 34(c) — Headlights & Dimming Requirement: Drivers must dim headlights within 200 meters of an oncoming vehicle; retaliatory high beams blind both drivers.",
        recommendedAction = "Looking at the right roadside edge line preserves your night vision while keeping your vehicle safely centered in your lane.",
        topicTag = "Night Driving & Glare Management",
        legalReference = "R.A. 4136, Sec. 34(c) — Headlights & Dimming Requirement: Drivers must dim headlights within 200 meters of an oncoming vehicle; retaliatory high beams blind both drivers."
    )

    val scenario12 = SimulationScenario(
        id = "sim_12",
        scenarioNumber = 12,
        simId = "SIM-033",
        title = "12 — Unsecured Carabao / Livestock Crossing on a Rural Farm-to-Market Road",
        difficulty = SimulationDifficulty.MEDIUM,
        weather = "Overcast Daylight",
        roadGripReduction = "10% Friction Loss (Muddy Shoulder)",
        aiMode = "Rural Livestock & Startle Prevention AI Active",
        description = "Rounding a gentle bend on a rural Dagami road bordered by rice paddies, you see a farmer leading two carabaos along the narrow shoulder, with one animal stepping onto the concrete pavement.",
        hazards = listOf(
            "⚠️ Hazard 1: Heavy carabao stepping onto concrete farm-to-market lane",
            "⚠️ Hazard 2: Unpredictable animal startle reflex if exposed to loud horns or speeding cars"
        ),
        prompt = "How should you safely pass or yield to the farmer and carabaos?",
        options = listOf(
            DecisionOption(
                id = "s12_a",
                label = "Option A",
                description = "Blast a loud, prolonged horn to scare the animals off the road.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Loud horns panic carabaos and livestock, often causing them to bolt directly across the concrete into your windshield."
            ),
            DecisionOption(
                id = "s12_b",
                label = "Option B (Recommended)",
                description = "Slow down to a crawl (10–15 km/h), give a wide berth without loud honking, and wait for the farmer to guide the animals clear.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Slowing to 10–15 km/h without startling the animals allows the farmer to keep full control of the carabaos and ensures safe clearance.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s12_c",
                label = "Option C",
                description = "Accelerate quickly past the gap before the second carabao moves.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Rushing close to a 500-kg draft animal can startle it into swinging wide, resulting in a severe collision."
            ),
            DecisionOption(
                id = "s12_d",
                label = "Option D",
                description = "Flash high beams rapidly while passing at 40 km/h.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "40 km/h is dangerously fast next to livestock on a narrow farm road with muddy shoulders."
            )
        ),
        timeLimitSeconds = 20,
        xpReward = 0,
        hazardIdentified = "Farmer leading two carabaos along a narrow rural rice-paddy road with one animal encroaching onto the lane.",
        safetyPrinciple = "R.A. 4136, Sec. 35(a) & Rural Road Right-of-Way Courtesy — Drivers must exercise extreme caution around draft animals and livestock on rural highways.",
        recommendedAction = "Loud horns startle carabaos and cattle, causing them to bolt unpredictably directly into the path of your vehicle.",
        topicTag = "Rural Roads & Livestock Hazards",
        legalReference = "R.A. 4136, Sec. 35(a) & Rural Road Right-of-Way Courtesy — Drivers must exercise extreme caution around draft animals and livestock on rural highways."
    )

    val scenario13 = SimulationScenario(
        id = "sim_13",
        scenarioNumber = 13,
        simId = "SIM-023",
        title = "13 — Navigating a Multi-Lane Roundabout / Rotonda Yield",
        difficulty = SimulationDifficulty.MEDIUM,
        weather = "Clear Daylight",
        roadGripReduction = "0% Friction Loss (Dry Asphalt)",
        aiMode = "Rotonda Circulating Priority & Lane Discipline AI Active",
        description = "You are entering a circular rotonda intending to take the third exit (turning left). Inside the circle, a sedan is already circulating from your left toward your path.",
        hazards = listOf(
            "⚠️ Hazard 1: Sedan already circulating inside the rotonda approaching from your left",
            "⚠️ Hazard 2: Multi-lane exit conflict if entering or exiting from the wrong lane"
        ),
        prompt = "What is the correct procedure for entering and exiting the rotonda?",
        options = listOf(
            DecisionOption(
                id = "s13_a",
                label = "Option A",
                description = "Enter the roundabout immediately ahead of the circulating sedan since you are entering from the right.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Standard four-way right-of-way is reversed at roundabouts: vehicles already circulating inside the rotonda ALWAYS have priority over entering vehicles."
            ),
            DecisionOption(
                id = "s13_b",
                label = "Option B (Recommended)",
                description = "Yield at the entry line until the circulating sedan passes, enter the inner lane, and signal right before exiting.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Yielding at the entry line to circulating traffic, using the inner lane for a third-exit turn, and signaling right before exiting follows LTO rotonda standards.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s13_c",
                label = "Option C",
                description = "Stop inside the roundabout circle after entering to let other cars pass.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Stopping abruptly inside an active roundabout disrupts circulating flow and causes chain rear-end collisions."
            ),
            DecisionOption(
                id = "s13_d",
                label = "Option D",
                description = "Enter the outer lane and cut across all lanes without signaling at the third exit.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "Riding the outer lane past early exits and cutting across unsignaled conflicts with inner-lane vehicles exiting lawfully."
            )
        ),
        timeLimitSeconds = 20,
        xpReward = 0,
        hazardIdentified = "Vehicle already circulating from the left inside a multi-lane rotonda while planning a third-exit maneuver.",
        safetyPrinciple = "LTO Rotonda Traffic Rules — Vehicles already circulating inside a roundabout always hold the right-of-way over vehicles entering the circle.",
        recommendedAction = "Always yield to traffic on your left before entering a rotonda, and use your right turn signal just after passing the exit prior to yours.",
        topicTag = "Roundabouts & Rotonda Priority",
        legalReference = "LTO Rotonda Traffic Rules — Vehicles already circulating inside a roundabout always hold the right-of-way over vehicles entering the circle."
    )

    val scenario14 = SimulationScenario(
        id = "sim_14",
        scenarioNumber = 14,
        title = "14 — Motorcycle Lane-Splitting Inside a Truck's Blind Spot ('No-Zone')",
        difficulty = SimulationDifficulty.MEDIUM,
        weather = "Clear Daylight",
        roadGripReduction = "0% Friction Loss (Dry Asphalt)",
        aiMode = "Heavy Truck No-Zone & Pinch-Point Prevention AI Active",
        description = "You are driving beside a 10-wheeler wing van approaching a narrow bridge in Dagami. A motorcycle rider begins squeezing between your car and the truck's right side blind spot.",
        hazards = listOf(
            "⚠️ Hazard 1: Motorcycle squeezing into the 10-wheeler truck's right-side 'No-Zone' blind spot",
            "⚠️ Hazard 2: Narrow Dagami bridge deck eliminating lateral escape room ahead"
        ),
        prompt = "How do you eliminate this deadly pinch point before the narrow bridge?",
        options = listOf(
            DecisionOption(
                id = "s14_a",
                label = "Option A",
                description = "Speed up to close the gap and prevent the motorcycle from squeezing through.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Accelerating to trap a filtering motorcycle beside a 10-wheeler wing van before a narrow bridge can crush the rider."
            ),
            DecisionOption(
                id = "s14_b",
                label = "Option B (Recommended)",
                description = "Ease off the accelerator smoothly, drop back behind the truck's rear axle, and create space for both the truck and motorcycle to clear the bridge.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Easing off the gas and dropping behind the 10-wheeler immediately dissolves the three-wide pinch point before the narrow bridge.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s14_c",
                label = "Option C",
                description = "Maintain exact parallel speed beside the truck cab across the narrow bridge.",
                isCorrect = false,
                riskLevel = "Moderate Risk",
                explanation = "Lingering alongside a heavy truck's right blind spot across a narrow bridge leaves you and the rider trapped if the truck drifts."
            ),
            DecisionOption(
                id = "s14_d",
                label = "Option D",
                description = "Swerve onto the pedestrian walkway of the bridge to avoid the motorcycle.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Mounting a raised bridge walkway endangers pedestrians and risks striking the bridge parapet."
            )
        ),
        timeLimitSeconds = 20,
        xpReward = 0,
        hazardIdentified = "Three-vehicle pinch point forming with a lane-splitting motorcycle inside a 10-wheeler's right blind spot before a narrow bridge.",
        safetyPrinciple = "R.A. 4136, Sec. 41 & Defensive Space Management — Never linger alongside heavy commercial vehicles where their side mirrors cannot detect smaller vehicles.",
        recommendedAction = "Heavy trucks have massive blind spots along their right flank. Dropping back 2 seconds eliminates the pinch point entirely.",
        topicTag = "Heavy Truck Blind Spots & Motorcycle Safety",
        legalReference = "R.A. 4136, Sec. 41 & Defensive Space Management — Never linger alongside heavy commercial vehicles where their side mirrors cannot detect smaller vehicles."
    )

    val scenario15 = SimulationScenario(
        id = "sim_15",
        scenarioNumber = 15,
        simId = "SIM-013",
        title = "15 — Incoming Phone Call & Navigation Alert While Driving in Traffic",
        difficulty = SimulationDifficulty.MEDIUM,
        weather = "Clear Daylight",
        roadGripReduction = "0% Friction Loss (Dry Concrete)",
        aiMode = "R.A. 10913 Anti-Distracted Driving Compliance AI Active",
        description = "While driving through busy municipal traffic at 35 km/h, your smartphone placed on the passenger seat rings repeatedly and displays an urgent text message.",
        hazards = listOf(
            "⚠️ Hazard 1: Cognitive and visual distraction from ringing smartphone on passenger seat",
            "⚠️ Hazard 2: Dense municipal traffic at 35 km/h where 3 seconds blind equals ~30 meters"
        ),
        prompt = "What is the only legal and safe action under R.A. 10913?",
        options = listOf(
            DecisionOption(
                id = "s15_a",
                label = "Option A",
                description = "Pick up the phone briefly with one hand to read the message while steering with the other.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Holding and reading a mobile phone while moving is a direct violation of R.A. 10913 and causes ~10 meters per second of blind driving at 35 km/h."
            ),
            DecisionOption(
                id = "s15_b",
                label = "Option B",
                description = "Wait until you are stopped at a red traffic light, then hold the phone to reply quickly.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "R.A. 10913 explicitly prohibits holding or texting on a mobile device even while temporarily stopped at a red traffic signal or intersection."
            ),
            DecisionOption(
                id = "s15_c",
                label = "Option C (Recommended)",
                description = "Ignore the phone while moving, pull safely off the roadway into a legal parking area, and engage the parking brake before checking it.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Ignoring the ringing device until legally parked off the roadway with the parking brake set fully complies with R.A. 10913 and protects surrounding road users.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s15_d",
                label = "Option D",
                description = "Place the phone on your lap and glance down intermittently between traffic gaps.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Lap-texting forces your eyes completely off the windshield and peripheral mirrors, making you blind to pedestrians and sudden stops."
            )
        ),
        timeLimitSeconds = 15,
        xpReward = 0,
        hazardIdentified = "Ringing smartphone and urgent text message tempting handheld distraction in busy 35 km/h municipal traffic.",
        safetyPrinciple = "R.A. 10913 (Anti-Distracted Driving Act) — Strictly prohibits holding or using mobile communication devices while driving or even while temporarily stopped at a red light.",
        recommendedAction = "At 35 km/h, looking at a text for just 3 seconds means driving nearly 30 meters completely blind. Pull over and park safely first.",
        topicTag = "Distracted Driving & R.A. 10913",
        legalReference = "R.A. 10913 (Anti-Distracted Driving Act) — Strictly prohibits holding or using mobile communication devices while driving or even while temporarily stopped at a red light."
    )

    val scenario16 = SimulationScenario(
        id = "sim_16",
        scenarioNumber = 16,
        title = "16 — Sudden Brake Fade / Hydraulic Failure on a Steep Upland Descent",
        difficulty = SimulationDifficulty.HARD,
        weather = "Light Rain",
        roadGripReduction = "20% Friction Loss (Wet Mountain Grade)",
        aiMode = "Emergency Hydraulic Brake Failure & Engine Braking AI Active",
        description = "Descending a steep upland barangay road in Dagami, you press the brake pedal and it sinks straight to the floor with zero stopping resistance as speed builds rapidly toward a sharp curve.",
        hazards = listOf(
            "⚠️ Hazard 1: Total hydraulic brake pedal loss on a steep downhill grade",
            "⚠️ Hazard 2: Wet mountain curve ahead with 20% reduced surface friction"
        ),
        prompt = "What emergency control sequence must you execute immediately?",
        options = listOf(
            DecisionOption(
                id = "s16_a",
                label = "Option A",
                description = "Turn off the ignition key immediately to stop the engine.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Shutting off the ignition while moving locks the steering column and disables power steering boost, guaranteeing a crash at the upcoming curve."
            ),
            DecisionOption(
                id = "s16_b",
                label = "Option B (Recommended)",
                description = "Pump the brake pedal rapidly to rebuild hydraulic pressure, downshift progressively to lower gears (L/2/1) for engine braking, activate hazard lights, and apply the parking brake gradually.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Rapid pedal pumping can restore residual hydraulic pressure, progressive downshifting uses engine compression to slow the car, and gradual handbrake application avoids rear-wheel lockup.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s16_c",
                label = "Option C",
                description = "Yank the mechanical handbrake upward with full force in one sudden motion.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Yanking the handbrake at speed locks the rear wheels on wet pavement, triggering an uncontrollable spin on the mountain descent."
            ),
            DecisionOption(
                id = "s16_d",
                label = "Option D",
                description = "Shift into Neutral (N) and coast until the road flattens out.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Shifting into Neutral disconnects engine braking completely, causing gravity to accelerate the vehicle uncontrollably into the sharp curve."
            )
        ),
        timeLimitSeconds = 15,
        xpReward = 0,
        hazardIdentified = "Complete brake pedal fade/hydraulic loss while descending a wet steep upland road toward a sharp curve.",
        safetyPrinciple = "LTO Defensive Driving & Emergency Vehicle Control Protocol — Turning off the ignition locks the steering wheel and disables power steering; shifting to Neutral removes vital engine braking.",
        recommendedAction = "Never turn off the ignition while moving! Downshifting uses engine compression to slow the vehicle safely while keeping steering control intact.",
        topicTag = "Emergency Brake Failure & Engine Braking",
        legalReference = "LTO Defensive Driving & Emergency Vehicle Control Protocol — Turning off the ignition locks the steering wheel and disables power steering; shifting to Neutral removes vital engine braking."
    )

    val scenario17 = SimulationScenario(
        id = "sim_17",
        scenarioNumber = 17,
        title = "17 — Severe Hydroplaning on Flooded Highway Ruts",
        difficulty = SimulationDifficulty.HARD,
        weather = "Heavy Monsoon Rain",
        roadGripReduction = "35% Friction Loss (Standing Water / Aquaplaning)",
        aiMode = "Aquaplaning Skid Recovery & Traction Restoration AI Active",
        description = "Driving at 65 km/h during a typhoon squall, your front tires hit a sheet of standing rainwater. The steering wheel suddenly feels weightless and the front end begins drifting toward the shoulder.",
        hazards = listOf(
            "⚠️ Hazard 1: Front tires floating on a water wedge with zero steering friction (35% grip loss)",
            "⚠️ Hazard 2: Sudden spin-out hazard if wheels are turned sharply or locked when grip returns"
        ),
        prompt = "How must you recover from active hydroplaning?",
            options = listOf(
            DecisionOption(
                id = "s17_a",
                label = "Option A",
                description = "Slam the brakes hard and turn the steering wheel sharply back toward the center.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Hard braking and sharp steering angle the front tires so that the instant they regain asphalt contact, the car snaps violently into a spin."
            ),
            DecisionOption(
                id = "s17_b",
                label = "Option B (Recommended)",
                description = "Ease your foot completely off the accelerator without braking, hold the steering wheel steady in the direction you want to go, and wait for tire tread contact to return.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Smoothly lifting off the throttle shifts gentle weight onto the front tires so they slice back through the water layer while pointed safely down your lane.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s17_c",
                label = "Option C",
                description = "Accelerate slightly to power the front wheels through the puddle.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Adding throttle spins the floating tires faster, deepening the hydrodynamic water wedge and prolonging total loss of steering."
            ),
            DecisionOption(
                id = "s17_d",
                label = "Option D",
                description = "Pull the emergency parking brake to stop the rear wheels from sliding.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Locking the rear wheels with the parking brake during aquaplaning causes an immediate 180-degree fishtail spin."
            )
        ),
        timeLimitSeconds = 15,
        xpReward = 0,
        hazardIdentified = "Active front-wheel hydroplaning at 65 km/h on standing typhoon rainwater with weightless steering.",
        safetyPrinciple = "R.A. 4136, Sec. 35(a) & Wet-Weather Skid Recovery Dynamics — Braking or sharp steering while tires are floating on a water wedge induces an uncontrollable spin.",
        recommendedAction = "Hydroplaning happens when water builds up faster than tire treads can channel it away. Gentle deceleration lets gravity settle the tires back onto the pavement.",
        topicTag = "Hydroplaning & Skid Recovery",
        legalReference = "R.A. 4136, Sec. 35(a) & Wet-Weather Skid Recovery Dynamics — Braking or sharp steering while tires are floating on a water wedge induces an uncontrollable spin."
    )

    val scenario18 = SimulationScenario(
        id = "sim_18",
        scenarioNumber = 18,
        simId = "SIM-007",
        title = "18 — Yielding to a Code-3 Ambulance on a Narrow Two-Lane Bridge Approach",
        difficulty = SimulationDifficulty.HARD,
        weather = "Heavy Monsoon Rain",
        roadGripReduction = "25% Friction Loss (Wet Asphalt)",
        aiMode = "Code-3 Emergency Corridor & Bottleneck Clearance AI Active",
        description = "You are 20 meters from entering a narrow single-lane-each-way bridge during heavy rain when a municipal ambulance with sirens and flashing red/blue beacons approaches rapidly from behind.",
        hazards = listOf(
            "⚠️ Hazard 1: Rapidly approaching Code-3 ambulance 20 meters before a narrow bridge bottleneck",
            "⚠️ Hazard 2: Heavy monsoon rain with 25% wet-asphalt friction loss"
        ),
        prompt = "Where and how must you yield to give the ambulance fastest, safest passage?",
        options = listOf(
            DecisionOption(
                id = "s18_a",
                label = "Option A",
                description = "Stop immediately right in the middle of the narrow bridge deck.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Stopping inside a narrow single-lane bridge blocks the corridor completely, trapping the ambulance behind you if oncoming traffic enters."
            ),
            DecisionOption(
                id = "s18_b",
                label = "Option B (Recommended)",
                description = "Signal right, pull over as far right onto the wide approach shoulder BEFORE the bridge entrance, and come to a complete stop until the ambulance passes.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Pulling onto the wide approach shoulder and stopping BEFORE the 20-meter bridge entrance gives the ambulance an unobstructed straight path across the bridge under R.A. 4136, Sec. 49.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s18_c",
                label = "Option C",
                description = "Accelerate across the bridge at 75 km/h ahead of the ambulance, then pull over on the far side.",
                isCorrect = false,
                riskLevel = "Suboptimal Safe Decision",
                explanation = "While clearing a bottleneck can work when already on a bridge, accelerating to 75 km/h in heavy monsoon rain when you still have 20 meters to yield safely BEFORE the bridge elevates wet-skid risk.",
                tier = SimulationTier.SAFE_DECISION
            ),
            DecisionOption(
                id = "s18_d",
                label = "Option D",
                description = "Continue at normal speed until the ambulance uses its PA speaker.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Failing to yield immediately upon hearing sirens and seeing emergency beacons violates R.A. 4136, Sec. 49 and delays critical medical transport."
            )
        ),
        timeLimitSeconds = 15,
        xpReward = 0,
        hazardIdentified = "Code-3 municipal ambulance approaching from behind 20 meters before a narrow rain-slicked two-lane bridge.",
        safetyPrinciple = "R.A. 4136, Sec. 49 — Right-of-Way for Police, Fire, and Ambulance Vehicles: Drivers must immediately drive to a position parallel to and as close as possible to the right-hand edge of the highway and stop.",
        recommendedAction = "Never stop inside a bridge or intersection where an emergency vehicle cannot pass around you—yield before entering the bottleneck.",
        topicTag = "Emergency Vehicle Right-of-Way",
        legalReference = "R.A. 4136, Sec. 49 — Right-of-Way for Police, Fire, and Ambulance Vehicles: Drivers must immediately drive to a position parallel to and as close as possible to the right-hand edge of the highway and stop."
    )

    val scenario19 = SimulationScenario(
        id = "sim_19",
        scenarioNumber = 19,
        title = "19 — Blind Mountain Curve Encroachment by an Overloaded Oncoming Truck",
        difficulty = SimulationDifficulty.HARD,
        weather = "Dense Night Fog",
        roadGripReduction = "30% Friction Loss (Foggy / Slick Asphalt)",
        aiMode = "Head-On Collision Evasion & Escape Shoulder AI Active",
        description = "Navigating a sharp blind curve in dense fog at night, headlights suddenly appear encroaching halfway across your lane as an overloaded cargo truck swings wide around the bend.",
        hazards = listOf(
            "⚠️ Hazard 1: Overloaded cargo truck encroaching halfway into your lane around a blind curve",
            "⚠️ Hazard 2: Dense night fog and slick mountain asphalt (30% friction loss)"
        ),
        prompt = "What split-second evasive action prevents a head-on collision?",
        options = listOf(
            DecisionOption(
                id = "s19_a",
                label = "Option A",
                description = "Swerve left into the opposing lane to go around the truck's cab.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Never swerve left into the oncoming lane: the encroaching truck driver will instinctively steer back into their own lane, causing a fatal head-on impact."
            ),
            DecisionOption(
                id = "s19_b",
                label = "Option B (Recommended)",
                description = "Brake firmly in a straight line while steering toward the right shoulder/escape space, and sound your horn/flash lights.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "Braking firmly before turning smoothly toward the right escape shoulder while alerting the truck driver maximizes clearance away from the encroaching trailer.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s19_c",
                label = "Option C",
                description = "Freeze and hold your exact lane position expecting the heavy truck to swerve back instantly.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "An overloaded cargo truck on slick foggy asphalt has massive rotational inertia and physically cannot snap back into its lane instantaneously."
            ),
            DecisionOption(
                id = "s19_d",
                label = "Option D",
                description = "Accelerate to slip past the truck before its trailer swings wider.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Accelerating into a closing gap around a blind foggy curve multiplies impact energy and guarantees contact with the wide-swinging trailer."
            )
        ),
        timeLimitSeconds = 15,
        xpReward = 0,
        hazardIdentified = "Overloaded oncoming cargo truck swinging halfway across your lane on a sharp blind curve in dense night fog.",
        safetyPrinciple = "R.A. 4136, Sec. 37 & Sec. 41(b) — Driving on Right Side of Highway & Blind Curve Safety: Never swerve left into oncoming lanes, as the encroaching driver will instinctively try to return right.",
        recommendedAction = "The golden rule of head-on avoidance: 'Aim for the right ditch, never the left lane.' Heavy trucks cannot reverse momentum quickly on foggy curves.",
        topicTag = "Blind Curves & Head-On Avoidance",
        legalReference = "R.A. 4136, Sec. 37 & Sec. 41(b) — Driving on Right Side of Highway & Blind Curve Safety: Never swerve left into oncoming lanes, as the encroaching driver will instinctively try to return right."
    )

    val scenario20 = SimulationScenario(
        id = "sim_20",
        scenarioNumber = 20,
        simId = "SIM-019",
        title = "20 — High-Speed Front Tire Blowout on the Leyte Provincial Highway",
        difficulty = SimulationDifficulty.HARD,
        weather = "Clear Daylight",
        roadGripReduction = "30% Friction Loss (Mechanical Tire Failure)",
        aiMode = "Blowout Stability Control & Shoulder Recovery AI Active",
        description = "Cruising at 70 km/h on an open highway stretch, a loud bang erupts from your front-left wheel and the steering wheel yanks violently to the left as the tire shreds.",
        hazards = listOf(
            "⚠️ Hazard 1: Violent leftward yaw drag toward oncoming traffic from shredded front-left tire",
            "⚠️ Hazard 2: Immediate rollover or spin-out danger if hard brakes are applied at 70 km/h"
        ),
        prompt = "What is the exact vehicle control procedure to survive a front-tire blowout?",
        options = listOf(
            DecisionOption(
                id = "s20_a",
                label = "Option A",
                description = "Slam the brake pedal immediately to stop the car as fast as possible.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Slamming the brakes shifts heavy forward load onto the collapsed front-left rim, digging it into the asphalt and causing an instant spin or rollover."
            ),
            DecisionOption(
                id = "s20_b",
                label = "Option B (Recommended)",
                description = "Grip the steering wheel firmly at 9-and-3 with both hands, counter-steer gently to keep straight, gradually lift off the accelerator (do NOT brake hard), and coast onto the right shoulder once speed drops below 30 km/h.",
                isCorrect = true,
                riskLevel = "Safe Choice",
                explanation = "A firm two-handed 9-and-3 grip with smooth counter-steering and gradual throttle release keeps the vehicle balanced upright until safe to steer onto the right shoulder.",
                tier = SimulationTier.PERFECT_SIMULATION,
                aiRecommended = true
            ),
            DecisionOption(
                id = "s20_c",
                label = "Option C",
                description = "Turn the steering wheel sharply to the right to fight the pull.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Over-correcting sharply to the right with a compromised front tire destabilizes the rear axle and launches the car off the highway embankment."
            ),
            DecisionOption(
                id = "s20_d",
                label = "Option D",
                description = "Engage the handbrake while still traveling at 70 km/h.",
                isCorrect = false,
                riskLevel = "High Risk",
                explanation = "Pulling the handbrake at 70 km/h locks the rear tires while the front-left tire is blown, throwing the vehicle into a violent high-speed spin."
            )
        ),
        timeLimitSeconds = 15,
        xpReward = 0,
        hazardIdentified = "Explosive front-left tire blowout at 70 km/h pulling the vehicle sharply left toward oncoming traffic.",
        safetyPrinciple = "LTO Emergency Vehicle Handling Standards — Hard braking during a front-tire blowout shifts weight forward onto the collapsed rim, causing immediate rollover or spin.",
        recommendedAction = "In a tire blowout, resist the instinct to brake! Keep your foot off the brake until the vehicle slows naturally and you have full directional control.",
        topicTag = "Mechanical Failures & Tire Blowout Recovery",
        legalReference = "LTO Emergency Vehicle Handling Standards — Hard braking during a front-tire blowout shifts weight forward onto the collapsed rim, causing immediate rollover or spin."
    )

    val all: List<SimulationScenario> = listOf(
        scenario01, scenario02, scenario03, scenario04, scenario05,
        scenario06, scenario07, scenario08, scenario09, scenario10,
        scenario11, scenario12, scenario13, scenario14, scenario15,
        scenario16, scenario17, scenario18, scenario19, scenario20
    ) + Sim40Scenarios.all // new questions from the 40-question content reference (docs/simulation-40)
}
