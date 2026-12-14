#!/usr/bin/env python3
"""Builds the offline bot opponent assets from customlol/chess-bot-archive.

Downloads the archived bot profiles and avatars, and converts each bot's
Polyglot opening book into a small JSON file keyed by FEN placement, side to
move and castling rights. Output goes to app/src/main/assets/bots/.

Run from the repository root:
    python3 scripts/prepare-bot-archive.py
"""

import gzip
import io
import json
import os
import random
import re
import sys
import time
import urllib.error
import urllib.request

REPO = "https://raw.githubusercontent.com/customlol/chess-bot-archive/main"
USER_AGENT = (
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:132.0) "
    "Gecko/20100101 Firefox/132.0"
)
OUT = "app/src/main/assets/bots"

# Rating text that the UI shows instead of the archive number.
RATING_TEXT_OVERRIDES = {"TheMechanicalTurk": "?"}
BOOK_DEPTH = 8  # plies kept per book
MAX_POSITIONS = 30000
MAX_MOVES_PER_POSITION = 8


def fetch(url, tries=4):
    last = None
    for attempt in range(tries):
        try:
            request = urllib.request.Request(
                url, headers={"User-Agent": USER_AGENT, "Referer": "https://www.chess.com/"}
            )
            with urllib.request.urlopen(request, timeout=60) as response:
                return response.read()
        except Exception as error:  # noqa: BLE001 - retry every failure once
            last = error
            time.sleep(0.4 + attempt)
    raise last


def slug(text):
    return re.sub(r"[^A-Za-z0-9._-]+", "_", text).strip("_") or "bot"


def image_extension(data):
    if data[:8] == b"\x89PNG\r\n\x1a\n":
        return "png"
    if data[:3] == b"\xff\xd8\xff":
        return "jpg"
    if data[:4] == b"GIF8":
        return "gif"
    if data[:4] == b"RIFF" and data[8:12] == b"WEBP":
        return "webp"
    return None


def book_key(board):
    fields = board.fen().split()
    return " ".join(fields[:3])


def convert_book(raw):
    """Returns {position key: [[uci, weight], ...]} for one Polyglot book."""
    import chess
    import chess.polyglot as polyglot
    import tempfile

    if raw[:2] == b"\x1f\x8b":
        raw = gzip.decompress(raw)
    handle, path = tempfile.mkstemp(suffix=".bin")
    try:
        with os.fdopen(handle, "wb") as temp:
            temp.write(raw)
        reader = polyglot.open_reader(path)
        positions = {}
        frontier = [chess.Board()]
        for _ in range(BOOK_DEPTH):
            next_frontier = []
            for board in frontier:
                entries = [
                    (entry.move.uci(), entry.weight)
                    for entry in reader.find_all(board, minimum_weight=0)
                    if entry.weight > 0
                ]
                if not entries:
                    continue
                entries.sort(key=lambda item: -item[1])
                entries = entries[:MAX_MOVES_PER_POSITION]
                key = book_key(board)
                if key not in positions:
                    positions[key] = entries
                for uci, _ in entries:
                    child = board.copy()
                    child.push_uci(uci)
                    next_frontier.append(child)
                if len(positions) >= MAX_POSITIONS:
                    return positions
            frontier = next_frontier
            if not frontier:
                break
        return positions
    finally:
        os.unlink(path)


def main():
    os.makedirs(os.path.join(OUT, "avatars"), exist_ok=True)
    os.makedirs(os.path.join(OUT, "books"), exist_ok=True)

    archive = json.loads(fetch(f"{REPO}/data/archived_bots.json"))
    bots = []
    seen = set()
    for group in archive["botGroups"]:
        for bot in group.get("botPersonalities", []):
            username = bot.get("username") or ""
            if not username or username.lower() in seen:
                continue
            seen.add(username.lower())
            name = bot.get("name") or username
            identifier = slug(username)
            image = bot.get("imageUrl") or bot.get("avatarWithoutBackground") or ""
            avatar = ""
            existing = [
                name
                for name in os.listdir(os.path.join(OUT, "avatars"))
                if name.startswith(identifier + ".")
            ]
            if existing:
                avatar = f"avatars/{existing[0]}"
            elif image:
                try:
                    data = fetch(image)
                    extension = image_extension(data)
                    if extension:
                        avatar = f"avatars/{identifier}.{extension}"
                        with open(os.path.join(OUT, avatar), "wb") as handle:
                            handle.write(data)
                    else:
                        print(f"avatar not an image: {username} {image[:60]}")
                except Exception as error:  # noqa: BLE001 - one bad avatar must not stop the build
                    print(f"avatar failed: {username}: {error}")
                time.sleep(0.05)
            bots.append(
                {
                    "id": identifier,
                    "username": username,
                    "name": name,
                    "group": bot.get("classification") or group.get("name") or "",
                    "year": group.get("year") or bot.get("_archiveYear") or "",
                    "rating": int(bot.get("rating") or 0),
                    "ratingText": RATING_TEXT_OVERRIDES.get(identifier)
                    or bot.get("ratingText")
                    or "",
                    "skill": int(bot.get("komodoSkillLevel") or 0),
                    "personality": bot.get("personality") or "",
                    "book": bot.get("book") or "",
                    "description": bot.get("description") or "",
                    "avatar": avatar,
                }
            )
    bots.sort(key=lambda item: (item["group"].lower(), item["rating"], item["name"].lower()))

    books = sorted({bot["book"] for bot in bots if bot["book"]})
    converted = {}
    for name in books:
        try:
            raw = fetch(f"{REPO}/data/books/{name}.bin")
        except Exception as error:  # noqa: BLE001 - keep the other books
            print(f"book failed: {name}: {error}")
            continue
        positions = convert_book(raw)
        if not positions:
            print(f"book empty: {name}")
            continue
        with open(os.path.join(OUT, "books", f"{name}.json"), "w", encoding="utf-8") as handle:
            json.dump({"positions": positions}, handle, separators=(",", ":"))
        converted[name] = len(positions)

    for bot in bots:
        if bot["book"] and bot["book"] not in converted:
            bot["book"] = ""

    with open(os.path.join(OUT, "bots.json"), "w", encoding="utf-8") as handle:
        json.dump({"bots": bots}, handle, separators=(",", ":"), ensure_ascii=False)

    avatars = sum(1 for bot in bots if bot["avatar"])
    size = sum(
        os.path.getsize(os.path.join(OUT, name))
        for name in ["bots.json"]
        + [f"avatars/{f}" for f in os.listdir(os.path.join(OUT, "avatars"))]
        + [f"books/{f}" for f in os.listdir(os.path.join(OUT, "books"))]
    )
    print(f"bots: {len(bots)}, avatars: {avatars}, books: {len(converted)}")
    print("book positions:", ", ".join(f"{k}={v}" for k, v in sorted(converted.items())))
    print(f"assets size: {size / 1048576:.1f} MiB")


if __name__ == "__main__":
    sys.exit(main())
