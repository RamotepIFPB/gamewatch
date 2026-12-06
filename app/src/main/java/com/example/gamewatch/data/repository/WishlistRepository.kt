
package com.example.gamewatch.data.repository

import com.example.gamewatch.data.local.dao.WishlistDao
import com.example.gamewatch.data.local.entity.WishlistItem
import kotlinx.coroutines.flow.Flow

class WishlistRepository(
    private val wishlistDao: WishlistDao
) {

    // Adicionar ou atualizar um jogo
    suspend fun adicionarJogo(jogo: WishlistItem) {
        wishlistDao.adicionarJogo(jogo)
    }

    // Listar jogos de um usuário
    fun listarJogos(usuarioId: String): Flow<List<WishlistItem>> {
        return wishlistDao.listarJogos(usuarioId)
    }

    // Buscar um jogo específico de um usuário
    suspend fun buscarJogo(
        gameId: String,
        usuarioId: String
    ): WishlistItem? {
        return wishlistDao.buscarJogo(gameId, usuarioId)
    }

    // Atualizar o preço atual de um jogo
    suspend fun atualizarPrecoAtual(
        gameId: String,
        usuarioId: String,
        novoPreco: Double
    ) {
        wishlistDao.atualizarPrecoAtual(
            gameId = gameId,
            usuarioId = usuarioId,
            novoPreco = novoPreco
        )
    }

    // Remover um jogo específico de um usuário
    suspend fun removerJogo(
        gameId: String,
        usuarioId: String
    ) {
        wishlistDao.removerJogo(gameId, usuarioId)
    }
}
