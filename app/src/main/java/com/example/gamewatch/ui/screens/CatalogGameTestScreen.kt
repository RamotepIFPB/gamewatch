
package com.example.gamewatch.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gamewatch.data.model.CatalogGame
import com.example.gamewatch.viewmodel.AdminCatalogViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun CatalogGameTestScreen() {

    val viewModel: AdminCatalogViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsState()

    var nome by remember { mutableStateOf("") }
    var desenvolvedora by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var precoAtual by remember { mutableStateOf("") }
    var precoOriginal by remember { mutableStateOf("") }
    var imagemUrl by remember { mutableStateOf("") }
    var estaEmPromocao by remember { mutableStateOf(false) }

    var jogoEmEdicao by remember {
        mutableStateOf<CatalogGame?>(null)
    }

    var mensagemLocal by remember { mutableStateOf("") }

    fun limparFormulario() {
        nome = ""
        desenvolvedora = ""
        descricao = ""
        precoAtual = ""
        precoOriginal = ""
        imagemUrl = ""
        estaEmPromocao = false
        jogoEmEdicao = null
    }

    LaunchedEffect(Unit) {
        viewModel.carregarJogos()
    }

    LaunchedEffect(uiState.mensagemSucesso) {
        if (uiState.mensagemSucesso != null) {
            limparFormulario()
        }
    }

    fun salvarJogo() {

        val atual = precoAtual.replace(",", ".").toDoubleOrNull()
        val original = precoOriginal.replace(",", ".").toDoubleOrNull()

        if (
            nome.isBlank() ||
            desenvolvedora.isBlank() ||
            atual == null ||
            original == null ||
            atual < 0 ||
            original < 0
        ) {
            mensagemLocal = "Preencha os campos obrigatórios corretamente!"
            return
        }

        val jogo = CatalogGame(
            id = jogoEmEdicao?.id ?: "",
            nome = nome.trim(),
            desenvolvedora = desenvolvedora.trim(),
            descricao = descricao.trim(),
            precoAtual = atual,
            precoOriginal = original,
            imagemUrl = imagemUrl.trim(),
            estaEmPromocao = estaEmPromocao
        )

        mensagemLocal = ""

        if (jogoEmEdicao == null) {
            viewModel.adicionarJogo(jogo)
        } else {
            viewModel.atualizarJogo(jogo)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "GameWatch - Gerenciar catálogo",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = if (jogoEmEdicao == null) {
                "Cadastrar novo jogo"
            } else {
                "Editar jogo"
            },
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text("Nome do jogo *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = desenvolvedora,
            onValueChange = { desenvolvedora = it },
            label = { Text("Desenvolvedora *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = descricao,
            onValueChange = { descricao = it },
            label = { Text("Descrição") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        OutlinedTextField(
            value = precoAtual,
            onValueChange = { precoAtual = it },
            label = { Text("Preço atual (R$) *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = precoOriginal,
            onValueChange = { precoOriginal = it },
            label = { Text("Preço original (R$) *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = imagemUrl,
            onValueChange = { imagemUrl = it },
            label = { Text("URL da imagem (opcional)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = estaEmPromocao,
                onCheckedChange = { estaEmPromocao = it }
            )

            Text("Jogo está em promoção")
        }

        Button(
            onClick = { salvarJogo() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.carregando
        ) {
            Text(
                if (jogoEmEdicao == null) {
                    "Adicionar jogo"
                } else {
                    "Salvar alterações"
                }
            )
        }

        if (jogoEmEdicao != null) {
            OutlinedButton(
                onClick = {
                    limparFormulario()
                    mensagemLocal = "Edição cancelada."
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar edição")
            }
        }

        if (mensagemLocal.isNotBlank()) {
            Text(
                text = mensagemLocal,
                color = MaterialTheme.colorScheme.primary
            )
        }

        uiState.mensagemSucesso?.let { mensagem ->
            Text(
                text = mensagem,
                color = MaterialTheme.colorScheme.primary
            )
        }

        uiState.mensagemErro?.let { erro ->
            Text(
                text = erro,
                color = MaterialTheme.colorScheme.error
            )
        }

        HorizontalDivider()

        Text(
            text = "Jogos cadastrados (${uiState.jogos.size})",
            style = MaterialTheme.typography.titleLarge
        )

        if (uiState.carregando) {
            CircularProgressIndicator()
        }

        if (!uiState.carregando && uiState.jogos.isEmpty()) {
            Text("Nenhum jogo cadastrado.")
        }

        uiState.jogos.forEach { jogo ->

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        text = jogo.nome,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text("Desenvolvedora: ${jogo.desenvolvedora}")
                    Text("Descrição: ${jogo.descricao}")
                    Text("Preço atual: R$ ${jogo.precoAtual}")
                    Text("Preço original: R$ ${jogo.precoOriginal}")

                    Text(
                        if (jogo.estaEmPromocao) {
                            "Em promoção"
                        } else {
                            "Sem promoção"
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Button(
                            onClick = {
                                nome = jogo.nome
                                desenvolvedora = jogo.desenvolvedora
                                descricao = jogo.descricao
                                precoAtual = jogo.precoAtual.toString()
                                precoOriginal = jogo.precoOriginal.toString()
                                imagemUrl = jogo.imagemUrl
                                estaEmPromocao = jogo.estaEmPromocao
                                jogoEmEdicao = jogo

                                mensagemLocal = "Editando ${jogo.nome}"
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !uiState.carregando
                        ) {
                            Text("Editar")
                        }

                        OutlinedButton(
                            onClick = {
                                mensagemLocal = ""
                                viewModel.excluirJogo(jogo.id)

                                if (jogoEmEdicao?.id == jogo.id) {
                                    limparFormulario()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !uiState.carregando
                        ) {
                            Text("Excluir")
                        }
                    }
                }
            }
        }
    }
}

