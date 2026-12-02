package br.com.cygnus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import br.com.cygnus.app.ui.viewmodel.GoogleBookDetailViewModel

@Composable
fun BookDetailScreen(
    bookId: String,
    onBack: () -> Unit,
    detailViewModel: GoogleBookDetailViewModel = viewModel()
) {
    val book by detailViewModel.book
    val isLoading by detailViewModel.isLoading
    val errorMessage by detailViewModel.errorMessage

    LaunchedEffect(bookId) {
        detailViewModel.loadBook(bookId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        TextButton(onClick = onBack) {
            Text("← Voltar")
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            errorMessage != null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = {
                            detailViewModel.loadBook(bookId)
                        }
                    ) {
                        Text("Tentar novamente")
                    }
                }
            }

            book != null -> {
                val info = book!!.volumeInfo

                val imageUrl = info.imageLinks?.thumbnail
                    ?.replace("http://", "https://")

                if (imageUrl != null) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = "Capa de ${info.title}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Capa não disponível")
                    }
                }

                Text(
                    text = info.title,
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = info.authors.joinToString()
                        .ifBlank { "Autor desconhecido" },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                HorizontalDivider()

                Text(
                    text = "Informações do livro",
                    style = MaterialTheme.typography.titleMedium
                )

                info.publisher?.let {
                    Text("Editora: $it")
                }

                info.publishedDate?.let {
                    Text("Publicado em: $it")
                }

                info.pageCount?.let {
                    Text("$it páginas")
                }

                if (info.categories.isNotEmpty()) {
                    Text(
                        "Categorias: ${info.categories.joinToString()}"
                    )
                }

                HorizontalDivider()

                Text(
                    text = "Sinopse",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = info.description
                        ?.replace(Regex("<[^>]*>"), "")
                        ?.takeIf { it.isNotBlank() }
                        ?: "Sinopse não disponível.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            else -> {
                Text("Livro não encontrado.")
            }
        }
    }
}
