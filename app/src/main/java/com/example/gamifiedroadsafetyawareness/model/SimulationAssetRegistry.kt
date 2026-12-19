package com.example.gamifiedroadsafetyawareness.model

/**
 * Dedicated Asset Mapping and Metadata Registry for all 20 Dagami, Leyte
 * RoadSafe AI Visual Driving Hazard Simulation Scenarios.
 *
 * Maps Scenario IDs (sim_01 .. sim_20) to visual perspectives, statutory Philippine
 * traffic law references (R.A. 4136, R.A. 10913, DPWH, LTO), and bilingual 3-stage
 * 3D driving demonstration captions.
 */
object SimulationAssetRegistry {

    data class SimulationAssetMetadata(
        val scenarioId: String,
        val scenarioNumber: Int,
        val title: String,
        val difficulty: SimulationDifficulty,
        val visualPerspective: String,
        val legalReference: String,
        val legalReferenceFil: String,
        val hazardCategory: String,
        val hazardIdentified: String,
        val hazardIdentifiedFil: String,
        val safeActionSummary: String,
        val safeActionSummaryFil: String,
        val unsafeConsequenceSummary: String,
        val unsafeConsequenceSummaryFil: String,
        val step1CaptionEn: String,
        val step1CaptionFil: String,
        val step2CaptionEn: String,
        val step2CaptionFil: String,
        val step3CaptionEn: String,
        val step3CaptionFil: String
    )

    data class ValidationResult(
        val isValid: Boolean,
        val totalMapped: Int,
        val missingScenarios: List<Int>,
        val issues: List<String>
    )

    /**
     * Phase 11 Automated Media Validation Status.
     * A question is NEVER marked COMPLETE based only on a metadata reference—both the WebP image
     * and MP4 demonstration video must physically exist, pass format/header validation, and map
     * to the scenario's own stable ID.
     */
    enum class SimulationMediaStatus {
        COMPLETE,
        MISSING_IMAGE,
        MISSING_VIDEO,
        INVALID_MEDIA,
        MISMATCHED_MEDIA,
        PENDING_GENERATION
    }

    /**
     * Phase 7 Individual Question-to-Media Record.
     */
    data class QuestionMediaRecord(
        val questionId: String,
        val scenarioNumber: Int,
        val simId: String,
        val scenarioImage: String,
        val demonstrationVideo: String,
        val difficulty: SimulationDifficulty,
        val mediaStatus: SimulationMediaStatus,
        val mediaVersion: Int = 1
    )

    private data class FpvSim40Captions(
        val simId: String,
        val visualPerspective: String,
        val hazardIdentifiedEn: String,
        val hazardIdentifiedFil: String,
        val safeActionEn: String,
        val safeActionFil: String,
        val step1En: String,
        val step1Fil: String,
        val step2En: String,
        val step2Fil: String,
        val step3En: String,
        val step3Fil: String
    )

    private val registry: Map<Int, SimulationAssetMetadata> = mapOf(
        1 to SimulationAssetMetadata(
            scenarioId = "sim_01",
            scenarioNumber = 1,
            title = "01 — Pedestrian Crosswalk Near Dagami Public Market",
            difficulty = SimulationDifficulty.EASY,
            visualPerspective = "Driver POV • Dagami Public Market",
            legalReference = "R.A. 4136, Sec. 42(c) — Right-of-Way of Pedestrians at Marked Crosswalks",
            legalReferenceFil = "R.A. 4136, Sec. 42(c) — Karapatan sa Daan ng mga Tumatawid sa Pedestrian Lane",
            hazardCategory = "Pedestrian Safety & Market Crosswalks",
            hazardIdentified = "Elderly market vendor carrying baskets stepping onto crosswalk near parked tricycles.",
            hazardIdentifiedFil = "Matandang tindera na tumatawid sa pedestrian lane sa tabi ng mga nakaparadang tricycle.",
            safeActionSummary = "Decelerate smoothly, stop completely before the crosswalk line, and wait until the vendor crosses.",
            safeActionSummaryFil = "Magbagal nang maayos, ganap na huminto bago ang crosswalk line, at hintaying makatawid ang tindera.",
            unsafeConsequenceSummary = "Honking, flashing lights, or swerving around a pedestrian in a crosswalk violates R.A. 4136 and risks a pedestrian strike.",
            unsafeConsequenceSummaryFil = "Ang pagbusina o pag-iwas habang may tumatawid ay labag sa R.A. 4136 at mapanganib sa buhay.",
            step1CaptionEn = "Approaching Dagami Public Market at 30 km/h; elderly vendor steps onto crosswalk near parked tricycles.",
            step1CaptionFil = "Papalapit sa Dagami Public Market sa 30 km/h; tumapak sa crosswalk ang matandang tindera.",
            step2CaptionEn = "Driver decelerates smoothly and stops completely behind the white crosswalk limit line.",
            step2CaptionFil = "Banayad na nagpreno ang driver at ganap na huminto sa likod ng linya ng pedestrian lane.",
            step3CaptionEn = "Vendor crosses safely to the far curb before the vehicle proceeds under R.A. 4136, Sec. 42(c).",
            step3CaptionFil = "Ligtas na nakatawid ang tindera bago muling umusad ang sasakyan alinsunod sa R.A. 4136."
        ),
        2 to SimulationAssetMetadata(
            scenarioId = "sim_02",
            scenarioNumber = 2,
            title = "02 — The Amber (Yellow) Traffic Light Dilemma at Poblacion Intersection",
            difficulty = SimulationDifficulty.EASY,
            visualPerspective = "Driver POV • Poblacion Junction",
            legalReference = "R.A. 4136 & LTO Traffic Signal Standards — Mandatory Safe Stop on Steady Amber Signal",
            legalReferenceFil = "R.A. 4136 at LTO Traffic Signal Standards — Ligtas na Paghinto sa Dilaw na Ilaw-Trapiko",
            hazardCategory = "Traffic Signals & Intersection Timing",
            hazardIdentified = "Traffic light turning steady amber 35 meters ahead at 40 km/h with clear rear space.",
            hazardIdentifiedFil = "Pagpalit ng traffic light sa dilaw (amber) sa layong 35 metro sa Poblacion intersection.",
            safeActionSummary = "Apply gradual, controlled braking to stop completely behind the white stop line.",
            safeActionSummaryFil = "Magpreno nang banayad at kontrolado upang huminto nang buo sa likod ng puting stop line.",
            unsafeConsequenceSummary = "Accelerating to 65 km/h to beat the red light invites high-impact T-bone collisions at the junction.",
            unsafeConsequenceSummaryFil = "Ang pagbilis sa 65 km/h upang habulin ang ilaw ay sanhi ng malubhang T-bone collision.",
            step1CaptionEn = "Approaching Poblacion signal at 40 km/h; light turns steady amber 35 meters before stop line.",
            step1CaptionFil = "Papalapit sa Poblacion signal sa 40 km/h; nag-dilaw ang ilaw 35 metro bago ang stop line.",
            step2CaptionEn = "With no tailgater behind, driver applies smooth progressive braking.",
            step2CaptionFil = "Dahil walang nakatutok sa likod, banayad at kontroladong nagpreno ang driver.",
            step3CaptionEn = "Vehicle stops cleanly behind the white stop line before the red phase and cross-traffic release.",
            step3CaptionFil = "Huminto nang maayos bago ang stop line bago mag-pula ang ilaw at dumaan ang kabilang linya."
        ),
        3 to SimulationAssetMetadata(
            scenarioId = "sim_03",
            scenarioNumber = 3,
            title = "03 — Active School Zone Dismissal at Dagami Central School",
            difficulty = SimulationDifficulty.EASY,
            visualPerspective = "Driver POV • Dagami Central School",
            legalReference = "R.A. 4136, Sec. 35(b) — Strict 20 km/h Maximum Speed Limit in School Zones",
            legalReferenceFil = "R.A. 4136, Sec. 35(b) — Mahigpit na 20 km/h Maximum Speed Limit sa School Zones",
            hazardCategory = "School Zones & Child Pedestrian Safety",
            hazardIdentified = "Noon school dismissal with children exiting the gate and motorcycles parked along shoulders.",
            hazardIdentifiedFil = "Labasan sa Dagami Central School kung saan maraming estudyante at motorsiklo sa gilid.",
            safeActionSummary = "Reduce speed to 20 km/h or below, scan both shoulders, and hover foot over the brake.",
            safeActionSummaryFil = "Magbagal sa 20 km/h o mas mababa, magmasid sa magkabilang gilid, at maghandang magpreno.",
            unsafeConsequenceSummary = "Driving 35–40 km/h or honking aggressively near school gates prevents stopping when a child darts out.",
            unsafeConsequenceSummaryFil = "Ang mabilis na takbo sa tapat ng paaralan ay delikado kapag may batang biglang tumawid.",
            step1CaptionEn = "Passing blue School Zone sign at Dagami Central School during 11:45 AM dismissal.",
            step1CaptionFil = "Nadaanan ang School Zone sign sa Dagami Central School sa oras ng uwian.",
            step2CaptionEn = "Driver reduces speed to 20 km/h and covers the brake while scanning between parked motorcycles.",
            step2CaptionFil = "Ibinaba sa 20 km/h ang takbo at inihanda ang preno habang nagmamasid sa mga bata.",
            step3CaptionEn = "Vehicle passes safely at 20 km/h with full stopping readiness under R.A. 4136, Sec. 35(b).",
            step3CaptionFil = "Ligtas na nakadaan sa bilis na 20 km/h nang may ganap na kahandaan sa paghinto."
        ),
        4 to SimulationAssetMetadata(
            scenarioId = "sim_04",
            scenarioNumber = 4,
            title = "04 — Four-Way Uncontrolled Barangay Intersection Stop Sign",
            difficulty = SimulationDifficulty.EASY,
            visualPerspective = "Driver POV • Barangay STOP Junction",
            legalReference = "R.A. 4136, Sec. 42(a) — Simultaneous Intersection Arrival: Yield to Vehicle on the Right",
            legalReferenceFil = "R.A. 4136, Sec. 42(a) — Panuntunan sa Right-of-Way: Magparaya sa Sasakyang Nasa Kanan",
            hazardCategory = "Intersection STOP Signs & Right-of-Way",
            hazardIdentified = "Simultaneous arrival at a barangay STOP sign with a passenger multicab on your right.",
            hazardIdentifiedFil = "Sabay na pagdating sa STOP sign ng barangay kasabay ng multicab sa iyong kanan.",
            safeActionSummary = "Come to a full wheel stop, yield right-of-way to the multicab on your right, and proceed when clear.",
            safeActionSummaryFil = "Ganap na huminto, paunahin ang multicab sa iyong kanan, at umusad kapag malinis na ang kanto.",
            unsafeConsequenceSummary = "Rolling through a STOP sign or forcing priority over the vehicle on the right causes intersection crashes.",
            unsafeConsequenceSummaryFil = "Ang hindi paghinto sa STOP sign at pag-una sa multicab sa kanan ay sanhi ng salpukan.",
            step1CaptionEn = "Arriving at octagonal red STOP sign as passenger multicab reaches cross street on the right.",
            step1CaptionFil = "Dumating sa pulang STOP sign kasabay ng pampasaherong multicab sa gawing kanan.",
            step2CaptionEn = "Driver makes a complete 0 km/h stop behind the line and yields to the multicab on the right.",
            step2CaptionFil = "Ganap na huminto (0 km/h) ang driver at pinagbigyan ang multicab na nasa kanan.",
            step3CaptionEn = "Multicab clears junction safely; driver scans left-right-left and proceeds smoothly.",
            step3CaptionFil = "Ligtas na nakalagpas ang multicab; sumuri sa kaliwa't kanan bago maayos na tumuloy."
        ),
        5 to SimulationAssetMetadata(
            scenarioId = "sim_05",
            scenarioNumber = 5,
            title = "05 — Right Turn Across a Barangay Bicycle & Motorcycle Lane",
            difficulty = SimulationDifficulty.EASY,
            visualPerspective = "Driver POV & Right Mirror • Side Street Turn",
            legalReference = "R.A. 4136, Sec. 44 & Sec. 45 — Early 30m Turn Signal & Safe Turning Clearance",
            legalReferenceFil = "R.A. 4136, Sec. 44 & Sec. 45 — Pag-signal 30m Bago Lumiko at Pag-iwas sa Right-Hook",
            hazardCategory = "Turning Safety & Two-Wheeler Right-Hook Prevention",
            hazardIdentified = "Cyclist and underbone motorcycle traveling straight along the right edge as you prepare to turn right.",
            hazardIdentifiedFil = "Siklista at motorsiklong dumederetso sa kanang gilid habang ikaw ay liliko pakanan.",
            safeActionSummary = "Signal 30m early, check right mirror and blind spot, yield to straight-going riders, then turn right.",
            safeActionSummaryFil = "Mag-signal 30m bago lumiko, suriin ang salamin at blind spot, paunahin ang siklista at rider, saka lumiko.",
            unsafeConsequenceSummary = "Overtaking and cutting sharply right across a cyclist or rider causes severe right-hook collisions.",
            unsafeConsequenceSummaryFil = "Ang biglang pagliko sa harap ng dumederetsong siklista at motorsiklo ay sanhi ng right-hook crash.",
            step1CaptionEn = "Planning right turn onto municipal side street; right mirror shows cyclist and underbone motorcycle.",
            step1CaptionFil = "Liliko pakanan; kita sa side mirror ang paparating na siklista at motorsiklo sa kanang gilid.",
            step2CaptionEn = "Driver signals right 30m early, holds position, and yields until both two-wheelers pass straight.",
            step2CaptionFil = "Nag-signal nang maaga, huminto/naghintay, at pinauna ang siklista at motorsiklo.",
            step3CaptionEn = "With right blind spot verified clear, vehicle completes a smooth, conflict-free right turn.",
            step3CaptionFil = "Nang malinis na ang kanang gilid, maayos at ligtas na nakaliko pakanan ang sasakyan."
        ),
        6 to SimulationAssetMetadata(
            scenarioId = "sim_06",
            scenarioNumber = 6,
            title = "06 — Aggressive Tailgating on the Dagami–Tanauan Provincial Road",
            difficulty = SimulationDifficulty.MEDIUM,
            visualPerspective = "Driver POV & Rearview Mirror • Provincial Road",
            legalReference = "R.A. 4136, Sec. 41(a) — Giving Way Safely to Overtaking Traffic & Defensive Courtesy",
            legalReferenceFil = "R.A. 4136, Sec. 41(a) — Ligtas na Pagbibigay-Daan sa Kanan para sa Mas Mabilis na Sasakyan",
            hazardCategory = "Tailgating Management & Road Rage De-escalation",
            hazardIdentified = "Delivery van tailgating less than one car-length behind at 60 km/h while flashing headlights.",
            hazardIdentifiedFil = "Delivery van na sobrang tutok sa likuran sa bilis na 60 km/h at nagpa-flash ng ilaw.",
            safeActionSummary = "Keep steady speed, widen forward gap, signal right, and ease slightly toward shoulder when clear to let van pass.",
            safeActionSummaryFil = "Panatilihin ang bilis, lakihan ang agwat sa harap, mag-signal pakanan, at bigyang-daan ang van kapag ligtas.",
            unsafeConsequenceSummary = "Brake-checking or racing to 85 km/h triggers high-speed rear-end crashes and dangerous road rage.",
            unsafeConsequenceSummaryFil = "Ang pag-brake-check o pakikipagkarera sa 85 km/h ay sanhi ng banggaan sa likod at road rage.",
            step1CaptionEn = "Cruising at 60 km/h on Dagami–Tanauan road; delivery van tailgates closely flashing headlights.",
            step1CaptionFil = "Tumatakbo sa 60 km/h; nakatutok sa likod at nagpa-flash ng ilaw ang delivery van.",
            step2CaptionEn = "Driver stays calm, increases forward buffer, signals right, and eases toward clear right shoulder.",
            step2CaptionFil = "Nanatiling kalmado, dinagdagan ang agwat sa harap, nag-signal pakanan, at bahagyang tumabi.",
            step3CaptionEn = "Delivery van overtakes cleanly without confrontation, restoring a safe 3-second space cushion.",
            step3CaptionFil = "Ligtas na nakalagpas ang delivery van nang walang gulo at naibalik ang ligtas na espasyo."
        ),
        7 to SimulationAssetMetadata(
            scenarioId = "sim_07",
            scenarioNumber = 7,
            title = "07 — Sudden Tropical Monsoon Downpour on Worn Asphalt",
            difficulty = SimulationDifficulty.MEDIUM,
            visualPerspective = "Rain-Swept Driver POV • Dagami Highway",
            legalReference = "R.A. 4136, Sec. 35(a) — Prudent Speed Reduction for Weather & Slick Road Surfaces",
            legalReferenceFil = "R.A. 4136, Sec. 35(a) — Pagbabawas ng Bilis Ayon sa Malakas na Ulan at Madulas na Kalsada",
            hazardCategory = "Monsoon Rain & Oily Wet Asphalt Traction",
            hazardIdentified = "Sudden monsoon rain lifting dry-spell oil residue on asphalt (25% grip loss) and dropping visibility.",
            hazardIdentifiedFil = "Biglang buhos ng ulan na nagpaangat ng langis sa aspalto (25% bawas sa kapit) at nagpalabo sa daan.",
            safeActionSummary = "Turn on low-beam headlights and wipers, cut speed by 20–30%, and double following distance to 4+ seconds.",
            safeActionSummaryFil = "Buksan ang low-beam headlights at wipers, bawasan ang bilis nang 20–30%, at gawing 4+ segundo ang agwat.",
            unsafeConsequenceSummary = "Driving 60 km/h with hazard blinkers on risks oil-film skids and disables vital turn signal communication.",
            unsafeConsequenceSummaryFil = "Ang 60 km/h habang naka-hazard lights ay madulas at pumipigil sa paggamit ng turn signals.",
            step1CaptionEn = "Heavy monsoon rain hits dry oily asphalt in Dagami, creating a slick film and low visibility.",
            step1CaptionFil = "Bumuhos ang malakas na ulan sa mamantikang aspalto, nagdulot ng dulas at malabong tanaw.",
            step2CaptionEn = "Driver activates wipers and low-beam headlights, dropping speed by 25% without hazard flashers.",
            step2CaptionFil = "Binuksan ang wipers at low-beam headlights, at nagbawas ng 25% sa bilis nang hindi naka-hazard.",
            step3CaptionEn = "Vehicle maintains stable traction with a 4+ second following cushion through the downpour.",
            step3CaptionFil = "Napanatili ang matatag na kapit ng gulong at 4+ segundong ligtas na agwat sa ulan."
        ),
        8 to SimulationAssetMetadata(
            scenarioId = "sim_08",
            scenarioNumber = 8,
            title = "08 — Emergency Braking Behind a Jeepney Stopping Without Signals",
            difficulty = SimulationDifficulty.MEDIUM,
            visualPerspective = "Driver POV • Damp Municipal Road",
            legalReference = "R.A. 4136, Sec. 46 — PUV Stopping Awareness & Assured Clear Distance Ahead",
            legalReferenceFil = "R.A. 4136, Sec. 46 — Pagpapanatili ng Ligtas na Agwat sa Likod ng Pampasaherong Sasakyan",
            hazardCategory = "Threshold Braking & Unsignaled PUV Stops",
            hazardIdentified = "Jeepney 25m ahead swerving to curb and slamming brakes on damp concrete with broken taillights.",
            hazardIdentifiedFil = "Jeepney 25m sa harap na biglang nagpreno nang walang brake lights o signal sa basang semento.",
            safeActionSummary = "Apply firm progressive threshold braking (or steady ABS), check mirrors, and stop straight behind jeepney.",
            safeActionSummaryFil = "Maglapat ng matatag na threshold braking (o ABS), sumulyap sa salamin, at huminto nang tuwid.",
            unsafeConsequenceSummary = "Swerving blindly into oncoming lanes or squeezing past on the right curb causes head-on or pedestrian crashes.",
            unsafeConsequenceSummaryFil = "Ang biglang pagkabig sa kaliwa o pagsingit sa kanan ay babangga sa kasalubong o sa pasahero.",
            step1CaptionEn = "Passenger jeepney 25m ahead abruptly brakes toward the curb with zero brake lights or signals.",
            step1CaptionFil = "Biglang kumabig at huminto ang jeepney 25m sa harap nang walang brake lights o signal.",
            step2CaptionEn = "Driver applies firm straight-line threshold/ABS braking while checking rearview mirror.",
            step2CaptionFil = "Matatag at tuwid na nagpreno (threshold/ABS) ang driver habang sumusulyap sa salamin.",
            step3CaptionEn = "Car stops straight and controlled with safe clearance behind the jeepney and boarding passenger.",
            step3CaptionFil = "Huminto nang tuwid at ligtas ang sasakyan na may sapat na agwat sa likod ng jeepney."
        ),
        9 to SimulationAssetMetadata(
            scenarioId = "sim_09",
            scenarioNumber = 9,
            title = "09 — Overtaking a Slow-Moving Cargo Truck on a Two-Lane Highway",
            difficulty = SimulationDifficulty.MEDIUM,
            visualPerspective = "Driver POV • Two-Lane Provincial Highway",
            legalReference = "R.A. 4136, Sec. 41(b) & DPWH Pavement Markings — No Overtaking on Solid Yellow Lines or Hill Crests",
            legalReferenceFil = "R.A. 4136, Sec. 41(b) at DPWH Markings — Bawal Mag-overtake sa Solid Yellow Line at Paahon",
            hazardCategory = "Overtaking Judgment & No-Passing Zones",
            hazardIdentified = "Slow 30 km/h palay cargo truck with a solid yellow line and hill rise starting just 120m ahead.",
            hazardIdentifiedFil = "Mabagal na truck ng palay (30 km/h) kung saan may solid yellow line at ahon 120m sa unahan.",
            safeActionSummary = "Hold position in your lane behind the palay truck and wait until past the solid yellow hill zone.",
            safeActionSummaryFil = "Manatili sa sariling linya sa likod ng truck at maghintay hanggang makalampas sa solid yellow zone.",
            unsafeConsequenceSummary = "Attempting to pass a long truck within 120m forces you across the solid yellow hill crest into oncoming traffic.",
            unsafeConsequenceSummaryFil = "Ang pagpilit mag-overtake sa 120m ay sasalubong sa kasalubong na sasakyan sa tuktok ng ahon.",
            step1CaptionEn = "Trailing 30 km/h loaded palay truck; solid yellow no-passing line begins 120m ahead before rise.",
            step1CaptionFil = "Nakasunod sa 30 km/h truck ng palay; may solid yellow line 120m bago ang paahong kalsada.",
            step2CaptionEn = "Driver recognizes insufficient passing distance and stays patiently centered in own lane.",
            step2CaptionFil = "Kinilala ng driver na kulang ang distansya kaya nanatili nang ligtas sa sariling linya.",
            step3CaptionEn = "Fast oncoming vehicle crests the hill safely in opposite lane, validating the no-pass decision.",
            step3CaptionFil = "Ligtas na nakalagpas ang mabilis na kasalubong mula sa ahon nang walang panganib ng salpukan."
        ),
        10 to SimulationAssetMetadata(
            scenarioId = "sim_10",
            scenarioNumber = 10,
            title = "10 — Sudden Jaywalker Emerging Behind a Parked Bus",
            difficulty = SimulationDifficulty.MEDIUM,
            visualPerspective = "Driver POV • Roadside Stopped Provincial Bus",
            legalReference = "R.A. 4136, Sec. 48 — Statutory Duty of Care to Avoid Colliding with Any Pedestrian",
            legalReferenceFil = "R.A. 4136, Sec. 48 — Tungkulin sa Pag-iingat Upang Huwag Makabangga ng Sinumang Pedestrian",
            hazardCategory = "Occluded Pedestrians & Under-Vehicle Scanning",
            hazardIdentified = "Pedestrian feet visible under the front bumper of a stopped provincial bus, about to step into your lane.",
            hazardIdentifiedFil = "Mga paa ng pedestrian na kita sa ilalim ng bumper ng nakahintong bus at akmang tatawid.",
            safeActionSummary = "Brake immediately, tap horn briefly as a warning, and prepare to stop completely before the bus front.",
            safeActionSummaryFil = "Magpreno agad, bumusina nang maikli bilang babala, at maghandang huminto bago ang harap ng bus.",
            unsafeConsequenceSummary = "Speeding past or blasting the horn without braking leads to an unavoidable close-range pedestrian impact.",
            unsafeConsequenceSummaryFil = "Ang hindi pagpreno sa tapat ng nakahintong bus ay hahantong sa pagkakasagasa sa tatawid.",
            step1CaptionEn = "Approaching stopped cargo-loading bus; pedestrian feet spotted beneath front bumper.",
            step1CaptionFil = "Papalapit sa nakahintong bus; nakita ang mga paa sa ilalim ng unahang bumper nito.",
            step2CaptionEn = "Driver brakes immediately and gives a brief warning horn tap without swerving across center line.",
            step2CaptionFil = "Agad na nagpreno ang driver at maikling bumusina nang hindi kumakabig sa kabilang linya.",
            step3CaptionEn = "Vehicle stops safely before the bus front as the alerted jaywalker pauses out of danger.",
            step3CaptionFil = "Ligtas na nakahinto ang kotse bago ang harap ng bus at naiwasan ang pagkabangga sa tao."
        ),
        11 to SimulationAssetMetadata(
            scenarioId = "sim_11",
            scenarioNumber = 11,
            title = "11 — Blinding High-Beam Glare on an Unlit Barangay Road at Night",
            difficulty = SimulationDifficulty.MEDIUM,
            visualPerspective = "Night Driver POV • Unlit Dagami Barangay Road",
            legalReference = "R.A. 4136, Sec. 34(c) — Mandatory Headlight Dimming & Anti-Glare Night Discipline",
            legalReferenceFil = "R.A. 4136, Sec. 34(c) — Paggamit ng Low Beam at Pag-iwas sa Ganting High Beam sa Gabi",
            hazardCategory = "Night Vision Protection & High-Beam Glare",
            hazardIdentified = "Oncoming SUV refusing to dim blinding high-beam headlights on a dark, unlit barangay road.",
            hazardIdentifiedFil = "Kasalubong na SUV na naka-high beam at ayaw mag-dim sa madilim na kalsada ng barangay.",
            safeActionSummary = "Keep headlights on low beam, reduce speed, and guide lane position using the right white edge line.",
            safeActionSummaryFil = "Manatili sa low beam, magbawas ng bilis, at sundan ang puting linya sa kanang gilid ng daan.",
            unsafeConsequenceSummary = "Retaliating with high beams or staring into glare blinds both drivers on a narrow unlit roadway.",
            unsafeConsequenceSummaryFil = "Ang pagganti ng high beam o pagtitig sa ilaw ay bumubulag sa parehong driver sa dilim.",
            step1CaptionEn = "Unlit Dagami barangay road at night; oncoming SUV approaches with blinding high beams.",
            step1CaptionFil = "Madilim na kalsada sa gabi; paparating ang kasalubong na SUV na nakasisilaw ang high beam.",
            step2CaptionEn = "Driver keeps low beams active, decelerates smoothly, and averts gaze to right white edge line.",
            step2CaptionFil = "Nanatili sa low beam ang driver, nagbagal, at ibinaling ang tingin sa puting linya sa kanan.",
            step3CaptionEn = "SUV passes without lane drift; preserved night vision keeps right shoulder clear and safe.",
            step3CaptionFil = "Ligtas na nakalagpas ang SUV nang nananatili ang maayos na paningin at linya ng driver."
        ),
        12 to SimulationAssetMetadata(
            scenarioId = "sim_12",
            scenarioNumber = 12,
            title = "12 — Unsecured Carabao / Livestock Crossing on a Rural Farm-to-Market Road",
            difficulty = SimulationDifficulty.MEDIUM,
            visualPerspective = "Driver POV • Dagami Rice-Paddy Rural Road",
            legalReference = "R.A. 4136, Sec. 35(a) & Rural Road Right-of-Way Courtesy — Extreme Caution Around Livestock",
            legalReferenceFil = "R.A. 4136, Sec. 35(a) at Rural Road Courtesy — Pag-iingat sa mga Hayop sa Kanayunan",
            hazardCategory = "Rural Farm-to-Market Roads & Livestock Safety",
            hazardIdentified = "Farmer leading two carabaos by rice paddies with one animal stepping onto the concrete pavement.",
            hazardIdentifiedFil = "Magsasakang may akay na dalawang kalabaw kung saan tumapak sa semento ang isang kalabaw.",
            safeActionSummary = "Slow to a 10–15 km/h crawl, give wide clearance without loud honking, and let farmer guide animals clear.",
            safeActionSummaryFil = "Magbagal sa 10–15 km/h nang walang malakas na busina at hintaying maitabi ng magsasaka ang kalabaw.",
            unsafeConsequenceSummary = "Blasting the horn or speeding startles heavy carabaos into bolting directly into your windshield.",
            unsafeConsequenceSummaryFil = "Ang malakas na busina ay nagpapagulat sa kalabaw na maaaring sumugod sa iyong sasakyan.",
            step1CaptionEn = "Rounding gentle rice-paddy bend; farmer leads two carabaos with one stepping onto pavement.",
            step1CaptionFil = "Sa kurbada sa tabi ng palayan, nakatapak sa kalsada ang isa sa dalawang akay na kalabaw.",
            step2CaptionEn = "Driver slows quietly to 12 km/h without honking and holds a wide safe buffer.",
            step2CaptionFil = "Tahimik na nagbagal sa 12 km/h nang hindi bumubusina at nagbigay ng malawak na agwat.",
            step3CaptionEn = "Farmer guides both calm carabaos onto shoulder before vehicle glides smoothly past.",
            step3CaptionFil = "Maayos na naitabi ng magsasaka ang mga kalabaw bago dahan-dahang dumaan ang sasakyan."
        ),
        13 to SimulationAssetMetadata(
            scenarioId = "sim_13",
            scenarioNumber = 13,
            title = "13 — Navigating a Multi-Lane Roundabout / Rotonda Yield",
            difficulty = SimulationDifficulty.MEDIUM,
            visualPerspective = "Driver POV • Multi-Lane Rotonda Entry",
            legalReference = "LTO Rotonda Traffic Rules — Circulating Vehicles Hold Priority Over Entering Traffic",
            legalReferenceFil = "LTO Rotonda Traffic Rules — Prayoridad sa Daan ng mga Sasakyang Umiikot na sa Rotonda",
            hazardCategory = "Roundabouts / Rotonda Yield & Exit Signaling",
            hazardIdentified = "Sedan already circulating from your left inside the rotonda as you approach to take the third exit.",
            hazardIdentifiedFil = "Sedan na umiikot na mula sa kaliwa sa loob ng rotonda habang papasok ka patungong ikatlong exit.",
            safeActionSummary = "Yield at entry line until circulating sedan passes, use inner lane, and signal right before third exit.",
            safeActionSummaryFil = "Magbigay-daan sa entry line sa umiikot na sedan, pumasok sa inner lane, at mag-signal pakanan bago lumabas.",
            unsafeConsequenceSummary = "Entering ahead of circulating traffic or cutting across outer lanes unsignaled causes side-impact crashes.",
            unsafeConsequenceSummaryFil = "Ang pagsingit sa harap ng umiikot na sasakyan sa rotonda ay nagdudulot ng banggaan sa gilid.",
            step1CaptionEn = "Approaching rotonda yield line for third exit; sedan circulates from left across entry path.",
            step1CaptionFil = "Papalapit sa entry line ng rotonda; may sedan na umiikot mula sa kaliwa.",
            step2CaptionEn = "Driver yields behind entry line until sedan clears, then enters inner circulating lane.",
            step2CaptionFil = "Huminto at nagbigay-daan muna sa sedan bago pumasok sa inner lane ng rotonda.",
            step3CaptionEn = "After second exit, driver signals right and exits cleanly through the third exit.",
            step3CaptionFil = "Pagkalagpas sa ikalawang exit, nag-signal pakanan at maayos na lumabas sa ikatlong exit."
        ),
        14 to SimulationAssetMetadata(
            scenarioId = "sim_14",
            scenarioNumber = 14,
            title = "14 — Motorcycle Lane-Splitting Inside a Truck's Blind Spot ('No-Zone')",
            difficulty = SimulationDifficulty.MEDIUM,
            visualPerspective = "Driver POV • 10-Wheeler Wing Van & Narrow Bridge",
            legalReference = "R.A. 4136, Sec. 41 & Defensive Space Management — Avoiding Heavy Commercial Vehicle No-Zones",
            legalReferenceFil = "R.A. 4136, Sec. 41 at Defensive Space Management — Pag-iwas sa Blind Spot ng Malalaking Truck",
            hazardCategory = "Truck No-Zones & Narrow Bridge Bottlenecks",
            hazardIdentified = "Motorcycle squeezing between your car and a 10-wheeler wing van's right blind spot before a narrow bridge.",
            hazardIdentifiedFil = "Motorsiklong sumisingit sa pagitan mo at ng blind spot ng 10-wheeler bago ang makipot na tulay.",
            safeActionSummary = "Ease off throttle smoothly, drop back behind truck's rear axle, and dissolve the pinch point before bridge.",
            safeActionSummaryFil = "Bitiwan nang marahan ang gas, magpaiwan sa likod ng truck, at bigyang-espasyo ang truck at motor.",
            unsafeConsequenceSummary = "Speeding up to block the rider or staying parallel across the narrow bridge creates a lethal crush zone.",
            unsafeConsequenceSummaryFil = "Ang pakikipagsabayan sa truck at motor papasok sa makipot na tulay ay magdudulot ng pagkaipit.",
            step1CaptionEn = "Approaching narrow Dagami bridge beside 10-wheeler; motorcycle squeezes into middle gap.",
            step1CaptionFil = "Katabi ang 10-wheeler papalapit sa tulay; sumisingit sa gitna ang isang motorsiklo.",
            step2CaptionEn = "Driver eases smoothly off accelerator, dropping 2 seconds behind the truck's rear axle.",
            step2CaptionFil = "Marahang nagmenor ang driver at pumwesto nang ligtas sa likod ng 10-wheeler truck.",
            step3CaptionEn = "Pinch point eliminated; truck and motorcycle clear narrow bridge safely ahead in single file.",
            step3CaptionFil = "Nawala ang pagkaipit; maayos na nakatawid sa makipot na tulay ang lahat nang sunod-sunod."
        ),
        15 to SimulationAssetMetadata(
            scenarioId = "sim_15",
            scenarioNumber = 15,
            title = "15 — Incoming Phone Call & Navigation Alert While Driving in Traffic",
            difficulty = SimulationDifficulty.MEDIUM,
            visualPerspective = "Driver Cockpit POV • Municipal Traffic",
            legalReference = "R.A. 10913 (Anti-Distracted Driving Act) — Ban on Handheld Device Use Moving or at Red Lights",
            legalReferenceFil = "R.A. 10913 (Anti-Distracted Driving Act) — Bawal Gumamit ng Cellphone Habang Umaandar o Nasa Red Light",
            hazardCategory = "Mobile Distraction Prevention & R.A. 10913",
            hazardIdentified = "Ringing smartphone and urgent text on passenger seat while driving at 35 km/h in municipal traffic.",
            hazardIdentifiedFil = "Tumutunog na smartphone sa passenger seat habang nagmamaneho nang 35 km/h sa mataong trapiko.",
            safeActionSummary = "Ignore phone while moving, pull into a legal off-road parking bay, and set parking brake before checking.",
            safeActionSummaryFil = "Huwag hawakan ang phone habang umaandar; pumarada muna sa legal na lugar at mag-handbrake bago tingnan.",
            unsafeConsequenceSummary = "Glancing at a phone for 3s at 35 km/h drives ~30m blind; texting at a red light also violates R.A. 10913.",
            unsafeConsequenceSummaryFil = "Ang pagbasa ng text sa 35 km/h o kahit sa red light ay labag sa R.A. 10913 at sanhi ng banggaan.",
            step1CaptionEn = "Driving at 35 km/h in busy Dagami traffic as phone on passenger seat rings with urgent text.",
            step1CaptionFil = "Tumatakbo nang 35 km/h sa trapiko habang paulit-ulit na tumutunog ang phone sa upuan.",
            step2CaptionEn = "Driver keeps both hands on wheel and eyes on traffic, signaling right toward legal parking area.",
            step2CaptionFil = "Nanatili sa kalsada ang tingin ng driver at nag-signal pakanan patungo sa ligtas na paradahan.",
            step3CaptionEn = "Vehicle stops off-road with parking brake engaged before driver touches the smartphone.",
            step3CaptionFil = "Ganap na nakaparada at naka-parking brake ang sasakyan bago tiningnan ang cellphone."
        ),
        16 to SimulationAssetMetadata(
            scenarioId = "sim_16",
            scenarioNumber = 16,
            title = "16 — Sudden Brake Fade / Hydraulic Failure on a Steep Upland Descent",
            difficulty = SimulationDifficulty.HARD,
            visualPerspective = "Driver POV • Steep Wet Upland Descent",
            legalReference = "LTO Defensive Driving & Emergency Vehicle Control Protocol — Engine Braking & Hydraulic Recovery",
            legalReferenceFil = "LTO Defensive Driving & Emergency Vehicle Control Protocol — Engine Braking sa Pagkawala ng Preno",
            hazardCategory = "Hydraulic Brake Failure & Mountain Engine Braking",
            hazardIdentified = "Brake pedal sinking to the floor with zero stopping force on a wet steep descent toward a sharp curve.",
            hazardIdentifiedFil = "Paglubog ng brake pedal nang walang preno habang bumubulusok sa basang matarik na kalsada.",
            safeActionSummary = "Pump brake pedal rapidly, downshift progressively (L/2/1), turn on hazards, and apply parking brake gradually.",
            safeActionSummaryFil = "Bombahin ang preno, mag-downshift sa L/2/1, buksan ang hazard lights, at marahang hilahin ang handbrake.",
            unsafeConsequenceSummary = "Turning off ignition locks steering; shifting to Neutral or yanking handbrake causes runaway crash or spin.",
            unsafeConsequenceSummaryFil = "Ang pagpatay ng susi ay nagla-lock sa manibela; ang Neutral ay lalong nagpapabilis sa pagbulusok.",
            step1CaptionEn = "Steep wet upland descent; brake pedal sinks to floor as speed rises toward sharp curve.",
            step1CaptionFil = "Matarik at basang lusong; lumubog ang brake pedal habang bumibilis patungo sa kurbada.",
            step2CaptionEn = "Driver activates hazards, pumps brake pedal rapidly, and downshifts progressively to L/2/1.",
            step2CaptionFil = "Binuksan ang hazard lights, binomba ang pedal, at sunod-sunod na nag-downshift sa L/2/1.",
            step3CaptionEn = "Engine compression and gradual modulated handbrake bring vehicle safely to a halt on shoulder.",
            step3CaptionFil = "Napabagal ng engine braking at marahang handbrake ang sasakyan hanggang ligtas na makahinto."
        ),
        17 to SimulationAssetMetadata(
            scenarioId = "sim_17",
            scenarioNumber = 17,
            title = "17 — Severe Hydroplaning on Flooded Highway Ruts",
            difficulty = SimulationDifficulty.HARD,
            visualPerspective = "Driver POV • Typhoon Standing-Water Highway",
            legalReference = "R.A. 4136, Sec. 35(a) & Wet-Weather Skid Recovery Dynamics — Smooth Throttle Release Without Braking",
            legalReferenceFil = "R.A. 4136, Sec. 35(a) at Skid Recovery Dynamics — Marahang Pagbitaw sa Gas Nang Walang Preno",
            hazardCategory = "Severe Aquaplaning & Traction Recovery",
            hazardIdentified = "Front tires floating on typhoon water wedge at 65 km/h with weightless steering and lateral drift.",
            hazardIdentifiedFil = "Paglutang ng unahang gulong sa malalim na tubig-ulan sa 65 km/h at biglang paggaan ng manibela.",
            safeActionSummary = "Lift foot smoothly off accelerator without braking, hold steering wheel steady down lane, await grip return.",
            safeActionSummaryFil = "Iangat nang marahan ang paa sa gas nang walang preno at panatilihing tuwid ang manibela hanggang kumapit.",
            unsafeConsequenceSummary = "Slamming brakes, yanking handbrake, or jerking the wheel while floating triggers violent 180° spin-out.",
            unsafeConsequenceSummaryFil = "Ang biglang preno o malakas na kabig habang hydroplaning ay nagpapaikot nang marahas sa kotse.",
            step1CaptionEn = "At 65 km/h in typhoon squall, front tires hit standing water sheet and lose steering feel.",
            step1CaptionFil = "Sa 65 km/h sa malakas na ulan, tumama sa nakaimbak na tubig ang gulong at gumaan ang manibela.",
            step2CaptionEn = "Driver avoids brakes completely, eases off throttle, and holds steering steady down the lane.",
            step2CaptionFil = "Hindi tumapak sa preno ang driver, binitiwan ang gas, at pinanatiling tuwid ang manibela.",
            step3CaptionEn = "Speed drops below 45 km/h; tire treads slice through water and restore full directional grip.",
            step3CaptionFil = "Bumaba ang bilis; muling kumapit sa aspalto ang gulong at napanatili ang tuwid na kontrol."
        ),
        18 to SimulationAssetMetadata(
            scenarioId = "sim_18",
            scenarioNumber = 18,
            title = "18 — Yielding to a Code-3 Ambulance on a Narrow Two-Lane Bridge Approach",
            difficulty = SimulationDifficulty.HARD,
            visualPerspective = "Driver POV & Rearview Mirror • Narrow Bridge Approach",
            legalReference = "R.A. 4136, Sec. 49 — Immediate Right-Edge Stop for Approaching Emergency Vehicles",
            legalReferenceFil = "R.A. 4136, Sec. 49 — Agarang Pagtabi sa Kanan at Paghinto para sa Ambulansya Bago ang Tulay",
            hazardCategory = "Code-3 Emergency Yielding at Bridge Bottlenecks",
            hazardIdentified = "Code-3 ambulance approaching rapidly from behind 20m before a narrow rain-slicked bridge.",
            hazardIdentifiedFil = "Mabilis na municipal ambulance na may sirena 20m bago pumasok sa makipot na tulay sa ulan.",
            safeActionSummary = "Signal right, pull onto wide approach shoulder BEFORE the bridge entrance, and stop completely.",
            safeActionSummaryFil = "Mag-signal pakanan, tumabi sa malapad na shoulder BAGO ang tulay, at ganap na huminto.",
            unsafeConsequenceSummary = "Stopping on the narrow bridge deck blocks the ambulance completely inside an impassable bottleneck.",
            unsafeConsequenceSummaryFil = "Ang paghinto sa gitna ng makipot na tulay ay haharang nang buo sa daraanan ng ambulansya.",
            step1CaptionEn = "20m before narrow bridge in heavy rain; Code-3 ambulance sirens and beacons close in behind.",
            step1CaptionFil = "20m bago ang makipot na tulay sa ulan; mabilis na papalapit sa likod ang ambulansya.",
            step2CaptionEn = "Driver signals right and pulls onto wide approach shoulder BEFORE entering the bridge.",
            step2CaptionFil = "Nag-signal pakanan ang driver at tumabi sa shoulder BAGO pa pumasok sa bukana ng tulay.",
            step3CaptionEn = "Stopped clear off-lane; ambulance crosses narrow bridge unimpeded under R.A. 4136, Sec. 49.",
            step3CaptionFil = "Ganap na nakatabi; tuloy-tuloy at mabilis na nakatawid sa tulay ang municipal ambulance."
        ),
        19 to SimulationAssetMetadata(
            scenarioId = "sim_19",
            scenarioNumber = 19,
            title = "19 — Blind Mountain Curve Encroachment by an Overloaded Oncoming Truck",
            difficulty = SimulationDifficulty.HARD,
            visualPerspective = "Night Fog Driver POV • Sharp Mountain Curve",
            legalReference = "R.A. 4136, Sec. 37 & Sec. 41(b) — Keep Right & Never Swerve Into Opposing Lane on Blind Curves",
            legalReferenceFil = "R.A. 4136, Sec. 37 at Sec. 41(b) — Pag-iwas sa Kanang Escape Shoulder sa Blind Curve",
            hazardCategory = "Head-On Evasion in Dense Night Fog",
            hazardIdentified = "Overloaded cargo truck swinging halfway across your lane around a sharp curve in dense night fog.",
            hazardIdentifiedFil = "Overloaded cargo truck na sumakop sa kalahati ng iyong linya sa blind curve sa makapal na hamog.",
            safeActionSummary = "Brake firmly in a straight line while steering toward right escape shoulder, and honk/flash lights.",
            safeActionSummaryFil = "Magpreno nang matatag habang umiiwas sa kanang shoulder at bumusina/mag-flash bilang babala.",
            unsafeConsequenceSummary = "Swerving left into the oncoming lane meets the returning truck head-on; freezing guarantees impact.",
            unsafeConsequenceSummaryFil = "Ang pagkabig pakaliwa sa linya ng truck o paninigas sa gitna ay mauuwi sa head-on crash.",
            step1CaptionEn = "Dense night fog on mountain curve; oncoming overloaded truck headlights encroach half your lane.",
            step1CaptionFil = "Makapal na hamog sa kurbada sa gabi; sumakop sa kalahati ng linya ang kasalubong na truck.",
            step2CaptionEn = "Driver brakes firmly, flashes/honks warning, and steers smoothly onto right escape shoulder.",
            step2CaptionFil = "Matatag na nagpreno, nag-flash/bumusina, at maingat na umiwas patungo sa kanang shoulder.",
            step3CaptionEn = "Wide-swinging truck clears left side without contact; car rejoins lane safely at low speed.",
            step3CaptionFil = "Ligtas na nakalagpas ang trailer ng truck nang walang banggaan at nakabalik sa linya."
        ),
        20 to SimulationAssetMetadata(
            scenarioId = "sim_20",
            scenarioNumber = 20,
            title = "20 — High-Speed Front Tire Blowout on the Leyte Provincial Highway",
            difficulty = SimulationDifficulty.HARD,
            visualPerspective = "Driver POV • Leyte Provincial Highway",
            legalReference = "LTO Emergency Vehicle Handling Standards — No Hard Braking During High-Speed Tire Blowout",
            legalReferenceFil = "LTO Emergency Vehicle Handling Standards — Pagkontrol Nang Walang Biglang Preno sa Tire Blowout",
            hazardCategory = "High-Speed Tire Blowout & Directional Stability",
            hazardIdentified = "Front-left tire blowout at 70 km/h violently pulling steering wheel left toward opposing lane.",
            hazardIdentifiedFil = "Pagsabog ng unahang kaliwang gulong sa 70 km/h na malakas na humahatak sa manibela pakaliwa.",
            safeActionSummary = "Grip wheel at 9-and-3, counter-steer gently straight, ease off throttle (NO hard brake), coast to right shoulder under 30 km/h.",
            safeActionSummaryFil = "Hawakan nang mahigpit sa 9-at-3, ituwid nang banayad, bitiwan ang gas nang walang biglang preno, at tumabi sa <30 km/h.",
            unsafeConsequenceSummary = "Slamming brakes or yanking handbrake at 70 km/h digs collapsed front rim into asphalt, causing rollover.",
            unsafeConsequenceSummaryFil = "Ang biglang pagpreno sa 70 km/h sa sumabog na gulong ay magpapatumba at magpapabaliktad sa kotse.",
            step1CaptionEn = "Cruising 70 km/h on Leyte highway; front-left tire blows out with sharp leftward steering yank.",
            step1CaptionFil = "Tumatakbo nang 70 km/h; sumabog ang kaliwang gulong sa harap at humila pakaliwa ang manibela.",
            step2CaptionEn = "Driver holds firm 9-and-3 grip, counter-steers straight, lifts off gas without slamming brakes.",
            step2CaptionFil = "Mahigpit na hinawakan ang manibela, banayad na inituwid, at binitiwan ang gas nang hindi nagpepreno.",
            step3CaptionEn = "Once speed coasts below 30 km/h, vehicle signals right and parks safely on wide highway shoulder.",
            step3CaptionFil = "Nang bumagal sa ibaba ng 30 km/h, nag-signal pakanan at ligtas na huminto sa kanang shoulder."
        )
    )

    // Photorealistic 3D first-person driver POV demonstrations for repaired active scenarios (31, 35)
    // and approved unique target scenarios (40, 41, 42, 43).
    private val fpvSim40Demos: Map<Int, FpvSim40Captions> = mapOf(
        31 to FpvSim40Captions(
            simId = "SIM-029",
            visualPerspective = "Driver POV • Steep Uphill Road",
            hazardIdentifiedEn = "Vehicle stopped in uphill traffic congestion with risk of rolling backward into trailing vehicle.",
            hazardIdentifiedFil = "Nakahinto ang sasakyan sa matarik na ahon dahil sa trapiko at maaaring umatras sa nasa likod.",
            safeActionEn = "Use the appropriate hill-start technique for the vehicle while controlling the brake and accelerator.",
            safeActionFil = "Gamitin ang tamang hill-start technique habang kontrolado ang preno at silinyador.",
            step1En = "Approaching congested vehicles stopped on a steep uphill Philippine road in GEAR D.",
            step1Fil = "Papalapit sa nakahintong trapiko sa matarik na paahong kalsada habang nasa GEAR D.",
            step2En = "Hold brake pressure, check mirrors, and smoothly coordinate brake release with accelerator torque for zero rollback.",
            step2Fil = "Panatilihin ang preno, suriin ang salamin, at banayad na pagtugmain ang preno at gas upang hindi umatras.",
            step3En = "Vehicle climbs smoothly up the steep grade with full directional stability and safe following distance.",
            step3Fil = "Maayos at ligtas na umakyat ang sasakyan nang walang pag-atras at may ligtas na agwat."
        ),
        35 to FpvSim40Captions(
            simId = "SIM-036",
            visualPerspective = "Driver POV • Sloping Roadside Curb",
            hazardIdentifiedEn = "Temporary roadside parking on an uphill slope where an unsecured vehicle could roll backward.",
            hazardIdentifiedFil = "Pansamantalang pagparada sa matarik na gilid ng kalsada kung saan maaaring gumulong ang sasakyan.",
            safeActionEn = "Choose a safe and lawful parking location, apply the parking brake, select the appropriate gear or Park position, and position the wheels appropriately for the slope.",
            safeActionFil = "Pumili ng ligtas at legal na paradahan, ikabit ang parking brake, ilagay sa Park o tamang kambyo, at ipihit nang tama ang gulong sa tarik.",
            step1En = "Approaching a lawful curbside parking space on an uphill sloping municipal street; signaling right.",
            step1Fil = "Papalapit sa legal na paradahan sa gilid ng paahong kalsada habang naka-signal pakanan.",
            step2En = "Pull smoothly parallel to the right concrete curb, come to a full stop, apply the parking brake, and shift to GEAR P.",
            step2Fil = "Pumarada nang tuwid sa tabi ng kanang bangketa, ganap na huminto, ikabit ang parking brake, at ilagay sa GEAR P.",
            step3En = "Turn front wheels left (away from the uphill curb) so the right-front tire chocks safely against the curb.",
            step3Fil = "Ipihit pakaliwa ang gulong (palayo sa bangketa sa ahon) upang sumandal nang ligtas ang gulong sa curb."
        ),
        40 to FpvSim40Captions(
            simId = "SIM-003",
            visualPerspective = "Driver POV & Left Shoulder Check • Multi-Lane Avenue",
            hazardIdentifiedEn = "Motorcycle traveling inside the rear-left blind spot despite side mirrors appearing clear.",
            hazardIdentifiedFil = "Motorsiklong nasa rear-left blind spot kahit mukhang walang sasakyan sa side mirror.",
            safeActionEn = "Maintain your lane, allow the motorcycle to pass, check mirrors and blind spots again, and change lanes only when safe.",
            safeActionFil = "Manatili sa linya, paunahin ang motorsiklo, muling suriin ang salamin at blind spot, at lumipat lamang kapag ligtas.",
            step1En = "Preparing to change to the left lane on a city road; side mirror initially appears clear.",
            step1Fil = "Naghahandang lumipat sa kaliwang linya; mukhang malinis sa unang tingin ang side mirror.",
            step2En = "Driver performs a left shoulder check revealing a motorcycle in the blind spot, and holds current lane.",
            step2Fil = "Lumingon sa kaliwang balikat (shoulder check), nakita ang motorsiklo sa blind spot, at nanatili sa linya.",
            step3En = "After the motorcycle passes ahead, driver re-checks mirror and blind spot, signals left, and merges safely.",
            step3Fil = "Pagkalagpas ng motorsiklo, muling sinuri ang salamin at blind spot, nag-signal, at ligtas na lumipat ng linya."
        ),
        41 to FpvSim40Captions(
            simId = "SIM-010",
            visualPerspective = "Driver POV & Dual Mirrors • Dense Urban Traffic",
            hazardIdentifiedEn = "Multiple motorcycles filtering closely alongside both left and right flanks in dense urban traffic.",
            hazardIdentifiedFil = "Mga motorsiklong dumadaan nang malapit sa magkabilang gilid ng sasakyan sa masikip na trapiko.",
            safeActionEn = "Maintain a predictable lane position, avoid sudden movements, and signal intentions early.",
            safeActionFil = "Panatilihin ang tuwid at predictable na posisyon sa linya, iwasan ang biglang kabig, at mag-signal nang maaga.",
            step1En = "Traveling through dense Philippine urban traffic as motorcycles filter closely on both left and right sides.",
            step1Fil = "Binabaybay ang masikip na trapiko sa lungsod habang may mga motorsiklo sa kaliwa at kanang gilid.",
            step2En = "Driver holds a steady, predictable lane center without sudden steering or braking while monitoring both mirrors.",
            step2Fil = "Pinanatili ng driver ang matatag na gitna ng linya nang walang biglang liko habang nakamasid sa mga salamin.",
            step3En = "Motorcycles pass cleanly on both sides and driver activates turn signals early to communicate future movements.",
            step3Fil = "Ligtas na nakalagpas ang mga motorsiklo at maagang nag-signal ang driver para sa susunod na galaw."
        ),
        42 to FpvSim40Captions(
            simId = "SIM-011",
            visualPerspective = "Driver POV • Uncontrolled 4-Way Intersection",
            hazardIdentifiedEn = "Vehicle approaching from the left at an uncontrolled four-way intersection appearing too fast to yield.",
            hazardIdentifiedFil = "Sasakyang mabilis na paparating mula sa kaliwa sa isang intersection na walang traffic light o stop sign.",
            safeActionEn = "Slow down, prepare to stop, assess the traffic situation, and proceed only when safe under the applicable right-of-way rules.",
            safeActionFil = "Magbagal, maghandang huminto, suriin ang sitwasyon ng trapiko, at tumuloy lamang kapag ganap nang ligtas.",
            step1En = "Approaching an uncontrolled four-way municipal intersection as a fast vehicle charges in from the left.",
            step1Fil = "Papalapit sa four-way intersection na walang signal habang may mabilis na sasakyan mula sa kaliwa.",
            step2En = "Driver slows down and stops defensively before the conflict zone rather than assuming the other vehicle will stop.",
            step2Fil = "Nagbagal at huminto nang ligtas ang driver sa halip na ipilit ang right-of-way sa mabilis na sasakyan.",
            step3En = "After the fast vehicle clears and a left-right-left scan confirms safety, driver proceeds smoothly across.",
            step3Fil = "Nang makalagpas ang sasakyan at masuring ligtas ang kaliwa't kanan, maayos na tumawid ang driver."
        ),
        43 to FpvSim40Captions(
            simId = "SIM-032",
            visualPerspective = "Driver POV • Two-Way Provincial Road",
            hazardIdentifiedEn = "Wrong-way vehicle approaching head-on inside your travel lane on a two-way provincial road.",
            hazardIdentifiedFil = "Kasalubong na sasakyang nasa maling linya (wrong-way) at pasalubong sa iyong dinaraanan.",
            safeActionEn = "Reduce speed, remain predictable, assess available safe space, and avoid dangerous sudden maneuvers.",
            safeActionFil = "Magbawas ng bilis, manatiling predictable, suriin ang ligtas na espasyo, at iwasan ang biglang mapanganib na kabig.",
            step1En = "Cruising on a two-way provincial road when an oncoming SUV approaches directly inside your lane.",
            step1Fil = "Tumatakbo sa provincial road nang may kasalubong na SUV na pasalubong mismo sa iyong linya.",
            step2En = "Driver brakes smoothly to reduce speed, stays predictable, avoids swerving into opposing traffic, and checks clear right space.",
            step2Fil = "Banayad na nagpreno upang bumagal, nanatiling kontrolado, hindi kumabig sa kaliwa, at sinuri ang kanang espasyo.",
            step3En = "Vehicle guides smoothly into verified clear right margin until the wrong-way hazard passes, then rejoins lane.",
            step3Fil = "Maingat na gumilid sa malinis na kanang espasyo hanggang makalagpas ang panganib bago bumalik sa linya."
        )
    )

    // Single source of truth for bundled simulation asset paths.
    // The "proper maneuver" demonstration IS the main scenario video (they were byte-identical
    // duplicates), so both resolve to scenario_NN.mp4 and only one copy ships in the APK.
    fun properVideoAssetPath(scenarioNumber: Int): String =
        String.format(java.util.Locale.US, "demonstrations/scenario_%02d.mp4", scenarioNumber)

    fun wrongVideoAssetPath(scenarioNumber: Int): String =
        String.format(java.util.Locale.US, "demonstrations/scenario_%02d_wrong.mp4", scenarioNumber)

    fun posterAssetPath(scenarioNumber: Int): String =
        String.format(java.util.Locale.US, "scenarios/scenario_%02d.webp", scenarioNumber)

    /** True if this scenario has a photorealistic 3D first-person driver POV video (1..20 or repaired/new FPV). */
    fun hasPhotorealFpvDemonstration(scenarioNumber: Int): Boolean =
        registry.containsKey(scenarioNumber) || fpvSim40Demos.containsKey(scenarioNumber)

    /**
     * True if this scenario has its own scene image and demonstration video: a photorealistic 3D FPV one
     * (1..20 or fpvSim40Demos) or its own bird's-eye instructional animation (DiagramDemonstrations).
     * Never another scenario's.
     */
    fun hasDemonstration(scenarioNumber: Int): Boolean =
        registry.containsKey(scenarioNumber) ||
            DiagramDemonstrations.all.containsKey(scenarioNumber) ||
            fpvSim40Demos.containsKey(scenarioNumber)

    /** Every scenario number that has its own demonstration, ascending. */
    fun demonstrationScenarioNumbers(): List<Int> =
        (registry.keys + DiagramDemonstrations.all.keys + fpvSim40Demos.keys).sorted()

    /**
     * Registered metadata, or, for a scenario outside 1..20, metadata built strictly from that
     * scenario's own content (and its own FPV 3D caption record if present). Never another scenario's
     * text or legal reference.
     */
    fun getMetadata(scenarioNumber: Int): SimulationAssetMetadata {
        registry[scenarioNumber]?.let { return it }
        val s = ChatScenarios.all.firstOrNull { it.scenarioNumber == scenarioNumber }
        val fpv = fpvSim40Demos[scenarioNumber]
        return SimulationAssetMetadata(
            scenarioId = s?.id.orEmpty(),
            scenarioNumber = scenarioNumber,
            title = s?.title.orEmpty(),
            difficulty = s?.difficulty ?: SimulationDifficulty.MEDIUM,
            visualPerspective = fpv?.visualPerspective ?: "Driver POV",
            legalReference = s?.legalReference.orEmpty(),
            legalReferenceFil = s?.legalReferenceFil.orEmpty(),
            hazardCategory = s?.topicTag.orEmpty(),
            hazardIdentified = s?.hazardIdentified?.ifBlank { fpv?.hazardIdentifiedEn.orEmpty() }.orEmpty(),
            hazardIdentifiedFil = fpv?.hazardIdentifiedFil.orEmpty(),
            safeActionSummary = s?.recommendedAction?.ifBlank { fpv?.safeActionEn.orEmpty() }.orEmpty(),
            safeActionSummaryFil = s?.recommendedActionFil?.ifBlank { fpv?.safeActionFil.orEmpty() }.orEmpty(),
            unsafeConsequenceSummary = "",
            unsafeConsequenceSummaryFil = "",
            step1CaptionEn = fpv?.step1En.orEmpty(),
            step1CaptionFil = fpv?.step1Fil.orEmpty(),
            step2CaptionEn = fpv?.step2En.orEmpty(),
            step2CaptionFil = fpv?.step2Fil.orEmpty(),
            step3CaptionEn = fpv?.step3En.orEmpty(),
            step3CaptionFil = fpv?.step3Fil.orEmpty()
        )
    }

    /**
     * Phase 7 & Phase 11: Validates physical WebP and MP4 files on disk for every active question
     * and returns its verified [QuestionMediaRecord]. Never marks COMPLETE from references alone.
     */
    fun validateAllQuestionMediaRecords(
        appAssetsDir: java.io.File,
        packAssetsDir: java.io.File
    ): List<QuestionMediaRecord> {
        return ChatScenarios.all.sortedBy { it.scenarioNumber }.map { scenario ->
            val n = scenario.scenarioNumber
            val expectedId = String.format(java.util.Locale.US, "sim_%02d", n)
            val imgRel = posterAssetPath(n)
            val vidRel = properVideoAssetPath(n)
            val imgFile = java.io.File(appAssetsDir, imgRel)
            val vidFile = java.io.File(packAssetsDir, vidRel).takeIf { it.exists() }
                ?: java.io.File(appAssetsDir, vidRel)

            val status = when {
                scenario.id != expectedId -> SimulationMediaStatus.MISMATCHED_MEDIA
                !hasDemonstration(n) && !imgFile.exists() && !vidFile.exists() -> SimulationMediaStatus.PENDING_GENERATION
                !imgFile.isFile -> SimulationMediaStatus.MISSING_IMAGE
                !isValidWebpFile(imgFile) -> SimulationMediaStatus.INVALID_MEDIA
                !vidFile.isFile -> SimulationMediaStatus.MISSING_VIDEO
                !isValidMp4File(vidFile) -> SimulationMediaStatus.INVALID_MEDIA
                !hasDemonstration(n) -> SimulationMediaStatus.MISMATCHED_MEDIA
                else -> SimulationMediaStatus.COMPLETE
            }

            QuestionMediaRecord(
                questionId = scenario.id,
                scenarioNumber = n,
                simId = scenario.simId,
                scenarioImage = imgRel,
                demonstrationVideo = vidRel,
                difficulty = scenario.difficulty,
                mediaStatus = status,
                mediaVersion = 1
            )
        }
    }

    private fun isValidWebpFile(file: java.io.File): Boolean {
        if (!file.isFile || file.length() < 10_000L) return false
        return try {
            val header = ByteArray(12)
            val read = file.inputStream().use { it.read(header) }
            read == 12 &&
                String(header, 0, 4, Charsets.US_ASCII) == "RIFF" &&
                String(header, 8, 4, Charsets.US_ASCII) == "WEBP"
        } catch (_: Exception) {
            false
        }
    }

    private fun isValidMp4File(file: java.io.File): Boolean {
        if (!file.isFile || file.length() < 100_000L) return false
        return try {
            val header = ByteArray(12)
            val read = file.inputStream().use { it.read(header) }
            read == 12 && String(header, 4, 4, Charsets.US_ASCII) == "ftyp"
        } catch (_: Exception) {
            false
        }
    }

    fun getAllMetadata(): List<SimulationAssetMetadata> {
        return (1..20).mapNotNull { registry[it] }
    }

    fun validateRegistry(): ValidationResult {
        val missing = mutableListOf<Int>()
        val issues = mutableListOf<String>()

        for (i in 1..20) {
            val item = registry[i]
            if (item == null) {
                missing.add(i)
                issues.add("Missing registry metadata for Scenario $i")
            } else {
                if (item.scenarioId.isBlank()) issues.add("Scenario $i has blank scenarioId")
                if (item.title.isBlank()) issues.add("Scenario $i has blank title")
                if (item.legalReference.isBlank()) issues.add("Scenario $i has blank legalReference")
                if (item.legalReferenceFil.isBlank()) issues.add("Scenario $i has blank legalReferenceFil")
                if (item.step1CaptionEn.isBlank()) issues.add("Scenario $i has blank step1CaptionEn")
                if (item.step2CaptionEn.isBlank()) issues.add("Scenario $i has blank step2CaptionEn")
                if (item.step3CaptionEn.isBlank()) issues.add("Scenario $i has blank step3CaptionEn")
            }
        }

        return ValidationResult(
            isValid = missing.isEmpty() && issues.isEmpty(),
            totalMapped = registry.size,
            missingScenarios = missing,
            issues = issues
        )
    }
}
