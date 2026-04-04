package com.example.mygymbroapp.model

data class UserProfile(
    val idNumber: String = "",
    val name: String = "",
    val nickname: String = "",
    val imageUri: String? = null
)