package login

import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Compose login screen (UI only).
// On success, calls onLoginSuccess().
@Composable
fun UiLoginUI(
    handler: LoginHandler,
    onLoginSuccess: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf(handler.getState().message) }

    // Keep message synced with handler via Observer pattern
    DisposableEffect(Unit) {
        val observer = object : Observer {
            override fun update(state: LoginState) {
                message = state.message
                if (state.isLoggedIn) onLoginSuccess()
            }
        }
        handler.addObserver(observer)
        onDispose { handler.removeObserver(observer) }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Admin Login")

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { handler.login(username, password) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login")
        }

        Text("Status: $message")
    }
}
