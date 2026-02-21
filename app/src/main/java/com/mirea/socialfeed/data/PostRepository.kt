package com.mirea.socialfeed.data

import android.content.Context
import kotlinx.coroutines.*
import kotlinx.serialization.json.Json
import okio.IOException

class PostRepository (private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private var allPosts: List<Post> = emptyList()
    private var allComments: List<Comment> = emptyList()

    suspend fun loadPosts(): Result<List<Post>> = withContext(Dispatchers.IO) {
        try {
            if (allPosts.isNotEmpty()) {
                return@withContext Result.success(allPosts)
            }

            delay(1000)
            val jsonString = context.assets.open("posts.json")
                .bufferedReader()
                .use { it.readText() }

            val posts = json.decodeFromString<List<Post>>(jsonString)
            allPosts = posts
            Result.success(posts)
        } catch (e: IOException) {
            Result.failure(Exception("Posts read error: ${e.message}"))
        } catch (e: Exception) {
            Result.failure(Exception("Parsing posts error: ${e.message}"))
        }
    }

    suspend fun loadComments(): Result<List<Comment>> = withContext(Dispatchers.IO) {
        try {
            if (allComments.isNotEmpty()) {
                return@withContext Result.success(allComments)
            }

            delay(800)
            val jsonString = context.assets.open("comments.json")
                .bufferedReader()
                .use { it.readText() }

            val comments = json.decodeFromString<List<Comment>>(jsonString)
            allComments = comments
            Result.success(comments)
        } catch (e: IOException) {
            Result.failure(Exception("Comments read error: ${e.message}"))
        } catch (e: Exception) {
            Result.failure(Exception("Parsing comments error: ${e.message}"))
        }
    }

    suspend fun loadAvatar(avatarUrl: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            delay(500 + (Math.random() * 1000).toLong())

            if (Math.random() < 0.2) {
                throw Exception("Avatar load error")
            }

            Result.success(avatarUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loadCommentsForPost(postId: Int): Result<List<Comment>> = withContext(Dispatchers.IO) {
        try {
            if (allComments.isEmpty()) {
                loadComments()
            }

            delay(600 + (Math.random() * 1000).toLong())

            if (Math.random() < 0.15) {
                throw Exception("Comments download error")
            }

            val postComments = allComments.filter { it.postId == postId }
            Result.success(postComments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}