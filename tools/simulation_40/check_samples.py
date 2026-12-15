"""Check SIM-NNN video clips (e.g. the three approval samples). Check only: never installs anything.

Put clips in one folder, named SIM-001.mp4 or SIM-001_partA.mp4 + SIM-001_partB.mp4
(.mp4 / .mov / .webm / .mkv). Then, from the repo root:

    python -I tools/simulation_40/check_samples.py <folder>

Uses the same automatic checks as tools/simulation_videos/import_clips.py (decodes cleanly, 16:9,
>= 1280x720, 24-60 fps, 10-25 s, not frozen, scene really moves) and additionally rejects a clip that
is the same picture as any video the app already ships, or as another clip in the batch, so an old
demo cannot be handed in as a new SIM video.

It writes a 1280x720 review copy and a contact sheet to build/simulation-40-review/ and a report to
docs/simulation-40/SAMPLE_CHECK_REPORT.md. The original files are not modified.
Passing means the file is technically sound and moving. It does NOT mean the video is realistic or
shows the correct action: a person must tick that SIM id's checklist in VIDEO_SPECS_40.md.
"""
import datetime
import json
import os
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools" / "simulation_videos"))
import import_clips as ic  # noqa: E402

SPECS = ROOT / "docs" / "simulation-40" / "video_specs_40.json"
WORK = ROOT / "build" / "simulation-40-review"
REPORT = ROOT / "docs" / "simulation-40" / "SAMPLE_CHECK_REPORT.md"


def find_batch(folder):
    groups = {}
    for name in sorted(os.listdir(folder)):
        m = re.fullmatch(r"(SIM-\d{3})(?:_part([AB]))?(\.\w+)", name, re.I)
        if m and m[3].lower() in ic.EXTS:
            groups.setdefault(m[1].upper(), {})[(m[2] or "").upper()] = os.path.join(folder, name)
    batch = {}
    for sid, g in groups.items():
        if "" in g and len(g) == 1:
            batch[sid] = ([g[""]], None)
        elif set(g) == {"A", "B"}:
            batch[sid] = ([g["A"], g["B"]], None)
        else:
            batch[sid] = ([], f"needs either {sid}.mp4 or both _partA and _partB (found: {sorted(g)})")
    return batch


def check(sid, parts, specs, existing, done):
    r = {"simId": sid, "sources": [os.path.basename(p) for p in parts], "errors": []}
    if sid not in specs:
        r["errors"].append(f"{sid} is not one of SIM-001..SIM-040")
        return r
    infos = [ic.probe(p) for p in parts]
    for info in infos:
        name = os.path.basename(info["path"])
        err = ic.decode_errors(info["path"])
        if err:
            r["errors"].append(f"{name}: decode errors: {err.splitlines()[0][:120]}")
        if info["width"] < ic.MIN_W or info["height"] < ic.MIN_H:
            r["errors"].append(f"{name}: {info['width']}x{info['height']} is below {ic.MIN_W}x{ic.MIN_H}")
        if info["height"] and abs(info["width"] / info["height"] - 16 / 9) > 0.03:
            r["errors"].append(f"{name}: not 16:9 ({info['width']}x{info['height']})")
        if not ic.MIN_FPS <= info["fps"] <= ic.MAX_FPS:
            r["errors"].append(f"{name}: {info['fps']} fps (need 24-60)")
    r["sourceResolution"] = ", ".join(f"{i['width']}x{i['height']}" for i in infos)
    if r["errors"]:
        return r
    out = str(WORK / f"{sid}.mp4")
    ok, err = ic.encode(parts, out, keep_audio=all(i["audio"] for i in infos))
    if not ok:
        r["errors"].append(f"encoding failed: {err[:200]}")
        return r
    final = ic.probe(out)
    mo = ic.motion(out)
    r.update(duration=final["duration"], **mo)
    if not ic.MIN_SEC <= final["duration"] <= ic.MAX_SEC:
        r["errors"].append(f"length {final['duration']:.1f}s (need {ic.MIN_SEC:.0f}-{ic.MAX_SEC:.0f}s)")
    if mo["frozen_sec"] > ic.FROZEN_MAX_SEC:
        r["errors"].append(f"frozen: {mo['frozen_sec']:.1f}s of identical frames")
    if mo["scene_change_p75"] < ic.SCENE_CHANGE_MIN:
        r["errors"].append(f"scene barely changes (score {mo['scene_change_p75']:.2f} < {ic.SCENE_CHANGE_MIN})")
    h = ic.frame_hashes(out)
    for name, eh in existing.items():
        if ic.same_video(h, eh):
            r["errors"].append(f"same video as the app's existing {name} (a new SIM video is required)")
    for other, oh in done.items():
        if ic.same_video(h, oh):
            r["errors"].append(f"same video as this batch's {other}")
    done[sid] = h
    sheet = WORK / f"{sid}.jpg"
    ic.contact_sheet(out, str(sheet), f"{sid} {specs[sid]['title']} | correct: {specs[sid]['correctAnswer'][:110]}")
    r["sheet"] = str(sheet.relative_to(ROOT))
    return r


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    folder = sys.argv[1]
    specs = {s["simId"]: s for s in json.loads(SPECS.read_text(encoding="utf-8"))}
    batch = find_batch(folder)
    if not batch:
        sys.exit(f"No clips named SIM-NNN[.ext] or SIM-NNN_partA/_partB[.ext] in {folder}")
    WORK.mkdir(parents=True, exist_ok=True)
    existing = {n: ic.frame_hashes(os.path.join(ic.ASSETS, n))
                for n in sorted(os.listdir(ic.ASSETS)) if n.endswith(".mp4")}
    done, results = {}, []
    for sid in sorted(batch):
        parts, problem = batch[sid]
        results.append({"simId": sid, "sources": [], "errors": [problem]} if problem
                       else check(sid, parts, specs, existing, done))

    L = ["# SIM sample check report", "", f"Run: {datetime.datetime.now():%Y-%m-%d %H:%M} (check only; nothing installed)", "",
         "| SIM id | Result | Source resolution | Length | Frozen | Scene change | Problems |",
         "|---|---|---|---|---|---|---|"]
    for r in results:
        res = "pass (automatic checks)" if not r["errors"] else "**rejected**"
        L.append(f"| {r['simId']} | {res} | {r.get('sourceResolution', '-')} | {r.get('duration', 0):.1f}s | "
                 f"{r.get('frozen_sec', 0):.1f}s | {r.get('scene_change_p75', 0):.2f} | {'; '.join(r['errors']) or '-'} |")
    L += ["", "Automatic checks cannot judge realism, driving correctness or match with the question. "
          "Watch each clip and tick its checklist in `VIDEO_SPECS_40.md` before approving.", ""]
    REPORT.write_text("\n".join(L), encoding="utf-8")
    for r in results:
        print(f"{r['simId']} {'PASS (automatic checks only)' if not r['errors'] else 'REJECTED'}"
              + "".join(f"\n    - {e}" for e in r["errors"]))
    print(f"\nReport: {REPORT.relative_to(ROOT)}   Review copies and sheets: {WORK.relative_to(ROOT)}")
    sys.exit(1 if any(r["errors"] for r in results) else 0)


if __name__ == "__main__":
    main()
