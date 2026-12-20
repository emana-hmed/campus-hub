package com.example.campushub.ui.navigation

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

            // TEMPORARY: fake logins to test the role-based tabs.
            fun fakeLogin(role: String) {
                scope.launch {
                    tokenStore.save("fake-token", role, "Test $role")
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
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
                                name = body.data.name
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
                Button(onClick = { fakeLogin("student") }) { Text("Login as student") }
                Button(onClick = { fakeLogin("admin") }) { Text("Login as admin") }
                Button(onClick = { navController.navigate(Routes.REGISTER) }) { Text("Register") }
            }
        }

        composable(Routes.REGISTER) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Register (placeholder)")
                Button(onClick = { navController.popBackStack() }) { Text("Back to login") }
            }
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
            composable("announcements") { PlaceholderScreen("Announcements") }
            composable("timetable") { PlaceholderScreen("Timetable") }
            composable("courses") { PlaceholderScreen("Courses") }
            composable("events") { PlaceholderScreen("Events") }
            composable("profile") {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Profile (role: ${role ?: "-"})")
                    Button(onClick = onLogout) { Text("Logout") }
                }
            }
            composable("admin") { PlaceholderScreen("Admin") }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(title)
    }
}