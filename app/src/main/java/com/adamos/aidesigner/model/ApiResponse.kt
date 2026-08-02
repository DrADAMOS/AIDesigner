package com.adamos.aidesigner.model

import com.google.gson.annotations.SerializedName

// ==================== APP MODELS ====================

data class DesignResult(
    val id: String,
    val imageUrl: String,
    val garmentType: GarmentType,
    val fabricImageUri: String,
    val timestamp: Long = System.currentTimeMillis(),
    val prompt: String,
    val isFavorite: Boolean = false
)

data class GenerationStatus(
    val isGenerating: Boolean = false,
    val progress: Int = 0,
    val message: String = "",
    val results: List<DesignResult> = emptyList(),
    val error: String? = null
)
