package data


import data.ProductDao
import data.ProductsTable
import domain.Product
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

// DAO implementation backed by SQLite via Exposed.
// All SQL/transaction logic is contained here.
class ExposedProductDao : ProductDao {

    override fun create(product: Product): Boolean = transaction {
        // Insert fails if ID already exists (primary key)
        runCatching {
            ProductsTable.insert {
                it[id] = product.sku
                it[name] = product.name
                it[unitPrice] = product.unitPrice
                it[quantity] = product.quantity
            }
            true
        }.getOrElse { false }
    }

    override fun findById(id: String): Product? = transaction {
        ProductsTable
            .selectAll()
            .where { ProductsTable.id eq id }
            .singleOrNull()
            ?.let { row ->
                Product(
                    sku = row[ProductsTable.id],
                    name = row[ProductsTable.name],
                    unitPrice = row[ProductsTable.unitPrice],
                    quantity = row[ProductsTable.quantity]
                )
            }
    }

    override fun findAll(): List<Product> = transaction {
        ProductsTable.selectAll().map { row ->
            Product(
                sku = row[ProductsTable.id],
                name = row[ProductsTable.name],
                unitPrice = row[ProductsTable.unitPrice],
                quantity = row[ProductsTable.quantity]
            )
        }
    }

    override fun update(product: Product): Boolean = transaction {
        ProductsTable.update({ ProductsTable.id eq product.sku }) {
            it[name] = product.name
            it[unitPrice] = product.unitPrice
            it[quantity] = product.quantity
        } > 0
    }

    override fun deleteById(id: String): Boolean = transaction {
        ProductsTable.deleteWhere { ProductsTable.id eq id } > 0
    }
}
