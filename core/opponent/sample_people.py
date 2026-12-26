"""Picks games from a Lichess database file for the `twinLab` task; see docs/PLAYER_MODEL.md.

    python3 -I sample_people.py lichess_db_standard_rated_2026-11.pgn.zst games.txt

Writes one side of a game per line, as kind|player|rating|side|moves:

rated  one side each of 1200 games of ten minutes or more, to learn what is usual at each strength
blitz  the games of 30 people with many blitz games, to learn how much people differ
rapid  the games of 56 people with many longer games, to test with; nobody of them is in the other two

Players are numbered and their names are not written. A file that was only partly downloaded will do. Needs the
`zstandard` package.
"""
import collections
import io
import random
import re
import sys

import zstandard

TAG = re.compile(r'\[(\w+) "([^"]*)"\]')
CLUTTER = re.compile(r"\{[^}]*\}|\d+\.+|\$\d+|[?!]+|1-0|0-1|1/2-1/2")
LATEST = 45


def games(source):
    """Every rated game between people of at least 30 plies: its speed, its tags and its moves."""
    tags = {}
    with open(source, "rb") as file:
        text = io.TextIOWrapper(zstandard.ZstdDecompressor(max_window_size=2**31).stream_reader(file), errors="replace")
        try:
            for line in text:
                if line.startswith("["):
                    if tag := TAG.match(line):
                        tags[tag[1]] = tag[2]
                elif line.startswith("1. "):
                    base, _, increment = tags.get("TimeControl", "-").partition("+")
                    length = int(base) + 40 * int(increment) if increment else 0
                    is_human = "BOT" not in (tags.get("WhiteTitle"), tags.get("BlackTitle"))
                    moves = CLUTTER.sub(" ", line).split()
                    if length >= 180 and is_human and "Rated" in tags.get("Event", "") and len(moves) >= 30:
                        yield "blitz" if length < 480 else "rapid", tags, " ".join(moves)
                    tags = {}
        except zstandard.ZstdError:
            pass  # The end of a file that was not downloaded completely.


def main(source, target):
    random.seed(7)
    people = {"rapid": collections.defaultdict(list), "blitz": collections.defaultdict(list)}
    for speed, tags, moves in games(source):
        for side in ("White", "Black"):
            people[speed][tags[side]].append((tags["UTCDate"], tags["UTCTime"], int(tags[side + "Elo"]), side[0].lower(), moves))
    rows, chosen = [], []
    for speed, least, wanted in (("rapid", 17, 56), ("blitz", 38, 30)):
        busy = sorted((name for name, own in people[speed].items() if len(own) >= least and name not in chosen), key=lambda name: max(people[speed][name])[2])
        # Spread over all ratings.
        picked = [busy[int(i * max(1, len(busy) / wanted))] for i in range(min(wanted, len(busy)))]
        for name in picked:
            chosen.append(name)
            rows += [(speed, len(chosen), *game[2:]) for game in sorted(people[speed][name])[-LATEST:]]
        print(f"{speed}: {len(picked)} of {len(busy)} people")
    others = [(name, game) for name, own in people["rapid"].items() if name not in chosen for game in own]
    rows += [("rated", 10_000 + i, *game[2:]) for i, (_, game) in enumerate(random.sample(others, min(1200, len(others))))]
    with open(target, "w") as out:
        out.writelines("|".join(map(str, row)) + "\n" for row in rows)
    print(f"{len(rows)} games")


if __name__ == "__main__":
    main(*sys.argv[1:])
