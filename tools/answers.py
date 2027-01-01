#!/usr/bin/env python3
"""Asks Stockfish about every position in the openings, and writes what Professor Hoot teaches: core/knowledge's answers.tsv.

The positions are those that the named openings in names.tsv go through, and the lines that Professor Hoot teaches, that the computer
knows by heart, and that end in a trap. For each of them Stockfish looks at its six best moves.
A move from the books is a good answer if it costs less than 5% of the chance to win, as everywhere in the app. Any other has to cost
less than 2%, about a fifth of a pawn: there are many of them, and nobody can learn them all. What the books play although it costs more
is kept too, with what it is worth, because somebody will play it.

Stockfish counts positions, not time, and starts from nothing each time, so the same program always gives the same file.

    pip install chess
    ./gradlew :engine:native:buildHostEngine
    tools/answers.py            writes the file; what is known already is kept in build/answers.jsonl

Each line of the file: the position (as in names.tsv), the good answers, the other moves from the books. A move is written e2e4=35, in
hundredths of a pawn for the side to move, or e2e4=#3 for a mate in three. Where no named opening goes on, Stockfish's reply follows: e2e4=35/c7c5.
"""
import json
import math
import pathlib
import subprocess
import sys
from concurrent.futures import ThreadPoolExecutor

import chess

ROOT = pathlib.Path(__file__).parent.parent
DATA = ROOT / "core/knowledge/src/main/resources/knowledge"
ENGINE = ROOT / "engine/native/build/host/stockfish"
KNOWN = ROOT / "build/answers.jsonl"
NODES, LINES, HELPERS = 600_000, 6, 4
SMALL_COST, TINY_COST = 0.05, 0.02


def key(board):
    """The number that OpeningNames knows a position by: FNV-1a of the first four fields of its FEN."""
    value = 0xCBF29CE484222325
    for char in board.epd(en_passant="legal"):
        value = ((value ^ ord(char)) * 0x100000001B3) & 0xFFFFFFFFFFFFFFFF
    return f"{value:x}"


def chance(score):
    """The chance to win, as core/analysis counts it. A mate is a number beyond all others."""
    if abs(score) > MATE - 1000:
        return 1.0 if score > 0 else 0.0
    return 1 / (1 + math.exp(-0.00368208 * max(-1000, min(1000, score))))


MATE = 100_000


def number(words):
    kind, value = words[0], int(words[1])
    return value if kind == "cp" else (MATE - value if value > 0 else -MATE - value)


def shown(score):
    if abs(score) < MATE - 1000:
        return str(score)
    return f"#{MATE - score}" if score > 0 else f"#{-MATE - score}"


class Engine:
    def __init__(self):
        self.process = subprocess.Popen([str(ENGINE)], stdin=subprocess.PIPE, stdout=subprocess.PIPE, text=True, bufsize=1)
        self.say("uci", f"setoption name MultiPV value {LINES}", "setoption name Hash value 64", "isready")
        self.until("readyok")

    def say(self, *commands):
        self.process.stdin.write("".join(c + "\n" for c in commands))

    def until(self, word):
        lines = []
        while not (line := self.process.stdout.readline()).startswith(word):
            if not line:
                raise RuntimeError("Stockfish has stopped")
            lines.append(line.split())
        return lines

    def look(self, fen):
        """The best moves with their worth and the reply to each, from the deepest search that looked at all of them."""
        self.say("ucinewgame", f"position fen {fen}", f"go nodes {NODES}")
        by_depth = {}
        for words in self.until("bestmove"):
            if words[:2] != ["info", "depth"] or "pv" not in words or "lowerbound" in words or "upperbound" in words:
                continue
            at = words.index("score")
            line = words[words.index("pv") + 1:]
            by_depth.setdefault(int(words[2]), {})[int(words[words.index("multipv") + 1])] = [line[0], number(words[at + 1:]), line[1] if len(line) > 1 else None]
        most = max(len(lines) for lines in by_depth.values())
        best = by_depth[max(depth for depth, lines in by_depth.items() if len(lines) == most)]
        return sorted(best.values(), key=lambda line: -line[1])


def lines():
    """What the app knows by heart apart from the names, in the usual notation."""
    for name in ("en/openings.txt", "en/traps.txt"):
        yield from (row[5:] for row in (DATA / name).read_text().splitlines() if row.startswith("line "))
    yield from (row.split(": ", 1)[1] for row in (DATA / "repertoire.txt").read_text().splitlines() if ": " in row and not row.startswith("#"))


def positions():
    """Every position on the way through the openings, with the moves the books play there."""
    books, boards = {}, {}

    def walk(moves, play):
        board = chess.Board()
        for move in moves.split():
            at = key(board)
            boards.setdefault(at, board.fen())
            played = play(board, move)
            if played.uci() not in books.setdefault(at, []):
                books[at].append(played.uci())
        last = key(board)
        boards.setdefault(last, board.fen())
        books.setdefault(last, [])
        return last

    for row in (DATA / "names.tsv").read_text().splitlines():
        _, _, moves, last = row.split("\t")
        if walk(moves, chess.Board.push_uci) != last:
            raise SystemExit(f"{row}: names.tsv knows this position by another number")
    for line in lines():
        walk(line.translate({ord(mark): None for mark in "?!"}), chess.Board.push_san)
    return books, boards


def main():
    books, boards = positions()
    KNOWN.parent.mkdir(exist_ok=True)
    found = {}
    if KNOWN.exists():
        for line in KNOWN.read_text().splitlines():
            entry = json.loads(line)
            if entry["nodes"] == NODES:
                found[entry["at"]] = entry["lines"]
    waiting = [at for at in boards if at not in found]
    print(f"{len(boards)} positions, {len(waiting)} to look at", flush=True)

    with KNOWN.open("a") as log:
        def work(share):
            engine = Engine()
            for at in share:
                lines = [] if chess.Board(boards[at]).is_game_over() else engine.look(boards[at])
                found[at] = lines
                log.write(json.dumps({"at": at, "nodes": NODES, "lines": lines}) + "\n")
                if len(found) % 200 == 0:
                    log.flush()
                    print(len(found), flush=True)

        with ThreadPoolExecutor(HELPERS) as helpers:
            list(helpers.map(work, [waiting[i::HELPERS] for i in range(HELPERS)]))

    rows = []
    for at, fen in boards.items():
        lines = found[at]
        if not lines:
            continue
        best = lines[0][1]
        worth = {move: score for move, score, _ in lines}
        reply = {move: answer for move, _, answer in lines}
        after = {}
        for move in [*worth, *books[at]]:
            board = chess.Board(fen)
            board.push_uci(move)
            after[move] = key(board)
            # Beyond the six best, a move is worth what the position after it is worth to the other side.
            if move not in worth:
                worth[move] = min(best, -found[after[move]][0][1] if found.get(after[move]) else 0)
        ranked = sorted(worth, key=lambda move: -worth[move])
        good = [move for move in ranked if chance(best) - chance(worth[move]) < (SMALL_COST if move in books[at] else TINY_COST)]
        others = [move for move in ranked if move not in good and move in books[at]]

        def write(moves):
            return " ".join(f"{m}={shown(worth[m])}" + ("" if after[m] in boards or not reply.get(m) else f"/{reply[m]}") for m in moves)

        rows.append(f"{at}\t{write(good)}\t{write(others)}".rstrip("\t"))
    (DATA / "answers.tsv").write_text("\n".join(sorted(rows)) + "\n")
    print(f"{len(rows)} lines written")


if __name__ == "__main__":
    sys.exit(main())
