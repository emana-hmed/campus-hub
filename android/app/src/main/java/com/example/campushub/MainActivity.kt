package com.example.campushub
import com.example.campushub.data.worker.NotificationScheduler
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.RetrofitClient
import com.example.campushub.ui.navigation.NavGraph
import com.example.campushub.ui.theme.CampusHubTheme
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenStore = TokenStore(this)
        // will be passed to the repositories/ViewModels later
        val retrofit = RetrofitClient.create(tokenStore)
        NotificationScheduler.schedule(this)
        setContent {
            CampusHubTheme {
                NavGraph(tokenStore)
            }
        }
    }
}