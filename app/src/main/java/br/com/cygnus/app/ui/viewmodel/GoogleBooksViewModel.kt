package br.com.cygnus.app.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.cygnus.app.data.GoogleBooksRepository
import br.com.cygnus.app.data.remote.BookApiItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class GoogleBooksViewModel(
    private val repository: GoogleBooksRepository = GoogleBooksRepository()
) : ViewModel() {

    companion object {
        private const val PAGE_SIZE = 20
    }

    var books = mutableStateOf<List<BookApiItem>>(emptyList())
        private set

    var isLoading = mutableStateOf(false)
        private set

    var isLoadingMore = mutableStateOf(false)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    var loadMoreError = mutableStateOf<String?>(null)
        private set

    var hasSearched = mutableStateOf(false)
        private set

    var featuredBooks = mutableStateOf<List<BookApiItem>>(emptyList())
        private set

    var hasMoreBooks = mutableStateOf(false)
        private set

    private var totalItems = 0
    private var nextPageIndex = 0
    private var currentQuery = ""
    private var featuredLoaded = false
    private var searchJob: Job? = null
    private var loadMoreJob: Job? = null

    fun searchBooks(query: String) {
        if (query.isBlank()) {
            searchJob?.cancel()
            loadMoreJob?.cancel()

            books.value = emptyList()
            errorMessage.value = null
            loadMoreError.value = null
            hasSearched.value = false
            hasMoreBooks.value = false
            currentQuery = ""
            nextPageIndex = 0
            totalItems = 0
            isLoading.value = false

            return
        }

        searchJob?.cancel()

        currentQuery = query
        books.value = emptyList()
        errorMessage.value = null
        loadMoreError.value = null
        hasMoreBooks.value = false
        nextPageIndex = 0
        totalItems = 0
        hasSearched.value = true

        searchJob = viewModelScope.launch {
            isLoading.value = true

            try {
                repository.searchBooks(
                    query = currentQuery,
                    startIndex = 0,
                    maxResults = PAGE_SIZE
                ).onSuccess { response ->
                    books.value = response.items
                    totalItems = response.totalItems
                    nextPageIndex = response.items.size

                    hasMoreBooks.value =
                        books.value.isNotEmpty() &&
                                books.value.size < totalItems

                    if (response.items.isEmpty()) {
                        errorMessage.value = "Nenhum livro encontrado."
                    }
                }.onFailure {
                    errorMessage.value =
                        "Não foi possível carregar os livros. Verifique sua conexão e tente novamente."
                }
            } finally {
                isLoading.value = false
            }
        }
    }

    fun loadMoreBooks() {
        if (isLoading.value || isLoadingMore.value || !hasMoreBooks.value) {
            return
        }

        val query = currentQuery
        val index = nextPageIndex

        loadMoreJob = viewModelScope.launch {
            isLoadingMore.value = true
            loadMoreError.value = null

            try {
                repository.searchBooks(
                    query = query,
                    startIndex = index,
                    maxResults = PAGE_SIZE
                ).onSuccess { response ->
                    books.value = books.value + response.items
                    nextPageIndex += response.items.size
                    totalItems = response.totalItems

                    hasMoreBooks.value =
                        response.items.isNotEmpty() &&
                                books.value.size < totalItems

                }.onFailure {
                    loadMoreError.value =
                        "Não foi possível carregar mais livros."
                }
            } finally {
                isLoadingMore.value = false
            }
        }
    }

    fun loadFeaturedBooks() {
        if (featuredLoaded) return

        featuredLoaded = true

        viewModelScope.launch {
            repository.searchBooks(
                query = "subject:fiction",
                startIndex = 0,
                maxResults = 20
            ).onSuccess { response ->
                featuredBooks.value = response.items.take(6)
            }.onFailure {
                featuredLoaded = false
            }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        loadMoreJob?.cancel()

        books.value = emptyList()
        errorMessage.value = null
        loadMoreError.value = null
        hasSearched.value = false
        hasMoreBooks.value = false

        currentQuery = ""
        nextPageIndex = 0
        totalItems = 0

        isLoading.value = false
        isLoadingMore.value = false
    }
}
