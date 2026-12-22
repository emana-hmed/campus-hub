package com.example.campushub.ui.grades

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.GradeDto
import com.example.campushub.data.remote.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun MyGradesScreen(tokenStore: TokenStore) {
    var list by remember { mutableStateOf<List<GradeDto>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val res = RetrofitClient.api(tokenStore).getMyGrades()
                if (res.isSuccessful && res.body()?.success == true) list = res.body()?.data ?: emptyList()
            } catch (_: Exception) {}
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("My Grades", style = MaterialTheme.typography.headlineMedium)
        if (loading) CircularProgressIndicator()
        else LazyColumn {
            items(list, key = { it.id }) { g ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${g.course_title ?: ""} - ${g.title}")
                        Text("${g.score} / ${g.max_score}")
                    }
                }
            }
        }
    }
}