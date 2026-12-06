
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

data class HomeUiState(
    val jogosEmPromocao: List<CatalogGame> = emptyList(),
    val carregando: Boolean = true,
    val mensagemErro: String? = null
)

class HomeViewModel(
    private val repository: CatalogGameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun carregarOfertas() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                carregando = true,
                mensagemErro = null
            )

            try {
                val jogos = repository.listarJogos().await()

                _uiState.value = _uiState.value.copy(
                    jogosEmPromocao = jogos.filter {
                        it.estaEmPromocao
                    },
                    carregando = false
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    carregando = false,
                    mensagemErro = e.message
                        ?: "Não foi possível carregar as ofertas."
                )
            }
        }
    }
}


