package com.example.mobilefinalproject.ui.weightloss

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.mobilefinalproject.data.AppDatabase
import com.example.mobilefinalproject.data.WeightLogEntity
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class WeightLog(val date: String, val weight: Float?, val calories: Int?)

class WeightLossViewModel(application: Application) : AndroidViewModel(application) {

    private val weightLogDao = AppDatabase.getDatabase(application).weightLogDao()

    private val _analysisText = MutableLiveData<String>().apply {
        value = "Actual weight trend indicates accurate progress relative to intake."
    }
    val analysisText: LiveData<String> = _analysisText

    val weightLogs: LiveData<MutableList<WeightLog>> = weightLogDao.getAllLogs()
        .map { entities ->
            entities.map { WeightLog(it.date, it.weight, it.calories) }.toMutableList()
        }
        .asLiveData()

    fun addWeightLog(date: String, weight: Float?, calories: Int?) {
        viewModelScope.launch {
            weightLogDao.insertLog(
                WeightLogEntity(date = date, weight = weight, calories = calories)
            )
        }
    }

    fun removeLastLog() {
        viewModelScope.launch {
            weightLogDao.deleteLastLog()
        }
    }
}
