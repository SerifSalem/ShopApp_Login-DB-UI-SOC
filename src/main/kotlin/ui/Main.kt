package ui

import data.ShopSeedData
import data.ExposedProductDao
import data.DatabaseFactory
import domain.Shop
import login.ConsoleLoginUI
import login.LoginHandler
import login.ShopAccessGate

fun main() {

    // 1) Initialise SQLite database and create tables if not present
    DatabaseFactory.init(dbFileName = "shop.db")

    // 2) Create DAO (CRUD) implementation backed by SQLite/Exposed
    val dao = ExposedProductDao()

    // 3) Construct facade with injected DAO
    val shop = Shop(dao)

    // 4) Seed once only (prevents duplicate rows on every run)
    ShopSeedData.seedIfEmpty(shop)
    // Login system (admin-only)
    val loginHandler = LoginHandler(adminUsername = "admin", adminPassword = "admin123")

    // "Shop observer" (access gate)
    val accessGate = ShopAccessGate()
    loginHandler.addObserver(accessGate)

    while (true) {
        println()
        println("===================================")
        println(" Shop Application (Login Required)")
        println("===================================")
        println("1) Console UI")
        println("2) GUI (Compose Desktop)")
        println("0) Exit")
        print("Choose option: ")

        when (readln().trim()) {
            "1" -> {
                val ok = ConsoleLoginUI.requireLogin(loginHandler)
                if (!ok) return

                if (!accessGate.canAccessShop) {
                    println("Access denied.")
                    return
                }

                consoleMain(shop)
                return
            }

            "2" -> {
                // GUI will show the login screen first, then the shop UI
                runGui(shop, loginHandler)
                return
            }

            "0" -> return

            else -> println("Invalid option. Please choose 0, 1, or 2.")
        }
    }
}