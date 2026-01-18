package login

// Minimal login state for admin-only authentication.
data class LoginState(
    val isLoggedIn: Boolean,
    val message: String = ""
)
