# Question validation report: SIM-001..SIM-040

Status: **review needed. Nothing here has been approved, and no question text has been changed.**
This is a desk review by the developer tooling, not a legal opinion. Every legal point below needs confirmation by a qualified
Philippine driving instructor (and the LTO driver's manual) before release.

## 1. Structural checks (automated, `tools/simulation_40/compare.py`)

| Check | Result |
|---|---|
| 40 questions, ids SIM-001..SIM-040 in order | pass |
| Each has situation, question, 4 options (A–D), one correct letter, explanation, video instruction | pass (40/40) |
| Correct-answer letter distribution | **A: 2, B: 16, C: 22, D: 0** |
| Correct option is the longest of the four | **40 / 40** |

**Finding V-1: answer pattern can be guessed.** The correct answer is never D and is always the longest, most qualified
option. A learner can score well without reading the scenario. The existing 20 app questions have the same pattern.
*Proposed fix (needs approval):* shuffle option order per attempt (store answers by option id, not letter), and revise
some distractors to similar length. Proposed correction only; not applied.

## 2. Answer key and explanation review

Each correct option was compared with its explanation and with the safe-driving principle it teaches. No answer key was found
to teach an unsafe action. Items needing an expert decision:

| Id | Topic | Issue | Proposed action | Approval |
|---|---|---|---|---|
| SIM-002 | Amber light | Key ("stop smoothly if safe") matches existing #2. The exact legal duty at amber should be cited from the LTO manual. | Instructor confirms citation. | pending |
| SIM-001 | Pedestrian right of way | Key is sound. The existing app cites "R.A. 4136, Sec. 42(c)" for this; section number not verified here. | Verify section text before reusing the citation. | pending |
| SIM-007 | Emergency vehicle | Target says "move toward the right **or another appropriate position**". Existing #18 cites R.A. 4136 Sec. 49 as requiring a position close to the right edge. The two wordings should agree. | Instructor picks one wording. | pending |
| SIM-008 | Overtaking | "Double solid center lines" is treated as no-overtaking. Existing #9 cites DPWH pavement markings. | Confirm marking meaning against the DPWH/LTO standard. | pending |
| SIM-009 | School zone | Target avoids a number ("follow posted speed restrictions"). **Existing #3 states a 20 km/h maximum under R.A. 4136 Sec. 35(b)** in its correct option and legal note. | Confirm whether that figure is correct and applies to all vehicle classes; if unsure, use the target's numberless wording. Do not add any other speed figure. | pending |
| SIM-015 | No right turn on red | Key is consistent with the posted sign. Whether right-on-red is otherwise permitted is not asserted; keep it that way. | None beyond instructor check. | pending |
| SIM-016 | Skid (rear slide) | Explanation correctly says technique depends on vehicle type. The video must not show a specific counter-steer the instructor has not approved. | Instructor defines the exact demonstrated input. | pending |
| SIM-019 | Tire blowout | Key matches existing #20. Existing #20's legal note claims hard braking "causes immediate rollover or spin": overstated, and cites "LTO Emergency Vehicle Handling Standards", a document name not verified. | Rewrite the existing note without the absolute claim; replace or remove the unverified citation. | pending |
| SIM-021 | Flood | Key ("do not enter if depth/current uncertain") is conservative and sound. | Instructor check only. | pending |
| SIM-022 | Railway crossing | Key is sound. | Instructor check only. | pending |
| SIM-023 | Roundabout | Target avoids stating who yields ("yield as required"). **Existing #13 cites "LTO Rotonda Traffic Rules"**, a document name not verified. | Confirm the actual rule and its source; otherwise keep the target's hedged wording. | pending |
| SIM-029 | Hill start | Correct technique differs for manual vs automatic. The target requires the video to match the transmission shown. | Pick one transmission for the video and state it in the question. | pending |
| SIM-030 | Long descent | Key sound ("lower gear, engine braking, never coast in neutral"). Existing #16 (brake failure) cites "LTO Defensive Driving & Emergency Vehicle Control Protocol", a document name not verified. | Verify or remove that citation. | pending |
| SIM-036 | Slope parking | Correct wheel direction depends on uphill/downhill and curb. The question says "appropriately", but a video must show one concrete case. | Instructor defines the case shown (e.g. which slope, curb or no curb). | pending |

## 3. Local relevance (Dagami, Leyte)

| Id | Note |
|---|---|
| SIM-024 | Acceleration lanes onto a high-speed national highway are uncommon locally. Keep it if the module teaches general driving; the video may need a non-local setting. |
| SIM-037 | There is no expressway toll plaza in Leyte. Same decision as SIM-024. |
| SIM-038 | Ferry ramps are relevant (Leyte has RoRo ports). |

## 4. Overlap between targets (possible duplicates)

| Pair | Score | Assessment |
|---|---|---|
| SIM-020 ↔ SIM-040 | 0.36 | **Substantial overlap**: both are a busy unsignalized intersection with a jeepney, a motorcycle and a pedestrian, same correct principle. SIM-020 adds dusk and heavy rain. Consider differentiating SIM-040 (e.g. a different hazard set) or merging. |
| SIM-004 ↔ SIM-025 | — | Both are the lead vehicle braking suddenly; SIM-025 is the jeepney case and matches existing #8. Keep both only if SIM-004 is shown as a non-jeepney vehicle. |
| SIM-001 ↔ SIM-022 | 0.37 | False positive (shared words "stop before the crossing"). Different topics. |
| SIM-011 ↔ SIM-031 | 0.29 | Related (intersection judgment) but different decisions (speeding cross traffic vs. unprotected left turn). Keep both. |
| SIM-026 ↔ SIM-028 | 0.29 | Related (narrow road/bridge, oncoming vehicle) but different decisions. Keep both. |
| SIM-004 ↔ SIM-018 | 0.27 | Different hazards (braking vehicle vs pedestrian). Keep both. |

## 5. Video instruction vs question

All 40 video instructions describe the same scenario and the same correct action as their question. Items that need a decision
before a video can be produced are SIM-016, SIM-029 and SIM-036 (see section 2): their instruction leaves the exact driver
input open, and a video cannot.

## 6. Content not in the targets that the app needs

- **Filipino text.** The app is bilingual (`SimulationLocalization.kt`). The 19 new targets and any reworded reused ones have
  English only. Translations must be supplied or approved by the owner; they will not be machine-invented.
- **Legal reference per question.** The app shows a legal citation for each question. The targets do not include one. New
  questions need a verified citation, or the field must be allowed to be empty.
- **Difficulty, weather, hazards list, time limit.** The `SimulationScenario` model requires these. They can be derived from the
  situation text, but the derivation should be reviewed.
