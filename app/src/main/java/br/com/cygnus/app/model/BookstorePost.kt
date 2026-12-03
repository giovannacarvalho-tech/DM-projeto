package br.com.cygnus.app.model

data class BookstorePost(
    val id: Int,
    val bookstoreName: String,
    val date: String,
    val category: String,
    val description: String,
    val imageUrl: String? = null
)