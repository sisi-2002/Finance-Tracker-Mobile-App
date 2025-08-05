package com.example.cashnest.model

data class Category(
    val name: String,
    val iconResId: Int
) {
    companion object {
        val DEFAULT_CATEGORIES = listOf(
            "Food", "Transport", "Bills", "Entertainment",
            "Solar Income","Salary","Property Income", "Business profits","Online content",
            "Shopping", "Health", "Education", "Housing", "Other"
        )
    }
}
