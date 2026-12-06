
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

data class CatalogUiState(
    val jogos: List<CatalogGame> = emptyList(),
    val carregando: Boolean = true,
    val mensagemErro: String? = null
)

class CatalogViewModel(
    private val repository: CatalogGameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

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
                    mensagemErro = "Erro ao carregar jogos: ${e.message}"
                )
            }
        }
    }
}


