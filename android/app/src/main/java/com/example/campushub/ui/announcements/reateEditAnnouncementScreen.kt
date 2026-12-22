package com.example.campushub.ui.announcements

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.CreateAnnouncementRequest
import com.example.campushub.data.remote.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun CreateEditAnnouncementScreen(tokenStore: TokenStore, onSuccess: () -> Unit, onBack: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun submit() {
        if (title.isBlank() || body.isBlank()) { errorMsg = "Title & body required"; return }
        loading = true; errorMsg = null
        scope.launch {
            try {
                val res = RetrofitClient.api(tokenStore).createAnnouncement(
                    CreateAnnouncementRequest(title.trim(), body.trim(), null, faculty.trim().ifBlank { null })
                )
                if (res.isSuccessful && res.body()?.success == true) onSuccess()
                else errorMsg = res.body()?.message ?: "Failed"
            } catch (e: Exception) { errorMsg = e.localizedMessage }
            finally { loading = false }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Create Announcement", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(body, { body = it }, label = { Text("Body") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(faculty, { faculty = it }, label = { Text("Faculty (optional)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Button({ submit() }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text(if (loading) "Saving..." else "Create")
        }
        if (errorMsg != null) Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
        TextButton(onBack) { Text("Back") }
    }
}