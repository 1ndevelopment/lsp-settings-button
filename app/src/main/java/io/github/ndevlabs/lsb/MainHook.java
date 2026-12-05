package io.github.ndevlabs.lsb;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import java.lang.reflect.Proxy;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public final class MainHook implements IXposedHookLoadPackage {

    private static final String SETTINGS_PACKAGE = "com.android.settings";
    private static final String MANAGER_PACKAGE = "org.lsposed.manager";
    private static final String MANAGER_ACTIVITY = "org.lsposed.manager.ui.activity.MainActivity";
    private static final String PREFERENCE_KEY = "launch_lsposed";
    private static final String TAG = "[LaunchLSPosed] ";

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) {
        if (!SETTINGS_PACKAGE.equals(lpparam.packageName)) {
            return;
        }
        try {
            final ClassLoader hostClassLoader = lpparam.classLoader;
            Class<?> fragmentClass = XposedHelpers.findClass(
                    "androidx.preference.PreferenceFragmentCompat", hostClassLoader);
            // Preferences are fully built by the time the base onCreate returns.
            XposedBridge.hookAllMethods(fragmentClass, "onCreate", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Object fragment = param.thisObject;
                        if (fragment == null || !DevSettingsMatcher.isDeveloperOptions(
                                fragment.getClass().getName())) {
                            return;
                        }
                        addButton(fragment, hostClassLoader);
                    } catch (Throwable t) {
                        XposedBridge.log(TAG + "add button failed: " + t);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log(TAG + "hook failed: " + t);
        }
    }

    private static void addButton(Object fragment, ClassLoader hostClassLoader) {
        Object screen = XposedHelpers.callMethod(fragment, "getPreferenceScreen");
        if (screen == null
                || XposedHelpers.callMethod(screen, "findPreference", PREFERENCE_KEY) != null) {
            return;
        }
        Context context = (Context) XposedHelpers.callMethod(fragment, "getActivity");
        if (context == null) {
            return;
        }

        // Host classes (androidx.preference) are not visible to the module classloader,
        // so everything below is done through reflection.
        Object preference = XposedHelpers.newInstance(
                XposedHelpers.findClass("androidx.preference.Preference", hostClassLoader), context);
        XposedHelpers.callMethod(preference, "setKey", PREFERENCE_KEY);
        XposedHelpers.callMethod(preference, "setTitle", "Launch LSPosed");
        XposedHelpers.callMethod(preference, "setSummary", "Open the LSPosed manager");
        // First item of the first category, so it inherits the card background/rounded top.
        Object category = XposedHelpers.callMethod(screen, "findPreference", "debug_misc_category");
        Object group = category != null ? category : screen;
        Object memory = XposedHelpers.callMethod(screen, "findPreference", "memory");
        XposedHelpers.callMethod(preference, "setOrder",
                memory == null ? 1 : (int) XposedHelpers.callMethod(memory, "getOrder") - 1);

        Class<?> listenerClass = XposedHelpers.findClass(
                "androidx.preference.Preference$OnPreferenceClickListener", hostClassLoader);
        Object listener = Proxy.newProxyInstance(hostClassLoader, new Class<?>[]{listenerClass},
                (proxy, method, args) -> {
                    if ("onPreferenceClick".equals(method.getName())) {
                        launchManager(context);
                        return true;
                    }
                    return null;
                });
        XposedHelpers.callMethod(preference, "setOnPreferenceClickListener", listener);
        XposedHelpers.callMethod(group, "addPreference", preference);
    }

    private static void launchManager(Context context) {
        try {
            Intent intent = context.getPackageManager().getLaunchIntentForPackage(MANAGER_PACKAGE);
            if (intent == null) {
                intent = new Intent(Intent.ACTION_MAIN)
                        .setComponent(new ComponentName(MANAGER_PACKAGE, MANAGER_ACTIVITY));
            }
            // Lets LSPosed's manager hook recognise this as a manager launch (no-op for stock manager).
            intent.addCategory("org.lsposed.manager.LAUNCH_MANAGER");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable t) {
            Toast.makeText(context, "LSPosed Manager not found", Toast.LENGTH_SHORT).show();
            XposedBridge.log(TAG + "launch failed: " + t);
        }
    }
}
