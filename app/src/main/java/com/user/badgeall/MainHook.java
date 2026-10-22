package com.user.badgeall;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * 모든 앱에 숫자 앱 아이콘 배지를 표시한다 (OnePlus 15, ColorOS/OxygenOS 17).
 *
 * [1] com.oplus.notificationmanager (NotificationCenter 17.100.013)
 *     NotificationBackend.isNumBadgeSupportForPackage(pkg, uid) -> true
 *     => 숫자 모드에서 미지원 앱이 "배지 없음(0)"으로 처리되던 것을 막고,
 *        설정 화면에 앱별 토글도 활성화된다. 프로바이더가 type=1(숫자)을 돌려준다.
 *
 * [2] com.android.launcher (런처 17.3.12)
 *     FeatureOption.isAllSupportNumBadge() -> true   (원래는 해외판(isExp)에서만 true)
 *     => 런처가 "지원 목록 밖" 앱에 대해 알림 개수로 숫자를 만든다(fake number badge).
 *        CN판에서는 앱이 OPPO 전용 API(app_badge_count)로 숫자를 직접 보고해야만
 *        숫자가 떴기 때문에 카카오톡 등은 항상 0이었다.
 *
 * 주의: 지원 패키지 목록(getSupportNumberBadgePackages)은 일부러 건드리지 않는다.
 *       목록에 넣으면 런처가 그 앱을 fake 대상에서 제외해 숫자가 0이 된다.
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
        try {
            Class<?> backend = XposedHelpers.findClass(
                    "com.oplus.notificationmanager.NotificationBackend", cl);
            int n = XposedBridge.hookAllMethods(backend, "isNumBadgeSupportForPackage",
                    XC_MethodReplacement.returnConstant(Boolean.TRUE)).size();
            XposedBridge.log(TAG + "[notificationmanager] isNumBadgeSupportForPackage hooked x" + n);
        } catch (Throwable t) {
            XposedBridge.log(TAG + "[notificationmanager] 후킹 실패 (앱 버전이 다를 수 있음): " + t);
        }
    }

    private static void hookLauncher(ClassLoader cl) {
        try {
            Class<?> fo = XposedHelpers.findClass(
                    "com.android.common.config.FeatureOption", cl);
            int n = XposedBridge.hookAllMethods(fo, "isAllSupportNumBadge",
                    XC_MethodReplacement.returnConstant(Boolean.TRUE)).size();
            XposedBridge.log(TAG + "[launcher] isAllSupportNumBadge hooked x" + n);
        } catch (Throwable t) {
            XposedBridge.log(TAG + "[launcher] 후킹 실패 (런처 버전이 다를 수 있음): " + t);
        }
    }
}
