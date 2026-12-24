import json
from pathlib import Path
from collections import Counter

DB = Path("app/src/main/assets/hadiths.json")
OUT = Path("content/research/workspace")
TOTAL = 3000
SIZE = 200

ELEMENTS = {
    "book_and_reference": ("book", "reference"),
    "original_text": ("text",),
    "narrator": ("narrator",),
    "general_explanation": ("summary",),
    "vocabulary": ("vocabulary",),
    "benefits_with_evidence": ("benefits",),
    "lessons": ("lessons",),
    "scholarly_commentary": ("scholars",),
    "documentation_and_takhrij": ("references",)
}

PLACEHOLDERS = (
    "قيد التوثيق", "قيد التحقق", "للمراجعة",
    "لم يعتمد", "لم يُعتمد", "نص أولي",
    "غير موثق", "الكتاب قيد التوثيق"
)

def state(record, keys):
    values = [record.get(k) for k in keys]
    if any(v is None or v == "" or v == [] for v in values):
        return "missing"
    text = json.dumps(values, ensure_ascii=False)
    if any(p in text for p in PLACEHOLDERS):
        return "needs_review"
    return "present_unverified"

def main():
    if not DB.exists():
        raise SystemExit("قاعدة البيانات غير موجودة.")

    root = json.loads(DB.read_text(encoding="utf-8"))
    source = root.get("hadiths", []) if isinstance(root, dict) else root

    by_id = {}
    for h in source:
        if isinstance(h, dict) and isinstance(h.get("id"), int):
            if h["id"] in by_id:
                raise SystemExit(f"معرّف مكرر: {h['id']}")
            by_id[h["id"]] = h

    missing = [i for i in range(1, TOTAL + 1) if i not in by_id]
    if missing:
        raise SystemExit(f"سجلات ناقصة: {missing[:20]}")

    OUT.mkdir(parents=True, exist_ok=True)
    counts = {k: Counter() for k in ELEMENTS}
    packets = []

    for packet_no in range(1, 16):
        start = (packet_no - 1) * SIZE + 1
        end = packet_no * SIZE
        records = []

        for rid in range(start, end + 1):
            h = by_id[rid]
            statuses = {
                name: state(h, keys)
                for name, keys in ELEMENTS.items()
            }

            for name, status in statuses.items():
                counts[name][status] += 1

            records.append({
                "id": rid,
                "collection": h.get("collection", "صحيح مسلم"),
                "candidateBook": h.get("book"),
                "candidateReference": h.get("reference"),
                "candidateInBookReference": h.get("inBookReference"),
                "candidateSourceReference": h.get("sourceReference"),
                "candidateSourceUrl": h.get("sourceUrl"),
                "originalText": h.get("text", ""),
                "existingContent": {
                    "narrator": h.get("narrator"),
                    "explanation": h.get("summary"),
                    "vocabulary": h.get("vocabulary", []),
                    "benefits": h.get("benefits", []),
                    "lessons": h.get("lessons", []),
                    "scholars": h.get("scholars", []),
                    "references": h.get("references", [])
                },
                "elementStatus": statuses,
                "researchStatus": "not_researched",
                "sourceChecks": [],
                "researchNotes": [],
                "reviewerNotes": [],
                "approvedForPublication": False
            })

        filename = f"packet-{packet_no:02d}-ids-{start}-{end}.json"
        packet = {
            "project": "FAWAED AL HADEETH",
            "packet": packet_no,
            "range": {"startId": start, "endId": end},
            "count": len(records),
            "status": "research_queue_not_researched",
            "approvedForPublication": False,
            "hadiths": records
        }

        path = OUT / filename
        path.write_text(
            json.dumps(packet, ensure_ascii=False, indent=2),
            encoding="utf-8"
        )
        json.loads(path.read_text(encoding="utf-8"))
        packets.append(filename)

    master = {
        "project": "FAWAED AL HADEETH",
        "targetCount": TOTAL,
        "packetCount": len(packets),
        "packetSize": SIZE,
        "packets": packets,
        "elementCounts": {k: dict(v) for k, v in counts.items()},
        "approvedForPublication": 0,
        "researchActuallyCompleted": False,
        "databaseModified": False,
        "apkBuilt": False
    }

    (OUT / "master-index-1-3000.json").write_text(
        json.dumps(master, ensure_ascii=False, indent=2),
        encoding="utf-8"
    )

    report = {
        "totalRecords": TOTAL,
        "packetsCreated": len(packets),
        "elementCounts": {k: dict(v) for k, v in counts.items()},
        "approvedForPublication": 0,
        "databaseModified": False,
        "apkBuilt": False
    }

    (OUT / "workspace-audit-1-3000.json").write_text(
        json.dumps(report, ensure_ascii=False, indent=2),
        encoding="utf-8"
    )

    print("نجح إنشاء مساحة البحث.")
    print("السجلات: 3000")
    print("الحزم: 15 × 200")
    print("المجلد:", OUT)
    print("قاعدة التطبيق لم تتغير.")
    print("لم يُبن APK.")

if __name__ == "__main__":
    main()
