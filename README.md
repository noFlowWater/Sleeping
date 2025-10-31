# Sleeping - 수면 추적 안드로이드 애플리케이션

스마트워치 센서를 활용한 건강 모니터링 및 수면 추적 애플리케이션입니다. 스마트폰과 스마트워치 간의 데이터 동기화를 통해 실시간 센서 데이터를 수집하고 분석합니다.

## 목차
- [프로젝트 개요](#프로젝트-개요)
- [시스템 요구사항](#시스템-요구사항)
- [프로젝트 구조](#프로젝트-구조)
- [기술 스택](#기술-스택)
- [설치 및 빌드](#설치-및-빌드)
- [환경 설정](#환경-설정)
- [아키텍처](#아키텍처)
- [주요 컴포넌트](#주요-컴포넌트)
- [데이터 플로우](#데이터-플로우)
- [API 문서](#api-문서)
- [권한 요구사항](#권한-요구사항)
- [개발 가이드](#개발-가이드)
- [트러블슈팅](#트러블슈팅)

---

## 프로젝트 개요

### 애플리케이션 정보
- **패키지명**: `com.dacslab.android.sleeping`
- **버전**: 1.0 (versionCode: 1)
- **최소 SDK**: 29 (Android 10)
- **타겟 SDK**: 34 (Android 14)
- **프로젝트 규모**: 245개 Kotlin 파일, 450MB

### 주요 기능
- 스마트워치 센서 데이터 실시간 수집 (ACC, PPG, HR)
- 폰-워치 간 자동 데이터 동기화 (Wearable API)
- 로컬 데이터베이스 캐싱 (Room DB)
- 백그라운드 서버 전송 (WorkManager)
- JWT 기반 사용자 인증
- 수면 데이터 분석 및 시각화
- 이벤트 기반 상태 머신 관리

---

## 시스템 요구사항

### 개발 환경
- **Android Studio**: Hedgehog (2023.1.1) 이상 권장
- **JDK**: 1.8 (Java 8)
- **Gradle**: 8.0 이상
- **Kotlin**: 1.9.0 이상

### 디바이스 요구사항
- **스마트폰**: Android 10 (API 29) 이상
- **스마트워치**: Wear OS, Samsung Health Sensor API 지원 필수
  - Samsung Galaxy Watch 4 이상 권장
  - Samsung Health Sensor API v1.3.0 필요

### 필수 하드웨어 피처
- Bluetooth (데이터 동기화)
- Body Sensors (심박수, PPG)
- Accelerometer (가속도계)
- 인터넷 연결 (서버 전송)

---

## 프로젝트 구조

```
MobileWatchApp/
├── mobile/                          # 스마트폰 앱 모듈
│   ├── src/main/
│   │   ├── java/com/dacslab/android/sleeping/
│   │   │   ├── view/                # UI 레이어 (Compose)
│   │   │   │   ├── main/            # MainActivity
│   │   │   │   ├── auth/            # 로그인/회원가입
│   │   │   │   ├── home/            # 홈 화면들
│   │   │   │   │   ├── Home.kt
│   │   │   │   │   ├── Guide.kt
│   │   │   │   │   ├── Measurement.kt
│   │   │   │   │   ├── Profile.kt
│   │   │   │   │   └── ...
│   │   │   │   └── resultshow/      # 결과 조회 화면
│   │   │   ├── viewmodel/           # ViewModel 레이어
│   │   │   │   ├── AuthViewModel.kt
│   │   │   │   ├── UserViewModel.kt
│   │   │   │   └── SharedSessionManager.kt
│   │   │   ├── model/               # 데이터 레이어
│   │   │   │   ├── db/              # Room Database
│   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   └── Converters.kt
│   │   │   │   ├── dao/             # Data Access Objects
│   │   │   │   │   ├── MeasurementDao.kt
│   │   │   │   │   └── TransmissionBatchDao.kt
│   │   │   │   ├── entity/          # Room Entities
│   │   │   │   │   ├── AccMeasurementEntity.kt
│   │   │   │   │   ├── HrMeasurementEntity.kt
│   │   │   │   │   ├── PpgMeasurementEntity.kt
│   │   │   │   │   └── TransmissionBatchEntity.kt
│   │   │   │   ├── repository/      # Repository Pattern
│   │   │   │   │   ├── AuthRepository.kt
│   │   │   │   │   ├── MeasurementRepository.kt
│   │   │   │   │   └── TransmissionRepository.kt
│   │   │   │   ├── network/         # Retrofit API
│   │   │   │   │   ├── AuthApiService.kt
│   │   │   │   │   ├── UserApiService.kt
│   │   │   │   │   ├── SensorApiService.kt
│   │   │   │   │   └── AuthInterceptor.kt
│   │   │   │   ├── source/          # 데이터 소스
│   │   │   │   │   ├── local/       # SharedPreferences
│   │   │   │   │   └── remote/      # Remote API
│   │   │   │   └── di/              # Hilt DI 모듈
│   │   │   │       └── AppModule.kt
│   │   │   ├── core/                # 비즈니스 로직
│   │   │   │   ├── event/           # 이벤트 시스템
│   │   │   │   │   ├── DataEvent.kt
│   │   │   │   │   ├── DataEventManager.kt
│   │   │   │   │   └── DataThresholdManager.kt
│   │   │   │   ├── state/           # 상태 머신
│   │   │   │   │   ├── MeasurementState.kt
│   │   │   │   │   ├── MeasurementEvent.kt
│   │   │   │   │   └── MeasurementStateMachine.kt
│   │   │   │   └── transmission/    # 전송 관리
│   │   │   │       ├── DataTransmissionWorker.kt
│   │   │   │       └── TransmissionScheduler.kt
│   │   │   ├── PhoneListenerService.kt      # Wearable 데이터 리스너
│   │   │   ├── SmartMonitoringService.kt    # 메인 모니터링 서비스
│   │   │   ├── MyApp.kt                     # Application 클래스
│   │   │   └── Navigation.kt                # Compose Navigation
│   │   ├── AndroidManifest.xml
│   │   └── res/
│   └── build.gradle.kts
│
├── wear/                            # 스마트워치 앱 모듈
│   ├── src/main/
│   │   ├── java/com/dacslab/android/sleeping/
│   │   │   ├── wear/
│   │   │   │   ├── view/
│   │   │   │   │   ├── MainActivity.kt
│   │   │   │   │   └── MainScreen.kt
│   │   │   │   ├── viewmodel/
│   │   │   │   │   └── MainViewModel.kt
│   │   │   │   └── model/
│   │   │   │       ├── AccMeasurement.kt
│   │   │   │       ├── HrMeasurement.kt
│   │   │   │       ├── PpgMeasurement.kt
│   │   │   │       ├── SensorIdManager.kt
│   │   │   │       ├── AccTrackerEventListener.kt
│   │   │   │       ├── HrTrackerEventListener.kt
│   │   │   │       └── PpgTrackerEventListener.kt
│   │   │   ├── SensorDataSendService.kt     # 센서 데이터 수집/전송
│   │   │   ├── WearListenerService.kt       # 폰으로부터 메시지 수신
│   │   │   └── SleepingApplication.kt       # Application 클래스
│   │   ├── AndroidManifest.xml
│   │   └── res/
│   ├── libs/
│   │   └── 1.3.0/libs/              # Samsung Health Sensor API
│   └── build.gradle.kts
│
├── build.gradle.kts                 # Root 빌드 설정
├── settings.gradle.kts              # 모듈 설정
├── gradle.properties                # Gradle 속성
└── README.md                        # 본 문서
```

---

## 기술 스택

### UI 프레임워크
- **Jetpack Compose**: 선언적 UI 프레임워크
  - `compose-bom:2024.09.00` - BOM을 통한 버전 관리
  - Material Design 3 (스마트폰)
  - Wear Compose v1.4.0 (스마트워치)
- **Navigation Compose**: 화면 네비게이션 관리 (v2.8.0)

### 아키텍처 컴포넌트
- **ViewModel**: UI 상태 관리
- **LiveData & StateFlow**: 반응형 데이터 스트림
- **Room Database**: 로컬 데이터 영속화 (v2.6.1)
- **WorkManager**: 백그라운드 작업 스케줄링 (v2.9.0)

### 네트워킹
- **Retrofit**: HTTP 클라이언트 (v2.11.0)
- **OkHttp3**: 네트워크 계층
  - `AuthInterceptor`: 자동 토큰 관리
- **Gson**: JSON 직렬화/역직렬화 (v2.11.0)

### 의존성 주입
- **Dagger Hilt**: DI 프레임워크 (v2.51.1)
- **Hilt Navigation Compose**: Navigation과의 통합

### 비동기 처리
- **Kotlin Coroutines**: 비동기 프로그래밍 기반
  - `kotlinx-coroutines-core`
  - `kotlinx-coroutines-android`
- **Mutex**: 동시성 제어

### 웨어러블 & 센서
- **Google Play Services Wearable**: 폰-워치 통신
- **Samsung Health Sensor API v1.3.0**: 센서 데이터 수집
  - Accelerometer (가속도계)
  - PPG (광학 심박수)
  - Heart Rate (심박수)

### 기타
- **LocalBroadcastManager**: 컴포넌트 간 통신
- **Kotlin Reflect**: 리플렉션 지원
- **AndroidX Core KTX**: Kotlin 확장 함수

---

## 설치 및 빌드

### 1. 저장소 클론
```bash
git clone <repository-url>
cd MobileWatchApp
```

### 2. 사전 준비사항

#### Samsung Health Sensor API 설치
1. Samsung 개발자 계정 생성 ([developer.samsung.com](https://developer.samsung.com))
2. Health Sensor SDK 다운로드
3. `wear/libs/1.3.0/libs/` 경로에 AAR 파일 배치
   ```
   wear/libs/1.3.0/libs/samsung-health-sensor-api-v1.3.0.aar
   ```

#### local.properties 설정
보안을 위해 민감한 정보는 `local.properties` 파일로 관리합니다.

1. **`local.properties.template` 파일을 복사하여 `local.properties` 생성**:
   ```bash
   cp local.properties.template local.properties
   ```

2. **`local.properties` 파일 편집** (실제 값으로 채우기):
   ```properties
   # Android SDK 경로 (자동으로 설정되어 있을 수 있음)
   sdk.dir=/Users/username/Library/Android/sdk

   # 백엔드 API URL
   BASE_URL=http://your-server-url:port

   # Android Keystore 설정 (앱 서명용)
   KEYSTORE_FILE=/path/to/your/keystore.jks
   KEYSTORE_PASSWORD=your_keystore_password
   KEY_ALIAS=your_key_alias
   KEY_PASSWORD=your_key_password
   ```

3. **중요**: `local.properties` 파일은 이미 `.gitignore`에 포함되어 있어 git에 커밋되지 않습니다.

4. **팀 멤버와 공유**: 새로운 개발자는 `local.properties.template` 파일을 참고하여 자신의 `local.properties`를 생성해야 합니다.

### 3. 환경별 설정 (선택사항)
개발/스테이징/프로덕션 환경별로 다른 설정이 필요한 경우:
```properties
# local.properties
BASE_URL=http://localhost:8080          # 로컬 개발
# BASE_URL=https://dev-api.example.com  # 개발 서버
# BASE_URL=https://api.example.com      # 프로덕션
```

### 4. 빌드

#### Android Studio에서 빌드
1. Android Studio에서 프로젝트 열기
2. Gradle 동기화 완료 대기
3. **Build > Make Project** 실행
4. 디바이스 연결 후 **Run** (Shift+F10)

#### 명령줄 빌드
```bash
# Debug 빌드
./gradlew assembleDebug

# Release 빌드
./gradlew assembleRelease

# 모든 모듈 빌드
./gradlew build

# 클린 빌드
./gradlew clean build
```

#### APK 설치
```bash
# 스마트폰 앱 설치
adb install mobile/build/outputs/apk/debug/mobile-debug.apk

# 스마트워치 앱 설치 (watch가 연결된 상태)
adb -s <watch-device-id> install wear/build/outputs/apk/debug/wear-debug.apk
```

---

## 환경 설정

### API 서버 설정

#### 기본 서버 URL
`BuildConfig.BASE_URL`을 통해 접근하며, `local.properties` 파일에서 설정한 값을 사용합니다.

#### 환경별 설정
`local.properties` 파일에서 환경에 맞는 URL을 설정하세요:
```properties
# 개발 환경
BASE_URL=http://localhost:8080

# 또는 프로덕션 환경
# BASE_URL=https://api.your-domain.com
```

### ProGuard 설정 (Release)
`mobile/proguard-rules.pro` 파일:
```proguard
# Retrofit
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Gson
-keepattributes Signature
-keep class com.dacslab.android.sleeping.model.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
```

### Room Database 마이그레이션
현재 버전: **v5** (Destructive migration 사용)

새 엔티티 추가 시:
```kotlin
@Database(
    entities = [
        AccMeasurementEntity::class,
        PpgMeasurementEntity::class,
        HrMeasurementEntity::class,
        TransmissionBatchEntity::class,
        YourNewEntity::class  // 추가
    ],
    version = 6,  // 버전 증가
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    // Migration 정의
    companion object {
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 마이그레이션 로직
            }
        }
    }
}
```

---

## 아키텍처

### 전체 아키텍처 패턴
본 프로젝트는 **Clean Architecture**와 **MVVM** 패턴을 결합하여 사용합니다.

```
┌─────────────────────────────────────────────────────────────┐
│                        Presentation Layer                     │
│  ┌───────────────┐      ┌────────────────┐                  │
│  │  Composables  │ ───> │   ViewModel    │                  │
│  │  (UI Layer)   │ <─── │  (State Mgmt)  │                  │
│  └───────────────┘      └────────────────┘                  │
│                                 │                             │
└─────────────────────────────────┼─────────────────────────────┘
                                  │
┌─────────────────────────────────┼─────────────────────────────┐
│                        Domain Layer                           │
│                          ┌───────┴──────┐                     │
│                          │  Repository  │                     │
│                          │  (Interface) │                     │
│                          └───────┬──────┘                     │
└──────────────────────────────────┼─────────────────────────────┘
                                   │
┌──────────────────────────────────┼─────────────────────────────┐
│                         Data Layer                            │
│  ┌─────────────────┐    ┌───────┴──────┐    ┌──────────────┐ │
│  │ Remote DataSrc  │ <- │ Repository   │ -> │ Local DataSrc │ │
│  │ (Retrofit API)  │    │ (Impl)       │    │ (Room DB)    │ │
│  └─────────────────┘    └──────────────┘    └──────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

### 레이어 구조

#### 1. Presentation Layer
- **Composables**: UI 컴포넌트 (Jetpack Compose)
- **ViewModel**: UI 상태 관리 및 비즈니스 로직 호출
- **Navigation**: 화면 전환 관리

#### 2. Domain Layer
- **Repository Interface**: 데이터 접근 추상화
- **Use Cases**: 비즈니스 로직 (필요 시 추가)

#### 3. Data Layer
- **Repository Implementation**: 데이터 소스 조율
- **Remote Data Source**: API 통신 (Retrofit)
- **Local Data Source**: 로컬 저장소 (Room, SharedPreferences)
- **Entity & Model**: 데이터 클래스

### 주요 디자인 패턴

#### 1. Repository Pattern
```kotlin
// Interface (Domain Layer)
interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>
}

// Implementation (Data Layer)
class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: AuthRemoteDataSource,
    private val localDataSource: AuthLocalDataSource
) : AuthRepository {
    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val response = remoteDataSource.login(email, password)
            localDataSource.saveToken(response.token)
            Result.success(response.user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

#### 2. State Machine Pattern
측정 상태를 관리하기 위한 상태 머신 (`MeasurementStateMachine.kt`):

```
States:
  Idle → Measuring → DataAvailable → Transmitting → Completed
    ↓                      ↓              ↓             ↓
  Error ← ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ┘

Events:
  - StartMeasurement: Idle → Measuring
  - NewDataReceived: Measuring → DataAvailable
  - TransmissionStarted: DataAvailable → Transmitting
  - TransmissionCompleted: Transmitting → Completed
  - Error: Any → Error
```

#### 3. Event-Driven Architecture
`DataEventManager`를 통한 중앙 이벤트 버스:

```kotlin
sealed class DataEvent {
    object NewSensorDataArrived : DataEvent()
    object TransmissionThresholdReached : DataEvent()
    data class TransmissionCompleted(val batchId: Long) : DataEvent()
    data class TransmissionFailed(val error: Throwable) : DataEvent()
}

// 이벤트 발행
dataEventManager.emit(DataEvent.NewSensorDataArrived)

// 이벤트 구독
dataEventManager.events.collect { event ->
    when (event) {
        is DataEvent.TransmissionCompleted -> handleSuccess()
        is DataEvent.TransmissionFailed -> handleError()
    }
}
```

#### 4. Dependency Injection (Hilt)
`AppModule.kt`에서 의존성 제공:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .client(okHttpClient)
        .build()

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService =
        retrofit.create(AuthApiService::class.java)
}
```

---

## 주요 컴포넌트

### 스마트폰 앱 (mobile/)

#### 1. SmartMonitoringService
**파일**: `mobile/src/main/java/.../SmartMonitoringService.kt`

**역할**: 이벤트 기반 센서 데이터 모니터링 및 전송 관리

**주요 기능**:
- LocalBroadcast를 통해 센서 데이터 수신
- JSON 역직렬화 (ACC, PPG, HR)
- Room DB에 데이터 저장
- 상태 머신 관리 (Idle → Measuring → Transmitting → Completed)
- 임계값 기반 전송 트리거
- 10분 타임아웃 세션 관리
- Mutex를 통한 순차 처리 보장

**라이프사이클**:
```kotlin
onCreate() -> startForeground() -> registerBroadcastReceiver()
  -> onDataReceived() -> processData() -> checkThreshold()
  -> triggerTransmission() -> onDestroy()
```

**코드 예시**:
```kotlin
private suspend fun processDataSequentially(data: String) {
    processingMutex.withLock {
        val sensorData = gson.fromJson(data, SensorData::class.java)
        measurementRepository.insertMeasurements(
            sensorData.accList,
            sensorData.ppgList,
            sensorData.hrList
        )
        dataEventManager.emit(DataEvent.NewSensorDataArrived)
    }
}
```

#### 2. PhoneListenerService
**파일**: `mobile/src/main/java/.../PhoneListenerService.kt`

**역할**: Wearable Data API를 통한 워치 데이터 수신

**주요 기능**:
- `/sensor` 경로의 DataItem 변경 감지
- JSON 데이터 추출
- LocalBroadcast를 통해 SmartMonitoringService로 전달
- Foreground Service로 동작 (dataSync 타입)

**Manifest 설정**:
```xml
<service android:name=".PhoneListenerService"
         android:exported="true"
         android:foregroundServiceType="dataSync">
    <intent-filter>
        <action android:name="com.google.android.gms.wearable.DATA_CHANGED" />
        <data android:scheme="wear"
              android:host="*"
              android:pathPrefix="/sensor" />
    </intent-filter>
</service>
```

#### 3. DataTransmissionWorker
**파일**: `mobile/src/main/java/.../core/transmission/DataTransmissionWorker.kt`

**역할**: WorkManager 기반 백그라운드 데이터 전송

**주요 기능**:
- Room DB에서 배치 단위 데이터 조회 (1000개씩)
- Retrofit을 통한 서버 전송
- 전송 상태 추적 (PENDING → TRANSMITTING → SUCCESS/FAILED)
- 재시도 로직 (최대 3회, Exponential Backoff)
- 성공 시 24시간 이후 데이터 정리

**스케줄링**:
```kotlin
val workRequest = PeriodicWorkRequestBuilder<DataTransmissionWorker>(
    repeatInterval = 15, // 15분마다
    repeatIntervalTimeUnit = TimeUnit.MINUTES
)
.setConstraints(
    Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()
)
.build()

workManager.enqueueUniquePeriodicWork(
    "DataTransmissionWork",
    ExistingPeriodicWorkPolicy.KEEP,
    workRequest
)
```

#### 4. AuthRepository & AuthViewModel
**파일**:
- `mobile/src/main/java/.../model/repository/AuthRepository.kt`
- `mobile/src/main/java/.../viewmodel/AuthViewModel.kt`

**역할**: 사용자 인증 관리

**주요 기능**:
- JWT 토큰 기반 로그인/회원가입
- 토큰 자동 갱신 (AuthInterceptor)
- 401 응답 시 자동 로그아웃
- SharedPreferences를 통한 토큰 영속화

**AuthInterceptor 동작**:
```kotlin
override fun intercept(chain: Interceptor.Chain): Response {
    val token = authLocalDataSource.getToken()
    val request = chain.request().newBuilder()
        .addHeader("Authorization", "Bearer $token")
        .build()

    val response = chain.proceed(request)

    if (response.code == 401) {
        // 토큰 만료 처리
        authLocalDataSource.clearToken()
        // UI로 로그아웃 이벤트 전달
    }

    return response
}
```

### 스마트워치 앱 (wear/)

#### 1. SensorDataSendService
**파일**: `wear/src/main/java/.../SensorDataSendService.kt`

**역할**: Samsung Health Sensor로부터 데이터 수집 및 폰 전송

**주요 기능**:
- 3개의 센서 이벤트 리스너 등록 (ACC, PPG, HR)
- 큐 기반 데이터 동기화 (accQueue, ppgQueue, hrQueue)
- 큐 크기 매칭 후 일괄 전송 (5개씩 배치)
- Wearable Data API를 통한 전송
- Foreground Service (health 타입)

**센서 리스너 설정**:
```kotlin
// Accelerometer
healthTracker.setEventListener(AccTrackerEventListener { data ->
    accQueue.offer(data)
    synchronizeAndSendData()
})

// PPG
healthTracker.setEventListener(PpgTrackerEventListener { data ->
    ppgQueue.offer(data)
    synchronizeAndSendData()
})

// Heart Rate
healthTracker.setEventListener(HrTrackerEventListener { data ->
    hrQueue.offer(data)
    synchronizeAndSendData()
})
```

**데이터 동기화 로직**:
```kotlin
private fun synchronizeAndSendData() {
    val minSize = minOf(accQueue.size, ppgQueue.size, hrQueue.size)

    if (minSize >= BATCH_SIZE) { // BATCH_SIZE = 5
        val accBatch = (1..BATCH_SIZE).map { accQueue.poll()!! }
        val ppgBatch = (1..BATCH_SIZE).map { ppgQueue.poll()!! }
        val hrBatch = (1..BATCH_SIZE).map { hrQueue.poll()!! }

        val sensorData = SensorData(accBatch, ppgBatch, hrBatch)
        sendToPhone(sensorData)
    }
}

private fun sendToPhone(data: SensorData) {
    val putDataReq = PutDataRequest.create("/sensor").apply {
        setData(gson.toJson(data).toByteArray())
    }
    Wearable.getDataClient(this).putDataItem(putDataReq)
}
```

#### 2. MainActivity (Wear)
**파일**: `wear/src/main/java/.../wear/view/MainActivity.kt`

**역할**: 워치 앱 진입점 및 권한 관리

**주요 기능**:
- 센서 권한 요청 (BODY_SENSORS, ACTIVITY_RECOGNITION)
- Samsung Health Tracking Service 연결
- HealthTracker 초기화
- SensorDataSendService 시작

**권한 요청**:
```kotlin
ActivityCompat.requestPermissions(
    this,
    arrayOf(
        Manifest.permission.BODY_SENSORS,
        Manifest.permission.ACTIVITY_RECOGNITION
    ),
    PERMISSION_REQUEST_CODE
)
```

---

## 데이터 플로우

### 전체 데이터 흐름도

```
┌───────────────────────────────────────────────────────────────────┐
│                        SMARTWATCH (Wear OS)                       │
│                                                                   │
│  ┌──────────────┐      ┌──────────────────┐                     │
│  │ Samsung      │      │  Sensor Event    │                     │
│  │ Health       │ ───> │  Listeners       │                     │
│  │ Sensors      │      │  - AccListener   │                     │
│  │              │      │  - PpgListener   │                     │
│  │              │      │  - HrListener    │                     │
│  └──────────────┘      └────────┬─────────┘                     │
│                                 │                                 │
│                    ┌────────────▼──────────────┐                 │
│                    │ SensorDataSendService     │                 │
│                    │ - accQueue, ppgQueue, ... │                 │
│                    │ - Synchronization Logic   │                 │
│                    └────────────┬──────────────┘                 │
│                                 │                                 │
│                    ┌────────────▼──────────────┐                 │
│                    │   Wearable Data API       │                 │
│                    │   PutDataRequest          │                 │
│                    │   Path: "/sensor"         │                 │
│                    └────────────┬──────────────┘                 │
└─────────────────────────────────┼───────────────────────────────┘
                                  │
                                  │ Bluetooth
                                  │
┌─────────────────────────────────┼───────────────────────────────┐
│                          SMARTPHONE (Android)                     │
│                                  │                                │
│                    ┌─────────────▼──────────────┐                │
│                    │  PhoneListenerService      │                │
│                    │  (WearableListenerService) │                │
│                    │  - onDataChanged()         │                │
│                    └─────────────┬──────────────┘                │
│                                  │                                │
│                                  │ LocalBroadcast                 │
│                                  │                                │
│                    ┌─────────────▼──────────────┐                │
│                    │  SmartMonitoringService    │                │
│                    │  - JSON Deserialization    │                │
│                    │  - State Machine           │                │
│                    │  - Event Manager           │                │
│                    │  - Threshold Checker       │                │
│                    └─────────────┬──────────────┘                │
│                                  │                                │
│                    ┌─────────────▼──────────────┐                │
│                    │     Room Database          │                │
│                    │  - AccMeasurementEntity    │                │
│                    │  - PpgMeasurementEntity    │                │
│                    │  - HrMeasurementEntity     │                │
│                    │  - TransmissionBatchEntity │                │
│                    └─────────────┬──────────────┘                │
│                                  │                                │
│                    ┌─────────────▼──────────────┐                │
│                    │ DataTransmissionWorker     │                │
│                    │ (WorkManager)              │                │
│                    │ - Batch Processing         │                │
│                    │ - Retry Logic              │                │
│                    └─────────────┬──────────────┘                │
│                                  │                                │
│                    ┌─────────────▼──────────────┐                │
│                    │  SensorApiService          │                │
│                    │  (Retrofit)                │                │
│                    └─────────────┬──────────────┘                │
└─────────────────────────────────┼───────────────────────────────┘
                                  │
                                  │ HTTP POST
                                  │
┌─────────────────────────────────▼───────────────────────────────┐
│                         REMOTE SERVER                             │
│                   (Configured in local.properties)                │
│                                                                   │
│                    ┌──────────────────────────┐                  │
│                    │    POST /sensor          │                  │
│                    │    - Authorization       │                  │
│                    │    - SensorData Body     │                  │
│                    └──────────────────────────┘                  │
└───────────────────────────────────────────────────────────────────┘
```

### 상세 시퀀스 다이어그램

#### 1. 센서 데이터 수집 (워치)
```
User                MainActivity       HealthTracker       SensorDataSendService
 │                      │                     │                      │
 │──Start Measurement─>│                     │                      │
 │                      │─connectService()──>│                      │
 │                      │                     │                      │
 │                      │─setEventListener()─────────────────────────>│
 │                      │                     │                      │
 │                      │                     │──onDataUpdated()────>│
 │                      │                     │                      │
 │                      │                     │                      │─addToQueue()
 │                      │                     │                      │─synchronize()
 │                      │                     │                      │─sendToPhone()
 │                      │                     │<─────────────────────│
```

#### 2. 데이터 전송 및 저장 (폰)
```
PhoneListener    SmartMonitoring    MeasurementRepo    DataEventMgr    TransmissionWorker
      │                 │                  │                 │                 │
      │─onDataChanged()─>│                 │                 │                 │
      │                  │─processData()──>│                 │                 │
      │                  │                 │─insertBatch()─>│                 │
      │                  │                 │<───────────────│                 │
      │                  │─emit(NewData)─────────────────────>│                 │
      │                  │                                    │                 │
      │                  │─checkThreshold()─>│               │                 │
      │                  │                   │               │                 │
      │                  │─emit(ThresholdReached)─────────────>│                │
      │                  │                                    │─enqueue()──────>│
      │                  │                                    │                 │
      │                  │                                    │                 │─doWork()
      │                  │                                    │                 │─fetchData()
      │                  │                                    │                 │─sendToServer()
      │                  │                                    │<────Result──────│
```

### 데이터 모델

#### SensorData (전송 단위)
```kotlin
data class SensorData(
    val accList: List<AccMeasurement>,
    val ppgList: List<PpgMeasurement>,
    val hrList: List<HrMeasurement>
)

data class AccMeasurement(
    val sensorId: Int,
    val timestamp: Long,
    val x: Float,
    val y: Float,
    val z: Float
)

data class PpgMeasurement(
    val sensorId: Int,
    val timestamp: Long,
    val ppgValue: Int
)

data class HrMeasurement(
    val sensorId: Int,
    val timestamp: Long,
    val hrValue: Int,
    val hrStatus: Int
)
```

#### Room Entity
```kotlin
@Entity(tableName = "acc_measurements")
data class AccMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sensorId: Int,
    val timestamp: Long,
    val x: Float,
    val y: Float,
    val z: Float,
    val batchId: Long? = null,
    val transmissionStatus: String = "PENDING" // PENDING, TRANSMITTING, SUCCESS, FAILED
)
```

---

## API 문서

### Base URL
API 서버 URL은 `local.properties` 파일에서 설정됩니다.
```
# local.properties 예시
BASE_URL=http://your-server-url:port
```

### 인증 API

#### 1. 로그인
```http
POST /auth/login
Content-Type: application/json

Request Body:
{
  "email": "user@example.com",
  "password": "password123"
}

Response (200 OK):
{
  "success": true,
  "message": "로그인 성공",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "name": "홍길동",
    "birthDate": "1990-01-01",
    "gender": "M"
  }
}

Error Response (401 Unauthorized):
{
  "success": false,
  "message": "이메일 또는 비밀번호가 잘못되었습니다"
}
```

#### 2. 회원가입
```http
POST /auth/register
Content-Type: application/json

Request Body:
{
  "email": "newuser@example.com",
  "password": "password123",
  "name": "홍길동",
  "birthDate": "1990-01-01",
  "gender": "M"
}

Response (201 Created):
{
  "success": true,
  "message": "회원가입 성공",
  "userId": 123
}

Error Response (409 Conflict):
{
  "success": false,
  "message": "이미 등록된 이메일입니다"
}
```

#### 3. 토큰 검증
```http
GET /auth/check
Authorization: Bearer {token}

Response (200 OK):
{
  "success": true,
  "message": "유효한 토큰입니다"
}

Error Response (401 Unauthorized):
{
  "success": false,
  "message": "토큰이 만료되었거나 유효하지 않습니다"
}
```

### 센서 데이터 API

#### 센서 데이터 전송
```http
POST /sensor
Authorization: Bearer {token}
Content-Type: application/json

Request Body:
{
  "accList": [
    {
      "sensorId": 1,
      "timestamp": 1635724800000,
      "x": 0.123,
      "y": -0.456,
      "z": 9.812
    }
  ],
  "ppgList": [
    {
      "sensorId": 1,
      "timestamp": 1635724800000,
      "ppgValue": 12345
    }
  ],
  "hrList": [
    {
      "sensorId": 1,
      "timestamp": 1635724800000,
      "hrValue": 72,
      "hrStatus": 0
    }
  ]
}

Response (200 OK):
{
  "success": true,
  "message": "데이터 저장 완료",
  "recordCount": 3
}

Error Response (400 Bad Request):
{
  "success": false,
  "message": "잘못된 데이터 형식입니다"
}
```

### 사용자 API

#### 1. 사용자 정보 조회
```http
GET /user/profile
Authorization: Bearer {token}

Response (200 OK):
{
  "id": 1,
  "email": "user@example.com",
  "name": "홍길동",
  "birthDate": "1990-01-01",
  "gender": "M"
}
```

#### 2. 사용자 정보 수정
```http
PUT /user/profile
Authorization: Bearer {token}
Content-Type: application/json

Request Body:
{
  "name": "홍길동",
  "birthDate": "1990-01-01"
}

Response (200 OK):
{
  "success": true,
  "message": "사용자 정보가 업데이트되었습니다"
}
```

#### 3. 비밀번호 변경
```http
PUT /user/password
Authorization: Bearer {token}
Content-Type: application/json

Request Body:
{
  "currentPassword": "oldpass123",
  "newPassword": "newpass456"
}

Response (200 OK):
{
  "success": true,
  "message": "비밀번호가 변경되었습니다"
}
```

### HTTP 상태 코드
- `200 OK`: 요청 성공
- `201 Created`: 리소스 생성 성공
- `400 Bad Request`: 잘못된 요청 형식
- `401 Unauthorized`: 인증 실패 또는 토큰 만료
- `403 Forbidden`: 권한 없음
- `404 Not Found`: 리소스를 찾을 수 없음
- `409 Conflict`: 리소스 충돌 (중복 이메일 등)
- `500 Internal Server Error`: 서버 오류

---

## 권한 요구사항

### 스마트폰 앱 (mobile/)

```xml
<!-- 필수 권한 -->
<uses-permission android:name="android.permission.INTERNET"/>
<uses-permission android:name="android.permission.ACTIVITY_RECOGNITION" />
<uses-permission android:name="android.permission.BLUETOOTH"/>
<uses-permission android:name="android.permission.BLUETOOTH_ADMIN"/>
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION"/>
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION"/>
<uses-permission android:name="android.permission.FOREGROUND_SERVICE"/>
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE"/>
```

**권한 설명**:
- `INTERNET`: API 서버 통신
- `ACTIVITY_RECOGNITION`: 활동 인식 (Android 10+)
- `BLUETOOTH`, `BLUETOOTH_ADMIN`: 워치 연결
- `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`: Bluetooth 스캔 (Android 12+ 요구사항)
- `FOREGROUND_SERVICE`: 백그라운드 데이터 수집
- `FOREGROUND_SERVICE_DATA_SYNC`: 데이터 동기화 서비스 타입 (Android 14+)

### 스마트워치 앱 (wear/)

```xml
<!-- 필수 권한 -->
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.ACTIVITY_RECOGNITION" />
<uses-permission android:name="android.permission.BODY_SENSORS" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.INTERNET"/>
<uses-permission android:name="android.permission.BLUETOOTH"/>
<uses-permission android:name="android.permission.FOREGROUND_SERVICE"/>
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_HEALTH" />

<!-- 디바이스 피처 -->
<uses-feature android:name="android.hardware.type.watch" />
```

**권한 설명**:
- `BODY_SENSORS`: 심박수, PPG 센서 접근
- `ACTIVITY_RECOGNITION`: 가속도계 데이터
- `FOREGROUND_SERVICE_HEALTH`: 건강 센서 서비스 타입 (Android 14+)
- `WAKE_LOCK`: 화면 꺼진 상태에서도 센서 수집

### 런타임 권한 요청 (Android 6.0+)

```kotlin
// MainActivity.kt
private val PERMISSION_REQUEST_CODE = 100

private fun requestPermissions() {
    val permissions = arrayOf(
        Manifest.permission.ACTIVITY_RECOGNITION,
        Manifest.permission.BODY_SENSORS,
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE)
}

override fun onRequestPermissionsResult(
    requestCode: Int,
    permissions: Array<out String>,
    grantResults: IntArray
) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults)

    if (requestCode == PERMISSION_REQUEST_CODE) {
        val allGranted = grantResults.all { it == PackageManager.PERMISSION_GRANTED }
        if (allGranted) {
            // 센서 초기화
            initializeSensors()
        } else {
            // 권한 거부 처리
            showPermissionDeniedDialog()
        }
    }
}
```

---

## 개발 가이드

### 코딩 컨벤션

#### Kotlin 스타일
- **Official Kotlin Code Style** 사용 (`kotlin.code.style=official`)
- 들여쓰기: 4 스페이스
- 라인 길이: 최대 120자
- 네이밍:
  - 클래스: `PascalCase`
  - 함수/변수: `camelCase`
  - 상수: `UPPER_SNAKE_CASE`
  - private 프로퍼티: `_camelCase` (선택사항)

#### 파일 구조
```kotlin
package com.dacslab.android.sleeping.feature

import ...

// 상수
private const val MAX_RETRY_COUNT = 3

// 클래스
class MyClass @Inject constructor(
    private val repository: MyRepository
) {
    // Companion object
    companion object {
        const val TAG = "MyClass"
    }

    // Properties
    private val _state = MutableStateFlow<State>(State.Idle)
    val state: StateFlow<State> = _state.asStateFlow()

    // Init block
    init {
        initialize()
    }

    // Public methods
    fun publicMethod() { }

    // Private methods
    private fun privateMethod() { }
}
```

### 새로운 기능 추가하기

#### 1. 새로운 화면 추가

**Step 1**: Composable 함수 작성
```kotlin
// mobile/src/main/java/.../view/myfeature/MyScreen.kt
@Composable
fun MyScreen(
    navController: NavHostController,
    viewModel: MyViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = { /* ... */ }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // UI 구성
        }
    }
}
```

**Step 2**: ViewModel 작성
```kotlin
// mobile/src/main/java/.../viewmodel/MyViewModel.kt
@HiltViewModel
class MyViewModel @Inject constructor(
    private val repository: MyRepository
) : ViewModel() {

    private val _state = MutableStateFlow<MyState>(MyState.Loading)
    val state: StateFlow<MyState> = _state.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getData().collect { data ->
                _state.value = MyState.Success(data)
            }
        }
    }
}
```

**Step 3**: Navigation에 라우트 추가
```kotlin
// mobile/src/main/java/.../Navigation.kt
object Route {
    const val MY_SCREEN = "my_screen"
}

@Composable
fun MainNavGraph() {
    NavHost(...) {
        composable(Route.MY_SCREEN) {
            MyScreen(navController = navController)
        }
    }
}
```

#### 2. 새로운 API 엔드포인트 추가

**Step 1**: API Service 인터페이스 수정
```kotlin
// mobile/src/main/java/.../model/network/MyApiService.kt
interface MyApiService {
    @GET("/my-endpoint")
    suspend fun getMyData(
        @Query("param") param: String
    ): Response<MyDataResponse>

    @POST("/my-endpoint")
    suspend fun postMyData(
        @Body request: MyDataRequest
    ): Response<Unit>
}
```

**Step 2**: Request/Response 모델 작성
```kotlin
// mobile/src/main/java/.../model/network/MyDataRequest.kt
data class MyDataRequest(
    val field1: String,
    val field2: Int
)

data class MyDataResponse(
    val success: Boolean,
    val data: MyData
)
```

**Step 3**: Repository 구현
```kotlin
// mobile/src/main/java/.../model/repository/MyRepository.kt
interface MyRepository {
    suspend fun getMyData(param: String): Result<MyData>
}

class MyRepositoryImpl @Inject constructor(
    private val apiService: MyApiService
) : MyRepository {
    override suspend fun getMyData(param: String): Result<MyData> {
        return try {
            val response = apiService.getMyData(param)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("API Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

**Step 4**: Hilt 모듈에 제공
```kotlin
// mobile/src/main/java/.../model/di/AppModule.kt
@Provides
@Singleton
fun provideMyApiService(retrofit: Retrofit): MyApiService =
    retrofit.create(MyApiService::class.java)

@Provides
@Singleton
fun provideMyRepository(
    apiService: MyApiService
): MyRepository = MyRepositoryImpl(apiService)
```

#### 3. 새로운 센서 추가 (워치)

**Step 1**: Measurement 데이터 클래스 작성
```kotlin
// wear/src/main/java/.../wear/model/NewSensorMeasurement.kt
data class NewSensorMeasurement(
    val sensorId: Int,
    val timestamp: Long,
    val value: Float
)
```

**Step 2**: Tracker Event Listener 구현
```kotlin
// wear/src/main/java/.../wear/model/NewSensorTrackerEventListener.kt
class NewSensorTrackerEventListener(
    private val onDataReceived: (NewSensorMeasurement) -> Unit
) : TrackerEventListener {
    override fun onDataReceived(dataPoints: List<DataPoint>) {
        dataPoints.forEach { dataPoint ->
            val measurement = NewSensorMeasurement(
                sensorId = SensorIdManager.getNextId(),
                timestamp = dataPoint.timestamp,
                value = dataPoint.getValue(ValueKey.NewSensorSet.VALUE)
            )
            onDataReceived(measurement)
        }
    }

    override fun onError(errorStatus: TrackerError) {
        Log.e("NewSensor", "Error: ${errorStatus.name}")
    }
}
```

**Step 3**: SensorDataSendService에 통합
```kotlin
// wear/src/main/java/.../SensorDataSendService.kt
private val newSensorQueue = ConcurrentLinkedQueue<NewSensorMeasurement>()

private fun initializeNewSensorTracker() {
    healthTracker.setEventListener(
        NewSensorTrackerEventListener { data ->
            newSensorQueue.offer(data)
            synchronizeAndSendData()
        }
    )
}

private fun synchronizeAndSendData() {
    val minSize = minOf(
        accQueue.size,
        ppgQueue.size,
        hrQueue.size,
        newSensorQueue.size  // 추가
    )

    if (minSize >= BATCH_SIZE) {
        // 배치 처리 및 전송
    }
}
```

### 테스트 작성

#### Unit Test 예시
```kotlin
// mobile/src/test/java/.../repository/AuthRepositoryTest.kt
@ExperimentalCoroutinesTest
class AuthRepositoryTest {

    private lateinit var repository: AuthRepository
    private lateinit var mockApiService: AuthApiService

    @Before
    fun setup() {
        mockApiService = mock()
        repository = AuthRepositoryImpl(mockApiService, mockLocalDataSource)
    }

    @Test
    fun `login success returns user`() = runTest {
        // Given
        val email = "test@example.com"
        val password = "password123"
        val expectedUser = User(1, email, "Test User")

        `when`(mockApiService.loginAPI(any())).thenReturn(
            Response.success(LoginResponse(true, "Success", "token", expectedUser))
        )

        // When
        val result = repository.login(email, password)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(expectedUser, result.getOrNull())
    }
}
```

#### Compose UI Test 예시
```kotlin
// mobile/src/androidTest/java/.../view/LoginScreenTest.kt
@HiltAndroidTest
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun loginButton_disabled_when_fields_empty() {
        composeTestRule.setContent {
            LoginScreen(navController = rememberNavController())
        }

        composeTestRule.onNodeWithTag("loginButton")
            .assertIsNotEnabled()
    }

    @Test
    fun loginButton_enabled_when_fields_filled() {
        composeTestRule.setContent {
            LoginScreen(navController = rememberNavController())
        }

        composeTestRule.onNodeWithTag("emailField")
            .performTextInput("test@example.com")

        composeTestRule.onNodeWithTag("passwordField")
            .performTextInput("password123")

        composeTestRule.onNodeWithTag("loginButton")
            .assertIsEnabled()
    }
}
```

### 디버깅 팁

#### Logcat 필터링
```bash
# 특정 태그만 보기
adb logcat -s SmartMonitoringService

# 특정 패키지의 로그만 보기
adb logcat --pid=$(adb shell pidof -s com.dacslab.android.sleeping)

# 에러 레벨만 보기
adb logcat *:E
```

#### Room Database 검사
```bash
# 데이터베이스 파일 추출
adb exec-out run-as com.dacslab.android.sleeping cat databases/sleeping_db > sleeping_db.db

# SQLite로 열기
sqlite3 sleeping_db.db
sqlite> .tables
sqlite> SELECT COUNT(*) FROM acc_measurements;
```

#### WorkManager 상태 확인
```kotlin
// 특정 WorkRequest 상태 확인
val workManager = WorkManager.getInstance(context)
val workInfo = workManager.getWorkInfosForUniqueWork("DataTransmissionWork").get()
workInfo.forEach {
    Log.d("WorkManager", "State: ${it.state}")
}
```

---

## 트러블슈팅

### 일반적인 문제

#### 1. 빌드 실패: "Unresolved reference: BuildConfig"

**원인**: BuildConfig 생성이 비활성화되어 있음

**해결**:
```kotlin
// build.gradle.kts
android {
    buildFeatures {
        buildConfig = true
    }
}
```

#### 2. Room Database Migration 실패

**증상**: 앱 실행 시 "IllegalStateException: Migration didn't properly handle..." 에러

**해결**:
```kotlin
// 데이터 손실을 감수하고 재생성 (개발 중에만)
Room.databaseBuilder(...)
    .fallbackToDestructiveMigration()
    .build()

// 또는 적절한 Migration 정의
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE acc_measurements ADD COLUMN new_column TEXT")
    }
}
```

#### 3. Wearable 연결 실패

**증상**: 워치 데이터가 폰으로 전송되지 않음

**체크리스트**:
- [ ] 폰과 워치가 페어링되어 있는가?
- [ ] 양쪽 앱이 모두 설치되어 있는가?
- [ ] Bluetooth가 활성화되어 있는가?
- [ ] `wearApp(project(":wear"))` dependency가 있는가?

**디버깅**:
```bash
# 연결된 노드 확인
adb -s <phone-device-id> shell dumpsys activity service WearableService

# 워치 로그 확인
adb -s <watch-device-id> logcat -s SensorDataSendService
```

#### 4. Samsung Health Sensor API 연결 실패

**증상**: "HealthTrackerException: CONNECTION_FAILURE"

**해결**:
1. Samsung Health 앱이 설치되어 있는지 확인
2. 워치에서 Samsung Health 권한 확인
3. 워치 재시작 후 재시도
4. 코드에서 재연결 로직 추가:

```kotlin
private fun connectHealthService() {
    healthTracker.connectService()
        .addOnSuccessListener {
            Log.d(TAG, "Health service connected")
            initializeSensors()
        }
        .addOnFailureListener { e ->
            Log.e(TAG, "Connection failed: $e")
            // 5초 후 재시도
            Handler(Looper.getMainLooper()).postDelayed({
                connectHealthService()
            }, 5000)
        }
}
```

#### 5. 401 Unauthorized 지속 발생

**원인**: 토큰 만료 또는 AuthInterceptor 미적용

**해결**:
```kotlin
// AuthInterceptor가 OkHttpClient에 추가되었는지 확인
val okHttpClient = OkHttpClient.Builder()
    .addInterceptor(authInterceptor)  // 이 줄이 있어야 함
    .build()

// 토큰이 제대로 저장되었는지 확인
val token = authLocalDataSource.getToken()
Log.d("Auth", "Current token: $token")
```

#### 6. WorkManager가 실행되지 않음

**증상**: DataTransmissionWorker가 주기적으로 실행되지 않음

**해결**:
1. 배터리 최적화 비활성화 안내
2. Doze Mode 확인:
```bash
# Doze 모드 강제 진입 (테스트용)
adb shell dumpsys battery unplug
adb shell dumpsys deviceidle force-idle

# Doze 모드 해제
adb shell dumpsys deviceidle unforce
adb shell dumpsys battery reset
```

3. WorkManager 제약 조건 완화:
```kotlin
val constraints = Constraints.Builder()
    .setRequiredNetworkType(NetworkType.CONNECTED)
    .setRequiresBatteryNotLow(false)  // 배터리 조건 완화
    .build()
```

#### 7. Foreground Service 시작 실패 (Android 14+)

**증상**: "ForegroundServiceStartNotAllowedException"

**해결**:
```xml
<!-- AndroidManifest.xml -->
<service
    android:name=".SmartMonitoringService"
    android:foregroundServiceType="dataSync">  <!-- 타입 명시 필수 -->
</service>
```

```kotlin
// Service 시작 전 권한 체크 (Android 14+)
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
    if (ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.FOREGROUND_SERVICE_DATA_SYNC
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        // 권한 요청
    }
}
```

### 성능 최적화

#### 1. Room Database 쿼리 최적화
```kotlin
// Bad: 전체 데이터 로드
@Query("SELECT * FROM acc_measurements")
suspend fun getAllMeasurements(): List<AccMeasurementEntity>

// Good: 페이징 적용
@Query("SELECT * FROM acc_measurements LIMIT :limit OFFSET :offset")
suspend fun getMeasurements(limit: Int, offset: Int): List<AccMeasurementEntity>

// Better: Flow로 관찰
@Query("SELECT * FROM acc_measurements WHERE timestamp > :since")
fun getMeasurementsSince(since: Long): Flow<List<AccMeasurementEntity>>
```

#### 2. Compose Recomposition 최소화
```kotlin
// Bad: 매번 재생성
@Composable
fun MyScreen(viewModel: MyViewModel) {
    val data = viewModel.getData()  // 리컴포지션마다 호출
}

// Good: remember 사용
@Composable
fun MyScreen(viewModel: MyViewModel) {
    val data by remember { viewModel.dataFlow }.collectAsState()
}

// Better: derivedStateOf로 계산 최적화
@Composable
fun MyScreen(items: List<Item>) {
    val expensiveComputation by remember(items) {
        derivedStateOf {
            items.filter { it.isValid }.sortedBy { it.name }
        }
    }
}
```

#### 3. 배치 크기 튜닝
```kotlin
// SensorDataSendService.kt
companion object {
    private const val BATCH_SIZE = 5  // 네트워크 상황에 따라 조정
    // 배치 크기 ↑ → 네트워크 오버헤드 ↓, 메모리 사용 ↑
    // 배치 크기 ↓ → 실시간성 ↑, 네트워크 오버헤드 ↑
}
```

---


### 주요 의존성 라이선스
- **Jetpack Compose**: Apache License 2.0
- **Retrofit**: Apache License 2.0
- **Room**: Apache License 2.0
- **Hilt**: Apache License 2.0
- **Samsung Health Sensor SDK**: Samsung Proprietary License

---

### 참고 자료
- [Android Developers Guide](https://developer.android.com/)
- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Samsung Health Sensor SDK Guide](https://developer.samsung.com/health/sensor)
- [Wear OS Documentation](https://developer.android.com/training/wearables)

---

**최종 업데이트**: 2025-10-29
**문서 버전**: 1.0.0
