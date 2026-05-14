package com.example.shalenammapride

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.items // <--- ADD THIS
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items // <--- THIS WAS MISSING
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.*
import java.text.SimpleDateFormat
import java.util.*

val DarkBlueHeader = Color(0xFF1E3A5F)
val OrangeAccent = Color(0xFFFF7A00)
val BeigeAccent = Color(0xFFFFE0B2)
val BackgroundGray = Color(0xFFF7F9FC)
val TealAccent = Color(0xFFC8E6C9)
val FEF9E7 = Color(0xFFFEF9E7)

data class FacilityItem(val title: String, val desc: String, val imageRes: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val authViewModel: AuthViewModel = viewModel()
            var isKannada by remember { mutableStateOf(false) }

            MaterialTheme {
                AppNavigation(authViewModel, isKannada, onLanguageToggle = { isKannada = it })
            }
        }
    }
}

@Composable
fun AppNavigation(authViewModel: AuthViewModel, isKannada: Boolean, onLanguageToggle: (Boolean) -> Unit) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute !in listOf("login", "otp_verify", "admin", "admin_update_meal", "admin_add_star", "admin_feedback")

    Scaffold(
        bottomBar = { if (showBottomBar) BottomNavBar(navController, isKannada) }
    ) { padding ->
        NavHost(navController, startDestination = "login", Modifier.padding(padding)) {
            composable("login") { LoginScreen(navController, authViewModel, isKannada, onLanguageToggle) }
            composable("otp_verify") { OtpVerifyScreen(navController, authViewModel, isKannada, onLanguageToggle) }
            composable("home") { HomeScreen(navController, isKannada, onLanguageToggle) }
            composable("meal") { DailyMealScreen(navController, isKannada, onLanguageToggle) }
            composable("facilities") { FacilitiesScreen(navController, isKannada, onLanguageToggle) }
            composable("stars") { StudentStarsScreen(navController, isKannada, onLanguageToggle) }
            composable("feedback") { FeedbackScreen(navController, isKannada, onLanguageToggle) }
            composable("admin") { AdminDashboardScreen(navController, isKannada) }
            composable("admin_update_meal") { AdminUpdateMealScreen(navController, isKannada) }
            composable("admin_add_star") { AdminAddStarScreen(navController, isKannada) }
            composable("admin_feedback") { AdminFeedbackInboxScreen(navController, isKannada) }
        }
    }
}

@Composable
fun TopSection(navController: NavController, isKannada: Boolean, onLanguageToggle: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(Color(0xFF4285F4), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Text("S", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Shale", color = DarkBlueHeader, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Namma Pride", color = OrangeAccent, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        }
        Surface(color = BeigeAccent.copy(alpha = 0.3f), shape = RoundedCornerShape(8.dp), modifier = Modifier.clickable { onLanguageToggle(!isKannada) }) {
            Text(if (isKannada) "English" else "ಕನ್ನಡ", color = OrangeAccent, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun BottomNavBar(navController: NavController, isKannada: Boolean) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(containerColor = Color.White, modifier = Modifier.height(72.dp)) {
        val items = listOf(
            Triple("home", Icons.Default.Home, if (isKannada) "ಮನೆ" else "HOME"),
            Triple("meal", Icons.Default.Restaurant, if (isKannada) "ಊಟ" else "MEAL"),
            Triple("facilities", Icons.Default.Domain, if (isKannada) "ಸೌಲಭ್ಯ" else "FACILITIES"),
            Triple("stars", Icons.Default.Star, if (isKannada) "ತಾರೆಗಳು" else "STARS"),
            Triple("feedback", Icons.Default.Email, if (isKannada) "ಅಭಿಪ್ರಾಯ" else "FEEDBACK")
        )
        items.forEach { (route, icon, label) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = {
                    navController.navigate(route) {
                        popUpTo("home") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(icon, null) },
                label = { Text(label, fontSize = 8.sp, fontWeight = FontWeight.Bold) }
            )
        }
    }
}

@Composable
fun HomeScreen(navController: NavController, isKannada: Boolean, onLanguageToggle: (Boolean) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(BackgroundGray)) {
        item { TopSection(navController, isKannada, onLanguageToggle) }
        item {
            Surface(modifier = Modifier.padding(16.dp).fillMaxWidth(), color = Color.White, shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(24.dp)) {
                    Text(if (isKannada) "ನಮಸ್ಕಾರ, ಪೋಷಕರೇ!" else "Namaskara, Parents!", color = DarkBlueHeader, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text(if (isKannada) "ಸರ್ಕಾರಿ ಶಾಲೆಗೆ ಸುಸ್ವಾಗತ" else "Welcome to Government School", color = DarkBlueHeader.copy(alpha = 0.7f), modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
                    Row {
                        Tag(if (isKannada) "ಸರ್ಕಾರಿ ಶಾಲೆ" else "GOVT SCHOOL", DarkBlueHeader, Color(0xFFE8F0FE))
                        Tag(if (isKannada) "ರಾಮನಗರ" else "RAMANAGARA", OrangeAccent, BeigeAccent.copy(alpha = 0.3f))
                    }
                }
            }
        }
        item {
            Column(Modifier.padding(8.dp)) {
                Row {
                    FeatureCard(if (isKannada) "ದೈನಂದಿನ ಊಟ" else "Daily Meal", if (isKannada) "ಇಂದಿನ ಮೆನು" else "TODAY'S MENU", Icons.Default.Restaurant, Color(0xFFE8F0FE), Modifier.weight(1f)) { navController.navigate("meal") }
                    FeatureCard(if (isKannada) "ಸೌಲಭ್ಯಗಳು" else "Facilities", if (isKannada) "ಸುತ್ತಾಟ" else "EXPLORE CAMPUS", Icons.Default.School, Color(0xFFE8F0FE), Modifier.weight(1f)) { navController.navigate("facilities") }
                }
                Row {
                    FeatureCard(if (isKannada) "ಸಾಧಕರು" else "Student Stars", if (isKannada) "ವಿಜೇತರು" else "ACHIEVERS", Icons.Default.Star, FEF9E7, Modifier.weight(1f)) { navController.navigate("stars") }
                    FeatureCard(if (isKannada) "ಅಭಿಪ್ರಾಯ" else "Feedback", if (isKannada) "ಸಲಹೆಗಳು" else "SUGGESTIONS", Icons.Default.Chat, Color(0xFFFDF2E9), Modifier.weight(1f)) { navController.navigate("feedback") }
                }
            }
        }
    }
}

@Composable
fun DailyMealScreen(navController: NavController, isKannada: Boolean, onLanguageToggle: (Boolean) -> Unit) {
    var showTimetable by remember { mutableStateOf(false) }
    val weeklyOverrides = remember { mutableStateMapOf<String, Pair<String, String>>() }

    LaunchedEffect(Unit) {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        db.collection("weekly_updates").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                weeklyOverrides.clear()
                for (doc in snapshot.documents) {
                    val dayName = doc.id
                    val en = doc.getString("meal_en") ?: ""
                    val kn = doc.getString("meal_kn") ?: ""
                    weeklyOverrides[dayName] = Pair(en, kn)
                }
            }
        }
    }

    val calendar = Calendar.getInstance()
    val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
    val dayKeys = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val currentDayName = dayKeys[dayOfWeek - 1]
    val todayDateFormatted = SimpleDateFormat("EEEE, d MMM yyyy", Locale.ENGLISH).format(Date()).uppercase()

    val weekData = listOf(
        "Monday" to (if(isKannada) "ಅನ್ನ, ಸಾಂಬಾರು, ಮೊಟ್ಟೆ" else "Rice, Sambar, Egg"),
        "Tuesday" to (if(isKannada) "ಪುಳಿಯೋಗರೆ" else "Puliogare"),
        "Wednesday" to (if(isKannada) "ಅನ್ನ, ತರಕಾರಿ ಸಾಂಬಾರು" else "Rice, Veg Sambar"),
        "Thursday" to (if(isKannada) "ಅನ್ನ, ಸಾಂಬಾರು, ಹಾಲು" else "Rice, Sambar, Milk"),
        "Friday" to (if(isKannada) "ಬಿಸಿಬೇಳೆಬಾತ್" else "Bisibelebath"),
        "Saturday" to (if(isKannada) "ಉಪ್ಪಿಟ್ಟು, ಬಾಳೆಹಣ್ಣು" else "Upma, Banana"),
        "Sunday" to (if(isKannada) "ಶಾಲಾ ರಜೆ" else "School Holiday")
    )

    val todayOverride = weeklyOverrides[currentDayName]
    val todaysMenu = if (isKannada && !todayOverride?.second.isNullOrEmpty()) todayOverride?.second!!
    else if (!isKannada && !todayOverride?.first.isNullOrEmpty()) todayOverride?.first!!
    else weekData.find { it.first == currentDayName }?.second ?: ""

    LazyColumn(modifier = Modifier.fillMaxSize().background(BackgroundGray)) {
        item { TopSection(navController, isKannada, onLanguageToggle) }

        item {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(todayDateFormatted, color = Color(0xFF4285F4), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Tag(if (isKannada) "೧೨:೩೦ ಕ್ಕ್ಕೆ ನೀಡಲಾಗುತ್ತದೆ" else "SERVED @ 12:30 PM", DarkBlueHeader, TealAccent)
            }
        }

        item {
            Surface(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), color = Color.White, shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(20.dp)) {
                    Text(if (isKannada) "ಇಂದಿನ ಪೌಷ್ಟಿಕ ಆಹಾರ" else "Today's Nutritious Meal", color = DarkBlueHeader, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                    Spacer(Modifier.height(16.dp))
                    Surface(modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp))) {
                        Image(painter = painterResource(id = R.drawable.meal_today), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(text = if(isKannada) "ಇಂದಿನ ಮೆನು:" else "ON THE MENU TODAY:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Spacer(Modifier.height(8.dp))
                    todaysMenu.split(",").forEach { MealItemRow(it.trim()) }
                }
            }
        }

        item {
            Surface(modifier = Modifier.padding(16.dp).fillMaxWidth().clickable { showTimetable = !showTimetable }, color = DarkBlueHeader, shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if(isKannada) "ವಾರದ ಊಟದ ಪಟ್ಟಿ" else "Weekly Meal Timetable", color = Color.White, fontWeight = FontWeight.Bold)
                    Icon(if (showTimetable) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = Color.White)
                }
            }
        }

        if (showTimetable) {
            items(weekData) { data ->
                val dayName = data.first
                val isToday = dayName == currentDayName
                val override = weeklyOverrides[dayName]

                val displayMeal = if (isKannada && !override?.second.isNullOrEmpty()) override?.second!!
                else if (!isKannada && !override?.first.isNullOrEmpty()) override?.first!!
                else data.second

                Row(Modifier.background(if (isToday) Color(0xFFE8F0FE) else Color.Transparent).padding(horizontal = 32.dp, vertical = 12.dp).fillMaxWidth()) {
                    // Inline translation to avoid "Unresolved translateDay"
                    val label = if (isKannada) {
                        when(dayName) {
                            "Monday" -> "ಸೋಮವಾರ"
                            "Tuesday" -> "ಮಂಗಳವಾರ"
                            "Wednesday" -> "ಬುಧವಾರ"
                            "Thursday" -> "ಗುರುವಾರ"
                            "Friday" -> "ಶುಕ್ರವಾರ"
                            "Saturday" -> "ಶನಿವಾರ"
                            "Sunday" -> "ಭಾನುವಾರ"
                            else -> dayName
                        }
                    } else dayName

                    Text(text = label, modifier = Modifier.weight(1f), fontWeight = if(isToday) FontWeight.ExtraBold else FontWeight.Bold, color = if(isToday) Color(0xFF4285F4) else DarkBlueHeader)
                    Text(text = displayMeal, modifier = Modifier.weight(2f), textAlign = TextAlign.End, fontSize = 13.sp, color = if(isToday) Color.Black else Color.Gray)
                }
            }
        }
    }
}
@Composable
fun StudentStarsScreen(navController: NavController, isKannada: Boolean, onLanguageToggle: (Boolean) -> Unit) {
    val firebaseStars = remember { mutableStateListOf<Map<String, Any>>() }

    // 1. Your original 3 students kept safe here as backups
    val backupStars = listOf(
        mapOf("name" to "Arun Kumar", "ach_en" to "1st Prize in State Science Fair", "ach_kn" to "ವಿಜ್ಞಾನ ಮೇಳದಲ್ಲಿ ರಾಜ್ಯ ಮಟ್ಟದ ಪ್ರಥಮ ಬಹುಮಾನ", "isLocal" to true),
        mapOf("name" to "Deepa R.", "ach_en" to "District Math Olympiad Winner", "ach_kn" to "ಜಿಲ್ಲಾ ಮಟ್ಟದ ಗಣಿತ ಒಲಿಂಪಿಯಾಡ್ ವಿಜೇತರು", "isLocal" to true),
        mapOf("name" to "Vijay S.", "ach_en" to "Gold Medal in 100m Sprint", "ach_kn" to "೧೦೦ ಮೀ ಓಟದಲ್ಲಿ ಚಿನ್ನದ ಪದಕ", "isLocal" to true)
    )

    LaunchedEffect(Unit) {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        db.collection("stars").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                firebaseStars.clear()
                for (doc in snapshot.documents) {
                    firebaseStars.add(doc.data ?: emptyMap())
                }
            }
        }
    }

    // Combine both: New Firebase stars first, then the backups
    val allStars = firebaseStars + backupStars

    LazyColumn(modifier = Modifier.fillMaxSize().background(BackgroundGray)) {
        item { TopSection(navController, isKannada, onLanguageToggle) }
        item { Text(if (isKannada) "ನಮ್ಮ ಸಾಧಕ ತಾರೆಗಳು" else "OUR SHINING STARS", Modifier.padding(16.dp), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkBlueHeader) }

        items(allStars) { star ->
            val name = star["name"]?.toString() ?: ""
            val achEn = star["ach_en"]?.toString() ?: ""
            val achKn = star["ach_kn"]?.toString() ?: ""
            val base64String = star["imageData"]?.toString() ?: ""
            val isLocal = star["isLocal"] as? Boolean ?: false

            val studentBitmap = remember(base64String) {
                if (base64String.isNotEmpty()) {
                    try {
                        val imageBytes = android.util.Base64.decode(base64String, android.util.Base64.DEFAULT)
                        android.graphics.BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                    } catch (e: Exception) { null }
                } else null
            }

            Surface(modifier = Modifier.padding(16.dp).fillMaxWidth(), color = Color.White, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Color(0xFFFFD700))) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(modifier = Modifier.size(100.dp).border(4.dp, Color.White, CircleShape), shape = CircleShape) {
                        if (studentBitmap != null) {
                            Image(bitmap = studentBitmap.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop)
                        } else {
                            // If it's one of the 3 backup students, show a Star icon
                            Icon(Icons.Default.Star, null, modifier = Modifier.padding(20.dp), tint = OrangeAccent)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(name, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = DarkBlueHeader)
                    Surface(Modifier.fillMaxWidth().padding(top = 16.dp), color = BackgroundGray, shape = RoundedCornerShape(12.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, null, tint = OrangeAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(text = if (isKannada) achKn else achEn, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FacilitiesScreen(navController: NavController, isKannada: Boolean, onLanguageToggle: (Boolean) -> Unit) {
    val facilities = listOf(
        FacilityItem(
            if (isKannada) "ತರಗತಿಗಳು" else "Classrooms",
            if (isKannada) "ನಮ್ಮ ತರಗತಿಗಳು ಗಾಳಿ ಮತ್ತು ಬೆಳಕಿನಿಂದ ಕೂಡಿದ್ದು ಕಲಿಕೆಗೆ ಪೂರಕವಾಗಿದೆ." else "Modern, airy, and well-lit spaces designed for focused learning and creativity.",
            R.drawable.classroom
        ),
        FacilityItem(
            if (isKannada) "ವಿಜ್ಞಾನ ಪ್ರಯೋಗಾಲಯ" else "Science Lab",
            if (isKannada) "ವಿದ್ಯಾರ್ಥಿಗಳ ಪ್ರಾಯೋಗಿಕ ಕಲಿಕೆಗೆ ಸುಸಜ್ಜಿತವಾದ ಪ್ರಯೋಗಾಲಯ." else "Equipped with safety gear and scientific tools to help students explore practical science.",
            R.drawable.science_lab
        ),
        FacilityItem(
            if (isKannada) "ಗಣಕಯಂತ್ರ ಕೇಂದ್ರ" else "Computer Lab",
            if (isKannada) "ಡಿಜಿಟಲ್ ಕೌಶಲಗಳನ್ನು ಬೆಳೆಸಲು ಸುಸಜ್ಜಿತ ಕಂಪ್ಯೂಟರ್ ಲ್ಯಾಬ್." else "High-speed internet and modern computers for building essential 21st-century digital skills.",
            R.drawable.computer_lab
        ),
        FacilityItem(
            if (isKannada) "ಕ್ರೀಡಾಂಗಣ" else "Playground",
            if (isKannada) "ದೈಹಿಕ ಶಿಕ್ಷಣ ಮತ್ತು ಕ್ರೀಡೆಗಳಿಗೆ ವಿಶಾಲವಾದ ಮೈದಾನ." else "A vast outdoor area for football, cricket, and physical education to keep students active.",
            R.drawable.playground
        )
    )
    LazyColumn(modifier = Modifier.fillMaxSize().background(BackgroundGray)) {
        item { TopSection(navController, isKannada, onLanguageToggle) }
        items(facilities.size) { index ->
            val facility = facilities[index]
            Card(modifier = Modifier.padding(16.dp).fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column {
                    Image(painter = painterResource(id = facility.imageRes), contentDescription = null, modifier = Modifier.fillMaxWidth().height(200.dp), contentScale = ContentScale.Crop)
                    Column(Modifier.padding(16.dp)) {
                        Text(facility.title, color = DarkBlueHeader, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(facility.desc, color = Color.Gray, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen(navController: NavController, isKannada: Boolean, onLanguageToggle: (Boolean) -> Unit) {
    var text by remember { mutableStateOf("") }
    var parentName by remember { mutableStateOf("") }
    var isAnonymous by remember { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize().background(BackgroundGray)) {
        item { TopSection(navController, isKannada, onLanguageToggle) }
        item {
            Column(Modifier.padding(16.dp)) {
                Text(if (isKannada) "ಅಭಿಪ್ರಾಯ" else "Feedback", color = DarkBlueHeader, fontWeight = FontWeight.Bold, fontSize = 28.sp)
                Spacer(Modifier.height(24.dp))
                Row {
                    FeedbackTypeCard(if (isKannada) "ಹೆಸರಿನೊಂದಿಗೆ" else "WITH NAME", Icons.Default.Person, !isAnonymous, Modifier.weight(1f)) { isAnonymous = false }
                    FeedbackTypeCard(if (isKannada) "ಅನಾಮಧೇಯ" else "ANONYMOUS", Icons.Default.NoAccounts, isAnonymous, Modifier.weight(1f)) { isAnonymous = true }
                }
                Spacer(Modifier.height(24.dp))
                if (!isAnonymous) {
                    OutlinedTextField(value = parentName, onValueChange = { parentName = it }, label = { Text(if (isKannada) "ನಿಮ್ಮ ಹೆಸರು" else "Your Name") }, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), shape = RoundedCornerShape(12.dp))
                }
                OutlinedTextField(value = text, onValueChange = { text = it }, modifier = Modifier.fillMaxWidth().height(150.dp), shape = RoundedCornerShape(16.dp), placeholder = { Text(if (isKannada) "ಇಲ್ಲಿ ಬರೆಯಿರಿ..." else "Write here...") })

                Button(
                    onClick = {
                        if (text.isNotEmpty()) {
                            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                            val feedbackData = hashMapOf(
                                "content" to text,
                                "isAnonymous" to isAnonymous,
                                "parentName" to if (isAnonymous) "Anonymous" else parentName,
                                "timestamp" to com.google.firebase.Timestamp.now()
                            )
                            db.collection("feedback").add(feedbackData)
                                .addOnSuccessListener {
                                    text = ""
                                    parentName = ""
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp).height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBlueHeader)
                ) {
                    Text(if (isKannada) "ಸಲ್ಲಿಸಿ" else "SEND FEEDBACK", fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(24.dp))
                Surface(color = Color(0xFFFFF8E1), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ChatBubbleOutline, null, tint = Color.Gray)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(if (isKannada) "ಸಮುದಾಯದ ಧ್ವನಿ" else "COMMUNITY VOICE", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(if (isKannada) "ನಿಮ್ಮ ಅನಿಸಿಕೆ ನೇರವಾಗಿ ಶಾಲೆಗೆ ತಲುಪುತ್ತದೆ." else "Your feedback goes directly to management.", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureCard(title: String, subtitle: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.padding(8.dp).clickable { onClick() }, color = color, shape = RoundedCornerShape(24.dp)) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(modifier = Modifier.size(56.dp), shape = RoundedCornerShape(16.dp), color = Color.White) { Icon(icon, null, tint = OrangeAccent, modifier = Modifier.padding(14.dp)) }
            Text(title, color = DarkBlueHeader, fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)
            Text(subtitle, color = DarkBlueHeader.copy(alpha = 0.5f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun Tag(text: String, color: Color, bgColor: Color) {
    Surface(color = bgColor, shape = RoundedCornerShape(12.dp), modifier = Modifier.padding(end = 8.dp)) { Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) }
}

@Composable
fun MealItemRow(name: String) {
    Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), color = BackgroundGray, shape = RoundedCornerShape(12.dp)) {
        Text(name, fontWeight = FontWeight.Bold, color = DarkBlueHeader, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun FeedbackTypeCard(label: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.padding(8.dp).height(100.dp).clickable { onClick() }, shape = RoundedCornerShape(24.dp), color = if (selected) Color.White else Color.Transparent, border = BorderStroke(1.dp, if (selected) Color(0xFF4285F4) else Color.LightGray)) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = if (selected) Color(0xFF4285F4) else Color.Gray)
            Text(label, color = if (selected) Color(0xFF4285F4) else Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}
fun translateDay(day: String): String {
    return when (day) {
        "Monday" -> "ಸೋಮವಾರ"
        "Tuesday" -> "ಮಂಗಳವಾರ"
        "Wednesday" -> "ಬುಧವಾರ"
        "Thursday" -> "ಗುರುವಾರ"
        "Friday" -> "ಶುಕ್ರವಾರ"
        "Saturday" -> "ಶನಿವಾರ"
        "Sunday" -> "ಭಾನುವಾರ"
        else -> day
    }
}