package br.com.cygnus.app.data

import br.com.cygnus.app.model.BookstorePost

class BookstorePostRepository {

    fun getPosts(): List<BookstorePost> {
        return listOf(
            BookstorePost(
                id = 1,
                bookstoreName = "Sebo Página Amarela",
                date = "Hoje",
                category = "Novidades",
                description = "Chegaram novos títulos de fantasia ao nosso acervo! Venha conferir."
            ),
            BookstorePost(
                id = 2,
                bookstoreName = "Sebo Entre Páginas",
                date = "Ontem",
                category = "Promoção",
                description = "Semana especial! Aproveite descontos em livros selecionados."
            ),
            BookstorePost(
                id = 3,
                bookstoreName = "Sebo Universo Literário",
                date = "Há 2 dias",
                category = "Evento",
                description = "Neste sábado teremos um encontro especial para amantes da literatura!"
            ),
            BookstorePost(
                id = 4,
                bookstoreName = "Sebo Página Amarela",
                date = "Há 3 dias",
                category = "Novidades",
                description = "Uma nova coleção de clássicos da literatura chegou às nossas prateleiras."
            )
        )
    }
}