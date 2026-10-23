package com.example.numbadgeall;

import java.util.Collection;
import java.util.Map;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * ColorOS 시스템 런처(com.android.launcher 17.3.12)의 숫자 배지 앱 제한 해제.
 * APK를 수정/재서명하지 않고 LSPosed 로 후킹만 한다.
 *
 * 1) FeatureOption.isAllSupportNumBadge() -> true
 *    허용 목록 밖의 앱도 숫자 배지(알림 개수 기반)를 쓸 수 있게 한다.
 * 2) NotificationBadgeManager(i3.e0).i(PackageUserKey)
 *    숫자 모드에서 알림 설정 앱이 허용 목록 밖 앱에 0(없음)을 주는 문제를 보정한다.
 *    원래 결과가 0 이고, 허용 목록 밖 앱이고, 다른 앱 중에 1(숫자)이 있으면(= 전체가 숫자 모드) 1 로 바꾼다.
 *    점(2) 모드는 건드리지 않으므로 점은 점으로, 숫자는 숫자로 표시된다.
 *
 * 2번의 i3.e0 / i / a 는 난독화된 이름이라 런처 버전이 바뀌면 달라질 수 있다.
 */
public class MainHook implements IXposedHookLoadPackage {
    private static final String TAG = "[NumBadgeAll] ";
    private static final String TARGET_PKG = "com.android.launcher";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGET_PKG.equals(lpparam.packageName)) {
            return;
        }
        final ClassLoader cl = lpparam.classLoader;

        try {
            Class<?> feature = XposedHelpers.findClass("com.android.common.config.FeatureOption", cl);
            XposedBridge.hookAllMethods(feature, "isAllSupportNumBadge",
                    XC_MethodReplacement.returnConstant(Boolean.TRUE));
            XposedBridge.log(TAG + "hook1 ok: FeatureOption.isAllSupportNumBadge");
        } catch (Throwable t) {
            XposedBridge.log(TAG + "hook1 failed: " + t);
        }

        try {
            final Class<?> dotUtils = XposedHelpers.findClass("com.android.launcher3.dot.DotUtils", cl);
            Class<?> keyCls = XposedHelpers.findClass("com.android.launcher3.util.PackageUserKey", cl);
            XposedHelpers.findAndHookMethod("i3.e0", cl, "i", keyCls, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Object r = param.getResult();
                        if (!(r instanceof Integer) || ((Integer) r) != 0) {
                            return;
                        }
                        Object key = param.args[0];
                        if (key == null) {
                            return;
                        }
                        String pkg = (String) XposedHelpers.getObjectField(key, "mPackageName");
                        Object outside = XposedHelpers.callStaticMethod(dotUtils, "isPkgOutsideWhiteList", pkg);
                        if (!(outside instanceof Boolean) || !((Boolean) outside)) {
                            return;
                        }
                        Object cache = XposedHelpers.getObjectField(param.thisObject, "a");
                        if (cache instanceof Map) {
                            Collection<?> values = ((Map<?, ?>) cache).values();
                            if (values.contains(Integer.valueOf(1))) {
                                param.setResult(1);
                            }
                        }
                    } catch (Throwable t) {
                        XposedBridge.log(TAG + "hook2 error: " + t);
                    }
                }
            });
            XposedBridge.log(TAG + "hook2 ok: i3.e0.i (number mode, unsupported app: 0 -> 1)");
        } catch (Throwable t) {
            XposedBridge.log(TAG + "hook2 failed (런처 버전이 바뀌었을 수 있음): " + t);
        }
    }
}
