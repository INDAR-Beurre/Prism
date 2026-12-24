#!/usr/bin/env python3
import json, os
from collections import Counter, defaultdict

ROOT = "/home/alex/.t3/scratch/2026-12-24-goal-i-m-going-to-5a3291f1"
OUT = f"{ROOT}/reviews/blind_round1"
BDIR = f"{OUT}/ballots"

with open(f"{OUT}/secret_judge_maps.json") as f:
    secret = json.load(f)
with open(f"{OUT}/source_slot_map.json") as f:
    source_map = json.load(f)

votes = Counter()
scores = defaultdict(list)
details = []
errors = []

for j in range(1, 7):
    key = f"judge_{j}"
    p = f"{BDIR}/{key}.json"
    if not os.path.exists(p):
        errors.append(f"Missing ballot file {p}")
        continue
    raw = open(p).read()
    # tolerate markdown fences around json
    s = raw.strip()
    if s.startswith("```"):
        s = s.split("\n", 1)[1]
        s = s.rsplit("```", 1)[0]
    b = json.loads(s)
    perm = secret[key]  # label -> original slot
    raw_pick = b.get("pick") or b.get("winner") or b.get("choice")
    pick_label = str(raw_pick).strip().upper()[:1]
    orig_slot = perm.get(pick_label)
    variant = source_map[orig_slot]
    votes[variant] += 1

    per_label_scores = {}
    for entry in b.get("scores", []):
        lbl = str(entry.get("label", "")).strip().upper()[:1]
        if lbl in perm:
            v = source_map[perm[lbl]]
            vals = [entry.get(k) for k in ("design", "usability", "slop_freedom", "overall")]
            nums = [float(x) for x in vals if isinstance(x, (int, float))]
            avg = sum(nums) / len(nums) if nums else float(entry.get("overall", 5))
            scores[v].append(avg)
            per_label_scores[v] = {k: entry.get(k) for k in ("design", "usability", "slop_freedom", "overall")}

    details.append({
        "judge": key,
        "perceived_pick": pick_label,
        "true_variant": variant,
        "why": b.get("why") or b.get("reason") or "",
        "winner_strengths": b.get("strengths") or b.get("winner_strengths") or [],
        "winner_flaws": b.get("flaws") or b.get("winner_flaws") or [],
        "per_variant_scores": per_label_scores,
    })

variants = [f"v{i}" for i in range(1, 7)]
avg_scores = {v: (round(sum(scores[v]) / len(scores[v]), 2) if scores[v] else 0.0) for v in variants}
ranked = sorted(variants, key=lambda v: (votes[v], avg_scores[v]), reverse=True)
winner = ranked[0]

summary = {
    "winner_variant": winner,
    "votes": {v: votes[v] for v in variants},
    "avg_overall_scores": avg_scores,
    "ranking": ranked,
    "ballots": details,
}
with open(f"{OUT}/summary.json", "w") as f:
    json.dump(summary, f, indent=2)

lines = ["# Blind Variation Tournament — Round 1 Results", "",
         "## Final Vote Tally (6 zero-context blind judges, shuffled labels per judge)", "",
         "| Variant | First-choice votes | Mean score (1–10) | Rank |",
         "|---|---|---|---|"]
for rank, v in enumerate(ranked, 1):
    lines.append(f"| {v} | {votes[v]} | {avg_scores[v]} | {rank} |")
lines += ["", f"**Winner: {winner}**", "", "## Individual blind ballots (unblinded after collection)", ""]
for d in details:
    lines.append(f"### {d['judge']} — picked **{d['true_variant']}** (their label {d['perceived_pick']})")
    lines.append(d["why"])
    lines.append("- Strengths: " + "; ".join(str(x) for x in d["winner_strengths"]))
    lines.append("- Flaws to fix: " + "; ".join(str(x) for x in d["winner_flaws"]))
    lines.append("")

with open(f"{OUT}/RESULTS.md", "w") as f:
    f.write("\n".join(lines))

print(json.dumps({"winner": winner, "votes": summary["votes"], "avg_scores": avg_scores}, indent=2))
if errors:
    print("ERRORS:", errors)
