
package com.example.gamewatch.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.gamewatch.data.model.CatalogGame
import java.text.NumberFormat
import java.util.Locale

@Composable
fun GameDetailsScreen(
    jogo: CatalogGame,
    onVoltar: () -> Unit,
    onAdicionarLista: (Double) -> Unit
) {
    var precoDesejado by remember(jogo.id) {
        mutableStateOf(
            jogo.precoAtual.toString().replace(".", ",")
        )
    }

    val formatoMoeda = NumberFormat.getCurrencyInstance(
        Locale("pt", "BR")
    )

    val precoConvertido = precoDesejado
        .replace(",", ".")
        .toDoubleOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onVoltar) {
            Text("← Voltar ao catálogo")
        }

        if (jogo.imagemUrl.isNotBlank()) {
            AsyncImage(
                model = jogo.imagemUrl,
                contentDescription = "Capa de ${jogo.nome}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                contentScale = ContentScale.Fit
            )
        }

        Text(
            text = jogo.nome,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = jogo.desenvolvedora,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (jogo.estaEmPromocao) {
            Text(
                text = "EM PROMOÇÃO",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }

        HorizontalDivider()

        Text(
            text = "Preço atual: ${formatoMoeda.format(jogo.precoAtual)}",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Preço original: ${formatoMoeda.format(jogo.precoOriginal)}",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider()

        Text(
            text = "Sobre o jogo",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = jogo.descricao.ifBlank {
                "Nenhuma descrição disponível."
            },
            style = MaterialTheme.typography.bodyLarge
        )

        HorizontalDivider()

        Text(
            text = "Adicionar à lista de desejos",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Defina o preço que você gostaria de pagar pelo jogo."
        )

        OutlinedTextField(
            value = precoDesejado,
            onValueChange = { novoValor ->
                precoDesejado = novoValor.filter {
                    it.isDigit() || it == ',' || it == '.'
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Preço desejado (R$)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            )
        )

        Button(
            onClick = {
                precoConvertido?.let {
                    onAdicionarLista(it)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = precoConvertido != null && precoConvertido >= 0
        ) {
            Text("Adicionar à lista de desejos")
        }
    }
}
