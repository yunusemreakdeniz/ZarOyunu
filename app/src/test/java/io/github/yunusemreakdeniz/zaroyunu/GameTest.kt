package io.github.yunusemreakdeniz.zaroyunu

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameTest {
    private fun race(n: Int = 2, dice: Int = 2, target: Int = 100) =
        DiceRace(players = List(n) { Player("P$it", DICE_COLORS[it]) }, diceCount = dice, target = target)

    @Test
    fun rollsAddUpAndBankingKeepsThem() {
        val g = race().rollWith(listOf(3, 4)).rollWith(listOf(6, 6))
        assertEquals(19, g.turnPoints)
        val banked = g.bank()
        assertEquals(19, banked.players[0].total)
        assertEquals(1, banked.current)
    }

    @Test
    fun aOneBurnsTheTurnAndPasses() {
        val g = race().rollWith(listOf(5, 5)).rollWith(listOf(1, 4))
        assertEquals(RollOutcome.BUST, g.outcome)
        assertEquals(0, g.players[0].total)
        assertEquals(1, g.current)
    }

    @Test
    fun doubleOnesWipeTheSavedTotal() {
        var g = race().rollWith(listOf(6, 6)).bank() // P0 has 12
        g = g.rollWith(listOf(2, 2)).bank() // P1 has 4, back to P0
        g = g.rollWith(listOf(1, 1))
        assertEquals(RollOutcome.WIPED, g.outcome)
        assertEquals(0, g.players[0].total)
    }

    @Test
    fun reachingTheTargetWinsAtOnce() {
        val g = race(target = 10).rollWith(listOf(5, 6))
        assertEquals(0, g.winner)
        assertEquals(g, g.rollWith(listOf(2, 2)))
    }

    @Test
    fun soloCountsTurns() {
        var g = race(n = 1, dice = 1, target = 1000)
        g = g.rollWith(listOf(4)).bank()
        g = g.rollWith(listOf(1))
        assertEquals(3, g.turns)
        assertTrue(g.solo)
        assertNull(g.winner)
    }

    @Test
    fun theBotBanksAtTwenty() {
        val g = race().rollWith(listOf(6, 6)).rollWith(listOf(4, 5))
        assertTrue(g.botShouldBank())
    }

    @Test
    fun heldDiceKeepTheirFaces() {
        var d = FreeDice(faces = listOf(2, 5, 3)).toggleHold(1)
        repeat(20) { d = d.roll(Random(it)) }
        assertEquals(5, d.faces[1])
        assertEquals(FreeDice.MAX_HISTORY, d.history.size)
        assertEquals(listOf(2, 5), FreeDice(faces = listOf(2, 5, 3)).withCount(2).faces)
    }
}
