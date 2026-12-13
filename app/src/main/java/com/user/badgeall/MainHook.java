package com.user.badgeall;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * 모든 앱에 숫자 앱 아이콘 배지를 표시한다 (OnePlus 15, ColorOS 17).
 *
 * v1.3: 알림 관리자 쪽을 프레임워크 OplusNotificationManager.isNumbadgeSupport 후킹으로 변경
 *       (NotificationBackend가 난독화 클래스 w8.q로 바뀜).
 * v1.2: 시스템 업데이트로 런처의 FeatureOption 클래스가 사라지고 해외판 플래그가
 *       난독화된 정적 필드(rp3.N)로 바뀌어 v1.1의 후킹이 빗나갔다.
 *       난독화되지 않은 클래스(OplusDotInfo)만 후킹하도록 바꿨다.
 *
 * [1] com.oplus.notificationmanager
 *     NotificationBackend.isNumBadgeSupportForPackage(...) -> true
 *     (설정 화면 토글 + 숫자 모드에서 앱이 "미지원"으로 처리되지 않게)
 *
 * [2] com.android.launcher  (OplusDotInfo, 클래스명이 난독화되지 않음)
 *     - isFakeNumberBadge()  -> 해외판 플래그 대신 인스턴스 값(mIsFakeNumberBadge)만 사용
 *     - getNumberCount()     -> 숫자 모드인데 앱이 보고한 숫자가 0이면 알림 개수(getTotalCount) 사용
 *     - canShowBadgeNumber() -> 위와 같은 조건이면 true
 *     - (구버전 호환) FeatureOption.isAllSupportNumBadge() -> true, 클래스가 있을 때만
 */
public class MainHook implements IXposedHookLoadPackage {

    private static final String PKG_NM = "com.oplus.notificationmanager";
    private static final String PKG_LAUNCHER = "com.android.launcher";
    private static final String TAG = "[BadgeAll] ";

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) {
        if (PKG_NM.equals(lpparam.packageName)) {
            hookNotificationManager(lpparam.classLoader);
        } else if (PKG_LAUNCHER.equals(lpparam.packageName)) {
            hookLauncher(lpparam.classLoader);
        }
    }

    private static void hookNotificationManager(ClassLoader cl) {
        int total = 0;
        // (v1.3) 새 빌드: 난독화된 백엔드(w8.q)가 프레임워크의
        // android.app.OplusNotificationManager.isNumbadgeSupport(String,int)를 호출해 지원 여부를 판단한다.
        // 프레임워크 클래스는 난독화되지 않으므로 이것을 후킹한다.
        try {
            Class<?> onm = XposedHelpers.findClassIfExists("android.app.OplusNotificationManager", cl);
            if (onm == null) {
                XposedBridge.log(TAG + "[notificationmanager] OplusNotificationManager 없음");
            } else {
                int n = XposedBridge.hookAllMethods(onm, "isNumbadgeSupport",
                        XC_MethodReplacement.returnConstant(Boolean.TRUE)).size();
                total += n;
                XposedBridge.log(TAG + "[notificationmanager] isNumbadgeSupport hooked x" + n);
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + "[notificationmanager] isNumbadgeSupport 후킹 실패: " + t);
        }
        // (구버전 호환) NotificationBackend.isNumBadgeSupportForPackage
        try {
            Class<?> backend = XposedHelpers.findClassIfExists(
                    "com.oplus.notificationmanager.NotificationBackend", cl);
            if (backend != null) {
                int n = XposedBridge.hookAllMethods(backend, "isNumBadgeSupportForPackage",
                        XC_MethodReplacement.returnConstant(Boolean.TRUE)).size();
                total += n;
                XposedBridge.log(TAG + "[notificationmanager] (legacy) isNumBadgeSupportForPackage hooked x" + n);
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + "[notificationmanager] legacy 후킹 실패: " + t);
        }
        if (total == 0) {
            XposedBridge.log(TAG + "[notificationmanager] 후킹된 메서드 없음 (앱 버전 변경?)");
        }
    }

    private static void hookLauncher(ClassLoader cl) {
        // (구버전 호환) 예전 런처: FeatureOption.isAllSupportNumBadge()
        try {
            Class<?> fo = XposedHelpers.findClassIfExists("com.android.common.config.FeatureOption", cl);
            if (fo != null) {
                int n = XposedBridge.hookAllMethods(fo, "isAllSupportNumBadge",
                        XC_MethodReplacement.returnConstant(Boolean.TRUE)).size();
                XposedBridge.log(TAG + "[launcher] (legacy) isAllSupportNumBadge hooked x" + n);
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + "[launcher] legacy 후킹 실패: " + t);
        }

        final Class<?> info;
        try {
            info = XposedHelpers.findClassIfExists("com.android.launcher3.dot.OplusDotInfo", cl);
        } catch (Throwable t) {
            XposedBridge.log(TAG + "[launcher] OplusDotInfo 조회 실패: " + t);
            return;
        }
        if (info == null) {
            XposedBridge.log(TAG + "[launcher] OplusDotInfo 없음 (런처 버전 변경?)");
            return;
        }

        // 1) 해외판 플래그와 무관하게 인스턴스 값만 사용 -> 알림 개수로 숫자 생성 경로 활성화
        try {
            int n = XposedBridge.hookAllMethods(info, "isFakeNumberBadge", new XC_MethodReplacement() {
                @Override
                protected Object replaceHookedMethod(MethodHookParam param) {
                    return XposedHelpers.getBooleanField(param.thisObject, "mIsFakeNumberBadge");
                }
            }).size();
            XposedBridge.log(TAG + "[launcher] isFakeNumberBadge hooked x" + n);
        } catch (Throwable t) {
            XposedBridge.log(TAG + "[launcher] isFakeNumberBadge 후킹 실패: " + t);
        }

        // 2) 숫자 모드인데 보고된 숫자가 0이면 알림 개수 사용
        try {
            int n = XposedBridge.hookAllMethods(info, "getNumberCount", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Object r = param.getResult();
                        if (r instanceof Integer && (Integer) r <= 0 && isNumberMode(param.thisObject)) {
                            int total = totalCount(param.thisObject);
                            if (total > 0) param.setResult(total);
                        }
                    } catch (Throwable ignored) { }
                }
            }).size();
            XposedBridge.log(TAG + "[launcher] getNumberCount hooked x" + n);
        } catch (Throwable t) {
            XposedBridge.log(TAG + "[launcher] getNumberCount 후킹 실패: " + t);
        }

        // 3) 위 조건이면 숫자 표시 가능으로 처리
        try {
            int n = XposedBridge.hookAllMethods(info, "canShowBadgeNumber", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Object r = param.getResult();
                        if (Boolean.FALSE.equals(r) && isNumberMode(param.thisObject)
                                && totalCount(param.thisObject) > 0) {
                            param.setResult(Boolean.TRUE);
                        }
                    } catch (Throwable ignored) { }
                }
            }).size();
            XposedBridge.log(TAG + "[launcher] canShowBadgeNumber hooked x" + n);
        } catch (Throwable t) {
            XposedBridge.log(TAG + "[launcher] canShowBadgeNumber 후킹 실패: " + t);
        }
    }

    private static boolean isNumberMode(Object dotInfo) {
        Object v = XposedHelpers.callMethod(dotInfo, "showBadgeNumber");
        return Boolean.TRUE.equals(v);
    }

    private static int totalCount(Object dotInfo) {
        Object v = XposedHelpers.callMethod(dotInfo, "getTotalCount");
        return v instanceof Integer ? (Integer) v : 0;
    }
}
