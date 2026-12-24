package com.vaqdodo1.gudbot.data.sample

import com.vaqdodo1.gudbot.domain.model.BridgeState
import com.vaqdodo1.gudbot.domain.model.Cart
import com.vaqdodo1.gudbot.domain.model.CartStatus
import com.vaqdodo1.gudbot.domain.model.CellKind
import com.vaqdodo1.gudbot.domain.model.KickDir
import com.vaqdodo1.gudbot.domain.model.Scheme
import com.vaqdodo1.gudbot.domain.model.SchemeLayout
import com.vaqdodo1.gudbot.domain.model.Tier
import com.vaqdodo1.gudbot.domain.model.TrackCell

object SampleData {

    val schemes: List<Scheme> = listOf(
        Scheme(0, Tier.EASY, cartCount = 5, colourCount = 2, bridgeCount = 4, slack = 4, expressCarts = 0),
        Scheme(1, Tier.EASY, cartCount = 5, colourCount = 2, bridgeCount = 5, slack = 4, expressCarts = 0),
        Scheme(2, Tier.EASY, cartCount = 6, colourCount = 3, bridgeCount = 5, slack = 4, expressCarts = 0),
        Scheme(3, Tier.STEADY, cartCount = 7, colourCount = 3, bridgeCount = 6, slack = 3, expressCarts = 0),
        Scheme(4, Tier.STEADY, cartCount = 7, colourCount = 3, bridgeCount = 6, slack = 3, expressCarts = 1),
        Scheme(5, Tier.STEADY, cartCount = 8, colourCount = 4, bridgeCount = 7, slack = 3, expressCarts = 1),
        Scheme(6, Tier.HARD, cartCount = 9, colourCount = 4, bridgeCount = 8, slack = 2, expressCarts = 2),
        Scheme(7, Tier.HARD, cartCount = 9, colourCount = 4, bridgeCount = 8, slack = 2, expressCarts = 2)
    )

    fun scheme(index: Int): Scheme = schemes[index.coerceIn(0, schemes.lastIndex)]

    const val DEMO_COLS = 3
    const val DEMO_ROWS = 4
    const val DEMO_BRIDGE_ROW = 2
    const val DEMO_BRIDGE_COL = 1

    fun demoLayout(step: Int): SchemeLayout {
        val barns = when (step) {
            0 -> intArrayOf(2, 0, 1)
            1 -> intArrayOf(1, 3, 0)
            else -> intArrayOf(2, 0, 1)
        }
        val gate = if (step == 1) 1 else 1
        val cartColour = if (step == 1) barns[2] else barns[1]
        val cells = List(DEMO_ROWS) { r ->
            List(DEMO_COLS) { c ->
                when {
                    r == 0 -> TrackCell(CellKind.GATE)
                    r == DEMO_ROWS - 1 -> TrackCell(CellKind.BARN, barnColor = barns[c])
                    r == DEMO_BRIDGE_ROW && c == DEMO_BRIDGE_COL -> TrackCell(
                        CellKind.BRIDGE,
                        BridgeState.LOWERED,
                        KickDir.RIGHT
                    )
                    else -> TrackCell(CellKind.RAIL)
                }
            }
        }
        val cart = Cart(
            id = 0,
            colorIndex = cartColour,
            row = 0,
            col = gate,
            gateCol = gate,
            express = false,
            status = CartStatus.QUEUED
        )
        return SchemeLayout(cells = cells, queue = listOf(cart), planToggles = if (step == 1) 1 else 0)
    }
}
