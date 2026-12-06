
package com.example.gamewatch.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamewatch.data.model.CatalogGame
import com.example.gamewatch.data.repository.CatalogGameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class AdminCatalogUiState(
    val jogos: List<CatalogGame> = emptyList(),
    val carregando: Boolean = false,
    val mensagemErro: String? = null,
    val mensagemSucesso: String? = null
)

class AdminCatalogViewModel(
    private val repository: CatalogGameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminCatalogUiState())
    val uiState: StateFlow<AdminCatalogUiState> = _uiState.asStateFlow()

    fun carregarJogos() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                carregando = true,
                mensagemErro = null
            )

            try {
                val jogos = repository.listarJogos().await()

                _uiState.value = _uiState.value.copy(
                    jogos = jogos,
                    carregando = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    carregando = false,
                    mensagemErro = e.message ?: "Erro ao carregar jogos."
                )
            }
        }
    }

    fun adicionarJogo(jogo: CatalogGame) {
        viewModelScope.launch {
            executarOperacao(
                mensagem = "Jogo adicionado com sucesso!"
            ) {
                repository.adicionarJogo(jogo).await()
            }
        }
    }

    fun atualizarJogo(jogo: CatalogGame) {
        viewModelScope.launch {
            executarOperacao(
                mensagem = "Jogo atualizado com sucesso!"
            ) {
                repository.atualizarJogo(jogo).await()
            }
        }
    }

    fun excluirJogo(jogoId: String) {
        viewModelScope.launch {
            executarOperacao(
                mensagem = "Jogo excluído com sucesso!"
            ) {
                repository.excluirJogo(jogoId).await()
            }
        }
    }

    private suspend fun executarOperacao(
        mensagem: String,
        operacao: suspend () -> Unit
    ) {
        try {
            _uiState.value = _uiState.value.copy(
                carregando = true,
                mensagemErro = null,
                mensagemSucesso = null
            )

            operacao()

            val jogos = repository.listarJogos().await()

            _uiState.value = _uiState.value.copy(
                jogos = jogos,
                carregando = false,
                mensagemSucesso = mensagem
            )
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                carregando = false,
                mensagemErro = e.message ?: "Ocorreu um erro na operação."
            )
        }
    }
}


