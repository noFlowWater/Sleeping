package com.dacslab.android.sleeping.wear.model

import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import com.dacslab.android.sleeping.SensorDataSendService
import com.google.gson.Gson
import com.samsung.android.service.health.tracking.HealthTracker
import com.samsung.android.service.health.tracking.data.DataPoint
import com.samsung.android.service.health.tracking.data.ValueKey

// Acc 센서 데이터를 수집하는 리스너
class AccTrackerEventListener(
    private val context: Context
) : HealthTracker.TrackerEventListener {
    private val gson = Gson()

    // 센서 데이터를 받으면 전송 로직 실행
    override fun onDataReceived(dataPoints: List<DataPoint>) {
        val data = convertDataPointsToSensorDataList(dataPoints)
        sendDataToService(data)
    }

    override fun onFlushCompleted() {
        Toast.makeText(context, "Flush completed", Toast.LENGTH_SHORT).show()
    }

    override fun onError(trackerError: HealthTracker.TrackerError) {
        val message = when (trackerError) {
            HealthTracker.TrackerError.PERMISSION_ERROR -> "Permissions Check Failed"
            HealthTracker.TrackerError.SDK_POLICY_ERROR -> "SDK Policy Denied"
            else -> "Unknown Error"
        }
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    // acc 데이터를 전송하기 위해 Object -> Json으로 직렬화 (연속적인 ID 부여)
    private fun convertDataPointsToSensorDataList(dataPoints: List<DataPoint>): List<AccMeasurement> {
        val accDataWithIds = dataPoints.map { dataPoint ->
            val id = SensorIdManager.getNextAccId()
            AccMeasurement(
                id = id,
                timestamp = dataPoint.timestamp,
                accX = dataPoint.getValue(ValueKey.AccelerometerSet.ACCELEROMETER_X),
                accY = dataPoint.getValue(ValueKey.AccelerometerSet.ACCELEROMETER_Y),
                accZ = dataPoint.getValue(ValueKey.AccelerometerSet.ACCELEROMETER_Z),
            )
        }
        
        if (accDataWithIds.isNotEmpty()) {
            Log.d("AccTrackerEventListener", "ACC 데이터 변환 완료: ${accDataWithIds.size}개 (ID: ${accDataWithIds.first().id}~${accDataWithIds.last().id})")
        }
        
        return accDataWithIds
    }

    // 센서 데이터 전송 서비스로 데이터 전달
    private fun sendDataToService(data: List<AccMeasurement>) {
        val intent = Intent(context, SensorDataSendService::class.java).apply {
            putExtra("SENSOR_TYPE", "ACC")
            putExtra("DATA", gson.toJson(data))
        }
        context.startService(intent)
    }
}
