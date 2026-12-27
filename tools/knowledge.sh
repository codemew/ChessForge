#!/usr/bin/env bash
# The knowledge base: a map of the code, drawn by Graphify and committed in graphify-out/.
#
#   tools/knowledge.sh update       draws it again; do this after every change to the code
#   tools/knowledge.sh check        fails if the committed map no longer fits the code
#   tools/knowledge.sh query "…"    asks it; so do explain, def, callers, callees, tests, outline, path
#
# It reads the code on this computer and sends it nowhere. It needs uv: https://docs.astral.sh/uv
set -euo pipefail
cd "$(dirname "$0")/.."

# All of these are fixed, so that everybody draws the same map. Python 3.11, for one, draws another.
version=0.9.133
python=3.13
until=2026-12-26T18:00:00Z

out=graphify-out
map=("$out/graph.json" "$out/GRAPH_REPORT.md")

graphify() {
    uvx --quiet --python "$python" --from "graphifyy==$version" --exclude-newer "$until" graphify "$@"
}

# The map without the commit it was drawn at, which says nothing about the code.
drawing() {
    sed -E 's/"built_at_commit": ?"[0-9a-f]*"//' "$1/graph.json" 2> /dev/null
}

# Draws the map from scratch. Graphify can also redraw only what has changed, but then the same code gives different maps,
# depending on what it looked like before. Files that have not changed are not read again either way.
draw() {
    local old
    old=$(mktemp -d)
    cp "${map[@]}" "$old" 2> /dev/null || true
    [[ ! -d $out ]] || find "$out" -mindepth 1 -maxdepth 1 ! -name cache -exec rm -rf {} +
    if ! graphify update . > "$old/log" 2>&1; then
        cat "$old/log" >&2
        mkdir -p "$out"
        cp "$old/graph.json" "$old/GRAPH_REPORT.md" "$out" 2> /dev/null || true
        rm -rf "$old"
        echo "The knowledge base could not be drawn, so it stays as it was." >&2
        exit 1
    fi
    sed -i.bak '1s/- .* (/- ChessForge (/' "$out/GRAPH_REPORT.md" && rm "$out/GRAPH_REPORT.md.bak"
    # Nothing to commit if only the date and the commit are new.
    if cmp -s <(drawing "$old") <(drawing "$out"); then cp "$old/graph.json" "$old/GRAPH_REPORT.md" "$out"; fi
    rm -rf "$old"
}

if ! command -v uvx > /dev/null; then
    echo "The knowledge base needs uv: https://docs.astral.sh/uv" >&2
    exit 1
fi

case "${1:-}" in
    update)
        draw
        echo "The knowledge base fits the code: $(grep -m 1 -o '[0-9]* nodes.*edges' "${map[1]}")."
        ;;
    check)
        draw
        if [[ -n $(git status --porcelain -- "${map[@]}") ]]; then
            echo "The knowledge base was out of date. It is drawn again now: commit graphify-out." >&2
            exit 1
        fi
        echo "The knowledge base fits the code."
        ;;
    "" | -h | --help)
        sed -n '2,8s/^# \{0,1\}//p' "$0"
        ;;
    *)
        graphify "$@"
        ;;
esac
