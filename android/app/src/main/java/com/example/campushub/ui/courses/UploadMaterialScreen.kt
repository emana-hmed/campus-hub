package com.example.campushub.ui.courses

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.AddLinkMaterialRequest
import com.example.campushub.data.remote.RetrofitClient
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

@Composable
fun UploadMaterialScreen(
    tokenStore: TokenStore,
    courseId: Int,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> selectedUri = uri }

    fun uploadLink() {
        if (title.isBlank() || url.isBlank()) {
            errorMsg = "Title and URL are required"
            return
        }
        loading = true
        errorMsg = null
        scope.launch {
            try {
                val res = RetrofitClient.api(tokenStore).addMaterialLink(
                    courseId,
                    AddLinkMaterialRequest(title.trim(), url.trim())
                )
                val body = res.body()
                if (res.isSuccessful && body?.success == true) {
                    onSuccess()
                } else {
                    errorMsg = body?.message ?: "Failed (${res.code()})"
                }
            } catch (e: Exception) {
                errorMsg = e.localizedMessage ?: "Connection error"
            } finally {
                loading = false
            }
        }
    }

    fun uploadFile() {
        val uri = selectedUri
        if (title.isBlank() || uri == null) {
            errorMsg = "Title and file are required"
            return
        }
        loading = true
        errorMsg = null
        scope.launch {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val tempFile = File.createTempFile("upload_", null, context.cacheDir)
                tempFile.outputStream().use { out -> inputStream?.copyTo(out) }
                inputStream?.close()

                val requestBody = tempFile.asRequestBody("application/octet-stream".toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("file", tempFile.name, requestBody)
                val titlePart = title.trim().toRequestBody("text/plain".toMediaTypeOrNull())

                val res = RetrofitClient.api(tokenStore).uploadMaterialFile(courseId, titlePart, part)
                val body = res.body()
                if (res.isSuccessful && body?.success == true) {
                    onSuccess()
                } else {
                    errorMsg = body?.message ?: "Failed (${res.code()})"
                }
            } catch (e: Exception) {
                errorMsg = e.localizedMessage ?: "Connection error"
            } finally {
                loading = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Upload Material", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("Link URL (optional)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = { picker.launch("*/*") }, modifier = Modifier.fillMaxWidth()) {
            Text(if (selectedUri == null) "Pick File" else "File Selected ✓")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { if (selectedUri != null) uploadFile() else uploadLink() },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (loading) "Uploading..." else "Upload")
        }

        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onBack) {
            Text("Back")
        }
    }
}