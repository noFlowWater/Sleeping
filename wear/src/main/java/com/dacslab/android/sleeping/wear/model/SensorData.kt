package com.dacslab.android.sleeping.wear.model

import java.io.Serializable

// 센서 데이터를 워치 -> 폰으로 전송할 때의 데이터 형식
// 각 센서 데이터는 측정 시작부터 연속적으로 부여된 ID를 포함
data class SensorData (
    val acc: List<AccMeasurement>,
    val ppg: List<PpgMeasurement>,
    val hr: List<HrMeasurement>,
) : Serializable