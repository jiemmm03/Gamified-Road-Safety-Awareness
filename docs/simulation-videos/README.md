# Simulation demonstration videos

When a learner answers a simulation question incorrectly, the app opens the correct-driving
demonstration for that exact question and plays it automatically. Each question has one video:
`demo_videos/src/main/assets/demonstrations/scenario_NN.mp4` (Play Asset Delivery pack) (NN = question number, 01-20).

## Producing a video

1. Open [VIDEO_SPECS.md](VIDEO_SPECS.md) and find the question. It lists the question, its hazards,
   the correct answer, and two prompts written in the style of the reference footage
   (first-person, left-hand-drive car, right-hand traffic, real dashboard and hands, Philippine streets).
2. Generate **Part A** (~8 s: situation and hazard) with a video generator such as Veo, Sora, Runway or Kling.
3. Generate **Part B** (~8 s: correct action and safe outcome) *from Part A's last frame*
   (image-to-video / extend), so the two parts form one continuous shot.
4. Save them as `scenario_NN_partA.mp4` and `scenario_NN_partB.mp4` in one folder
   (or a single finished clip as `scenario_NN.mp4`).

## Checking and installing

From the repo root:

```text
python -I tools/simulation_videos/import_clips.py <folder>             # check + encode only
python -I tools/simulation_videos/import_clips.py <folder> --install   # also replace the app's video
```

The tool rejects clips that don't decode, aren't 16:9, are below 1280x720, aren't 24-60 fps, are not
10-25 s long once joined, contain more than 2 s of identical frames, show a scene that barely changes
(a frozen background with only wipers moving), or duplicate another question's video. It writes
`IMPORT_REPORT.md` here and a 5-frame contact sheet per clip to `build/simulation-video-review/`.

**It cannot judge realism or whether the driving is correct.** Before shipping, a person watches each
clip and ticks that question's checklist in `VIDEO_SPECS.md`.

## After changing a question

If a question in `ChatScenarios.kt` changes, regenerate the specs so the prompts match:

```text
python -I tools/simulation_videos/generate_specs.py
```

The shot notes (what the camera car visibly does) live in `generate_specs.py` (`SHOTS`); update the
matching entry if the correct answer changes.

## Notes

- Delivery format is 1280x720 at 30 fps. 1080p for all 20 videos would push the app bundle past
  Google Play's 200 MB base-download limit.
- Installed apps cache extracted videos per installed build, so a new build never plays a stale video.
- The "What Went Wrong" videos (`scenario_NN_wrong.mp4`) are separate and are not covered here.
