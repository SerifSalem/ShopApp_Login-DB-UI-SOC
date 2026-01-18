package login

// LoginHandler is the Subject (Observable). Admin-only authentication:
class LoginHandler(
    private val adminUsername: String = "admin",
    private val adminPassword: String = "admin123"
) : Observable {

    private val observers = mutableListOf<Observer>()

    private var state: LoginState = LoginState(
        isLoggedIn = false,
        message = "Not logged in."
    )

    fun getState(): LoginState = state

    fun isLoggedIn(): Boolean = state.isLoggedIn

    fun login(username: String, password: String): Boolean {
        val u = username.trim()
        val p = password.trim()

        state = if (u == adminUsername && p == adminPassword) {
            LoginState(isLoggedIn = true, message = "Login successful.")
        } else {
            LoginState(isLoggedIn = false, message = "Invalid admin credentials.")
        }

        notifyObservers(state)
        return state.isLoggedIn
    }

    override fun addObserver(observer: Observer) {
        observers.add(observer)
        // Immediately push current state to the new observer (useful for UI sync)
        observer.update(state)
    }

    override fun removeObserver(observer: Observer) {
        observers.remove(observer)
    }

    override fun notifyObservers(state: LoginState) {
        observers.forEach { it.update(state) }
    }
}
