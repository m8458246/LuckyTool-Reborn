package com.luckyzyx.luckytool.hook.scopes.games

import com.highcapable.kavaref.KavaRef.Companion.resolve
import com.highcapable.yukihookapi.extension.kavaref.hook
import com.highcapable.yukihookapi.extension.kavaref.toClassOrNull
import com.highcapable.yukihookapi.hook.entity.YukiBaseHooker
import org.lsposed.lsparanoid.Obfuscate

@Obfuscate
object EnableXModeFeature : YukiBaseHooker() {
    override fun onHook() {
        //Source CoolingBackClipHelper / CoolingBackClipFeature
        //ColorOS 17 把它拆成两个实现：backclip.CoolingBackClipRealmeFeature 和
        //backclip.a（原 CoolingBackClipOplusFeature，被混淆成 a），两边都要挂
        listOf(
            "business.module.perfmode.backclip.a", //C17 实际类名（原 CoolingBackClipOplusFeature）
            "business.module.perfmode.backclip.CoolingBackClipRealmeFeature", //C17
            "business.module.perfmode.CoolingBackClipFeature", //V9.0.0
            "business.module.perfmode.CoolingBackClipHelper" //V8
        ).forEach { className ->
            val clazz = className.toClassOrNull() ?: return@forEach
            //C17 的类名/方法名都过了一遍 R8，只有新包里的方法固定叫 l()
            val obfuscated = className.contains(".backclip.")
            clazz.resolve().apply {
                val target = if (obfuscated) firstMethodOrNull {
                    name = "l";parameterCount = 1;returnType = Any::class
                } else firstMethodOrNull {
                    parameterCount = 1;returnType = Any::class
                }
                target?.hook {
                    after {
                        result = true
                    }
                }
            }
        }
    }
}
