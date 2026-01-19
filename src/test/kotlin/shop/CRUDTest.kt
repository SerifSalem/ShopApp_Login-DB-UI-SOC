package shop

import data.ExposedProductDao
import data.ProductsTable
import domain.Product
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.deleteAll
import org.junit.jupiter.api.*
//import org.junit.jupiter.api.Assertions.*
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertEquals


class CRUDTest {

    private val dao = ExposedProductDao()

    companion object {

        @BeforeAll
        @JvmStatic
        fun setupConnection() {
            Database.connect(
                url = "jdbc:sqlite:shop_test.db",
                driver = "org.sqlite.JDBC"
            )

            transaction {
                SchemaUtils.create(ProductsTable)
            }
        }

        @AfterAll
        @JvmStatic
        fun tearDownConnection() {
            // Optional cleanup: remove test database file
            runCatching {
                Files.deleteIfExists(Path.of("shop_test.db"))
            }
        }
    }

    @BeforeEach
    fun resetTable() {
        transaction {
            ProductsTable.deleteAll()
        }
    }

    @Test
    fun testCreateProductReturnsTrue() {
        val ok = dao.create(Product("001", "Notebook", 2.50, 10))
        assertTrue(ok)
    }

    @Test
    fun testCreateDuplicateProductReturnsFalse() {
        dao.create(Product("001", "Notebook", 2.50, 10))

        val ok = dao.create(Product("001", "Notebook", 2.50, 10))
        assertFalse(ok)
    }

    @Test
    fun testFindByIdReturnsNotNull() {
        dao.create(Product("002", "Pen", 1.20, 20))

        val p = dao.findById("002")
        assertNotNull(p)
    }

    @Test
    fun testFindByIdReturnsNullWhenMissing() {
        val p = dao.findById("999")
        assertNull(p)
    }

    @Test
    fun testFindAllReturnsCorrectCount() {
        dao.create(Product("001", "Notebook", 2.50, 10))
        dao.create(Product("002", "Pen", 1.20, 20))
        dao.create(Product("003", "Stapler", 5.99, 5))

        val all = dao.findAll()
        assertEquals(3, all.size)
    }

    @Test
    fun testUpdateReturnsTrueAndChangesValues() {
        dao.create(Product("010", "Glue Stick", 1.60, 22))

        val ok = dao.update(Product("010", "Glue Stick (Large)", 2.10, 30))
        assertTrue(ok)

        val updated = dao.findById("010")
        assertNotNull(updated)
        assertEquals("Glue Stick (Large)", updated?.name)
        assertEquals(2.10, updated?.unitPrice)
        assertEquals(30, updated?.quantity)
    }

    @Test
    fun testUpdateReturnsFalseWhenMissing() {
        val ok = dao.update(Product("777", "Missing", 1.0, 1))
        assertFalse(ok)
    }

    @Test
    fun testDeleteReturnsTrueWhenExists() {
        dao.create(Product("020", "Laptop Sleeve", 14.50, 10))

        val ok = dao.deleteById("020")
        assertTrue(ok)

        val p = dao.findById("020")
        assertNull(p)
    }

    @Test
    fun testDeleteReturnsFalseWhenMissing() {
        val ok = dao.deleteById("404")
        assertFalse(ok)
    }
}
