package com.mirea.socialfeed.presentation.state

import com.mirea.socialfeed.data.Comment
import com.mirea.socialfeed.data.LoadingState
import com.mirea.socialfeed.data.Post

data class PostWithState(
    val post: Post,
    val avatarState: LoadingState<String> = LoadingState.Loading,
    val commentsState: LoadingState<List<Comment>> = LoadingState.Loading
)