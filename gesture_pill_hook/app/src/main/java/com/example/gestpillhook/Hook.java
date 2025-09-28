package com.example.gestpillhook;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.XC_MethodHook;
import android.view.View;

public class Hook implements IXposedHookLoadPackage {
    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!"com.android.systemui".equals(lpparam.packageName)) return;

        try {
            Class<?> navClass = XposedHelpers.findClassIfExists("com.android.systemui.navigationbar.NavigationBarView", lpparam.classLoader);
            if (navClass != null) {
                XposedHelpers.findAndHookMethod(navClass, "onFinishInflate", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                        try {
                            Object thiz = param.thisObject;

                            Object pill = null;
                            String[] names = new String[]{"mGesturePill", "mBackGesturePill", "gesturePill", "mPillView"};
                            for (String n : names) {
                                try {
                                    pill = XposedHelpers.getObjectField(thiz, n);
                                    if (pill != null) break;
                                } catch (Throwable ignored) {}
                            }

                            if (pill instanceof View) {
                                ((View) pill).setVisibility(View.VISIBLE);
                                ((View) pill).setClickable(false);
                                try { ((View) pill).setAlpha(1.0f); } catch (Throwable ignored) {}
                            }
                        } catch (Throwable t) {
                            XposedHelpers.log("GestPill: afterHook error: " + t.getMessage());
                        }
                    }
                });

                try {
                    XposedHelpers.findAndHookMethod(navClass, "setNavigationBarHiddenForFullscreen", boolean.class, new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                            param.args[0] = false;
                        }
                    });
                } catch (Throwable ignored) {}
            }

            Class<?> visibilityController = XposedHelpers.findClassIfExists("com.android.systemui.navigationbar.gestural.GesturePillController", lpparam.classLoader);
            if (visibilityController != null) {
                try {
                    XposedHelpers.findAndHookMethod(visibilityController, "updateVisibility", new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                            param.setResult(null);
                        }
                    });
                } catch (Throwable ignored) {}
            }

        } catch (Throwable t) {
            XposedHelpers.log("GestPill: top-level error: " + t.getMessage());
        }
    }
}
