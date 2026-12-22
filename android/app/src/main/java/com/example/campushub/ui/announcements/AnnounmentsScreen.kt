package com.example.campushub.ui.announcements

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.AnnouncementDto
import com.example.campushub.data.remote.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun AnnouncementsScreen(
    tokenStore: TokenStore,
    onOpenDetails: (Int) -> Unit,
    onCreate: () -> Unit
) {
    var list by remember { mutableStateOf<List<AnnouncementDto>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun load() {
        loading = true; errorMsg = null
        scope.launch {
            try {
                val res = RetrofitClient.api(tokenStore).getAnnouncements(q = if (search.isBlank()) null else search.trim())
                if (res.isSuccessful && res.body()?.success == true) list = res.body()?.data ?: emptyList()
                else errorMsg = res.body()?.message ?: "Failed"
            } catch (e: Exception) { errorMsg = e.localizedMessage }
            finally { loading = false }
        }
    }

    LaunchedEffect(Unit) { load() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Announcements", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Search") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { load() }, enabled = !loading) { Text("Search") }
            Button(onClick = onCreate) { Text("New") }
        }
        if (errorMsg != null) Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(8.dp))
        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No announcements") }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list, key = { it.id }) { a ->
                    Card(Modifier.fillMaxWidth().clickable { onOpenDetails(a.id) }) {
                        Column(Modifier.padding(12.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(a.title, style = MaterialTheme.typography.titleMedium)
                                if (a.is_read == 0) Badge { Text("New") }
                            }
                            Text(a.body)
                        }
                    }
                }
            }
        }
    }
}