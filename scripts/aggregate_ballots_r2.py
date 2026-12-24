#!/usr/bin/env python3
import json, os
from collections import Counter, defaultdict

ROOT = "/home/alex/.t3/scratch/2026-12-24-goal-i-m-going-to-5a3291f1"
OUT = f"{ROOT}/reviews/blind_round2"
BDIR = f"{OUT}/ballots"

with open(f"{OUT}/secret_judge_maps.json") as f:
    secret = json.load(f)
with open(f"{OUT}/source_slot_map.json") as f:
    source_map = json.load(f)

votes = Counter()
scores = defaultdict(list)
axis = defaultdict(lambda: defaultdict(list))
details = []
errors = []

for j in range(1, 7):
    key = f"judge_{j}"
    p = f"{BDIR}/{key}.json"
    if not os.path.exists(p):
        errors.append(f"Missing ballot file {p}")
        continue
    raw = open(p).read().strip()
    if raw.startswith("```"):
        raw = raw.split("\n", 1)[1].rsplit("```", 1)[0]
    b = json.loads(raw)
    perm = secret[key]
    raw_pick = b.get("pick") or b.get("winner") or b.get("choice")
    pick_label = str(raw_pick).strip().upper()[:1]
    orig_slot = perm.get(pick_label)
    variant = source_map[orig_slot]
    votes[variant] += 1
    per_variant = {}
    for entry in b.get("scores", []):
        lbl = str(entry.get("label", "")).strip().upper()[:1]
        if lbl in perm:
            v = source_map[perm[lbl]]
            for k in ("design", "usability", "slop_freedom", "overall"):
                if isinstance(entry.get(k), (int, float)):
                    axis[v][k].append(float(entry[k]))
            nums = [float(entry[k]) for k in ("design", "usability", "slop_freedom", "overall") if isinstance(entry.get(k), (int, float))]
            scores[v].append(sum(nums) / len(nums) if nums else 5.0)
            per_variant[v] = {k: entry.get(k) for k in ("design", "usability", "slop_freedom", "overall")}
    details.append({
        "judge": key, "perceived_pick": pick_label, "true_variant": variant,
        "why": b.get("why") or b.get("reason") or "",
        "winner_strengths": b.get("strengths") or [],
        "winner_flaws": b.get("flaws") or [],
        "per_variant_scores": per_variant,
    })

variants = [f"r2_{i}" for i in range(1, 7)]
avg_overall = {v: (round(sum(axis[v]["overall"]) / len(axis[v]["overall"]), 2) if axis[v]["overall"] else 0.0) for v in variants}
ranked = sorted(variants, key=lambda v: (votes[v], avg_overall[v]), reverse=True)
winner = ranked[0]

def av(v, k):
    return round(sum(axis[v][k]) / len(axis[v][k]), 2) if axis[v][k] else 0.0

summary = {
    "winner_variant": winner,
    "votes": {v: votes[v] for v in variants},
    "avg_overall": avg_overall,
    "avg_design": {v: av(v, "design") for v in variants},
    "avg_usability": {v: av(v, "usability") for v in variants},
    "avg_slop_freedom": {v: av(v, "slop_freedom") for v in variants},
    "ranking": ranked,
    "ballots": details,
}
with open(f"{OUT}/summary.json", "w") as f:
    json.dump(summary, f, indent=2)

lines = ["# Round-2 Blind Tournament Results — Prism 2.0 (6 zero-context blind judges, 24 screenshots each, shuffled labels)", "",
         "| Variant | 1st-choice votes | Avg Design | Avg Usability | Avg Slop-freedom (10=clean) | Avg Overall | Rank |",
         "|---|---|---|---|---|---|---|"]
for rank, v in enumerate(ranked, 1):
    lines.append(f"| {v} | {votes[v]} | {av(v,'design')} | {av(v,'usability')} | {av(v,'slop_freedom')} | {avg_overall[v]} | {rank} |")
lines += ["", f"**Winner: {winner}**", "", "## Individual blind ballots (unblinded after collection)", ""]
for d in details:
    lines.append(f"### {d['judge']} — picked **{d['true_variant']}** (their label {d['perceived_pick']})")
    lines.append(d["why"])
    lines.append("- Strengths: " + "; ".join(str(x) for x in d["winner_strengths"]))
    lines.append("- Flaws to fix: " + "; ".join(str(x) for x in d["winner_flaws"]))
    lines.append("")
with open(f"{OUT}/RESULTS.md", "w") as f:
    f.write("\n".join(lines))
print(json.dumps({"winner": winner, "votes": summary["votes"], "avg_overall": avg_overall, "avg_design": summary["avg_design"], "avg_usability": summary["avg_usability"], "avg_slop_freedom": summary["avg_slop_freedom"]}, indent=2))
if errors:
    print("ERRORS:", errors)
