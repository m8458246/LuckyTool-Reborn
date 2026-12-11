package com.luckyzyx.luckytool.ui.compose.scopes.apps

import com.luckyzyx.luckytool.R
import com.luckyzyx.luckytool.ui.compose.scopes.ScopePageSpec
import com.luckyzyx.luckytool.utils.ModulePrefs

/**
 * NFC 页：扫描到 NFC 标签时自动点击的开关，改动需要重启系统。
 */
object OplusNfcPage {

    val spec = ScopePageSpec(
        pageKey = "oplus_nfc",
        prefsName = ModulePrefs,
        packName = "com.android.nfc",
        scopes = arrayOf("com.android.nfc"),
        restartEnabled = true,
    ) {
        val c = requireNotNull(context) { "ScopeScreen 未注入 Context" }
        switch(
            key = "scan_nfc_tag_auto_click",
            title = c.getString(R.string.scan_nfc_tag_auto_click) + " (x)",
            summary = c.getString(R.string.need_restart_system),
            // (x) ColorOS 17 失效：OplusNotificationManager.showNotificationIfNeeded(4 参) 已不存在
            enabled = false,
        )
    }
}
