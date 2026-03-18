package com.aakhalid.nfal.app.domain

/**
 * Clean domain model for a note — decoupled from Room entities and Retrofit DTOs.
 * ViewModels and UI always work with this type.
 */
data class Note(
    val id: String,
    val title: String,
    val body: String,
    /** Unix timestamp in milliseconds (mirrors the backend's createdAt column) */
    val createdAt: Long,
    /** Unix timestamp in milliseconds */
    val updatedAt: Long,
)
