package com.chessforge.learn

import androidx.annotation.StringRes

/** What puzzles can be about, by the names the collection uses, in groups from mates to endgames. */
val THEMES: Map<String, Int> = mapOf(
    "mateIn1" to R.string.learn_theme_mate_in1,
    "mateIn2" to R.string.learn_theme_mate_in2,
    "mateIn3" to R.string.learn_theme_mate_in3,
    "mateIn4" to R.string.learn_theme_mate_in4,
    "backRankMate" to R.string.learn_theme_back_rank_mate,
    "smotheredMate" to R.string.learn_theme_smothered_mate,
    "operaMate" to R.string.learn_theme_opera_mate,
    "anastasiaMate" to R.string.learn_theme_anastasia_mate,
    "arabianMate" to R.string.learn_theme_arabian_mate,
    "hookMate" to R.string.learn_theme_hook_mate,
    "dovetailMate" to R.string.learn_theme_dovetail_mate,
    "bodenMate" to R.string.learn_theme_boden_mate,
    "hangingPiece" to R.string.learn_theme_hanging_piece,
    "fork" to R.string.learn_theme_fork,
    "pin" to R.string.learn_theme_pin,
    "skewer" to R.string.learn_theme_skewer,
    "discoveredAttack" to R.string.learn_theme_discovered_attack,
    "doubleCheck" to R.string.learn_theme_double_check,
    "trappedPiece" to R.string.learn_theme_trapped_piece,
    "capturingDefender" to R.string.learn_theme_capturing_defender,
    "deflection" to R.string.learn_theme_deflection,
    "attraction" to R.string.learn_theme_attraction,
    "interference" to R.string.learn_theme_interference,
    "intermezzo" to R.string.learn_theme_intermezzo,
    "clearance" to R.string.learn_theme_clearance,
    "xRayAttack" to R.string.learn_theme_xray_attack,
    "sacrifice" to R.string.learn_theme_sacrifice,
    "quietMove" to R.string.learn_theme_quiet_move,
    "defensiveMove" to R.string.learn_theme_defensive_move,
    "zugzwang" to R.string.learn_theme_zugzwang,
    "kingsideAttack" to R.string.learn_theme_kingside_attack,
    "queensideAttack" to R.string.learn_theme_queenside_attack,
    "exposedKing" to R.string.learn_theme_exposed_king,
    "attackingF2F7" to R.string.learn_theme_attacking_f7,
    "pawnEndgame" to R.string.learn_theme_pawn_endgame,
    "rookEndgame" to R.string.learn_theme_rook_endgame,
    "bishopEndgame" to R.string.learn_theme_bishop_endgame,
    "knightEndgame" to R.string.learn_theme_knight_endgame,
    "queenEndgame" to R.string.learn_theme_queen_endgame,
    "queenRookEndgame" to R.string.learn_theme_queen_rook_endgame,
    "advancedPawn" to R.string.learn_theme_advanced_pawn,
    "promotion" to R.string.learn_theme_promotion,
    "underPromotion" to R.string.learn_theme_under_promotion,
    "enPassant" to R.string.learn_theme_en_passant,
    "castling" to R.string.learn_theme_castling,
    "veryLong" to R.string.learn_theme_very_long,
)

/** Groups of [THEMES] for a list, each with its title. */
val THEME_GROUPS: List<Pair<Int, List<String>>> = listOf(
    R.string.learn_themes_mates to listOf("mateIn1", "mateIn2", "mateIn3", "mateIn4", "backRankMate", "smotheredMate", "operaMate", "anastasiaMate", "arabianMate", "hookMate", "dovetailMate", "bodenMate"),
    R.string.learn_themes_tactics to listOf(
        "hangingPiece", "fork", "pin", "skewer", "discoveredAttack", "doubleCheck", "trappedPiece", "capturingDefender", "deflection", "attraction", "interference", "intermezzo",
        "clearance", "xRayAttack", "sacrifice",
    ),
    R.string.learn_themes_play to listOf("quietMove", "defensiveMove", "zugzwang", "kingsideAttack", "queensideAttack", "exposedKing", "attackingF2F7", "veryLong"),
    R.string.learn_themes_endgames to listOf(
        "pawnEndgame", "rookEndgame", "bishopEndgame", "knightEndgame", "queenEndgame", "queenRookEndgame", "advancedPawn", "promotion", "underPromotion",
    ),
    R.string.learn_themes_rules to listOf("enPassant", "castling"),
)

/** What a training is called. */
@get:StringRes
val StudyKind.label: Int
    get() = when (this) {
        StudyKind.LESSON, StudyKind.REVISION, StudyKind.EXAMINATION -> R.string.learn_academy_title
        StudyKind.GAME -> R.string.learn_games
        StudyKind.PUZZLES -> R.string.learn_training_puzzles
        StudyKind.THINKING -> R.string.learn_training_thinking
        StudyKind.CALCULATION -> R.string.learn_training_calculation
        StudyKind.REPERTOIRE -> R.string.learn_training_repertoire
        StudyKind.SQUARES -> R.string.learn_training_squares
        StudyKind.FOLLOWING -> R.string.learn_training_following
        StudyKind.STILL -> R.string.learn_training_still
        StudyKind.PLACING -> R.string.learn_training_placing
        StudyKind.BLINDFOLD -> R.string.learn_training_blindfold
    }
