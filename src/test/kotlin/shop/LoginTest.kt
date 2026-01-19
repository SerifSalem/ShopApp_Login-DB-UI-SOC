package shop

import login.LoginHandler
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class LoginTest {

    @Test
    fun testValidLoginReturnsTrue() {
        val handler = LoginHandler()

        val result = handler.login("admin", "admin123")

        assertTrue(result)
    }

    @Test
    fun testInvalidLoginReturnsFalse() {
        val handler = LoginHandler()

        val result = handler.login("admin", "wrong")

        assertFalse(result)
    }

    @Test
    fun testLoginSetsSuccessMessage() {
        val handler = LoginHandler()

        handler.login("admin", "admin123")

        assertEquals("Login successful.", handler.getState().message)
    }

    @Test
    fun testLoginFailureMessageIsNotSuccess() {
        val handler = LoginHandler()

        handler.login("admin", "wrong")

        assertNotEquals("Login successful.", handler.getState().message)
    }
}
