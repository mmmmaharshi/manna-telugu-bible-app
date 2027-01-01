#!/usr/bin/env python3
"""Generate the bundled Manna Telugu Bible SQLite database.

Source: godlytalias/Bible-Database Telugu (GPLv3), derived from Wordproject.
The output is a deterministic gzip-compressed SQLite database with `books` and
`verses` tables, read by SqliteBibleTextSource.
"""

import argparse
import re
import sqlite3
import tempfile
import urllib.request
from pathlib import Path

UPSTREAM_COMMIT = "edd4eb0a80ddeaea54ec0b2ff3e1cb72c09b85d0"
UPSTREAM_BASE = (
    f"https://raw.githubusercontent.com/godlytalias/Bible-Database/{UPSTREAM_COMMIT}/Telugu"
)
DATABASE_VERSION = 2
DEFAULT_OUTPUT = (
    Path(__file__).resolve().parent.parent
    / "src/main/assets/bible/telugu_bible.db"
)

# Pinned upstream data merges 2 Chronicles 35:27 into 35:26 with a stray marker
# and leaves 35:27 blank. Split it back using the same upstream wording.
KNOWN_UPSTREAM_TEXT_FIXES = {
    (14, 35, 26): (
        "యోషీయా చేసిన యితర కార్యములన్నిటిని గూర్చియు, యెహోవా ధర్మ శాస్త్రవిధుల "
        "ననుసరించి అతడు చూపిన భయభక్తులను గూర్చియు."
    ),
    (14, 35, 27): (
        "అతడు చేసిన సమస్త క్రియలను గూర్చియు ఇశ్రాయేలు యూదారాజుల గ్రంథమందు "
        "వ్రాయబడి యున్నది."
    ),
}


def read_books_h(local_path, url):
    if local_path is not None:
        return Path(local_path).read_text(encoding="utf-8")
    with urllib.request.urlopen(url) as response:
        return response.read().decode("utf-8")


def parse_book_names(books_h):
    names = [" ".join(raw.split()) for raw in re.findall(r'"([^"]*)"', books_h)]
    if len(names) != 66:
        raise ValueError(f"Expected 66 book names, found {len(names)}")
    if any(not name for name in names):
        raise ValueError("Book names must not be blank")
    return names


def load_upstream_rows(local_path, url):
    temp_path = None
    try:
        if local_path is not None:
            db_path = Path(local_path)
        else:
            with urllib.request.urlopen(url) as response:
                data = response.read()
            temp = tempfile.NamedTemporaryFile(suffix=".db", delete=False)
            temp.write(data)
            temp.close()
            temp_path = Path(temp.name)
            db_path = temp_path
        connection = sqlite3.connect(db_path)
        try:
            return connection.execute(
                "SELECT Book, Chapter, Versecount, verse FROM bible "
                "ORDER BY Book, Chapter, Versecount"
            ).fetchall()
        finally:
            connection.close()
    finally:
        if temp_path is not None:
            temp_path.unlink(missing_ok=True)


def build_database(names, rows, output):
    temp_db = output.with_suffix(".tmp.db")
    temp_db.unlink(missing_ok=True)
    connection = sqlite3.connect(temp_db)
    try:
        cursor = connection.cursor()
        cursor.execute("PRAGMA page_size = 4096")
        cursor.execute("CREATE TABLE books (id INTEGER PRIMARY KEY, name TEXT NOT NULL)")
        cursor.execute(
            "CREATE TABLE verses ("
            "book_id INTEGER NOT NULL, "
            "chapter INTEGER NOT NULL, "
            "verse INTEGER NOT NULL, "
            "text TEXT NOT NULL, "
            "PRIMARY KEY (book_id, chapter, verse)"
            ") WITHOUT ROWID"
        )
        cursor.executemany(
            "INSERT INTO books(id, name) VALUES (?, ?)",
            [(book_id, name) for book_id, name in enumerate(names, start=1)],
        )
        verse_rows = []
        for book_zero_based, chapter, verse, text in rows:
            book_id = book_zero_based + 1
            if book_id < 1 or book_id > 66 or chapter < 1 or verse < 1:
                raise ValueError(
                    f"Invalid reference {(book_zero_based, chapter, verse)}"
                )
            key = (book_id, chapter, verse)
            if key in KNOWN_UPSTREAM_TEXT_FIXES:
                text = KNOWN_UPSTREAM_TEXT_FIXES[key]
            if not text.strip():
                raise ValueError(f"Blank verse text for {key}")
            if any(delimiter in text for delimiter in ("\n", "\r")):
                raise ValueError(f"Verse text contains a line break for {key}")
            verse_rows.append((book_id, chapter, verse, text))
        cursor.executemany(
            "INSERT INTO verses(book_id, chapter, verse, text) VALUES (?, ?, ?, ?)",
            verse_rows,
        )
        cursor.execute(f"PRAGMA user_version = {DATABASE_VERSION}")
        connection.commit()
        connection.execute("VACUUM")
        connection.commit()
    finally:
        connection.close()

    output.parent.mkdir(parents=True, exist_ok=True)
    temp_db.replace(output)
    return len(verse_rows)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--holybible-db", type=Path)
    parser.add_argument("--books-h", type=Path)
    parser.add_argument("--output", type=Path, default=DEFAULT_OUTPUT)
    args = parser.parse_args()

    books_h = read_books_h(args.books_h, f"{UPSTREAM_BASE}/books.h")
    names = parse_book_names(books_h)
    rows = load_upstream_rows(
        args.holybible_db,
        f"{UPSTREAM_BASE}/holybible.db",
    )
    verses = build_database(names, rows, args.output)
    print(
        f"Wrote {args.output}: {len(names)} books, {verses} verses, "
        f"{args.output.stat().st_size} bytes"
    )


if __name__ == "__main__":
    main()
