"""Picks rated games from a Lichess database file for the `baseline` task; see docs/PLAYER_MODEL.md.

    python3 -I sample_games.py lichess_db_standard_rated_2026-11.pgn.zst games.txt 150

Takes the first games of ten minutes or more between players within 100 points of each other: as many as asked
for in each band of 200 points from 600 to 2400, nobody twice, no bots. A file that was only partly downloaded will
do. Names are not written. Needs the `zstandard` package.
"""
import collections
import io
import re
import sys

import zstandard

BANDS = range(600, 2400, 200)
TAG = re.compile(r'\[(\w+) "([^"]*)"\]')


def seconds(clock):
    hours, minutes, secs = map(int, clock.split(":"))
    return hours * 3600 + minutes * 60 + secs


def row(tags, text):
    """One line for the `baseline` task, or None if the game does not qualify."""
    try:
        base, increment = map(int, tags["TimeControl"].split("+"))
        white, black = int(tags["WhiteElo"]), int(tags["BlackElo"])
    except (KeyError, ValueError):
        return None
    if base + 40 * increment < 600 or abs(white - black) > 100:
        return None
    if "BOT" in (tags.get("WhiteTitle"), tags.get("BlackTitle")) or tags.get("Termination") not in ("Normal", "Time forfeit"):
        return None
    clocks = [seconds(clock) for clock in re.findall(r"%clk (\d+:\d\d:\d\d)", text)]
    moves = re.sub(r"\{[^}]*\}|\d+\.+|1-0|0-1|1/2-1/2|\$\d+", "", text).split()
    moves = [re.sub(r"[?!]+$", "", move) for move in moves]
    if len(moves) < 30 or len(clocks) != len(moves):
        return None
    spent = [
        max(0, clocks[i - 2] - clock + increment) if i > 1 else max(0, base - clock)
        for i, clock in enumerate(clocks)
    ]
    result = {"1-0": "w", "0-1": "b"}.get(tags["Result"], "d")
    return f"{white} {black} {result}|{' '.join(moves)}|{' '.join(map(str, spent))}\n"


def main(source, target, per_band):
    taken, seen, tags = collections.Counter(), set(), {}
    with open(source, "rb") as file, open(target, "w") as out:
        text = io.TextIOWrapper(zstandard.ZstdDecompressor().stream_reader(file), errors="replace")
        try:
            for line in text:
                if line.startswith("["):
                    if tag := TAG.match(line):
                        tags[tag[1]] = tag[2]
                    continue
                if not line.startswith("1. "):
                    continue
                game, tags = tags, {}
                written = row(game, line)
                if written is None or game["White"] in seen or game["Black"] in seen:
                    continue
                band = (int(game["WhiteElo"]) + int(game["BlackElo"])) // 400 * 200
                if band not in BANDS or taken[band] >= per_band:
                    continue
                seen |= {game["White"], game["Black"]}
                out.write(written)
                taken[band] += 1
                if all(taken[band] >= per_band for band in BANDS):
                    break
        except (zstandard.ZstdError, EOFError) as end:
            print("The file ends early:", end)
    print(dict(sorted(taken.items())))


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2], int(sys.argv[3]))
