#!/usr/bin/env python3
"""
Parses official 2026-2027 liturgical calendar text extracts into
app/src/main/assets/lectionary.json, validating every non-deuterocanonical
reading reference against app/src/main/assets/bible_irv_ml.db.

Official sources (NOT scraped from any app):
  - Syro-Malabar Rite: Syro-Malabar Liturgical Calendar (First Set) 2026-2027,
    Commission for Liturgy, Syro-Malabar Major Archiepiscopal Curia, Kakkanad.
    https://www.syromalabarliturgy.org/assets/uploads/pdfs/5ff81-2027-english-panchangam-syro-malabar-church.pdf
  - Latin Rite: Liturgical Calendar (Ordo) 2026-2027,
    Apostolic Vicariate of Northern Arabia (AVONA), Sunday Year B / Weekday Cycle I.
    https://www.avona.org/wp-content/uploads/2026/11/ORDO_2027_Final_Version_03-November_26-3.pdf

Usage:
    python3 tools/import_lectionary.py <syro.txt> <latin.txt> [bible_db] [output_json]

This script lives in tools/ and is NOT shipped inside the Android app.
"""

from __future__ import annotations

import json
import re
import sqlite3
import sys
from pathlib import Path
from typing import Dict, List, Optional, Tuple

DEUTEROCANONICAL = {"TOB", "JDT", "WIS", "SIR", "BAR", "1MA", "2MA"}

# Book abbreviation -> canonical USFM 3-letter code
BOOK_MAP: Dict[str, str] = {
    "gen": "GEN", "gn": "GEN", "genesis": "GEN",
    "ex": "EXO", "exo": "EXO", "exod": "EXO", "exodus": "EXO",
    "lev": "LEV", "lv": "LEV",
    "num": "NUM", "nm": "NUM",
    "deut": "DEU", "dt": "DEU", "deu": "DEU",
    "jos": "JOS", "josh": "JOS",
    "jdg": "JDG", "jg": "JDG", "judg": "JDG",
    "rut": "RUT", "ru": "RUT", "ruth": "RUT",
    "1sam": "1SA", "1sa": "1SA", "1sm": "1SA",
    "2sam": "2SA", "2sa": "2SA", "2sm": "2SA",
    "1kg": "1KI", "1kgs": "1KI", "1ki": "1KI", "1kings": "1KI",
    "2kg": "2KI", "2kgs": "2KI", "2ki": "2KI", "2kings": "2KI",
    "1chr": "1CH", "1ch": "1CH",
    "2chr": "2CH", "2ch": "2CH",
    "ezr": "EZR", "ezra": "EZR",
    "neh": "NEH",
    "est": "EST", "esth": "EST",
    "job": "JOB", "jb": "JOB",
    "ps": "PSA", "psa": "PSA", "pss": "PSA", "psalm": "PSA", "psalms": "PSA",
    "pro": "PRO", "prov": "PRO", "pr": "PRO",
    "ecc": "ECC", "eccl": "ECC", "qoh": "ECC",
    "sng": "SNG", "song": "SNG", "sg": "SNG", "ct": "SNG",
    "is": "ISA", "isa": "ISA", "isaiah": "ISA",
    "jer": "JER", "jr": "JER",
    "lam": "LAM",
    "ez": "EZK", "ezek": "EZK", "ezk": "EZK",
    "dan": "DAN", "dn": "DAN",
    "hos": "HOS", "ho": "HOS",
    "jol": "JOL", "joel": "JOL", "jl": "JOL",
    "am": "AMO", "amo": "AMO", "amos": "AMO",
    "ob": "OBA", "oba": "OBA", "obad": "OBA",
    "jon": "JON", "jonah": "JON",
    "mic": "MIC", "mi": "MIC",
    "nam": "NAM", "nah": "NAM", "na": "NAM",
    "hab": "HAB", "hb": "HAB",
    "zep": "ZEP", "zeph": "ZEP",
    "hag": "HAG", "hg": "HAG",
    "zec": "ZEC", "zech": "ZEC",
    "mal": "MAL",
    # Deuterocanonical
    "tob": "TOB", "tb": "TOB", "tobit": "TOB",
    "jdt": "JDT", "judith": "JDT",
    "wis": "WIS", "ws": "WIS", "wisdom": "WIS",
    "sir": "SIR", "sirach": "SIR", "ecclus": "SIR",
    "bar": "BAR", "baruch": "BAR",
    "1mac": "1MA", "1macc": "1MA", "1ma": "1MA",
    "2mac": "2MA", "2macc": "2MA", "2ma": "2MA",
    # New Testament
    "mt": "MAT", "mat": "MAT", "matt": "MAT", "matthew": "MAT",
    "mk": "MRK", "mrk": "MRK", "mark": "MRK",
    "lk": "LUK", "luk": "LUK", "luke": "LUK",
    "jn": "JHN", "jhn": "JHN", "john": "JHN",
    "act": "ACT", "acts": "ACT",
    "rom": "ROM", "rm": "ROM",
    "1cor": "1CO", "1co": "1CO",
    "2cor": "2CO", "2co": "2CO",
    "gal": "GAL", "ga": "GAL",
    "eph": "EPH",
    "phi": "PHP", "phil": "PHP", "php": "PHP",
    "col": "COL",
    "1th": "1TH", "1thess": "1TH", "1thes": "1TH",
    "2th": "2TH", "2thess": "2TH", "2thes": "2TH",
    "1tim": "1TI", "1ti": "1TI", "1tm": "1TI",
    "2tim": "2TI", "2ti": "2TI", "2tm": "2TI",
    "tit": "TIT", "ti": "TIT", "titus": "TIT",
    "phm": "PHM", "phlm": "PHM", "philem": "PHM",
    "heb": "HEB",
    "jas": "JAS", "jm": "JAS", "jam": "JAS", "james": "JAS",
    "1pt": "1PE", "1pet": "1PE", "1pe": "1PE",
    "2pt": "2PE", "2pet": "2PE", "2pe": "2PE",
    "1jn": "1JN", "1jhn": "1JN",
    "2jn": "2JN", "2jhn": "2JN",
    "3jn": "3JN", "3jhn": "3JN",
    "jud": "JUD", "jude": "JUD",
    "rev": "REV", "rv": "REV", "apoc": "REV",
}

# Season Malayalam translations matching Syro-Malabar & Latin liturgical terminology
SEASON_ML_MAP = [
    ("Annunciation", "മംഗളവാർത്തക്കാലം"),
    ("Nativity", "പിറവിക്കാലം"),
    ("Christmas", "ക്രിസ്മസ് കാലം"),
    ("Epiphany", "ദനഹാക്കാലം"),
    ("Great Fast", "വലിയ നോമ്പ്"),
    ("Lent", "നോമ്പുകാലം"),
    ("Advent", "ആഗമനകാലം"),
    ("Ordinary Time", "സാധാരണ കാലം"),
    ("Holy Week", "വിശുദ്ധ വാരം"),
    ("Easter", "ഉയിർപ്പുകാലം"),
    ("Resurrection", "ഉയിർപ്പുകാലം"),
    ("Palm Sunday", "ഓശാന ഞായർ"),
    ("Ash Wednesday", "വിഭൂതി ബുധൻ"),
    ("Good Friday", "ദുഃഖവെള്ളി"),
    ("Holy Thursday", "പെസഹാ വ്യാഴം"),
    ("Holy Saturday", "ദുഃഖശനി"),
]


def translate_season_ml(en: str) -> str:
    for key, ml in SEASON_ML_MAP:
        if key.lower() in en.lower():
            return f"{ml} ({en})"
    return en


REF_START_RE = re.compile(
    r"^\s*((?:[123]\s+)?[A-Za-z]{2,12})\.?\s+(\d+)\s*:\s*(\d+)[a-zA-Z]?(?:\s*[–\-—]\s*(?:(\d+)\s*:\s*)?(\d+)[a-zA-Z]?)?"
)

# Inline reference regex for Latin Ordo lines like: "Is 40:25-31/Mt 11:28-30 (183)"
INLINE_REF_RE = re.compile(
    r"((?:[123]\s+)?[A-Za-z]{2,8})\.?\s+(\d+)\s*:\s*(\d+)[a-zA-Z]?(?:\s*[–\-—]\s*(?:(\d+)\s*:\s*)?(\d+)[a-zA-Z]?)?"
)


def normalize_book_code(raw: str) -> Optional[str]:
    cleaned = re.sub(r"[\s.]", "", raw).lower()
    return BOOK_MAP.get(cleaned)


def load_db_bounds(db_path: Path) -> Dict[str, Dict[int, int]]:
    """Returns {book_code: {chapter: max_verse}} from bible_irv_ml.db."""
    conn = sqlite3.connect(str(db_path))
    cur = conn.cursor()
    bounds: Dict[str, Dict[int, int]] = {}
    for code, ch, max_v in cur.execute(
        """
        SELECT b.code, v.chapter, MAX(v.verse)
        FROM verses v JOIN books b ON b.id = v.book_id
        GROUP BY b.code, v.chapter
        """
    ):
        bounds.setdefault(code, {})[ch] = max_v
    conn.close()
    return bounds


def validate_reading(
    code: str, ch: int, vf: int, vt: int, db_bounds: Dict[str, Dict[int, int]]
) -> Tuple[bool, str]:
    if code in DEUTEROCANONICAL:
        return True, "deuterocanonical"
    book_chs = db_bounds.get(code)
    if not book_chs:
        return False, f"unknown book {code}"
    max_v = book_chs.get(ch)
    if max_v is None:
        return False, f"chapter {ch} missing in {code}"
    if vf < 1 or vt < vf or vf > max_v or vt > max_v:
        return False, f"verse range {vf}-{vt} out of bounds for {code} {ch} (max {max_v})"
    return True, "ok"


def assign_types(raw_refs: List[Tuple[str, int, int, int]]) -> List[Dict]:
    n = len(raw_refs)
    if n == 2:
        types = ["FIRST_READING", "GOSPEL"]
    elif n == 3:
        types = ["FIRST_READING", "SECOND_READING", "GOSPEL"]
    elif n == 4:
        # Syro-Malabar 4-reading Qurbana: OT1, OT2, Epistle, Gospel
        types = ["FIRST_READING", "FIRST_READING", "SECOND_READING", "GOSPEL"]
    else:
        types = ["FIRST_READING"] * max(0, n - 1) + ["GOSPEL"]

    out = []
    for t, (code, ch, vf, vt) in zip(types, raw_refs):
        out.append({
            "type": t,
            "book": code,
            "chapter": ch,
            "verseFrom": vf,
            "verseTo": vt,
        })
    return out


def parse_latin_ordo(
    text: str, db_bounds: Dict[str, Dict[int, int]]
) -> Tuple[List[Dict], List[str]]:
    """
    Parses December 2026 - March 2027 from AVONA Ordo 2027 text extract.
    """
    lines = text.splitlines()
    entries: Dict[str, Dict] = {}
    skipped: List[str] = []

    month_map = {
        "DECEMBER": (2026, 12),
        "JANUARY": (2027, 1),
        "FEBRUARY": (2027, 2),
        "MARCH": (2027, 3),
    }

    cur_year, cur_month = 2026, 12
    cur_date: Optional[str] = None
    cur_season = ""
    cur_refs: List[Tuple[str, int, int, int]] = []
    prev_line = ""
    in_range = False

    def flush():
        nonlocal cur_date, cur_season, cur_refs
        if cur_date and cur_refs and cur_date not in entries:
            valid = True
            for c, ch, vf, vt in cur_refs:
                ok, reason = validate_reading(c, ch, vf, vt, db_bounds)
                if not ok:
                    skipped.append(f"latin {cur_date}: {reason} ({c} {ch}:{vf}-{vt})")
                    valid = False
                    break
            if valid:
                entries[cur_date] = {
                    "date": cur_date,
                    "rite": "latin",
                    "seasonMl": translate_season_ml(cur_season),
                    "seasonEn": cur_season,
                    "readings": assign_types(cur_refs),
                }
        cur_date = None
        cur_season = ""
        cur_refs = []

    day_line_re = re.compile(r"^\s*(SUN|Sun|Mon|Tue|Wed|Thu|Fri|Sat)\s+(\d{1,2})\b(.*)$")
    month_hdr_re = re.compile(r"^\s*(DECEMBER|JANUARY|FEBRUARY|MARCH|APRIL)\s+202[67]\b")

    for line in lines:
        s = line.strip()
        if not s:
            continue

        m_hdr = month_hdr_re.match(s)
        if m_hdr:
            mname = m_hdr.group(1)
            if mname == "APRIL":
                flush()
                in_range = False
                break
            cur_year, cur_month = month_map[mname]
            in_range = True
            prev_line = ""
            continue

        if not in_range:
            continue

        m_day = day_line_re.match(s)
        if m_day:
            flush()
            day_num = int(m_day.group(2))
            if 1 <= day_num <= 31:
                cur_date = f"{cur_year:04d}-{cur_month:02d}-{day_num:02d}"
                rest = re.sub(r"\s+(Gloria|Creed|Pss.*)\s*$", "", m_day.group(3)).strip()
                if rest and not rest.startswith(("Night:", "Dawn:", "Day:", "Vigil:")):
                    cur_season = rest
                elif prev_line and not ("/" in prev_line and re.search(r"\d+\s*:\s*\d+", prev_line)):
                    cleaned_prev = re.sub(r"\s+(Gloria|Creed|Pss.*)\s*$", "", prev_line).strip()
                    cur_season = cleaned_prev if cleaned_prev else "Liturgical Weekday"
                else:
                    cur_season = "Liturgical Weekday"
            prev_line = s
            continue

        # Grab slash-separated reading line if we don't yet have refs for this date
        if cur_date and not cur_refs and "/" in s and re.search(r"\d+\s*:\s*\d+", s):
            if s.startswith("AVONA:") or s.startswith("Note"):
                prev_line = s
                continue
            parts = s.split("/")
            parsed_parts: List[Tuple[str, int, int, int]] = []
            for p in parts:
                p_clean = re.sub(r"\(.*?\)", "", p).strip()
                m_ref = INLINE_REF_RE.search(p_clean)
                if not m_ref:
                    continue
                code = normalize_book_code(m_ref.group(1))
                if not code:
                    continue
                ch = int(m_ref.group(2))
                vf = int(m_ref.group(3))
                if m_ref.group(4):
                    max_v = db_bounds.get(code, {}).get(ch, vf)
                    vt = max_v
                else:
                    vt = int(m_ref.group(5)) if m_ref.group(5) else vf
                parsed_parts.append((code, ch, vf, max(vf, vt)))
            if len(parsed_parts) >= 2:
                cur_refs = parsed_parts
        prev_line = s

    flush()
    return [entries[k] for k in sorted(entries.keys())], skipped


def parse_syro_panchangam(
    text: str, db_bounds: Dict[str, Dict[int, int]]
) -> Tuple[List[Dict], List[str]]:
    """
    Parses December 2026 - March 2027 from Syro-Malabar Panchangam 2026-2027 (English).
    """
    lines = text.splitlines()
    entries: Dict[str, Dict] = {}
    skipped: List[str] = []

    cur_year, cur_month = 2026, 12
    cur_date: Optional[str] = None
    cur_season = ""
    cur_refs: List[Tuple[str, int, int, int]] = []
    block_closed = False
    prev_text_line = ""
    started = False

    gospel_books = {"MAT", "MRK", "LUK", "JHN"}

    def flush():
        nonlocal cur_date, cur_season, cur_refs, block_closed
        if cur_date and cur_refs and cur_date not in entries:
            valid = True
            for c, ch, vf, vt in cur_refs:
                ok, reason = validate_reading(c, ch, vf, vt, db_bounds)
                if not ok:
                    skipped.append(f"syro {cur_date}: {reason} ({c} {ch}:{vf}-{vt})")
                    valid = False
                    break
            if valid:
                entries[cur_date] = {
                    "date": cur_date,
                    "rite": "syro_malabar",
                    "seasonMl": translate_season_ml(cur_season),
                    "seasonEn": cur_season,
                    "readings": assign_types(cur_refs),
                }
        cur_date = None
        cur_season = ""
        cur_refs = []
        block_closed = False

    day_line_re = re.compile(r"^\s*(\d{1,2})\s+(Sun|Mon|Tue|Wed|Thu|Fri|Sat)\b\s*(.*)$")

    for line in lines:
        s = line.strip()
        if not s:
            continue

        if "December 2026" in s and not started:
            started = True
            cur_year, cur_month = 2026, 12
            prev_text_line = ""
            continue
        if not started:
            continue

        if re.match(r"^January 2027$", s):
            flush()
            cur_year, cur_month = 2027, 1
            prev_text_line = ""
            continue
        if re.match(r"^February 2027$", s):
            flush()
            cur_year, cur_month = 2027, 2
            prev_text_line = ""
            continue
        if re.match(r"^March 2027$", s):
            flush()
            cur_year, cur_month = 2027, 3
            prev_text_line = ""
            continue
        if "SEASON OF RESURRECTION" in s or re.match(r"^April 2027$", s):
            flush()
            break

        m_day = day_line_re.match(s)
        if m_day:
            flush()
            day_num = int(m_day.group(1))
            if 1 <= day_num <= 31:
                cur_date = f"{cur_year:04d}-{cur_month:02d}-{day_num:02d}"
                title = re.sub(r"[\uF058\u2720\u271D\u2629]", "", m_day.group(3)).strip()
                if title:
                    cur_season = title
                elif prev_text_line and not REF_START_RE.match(prev_text_line):
                    cur_season = re.sub(r"[\uF058\u2720\u271D\u2629]", "", prev_text_line).strip()
                else:
                    cur_season = "Syro-Malabar Liturgical Day"
            prev_text_line = ""
            continue

        if cur_date and not block_closed:
            m_ref = REF_START_RE.match(s)
            if m_ref:
                code = normalize_book_code(m_ref.group(1))
                if not code:
                    continue
                ch = int(m_ref.group(2))
                vf = int(m_ref.group(3))
                if m_ref.group(4):
                    max_v = db_bounds.get(code, {}).get(ch, vf)
                    vt = max_v
                else:
                    vt = int(m_ref.group(5)) if m_ref.group(5) else vf
                cur_refs.append((code, ch, vf, max(vf, vt)))
                if code in gospel_books and len(cur_refs) >= 2:
                    block_closed = True
                continue
        if not REF_START_RE.match(s) and not s.startswith(("2026 ", "2027 ", "December", "January", "February", "March")):
            prev_text_line = s

    flush()
    return [entries[k] for k in sorted(entries.keys())], skipped


def main() -> int:
    if len(sys.argv) < 3:
        print("Usage: python3 tools/import_lectionary.py <syro.txt> <latin.txt> [bible_db] [output_json]")
        return 1

    syro_txt = Path(sys.argv[1]).read_text(encoding="utf-8", errors="ignore")
    latin_txt = Path(sys.argv[2]).read_text(encoding="utf-8", errors="ignore")
    bible_db = Path(sys.argv[3]) if len(sys.argv) >= 4 else Path("app/src/main/assets/bible_irv_ml.db")
    out_json = Path(sys.argv[4]) if len(sys.argv) >= 5 else Path("app/src/main/assets/lectionary.json")

    db_bounds = load_db_bounds(bible_db)
    syro_entries, syro_skipped = parse_syro_panchangam(syro_txt, db_bounds)
    latin_entries, latin_skipped = parse_latin_ordo(latin_txt, db_bounds)

    all_entries = sorted(syro_entries + latin_entries, key=lambda e: (e["date"], e["rite"]))

    # Verify zero duplicate (date, rite)
    seen = set()
    for e in all_entries:
        key = (e["date"], e["rite"])
        if key in seen:
            raise ValueError(f"Duplicate entry: {key}")
        seen.add(key)

    payload = {
        "version": 1,
        "sources": [
            "Syro-Malabar Liturgical Calendar (First Set) 2026-2027, Commission for Liturgy, Syro-Malabar Major Archiepiscopal Curia, Kakkanad (https://www.syromalabarliturgy.org/assets/uploads/pdfs/5ff81-2027-english-panchangam-syro-malabar-church.pdf)",
            "Liturgical Calendar (Ordo) 2026-2027, Apostolic Vicariate of Northern Arabia (AVONA), Sunday Year B / Weekday Cycle I (https://www.avona.org/wp-content/uploads/2026/11/ORDO_2027_Final_Version_03-November_26-3.pdf)",
        ],
        "entries": all_entries,
    }
    out_json.write_text(json.dumps(payload, ensure_ascii=False, indent=2), encoding="utf-8")

    print(f"Syro-Malabar entries: {len(syro_entries)} (skipped: {len(syro_skipped)})")
    for s in syro_skipped[:15]:
        print("  SKIP:", s)
    print(f"Latin entries: {len(latin_entries)} (skipped: {len(latin_skipped)})")
    for s in latin_skipped[:15]:
        print("  SKIP:", s)
    print(f"Wrote {len(all_entries)} total entries to {out_json}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
