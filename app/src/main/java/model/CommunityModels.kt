package com.example.mygymbroapp.model

data class GymStory(
    val id: String = "",
    val gymId: String = "",
    val imageUrl: String = "",
    val message: String = "",
    val expiresAt: Long = 0L
)

data class RankingEntry(
    val idNumber: String = "",
    val nickname: String = "",
    val rank: String = "",
    val rankPoints: Int = 0
)

data class GymNotice(
    val id: String = "",
    val gymId: String = "",
    val text: String = "",
    val createdAt: Long = 0L
)
