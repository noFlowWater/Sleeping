package com.dacslab.android.sleeping.wear.model

// Acc 센서 데이터 정의 - 측정 시작부터 연속적인 ID 포함
data class HrMeasurement (
    val id: Int,
    val timestamp: Long,
    val heartRate: Int,
    val heartRateStatus: Int,
    val ibiList: List<Int>,
    val ibiStatusList: List<Int>
) {

}