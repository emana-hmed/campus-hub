package com.example.campushub.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.RetrofitClient
import com.example.campushub.data.remote.UpdateProfileRequest
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    tokenStore: TokenStore,
    onLogout: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var successMsg by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        loading = true
        try {
            val res = RetrofitClient.api(tokenStore).getMe()
            val body = res.body()
            if (res.isSuccessful && body?.success == true && body.data != null) {
                fullName = body.data.full_name
                email = body.data.email
                faculty = body.data.faculty ?: ""
                phone = body.data.phone ?: ""
                role = body.data.role
            } else {
                errorMsg = body?.message ?: "Failed to load profile (${res.code()})"
            }
        } catch (e: Exception) {
            errorMsg = e.localizedMessage ?: "Connection error"
        } finally {
            loading = false
        }
    }

    fun saveProfile() {
        loading = true
        errorMsg = null
        successMsg = null
        scope.launch {
            try {
                val res = RetrofitClient.api(tokenStore).updateMe(
                    UpdateProfileRequest(
                        full_name = fullName.trim(),
                        phone = phone.trim(),
                        faculty = faculty.trim()
                    )
                )
                val body = res.body()
                if (res.isSuccessful && body?.success == true) {
                    successMsg = "Profile updated!"
                    editing = false
                } else {
                    errorMsg = body?.message ?: "Update failed (${res.code()})"
                }
            } catch (e: Exception) {
                errorMsg = e.localizedMessage ?: "Connection error"
            } finally {
                loading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Profile", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (editing) {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = faculty,
                onValueChange = { faculty = it },
                label = { Text("Faculty") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { saveProfile() }, enabled = !loading) {
                    Text(if (loading) "Saving..." else "Save")
                }
                OutlinedButton(onClick = { editing = false }) {
                    Text("Cancel")
                }
            }
        } else {
            Text("Name: $fullName")
            Text("Email: $email")
            Text("Role: $role")
            Text("Faculty: $faculty")
            Text("Phone: $phone")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { editing = true }) {
                Text("Edit Profile")
            }
        }

        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorMsg!!, color = MaterialTheme.colorScheme.error)
        }
        if (successMsg != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = successMsg!!, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onLogout) {
            Text("Logout")
        }
    }
}