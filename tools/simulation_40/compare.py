"""Compare the 40 target simulation questions with the 20 questions the app ships today.

Read-only: it never edits ChatScenarios.kt, Room or Firestore. It writes
  docs/simulation-40/DUPLICATE_REPORT.md   (target -> existing similarity, proposed action)
  docs/simulation-40/mapping.json          (machine-readable form of the same)

Usage (from the repo root):
  python -I tools/simulation_40/compare.py
"""
import json
import math
import re
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools" / "simulation_videos"))
import extract_scenarios  # noqa: E402

TARGETS = ROOT / "docs" / "simulation-40" / "TARGET_QUESTIONS.md"
SCENARIOS_KT = ROOT / "app/src/main/java/com/example/gamifiedroadsafetyawareness/model/ChatScenarios.kt"
OUT_MD = ROOT / "docs" / "simulation-40" / "DUPLICATE_REPORT.md"
OUT_JSON = ROOT / "docs" / "simulation-40" / "mapping.json"

# Manual review decisions (made by reading both questions; the similarity score is evidence, not the decision).
#   reuse   : the existing question teaches the same objective in the same situation -> keep the existing record,
#             link it to the SIM id, no new question.
#   partial : same topic but a different situation or decision -> needs an owner decision (keep existing,
#             add target as new, or revise one of them).
#   new     : nothing in the app covers it -> candidate for a new record (needs Filipino text + legal basis).
MANUAL = {
    "SIM-001": ("reuse", 1, "Both: marked crosswalk, pedestrians, slow and stop to yield."),
    "SIM-002": ("reuse", 2, "Both: green-to-amber at ~40 km/h, stop smoothly if safe."),
    "SIM-009": ("reuse", 3, "Both: active school zone with children; slow down and be ready to stop. Existing record states a 20 km/h limit (see validation report)."),
    "SIM-017": ("reuse", 6, "Both: aggressive/tailgating driver; do not retaliate, give way."),
    "SIM-005": ("reuse", 7, "Both: heavy rain, reduced visibility; slow down, increase following distance, lights on."),
    "SIM-004": ("duplicate", 8, "DUPLICATE of #08 / SIM-025: both test sudden lead-vehicle braking, identical wrong-answer swerve traps, and firm controlled straight-line braking."),
    "SIM-025": ("reuse", 8, "Both: jeepney suddenly stops to load passengers; keep distance, brake smoothly, do not swerve blindly."),
    "SIM-008": ("reuse", 9, "Both: unsafe overtaking with limited sight distance/oncoming traffic; stay behind."),
    "SIM-018": ("reuse", 10, "Both: pedestrian/child suddenly emerging; controlled emergency braking."),
    "SIM-012": ("reuse", 11, "Both: night driving with oncoming high beams/low visibility."),
    "SIM-033": ("reuse", 12, "Both: livestock on a rural road; slow down and wait, no honking stampede."),
    "SIM-023": ("reuse", 13, "Both: roundabout entry; yield to traffic already circulating."),
    "SIM-013": ("reuse", 15, "Both: mobile phone distraction; do not use the phone while driving."),
    "SIM-030": ("partial", 16, "PARTIAL OVERLAP with #16: both are steep mountain descents with brake fade/loss, teaching downshifting for engine braking and sharing Neutral/ignition-off distractors."),
    "SIM-007": ("reuse", 18, "Both: emergency vehicle with siren approaching; move aside safely and let it pass."),
    "SIM-019": ("reuse", 20, "Both: front tire blowout at speed; grip wheel, ease off, no harsh braking. Note the number shift: SIM-019 is existing sim_20."),
    "SIM-016": ("needs_approval", 17, "NEEDS APPROVAL / PARTIAL OVERLAP with #17: mirrors all 4 wet-traction-loss choices A-D and awaits instructor specification of drivetrain-specific counter-steer."),
    "SIM-003": ("new", None, "UNIQUE (approved): multi-lane left lane change where mirrors appear clear and only a physical shoulder check reveals a motorcycle in the rear-left blind spot."),
    "SIM-010": ("new", None, "UNIQUE (approved): dense urban traffic with motorcycles filtering simultaneously on both left and right sides; teaches predictable lane centering and early signaling."),
    "SIM-011": ("new", None, "UNIQUE (approved): uncontrolled 4-way intersection (no STOP sign) where cross-traffic from the left is speeding; teaches defensive yielding rather than insisting on right-of-way."),
    "SIM-032": ("new", None, "UNIQUE (approved): straight two-way provincial road with a wrong-way vehicle approaching head-on in your lane; teaches controlled deceleration and assessing safe space without blind swerving."),
}


STOP = set("""a an the and or of to in on at for with by from as is are be been being you your it its this that these those
then than into onto over under while when where which what who whom how should do does did not no nor but if so
safest safe response action driver driving vehicle road ahead approximately km h""".split())


def tokens(text):
    return [w for w in re.findall(r"[a-z]+", text.lower()) if w not in STOP and len(w) > 2]


def parse_targets(md):
    out = []
    blocks = re.split(r"^## (SIM-\d{3}) — (.+)$", md, flags=re.M)
    for i in range(1, len(blocks), 3):
        sim_id, title, body = blocks[i], blocks[i + 1].strip(), blocks[i + 2]
        sit = re.search(r"\*\*Situation:\*\*\s*(.+?)\s*\*\*Question:\*\*\s*(.+?)\n", body, re.S)
        opts = dict(re.findall(r"^([A-D])\. (.+)$", body, re.M))
        ans = re.search(r"\*\*Correct answer: ([A-D])\*\*", body)
        expl = re.search(r"\*\*Explanation:\*\*\s*(.+?)\n", body)
        vid = re.search(r"\*\*Video instruction:\*\*\s*(.+?)\n", body)
        assert sit and ans and expl and vid and len(opts) == 4, f"{sim_id}: incomplete question"
        out.append({
            "id": sim_id, "title": title, "situation": " ".join(sit.group(1).split()),
            "question": sit.group(2).strip(), "options": opts, "answer": ans.group(1),
            "explanation": expl.group(1).strip(), "video": vid.group(1).strip(),
        })
    ids = [t["id"] for t in out]
    assert ids == [f"SIM-{n:03d}" for n in range(1, 41)], ids
    return out


def target_text(t):
    return " ".join([t["title"], t["title"], t["situation"], t["options"][t["answer"]], t["explanation"]])


def existing_text(s):
    correct = next(o for o in s["options"] if o["isCorrect"])
    return " ".join([s["title"], s["title"], s["description"], correct["label"], correct["description"],
                     s["hazardIdentified"], s["safetyPrinciple"], s["recommendedAction"]])


def tfidf(docs):
    df = Counter()
    for d in docs:
        df.update(set(d))
    n = len(docs)
    vecs = []
    for d in docs:
        tf = Counter(d)
        v = {w: (c / len(d)) * math.log((1 + n) / (1 + df[w])) for w, c in tf.items()} if d else {}
        norm = math.sqrt(sum(x * x for x in v.values())) or 1.0
        vecs.append({w: x / norm for w, x in v.items()})
    return vecs


def cos(a, b):
    if len(a) > len(b):
        a, b = b, a
    return sum(x * b.get(w, 0.0) for w, x in a.items())


def main():
    targets = parse_targets(TARGETS.read_text(encoding="utf-8"))
    existing = extract_scenarios.load(str(SCENARIOS_KT))
    linked_ids = {s["simId"]: s["scenarioNumber"] for s in existing if s.get("simId")}
    for sid, (dec, num, _) in MANUAL.items():
        if dec == "reuse" and linked_ids.get(sid, num) != num:
            raise SystemExit(f"{sid} should link to scenario {num}, found {linked_ids[sid]}")
    # Similarity is measured against the original 20 only; imported SIM questions would match themselves.
    original = [s for s in existing if s["scenarioNumber"] <= 20]
    vecs = tfidf([tokens(target_text(t)) for t in targets] + [tokens(existing_text(s)) for s in original])
    tv, ev = vecs[:40], vecs[40:]

    rows = []
    for i, t in enumerate(targets):
        scores = sorted(((cos(tv[i], ev[j]), original[j]) for j in range(len(original))), key=lambda x: -x[0])
        decision, num, note = MANUAL.get(t["id"], ("new", None, "No existing question covers this situation."))
        linked = next((s for s in existing if s.get("simId") == t["id"]), None)
        if linked and decision == "new":
            decision, num, note = "present", linked["scenarioNumber"], f"Approved UNIQUE target integrated as {linked['id']}; {note}"
        elif linked and linked["scenarioNumber"] != num:
            raise SystemExit(f"{t['id']} is linked to scenario {linked['scenarioNumber']} but mapped to {num}")
        if num is not None:
            assert any(s["scenarioNumber"] == num for s in existing), (t["id"], num)
        rows.append({
            "simId": t["id"], "title": t["title"], "decision": decision,
            "existingScenarioNumber": num,
            "existingId": next((s["id"] for s in existing if s["scenarioNumber"] == num), None),
            "existingTitle": next((re.sub(r"^\d+\s*—\s*", "", s["title"]) for s in existing if s["scenarioNumber"] == num), None),
            "manualApprovalRequired": decision not in ("reuse", "present"),
            "note": note,
            "topMatches": [{"existingId": s["id"], "scenarioNumber": s["scenarioNumber"], "score": round(sc, 3)}
                           for sc, s in scores[:3]],
        })

    # Overlap inside the 40 targets themselves.
    internal = []
    for i in range(40):
        for j in range(i + 1, 40):
            sc = cos(tv[i], tv[j])
            if sc >= 0.25:
                internal.append((round(sc, 3), targets[i]["id"], targets[j]["id"]))
    internal.sort(reverse=True)

    # Existing questions not claimed by any target.
    claimed = {r["existingScenarioNumber"] for r in rows if r["existingScenarioNumber"]}
    unclaimed = [s for s in original if s["scenarioNumber"] not in claimed]

    OUT_JSON.write_text(json.dumps({"targets": rows, "internalOverlap": internal,
                                    "unmatchedExisting": [s["id"] for s in unclaimed]}, indent=1, ensure_ascii=False),
                        encoding="utf-8")

    c = Counter(r["decision"] for r in rows)
    L = ["# Duplicate / similarity report: 40 target questions vs. the 20 the app ships", "",
         "Generated by `tools/simulation_40/compare.py` (read-only; nothing was imported or changed).", "",
         "**Where the current questions live:** hard-coded in `model/ChatScenarios.kt` (ids `sim_01`..`sim_20`), with Filipino text in "
         "`model/SimulationLocalization.kt`. They are **not** stored in Room or Firestore, so there are no database rows to duplicate; "
         "the duplicate risk is adding a second Kotlin record that teaches the same thing.", "",
         f"**Summary:** {c['reuse']} targets reuse an existing question, {c['present']} unique targets are imported in the app, "
         f"{c['duplicate']} is a functional duplicate (not imported), {c['partial']} partly overlaps (manual review), "
         f"{c['needs_approval']} awaits instructor approval, and {c['new']} are pending import.", "",
         "Score = TF-IDF cosine similarity of title + situation + correct answer + explanation (0 to 1). "
         "The decision column was made by reading both questions; the score is supporting evidence only.", "",
         "| SIM id | Target title | Decision | Existing question | Score (best match) | Approval needed | Note |",
         "|---|---|---|---|---|---|---|"]
    for r in rows:
        ex = f"#{r['existingScenarioNumber']:02d} {r['existingTitle']}" if r["existingScenarioNumber"] else "—"
        best = r["topMatches"][0]
        mark = f"{best['score']:.2f} (#{best['scenarioNumber']:02d})"
        L.append(f"| {r['simId']} | {r['title']} | **{r['decision']}** | {ex} | {mark} | "
                 f"{'yes' if r['manualApprovalRequired'] else 'no'} | {r['note']} |")
    L += ["", "## Existing questions not matched by any target", ""]
    L += [f"- #{s['scenarioNumber']:02d} `{s['id']}` {s['title']}" for s in unclaimed] or ["- none"]
    L += ["", "These are valid records with user answer history; they must not be deleted. Decide whether they stay as extra questions.", "",
          "## Overlap inside the 40 targets (score ≥ 0.25)", ""]
    L += [f"- {a} ↔ {b}: {sc:.2f}" for sc, a, b in internal] or ["- none"]
    L += ["", "## Proposed import rules (not yet applied)", "",
          "1. `reuse`: keep the existing Kotlin record and its id; add a stable `simId` link (e.g. `sim_01` → `SIM-001`). No new record.",
          "2. `partial`: no automatic action. The owner chooses: keep existing, add the target as a new record, or revise.",
          "3. `new`: add a new record only after its Filipino translation and legal basis are supplied and the answer key is reviewed.",
          "4. Never renumber or delete existing ids. Past answer records reference them.", ""]
    OUT_MD.write_text("\n".join(L), encoding="utf-8")
    print(f"targets={len(targets)} existing={len(existing)} reuse={c['reuse']} partial={c['partial']} new={c['new']} present={c['present']} "
          f"internal_overlaps={len(internal)} unmatched_existing={len(unclaimed)}")


if __name__ == "__main__":
    main()
