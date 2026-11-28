package io.github.yunusemreakdeniz.zaroyunu

import kotlin.random.Random

/** Bright colours for dice and players; white pips read well on each. */
val DICE_COLORS = listOf(
    0xFFE53935, 0xFF1E88E5, 0xFF43A047, 0xFFFB8C00, 0xFF8E24AA, 0xFF00ACC1,
)

data class Player(
    val name: String,
    val color: Long,
    val isBot: Boolean = false,
    val total: Int = 0,
)

/** What the last roll did, for the message under the dice. */
enum class RollOutcome { NONE, ADDED, BUST, WIPED }

/**
 * "Bire Dikkat" (a Pig-style race): on your turn roll as often as you like and the dice add up;
 * a 1 burns the points of this turn and passes the turn. With two dice, double 1s also wipe your
 * saved total. Bank ("Kaydet") to keep them. First to [target] wins.
 *
 * Immutable: every move returns a new state, which keeps the UI and the tests simple.
 */
data class DiceRace(
    val players: List<Player>,
    val target: Int = 100,
    val diceCount: Int = 2,
    val current: Int = 0,
    val turnPoints: Int = 0,
    val lastRoll: List<Int> = emptyList(),
    val outcome: RollOutcome = RollOutcome.NONE,
    val turns: Int = 1,
    val winner: Int? = null,
) {
    init {
        require(players.isNotEmpty()) { "at least one player" }
        require(diceCount in 1..2) { "one or two dice" }
    }

    val player: Player get() = players[current]
    val solo: Boolean get() = players.size == 1

    fun roll(random: Random = Random.Default): DiceRace = rollWith(List(diceCount) { random.nextInt(1, 7) })

    /** A roll with known faces (used by [roll] and by tests). */
    fun rollWith(faces: List<Int>): DiceRace {
        if (winner != null) return this
        require(faces.size == diceCount && faces.all { it in 1..6 })
        return when {
            diceCount == 2 && faces.all { it == 1 } -> {
                val wiped = players.mapIndexed { i, p -> if (i == current) p.copy(total = 0) else p }
                copy(players = wiped, lastRoll = faces, outcome = RollOutcome.WIPED, turnPoints = 0).next()
            }
            faces.any { it == 1 } -> copy(lastRoll = faces, outcome = RollOutcome.BUST, turnPoints = 0).next()
            else -> {
                val points = turnPoints + faces.sum()
                val reached = player.total + points >= target
                copy(lastRoll = faces, outcome = RollOutcome.ADDED, turnPoints = points)
                    .let { if (reached) it.bank() else it }
            }
        }
    }

    /** Keep the points of this turn ("Kaydet"). */
    fun bank(): DiceRace {
        if (winner != null) return this
        val total = player.total + turnPoints
        val banked = players.mapIndexed { i, p -> if (i == current) p.copy(total = total) else p }
        val after = copy(players = banked, turnPoints = 0)
        return if (total >= target) after.copy(winner = current) else after.next()
    }

    private fun next(): DiceRace {
        val nextIndex = (current + 1) % players.size
        return copy(current = nextIndex, turnPoints = 0, turns = if (nextIndex == 0) turns + 1 else turns)
    }

    /** A simple computer opponent: bank at 20 or when that is enough to win. */
    fun botShouldBank(): Boolean = turnPoints >= 20 || player.total + turnPoints >= target
}

/** Free rolling: any number of colourful dice, each can be held so it keeps its face. */
data class FreeDice(
    val faces: List<Int> = List(2) { 6 },
    val held: Set<Int> = emptySet(),
    val history: List<List<Int>> = emptyList(),
) {
    val sum: Int get() = faces.sum()

    fun withCount(count: Int): FreeDice {
        val n = count.coerceIn(1, 6)
        val resized = List(n) { faces.getOrElse(it) { 6 } }
        return copy(faces = resized, held = held.filter { it < n }.toSet())
    }

    fun toggleHold(index: Int): FreeDice =
        copy(held = if (index in held) held - index else held + index)

    fun roll(random: Random = Random.Default): FreeDice {
        val rolled = faces.mapIndexed { i, f -> if (i in held) f else random.nextInt(1, 7) }
        return copy(faces = rolled, history = (listOf(rolled) + history).take(MAX_HISTORY))
    }

    companion object {
        const val MAX_HISTORY = 8
    }
}
