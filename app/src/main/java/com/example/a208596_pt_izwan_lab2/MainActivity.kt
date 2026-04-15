package com.example.a208596_pt_izwan_lab2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import androidx.navigation.compose.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppNavigation()
        }
    }
}

// 🔥 NAVIGATION
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController, startDestination = "home") {

        composable("home") { MainScreen(navController) }
        composable("detail") { DetailScreen(navController) }

        // ✅ ADD ALL SCREENS
        composable("appointment") { SimpleScreen("Appointment Page", navController) }
        composable("tracker") { SimpleScreen("Disease Tracker Page", navController) }
        composable("facilities") { SimpleScreen("Health Facilities Page", navController) }
        composable("screening") { SimpleScreen("Health Screening Page", navController) }
        composable("dependents") { SimpleScreen("Dependents Page", navController) }
        composable("mydar") { SimpleScreen("MyDar Page", navController) }

        // bottom nav
        composable("records") { SimpleScreen("Records Page", navController) }
        composable("notifications") { SimpleScreen("Notifications Page", navController) }
        composable("settings") { SimpleScreen("Settings Page", navController) }
    }
}

// 🔵 MAIN SCREEN
@Composable
fun MainScreen(navController: NavController) {

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        bottomBar = { BottomNav(navController) } // ✅ PASS navController
    ) { padding ->

        Box {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
            ) {

                // HEADER
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF7B1FA2), Color(0xFF64B5F6))
                            )
                        )
                ) {

                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text("WELCOME", color = Color.White, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        ImageSlider()
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // GRID CARD
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        GridMenu(navController)

                        Divider(modifier = Modifier.padding(vertical = 10.dp))

                        Text(
                            "See All",
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            color = Color(0xFF1E88E5)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                InfoCard(navController)

                Spacer(modifier = Modifier.height(100.dp))
            }

            // 🔝 SCROLL TO TOP
            FloatingActionButton(
                onClick = {
                    coroutineScope.launch {
                        scrollState.animateScrollTo(0)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .size(48.dp),
                containerColor = Color.Black
            ) {
                Icon(Icons.Default.KeyboardArrowUp, null, tint = Color.White)
            }
        }
    }
}

// 🔥 AUTO SLIDER (UNCHANGED)
@Composable
fun ImageSlider() {

    val images = listOf(
        android.R.drawable.ic_menu_camera,
        android.R.drawable.ic_menu_gallery,
        android.R.drawable.ic_menu_compass
    )

    var currentPage by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            currentPage = (currentPage + 1) % images.size
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Image(
            painter = painterResource(images[currentPage]),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row {
            images.forEachIndexed { index, _ ->
                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(if (index == currentPage) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (index == currentPage) Color.White
                            else Color.LightGray
                        )
                )
            }
        }
    }
}

// 🔘 GRID MENU (✅ ALL BUTTONS NOW WORK)
@Composable
fun GridMenu(navController: NavController) {

    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            GridItem("Appointments", Icons.Default.DateRange) {
                navController.navigate("appointment")
            }
            GridItem("Disease Tracker", Icons.Default.Info) {
                navController.navigate("tracker")
            }
            GridItem("Health Facilities", Icons.Default.Place) {
                navController.navigate("facilities")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            GridItem("Health Screenings", Icons.Default.List) {
                navController.navigate("screening")
            }
            GridItem("Dependents", Icons.Default.Person) {
                navController.navigate("dependents")
            }
            GridItem("MyDar", Icons.Default.Info) {
                navController.navigate("mydar")
            }
        }
    }
}

// 🔘 GRID ITEM (UNCHANGED)
@Composable
fun GridItem(title: String, icon: ImageVector, onClick: () -> Unit) {

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .background(Color(0xFFE3F2FD))
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color.Blue)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(title, fontSize = 12.sp)
    }
}

// 🔵 INFO CARD (UNCHANGED)
@Composable
fun InfoCard(navController: NavController) {

    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { navController.navigate("detail") }
    ) {

        Column(modifier = Modifier.padding(16.dp)) {
            Text("1 Person, 1 Record", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Tap to learn more...")
        }
    }
}

// 🔽 BOTTOM NAV (✅ NOW WORKING)
@Composable
fun BottomNav(navController: NavController) {

    NavigationBar {

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate("home") },
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Home") }
        )

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate("records") },
            icon = { Icon(Icons.Default.List, null) },
            label = { Text("Records") }
        )

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate("notifications") },
            icon = { Icon(Icons.Default.Notifications, null) },
            label = { Text("Notifications") }
        )

        NavigationBarItem(
            selected = false,
            onClick = { navController.navigate("settings") },
            icon = { Icon(Icons.Default.Settings, null) },
            label = { Text("Settings") }
        )
    }
}

// 🔄 SIMPLE SCREEN (UNCHANGED)
@Composable
fun SimpleScreen(title: String, navController: NavController) {

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            modifier = Modifier.clickable { navController.popBackStack() }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

// 🔵 DETAIL SCREEN (UNCHANGED)
@Composable
fun DetailScreen(navController: NavController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            modifier = Modifier
                .padding(16.dp)
                .clickable { navController.popBackStack() }
        )

        Text(
            "Detail Page",
            modifier = Modifier.padding(16.dp),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}