package com.example.campushub.ui.courses

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.CourseDto
import com.example.campushub.data.remote.MaterialDto
import com.example.campushub.data.remote.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun CourseDetailsScreen(
    tokenStore: TokenStore,
    courseId: Int,
    onBack: () -> Unit,
    onUploadClick: () -> Unit
) {
    var course by remember { mutableStateOf<CourseDto?>(null) }
    var materials by remember { mutableStateOf<List<MaterialDto>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    fun load() {
        loading = true
        errorMsg = null
        scope.launch {
            try {
                val cRes = RetrofitClient.api(tokenStore).getCourseById(courseId)
                if (cRes.isSuccessful && cRes.body()?.success == true) {
                    course = cRes.body()?.data
                } else {
                    errorMsg = cRes.body()?.message ?: "Failed to load course"
                }

                val mRes = RetrofitClient.api(tokenStore).getMaterials(
                    courseId,
                    if (search.isBlank()) null else search.trim()
                )
                if (mRes.isSuccessful && mRes.body()?.success == true) {
                    materials = mRes.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                errorMsg = e.localizedMessage ?: "Connection error"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(courseId) { load() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("< Back") }
            Button(onClick = onUploadClick) { Text("Upload") }
        }

        if (course != null) {
            Text(course!!.title, style = MaterialTheme.typography.headlineMedium)
            Text("Code: ${course!!.code}")
            course!!.description?.let { Text(it) }
            course!!.faculty?.let { Text("Faculty: $it") }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search materials") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { load() }, enabled = !loading) {
                Text(if (loading) "Loading..." else "Search")
            }

            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (materials.isEmpty() && !loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No materials yet")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(materials, key = { it.id }) { m ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            if (m.type == "link" && !m.url.isNullOrEmpty()) {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(m.url))
                                                context.startActivity(intent)
                                            } else if (m.type == "file" && !m.file_path.isNullOrEmpty()) {
                                                val fullUrl = RetrofitClient.BASE_URL.trimEnd('/') + m.file_path
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fullUrl))
                                                context.startActivity(intent)
                                            }
                                        }
                                ) {
                                    Text(m.title, style = MaterialTheme.typography.titleMedium)
                                    Text("Type: ${m.type}")
                                }

                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            try {
                                                val res = RetrofitClient.api(tokenStore).deleteMaterial(m.id)
                                                if (res.isSuccessful) {
                                                    load()
                                                }
                                            } catch (_: Exception) {}
                                        }
                                    }
                                ) {
                                    Text("Delete", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}