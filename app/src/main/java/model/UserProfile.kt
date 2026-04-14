package com.example.mygymbroapp.model

data class UserProfile(
    val idNumber: String = "",
    val name: String = "",
    val nickname: String = "",
    val imageUri: String? = null,
    val bodyWeight: String = "",
    val height: String = "",
    val goal: String = "",
    val gymId: String = "",
    val gymName: String = "",
    val gymPrimaryColorHex: String = "",
    val updatedAt: Long = 0L
)