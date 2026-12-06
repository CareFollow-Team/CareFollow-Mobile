package com.carefollow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carefollow.app.navigation.CareFollowNavGraph
import com.carefollow.app.ui.theme.CareFollowTheme
import com.carefollow.app.viewmodel.CareFollowViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CareFollowTheme {
                val careFollowViewModel: CareFollowViewModel = viewModel()
                CareFollowNavGraph(viewModel = careFollowViewModel)
            }
        }
    }
}
