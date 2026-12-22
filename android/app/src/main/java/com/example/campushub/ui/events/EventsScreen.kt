package com.example.campushub.ui.events

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.EventDto
import com.example.campushub.data.remote.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun EventsScreen(tokenStore: TokenStore, onOpenEvent: (Int) -> Unit) {
    var list by remember { mutableStateOf<List<EventDto>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val res = RetrofitClient.api(tokenStore).getEvents()
                if (res.isSuccessful && res.body()?.success == true) list = res.body()?.data ?: emptyList()
            } catch (_: Exception) {}
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Events", style = MaterialTheme.typography.headlineMedium)
        if (loading) CircularProgressIndicator()
        else LazyColumn {
            items(list, key = { it.id }) { e ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onOpenEvent(e.id) }) {
                    Column(Modifier.padding(12.dp)) {
                        Text(e.title, style = MaterialTheme.typography.titleMedium)
                        Text(e.event_date)
                        Text("Going: ${e.going_count ?: 0} • You: ${e.my_status ?: "-"}")
                    }
                }
            }
        }
    }
}