package domain

import data.ProductDao

class Shop(private val dao: ProductDao) {

    private val pricingService = PricingService()
    private val paymentService = PaymentService()

    fun addProduct(product: Product): Boolean {
        // If product exists, merge stock
        val existing = dao.findById(product.sku)
        return if (existing == null) {
            dao.create(product)
        } else {
            dao.update(existing.copy(quantity = existing.quantity + product.quantity))
        }
    }

    fun searchForProduct(sku: String): Product? {
        val clean = sku.trim()
        if (clean.isEmpty()) return null
        return dao.findById(clean)
    }

    fun listProducts(): List<Product> = dao.findAll()

    fun deleteProductById(sku: String): Boolean {
        val clean = sku.trim()
        if (clean.isEmpty()) return false
        return dao.deleteById(clean)
    }

    fun updateProduct(product: Product): Boolean {
        return dao.update(product)
    }

    fun sellProduct(sku: String, quantity: Int, paymentMethod: String): SaleResult {

        val cleanSku = sku.trim()
        if (cleanSku.isEmpty()) return SaleResult(SaleStatus.INVALID_SKU, "Product ID must not be empty.")
        if (quantity <= 0) return SaleResult(SaleStatus.INVALID_QUANTITY, "Quantity must be greater than zero.")

        val product = dao.findById(cleanSku)
            ?: return SaleResult(SaleStatus.PRODUCT_NOT_FOUND, "No product found with ID: $cleanSku")

        if (product.quantity < quantity) {
            return SaleResult(
                SaleStatus.INSUFFICIENT_STOCK,
                "Insufficient stock for ${product.name}. Available: ${product.quantity}"
            )
        }

        val total = pricingService.calculateTotal(product.unitPrice, quantity)

        val paymentOk = paymentService.takePayment(total, paymentMethod)
        if (!paymentOk) {
            return SaleResult(SaleStatus.PAYMENT_FAILED, "Unsupported or failed payment method: ${paymentMethod.trim()}")
        }

        // Persist stock change
        val updated = product.copy(quantity = product.quantity - quantity)
        val ok = dao.update(updated)
        if (!ok) {
            // Conservative fail-safe if update did not apply
            return SaleResult(SaleStatus.PAYMENT_FAILED, "Could not update stock in database.")
        }

        return SaleResult(SaleStatus.SUCCESS, "Sale completed for ${product.name}.", totalPrice = total)
    }

    private class PricingService {
        fun calculateTotal(unitPrice: Double, quantity: Int): Double = unitPrice * quantity
    }

    private class PaymentService {
        fun takePayment(amount: Double, method: String): Boolean {
            val m = method.trim().uppercase()
            return m == "CARD" || m == "CASH"
        }
    }
}
