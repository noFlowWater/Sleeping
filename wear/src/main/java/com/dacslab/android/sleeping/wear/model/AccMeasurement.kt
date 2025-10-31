package com.dacslab.android.sleeping.wear.model

// Acc 센서 데이터 정의 - 측정 시작부터 연속적인 ID 포함
data class AccMeasurement (
    val id: Int,
    val timestamp: Long,
    val accX: Int,
    val accY: Int,
    val accZ: Int
) {

}