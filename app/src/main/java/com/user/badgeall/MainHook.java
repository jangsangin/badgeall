package com.user.badgeall;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * com.oplus.notificationmanager(NotificationCenter 17.100.013)에서
 * "숫자 배지 지원 앱" 판단을 전부 true로 바꾼다.
 *
 * 분석 결과:
 *  - Util.getBadgeInGlobalBadgeMode(지원여부, 앱옵션, 전역모드): 전역모드가 숫자(2)인데
 *    지원여부가 false이면 0(배지 없음)을 반환한다.
 *  - 지원여부는 NotificationBackend.isNumBadgeSupportForPackage(pkg, uid)가 결정한다.
 *  - 런처가 쓰는 "지원 패키지 목록"은 NotificationBackend.getSupportNumberBadgePackages().
 */
public class MainHook implements IXposedHookLoadPackage {

    private static final String TARGET = "com.oplus.notificationmanager";
    private static final String BACKEND = "com.oplus.notificationmanager.NotificationBackend";
    private static final String TAG = "[BadgeAll] ";

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) {
        if (!TARGET.equals(lpparam.packageName)) return;

        final Class<?> backend;
        try {
            backend = XposedHelpers.findClass(BACKEND, lpparam.classLoader);
        } catch (Throwable t) {
            XposedBridge.log(TAG + "NotificationBackend 클래스를 찾지 못함 (앱 버전이 다를 수 있음): " + t);
            return;
        }

        // 1) 앱별 숫자 배지 지원 여부 -> 항상 true
        try {
            int n = XposedBridge.hookAllMethods(backend, "isNumBadgeSupportForPackage",
                    XC_MethodReplacement.returnConstant(Boolean.TRUE)).size();
            XposedBridge.log(TAG + "isNumBadgeSupportForPackage hooked x" + n);
        } catch (Throwable t) {
            XposedBridge.log(TAG + "isNumBadgeSupportForPackage 후킹 실패: " + t);
        }

        // 2) 지원 패키지 목록 -> 설치된 모든 앱을 추가
        try {
            int n = XposedBridge.hookAllMethods(backend, "getSupportNumberBadgePackages",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            addAllInstalledPackages(param);
                        }
                    }).size();
            XposedBridge.log(TAG + "getSupportNumberBadgePackages hooked x" + n);
        } catch (Throwable t) {
            XposedBridge.log(TAG + "getSupportNumberBadgePackages 후킹 실패: " + t);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addAllInstalledPackages(XC_MethodHook.MethodHookParam param) {
        try {
            Object list = param.getResult();
            if (!(list instanceof List)) return;
            Object ctx = XposedHelpers.callMethod(param.thisObject, "getContext");
            if (ctx == null) return;
            Object pm = XposedHelpers.callMethod(ctx, "getPackageManager");
            List<?> apps = (List<?>) XposedHelpers.callMethod(pm, "getInstalledApplications", 0);
            Set<Object> have = new HashSet<>((List) list);
            for (Object ai : apps) {
                String pkg = (String) XposedHelpers.getObjectField(ai, "packageName");
                if (pkg != null && have.add(pkg)) {
                    ((List) list).add(pkg);
                }
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + "목록 확장 실패: " + t);
        }
    }
}
