# KAPA 앱 (아이폰 · 안드로이드)

kapausa.org 사이트를 그대로 담은 앱이에요. 사이트를 고치면 앱도 바로 바뀌어요(앱 업데이트 필요 없음).
아이콘, 시작 화면, 인터넷 끊김 화면, (다음 단계) 푸시 알림만 앱 쪽에서 해요.

- 앱 이름: KAPA
- 번들 ID: `org.kapausa.app`
- 앱이 여는 주소: `https://kapausa.org/?app=1` (`capacitor.config.json`의 `server.url`)
- 만든 도구: Capacitor 7 (아이폰은 Swift Package Manager, CocoaPods 필요 없음)

## Mac에서 처음 한 번 준비

1. **Xcode** 설치: App Store에서 "Xcode" 검색 → 설치 → 한 번 열어서 추가 구성요소 설치까지 끝내기
2. **Node.js** 설치: https://nodejs.org 에서 LTS 버전 받아서 설치
3. 이 폴더(`kapa-app`)를 Mac에 받아 두기

## 아이폰에 처음 띄워 보기

터미널을 열고:

```bash
cd ~/Downloads/kapa-app      # 이 폴더를 둔 곳
npm install
npx cap sync ios
npx cap open ios             # Xcode가 열려요
```

Xcode에서:

1. 왼쪽 맨 위 **App** 프로젝트 → **TARGETS: App** → **Signing & Capabilities** 탭
2. **Team**에서 본인 Apple 개발자 계정 선택 (처음이면 Xcode › Settings › Accounts 에서 Apple ID 로그인)
3. 아이폰을 Mac에 케이블로 연결 → 위쪽 기기 목록에서 내 아이폰 선택 → ▶ (Run)
4. 아이폰에서 처음이면: 설정 › 개인정보 보호 및 보안 › **개발자 모드** 켜기 (재시동)

## 자주 쓰는 명령

| 하는 일 | 명령 |
|---|---|
| 설정·플러그인 바꾼 뒤 반영 | `npx cap sync` |
| Xcode 열기 | `npx cap open ios` |
| 안드로이드 스튜디오 열기 | `npx cap open android` |
| 아이콘·시작 화면 다시 만들기 (`assets/` 그림 바꾼 뒤) | `npm run assets` |

## 테스트 비행 (TestFlight) 으로 회원들에게 나눠 주기

Xcode › Product › **Archive** → Distribute App → App Store Connect → 업로드
→ appstoreconnect.apple.com 에서 TestFlight에 테스터 추가.
(처음 한 번은 App Store Connect에서 "새 앱"을 `org.kapausa.app` 번들 ID로 만들어야 해요.)

## 다음 단계

- [ ] 푸시 알림 (APNs 키 → Firebase에 등록 → `GoogleService-Info.plist` 넣기)
- [ ] 사이트에서 앱인지 알아보고 "홈 화면에 추가" 안내 숨기기, 안드로이드 뒤로 가기
- [ ] 안드로이드: Google Play 개발자 계정 만든 뒤 빌드

`GoogleService-Info.plist`, `google-services.json`, 서명 키(`*.keystore`)는 GitHub에 올리지 않아요(.gitignore).
