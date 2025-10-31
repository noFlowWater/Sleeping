package com.dacslab.android.sleeping.wear.view

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.core.app.ActivityCompat
import com.dacslab.android.sleeping.wear.model.AccTrackerEventListener
import com.dacslab.android.sleeping.wear.model.PpgTrackerEventListener
import com.dacslab.android.sleeping.wear.model.HrTrackerEventListener
import com.dacslab.android.sleeping.wear.viewmodel.MainViewModel
import com.google.android.gms.wearable.Wearable

import com.samsung.android.service.health.tracking.ConnectionListener
import com.samsung.android.service.health.tracking.HealthTracker
import com.samsung.android.service.health.tracking.HealthTrackerException
import com.samsung.android.service.health.tracking.HealthTrackingService
import com.samsung.android.service.health.tracking.data.HealthTrackerType
import com.samsung.android.service.health.tracking.data.PpgType
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.net.toUri
import com.dacslab.android.sleeping.SensorDataSendService
import com.dacslab.android.sleeping.wear.model.MeasurementState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<MainViewModel>()
    private lateinit var healthTrackingService: HealthTrackingService
    private lateinit var serviceIntent: Intent
    private lateinit var accTrackerEventListener: AccTrackerEventListener
    private lateinit var ppgTrackerEventListener: PpgTrackerEventListener
    private lateinit var hrTrakerEventListener: HrTrackerEventListener
    private var accelTracker: HealthTracker? = null
    private var ppgTracker: HealthTracker? = null
    private var hrTracker: HealthTracker? = null
    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    // 삼성 헬스와의 연결을 관리하는 리스너
    private val connectionListener = object : ConnectionListener {
        override fun onConnectionSuccess() {
            Toast.makeText(this@MainActivity, "Connected to Health Platform", Toast.LENGTH_SHORT).show()
            checkCapabilities()
        }

        override fun onConnectionEnded() {
            Toast.makeText(this@MainActivity, "Disconnected from Health Platform", Toast.LENGTH_SHORT).show()
        }

        override fun onConnectionFailed(e: HealthTrackerException) {
            if (e.errorCode == HealthTrackerException.OLD_PLATFORM_VERSION ||
                e.errorCode == HealthTrackerException.PACKAGE_NOT_INSTALLED
            ) {
                Toast.makeText(
                    this@MainActivity,
                    "Health Platform version is outdated or not installed",
                    Toast.LENGTH_LONG
                ).show()
                e.resolve(this@MainActivity)
            }
        }
    }

    // 데이터 접근 등, 앱 자체의 권한 허용 여부 확인
    private fun checkPermissions() {
        val permissions = arrayOf(
            Manifest.permission.BODY_SENSORS,
            Manifest.permission.ACTIVITY_RECOGNITION
        )

        val deniedPermissions = permissions.filter {
            ActivityCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_DENIED
        }

        if (deniedPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, deniedPermissions.toTypedArray(), 0)
        }
    }

    // 센서를 사용할 수 있는 기기인지 확인
    private fun checkCapabilities() {
        coroutineScope.launch {
            val availableTrackers = withContext(Dispatchers.IO) {
                healthTrackingService.trackingCapability.supportHealthTrackerTypes
            }

            if (HealthTrackerType.ACCELEROMETER_CONTINUOUS !in availableTrackers || HealthTrackerType.PPG_CONTINUOUS !in availableTrackers || HealthTrackerType.HEART_RATE_CONTINUOUS !in availableTrackers) {
                Toast.makeText(this@MainActivity, "Accelerometer or PPG Tracking not supported on device", Toast.LENGTH_LONG).show()
                return@launch
            }

            addTracker()
        }
    }

    // 센서 데이터를 추적하는 트래커 추가
    private fun addTracker() {
        accelTracker?.unsetEventListener()
        ppgTracker?.unsetEventListener()
        hrTracker?.unsetEventListener()
        accelTracker = null
        ppgTracker = null
        hrTracker = null

        accelTracker = healthTrackingService.getHealthTracker(HealthTrackerType.ACCELEROMETER_CONTINUOUS)
        ppgTracker = healthTrackingService.getHealthTracker(HealthTrackerType.PPG_CONTINUOUS, setOf(PpgType.IR, PpgType.RED, PpgType.GREEN))
        hrTracker = healthTrackingService.getHealthTracker(HealthTrackerType.HEART_RATE_CONTINUOUS)
    }

    // Service에 측정 상태 전달
    private fun updateServiceState(state: MeasurementState) {
        val intent = Intent(this, SensorDataSendService::class.java).apply {
            action = SensorDataSendService.ACTION_UPDATE_STATE
            putExtra(SensorDataSendService.EXTRA_STATE, state.name)
        }
        startService(intent)
        Log.d("MainActivity", "Service 상태 업데이트: ${state.name}")
    }

    // 트래킹 여부를 on, off함
    private fun toggleTracking() {
        if (accelTracker == null) {
            Toast.makeText(this, "Tracker not initialized", Toast.LENGTH_SHORT).show()
            return
        }
        if (ppgTracker == null) {
            Toast.makeText(this, "Tracker2 not initialized", Toast.LENGTH_SHORT).show()
            return
        }
        if (hrTracker == null) {
            Toast.makeText(this, "Tracker3 not initialized", Toast.LENGTH_SHORT).show()
            return
        }
        if (viewModel.isMeasuring.value) {
            // 중지
            accelTracker?.unsetEventListener()
            ppgTracker?.unsetEventListener()
            hrTracker?.unsetEventListener()
            viewModel.updateIsMeasuring(false)

            // Service에 STOPPED 상태 전달
            updateServiceState(MeasurementState.STOPPED)
        } else {
            // 시작
            accelTracker?.setEventListener(accTrackerEventListener)
            ppgTracker?.setEventListener(ppgTrackerEventListener)
            hrTracker?.setEventListener(hrTrakerEventListener)
            viewModel.updateIsMeasuring(true)

            // Service에 MEASURING 상태 전달
            updateServiceState(MeasurementState.MEASURING)
        }
    }

    // 어플리케이션 실행 시 동작
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 이전에 남아 있던 데이터 삭제
        Wearable.getDataClient(applicationContext).deleteDataItems("wear://*/sensor".toUri())
            .addOnSuccessListener {
                Log.d("Wearable", "데이터 삭제 완료")
            }

        // ppg, acc 센서 트래커 등록
        ppgTrackerEventListener = PpgTrackerEventListener(this)
        accTrackerEventListener = AccTrackerEventListener(this)
        hrTrakerEventListener = HrTrackerEventListener(this)

        // 데이터 접근 가능 여부 확인
        checkPermissions()

        // 삼성 헬스 연결
        healthTrackingService = HealthTrackingService(connectionListener, applicationContext)
        healthTrackingService.connectService()

        // Service 시작 및 초기 상태를 IDLE로 설정
        serviceIntent = Intent(applicationContext, SensorDataSendService::class.java)
        applicationContext.startService(serviceIntent)
        updateServiceState(MeasurementState.IDLE)

        setContent {
            MainScreen(
                measurementText = viewModel.measurementText.collectAsState().value,
                isMeasuring = viewModel.isMeasuring.collectAsState().value,
                onStartStopClick = { toggleTracking() }
            )
        }
    }

    override fun onDestroy() {
        accelTracker?.unsetEventListener()
        ppgTracker?.unsetEventListener()
        hrTracker?.unsetEventListener()
        healthTrackingService.disconnectService()
        applicationContext.stopService(serviceIntent)

        Wearable.getDataClient(applicationContext).deleteDataItems("wear://*/sensor".toUri())
            .addOnSuccessListener {
                Log.d("Wearable", "데이터 삭제 완료")
            }

        super.onDestroy()
    }
}