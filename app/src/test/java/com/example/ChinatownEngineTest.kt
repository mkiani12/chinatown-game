package com.example

import com.example.game.engine.ChinatownBoardLayout
import com.example.game.engine.ChinatownEngine
import com.example.game.model.ActionTypes
import com.example.game.model.BusinessType
import com.example.game.model.GameMode
import com.example.game.model.GamePhase
import com.example.game.model.LobbySeat
import com.example.game.model.PlayerAction
import com.example.game.model.TradeOffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChinatownEngineTest {

    private val threeSeats = listOf(
        LobbySeat("p1", "Mei", 0),
        LobbySeat("p2", "Ray", 1),
        LobbySeat("p3", "Lin", 2),
    )

    @Test
    fun boardHasExactly85LotsAcross6BlocksAndIntraBlockAdjacencyOnly() {
        assertEquals(85, ChinatownBoardLayout.lots.size)
        assertEquals((1..85).toSet(), ChinatownBoardLayout.lotById.keys)
        assertEquals(setOf(1, 2, 3, 4, 5, 6), ChinatownBoardLayout.lots.map { it.blockId }.toSet())
        // Lot 3 (col 3, row 0, Block 1) must NOT be adjacent to Lot 15 (col 4, row 0, Block 2) across Mott St
        assertFalse(15 in ChinatownBoardLayout.neighborsOf(3))
        // Lot 1 (col 1, row 0, Block 1) IS adjacent to Lot 2 (2,0) and Lot 4 (1,1)
        assertTrue(2 in ChinatownBoardLayout.neighborsOf(1))
        assertTrue(4 in ChinatownBoardLayout.neighborsOf(1))
    }

    @Test
    fun shopBagHas90TilesAndOfficialPayoutsMatchRules() {
        assertEquals(90, BusinessType.entries.sumOf { it.tileCount })
        assertEquals(10_000, ChinatownEngine.payoutFor(BusinessType.RESTAURANT, 1))
        assertEquals(40_000, ChinatownEngine.payoutFor(BusinessType.RESTAURANT, 3))
        assertEquals(50_000, ChinatownEngine.payoutFor(BusinessType.TEA_HOUSE, 3))
        assertEquals(140_000, ChinatownEngine.payoutFor(BusinessType.RESTAURANT, 6))
    }

    @Test
    fun fullYearLoopExecutesAtomicTradeBuildAndIncome() {
        var state = ChinatownEngine.createNewGame("test_1", GameMode.PASS_AND_PLAY, threeSeats, seed = 42L)
        assertEquals(1, state.year)
        assertEquals(GamePhase.DEAL_LOTS, state.phaseEnum())

        // Phase 1: All 3 players keep 5 of 7 dealt lots
        for (p in state.players) {
            val keep = p.dealtLotIds.take(5)
            state = ChinatownEngine.applyAction(
                state,
                PlayerAction("a_keep_${p.id}", p.id, ActionTypes.KEEP_LOTS, keptLotIds = keep)
            ).getOrThrow()
        }
        assertEquals(GamePhase.DRAW_SHOPS, state.phaseEnum())

        // Phase 2: All 3 players draw 5 shop tiles
        for (p in state.players) {
            state = ChinatownEngine.applyAction(
                state,
                PlayerAction("a_draw_${p.id}", p.id, ActionTypes.DRAW_SHOPS)
            ).getOrThrow()
        }
        assertEquals(GamePhase.TRADE, state.phaseEnum())
        assertEquals(5, state.playerById("p1")!!.shopHand.size)

        // Phase 3: P1 proposes cash + lot trade to P2, P2 accepts atomically
        val p1Lot = ChinatownEngine.ownedLotsForPlayer(state, "p1").first().lotId
        val p2Lot = ChinatownEngine.ownedLotsForPlayer(state, "p2").first().lotId
        val offer = TradeOffer(
            offerId = "offer_1",
            fromPlayerId = "p1",
            toPlayerId = "p2",
            offeredCash = 10_000,
            offeredLots = listOf(p1Lot),
            requestedLots = listOf(p2Lot),
        )
        state = ChinatownEngine.applyAction(
            state,
            PlayerAction("a_prop", "p1", ActionTypes.PROPOSE_TRADE, tradeOffer = offer)
        ).getOrThrow()
        state = ChinatownEngine.applyAction(
            state,
            PlayerAction("a_acc", "p2", ActionTypes.RESPOND_TRADE, tradeOfferId = "offer_1", acceptTrade = true)
        ).getOrThrow()

        assertEquals(40_000, state.playerById("p1")!!.cash)
        assertEquals(60_000, state.playerById("p2")!!.cash)
        assertEquals("p2", state.lot(p1Lot).ownerId)
        assertEquals("p1", state.lot(p2Lot).ownerId)

        // Everyone finishes trading -> BUILD phase
        for (p in state.players) {
            state = ChinatownEngine.applyAction(
                state,
                PlayerAction("a_dt_${p.id}", p.id, ActionTypes.TOGGLE_DONE_TRADING, doneFlag = true)
            ).getOrThrow()
        }
        assertEquals(GamePhase.BUILD, state.phaseEnum())

        // P1 builds a shop on p2Lot (which P1 now owns)
        val p1Shop = state.playerById("p1")!!.shopHand.first()
        state = ChinatownEngine.applyAction(
            state,
            PlayerAction("a_bld", "p1", ActionTypes.PLACE_SHOP, targetLotId = p2Lot, shopType = p1Shop)
        ).getOrThrow()
        assertEquals(p1Shop, state.lot(p2Lot).businessType)

        // Everyone finishes building -> INCOME phase credits $10,000 to P1
        for (p in state.players) {
            state = ChinatownEngine.applyAction(
                state,
                PlayerAction("a_db_${p.id}", p.id, ActionTypes.TOGGLE_DONE_BUILDING, doneFlag = true)
            ).getOrThrow()
        }
        assertEquals(GamePhase.INCOME, state.phaseEnum())
        assertEquals(50_000, state.playerById("p1")!!.cash)
        assertEquals(10_000, state.playerById("p1")!!.lastRoundIncome)

        // Advance to Year 2
        state = ChinatownEngine.applyAction(
            state,
            PlayerAction("a_adv", "p1", ActionTypes.ADVANCE_INCOME)
        ).getOrThrow()
        assertEquals(2, state.year)
        assertEquals(GamePhase.DEAL_LOTS, state.phaseEnum())
    }
}
