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
import kotlinx.coroutines.CancellationException

data class WeightLog(val date: String, val weight: Float?, val calories: Int?)

class WeightLossViewModel(application: Application) : AndroidViewModel(application) {

    private val weightLogDao = AppDatabase.getDatabase(application).weightLogDao()

    private val _analysisText = MutableLiveData<String>().apply {
        value = "The chart compares logged weight and calorie intake. The dashed line is a simple projection, not an assessment of intake accuracy."
    }
    val analysisText: LiveData<String> = _analysisText

    val weightLogs: LiveData<MutableList<WeightLog>> = weightLogDao.getAllLogs()
        .map { entities ->
            entities.map { WeightLog(it.date, it.weight, it.calories) }.toMutableList()
        }
        .asLiveData()

    fun addWeightLog(date: String, weight: Float?, calories: Int?, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                weightLogDao.insertLog(WeightLogEntity(date = date, weight = weight, calories = calories))
                onResult(true)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                onResult(false)
            }
        }
    }

    fun removeLastLog(onResult: (Int?) -> Unit) {
        viewModelScope.launch {
            try {
                onResult(weightLogDao.deleteLastLog())
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                onResult(null)
            }
        }
    }
}
