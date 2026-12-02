package br.com.cygnus.app.data

import br.com.cygnus.app.data.remote.BookApiItem
import br.com.cygnus.app.data.remote.RetrofitInstance
import java.io.IOException
import retrofit2.HttpException
import android.util.Log
import br.com.cygnus.app.BuildConfig
import br.com.cygnus.app.data.remote.BooksApiResponse

class GoogleBooksRepository {


    suspend fun searchBooks(
        query: String,
        startIndex: Int = 0,
        maxResults: Int = 20
    ): Result<BooksApiResponse> {
        if (query.isBlank()) {
            return Result.success(BooksApiResponse())
        }

        return try {
            val response = RetrofitInstance.api.searchBooks(
                query = query,
                key = BuildConfig.MAPS_API_KEY,
                startIndex = startIndex,
                maxResults = maxResults
            )

            Log.d(
                "GoogleBooksRepository",
                "Busca realizada. Livros encontrados: ${response.items.size}"
            )

            Result.success(response)

        } catch (e: IOException) {
            Log.e("GoogleBooksRepository", "Erro de conexão com a API", e)
            Result.failure(e)

        } catch (e: HttpException) {
            Log.e("GoogleBooksRepository", "Erro HTTP: ${e.code()} - ${e.message()}", e)
            Result.failure(e)

        } catch (e: Exception) {
            Log.e("GoogleBooksRepository", "Erro inesperado ao pesquisar livros", e)
            Result.failure(e)
        }
    }

    suspend fun getBookById(id: String): Result<BookApiItem> {
        return try {
            val book = RetrofitInstance.api.getBookById(
                volumeId = id,
                key = BuildConfig.MAPS_API_KEY
            )

            Result.success(book)

        } catch (e: IOException) {
            Log.e("GoogleBooksRepository", "Erro de conexão ao buscar livro", e)
            Result.failure(e)

        } catch (e: HttpException) {
            Log.e("GoogleBooksRepository", "Erro HTTP: ${e.code()}", e)
            Result.failure(e)

        } catch (e: Exception) {
            Log.e("GoogleBooksRepository", "Erro inesperado ao buscar livro", e)
            Result.failure(e)
        }
    }

}
