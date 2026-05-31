package com.demo.randommatrix.data.model

/**
 * Data class representing a Photo from the JSONPlaceholder API.
 */
data class Photo(
    val albumId: Int,
    val id: Int,
    val title: String,
    val url: String,
    val thumbnailUrl: String
)
