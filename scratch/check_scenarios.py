import json

with open('scratch/scenarios_dump.json', 'r', encoding='utf-8') as f:
    data = json.load(f)

print(f"Total Scenarios: {len(data)}")
for s in data:
    correct_opt = [o['label'] for o in s['options'] if o['is_correct']]
    print(f"#{s['num']:02d} [{s['difficulty']}] {s['title']} -> Correct: {correct_opt}")
