package br.com.cygnus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import br.com.cygnus.app.data.remote.BookApiItem
import br.com.cygnus.app.ui.viewmodel.GoogleBooksViewModel
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun SearchScreen(
    onBookClick: (String) -> Unit,
    googleBooksViewModel: GoogleBooksViewModel = viewModel()
) {
    var query by remember { mutableStateOf("") }

    val books by googleBooksViewModel.books
    val isLoading by googleBooksViewModel.isLoading
    val errorMessage by googleBooksViewModel.errorMessage
    val hasSearched by googleBooksViewModel.hasSearched
    val featuredBooks by googleBooksViewModel.featuredBooks
    val isLoadingMore by googleBooksViewModel.isLoadingMore
    val hasMoreBooks by googleBooksViewModel.hasMoreBooks
    val loadMoreError by googleBooksViewModel.loadMoreError

    LaunchedEffect(Unit) {
        googleBooksViewModel.loadFeaturedBooks()
    }

    fun searchFor(term: String) {
        query = term
        googleBooksViewModel.searchBooks(term)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Buscar livros",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Título, autor ou ISBN") },
            singleLine = true,
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            query = ""
                            googleBooksViewModel.clearSearch()
                        }
                    ) {
                        Text(
                            text = "×",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = {
                    googleBooksViewModel.searchBooks(query)
                }
            )
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                googleBooksViewModel.searchBooks(query)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = query.isNotBlank() && !isLoading
        ) {
            Text("Pesquisar")
        }

        Spacer(Modifier.height(16.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                Text(
                    text = "Buscando livros...",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

            errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    if (hasSearched && books.isEmpty() &&
                        errorMessage != "Nenhum livro encontrado."
                    ) {
                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = {
                                googleBooksViewModel.searchBooks(query)
                            }
                        ) {
                            Text("Tentar novamente")
                        }
                    }
                }
            }


            books.isNotEmpty() -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(books, key = { it.id }) { book ->
                        GoogleBookCard(
                            book = book,
                            onClick = {
                                onBookClick(book.id)
                            }
                        )
                    }

                    if (hasMoreBooks || isLoadingMore || loadMoreError != null) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (loadMoreError != null) {
                                    Text(
                                        text = loadMoreError ?: "",
                                        color = MaterialTheme.colorScheme.error,
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(Modifier.height(8.dp))
                                }

                                if (isLoadingMore) {
                                    CircularProgressIndicator()
                                    Spacer(Modifier.height(8.dp))
                                    Text("Carregando mais livros...")
                                } else if (hasMoreBooks || loadMoreError != null) {
                                    Button(
                                        onClick = {
                                            googleBooksViewModel.loadMoreBooks()
                                        }
                                    ) {
                                        Text(
                                            if (loadMoreError != null) {
                                                "Tentar novamente"
                                            } else {
                                                "Carregar mais"
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            hasSearched -> {
                Text("Nenhum livro encontrado.")
            }

            else -> {
                val categories = listOf(
                    "Romance" to "subject:Romance",
                    "Fantasia" to "subject:Fantasy",
                    "Ficção científica" to "subject:Science Fiction",
                    "Suspense e mistério" to "subject:Mystery",
                    "Literatura brasileira" to "literatura brasileira",
                    "Desenvolvimento pessoal" to "subject:Self-Help"
                )

                val suggestedAuthors = listOf(
                    "Machado de Assis",
                    "Clarice Lispector",
                    "J. R. R. Tolkien",
                    "Agatha Christie"
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Descubra sua próxima leitura",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Explore diferentes assuntos e encontre livros que combinam com você.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "Explore por categoria",
                        style = MaterialTheme.typography.titleSmall
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories, key = { it.first }) { category ->
                            AssistChip(
                                onClick = {
                                    searchFor(category.second)
                                },
                                label = {
                                    Text(category.first)
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    if (featuredBooks.isNotEmpty()) {
                        Text(
                            text = "Livros para descobrir",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Uma seleção para inspirar sua próxima leitura.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(8.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(featuredBooks, key = { it.id }) { book ->
                                FeaturedBookCard(
                                    book = book,
                                    onClick = {
                                        onBookClick(book.id)
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "Sugestões para começar",
                        style = MaterialTheme.typography.titleSmall
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(suggestedAuthors) { author ->
                            SuggestionChip(
                                onClick = {
                                    searchFor(author)
                                },
                                label = {
                                    Text(author)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoogleBookCard(book: BookApiItem, onClick: () -> Unit) {
    val info = book.volumeInfo

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = info.imageLinks?.thumbnail
                    ?.replace("http://", "https://"),
                contentDescription = "Capa de ${info.title}",
                modifier = Modifier.width(100.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = info.title,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = info.authors.joinToString().ifBlank {
                        "Autor desconhecido"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )

                info.publisher?.let {
                    Text(
                        text = "Editora: $it",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                info.publishedDate?.let {
                    Text(
                        text = "Publicado em: $it",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                info.pageCount?.let {
                    Text(
                        text = "$it páginas",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedBookCard(book: BookApiItem, onClick: () -> Unit) {
    val info = book.volumeInfo

    Card(
        onClick = onClick,
        modifier = Modifier.width(140.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            val imageUrl = info.imageLinks?.thumbnail
                ?.replace("http://", "https://")

            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Capa de ${info.title}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sem capa",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = info.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                minLines = 2
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = info.authors.joinToString()
                    .ifBlank { "Autor desconhecido" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}
