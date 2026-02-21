package com.mirea.socialfeed.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mirea.socialfeed.data.Comment
import com.mirea.socialfeed.data.LoadingState
import com.mirea.socialfeed.data.PostRepository
import com.mirea.socialfeed.presentation.FeedViewModelFactory
import com.mirea.socialfeed.presentation.state.PostWithState
import com.mirea.socialfeed.presentation.viewmodel.FeedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    repository: PostRepository,
    viewModel: FeedViewModel = viewModel(factory = FeedViewModelFactory(repository))
) {
    val uiState by viewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Social Feed") } ,
                actions = {
                    Button(
                        onClick = { viewModel.refresh() },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Refresh")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading && uiState.posts.isEmpty() -> {
                    LoadingIndicator()
                }

                uiState.errorMessage != null && uiState.posts.isNotEmpty() -> {
                    ErrorMessage(
                        message = uiState.errorMessage!!,
                        onRetry = { viewModel.refresh() }
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.posts, key = { it.post.id }) { postWithState ->
                            PostCard(postWithState)
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun PostCard(postWithState: PostWithState) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                 AvatarContent(postWithState.avatarState)

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = postWithState.post.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = postWithState.post.body,
                style = MaterialTheme.typography.bodyMedium
            )

             CommentsContent(postWithState.commentsState)
        }
    }
}

@Composable
fun AvatarContent(state: LoadingState<String>) {
    when(state) {
        is LoadingState.Loading -> {
            Box(modifier = Modifier.size(40.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            }
        }

        is LoadingState.Success -> {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(state.data)
                    .crossfade(true)
                    .build(),
                contentDescription = "Avatar",
                modifier = Modifier.size(40.dp),
                contentScale = ContentScale.Crop
            )
        }

        is LoadingState.Error -> {
            Box(modifier = Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    text = "❌",
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}


@Composable
fun CommentsContent(state: LoadingState<List<Comment>>) {
    when (state) {
        is LoadingState.Loading -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Loading comments...",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        is LoadingState.Success -> {
            if (state.data.isEmpty()) {
                Text(
                    text = "💬 No comments",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column {
                    Text(
                        text = "💬 Comments (${state.data.size}): ",
                        style = MaterialTheme.typography.labelMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    state.data.take(2).forEach { comment ->
                        Text(
                            text = " - ${comment.name}: ${comment.body}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    if (state.data.size > 2) {
                        Text(
                            text = "... etc ${state.data.size - 2}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }

        is LoadingState.Error -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "⚠️ ${state.message}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun LoadingIndicator() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorMessage(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Error: $message",
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}