"""Extract the simulation questions from ChatScenarios.kt (+ Sim40Scenarios.kt if present) into JSON.

Usage: python -I extract_scenarios.py <ChatScenarios.kt> <out.json>
"""
import re, json, sys


def load(path):
    import os
    src = open(path, encoding='utf-8').read()
    extra = os.path.join(os.path.dirname(path), 'Sim40Scenarios.kt')
    if os.path.exists(extra):
        src += '\n' + open(extra, encoding='utf-8').read()
    return parse(src)


def parse(src):
    def field(block, name):
        m = re.search(r'\b' + name + r'\s*=\s*"((?:[^"\\]|\\.)*)"', block)
        return m.group(1).replace('\\"', '"') if m else ""
    out = []
    for m in re.finditer(r'val scenario(\d\d) = SimulationScenario\((.*?)\n    \)\n', src, re.S):
        b = m.group(2)
        opts_block = b[b.index('options = listOf('):]
        opts = []
        for om in re.finditer(r'DecisionOption\((.*?)\n            \)', opts_block, re.S):
            ob = om.group(1)
            opts.append({k: field(ob, k) for k in ('id', 'label', 'description', 'explanation', 'riskLevel')} | {'isCorrect': 'isCorrect = true' in ob})
        hz = re.search(r'hazards = listOf\((.*?)\)', b, re.S)
        out.append({
            'scenarioNumber': int(m.group(1)), 'id': field(b, 'id'), 'simId': field(b, 'simId'), 'title': field(b, 'title'),
            'weather': field(b, 'weather'), 'roadGrip': field(b, 'roadGripReduction'), 'description': field(b, 'description'),
            'hazards': re.findall(r'"((?:[^"\\]|\\.)*)"', hz.group(1)) if hz else [],
            'prompt': field(b, 'prompt'), 'options': opts,
            'hazardIdentified': field(b, 'hazardIdentified'), 'safetyPrinciple': field(b, 'safetyPrinciple'),
            'recommendedAction': field(b, 'recommendedAction'), 'legalReference': field(b, 'legalReference'),
        })
    assert len(out) >= 20, len(out)
    assert len({s['scenarioNumber'] for s in out}) == len(out), 'duplicate scenario numbers'
    assert len({s['id'] for s in out}) == len(out), 'duplicate scenario ids'
    sims = [s['simId'] for s in out if s['simId']]
    assert len(set(sims)) == len(sims), 'a SIM id is linked to more than one scenario'
    for s in out:
        assert sum(o['isCorrect'] for o in s['options']) == 1, s['id']
    return out


if __name__ == "__main__":
    out = load(sys.argv[1])
    json.dump(out, open(sys.argv[2], 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
    print('ok', len(out))
