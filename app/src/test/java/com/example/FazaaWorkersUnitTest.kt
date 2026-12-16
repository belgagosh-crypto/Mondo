package com.example

import com.example.data.WorkerDao
import com.example.data.WorkerEntity
import com.example.data.WorkerRepository
import com.example.model.TradeCategory
import com.example.ui.WorkersViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FazaaWorkersUnitTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeDao: InMemoryWorkerDao
    private lateinit var repository: WorkerRepository
    private lateinit var viewModel: WorkersViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeDao = InMemoryWorkerDao()
        repository = WorkerRepository(fakeDao)
        viewModel = WorkersViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `trade category lookup falls back to general`() {
        assertEquals(TradeCategory.PLUMBER, TradeCategory.fromId("plumber"))
        assertEquals(TradeCategory.GENERAL, TradeCategory.fromId("unknown_trade"))
    }

    @Test
    fun `viewModel saves filters favorites and increments jobs`() = runTest {
        val collector = launch { viewModel.uiState.collect {} }

        viewModel.saveWorker(
            name = "أبو خالد",
            trade = TradeCategory.ELECTRICIAN,
            phone = "0551112233",
            cityOrArea = "العليا",
            rateNote = "120 ريال",
            experienceYears = 6,
            rating = 5,
            isAvailable = true,
            isFavorite = false,
            notes = "ممتاز وسريع"
        )
        viewModel.saveWorker(
            name = "أبو سالم",
            trade = TradeCategory.PLUMBER,
            phone = "0554445566",
            cityOrArea = "الملقا",
            rateNote = "100 ريال",
            experienceYears = 4,
            rating = 4,
            isAvailable = false,
            isFavorite = true,
            notes = ""
        )
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.totalCount)
        assertEquals(1, viewModel.uiState.value.availableCount)
        assertEquals(1, viewModel.uiState.value.favoriteCount)

        viewModel.selectTrade(TradeCategory.ELECTRICIAN)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.filteredWorkers.size)
        assertEquals("أبو خالد", viewModel.uiState.value.filteredWorkers.first().name)

        viewModel.clearFilters()
        viewModel.toggleAvailableOnly()
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.filteredWorkers.size)

        val electrician = viewModel.uiState.value.filteredWorkers.first()
        viewModel.recordJobCompleted(electrician.id)
        viewModel.toggleFavorite(electrician)
        advanceUntilIdle()

        val updated = repository.getWorker(electrician.id)!!
        assertEquals(1, updated.jobsCompleted)
        assertTrue(updated.isFavorite)

        viewModel.deleteWorker(electrician.id, electrician.name)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.totalCount)
        assertFalse(viewModel.uiState.value.allWorkers.any { it.id == electrician.id })

        // Verify Arabic digit normalization
        viewModel.saveWorker(
            name = "أبو علي",
            trade = TradeCategory.CARPENTER,
            phone = "٠٥٠١٢٣٤٥٦٧",
            cityOrArea = "الروضة",
            rateNote = "",
            experienceYears = 5,
            rating = 5,
            isAvailable = true,
            isFavorite = false,
            notes = ""
        )
        advanceUntilIdle()
        val savedCarpenter = viewModel.uiState.value.allWorkers.first { it.name == "أبو علي" }
        assertEquals("0501234567", savedCarpenter.phone)

        collector.cancel()
    }
}

private class InMemoryWorkerDao : WorkerDao {
    private val workers = MutableStateFlow<List<WorkerEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAllWorkers(): Flow<List<WorkerEntity>> = workers.map { list ->
        list.sortedWith(
            compareByDescending<WorkerEntity> { it.isFavorite }
                .thenByDescending { it.isAvailable }
                .thenByDescending { it.updatedAt }
        )
    }

    override fun observeWorkerById(id: Long): Flow<WorkerEntity?> =
        workers.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getWorkerById(id: Long): WorkerEntity? =
        workers.first().firstOrNull { it.id == id }

    override suspend fun insertWorker(worker: WorkerEntity): Long {
        val id = if (worker.id == 0L) nextId++ else worker.id
        val entity = worker.copy(id = id)
        workers.value = workers.value.filterNot { it.id == id } + entity
        return id
    }

    override suspend fun updateWorker(worker: WorkerEntity) {
        workers.value = workers.value.map { if (it.id == worker.id) worker else it }
    }

    override suspend fun deleteWorkerById(id: Long) {
        workers.value = workers.value.filterNot { it.id == id }
    }

    override suspend fun updateFavorite(id: Long, isFavorite: Boolean, updatedAt: Long) {
        workers.value = workers.value.map {
            if (it.id == id) it.copy(isFavorite = isFavorite, updatedAt = updatedAt) else it
        }
    }

    override suspend fun updateAvailability(id: Long, isAvailable: Boolean, updatedAt: Long) {
        workers.value = workers.value.map {
            if (it.id == id) it.copy(isAvailable = isAvailable, updatedAt = updatedAt) else it
        }
    }

    override suspend fun updateRating(id: Long, rating: Int, updatedAt: Long) {
        workers.value = workers.value.map {
            if (it.id == id) it.copy(rating = rating, updatedAt = updatedAt) else it
        }
    }

    override suspend fun incrementJobsCompleted(id: Long, updatedAt: Long) {
        workers.value = workers.value.map {
            if (it.id == id) it.copy(jobsCompleted = it.jobsCompleted + 1, updatedAt = updatedAt) else it
        }
    }
}
