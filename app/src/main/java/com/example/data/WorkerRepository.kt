package com.example.data

import kotlinx.coroutines.flow.Flow

class WorkerRepository(private val workerDao: WorkerDao) {
    val allWorkers: Flow<List<WorkerEntity>> = workerDao.observeAllWorkers()

    fun observeWorker(id: Long): Flow<WorkerEntity?> = workerDao.observeWorkerById(id)

    suspend fun getWorker(id: Long): WorkerEntity? = workerDao.getWorkerById(id)

    suspend fun saveWorker(worker: WorkerEntity): Long {
        val now = System.currentTimeMillis()
        return if (worker.id == 0L) {
            workerDao.insertWorker(worker.copy(createdAt = now, updatedAt = now))
        } else {
            workerDao.updateWorker(worker.copy(updatedAt = now))
            worker.id
        }
    }

    suspend fun deleteWorker(id: Long) {
        workerDao.deleteWorkerById(id)
    }

    suspend fun setFavorite(id: Long, isFavorite: Boolean) {
        workerDao.updateFavorite(id, isFavorite)
    }

    suspend fun setAvailable(id: Long, isAvailable: Boolean) {
        workerDao.updateAvailability(id, isAvailable)
    }

    suspend fun setRating(id: Long, rating: Int) {
        workerDao.updateRating(id, rating.coerceIn(1, 5))
    }

    suspend fun recordJobCompleted(id: Long) {
        workerDao.incrementJobsCompleted(id)
    }
}
