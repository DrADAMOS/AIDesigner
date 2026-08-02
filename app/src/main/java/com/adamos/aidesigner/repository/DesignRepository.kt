package com.adamos.aidesigner.repository

import android.content.Context
import android.net.Uri
import com.adamos.aidesigner.model.*
import com.adamos.aidesigner.util.Constants
import com.adamos.aidesigner.util.PromptBuilder
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.UUID
import kotlin.random.Random

class DesignRepository(private val context: Context) {

    /**
     * Generate designs using Pollinations AI with incremental updates
     */
    fun generateWithPollinations(
        fabricImageUri: Uri?,
        garmentType: GarmentType,
        fabricDescription: String = "",
        fabricColor: String = "",
        modelCriteria: ModelCriteria = ModelCriteria(),
        numDesigns: Int = Constants.DEFAULT_NUM_DESIGNS
    ): Flow<GenerationStatus> = flow {
        emit(GenerationStatus(isGenerating = true, progress = 10, message = "Creating your fashion prompt..."))
        
        val accumulatedResults = mutableListOf<DesignResult>()
        
        try {
            val basePrompt = PromptBuilder.buildFashionPrompt(garmentType, fabricDescription, fabricColor, modelCriteria)
            
            // Generate each design one by one to ensure incremental updates and avoid batch failure
            for (i in 0 until numDesigns) {
                emit(GenerationStatus(
                    isGenerating = true, 
                    progress = 20 + (i * (70 / numDesigns)), 
                    message = "Synthesizing design ${i + 1} of $numDesigns...",
                    results = accumulatedResults.toList()
                ))

                var result: DesignResult? = null
                var attempt = 0
                
                while (attempt < Constants.MAX_RETRIES && result == null) {
                    try {
                        // More variety in the seed and unique identifier
                        val seed = Random.nextInt(10000000, 99999999)
                        val timestamp = System.currentTimeMillis()
                        val uniqueId = UUID.randomUUID().toString().take(6)
                        
                        // We add the variation index and a unique ID directly into the prompt string
                        val uniquePrompt = "$basePrompt, style $uniqueId, variation $i"
                        val encodedPrompt = URLEncoder.encode(uniquePrompt, StandardCharsets.UTF_8.toString())
                            .replace("+", "%20")
                        
                        val imageUrl = "${Constants.POLLINATIONS_BASE_URL}$encodedPrompt" +
                                "?width=1024&height=1024&seed=$seed&model=flux&nologo=true&v=$i&t=$timestamp"
                        
                        result = DesignResult(
                            id = UUID.randomUUID().toString(),
                            imageUrl = imageUrl,
                            garmentType = garmentType,
                            fabricImageUri = fabricImageUri?.toString() ?: "", 
                            prompt = uniquePrompt
                        )
                    } catch (e: Exception) {
                        attempt++
                        if (attempt < Constants.MAX_RETRIES) {
                            delay(Constants.RETRY_DELAY_MS)
                        }
                    }
                }
                
                result?.let { 
                    accumulatedResults.add(it)
                    // Emit immediately after each successful generation
                    emit(GenerationStatus(
                        isGenerating = true,
                        progress = 20 + ((i + 1) * (70 / numDesigns)),
                        message = "Design ${i + 1} ready!",
                        results = accumulatedResults.toList()
                    ))
                }
                
                // Small delay between requests to be nice to the server
                delay(200L)
            }

            if (accumulatedResults.isEmpty()) {
                throw Exception("Could not generate any designs. Please try again.")
            }

            emit(GenerationStatus(
                isGenerating = false,
                progress = 100,
                message = "All designs ready!",
                results = accumulatedResults.toList()
            ))
            
        } catch (e: Exception) {
            emit(GenerationStatus(
                isGenerating = false, 
                error = e.message ?: "Generation failed. Please check your connection."
            ))
        }
    }
}
