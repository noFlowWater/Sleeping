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

// Ppg 센서 데이터를 수집하는 리스너
class PpgTrackerEventListener(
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

    // ppg 데이터를 전송하기 위해 Object -> Json으로 직렬화 (연속적인 ID 부여)
    private fun convertDataPointsToSensorDataList(dataPoints: List<DataPoint>): List<PpgMeasurement> {
        val ppgDataWithIds = dataPoints.map { dataPoint ->
            val id = SensorIdManager.getNextPpgId()
            PpgMeasurement(
                id = id,
                timestamp = dataPoint.timestamp,
                ppgIR = dataPoint.getValue(ValueKey.PpgSet.PPG_IR),
                ppgR = dataPoint.getValue(ValueKey.PpgSet.PPG_RED),
                ppgG = dataPoint.getValue(ValueKey.PpgSet.PPG_GREEN),
                statusIR = dataPoint.getValue(ValueKey.PpgSet.IR_STATUS),
                statusR = dataPoint.getValue(ValueKey.PpgSet.RED_STATUS),
                statusG = dataPoint.getValue(ValueKey.PpgSet.GREEN_STATUS),
            )
        }
        
        if (ppgDataWithIds.isNotEmpty()) {
            Log.d("PpgTrackerEventListener", "PPG 데이터 변환 완료: ${ppgDataWithIds.size}개 (ID: ${ppgDataWithIds.first().id}~${ppgDataWithIds.last().id})")
        }
        
        return ppgDataWithIds
    }

    // 센서 데이터 전송 서비스로 데이터 전달
    private fun sendDataToService(data: List<PpgMeasurement>) {
        val intent = Intent(context, SensorDataSendService::class.java).apply {
            putExtra("SENSOR_TYPE", "PPG")
            putExtra("DATA", gson.toJson(data))
        }
        context.startService(intent)
    }
}