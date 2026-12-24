import json
import argparse
from pathlib import Path
from collections import Counter

DB = Path("app/src/main/assets/hadiths.json")
OUT = Path("content/research/batches")

parser = argparse.ArgumentParser()
parser.add_argument("--batch", type=int, required=True)
args = parser.parse_args()

batch = args.batch
if not 1 <= batch <= 15:
    raise SystemExit("رقم الدفعة يجب أن يكون بين 1 و15.")

start_id = (batch - 1) * 200 + 1
end_id = batch * 200

if not DB.exists():
    raise SystemExit("قاعدة الأحاديث غير موجودة.")

root = json.loads(DB.read_text(encoding="utf-8"))
hadiths = root.get("hadiths", []) if isinstance(root, dict) else root

if not isinstance(hadiths, list):
    raise SystemExit("بنية قاعدة البيانات غير متوقعة.")

by_id = {}
for h in hadiths:
    if isinstance(h, dict) and isinstance(h.get("id"), int):
        if h["id"] in by_id:
            raise SystemExit(f"معرّف مكرر: {h['id']}")
        by_id[h["id"]] = h

missing_ids = [i for i in range(start_id, end_id + 1) if i not in by_id]
if missing_ids:
    raise SystemExit(f"سجلات مفقودة: {missing_ids[:20]}")

elements = {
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
    "نص أولي", "غير موثق", "يضاف لاحقًا", "يُضاف لاحقًا",
    "بحاجة إلى مراجعة", "يحتاج إلى مراجعة"
)

def strings(value):
    if isinstance(value, str):
        yield value
    elif isinstance(value, dict):
        for v in value.values():
            yield from strings(v)
    elif isinstance(value, list):
        for v in value:
            yield from strings(v)

def state(h, keys):
    values = [h.get(k) for k in keys]

    if any(v is None or v == "" or v == [] for v in values):
        return "missing"

    all_text = " ".join(strings(values)).strip()
    if any(p in all_text for p in placeholders):
        return "needs_review"

    # وجود المحتوى لا يثبت صحته أو صحة نسبته إلى مصدر.
    return "present_unverified"

items = []
counts = {name: Counter() for name in elements}
record_counts = Counter()

for rid in range(start_id, end_id + 1):
    h = by_id[rid]
    statuses = {}

    for name, keys in elements.items():
        result = state(h, keys)
        statuses[name] = result
        counts[name][result] += 1

    record_state = (
        "contains_missing_elements"
        if "missing" in statuses.values()
        else "contains_content_needing_review"
        if "needs_review" in statuses.values()
        else "content_present_but_unverified"
    )
    record_counts[record_state] += 1

    items.append({
        "id": rid,
        "elementStatus": statuses,
        "recordStatus": record_state,
        "approvedForPublication": False
    })

report = {
    "project": "FAWAED AL HADEETH",
    "batch": batch,
    "range": {"startId": start_id, "endId": end_id},
    "total": len(items),
    "classification": {
        "missing": "الحقل غير موجود أو فارغ.",
        "needs_review": "المحتوى يتضمن عبارة تدل على أنه أولي أو غير مكتمل.",
        "present_unverified": "المحتوى موجود، لكن وجوده وحده لا يثبت صحته علميًا.",
        "verified": "لا يمنح هذا المدقق هذه الحالة آليًا."
    },
    "elementCounts": {
        name: {
            "missing": counts[name]["missing"],
            "needs_review": counts[name]["needs_review"],
            "present_unverified": counts[name]["present_unverified"],
            "verified": 0
        }
        for name in elements
    },
    "recordCounts": dict(record_counts),
    "approvedForPublication": 0,
    "databaseModified": False,
    "apkBuilt": False,
    "hadiths": items
}

target = OUT / f"batch-{batch:02d}-audit-v2.json"
target.write_text(
    json.dumps(report, ensure_ascii=False, indent=2),
    encoding="utf-8"
)
json.loads(target.read_text(encoding="utf-8"))

print("اكتمل التدقيق التفصيلي للدفعة:", batch)
print("عدد السجلات:", len(items))
print("توزيع العناصر:")
for name, values in report["elementCounts"].items():
    print(
        f"- {name}: "
        f"مفقود {values['missing']} | "
        f"يحتاج مراجعة {values['needs_review']} | "
        f"موجود دون تحقق {values['present_unverified']}"
    )
print("التقرير:", target)
print("لم تتغير قاعدة الأحاديث أو ملفات العمل، ولم يُبن APK.")
