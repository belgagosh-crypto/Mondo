package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.TradeCategory

@Entity(tableName = "workers")
data class WorkerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val tradeId: String,
    val phone: String,
    val cityOrArea: String = "",
    val rateNote: String = "",
    val experienceYears: Int = 1,
    val rating: Int = 5,
    val isAvailable: Boolean = true,
    val isFavorite: Boolean = false,
    val notes: String = "",
    val jobsCompleted: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val trade: TradeCategory
        get() = TradeCategory.fromId(tradeId)
}
