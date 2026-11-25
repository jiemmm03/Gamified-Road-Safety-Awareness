import re
import json

with open('app/src/main/java/com/example/gamifiedroadsafetyawareness/model/ChatScenarios.kt', 'r', encoding='utf-8') as f:
    text = f.read()

sc_blocks = re.split(r'val scenario\d+\s*=\s*SimulationScenario\(', text)[1:]

all_scenarios = []

for i, block in enumerate(sc_blocks, 1):
    title = re.search(r'title\s*=\s*"([^"]+)"', block).group(1)
    diff = re.search(r'difficulty\s*=\s*SimulationDifficulty\.([A-Z]+)', block).group(1).capitalize()
    weather = re.search(r'weather\s*=\s*"([^"]+)"', block).group(1)
    desc = re.search(r'description\s*=\s*"([^"]+)"', block).group(1)
    prompt = re.search(r'prompt\s*=\s*"([^"]+)"', block).group(1)
    hazard = re.search(r'hazardIdentified\s*=\s*"([^"]+)"', block).group(1)
    principle = re.search(r'safetyPrinciple\s*=\s*"([^"]+)"', block)
    principle_val = principle.group(1) if principle else ""
    rec = re.search(r'recommendedAction\s*=\s*"([^"]+)"', block).group(1)
    topic = re.search(r'topicTag\s*=\s*"([^"]+)"', block).group(1)

    # Extract DecisionOptions using regex on DecisionOption blocks
    opt_blocks = re.findall(r'DecisionOption\s*\((.*?)\)(?=\s*,\s*DecisionOption|\s*\)\s*,\s*timeLimitSeconds|\s*\)\s*,)', block, re.DOTALL)
    options = []
    for ob in opt_blocks:
        # extract strings
        str_literals = re.findall(r'"((?:[^"\\]|\\.)*)"', ob)
        # extract boolean for isCorrect
        # In DecisionOption(id, label, desc, isCorrect, risk, expl, ...)
        bool_match = re.search(r'\b(true|false)\b', ob)
        is_correct = bool_match.group(1).lower() == 'true' if bool_match else False

        if len(str_literals) >= 4:
            opt_id = str_literals[0]
            label = str_literals[1]
            opt_desc = str_literals[2]
            risk = str_literals[3]
            expl = str_literals[4] if len(str_literals) > 4 else ""
            options.append({
                "label": label,
                "text": opt_desc,
                "isCorrect": is_correct,
                "risk": risk,
                "explanation": expl
            })

    all_scenarios.append({
        "number": i,
        "title": title,
        "difficulty": diff,
        "weather": weather,
        "topic": topic,
        "description": desc,
        "prompt": prompt,
        "hazard": hazard,
        "safetyPrinciple": principle_val,
        "recommendedAction": rec,
        "options": options
    })

with open('scratch/all_20_scenarios_clean.json', 'w', encoding='utf-8') as f:
    json.dump(all_scenarios, f, indent=2, ensure_ascii=False)

print(f"Processed {len(all_scenarios)} scenarios cleanly.")
for s in all_scenarios:
    corr = [o['label'] for o in s['options'] if o['isCorrect']]
    print(f"Scenario {s['number']:02d}: {s['title']} ({len(s['options'])} opts, Correct: {corr})")
