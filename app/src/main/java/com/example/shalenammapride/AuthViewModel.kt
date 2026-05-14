 package com.example.shalenammapride

    import android.app.Activity
    import androidx.lifecycle.ViewModel
    import androidx.navigation.NavController
    import com.google.firebase.FirebaseException
    import com.google.firebase.auth.*
    import java.util.concurrent.TimeUnit

    class AuthViewModel : ViewModel() {
        private val auth = FirebaseAuth.getInstance()
        private var verificationId: String? = null

        // Email Login Logic
        fun loginWithEmail(email: String, pass: String, navController: NavController) {
            if (email.isNotBlank() && pass.isNotBlank()) {
                auth.signInWithEmailAndPassword(email, pass)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            navController.navigate("home") { popUpTo("login") { inclusive = true } }
                        }
                    }
            }
        }

        // Phone Login Logic - Step 1: Send Code
        fun sendOtp(phone: String, activity: Activity, navController: NavController) {
            val options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                        signInWithCredential(credential, navController)
                    }
                    override fun onVerificationFailed(e: FirebaseException) {}
                    override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                        verificationId = id
                        navController.navigate("otp_verify")
                    }
                }).build()
            PhoneAuthProvider.verifyPhoneNumber(options)
        }

        // Phone Login Logic - Step 2: Verify Code
        fun verifyOtp(code: String, navController: NavController) {
            verificationId?.let { id ->
                val credential = PhoneAuthProvider.getCredential(id, code)
                signInWithCredential(credential, navController)
            }
        }

        private fun signInWithCredential(credential: PhoneAuthCredential, navController: NavController) {
            auth.signInWithCredential(credential).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                }
            }
        }
    }
