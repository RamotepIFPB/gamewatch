
package com.example.gamewatch.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamewatch.data.local.entity.WishlistItem
import com.example.gamewatch.data.model.CatalogGame
import com.example.gamewatch.data.repository.CatalogGameRepository
import com.example.gamewatch.data.repository.WishlistRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class WishlistUiState(
    val jogos: List<WishlistItem> = emptyList(),
    val carregando: Boolean = true,
    val mensagemErro: String? = null,
    val mensagemErroSincronizacao: String? = null
)

class WishlistViewModel(
    private val repository: WishlistRepository,
    private val catalogRepository: CatalogGameRepository
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(WishlistUiState())
    val uiState: StateFlow<WishlistUiState> = _uiState.asStateFlow()

    init {
        carregarJogos()
    }

    // Carregar os jogos do usuário conectado
    private fun carregarJogos() {
        val usuarioId = auth.currentUser?.uid

        if (usuarioId == null) {
            _uiState.value = WishlistUiState(
                carregando = false,
                mensagemErro = "Nenhum usuário autenticado."
            )
            return
        }

        viewModelScope.launch {
            try {
                repository.listarJogos(usuarioId).collect { jogos ->
                    _uiState.value = _uiState.value.copy(
                        jogos = jogos,
                        carregando = false,
                        mensagemErro = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    carregando = false,
                    mensagemErro = e.message
                        ?: "Erro ao carregar a lista de desejos."
                )
            }
        }
    }

    // Adicionar um jogo à lista de desejos
    fun adicionarJogo(
        jogo: CatalogGame,
        precoDesejado: Double
    ) {
        val usuarioId = auth.currentUser?.uid

        if (usuarioId == null) {
            _uiState.value = _uiState.value.copy(
                mensagemErro = "Nenhum usuário autenticado."
            )
            return
        }

        viewModelScope.launch {
            try {
                val item = WishlistItem(
                    gameId = jogo.id,
                    usuarioId = usuarioId,
                    nome = jogo.nome,
                    desenvolvedora = jogo.desenvolvedora,
                    imagemUrl = jogo.imagemUrl,
                    precoAtual = jogo.precoAtual,
                    precoDesejado = precoDesejado
                )

                repository.adicionarJogo(item)

                _uiState.value = _uiState.value.copy(
                    mensagemErro = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    mensagemErro = e.message
                        ?: "Erro ao adicionar o jogo."
                )
            }
        }
    }

    // Remover um jogo da lista de desejos
    fun removerJogo(gameId: String) {
        val usuarioId = auth.currentUser?.uid

        if (usuarioId == null) {
            _uiState.value = _uiState.value.copy(
                mensagemErro = "Nenhum usuário autenticado."
            )
            return
        }

        viewModelScope.launch {
            try {
                repository.removerJogo(gameId, usuarioId)

                _uiState.value = _uiState.value.copy(
                    mensagemErro = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    mensagemErro = e.message
                        ?: "Erro ao remover o jogo."
                )
            }
        }
    }

    // Buscar o catálogo no Firestore e sincronizar os preços no Room
    fun sincronizarPrecos() {
        val usuarioId = auth.currentUser?.uid ?: return

        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(
                    mensagemErroSincronizacao = null
                )

                val jogosCatalogo = catalogRepository
                    .listarJogos()
                    .await()

                atualizarPrecosInterno(jogosCatalogo, usuarioId)

                _uiState.value = _uiState.value.copy(
                    mensagemErroSincronizacao = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    mensagemErroSincronizacao =
                        "Não foi possível atualizar os preços. Verifique sua conexão."
                )
            }
        }
    }

    // Atualizar os preços dos jogos salvos na wishlist
    private suspend fun atualizarPrecosInterno(
        jogosCatalogo: List<CatalogGame>,
        usuarioId: String
    ) {
        val jogosPorId = jogosCatalogo.associateBy { it.id }

        val jogosSalvos = repository
            .listarJogos(usuarioId)
            .first()

        jogosSalvos.forEach { jogoSalvo ->
            val jogoCatalogo = jogosPorId[jogoSalvo.gameId]

            if (
                jogoCatalogo != null &&
                jogoCatalogo.precoAtual != jogoSalvo.precoAtual
            ) {
                repository.atualizarPrecoAtual(
                    gameId = jogoSalvo.gameId,
                    usuarioId = usuarioId,
                    novoPreco = jogoCatalogo.precoAtual
                )
            }
        }
    }
}

