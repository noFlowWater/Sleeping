package com.dacslab.android.sleeping.wear.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import com.dacslab.android.sleeping.wear.model.SensorIdManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject


@HiltViewModel
class MainViewModel @Inject constructor() : ViewModel() {

    private val _measurementText = MutableStateFlow("")
    val measurementText = _measurementText.asStateFlow()

    private val _isMeasuring = MutableStateFlow(false)
    val isMeasuring = _isMeasuring.asStateFlow()

    fun updateIsMeasuring(measuring: Boolean) {
        _isMeasuring.value = measuring
        
        // 측정 시작/중단 시 ID 관리자 제어
        if (measuring) {
            SensorIdManager.startMeasurementSession()
            Log.i("MainViewModel", "🚀 측정 시작 - ID 부여 시작")
        } else {
            SensorIdManager.stopMeasurementSession()
            Log.i("MainViewModel", "🛑 측정 중단 - ID 부여 중단")
        }
    }
    
    /**
     * 현재 ID 상태 조회
     */
    fun getCurrentIdState(): String {
        return SensorIdManager.getCurrentState()
    }
}