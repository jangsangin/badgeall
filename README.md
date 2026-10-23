# NumBadgeAll
LSPosed 모듈. 시스템 런처(com.android.launcher 17.3.x)의 숫자 배지 앱 제한을 해제합니다.

## 빌드
- Android Studio에서 열고 Build > Build APK, 또는
- Gradle 8.9+ 설치 후 `gradle assembleRelease` → app/build/outputs/apk/release/app-release.apk
- GitHub에 올리면 Actions 탭에서 자동 빌드 (artifact에서 APK 다운로드)

## 사용
1. APK 설치 → LSPosed > 모듈에서 활성화, 범위는 "시스템 런처"(com.android.launcher)만 체크
2. 런처 강제 종료 또는 재부팅
3. 알림 설정의 배지 종류가 "숫자"이면 허용 목록 밖 앱도 숫자로, "점"이면 점으로 표시됨
확인: LSPosed 로그에 `hook1 ok`, `hook2 ok` 가 둘 다 보이면 정상
