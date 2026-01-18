package data

import domain.Product

// DAO contract for CRUD access to products.
// Shop will depend on this interface, not on Exposed or SQLite.
interface ProductDao {

    // CREATE
    fun create(product: Product): Boolean

    // READ
    fun findById(id: String): Product?
    fun findAll(): List<Product>

    // UPDATE
    fun update(product: Product): Boolean

    // DELETE
    fun deleteById(id: String): Boolean
}