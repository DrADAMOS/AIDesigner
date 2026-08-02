package com.adamos.aidesigner.util

import com.adamos.aidesigner.model.GarmentType
import com.adamos.aidesigner.model.ModelCriteria
import com.adamos.aidesigner.model.BodyShape

object PromptBuilder {

    /**
     * Build a high-quality fashion prompt that prioritizes the fabric and model criteria
     */
    fun buildFashionPrompt(
        garmentType: GarmentType,
        fabricDescription: String,
        color: String = "",
        modelCriteria: ModelCriteria = ModelCriteria()
    ): String {
        val gender = modelCriteria.gender.displayName.lowercase()
        val body = modelCriteria.bodyShape.promptDescription
        
        return buildString {
            // Style & Lighting
            append("Vogue high-fashion editorial, professional studio photography, cinematic lighting, ")
            
            // Fabric & Color (PRIORITY)
            if (color.isNotEmpty()) append("$color ")
            if (fabricDescription.isNotEmpty()) {
                append("$fabricDescription fabric ")
            } else {
                append("luxury textured fabric ")
            }
            
            // Garment
            append(garmentType.promptKeyword)
            append(", ")
            
            // Model Influence
            append("worn by a $body $gender fashion model, ")
            if (modelCriteria.weightDescription.isNotEmpty()) {
                append("model size ${modelCriteria.weightDescription}, ")
            }
            
            // Framing based on garment
            when (garmentType) {
                GarmentType.TROUSERS, GarmentType.SKIRT -> {
                    append("waist-down vertical centered shot, filling 90% of frame, ")
                }
                else -> {
                    append("full body centered shot, ")
                }
            }
            
            // Final quality tags
            append("ultra detailed texture, 8k resolution, photorealistic, neutral background, masterpiece")
        }
    }

    /**
     * Build negative prompt to avoid bad generations
     */
    fun buildNegativePrompt(): String {
        return "blurry, low quality, deformed, text, watermark, logo, multiple people, bad anatomy, bad hands, low resolution"
    }
}
