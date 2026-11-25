import re
import json

with open('app/src/main/java/com/example/gamifiedroadsafetyawareness/model/ChatScenarios.kt', 'r', encoding='utf-8') as f:
    text = f.read()

sc_blocks = re.split(r'val scenario\d+\s*=\s*SimulationScenario\(', text)[1:]

data = []
for i, block in enumerate(sc_blocks, 1):
    title_m = re.search(r'title\s*=\s*"([^"]+)"', block)
    diff_m = re.search(r'difficulty\s*=\s*SimulationDifficulty\.([A-Z]+)', block)
    desc_m = re.search(r'description\s*=\s*"([^"]+)"', block)
    prompt_m = re.search(r'prompt\s*=\s*"([^"]+)"', block)
    principle_m = re.search(r'safetyPrinciple\s*=\s*"([^"]+)"', block)
    hazard_m = re.search(r'hazardIdentified\s*=\s*"([^"]+)"', block)
    rec_m = re.search(r'recommendedAction\s*=\s*"([^"]+)"', block)

    # Extract options: DecisionOption("...", "...", "...", isCorrect, "...", "...")
    # or DecisionOption(id, label, description, isCorrect, riskLevel, explanation)
    opt_matches = list(re.finditer(r'DecisionOption\s*\((.*?)\)(?=,|\s*\))', block, re.DOTALL))
    options = []
    for opt_m in opt_matches:
        opt_text = opt_m.group(1)
        # Parse fields from inside DecisionOption
        # Simple string extractor
        parts = [p.strip() for p in re.findall(r'(?:"(?:[^"\\]|\\.)*"|\btrue\b|\bfalse\b|SimulationTier\.[A-Z_]+)', opt_text)]
        if len(parts) >= 6:
            label = parts[1].strip('"')
            desc = parts[2].strip('"')
            is_correct = parts[3].lower() == 'true'
            risk = parts[4].strip('"')
            expl = parts[5].strip('"')
            options.append({
                "label": label,
                "desc": desc,
                "is_correct": is_correct,
                "risk": risk,
                "explanation": expl
            })

    data.append({
        "num": i,
        "title": title_m.group(1) if title_m else f"Scenario {i}",
        "difficulty": diff_m.group(1).capitalize() if diff_m else "Easy",
        "description": desc_m.group(1) if desc_m else "",
        "prompt": prompt_m.group(1) if prompt_m else "What would you do?",
        "hazard": hazard_m.group(1) if hazard_m else "",
        "principle": principle_m.group(1) if principle_m else "",
        "recommendedAction": rec_m.group(1) if rec_m else "",
        "options": options
    })

with open('scratch/scenarios_dump.json', 'w', encoding='utf-8') as f:
    json.dump(data, f, indent=2, ensure_ascii=False)

print(f"Extracted {len(data)} scenarios successfully.")
