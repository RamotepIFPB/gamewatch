
package com.example.gamewatch.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import com.example.gamewatch.data.model.CatalogGame
import com.example.gamewatch.viewmodel.CatalogViewModel
import kotlinx.coroutines.flow.collect
import org.koin.androidx.compose.koinViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CatalogScreen(
    onJogoSelecionado: (CatalogGame) -> Unit
) {
    val viewModel: CatalogViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var pesquisa by remember {
        mutableStateOf("")
    }

    var somentePromocao by remember {
        mutableStateOf(false)
    }

    var ordem by remember {
        mutableStateOf("Recomendados")
    }

    var menuAberto by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        viewModel.carregarJogos()
    }

    val jogosFiltrados = remember(
        uiState.jogos,
        pesquisa,
        somentePromocao,
        ordem
    ) {
        val filtrados = uiState.jogos.filter { jogo ->

            val correspondePesquisa =
                jogo.nome.contains(pesquisa, ignoreCase = true)

            val correspondePromocao =
                !somentePromocao || jogo.estaEmPromocao

            correspondePesquisa && correspondePromocao
        }

        when (ordem) {
            "Menor preço" -> filtrados.sortedBy { it.precoAtual }
            "Maior preço" -> filtrados.sortedByDescending { it.precoAtual }
            "A - Z" -> filtrados.sortedBy { it.nome.lowercase() }
            else -> filtrados
        }
    }

    fun formatarPreco(preco: Double): String {
        return NumberFormat.getCurrencyInstance(
            Locale("pt", "BR")
        ).format(preco)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "GameWatch",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Explore seus jogos favoritos",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = pesquisa,
            onValueChange = { pesquisa = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Pesquisar jogos") },
            placeholder = { Text("Digite o nome do jogo...") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            FilterChip(
                selected = somentePromocao,
                onClick = {
                    somentePromocao = !somentePromocao
                },
                label = {
                    Text("Em promoção")
                }
            )

            Box {
                OutlinedButton(
                    onClick = {
                        menuAberto = true
                    }
                ) {
                    Text("Ordenar: $ordem")
                }

                DropdownMenu(
                    expanded = menuAberto,
                    onDismissRequest = {
                        menuAberto = false
                    }
                ) {
                    listOf(
                        "Recomendados",
                        "Menor preço",
                        "Maior preço",
                        "A - Z"
                    ).forEach { opcao ->

                        DropdownMenuItem(
                            text = { Text(opcao) },
                            onClick = {
                                ordem = opcao
                                menuAberto = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "${jogosFiltrados.size} jogos encontrados",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        when {
            uiState.carregando -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.mensagemErro != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = uiState.mensagemErro
                            ?: "Erro ao carregar jogos.",
                        color = MaterialTheme.colorScheme.error
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            viewModel.carregarJogos()
                        }
                    ) {
                        Text("Tentar novamente")
                    }
                }
            }

            jogosFiltrados.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nenhum jogo encontrado.")
                }
            }

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(
                        minSize = 340.dp
                    ),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        bottom = 16.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = jogosFiltrados,
                        key = { jogo -> jogo.id }
                    ) { jogo ->

                        Card(
                            onClick = {
                                onJogoSelecionado(jogo)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {

                                if (jogo.imagemUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = jogo.imagemUrl,
                                        contentDescription = "Capa de ${jogo.nome}",
                                        modifier = Modifier
                                            .width(95.dp)
                                            .height(135.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                } else {
                                    Surface(
                                        modifier = Modifier
                                            .width(95.dp)
                                            .height(135.dp),
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Sem imagem",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {

                                    Text(
                                        text = jogo.nome,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = jogo.desenvolvedora,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    if (jogo.estaEmPromocao) {
                                        Text(
                                            text = "EM PROMOÇÃO",
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }

                                    Text(
                                        text = formatarPreco(jogo.precoAtual),
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        text = "Preço original: ${formatarPreco(jogo.precoOriginal)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    if (jogo.descricao.isNotBlank()) {
                                        Text(
                                            text = jogo.descricao,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


