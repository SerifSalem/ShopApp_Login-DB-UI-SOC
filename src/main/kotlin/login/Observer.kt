package login

// Observer in the Observer pattern.
// Observers receive updates when login state changes.
interface Observer {
    fun update(state: LoginState)
}
