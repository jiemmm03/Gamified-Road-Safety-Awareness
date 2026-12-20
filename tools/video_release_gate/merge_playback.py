"""Merge playback_results_<online|offline>.json pulled from a device into docs/video-release/playback_results.json.

Usage: python -I tools/video_release_gate/merge_playback.py <pulled.json> [<pulled.json> ...]

Pull the files first, e.g.
  adb pull /sdcard/Android/data/com.example.gamifiedroadsafetyawareness/files/playback_results_online.json
Only "play" checks of released videos are kept (blocked-video fallback checks are reported, not merged).
Every record keeps the device, whether it was an emulator, and the measured network state.
"""
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "docs/video-release/playback_results.json"


def main(paths):
    merged = json.loads(OUT.read_text(encoding="utf-8")) if OUT.is_file() else []
    for p in paths:
        run = json.loads(Path(p).read_text(encoding="utf-8"))
        offline = bool(run["offline"])
        # One record per (asset, sha, offline, device): a new run replaces the old one.
        for r in run["results"]:
            if r.get("check", "").startswith("blocked"):
                print(("OK  " if r["passed"] else "FAIL") + f" fallback {r['asset']} ({r['status']})")
                continue
            rec = {"asset": r["asset"], "sha256": r["sha256"], "passed": bool(r["passed"]), "offline": offline,
                   "device": run["device"], "isEmulator": bool(run["isEmulator"]),
                   "details": {k: v for k, v in r.items() if k not in ("asset", "sha256", "passed", "offline", "status", "check")}}
            merged = [m for m in merged if not (m["asset"] == rec["asset"] and m["sha256"] == rec["sha256"]
                                                and m["offline"] == offline and m["device"] == rec["device"])]
            merged.append(rec)
            print(("OK  " if rec["passed"] else "FAIL") + f" {'offline' if offline else 'online '} {r['asset']}"
                  + ("" if rec["passed"] else f": {r.get('error')}"))
    merged.sort(key=lambda m: (m["asset"], m["offline"]))
    OUT.write_text(json.dumps(merged, indent=1) + "\n", encoding="utf-8")
    print(f"{len(merged)} playback records in {OUT.relative_to(ROOT)}")


if __name__ == "__main__":
    main(sys.argv[1:])
