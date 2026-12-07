package com.starsaif.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ChatScreen(onOpen: (User) -> Unit, onLogout: () -> Unit) {
    var users by remember { mutableStateOf(listOf<User>()) }
    var error by remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        val myId = FirebaseAuth.getInstance().currentUser?.uid
        val listener = FirebaseFirestore.getInstance().collection("users")
            .addSnapshotListener { snapshot, e ->
                if (e != null) error = e.message ?: "Could not load users"
                if (snapshot != null) {
                    users = snapshot.toObjects(User::class.java).filter { it.id != myId }
                }
            }
        onDispose { listener.remove() }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Chats", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = onLogout) { Text("Logout") }
        }
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        LazyColumn {
            items(users, key = { it.id }) { user ->
                Text(user.name, Modifier.fillMaxWidth().clickable { onOpen(user) }.padding(16.dp))
                HorizontalDivider()
            }
        }
    }
}
