package com.example.campushub.ui.events

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.EventDto
import com.example.campushub.data.remote.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun EventDetailsScreen(tokenStore: TokenStore, eventId: Int, onBack: () -> Unit) {
    var ev by remember { mutableStateOf<EventDto?>(null) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            try {
                val res = RetrofitClient.api(tokenStore).getEventById(eventId)
                if (res.isSuccessful && res.body()?.success == true) ev = res.body()?.data
            } catch (_: Exception) {}
            loading = false
        }
    }

    LaunchedEffect(eventId) { load() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack) { Text("< Back") }
        if (loading) CircularProgressIndicator()
        else if (ev != null) {
            Text(ev!!.title, style = MaterialTheme.typography.headlineMedium)
            Text(ev!!.description ?: "")
            Text("Location: ${ev!!.location ?: "-"}")
            Text("Date: ${ev!!.event_date}")
            Text("Going: ${ev!!.going_count ?: 0} • You: ${ev!!.my_status ?: "-"}")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    scope.launch {
                        try { RetrofitClient.api(tokenStore).rsvp(eventId, mapOf("status" to "going")); load() } catch (_: Exception) {}
                    }
                }) { Text("Going") }
                OutlinedButton(onClick = {
                    scope.launch {
                        try { RetrofitClient.api(tokenStore).rsvp(eventId, mapOf("status" to "not_going")); load() } catch (_: Exception) {}
                    }
                }) { Text("Not going") }
            }
        }
    }
}