package com.starsaif.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ConversationScreen(other: User, onBack: () -> Unit) {
    val myId = FirebaseAuth.getInstance().currentUser?.uid ?: return
    // Both users get the same chat id
    val chatId = listOf(myId, other.id).sorted().joinToString("_")
    val ref = remember(chatId) {
        FirebaseFirestore.getInstance()
            .collection("chats").document(chatId).collection("messages")
    }
    var messages by remember { mutableStateOf(listOf<Message>()) }
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    DisposableEffect(chatId) {
        val listener = ref.orderBy("time").addSnapshotListener { snapshot, e ->
            if (e != null) error = e.message ?: "Could not load messages"
            if (snapshot != null) messages = snapshot.toObjects(Message::class.java)
        }
        onDispose { listener.remove() }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Back") }
            Text(other.name, style = MaterialTheme.typography.titleLarge)
        }
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = listState) {
            items(messages) { message ->
                val mine = message.senderId == myId
                Box(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    contentAlignment = if (mine) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        color = if (mine) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.medium
                    ) { Text(message.text, Modifier.padding(12.dp)) }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(text, { text = it }, Modifier.weight(1f),
                placeholder = { Text("Message") })
            TextButton(
                enabled = text.isNotBlank(),
                onClick = {
                    ref.add(
                        mapOf(
                            "senderId" to myId,
                            "text" to text.trim(),
                            "time" to FieldValue.serverTimestamp()
                        )
                    ).addOnFailureListener { error = it.message ?: "Not sent" }
                    text = ""
                }
            ) { Text("Send") }
        }
    }
}
