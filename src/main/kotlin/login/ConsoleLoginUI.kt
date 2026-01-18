package login

// Console login prompt (UI only).
// Returns true only when login succeeds; returns false if user exits.
object ConsoleLoginUI {

    fun requireLogin(handler: LoginHandler): Boolean {
        while (true) {
            println()
            println("===================================")
            println(" Admin Login Required")
            println("===================================")
            print("Username (or 0 to exit): ")
            val username = readln().trim()
            if (username == "0") return false

            print("Password: ")
            val password = readln().trim()

            val ok = handler.login(username, password)
            println(handler.getState().message)

            if (ok) return true
        }
    }
}
