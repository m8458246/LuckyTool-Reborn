package com.luckyzyx.luckytool.hook.hookers

import com.highcapable.yukihookapi.hook.entity.YukiBaseHooker
import com.luckyzyx.luckytool.hook.scopes.keyguardpersonality.KeyGuardPersonalityRedMode
import com.luckyzyx.luckytool.utils.getOSVersionCode
import org.lsposed.lsparanoid.Obfuscate

@Obfuscate
object HookKeyguardPersonality : YukiBaseHooker() {
    override fun onHook() {
        val osCode = getOSVersionCode

        //锁屏红一
        // (x) ColorOS 17 失效：com.oplus.keyguard.clock.base.domain.model.ClockViewRootModel
        //     整类不存在（ClassNotFoundException，KeyGuardPersonalityRedMode.kt:22）；
        //     另一个 digital.domain.model.ClockViewRootModel 也无法确证持有 setOnePlusRedOneSwitch。
        //     listOf(...).forEach 在第一个元素就抛异常，整个 hooker 中断。
//        if (osCode >= 40) loadHooker(KeyGuardPersonalityRedMode)

    }
}
