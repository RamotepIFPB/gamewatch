
package com.example.gamewatch.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.gamewatch.data.local.entity.WishlistItem
import kotlinx.coroutines.flow.Flow

@Dao
interface WishlistDao {

    // Adicionar ou atualizar um jogo
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun adicionarJogo(jogo: WishlistItem)

    // Listar somente os jogos do usuário
    @Query("SELECT * FROM wishlist WHERE usuarioId = :usuarioId")
    fun listarJogos(usuarioId: String): Flow<List<WishlistItem>>

    // Buscar um jogo específico do usuário
    @Query("""
        SELECT * FROM wishlist
        WHERE gameId = :gameId AND usuarioId = :usuarioId
    """)
    suspend fun buscarJogo(
        gameId: String,
        usuarioId: String
    ): WishlistItem?

    // Atualizar somente o preço atual do jogo
    @Query("""
    UPDATE wishlist
    SET precoAtual = :novoPreco
    WHERE gameId = :gameId AND usuarioId = :usuarioId
""")
    suspend fun atualizarPrecoAtual(
        gameId: String,
        usuarioId: String,
        novoPreco: Double
    )

    // Remover um jogo específico do usuário
    @Query("""
        DELETE FROM wishlist
        WHERE gameId = :gameId AND usuarioId = :usuarioId
    """)
    suspend fun removerJogo(
        gameId: String,
        usuarioId: String
    )
}
