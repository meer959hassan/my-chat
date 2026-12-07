package com.starsaif.chat

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun RegisterScreen(onDone: () -> Unit, onLogin: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    fun fail(e: Exception) {
        error = e.message ?: "Registration failed"
        loading = false
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Register", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(),
            label = { Text("Name") }, singleLine = true)
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(),
            label = { Text("Email") }, singleLine = true)
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(),
            label = { Text("Password (6+ characters)") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation())
        Text(error, color = MaterialTheme.colorScheme.error)
        Button(
            enabled = !loading,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (name.isBlank() || email.isBlank() || password.isBlank()) {
                    error = "Fill all fields"
                } else {
                    loading = true
                    FirebaseAuth.getInstance()
                        .createUserWithEmailAndPassword(email.trim(), password)
                        .addOnSuccessListener { result ->
                            val account = result.user!!
                            FirebaseFirestore.getInstance()
                                .collection("users").document(account.uid)
                                .set(User(account.uid, name.trim()))
                                .addOnSuccessListener { onDone() }
                                .addOnFailureListener {
                                    account.delete() // so the email can be used again
                                    fail(it)
                                }
                        }
                        .addOnFailureListener { fail(it) }
                }
            }
        ) { Text("Register") }
        TextButton(onClick = onLogin) { Text("I already have an account") }
    }
}
