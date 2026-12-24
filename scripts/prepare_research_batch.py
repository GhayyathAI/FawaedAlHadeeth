import json
import argparse
from pathlib import Path

parser = argparse.ArgumentParser()
parser.add_argument("--start-id", type=int, default=2)
parser.add_argument("--count", type=int, default=100)
args = parser.parse_args()

source = Path("app/src/main/assets/hadiths.json")
output = Path("content/research/batch-01-worklist.json")

if not source.exists():
    raise SystemExit("لم أجد ملف hadiths.json؛ أوقفنا العملية دون تعديل.")

if output.exists():
    raise SystemExit("ملف الدفعة الأولى موجود مسبقًا؛ لم أستبدله حفاظًا على العمل.")

root = json.loads(source.read_text(encoding="utf-8"))
hadiths = root.get("hadiths", [])

required = {
    "book_and_reference": ("book", "reference"),
    "original_text": ("text",),
    "narrator": ("narrator",),
    "explanation": ("summary",),
    "vocabulary": ("vocabulary",),
    "benefits_with_evidence": ("benefits",),
    "lessons": ("lessons",),
    "scholarly_commentary": ("scholars",),
    "documentation_and_references": ("references",),
}

def missing_fields(h):
    missing = []
    for label, keys in required.items():
        for key in keys:
            value = h.get(key)
            if value is None or value == "" or value == []:
                missing.append(label)
                break
            if isinstance(value, str) and any(
                marker in value for marker in
                ("قيد التوثيق", "للمراجعة", "لم يُعتمد", "لم يعتمد")
            ):
                missing.append(label)
                break
    return list(dict.fromkeys(missing))

selected = [
    h for h in sorted(hadiths, key=lambda x: x.get("id", 0))
    if h.get("id", 0) >= args.start_id and missing_fields(h)
][:args.count]

if not selected:
    raise SystemExit("لم يتم العثور على أحاديث ناقصة ضمن النطاق المحدد.")

items = []
for h in selected:
    items.append({
        "id": h.get("id"),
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
        "missingElements": missing_fields(h),
        "researchStatus": "لم يبدأ البحث والتوثيق"
    })

manifest = {
    "project": "FAWAED AL HADEETH",
    "batch": 1,
    "targetCount": args.count,
    "actualCount": len(items),
    "startId": args.start_id,
    "requiredElements": list(required.keys()),
    "policy": "لا تملأ أي عنصر بالتخمين. كل معلومة علمية يجب أن ترتبط بمصدر وموضع قابل للتحقق. لا تعتمد الدفعة قبل المراجعة.",
    "hadiths": items
}

output.write_text(
    json.dumps(manifest, ensure_ascii=False, indent=2),
    encoding="utf-8"
)

print("تم تجهيز ملف عمل الدفعة الأولى.")
print("عدد الأحاديث:", len(items))
print("النطاق:", items[0]["id"], "إلى", items[-1]["id"])
print("الملف:", output)
print("تنبيه: هذا ملف بحث وتجهيز، وليس محتوى علميًا معتمدًا.")
