package com.example.shalenammapride

// This is the structure for a Student Achievement
data class StudentStar(
    val name: String,
    val achievement: String,
    val grade: String,
    val imageRes: Int // This will hold the photo from your drawable folder
)

// This is the structure for a Parent Feedback
data class FeedbackItem(
    val content: String,
    val isAnonymous: Boolean,
    val parentName: String = ""
)
