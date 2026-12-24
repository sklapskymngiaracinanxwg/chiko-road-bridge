package com.vaqdodo1.gudbot.domain.model

enum class CellKind { GATE, RAIL, BRIDGE, BLOCK, EMPTY, BARN }

enum class BridgeState { LOWERED, RAISED }

enum class KickDir(val delta: Int) { LEFT(-1), RIGHT(1) }

data class TrackCell(
    val kind: CellKind,
    val bridge: BridgeState = BridgeState.LOWERED,
    val kick: KickDir = KickDir.RIGHT,
    val barnColor: Int = -1
)

fun List<List<TrackCell>>.cellAt(row: Int, col: Int): TrackCell? {
    if (row < 0 || row >= size) return null
    val line = this[row]
    if (col < 0 || col >= line.size) return null
    return line[col]
}

fun List<List<TrackCell>>.withCell(row: Int, col: Int, cell: TrackCell): List<List<TrackCell>> =
    mapIndexed { r, line ->
        if (r != row) line else line.mapIndexed { c, old -> if (c == col) cell else old }
    }
