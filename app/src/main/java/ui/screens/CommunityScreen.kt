package com.example.mygymbroapp.ui.screens

import android.graphics.Color.parseColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.mygymbroapp.GymViewModel
import com.example.mygymbroapp.model.GymStory
import com.example.mygymbroapp.model.RankingEntry
import com.example.mygymbroapp.ui.screens.GymThemeBackground

private fun parseGymColorOrDefault(colorHex: String): Color {
    return try {
        if (colorHex.isBlank()) Color(0xFFD32F2F)
        else Color(parseColor(colorHex))
    } catch (e: Exception) {
        Color(0xFFD32F2F)
    }
}

@Composable
fun CommunityScreen(
    viewModel: GymViewModel = viewModel(),
    onBack: () -> Unit
) {
    val profile = viewModel.userProfile
    val gymColor = parseGymColorOrDefault(profile.gymPrimaryColorHex)
    val stories = viewModel.gymStories
    val notices = viewModel.gymNotices
    val ranking = viewModel.gymRanking
    val reactions = viewModel.gymStoriesReactions
    val userReactions = viewModel.gymStoriesUserReactions

    LaunchedEffect(Unit) {
        viewModel.loadCommunityData()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GymThemeBackground(
            primaryColor = viewModel.userProfile.gymPrimaryColorHex,
            secondaryColor = viewModel.userProfile.gymSecondaryColorHex,
            tertiaryColor = viewModel.userProfile.gymTertiaryColorHex,
            themeStyle = viewModel.userProfile.gymThemeStyle
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            ) {
                Text("← Volver")
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "🏆 Comunidad",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
        ) {
            item {
                Text(
                    text = "📢 Avisos del Gimnasio",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }

            if (notices.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay avisos publicados",
                            color = Color.White.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(notices) { notice ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF8E1)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = notice.text,
                                color = Color(0xFF333333),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = java.text.SimpleDateFormat(
                                    "dd/MM/yyyy",
                                    java.util.Locale.getDefault()
                                ).format(java.util.Date(notice.createdAt)),
                                color = Color(0xFF888888),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            item { Spacer(modifier = Modifier.height(4.dp)) }

            item {
                Text(
                    text = "Historias del Gym",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }

            if (stories.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "El gimnasio no ha publicado historias hoy",
                            color = Color.White.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(stories) { story ->
                    StoryCard(
                        story = story,
                        reactions = reactions[story.id] ?: emptyMap(),
                        userReaction = userReactions[story.id],
                        onReact = { emoji -> viewModel.addStoryReaction(story.id, emoji) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Ranking Semanal",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }

            if (ranking.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "El ranking se actualiza cada viernes",
                            color = Color.White.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                itemsIndexed(ranking) { index, entry ->
                    RankingRow(
                        position = index + 1,
                        entry = entry,
                        isCurrentUser = entry.idNumber == profile.idNumber
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
    }
}

@Composable
private fun StoryCard(
    story: GymStory,
    reactions: Map<String, Int>,
    userReaction: String?,
    onReact: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.35f))
    ) {
        Column {
            if (story.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = story.imageUrl,
                    contentDescription = "Historia del gym",
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 400.dp)
                        .wrapContentHeight(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("📸", fontSize = 32.sp)
                }
            }

            if (story.message.isNotBlank()) {
                Text(
                    text = story.message,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("👍", "🔥", "💪", "⚡", "😞").forEach { emoji ->
                    val count = reactions[emoji] ?: 0
                    val isSelected = userReaction == emoji

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Button(
                            onClick = { onReact(emoji) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) Color.White.copy(alpha = 0.25f) else Color.Black
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(emoji, fontSize = 18.sp)
                        }
                        if (count > 0) {
                            Text(
                                text = "$count",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall
                            )
                        } else {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RankingRow(
    position: Int,
    entry: RankingEntry,
    isCurrentUser: Boolean
) {
    val rankDisplay = getRankDisplay(entry.rank)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isCurrentUser) Color.White.copy(alpha = 0.25f)
                        else Color.Black.copy(alpha = 0.25f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#$position",
            color = if (isCurrentUser) Color(0xFFFFD700) else Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(44.dp),
            fontSize = 14.sp
        )
        Text(
            text = entry.nickname,
            color = Color.White,
            modifier = Modifier.weight(1f),
            fontWeight = if (isCurrentUser) FontWeight.Bold else FontWeight.Normal,
            fontSize = 14.sp
        )
        if (rankDisplay.isNotBlank()) {
            Text(
                text = rankDisplay,
                color = Color.White,
                fontSize = 13.sp
            )
        }
    }
}
