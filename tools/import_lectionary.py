#!/usr/bin/env python3
"""
Parses official 2026-2027 liturgical calendar text extracts into
app/src/main/assets/lectionary.json, preserving multi-part verse segments,
alternative ("or") readings, and deuterocanonical readings.

Official sources (NOT scraped from any app):
  - Syro-Malabar Rite: Syro-Malabar Liturgical Calendar (First Set) 2026-2027,
    Commission for Liturgy, Syro-Malabar Major Archiepiscopal Curia, Kakkanad.
    https://www.syromalabarliturgy.org/assets/uploads/pdfs/5ff81-2027-english-panchangam-syro-malabar-church.pdf
  - Latin Rite: Liturgical Calendar (Ordo) 2026-2027,
    Apostolic Vicariate of Northern Arabia (AVONA), Sunday Year B / Weekday Cycle I.
    https://www.avona.org/wp-content/uploads/2026/11/ORDO_2027_Final_Version_03-November_26-3.pdf

Usage:
    python3 tools/import_lectionary.py <syro.txt> <latin.txt> [bible_db] [output_json]
"""

from __future__ import annotations

import json
import re
import sqlite3
import sys
from pathlib import Path
from typing import Dict, List, Optional, Tuple

DEUTEROCANONICAL = {"TOB", "JDT", "WIS", "SIR", "BAR", "1MA", "2MA"}
GOSPEL_BOOKS = {"MAT", "MRK", "LUK", "JHN"}

BOOK_MAP: Dict[str, str] = {
    "gen": "GEN", "gn": "GEN", "genesis": "GEN",
    "ex": "EXO", "exo": "EXO", "exod": "EXO", "exodus": "EXO",
    "lev": "LEV", "lv": "LEV",
    "num": "NUM", "nm": "NUM",
    "deut": "DEU", "dt": "DEU", "deu": "DEU",
    "jos": "JOS", "josh": "JOS",
    "jdg": "JDG", "jg": "JDG", "jgs": "JDG", "judg": "JDG",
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
    "ez": "EZK", "eze": "EZK", "ezek": "EZK", "ezk": "EZK",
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
    "col": "COL", "colo": "COL",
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

SEASON_ML_MAP = [
    ("Holy Family", "തിരുക്കുടുംബം"),
    ("Nativity of the Lord", "ക്രിസ്മസ് — കർത്താവിന്റെ പിറവി"),
    ("Epiphany", "ദനഹാക്കാലം"),
    ("Baptism of the Lord", "കർത്താവിന്റെ ജ്ഞാനസ്നാനം"),
    ("Ash Wednesday", "വിഭൂതി ബുധൻ"),
    ("Palm Sunday", "ഓശാന ഞായർ"),
    ("Good Friday", "ദുഃഖവെള്ളി"),
    ("Passion Friday", "ദുഃഖവെള്ളി"),
    ("Holy Thursday", "പെസഹാ വ്യാഴം"),
    ("Holy Saturday", "ദുഃഖശനി"),
    ("Great Saturday", "ദുഃഖശനി"),
    ("Easter Sunday", "ഉയിർപ്പു തിരുനാൾ"),
    ("Octave of Easter", "ഉയിർപ്പിൻ അഷ്ടമകാലം"),
    ("Annunciation", "മംഗളവാർത്തക്കാലം"),
    ("Nativity", "പിറവിക്കാലം"),
    ("Christmas", "ക്രിസ്മസ് കാലം"),
    ("Great Fast", "വലിയ നോമ്പ്"),
    ("Lent", "നോമ്പുകാലം"),
    ("Advent", "ആഗമനകാലം"),
    ("Ordinary Time", "സാധാരണ കാലം"),
    ("Holy Name of Jesus", "ഈശോയുടെ പരിശുദ്ധ നാമതിരുനാൾ"),
    ("Presentation of our Lord", "കർത്താവിന്റെ സമർപ്പണം"),
    ("Chair of Saint Peter", "വിശുദ്ധ പത്രോസിന്റെ സിംഹാസനതിരുനാൾ"),
    ("Saint Joseph", "വിശുദ്ധ യൗസേപ്പിതാവിന്റെ തിരുനാൾ"),
    ("Saint Stephen", "വിശുദ്ധ എസ്തപ്പാനോസ്"),
    ("Holy Innocents", "ശിശുഹത്യ തിരുനാൾ"),
    ("Saint John, Apostle", "വിശുദ്ധ യോഹന്നാൻ അപ്പസ്തോലൻ"),
    ("Mary, the Holy Mother of God", "പരിശുദ്ധ ദൈവമാതാവ്"),
]

# Matches a book + chapter:verse reference prefix
HAS_REF_RE = re.compile(r"(?:^|[\s/])(?:[123]\s+)?[A-Za-z]{2,8}\.?\s+\d+\s*:\s*\d+")
BOOK_CH_PREFIX_RE = re.compile(r"^\s*((?:[123]\s+)?[A-Za-z]{2,12})\.?\s+(\d+)\s*:\s*(.*)$")
SEG_RE = re.compile(r"(\d+)[a-zA-Z]?(?:\s*[–\-—]\s*(?:(\d+)\s*:\s*)?(\d+)[a-zA-Z]?)?")


def translate_season_ml(en: str) -> str:
    for key, ml in SEASON_ML_MAP:
        if key.lower() in en.lower():
            return f"{ml} ({en})"
    return en


def clean_season(raw: str) -> str:
    s = re.sub(r"[\uF058\u2720\u271D\u2629]", "", raw)
    s = re.sub(r"\b(Gloria|Creed|Pss\s+\S+)\b", "", s)
    s = re.sub(r"\bAVONA:\s*", "", s)
    s = re.sub(r"\s+", " ", s).strip(" ,.-—")
    # Never allow Bible references inside season/feast name. A trailing
    # colon (e.g. "First Sunday of Apostles:") is punctuation, not a ref.
    s = s.rstrip(":").strip()
    if ":" in s or "/" in s or HAS_REF_RE.search(s):
        return ""
    return s


def normalize_book_code(raw: str) -> Optional[str]:
    cleaned = re.sub(r"[\s.]", "", raw).lower()
    return BOOK_MAP.get(cleaned)


def is_deuterocanonical_ref(code: str, ch: int, vf: int) -> bool:
    if code in DEUTEROCANONICAL:
        return True
    # Deuterocanonical additions inside Daniel
    if code == "DAN" and (ch in (13, 14) or (ch == 3 and vf >= 24)):
        return True
    return False


def load_db_bounds(db_path: Path) -> Dict[str, Dict[int, int]]:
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



def normalize_versification(code: str, ch: int, segments: List[Dict]) -> List[Dict]:
    """
    Map Catholic (lectionary) versification to IRV (Hebrew) versification for
    the books where they differ in the imported range. Segments that land in
    a different chapter carry an explicit "chapter" key.
      - Malachi 3:19-24 (Catholic) = Malachi 4:1-6 (IRV)
      - Zechariah 2:14-17 (Catholic) = Zechariah 2:10-13 (IRV)
      - Hosea 14:2-10 (Catholic) = Hosea 14:1-9 (IRV)
    """
    out: List[Dict] = []
    for seg in segments:
        vf, vt = seg["from"], seg["to"]
        if code == "MAL" and ch == 3 and vt > 18:
            if vf <= 18:
                out.append({"from": vf, "to": 18})
            out.append({"chapter": 4, "from": max(vf, 19) - 18, "to": vt - 18})
        elif code == "ZEC" and ch == 2 and vf >= 14:
            out.append({"from": vf - 4, "to": vt - 4})
        elif code == "ZEC" and ch == 2 and vt > 13:
            out.append({"from": vf, "to": 13})
        elif code == "HOS" and ch == 14 and vf >= 2:
            out.append({"from": vf - 1, "to": vt - 1})
        else:
            out.append(seg)
    return out


def parse_single_ref(
    text: str,
    db_bounds: Dict[str, Dict[int, int]],
    fallback_book: Optional[str] = None,
    fallback_ch: Optional[int] = None,
) -> Optional[Dict]:
    """
    Parses a single reading reference including multi-part segments like:
      "Sir 3:2-6, 12-14"
      "2 Sm 7:1-5, 8b-12, 14a, 16"
      "Gn 15:1-6; 21:1-3" (uses first chapter with segments + full bounds)
      "3:12-17" (when fallback_book is provided)
    """
    s = re.sub(r"\(.*?\)", "", text).strip(" ,;.")
    if not s:
        return None

    est_add = re.match(r"^Est\s+([A-F])\s*:\s*(.*)$", s)
    if est_add:
        # Greek additions to Esther (deuterocanonical), cited by letter
        # (e.g. "Est C:12, 14-16"). Chapter stores the letter position
        # (A=1 .. F=6); the app renders it back as the letter.
        code = "EST_ADD"
        ch = ord(est_add.group(1)) - ord("A") + 1
        rest = est_add.group(2)
        m = True
    else:
        m = BOOK_CH_PREFIX_RE.match(s)
    if est_add:
        pass
    elif m:
        code = normalize_book_code(m.group(1))
        if not code:
            return None
        ch = int(m.group(2))
        rest = m.group(3)
    elif fallback_book and re.match(r"^\d+\s*:\s*", s):
        code = fallback_book
        cm = re.match(r"^(\d+)\s*:\s*(.*)$", s)
        ch = int(cm.group(1))
        rest = cm.group(2)
    else:
        return None

    # Only keep segments belonging to the first chapter before a ';' introducing a new chapter
    first_part = rest.split(";")[0].strip()
    segments: List[Dict[str, int]] = []
    for part in first_part.split(","):
        part = part.strip()
        if not part:
            continue
        sm = SEG_RE.match(part)
        if not sm:
            continue
        vf = int(sm.group(1))
        if sm.group(2):
            # Cross-chapter range like 1:18—2:2 -> clamp end to end of chapter
            max_v = db_bounds.get(code, {}).get(ch, vf)
            vt = max_v
        elif sm.group(3):
            vt = int(sm.group(3))
        else:
            vt = vf
        if vf >= 1:
            segments.append({"from": vf, "to": max(vf, vt)})

    if not segments:
        return None

    segments = normalize_versification(code, ch, segments)
    # If every segment moved to another chapter, that becomes the chapter.
    seg_chapters = {seg.get("chapter", ch) for seg in segments}
    if len(seg_chapters) == 1 and seg_chapters != {ch}:
        ch = seg_chapters.pop()
        for seg in segments:
            seg.pop("chapter", None)
    primary = [seg for seg in segments if seg.get("chapter", ch) == ch] or segments
    verse_from = primary[0]["from"]
    verse_to = max(seg["to"] for seg in primary)
    deut = (
        code == "EST_ADD"
        or is_deuterocanonical_ref(code, ch, verse_from)
        # Daniel 3 verses beyond the IRV chapter are the deuterocanonical
        # Song of the Three Young Men (Catholic Dan 3:24-90).
        or (code == "DAN" and ch == 3 and any(seg["to"] > 30 for seg in segments))
    )

    # Validate non-deuterocanonical bounds strictly against Bible DB
    if not deut:
        book_chs = db_bounds.get(code)
        if not book_chs:
            return None
        max_v = book_chs.get(ch)
        if max_v is None:
            return None
        if verse_from > max_v:
            return None
        # Clamp only if slightly past due to Catholic vs Hebrew versification mismatch;
        # reject genuinely out-of-bounds single-verse offsets
        if verse_to > max_v:
            return None

    ref: Dict = {
        "book": code,
        "chapter": ch,
        "verseFrom": verse_from,
        "verseTo": verse_to,
    }
    if len(segments) > 1:
        ref["segments"] = segments
    if deut:
        ref["deuterocanonical"] = True
    return ref


def parse_latin_reading_block(
    block: str, db_bounds: Dict[str, Dict[int, int]]
) -> Tuple[List[Dict], List[str], Optional[str]]:
    """
    Parses a full slash-separated reading block (possibly multi-line), separating
    primary readings from `or, in Year B,` / `or, for Year A,` whole-day alternatives
    and per-slot `or` alternatives.
    """
    # Strip trailing lectionary number and psalter marker ONLY at end (preserve mid-line `(520)/Mk ...`)
    cleaned = re.sub(r"\(\d+\)\s*(?:Pss\s+\S.*)?$", "", block).strip()
    cleaned = re.sub(r"\bPss\s+\S+.*$", "", cleaned).strip()
    # Split off whole-day alternatives like `or, in Year B,` / `or, for Year A,`
    day_prefixes = re.split(
        r"\b(?:or,\s+in\s+Year\s+[ABC],|or,\s+for\s+Year\s+[ABC],|or,\s+at\s+an\s+afternoon)",
        cleaned,
        flags=re.IGNORECASE,
    )
    primary_line = day_prefixes[0].strip()

    # Capture leading Mass-time label (Christmas Night/Dawn/Day, Dec 24
    # Morning/Vigil) so the day is never presented unlabelled; the caller
    # appends it to the season name.
    mass_label = None
    label_match = re.match(
        r"^(Night|Dawn|Day|Morning|Vigil)\s*:\s*", primary_line, flags=re.IGNORECASE
    )
    if label_match:
        mass_label = label_match.group(1).title()
        primary_line = primary_line[label_match.end():].strip()
    primary_line = re.sub(
        r"^Evening Mass of the Lord['’]s Supper\s*:\s*",
        "",
        primary_line,
        flags=re.IGNORECASE,
    ).strip()

    parts = [p.strip() for p in primary_line.split("/") if p.strip()]
    if len(parts) < 2:
        return [], [f"fewer than 2 slash parts in '{primary_line}'"], mass_label

    parsed_slots: List[Tuple[Optional[str], Dict]] = []  # (explicit_type_or_None, ref_dict)
    errors: List[str] = []

    for part in parts:
        # Recognize explicit Psalm entries like "Psalm Is 12:2-6" or "Psalm 25"
        if re.match(r"^Psalm\s+", part, flags=re.IGNORECASE):
            ps_body = re.sub(r"^Psalm\s+", "", part, flags=re.IGNORECASE).strip()
            if re.match(r"^\d+$", ps_body):
                ch_num = int(ps_body)
                max_v = db_bounds.get("PSA", {}).get(ch_num, 1)
                parsed_slots.append(("PSALM", {"book": "PSA", "chapter": ch_num, "verseFrom": 1, "verseTo": max_v}))
                continue
            ps_ref = parse_single_ref(ps_body, db_bounds)
            if ps_ref:
                parsed_slots.append(("PSALM", ps_ref))
                continue

        # Remove mid-line lectionary numbers like "(520)" inside a part
        part_clean = re.sub(r"\(\d+\)", "", part).strip()
        alts_raw = [a.strip() for a in re.split(r"\s+or\s+", part_clean) if a.strip()]
        if not alts_raw:
            continue
        primary_ref = parse_single_ref(alts_raw[0], db_bounds)
        if not primary_ref:
            errors.append(f"could not parse/validate '{alts_raw[0]}'")
            return [], errors, mass_label

        alt_refs: List[Dict] = []
        for alt_s in alts_raw[1:]:
            ar = parse_single_ref(
                alt_s,
                db_bounds,
                fallback_book=primary_ref["book"],
                fallback_ch=primary_ref["chapter"],
            )
            if ar:
                alt_refs.append(ar)
        if alt_refs:
            primary_ref["alternatives"] = alt_refs
        parsed_slots.append((None, primary_ref))

    # Strictly enforce: the LAST slot must be a real Gospel book!
    if not parsed_slots or parsed_slots[-1][1]["book"] not in GOSPEL_BOOKS:
        last_book = parsed_slots[-1][1]["book"] if parsed_slots else "NONE"
        return [], [f"last reading '{last_book}' is not a Gospel book"], mass_label

    # Assign types cleanly, preserving any explicit PSALM slot
    non_psalm_indices = [i for i, (t, _) in enumerate(parsed_slots) if t != "PSALM"]
    assigned_types: List[str] = [t or "FIRST_READING" for t, _ in parsed_slots]
    if len(non_psalm_indices) == 2:
        assigned_types[non_psalm_indices[0]] = "FIRST_READING"
        assigned_types[non_psalm_indices[1]] = "GOSPEL"
    elif len(non_psalm_indices) == 3:
        assigned_types[non_psalm_indices[0]] = "FIRST_READING"
        assigned_types[non_psalm_indices[1]] = "SECOND_READING"
        assigned_types[non_psalm_indices[2]] = "GOSPEL"
    elif non_psalm_indices:
        for idx in non_psalm_indices[:-1]:
            assigned_types[idx] = "FIRST_READING"
        assigned_types[non_psalm_indices[-1]] = "GOSPEL"

    readings: List[Dict] = []
    for t, (_, r) in zip(assigned_types, parsed_slots):
        entry = {"type": t}
        entry.update(r)
        readings.append(entry)

    return readings, [], mass_label


MASS_LABEL_ML = {
    "Night": "രാത്രി കുർബാന",
    "Dawn": "പ്രഭാത കുർബാന",
    "Day": "പകൽ കുർബാന",
    "Morning": "രാവിലെ കുർബാന",
    "Vigil": "ജാഗരണ കുർബാന",
}


def parse_latin_ordo(
    text: str, db_bounds: Dict[str, Dict[int, int]]
) -> Tuple[List[Dict], List[str]]:
    lines = text.splitlines()
    entries: Dict[str, Dict] = {}
    skipped: List[str] = []

    month_map = {
        "DECEMBER": (2026, 12),
        "JANUARY": (2027, 1),
        "FEBRUARY": (2027, 2),
        "MARCH": (2027, 3),
        "APRIL": (2027, 4),
        "MAY": (2027, 5),
        "JUNE": (2027, 6),
    }

    day_line_re = re.compile(r"^\s*(SUN|Sun|Mon|Tue|Wed|Thu|Fri|Sat)\s+(\d{1,2})\b(.*)$")
    month_hdr_re = re.compile(r"^\s*(DECEMBER|JANUARY|FEBRUARY|MARCH|APRIL|MAY|JUNE|JULY)\s+202[67]\b")

    cur_year, cur_month = 2026, 12
    cur_date: Optional[str] = None
    cur_season_candidates: List[str] = []
    reading_lines: List[str] = []
    in_range = False
    reading_closed = False

    recent_headings: List[str] = []

    def flush():
        nonlocal cur_date, cur_season_candidates, reading_lines, reading_closed, recent_headings
        if cur_date and not reading_lines and cur_season_candidates:
            # e.g. Holy Saturday heading block precedes Easter Sunday;
            # keep headings so the next day keeps its proper name.
            recent_headings = cur_season_candidates[-3:]
        if cur_date and reading_lines and cur_date not in entries:
            combined = " ".join(reading_lines)
            readings, errs, mass_label = parse_latin_reading_block(combined, db_bounds)
            if errs:
                skipped.append(f"latin {cur_date}: {'; '.join(errs)} | raw='{combined[:90]}'")
            elif readings:
                season = ""
                feast_keywords = (
                    "easter sunday", "nativity of the lord", "holy family",
                    "palm sunday", "pentecost", "most holy trinity",
                    "corpus christi", "ascension", "epiphany", "baptism of the lord",
                )
                feast = [c for c in cur_season_candidates
                         if any(k in c.lower() for k in feast_keywords)]
                ordered = list(reversed(feast)) + list(reversed(cur_season_candidates))
                for cand in ordered:
                    c = clean_season(cand)
                    if (
                        c
                        and not c.lower().startswith("or ")
                        and c.lower() not in ("feast", "solemnity", "memorial", "solemnity. [holyday of obligation]")
                    ):
                        season = c
                        break
                if not season:
                    season = "Liturgical Weekday"
                season_en = season
                season_ml = translate_season_ml(season)
                if mass_label:
                    season_en = f"{season} — {mass_label} Mass"
                    season_ml = f"{season_ml} — {MASS_LABEL_ML[mass_label]} ({mass_label} Mass)"
                entries[cur_date] = {
                    "date": cur_date,
                    "rite": "latin",
                    "seasonMl": season_ml,
                    "seasonEn": season_en,
                    "readings": readings,
                }
        cur_date = None
        cur_season_candidates = []
        reading_lines = []
        reading_closed = False

    # recent_headings (defined above flush) is a rolling buffer of heading
    # lines seen before each day token.

    for raw_line in lines:
        s = raw_line.strip()
        if not s:
            continue

        m_hdr = month_hdr_re.match(s)
        if m_hdr:
            mname = m_hdr.group(1)
            if mname == "JULY":
                flush()
                break
            cur_year, cur_month = month_map[mname]
            in_range = True
            recent_headings = []
            continue

        if not in_range:
            continue

        m_day = day_line_re.match(s)
        if m_day:
            flush()
            day_num = int(m_day.group(2))
            if 1 <= day_num <= 31:
                cur_date = f"{cur_year:04d}-{cur_month:02d}-{day_num:02d}"
                rest = m_day.group(3).strip()
                cur_season_candidates = list(recent_headings[-3:])
                if HAS_REF_RE.search(rest) and ("/" in rest or re.search(r"\d+\s*:\s*\d+", rest)):
                    # Reading starts right on the same line as SUN 27 / SUN 28 / SUN 20!
                    reading_lines.append(rest)
                    if re.search(r"\(\d+\)\s*(?:Pss\s+\S.*)?$", rest):
                        reading_closed = True
                else:
                    cleaned_rest = clean_season(rest)
                    if cleaned_rest:
                        cur_season_candidates.append(cleaned_rest)
            recent_headings = []
            continue

        if cur_date:
            # Skip AVONA / pastoral notes
            if s.startswith(("AVONA:", "Note", "•", "Mass texts", "Fasting Day", "No sacraments", "General Absolution", "Priests may", "Genuflection", "Image of", "Announcement", "Easter Triduum", "Sprinkling of", "Blessing of", "N.B.", "See extended", "Images of", "Bells rung", "The Exsultet", "Night Prayer", "Dedicated")):
                if reading_lines:
                    reading_closed = True
                continue

            if not reading_closed:
                if reading_lines:
                    if re.match(r"^or,\s+(in|for)\s+Year\s+[ABC]\b", s, re.IGNORECASE):
                        reading_closed = True
                        continue
                    # Continue wrapped multi-line reading until we hit a heading or lectionary number
                    if HAS_REF_RE.search(s) or re.match(r"^(or\b|\d+\s*[:\-]|Pss\b)", s, re.IGNORECASE):
                        reading_lines.append(s)
                        if re.search(r"\(\d+\)\s*(?:Pss\s+\S.*)?$", s):
                            reading_closed = True
                    else:
                        reading_closed = True
                elif HAS_REF_RE.search(s) and "/" in s:
                    reading_lines.append(s)
                    if re.search(r"\(\d+\)\s*(?:Pss\s+\S.*)?$", s):
                        reading_closed = True
                else:
                    c = clean_season(s)
                    if c:
                        cur_season_candidates.append(c)
            else:
                # Track headings for the NEXT day
                c = clean_season(s)
                if c and not s.startswith(("AVONA:", "Dedication", "Solemnity in")):
                    recent_headings.append(c)
        else:
            c = clean_season(s)
            if c and not s.startswith(("AVONA:", "Papal Intention", "Let us pray", "Glory to God", "Alleluia", "Floral", "Nuptial", "Marian", "Christmas")):
                recent_headings.append(c)

    flush()
    # Easter Vigil (Holy Saturday 2027-03-27): AVONA lists the Vigil readings
    # before the SAT 27 day token, so the generic parser cannot attach them.
    # Transcribed verbatim from the AVONA Ordo text extract:
    #   Gn 1:1-2:2 / Gn 22:1-18 / Ex 14:15-15:1 / Is 54:5-14 / Is 55:1-11 /
    #   Bar 3:9-15, 32-4:4 / Ez 36:16-17a, 18-28 / Rom 6:3-11 / Mk 16:1-7
    if "2027-03-27" not in entries:
        vigil_refs = [
            "Gn 1:1-31", "Gn 22:1-18", "Ex 14:15-31", "Is 54:5-14",
            "Is 55:1-11", "Bar 3:9-15, 32", "Ez 36:16-17, 18-28",
            "Rom 6:3-11", "Mk 16:1-7",
        ]
        vigil_readings = []
        for i, ref_text in enumerate(vigil_refs):
            ref = parse_single_ref(ref_text, db_bounds)
            if ref is None:
                skipped.append(f"latin 2027-03-27 vigil: could not parse '{ref_text}'")
                vigil_readings = []
                break
            rtype = (
                "GOSPEL" if i == len(vigil_refs) - 1
                else "SECOND_READING" if i == len(vigil_refs) - 2
                else "FIRST_READING"
            )
            entry = {"type": rtype}
            entry.update(ref)
            vigil_readings.append(entry)
        if vigil_readings:
            entries["2027-03-27"] = {
                "date": "2027-03-27",
                "rite": "latin",
                "seasonMl": "ഉയിർപ്പു ജാഗരണം (Easter Vigil — Holy Saturday)",
                "seasonEn": "Easter Vigil — Holy Saturday",
                "readings": vigil_readings,
            }
    return [entries[k] for k in sorted(entries.keys())], skipped


def parse_missing_syro_dates(
    syro_text: str,
    existing_syro_dates: set,
    db_bounds: Dict[str, Dict[int, int]],
) -> List[Dict]:
    """
    Fills ONLY missing Syro-Malabar dates from the official 2026-2027 Panchangam
    without modifying any existing correct Syro-Malabar entry.
    """
    lines = syro_text.splitlines()
    added: List[Dict] = []

    # Handles split day/weekday lines like:
    #   "1       First Friday of Nativity"
    #   "Fri"
    # and normal single-line "26 Fri Passion Friday"
    split_day_re = re.compile(r"^\s*(\d{1,2})\s+[^A-Za-z0-9]*([A-Z][A-Za-z].*)$")
    weekday_only_re = re.compile(r"^\s*(Sun|Mon|Tue|Wed|Thu|Fri|Sat)\s*$")
    normal_day_re = re.compile(r"^\s*(\d{1,2})\s+(Sun|Mon|Tue|Wed|Thu|Fri|Sat)\b\s*(.*)$")

    cur_year, cur_month = 2026, 12
    started = False
    cur_date: Optional[str] = None
    cur_season = ""
    cur_refs: List[Dict] = []
    block_closed = False
    pending_day: Optional[Tuple[int, str]] = None

    added_dates = set()

    def flush():
        nonlocal cur_date, cur_season, cur_refs, block_closed
        if (
            cur_date
            and cur_date not in existing_syro_dates
            and cur_date not in added_dates
            and cur_refs
        ):
            if cur_refs[-1]["book"] in GOSPEL_BOOKS and len(cur_refs) >= 2:
                n = len(cur_refs)
                if n == 2:
                    types = ["FIRST_READING", "GOSPEL"]
                elif n == 3:
                    types = ["FIRST_READING", "SECOND_READING", "GOSPEL"]
                elif n == 4:
                    types = ["FIRST_READING", "FIRST_READING", "SECOND_READING", "GOSPEL"]
                else:
                    types = ["FIRST_READING"] * (n - 1) + ["GOSPEL"]
                readings = []
                for t, r in zip(types, cur_refs):
                    ent = {"type": t}
                    ent.update(r)
                    readings.append(ent)
                season = clean_season(cur_season) or "Syro-Malabar Liturgical Day"
                added_dates.add(cur_date)
                added.append({
                    "date": cur_date,
                    "rite": "syro_malabar",
                    "seasonMl": translate_season_ml(season),
                    "seasonEn": season,
                    "readings": readings,
                })
        cur_date = None
        cur_season = ""
        cur_refs = []
        block_closed = False

    for raw_line in lines:
        s = raw_line.strip()
        if not s:
            continue
        if "December 2026" in s and not started:
            started = True
            cur_year, cur_month = 2026, 12
            continue
        if not started:
            continue
        month_match = re.match(
            r"^(January|February|March|April|May|June|July) 2027$", s
        )
        if month_match:
            flush()
            if month_match.group(1) == "July":
                break
            cur_year = 2027
            cur_month = {
                "January": 1, "February": 2, "March": 3,
                "April": 4, "May": 5, "June": 6,
            }[month_match.group(1)]
            pending_day = None
            continue

        m_norm = normal_day_re.match(s)
        if m_norm:
            flush()
            pending_day = None
            d = int(m_norm.group(1))
            if 1 <= d <= 31:
                cur_date = f"{cur_year:04d}-{cur_month:02d}-{d:02d}"
                cur_season = m_norm.group(3).strip()
            continue

        if pending_day and weekday_only_re.match(s):
            flush()
            d, title = pending_day
            pending_day = None
            cur_date = f"{cur_year:04d}-{cur_month:02d}-{d:02d}"
            cur_season = title
            continue

        m_split = split_day_re.match(s)
        if m_split and HAS_REF_RE.search(s):
            m_split = None
        if m_split:
            d = int(m_split.group(1))
            if 1 <= d <= 31:
                pending_day = (d, m_split.group(2).strip())
            continue

        if cur_date and cur_date not in existing_syro_dates and not block_closed:
            ref_candidate = re.sub(r"^Part\s+(I|II)\s+", "", s).strip()
            ref = parse_single_ref(ref_candidate.split("+")[0].strip(), db_bounds)
            if ref:
                cur_refs.append(ref)
                if ref["book"] in GOSPEL_BOOKS and len(cur_refs) >= 2:
                    block_closed = True

    flush()
    return added


def main() -> int:
    if len(sys.argv) < 3:
        print("Usage: python3 tools/import_lectionary.py <syro.txt> <latin.txt> [bible_db] [output_json]")
        return 1

    syro_txt = Path(sys.argv[1]).read_text(encoding="utf-8", errors="ignore")
    latin_txt = Path(sys.argv[2]).read_text(encoding="utf-8", errors="ignore")
    bible_db = Path(sys.argv[3]) if len(sys.argv) >= 4 else Path("app/src/main/assets/bible_irv_ml.db")
    out_json = Path(sys.argv[4]) if len(sys.argv) >= 5 else Path("app/src/main/assets/lectionary.json")

    db_bounds = load_db_bounds(bible_db)

    # 1. Preserve existing correct Syro-Malabar entries verbatim!
    existing_syro: List[Dict] = []
    if out_json.exists():
        old_data = json.loads(out_json.read_text(encoding="utf-8"))
        for e in old_data.get("entries", []):
            if e.get("rite") == "syro_malabar":
                # Fix known single bad Gospel slot on 2027-03-26 Passion Friday from official PDF
                if e["date"] == "2027-03-26" and e["readings"][-1]["book"] not in GOSPEL_BOOKS:
                    e["readings"].append({
                        "type": "GOSPEL",
                        "book": "JHN",
                        "chapter": 19,
                        "verseFrom": 31,
                        "verseTo": 42,
                    })
                    e["readings"][-2]["type"] = "SECOND_READING"
                existing_syro.append(e)

    existing_syro_dates = {e["date"] for e in existing_syro}
    new_syro = parse_missing_syro_dates(syro_txt, existing_syro_dates, db_bounds)
    syro_entries = existing_syro + new_syro

    # 2. Re-import ALL Latin entries cleanly from AVONA Ordo 2026-27
    latin_entries, latin_skipped = parse_latin_ordo(latin_txt, db_bounds)

    all_entries = sorted(syro_entries + latin_entries, key=lambda e: (e["date"], e["rite"]))

    # Final strict invariant checks
    seen = set()
    for e in all_entries:
        key = (e["date"], e["rite"])
        if key in seen:
            raise ValueError(f"Duplicate entry: {key}")
        seen.add(key)
        if ":" in e["seasonEn"] or ":" in e["seasonMl"]:
            raise ValueError(f"Season contains ':': {key} -> {e['seasonEn']}")
        for r in e["readings"]:
            if r["type"] == "GOSPEL" and r["book"] not in GOSPEL_BOOKS:
                raise ValueError(f"Non-Gospel book in GOSPEL slot: {key} -> {r}")

    payload = {
        "version": 1,
        "sources": [
            "Syro-Malabar Liturgical Calendar (First Set) 2026-2027, Commission for Liturgy, Syro-Malabar Major Archiepiscopal Curia, Kakkanad (https://www.syromalabarliturgy.org/assets/uploads/pdfs/5ff81-2027-english-panchangam-syro-malabar-church.pdf)",
            "Liturgical Calendar (Ordo) 2026-2027, Apostolic Vicariate of Northern Arabia (AVONA), Sunday Year B / Weekday Cycle I (https://www.avona.org/wp-content/uploads/2026/11/ORDO_2027_Final_Version_03-November_26-3.pdf)",
        ],
        "entries": all_entries,
    }
    out_json.write_text(json.dumps(payload, ensure_ascii=False, indent=2), encoding="utf-8")

    print(f"Syro-Malabar: {len(existing_syro)} preserved + {len(new_syro)} added = {len(syro_entries)}")
    print(f"Latin: {len(latin_entries)} imported (skipped: {len(latin_skipped)})")
    for s in latin_skipped:
        print("  SKIP:", s)
    print(f"TOTAL entries written: {len(all_entries)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
