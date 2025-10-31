package com.dacslab.android.sleeping

import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import com.dacslab.android.sleeping.wear.view.MainActivity
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService

// 폰 -> 워치로 켜지는 동작을 요청하기 위한 서비스
class WearListenerService: WearableListenerService() {
    override fun onMessageReceived(message: MessageEvent) {
        if(message.path == "/wake") {
            Log.i("Wearable", "성공!")
            bringAppToForeground()
        }
    }

    // 워치 앱 실행
    private fun bringAppToForeground() {
        val intent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (intent != null) {
            Log.d(TAG, "앱을 포그라운드로 이동")
            ContextCompat.startActivity(this, intent, null)
        } else {
            Log.e(TAG, "앱 실행 인텐트를 찾을 수 없음, 대신 새로 시작")
            startMainActivity()
        }
    }

    private fun startMainActivity() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ContextCompat.startActivity(this, intent, null)
    }

    companion object {
        private const val TAG = "WearableService"
    }
}