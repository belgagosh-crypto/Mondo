package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkerDao {
    @Query("SELECT * FROM workers ORDER BY isFavorite DESC, isAvailable DESC, updatedAt DESC")
    fun observeAllWorkers(): Flow<List<WorkerEntity>>

    @Query("SELECT * FROM workers WHERE id = :id")
    fun observeWorkerById(id: Long): Flow<WorkerEntity?>

    @Query("SELECT * FROM workers WHERE id = :id")
    suspend fun getWorkerById(id: Long): WorkerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorker(worker: WorkerEntity): Long

    @Update
    suspend fun updateWorker(worker: WorkerEntity)

    @Query("DELETE FROM workers WHERE id = :id")
    suspend fun deleteWorkerById(id: Long)

    @Query("UPDATE workers SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE workers SET isAvailable = :isAvailable, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateAvailability(id: Long, isAvailable: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE workers SET rating = :rating, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateRating(id: Long, rating: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE workers SET jobsCompleted = jobsCompleted + 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun incrementJobsCompleted(id: Long, updatedAt: Long = System.currentTimeMillis())
}
