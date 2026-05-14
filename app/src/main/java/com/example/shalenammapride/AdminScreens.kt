package com.example.shalenammapride

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState



@Composable
fun AdminDashboardScreen(navController: NavController, isKannada: Boolean) {
    Column(Modifier.fillMaxSize().background(BackgroundGray).padding(16.dp)) {
        Spacer(Modifier.height(40.dp))
        Text(if(isKannada) "ಸಿಬ್ಬಂದಿ ವಿಭಾಗ" else "Staff Dashboard", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = DarkBlueHeader)
        Spacer(Modifier.height(32.dp))

        AdminActionCard(if(isKannada) "ಊಟದ ನವೀಕರಣ" else "Update Daily Meal", Icons.Default.Restaurant) { navController.navigate("admin_update_meal") }
        AdminActionCard(if(isKannada) "ಸಾಧಕ ತಾರೆ ಸೇರಿಸಿ" else "Add Student Star", Icons.Default.Star) { navController.navigate("admin_add_star") }
        AdminActionCard(if(isKannada) "ಅಭಿಪ್ರಾಯ ಪೆಟ್ಟಿಗೆ" else "Feedback Inbox", Icons.Default.Chat) { navController.navigate("admin_feedback") }

        Spacer(Modifier.weight(1f))
        Button(onClick = { navController.navigate("home") }, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)) {
            Text("Switch to Parent View")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUpdateMealScreen(navController: NavController, isKannada: Boolean) {
    var mealEn by remember { mutableStateOf("") }
    var mealKn by remember { mutableStateOf("") }
    // Simplified: Just type the day instead of clicking a chip
    var selectedDay by remember { mutableStateOf("Thursday") }

    Column(Modifier.fillMaxSize().padding(16.dp).background(BackgroundGray).verticalScroll(rememberScrollState())) {
        IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) }
        Text("Update Meal", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(16.dp))

        // Simple text field for the day
        OutlinedTextField(
            value = selectedDay,
            onValueChange = { selectedDay = it },
            label = { Text("Day (e.g. Thursday)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(value = mealEn, onValueChange = { mealEn = it }, label = { Text("Menu (English)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = mealKn, onValueChange = { mealKn = it }, label = { Text("ಮೆನು (ಕನ್ನಡ)") }, modifier = Modifier.fillMaxWidth())

        Button(
            // Inside AdminUpdateMealScreen Save Button
            onClick = {
                val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                val data = mapOf("meal_en" to mealEn, "meal_kn" to mealKn)

                // selectedDay must be "Monday", "Tuesday", etc.
                db.collection("weekly_updates").document(selectedDay).set(data)
                    .addOnSuccessListener { navController.popBackStack() }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp).height(56.dp)
        ) { Text("UPDATE $selectedDay") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAddStarScreen(navController: NavController, isKannada: Boolean) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var achieveEn by remember { mutableStateOf("") }
    var achieveKn by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        imageUri = uri
    }

    Column(Modifier.fillMaxSize().padding(16.dp).background(BackgroundGray).verticalScroll(rememberScrollState())) {
        IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) }
        Text("Add Student Star (Spark Plan)", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(20.dp))

        // Photo Picker
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Surface(
                Modifier.size(120.dp).clickable { launcher.launch("image/*") },
                shape = CircleShape,
                color = Color.LightGray
            ) {
                if (imageUri != null) {
                    Image(painter = rememberAsyncImagePainter(imageUri), contentDescription = null, contentScale = ContentScale.Crop)
                } else {
                    Icon(Icons.Default.AddAPhoto, null, modifier = Modifier.padding(35.dp))
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Student Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = achieveEn, onValueChange = { achieveEn = it }, label = { Text("Achievement (English)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = achieveKn, onValueChange = { achieveKn = it }, label = { Text("ಸಾಧನೆ (ಕನ್ನಡ)") }, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                if (imageUri != null && name.isNotEmpty()) {
                    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()

                    // --- CONVERT PHOTO TO STRING ---
                    val inputStream = context.contentResolver.openInputStream(imageUri!!)
                    val bytes = inputStream?.readBytes()
                    val base64Image = android.util.Base64.encodeToString(bytes, android.util.Base64.DEFAULT)

                    val starData = mapOf(
                        "name" to name,
                        "ach_en" to achieveEn,
                        "ach_kn" to achieveKn,
                        "imageData" to base64Image // We save the image as text!
                    )

                    db.collection("stars").add(starData).addOnSuccessListener {
                        navController.popBackStack()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 30.dp).height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DarkBlueHeader)
        ) { Text("SAVE STUDENT STAR") }
    }
}
@Composable
fun AdminFeedbackInboxScreen(navController: NavController, isKannada: Boolean) {
    val feedbacks = remember { mutableStateListOf<FeedbackItem>() }

    LaunchedEffect(Unit) {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        db.collection("feedback").orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    feedbacks.clear()
                    for (doc in snapshot.documents) {
                        feedbacks.add(FeedbackItem(
                            content = doc.getString("content") ?: "",
                            isAnonymous = doc.getBoolean("isAnonymous") ?: false,
                            parentName = doc.getString("parentName") ?: "Anonymous" // Fetch the name
                        ))
                    }
                }
            }
    }

    Column(Modifier.fillMaxSize().background(BackgroundGray).padding(16.dp)) {
        IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = DarkBlueHeader) }
        Text("Feedback Inbox", fontWeight = FontWeight.Bold, fontSize = 28.sp, color = DarkBlueHeader)

        Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(feedbacks) { item ->
                Card(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (item.isAnonymous) Icons.Default.NoAccounts else Icons.Default.Person,
                                contentDescription = null,
                                tint = if (item.isAnonymous) Color.Gray else OrangeAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            // --- THIS SHOWS THE NAME NOW ---
                            Text(
                                text = if (item.isAnonymous) "Anonymous" else item.parentName,
                                color = if (item.isAnonymous) Color.Gray else OrangeAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(item.content, fontSize = 16.sp, color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminActionCard(title: String, icon: ImageVector, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable { onClick() }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.size(48.dp), CircleShape, Color(0xFFE8F0FE)) { Icon(icon, null, tint = DarkBlueHeader, modifier = Modifier.padding(12.dp)) }
            Spacer(Modifier.width(16.dp))
            Text(title, fontWeight = FontWeight.Bold)
        }
    }
}