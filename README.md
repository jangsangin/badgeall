# BadgeAll v1.3 (LSPosed 모듈)

OnePlus 15 (ColorOS 17)에서 서드파티 앱(카카오톡, 크롬 등)에도 숫자 앱 아이콘 배지를 표시합니다.

## v1.3 변경

업데이트로 알림 관리자의 `NotificationBackend`가 난독화 클래스로 바뀌어 후킹이 빗나갔습니다. v1.3은 프레임워크 `android.app.OplusNotificationManager.isNumbadgeSupport`를 후킹해 모든 앱을 "숫자 배지 지원"으로 처리합니다. (LSPosed 로그에 `isNumbadgeSupport hooked x1`이 보여야 정상)

## v1.2 변경
시스템 업데이트로 런처의 FeatureOption 클래스가 사라지고 해외판 플래그가 난독화된 필드로 바뀌어
v1.1의 런처 후킹이 대상을 못 찾았습니다. v1.2는 난독화되지 않은 OplusDotInfo 클래스를 후킹합니다.

## 동작
1. com.oplus.notificationmanager : 숫자 배지 "지원 여부"를 전부 true로
2. com.android.launcher          : OplusDotInfo의 isFakeNumberBadge / getNumberCount / canShowBadgeNumber를
                                   조정해, 앱이 숫자를 직접 보고하지 않아도 알림 개수로 숫자를 표시

## 빌드 (택 1)
1. GitHub에 올리기 -> Actions -> "Build APK" 실행 -> 아티팩트 `BadgeAll-apk`
2. Android Studio에서 Build > Build APK

## 설치
1. 기존 BadgeAll 위에 덮어 설치 (versionCode 3)
2. LSPosed -> 모듈 -> BadgeAll 범위(Scope)에 둘 다 체크
   - com.oplus.notificationmanager
   - com.android.launcher
3. 재부팅 (또는 두 앱 강제 종료)
4. 설정 > 앱 아이콘 배지 > 뱃지 = 숫자, 해당 앱 토글 ON
5. 해당 앱 알림을 새로 받아서 확인

## 확인 (LSPosed 로그에서 "BadgeAll" 검색)
  [BadgeAll] [notificationmanager] isNumBadgeSupportForPackage hooked x1
  [BadgeAll] [launcher] isFakeNumberBadge hooked x1
  [BadgeAll] [launcher] getNumberCount hooked x1
  [BadgeAll] [launcher] canShowBadgeNumber hooked x1
"없음", "실패" 줄이 있으면 그 로그를 알려 주세요.

## 제거
LSPosed에서 비활성화 후 재부팅. 시스템 파일은 수정하지 않습니다.
