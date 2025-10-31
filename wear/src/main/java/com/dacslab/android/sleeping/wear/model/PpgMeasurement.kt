package com.dacslab.android.sleeping.wear.model

// Ppg 센서 데이터 정의 - 측정 시작부터 연속적인 ID 포함
data class PpgMeasurement (
    val id: Int,
    val timestamp: Long,
    val ppgIR: Int,
    val ppgR: Int,
    val ppgG: Int,
    val statusIR: Int,
    val statusR: Int,
    val statusG: Int
) {
}