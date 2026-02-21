package com.mirea.socialfeed.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mirea.socialfeed.data.*
import com.mirea.socialfeed.presentation.state.PostWithState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FeedUiState(
    val posts: List<PostWithState> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class FeedViewModel (
    private val repository: PostRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadFeed()
    }

    fun loadFeed() {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null)
            }

            try {
                val postsResult = repository.loadPosts()

                if (postsResult.isFailure) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = postsResult.exceptionOrNull()?.message
                        )
                    }
                    return@launch
                }

                val posts = postsResult.getOrNull() ?: emptyList()

                _uiState.update {
                    it.copy(
                        posts = posts.map { post -> PostWithState(post) },
                        isLoading = false
                    )
                }

                loadPostDetails()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Download error: ${e.message}"
                    )
                }
            }
        }
    }

    private suspend fun loadPostDetails() = coroutineScope {
        val currentPosts = _uiState.value.posts

        currentPosts.forEachIndexed { index, postWithState ->
            launch {
                try {
                    val avatarDeferred = async {
                        repository.loadAvatar(postWithState.post.avatarUrl)
                    }

                    val commentsDeferred = async {
                        repository.loadCommentsForPost(postWithState.post.id)
                    }

                    val avatarResult = try {
                        avatarDeferred.await()
                    } catch (e: Exception) {
                        Result.failure<String>(e)
                    }

                    val commentsResult = try {
                        commentsDeferred.await()
                    } catch (e: Exception) {
                        Result.failure<List<Comment>>(e)
                    }

                    _uiState.update { state ->
                        val updatePosts = state.posts.toMutableList()

                        updatePosts[index] = postWithState.copy(
                            avatarState = if (avatarResult.isSuccess) {
                                LoadingState.Success(avatarResult.getOrNull() ?: "")
                            } else {
                                LoadingState.Error(avatarResult.exceptionOrNull()?.message ?: "Avatar error")
                            },
                            commentsState = if (commentsResult.isSuccess) {
                                LoadingState.Success(commentsResult.getOrNull() ?: emptyList())
                            } else {
                                LoadingState.Error(commentsResult.exceptionOrNull()?.message ?: "Comments error")
                            }
                        )
                        state.copy(posts = updatePosts)
                    }
                } catch (e: Exception) {
                    _uiState.update { state ->
                        val updatedPosts = state.posts.toMutableList()
                        updatedPosts[index] = postWithState.copy(
                            avatarState = LoadingState.Error("Error"),
                            commentsState = LoadingState.Error("Error")
                        )
                        state.copy(posts = updatedPosts)
                    }
                }
            }
        }
    }

    fun refresh() {
        loadFeed()
    }

    override fun onCleared() {
        super.onCleared()
        loadJob?.cancel()
    }
}