package com.pterodactylstfw.gymbuddy.screens

import com.pterodactylstfw.gymbuddy.ui.theme.EmberGradient
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.ui.text.style.TextAlign
import com.pterodactylstfw.gymbuddy.ui.theme.SpaceGrotesk
import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.pterodactylstfw.gymbuddy.data.dto.SocialPostDto
import com.pterodactylstfw.gymbuddy.viewmodel.SocialViewModel
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.pterodactylstfw.gymbuddy.utils.getAvatarModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialScreen(
    navController: NavController,
    viewModel: SocialViewModel = viewModel()
) {
    val feedPosts by viewModel.feedPosts.collectAsState()
    var activeCommentsPostId by remember { mutableStateOf<String?>(null) }
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadFeed()
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Friends", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text("What your crew lifted", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                }
                IconButton(
                    onClick = { navController.navigate("find_friends") },
                    modifier = Modifier.clip(CircleShape).background(EmberGradient)
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Add Friends", tint = Color.White)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (feedPosts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 40.dp)
                ) {
                    Box(
                        modifier = Modifier.size(88.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Group, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Your feed is quiet", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Add friends to see their workouts and cheer their PRs.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { navController.navigate("find_friends") },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp)
                    ) {
                        Text("Find friends", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(feedPosts) { post ->
                    SocialActivityCard(
                        post = post, 
                        onClapClick = { viewModel.toggleClap(post.postId) },
                        onUserClick = { navController.navigate("other_user_profile/${post.userId}") },
                        onCommentsClick = { activeCommentsPostId = post.postId }
                    )
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }

    activeCommentsPostId?.let { postId ->
        CommentsBottomSheet(
            postId = postId,
            socialViewModel = viewModel,
            onDismissRequest = { activeCommentsPostId = null }
        )
    }
}

@Composable
fun SocialActivityCard(
    post: SocialPostDto,
    onClapClick: () -> Unit,
    onUserClick: () -> Unit = {},
    onCommentsClick: () -> Unit = {}
) {
    val timeAgo = DateUtils.getRelativeTimeSpanString(post.timestamp, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    val hasClapped = post.clappedBy.contains(currentUserId)

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: user info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onUserClick() }
            ) {
                val avatarModel = remember(post.userAvatar) { getAvatarModel(post.userAvatar) }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .border(2.dp, EmberGradient, CircleShape)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (avatarModel != null) {
                        AsyncImage(
                            model = avatarModel,
                            contentDescription = "User Avatar",
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        val textToShow = post.userAvatar.takeIf { it.length == 1 } ?: post.username.take(1).uppercase()
                        Text(textToShow, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(post.username, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(timeAgo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Workout: bloc cu gradient, ca un card de share
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(EmberGradient)
                    .padding(18.dp)
            ) {
                Text(
                    text = post.workoutName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    post.stats.split(" • ").filter { it.isNotBlank() }.forEach { part ->
                        Text(
                            text = part,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Exercises snippet
            if (post.exercises.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    post.exercises.take(5).forEach { exercise ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(exercise, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (post.exercises.size > 5) {
                        Text(
                            "+${post.exercises.size - 5} more",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interaction bar
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InteractionButton(
                    icon = Icons.Default.LocalFireDepartment,
                    count = "${post.claps}",
                    isActive = hasClapped,
                    onClick = onClapClick
                )
                InteractionButton(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    count = "${post.comments}",
                    isActive = false,
                    onClick = onCommentsClick
                )
            }
        }
    }
}

@Composable
fun InteractionButton(icon: ImageVector, count: String, isActive: Boolean, onClick: () -> Unit) {
    val color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon, 
            contentDescription = null, 
            modifier = Modifier.size(20.dp), 
            tint = color
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(count, fontSize = 14.sp, color = color, fontWeight = FontWeight.Medium)
    }
}
