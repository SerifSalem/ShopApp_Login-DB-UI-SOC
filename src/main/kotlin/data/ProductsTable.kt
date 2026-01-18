package data

import org.jetbrains.exposed.v1.core.Table

// Singleton table mapping (Exposed uses 'object' for single instance schema).
object ProductsTable : Table("products") {
    val id = varchar("id", 10) // "001", "002", ...
    val name = varchar("name", 100)
    val unitPrice = double("unit_price")
    val quantity = integer("quantity")

    override val primaryKey = PrimaryKey(id)
}
