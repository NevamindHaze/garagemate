package com.nevamind.meteorcare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nevamind.meteorcare.data.AppData
import com.nevamind.meteorcare.data.OdometerReading
import com.nevamind.meteorcare.data.Repository
import com.nevamind.meteorcare.data.Schedule
import com.nevamind.meteorcare.data.ServiceRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.util.UUID

class MainViewModel(private val repo: Repository) : ViewModel() {

    private val _data = MutableStateFlow(repo.load())
    val data: StateFlow<AppData> = _data.asStateFlow()

    private fun update(transform: (AppData) -> AppData) {
        val next = transform(_data.value)
        _data.value = next
        repo.save(next)
    }

    fun addReading(km: Int, date: LocalDate) = update { d ->
        d.copy(readings = d.readings + OdometerReading(UUID.randomUUID().toString(), date.toEpochDay(), km))
    }

    fun addService(km: Int, date: LocalDate, note: String) = update { d ->
        d.copy(services = d.services + ServiceRecord(UUID.randomUUID().toString(), date.toEpochDay(), km, note.trim()))
    }

    fun deleteReading(id: String) = update { d -> d.copy(readings = d.readings.filterNot { it.id == id }) }

    fun deleteService(id: String) = update { d -> d.copy(services = d.services.filterNot { it.id == id }) }

    fun setPurchaseDate(date: LocalDate?) = update { d -> d.copy(purchaseEpochDay = date?.toEpochDay()) }

    fun setBaseline(km: Int) = update { d -> d.copy(odometerBaselineKm = km.coerceAtLeast(0)) }

    fun setSchedule(schedule: Schedule) = update { d -> d.copy(schedule = schedule) }

    class Factory(private val repo: Repository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = MainViewModel(repo) as T
    }
}
