package com.example.template.core.model

/** A post shown in the feed. Domain model, independent of network and database. */
data class Post(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
)
