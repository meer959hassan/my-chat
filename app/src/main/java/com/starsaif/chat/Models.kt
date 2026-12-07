package com.starsaif.chat

data class User(val id: String = "", val name: String = "")

data class Message(val senderId: String = "", val text: String = "")
