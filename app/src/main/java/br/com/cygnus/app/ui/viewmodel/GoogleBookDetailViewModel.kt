package br.com.cygnus.app.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.cygnus.app.data.GoogleBooksRepository
import br.com.cygnus.app.data.remote.BookApiItem
import kotlinx.coroutines.launch

class GoogleBookDetailViewModel(
    private val repository: GoogleBooksRepository = GoogleBooksRepository()
) : ViewModel() {

    var book = mutableStateOf<BookApiItem?>(null)
        private set

    var isLoading = mutableStateOf(false)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    fun loadBook(id: String) {
        if (id.isBlank() || isLoading.value) return

        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null

            try {
                repository.getBookById(id)
                    .onSuccess { result ->
                        book.value = result
                    }
                    .onFailure {
                        errorMessage.value =
                            "Não foi possível carregar os detalhes do livro."
                    }
            } finally {
                isLoading.value = false
            }
        }
    }
}
