
package com.example.gamewatch.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "wishlist",
    primaryKeys = ["gameId", "usuarioId"]
)
data class WishlistItem(

    val gameId: String,
    val usuarioId: String,

    val nome: String = "",
    val desenvolvedora: String = "",
    val imagemUrl: String = "",

    val precoAtual: Double = 0.0,
    val precoDesejado: Double = 0.0
)
