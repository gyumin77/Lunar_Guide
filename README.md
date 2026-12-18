# Lunar Guide

**달 관측 정보를 통합하고 스마트폰 센서로 달의 방향을 안내하는 Android 애플리케이션**

2026년 임베디드 응용 SW 텀 프로젝트 · Java · Android · Sensor · REST API

<p align="center">
  <img src="docs/assets/moon_animation.gif" alt="실제 앱의 달 위상 화면과 별똥별 배경 애니메이션" width="360">
</p>

<p align="center">달 관측 정보 조회 · 날씨 기반 관측 추천도 · 음력 캘린더 · 사진 및 관측 기록 · 달 나침반</p>

## 1. 프로젝트 개요

달을 관측하려면 달의 위상, 밝기, 월출·월몰 시간, 날씨, 관측 위치와 달의 실제 방향을 각각 확인해야 한다. 이러한 정보가 여러 서비스에 흩어져 있으면 특정 날짜에 관측이 적합한지 판단하기 어렵다.

Lunar Guide는 이러한 문제를 해결하기 위해 **천문 데이터와 기상 데이터를 하나의 모바일 환경에 통합하고, 스마트폰의 가속도·자기장 센서를 이용하여 사용자가 달을 찾도록 안내하는 관측 도우미 애플리케이션**으로 개발하였다.

| 구분 | 주요 기능 |
|---|---|
| 정보 수집 | 날짜·관측 위치 기반 달 위상, 밝기, 월출·월몰 및 날씨 조회 |
| 관측 판단 | 달 밝기·구름량·강수량을 기반으로 관측 추천도 산출 |
| 방향 안내 | 센서 기반 스마트폰 방위각 계산, 달 방위각·고도각과 비교 |
| 기록 관리 | 만족도, 메모, 촬영 사진 및 관측 당시 정보의 날짜별 저장·조회 |
| 사용자 인터페이스 | 5개 Activity, 공통 Drawer 메뉴, 달 위상 이미지 및 별똥별 애니메이션 |

## 2. 요구사항 및 개발 프로세스

### 2.1 기능 요구사항

| ID | 기능 요구사항 | 구현 및 확인 항목 |
|---|---|---|
| FR-01 | 사용자가 관측 날짜를 선택할 수 있어야 한다. | DatePickerDialog, CalendarView |
| FR-02 | 날짜와 위치에 따른 달 위상 및 밝기, 월출·월몰을 조회한다. | USNO JSON 응답 파싱, 위상별 이미지 출력 |
| FR-03 | 선택 날짜의 기상 데이터를 조회한다. | Open-Meteo 시간별 데이터 중 20시 값 선택 |
| FR-04 | 관측 적합도를 0~100점으로 제시한다. | 달 밝기·구름량·강수량 가중 점수, ProgressBar |
| FR-05 | 양력 날짜에 대응하는 음력 날짜와 윤달을 확인한다. | 음양력 API, CalendarView, 달 정보 연계 |
| FR-06 | 관측 기록 및 사진을 내부 저장소에 보존한다. | 카메라 Intent, Bitmap JPEG, 날짜별 TXT |
| FR-07 | 날짜를 선택하여 저장한 관측 기록과 사진을 확인한다. | openFileInput, ImageView |
| FR-08 | 스마트폰의 현재 방향을 계산하고 달의 방향을 안내한다. | 가속도·자기장 센서, USNO celnav, 최단 회전 각도 |
| FR-09 | 관측 위치를 사용자가 설정하고 다른 화면에서 재사용한다. | 위·경도 입력, 범위 검사, 설정 파일 |
| FR-10 | 공통 메뉴를 제공하고 화면 간 이동이 가능해야 한다. | DrawerLayout, 명시적 Intent, 중복 화면 방지 |

### 2.2 비기능 요구사항과 설계 제약

| 항목 | 설계 방식 |
|---|---|
| 센서 안정성 | Low-pass filter, 각도 smoothing, 작은 변화 무시, 갱신 주기 제한 |
| 자원 관리 | Activity 생명주기에 따른 센서 리스너 등록·해제, 애니메이션 시작·중지 |
| 사용자 피드백 | 조회 진행 상태 및 실패 메시지, Toast, 센서 미지원 안내 |
| 데이터 지속성 | 앱 내부 파일 저장 및 날짜 기반의 기록 식별 |
| 코드 재사용성 | 공통 화면 이동 처리를 MoonDrawer로 분리 |
| 구현 범위 | 외부 서버 연동에 인터넷 연결 필요, 나침반은 물리 센서 지원 필요 |

### 2.3 개발 진행 과정

| 단계 | 개발 내용 | 주요 산출물 |
|---|---|---|
| 1. 문제 정의 | 달 관측에 필요한 정보와 기능 분류 | 기능 요구사항 및 사용자 흐름 |
| 2. 화면 및 시스템 설계 | 5개 Activity, Drawer 공통 메뉴 및 데이터 흐름 구성 | Java Activity, XML Layout |
| 3. 서버 연동 | 천문·기상·음양력 API 요청과 JSON 모델 작성 | Volley, Gson, API 응답 모델 |
| 4. 관측 판단 로직 개발 | 달 밝기, 구름량, 강수량의 점수 기준 설정 | 관측 추천도 계산 함수 |
| 5. 기록 및 위치 데이터 관리 | 내부 저장소에 TXT, JPEG 저장 및 조회 | 관측 기록, 위치 파일 |
| 6. 센서 연동 및 보정 | 자기북→진북 보정, 센서 필터링, 방위각 차이 및 GUI 회전 처리 | 달 나침반 |
| 7. 기능 통합 및 동작 확인 | 화면 이동, 실제 조회 결과, 센서 반응 및 기록 조회 확인 | 발표 시연, 결과 화면 및 개선사항 |

초기에는 위상과 월출·월몰을 보여주는 정보 조회 앱을 구상하였으나, 실제 관측 과정에서 날씨·위치·방향·기록이 함께 필요하다는 점을 반영하여 통합 관측 가이드로 기능 범위를 확장하였다. 구현 중 나침반의 방향값 흔들림을 확인하고 필터링 및 갱신 제한 처리를 추가하였다.

## 3. 시스템 아키텍처

```mermaid
flowchart TB
    USER["사용자"] --> DRAWER["MoonDrawer · 공통 DrawerLayout"]
    DRAWER --> MAIN["MainActivity · 오늘의 달"]
    DRAWER --> CAL["CalendarActivity · 음력 캘린더"]
    DRAWER --> MEMO["MemoActivity · 관측 기록"]
    DRAWER --> COMP["CompassActivity · 달 나침반"]
    DRAWER --> SET["SettingsActivity · 위치 설정"]
    SET --> LOCATION["moon_settings.txt"]
    LOCATION --> MAIN
    LOCATION --> CAL
    LOCATION --> COMP
    MAIN --> USNO["USNO · rstt/oneday"]
    MAIN --> WEATHER["Open-Meteo · forecast"]
    CAL --> LUNAR["음양력 정보 API"]
    CAL --> USNO
    COMP --> CELNAV["USNO · celnav"]
    SENSOR["가속도 센서 + 자기장 센서"] --> COMP
    MAIN --> FILES["내부 저장소 · TXT / JPG"]
    FILES --> MEMO
```

### 3.1 소프트웨어 모듈 구성

| 클래스 | 주요 역할 |
|---|---|
| [MainActivity.java](app/src/main/java/com/example/moon/MainActivity.java) | 날짜 선택, 달·날씨 API 조회, 위상 이미지 변화, 점수 산출, 카메라 실행 및 관측 기록 저장 |
| [CalendarActivity.java](app/src/main/java/com/example/moon/CalendarActivity.java) | 양력 날짜 선택, 음력 변환 API 조회, 월출·월몰 및 달 위상 연계 |
| [MemoActivity.java](app/src/main/java/com/example/moon/MemoActivity.java) | 날짜 기반 TXT 읽기, 저장 사진 파일명 파싱, Bitmap 출력 |
| [CompassActivity.java](app/src/main/java/com/example/moon/CompassActivity.java) | SensorEventListener, 방위각 계산, 편각 보정, 필터링, 달 방향 안내 |
| [SettingsActivity.java](app/src/main/java/com/example/moon/SettingsActivity.java) | 위도·경도 입력 검증 및 내부 저장소 저장 |
| [MoonDrawer.java](app/src/main/java/com/example/moon/MoonDrawer.java) | 5개 화면 공통 메뉴 구성 및 Activity 전환 |
| [StarBilliardView.java](app/src/main/java/com/example/moon/StarBilliardView.java) | Canvas를 이용한 별 및 별똥별 배경 그래픽 |
| API 응답 모델 | Moon*, Weather*, Lunar*, Celnav* 클래스로 JSON 응답 구조 표현 |

### 3.2 사용 기술

| 구분 | 기술 |
|---|---|
| Language | Java (소스 호환성 11) |
| Platform | Android, minSdk 24 / targetSdk 36 |
| Build | Gradle 9.3.1 Wrapper, Android Gradle Plugin 9.1.1 |
| UI | XML Layout, AppCompat, Material, DrawerLayout, Android Widget |
| Network | Volley 1.2.1, StringRequest |
| JSON | Gson 2.8.6, 응답 모델 클래스 |
| Sensor | SensorManager, Accelerometer, Magnetometer, GeomagneticField |
| Storage | openFileOutput / openFileInput, Bitmap, JPEG |
| Graphics | Canvas, Paint, Handler, Custom View |

## 4. 외부 API 및 데이터 처리

| 제공 서비스 | 요청 경로 | 입력 | 활용 데이터 |
|---|---|---|---|
| USNO 달 정보 | `/api/rstt/oneday` | 관측 날짜, 위·경도, tz=9 | 달 위상(curphase), 밝기(fracillum), Rise/Set 시간 |
| Open-Meteo | `/v1/forecast` | 위·경도, 시작·종료 날짜, 시간대 | 시간별 cloud_cover, precipitation, temperature_2m |
| 한국천문연구원 음양력 정보 | `/B090041/openapi/service/LrsrCldInfoService/getLunCalInfo` | 양력 연·월·일, ServiceKey | 음력 연·월·일, 윤달 구분 |
| USNO 달 방향 | `/api/celnav` | 현재 UTC 날짜·시간, 위·경도 | Moon 객체의 almanac_data.hc(고도), zn(방위각) |

원본 코드에서 실제 요청하는 서비스를 기준으로 작성하였다. 각 서버의 제공 조건과 응답 구조에 따라 동작이 달라질 수 있다.

### 4.1 달 정보 조회 흐름

```mermaid
flowchart TD
    A["날짜 선택 · 조회 버튼"] --> B["위치 설정 파일 읽기"]
    B --> C["Volley로 USNO 요청"]
    C --> D{"응답 수신"}
    D -->|실패| E["오류 메시지 · 조회 상태 false"]
    D -->|성공| F["Gson으로 MoonData 파싱"]
    F --> G["월출·월몰, 밝기, 위상 이미지 표시"]
    F --> H["Open-Meteo 날씨 요청"]
    H --> I["선택 날짜 T20:00 인덱스 검색"]
    I --> J["구름량·강수량·기온 출력"]
    J --> K["관측 추천도 계산"]
```

<table>
<tr><th>날짜 선택</th><th>달 정보 조회</th><th>기상 및 관측 점수</th></tr>
<tr>
<td align="center"><img src="docs/assets/date_picker.jpg" width="200" alt="DatePickerDialog"></td>
<td align="center"><img src="docs/assets/main_moon.jpg" width="200" alt="달 위상 조회 화면"></td>
<td align="center"><img src="docs/assets/main_score.jpg" width="200" alt="날씨 및 관측 점수 결과"></td>
</tr>
</table>

위상은 API의 영문 위상명을 기준으로 한글 이름과 대응하는 Drawable 리소스를 선택한다. 코드에는 삭, 초승달, 상현달, 차오르는 둥근달, 보름달, 기우는 둥근달, 하현달, 그믐달의 **8개 위상 이미지**가 포함되어 있다. 위상명이 없거나 인식하지 못하면 날짜 기반의 간단한 대체 규칙을 사용한다(정밀한 천문 계산은 아님).

전체 메인 화면: [실제 스크롤 화면](docs/assets/main_full.jpg)

### 4.2 음력 캘린더

<p align="center"><img src="docs/assets/lunar_calendar.jpg" width="270" alt="음력 캘린더 날짜 조회 결과"></p>

- CalendarView의 날짜 변경 이벤트로 양력 날짜를 선택한다.
- 한국천문연구원 API 응답에서 음력 연도, 월, 일, 윤달 여부를 파싱한다.
- 음력 일을 월령 근사값으로 사용하며, 초기 위상·밝기를 간단한 규칙으로 계산한다.
- 이어서 USNO 달 정보 API를 호출하여 위상, 실제 조명 비율, 월출 및 월몰 정보를 반영한다.
- 음력 조회에는 별도의 공공데이터포털 인증키가 필요하다.

## 5. 관측 추천도 알고리즘

달 관측 가능성을 직관적으로 표현하기 위해 달 밝기, 구름량, 강수량을 세 개의 구간 점수로 변환하고 합산한다. 기온은 관측에 참고할 수 있도록 표시하지만 점수 계산에는 포함하지 않는다.

### 5.1 점수 계산 기준

`MainActivity.calculateFinalScore()`에 구현된 실제 분기 조건이다.

| 평가 요소 | 조건 | 배점 |
|---|---|---:|
| **달 밝기** (최대 40점) | 80% 이상 | 40 |
| | 50% 이상 ~ 80% 미만 | 25 |
| | 20% 이상 ~ 50% 미만 | 10 |
| | 20% 미만 | 0 |
| **구름량** (최대 30점) | 20% 이하 | 30 |
| | 20% 초과 ~ 50% 이하 | 20 |
| | 50% 초과 ~ 80% 이하 | 10 |
| | 80% 초과 | 0 |
| **강수량** (최대 30점) | 0 mm | 30 |
| | 0 mm 초과 ~ 1 mm 미만 | 15 |
| | 1 mm 이상 | 0 |

> 최종 점수 = 달 밝기 점수 + 구름량 점수 + 강수량 점수 (최대 100점)

| 점수 | 평가 |
|---|---|
| 80~100 | 관측 매우 좋음 |
| 60~79 | 관측 좋음 |
| 40~59 | 보통 |
| 0~39 | 관측 어려움 |

### 5.2 실제 관측 결과 사례

| 발표자료 화면에 기록된 값 | 사례 1 | 사례 2 |
|---|---:|---:|
| 달 밝기 | 6% | 97% |
| 구름량 | 79% | 13% |
| 강수량 | 0 mm | 0 mm |
| 밝기 점수 | 0 | 40 |
| 구름 점수 | 10 | 30 |
| 강수 점수 | 30 | 30 |
| **최종 점수** | **40점 (보통)** | **100점 (매우 좋음)** |

사례 1은 메인 조회 화면, 사례 2는 저장된 관측 기록 화면의 실제 표시값이다. 두 사례는 위 배점 규칙과 일치한다. 관측 점수는 설계한 휴리스틱으로서 실제 관측 성공 확률을 의미하지 않으며, 달의 고도·지평선·광공해 등의 모든 관측 조건을 반영하지 않는다.

## 6. 달 나침반 — 센서 데이터 처리 및 방향 제어

<p align="center"><img src="docs/assets/compass_demo.gif" width="760" alt="발표자료의 센서 방향 변화에 따른 나침반 동작 시연"></p>
<p align="center">발표자료에서 발췌한 에뮬레이터 센서 변화 기반 나침반 동작 시연</p>

센서 기반 방위각과 서버에서 받은 달의 방위각을 비교하여 사용자가 휴대폰을 어느 방향으로 얼마나 회전해야 하는지 안내한다. 달의 고도각도 별도로 표시한다.

### 6.1 신호 처리 파이프라인

```mermaid
flowchart TD
    A["Accelerometer · 중력 방향"] --> B["센서 Low-pass filter · α=0.18"]
    C["Magnetometer · 자기장 방향"] --> B
    B --> D["SensorManager.getRotationMatrix"]
    D --> E["getOrientation · 방위각 계산"]
    E --> F["GeomagneticField · 자기 편각 보정"]
    F --> G["최단 각도 기반 Smoothing · α=0.16"]
    G --> H["1도 변화 임계값 · 70ms 갱신 제한"]
    H --> I["현재 스마트폰 방위각"]
    H --> J["나침반 이미지 역방향 회전"]
    K["USNO celnav · Moon azimuth / altitude"] --> L["최단 방위각 차 계산"]
    I --> L
    L --> M["좌·우 회전 각도 안내 / 고도 표시"]
```

### 6.2 센서 안정화

센서 측정값의 흔들림을 줄이기 위해 각 축에 Low-pass filter를 적용했다.

$$
s_t = s_{t-1} + 0.18(r_t-s_{t-1})
$$

- 가속도 센서와 자기장 센서의 값을 모두 수신한 경우 회전행렬을 계산한다.
- 회전행렬에서 방위각을 추출하고 0~360° 범위로 정규화한다.
- `GeomagneticField.getDeclination()`을 적용하여 자기북 기반 방위각을 진북 기준에 가깝게 보정한다.
- 방위각 자체에도 별도의 각도 Smoothing 계수 0.16을 적용한다.
- 방위각 변화가 1° 미만이거나 마지막 갱신 후 70 ms가 지나지 않았다면 화면 갱신을 생략한다.
- 나침반 이미지는 계산된 최단 각도 변화량의 반대 방향으로 회전시키며 140 ms 애니메이션을 적용한다.

### 6.3 360° 경계 및 최단 회전 각도

단순한 각도 차 계산은 359°에서 1°로 이동할 때 -358° 회전으로 해석될 수 있다. 이를 방지하기 위해 차이를 -180°~180° 범위로 변환한 후 해당 방향으로 보정한다.

```java
float diff = toAngle - fromAngle;
if (diff > 180) {
    diff -= 360;
}
if (diff < -180) {
    diff += 360;
}
```

| 현재 방향 | 목표 방향 | 계산 결과 |
|---:|---:|---|
| 350° | 10° | +20° (오른쪽) |
| 10° | 350° | -20° (왼쪽) |
| 90° | 180° | +90° (오른쪽) |

위 표는 각도 처리 로직을 설명하는 계산 예시이며 실제 센서 시험의 측정값은 아니다. 실제 안내 문자열은 정수 각도 차의 크기에 따라 다음과 같이 달라진다.

| 회전 차이의 절댓값 | 안내 |
|---|---|
| 15° 미만 | 현재 방향 근처에 달이 있음 |
| 15° 이상 ~ 35° 미만 | 왼쪽 또는 오른쪽으로 조금 회전 |
| 35° 이상 | 왼쪽 또는 오른쪽으로 구체적인 회전 각도 표시 |

<p align="center"><img src="docs/assets/compass_screen.jpg" width="290" alt="현재 방위각, 달 방위각, 고도 및 회전 안내 화면"></p>

달 방향 조회 버튼을 누르면 현재 UTC와 저장한 관측 위치로 API를 요청한다. Moon 객체의 고도값이 코드에서 음수로 판단되면 지평선 아래라는 메시지를 표시하며, Moon 데이터가 없으면 조회 불가 안내를 제공한다.

센서 리스너는 `onResume()`에서 등록하고 `onPause()`에서 해제한다. 자기장 센서 또는 가속도 센서 미탑재 시 지원 불가 안내를 제공하고, 자기장 센서 정확도가 낮다고 보고되면 8자 움직임으로 나침반 보정을 유도한다.

## 7. 관측 기록 및 위치 관리

### 7.1 관측 기록 저장

<table>
<tr><th>만족도 · 메모 입력</th><th>저장 기록 조회</th></tr>
<tr><td align="center"><img src="docs/assets/main_record.jpg" width="270" alt="RatingBar, EditText 및 사진 저장 버튼"></td><td align="center"><img src="docs/assets/observation_record.jpg" width="270" alt="저장된 관측 데이터와 달 사진"></td></tr>
</table>

```mermaid
flowchart TD
    A["관측 만족도와 메모 입력"] --> B{"달 정보 조회 완료?"}
    B -->|아니오| C["먼저 달 정보 조회 안내"]
    B -->|예| D["카메라 Intent 실행"]
    D --> E{"사진 촬영 결과 수신?"}
    E -->|취소 또는 실패| F["Toast 메시지"]
    E -->|성공| G["Bitmap을 JPEG로 저장"]
    G --> H["날짜별 TXT에 관측 정보와 사진 파일명 기록"]
    H --> I["MemoActivity에서 날짜 선택"]
    I --> J["TXT 읽기 · 사진 파일명 추출"]
    J --> K["TextView와 ImageView 출력"]
```

관측 당시의 날짜, 시각, 위상, 밝기, 월출·월몰, 구름량, 강수량, 기온, 점수, 만족도, 사진 파일명 및 메모를 하나의 날짜별 TXT 파일에 저장한다. 카메라를 호출하고 결과로 반환된 Bitmap을 JPEG(품질 90)로 저장한다.

| 파일 | 내용 |
|---|---|
| `moon_2026_6_2.txt` | 날짜별 관측 정보 및 사용자 메모 |
| `moon_photo_2026_06_02_035902.jpg` | 날짜와 저장 시각을 기반으로 한 사진 파일명 예시 |
| `moon_settings.txt` | 입력한 관측 위치 위도·경도 |

`Context.MODE_PRIVATE`로 앱 내부 저장소에 저장하며 DB나 외부 업로드 서버는 사용하지 않는다. 동일한 날짜에 다시 기록을 저장하면 기존 TXT 파일은 덮어쓴다. MemoActivity는 날짜에 대응하는 TXT를 읽어 사진 파일명 줄을 화면 텍스트에서 제외하고, 해당 사진은 별도 ImageView에 표시한다.

### 7.2 관측 위치 설정

<p align="center"><img src="docs/assets/settings_redacted.jpg" width="270" alt="관측 위치 설정 화면, 실제 좌표는 마스킹됨"></p>

- 위도(-90~90°), 경도(-180~180°)를 EditText에 직접 입력하고 범위를 확인한다.
- 설정 파일을 읽어 MainActivity, CalendarActivity, CompassActivity의 외부 API 요청에 공통으로 활용한다.
- 위치는 GPS에서 자동 취득하지 않고 사용자가 수동 설정한다.
- 공개용 화면은 원본 위치 좌표를 마스킹하였다.

## 8. UI 및 그래픽 구현

<table>
<tr><th>Drawer 메뉴</th><th>별똥별 배경 애니메이션</th></tr>
<tr><td align="center"><img src="docs/assets/drawer_menu.jpg" width="245" alt="다섯 개 화면 Drawer 메뉴"></td><td align="center"><img src="docs/assets/moon_animation.gif" width="330" alt="Canvas 별똥별 애니메이션"></td></tr>
</table>

### DrawerLayout

현재 화면과 목표 화면을 비교하여 같은 화면인 경우 Drawer만 닫고, 다른 화면인 경우 명시적 Intent를 호출하여 이전 Activity를 종료한다. 공통 동작을 MoonDrawer 클래스에 구현하여 화면별 중복 코드를 줄였다.

### Canvas 그래픽

`StarBilliardView`는 View를 상속하는 커스텀 뷰이다.

- 고정 별 45개 및 움직이는 별똥별 7개를 구성한다.
- `Canvas.drawCircle()`으로 별과 머리 부분을, `Canvas.drawLine()`으로 꼬리를 그린다.
- 별똥별의 위치·속도·크기·투명도를 난수로 설정하고 화면 범위를 벗어나면 재생성한다.
- `Handler.postDelayed()`와 `invalidate()`를 활용해 30 ms 간격의 갱신을 요청한다.
- View가 화면에 연결될 때 애니메이션을 시작하고 분리될 때 콜백을 제거한다.

## 9. 결과 및 개선 방향

### 9.1 구현 결과

원본 발표자료와 보고서의 실제 화면 및 시연을 기반으로 구현 상태를 정리하였다.

| 검증 시나리오 | 확인 자료·구현 상태 |
|---|---|
| 달 위상·월출·월몰·날씨 조회 | 메인 화면 스크린샷 |
| 관측 추천도 40점 및 100점 | 원본 메인 조회 및 날짜별 기록 화면, 배점 로직 일치 |
| 양력 선택 후 음력 정보 조회 | 음력 캘린더 화면 |
| 기록 저장 후 텍스트·사진 조회 | 관측 기록 화면 |
| 센서 변화에 따른 나침반 동작 | 나침반 시연 GIF 및 센서 코드 |
| 현재·달 방위각 및 회전 방향 안내 | 나침반 결과 화면 |
| 위치 설정 및 메뉴 전환 | 발표자료 화면 및 구현 코드 |
| 별똥별 반복 애니메이션 | 실제 시연 GIF |

원본 보고서에는 개발 중 다른 스마트폰의 기본 나침반과 비교하여 방향값 및 흔들림 보정을 확인했다고 기록되어 있다. 다만 정량적인 센서 오차 데이터, 반복 시험 횟수, 실제 관측 성공률 및 별도 성능 로그는 제공되지 않아 해당 수치를 주장하지 않는다.

### 9.2 한계 및 향후 개선 방향

| 확인한 한계 | 개선 방향 |
|---|---|
| 자기장 센서가 없는 기기에서 방향 계산 제약 | 센서 미지원 시 방향 안내 기능을 명확히 비활성화 |
| 날씨 조회 가능 날짜 범위 및 API 응답 형식 의존 | 날짜 사전 검증, 오류 원인별 UI 안내 |
| 일부 API 실패 시 대체값으로 점수를 계산하는 기존 로직 | 유효 데이터 확인 후 점수 산출, 조회 실패 시 점수 숨김 |
| 비동기 응답 및 기록 저장 시점 관리 | 요청 식별자, 응답 일치 검증, 모든 필요한 정보 수신 후 저장 |
| 수동 위도·경도 입력 | GPS 자동 설정 또는 지도 기반 위치 선택 |
| 달 방향 API는 버튼으로 조회한 시점의 값 사용 | 일정 주기 갱신 및 오래된 달 방향 값 표시 |
| 달 방향 안내는 텍스트 중심 | 달 방향 화살표와 스마트폰 자세 기반의 시각 가이드 |
| 기록의 날짜별 단일 TXT 및 카메라 썸네일 저장 | 구조화된 DB, 고해상도 촬영, 기록 관리 개선 |
| 관측 점수는 경험적 가중치 규칙 | 달 고도·광공해·관측 성공 사례를 반영한 정량 검증 |

## 10. 저장소 구성

```text
Lunar_Guide/
├── README.md
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/moon/
│       │   │   ├── MainActivity.java
│       │   │   ├── CalendarActivity.java
│       │   │   ├── CompassActivity.java
│       │   │   ├── MemoActivity.java
│       │   │   ├── SettingsActivity.java
│       │   │   ├── MoonDrawer.java
│       │   │   ├── StarBilliardView.java
│       │   │   └── API 응답 모델 클래스
│       │   └── res/
│       │       ├── layout/
│       │       ├── drawable/
│       │       └── values/
│       ├── androidTest/
│       └── test/
├── docs/assets/             # 원본 발표자료의 실행 화면 및 GIF
├── gradle/                  # Wrapper 및 버전 카탈로그
├── gradlew
├── gradlew.bat
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
└── .gitignore
```

## 11. 실행 방법

### 11.1 Android Studio에서 실행

1. 프로젝트 전체를 다운로드한 후 Android Studio에서 `settings.gradle.kts`가 있는 폴더를 Open 한다.
2. 원본 설정의 Android SDK 36.1 및 JDK 21(Gradle daemon 설정)을 준비한다.
3. Gradle Sync를 실행하고 앱 모듈을 선택한다.
4. 에뮬레이터 또는 Android 실기기에서 실행한다. 센서 및 카메라 검증은 실기기 사용을 권장한다.

Windows PowerShell에서 SDK 및 Gradle 환경이 설정되어 있다면 다음 명령으로 빌드를 시도할 수 있다.

```powershell
.\gradlew.bat :app:assembleDebug
```

Linux/macOS:

```bash
chmod +x gradlew
./gradlew :app:assembleDebug
```

### 11.2 음력 API 인증키 설정

공개 GitHub 저장소의 보안을 위해 원본 코드에 하드코딩된 공공데이터포털 인증키를 제거했다. 음력 캘린더를 사용하려면 해당 음양력 정보 API의 본인 인증키를 발급받아 사용자 홈의 Gradle 설정 파일에 추가한다.

- Windows: `%USERPROFILE%\.gradle\gradle.properties`
- Linux/macOS: `~/.gradle/gradle.properties`

```properties
LUNAR_API_KEY=YOUR_OWN_DECODED_SERVICE_KEY
```

또는 빌드 환경에서 같은 이름의 환경변수를 제공할 수 있다. 코드에서 URL 인코딩하므로 디코딩된 키를 사용한다. 실제 값을 프로젝트의 공개 파일에 적거나 커밋하지 않는다. 키가 설정되어 있지 않으면 음력 조회 시 안내 메시지가 표시된다. 다른 화면은 이 음력 API 키를 사용하지 않는다.

빌드된 APK에는 BuildConfig 값이 포함될 수 있으므로 본인의 유효 키로 빌드한 APK를 공개 배포하지 않도록 주의한다. 실제 운영 앱에서는 서버 측 인증키 관리 등의 추가 설계가 필요하다.

## 12. 배포 및 검증 범위

- 제출 당시의 Android Studio Java 소스, 레이아웃, Drawable 리소스 및 Gradle 구성은 보존하고, 공개용 인증키 설정만 변경하였다.
- 원본 발표자료의 실제 앱 화면 및 GIF를 사용하였다. 개인정보가 포함될 수 있는 전체 보고서와 발표자료는 포함하지 않았다.
- `.gradle/`, `.idea/`, `app/build/`, APK, `local.properties` 등 캐시·빌드 산출물·사용자별 환경 설정을 제외하였다. 재빌드에 필요한 Gradle Wrapper는 포함한다.
- 원본 보고서에 따르면 달 위상 사진은 NASA 이미지를 활용하였다. 개별 사진 및 나침반 이미지의 출처·재배포 조건은 제공 자료에서 완전히 확인되지 않았으므로 공개 배포 전에 확인이 필요하다.
- 본 포트폴리오 정리 과정에서는 코드와 리소스, 원래 시연 자료를 대조하고 Android XML 리소스 17개가 정상적으로 파싱되는지 확인하였다. Android SDK 및 외부 API 인증키가 없는 환경이므로 전체 APK 재빌드 및 실기기 재시험은 진행하지 못하였다.
