package com.example.campushub.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.AdminStatsDto
import com.example.campushub.data.remote.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun AdminDashboardScreen(tokenStore: TokenStore) {
    var stats by remember { mutableStateOf<AdminStatsDto?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val res = RetrofitClient.api(tokenStore).getAdminStats()
                if (res.isSuccessful && res.body()?.success == true) stats = res.body()?.data
            } catch (_: Exception) {}
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Admin Dashboard", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        if (stats != null) {
            Text("Users: ${stats!!.users}")
            Text("Courses: ${stats!!.courses}")
            Text("Enrollments: ${stats!!.enrollments}")
            Text("Announcements: ${stats!!.announcements}")
            Text("Events: ${stats!!.events}")
        } else {
            CircularProgressIndicator()
        }
    }
}