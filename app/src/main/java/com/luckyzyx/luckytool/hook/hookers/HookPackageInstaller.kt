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
            // (x) ColorOS 17 失效：InstallAppProgress.initView 的 DexKit 查询
            //（paramCount(0) + void + caller onCreate + source_info/type_channel_title/type_channel_tips）
            // 返回空，checkDataList 抛 NoResultException。initView 同时是 hookRemoveAds 与
            // onPackageInstalled(addCaller{initView.name}) 的前提，缺失后本 hooker 两项功能均无法工作。
            // 对应 UI：移除安装广告 remove_install_ads 已标注 (x)；自动点击安装按钮另由
            // HookOplusPackageInstallerActivity.startInstallConfirm 实现，保留。
//            loadHooker(HookInstallAppProgress(dexKitBridge))

            //Source UninstallerActivity
            loadHooker(HookUninstallerActivity(dexKitBridge))

            //Source OPlusUninstallAppProgress
            loadHooker(HookOPlusUninstallAppProgress(dexKitBridge))

            //禁止启动AppDetail
            // (x) ColorOS 17 失效：checkCommon 的 DexKit 查询（returnType Int +
            // count_canceled_by_app_detail + com.oplus.appdetail）返回空，checkDataList 抛异常。
            // C17 里 count_canceled_by_app_detail 分散在 5 个方法（InstallStart:298、
            // OPlusPackageInstallerActivity:4115、n9:59、x5:79、x5:599），无法确定唯一目标。
//            if (preferences(ModulePrefs).getBoolean("disable_start_app_detail", false)) {
//                loadHooker(DisableStartAppDetail(dexKitBridge))
//            }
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