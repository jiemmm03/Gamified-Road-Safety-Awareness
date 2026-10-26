package com.example.gamifiedroadsafetyawareness.model.lto

import androidx.annotation.DrawableRes
import com.example.gamifiedroadsafetyawareness.R

/**
 * Official Category classification for Philippine Road Signs & Markings
 * Grounded in DPWH Highway Safety Design Standards & LTO Frontline Manual.
 */
enum class SignCategory(val title: String) {
    REGULATORY("Regulatory Signs"),
    WARNING("Warning Signs"),
    INFORMATIVE("Direction & Informative Signs"),
    PAVEMENT_MARKING("Road Pavement Markings")
}

enum class SignShape(val label: String) {
    OCTAGON("Octagon"),
    INVERTED_TRIANGLE("Inverted Triangle"),
    CIRCLE("Circle / Disc"),
    DIAMOND("Diamond"),
    PENTAGON("Pentagon"),
    RECTANGLE("Rectangle"),
    PAVEMENT("Road Surface Marking")
}

enum class QuizDifficultyLevel(val title: String, val maxScore: Int = 20) {
    EASY("Easy", 20),
    MEDIUM("Medium", 20),
    HARD("Hard", 20),
    LEARNING_ONLY("Learning Library", 0)
}

/**
 * Master Registry Entity for verified Philippine Road Signs & Markings.
 */
data class MasterRoadSign(
    val signId: String,
    val name: String,
    val officialCode: String,
    val category: SignCategory,
    val shape: SignShape,
    @param:DrawableRes val imageRes: Int,
    val legalBasis: String,
    val description: String,
    val assignedLevel: QuizDifficultyLevel
)

/**
 * Master Road Sign Database.
 *
 * Implements the STRICT NO-REPEATING SIGNAGE RULE:
 * Exactly 30 distinct signs and markings are assigned to the 30 dedicated signage questions:
 * - Easy: Exactly 12 distinct signs (PH_SIGN_01 to PH_SIGN_12)
 * - Medium: Exactly 10 distinct signs & markings (PH_SIGN_13 to PH_SIGN_22)
 * - Hard: Exactly 8 distinct signs & markings (PH_SIGN_23 to PH_SIGN_30)
 *
 * Plus additional verified signs available exclusively in the Road Sign Learning Library.
 */
object MasterSignDatabase {

    // =========================================================================
    //  30 DEDICATED QUIZ SIGNS (STRICTLY NO REPEATS ACROSS LEVELS)
    // =========================================================================

    // --- EASY LEVEL: 12 DISTINCT ROAD SIGNS ---
    val SIGN_EASY_01 = MasterRoadSign(
        signId = "PH_SIGN_STOP_01",
        name = "STOP Sign",
        officialCode = "DPWH R1-1",
        category = SignCategory.REGULATORY,
        shape = SignShape.OCTAGON,
        imageRes = R.drawable.sign_stop,
        legalBasis = "R.A. 4136 Sec. 42 / DPWH Highway Safety Standards",
        description = "Requires a driver to come to a complete and full stop before the stop line, proceeding only when the way is clear.",
        assignedLevel = QuizDifficultyLevel.EASY
    )

    val SIGN_EASY_02 = MasterRoadSign(
        signId = "PH_SIGN_GIVE_WAY_02",
        name = "GIVE WAY (Yield) Sign",
        officialCode = "DPWH R1-2",
        category = SignCategory.REGULATORY,
        shape = SignShape.INVERTED_TRIANGLE,
        imageRes = R.drawable.sign_give_way,
        legalBasis = "R.A. 4136 Sec. 43 / DPWH Highway Safety Standards",
        description = "Requires a driver to yield the right-of-way to all vehicles and pedestrians on the priority thoroughfare.",
        assignedLevel = QuizDifficultyLevel.EASY
    )

    val SIGN_EASY_03 = MasterRoadSign(
        signId = "PH_SIGN_NO_ENTRY_03",
        name = "NO ENTRY Sign",
        officialCode = "DPWH R2-1",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_no_entry,
        legalBasis = "R.A. 4136 / DPWH Highway Safety Standards",
        description = "Strictly prohibits any vehicle from entering the roadway or lane past this point.",
        assignedLevel = QuizDifficultyLevel.EASY
    )

    val SIGN_EASY_04 = MasterRoadSign(
        signId = "PH_SIGN_NO_PARKING_04",
        name = "NO PARKING Sign",
        officialCode = "DPWH R5-1",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_no_parking,
        legalBasis = "R.A. 4136 Sec. 46 / DPWH Highway Safety Standards",
        description = "Prohibits leaving a motor vehicle unattended or stationary, except momentarily to pick up or set down passengers.",
        assignedLevel = QuizDifficultyLevel.EASY
    )

    val SIGN_EASY_05 = MasterRoadSign(
        signId = "PH_SIGN_NO_U_TURN_05",
        name = "NO U-TURN Sign",
        officialCode = "DPWH R2-4",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_no_u_turn,
        legalBasis = "R.A. 4136 / DPWH Highway Safety Standards",
        description = "Prohibits reversing direction or turning 180 degrees at that opening or intersection.",
        assignedLevel = QuizDifficultyLevel.EASY
    )

    val SIGN_EASY_06 = MasterRoadSign(
        signId = "PH_SIGN_NO_LEFT_TURN_06",
        name = "NO LEFT TURN Sign",
        officialCode = "DPWH R2-2",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_no_left_turn,
        legalBasis = "R.A. 4136 / DPWH Highway Safety Standards",
        description = "Prohibits all left turns from this approach into the intersecting road or property.",
        assignedLevel = QuizDifficultyLevel.EASY
    )

    val SIGN_EASY_07 = MasterRoadSign(
        signId = "PH_SIGN_NO_RIGHT_TURN_07",
        name = "NO RIGHT TURN Sign",
        officialCode = "DPWH R2-3",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_no_right_turn,
        legalBasis = "R.A. 4136 / DPWH Highway Safety Standards",
        description = "Prohibits making a right turn at this intersection or roadway opening.",
        assignedLevel = QuizDifficultyLevel.EASY
    )

    val SIGN_EASY_08 = MasterRoadSign(
        signId = "PH_SIGN_ONE_WAY_08",
        name = "ONE WAY Sign",
        officialCode = "DPWH R6-1",
        category = SignCategory.REGULATORY,
        shape = SignShape.RECTANGLE,
        imageRes = R.drawable.sign_one_way,
        legalBasis = "R.A. 4136 / DPWH Highway Safety Standards",
        description = "Indicates that all vehicular traffic is legally restricted to travel in the direction of the arrow only.",
        assignedLevel = QuizDifficultyLevel.EASY
    )

    val SIGN_EASY_09 = MasterRoadSign(
        signId = "PH_SIGN_SPEED_LIMIT_60_09",
        name = "SPEED LIMIT 60 km/h Sign",
        officialCode = "DPWH R4-1",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_speed_limit_60,
        legalBasis = "R.A. 4136 Sec. 35 / DPWH Highway Safety Standards",
        description = "Mandates that the maximum lawful traveling speed under normal weather conditions is 60 kilometers per hour.",
        assignedLevel = QuizDifficultyLevel.EASY
    )

    val SIGN_EASY_10 = MasterRoadSign(
        signId = "PH_SIGN_PED_CROSSING_10",
        name = "PEDESTRIAN CROSSING Sign",
        officialCode = "DPWH W6-1 / I1-1",
        category = SignCategory.INFORMATIVE,
        shape = SignShape.RECTANGLE,
        imageRes = R.drawable.sign_pedestrian_crossing,
        legalBasis = "R.A. 4136 Sec. 42 / DPWH Highway Safety Standards",
        description = "Alerts drivers to a marked pedestrian crosswalk where pedestrians on the crossing have the right of way.",
        assignedLevel = QuizDifficultyLevel.EASY
    )

    val SIGN_EASY_11 = MasterRoadSign(
        signId = "PH_SIGN_SCHOOL_ZONE_11",
        name = "SCHOOL ZONE Sign",
        officialCode = "DPWH W6-2",
        category = SignCategory.WARNING,
        shape = SignShape.PENTAGON,
        imageRes = R.drawable.sign_school_zone,
        legalBasis = "DPWH Highway Safety Standards / LTO Manual",
        description = "Warns drivers that they are entering an active school zone with high pedestrian student movement, requiring 20 km/h max speed.",
        assignedLevel = QuizDifficultyLevel.EASY
    )

    val SIGN_EASY_12 = MasterRoadSign(
        signId = "PH_SIGN_HOSPITAL_12",
        name = "HOSPITAL ZONE Sign",
        officialCode = "DPWH I2-1",
        category = SignCategory.INFORMATIVE,
        shape = SignShape.RECTANGLE,
        imageRes = R.drawable.sign_hospital,
        legalBasis = "DPWH Highway Safety Standards / LTO Noise Ordinances",
        description = "Informs drivers of a nearby hospital or health facility; unnecessary horn blowing and vehicle noise are prohibited.",
        assignedLevel = QuizDifficultyLevel.EASY
    )

    // --- MEDIUM LEVEL: 10 DISTINCT ROAD SIGNS & MARKINGS ---
    val SIGN_MEDIUM_13 = MasterRoadSign(
        signId = "PH_SIGN_NO_OVERTAKING_13",
        name = "NO OVERTAKING Sign",
        officialCode = "DPWH R3-1",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_no_overtaking,
        legalBasis = "R.A. 4136 Sec. 39 / DPWH Highway Safety Standards",
        description = "Strictly prohibits overtaking or passing any vehicle travelling in the same direction due to sight distance hazards.",
        assignedLevel = QuizDifficultyLevel.MEDIUM
    )

    val SIGN_MEDIUM_14 = MasterRoadSign(
        signId = "PH_SIGN_SLIPPERY_ROAD_14",
        name = "SLIPPERY ROAD Sign",
        officialCode = "DPWH W4-1",
        category = SignCategory.WARNING,
        shape = SignShape.DIAMOND,
        imageRes = R.drawable.sign_slippery_road,
        legalBasis = "DPWH Highway Safety Standards",
        description = "Warns of a road segment with significantly reduced tire traction when wet, oily, or unpaved.",
        assignedLevel = QuizDifficultyLevel.MEDIUM
    )

    val SIGN_MEDIUM_15 = MasterRoadSign(
        signId = "PH_SIGN_ROAD_WORKS_15",
        name = "ROAD WORKS AHEAD Sign",
        officialCode = "DPWH T1-1",
        category = SignCategory.WARNING,
        shape = SignShape.DIAMOND,
        imageRes = R.drawable.sign_road_works,
        legalBasis = "DPWH Road Work Safety Standards",
        description = "Warns of highway construction, maintenance crews, or machinery on or directly adjacent to the roadway.",
        assignedLevel = QuizDifficultyLevel.MEDIUM
    )

    val SIGN_MEDIUM_16 = MasterRoadSign(
        signId = "PH_SIGN_KEEP_LEFT_16",
        name = "MANDATORY KEEP LEFT Sign",
        officialCode = "DPWH R6-2",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_keep_left,
        legalBasis = "DPWH Highway Safety Standards",
        description = "Mandates passing to the left side of a traffic island, safety refuge, or roadway divider.",
        assignedLevel = QuizDifficultyLevel.MEDIUM
    )

    val SIGN_MEDIUM_17 = MasterRoadSign(
        signId = "PH_SIGN_STRAIGHT_AHEAD_17",
        name = "STRAIGHT AHEAD ONLY Sign",
        officialCode = "DPWH R6-3",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_straight_ahead,
        legalBasis = "DPWH Highway Safety Standards",
        description = "Mandates vehicular traffic in this lane to proceed straight ahead only; turning left or right is prohibited.",
        assignedLevel = QuizDifficultyLevel.MEDIUM
    )

    val SIGN_MEDIUM_18 = MasterRoadSign(
        signId = "PH_SIGN_CHILDREN_CROSSING_18",
        name = "CHILDREN CROSSING Sign",
        officialCode = "DPWH W6-3",
        category = SignCategory.WARNING,
        shape = SignShape.DIAMOND,
        imageRes = R.drawable.sign_children_crossing,
        legalBasis = "DPWH Highway Safety Standards",
        description = "Warns drivers of an area near parks, playgrounds, or village streets where children cross unexpectedly.",
        assignedLevel = QuizDifficultyLevel.MEDIUM
    )

    val SIGN_MEDIUM_19 = MasterRoadSign(
        signId = "PH_SIGN_NO_HORN_19",
        name = "NO BLOWING OF HORN Sign",
        officialCode = "DPWH R5-2",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_no_horn,
        legalBasis = "R.A. 4136 / Local Quiet Zone Ordinances",
        description = "Prohibits the use of motor vehicle horns except in genuine situations of imminent danger.",
        assignedLevel = QuizDifficultyLevel.MEDIUM
    )

    val SIGN_MEDIUM_20 = MasterRoadSign(
        signId = "PH_SIGN_PARKING_PERMITTED_20",
        name = "PARKING PERMITTED Sign",
        officialCode = "DPWH I3-1",
        category = SignCategory.INFORMATIVE,
        shape = SignShape.RECTANGLE,
        imageRes = R.drawable.sign_parking_permitted,
        legalBasis = "DPWH Highway Safety Standards",
        description = "Indicates a designated public parking bay or zone where vehicles are legally allowed to park within markings.",
        assignedLevel = QuizDifficultyLevel.MEDIUM
    )

    val SIGN_MEDIUM_21 = MasterRoadSign(
        signId = "PH_SIGN_ROUNDABOUT_21",
        name = "ROUNDABOUT AHEAD Sign",
        officialCode = "DPWH W2-5",
        category = SignCategory.WARNING,
        shape = SignShape.DIAMOND,
        imageRes = R.drawable.sign_roundabout,
        legalBasis = "DPWH Highway Safety Standards",
        description = "Warns of a circular intersection (rotunda) ahead where entering vehicles must yield to traffic already in the circle.",
        assignedLevel = QuizDifficultyLevel.MEDIUM
    )

    val SIGN_MEDIUM_22 = MasterRoadSign(
        signId = "PH_MARK_SOLID_CENTERLINE_22",
        name = "SOLID SINGLE CENTERLINE Mark",
        officialCode = "DPWH PM-1",
        category = SignCategory.PAVEMENT_MARKING,
        shape = SignShape.PAVEMENT,
        imageRes = R.drawable.marking_solid_centerline,
        legalBasis = "DPWH Pavement Marking Manual / R.A. 4136",
        description = "Pavement marking indicating that overtaking across this line is strictly prohibited for vehicles on that side.",
        assignedLevel = QuizDifficultyLevel.MEDIUM
    )

    // --- HARD LEVEL: 8 DISTINCT ROAD SIGNS & MARKINGS ---
    val SIGN_HARD_23 = MasterRoadSign(
        signId = "PH_SIGN_SHARP_CURVE_23",
        name = "SHARP CURVE AHEAD Sign",
        officialCode = "DPWH W1-1",
        category = SignCategory.WARNING,
        shape = SignShape.DIAMOND,
        imageRes = R.drawable.sign_sharp_curve,
        legalBasis = "DPWH Highway Safety Standards",
        description = "Warns of a severe, sharp bend in the roadway requiring substantial speed reduction prior to entry.",
        assignedLevel = QuizDifficultyLevel.HARD
    )

    val SIGN_HARD_24 = MasterRoadSign(
        signId = "PH_SIGN_ROAD_NARROWS_24",
        name = "ROAD NARROWS AHEAD Sign",
        officialCode = "DPWH W3-1",
        category = SignCategory.WARNING,
        shape = SignShape.DIAMOND,
        imageRes = R.drawable.sign_road_narrows,
        legalBasis = "DPWH Highway Safety Standards",
        description = "Warns that the carriageway ahead narrows significantly from both sides, requiring cautious merging.",
        assignedLevel = QuizDifficultyLevel.HARD
    )

    val SIGN_HARD_25 = MasterRoadSign(
        signId = "PH_SIGN_STEEP_DESCENT_25",
        name = "STEEP DESCENT (HILL) Sign",
        officialCode = "DPWH W5-1",
        category = SignCategory.WARNING,
        shape = SignShape.DIAMOND,
        imageRes = R.drawable.sign_steep_descent,
        legalBasis = "DPWH Highway Safety Standards",
        description = "Warns of a steep downward grade where drivers must shift to low gear and avoid continuous brake riding.",
        assignedLevel = QuizDifficultyLevel.HARD
    )

    val SIGN_HARD_26 = MasterRoadSign(
        signId = "PH_SIGN_RAILWAY_CROSSING_26",
        name = "RAILWAY LEVEL CROSSING Sign",
        officialCode = "DPWH W7-1",
        category = SignCategory.WARNING,
        shape = SignShape.DIAMOND,
        imageRes = R.drawable.sign_railway_crossing,
        legalBasis = "R.A. 4136 Sec. 42 / DPWH Standards",
        description = "Warns of an upcoming railway grade crossing where drivers must look, listen, and stop when a train approaches.",
        assignedLevel = QuizDifficultyLevel.HARD
    )

    val SIGN_HARD_27 = MasterRoadSign(
        signId = "PH_SIGN_NO_STOPPING_27",
        name = "NO STOPPING ANYTIME Sign",
        officialCode = "DPWH R5-3",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_no_stopping,
        legalBasis = "R.A. 4136 Sec. 46 / DPWH Highway Safety Standards",
        description = "Prohibits bringing a vehicle to a stop for any reason whatsoever, even momentarily, except by order of a police officer.",
        assignedLevel = QuizDifficultyLevel.HARD
    )

    val SIGN_HARD_28 = MasterRoadSign(
        signId = "PH_SIGN_EARLY_WARNING_28",
        name = "EARLY WARNING DEVICE (EWD) Sign",
        officialCode = "LOI 229 / LTO Memo",
        category = SignCategory.WARNING,
        shape = SignShape.INVERTED_TRIANGLE,
        imageRes = R.drawable.sign_early_warning_device,
        legalBasis = "Letter of Instruction No. 229 / R.A. 4136",
        description = "Reflective triangular warning device mandatory for all motor vehicles; placed at least 4 meters in front and rear during breakdowns.",
        assignedLevel = QuizDifficultyLevel.HARD
    )

    val SIGN_HARD_29 = MasterRoadSign(
        signId = "PH_SIGN_HEIGHT_RESTRICTION_29",
        name = "HEIGHT RESTRICTION Sign",
        officialCode = "DPWH R4-2",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_height_restriction,
        legalBasis = "DPWH Highway Safety Standards",
        description = "Prohibits vehicles exceeding the indicated total vertical height from passing under an overpass, bridge, or tunnel.",
        assignedLevel = QuizDifficultyLevel.HARD
    )

    val SIGN_HARD_30 = MasterRoadSign(
        signId = "PH_MARK_DOUBLE_YELLOW_30",
        name = "DOUBLE SOLID YELLOW LINES Mark",
        officialCode = "DPWH PM-2",
        category = SignCategory.PAVEMENT_MARKING,
        shape = SignShape.PAVEMENT,
        imageRes = R.drawable.marking_double_yellow_line,
        legalBasis = "DPWH Pavement Marking Manual / R.A. 4136 Sec. 39",
        description = "Pavement marking indicating that overtaking is strictly prohibited in both directions of travel under all circumstances.",
        assignedLevel = QuizDifficultyLevel.HARD
    )

    // --- ADDITIONAL SIGNS FOR THE LEARNING LIBRARY ---
    val SIGN_LIB_DETOUR = MasterRoadSign(
        signId = "PH_SIGN_DETOUR_LIB",
        name = "DETOUR AHEAD Sign",
        officialCode = "DPWH T2-1",
        category = SignCategory.WARNING,
        shape = SignShape.DIAMOND,
        imageRes = R.drawable.sign_detour,
        legalBasis = "DPWH Road Work Manual",
        description = "Indicates that traffic must leave the primary roadway and follow an alternate temporary route.",
        assignedLevel = QuizDifficultyLevel.LEARNING_ONLY
    )

    val SIGN_LIB_FLOOD_AREA = MasterRoadSign(
        signId = "PH_SIGN_FLOOD_LIB",
        name = "FLOOD PRONE AREA Sign",
        officialCode = "DPWH W4-4",
        category = SignCategory.WARNING,
        shape = SignShape.DIAMOND,
        imageRes = R.drawable.sign_flood_area,
        legalBasis = "DPWH Highway Safety Standards",
        description = "Warns of roadway sections subject to rapid water accumulation and flash flooding during heavy rains.",
        assignedLevel = QuizDifficultyLevel.LEARNING_ONLY
    )

    val SIGN_LIB_LANE_ENDS = MasterRoadSign(
        signId = "PH_SIGN_LANE_ENDS_LIB",
        name = "LANE ENDS / MERGE Sign",
        officialCode = "DPWH W3-2",
        category = SignCategory.WARNING,
        shape = SignShape.DIAMOND,
        imageRes = R.drawable.sign_lane_ends,
        legalBasis = "DPWH Highway Safety Standards",
        description = "Warns that the lane will terminate ahead and vehicles must safely merge into the adjacent continuous lane.",
        assignedLevel = QuizDifficultyLevel.LEARNING_ONLY
    )

    val SIGN_LIB_BROKEN_WHITE = MasterRoadSign(
        signId = "PH_MARK_BROKEN_WHITE_LIB",
        name = "BROKEN WHITE LANE LINE Mark",
        officialCode = "DPWH PM-3",
        category = SignCategory.PAVEMENT_MARKING,
        shape = SignShape.PAVEMENT,
        imageRes = R.drawable.marking_broken_white_line,
        legalBasis = "DPWH Pavement Marking Manual",
        description = "Separates lanes of traffic traveling in the same direction; crossing and lane changing are permitted when safe.",
        assignedLevel = QuizDifficultyLevel.LEARNING_ONLY
    )

    val SIGN_LIB_PED_LANE = MasterRoadSign(
        signId = "PH_MARK_PED_ZEBRA_LIB",
        name = "ZEBRA PEDESTRIAN CROSSING Mark",
        officialCode = "DPWH PM-4",
        category = SignCategory.PAVEMENT_MARKING,
        shape = SignShape.PAVEMENT,
        imageRes = R.drawable.marking_pedestrian_lane,
        legalBasis = "R.A. 4136 / DPWH Standards",
        description = "Painted white stripes across the roadway marking a pedestrian priority crossing zone.",
        assignedLevel = QuizDifficultyLevel.LEARNING_ONLY
    )

    val SIGN_LIB_ROAD_CLOSED = MasterRoadSign(
        signId = "PH_SIGN_ROAD_CLOSED_LIB",
        name = "ROAD CLOSED Sign",
        officialCode = "DPWH R2-5",
        category = SignCategory.REGULATORY,
        shape = SignShape.RECTANGLE,
        imageRes = R.drawable.sign_road_closed,
        legalBasis = "DPWH Highway Safety Standards",
        description = "Indicates that the roadway is closed to all traffic beyond this point due to construction or emergency.",
        assignedLevel = QuizDifficultyLevel.LEARNING_ONLY
    )

    val SIGN_LIB_SPEED_20 = MasterRoadSign(
        signId = "PH_SIGN_SPEED_20_LIB",
        name = "SPEED LIMIT 20 km/h Sign",
        officialCode = "DPWH R4-3",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_speed_limit_20,
        legalBasis = "R.A. 4136 Sec. 35 (School Zones)",
        description = "Prescribes the maximum speed limit of 20 km/h within school zones and crowded residential streets.",
        assignedLevel = QuizDifficultyLevel.LEARNING_ONLY
    )

    val SIGN_LIB_SPEED_30 = MasterRoadSign(
        signId = "PH_SIGN_SPEED_30_LIB",
        name = "SPEED LIMIT 30 km/h Sign",
        officialCode = "DPWH R4-4",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_speed_limit_30,
        legalBasis = "R.A. 4136 Sec. 35",
        description = "Maximum speed limit of 30 km/h on urban municipal streets and market zones.",
        assignedLevel = QuizDifficultyLevel.LEARNING_ONLY
    )

    val SIGN_LIB_SPEED_80 = MasterRoadSign(
        signId = "PH_SIGN_SPEED_80_LIB",
        name = "SPEED LIMIT 80 km/h Sign",
        officialCode = "DPWH R4-5",
        category = SignCategory.REGULATORY,
        shape = SignShape.CIRCLE,
        imageRes = R.drawable.sign_speed_limit_80,
        legalBasis = "R.A. 4136 Sec. 35 (Highways / Open Roads)",
        description = "Maximum speed limit of 80 km/h on open national highways with no blind corners.",
        assignedLevel = QuizDifficultyLevel.LEARNING_ONLY
    )

    // =========================================================================
    //  MASTER LISTS & REGISTRIES
    // =========================================================================

    /**
     * Dedicated 30 signs assigned to quiz questions.
     */
    val dedicatedQuizSigns: List<MasterRoadSign> = listOf(
        // Easy 12
        SIGN_EASY_01, SIGN_EASY_02, SIGN_EASY_03, SIGN_EASY_04,
        SIGN_EASY_05, SIGN_EASY_06, SIGN_EASY_07, SIGN_EASY_08,
        SIGN_EASY_09, SIGN_EASY_10, SIGN_EASY_11, SIGN_EASY_12,
        // Medium 10
        SIGN_MEDIUM_13, SIGN_MEDIUM_14, SIGN_MEDIUM_15, SIGN_MEDIUM_16,
        SIGN_MEDIUM_17, SIGN_MEDIUM_18, SIGN_MEDIUM_19, SIGN_MEDIUM_20,
        SIGN_MEDIUM_21, SIGN_MEDIUM_22,
        // Hard 8
        SIGN_HARD_23, SIGN_HARD_24, SIGN_HARD_25, SIGN_HARD_26,
        SIGN_HARD_27, SIGN_HARD_28, SIGN_HARD_29, SIGN_HARD_30
    )

    /**
     * Full library of signs and markings for browsing.
     */
    val allLibrarySigns: List<MasterRoadSign> = dedicatedQuizSigns + listOf(
        SIGN_LIB_DETOUR,
        SIGN_LIB_FLOOD_AREA,
        SIGN_LIB_LANE_ENDS,
        SIGN_LIB_BROKEN_WHITE,
        SIGN_LIB_PED_LANE,
        SIGN_LIB_ROAD_CLOSED,
        SIGN_LIB_SPEED_20,
        SIGN_LIB_SPEED_30,
        SIGN_LIB_SPEED_80
    )

    fun getSignsForLevel(level: QuizDifficultyLevel): List<MasterRoadSign> {
        return dedicatedQuizSigns.filter { it.assignedLevel == level }
    }

    /**
     * Automated Duplicate and Integrity Validation Check.
     * Throws IllegalStateException if ANY rule is violated.
     */
    fun validateMasterSignDatabase(): Boolean {
        // 1. Exactly 30 dedicated signs
        check(dedicatedQuizSigns.size == 30) {
            "Dedicated signage count must be exactly 30, but found ${dedicatedQuizSigns.size}"
        }

        // 2. Easy has exactly 12
        val easySigns = getSignsForLevel(QuizDifficultyLevel.EASY)
        check(easySigns.size == 12) {
            "Easy level must have exactly 12 dedicated signs, but found ${easySigns.size}"
        }

        // 3. Medium has exactly 10
        val mediumSigns = getSignsForLevel(QuizDifficultyLevel.MEDIUM)
        check(mediumSigns.size == 10) {
            "Medium level must have exactly 10 dedicated signs, but found ${mediumSigns.size}"
        }

        // 4. Hard has exactly 8
        val hardSigns = getSignsForLevel(QuizDifficultyLevel.HARD)
        check(hardSigns.size == 8) {
            "Hard level must have exactly 8 dedicated signs, but found ${hardSigns.size}"
        }

        // 5. All sign IDs must be distinct
        val uniqueIds = dedicatedQuizSigns.map { it.signId }.toSet()
        check(uniqueIds.size == 30) {
            "All 30 sign IDs must be distinct, but found ${uniqueIds.size} unique IDs"
        }

        // 6. All drawable image resources must be distinct (no repeated signs!)
        val uniqueImages = dedicatedQuizSigns.map { it.imageRes }.toSet()
        check(uniqueImages.size == 30) {
            "All 30 image resources must be distinct with ZERO repeats across levels! Found only ${uniqueImages.size} unique images."
        }

        // 7. No overlap between levels
        val easyImages = easySigns.map { it.imageRes }.toSet()
        val mediumImages = mediumSigns.map { it.imageRes }.toSet()
        val hardImages = hardSigns.map { it.imageRes }.toSet()

        val easyMediumOverlap = easyImages.intersect(mediumImages)
        check(easyMediumOverlap.isEmpty()) {
            "Signage overlap detected between Easy and Medium levels: $easyMediumOverlap"
        }

        val easyHardOverlap = easyImages.intersect(hardImages)
        check(easyHardOverlap.isEmpty()) {
            "Signage overlap detected between Easy and Hard levels: $easyHardOverlap"
        }

        val mediumHardOverlap = mediumImages.intersect(hardImages)
        check(mediumHardOverlap.isEmpty()) {
            "Signage overlap detected between Medium and Hard levels: $mediumHardOverlap"
        }

        return true
    }
}
