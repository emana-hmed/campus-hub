package com.example.campushub.ui.announcements

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.AnnouncementDto
import com.example.campushub.data.remote.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun AnnouncementDetailsScreen(tokenStore: TokenStore, announcementId: Int, onBack: () -> Unit) {
    var item by remember { mutableStateOf<AnnouncementDto?>(null) }
    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(announcementId) {
        loading = true
        try {
            val res = RetrofitClient.api(tokenStore).getAnnouncementById(announcementId)
            if (res.isSuccessful && res.body()?.success == true) {
                item = res.body()?.data
                RetrofitClient.api(tokenStore).markAnnouncementRead(announcementId)
            } else errorMsg = res.body()?.message ?: "Failed"
        } catch (e: Exception) { errorMsg = e.localizedMessage }
        finally { loading = false }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack) { Text("< Back") }
        if (loading) CircularProgressIndicator()
        else if (item != null) {
            Text(item!!.title, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text(item!!.body)
        } else if (errorMsg != null) Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
    }
}