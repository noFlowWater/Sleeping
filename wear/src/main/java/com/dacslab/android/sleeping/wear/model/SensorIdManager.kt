package com.dacslab.android.sleeping.wear.model

import android.util.Log
import java.util.concurrent.atomic.AtomicInteger

/**
 * 센서 데이터 ID 관리자
 * 측정 시작부터 연속적인 ID를 부여하는 전역 관리자
 */
object SensorIdManager {
    private var accIdCounter = AtomicInteger(0)
    private var ppgIdCounter = AtomicInteger(0)
    private var hrIdCounter = AtomicInteger(0)
    
    // 측정 세션 상태
    private var isSessionActive = false
    private var sessionStartTime = 0L
    
    /**
     * 측정 시작 - ID 카운터 초기화
     */
    fun startMeasurementSession() {
        accIdCounter.set(0)
        ppgIdCounter.set(0)
        hrIdCounter.set(0)
        isSessionActive = true
        sessionStartTime = System.currentTimeMillis()
        
        Log.i("SensorIdManager", "🚀 측정 세션 시작 - ID 카운터 초기화 (ACC: 0, PPG: 0, HR: 0)")
    }
    
    /**
     * 측정 중단 - 세션 종료
     */
    fun stopMeasurementSession() {
        val sessionDuration = System.currentTimeMillis() - sessionStartTime
        val finalAccCount = accIdCounter.get()
        val finalPpgCount = ppgIdCounter.get()
        val finalHrCount = hrIdCounter.get()
        
        isSessionActive = false
        
        Log.i("SensorIdManager", "🛑 측정 세션 종료 - 총 ACC: ${finalAccCount}개, PPG: ${finalPpgCount}개, HR: ${finalHrCount}개, 지속시간: ${sessionDuration}ms")
    }
    
    /**
     * 다음 ACC ID 발급
     */
    fun getNextAccId(): Int {
        if (!isSessionActive) {
            Log.w("SensorIdManager", "⚠️ 측정 세션이 비활성화 상태에서 ACC ID 요청")
            return -1
        }
        
        val nextId = accIdCounter.incrementAndGet()
//        Log.d("SensorIdManager", "ACC ID 발급: $nextId")
        return nextId
    }
    
    /**
     * 다음 PPG ID 발급
     */
    fun getNextPpgId(): Int {
        if (!isSessionActive) {
            Log.w("SensorIdManager", "⚠️ 측정 세션이 비활성화 상태에서 PPG ID 요청")
            return -1
        }
        
        val nextId = ppgIdCounter.incrementAndGet()
//        Log.d("SensorIdManager", "PPG ID 발급: $nextId")
        return nextId
    }

    /**
     * 다음 HR ID 발급
     */
    fun getNextHrId(): Int {
        if (!isSessionActive) {
            Log.w("SensorIdManager", "⚠️ 측정 세션이 비활성화 상태에서 HR ID 요청")
            return -1
        }

        val nextId = hrIdCounter.incrementAndGet()
//        Log.d("SensorIdManager", "HR ID 발급: $nextId")
        return nextId
    }
    
    /**
     * 현재 상태 조회
     */
    fun getCurrentState(): String {
        return "세션활성: $isSessionActive, ACC: ${accIdCounter.get()}, PPG: ${ppgIdCounter.get()}, HR: ${hrIdCounter.get()}"
    }
    
    /**
     * 세션 활성화 상태 확인
     */
    fun isSessionActive(): Boolean = isSessionActive
}