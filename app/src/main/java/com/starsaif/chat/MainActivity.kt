package com.starsaif.chat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    Box(Modifier.safeDrawingPadding()) { App() }
                }
            }
        }
    }
}

@Composable
fun App() {
    val auth = FirebaseAuth.getInstance()
    var screen by remember {
        mutableStateOf(if (auth.currentUser == null) "login" else "chat")
    }
    var other by remember { mutableStateOf(User()) }

    when (screen) {
        "login" -> LoginScreen(
            onDone = { screen = "chat" },
            onRegister = { screen = "register" }
        )
        "register" -> {
            BackHandler { screen = "login" }
            RegisterScreen(
                onDone = { screen = "chat" },
                onLogin = { screen = "login" }
            )
        }
        "chat" -> ChatScreen(
            onOpen = { other = it; screen = "conversation" },
            onLogout = { auth.signOut(); screen = "login" }
        )
        "conversation" -> {
            BackHandler { screen = "chat" }
            ConversationScreen(other, onBack = { screen = "chat" })
        }
    }
}
