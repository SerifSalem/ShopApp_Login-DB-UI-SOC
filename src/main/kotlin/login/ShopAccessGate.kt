package login

// This is the "Shop observer" (access gate).
// It observes login events and keeps a simple flag the UI can check.
// This avoids coupling authentication into domain.Shop itself.
class ShopAccessGate : Observer {

    var canAccessShop: Boolean = false
        private set

    var lastMessage: String = ""
        private set

    override fun update(state: LoginState) {
        canAccessShop = state.isLoggedIn
        lastMessage = state.message
    }
}
