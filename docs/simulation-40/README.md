# 40-question Driver Decision-Making Simulation: status

Last updated 2026-12-15. Every stage below is marked with what was actually done and the evidence for it.

| # | Stage | Status | Evidence |
|---|---|---|---|
| 1 | Audit | done | This file, "Audit findings" |
| 2 | Backup | done | Branch `backup/pre-optimization-2026-12-15`; work is on a branch, `main` untouched. No app data was changed, so no data backup was needed yet. |
| 3 | Duplicate check | done (report) | [DUPLICATE_REPORT.md](DUPLICATE_REPORT.md), [mapping.json](mapping.json) |
| 4 | Question validation | done (desk review); **instructor review pending** | [VALIDATION_REPORT.md](VALIDATION_REPORT.md) |
| 5 | Video storyboard validation | done for the instructions as written; SIM-016/029/036 need a decision | VALIDATION_REPORT.md §5 |
| 6 | Three sample videos (SIM-001, SIM-019, SIM-020) | **not produced**; prompts and checker ready | [VIDEO_SPECS_40.md](VIDEO_SPECS_40.md), `tools/simulation_40/check_samples.py` |
| 7 | User approval | waiting | — |
| 8–15 | Production, per-video validation, integration, DB verification, performance, security, regression, release | not started | Blocked on 6–7 |

## Audit findings

- **Where the questions live.** The 20 simulation questions are hard-coded in
  `app/src/main/java/.../model/ChatScenarios.kt` (`sim_01`..`sim_20`), with Filipino text in `model/SimulationLocalization.kt`.
  They are not in Room or Firestore. Room has no simulation-question table; Firestore has no simulation-question collection.
  "Importing" questions therefore means adding Kotlin records, not database rows, and there is no stored question data to back up or corrupt.
- **User history.** Simulation answers are recorded per attempt and progress is saved at the end of a run (`xpManager.awardQuizCompletion`).
  Existing ids must never be renumbered, because past records refer to them.
- **Videos today.** 40 files in `app/src/main/assets/demonstrations/`: 20 correct demos (`scenario_NN.mp4`, 88.9 MB) and 20 wrong-choice
  demos (`scenario_NN_wrong.mp4`, 94.3 MB). All 1280x720, 30 fps, 14.5 s. They are keyed by scenario number (`SimulationAssetRegistry`),
  not by SIM id. Earlier motion checks found 3.75 s and 4.25 s frozen segments in `scenario_02.mp4` and `scenario_08.mp4`.
- **Mapping.** 14 targets reuse an existing question, 7 partly overlap one, 19 are new. Numbers do not line up (for example SIM-019, the
  tire blowout, is existing `sim_20`), so mapping must be by explicit id, never by position.
- **Size.** The release APK is 184 MB with the current videos. Forty 720p correct-action videos at today's bitrate are about 180 MB on their own;
  at 1080p roughly double that. Bundling all 40 in the APK would pass Google Play's 200 MB base-download limit. Remote delivery
  (Play Asset Delivery or a download-on-demand host with local caching) is required, and that is an owner decision.

## Why the samples are not produced

The three samples must be photorealistic first-person driving footage that matches the reference video. The tools available here
(ffmpeg, Python, image libraries) cannot generate that footage, so no sample was made. Presenting the existing 3D renders,
or anything assembled from stills, as the samples would break the brief.

The kit for when footage exists:
- [VIDEO_SPECS_40.md](VIDEO_SPECS_40.md): ready-to-paste Part A/Part B prompts and a review checklist for the three samples;
  draft prompts for 34 others (built only from the question text); SIM-016, SIM-029 and SIM-036 blocked pending instructor input.
- `tools/simulation_40/check_samples.py <folder>`: checks `SIM-NNN.mp4` (or `_partA`/`_partB`) clips without installing them.
  It rejects low-resolution, wrong-length, frozen or static clips, and any clip that is the same picture as a video the app already ships.
  Tested on 2026-12-15: the reference video passed; a copy of `scenario_20.mp4`, a 6 s clip, a lone part A and an invalid id were rejected.
- `tools/simulation_40/build_manifest.py`: the SIM-001..SIM-040 manifest ([VIDEO_MANIFEST.md](VIDEO_MANIFEST.md)), with checksums.

The tools only check form, not content. Each video still has to be watched and approved individually against its question.

## Decisions needed from the owner

1. **20 vs 40.** Keep all 20 existing questions, link 14 of them to SIM ids, and add the new ones? What happens to the 7 partial overlaps?
2. **Filipino translations** for new or reworded questions: who supplies them?
3. **Legal citations** for new questions, and the unverified citations flagged in existing #13, #16, #19/#20.
4. **Answer-order fix** (VALIDATION_REPORT V-1): approve shuffling options per attempt?
5. **Video source** for the photorealistic footage (e.g. an AI video service or filmed footage).
6. **Video delivery**: Play Asset Delivery, or a remote host plus a cache. Adding a host means new dependencies, storage rules and uploads.
7. **Release test**: install and test a signed release build on the connected phone? Doing that replaces the app installed there.

## Regenerating the reports

```
python -I tools/simulation_40/compare.py
python -I tools/simulation_40/build_manifest.py
python -I tools/simulation_40/generate_specs40.py
```
