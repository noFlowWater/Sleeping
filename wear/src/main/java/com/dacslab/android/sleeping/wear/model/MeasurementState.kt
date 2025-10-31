package com.dacslab.android.sleeping.wear.model

import com.dacslab.android.sleeping.R

/**
 * 센서 측정 상태를 나타내는 Enum
 */
enum class MeasurementState {
    IDLE,       // 대기 중 (시작 전 또는 완전 종료)
    MEASURING,  // 측정 중 (센서 데이터 수집 및 전송)
    STOPPED;    // 중지됨 (사용자가 중단 버튼 클릭)

    /**
     * 상태에 따른 알림 제목 반환
     */
    fun getNotificationTitle(): String {
        return when (this) {
            IDLE -> "센서 대기 중"
            MEASURING -> "센서 측정 중"
            STOPPED -> "센서 중지됨"
        }
    }

    /**
     * 상태에 따른 알림 기본 내용 반환
     */
    fun getNotificationContent(): String {
        return when (this) {
            IDLE -> "시작 버튼을 눌러 측정을 시작하세요"
            MEASURING -> "센서 데이터를 수집하고 있습니다"
            STOPPED -> "측정이 중지되었습니다"
        }
    }

    /**
     * 상태에 따른 알림 아이콘 반환
     */
    fun getNotificationIcon(): Int {
        return R.drawable.splash_icon
    }
}

/**
 * 센서 데이터 전송 통계를 관리하는 데이터 클래스
 */
data class TransmissionStats(
    val accCount: Int = 0,
    val ppgCount: Int = 0,
    val hrCount: Int = 0,
    val lastTransmissionTime: Long? = null
) {
    /**
     * 통계를 한 줄 문자열로 변환
     */
    fun toDisplayString(): String {
        return "전송: ACC ${accCount}개, PPG ${ppgCount}개, HR ${hrCount}개"
    }

    /**
     * 마지막 전송 시간을 "N초 전" 형식으로 반환
     */
    fun getLastTransmissionText(): String? {
        return lastTransmissionTime?.let {
            val elapsedSeconds = (System.currentTimeMillis() - it) / 1000
            "${elapsedSeconds}초 전"
        }
    }
}