# Simulation video release gate report

Generated 2026-12-20T13:34:17+08:00 by `tools/video_release_gate/gate.py`. Do not edit by hand.

**Release gate: BLOCKED**

| Requirement | Result |
|---|---|
| Active simulation questions | 43 |
| Question-to-video mapping coverage | 43/43 |
| Mapped video files (correct + what-went-wrong) | 63 |
| File integrity checks passed | 61/63 |
| Reviewed and approved (motion, driving safety, visual) | 49/63 |
| In-app playback verified online and offline | 49/63 |
| Mapping issues | 0 |
| Unresolved critical defects | 14 |

## Unresolved critical defects (not shown to learners)

- sim_01 (demonstrations/scenario_01_wrong.mp4): REGENERATION_REQUIRED
- sim_02 (demonstrations/scenario_02.mp4): REGENERATION_REQUIRED
- sim_05 (demonstrations/scenario_05.mp4): REGENERATION_REQUIRED
- sim_06 (demonstrations/scenario_06_wrong.mp4): REGENERATION_REQUIRED
- sim_08 (demonstrations/scenario_08.mp4): REGENERATION_REQUIRED
- sim_08 (demonstrations/scenario_08_wrong.mp4): REGENERATION_REQUIRED
- sim_09 (demonstrations/scenario_09_wrong.mp4): REGENERATION_REQUIRED
- sim_10 (demonstrations/scenario_10.mp4): REGENERATION_REQUIRED
- sim_10 (demonstrations/scenario_10_wrong.mp4): REGENERATION_REQUIRED
- sim_13 (demonstrations/scenario_13.mp4): REGENERATION_REQUIRED
- sim_14 (demonstrations/scenario_14_wrong.mp4): REGENERATION_REQUIRED
- sim_18 (demonstrations/scenario_18_wrong.mp4): REGENERATION_REQUIRED
- sim_19 (demonstrations/scenario_19_wrong.mp4): REGENERATION_REQUIRED
- sim_40 (demonstrations/scenario_40.mp4): REGENERATION_REQUIRED

## Regeneration requests (Part H)

The question, answer options and explanation stay unchanged. Each video below must be
regenerated from the corrected prompt, run through this gate again and reviewed before
it can be integrated. The current approved state of other videos is not affected.

### sim_01 - `scenario_01_wrong.mp4` (what-went-wrong)

- Correct answer: Decelerate smoothly, come to a complete stop before the crosswalk line, and wait until the pedestrian fully crosses.
- Exact failure: The pedestrian in the crosswalk directly ahead and the tricycle vanish between 4.3 and 4.7 s; the car appears to drive through the person.
- Corrected generation prompt: Re-render the unsafe choice: the car keeps 30 km/h toward the crosswalk while the elderly vendor is crossing; it brakes hard too late and stops with the pedestrian startled and stepping back, both remaining visible throughout. No person vanishes and no vehicle passes through anyone.

### sim_02 - `scenario_02.mp4` (correct-demonstration)

- Correct answer: Apply gradual, controlled braking to come to a complete stop behind the white stop line.
- Exact failure: Driving is correct (controlled stop behind the stop line on amber), but the picture freezes for 3.8 s at the end (automated FROZEN failure, LOW_MOTION). A frozen frame reads as a playback fault.
- Corrected generation prompt: Re-render the same FPV scene: approach at 40 km/h, light turns amber 35 m out, gradual braking to a full stop behind the white stop line, then HOLD the stop with continuous live motion (cross traffic moving, light cycling to red, wipers/ambient motion) until the end. No frozen or duplicated frames; every frame must differ from the previous one.

### sim_05 - `scenario_05.mp4` (correct-demonstration)

- Correct answer: Signal 30 meters early, check mirrors and blind spot, yield to the straight-going cyclist and motorcycle, then execute the right turn.
- Exact failure: Correct sequence, but during the right turn (10-14 s) the background panorama breaks: hard seams, an empty sky strip, and road geometry collapsing into a green band. Major visual defect.
- Corrected generation prompt: Re-render the right turn with a continuous 3D road model (no flat background plates): signal 30 m early, mirror and blind-spot check, wait while the cyclist and the underbone motorcycle go straight past on the right, then turn right into the side street with the road surface, kerbs and sky continuous through the whole turn.

### sim_06 - `scenario_06_wrong.mp4` (what-went-wrong)

- Correct answer: Maintain steady speed, increase your following distance ahead, signal right, and safely pull slightly to the shoulder when clear so the van can pass.
- Exact failure: The brake-check is shown only on the speedometer; the tailgating van is never visible, so the consequence of the unsafe choice is not shown.
- Corrected generation prompt: Re-render: the van is visible in the rear-view mirror less than one car length behind, flashing its lights; our car brake-checks; the van brakes hard and swerves in the mirror (near rear-end). Keep the van visible in the mirror for the whole clip.

### sim_08 - `scenario_08.mp4` (correct-demonstration)

- Correct answer: Apply firm, progressive threshold braking (or steady ABS pressure), check mirrors, and come to a controlled stop behind the jeepney.
- Exact failure: Correct controlled stop behind the jeepney, but from about 8.2 s the whole scene freezes (automated FROZEN failure 4.3 s): a pedestrian is stopped mid-step for about 6 s.
- Corrected generation prompt: Re-render: jeepney 25 m ahead swerves to the kerb and stops without lights; firm progressive braking, mirror check, controlled stop behind it with a safe gap; the passenger boards and the jeepney moves off while our car remains stopped, all with continuous motion to the end. No frozen frames.

### sim_08 - `scenario_08_wrong.mp4` (what-went-wrong)

- Correct answer: Apply firm, progressive threshold braking (or steady ABS pressure), check mirrors, and come to a controlled stop behind the jeepney.
- Exact failure: Swerves into the oncoming lane; the SUV fills the windshield, then the jeepney and SUV both vanish.
- Corrected generation prompt: Re-render: late reaction behind the stopping jeepney, our car swerves left toward the oncoming lane, an oncoming SUV brakes and sounds its horn, our car swerves back and stops close behind the jeepney. All vehicles remain visible and solid; no overlap with our car.

### sim_09 - `scenario_09_wrong.mp4` (what-went-wrong)

- Correct answer: Hold your position behind the truck, remain in your lane, and wait until the road clears past the solid yellow zone.
- Exact failure: After the near head-on the SUV vanishes and the already-overtaken truck reappears ahead (10-12 s). Continuity error.
- Corrected generation prompt: Re-render: our car pulls out to overtake the palay truck into the solid-yellow zone, an oncoming vehicle appears over the rise, our car brakes and cuts back in behind the truck with a near miss. The truck stays ahead throughout and the oncoming vehicle passes fully on the left; no object disappears.

### sim_10 - `scenario_10.mp4` (correct-demonstration)

- Correct answer: Brake immediately, sound a brief warning tap on the horn, and prepare to stop completely before reaching the bus front.
- Exact failure: Two defects: (1) after stopping, the car accelerates to about 22 km/h toward a person still in its path, who fills the windshield and then vanishes; (2) the hazard does not match the question (shows a motorcyclist in front of a truck, not a pedestrian stepping out from behind a parked bus).
- Corrected generation prompt: Re-render to match the question exactly: a provincial bus stopped on the right loading cargo, a pedestrian's feet visible under its front bumper. Our car brakes immediately, gives a brief horn tap, and comes to a complete stop BEFORE the bus front. The pedestrian steps out, crosses fully and stays visible the whole time. The car moves off slowly only after the pedestrian reaches the far side. No vehicle movement toward any person.

### sim_10 - `scenario_10_wrong.mp4` (what-went-wrong)

- Correct answer: Brake immediately, sound a brief warning tap on the horn, and prepare to stop completely before reaching the bus front.
- Exact failure: The truck, rider and pedestrian vanish at 4.5 s; same hazard mismatch as the correct clip (no parked bus).
- Corrected generation prompt: Re-render to match the question: passing the stopped provincial bus without slowing, the pedestrian steps out from its front, our car brakes hard and stops just short with the pedestrian visible and stepping back. No person or vehicle vanishes.

### sim_13 - `scenario_13.mp4` (correct-demonstration)

- Correct answer: Yield at the entry line until the circulating sedan passes, enter the inner lane, and signal right before exiting.
- Exact failure: During the entry the circulating sedan fills the front-left windshield (near collision, contradicts 'yield until the sedan passes'), plus the same broken background panorama as sim_05.
- Corrected generation prompt: Re-render the rotonda entry: stop at the yield line, the circulating sedan passes in front from left to right with clear separation, then enter the inner lane, circulate, signal right and exit at the third exit. Continuous 3D road model, no flat plates, no vehicle overlap at any time.

### sim_14 - `scenario_14_wrong.mp4` (what-went-wrong)

- Correct answer: Ease off the accelerator smoothly, drop back behind the truck's rear axle, and create space for both the truck and motorcycle to clear the bridge.
- Exact failure: A giant rider's head pops onto the windshield; the truck slides from beside the car to well ahead in about 0.3 s at 12 km/h. Teleport and scale defects.
- Corrected generation prompt: Re-render: our car stays beside the wing van approaching the bridge, the motorcycle squeezes between car and truck, the gap narrows and the rider brakes and wobbles. Consistent sizes, smooth motion, no teleport.

### sim_18 - `scenario_18_wrong.mp4` (what-went-wrong)

- Correct answer: Signal right, pull over as far right onto the wide approach shoulder BEFORE the bridge entrance, and come to a complete stop until the ambulance passes.
- Exact failure: Stops on the bridge, but the ambulance is never shown, so the consequence (blocking the ambulance) is not demonstrated.
- Corrected generation prompt: Re-render: our car continues onto the narrow bridge and stops on it; the ambulance with flashing beacons is visible in the rear-view mirror, blocked behind us for several seconds. Ambulance visible throughout.

### sim_19 - `scenario_19_wrong.mp4` (what-went-wrong)

- Correct answer: Brake firmly in a straight line while steering toward the right shoulder/escape space, and sound your horn/flash lights.
- Exact failure: The oncoming truck in the car's path vanishes within 0.5 s (passes through the car).
- Corrected generation prompt: Re-render: on the foggy blind curve our car does not brake or move right, the encroaching truck comes toward us, our car swerves late and the truck passes very close on the left. The truck stays solid and visible until it is fully past.

### sim_40 - `scenario_40.mp4` (correct-demonstration)

- Correct answer: Maintain your lane, allow the motorcycle to pass, check mirrors and blind spots again, and change lanes only when safe.
- Exact failure: During the 'merge into clear gap' stage a jeepney approaches head-on at a steady 38 km/h, fills the windshield blurred (drives through the car) and vanishes. Contradicts safe lane change and shows an impossible collision.
- Corrected generation prompt: Re-render the motorcycle blind-spot lesson: car keeps its lane, shoulder check reveals the motorcycle in the rear-left blind spot, the motorcycle passes on the left and stays visible, mirrors and blind spot are checked again, then the car signals and changes left into an empty lane. No oncoming vehicle in the car's lane at any time; no object passes through the car.

## Videos

| Question | Kind | File | Status | Integrity | Motion flags | Review |
|---|---|---|---|---|---|---|
| sim_01 | correct-demonstration | `scenario_01.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 c236415afc05... | none | APPROVED - Decelerates and stops before the crosswalk; the elderly pedestrian crosses continuously; proceeds only after she clears. Matches the correct answer. |
| sim_01 | what-went-wrong | `scenario_01_wrong.mp4` | **REGENERATION_REQUIRED** | OK 1280x720 30.0fps 14.5s, sha256 28a71a77b346... | none | REGENERATION_REQUIRED - The pedestrian in the crosswalk directly ahead and the tricycle vanish between 4.3 and 4.7 s; the car appears to drive through the person. |
| sim_02 | correct-demonstration | `scenario_02.mp4` | **REGENERATION_REQUIRED** | frozen picture for 3.83 s | FROZEN: picture identical for 3.83 s; LOW_MOTION: almost no scene motion in 9/15 seconds | REGENERATION_REQUIRED - Driving is correct (controlled stop behind the stop line on amber), but the picture freezes for 3.8 s at the end (automated FROZEN failure, LOW_MOTION). A frozen frame reads as a playback fault. |
| sim_02 | what-went-wrong | `scenario_02_wrong.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 e02c6d71f23e... | none | APPROVED - Runs the amber at 40 to 63 km/h; the consequence is clear. |
| sim_03 | correct-demonstration | `scenario_03.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 53f41165e106... | none | APPROVED - Slows below 20 km/h through the school zone; children remain continuous and visible. |
| sim_03 | what-went-wrong | `scenario_03_wrong.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 67f9256e616f... | none | APPROVED - 40 km/h past the school children, who stay continuous. |
| sim_04 | correct-demonstration | `scenario_04.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 29b06d1ea57a... | none | APPROVED - Full stop, yields to the multicab from the right, then proceeds. Minor: stops several car lengths before the STOP sign rather than at the line; does not change the lesson. |
| sim_04 | what-went-wrong | `scenario_04_wrong.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 ab7bb3634625... | none | APPROVED - Runs the STOP sign; near miss with the multicab. |
| sim_05 | correct-demonstration | `scenario_05.mp4` | **REGENERATION_REQUIRED** | OK 1280x720 30.0fps 14.5s, sha256 256df6c57c21... | none | REGENERATION_REQUIRED - Correct sequence, but during the right turn (10-14 s) the background panorama breaks: hard seams, an empty sky strip, and road geometry collapsing into a green band. Major visual defect. |
| sim_05 | what-went-wrong | `scenario_05_wrong.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 23bcbb2c0cb2... | LOW_MOTION: almost no scene motion in 9/15 seconds | APPROVED - Right-hook conflict with the cyclist. Minor: one oversized glitch frame. |
| sim_06 | correct-demonstration | `scenario_06.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 8ade7f89cb56... | none | APPROVED - Maintains speed then eases 58 to 48 km/h, signals right; the van passes on the left. |
| sim_06 | what-went-wrong | `scenario_06_wrong.mp4` | **REGENERATION_REQUIRED** | OK 1280x720 30.0fps 14.5s, sha256 c80cfce03f07... | none | REGENERATION_REQUIRED - The brake-check is shown only on the speedometer; the tailgating van is never visible, so the consequence of the unsafe choice is not shown. |
| sim_07 | correct-demonstration | `scenario_07.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 7ec37866539c... | none | APPROVED - Wipers on, slows 56 to 41 km/h in rain and opens the gap to the vehicle ahead. |
| sim_07 | what-went-wrong | `scenario_07_wrong.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 bffaa9d16133... | none | APPROVED - Keeps 60 km/h in rain with a short gap, then hard braking. |
| sim_08 | correct-demonstration | `scenario_08.mp4` | **REGENERATION_REQUIRED** | frozen picture for 4.33 s | FROZEN: picture identical for 4.33 s | REGENERATION_REQUIRED - Correct controlled stop behind the jeepney, but from about 8.2 s the whole scene freezes (automated FROZEN failure 4.3 s): a pedestrian is stopped mid-step for about 6 s. |
| sim_08 | what-went-wrong | `scenario_08_wrong.mp4` | **REGENERATION_REQUIRED** | OK 1280x720 30.0fps 14.5s, sha256 f358b0a7dd31... | none | REGENERATION_REQUIRED - Swerves into the oncoming lane; the SUV fills the windshield, then the jeepney and SUV both vanish. |
| sim_09 | correct-demonstration | `scenario_09.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 138fff750aa6... | none | APPROVED - Holds position behind the palay truck through the solid-yellow zone; no overtaking. |
| sim_09 | what-went-wrong | `scenario_09_wrong.mp4` | **REGENERATION_REQUIRED** | OK 1280x720 30.0fps 14.5s, sha256 87318e2838e4... | none | REGENERATION_REQUIRED - After the near head-on the SUV vanishes and the already-overtaken truck reappears ahead (10-12 s). Continuity error. |
| sim_10 | correct-demonstration | `scenario_10.mp4` | **REGENERATION_REQUIRED** | OK 1280x720 30.0fps 14.5s, sha256 98ede02ff83d... | none | REGENERATION_REQUIRED - Two defects: (1) after stopping, the car accelerates to about 22 km/h toward a person still in its path, who fills the windshield and then vanishes; (2) the hazard does not match the question (shows a motorcyclist in front of a truck, not a pedestrian stepping out from behind a parked bus). |
| sim_10 | what-went-wrong | `scenario_10_wrong.mp4` | **REGENERATION_REQUIRED** | OK 1280x720 30.0fps 14.5s, sha256 f1a050d3d312... | none | REGENERATION_REQUIRED - The truck, rider and pedestrian vanish at 4.5 s; same hazard mismatch as the correct clip (no parked bus). |
| sim_11 | correct-demonstration | `scenario_11.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 1d5c50cac87e... | none | APPROVED - Switches to low beam and slows 50 to 34 km/h against oncoming high beams. |
| sim_11 | what-went-wrong | `scenario_11_wrong.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 164a7346f0de... | LOW_MOTION: almost no scene motion in 10/15 seconds | APPROVED - Flashes high beams back at the oncoming driver. |
| sim_12 | correct-demonstration | `scenario_12.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 e6f133cf7dad... | none | APPROVED - Crawls at about 6 km/h while the farmer leads the carabao clear. |
| sim_12 | what-went-wrong | `scenario_12_wrong.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 3729f859b9aa... | none | APPROVED - Fast, close pass of the carabao. |
| sim_13 | correct-demonstration | `scenario_13.mp4` | **REGENERATION_REQUIRED** | OK 1280x720 30.0fps 14.5s, sha256 13b951b89e8b... | none | REGENERATION_REQUIRED - During the entry the circulating sedan fills the front-left windshield (near collision, contradicts 'yield until the sedan passes'), plus the same broken background panorama as sim_05. |
| sim_13 | what-went-wrong | `scenario_13_wrong.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 9317554708af... | LOW_MOTION: almost no scene motion in 9/15 seconds | APPROVED - Enters the rotonda without yielding to the circulating sedan. |
| sim_14 | correct-demonstration | `scenario_14.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 7130c09ccd53... | none | APPROVED - Eases off and drops back 50 to 35 km/h behind the truck. Minor: the truck with the rider pulls away somewhat unrealistically fast. |
| sim_14 | what-went-wrong | `scenario_14_wrong.mp4` | **REGENERATION_REQUIRED** | OK 1280x720 30.0fps 14.5s, sha256 719ed3ee296e... | none | REGENERATION_REQUIRED - A giant rider's head pops onto the windshield; the truck slides from beside the car to well ahead in about 0.3 s at 12 km/h. Teleport and scale defects. |
| sim_15 | correct-demonstration | `scenario_15.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 5c9c1700225e... | none | APPROVED - Pulls to the kerb and stops before touching the phone. |
| sim_15 | what-went-wrong | `scenario_15_wrong.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 0db4b3157f43... | none | APPROVED - Phone in hand while closing on the car ahead. |
| sim_16 | correct-demonstration | `scenario_16.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 522bdebd4e41... | none | APPROVED - Hazards on, controlled stop from 59 km/h on the descent. |
| sim_16 | what-went-wrong | `scenario_16_wrong.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 292f8d05ffc2... | none | APPROVED - Runs off the road into vegetation. |
| sim_17 | correct-demonstration | `scenario_17.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 16dd94406439... | none | APPROVED - Coasts 65 to 41 km/h without braking. |
| sim_17 | what-went-wrong | `scenario_17_wrong.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 de3df986c3ea... | none | APPROVED - Skid toward the road edge. |
| sim_18 | correct-demonstration | `scenario_18.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 8b1fbdd4192b... | LOW_MOTION: almost no scene motion in 10/15 seconds | APPROVED - Signals, pulls right onto the approach shoulder before the bridge and stops; the ambulance passes. Minor: the ambulance appears high near the A-pillar for about 0.5 s. |
| sim_18 | what-went-wrong | `scenario_18_wrong.mp4` | **REGENERATION_REQUIRED** | OK 1280x720 30.0fps 14.5s, sha256 a3c7dd6fce40... | none | REGENERATION_REQUIRED - Stops on the bridge, but the ambulance is never shown, so the consequence (blocking the ambulance) is not demonstrated. |
| sim_19 | correct-demonstration | `scenario_19.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 9a5395cb8a94... | none | APPROVED - Brakes 44 to 16 km/h and keeps right; the truck passes on the left. Minor: flat cut-out look of the truck and a white rectangle glitch near 6.4 s; foliage edges. |
| sim_19 | what-went-wrong | `scenario_19_wrong.mp4` | **REGENERATION_REQUIRED** | OK 1280x720 30.0fps 14.5s, sha256 a82df59f6027... | LOW_MOTION: almost no scene motion in 10/15 seconds | REGENERATION_REQUIRED - The oncoming truck in the car's path vanishes within 0.5 s (passes through the car). |
| sim_20 | correct-demonstration | `scenario_20.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 07d0aa34f4ec... | none | APPROVED - 70 to 0 km/h without hard braking onto the shoulder with hazards; the oncoming SUV stays continuous. |
| sim_20 | what-went-wrong | `scenario_20_wrong.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 14.5s, sha256 874cdcd50b8a... | none | APPROVED - Veers off the road. |
| sim_21 | correct-demonstration | `scenario_21.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 17.0s, sha256 9c3ba11f98cd... | none | APPROVED - Diagram: slows and stops behind the stalled truck, yields to oncoming traffic, passes only when the road is clear and returns to lane. |
| sim_22 | correct-demonstration | `scenario_22.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 16.0s, sha256 036c1bd70de3... | CAMERA_JUMPS: 6 abrupt picture changes | APPROVED - Diagram: drift onto the rumble strip, then signals and leaves the road into a rest area and parks. The automated CAMERA_JUMPS flag is the intended scene change to the rest area, not a defect. |
| sim_23 | correct-demonstration | `scenario_23.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 16.0s, sha256 db746f33b215... | none | APPROVED - Diagram: stops before the stop line on red with NO RIGHT TURN ON RED; turns right only on green. |
| sim_24 | correct-demonstration | `scenario_24.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 16.0s, sha256 45e88358bae3... | none | APPROVED - Diagram: slows early in rain, keeps a margin from the unloading jeepney, yields to the pedestrian and motorcycles, moves off when clear. |
| sim_25 | correct-demonstration | `scenario_25.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 15.0s, sha256 b3614a7007ac... | none | APPROVED - Diagram: stops well before the floodwater and does not enter. |
| sim_26 | correct-demonstration | `scenario_26.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 16.0s, sha256 ae634efbfe6f... | none | APPROVED - Diagram: stops at the line as the barrier closes; the train passes fully across the road; moves off only after it has passed. |
| sim_27 | correct-demonstration | `scenario_27.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 15.0s, sha256 b87de0fa061f... | none | APPROVED - Diagram: accelerates in the acceleration lane, signals, mirror and blind-spot check, merges into a safe gap. |
| sim_28 | correct-demonstration | `scenario_28.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 18.0s, sha256 d6e3806ea275... | none | APPROVED - Diagram: slows and keeps distance behind the tricycle while the oncoming vehicle passes; overtakes only when clear. |
| sim_29 | correct-demonstration | `scenario_29.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 17.0s, sha256 8439c65856db... | none | APPROVED - Diagram: stops at the flag person's STOP while opposite traffic passes; proceeds slowly on SLOW. |
| sim_30 | correct-demonstration | `scenario_30.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 17.0s, sha256 5bc5eb52f657... | none | APPROVED - Diagram: waits before the narrow bridge until the opposing vehicle comes off; crosses when clear. |
| sim_31 | correct-demonstration | `scenario_31.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 15.5s, sha256 c33b92cce836... | none | APPROVED - Hill start with parking brake; no rollback. |
| sim_32 | correct-demonstration | `scenario_32.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 16.0s, sha256 3309d4eb3587... | none | APPROVED - Diagram: waits behind the line on green without arrow, yields to the opposing car and motorcycle, turns left in a safe gap. |
| sim_33 | correct-demonstration | `scenario_33.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 15.0s, sha256 0829f4687958... | none | APPROVED - Diagram: controlled braking without swerving into oncoming traffic as the door opens; passes slowly with a wide gap once clear. |
| sim_34 | correct-demonstration | `scenario_34.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 17.0s, sha256 ac82f2ea2f76... | none | APPROVED - Diagram: load shifts; controlled steering, gradual slowing, stops on the shoulder to secure cargo, then continues. |
| sim_35 | correct-demonstration | `scenario_35.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 16.0s, sha256 f5492834755a... | none | APPROVED - Uphill kerb parking: parking brake, P, wheels turned away from the kerb. |
| sim_36 | correct-demonstration | `scenario_36.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 18.0s, sha256 a6ffb0d1f175... | none | APPROVED - Diagram: slows early, reads lane signs, chooses the cash lane early, keeps distance to the booth. |
| sim_37 | correct-demonstration | `scenario_37.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 19.0s, sha256 7efcd5453080... | LOW_MOTION: almost no scene motion in 19/19 seconds | APPROVED - Diagram: slow movement onto the ferry ramp following personnel and keeping distance. The automated LOW_MOTION flag is expected at 0-14 km/h; motion is continuous. |
| sim_38 | correct-demonstration | `scenario_38.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 16.0s, sha256 15b6f6503072... | none | APPROVED - Diagram: slows gradually from 60 to 28 km/h on loose gravel, steady steering, bigger gap, passes the oncoming vehicle steadily. |
| sim_39 | correct-demonstration | `scenario_39.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 17.0s, sha256 8b95c9c62ef9... | none | APPROVED - Diagram: slows behind the stopping jeepney, yields to the motorcycle and pedestrians, proceeds when the path is clear. |
| sim_40 | correct-demonstration | `scenario_40.mp4` | **REGENERATION_REQUIRED** | OK 1280x720 30.0fps 15.5s, sha256 01a5004ee4b1... | none | REGENERATION_REQUIRED - During the 'merge into clear gap' stage a jeepney approaches head-on at a steady 38 km/h, fills the windshield blurred (drives through the car) and vanishes. Contradicts safe lane change and shows an impossible collision. |
| sim_41 | correct-demonstration | `scenario_41.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 15.0s, sha256 727807591580... | none | APPROVED - Steady lane keeping with an early signal. |
| sim_42 | correct-demonstration | `scenario_42.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 15.0s, sha256 b455d0030d8e... | none | APPROVED - Stops for the fast car approaching from the left. |
| sim_43 | correct-demonstration | `scenario_43.mp4` | **RELEASE_VERIFIED** | OK 1280x720 30.0fps 15.0s, sha256 d95f40be5ffa... | none | APPROVED - Slows 50 to 16 km/h and eases right; the wrong-way SUV passes on the left. |

## What the automated checks cannot do

Optical flow and frame statistics only assist the reviewer. They cannot tell whether a maneuver is
legal, whether the wheels turn correctly or whether a vehicle's shape changes. Every video is
approved only by a review record (`review_records.json`) tied to the file's SHA-256.
