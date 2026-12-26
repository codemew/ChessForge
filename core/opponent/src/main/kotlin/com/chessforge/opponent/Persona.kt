package com.chessforge.opponent

import com.chessforge.game.Style

/** A way of playing: how much each [Trait] of a move appeals. Negative for what it avoids. */
class Persona(private val tastes: Map<Trait, Double>) {
    constructor(vararg tastes: Pair<Trait, Double>) : this(mapOf(*tastes))

    /** The only traits that matter to it. */
    val traits: Set<Trait> get() = tastes.keys
    val setsTraps: Boolean get() = (tastes[Trait.BAIT] ?: 0.0) > 0
    val isNeutral: Boolean get() = tastes.isEmpty()

    fun appeal(traits: Map<Trait, Double>): Double = traits.entries.sumOf { (trait, strength) -> strength * (tastes[trait] ?: 0.0) }.coerceIn(-1.5, 2.0)

    /** How much it cares about [trait]. */
    operator fun get(trait: Trait): Double = tastes[trait] ?: 0.0

    companion object {
        /** Null for a style that is not the same for everybody. */
        fun of(style: Style): Persona? = PERSONAS[style]

        private val PERSONAS = mapOf(
            Style.UNIVERSAL to Persona(),
            Style.MATERIALIST to Persona(Trait.GRAB to 1.3, Trait.THREAT to 0.4, Trait.SACRIFICE to -1.2),
            Style.ATTACKER to Persona(
                Trait.ASSAULT to 1.3, Trait.STORM to 1.0, Trait.CHECK to 0.3, Trait.SACRIFICE to 0.6, Trait.TRADE to -0.8,
            ),
            Style.DEFENDER to Persona(
                Trait.SAFETY to 1.3, Trait.STRUCTURE to 0.6, Trait.TRADE to 0.4, Trait.SACRIFICE to -1.0, Trait.STORM to -0.6,
                Trait.KING_SHIELD to -0.5, Trait.SPACE to -0.4,
            ),
            Style.HUNTER to Persona(Trait.THREAT to 1.2, Trait.CHECK to 0.3, Trait.TENSION to 0.5, Trait.SACRIFICE to 0.4, Trait.TRADE to -0.4),
            Style.INITIATIVE to Persona(
                Trait.THREAT to 0.8, Trait.CHECK to 0.7, Trait.DEVELOPMENT to 0.6, Trait.ASSAULT to 0.4, Trait.SPACE to 0.3,
            ),
            Style.GAMBITEER to Persona(
                Trait.SACRIFICE to 1.5, Trait.DEVELOPMENT to 0.7, Trait.ASSAULT to 0.5, Trait.GRAB to -0.5, Trait.TRADE to -0.4,
            ),
            Style.TRAPPER to Persona(Trait.BAIT to 1.6, Trait.THREAT to 0.2),
            Style.ENDGAME to Persona(Trait.TRADE to 1.4, Trait.ACTIVE_KING to 0.6, Trait.PASSED_PAWN to 0.7, Trait.STRUCTURE to 0.3),
            Style.POSITIONAL to Persona(
                Trait.ACTIVITY to 0.5, Trait.STRUCTURE to 0.9, Trait.DEVELOPMENT to 0.3, Trait.SPACE to 0.2, Trait.SACRIFICE to -0.5, Trait.CHECK to -0.3,
            ),
            Style.COUNTERATTACKER to Persona(
                Trait.COUNTER to 1.2, Trait.TENSION to 0.8, Trait.SAFETY to 0.5, Trait.STORM to -0.5, Trait.SPACE to -0.4,
            ),
            Style.SQUEEZER to Persona(Trait.RESTRICTION to 1.3, Trait.SPACE to 0.8, Trait.TRADE to -0.7, Trait.CHECK to -0.3, Trait.SACRIFICE to -0.3),
        )
    }
}
