package com.example.a208596_pt_izwan_lab2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.runtime.collectAsState
import androidx.compose.animation.animateContentSize
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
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
import com.example.a208596_pt_izwan_lab2.ui.theme.LabTheme
import android.app.Activity
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.ui.platform.LocalContext
import com.google.zxing.integration.android.IntentIntegrator
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

// 🔥 VIEWMODEL
class MainViewModel(
    private val repository: HealthRepository
) : ViewModel() {

    val items: StateFlow<List<HealthRecord>> =
        repository.allRecords
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun addItem(symptom: String) {

        if (symptom.isNotEmpty()) {

            viewModelScope.launch {

                repository.insert(
                    HealthRecord(
                        symptom = symptom
                    )
                )
            }
        }
    }
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LabTheme {
                AppNavigation()
            }
        }
    }
}

// 🔥 NAVIGATION
@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val context = LocalContext.current

    val database = remember {
        HealthDatabase.getDatabase(context)
    }

    val repository = remember {
        HealthRepository(database.healthDao())
    }

    val viewModel = remember {
        MainViewModel(repository)
    }

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        composable("home") {
            MainScreen(navController)
        }

        composable("detail") {
            DetailScreen(navController)
        }

        composable("appointment") {
            AppointmentScreen(navController)
        }

        composable("tracker") {
            InputScreen(navController, viewModel)
        }

        composable("facilities") {
            HealthFacilityScreen(navController)
        }

        composable("screening") {
            SimpleScreen("Health Screening Page", navController)
        }

        composable("dependents") {
            SimpleScreen("Dependents Page", navController)
        }

        composable("mydar") {
            SimpleScreen("MyDaR Page", navController)
        }

        composable("records") {
            DisplayScreen(navController, viewModel)
        }

        composable("notifications") {
            SimpleScreen("Notifications Page", navController)
        }

        composable("settings") {
            SettingsScreen(navController)
        }

        composable("ncd") {
            NcdScreen(navController)
        }

        composable("bmi") {
            BmiScreen(navController)
        }

        composable("tips") {
            HealthTipsScreen(navController)
        }
    }
}

// 🔵 MAIN SCREEN
@Composable
fun MainScreen(navController: NavController) {

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        bottomBar = {
            BottomNav(navController)
        }
    ) { padding ->

        Box {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
            ) {

                // 🔥 HEADER
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary
                                )
                            )
                        )
                ) {

                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            "STAY HEALTHY",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        ImageSlider()
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 🔥 GRID MENU
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.padding(16.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        GridMenu(navController)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 🔥 QUICK ACTION
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {

                    Text(
                        "Quick Action",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }

                ExpandableCard(navController)

                Spacer(modifier = Modifier.height(16.dp))

                QuickHealthCard()

                Spacer(modifier = Modifier.height(100.dp))
            }

            // 🔥 FLOATING BUTTON
            FloatingActionButton(
                onClick = {
                    coroutineScope.launch {
                        scrollState.animateScrollTo(0)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {

                Icon(Icons.Default.KeyboardArrowUp, null)
            }
        }
    }
}

// 🔥 EXPANDABLE CARD
@Composable
fun ExpandableCard(navController: NavController) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable {
                expanded = !expanded
            }
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                "1 Person, 1 Record",
                fontWeight = FontWeight.Bold
            )

            if (expanded) {

                Spacer(modifier = Modifier.height(8.dp))

                Text("• No repeated tests")
                Text("• Faster treatment")
                Text("• Better data sharing")

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        navController.navigate("detail")
                    }
                ) {

                    Text("Read More")
                }
            }
        }
    }
}

// 🔥 QUICK HEALTH CARD
@Composable
fun QuickHealthCard() {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9)
        ),
        shape = RoundedCornerShape(20.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                "Daily Health Reminder",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("• Drink enough water")
            Text("• Exercise regularly")
            Text("• Eat healthy food")
            Text("• Sleep at least 8 hours")
        }
    }
}

// 🔥 IMAGE SLIDER
@Composable
fun ImageSlider() {

    val images = listOf(
        android.R.drawable.ic_menu_camera,
        android.R.drawable.ic_menu_gallery,
        android.R.drawable.ic_menu_compass
    )

    var index by remember {
        mutableStateOf(0)
    }

    LaunchedEffect(Unit) {

        while (true) {

            delay(3000)

            index = (index + 1) % images.size
        }
    }

    Image(
        painter = painterResource(images[index]),
        contentDescription = null,
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
    )
}

// 🔘 GRID MENU
@Composable
fun GridMenu(navController: NavController) {

    Column {

        Row(
            Modifier.fillMaxWidth(),
            Arrangement.SpaceAround
        ) {

            GridItem("Appointments", Icons.Default.DateRange) {
                navController.navigate("appointment")
            }

            GridItem("Tracker", Icons.Default.Info) {
                navController.navigate("tracker")
            }

            GridItem("Facilities", Icons.Default.Place) {
                navController.navigate("facilities")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth(),
            Arrangement.SpaceAround
        ) {

            GridItem("Screening", Icons.AutoMirrored.Filled.List) {
                navController.navigate("screening")
            }

            GridItem("Dependents", Icons.Default.Person) {
                navController.navigate("dependents")
            }

            GridItem("MyDaR", Icons.Default.Info) {
                navController.navigate("mydar")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth(),
            Arrangement.SpaceAround
        ) {

            GridItem("NCD Info", Icons.Default.Favorite) {
                navController.navigate("ncd")
            }

            GridItem("BMI", Icons.Default.FavoriteBorder) {
                navController.navigate("bmi")
            }

            GridItem("Health Tips", Icons.Default.Star) {
                navController.navigate("tips")
            }
        }
    }
}

// 🔘 GRID ITEM
@Composable
fun GridItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary)
                .clickable {
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {

            Icon(
                icon,
                null,
                tint = Color.White
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            title,
            fontSize = 12.sp
        )
    }
}

// 🔽 BOTTOM NAVIGATION
@Composable
fun BottomNav(navController: NavController) {

    NavigationBar {

        NavigationBarItem(
            selected = false,
            onClick = {
                navController.navigate("home")
            },
            icon = {
                Icon(Icons.Default.Home, null)
            },
            label = {
                Text("Home")
            }
        )

        NavigationBarItem(
            selected = false,
            onClick = {
                navController.navigate("records")
            },
            icon = {
                Icon(Icons.AutoMirrored.Filled.List, null)
            },
            label = {
                Text("Records")
            }
        )

        NavigationBarItem(
            selected = false,
            onClick = {
                navController.navigate("notifications")
            },
            icon = {
                Icon(Icons.Default.Notifications, null)
            },
            label = {
                Text("Notifications")
            }
        )

        NavigationBarItem(
            selected = false,
            onClick = {
                navController.navigate("settings")
            },
            icon = {
                Icon(Icons.Default.Settings, null)
            },
            label = {
                Text("Settings")
            }
        )
    }
}

// 🔄 SIMPLE SCREEN
@Composable
fun SimpleScreen(
    title: String,
    navController: NavController
) {

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            null,
            modifier = Modifier.clickable {
                navController.popBackStack()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            title,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// 🔥 INPUT SCREEN
@Composable
fun InputScreen(
    navController: NavController,
    viewModel: MainViewModel
) {

    var text by remember {
        mutableStateOf("")
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            modifier = Modifier.clickable {
                navController.popBackStack()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Enter your health symptom",
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = text,
            onValueChange = {
                text = it
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {

                viewModel.addItem(text)

                text = ""

                navController.navigate("records")
            }
        ) {

            Text("Save Record")
        }
    }
}

// 🔥 DISPLAY SCREEN
@Composable
fun DisplayScreen(
    navController: NavController,
    viewModel: MainViewModel
) {

    val items by viewModel.items.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            modifier = Modifier.clickable {
                navController.popBackStack()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Your Health Records",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (items.isEmpty()) {

            Text("No records yet")

        } else {

            items.forEach {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {

                    Text(
                        text = it.symptom,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

// 🔵 DETAIL SCREEN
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
                .clickable {
                    navController.popBackStack()
                }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "1 Person, 1 Record",
            modifier = Modifier.padding(horizontal = 16.dp),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "Digital healthcare records help improve healthcare efficiency and make treatment faster and safer.",
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

// 🔥 NCD SCREEN
@Composable
fun NcdScreen(navController: NavController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            modifier = Modifier.clickable {
                navController.popBackStack()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Non-Communicable Diseases",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        DiseaseCard("Diabetes", "A disease that affects blood sugar.")
        DiseaseCard("Hypertension", "High blood pressure disease.")
        DiseaseCard("Asthma", "Disease affecting breathing.")
        DiseaseCard("Heart Disease", "Disease related to the heart.")
    }
}

// 🔥 DISEASE CARD
@Composable
fun DiseaseCard(
    title: String,
    description: String
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                title,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(description)
        }
    }
}

// 🔥 BMI SCREEN
@Composable
fun BmiScreen(navController: NavController) {

    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            modifier = Modifier.clickable {
                navController.popBackStack()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "BMI Calculator",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = weight,
            onValueChange = { weight = it },
            label = { Text("Weight (kg)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = height,
            onValueChange = { height = it },
            label = { Text("Height (m)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {

                val w = weight.toDoubleOrNull()
                val h = height.toDoubleOrNull()

                if (w != null && h != null && h > 0) {

                    val bmi = w / (h * h)

                    result = "Your BMI is %.2f".format(bmi)

                } else {

                    result = "Please enter valid values"
                }
            }
        ) {
            Text("Calculate BMI")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            result,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// 🔥 HEALTH TIPS SCREEN
@Composable
fun HealthTipsScreen(navController: NavController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            modifier = Modifier.clickable {
                navController.popBackStack()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Health Tips",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        DiseaseCard("Healthy Eating", "Eat vegetables and fruits daily.")
        DiseaseCard("Exercise", "Exercise at least 30 minutes daily.")
        DiseaseCard("Sleep", "Sleep at least 8 hours.")
        DiseaseCard("Hydration", "Drink enough water every day.")
    }
}

// 🔥 SETTINGS SCREEN
@Composable
fun SettingsScreen(navController: NavController) {

    Scaffold(

        bottomBar = {
            BottomNav(navController)
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF4F5FB))
                .verticalScroll(rememberScrollState())
        ) {

            // TOP BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEDECF7))
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.clickable {

                        navController.navigate("home")
                    }
                )

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    "Settings",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // LOGIN CREDENTIALS
            SectionTitle(
                title = "Login Credentials",
                subtitle = "This section manages your login credentials and options to access MySejahtera"
            )

            SettingsCard {

                SettingsItem(
                    title = "Phone Number",
                    value = "601111003752"
                )

                HorizontalDivider()

                SettingsItem(
                    title = "Email",
                    value = "dragoniclord632@gmail.com"
                )

                HorizontalDivider()

                SettingsItem(
                    title = "Change Password",
                    value = "Change",
                    valueColor = Color(0xFF1E88E5)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // APP PREFERENCES
            SectionTitle(
                title = "App Preferences",
                subtitle = "This section manages your app preferences"
            )

            SettingsCard {

                SettingsItemArrow(
                    title = "Language",
                    value = "English"
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // PERMISSION SETTINGS
            SectionTitle(
                title = "Permission Settings",
                subtitle = "This section manages the app permission settings"
            )

            SettingsCard {

                SettingsItemArrow(
                    title = "Location Sharing",
                    value = "Enabled"
                )

                HorizontalDivider()

                SettingsItemArrow(
                    title = "Phone Camera",
                    value = "Enabled"
                )

                HorizontalDivider()

                SettingsItemArrow(
                    title = "Notifications",
                    value = "Disabled"
                )

                HorizontalDivider()

                SettingsItemArrow(
                    title = "Phone Storage",
                    value = "Disabled"
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // HELPDESK
            SectionTitle(
                title = "MySejahtera Helpdesk",
                subtitle = "Need help? Visit our knowledge base or submit a ticket"
            )

            SettingsCard {

                HelpItem("Knowledge base")

                HorizontalDivider()

                HelpItem("Submit a ticket")

                HorizontalDivider()

                HelpItem("Privacy Policy")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // EXTRA BOX
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFDDE1EC)
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        "Looking for something else?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "View my profile",
                        color = Color(0xFF1E88E5),
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        "View my health cards",
                        color = Color(0xFF1E88E5),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // LOGOUT BUTTON
            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(55.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E88E5)
                )
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        "Log Out",
                        fontSize = 18.sp,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
@Composable
fun SectionTitle(
    title: String,
    subtitle: String
) {

    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {

        Text(
            title,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            subtitle,
            color = Color.Gray,
            fontSize = 16.sp
        )
    }
}

@Composable
fun SettingsCard(
    content: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

@Composable
fun SettingsItem(
    title: String,
    value: String,
    valueColor: Color = Color.Black
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {

        Text(
            title,
            color = Color.Gray,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            value,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = valueColor
        )
    }
}

@Composable
fun SettingsItemArrow(
    title: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column {

            Text(
                title,
                color = Color.Gray,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                value,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null
        )
    }
}

@Composable
fun HelpItem(text: String) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null
        )
    }
}
// 🔥 APPOINTMENT SCREEN
@Composable
fun AppointmentScreen(navController: NavController) {

    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4FA))
            .verticalScroll(rememberScrollState())
    ) {

        // TOP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier.clickable {
                    navController.popBackStack()
                }
            )

            Text(
                "Appointments",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Help",
                color = Color.Black,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // TITLE
        Text(
            text = "Book an appointment for:",
            modifier = Modifier.padding(horizontal = 20.dp),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // USER CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color.LightGray, CircleShape),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        "WA",
                        color = Color(0xFF1E88E5),
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        "WAN AMINURASYID BIN WAN ABDUL BASHIR",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Text(
                        "(you)",
                        color = Color.Gray
                    )
                }

                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // WALK IN
        Text(
            text = "Scan for Walk-in",
            modifier = Modifier.padding(horizontal = 20.dp),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "(Walking-in without appointment)",
            modifier = Modifier.padding(horizontal = 20.dp),
            color = Color.DarkGray,
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // CHECK IN BUTTON
        Button(
            onClick = {

                val integrator = IntentIntegrator(context as Activity)

                integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE)
                integrator.setPrompt("Scan a code")
                integrator.setBeepEnabled(true)
                integrator.setOrientationLocked(true)
                integrator.initiateScan()
            },            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(55.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1E88E5)
            )
        ) {

            Text(
                "Check-in",
                fontSize = 20.sp,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // WARNING CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFFC107)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {

            Text(
                text = "IMPORTANT: For emergency case (shortness of breath, chest pain, accident, trauma, swelling on face, etc) should immediately seek treatment without booking an appointment.",
                modifier = Modifier.padding(16.dp),
                color = Color.Black,
                fontSize = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        // APPOINTMENT TITLE
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                "Appointments",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "History",
                color = Color(0xFF1E88E5),
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // EMPTY APPOINTMENT CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color.LightGray),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = Color.Gray
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "No appointments yet. To book an appointment, tap on user name above",
                    fontSize = 18.sp,
                    color = Color.DarkGray
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}
@Composable
fun HealthFacilityScreen(navController: NavController) {

    var searchText by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F5FB))
            .verticalScroll(rememberScrollState())
    ) {

        // TOP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier.clickable {
                    navController.popBackStack()
                }
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = "Health Facility",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // SEARCH CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                // SEARCH BAR
                OutlinedTextField(
                    value = searchText,
                    onValueChange = {
                        searchText = it
                    },
                    placeholder = {
                        Text("Enter facility name, district or state")
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // SEARCH BUTTON
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E88E5)
                    )
                ) {

                    Text(
                        "Search",
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // CATEGORY BUTTONS
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {

                    FacilityChip("NGO")

                    Spacer(modifier = Modifier.width(10.dp))

                    FacilityChip("Dialysis")

                    Spacer(modifier = Modifier.width(10.dp))

                    FacilityChip("Government Clinic")

                    Spacer(modifier = Modifier.width(10.dp))

                    FacilityChip("Blood Donation")
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // EMPTY TEXT
        Text(
            text = "No health facility available",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            fontSize = 20.sp
        )
    }
}

@Composable
fun FacilityChip(text: String) {

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(Color(0xFFE5E7EB))
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {

        Text(
            text = text,
            fontSize = 16.sp
        )
    }
}