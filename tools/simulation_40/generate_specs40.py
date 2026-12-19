"""Generate video production prompts for SIM-001..SIM-040.

Content comes from docs/simulation-40/TARGET_QUESTIONS.md (situation, correct answer, video instruction).
The camera/visual standard is the same STYLE and NEGATIVE blocks used for the existing 20 videos
(tools/simulation_videos/generate_specs.py), so all clips match the reference video.

  - The three approval samples (SIM-001, SIM-019, SIM-020) have hand-written, shot-level prompts.
  - The other 37 are drafts built only from the owner's own situation + video instruction text;
    nothing is added. Expand them after the samples are approved and the visual standard is locked.
  - SIM-016, SIM-029 and SIM-036 are marked blocked: the exact driver input shown must be decided by
    a driving instructor first (see VALIDATION_REPORT.md).

Usage (from the repo root):  python -I tools/simulation_40/generate_specs40.py
Writes docs/simulation-40/VIDEO_SPECS_40.md and docs/simulation-40/video_specs_40.json
"""
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools" / "simulation_videos"))
sys.path.insert(0, str(ROOT / "tools" / "simulation_40"))
import generate_specs  # noqa: E402  (shared STYLE / NEGATIVE)
import compare  # noqa: E402  (target parser)

OUT_MD = ROOT / "docs" / "simulation-40" / "VIDEO_SPECS_40.md"
OUT_JSON = ROOT / "docs" / "simulation-40" / "video_specs_40.json"

CAMERA, _, DAGAMI_SETTING = generate_specs.STYLE.partition(" Setting: ")
DAGAMI_SETTING = "Setting: " + DAGAMI_SETTING
NEGATIVE = generate_specs.NEGATIVE

SAMPLES = ("SIM-001", "SIM-019", "SIM-020")
BLOCKED = {
    "SIM-016": "Instructor must define the exact steering/pedal input for a rear-wheel slide before a video can show it.",
    "SIM-029": "Choose manual or automatic transmission; the hill-start procedure shown must match it and the question.",
    "SIM-036": "Instructor must define the concrete case (uphill/downhill, curb or no curb) and the wheel direction shown.",
}
SETTING_NOTE = {
    "SIM-024": "Acceleration lanes onto a high-speed highway are uncommon in Leyte; the owner must accept a non-local setting.",
    "SIM-037": "There is no expressway toll plaza in Leyte; the owner must accept a non-local setting.",
}

# Hand-written shot notes for the approval samples. Every action restates the target's correct answer.
SHOTS = {
    "SIM-001": dict(
        setting=DAGAMI_SETTING,
        light="Clear daylight, dry road.",
        part_a="The car drives at about 35 km/h along a town street. Ahead is a clearly marked white zebra crossing "
               "with a stop line before it. Several pedestrians, adults and a student with a backpack, wait at the "
               "right-hand curb next to the crossing and look toward the road, preparing to cross.",
        part_b="The driver eases off the accelerator early and brakes smoothly, bringing the car to a complete stop "
               "before the stop line, not on the stripes. The pedestrians begin walking across in front of the car "
               "from right to left at a natural pace. The car stays stopped, with no horn, until the last pedestrian "
               "has reached the far curb and the crossing is clear. Then the car moves off gently.",
        speed="35 -> 0 (held while pedestrians cross) -> 15 km/h",
        checks=["Pedestrians are visibly waiting before the car slows (they are preparing to cross, as in the question)",
                "The car begins slowing early and smoothly, not at the last moment",
                "The car stops BEFORE the stop line, not on the zebra stripes",
                "No horn, no headlight flash, no creeping forward while people are crossing",
                "The car moves off only after every pedestrian has cleared the crossing"],
    ),
    "SIM-019": dict(
        setting="Setting: a two-lane provincial highway in Leyte with a paved right shoulder wide enough to stop on, "
                "rice fields and coconut trees on both sides, light traffic.",
        light="Clear daylight, dry asphalt.",
        part_a="The car cruises steadily in the right lane at highway speed (about 70 km/h shown on the speedometer; "
               "this is the displayed speed, not a speed limit). A loud bang is heard, and the front of the car drops "
               "slightly on the left. The steering wheel tugs to the left and the car begins to pull left. There is "
               "no explosion, no fire, no smoke and no flying debris.",
        part_b="The driver's hands grip the wheel firmly and hold the car straight in its lane, correcting the pull "
               "with small, steady movements. The foot comes off the accelerator; no hard braking. The car slows "
               "gradually on its own. As speed drops, the driver signals right and steers gently onto the paved right "
               "shoulder, applies the brakes gently only once the car is slow, and stops fully off the travel lane, "
               "away from moving traffic. The hazard lights come on.",
        speed="70 (steady) -> 70 at the bang -> gradual coast-down to about 30 -> gentle braking to 0 on the shoulder",
        checks=["The blowout is shown through realistic behaviour (sound, slight drop, pull to the left), not an explosion",
                "Hands grip the wheel and keep the car straight; no jerk of the steering toward the shoulder",
                "No sudden or hard braking while the car is still fast",
                "Speed falls gradually before the car leaves the lane",
                "The car stops completely off the travel lane on the RIGHT shoulder, hazard lights on"],
    ),
    "SIM-020": dict(
        setting=DAGAMI_SETTING,
        light="Dusk, heavy rain, wet road reflecting lights; the camera car's wipers run fast and its low-beam "
              "headlights are on.",
        part_a="The car approaches a busy intersection with no traffic lights, slowly in heavy rain. On the right, "
               "just before the intersection, a jeepney is stopped at the curb unloading passengers, who step down "
               "onto the wet road. From the left side of the cross street, two motorcycles with riders in raincoats "
               "approach the intersection. Ahead, a pedestrian holding an umbrella starts crossing the road in front "
               "of the car.",
        part_b="The driver slows further and keeps a wide gap from the stopped jeepney and its passengers. The car "
               "comes to a full stop and waits while the pedestrian with the umbrella finishes crossing. The driver "
               "watches the motorcycles from the left and lets them pass through the intersection first. With the "
               "pedestrian across, the motorcycles gone and the jeepney passengers clear of the road, the car moves "
               "slowly and smoothly through the intersection, keeping the low beams on and no horn or high beams.",
        speed="25 -> 10 -> 0 (waits for pedestrian and motorcycles) -> 15 km/h",
        checks=["All hazards from the question are in the same scene: dusk, heavy rain, unloading jeepney on the right, "
                "motorcycles from the left, pedestrian with umbrella crossing ahead",
                "Wipers and low beams on; no high beams, no horn",
                "Speed is reduced early, and a wide gap is kept from the jeepney and its passengers",
                "The car yields: it stops for the pedestrian and lets the motorcycles pass",
                "The car proceeds only when the path is clear, slowly"],
    ),
}

COMMON_CHECKS = ["Looks like real footage in the reference style (not cartoon/game-like)",
                 "First-person driver view with hands, wheel and dashboard",
                 "Car genuinely moves; scenery and other road users move consistently",
                 "Steering and braking are physically believable",
                 "Traffic drives on the RIGHT; left-hand-drive car"]
FINAL_CHECKS = ["Shows exactly the correct answer; nothing unsafe is demonstrated",
                "No text, watermark or brand logo"]


def build():
    targets = compare.parse_targets(compare.TARGETS.read_text(encoding="utf-8"))
    specs = []
    for t in targets:
        sid = t["id"]
        sp = {"simId": sid, "title": t["title"], "targetFilename": f"{sid}.mp4", "situation": t["situation"],
              "correctAnswer": t["options"][t["answer"]], "explanation": t["explanation"],
              "videoInstruction": t["video"], "negativePrompt": NEGATIVE,
              "settingNote": SETTING_NOTE.get(sid)}
        if sid in SHOTS:
            sh = SHOTS[sid]
            base = f"{CAMERA} {sh['setting']} {sh['light']}"
            sp.update(status="sample - ready to generate", speedProfile=sh["speed"],
                      partA={"seconds": 8, "prompt": f"{base} {sh['part_a']}"},
                      partB={"seconds": 8, "prompt": f"{base} Continue seamlessly from the previous shot (same car, "
                                                     f"same place, same time and weather). {sh['part_b']}"},
                      reviewChecks=COMMON_CHECKS + sh["checks"] + FINAL_CHECKS)
        else:
            status = "blocked - " + BLOCKED[sid] if sid in BLOCKED else "draft - expand after the samples are approved"
            prompt = (f"{CAMERA} {DAGAMI_SETTING} Situation: {t['situation']} "
                      f"What the video must show: {t['video']}")
            sp.update(status=status, speedProfile=None, draftPrompt=prompt,
                      reviewChecks=COMMON_CHECKS + [f"Matches the video instruction: {t['video']}"] + FINAL_CHECKS)
        specs.append(sp)
    return specs


def write_markdown(specs):
    L = ["# Video production prompts: SIM-001..SIM-040", "",
         "Generated by `tools/simulation_40/generate_specs40.py`. Do not edit by hand.", "",
         "**Order of work:** produce only the three samples (SIM-001, SIM-019, SIM-020) first. Check them with "
         "`python -I tools/simulation_40/check_samples.py <folder>`, watch each one against its checklist, then decide "
         "whether to approve the visual standard. Do not start the other 37 before that decision.", "",
         "**How to generate each sample:** two ~8 s clips. Generate Part A, then Part B starting from Part A's last frame "
         "(image-to-video / extend) so the shot is continuous. Name them `SIM-001_partA.mp4` and `SIM-001_partB.mp4`, "
         "or supply one finished `SIM-001.mp4`.", "",
         "**Technical target:** 16:9, 1920x1080 preferred (1280x720 minimum), 24-60 fps, MP4/H.264, 10-25 s total.", "",
         f"**Negative prompt (all clips):** {NEGATIVE}", ""]
    for sp in specs:
        L += ["---", "", f"## {sp['simId']}: {sp['title']}", "", f"- **Status:** {sp['status']}",
              f"- **File:** `{sp['targetFilename']}`", f"- **Situation:** {sp['situation']}",
              f"- **Correct answer:** {sp['correctAnswer']}", f"- **Video instruction:** {sp['videoInstruction']}"]
        if sp["settingNote"]:
            L.append(f"- **Setting note:** {sp['settingNote']}")
        if sp["speedProfile"]:
            L.append(f"- **Speedometer path:** {sp['speedProfile']}")
        L.append("")
        if "partA" in sp:
            L += ["**Part A (situation and hazard), ~8 s**", "", "```text", sp["partA"]["prompt"], "```", "",
                  "**Part B (correct action and safe outcome), ~8 s, continue from Part A's last frame**", "",
                  "```text", sp["partB"]["prompt"], "```", ""]
        elif not sp["status"].startswith("blocked"):
            L += ["**Draft prompt** (built only from the question text; split into Part A/B when expanded)", "",
                  "```text", sp["draftPrompt"], "```", ""]
        L.append("**Review checklist (a person must tick every box):**")
        L.append("")
        L += [f"- [ ] {c}" for c in sp["reviewChecks"]]
        L.append("")
    OUT_MD.write_text("\n".join(L), encoding="utf-8")


if __name__ == "__main__":
    specs = build()
    OUT_JSON.write_text(json.dumps(specs, indent=1, ensure_ascii=False), encoding="utf-8")
    write_markdown(specs)
    from collections import Counter
    print(len(specs), Counter(s["status"].split(" - ")[0] for s in specs))
