#!/usr/bin/env python3
"""
One-time importer converting Malayalam Indian Revised Version (IRV) USFM files
(CC BY-SA 4.0, © 2017, 2019 Bridge Connectivity Solutions Pvt. Ltd., from ebible.org/mal)
into a compact read-only SQLite database bundled in app/src/main/assets/bible_irv_ml.db.

Usage:
    python3 tools/import_irv_usfm.py <path-to-usfm-dir-or-zip> [output-db-path]

This script lives in tools/ and is NOT shipped inside the Android app.
"""

from __future__ import annotations

import os
import re
import sqlite3
import sys
import tempfile
import zipfile
from pathlib import Path
from typing import Dict, List, Tuple

# Canonical 66-book Protestant order matching the IRV USFM \id codes.
# Note: ebible.org's mal_usfm.zip has non-canonical numeric prefixes on a few
# files (e.g. 74-ACTmal.usfm, 90-1PEmal.usfm, 94-3JNmal.usfm), so we ALWAYS order
# by the USFM \id code, never by filename prefix.
CANONICAL_BOOKS: List[Tuple[str, str, str]] = [
    # Old Testament (39)
    ("GEN", "Genesis", "OT"),
    ("EXO", "Exodus", "OT"),
    ("LEV", "Leviticus", "OT"),
    ("NUM", "Numbers", "OT"),
    ("DEU", "Deuteronomy", "OT"),
    ("JOS", "Joshua", "OT"),
    ("JDG", "Judges", "OT"),
    ("RUT", "Ruth", "OT"),
    ("1SA", "1 Samuel", "OT"),
    ("2SA", "2 Samuel", "OT"),
    ("1KI", "1 Kings", "OT"),
    ("2KI", "2 Kings", "OT"),
    ("1CH", "1 Chronicles", "OT"),
    ("2CH", "2 Chronicles", "OT"),
    ("EZR", "Ezra", "OT"),
    ("NEH", "Nehemiah", "OT"),
    ("EST", "Esther", "OT"),
    ("JOB", "Job", "OT"),
    ("PSA", "Psalms", "OT"),
    ("PRO", "Proverbs", "OT"),
    ("ECC", "Ecclesiastes", "OT"),
    ("SNG", "Song of Solomon", "OT"),
    ("ISA", "Isaiah", "OT"),
    ("JER", "Jeremiah", "OT"),
    ("LAM", "Lamentations", "OT"),
    ("EZK", "Ezekiel", "OT"),
    ("DAN", "Daniel", "OT"),
    ("HOS", "Hosea", "OT"),
    ("JOL", "Joel", "OT"),
    ("AMO", "Amos", "OT"),
    ("OBA", "Obadiah", "OT"),
    ("JON", "Jonah", "OT"),
    ("MIC", "Micah", "OT"),
    ("NAM", "Nahum", "OT"),
    ("HAB", "Habakkuk", "OT"),
    ("ZEP", "Zephaniah", "OT"),
    ("HAG", "Haggai", "OT"),
    ("ZEC", "Zechariah", "OT"),
    ("MAL", "Malachi", "OT"),
    # New Testament (27)
    ("MAT", "Matthew", "NT"),
    ("MRK", "Mark", "NT"),
    ("LUK", "Luke", "NT"),
    ("JHN", "John", "NT"),
    ("ACT", "Acts", "NT"),
    ("ROM", "Romans", "NT"),
    ("1CO", "1 Corinthians", "NT"),
    ("2CO", "2 Corinthians", "NT"),
    ("GAL", "Galatians", "NT"),
    ("EPH", "Ephesians", "NT"),
    ("PHP", "Philippians", "NT"),
    ("COL", "Colossians", "NT"),
    ("1TH", "1 Thessalonians", "NT"),
    ("2TH", "2 Thessalonians", "NT"),
    ("1TI", "1 Timothy", "NT"),
    ("2TI", "2 Timothy", "NT"),
    ("TIT", "Titus", "NT"),
    ("PHM", "Philemon", "NT"),
    ("HEB", "Hebrews", "NT"),
    ("JAS", "James", "NT"),
    ("1PE", "1 Peter", "NT"),
    ("2PE", "2 Peter", "NT"),
    ("1JN", "1 John", "NT"),
    ("2JN", "2 John", "NT"),
    ("3JN", "3 John", "NT"),
    ("JUD", "Jude", "NT"),
    ("REV", "Revelation", "NT"),
]

FOOTNOTE_RE = re.compile(r"\\f\s.*?\\f\*", re.DOTALL)
XREF_RE = re.compile(r"\\x\s.*?\\x\*", re.DOTALL)
INLINE_TAG_RE = re.compile(r"\\[a-zA-Z0-9]+\*?")
WS_RE = re.compile(r"\s+")

SECTION_MARKERS = {
    "s", "s1", "s2", "s3", "ms", "ms1", "ms2", "mr", "r", "d", "qa", "sp",
    "is", "is1", "is2", "ip", "iot", "io", "io1", "io2", "mt", "mt1", "mt2",
    "h", "id", "toc1", "toc2", "toc3", "rem", "ide",
}
CONTINUATION_MARKERS = {"p", "m", "pi", "pi1", "pi2", "q", "q1", "q2", "q3", "q4", "b", "li", "li1"}


def clean_inline(text: str) -> str:
    """Remove footnotes, cross-references, and inline character markers while preserving inner text."""
    text = FOOTNOTE_RE.sub(" ", text)
    text = XREF_RE.sub(" ", text)
    text = INLINE_TAG_RE.sub("", text)
    # Remove any stray non-breaking space normalization issues, keep normal spaces
    text = text.replace("\u00a0", " ")
    text = WS_RE.sub(" ", text).strip()
    return text


def parse_usfm(content: str) -> Tuple[str, str, List[Tuple[int, int, str, str]]]:
    """
    Parse a single USFM file.
    Returns (book_code, malayalam_name, [(chapter, verse_num, verse_label, text), ...]).
    """
    book_code = ""
    name_h = ""
    name_toc1 = ""
    chapter = 0
    verses: List[Tuple[int, int, str, str]] = []
    cur_verse: Tuple[int, int, str] | None = None  # (chapter, verse_num, verse_label)
    cur_parts: List[str] = []

    def flush_verse() -> None:
        nonlocal cur_verse, cur_parts
        if cur_verse is not None:
            combined = clean_inline(" ".join(cur_parts))
            if combined:
                verses.append((cur_verse[0], cur_verse[1], cur_verse[2], combined))
        cur_verse = None
        cur_parts = []

    for raw_line in content.splitlines():
        line = raw_line.strip()
        if not line:
            continue

        if line.startswith("\\"):
            parts = line.split(None, 1)
            marker = parts[0][1:]  # strip leading backslash
            rest = parts[1].strip() if len(parts) > 1 else ""

            if marker == "id":
                book_code = rest.split()[0].upper() if rest else ""
                continue
            if marker == "h":
                name_h = rest
                continue
            if marker == "toc1":
                name_toc1 = rest
                continue
            if marker == "c":
                flush_verse()
                chapter = int(rest.split()[0])
                continue
            if marker == "v":
                flush_verse()
                v_parts = rest.split(None, 1)
                v_label = v_parts[0]
                v_text = v_parts[1] if len(v_parts) > 1 else ""
                # Handle verse ranges like "30-31" by indexing on the starting verse number
                first_num_match = re.match(r"(\d+)", v_label)
                if not first_num_match:
                    raise ValueError(f"Invalid verse label '{v_label}' in {book_code} {chapter}")
                v_num = int(first_num_match.group(1))
                cur_verse = (chapter, v_num, v_label)
                if v_text:
                    cur_parts.append(v_text)
                continue
            if marker in SECTION_MARKERS:
                flush_verse()
                continue
            if marker in CONTINUATION_MARKERS:
                if cur_verse is not None and rest:
                    cur_parts.append(rest)
                continue
            # Any other marker line inside a verse: keep text content if inside a verse
            if cur_verse is not None and rest:
                cur_parts.append(rest)
        else:
            if cur_verse is not None:
                cur_parts.append(line)

    flush_verse()
    name_ml = name_h or name_toc1
    if not name_ml:
        raise ValueError(f"Missing \\h and \\toc1 Malayalam book name in {book_code}")
    return book_code, name_ml, verses


def build_database(usfm_dir: Path, output_db: Path) -> None:
    parsed_by_code: Dict[str, Tuple[str, List[Tuple[int, int, str, str]]]] = {}
    usfm_files = sorted(usfm_dir.glob("*.usfm"))
    if not usfm_files:
        raise FileNotFoundError(f"No .usfm files found in {usfm_dir}")

    for usfm_file in usfm_files:
        content = usfm_file.read_text(encoding="utf-8-sig")
        code, name_ml, verses = parse_usfm(content)
        if not code:
            raise ValueError(f"Missing \\id marker in {usfm_file}")
        if code in parsed_by_code:
            raise ValueError(f"Duplicate book code {code} in {usfm_file}")
        parsed_by_code[code] = (name_ml, verses)

    expected_codes = {c for c, _, _ in CANONICAL_BOOKS}
    found_codes = set(parsed_by_code.keys())
    if expected_codes != found_codes:
        missing = sorted(expected_codes - found_codes)
        extra = sorted(found_codes - expected_codes)
        raise ValueError(f"Book mismatch! missing={missing}, extra={extra}")

    output_db.parent.mkdir(parents=True, exist_ok=True)
    if output_db.exists():
        output_db.unlink()

    conn = sqlite3.connect(str(output_db))
    cur = conn.cursor()
    cur.executescript(
        """
        PRAGMA journal_mode = OFF;
        PRAGMA synchronous = OFF;
        PRAGMA page_size = 4096;

        CREATE TABLE metadata (
            key TEXT PRIMARY KEY,
            value TEXT NOT NULL
        );

        CREATE TABLE books (
            id INTEGER PRIMARY KEY,
            code TEXT NOT NULL UNIQUE,
            name_ml TEXT NOT NULL,
            name_en TEXT NOT NULL,
            testament TEXT NOT NULL CHECK (testament IN ('OT', 'NT')),
            chapter_count INTEGER NOT NULL,
            book_order INTEGER NOT NULL UNIQUE
        );

        CREATE TABLE chapters (
            book_id INTEGER NOT NULL,
            chapter INTEGER NOT NULL,
            verse_count INTEGER NOT NULL,
            PRIMARY KEY (book_id, chapter),
            FOREIGN KEY (book_id) REFERENCES books(id)
        );

        CREATE TABLE verses (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            book_id INTEGER NOT NULL,
            chapter INTEGER NOT NULL,
            verse INTEGER NOT NULL,
            verse_label TEXT NOT NULL,
            text TEXT NOT NULL,
            UNIQUE (book_id, chapter, verse),
            FOREIGN KEY (book_id) REFERENCES books(id)
        );
        """
    )

    metadata_rows = [
        ("translation_name_en", "Indian Revised Version (IRV) - Malayalam"),
        ("translation_name_ml", "ഇന്ത്യൻ റിവൈസ്ഡ് വേർഷൻ (IRV) - മലയാളം"),
        ("copyright_holder", "© 2017, 2019 Bridge Connectivity Solutions Pvt. Ltd."),
        ("licence_name", "Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0)"),
        ("licence_url", "https://creativecommons.org/licenses/by-sa/4.0/"),
        ("source_url", "https://ebible.org/mal/"),
        ("source_archive", "https://ebible.org/Scriptures/mal_usfm.zip"),
        ("schema_version", "1"),
    ]
    cur.executemany("INSERT INTO metadata (key, value) VALUES (?, ?)", metadata_rows)

    total_chapters = 0
    total_verses = 0

    for order, (code, name_en, testament) in enumerate(CANONICAL_BOOKS, start=1):
        name_ml, verses = parsed_by_code[code]
        chapter_counts: Dict[int, int] = {}
        for ch, _, _, _ in verses:
            chapter_counts[ch] = chapter_counts.get(ch, 0) + 1
        chapter_count = max(chapter_counts.keys())

        cur.execute(
            """
            INSERT INTO books (id, code, name_ml, name_en, testament, chapter_count, book_order)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """,
            (order, code, name_ml, name_en, testament, chapter_count, order),
        )
        cur.executemany(
            "INSERT INTO chapters (book_id, chapter, verse_count) VALUES (?, ?, ?)",
            [(order, ch, cnt) for ch, cnt in sorted(chapter_counts.items())],
        )
        cur.executemany(
            "INSERT INTO verses (book_id, chapter, verse, verse_label, text) VALUES (?, ?, ?, ?, ?)",
            [(order, ch, v_num, v_label, text) for ch, v_num, v_label, text in verses],
        )
        total_chapters += len(chapter_counts)
        total_verses += len(verses)

    cur.execute("CREATE INDEX idx_verses_book_chapter ON verses (book_id, chapter)")
    conn.commit()
    cur.execute("VACUUM")
    conn.close()

    size_bytes = output_db.stat().st_size
    print(
        f"Built {output_db} | books=66, chapters={total_chapters}, verses={total_verses}, "
        f"size={size_bytes:,} bytes ({size_bytes / (1024 * 1024):.2f} MiB)"
    )


def main() -> int:
    if len(sys.argv) < 2:
        print("Usage: python3 tools/import_irv_usfm.py <usfm-dir-or-zip> [output-db-path]", file=sys.stderr)
        return 1

    src = Path(sys.argv[1])
    out = Path(sys.argv[2]) if len(sys.argv) >= 3 else Path("app/src/main/assets/bible_irv_ml.db")

    if src.is_file() and src.suffix.lower() == ".zip":
        with tempfile.TemporaryDirectory() as tmp:
            with zipfile.ZipFile(src, "r") as zf:
                zf.extractall(tmp)
            build_database(Path(tmp), out)
    elif src.is_dir():
        build_database(src, out)
    else:
        print(f"Input path does not exist or is unsupported: {src}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
