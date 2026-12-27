# ClipFlood

삼성 One UI 클립보드 기록 자동 정리 앱

패키지: `works.eub.clipflood`

## 배경

삼성 One UI는 사용자가 복사한 텍스트·이미지·링크 등을 **암호화 없이 일반 텍스트로 기기에 영구 저장**합니다. 자동 삭제 메커니즘이 없어, 비밀번호·계좌번호 등 민감 정보가 클립보드 기록에 계속 남아 보안 위험이 됩니다.

- **기기 분실/도난** 시 잠금 해제된 상태에서 모든 클립보드 기록 노출 가능
- **악성코드** (StilachiRAT 등)가 클립보드 데이터를 실시간 탈취 가능
- 타사 키보드(Gboard 등)의 자동 삭제 설정을 삼성 시스템 레벨 클립보드가 무력화

삼성도 자사 커뮤니티에서 이 문제를 **보안 위험**으로 인정했으나, 현재까지 공식 해결책이 나오지 않은 상태입니다.

> 참고 기사: [삼성 스마트폰 One UI, 치명적 보안 결함.. 사용자 데이터 '무방비 노출'](https://www.securityfact.co.kr/6246) - 시큐리티팩트, 2025.04.23
> (본 앱은 해당 기사에서 제기된 문제의 실용적 해결책으로 제작되었습니다.)

## 작동 원리

Samsung의 클립보드 기록은 제한된 수의 항목을 유지합니다. 이 앱은 N개의 더미 클립(`.0`, `.1`, `.2`, ...)을 연속으로 주입(flood)하여 기존 기록을 밀어내는 방식으로 동작합니다. (기본값 70개, 앱 내에서 조정 가능)

1. `ClipboardManager.setPrimaryClip()`을 100ms 간격으로 N회 호출 (기본 70회, 약 7초)
2. 각 호출 시 유니크한 짧은 문자열(`.$i`)로 기존 클립을 교체
3. 기존 기록이 모두 밀려나고 더미 클립만 남음
4. 마지막에 `.` 하나만 남기고 종료

Edge panel에 고정(pin)된 클립은 영향을 받지 않습니다.

> **클립보드 저장 개수 참고**
> - 삼성 공식 가이드: One UI 3.0+ 기준 **최대 40개** ([삼성전자서비스](https://www.samsungsvc.co.kr/solution/354911))
> - One UI 6.1 사용자 제보: 60개 이상으로도 계속 저장되어 **고정된 상한이 없는 것으로 보임** ([Samsung Members](https://r1.community.samsung.com/t5/galaxy-s/oneui6-1-samsung-is-keeping-even-more-passwords/td-p/26302649))
> - 본 앱은 기본 70개를 플러드하며, 1~500개로 조정할 수 있습니다. 기기에 따라 이전 기록이 남을 수 있으니 실행 후 클립보드 기록을 확인하세요.

## 기능

- **수동 플러드**: 버튼 한 번으로 N개 더미 클립 즉시 주입 (기본 70개, 앱 내에서 개수 조정 가능)
- **스케줄 자동 실행**: 매일 설정한 시각 이후에 자동 실행 (기본 02:00)
  - `JobScheduler` 사용. 정각 실행은 보장되지 않으며 Doze, 배터리 최적화로 늦어질 수 있음
  - 재부팅 후에도 예약 유지 (`setPersisted`)
  - 마지막 예약 실행 시각을 앱 화면에 표시
  - 배터리가 "제한 없음"이 아니면 앱 설정 화면을 여는 버튼 표시 (직접 요청 권한은 Google Play 제한 대상이라 사용하지 않음)
- **한국어/영어 UI**: 폰 언어를 따르며, Android 13+에서는 앱 상단의 지구본 버튼(시스템의 앱별 언어 설정)으로 따로 선택 가능

## 요구사항

- 삼성 갤럭시 One UI 기기 (Android 8.0+)
- Samsung Keyboard 또는 Samsung clipboard edge panel 사용 환경

## 빌드

```bash
cd clipflood
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

테스트:
```bash
./gradlew test lint
```

릴리즈 AAB 빌드 (`local.properties` 또는 `~/.gradle/gradle.properties`에 `keystore.file`, `keystore.password`, `keystore.keyAlias`, `keystore.keyPassword` 설정. 없으면 서명 없이 빌드됨):
```bash
./gradlew bundleRelease
# app/build/outputs/bundle/release/app-release.aab
```

## 권한

| 권한 | 용도 | 부여 방식 |
|------|------|----------|
| `RECEIVE_BOOT_COMPLETED` | 재부팅 후 예약 유지 | 설치 시 자동 |

## 보안

소스 코드 공개 리뷰 결과:
- 개인정보(이메일, IP, API 키, 토큰) 없음
- 외부에 노출된 컴포넌트는 런처 화면과 `FloodJobService`뿐이며, 후자는 `BIND_JOB_SERVICE` 권한으로 시스템만 호출 가능
- `allowBackup="false"` — ADB 클립보드 백업 방지
- 네트워크 미사용, 타앱 데이터 읽지 않음

## 참고

- **예약에 `AlarmManager`를 쓰지 않는 이유**: 정확한 알람(`USE_EXACT_ALARM`)은 Google Play에서 알람·캘린더 앱 위주로 허용됨
- **의존성 최소화**: AndroidX, AppCompat 외 추가 라이브러리 없음
- ContentProvider 방식 (`content://com.samsung.android.clipboardprovider/clipboard`)은 OneUI 5+에서 차단되어 사용 불가
