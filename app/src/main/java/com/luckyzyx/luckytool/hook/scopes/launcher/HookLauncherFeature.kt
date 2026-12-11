package com.luckyzyx.luckytool.hook.scopes.launcher

import com.highcapable.kavaref.KavaRef.Companion.resolve
import com.highcapable.yukihookapi.extension.kavaref.hook
import com.highcapable.yukihookapi.extension.kavaref.toClass
import com.highcapable.yukihookapi.extension.kavaref.toClassOrNull
import com.highcapable.yukihookapi.hook.entity.YukiBaseHooker
import com.luckyzyx.luckytool.utils.DexkitUtils.checkDataList
import com.luckyzyx.luckytool.utils.ModulePrefs
import com.luckyzyx.luckytool.utils.getOSVersionCode
import org.lsposed.lsparanoid.Obfuscate
import org.luckypray.dexkit.DexKitBridge

class HookLauncherFeature(val dexKitBridge: DexKitBridge) : YukiBaseHooker() {
    override fun onHook() {
        val osCode = getOSVersionCode
        // (x) HookFeatureOption：com.android.common.config.FeatureOption 在 ColorOS 17 已整类删除
        //     （java.lang.ClassNotFoundException，实测 2026-12-11T11:34:32 launcher 进程）。
        //     连带失效：enable_display_app_update_dot / remove_docker_max_number_limit /
        //     remove_widgets_add_request_whitelist 的 FeatureOption 分支。
        //     remove_widgets_add_request_whitelist 另有 RemoveWidgetsAddRequestWhitelist 兜底，保留；
        //     另两项已无任何可用路径，UI 已标注 (x)。
        // (x) HookLauncherSettings：LauncherSettingsUtils 的 DexKit 查询返回 2 个类，
        //     .single() 抛 NonUniqueResultException（HookLauncherFeature.kt:123），
        //     仅服务 enable_display_app_update_dot，该项已标注 (x)。
//        loadHooker(HookFeatureOption)
//        loadHooker(HookLauncherSettings(dexKitBridge))
        if (osCode >= 34) loadHooker(HookAppFeature)
    }

    @Obfuscate
    object HookAppFeature : YukiBaseHooker() {
        override fun onHook() {
            val disableAutoSwitch =
                preferences(ModulePrefs).getBoolean("disable_auto_switch_last_task", false)
            if (!disableAutoSwitch) return

            //Source AppFeatureUtils (all versions)
            //Legacy gate, new Launcher still consults it in StackPagedViewEx,
            //getToRecentsFocusPage, AppToOverviewAnimationProvider and
            //StandardInterruptHelper.canFocusToNextPage
            "com.android.common.util.AppFeatureUtils".toClass().resolve().apply {
                //Source OplusGridRecentsConfig isEnable
                optional(true).firstMethodOrNull {
                    name = "isSupportAutoFocusToNextPageInOverviewState"
                    parameterCount = 1
                }?.hook {
                    intercept(false)
                }
                firstMethod {
                    name = "isSupportAutoFocusToNextPageInOverviewState"
                    emptyParameters()
                }.hook {
                    intercept(false)
                }
            }

            //Source RecentInterruptAnimUtilKt (new Launcher only)
            //computeNonInterruptFocusToNextPageTarget dropped the gate and returns
            //runningTaskIndex + 1, which StackRecentsViewDelegate.updateStackLayoutNextPage
            //uses to overwrite the hooked value; -1 falls back to getNextPage()
            "com.oplus.quickstep.utils.RecentInterruptAnimUtilKt".toClassOrNull()?.resolve()
                ?.apply {
                    optional(true).firstMethodOrNull {
                        name = "computeNonInterruptFocusToNextPageTarget"
                        parameterCount = 1
                    }?.hook {
                        intercept(-1)
                    }
                }

            //Source TileCardFirstInterruptFocusPolicy (new Launcher only, card-first path)
            //resolveFocusPageFallback decides the card-first settle page without the gate;
            //-1 falls back to getNextPage()
            "com.oplus.quickstep.utils.tilecardfirst.policy.TileCardFirstInterruptFocusPolicy"
                .toClassOrNull()?.resolve()?.apply {
                    optional(true).firstMethodOrNull {
                        name = "resolveFocusPageFallback"
                        parameterCount = 2
                    }?.hook {
                        intercept(-1)
                    }
                }
        }
    }

    @Obfuscate
    object HookFeatureOption : YukiBaseHooker() {
        override fun onHook() {
            val appUpdateDot = preferences(ModulePrefs).getBoolean("enable_display_app_update_dot", false)
            val disableDockerMax =
                preferences(ModulePrefs).getBoolean("remove_docker_max_number_limit", false)
            val allowWidget =
                preferences(ModulePrefs).getBoolean("remove_widgets_add_request_whitelist", false)

            //Source FeatureOption
            "com.android.common.config.FeatureOption".toClass().resolve().apply {
                firstMethod { name = "initFeature" }.hook {
                    after {
                        if (appUpdateDot) {
                            optional(true).firstFieldOrNull { name = "isSupportAppUpdateDotSwitch" }?.set(true)
                        }
                    }
                }
                if (disableDockerMax) {
                    optional(true).firstMethodOrNull { name = "isDockerMax5" }?.hook {
                        intercept(false)
                    }
                }
                if (allowWidget) {
                    optional(true).firstMethodOrNull { name = "isSupportWhiteListControl" }?.hook {
                        intercept(true)
                    }
                }
            }
        }
    }

    @Obfuscate
    class HookLauncherSettings(val dexKitBridge: DexKitBridge) : YukiBaseHooker() {
        override fun onHook() {
            val appUpdateDot = preferences(ModulePrefs).getBoolean("enable_display_app_update_dot", false)

            //Source LauncherSettingsUtils
            dexKitBridge.findClass {
                matcher {
                    usingStrings("content://com.android.launcher.settings", "LauncherSettingsUtils")
                }
            }.apply {
                checkDataList("find clazz LauncherSettingsUtils")

                single().name.toClass().resolve().apply {
                    if (appUpdateDot) {
                        optional(true).firstMethodOrNull { name = "isSupportAppUpdateDot" }?.hook {
                            intercept(true)
                        }
                    }
                }
            }
        }
    }
}
