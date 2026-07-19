package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Database
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "video_generations")
data class VideoGeneration(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val prompt: String,
    val aspectRatio: String,
    val inputImageUri: String?,
    val videoUrl: String?,
    val timestamp: Long,
    val status: String, // "pending", "success", "failed"
    val operationName: String?,
    val error: String? = null
)

@Dao
interface VideoGenerationDao {
    @Query("SELECT * FROM video_generations ORDER BY timestamp DESC")
    fun getAllGenerations(): Flow<List<VideoGeneration>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeneration(generation: VideoGeneration): Long

    @Update
    suspend fun updateGeneration(generation: VideoGeneration)

    @Query("DELETE FROM video_generations WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM video_generations WHERE operationName = :operationName LIMIT 1")
    suspend fun getByOperationName(operationName: String): VideoGeneration?

    @Query("SELECT * FROM video_generations WHERE status = 'pending'")
    suspend fun getPendingGenerations(): List<VideoGeneration>
}

@Database(entities = [VideoGeneration::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun videoGenerationDao(): VideoGenerationDao
}
