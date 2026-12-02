package br.com.cygnus.app.data.remote

import com.google.gson.annotations.SerializedName

data class BooksApiResponse(
    val totalItems: Int = 0,
    val items: List<BookApiItem> = emptyList()
)

data class BookApiItem(
    val id: String = "",
    val volumeInfo: VolumeInfo = VolumeInfo()
)

data class VolumeInfo(
    val title: String = "Título desconhecido",
    val authors: List<String> = emptyList(),
    val publisher: String? = null,
    val publishedDate: String? = null,
    val description: String? = null,
    val pageCount: Int? = null,
    val categories: List<String> = emptyList(),
    val imageLinks: ImageLinks? = null
)

data class ImageLinks(
    val thumbnail: String? = null,
    val smallThumbnail: String? = null
)
