package com.vaqdodo1.gudbot.domain.model

enum class CartStatus { QUEUED, ROLLING }

data class Cart(
    val id: Int,
    val colorIndex: Int,
    val row: Int,
    val col: Int,
    val gateCol: Int,
    val express: Boolean,
    val status: CartStatus
)

data class Ghost(
    val colorIndex: Int,
    val row: Int,
    val col: Int
)
