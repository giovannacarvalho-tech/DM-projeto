package br.com.cygnus.app.model

data class Bookstore(
    val id: Int,
    val name: String,
    val neighborhood: String,
    val address: String,
    val description: String,
    val latitude: Double,
    val longitude: Double
)

