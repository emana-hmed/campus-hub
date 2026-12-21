package com.example.campushub.ui.courses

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
import com.example.campushub.data.remote.CourseDto
import com.example.campushub.data.remote.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun CoursesScreen(
    tokenStore: TokenStore,
    onOpenCourse: (Int) -> Unit
) {
    var tab by remember { mutableStateOf(0) } // 0 = My Courses, 1 = All Courses
    var myCourses by remember { mutableStateOf<List<CourseDto>>(emptyList()) }
    var allCourses by remember { mutableStateOf<List<CourseDto>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun loadMy() {
        loading = true
        errorMsg = null
        scope.launch {
            try {
                val res = RetrofitClient.api(tokenStore).getMyCourses()
                val body = res.body()
                if (res.isSuccessful && body?.success == true) {
                    myCourses = body.data ?: emptyList()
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

    fun loadAll() {
        loading = true
        errorMsg = null
        scope.launch {
            try {
                val res = RetrofitClient.api(tokenStore).getCourses(if (search.isBlank()) null else search.trim())
                val body = res.body()
                if (res.isSuccessful && body?.success == true) {
                    allCourses = body.data ?: emptyList()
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

    LaunchedEffect(tab) {
        if (tab == 0) loadMy() else loadAll()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Courses", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { tab = 0 },
                enabled = tab != 0
            ) { Text("My Courses") }
            Button(
                onClick = { tab = 1 },
                enabled = tab != 1
            ) { Text("All Courses") }
        }

        if (tab == 1) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search by title or code") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { loadAll() }, enabled = !loading) {
                Text(if (loading) "Searching..." else "Search")
            }
        }

        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(12.dp))

        val list = if (tab == 0) myCourses else allCourses

        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (list.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No courses found")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list, key = { it.id }) { course ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenCourse(course.id) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(course.title, style = MaterialTheme.typography.titleMedium)
                            Text("Code: ${course.code}")
                            course.faculty?.let { Text("Faculty: $it") }
                        }
                    }
                }
            }
        }
    }
}