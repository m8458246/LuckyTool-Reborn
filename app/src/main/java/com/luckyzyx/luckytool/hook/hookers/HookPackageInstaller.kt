package com.luckyzyx.luckytool.hook.hookers

import com.highcapable.yukihookapi.hook.entity.YukiBaseHooker
import com.luckyzyx.luckytool.hook.scopes.packageinstaller.DisableStartAppDetail
import com.luckyzyx.luckytool.hook.scopes.packageinstaller.FixInstallButtonDisplayException
import com.luckyzyx.luckytool.hook.scopes.packageinstaller.HookInstallAppProgress
import com.luckyzyx.luckytool.hook.scopes.packageinstaller.HookOPlusUninstallAppProgress
import com.luckyzyx.luckytool.hook.scopes.packageinstaller.HookOplusPackageInstallerActivity
import com.luckyzyx.luckytool.hook.scopes.packageinstaller.HookUninstallerActivity
import com.luckyzyx.luckytool.hook.scopes.packageinstaller.ShowMoreApkPackageInformation
import com.luckyzyx.luckytool.utils.DexkitUtils
import com.luckyzyx.luckytool.utils.ModulePrefs
import org.lsposed.lsparanoid.Obfuscate

@Obfuscate
object HookPackageInstaller : YukiBaseHooker() {
    override fun onHook() {

        DexkitUtils.create(appInfo.sourceDir) { dexKitBridge ->
            //Source FeatureOption
            //C17: FeatureOption 的字符串被拆到多个类，skip_appdetail 落在 ContentObserver(Lgl/Lz5) 里，
            //三个字符串不再同属一个类，导致三串 AND 匹配为空、整个 HookPackageInstaller 直接 return。
            //这里只保留 FeatureOption 本体确实持有的两个字符串（C17 实测在 Lvs 里），
            //旧版本 FeatureOption 同时含三串，是这两串的超集，因此仍然兼容。
            dexKitBridge.findClass {
                matcher {
                    usingStrings(
                        "oppo.business.custom",
                        "com.oplus.unknown_source_app_install"
                    )
                }
            }.singleOrNull() ?: return@create

            //Source OPlusPackageInstallerActivity
            loadHooker(HookOplusPackageInstallerActivity(dexKitBridge))

            //Source InstallAppProgress
            loadHooker(HookInstallAppProgress(dexKitBridge))

            //Source UninstallerActivity
            loadHooker(HookUninstallerActivity(dexKitBridge))

            //Source OPlusUninstallAppProgress
            loadHooker(HookOPlusUninstallAppProgress(dexKitBridge))

            //禁止启动AppDetail
            if (preferences(ModulePrefs).getBoolean("disable_start_app_detail", false)) {
                loadHooker(DisableStartAppDetail(dexKitBridge))
            }
            //修复App安装页面底部按钮异常
            if (preferences(ModulePrefs).getBoolean("fix_install_button_display_exception", false)) {
                loadHooker(FixInstallButtonDisplayException)
            }
            //显示更多Apk包信息
            if (preferences(ModulePrefs).getBoolean("show_more_apk_package_information", false)) {
                loadHooker(ShowMoreApkPackageInformation(dexKitBridge))
            }
        }
    }
}