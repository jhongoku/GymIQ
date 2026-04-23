package com.example.mygymbroapp.ui.screens

fun getRankDisplay(rank: String): String {
    if (rank.isBlank()) return ""
    val icon = when {
        rank.contains("bronce", ignoreCase = true) -> "🥉"
        rank.contains("plata", ignoreCase = true) -> "🥈"
        rank.contains("oro", ignoreCase = true) -> "🥇"
        rank.contains("diamante", ignoreCase = true) -> "💎"
        rank.contains("élite", ignoreCase = true) || rank.contains("elite", ignoreCase = true) -> "🏆"
        else -> "🔥"
    }
    return "$icon $rank"
}
