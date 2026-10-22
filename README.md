# BadgeAll v1.1 (LSPosed 모듈)

OnePlus 15 (ColorOS/OxygenOS 17)에서 서드파티 앱(카카오톡, 크롬 등)에도
숫자 앱 아이콘 배지를 표시합니다.

## 동작 원리
1. com.oplus.notificationmanager : 숫자 배지 "지원 여부" 판단을 전부 true로
2. com.android.launcher          : 해외판 전용 기능(isAllSupportNumBadge)을 켜서,
                                   앱이 숫자를 직접 보고하지 않아도 알림 개수로 숫자 표시

## 빌드 (택 1)
1. GitHub에 올리기 -> Actions -> "Build APK" 실행 -> 아티팩트 `BadgeAll-apk`
2. Android Studio에서 Build > Build APK

## 설치
1. 기존 BadgeAll 위에 덮어 설치 (versionCode 2)
2. LSPosed -> 모듈 -> BadgeAll: 범위(Scope)에 아래 둘 다 체크
   - com.oplus.notificationmanager
   - com.android.launcher  (시스템 런처)   <- v1.1에서 새로 필요
3. 재부팅 (또는 두 앱 강제 종료)
4. 설정 > 앱 아이콘 배지 > 뱃지 = 숫자, 해당 앱 토글 ON
5. 해당 앱 알림을 새로 받아서 확인

## 확인
LSPosed 로그에 다음 두 줄이 보여야 정상:
  [BadgeAll] [notificationmanager] isNumBadgeSupportForPackage hooked x1
  [BadgeAll] [launcher] isAllSupportNumBadge hooked x1
"후킹 실패" 줄이 보이면 그 로그를 알려 주세요.

## 제거
LSPosed에서 비활성화 후 재부팅. 시스템 파일은 수정하지 않습니다.
