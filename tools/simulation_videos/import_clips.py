"""Validate, join, encode and install the Simulation demonstration videos.

Put the clips you generated (see docs/simulation-videos/VIDEO_SPECS.md) in one folder, named either
    scenario_07.mp4                                   one finished clip, or
    scenario_07_partA.mp4 + scenario_07_partB.mp4     the two ~8 s parts (joined A then B)
(.mp4 / .mov / .webm / .mkv accepted). Then, from the repo root:

    python -I tools/simulation_videos/import_clips.py <folder>             check + encode only (dry run)
    python -I tools/simulation_videos/import_clips.py <folder> --install   also replace the app assets

Automatic checks (a clip failing any of them is never installed):
  - decodes with no errors; 16:9; at least 1280x720; 23.9-60 fps; joined length 10-25 s
  - not frozen: no run of identical frames longer than 2 s, and the scene really changes over time
    (catches a frozen background where only wipers or an overlay move)
  - not a duplicate of another scenario's video (installed or in the same batch)
Encoding: H.264 High, 1280x720, 30 fps, faststart; audio kept as AAC only if every part has audio.

What it can NOT judge: realism, whether the driving is correct, whether it matches the question.
A person must tick the checklist for that question in VIDEO_SPECS.md, using the contact sheet this
tool writes to build/simulation-video-review/scenario_NN.jpg.
"""
import argparse
import datetime
import json
import os
import re
import shutil
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, "..", ".."))
ASSETS = os.path.join(ROOT, "demo_videos", "src", "main", "assets", "demonstrations")  # asset pack
SPECS = os.path.join(ROOT, "docs", "simulation-videos", "video_specs.json")
WORK = os.path.join(ROOT, "build", "simulation-video-review")
REPORT = os.path.join(ROOT, "docs", "simulation-videos", "IMPORT_REPORT.md")

MIN_W, MIN_H = 1280, 720
MIN_FPS, MAX_FPS = 23.9, 60.5
MIN_SEC, MAX_SEC = 10.0, 25.0
FROZEN_MAX_SEC = 2.0          # longest allowed run of identical frames
SCENE_CHANGE_MIN = 3.0        # 75th percentile of 2-second scene change (frozen scene + moving wiper ~2.3; real driving 3.6-12)
DUPLICATE_HAMMING = 6         # per-frame 64-bit hash distance treated as "same picture"
EXTS = (".mp4", ".mov", ".webm", ".mkv")


def run(cmd):
    return subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")


def probe(path):
    err = run(["ffmpeg", "-hide_banner", "-i", path]).stderr
    info = {"path": path}
    m = re.search(r"Duration: (\d+):(\d+):([\d.]+)", err)
    info["duration"] = int(m[1]) * 3600 + int(m[2]) * 60 + float(m[3]) if m else 0.0
    v = re.search(r"Stream #\S+.*Video: (.*)", err)
    if v:
        wh = re.search(r"(\d{2,5})x(\d{2,5})", v[1])
        fps = re.search(r"([\d.]+) fps", v[1])
        info["width"], info["height"] = (int(wh[1]), int(wh[2])) if wh else (0, 0)
        info["fps"] = float(fps[1]) if fps else 0.0
    else:
        info["width"] = info["height"] = 0
        info["fps"] = 0.0
    info["audio"] = bool(re.search(r"Stream #\S+.*Audio:", err))
    return info


def decode_errors(path):
    return run(["ffmpeg", "-v", "error", "-i", path, "-f", "null", "-"]).stderr.strip()


def gray_frames(path, fps=4, w=160, h=90):
    out = subprocess.run(["ffmpeg", "-v", "error", "-i", path, "-vf", f"fps={fps},scale={w}:{h},format=gray",
                          "-f", "rawvideo", "-"], capture_output=True).stdout
    return np.frombuffer(out, np.uint8).reshape(-1, h, w).astype(np.float32)


def motion(path, fps=4):
    f = gray_frames(path, fps)
    if len(f) < 3 * fps:
        return {"frozen_sec": 99.0, "scene_change_p75": 0.0}
    act = np.abs(np.diff(f, axis=0)).mean(axis=(1, 2))
    run_len = best = 0
    for a in act:
        run_len = run_len + 1 if a < 0.05 else 0
        best = max(best, run_len)
    h, w = f.shape[1:]
    blur = f.reshape(len(f), h // 10, 10, w // 10, 10).mean(axis=(2, 4))
    change = np.abs(blur[2 * fps:] - blur[:-2 * fps]).mean(axis=(1, 2))
    return {"frozen_sec": best / fps, "scene_change_p75": float(np.percentile(change, 75))}


def frame_hashes(path):
    """64-bit difference hashes of the windshield view at 20%, 50% and 80% of the clip.

    Only the road seen through the windshield is hashed: every clip shares the same kind of
    cockpit (dashboard, wheel, hands), which would otherwise make different videos look alike."""
    f = gray_frames(path, fps=2, w=144, h=80)
    if len(f) == 0:
        return []
    f = f[:, int(80 * 0.05):int(80 * 0.55), int(144 * 0.25):int(144 * 0.90)]
    hashes = []
    for pos in (0.2, 0.5, 0.8):
        img = Image.fromarray(f[min(int(len(f) * pos), len(f) - 1)].astype(np.uint8)).resize((9, 8))
        a = np.asarray(img, dtype=np.int16)
        hashes.append(int("".join("1" if b else "0" for b in (a[:, 1:] > a[:, :-1]).flatten()), 2))
    return hashes


def same_video(h1, h2):
    return len(h1) == len(h2) == 3 and all(bin(a ^ b).count("1") <= DUPLICATE_HAMMING for a, b in zip(h1, h2))


def encode(parts, out_path, keep_audio):
    """Join parts in order and encode to the app's delivery format."""
    cmd = ["ffmpeg", "-hide_banner", "-v", "error", "-y"]
    for p in parts:
        cmd += ["-i", p]
    chains, labels = [], ""
    for i in range(len(parts)):
        chains.append(f"[{i}:v]scale=1280:720:force_original_aspect_ratio=decrease,pad=1280:720:(ow-iw)/2:(oh-ih)/2,"
                      f"setsar=1,fps=30,format=yuv420p[v{i}]")
        labels += f"[v{i}]" + (f"[{i}:a]" if keep_audio else "")
    if keep_audio:
        chains.append(f"{labels}concat=n={len(parts)}:v=1:a=1[v][a]")
        maps = ["-map", "[v]", "-map", "[a]", "-c:a", "aac", "-b:a", "96k", "-ac", "2", "-ar", "48000"]
    else:
        chains.append(f"{labels}concat=n={len(parts)}:v=1:a=0[v]")
        maps = ["-map", "[v]", "-an"]
    cmd += ["-filter_complex", ";".join(chains)] + maps + [
        "-c:v", "libx264", "-preset", "slow", "-crf", "20", "-maxrate", "4M", "-bufsize", "8M",
        "-profile:v", "high", "-level", "4.0", "-movflags", "+faststart", out_path]
    r = run(cmd)
    return r.returncode == 0 and os.path.isfile(out_path), r.stderr.strip()


def contact_sheet(path, out_jpg, title):
    info = probe(path)
    tiles = []
    for pos in (0.05, 0.3, 0.5, 0.7, 0.95):
        t = max(0.0, info["duration"] * pos)
        raw = subprocess.run(["ffmpeg", "-v", "error", "-ss", f"{t:.2f}", "-i", path, "-frames:v", "1",
                              "-vf", "scale=384:216,format=rgb24", "-f", "rawvideo", "-"], capture_output=True).stdout
        if len(raw) == 384 * 216 * 3:
            img = Image.frombytes("RGB", (384, 216), raw)
            ImageDraw.Draw(img).text((6, 4), f"{t:.1f}s", fill=(255, 255, 0))
            tiles.append(img)
    sheet = Image.new("RGB", (384 * 5, 216 + 24), (20, 20, 20))
    # PIL's built-in font is ASCII-only: map typographic dashes/quotes, drop anything else.
    title = title.translate(str.maketrans({"\u2013": "-", "\u2014": "-", "\u2018": "'", "\u2019": "'",
                                            "\u201c": '"', "\u201d": '"'}))
    title = title.encode("ascii", "ignore").decode()
    ImageDraw.Draw(sheet).text((8, 5), title, fill=(255, 255, 255))
    for i, img in enumerate(tiles):
        sheet.paste(img, (384 * i, 24))
    sheet.save(out_jpg, quality=88)


def find_batch(folder):
    groups = {}
    for name in sorted(os.listdir(folder)):
        m = re.fullmatch(r"scenario_(\d{2})(?:_part([AB]))?(\.\w+)", name, re.I)
        if m and m[3].lower() in EXTS:
            groups.setdefault(int(m[1]), {})[(m[2] or "").upper()] = os.path.join(folder, name)
    batch = {}
    for n, g in groups.items():
        if "" in g and len(g) == 1:
            batch[n] = ([g[""]], None)
        elif set(g) == {"A", "B"}:
            batch[n] = ([g["A"], g["B"]], None)
        else:
            batch[n] = ([], f"needs either scenario_{n:02d}.mp4 or both _partA and _partB (found: {sorted(g)})")
    return batch


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("folder")
    ap.add_argument("--install", action="store_true", help="replace app assets for clips that pass")
    args = ap.parse_args()

    specs = {s["scenarioNumber"]: s for s in json.load(open(SPECS, encoding="utf-8"))}
    os.makedirs(WORK, exist_ok=True)
    batch = find_batch(args.folder)
    if not batch:
        sys.exit(f"No clips named scenario_NN[.ext] or scenario_NN_partA/_partB[.ext] in {args.folder}")

    # Hashes of videos already in the app, so a clip can't be installed for the wrong question
    # or reuse another question's video.
    existing = {}
    for name in sorted(os.listdir(ASSETS)):
        m = re.fullmatch(r"scenario_(\d{2})(_wrong)?\.mp4", name)
        if m:
            existing[name] = (int(m[1]), frame_hashes(os.path.join(ASSETS, name)))

    results, encoded_hashes = [], {}
    for n in sorted(batch):
        parts, problem = batch[n]
        r = {"n": n, "sources": [os.path.basename(p) for p in parts], "errors": [], "installed": False}
        results.append(r)
        if n not in specs:
            r["errors"].append(f"no simulation question {n:02d}")
            continue
        if problem:
            r["errors"].append(problem)
            continue
        infos = [probe(p) for p in parts]
        for info in infos:
            name = os.path.basename(info["path"])
            err = decode_errors(info["path"])
            if err:
                r["errors"].append(f"{name}: decode errors: {err.splitlines()[0][:120]}")
            if info["width"] < MIN_W or info["height"] < MIN_H:
                r["errors"].append(f"{name}: {info['width']}x{info['height']} is below {MIN_W}x{MIN_H}")
            if info["height"] and abs(info["width"] / info["height"] - 16 / 9) > 0.03:
                r["errors"].append(f"{name}: not 16:9 ({info['width']}x{info['height']})")
            if not MIN_FPS <= info["fps"] <= MAX_FPS:
                r["errors"].append(f"{name}: {info['fps']} fps (need 24-60)")
        if r["errors"]:
            continue
        out = os.path.join(WORK, f"scenario_{n:02d}.mp4")
        ok, err = encode(parts, out, keep_audio=all(i["audio"] for i in infos))
        if not ok:
            r["errors"].append(f"encoding failed: {err[:200]}")
            continue
        final = probe(out)
        mo = motion(out)
        r.update(duration=final["duration"], audio=final["audio"], size_mb=os.path.getsize(out) / 1048576, **mo)
        if not MIN_SEC <= final["duration"] <= MAX_SEC:
            r["errors"].append(f"length {final['duration']:.1f}s (need {MIN_SEC:.0f}-{MAX_SEC:.0f}s)")
        if mo["frozen_sec"] > FROZEN_MAX_SEC:
            r["errors"].append(f"frozen: {mo['frozen_sec']:.1f}s of identical frames")
        if mo["scene_change_p75"] < SCENE_CHANGE_MIN:
            r["errors"].append(f"scene barely changes (score {mo['scene_change_p75']:.2f} < {SCENE_CHANGE_MIN}); "
                               "car/background probably not moving")
        h = frame_hashes(out)
        for name, (other_n, oh) in existing.items():
            if other_n != n and same_video(h, oh):
                r["errors"].append(f"same video as the app's {name} (question {other_n:02d})")
        for other_n, oh in encoded_hashes.items():
            if same_video(h, oh):
                r["errors"].append(f"same video as this batch's scenario_{other_n:02d}")
        encoded_hashes[n] = h
        sheet = os.path.join(WORK, f"scenario_{n:02d}.jpg")
        contact_sheet(out, sheet, f"Q{n:02d} {specs[n]['title']}  |  correct: {specs[n]['correctAnswer'][:110]}")
        r["sheet"] = os.path.relpath(sheet, ROOT)
        if not r["errors"] and args.install:
            shutil.copyfile(out, os.path.join(ASSETS, f"scenario_{n:02d}.mp4"))
            r["installed"] = True

    write_report(results, args.install)
    for r in results:
        status = "INSTALLED" if r["installed"] else ("PASS (dry run)" if not r["errors"] else "REJECTED")
        print(f"Q{r['n']:02d} {status}" + "".join(f"\n    - {e}" for e in r["errors"]))
    print(f"\nReport: {os.path.relpath(REPORT, ROOT)}   Review sheets: {os.path.relpath(WORK, ROOT)}")
    print("Automatic checks cannot judge realism or driving correctness: tick each question's checklist "
          "in docs/simulation-videos/VIDEO_SPECS.md before shipping.")
    sys.exit(1 if any(r["errors"] for r in results) else 0)


def write_report(results, installed_mode):
    L = ["# Simulation video import report\n",
         f"Run: {datetime.datetime.now():%Y-%m-%d %H:%M} ({'install' if installed_mode else 'dry run'})\n",
         "| Q | Result | Length | Audio | Size | Frozen | Scene change | Problems |",
         "|---|---|---|---|---|---|---|---|"]
    for r in results:
        res = "installed" if r["installed"] else ("pass" if not r["errors"] else "**rejected**")
        L.append(f"| {r['n']:02d} | {res} | {r.get('duration', 0):.1f}s | {'yes' if r.get('audio') else 'no'} | "
                 f"{r.get('size_mb', 0):.1f} MB | {r.get('frozen_sec', 0):.1f}s | {r.get('scene_change_p75', 0):.2f} | "
                 f"{'; '.join(r['errors']) or '-'} |")
    L.append("\nPassing these checks only means the file is technically sound and genuinely moving. "
             "Each question still needs a person to tick its checklist in `VIDEO_SPECS.md` "
             "(realism, correct procedure, matches the question).")
    open(REPORT, "w", encoding="utf-8").write("\n".join(L) + "\n")


if __name__ == "__main__":
    main()
