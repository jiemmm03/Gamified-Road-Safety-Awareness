"""Zero-defect release gate for the Simulation demonstration videos (Part 18).

Usage (from the repo root):
  python -I tools/video_release_gate/gate.py            # audit, write manifests and report
  python -I tools/video_release_gate/gate.py --sheets   # also write review contact sheets

What it does, for every active simulation question (ChatScenarios.kt + Sim40Scenarios.kt):
  1. Mapping: the question's stable ID sim_NN maps to demonstrations/scenario_NN.mp4 (and, for the
     questions that have one, scenario_NN_wrong.mp4). Never list order. It reports missing mappings,
     duplicate content, wrong paths, unused files, ID mismatches and references to inactive questions.
  2. File integrity: non-empty file, MP4 container, H.264 video stream, resolution, frame rate,
     duration, audio stream (if present), a full decode with no errors, decoded frame count matching
     the duration (no truncation) and a SHA-256 checksum. Filenames alone never count.
  3. Motion and visual analysis (assists the reviewer, never approves anything): frozen picture,
     dense optical flow per second (how much the scene moves, and whether it expands from the centre
     as it does when the camera car drives forward), flicker and sudden camera jumps.
  4. Status: a video is APPROVED only by a review record whose SHA-256 matches the file on disk
     (docs/video-release/review_records.json). Replacing a file therefore drops it back to
     UNDER REVIEW: an approved video is never silently replaced by an unverified one.
     APPROVED + mapped in the app = INTEGRATED. INTEGRATED + a passing in-app playback record for the
     same SHA-256, online and offline (docs/video-release/playback_results.json) = RELEASE VERIFIED.
  5. Writes docs/video-release/VIDEO_RELEASE_MANIFEST.json, RELEASE_GATE_REPORT.md and the app's
     app/src/main/assets/video_release_manifest.json (the app plays only releasable videos and checks
     each file's SHA-256 before playing it). Exit code 1 if the release gate fails.
"""
import argparse
import datetime
import hashlib
import json
import re
import subprocess
import sys
from pathlib import Path

import cv2
import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools" / "simulation_videos"))
import extract_scenarios  # noqa: E402

MODEL = ROOT / "app/src/main/java/com/example/gamifiedroadsafetyawareness/model"
PACK = ROOT / "demo_videos/src/main/assets"
VIDEO_DIR = PACK / "demonstrations"
DOCS = ROOT / "docs/video-release"
REVIEWS = DOCS / "review_records.json"
PLAYBACK = DOCS / "playback_results.json"
OUT_MANIFEST = DOCS / "VIDEO_RELEASE_MANIFEST.json"
OUT_REPORT = DOCS / "RELEASE_GATE_REPORT.md"
APP_MANIFEST = ROOT / "app/src/main/assets/video_release_manifest.json"
SHEETS = ROOT / "build/video-release-review"

# Questions that have a separate "What Went Wrong" clip (DrivingDemoRepository: scenarios 1..20).
WRONG_CLIP_SCENARIOS = range(1, 21)

STATUSES = ["GENERATED", "UNDER_REVIEW", "REJECTED", "REGENERATION_REQUIRED", "APPROVED", "INTEGRATED", "RELEASE_VERIFIED"]
RELEASABLE = {"APPROVED", "INTEGRATED", "RELEASE_VERIFIED"}

# Delivery format (docs/simulation-videos/README.md).
EXPECT_W, EXPECT_H = 1280, 720
FPS_MIN, FPS_MAX = 23.9, 60.5
DUR_MIN, DUR_MAX = 8.0, 30.0
FROZEN_MAX_SEC = 2.0
ANALYSIS_FPS = 6
AW, AH = 320, 180


def run(cmd, binary=False):
    return subprocess.run(cmd, capture_output=True, text=not binary,
                          **({} if binary else {"encoding": "utf-8", "errors": "replace"}))


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def expected_proper(n):
    return f"demonstrations/scenario_{n:02d}.mp4"


def expected_wrong(n):
    return f"demonstrations/scenario_{n:02d}_wrong.mp4"


# ---------------------------------------------------------------- integrity

def probe(path):
    err = run(["ffmpeg", "-hide_banner", "-i", str(path)]).stderr
    info = {"container": "", "videoCodec": "", "width": 0, "height": 0, "fps": 0.0, "durationSec": 0.0,
            "audio": False, "audioCodec": ""}
    m = re.search(r"Input #0, ([^,]+(?:,[^,]+)*?), from", err)
    info["container"] = m[1] if m else ""
    m = re.search(r"Duration: (\d+):(\d+):([\d.]+)", err)
    if m:
        info["durationSec"] = round(int(m[1]) * 3600 + int(m[2]) * 60 + float(m[3]), 3)
    v = re.search(r"Stream #\S+.*Video: (\w+)(.*)", err)
    if v:
        info["videoCodec"] = v[1]
        wh = re.search(r"(\d{2,5})x(\d{2,5})", v[2])
        fps = re.search(r"([\d.]+) fps", v[2])
        if wh:
            info["width"], info["height"] = int(wh[1]), int(wh[2])
        if fps:
            info["fps"] = float(fps[1])
    a = re.search(r"Stream #\S+.*Audio: (\w+)", err)
    if a:
        info["audio"], info["audioCodec"] = True, a[1]
    return info


def decode_check(path):
    """Full decode of every stream. Returns (error text, decoded video frame count)."""
    r = run(["ffmpeg", "-v", "error", "-stats", "-i", str(path), "-map", "0", "-f", "null", "-"])
    frames = re.findall(r"frame=\s*(\d+)", r.stderr)
    errors = "\n".join(l for l in r.stderr.splitlines() if l.strip() and not l.startswith("frame=")
                       and "frame=" not in l)
    return errors.strip(), int(frames[-1]) if frames else 0


def integrity(path):
    failures, info = [], {}
    size = path.stat().st_size if path.is_file() else 0
    info["sizeBytes"] = size
    if size == 0:
        return ["zero-byte or missing file"], info
    with open(path, "rb") as f:
        head = f.read(12)
    if head[4:8] != b"ftyp":
        failures.append("not an MP4 container (no ftyp box)")
    info.update(probe(path))
    if "mp4" not in info["container"]:
        failures.append(f"container is '{info['container']}', expected mp4")
    if info["videoCodec"] != "h264":
        failures.append(f"video codec '{info['videoCodec'] or 'none'}', expected h264")
    if (info["width"], info["height"]) != (EXPECT_W, EXPECT_H):
        failures.append(f"resolution {info['width']}x{info['height']}, expected {EXPECT_W}x{EXPECT_H}")
    if not FPS_MIN <= info["fps"] <= FPS_MAX:
        failures.append(f"frame rate {info['fps']} outside {FPS_MIN}-{FPS_MAX}")
    if not DUR_MIN <= info["durationSec"] <= DUR_MAX:
        failures.append(f"duration {info['durationSec']} s outside {DUR_MIN}-{DUR_MAX} s")
    errors, frames = decode_check(path)
    info["decodedFrames"] = frames
    if errors:
        failures.append("decode errors: " + errors.splitlines()[0][:160])
    expected = info["durationSec"] * info["fps"]
    if expected and abs(frames - expected) > max(3, 0.03 * expected):
        failures.append(f"decoded {frames} frames, expected about {expected:.0f} (truncated or damaged)")
    info["sha256"] = sha256(path)
    return failures, info


# ---------------------------------------------------------------- motion / visual analysis

def frames_gray(path):
    raw = run(["ffmpeg", "-v", "error", "-i", str(path), "-vf",
               f"fps={ANALYSIS_FPS},scale={AW}:{AH},format=gray", "-f", "rawvideo", "-"], binary=True).stdout
    return np.frombuffer(raw, np.uint8).reshape(-1, AH, AW)


def analyse(path):
    f = frames_gray(path)
    out = {"frozenMaxSec": 0.0, "motionPerSecond": [], "expansionPerSecond": [], "flickerEvents": [],
           "cameraJumps": [], "flags": []}
    if len(f) < 3 * ANALYSIS_FPS:
        out["flags"].append("too few frames to analyse")
        out["frozenMaxSec"] = 99.0
        return out
    # Frozen picture: identical consecutive samples.
    diff = np.abs(np.diff(f.astype(np.int16), axis=0)).mean(axis=(1, 2))
    run_len = best = 0
    for d in diff:
        run_len = run_len + 1 if d < 0.05 else 0
        best = max(best, run_len)
    out["frozenMaxSec"] = round(best / ANALYSIS_FPS, 2)

    ys, xs = np.mgrid[0:AH, 0:AW].astype(np.float32)
    rx, ry = xs - AW / 2, ys - AH * 0.45
    norm = np.sqrt(rx ** 2 + ry ** 2) + 1e-3
    rx, ry = rx / norm, ry / norm
    mag_t, exp_t = [], []
    hists = [cv2.calcHist([x], [0], None, [32], [0, 256]) for x in f]
    means = f.reshape(len(f), -1).mean(axis=1)
    for i in range(1, len(f)):
        flow = cv2.calcOpticalFlowFarneback(f[i - 1], f[i], None, 0.5, 3, 15, 3, 5, 1.2, 0)
        mag_t.append(float(np.median(np.hypot(flow[..., 0], flow[..., 1]))))
        exp_t.append(float((flow[..., 0] * rx + flow[..., 1] * ry).mean()))
        corr = cv2.compareHist(hists[i - 1], hists[i], cv2.HISTCMP_CORREL)
        t = round(i / ANALYSIS_FPS, 2)
        if corr < 0.5:
            out["cameraJumps"].append(t)
        elif abs(means[i] - means[i - 1]) > 25:
            out["flickerEvents"].append(t)
    sec = ANALYSIS_FPS
    out["motionPerSecond"] = [round(float(np.mean(mag_t[i:i + sec])), 2) for i in range(0, len(mag_t), sec)]
    out["expansionPerSecond"] = [round(float(np.mean(exp_t[i:i + sec])), 2) for i in range(0, len(exp_t), sec)]
    still = sum(1 for m in out["motionPerSecond"] if m < 0.05)
    if out["frozenMaxSec"] > FROZEN_MAX_SEC:
        out["flags"].append(f"FROZEN: picture identical for {out['frozenMaxSec']} s")
    if still >= len(out["motionPerSecond"]) * 0.6:
        out["flags"].append(f"LOW_MOTION: almost no scene motion in {still}/{len(out['motionPerSecond'])} seconds")
    if len(out["flickerEvents"]) > 2:
        out["flags"].append(f"FLICKER: {len(out['flickerEvents'])} sudden brightness jumps")
    if len(out["cameraJumps"]) > 3:
        out["flags"].append(f"CAMERA_JUMPS: {len(out['cameraJumps'])} abrupt picture changes")
    return out


def frame_signature(path):
    """Small grayscale thumbnails at 25/50/75 % for duplicate-content detection."""
    f = frames_gray(path)
    if len(f) == 0:
        return None
    picks = [f[min(int(len(f) * p), len(f) - 1)] for p in (0.25, 0.5, 0.75)]
    return np.stack([cv2.resize(x, (32, 18), interpolation=cv2.INTER_AREA) for x in picks]).astype(np.float32)


def contact_sheet(path, out_jpg, title, duration):
    tw, th, cols, rows = 320, 180, 4, 2
    sheet = Image.new("RGB", (tw * cols, th * rows + 22), (20, 20, 20))
    title = title.translate(str.maketrans({"\u2013": "-", "\u2014": "-", "\u2018": "'", "\u2019": "'",
                                            "\u201c": '"', "\u201d": '"'})).encode("ascii", "ignore").decode()
    ImageDraw.Draw(sheet).text((6, 5), title[:180], fill=(255, 255, 255))
    for i in range(cols * rows):
        t = duration * (0.03 + 0.94 * i / (cols * rows - 1))
        raw = run(["ffmpeg", "-v", "error", "-ss", f"{t:.2f}", "-i", str(path), "-frames:v", "1",
                   "-vf", f"scale={tw}:{th},format=rgb24", "-f", "rawvideo", "-"], binary=True).stdout
        if len(raw) == tw * th * 3:
            img = Image.frombytes("RGB", (tw, th), raw)
            ImageDraw.Draw(img).rectangle((0, 0, 44, 14), fill=(0, 0, 0))
            ImageDraw.Draw(img).text((3, 2), f"{t:.1f}s", fill=(255, 255, 0))
            sheet.paste(img, ((i % cols) * tw, 22 + (i // cols) * th))
    sheet.save(out_jpg, quality=85)


# ---------------------------------------------------------------- status

def load_json(path, default):
    return json.loads(path.read_text(encoding="utf-8")) if path.is_file() else default


def decide(entry, reviews, playback):
    """Status from automated failures, a SHA-matched review record and SHA-matched playback results."""
    sha = entry.get("sha256")
    review = next((r for r in reviews if r["asset"] == entry["asset"] and r["sha256"] == sha), None)
    stale = [r for r in reviews if r["asset"] == entry["asset"] and r["sha256"] != sha]
    if stale and not review:
        entry["notes"].append("A review exists for a different file version; the current file is unreviewed.")
    entry["review"] = review
    if entry["failures"]:
        # An automated failure can never be approved; a review may only route it to regeneration.
        if review is not None and review["decision"] == "REGENERATION_REQUIRED":
            return "REGENERATION_REQUIRED"
        return "REJECTED"
    if review is None:
        return "UNDER_REVIEW"
    if review["decision"] in ("REJECTED", "REGENERATION_REQUIRED"):
        return review["decision"]
    if review["decision"] != "APPROVED":
        return "UNDER_REVIEW"
    if not entry["mappedInApp"]:
        return "APPROVED"
    runs = [p for p in playback if p["asset"] == entry["asset"] and p["sha256"] == sha]
    entry["playback"] = runs
    online = any(p["passed"] and not p["offline"] for p in runs)
    offline = any(p["passed"] and p["offline"] for p in runs)
    if online and offline:
        return "RELEASE_VERIFIED"
    return "INTEGRATED"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--sheets", action="store_true", help="write review contact sheets")
    args = ap.parse_args()

    scenarios = extract_scenarios.load(str(MODEL / "ChatScenarios.kt"))
    active = {s["scenarioNumber"]: s for s in scenarios}
    reviews = load_json(REVIEWS, [])
    playback = load_json(PLAYBACK, [])

    mapping_issues = []
    expected = {}  # asset -> (scenario number, kind)
    for n, s in sorted(active.items()):
        if s["id"] != f"sim_{n:02d}":
            mapping_issues.append(f"sim_{n:02d}: question ID is '{s['id']}', expected 'sim_{n:02d}'")
        expected[expected_proper(n)] = (n, "correct-demonstration")
        if n in WRONG_CLIP_SCENARIOS:
            expected[expected_wrong(n)] = (n, "what-went-wrong")

    on_disk = {f"demonstrations/{p.name}" for p in VIDEO_DIR.glob("*.mp4")}
    for asset in sorted(set(expected) - on_disk):
        mapping_issues.append(f"{asset}: mapped for sim_{expected[asset][0]:02d} but the file is missing")
    unused = sorted(on_disk - set(expected))
    for asset in unused:
        m = re.search(r"scenario_(\d+)", asset)
        if m and int(m[1]) not in active:
            mapping_issues.append(f"{asset}: belongs to inactive/unknown question sim_{int(m[1]):02d}")
        else:
            mapping_issues.append(f"{asset}: file is not mapped to any question (unused asset)")

    entries = []
    for asset, (n, kind) in sorted(expected.items()):
        path = PACK / asset
        s = active[n]
        correct = next(o for o in s["options"] if o["isCorrect"])
        entry = {"asset": asset, "questionId": s["id"], "scenarioNumber": n, "simId": s["simId"], "kind": kind,
                 "title": s["title"], "correctAnswer": correct["description"], "failures": [], "notes": [],
                 "mappedInApp": path.is_file()}
        if not path.is_file():
            entry["failures"].append("file missing")
        else:
            fails, info = integrity(path)
            entry["failures"] += fails
            entry.update(info)
            entry["analysis"] = analyse(path)
            if entry["analysis"]["frozenMaxSec"] > FROZEN_MAX_SEC:
                entry["failures"].append(f"frozen picture for {entry['analysis']['frozenMaxSec']} s")
            if args.sheets:
                SHEETS.mkdir(parents=True, exist_ok=True)
                contact_sheet(path, SHEETS / (Path(asset).stem + ".jpg"),
                              f"{s['id']} {kind}: {s['title']}", entry.get("durationSec", 0))
        entries.append(entry)

    # Duplicate content: the same picture under two questions is a wrong association.
    sigs = {e["asset"]: frame_signature(PACK / e["asset"]) for e in entries if not e["failures"] or e.get("sha256")}
    by_sha = {}
    for e in entries:
        if e.get("sha256"):
            by_sha.setdefault(e["sha256"], []).append(e["asset"])
    for sha, assets in by_sha.items():
        if len(assets) > 1:
            for e in entries:
                if e["asset"] in assets:
                    e["failures"].append("byte-identical to " + ", ".join(a for a in assets if a != e["asset"]))
    keys = [k for k, v in sigs.items() if v is not None]
    for i, a in enumerate(keys):
        for b in keys[i + 1:]:
            if np.abs(sigs[a] - sigs[b]).mean() < 4.0:
                for e in entries:
                    if e["asset"] in (a, b):
                        e["failures"].append(f"same picture content as {b if e['asset'] == a else a}")

    for e in entries:
        e["status"] = decide(e, reviews, playback)

    critical = [e for e in entries if e["status"] in ("REJECTED", "REGENERATION_REQUIRED")]
    gate = {
        "activeQuestions": len(active),
        "mappedAssets": len(entries),
        "mappingCoverage": f"{sum(1 for n in active if expected_proper(n) in on_disk)}/{len(active)}",
        "integrityPassed": f"{sum(1 for e in entries if e.get('sha256') and not any(x for x in e['failures'] if 'same picture' not in x and 'byte-identical' not in x))}/{len(entries)}",
        "reviewApproved": f"{sum(1 for e in entries if e['status'] in RELEASABLE)}/{len(entries)}",
        "playbackVerified": f"{sum(1 for e in entries if e['status'] == 'RELEASE_VERIFIED')}/{len(entries)}",
        "mappingIssues": mapping_issues,
        "unresolvedCritical": [f"{e['questionId']} ({e['asset']}): {e['status']}" for e in critical],
    }
    gate["releaseAllowed"] = (not mapping_issues and not critical
                              and all(e["status"] == "RELEASE_VERIFIED" for e in entries))
    blocked = [e for e in entries if e["status"] != "RELEASE_VERIFIED"]
    gate["blockedBy"] = [f"{e['questionId']} {e['kind']} ({e['asset']}): {e['status']}" for e in blocked]

    DOCS.mkdir(parents=True, exist_ok=True)
    generated = datetime.datetime.now().astimezone().isoformat(timespec="seconds")
    OUT_MANIFEST.write_text(json.dumps({"generatedAt": generated, "gate": gate, "videos": entries},
                                       indent=1, ensure_ascii=False), encoding="utf-8")
    APP_MANIFEST.parent.mkdir(parents=True, exist_ok=True)
    APP_MANIFEST.write_text(json.dumps({
        "comment": "GENERATED by tools/video_release_gate/gate.py. Do not edit by hand.",
        "videos": [{"asset": e["asset"], "questionId": e["questionId"], "status": e["status"],
                    "sha256": e.get("sha256", ""), "sizeBytes": e.get("sizeBytes", 0)} for e in entries],
    }, indent=1), encoding="utf-8")
    write_report(gate, entries, generated)

    print(f"active questions {gate['activeQuestions']}, assets {gate['mappedAssets']}, "
          f"integrity {gate['integrityPassed']}, releasable {gate['reviewApproved']}, "
          f"release verified {gate['playbackVerified']}, mapping issues {len(mapping_issues)}, "
          f"critical {len(critical)}")
    print("RELEASE GATE:", "PASS" if gate["releaseAllowed"] else "BLOCKED")
    return 0 if gate["releaseAllowed"] else 1


def write_report(gate, entries, generated):
    L = ["# Simulation video release gate report", "",
         f"Generated {generated} by `tools/video_release_gate/gate.py`. Do not edit by hand.", "",
         f"**Release gate: {'PASS' if gate['releaseAllowed'] else 'BLOCKED'}**", "",
         "| Requirement | Result |", "|---|---|",
         f"| Active simulation questions | {gate['activeQuestions']} |",
         f"| Question-to-video mapping coverage | {gate['mappingCoverage']} |",
         f"| Mapped video files (correct + what-went-wrong) | {gate['mappedAssets']} |",
         f"| File integrity checks passed | {gate['integrityPassed']} |",
         f"| Reviewed and approved (motion, driving safety, visual) | {gate['reviewApproved']} |",
         f"| In-app playback verified online and offline | {gate['playbackVerified']} |",
         f"| Mapping issues | {len(gate['mappingIssues'])} |",
         f"| Unresolved critical defects | {len(gate['unresolvedCritical'])} |", ""]
    if gate["mappingIssues"]:
        L += ["## Mapping issues", ""] + [f"- {x}" for x in gate["mappingIssues"]] + [""]
    if gate["unresolvedCritical"]:
        L += ["## Unresolved critical defects (not shown to learners)", ""] + [f"- {x}" for x in gate["unresolvedCritical"]] + [""]
    regen = [e for e in entries if e.get("review") and e["review"].get("regenerationPrompt")
             and e["status"] in ("REJECTED", "REGENERATION_REQUIRED")]
    if regen:
        L += ["## Regeneration requests (Part H)", "",
              "The question, answer options and explanation stay unchanged. Each video below must be",
              "regenerated from the corrected prompt, run through this gate again and reviewed before",
              "it can be integrated. The current approved state of other videos is not affected.", ""]
        for e in regen:
            L += [f"### {e['questionId']} - `{Path(e['asset']).name}` ({e['kind']})", "",
                  f"- Correct answer: {e['correctAnswer']}",
                  f"- Exact failure: {e['review']['notes']}",
                  f"- Corrected generation prompt: {e['review']['regenerationPrompt']}", ""]
    L += ["## Videos", "",
          "| Question | Kind | File | Status | Integrity | Motion flags | Review |", "|---|---|---|---|---|---|---|"]
    for e in entries:
        a = e.get("analysis", {})
        integ = "; ".join(e["failures"]) if e["failures"] else (
            f"OK {e.get('width')}x{e.get('height')} {e.get('fps')}fps {e.get('durationSec')}s, sha256 {e.get('sha256', '')[:12]}...")
        rv = e.get("review")
        rtext = f"{rv['decision']} - {rv['notes']}" if rv else "not reviewed"
        L.append(f"| {e['questionId']} | {e['kind']} | `{Path(e['asset']).name}` | **{e['status']}** | {integ} | "
                 f"{'; '.join(a.get('flags', [])) or 'none'} | {rtext.replace('|', '/')} |")
    L += ["", "## What the automated checks cannot do", "",
          "Optical flow and frame statistics only assist the reviewer. They cannot tell whether a maneuver is",
          "legal, whether the wheels turn correctly or whether a vehicle's shape changes. Every video is",
          "approved only by a review record (`review_records.json`) tied to the file's SHA-256.", ""]
    OUT_REPORT.write_text("\n".join(L), encoding="utf-8")


if __name__ == "__main__":
    sys.exit(main())
