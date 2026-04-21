# IVI Launcher

Android Automotive 스타일의 IVI(In-Vehicle Infotainment) 런처 시스템 데모.

- **타겟 해상도**: 1920 × 720 (가로 고정)
- **최소 SDK**: 29 / 컴파일 SDK: 34
- **언어**: Kotlin + Jetpack Compose + Material 3
- **테마**: 다크 기반 (블랙 `#0A0A0A` + 블루 `#2196F3`), 야간(Amber) 모드 지원

---

## 핵심 기능

### 1. 멀티 윈도우 런처 (스플릿 뷰)
- `ui/launcher/SplitView.kt` — 좌/우 분할, 드래그로 비율 조절(30%~80%)
- 좌측(기본 60%): `MapPlaceholder` (내비 자리표시자)
- 우측(기본 40%): `MediaPane` / `PhonePane` / `HvacPanel` 동적 전환

### 2. 상단 StatusBar
- `ui/statusbar/StatusBar.kt`
- 시계(`Clock`), 차량 상태(`VehicleStatusView`), 블루투스/볼륨/알림 아이콘
- 모든 화면(런처·설정)에 공통 표시

### 3. 하단 Dock
- `ui/launcher/DockBar.kt`
- 홈 / 내비 / 미디어 / 전화 / 설정 / 에어컨
- 48dp 이상의 터치 타겟 (차량 안전 기준 고려)

### 4. 홈 버튼 이벤트 시스템 — 2가지 방식
- **브로드캐스트**: `com.ivi.action.HOME_PRESSED` / `com.ivi.action.DOCK_ITEM_SELECTED`
  - 예제 수신: `receiver/HomeButtonReceiver.kt` (Manifest 등록)
- **AIDL IPC**: `IHomeEventService.aidl` + `IHomeEventCallback.aidl`
  - 서비스: `service/HomeEventService.kt`
  - 클라이언트 예제: `receiver/HomeEventClientSample.kt`
- 디스패처: `service/HomeEventDispatcher.kt` (런처가 Dock 클릭 시 호출)

### 5. 설정 앱 (`SettingsActivity`)
- **디스플레이** — 밝기 슬라이더, 야간 모드 스위치
- **사운드** — `VolumeMixer` (존/스트림별 슬라이더, 포커스 상태 뱃지)
- **블루투스** — Mock 디바이스 페어링 목록 + 연결 토글
- **Wi-Fi** — Mock 네트워크 목록 + 신호 강도, 보안 아이콘
- **차량 정보** — VIN, 주행거리, 속도, RPM, 기어 등 실시간
- **시스템** — 언어(한/영/일), 초기화(2-step 확인)

### 6. 오디오 관리
- `model/AudioZone.kt` — `DRIVER / PASSENGER / REAR`
- `model/AudioZone.kt` — 스트림: `MASTER / MEDIA / NAVIGATION / PHONE / NOTIFICATION / SYSTEM`
- `util/AudioFocusManager.kt` — 포커스 규칙
  - **내비 안내** 시작 → 미디어 `LOSS_DUCK` (볼륨만 낮춤)
  - **전화** 시작 → 미디어/내비 `LOSS_TRANSIENT` (일시 정지)
- `service/AudioManagerService.kt` — 존×스트림 조합별 볼륨 유지
- UI: `ui/audio/VolumeMixer.kt` (설정 > 사운드)

### 7. 차량 데이터 서비스 (Mock)
- `service/VehicleDataService.kt`
- 1초 주기로 속도/RPM/연료/외부 온도 랜덤 업데이트 (Flow)
- HVAC (에어컨) 상태: 듀얼 존 온도, 풍량(0~7), A/C, AUTO, SYNC, DEFROST
- `ui/hvac/HvacPanel.kt` — 조작 UI

---

## 프로젝트 구조

```
IVILauncher/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── aidl/com/ivi/launcher/
│       │   ├── IHomeEventService.aidl
│       │   └── IHomeEventCallback.aidl
│       ├── java/com/ivi/launcher/
│       │   ├── IVIApplication.kt
│       │   ├── MainActivity.kt
│       │   ├── model/          (VehicleState, AudioZone, AppInfo, Notification)
│       │   ├── service/        (VehicleData, Audio, HomeEvent + Dispatcher, Notification)
│       │   ├── receiver/       (HomeButtonReceiver, HomeEventClientSample)
│       │   ├── util/           (Constants, AudioFocusManager)
│       │   └── ui/
│       │       ├── launcher/   (LauncherScreen, SplitView, DockBar, MapPlaceholder, MediaPane, PhonePane, RightPane)
│       │       ├── statusbar/  (StatusBar, Clock, VehicleStatusView)
│       │       ├── settings/   (SettingsActivity, SettingsScreen, SettingsPanels, SettingsState)
│       │       ├── audio/      (VolumeMixer)
│       │       ├── hvac/       (HvacPanel)
│       │       └── theme/      (IVITheme, Color, Type)
│       └── res/                (values, drawable, mipmap-anydpi-v26, xml)
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradle/wrapper/gradle-wrapper.properties
```

---

## 빌드 & 실행

### Android Studio
1. **File → Open** → `IVILauncher` 디렉토리 선택
2. Gradle sync 완료 대기 (첫 실행 시 Gradle 8.7 자동 다운로드)
3. **AVD Manager**에서 태블릿 프로파일 생성 (1920×720 권장)
   - 또는 Automotive OS 이미지 사용
4. **Run ▶︎**

### 명령줄
```bash
cd IVILauncher
./gradlew installDebug
```
> 최초 1회 `gradle wrapper --gradle-version 8.7` 명령으로 `gradlew` 스크립트가 자동 생성됩니다.
> Android Studio에서 한 번 열면 자동으로 wrapper가 완성됩니다.

---

## 외부 앱에서 홈 이벤트 수신하기

### 방법 A) 브로드캐스트
외부 앱 AndroidManifest.xml:
```xml
<receiver android:name=".MyHomeReceiver" android:exported="true">
    <intent-filter>
        <action android:name="com.ivi.action.HOME_PRESSED" />
        <action android:name="com.ivi.action.DOCK_ITEM_SELECTED" />
    </intent-filter>
</receiver>
```

Receiver 구현:
```kotlin
class MyHomeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "com.ivi.action.HOME_PRESSED" -> {
                // 홈 버튼 처리
            }
            "com.ivi.action.DOCK_ITEM_SELECTED" -> {
                val appId = intent.getStringExtra("extra_app_id")
                // Dock 선택 처리
            }
        }
    }
}
```

### 방법 B) AIDL 서비스 바인딩
1. 외부 앱에도 동일한 `IHomeEventService.aidl`, `IHomeEventCallback.aidl` 파일을 같은 패키지 경로(`com/ivi/launcher/`)에 복사
2. 런처 패키지에 바인드:
```kotlin
val intent = Intent("com.ivi.launcher.action.HOME_EVENT_SERVICE")
    .setPackage("com.ivi.launcher")
bindService(intent, connection, Context.BIND_AUTO_CREATE)
```
3. 바인드 후 `IHomeEventService.Stub.asInterface(binder).registerCallback(...)`

구현 예시는 `receiver/HomeEventClientSample.kt` 참고.

---

## 디자인 원칙

- **큰 터치 영역**: Dock 아이템 56–96dp, 슬라이더/버튼 48dp+
- **최소 컬러 수**: 다크 기반 + 블루 포인트, 상태 색(경고/에러)만 추가
- **가로 고정**: `android:screenOrientation="landscape"`
- **항상 StatusBar + Dock 가시**: 사용자 위치 상실 방지
- **야간 모드(Amber)**: 어두운 환경에서 눈부심 감소

---

## 실제 차량 통합 시 변경점 (참고)

| 영역 | 데모 구현 | 실제 Automotive 구현 |
|------|-----------|---------------------|
| 차량 데이터 | `VehicleDataService` Mock | `CarPropertyManager` + `VehiclePropertyIds.*` |
| 오디오 포커스 | 간이 포커스 매니저 | `AudioManager.requestAudioFocus()` + `CarAudioManager` |
| 오디오 존 | Enum + Map | `CarAudioManager` zone API |
| HVAC | Flow 기반 상태 | `CarPropertyManager` `HVAC_*` 프로퍼티 |
| 블루투스/Wi-Fi | Mock 리스트 | `BluetoothManager`, `WifiManager` |
| 우측 패널 | Composable 스위칭 | `TaskView` / 다중 디스플레이 |

---

## 라이선스

내부 데모 목적의 샘플 코드.
