"""Build the 40-scenario media inventory, verification matrix and release-readiness gate.

Read-only. Inputs (all in the repo):
  - the app's questions (ChatScenarios.kt + Sim40Scenarios.kt, via extract_scenarios.py), linked by simId
  - docs/simulation-40/mapping.json                 (reuse / partial / present decisions)
  - app/src/main/assets/scenarios/                   (scene images)
  - demo_videos/src/main/assets/demonstrations/      (demonstration videos, Play Asset Delivery pack)
  - SimulationLocalization.kt                        (which scenarios have Filipino text)
  - docs/simulation-40/automated_video_checks.json   (motion/format checks, written by this tool with --probe)
  - docs/simulation-40/device_test_results.json      (real-device results, recorded by the tester)
  - docs/simulation-40/human_review.json             (a person's approvals; the ONLY way to reach VERIFIED)
  - app/build/test-results/testDebugUnitTest/*.xml   (randomization/mapping unit tests)

Statuses: NOT_CREATED, IN_PRODUCTION, GENERATED, INTEGRATED, VERIFIED, FAILED.
A file existing makes an asset at most INTEGRATED. VERIFIED needs a recorded human approval AND, for
videos, a passing real-device playback result for that scenario.

Writes docs/simulation-40/MEDIA_INVENTORY.md + media_inventory.json, VERIFICATION_MATRIX.md, RELEASE_READINESS.md.

Usage (repo root):  python -I tools/simulation_40/media_inventory.py [--probe]
"""
import glob
import hashlib
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools" / "simulation_videos"))
import extract_scenarios  # noqa: E402

DOCS = ROOT / "docs" / "simulation-40"
KT = ROOT / "app/src/main/java/com/example/gamifiedroadsafetyawareness/model"
IMAGES = ROOT / "app/src/main/assets/scenarios"
VIDEOS = ROOT / "demo_videos/src/main/assets/demonstrations"
TEST_XML = ROOT / "app/build/test-results/testDebugUnitTest"
AUTO = DOCS / "automated_video_checks.json"
DEVICE = DOCS / "device_test_results.json"
REVIEW = DOCS / "human_review.json"


def sha256(p):
    h = hashlib.sha256()
    with open(p, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def load_json(p, default):
    return json.loads(p.read_text(encoding="utf-8")) if p.exists() else default


def probe_videos():
    import import_clips as ic
    res = {}
    for p in sorted(VIDEOS.glob("scenario_??.mp4")):
        n = int(p.stem[-2:])
        info, mo = ic.probe(str(p)), ic.motion(str(p))
        probs = []
        if ic.decode_errors(str(p)):
            probs.append("decode errors")
        if info["width"] < ic.MIN_W or info["height"] < ic.MIN_H:
            probs.append(f"{info['width']}x{info['height']} below {ic.MIN_W}x{ic.MIN_H}")
        if not ic.MIN_SEC <= info["duration"] <= ic.MAX_SEC:
            probs.append(f"length {info['duration']:.1f}s")
        if mo["frozen_sec"] > ic.FROZEN_MAX_SEC:
            probs.append(f"frozen {mo['frozen_sec']:.2f}s (limit {ic.FROZEN_MAX_SEC:.0f}s)")
        if mo["scene_change_p75"] < ic.SCENE_CHANGE_MIN:
            probs.append("scene barely changes")
        res[str(n)] = {"width": info["width"], "height": info["height"], "fps": info["fps"],
                       "duration": round(info["duration"], 2), "frozen_sec": round(mo["frozen_sec"], 2),
                       "scene_change_p75": round(mo["scene_change_p75"], 2), "problems": probs}
    AUTO.write_text(json.dumps(res, indent=1), encoding="utf-8")
    return res


def unit_test_status(names):
    """PASS/FAIL per test name from the last Gradle unit-test run, or None if it never ran."""
    out = {}
    for x in glob.glob(str(TEST_XML / "*.xml")):
        src = open(x, encoding="utf-8").read()
        for m in re.finditer(r'<testcase name="([^"]+)"[^>]*?(/>|>(.*?)</testcase>)', src, re.S):
            if m[1] in names:
                out[m[1]] = "FAIL" if m[3] and ("<failure" in m[3] or "<error" in m[3]) else "PASS"
    return out


def main():
    auto = probe_videos() if "--probe" in sys.argv else load_json(AUTO, {})
    device = load_json(DEVICE, {"scenarios": {}})
    review = load_json(REVIEW, {"approvals": {}})
    scenarios = extract_scenarios.load(str(KT / "ChatScenarios.kt"))
    by_sim = {s["simId"]: s for s in scenarios if s["simId"]}
    rows = {r["simId"]: r for r in json.loads((DOCS / "mapping.json").read_text(encoding="utf-8"))["targets"]}
    fil = {int(n) for n in re.findall(r"^\s+(\d+) to LocalizedScenarioData", (KT / "SimulationLocalization.kt").read_text(encoding="utf-8"), re.M)}
    tests = unit_test_status({"everyAttemptContainsEachScenarioOnceWithItsOwnAnswersAndMedia",
                              "correctAnswerPositionIsSpreadAcrossAllFourLetters",
                              "testScenariosWithoutTheirOwnDemoNeverBorrowAnotherOne",
                              "testNewQuestionsMatchTheOwnersContentReferenceVerbatim"})
    rand_ok = tests.get("everyAttemptContainsEachScenarioOnceWithItsOwnAnswersAndMedia")
    # Scenarios whose media are bird's-eye instructional animations (tools/simulation_40/diagram_video.py).
    diagram = {int(x) for x in re.findall(r"scenarioNumber = (\d+),", (KT / "DiagramDemonstrations.kt").read_text(encoding="utf-8"))} \
        if (KT / "DiagramDemonstrations.kt").exists() else set()
    DIAG = "bird's-eye diagram animation (generated, not photorealistic)"

    inventory, matrix = [], []
    for k in range(1, 41):
        sid = f"SIM-{k:03d}"
        s = by_sim.get(sid)
        r = rows[sid]
        appr = review["approvals"].get(sid, {})
        dev = device["scenarios"].get(s["id"]) if s else None
        n = s["scenarioNumber"] if s else None

        # ---- image
        img = {"mediaId": f"{sid}-IMG", "status": "NOT_CREATED", "path": None, "note": ""}
        if s:
            p = IMAGES / f"scenario_{n:02d}.webp"
            if p.exists():
                img.update(path=str(p.relative_to(ROOT)).replace("\\", "/"), sizeBytes=p.stat().st_size,
                           sha256=sha256(p), status="INTEGRATED",
                           note=(f"{DIAG}; " if n in diagram else "") + "in app; not yet reviewed against the question")
                if appr.get("image") == "approved":
                    img.update(status="VERIFIED", note=f"approved by {appr.get('reviewer', '?')} {appr.get('date', '')}")
                elif appr.get("image") == "rejected":
                    img.update(status="FAILED", note=f"rejected: {appr.get('imageReason', '')}")
            else:
                img["note"] = "no scene image for this question yet"
        else:
            img["note"] = f"question not in app ({r['decision']}; owner decision pending)"

        # ---- video
        vid = {"mediaId": f"{sid}-VID", "status": "NOT_CREATED", "path": None, "version": None, "note": ""}
        a = None
        if s:
            p = VIDEOS / f"scenario_{n:02d}.mp4"
            if p.exists():
                a = auto.get(str(n))
                vid.update(path=str(p.relative_to(ROOT)).replace("\\", "/"), sizeBytes=p.stat().st_size,
                           sha256=sha256(p), version=1, status="INTEGRATED",
                           note=(f"{DIAG}; " if n in diagram else "") + "in app; not yet reviewed against the question")
                if a and a["problems"]:
                    vid.update(status="FAILED", note="automated check: " + "; ".join(a["problems"]))
                elif appr.get("video") == "rejected":
                    vid.update(status="FAILED", note=f"rejected: {appr.get('videoReason', '')}")
                elif appr.get("video") == "approved" and dev and dev.get("videoPlayed") is True:
                    vid.update(status="VERIFIED", note=f"approved by {appr.get('reviewer', '?')}; played on device")
                elif dev and dev.get("videoPlayed") is False:
                    vid.update(status="FAILED", note="did not play on device: " + dev.get("note", ""))
            else:
                vid["note"] = "no demonstration video for this question yet (the app shows none, never a substitute)"
        else:
            vid["note"] = f"question not in app ({r['decision']})"
        inventory.append({"simId": sid, "title": r["title"], "decision": r["decision"],
                          "scenarioId": s["id"] if s else None, "scenarioNumber": n, "image": img, "video": vid})

        # ---- verification matrix (PASS / FAIL / PENDING / N/A)
        def cell(v, why=""):
            return {"v": v, "why": why}
        c = {}
        c["1 question present"] = cell("PASS") if s else cell("FAIL", "not added; partial overlap awaiting owner decision")
        c["2 correct answer valid"] = (cell("PENDING", "structure OK (one correct option); instructor review pending")
                                       if s else cell("N/A"))
        c["3 image matches question"] = (cell("FAIL", "no image") if img["status"] == "NOT_CREATED" else
                                         cell("PASS") if img["status"] == "VERIFIED" else
                                         cell("FAIL", img["note"]) if img["status"] == "FAILED" else cell("PENDING", "human review"))
        if vid["status"] == "NOT_CREATED":
            for key in ("4 video shows correct response", "5 visible vehicle movement", "6 realistic 3D",
                        "7 plays in app", "8 wrong answer triggers its video"):
                c[key] = cell("FAIL", "no video") if s else cell("N/A")
        else:
            c["4 video shows correct response"] = cell("PASS") if appr.get("video") == "approved" else cell("PENDING", "human review")
            c["5 visible vehicle movement"] = (cell("FAIL", "; ".join(a["problems"])) if a and a["problems"] else
                                               cell("PASS", "automated motion check") if a else cell("PENDING", "not probed"))
            c["6 realistic 3D"] = (cell("FAIL", "bird's-eye diagram animation (owner chose this style); not realistic 3D")
                                   if n in diagram else
                                   cell("PASS") if appr.get("realistic") == "yes" else cell("PENDING", "human review"))
            if dev is None:
                c["7 plays in app"] = cell("PENDING", "not tested on device")
                c["8 wrong answer triggers its video"] = cell("PENDING", "not tested on device")
            else:
                c["7 plays in app"] = cell("PASS" if dev.get("videoPlayed") else "FAIL", dev.get("note", ""))
                c["8 wrong answer triggers its video"] = cell("PASS" if dev.get("dialogOpened") and dev.get("videoPlayed") else "FAIL",
                                                              dev.get("note", ""))
        c["9 English and Filipino"] = (cell("PASS") if s and n in fil else
                                       cell("FAIL", "Filipino text missing") if s else cell("N/A"))
        c["10 mapping after randomization"] = (cell(rand_ok or "PENDING", "unit test over 500 random attempts")
                                               if s else cell("N/A"))
        matrix.append({"simId": sid, "checks": c})

    (DOCS / "media_inventory.json").write_text(json.dumps(inventory, indent=1), encoding="utf-8")
    write_inventory_md(inventory)
    write_matrix_md(matrix)
    write_gate(inventory, matrix, tests, device)
    st = lambda kind: {x: sum(1 for i in inventory if i[kind]["status"] == x) for x in ("NOT_CREATED", "INTEGRATED", "VERIFIED", "FAILED")}
    print("images", st("image"), "videos", st("video"))


def write_inventory_md(inv):
    L = ["# Media inventory: SIM-001..SIM-040", "",
         "Generated by `tools/simulation_40/media_inventory.py`. Statuses: NOT_CREATED, IN_PRODUCTION, GENERATED, INTEGRATED, VERIFIED, FAILED. "
         "**Only VERIFIED counts as complete.** INTEGRATED means the file exists and is linked in the app, nothing more.", "",
         "| SIM id | Title | In app as | Image | Image status | Video | Video status | Notes |", "|---|---|---|---|---|---|---|---|"]
    for i in inv:
        im, vd = i["image"], i["video"]
        L.append(f"| {i['simId']} | {i['title']} | {i['scenarioId'] or '—'} | {('`' + Path(im['path']).name + '`') if im['path'] else '—'} | "
                 f"**{im['status']}** | {('`' + Path(vd['path']).name + '`') if vd['path'] else '—'} | **{vd['status']}** | "
                 f"{'; '.join(x for x in (im['note'], vd['note']) if x)} |")
    L += ["", "Checksums (SHA-256), sizes and versions are in `media_inventory.json`.", ""]
    (DOCS / "MEDIA_INVENTORY.md").write_text("\n".join(L), encoding="utf-8")


def write_matrix_md(matrix):
    keys = list(matrix[0]["checks"])
    L = ["# Verification matrix: SIM-001..SIM-040", "",
         "Generated by `tools/simulation_40/media_inventory.py`. PASS = evidence recorded; PENDING = needs a person or a device test; "
         "FAIL = known missing or failing; N/A = question not in the app.", "",
         "| SIM id | " + " | ".join(k.split(" ", 1)[0] for k in keys) + " |", "|---|" + "---|" * len(keys)]
    for m in matrix:
        L.append(f"| {m['simId']} | " + " | ".join(m["checks"][k]["v"] for k in keys) + " |")
    L += ["", "Columns: " + "; ".join(keys) + ".", "", "## Reasons for FAIL", ""]
    for m in matrix:
        fails = [f"{k}: {v['why']}" for k, v in m["checks"].items() if v["v"] == "FAIL"]
        if fails:
            L.append(f"- **{m['simId']}**: " + "; ".join(fails))
    (DOCS / "VERIFICATION_MATRIX.md").write_text("\n".join(L) + "\n", encoding="utf-8")


def write_gate(inv, matrix, tests, device):
    present = sum(1 for i in inv if i["scenarioId"])
    img_v = sum(1 for i in inv if i["image"]["status"] == "VERIFIED")
    vid_v = sum(1 for i in inv if i["video"]["status"] == "VERIFIED")
    trig = sum(1 for m in matrix if m["checks"]["8 wrong answer triggers its video"]["v"] == "PASS")
    rand = tests.get("everyAttemptContainsEachScenarioOnceWithItsOwnAnswersAndMedia", "NOT RUN")
    tested = len(device.get("scenarios", {}))
    gate = [
        ("40/40 questions present and preserved", f"{present}/40", present == 40),
        ("40/40 scenario images verified", f"{img_v}/40", img_v == 40),
        ("40/40 corrective videos verified", f"{vid_v}/40", vid_v == 40),
        ("40/40 media mappings correct", f"{present}/40 mapped; unit tests {tests.get('testScenariosWithoutTheirOwnDemoNeverBorrowAnotherOne', 'NOT RUN')}",
         present == 40 and tests.get("testScenariosWithoutTheirOwnDemoNeverBorrowAnotherOne") == "PASS"),
        ("40/40 incorrect-answer playback paths work", f"{trig}/40", trig == 40),
        ("Randomization produces no mismatches", rand, rand == "PASS"),
        ("Offline playback of bundled/cached media", device.get("offline", "NOT TESTED"), device.get("offline") == "PASS"),
        ("No critical crashes in tested workflows", device.get("crashes", "NOT TESTED"), device.get("crashes") == "none"),
        ("No unresolved compilation errors", device.get("build", "see build report"), device.get("build") == "PASS"),
        ("Existing functionality passes regression testing", device.get("regression", "NOT TESTED"), device.get("regression") == "PASS"),
    ]
    ready = all(ok for _, _, ok in gate)
    L = ["# Release-readiness gate: Simulation Module", "",
         f"**Status: {'READY' if ready else 'NOT READY'}**", "",
         "| Requirement | Result | Pass |", "|---|---|---|"]
    L += [f"| {a} | {b} | {'yes' if ok else '**no**'} |" for a, b, ok in gate]
    L += ["", f"Device scenarios tested: {tested}. Details in VERIFICATION_MATRIX.md and MEDIA_INVENTORY.md.", "",
          "## Blocking items by scenario", ""]
    for i, m in zip(inv, matrix):
        reasons = [f"{k} ({v['why']})" if v["why"] else k for k, v in m["checks"].items() if v["v"] in ("FAIL", "PENDING")]
        if i["image"]["status"] != "VERIFIED":
            reasons.insert(0, f"image {i['image']['status']}")
        if i["video"]["status"] != "VERIFIED":
            reasons.insert(1, f"video {i['video']['status']}")
        L.append(f"- **{i['simId']}** {i['title']}: " + "; ".join(reasons))
    (DOCS / "RELEASE_READINESS.md").write_text("\n".join(L) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
