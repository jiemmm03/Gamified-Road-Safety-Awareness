# Phase 2 — Semantic Duplicate Detection & 7-Target Question Review

Reviewed against all 39 previously active simulation questions (`sim_01`..`sim_39` across `ChatScenarios.kt` and `Sim40Scenarios.kt`). Every target question in `TARGET_QUESTIONS.md` remains preserved verbatim; none were deleted or rewritten.

## Summary Table

| Target ID | Title | Semantic Classification | Closest Active Scenario(s) | TF-IDF Max | Integration Action | Assigned App ID |
|---|---|---|---|---|---|---|
| **SIM-003** | Motorcycle Blind Spot | **UNIQUE** | `sim_05` (Right-turn bike lane), `sim_14` (10-wheeler truck No-Zone) | 0.34 | **Approved & Integrated** | `sim_40` |
| **SIM-004** | Sudden Braking | **DUPLICATE** | `sim_08` / `SIM-025` (Emergency Braking Behind Stopping Jeepney) | 0.12 (0.27 vs SIM-018) | **Do Not Integrate** | — |
| **SIM-010** | Motorcycle Traffic | **UNIQUE** | `sim_14` (Truck blind spot at narrow bridge), `sim_05` (Right turn) | 0.11 | **Approved & Integrated** | `sim_41` |
| **SIM-011** | Intersection Conflict | **UNIQUE** | `sim_04` (4-Way STOP sign with multicab on right), `sim_32` (Left turn) | 0.31 | **Approved & Integrated** | `sim_42` |
| **SIM-016** | Slippery Road | **NEEDS APPROVAL** *(Partial Overlap)* | `sim_17` (Severe Hydroplaning on Flooded Highway Ruts) | 0.12 | **Await Confirmation** | — |
| **SIM-030** | Descending a Steep Mountain Road | **PARTIAL OVERLAP** | `sim_16` (Sudden Brake Fade / Hydraulic Failure on Steep Descent) | 0.33 | **Manual Review (Hold)** | — |
| **SIM-032** | Avoiding a Wrong-Way Vehicle | **UNIQUE** | `sim_19` (Night-fog blind mountain curve truck trailer encroachment) | 0.09 | **Approved & Integrated** | `sim_43` |

---

## Detailed Semantic Comparison

### 1. `SIM-003` — Motorcycle Blind Spot → **UNIQUE (Safe to Integrate → `sim_40`)**
- **Situation & Hazard:** Changing to the **left lane** on a multi-lane roadway where side mirrors appear clear, and **only a physical head/shoulder check** reveals a motorcycle in the vehicle's rear-left blind spot.
- **Comparison with Active Scenarios:** `sim_05` tests a *right turn onto a side street* where a cyclist and motorcycle are *already visible in the side mirror* ("right-hook" turning yield). `sim_14` tests a *10-wheeler commercial truck's* blind spot before a narrow bridge bottleneck. Neither teaches mirror blind-zone limitations during a multi-lane left-lane change or physical shoulder verification before merging.
- **Decision:** **UNIQUE — Approved & Integrated as `sim_40` (`scenario_40.webp`, `scenario_40.mp4`).**

### 2. `SIM-004` — Sudden Braking → **DUPLICATE (Do Not Integrate)**
- **Situation & Hazard:** Traveling behind a lead vehicle that suddenly slams its brakes.
- **Comparison with Active Scenarios:** Active `sim_08` (already linked to `SIM-025`) tests a lead vehicle (passenger jeepney) abruptly slamming its brakes ahead, uses the exact same high-risk distractors (swerving blindly into the oncoming lane or onto the shoulder), and teaches the exact same defensive action (**firm, controlled straight-line braking while maintaining steering stability and checking mirrors**).
- **Decision:** **DUPLICATE — Not integrated to prevent redundant testing of lead-vehicle emergency braking.**

### 3. `SIM-010` — Motorcycle Traffic → **UNIQUE (Safe to Integrate → `sim_41`)**
- **Situation & Hazard:** Driving through **dense urban traffic with motorcycles filtering simultaneously close to BOTH left and right sides** of the vehicle.
- **Comparison with Active Scenarios:** No active question addresses dense two-sided urban motorcycle filtering or maintaining a steady, predictable lane center without weaving, door-opening, or abrupt lateral shifts (max TF-IDF similarity `0.11`).
- **Decision:** **UNIQUE — Approved & Integrated as `sim_41` (`scenario_41.webp`, `scenario_41.mp4`).**

### 4. `SIM-011` — Intersection Conflict → **UNIQUE (Safe to Integrate → `sim_42`)**
- **Situation & Hazard:** Approaching an **uncontrolled four-way intersection** (no STOP sign, no traffic light) where a vehicle approaching from the **left** appears to be **traveling too fast to stop**.
- **Comparison with Active Scenarios:** `sim_04` is a *STOP-sign-controlled* junction with a multicab on the *right* (teaching statutory STOP obedience and yielding to the right under R.A. 4136 Sec. 42a). In contrast, `SIM-011` places the speeding cross-vehicle on your **left** at an **uncontrolled** junction—teaching the distinct defensive principle that **even when statutory right-of-way favors you, never insist on right-of-way or enter an intersection against a speeding driver who may fail to yield**.
- **Decision:** **UNIQUE — Approved & Integrated as `sim_42` (`scenario_42.webp`, `scenario_42.mp4`).**

### 5. `SIM-016` — Slippery Road → **NEEDS APPROVAL / PARTIAL OVERLAP (Await Confirmation)**
- **Situation & Hazard:** Rear tires losing traction and sliding outward on a wet curve after light rain.
- **Comparison with Active Scenarios:** All four answer options A–D closely mirror active `sim_17` (*Severe Hydroplaning on Flooded Highway Ruts*: A = slam brakes & yank wheel; B = ease off accelerator, smooth steering, no harsh braking; C = accelerate; D = pull handbrake). Furthermore, as flagged in `VALIDATION_REPORT.md` §2 & §5, demonstrating rear-axle oversteer recovery visually depends on vehicle drivetrain/ESC behavior and awaits instructor confirmation.
- **Decision:** **NEEDS APPROVAL — Preserved in `TARGET_QUESTIONS.md`; not auto-integrated.**

### 6. `SIM-030` — Descending a Steep Mountain Road → **PARTIAL OVERLAP (Requires Manual Review)**
- **Situation & Hazard:** Long, steep mountain descent where continuous braking reduces braking effectiveness (early brake fade).
- **Comparison with Active Scenarios:** Active `sim_16` (*Sudden Brake Fade / Hydraulic Failure on a Steep Upland Descent*) covers steep mountain brake fade/loss, shares the core corrective mechanism (downshifting to lower gears for engine braking), and shares two identical distractors (*shift into neutral and roll/coast*, *turn off the engine/ignition while moving*).
- **Decision:** **PARTIAL OVERLAP — Preserved in `TARGET_QUESTIONS.md`; held for manual owner review.**

### 7. `SIM-032` — Avoiding a Wrong-Way Vehicle → **UNIQUE (Safe to Integrate → `sim_43`)**
- **Situation & Hazard:** Daytime straight two-way provincial road where an oncoming vehicle approaches directly **in your lane** (wrong-way driver).
- **Comparison with Active Scenarios:** `sim_19` is a *dense night-fog sharp blind mountain curve* where an overloaded cargo truck's trailer swings halfway across the center line and prescribes steering onto a right escape shoulder. `SIM-032` (TF-IDF similarity only `0.09`) tests a full wrong-way vehicle on an open two-way provincial road and specifically teaches **controlled speed reduction, remaining predictable, assessing available safe space, and avoiding blind swerves into other road users' paths** without prescribing one universal evasive direction for every road layout.
- **Decision:** **UNIQUE — Approved & Integrated as `sim_43` (`scenario_43.webp`, `scenario_43.mp4`).**

---

## Repaired Active Scenarios (Mandatory Regardless of 7-Question Review)

1. **`sim_31` (`SIM-029` — Starting on a Steep Uphill Road)** → Repaired with `scenario_31.webp` + `scenario_31.mp4` (demonstrating automatic transmission `GEAR D` hill-start: holding foot brake + releasing parking brake while stopped at 0 km/h on steep incline behind congested traffic, checking mirrors/surroundings, smoothly transferring to accelerator as congestion clears with zero backward rollback).
2. **`sim_35` (`SIM-036` — Parking on a Sloping Roadside)** → Repaired with `scenario_35.webp` + `scenario_35.mp4` (demonstrating uphill roadside parking with a raised concrete curb on the right: signaling right, pulling smoothly parallel to the right curb, coming to a full stop, engaging the parking brake, shifting transmission to `GEAR P`, and turning front wheels left/away from the curb so the right-front tire gently rests against the curb face as a mechanical roll stop).
