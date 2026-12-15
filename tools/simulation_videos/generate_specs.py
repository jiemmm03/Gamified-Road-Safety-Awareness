"""Generate the per-question video production specs for the Simulation module.

Reads the 20 simulation questions straight from ChatScenarios.kt, so every spec states the exact
question, hazards, correct answer and explanation the app uses. Only the visual shot notes below
are written by hand; each one restates that question's correct answer as visible driving actions.

Usage (from the repo root):
    python -I tools/simulation_videos/generate_specs.py

Writes:
    docs/simulation-videos/VIDEO_SPECS.md     human-readable specs + review checklist per question
    docs/simulation-videos/video_specs.json   machine-readable (read by import_clips.py)
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, "..", ".."))
sys.path.insert(0, HERE)
from extract_scenarios import load  # noqa: E402

SCENARIOS_KT = os.path.join(ROOT, "app", "src", "main", "java", "com", "example",
                            "gamifiedroadsafetyawareness", "model", "ChatScenarios.kt")
OUT_DIR = os.path.join(ROOT, "docs", "simulation-videos")

# Visual identity shared by every clip, taken from the reference video (first-person, rainy
# Philippine street, real dashboard). Kept identical for all 20 so the module looks consistent.
STYLE = (
    "Photorealistic first-person footage filmed from the driver's seat of a left-hand-drive compact "
    "sedan in the Philippines, where traffic drives on the RIGHT side of the road. Camera fixed at the "
    "driver's eye height looking through the windshield. Always visible: the driver's two hands on an "
    "unbranded steering wheel, a digital instrument cluster with a speedometer, the dashboard top, both "
    "A-pillars and the left side mirror. Real-world lighting, natural colour, natural motion blur, "
    "physically believable car motion: the road and surroundings move past consistently with the car's "
    "speed and steering, braking pitches the car forward slightly, the steering wheel turns in the same "
    "direction the car turns. Setting: provincial town of Dagami, Leyte - concrete and asphalt roads, "
    "utility poles with dense overhead wires, sari-sari stores, tricycles, jeepneys, motorcycles, "
    "pedestrians; all other road users move naturally."
)
NEGATIVE = (
    "No cartoon, CGI or video-game look. No on-screen text, captions, subtitles, watermarks or brand "
    "logos. No frozen or static background, no repeated frames, no floating or sliding car. Never drive "
    "on the left side of the road. Do not show any unsafe or illegal manoeuvre by the camera car."
)

# Hand-written shot notes. part_a = Scene 1 (situation) + Scene 2 (hazard recognition).
# part_b = Scene 3 (correct driving action) + Scene 4 (safe outcome). Each part is one ~8 s
# generation; part_b must continue from part_a's last frame. speed = speedometer path.
# checks = what a human reviewer must see before approving (procedure-specific).
SHOTS = {
    1: dict(
        light="Clear late-morning daylight, dry concrete road.",
        part_a="The car drives at 30 km/h along the main street toward the Dagami public market. Market stalls and "
               "vendors line both sides; tricycles are parked along the right curb. A white zebra crosswalk with a stop "
               "line is ahead. An elderly vendor carrying two woven baskets steps off the right curb onto the crosswalk.",
        part_b="The driver eases off the accelerator and brakes smoothly; the car comes to a complete stop behind the "
               "crosswalk stop line. The vendor walks across in front of the car from right to left at an unhurried pace. "
               "Only after she reaches the far curb does the car move off slowly.",
        speed="30 -> 0 (full stop, held while she crosses) -> 15 km/h",
        checks=["Car stops fully BEHIND the crosswalk line (not on it)",
                "Car stays stopped until the pedestrian has completely crossed",
                "No horn, no headlight flashing, no swerving around her"]),
    2: dict(
        light="Clear daylight, dry asphalt.",
        part_a="The car approaches a signalized intersection in the town centre (poblacion) at 40 km/h with no vehicle "
               "close behind (visible in the side mirror). About 35 metres before the white stop line the traffic light "
               "changes from green to steady amber.",
        part_b="The driver brakes gradually and steadily; the car stops smoothly behind the white stop line. The light "
               "turns red and cross traffic begins moving through the intersection in front of the car.",
        speed="40 -> 0 km/h (gradual, no hard stop)",
        checks=["Light visibly changes green -> amber while the car is still well back from the line",
                "Gradual, controlled braking (no sudden jolt)",
                "Car stops behind the white stop line, not in the intersection"]),
    3: dict(
        light="Clear midday daylight (about 11:45 AM).",
        part_a="The car drives at 40 km/h and passes a blue 'School Zone / Children Crossing' sign near Dagami Central "
               "School. Students in uniforms stream out of the school gate on the right; parents on the shoulder are "
               "lifting children onto parked motorcycles.",
        part_b="The driver slows to 20 km/h or less and keeps a hand-ready, scanning posture: the view shifts gently left "
               "and right as the driver checks both shoulders. A child steps toward the road edge; the car slows to "
               "walking pace until the child is safely back, then continues through the school zone at 20 km/h or less.",
        speed="40 -> 20 -> ~10 -> 20 km/h",
        checks=["School zone sign is clearly visible",
                "Speedometer at 20 km/h or below through the whole zone",
                "Driver scans both shoulders and slows further for the child"]),
    4: dict(
        light="Clear daylight, rural barangay junction.",
        part_a="The car approaches a four-way barangay road junction at 25 km/h. A red octagonal STOP sign stands on the "
               "right corner. At the same moment a passenger multicab approaches the junction on the cross street from the right.",
        part_b="The car comes to a full stop at the stop line. The multicab, which is on the right, proceeds through the "
               "junction from right to left in front of the car. When the junction is clear the car proceeds straight through.",
        speed="25 -> 0 (full stop) -> 15 km/h",
        checks=["Complete stop at the STOP sign line (no rolling stop)",
                "Multicab from the right goes first",
                "Car proceeds only after the junction is clear"]),
    5: dict(
        light="Clear daylight, municipal street with a side street on the right.",
        part_a="The car drives at 30 km/h intending to turn right into a side street. The left side mirror and a glance "
               "toward the right side show a cyclist and an underbone motorcycle riding straight along the right edge of the road.",
        part_b="About 30 metres before the corner the right-turn indicator flashes on the instrument cluster. The driver "
               "checks the mirror and looks over the right shoulder, slows, and lets the cyclist and the motorcycle continue "
               "straight past on the right. Then the car turns right into the side street, the steering wheel turning right.",
        speed="30 -> 10 km/h, turn at ~10 km/h",
        checks=["Right indicator on well before the corner",
                "Cyclist and motorcycle pass first; car never cuts across them",
                "Steering wheel turns right as the car turns right"]),
    6: dict(
        light="Clear daylight, two-lane provincial road between Dagami and Tanauan.",
        part_a="The car cruises at 60 km/h. In the rear-view mirror a white delivery van is less than one car length "
               "behind the rear bumper, flashing its headlights repeatedly.",
        part_b="The driver keeps a steady 60 km/h without braking, lets the gap to the vehicle ahead grow, switches on the "
               "right indicator and, where the shoulder is clear, eases slightly toward the right shoulder. The van "
               "overtakes on the left and pulls away; the car rejoins its lane normally.",
        speed="Steady 60 km/h (no brake-checking)",
        checks=["No sudden braking (no brake-checking the van)",
                "Right indicator before moving toward the shoulder",
                "Van overtakes on the LEFT (right-hand traffic)"]),
    7: dict(
        light="Daytime, dark monsoon clouds; heavy rain starts during the clip. Wet, oily asphalt with reflections.",
        part_a="The car drives at 50 km/h behind another car on a town road. A sudden heavy monsoon downpour begins: rain "
               "hits the windshield, visibility drops, the road surface turns glossy with oily rainbow sheen.",
        part_b="The windshield wipers start and keep sweeping; the low-beam headlight indicator lights on the cluster. The "
               "driver eases off and slows to about 35 km/h, letting the gap to the car ahead grow to at least four "
               "seconds. Smooth steering, no sudden braking.",
        speed="50 -> 35 km/h (at least 20-30% reduction)",
        checks=["Wipers and low-beam headlights switched on",
                "Speed reduced by at least 20-30%",
                "Following distance visibly increases"]),
    8: dict(
        light="Daytime after rain, wet asphalt.",
        part_a="The car follows a passenger jeepney about 25 metres ahead at 40 km/h. Suddenly the jeepney swerves toward "
               "the right curb and stops abruptly to pick up a passenger; its brake lights and turn signals do not light up.",
        part_b="The driver brakes firmly and progressively (steady ABS pressure, no skid), glances at the side mirror, and "
               "the car comes to a controlled stop a safe distance behind the jeepney. The passenger climbs aboard the jeepney.",
        speed="40 -> 0 km/h (firm, controlled)",
        checks=["Jeepney stops without brake lights or signals",
                "Firm but controlled braking, car stays straight",
                "Car stops with a safe gap behind the jeepney"]),
    9: dict(
        light="Clear daylight, straight two-lane highway that rises to a slight crest.",
        part_a="The car follows a slow, heavily loaded palay (rice) truck at 30 km/h. The centre line is broken white, but "
               "about 120 metres ahead it becomes a solid yellow line before a slight rise in the road.",
        part_b="The driver holds position behind the truck at a safe following distance and stays in the lane; no attempt "
               "to overtake. The car follows the truck through the solid-yellow zone and over the crest, where an oncoming "
               "car appears in the opposite lane, showing why overtaking would have been dangerous.",
        speed="Steady 30 km/h behind the truck",
        checks=["Solid yellow line before the rise is clearly visible",
                "Car never crosses the centre line",
                "Safe following distance kept behind the truck"]),
    10: dict(
        light="Clear daylight, provincial road.",
        part_a="The car passes a provincial bus stopped on the right shoulder, loading cargo. Beneath the front bumper of "
               "the bus a pair of feet is visible: someone is about to step out from in front of the bus.",
        part_b="The driver brakes immediately and gives one short tap of the horn; the car slows and stops before reaching "
               "the front of the bus. A pedestrian steps out from in front of the bus and walks across the lane. When the "
               "lane is clear the car proceeds slowly.",
        speed="30 -> 0 -> 10 km/h",
        checks=["Feet under the bus bumper are visible before braking",
                "Immediate braking plus one brief horn tap",
                "Car is stopped before the bus front when the pedestrian steps out"]),
    11: dict(
        light="Night, unlit barangay road, no street lights; only headlights.",
        part_a="The car drives at 50 km/h on low beams along a dark road between barangays. An oncoming SUV approaches with "
               "blinding high beams; the driver gives one brief flash and the SUV does not dim.",
        part_b="The car's own headlights stay on low beam. The driver slows to about 35 km/h and the view shifts slightly "
               "down and to the right, toward the white edge line, avoiding the glare. The SUV passes on the left and "
               "normal night vision returns.",
        speed="50 -> 35 km/h",
        checks=["Own headlights stay on LOW beam (no retaliating with high beams)",
                "Speed reduced during the glare",
                "Gaze moves to the right edge line while the SUV passes"]),
    12: dict(
        light="Overcast daylight, narrow concrete farm-to-market road through rice paddies.",
        part_a="The car rounds a gentle bend at 40 km/h. A farmer is leading two carabaos along the narrow right shoulder; "
               "one carabao steps onto the concrete pavement.",
        part_b="The driver slows to a crawl (10-15 km/h) and then stops well back without honking. The farmer guides the "
               "carabao back onto the shoulder. With the opposite lane clear, the car passes slowly, giving the farmer and "
               "animals a wide berth.",
        speed="40 -> 10 -> 0 -> 10 km/h",
        checks=["No loud honking at the animals",
                "Car waits until the farmer has the animals clear",
                "Wide berth when passing, only with the opposite lane clear"]),
    13: dict(
        light="Clear daylight, multi-lane roundabout (rotonda) with a central island.",
        part_a="The car approaches the rotonda entry intending to take the third exit. A sedan is already circulating "
               "counter-clockwise inside the roundabout, coming from the left toward the car's entry point.",
        part_b="The car stops at the yield line and lets the circulating sedan pass from left to right in front of it. Then "
               "it enters the inner lane, travels counter-clockwise around the central island past two exits, switches on "
               "the right indicator, moves out and leaves at the third exit.",
        speed="20 -> 0 (yield) -> 20 km/h",
        checks=["Car yields at the entry line to the circulating sedan from the left",
                "Counter-clockwise circulation (right-hand traffic)",
                "Right indicator before leaving at the third exit"]),
    14: dict(
        light="Clear daylight, road narrowing to a short bridge.",
        part_a="The car travels alongside a 10-wheeler wing van truck on its left, approaching a narrow bridge. A motorcycle "
               "rider squeezes into the gap between the car and the truck's right side, inside the truck's blind spot.",
        part_b="The driver eases off the accelerator smoothly (no hard braking) and drops back until the car is behind the "
               "truck's rear axle, opening space. The motorcycle and the truck cross the bridge ahead; the car follows at a "
               "safe distance.",
        speed="40 -> 25 km/h, then follow",
        checks=["Motorcycle visibly enters the truck's blind spot",
                "Car drops back smoothly behind the truck's rear axle",
                "Car crosses the bridge only after them, at a safe distance"]),
    15: dict(
        light="Clear daylight, busy municipal traffic.",
        part_a="The car moves at 35 km/h in town traffic. On the passenger seat, at the right edge of the view, a smartphone "
               "lights up and keeps ringing with an urgent message notification.",
        part_b="The driver keeps both hands on the wheel and eyes on the road, ignoring the phone. The right indicator comes "
               "on, the car pulls into a legal roadside parking area and stops; the gear shows P and the parking brake "
               "is engaged. Only then does the driver's hand pick up the phone.",
        speed="35 -> 0 km/h (parked)",
        checks=["Phone is NOT touched while the car is moving",
                "Indicator, then pulls into a legal parking area",
                "Phone picked up only after P / parking brake"]),
    16: dict(
        light="Daytime, light rain, steep upland road descending toward a sharp curve.",
        part_a="The car descends a steep barangay road. The brake warning light comes on the cluster; the speedometer climbs "
               "from 40 toward 55 km/h as the sharp curve ahead approaches.",
        part_b="The driver pumps the brake pedal rapidly, shifts down to a low gear (the gear indicator shows 2, then L), "
               "switches on the hazard lights (both arrows flash on the cluster) and applies the parking brake gradually. "
               "Speed falls steadily; the car takes the curve slowly and stops on a safe, wide shoulder.",
        speed="40 -> 55 (fade) -> 20 -> 0 km/h",
        checks=["Brake warning visible as speed rises",
                "Downshift, hazard lights and gradual parking brake all shown",
                "Speed drops before the curve; car stops on a safe shoulder"]),
    17: dict(
        light="Daytime typhoon squall, very heavy rain, standing water in the highway wheel ruts.",
        part_a="The car drives at 65 km/h on a wet highway, wipers at full speed. The front tyres hit a sheet of standing "
               "water: spray rises and the front of the car begins drifting slightly toward the right shoulder.",
        part_b="The driver lifts completely off the accelerator without braking and holds the steering wheel steady, "
               "pointing straight down the lane (no jerking). Grip returns, the drift stops, and the car continues straight "
               "as speed falls to about 45 km/h.",
        speed="65 -> 45 km/h (no braking)",
        checks=["No braking during the skid",
                "Steering held steady toward the intended path (no sharp correction)",
                "Car regains grip and continues straight"]),
    18: dict(
        light="Daytime heavy rain, wipers running; two-lane road leading to a narrow bridge.",
        part_a="The car is about 20 metres from a narrow bridge. In the rear-view and side mirrors a municipal ambulance "
               "with flashing red and blue beacons and siren approaches quickly from behind.",
        part_b="The right indicator comes on and the car pulls over onto the wide shoulder BEFORE the bridge entrance and "
               "stops completely. The ambulance passes on the left and crosses the bridge. Then the car signals left and "
               "carefully rejoins the road.",
        speed="35 -> 0 km/h (stopped until the ambulance passes)",
        checks=["Car pulls over BEFORE the bridge, not on it",
                "Complete stop until the ambulance has passed",
                "Ambulance passes on the left"]),
    19: dict(
        light="Night, dense fog, sharp blind mountain curve, only headlights.",
        part_a="The car rounds a sharp blind curve slowly in dense fog. Bright headlights suddenly appear: an overloaded "
               "cargo truck is swinging wide, halfway into the car's lane.",
        part_b="The driver brakes firmly in a straight line while steering toward the right shoulder escape space, sounds "
               "the horn and flashes the headlights. The truck passes on the left with clearance; the car comes to a stop on "
               "the right shoulder.",
        speed="35 -> 0 km/h",
        checks=["Truck visibly encroaching into the car's lane",
                "Firm braking plus steering to the RIGHT shoulder",
                "Horn / light flash shown"]),
    20: dict(
        light="Clear daylight, open provincial highway.",
        part_a="The car cruises at 70 km/h. A loud bang comes from the front-left wheel and the car pulls sharply to the left; "
               "the steering wheel jerks left in the driver's hands.",
        part_b="The driver grips the wheel firmly with both hands at 9 and 3 and counter-steers gently to the right to keep "
               "the car straight, lifting off the accelerator gradually with no hard braking. Speed coasts down; below 30 km/h "
               "the right indicator and hazard lights come on and the car rolls onto the right shoulder and stops.",
        speed="70 -> 30 (coasting, no hard brake) -> 0 km/h",
        checks=["Steering wheel jerks left at the blowout",
                "Hands at 9 and 3, gentle counter-steer, NO hard braking",
                "Moves to the right shoulder only below 30 km/h"]),
}


def build():
    scenarios = [s for s in load(SCENARIOS_KT) if s["scenarioNumber"] in SHOTS]  # the original 20 only
    specs = []
    for s in scenarios:
        n = s["scenarioNumber"]
        shot = SHOTS[n]
        correct = next(o for o in s["options"] if o["isCorrect"])
        prompt_a = f"{STYLE} {shot['light']} {shot['part_a']}"
        prompt_b = (f"{STYLE} {shot['light']} Continue seamlessly from the previous shot (same car, same place, same "
                    f"time and weather). {shot['part_b']}")
        specs.append({
            "scenarioNumber": n,
            "questionId": s["id"],
            "title": s["title"],
            "weather": s["weather"],
            "situation": s["description"],
            "hazards": s["hazards"],
            "correctAnswer": correct["description"],
            "whyCorrect": correct["explanation"],
            "safetyReminder": s["recommendedAction"],
            "legalReference": s["legalReference"],
            "videoAsset": f"demo_videos/src/main/assets/demonstrations/scenario_{n:02d}.mp4",
            "speedProfile": shot["speed"],
            "partA": {"scenes": "1 Situation + 2 Hazard recognition", "seconds": 8, "prompt": prompt_a},
            "partB": {"scenes": "3 Correct driving action + 4 Safe outcome", "seconds": 8, "prompt": prompt_b},
            "negativePrompt": NEGATIVE,
            "reviewChecks": shot["checks"],
        })
    return specs


def write_markdown(specs, path):
    L = []
    L.append("# Simulation demonstration videos: production specs\n")
    L.append("Generated by `tools/simulation_videos/generate_specs.py` from `ChatScenarios.kt`. "
             "Do not edit by hand; change the question or the shot notes and regenerate.\n")
    L.append("Each question gets ONE correct-driving video (`scenario_NN.mp4`), shown automatically when the learner "
             "answers that question incorrectly. Produce it as two ~8-second clips, Part A then Part B, and generate "
             "Part B from Part A's last frame (image-to-video / extend) so the shot is continuous. "
             "`import_clips.py` joins them.\n")
    L.append("**Visual standard:** the reference clip (first-person, left-hand-drive car, right-hand traffic, real "
             "dashboard and hands, Philippine street). Every prompt below already contains this style block.\n")
    L.append(f"**Negative prompt (all clips):** {NEGATIVE}\n")
    L.append("**Technical target:** 16:9, at least 1280x720, 24-60 fps, 10-25 s total. "
             "The app ships 1280x720 at 30 fps (1080p for 20 videos would push the AAB past Google Play's "
             "200 MB base-download limit).\n")
    for sp in specs:
        n = sp["scenarioNumber"]
        L.append(f"\n---\n\n## Question {n:02d} ({sp['questionId']}): {sp['title'].split(' ', 2)[-1]}\n")
        L.append(f"- **Video asset:** `{sp['videoAsset']}`")
        L.append(f"- **Weather:** {sp['weather']}")
        L.append(f"- **Situation:** {sp['situation']}")
        for h in sp["hazards"]:
            L.append(f"- **Hazard:** {h.replace('⚠️ ', '')}")
        L.append(f"- **Correct answer:** {sp['correctAnswer']}")
        L.append(f"- **Why it's correct:** {sp['whyCorrect']}")
        L.append(f"- **Speedometer path:** {sp['speedProfile']}\n")
        L.append("**Part A (Scenes 1-2: situation, hazard), ~8 s**\n")
        L.append("```text\n" + sp["partA"]["prompt"] + "\n```\n")
        L.append("**Part B (Scenes 3-4: correct action, safe outcome), ~8 s, continue from Part A's last frame**\n")
        L.append("```text\n" + sp["partB"]["prompt"] + "\n```\n")
        L.append("**Review checklist (a person must tick every box before installing):**\n")
        for item in ["Looks like real footage in the reference style (not cartoon/game-like)",
                     "First-person driver view with hands, wheel and dashboard",
                     "Car genuinely moves; scenery and other road users move consistently",
                     "Steering and braking are physically believable"] + sp["reviewChecks"] + [
                     "Shows exactly the correct answer above; nothing unsafe",
                     "No text, watermark or brand logo"]:
            L.append(f"- [ ] {item}")
    open(path, "w", encoding="utf-8").write("\n".join(L) + "\n")


if __name__ == "__main__":
    specs = build()
    os.makedirs(OUT_DIR, exist_ok=True)
    with open(os.path.join(OUT_DIR, "video_specs.json"), "w", encoding="utf-8") as f:
        json.dump(specs, f, ensure_ascii=False, indent=1)
    write_markdown(specs, os.path.join(OUT_DIR, "VIDEO_SPECS.md"))
    print(f"wrote {len(specs)} specs to {os.path.relpath(OUT_DIR, ROOT)}")
