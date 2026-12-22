package com.example.campushub.ui.timetable

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.RetrofitClient
import com.example.campushub.data.remote.TimetableSlotDto
import kotlinx.coroutines.launch

@Composable
fun TimetableScreen(tokenStore: TokenStore) {
    var list by remember { mutableStateOf<List<TimetableSlotDto>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val days = listOf("Sun","Mon","Tue","Wed","Thu","Fri","Sat")

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val res = RetrofitClient.api(tokenStore).getTimetable()
                if (res.isSuccessful && res.body()?.success == true) list = res.body()?.data ?: emptyList()
            } catch (_: Exception) {}
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Timetable", style = MaterialTheme.typography.headlineMedium)
        if (loading) CircularProgressIndicator()
        else LazyColumn {
            items(list, key = { it.id }) { s ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${days[s.day_of_week]} ${s.start_time} - ${s.end_time}", style = MaterialTheme.typography.titleMedium)
                        Text("${s.course_title ?: ""} (${s.course_code ?: ""})")
                        Text("Room: ${s.room ?: "-"}")
                    }
                }
            }
        }
    }
}