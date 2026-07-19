package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.BuildConfig
import com.example.network.GenerateVideosRequest
import com.example.network.ImageObject
import com.example.network.InputImageConfig
import com.example.network.InlineData
import com.example.network.RetrofitClient
import com.example.network.VeoConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class VideoRepository(
    private val context: Context,
    private val dao: VideoGenerationDao
) {
    val allGenerations: Flow<List<VideoGeneration>> = dao.getAllGenerations()

    suspend fun getPendingGenerations(): List<VideoGeneration> {
        return dao.getPendingGenerations()
    }

    suspend fun insert(generation: VideoGeneration): Long {
        return dao.insertGeneration(generation)
    }

    suspend fun update(generation: VideoGeneration) {
        dao.updateGeneration(generation)
    }

    suspend fun delete(id: Int) {
        dao.deleteById(id)
    }

    // Main generate and poll function
    suspend fun generateVideo(
        prompt: String,
        aspectRatio: String,
        imageUri: Uri?
    ) = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e("VideoRepository", "API Key is missing or default placeholder!")
        }

        // 1. Convert image to Base64 if present
        var inputImageConfig: InputImageConfig? = null
        var base64Data: String? = null
        if (imageUri != null) {
            base64Data = convertUriToBase64(context, imageUri)
            if (base64Data != null) {
                val mimeType = context.contentResolver.getType(imageUri) ?: "image/jpeg"
                inputImageConfig = InputImageConfig(
                    image = ImageObject(
                        inlineData = InlineData(
                            mimeType = mimeType,
                            data = base64Data
                        )
                    )
                )
            }
        }

        // 2. Create the initial database entry
        val initialGeneration = VideoGeneration(
            prompt = prompt,
            aspectRatio = aspectRatio,
            inputImageUri = imageUri?.toString(),
            videoUrl = null,
            timestamp = System.currentTimeMillis(),
            status = "pending",
            operationName = null,
            error = null
        )
        val id = dao.insertGeneration(initialGeneration).toInt()
        val generationWithId = initialGeneration.copy(id = id)

        try {
            // 3. Prepare the request
            val request = GenerateVideosRequest(
                prompt = prompt,
                config = VeoConfig(
                    numberOfVideos = 1,
                    resolution = "1080p",
                    aspectRatio = aspectRatio
                ),
                inputImage = inputImageConfig
            )

            // 4. Fire the request
            val response = RetrofitClient.service.generateVideos(apiKey, request)
            val operationName = response["name"] as? String

            if (operationName != null) {
                // Update database with the operation name
                val updatedWithOp = generationWithId.copy(operationName = operationName)
                dao.updateGeneration(updatedWithOp)

                // Start polling
                pollOperation(updatedWithOp, apiKey)
            } else {
                // No operation name returned
                val errorMsg = "API did not return a valid operation name"
                dao.updateGeneration(generationWithId.copy(status = "failed", error = errorMsg))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            dao.updateGeneration(
                generationWithId.copy(
                    status = "failed",
                    error = e.localizedMessage ?: "Failed to trigger generation"
                )
            )
        }
    }

    // Polls an active operation until completion or timeout
    suspend fun pollOperation(generation: VideoGeneration, apiKey: String) {
        val opName = generation.operationName ?: return
        val url = "https://generativelanguage.googleapis.com/v1beta/$opName"

        var attempts = 0
        val maxAttempts = 60 // 10 minutes max with 10 second delay
        var completed = false

        while (attempts < maxAttempts && !completed) {
            delay(10000) // Poll every 10 seconds
            attempts++

            try {
                val response = RetrofitClient.service.getOperation(url, apiKey)
                val done = response["done"] as? Boolean ?: false

                if (done) {
                    completed = true
                    // Check if error is present
                    val errorObj = response["error"] as? Map<String, Any?>
                    if (errorObj != null) {
                        val message = errorObj["message"] as? String ?: "Operation failed with error code"
                        dao.updateGeneration(generation.copy(status = "failed", error = message))
                    } else {
                        // Success! Parse video URL from response
                        val responseObj = response["response"] as? Map<String, Any?>
                        val generatedVideos = responseObj?.get("generatedVideos") as? List<Map<String, Any?>>
                        val firstVideo = generatedVideos?.firstOrNull()
                        val video = firstVideo?.get("video") as? Map<String, Any?>
                        val videoUri = video?.get("uri") as? String

                        if (videoUri != null) {
                            dao.updateGeneration(generation.copy(status = "success", videoUrl = videoUri))
                        } else {
                            dao.updateGeneration(
                                generation.copy(
                                    status = "failed",
                                    error = "Could not find video URL in response"
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Do not fail immediately on network error, retry a few times
                if (attempts >= maxAttempts) {
                    dao.updateGeneration(
                        generation.copy(
                            status = "failed",
                            error = "Polling failed: ${e.localizedMessage}"
                        )
                    )
                }
            }
        }

        if (!completed) {
            dao.updateGeneration(
                generation.copy(
                    status = "failed",
                    error = "Generation timed out"
                )
            )
        }
    }

    private fun convertUriToBase64(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()
            if (bytes != null) {
                android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
            } else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
