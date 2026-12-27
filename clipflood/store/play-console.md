# Play Console 입력 초안

실제 화면의 문구가 다르면 화면의 설명을 우선합니다. 제출 전에 직접 확인하세요.

## 기본 정보

| 항목 | 값 |
|------|----|
| 앱 이름, 설명 | `listing/ko-KR`, `listing/en-US` |
| 기본 언어 | 한국어 (ko-KR), 번역으로 영어 (en-US) 추가 |
| 앱/게임, 가격 | 앱, 무료 |
| 카테고리 | 도구 |
| 개인정보처리방침 | https://github.com/eubnara/toolbox/blob/main/clipflood/PRIVACY.md (main 병합 후 열림) |

## 앱 콘텐츠

| 항목 | 답변 | 근거 |
|------|------|------|
| 광고 | 없음 | 광고 SDK 없음 |
| 광고 ID | 사용 안 함 | 관련 권한 없음 |
| 앱 액세스 | 모든 기능을 제한 없이 사용 가능 | 로그인 없음 |
| 데이터 보안 | 수집, 공유하는 데이터 없음 | 인터넷 권한 없음, 설정은 기기에만 저장 |
| 콘텐츠 등급 | 유틸리티, 모든 민감 항목 "아니요" | 사용자 제작 콘텐츠, 소통 기능 없음 |
| 타겟층 | 만 18세 이상 | 아동 대상 아님 |
| 정부, 금융, 건강 앱 | 해당 없음 | |
| 포그라운드 서비스, 정확한 알람 | 사용 안 함 | 1.1에서 제거 |

후원(인앱 결제)이나 광고를 넣으면 광고, 데이터 보안, 개인정보처리방침을 다시 작성해야 합니다.

## 심사 담당자용 메모 (영문)

```text
ClipFlood clears old entries from the Samsung One UI clipboard history by writing short dummy clips. The effect is visible only on Samsung Galaxy devices with the Samsung Keyboard. On other devices the app runs normally and shows a notice.

How to test on a Samsung device:
1. Copy a few texts and open the clipboard in the Samsung Keyboard.
2. Open ClipFlood and tap "Clear clipboard history". It takes about 7 seconds.
3. Open the clipboard again. The earlier texts have been pushed out.

The app never reads the clipboard, has no internet permission and needs no account.
```

## 이미지

| 파일 | 규격 |
|------|------|
| `images/icon.png` | 512x512, 32비트 PNG |
| `images/feature-ko.png`, `images/feature-en.png` | 1024x500, 알파 없는 PNG |
| `images/screenshot-{ko,en}-{1,2}.png` | 1080x1920, 알파 없는 PNG (휴대전화용, 언어별 2장) |

스크린샷에는 알림, 개인 정보, 실제로 복사한 내용이 보이지 않게 합니다.
