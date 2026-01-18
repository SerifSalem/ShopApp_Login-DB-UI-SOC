package login

// Observable (Subject) in the Observer pattern.
interface Observable {
    fun addObserver(observer: Observer)
    fun removeObserver(observer: Observer)
    fun notifyObservers(state: LoginState)
}
