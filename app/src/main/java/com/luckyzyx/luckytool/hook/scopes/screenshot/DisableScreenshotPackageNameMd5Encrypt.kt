package com.luckyzyx.luckytool.hook.scopes.screenshot

import com.highcapable.kavaref.KavaRef.Companion.resolve
import com.highcapable.kavaref.extension.classOf
import com.highcapable.yukihookapi.extension.kavaref.hook
import com.highcapable.yukihookapi.extension.kavaref.toClass
import com.highcapable.yukihookapi.hook.entity.YukiBaseHooker
import com.highcapable.yukihookapi.hook.log.YLog
import org.lsposed.lsparanoid.Obfuscate
import org.luckypray.dexkit.DexKitBridge

@Obfuscate
class DisableScreenshotPackageNameMd5Encrypt(val dexKitBridge: DexKitBridge) : YukiBaseHooker() {
    override fun onHook() {
        //Source EncryptUtils
        //ColorOS 17 把 EncryptUtils 混淆成 vg3，queryEncryptName 被内联进分享 Uri 的构造里，
        //分享 Uri 的 path 仍然是 encryptToMd5(uri.toString()) 生成的，直接把它改成原样返回
        dexKitBridge.findMethod {
            matcher {
                paramTypes(classOf<String>())
                returnType(classOf<String>())
                usingStrings("encryptToMd5")
            }
        }.apply {
            val target = runCatching { single() }.getOrNull()
            if (target == null) {
                YLog.error("DisableScreenshotPackageNameMd5Encrypt -> encryptToMd5 not found")
                return
            }
            target.className.toClass().resolve().apply {
                optional(true).firstMethodOrNull {
                    name = target.methodName
                    parameterCount = target.paramCount
                }?.hook {
                    before {
                        val text = firstArg().get<String>()
                        if (!text.isNullOrBlank()) result = text
                    }
                }
            }
        }
    }
}
