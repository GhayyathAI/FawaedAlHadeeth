import json
import argparse
from pathlib import Path
from collections import Counter

ROOT = Path(".")
DB = ROOT / "app/src/main/assets/hadiths.json"
OUT = ROOT / "content/research/batches"

parser = argparse.ArgumentParser()
parser.add_argument("--batch", type=int, required=True)
args = parser.parse_args()

batch = args.batch
if not 1 <= batch <= 15:
    raise SystemExit("رقم الدفعة يجب أن يكون من 1 إلى 15.")

start_id = (batch - 1) * 200 + 1
end_id = batch * 200

work_file = OUT / f"batch-{batch:02d}-worklist.json"
audit_file = OUT / f"batch-{batch:02d}-audit.json"

if work_file.exists() or audit_file.exists():
    raise SystemExit("ملفات هذه الدفعة موجودة؛ أوقفت العملية لحماية العمل السابق.")

if not DB.exists():
    raise SystemExit("لم يتم العثور على قاعدة الأحاديث.")

root = json.loads(DB.read_text(encoding="utf-8"))
hadiths = root.get("hadiths", []) if isinstance(root, dict) else root

if not isinstance(hadiths, list):
    raise SystemExit("بنية قاعدة الأحاديث غير متوقعة.")

by_id = {}
for h in hadiths:
    if isinstance(h, dict) and isinstance(h.get("id"), int):
        by_id[h["id"]] = h

expected = set(range(start_id, end_id + 1))
selected_ids = expected.intersection(by_id)

if selected_ids != expected:
    missing = sorted(expected - selected_ids)
    raise SystemExit(
        f"توقفت لحماية البيانات: عدد السجلات غير الموجودة {len(missing)}. "
        f"أول المعرفات المفقودة: {missing[:20]}"
    )

required = {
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
    "قيد التوثيق", "للمراجعة", "لم يعتمد",
    "لم يُعتمد", "نص أولي", "غير موثق"
)

def valid(value):
    if value is None or value == "" or value == []:
        return False
    if isinstance(value, str):
        return not any(p in value for p in placeholders)
    if isinstance(value, list):
        return len(value) > 0
    return True

def missing_fields(h):
    missing = []
    for label, keys in required.items():
        if not all(valid(h.get(k)) for k in keys):
            missing.append(label)
    return missing

# اجمع الملاحظات البحثية السابقة دون تعديلها.
note_index = {}

def walk(obj, filename):
    if isinstance(obj, dict):
        rid = obj.get("id")
        research_keys = {
            "narrator", "explanation", "summary", "vocabulary",
            "benefits", "lessons", "scholars", "references",
            "scholarlyCommentary", "researchNotes", "classification"
        }
        if isinstance(rid, int) and research_keys.intersection(obj):
            note_index.setdefault(rid, []).append({
                "sourceFile": filename,
                "entry": obj
            })
        for value in obj.values():
            walk(value, filename)
    elif isinstance(obj, list):
        for value in obj:
            walk(value, filename)

for file in Path("content/research").rglob("*.json"):
    if file in (work_file, audit_file):
        continue
    try:
        data = json.loads(file.read_text(encoding="utf-8"))
        walk(data, str(file))
    except Exception as exc:
        print(f"تحذير: تعذر قراءة {file}: {exc}")

items = []
missing_counter = Counter()
complete_count = 0
empty_text_count = 0

for rid in range(start_id, end_id + 1):
    h = by_id[rid]
    missing = missing_fields(h)

    if not valid(h.get("text")):
        empty_text_count += 1

    if not missing:
        complete_count += 1

    missing_counter.update(missing)

    items.append({
        "id": rid,
        "collection": h.get("collection", "صحيح مسلم"),
        "book": h.get("book"),
        "reference": h.get("reference"),
        "inBookReference": h.get("inBookReference"),
        "text": h.get("text"),
        "sourceReference": h.get("sourceReference"),
        "sourceUrl": h.get("sourceUrl"),
        "existingContent": {
            "narrator": h.get("narrator"),
            "explanation": h.get("summary"),
            "vocabulary": h.get("vocabulary", []),
            "benefits": h.get("benefits", []),
            "lessons": h.get("lessons", []),
            "scholars": h.get("scholars", []),
            "references": h.get("references", [])
        },
        "priorResearch": note_index.get(rid, []),
        "missingElements": missing,
        "researchStatus": (
            "مكتمل مبدئيًا ويحتاج مراجعة"
            if not missing else "يحتاج استكمال البحث والتوثيق"
        ),
        "approvedForPublication": False
    })

manifest = {
    "project": "FAWAED AL HADEETH",
    "batch": batch,
    "range": {"startId": start_id, "endId": end_id},
    "targetCount": 200,
    "actualCount": len(items),
    "requiredElements": list(required.keys()),
    "policy": {
        "preserveOriginalDatabase": True,
        "neverInventScholarlyQuotes": True,
        "neverInventPageNumbers": True,
        "neverGuessNarrators": True,
        "neverMarkUnverifiedAsApproved": True,
        "preservePreviousResearch": True
    },
    "hadiths": items
}

audit = {
    "batch": batch,
    "range": f"{start_id}-{end_id}",
    "total": len(items),
    "recordsWithAllNineFields": complete_count,
    "recordsNeedingResearch": len(items) - complete_count,
    "recordsWithMissingOriginalText": empty_text_count,
    "missingElementsCount": dict(missing_counter),
    "previousResearchRecordsFound": sum(
        1 for h in items if h["priorResearch"]
    ),
    "approvedForPublication": 0,
    "databaseModified": False,
    "apkBuilt": False
}

work_file.write_text(
    json.dumps(manifest, ensure_ascii=False, indent=2),
    encoding="utf-8"
)
audit_file.write_text(
    json.dumps(audit, ensure_ascii=False, indent=2),
    encoding="utf-8"
)

# تحقق من سلامة الملفين بعد الكتابة.
json.loads(work_file.read_text(encoding="utf-8"))
json.loads(audit_file.read_text(encoding="utf-8"))

print("نجحت تهيئة الدفعة رقم:", batch)
print("النطاق:", start_id, "-", end_id)
print("عدد السجلات:", len(items))
print("السجلات المكتملة مبدئيًا:", complete_count)
print("السجلات التي تحتاج بحثًا:", len(items) - complete_count)
print("ملاحظات سابقة جُمعت:", audit["previousResearchRecordsFound"])
print("ملف العمل:", work_file)
print("تقرير التدقيق:", audit_file)
print("لم تتغير قاعدة الأحاديث ولم يُبن APK.")
