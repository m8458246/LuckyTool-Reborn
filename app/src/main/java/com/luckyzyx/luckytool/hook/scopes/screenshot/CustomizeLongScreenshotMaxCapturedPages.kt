package com.luckyzyx.luckytool.hook.scopes.screenshot

import com.highcapable.kavaref.KavaRef.Companion.resolve
import com.highcapable.yukihookapi.extension.kavaref.hook
import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.extension.kavaref.toClass
import com.highcapable.yukihookapi.hook.entity.YukiBaseHooker
import com.highcapable.yukihookapi.hook.log.YLog
import org.lsposed.lsparanoid.Obfuscate
import org.luckypray.dexkit.DexKitBridge

@Obfuscate
class CustomizeLongScreenshotMaxCapturedPages(val dexKitBridge: DexKitBridge) : YukiBaseHooker() {
    override fun onHook() {
        //Source StitchLimitUtils -> isCapturedPagesReachLimit / trimToStitchLimit
        //ColorOS 17 把类名和方法名一起混淆了（类变成 vl3，方法变成 t()/I()），
        //原来的结构化 matcher（fieldCount(0) + 方法形状）直接搜不到类。
        //这两个方法里的日志 tag 字符串还在，改成用字符串锚点定位方法，再按名字+参数个数挂钩。
        //Source isCapturedPagesReachLimit
        dexKitBridge.findMethod {
            matcher {
                usingStrings("isCapturedPagesReachLimit")
            }
        }.apply {
            val target = runCatching { single() }.getOrNull()
            if (target == null) {
                YLog.error("CustomizeLongScreenshotMaxCapturedPages -> isCapturedPagesReachLimit not found")
                return
            }
            target.className.toClass().resolve().apply {
                optional(true).firstMethodOrNull {
                    name = target.methodName
                    parameterCount = target.paramCount
                }?.hook {
                    intercept(false)
                }
            }
        }

        //Source trimToStitchLimit
        dexKitBridge.findMethod {
            matcher {
                usingStrings("trimToStitchLimit")
            }
        }.apply {
            val target = runCatching { single() }.getOrNull()
            if (target == null) {
                YLog.error("CustomizeLongScreenshotMaxCapturedPages -> trimToStitchLimit not found")
                return
            }
            target.className.toClass().resolve().apply {
                optional(true).firstMethodOrNull {
                    name = target.methodName
                    parameterCount = target.paramCount
                }?.hook {
                    intercept(-1)
                }
            }
        }
    }
}
