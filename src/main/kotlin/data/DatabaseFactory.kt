package data

import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

// Singleton responsible for DB connection + schema initialisation.
// This is the correct use of Singleton in this context.
object DatabaseFactory {

    fun init(dbFileName: String = "shop.db") {
        Database.connect(
            url = "jdbc:sqlite:$dbFileName",
            driver = "org.sqlite.JDBC"
        )

        transaction {
            SchemaUtils.create(ProductsTable)
        }
    }
}
