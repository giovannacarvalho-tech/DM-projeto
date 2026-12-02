package br.com.cygnus.app.data

import br.com.cygnus.app.model.Bookstore

class CygnusRepository {
    fun getBookstores(): List<Bookstore> = SampleData.bookstores
}
