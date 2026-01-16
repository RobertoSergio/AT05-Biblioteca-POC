package com.example.myapplication.Models

data class Run(
    val id: Int = 0,
    val userId: Int? = null,
    val title: String,
    val date: String,
    val distance: Double,
    val duration: Int,
    val pace: Double,
    val calories: Double? = null,
    val routeData: String? = null,
    val notes: String? = null
)