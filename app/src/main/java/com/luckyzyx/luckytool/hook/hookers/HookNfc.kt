package com.luckyzyx.luckytool.hook.hookers

import com.highcapable.yukihookapi.hook.entity.YukiBaseHooker
import com.luckyzyx.luckytool.hook.scopes.nfc.ScanNfcTagAutoClick
import org.lsposed.lsparanoid.Obfuscate

@Obfuscate
object HookNfc : YukiBaseHooker() {
    override fun onHook() {
        //扫描NFC标签自动跳转App
        // (x) ColorOS 17 失效：com.oplus.nfc.dispatch.OplusNotificationManager.showNotificationIfNeeded
        //     已无 4 参重载（NoSuchMethodException，ScanNfcTagAutoClick.kt:81）。
        //     该类在 C17 里未找到同义替代，扫描 NFC 标签自动点击无法实现。
//        loadHooker(ScanNfcTagAutoClick)
    }
}