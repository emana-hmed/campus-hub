package com.example.campushub.ui.navigation
import com.example.campushub.ui.grades.MyGradesScreen
import com.example.campushub.ui.admin.AdminDashboardScreen
import com.example.campushub.ui.timetable.TimetableScreen
import com.example.campushub.ui.events.EventsScreen
import com.example.campushub.ui.events.EventDetailsScreen
import com.example.campushub.ui.announcements.AnnouncementsScreen
import com.example.campushub.ui.announcements.AnnouncementDetailsScreen
import com.example.campushub.ui.announcements.CreateEditAnnouncementScreen
import androidx.compose.runtime.collectAsState
import com.example.campushub.ui.courses.CoursesScreen
import com.example.campushub.ui.courses.CourseDetailsScreen
import com.example.campushub.ui.courses.UploadMaterialScreen
import com.example.campushub.ui.profile.ProfileScreen
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.campushub.data.prefs.TokenStore
import com.example.campushub.data.remote.LoginRequest
import com.example.campushub.data.remote.RetrofitClient
import com.example.campushub.ui.auth.RegisterScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
}

@Composable
fun NavGraph(tokenStore: TokenStore) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            LaunchedEffect(Unit) {
                delay(1000)
                val token = tokenStore.token.first()
                val next = if (token.isNullOrEmpty()) Routes.LOGIN else Routes.HOME
                navController.navigate(next) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
            PlaceholderScreen("Campus Hub")
        }

        composable(Routes.LOGIN) {
            val scope = rememberCoroutineScope()
            var email by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var errorMsg by remember { mutableStateOf<String?>(null) }
            var loading by remember { mutableStateOf(false) }

            fun quickLogin(email: String, password: String) {
                loading = true
                errorMsg = null
                scope.launch {
                    try {
                        val res = RetrofitClient.api(tokenStore)
                            .login(LoginRequest(email, password))
                        val body = res.body()
                        if (res.isSuccessful && body?.success == true && body.data != null) {
                            tokenStore.save(
                                token = body.data.token,
                                role = body.data.role,
                                name = body.data.name
                            )
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        } else {
                            errorMsg = body?.message ?: "فشل تسجيل الدخول (${res.code()})"
                        }
                    } catch (e: Exception) {
                        errorMsg = e.localizedMessage ?: "Connection error"
                    } finally {
                        loading = false
                    }
                }
            }

            fun realLogin() {
                loading = true
                errorMsg = null
                scope.launch {
                    try {
                        val res = RetrofitClient.api(tokenStore)
                            .login(LoginRequest(email.trim(), password))
                        val body = res.body()
                        if (res.isSuccessful && body?.success == true && body.data != null) {
                            tokenStore.save(
                                token = body.data.token,
                                role = body.data.role,
                                name = body.
                                data.name
                            )
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        } else {
                            errorMsg = body?.message ?: "فشل تسجيل الدخول (${res.code()})"
                        }
                    } catch (e: Exception) {
                        errorMsg = e.localizedMessage ?: "تعذر الاتصال بالسيرفر"
                    } finally {
                        loading = false
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                Button(
                    onClick = { realLogin() },
                    enabled = !loading
                ) {
                    Text(if (loading) "Logging in..." else "Login")
                }
                errorMsg?.let { msg ->
                    Text(text = msg, color = MaterialTheme.colorScheme.error)
                }
                Button(onClick = { quickLogin("test2@campus.com", "123456") }) { Text("Login as student") }
                Button(onClick = { quickLogin("admin1@campus.com", "123456") }) { Text("Login as admin") }
                //Button(onClick = { fakeLogin("student") }) { Text("Login as student") }
               // Button(onClick = { fakeLogin("admin") }) { Text("Login as admin") }
                Button(onClick = { navController.navigate(Routes.REGISTER) }) { Text("Register") }
            }
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                tokenStore = tokenStore,
                onRegisterSuccess = { navController.navigate(Routes.LOGIN) },
                onBackToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            val scope = rememberCoroutineScope()
            HomeScreen(
                tokenStore = tokenStore,
                onLogout = {
                    scope.launch {
                        tokenStore.clear()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun HomeScreen(tokenStore: TokenStore, onLogout: () -> Unit) {
    val tabNav = rememberNavController()
    val role by tokenStore.role.collectAsState(initial = null)
    val tabs = buildList {
        add(Tab("announcements", "Announcements", Icons.Default.Campaign))
        add(Tab("timetable", "Timetable", Icons.Default.Schedule))
        add(Tab("courses", "Courses", Icons.Default.School))
        add(Tab("events", "Events", Icons.Default.Event))
        add(Tab("profile", "Profile", Icons.Default.Person))
        if (role == "admin") add(Tab("admin", "Admin", Icons.Default.AdminPanelSettings))
    }

    val backStackEntry by tabNav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            tabNav.navigate(tab.route) {
                                popUpTo(tabNav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = tabNav,
            startDestination = "announcements",
            modifier = Modifier.padding(padding)
        ) {
            composable("announcements") {
                AnnouncementsScreen(
                    tokenStore = tokenStore,
                    onOpenDetails = { id -> tabNav.navigate("announcement/$id") },
                    onCreate = { tabNav.navigate("announcement/create") }
                )
            }
            composable("announcement/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")?.toIntOrNull() ?: 0
                AnnouncementDetailsScreen(tokenStore, id, onBack = { tabNav.popBackStack() })
            }
            composable("announcement/create") {
                CreateEditAnnouncementScreen(
                    tokenStore = tokenStore,
                    onSuccess = { tabNav.popBackStack() },
                    onBack = { tabNav.popBackStack() }
                )
            }
            composable("timetable") { TimetableScreen(tokenStore = tokenStore) }
            composable("courses") {
                CoursesScreen(
                    tokenStore = tokenStore,
                    onOpenCourse = { courseId ->
                        tabNav.navigate("course/$courseId")
                    }
                )
            }
            composable("course/{courseId}") { backStackEntry ->
                val courseId = backStackEntry.arguments?.getString("courseId")?.toIntOrNull() ?: 0
                val role by tokenStore.role.collectAsState(initial = null)
                CourseDetailsScreen(
                    tokenStore = tokenStore,
                    courseId = courseId,
                    onBack = { tabNav.popBackStack() },
                    onUploadClick = { tabNav.navigate("upload/$courseId") }
                )
            }
            composable("upload/{courseId}") { backStackEntry ->
                val courseId = backStackEntry.arguments?.getString("courseId")?.toIntOrNull() ?: 0
                UploadMaterialScreen(
                    tokenStore = tokenStore,
                    courseId = courseId,
                    onSuccess = { tabNav.popBackStack() },
                    onBack = { tabNav.popBackStack() }
                )
            }
            composable("events") {
                EventsScreen(tokenStore = tokenStore, onOpenEvent = { id -> tabNav.navigate("event/$id") })
            }
            composable("event/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")?.toIntOrNull() ?: 0
                EventDetailsScreen(tokenStore, id, onBack = { tabNav.popBackStack() })
            }
            composable("profile") {
                ProfileScreen(
                    tokenStore = tokenStore,
                    onLogout = onLogout
                )
            }
            composable("admin") { AdminDashboardScreen(tokenStore = tokenStore) }
            composable("mygrades") { MyGradesScreen(tokenStore = tokenStore) }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(title)
    }
}
