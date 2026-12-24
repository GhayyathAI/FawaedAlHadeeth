import json
import hashlib
import urllib.request
from pathlib import Path
from collections import Counter

DB = Path("app/src/main/assets/hadiths.json")
OUT = Path("content/research/workspace/source-match-audit-fawaz-v1.json")

URLS = [
    "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/ara-muslim.min.json",
    "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/ara-muslim.json",
    "https://raw.githubusercontent.com/fawazahmed0/hadith-api/1/editions/ara-muslim.min.json",
    "https://raw.githubusercontent.com/fawazahmed0/hadith-api/1/editions/ara-muslim.json",
]

def download_source():
    errors = []
    for url in URLS:
        try:
            request = urllib.request.Request(
                url, headers={"User-Agent": "FAWAED-AL-HADEETH-Research/1.0"}
            )
            with urllib.request.urlopen(request, timeout=180) as response:
                raw = response.read()
            data = json.loads(raw.decode("utf-8"))
            if not isinstance(data.get("hadiths"), list):
                raise ValueError("بنية المصدر لا تحتوي قائمة hadiths.")
            print("تم جلب المصدر:", url)
            return data, url
        except Exception as exc:
            errors.append(f"{url}: {exc}")
    raise SystemExit("تعذر جلب المصدر:\n" + "\n".join(errors))

def normalize(text):
    text = text or ""
    for ch in (
        "\u064b", "\u064c", "\u064d", "\u064e", "\u064f",
        "\u0650", "\u0651", "\u0652", "\u0653", "\u0654",
        "\u0655", "\u0656", "\u0657", "\u0658", "\u0659",
        "\u065a", "\u065b", "\u065c", "\u065d", "\u065e",
        "\u065f", "\u0670", "\u0640"
    ):
        text = text.replace(ch, "")
    for a in "إأآٱ":
        text = text.replace(a, "ا")
    text = text.replace("ى", "ي")
    return " ".join(text.split())

def ref_key(ref):
    if not isinstance(ref, dict):
        return None
    if "book" not in ref or "hadith" not in ref:
        return None
    return f'{ref["book"]}:{ref["hadith"]}'

def main():
    if not DB.exists():
        raise SystemExit("قاعدة التطبيق غير موجودة.")

    app = json.loads(DB.read_text(encoding="utf-8"))
    records = app.get("hadiths", [])
    by_id = {h.get("id"): h for h in records if isinstance(h, dict)}

    missing_ids = [i for i in range(1, 3001) if i not in by_id]
    if missing_ids:
        raise SystemExit(f"سجلات التطبيق ناقصة: {missing_ids[:20]}")

    source, source_url = download_source()
    source_rows = source["hadiths"]

    source_map = {}
    duplicate_source_refs = []
    invalid_source_refs = []

    for item in source_rows:
        key = ref_key(item.get("reference"))
        if not key:
            invalid_source_refs.append(item.get("reference"))
            continue

        if key in source_map:
            duplicate_source_refs.append({
                "reference": key,
                "hadithnumber": item.get("hadithnumber"),
                "arabicnumber": item.get("arabicnumber")
            })
            continue

        source_map[key] = item

    counts = Counter()
    results = []

    for rid in range(1, 3001):
        h = by_id[rid]
        key = ref_key(h.get("sourceReference"))

        result = {
            "id": rid,
            "appReference": h.get("reference"),
            "candidateSourceReference": h.get("sourceReference"),
            "sourceHadithNumber": None,
            "sourceArabicNumber": None,
            "sourceUrl": source_url,
            "textSha256": None,
            "status": None,
            "approvedForPublication": False
        }

        if not key:
            status = "missing_source_reference"
        else:
            candidate = source_map.get(key)
            if candidate is None:
                status = "source_reference_not_found"
            elif not candidate.get("text"):
                status = "source_text_empty"
            else:
                app_text = normalize(h.get("text", ""))
                source_text = normalize(candidate.get("text", ""))
                result["sourceHadithNumber"] = candidate.get("hadithnumber")
                result["sourceArabicNumber"] = candidate.get("arabicnumber")
                result["textSha256"] = hashlib.sha256(
                    source_text.encode("utf-8")
                ).hexdigest()

                status = (
                    "exact_text_match"
                    if app_text == source_text
                    else "text_mismatch"
                )

        result["status"] = status
        counts[status] += 1
        results.append(result)

    report = {
        "project": "FAWAED AL HADEETH",
        "auditType": "source_reference_and_original_text_comparison",
        "source": {
            "repository": "https://github.com/fawazahmed0/hadith-api",
            "edition": "ara-muslim",
            "version": "1",
            "downloadedFrom": source_url,
            "license": "Unlicense",
            "licenseUrl": "https://github.com/fawazahmed0/hadith-api/blob/1/LICENSE"
        },
        "normalization": [
            "إزالة التشكيل والتطويل",
            "توحيد صور الألف",
            "توحيد الألف المقصورة والياء",
            "توحيد المسافات"
        ],
        "totalAppRecords": 3000,
        "sourceRows": len(source_rows),
        "sourceRowsWithInvalidReferences": len(invalid_source_refs),
        "duplicateSourceReferences": duplicate_source_refs,
        "invalidSourceReferences": invalid_source_refs,
        "counts": dict(counts),
        "approvedForPublication": 0,
        "thisAuditDoesNotVerifyCommentaryOrBenefits": True,
        "databaseModified": False,
        "apkBuilt": False,
        "records": results
    }

    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(
        json.dumps(report, ensure_ascii=False, indent=2),
        encoding="utf-8"
    )
    json.loads(OUT.read_text(encoding="utf-8"))

    print("\nنتيجة المقابلة:")
    for status, count in sorted(counts.items()):
        print(f"- {status}: {count}")
    print("\nالتقرير:", OUT)
    print("لم تتغير قاعدة التطبيق ولم يُبن APK.")

if __name__ == "__main__":
    main()
