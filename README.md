# BadgeAll (LSPosed 모듈)

OnePlus 15 (ColorOS/OxygenOS 17, NotificationCenter 17.100.013)에서
서드파티 앱에도 숫자 앱 아이콘 배지를 허용합니다.

## 빌드 (택 1)
1. GitHub에 새 저장소로 올리기 -> Actions 탭 -> "Build APK" 실행 -> 아티팩트 `BadgeAll-apk` 다운로드
2. Android Studio에서 폴더를 열고 Build > Build APK

## 설치
1. app-debug.apk 설치
2. LSPosed -> 모듈 -> BadgeAll 활성화 (범위: `com.oplus.notificationmanager` 가 자동 선택됨)
3. 재부팅
4. 설정 > 앱 아이콘 배지 > 뱃지 = 숫자 확인 후 카카오톡 알림 수신 테스트

## 확인
LSPosed 로그에 `[BadgeAll] isNumBadgeSupportForPackage hooked x1` 이 보여야 정상.
`... 후킹 실패` 또는 `클래스를 찾지 못함`이 보이면 그 로그를 알려 주세요.

## 제거
LSPosed에서 비활성화 후 재부팅. 시스템 파일은 수정하지 않습니다.
