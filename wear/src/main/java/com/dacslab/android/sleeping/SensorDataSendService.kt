package com.dacslab.android.sleeping

import android.annotation.SuppressLint
import android.app.*
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.dacslab.android.sleeping.wear.model.AccMeasurement
import com.dacslab.android.sleeping.wear.model.PpgMeasurement
import com.dacslab.android.sleeping.wear.model.HrMeasurement
import com.dacslab.android.sleeping.wear.model.SensorData
import com.dacslab.android.sleeping.wear.model.MeasurementState
import com.dacslab.android.sleeping.wear.model.TransmissionStats
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.*
import java.util.concurrent.ConcurrentLinkedQueue

// 워치 -> 폰 센서 데이터 전송을 위한 서비스
class SensorDataSendService : Service() {
    companion object {
        const val ACTION_UPDATE_STATE = "UPDATE_STATE"
        const val EXTRA_STATE = "EXTRA_STATE"
        private const val NOTIFICATION_ID = 1
    }

    private val CHANNEL_ID = "SensorServiceChannel"
    private val gson = Gson()
    private val scope = CoroutineScope(Dispatchers.IO)
    private val accQueue: ConcurrentLinkedQueue<List<AccMeasurement>> = ConcurrentLinkedQueue()
    private val ppgQueue: ConcurrentLinkedQueue<List<PpgMeasurement>> = ConcurrentLinkedQueue()
    private val hrQueue: ConcurrentLinkedQueue<List<HrMeasurement>> = ConcurrentLinkedQueue()
    private val hrTempQueue = ConcurrentLinkedQueue<List<HrMeasurement>>()
    private val syncQueue: ConcurrentLinkedQueue<SensorData> = ConcurrentLinkedQueue()

    // 상태 관리
    private var currentState = MeasurementState.IDLE
    private var transmissionStats = TransmissionStats()

    @SuppressLint("ForegroundServiceType")
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(1, getNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            when (it.action) {
                ACTION_UPDATE_STATE -> {
                    // MainActivity에서 상태 업데이트 요청
                    val stateName = it.getStringExtra(EXTRA_STATE)
                    stateName?.let { name ->
                        try {
                            val newState = MeasurementState.valueOf(name)
                            updateState(newState)
                        } catch (e: IllegalArgumentException) {
                            Log.e("SensorService", "잘못된 상태값: $name", e)
                        }
                    }
                }
                else -> {
                    // 센서 데이터 수신
                    handleIncomingData(it)
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
        Log.i("Send", "종료")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun handleIncomingData(intent: Intent) {
        // 센서 타입
        val type = intent.getStringExtra("SENSOR_TYPE") ?: return
        // 센서 데이터 내용
        val json = intent.getStringExtra("DATA") ?: return

        // 타입에 맞게 직렬화, 큐에 삽입
        when (type) {
            "ACC" -> {
                val listType = object : TypeToken<List<AccMeasurement>>() {}.type
                val accDataList: List<AccMeasurement> = gson.fromJson(json, listType)
                accQueue.add(accDataList.subList(0, 100))
                accQueue.add(accDataList.subList(100, 200))
                accQueue.add(accDataList.subList(200, 300))
                Log.d("SensorData", "ACC data count: ${accDataList.size}")
            }
            "PPG" -> {
                val listType = object : TypeToken<List<PpgMeasurement>>() {}.type
                val ppgDataList: List<PpgMeasurement> = gson.fromJson(json, listType)
                ppgQueue.add(ppgDataList.subList(0, 100))
                ppgQueue.add(ppgDataList.subList(100, 200))
                Log.d("SensorData", "PPG data count: ${ppgDataList.size}")
            }
            "HR" -> {
                val listType = object : TypeToken<List<HrMeasurement>>() {}.type
                val hrDataList: List<HrMeasurement> = gson.fromJson(json, listType)
                // HR 데이터 바로 삽입. ( 1초에 1개씩부터 ~ 10분에 600개까지 )

                val allData = hrTempQueue.flatten() + hrDataList
                hrTempQueue.clear()

                allData.chunked(4).forEach { chunk ->
                    if (chunk.size == 4) hrQueue.add(chunk)
                    else hrTempQueue.add(chunk)
                }
                Log.d("SensorData", "HR data count: ${hrDataList.size}")
            }
        }
        syncSensorData()
    }

    // 최적화된 센서 데이터 동기화 - 대기 시간 최소화
    private fun syncSensorData() {
        // 🚀 즉시 전송 가능한 데이터부터 처리
        val accList = mutableListOf<List<AccMeasurement>>()
        val ppgList = mutableListOf<List<PpgMeasurement>>()
        val hrList = mutableListOf<List<HrMeasurement>>()

        // 큐에서 모든 데이터 추출
        while (accQueue.isNotEmpty()) {
            accQueue.poll()?.let { accList.add(it) }
        }
        while (ppgQueue.isNotEmpty()) {
            ppgQueue.poll()?.let { ppgList.add(it) }
        }
        while (hrQueue.isNotEmpty()) {
            hrQueue.poll()?.let { hrList.add(it) }
        }

        // 더 적은 수의 데이터를 기준으로 매칭
        val minSize = minOf(accList.size, ppgList.size, hrList.size)

        // 매칭 가능한 데이터 즉시 sync 큐에 추가
        for (i in 0 until minSize) {
            syncQueue.add(SensorData(accList[i], ppgList[i], hrList[i]))
        }

        // 🔧 남은 데이터는 다시 큐에 넣기 (데이터 손실 방지)
        for (i in minSize until accList.size) {
            accQueue.add(accList[i])
        }
        for (i in minSize until ppgList.size) {
            ppgQueue.add(ppgList[i])
        }
        for (i in minSize until hrList.size) {
            hrQueue.add(hrList[i])
        }

        // 즉시 전송 실행
        if (syncQueue.isNotEmpty()) {
            scope.launch {
                sendSensorData()
            }
        }

        Log.d("SensorSync", "동기화 완료: 매칭=${minSize}쌍, 대기ACC=${accQueue.size}, 대기PPG=${ppgQueue.size}, 대기HR=${hrQueue.size}")
    }

    // 센서 데이터를 전송
    private fun sendSensorData() {
        if (syncQueue.isNotEmpty()) {
            val dataBatch = mutableListOf<SensorData>()
            val batchSize = minOf(5, syncQueue.size) // 최대 5개씩 배치 처리
            repeat(batchSize) {
                syncQueue.poll()?.let { dataBatch.add(it) }
            }

            if (dataBatch.isNotEmpty()) {
                // 배치 데이터를 하나로 합치기
                val mergedAccData = mutableListOf<AccMeasurement>()
                val mergedPpgData = mutableListOf<PpgMeasurement>()
                val mergedHrData = mutableListOf<HrMeasurement>()

                dataBatch.forEach { sensorData ->
                    mergedAccData.addAll(sensorData.acc)
                    mergedPpgData.addAll(sensorData.ppg)
                    mergedHrData.addAll(sensorData.hr)
                }

                val request = PutDataMapRequest.create("/sensor/data").apply {
                    val dataMap = dataMap
                    dataMap.putString("acc", gson.toJson(mergedAccData))
                    dataMap.putString("ppg", gson.toJson(mergedPpgData))
                    dataMap.putString("hr", gson.toJson(mergedHrData))
                }.asPutDataRequest().setUrgent()

                Wearable.getDataClient(applicationContext).putDataItem(request)
                    .addOnSuccessListener { uri ->
                        Log.i("Wearable", "배치 전송 성공 (${dataBatch.size}개): $uri - ACC:${mergedAccData.size}, PPG:${mergedPpgData.size}, HR:${mergedHrData.size}")

                        // 전송 통계 업데이트
                        transmissionStats = transmissionStats.copy(
                            accCount = transmissionStats.accCount + mergedAccData.size,
                            ppgCount = transmissionStats.ppgCount + mergedPpgData.size,
                            hrCount = transmissionStats.hrCount + mergedHrData.size,
                            lastTransmissionTime = System.currentTimeMillis()
                        )

                        // 알림 업데이트 (MEASURING 상태일 때만)
                        if (currentState == MeasurementState.MEASURING) {
                            updateNotification()
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.e("Wearable", "배치 전송 실패 (${dataBatch.size}개): ${e.message}", e)
                    }
            }
        }
    }

    // 백그라운드에서 실행 가능하게 하기 위한 채널 생성
    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Sensor Service Channel",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Channel for sensor data collection"
        }

        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)

        val serviceIntent = Intent(applicationContext, SensorDataSendService::class.java)
        applicationContext.startForegroundService(serviceIntent) // 백그라운드에서 실행 가능
    }

    /**
     * 측정 상태 업데이트
     */
    private fun updateState(newState: MeasurementState) {
        currentState = newState
        Log.i("SensorService", "상태 변경: ${newState.name} (${newState.getNotificationTitle()})")

        // STOPPED 상태에서는 통계 초기화
        if (newState == MeasurementState.STOPPED) {
            transmissionStats = TransmissionStats()
        }

        // 알림 업데이트
        updateNotification()
    }

    /**
     * Foreground 알림 업데이트
     */
    private fun updateNotification() {
        val notification = buildNotification()
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    /**
     * 현재 상태에 맞는 알림 생성
     */
    private fun buildNotification(): Notification {
        val title = currentState.getNotificationTitle()
        val content = buildNotificationContent()

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(currentState.getNotificationIcon())
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(currentState == MeasurementState.MEASURING) // 측정 중에만 스와이프 불가
            .build()
    }

    /**
     * 상태에 맞는 알림 내용 생성
     */
    private fun buildNotificationContent(): String {
        return when (currentState) {
            MeasurementState.IDLE -> {
                currentState.getNotificationContent()
            }
            MeasurementState.MEASURING -> {
                if (transmissionStats.accCount > 0 || transmissionStats.ppgCount > 0 || transmissionStats.hrCount > 0) {
                    transmissionStats.toDisplayString()
                } else {
                    currentState.getNotificationContent()
                }
            }
            MeasurementState.STOPPED -> {
                val lastTime = transmissionStats.getLastTransmissionText()
                if (lastTime != null) {
                    "${currentState.getNotificationContent()} (마지막: $lastTime)"
                } else {
                    currentState.getNotificationContent()
                }
            }
        }
    }

    /**
     * 초기 알림 생성 (onCreate에서 사용)
     */
    private fun getNotification(): Notification {
        return buildNotification()
    }
}
