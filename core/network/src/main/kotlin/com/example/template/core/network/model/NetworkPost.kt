package com.example.template.core.network.model

import kotlinx.serialization.Serializable

/** Wire format of a post as returned by the API. */
@Serializable
data class NetworkPost(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
)
