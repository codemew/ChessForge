# ChessForge

An Android chess coach: play, review, lessons, training and a player model. It works offline and has no accounts.
Kotlin and Compose; Stockfish runs as a separate process. The README describes the modules, building and testing.
`docs/ROADMAP.md` says what is done, `docs/ASSESSMENT.md` why it is built this way, and `docs/PLAYER_MODEL.md` how
the player model and the Twin were measured.

## The knowledge base must always fit the code

`graphify-out/` is a map of the code, drawn by [Graphify](https://pypi.org/project/graphifyy/) and committed.

- **Ask it first** when you look for something: `tools/knowledge.sh query "how does the coach decide to speak"`,
  `explain Teacher`, `def`, `callers`, `callees`, `tests` or `outline`. Then read only the lines it names. A few files
  use Kotlin that its parser does not know; if something seems to be missing, search as usual.
- **Draw it again after every change to the code**: `tools/knowledge.sh update`. The new map belongs in the same commit.
- **Before every pull request**, and before merging into `main`: `tools/knowledge.sh check` must pass.
- **After every merge into `main`** the workflow `.github/workflows/knowledge.yml` draws it again on GitHub and commits it
  to `main` if it had to change. So get `main` before you go on. If that workflow fails, get `main`, run
  `tools/knowledge.sh update` and commit the map. After a conflict in `graphify-out`, take either side and draw it again.
- Hooks in `.claude/settings.json` draw it at every `git commit`, `merge`, `pull` and `rebase` that Claude runs. They
  cannot see commits made elsewhere, and the workflow only looks after `main`, so the rules above still count.
- When a change makes something in `README.md`, `docs/` or this file untrue, correct it in the same commit.

## Working here

- **Everything goes into `main` through a pull request**, and nothing finished stays behind on another branch. Work on a
  branch made from the latest `main`. Once the full check and `tools/knowledge.sh check` pass, open the pull request and
  merge it with a merge commit, without asking again. If `main` has moved on, merge it into the branch and check again.
- `.github/workflows/checks.yml` runs the same checks on every pull request. Wait until they are green before merging: a test may pass here
  and fail there. A new module has to belong to one of its parts.
- Tests leave nothing to luck. What the app decides by chance gets its `Random` from outside. The real Stockfish counts positions in
  tests and not time (`EngineSettings(ignoresTime = true)`), or a slow machine gets other answers.
- Nobody pushes to `main` directly but the workflow that draws the map, and nobody ever forces it. Work that is unfinished
  or fails a check stays on its branch, and the user is told.
- Warnings and lint warnings are errors. The full check is `./gradlew test lintDebug`. Run it before merging.
- Never show invented chess: evaluations come from Stockfish, moves are checked by `core:chess`, and what the app says
  about a player comes from their games. Say what was measured, and on what.
- `core` modules return data; sentences for people are string resources in the `ui` and `feature` modules, or files in
  `core/knowledge/src/main/resources/knowledge/en/`. British English, one or two plain sentences on a card.
- **Every text exists in Bengali too**, in `values-bn/` and `knowledge/bn/`, and changes together with the English one. Bengali speaks to the
  player as তুমি, writes numbers in Bengali digits, and keeps moves and evaluations as they are. In code, show a number with `digits()` or a
  `%d` in a resource, and the name of an opening with `spokenOpening()`. `docs/ASSESSMENT.md` has the words to use for chess.
- Games between two people get no engine, coach or review. Games without take-backs get no coach. Moves made after help
  do not count for the player model or the Twin.
- A change to the database needs a new version, an automatic migration, the exported schema and a migration test.
- Tests have sentences as names and use Truth. If a test guards a fix, check that it fails without the fix.
