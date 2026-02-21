package com.mirea.socialfeed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.mirea.socialfeed.data.PostRepository
import com.mirea.socialfeed.presentation.screen.FeedScreen
import com.mirea.socialfeed.ui.theme.SocialFeedTheme

class MainActivity : ComponentActivity() {
    private val repository by lazy { PostRepository(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SocialFeedTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FeedScreen(repository = repository)
                }
            }
        }
    }
}
