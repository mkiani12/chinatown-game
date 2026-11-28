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

    @Test
    fun duplicatePlayerNamesAreMarkedSequentiallyWhileUniqueNamesStayUntouched() {
        val rawSeats = listOf(
            LobbySeat("p1", "Ali", 0, avatarId = 3),
            LobbySeat("p2", "ali", 1, avatarId = 7),
            LobbySeat("p3", "Sara", 2, avatarId = 12),
            LobbySeat("p4", "  Ali  ", 3, avatarId = 19),
        )
        val deduped = ChinatownEngine.deduplicateSeatNames(rawSeats)
        assertEquals(listOf("Ali 1", "ali 2", "Sara", "Ali 3"), deduped.map { it.name })

        // Verify createNewGame applies the same deduplication and preserves avatarId
        val game = ChinatownEngine.createNewGame("dedup_test", GameMode.PASS_AND_PLAY, rawSeats, seed = 7L)
        assertEquals(listOf("Ali 1", "ali 2", "Sara", "Ali 3"), game.players.map { it.name })
        assertEquals(listOf(3, 7, 12, 19), game.players.map { it.avatarId })
    }

    @Test
    fun smartBotReplacesLeavingPlayerAndActivelyTradesAndBuilds() {
        var state = ChinatownEngine.createNewGame("bot_test", GameMode.PASS_AND_PLAY, threeSeats, seed = 99L)
        // Player 2 leaves — Smart Bot takes over
        state = ChinatownEngine.replacePlayerWithBot(state, "p2")
        assertTrue(state.playerById("p2")!!.isBot)

        // Phase 1: Human p1 & p3 keep lots, Smart Bot p2 picks its own lots
        for (pid in listOf("p1", "p3")) {
            val keep = state.playerById(pid)!!.dealtLotIds.take(5)
            state = ChinatownEngine.applyAction(
                state,
                PlayerAction("k_$pid", pid, ActionTypes.KEEP_LOTS, keptLotIds = keep)
            ).getOrThrow()
        }
        val botKeepAction = com.example.game.engine.ChinatownSmartBotEngine.nextActionForBot(state, "p2")
        assertEquals(ActionTypes.KEEP_LOTS, botKeepAction?.actionType)
        state = ChinatownEngine.applyAction(state, botKeepAction!!).getOrThrow()
        assertEquals(GamePhase.DRAW_SHOPS, state.phaseEnum())

        // Phase 2: Humans + Bot draw shops
        for (pid in listOf("p1", "p3")) {
            state = ChinatownEngine.applyAction(
                state,
                PlayerAction("d_$pid", pid, ActionTypes.DRAW_SHOPS)
            ).getOrThrow()
        }
        val botDrawAction = com.example.game.engine.ChinatownSmartBotEngine.nextActionForBot(state, "p2")
        assertEquals(ActionTypes.DRAW_SHOPS, botDrawAction?.actionType)
        state = ChinatownEngine.applyAction(state, botDrawAction!!).getOrThrow()
        assertEquals(GamePhase.TRADE, state.phaseEnum())

        // Phase 3a: Fair/generous offer to Smart Bot -> bot accepts
        val botLot = ChinatownEngine.ownedLotsForPlayer(state, "p2").first().lotId
        val generousOffer = TradeOffer(
            offerId = "fair_offer",
            fromPlayerId = "p1",
            toPlayerId = "p2",
            offeredCash = 50_000,
            requestedLots = listOf(botLot),
            createdYear = state.year,
        )
        state = ChinatownEngine.applyAction(
            state,
            PlayerAction("prop_fair", "p1", ActionTypes.PROPOSE_TRADE, tradeOffer = generousOffer)
        ).getOrThrow()
        val botFairResponse = com.example.game.engine.ChinatownSmartBotEngine.nextActionForBot(state, "p2")
        assertEquals(ActionTypes.RESPOND_TRADE, botFairResponse?.actionType)
        assertEquals(true, botFairResponse?.acceptTrade)
        state = ChinatownEngine.applyAction(state, botFairResponse!!).getOrThrow()
        assertEquals("p1", state.lot(botLot).ownerId)

        // Phase 3b: Terrible offer to Smart Bot (asking for 2 lots for $0) -> bot declines or counters
        val botRemainingLots = ChinatownEngine.ownedLotsForPlayer(state, "p2").take(2).map { it.lotId }
        val terribleOffer = TradeOffer(
            offerId = "bad_offer",
            fromPlayerId = "p3",
            toPlayerId = "p2",
            offeredCash = 0,
            requestedLots = botRemainingLots,
            createdYear = state.year,
        )
        state = ChinatownEngine.applyAction(
            state,
            PlayerAction("prop_bad", "p3", ActionTypes.PROPOSE_TRADE, tradeOffer = terribleOffer)
        ).getOrThrow()
        val botBadResponse = com.example.game.engine.ChinatownSmartBotEngine.nextActionForBot(state, "p2")
        assertEquals(ActionTypes.RESPOND_TRADE, botBadResponse?.actionType)
        assertEquals(false, botBadResponse?.acceptTrade)
        state = ChinatownEngine.applyAction(state, botBadResponse!!).getOrThrow()

        // Humans finish trading -> bot wraps up trade and enters BUILD
        for (pid in listOf("p1", "p3")) {
            state = ChinatownEngine.applyAction(
                state,
                PlayerAction("dt_$pid", pid, ActionTypes.TOGGLE_DONE_TRADING, doneFlag = true)
            ).getOrThrow()
        }
        var guard = 0
        while (state.phaseEnum() == GamePhase.TRADE && guard < 10) {
            val act = com.example.game.engine.ChinatownSmartBotEngine.nextActionForBot(state, "p2") ?: break
            state = ChinatownEngine.applyAction(state, act).getOrThrow()
            guard++
        }
        assertEquals(GamePhase.BUILD, state.phaseEnum())

        // Phase 4: Smart Bot places shops until done building
        val botBuildFirst = com.example.game.engine.ChinatownSmartBotEngine.nextActionForBot(state, "p2")
        assertEquals(ActionTypes.PLACE_SHOP, botBuildFirst?.actionType)
        state = ChinatownEngine.applyAction(state, botBuildFirst!!).getOrThrow()
        assertTrue(ChinatownEngine.ownedLotsForPlayer(state, "p2").any { it.businessType != null })

        // Restoring human player flips isBot back to false
        state = ChinatownEngine.restoreHumanPlayer(state, "p2")
        assertFalse(state.playerById("p2")!!.isBot)
    }

    @Test
    fun pixelAvatarCatalogHas30Valid32x32CuteDetailedPortraits() {
        val catalog = com.example.ui.components.PixelAvatarCatalog.all
        assertEquals(30, catalog.size)
        assertEquals((0..29).toList(), catalog.map { it.id })
        assertEquals(32, com.example.ui.components.PixelAvatarCatalog.GRID_SIZE)
        catalog.forEach { spec ->
            assertTrue("Avatar ${spec.id} English title blank", spec.titleEn.isNotBlank())
            assertTrue("Avatar ${spec.id} Persian title blank", spec.titleFa.isNotBlank())
            val pixels = com.example.ui.components.PixelAvatarCatalog.renderPixels(spec.id)
            assertEquals("Avatar ${spec.id} must be 32x32 (1024 pixels)", 32 * 32, pixels.size)
            val distinctColors = pixels.toSet().size
            assertTrue(
                "Avatar ${spec.id} ('${spec.titleEn}') should have rich pixel detail (had $distinctColors colors)",
                distinctColors >= 8,
            )
        }
    }

    @Test
    fun achievementEvaluatorUnlocksFirstMonopolyBigSpenderAndMasterTrader() {
        var state = ChinatownEngine.createNewGame("ach_test", GameMode.PASS_AND_PLAY, threeSeats, seed = 11L)
        // Build a complete 3-lot Tea House chain on adjacent plots 1, 2, 3 in Block 1 for p1
        val customLots = state.boardLots.toMutableMap()
        listOf(1, 2, 3).forEach { lotId ->
            customLots[lotId.toString()] = com.example.game.model.LotState(
                lotId = lotId,
                ownerId = "p1",
                businessType = BusinessType.TEA_HOUSE.name,
            )
        }
        val customPlayers = state.players.map { p ->
            if (p.id == "p1") {
                p.copy(
                    cash = 800_000,
                    dealsClosed = 6,
                    cashSpentInTrades = 120_000,
                    lastRoundIncome = 210_000,
                )
            } else p
        }
        state = state.copy(
            year = 6,
            phase = GamePhase.GAME_OVER.name,
            players = customPlayers,
            boardLots = customLots,
        )

        val firstEval = com.example.game.achievements.AchievementEvaluator.evaluateMatchEnd(
            gameState = state,
            targetPlayerIds = setOf("p1"),
            existingState = com.example.game.achievements.LocalAchievementState(),
            nowEpochMs = 1_000L,
        )
        val unlockedIds = firstEval.newlyUnlocked.map { it.spec.id }.toSet()
        assertTrue(com.example.game.achievements.AchievementId.FIRST_MONOPOLY in unlockedIds)
        assertTrue(com.example.game.achievements.AchievementId.BIG_SPENDER in unlockedIds)
        assertTrue(com.example.game.achievements.AchievementId.MASTER_TRADER in unlockedIds)
        assertTrue(com.example.game.achievements.AchievementId.FIRST_VICTORY in unlockedIds)
        assertTrue(com.example.game.achievements.AchievementId.MOTT_STREET_TYCOON in unlockedIds)
        assertTrue(com.example.game.achievements.AchievementId.HIGH_ROLLER_YEAR in unlockedIds)
        assertEquals(1, firstEval.updatedState.matchesCompleted)
        assertEquals(1, firstEval.updatedState.totalWins)
        assertEquals(6, firstEval.updatedState.totalDealsClosed)
        assertEquals(120_000, firstEval.updatedState.totalCashSpent)
        assertEquals(1, firstEval.updatedState.totalMonopoliesBuilt)

        // Second identical match should not re-mark First Monopoly as first-time unlock
        val secondEval = com.example.game.achievements.AchievementEvaluator.evaluateMatchEnd(
            gameState = state,
            targetPlayerIds = setOf("p1"),
            existingState = firstEval.updatedState,
            nowEpochMs = 2_000L,
        )
        assertTrue(secondEval.newlyUnlocked.isEmpty())
        assertTrue(secondEval.matchMilestones.any { it.spec.id == com.example.game.achievements.AchievementId.FIRST_MONOPOLY && !it.isFirstTimeUnlock })
        assertEquals(2, secondEval.updatedState.matchesCompleted)
    }

    @Test
    fun endGameSummaryComputesWinnerStatsTieBreakersAndCrownJewel() {
        var state = ChinatownEngine.createNewGame("summary_test", GameMode.PASS_AND_PLAY, threeSeats, seed = 21L)
        val lots = state.boardLots.toMutableMap()
        // p2 builds a completed 3-lot Tea House ($50k/yr) on plots 1,2,3 (Block 1) and owns plot 17 (Block 2)
        listOf(1, 2, 3).forEach { id ->
            lots[id.toString()] = com.example.game.model.LotState(id, "p2", BusinessType.TEA_HOUSE.name)
        }
        lots["17"] = com.example.game.model.LotState(17, "p2", BusinessType.FLORIST.name)

        // p1 ties p2 on cash ($620k) but has 0 completed monopolies
        val updatedPlayers = state.players.map { p ->
            when (p.id) {
                "p1" -> p.copy(cash = 620_000, dealsClosed = 3, cashSpentInTrades = 40_000, lastRoundIncome = 80_000)
                "p2" -> p.copy(cash = 620_000, dealsClosed = 5, cashSpentInTrades = 90_000, lastRoundIncome = 60_000, avatarId = 7)
                else -> p.copy(cash = 410_000, dealsClosed = 2, cashSpentInTrades = 20_000, lastRoundIncome = 40_000)
            }
        }
        state = state.copy(year = 6, phase = GamePhase.GAME_OVER.name, players = updatedPlayers, boardLots = lots)

        val summary = com.example.ui.components.computeEndGameSummary(state)
        assertEquals("p2", summary.winner.player.id)
        assertEquals(7, summary.winner.player.avatarId)
        assertEquals(1, summary.winner.rank)
        assertTrue(summary.isCashTie)
        assertEquals(0, summary.leadOverSecond)
        assertEquals(1, summary.winner.completedMonopolies)
        assertEquals(4, summary.winner.ownedPlots)
        assertEquals(2, summary.winner.distinctBlocks)
        assertEquals(BusinessType.TEA_HOUSE.name, summary.winner.crownJewel?.businessType)
        assertEquals(1, summary.totalCompletedMonopolies)
        assertEquals(150_000, summary.totalTradeCashVolume)
        assertEquals(listOf("p2", "p1", "p3"), summary.rankedPlayers.map { it.player.id })
    }
}



