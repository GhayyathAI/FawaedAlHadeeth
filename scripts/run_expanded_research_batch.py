import json, argparse
from pathlib import Path
from collections import Counter

p = argparse.ArgumentParser()
p.add_argument("--start", type=int, required=True)
p.add_argument("--end", type=int, required=True)
p.add_argument("--label", required=True)
a = p.parse_args()

db = Path("app/src/main/assets/hadiths.json")
out = Path("content/research/batches")
out.mkdir(parents=True, exist_ok=True)

work = out / f"{a.label}-worklist-{a.start}-{a.end}.json"
audit = out / f"{a.label}-audit-{a.start}-{a.end}.json"

if work.exists() or audit.exists():
    raise SystemExit("توقفت حمايةً لأي ملفات بحث سابقة.")

data = json.loads(db.read_text(encoding="utf-8"))
hadiths = data.get("hadiths", [])
by_id = {h["id"]: h for h in hadiths if isinstance(h.get("id"), int)}

ids = list(range(a.start, a.end + 1))
missing = [i for i in ids if i not in by_id]
if missing:
    raise SystemExit(f"سجلات غير موجودة: {missing[:20]}")

names = {
    "book_and_reference": ("book", "reference"),
    "original_text": ("text",),
    "narrator": ("narrator",),
    "explanation": ("summary",),
    "vocabulary": ("vocabulary",),
    "benefits_with_evidence": ("benefits",),
    "lessons": ("lessons",),
    "scholarly_commentary": ("scholars",),
    "documentation_and_references": ("references",)
}
placeholders = (
    "قيد التوثيق", "للمراجعة", "لم يعتمد", "لم يُعتمد",
    "نص أولي", "غير موثق", "قيد التحقق"
)

def state(h, keys):
    vals = [h.get(k) for k in keys]
    if any(v is None or v == "" or v == [] for v in vals):
        return "missing"
    s = json.dumps(vals, ensure_ascii=False)
    if any(x in s for x in placeholders):
        return "needs_review"
    return "present_unverified"

records = []
counts = {k: Counter() for k in names}

for i in ids:
    h = by_id[i]
    statuses = {}
    for name, keys in names.items():
        statuses[name] = state(h, keys)
        counts[name][statuses[name]] += 1

    records.append({
        "id": i,
        "collection": h.get("collection", "صحيح مسلم"),
        "candidateReference": h.get("reference"),
        "candidateSourceReference": h.get("sourceReference"),
        "sourceUrlCandidate": h.get("sourceUrl"),
        "originalText": h.get("text"),
        "existingContent": {
            "book": h.get("book"),
            "narrator": h.get("narrator"),
            "summary": h.get("summary"),
            "vocabulary": h.get("vocabulary", []),
            "benefits": h.get("benefits", []),
            "lessons": h.get("lessons", []),
            "scholars": h.get("scholars", []),
            "references": h.get("references", [])
        },
        "elementStatus": statuses,
        "approvedForPublication": False
    })

manifest = {
    "project": "FAWAED AL HADEETH",
    "batch": a.label,
    "range": {"startId": a.start, "endId": a.end},
    "count": len(records),
    "status": "research_worklist_preliminary",
    "approvedForPublication": False,
    "policy": {
        "preserveOriginalDatabase": True,
        "neverInventSources": True,
        "neverInventScholarlyQuotes": True,
        "neverGuessNarrators": True,
        "neverApproveUnverifiedContent": True
    },
    "hadiths": records
}

report = {
    "batch": a.label,
    "range": f"{a.start}-{a.end}",
    "total": len(records),
    "elementCounts": {
        k: dict(v) for k, v in counts.items()
    },
    "approvedForPublication": 0,
    "databaseModified": False,
    "apkBuilt": False
}

work.write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding="utf-8")
audit.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")

json.loads(work.read_text(encoding="utf-8"))
json.loads(audit.read_text(encoding="utf-8"))

print("اكتملت تهيئة المجموعة:", a.start, "-", a.end)
print("عدد السجلات:", len(records))
print("ملف العمل:", work)
print("تقرير التدقيق:", audit)
print("لم تتغير قاعدة الأحاديث ولم يُبن APK.")
