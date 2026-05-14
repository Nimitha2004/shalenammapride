package com.example.shalenammapride

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.activity.compose.LocalActivity

@Composable
fun LoginScreen(navController: NavController, authViewModel: AuthViewModel, isKannada: Boolean, onLanguageToggle: (Boolean) -> Unit) {
    // FIXED LINE: Safe casting to Activity
    val context = LocalContext.current
    val activity = context as? Activity

    var phoneNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isAdminMode by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        TopSection(navController, isKannada, onLanguageToggle)

        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().background(BackgroundGray, RoundedCornerShape(12.dp)).padding(4.dp)) {
                RoleTab(if (isKannada) "ಪೋಷಕರು" else "PARENT", !isAdminMode, Modifier.weight(1f)) { isAdminMode = false }
                RoleTab(if (isKannada) "ಸಿಬ್ಬಂದಿ" else "STAFF", isAdminMode, Modifier.weight(1f)) { isAdminMode = true }
            }

            Spacer(Modifier.height(40.dp))
            Text(if (isAdminMode) (if(isKannada) "ಸಿಬ್ಬಂದಿ ಪ್ರವೇಶ" else "Staff Secure Login") else (if(isKannada) "ಪೋಷಕರ ಲಾಗಿನ್" else "Parent Login"), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = DarkBlueHeader)

            Spacer(Modifier.height(32.dp))

            if (!isAdminMode) {
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { if (it.length <= 10) phoneNumber = it },
                    label = { Text(if (isKannada) "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ" else "Mobile Number") },
                    prefix = { Text("+91 ") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                Button(
                    onClick = {
                        activity?.let { authViewModel.sendOtp("+91$phoneNumber", it, navController) }
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 32.dp).height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBlueHeader)
                ) {
                    Text(if(isKannada) "ಒಟಿಪಿ ಕಳುಹಿಸಿ" else "SEND OTP", fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), visualTransformation = PasswordVisualTransformation())
                Button(
                    onClick = {
                        if (email.trim() == "admin@shale.com" && password.trim() == "12345") {
                            navController.navigate("admin")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 32.dp).height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent)
                ) {
                    Text(if(isKannada) "ಪ್ರವೇಶಿಸಿ" else "LOGIN AS ADMIN", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RoleTab(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.height(40.dp).clickable { onClick() }, shape = RoundedCornerShape(8.dp), color = if (selected) Color.White else Color.Transparent) {
        Box(contentAlignment = Alignment.Center) { Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if(selected) DarkBlueHeader else Color.Gray) }
    }
}

@Composable
fun OtpVerifyScreen(navController: NavController, authViewModel: AuthViewModel, isKannada: Boolean, onLanguageToggle: (Boolean) -> Unit) {
    var otpCode by remember { mutableStateOf("") }
    val activity = LocalActivity.current

    Column(Modifier.fillMaxSize().background(Color.White)) {
        TopSection(navController, isKannada, onLanguageToggle)
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if(isKannada) "ಒಟಿಪಿ ಪರಿಶೀಲಿಸಿ" else "Verify OTP", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkBlueHeader)
            OutlinedTextField(value = otpCode, onValueChange = { otpCode = it }, label = { Text("Enter 6-Digit Code") }, modifier = Modifier.fillMaxWidth().padding(top = 24.dp), shape = RoundedCornerShape(12.dp))
            Button(onClick = { authViewModel.verifyOtp(otpCode, navController) }, modifier = Modifier.fillMaxWidth().padding(top = 24.dp).height(56.dp), shape = RoundedCornerShape(16.dp)) { Text("VERIFY") }
        }
    }
}