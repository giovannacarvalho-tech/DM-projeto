package br.com.cygnus.app.data

import br.com.cygnus.app.model.Book
import br.com.cygnus.app.model.Bookstore
/**
 * Dados locais fictícios para desenvolver e testar a interface.
 */
object SampleData {

    val bookstores = listOf(
        Bookstore(
            id = 1,
            name = "Sebo Horizonte",
            neighborhood = "Boa Vista",
            address = "Rua da Aurora, 120",
            description = "Livros usados, literatura brasileira e clássicos.",
            latitude = -8.0615,
            longitude = -34.8861
        ),
        Bookstore(
            id = 2,
            name = "Páginas & Páginas",
            neighborhood = "Santo Antônio",
            address = "Rua Nova, 45",
            description = "Acervo variado de literatura, história e estudos.",
            latitude = -8.0631,
            longitude = -34.8784
        ),
        Bookstore(
            id = 3,
            name = "Cantinho da Leitura",
            neighborhood = "Casa Amarela",
            address = "Estrada do Arraial, 800",
            description = "Um espaço para descobrir novas histórias.",
            latitude = -8.0257,
            longitude = -34.9205
        )
    )


    val books = listOf(
        Book(1, "Dom Casmurro", "Machado de Assis", "Literatura brasileira", 18.00, "Sebo Horizonte"),
        Book(2, "O Hobbit", "J. R. R. Tolkien", "Fantasia", 32.50, "páginas & páginas"),
        Book(3, "A Hora da Estrela", "Clarice Lispector", "Literatura brasileira", 16.00, "Cantinho da Leitura"),
        Book(4, "Pequeno Príncipe", "Antoine de Saint-Exupéry", "Ficção", 14.00, "Sebo Horizonte"),
        Book(5, "1984", "George Orwell", "Ficção", 25.00, "páginas & páginas")
    )
}
