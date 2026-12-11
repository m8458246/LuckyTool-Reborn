package com.luckyzyx.luckytool.hook.scopes.smartsidebar

import android.content.Context
import com.highcapable.kavaref.KavaRef.Companion.resolve
import com.highcapable.kavaref.extension.VariousClass
import com.highcapable.kavaref.extension.createInstance
import com.highcapable.yukihookapi.extension.kavaref.hook
import com.highcapable.yukihookapi.extension.kavaref.intercept
import com.highcapable.yukihookapi.extension.kavaref.toClass
import com.highcapable.yukihookapi.hook.entity.YukiBaseHooker
import com.highcapable.yukihookapi.hook.factory.injectModuleResources
import com.luckyzyx.luckytool.R
import com.luckyzyx.luckytool.utils.IntentUtils
import com.luckyzyx.luckytool.utils.getOSVersionCode
import com.luckyzyx.luckytool.utils.startMirageWindow
import org.lsposed.lsparanoid.Obfuscate

@Obfuscate
object EnableRunInBackground : YukiBaseHooker() {

    override fun onHook() {
        val osCode = getOSVersionCode

        val targetTool = VariousClass(
            "com.oplus.smartsidebar.panelview.edgepanel.data.entrybeans.models.tools.BackgroundRunTool", //C15-
            "com.oplus.smartsidebar.panelview.edgepanel.data.entrybeans.models.tools.GTModelTool", //C16
            "com.oplus.smartsidebar.panelview.edgepanel.data.entrybeans.models.tools.CleanStorageTool" //C16.1+
        ).toClass()

        /**
         * ColorOS 17 (Android 17) 起智能侧边栏把 AbsTool 的抽象方法整体混淆了：
         * b()=key, c()=type, e()=图标资源, f()=名称资源(构造里被 context.getString() 使用),
         * k()=handle, m()=isToolAvailable
         * 旧版本仍然是 getIconRes / getNameRes / handle / isToolAvailable
         * 直接看类里还有没有 getIconRes 判断，比读版本号更可靠
         */
        val isC17 = targetTool.declaredMethods.none { it.name == "getIconRes" }

        //Source BackgroundRunTool or GTModelTool or CleanStorageTool
        targetTool.resolve().apply {
            if (targetTool.simpleName != "BackgroundRunTool") {
                if (isC17) {
                    optional(true).firstMethodOrNull {
                        name = "f";emptyParameters();returnType = Int::class
                    }?.intercept {
                        val context = firstField { type = Context::class; superclass() }.of(instance)
                            .get<Context>() ?: return@intercept proceed()
                        context.injectModuleResources()
                        R.string.run_in_background
                    }
                    optional(true).firstMethodOrNull {
                        name = "e";emptyParameters();returnType = Int::class
                    }?.intercept {
                        val context = firstField { type = Context::class; superclass() }.of(instance)
                            .get<Context>() ?: return@intercept proceed()
                        context.injectModuleResources()
                        R.drawable.background_run
                    }
                } else {
                    firstMethod { name = "getIconRes" }.intercept {
                        val context = firstField { type = Context::class; superclass() }.of(instance)
                            .get<Context>() ?: return@intercept proceed()
                        context.injectModuleResources()
                        R.drawable.background_run
                    }
                    firstMethod { name = "getNameRes" }.intercept {
                        val context = firstField { type = Context::class; superclass() }.of(instance)
                            .get<Context>() ?: return@intercept proceed()
                        context.injectModuleResources()
                        R.string.run_in_background
                    }
                }
            }
            val handleMethod = if (isC17) optional(true).firstMethodOrNull {
                name = "k";emptyParameters()
            } else optional(true).firstMethodOrNull {
                name = "handle";emptyParameters()
            }
            handleMethod?.hook {
                before {
                    if (osCode >= 34) {
                        startMirageWindow(null)
                    } else {
                        val context = firstField { type = Context::class; superclass() }
                            .of(instance).get<Context>() ?: return@before
                        IntentUtils(context).startBackgroundRunServiceV14()
                    }
                    result = null
                }
            }
            val availableMethod = if (isC17) optional(true).firstMethodOrNull {
                name = "m";emptyParameters();returnType = Boolean::class
            } else optional(true).firstMethodOrNull {
                name = "isToolAvailable";emptyParameters()
            }
            availableMethod?.hook {
                intercept(true)
            }
        }

        //Source ToolEntryHelper
        //C17 的清理存储工具默认就在工具表里，只需要改方法行为；旧版本需要手动塞进工具表
        if (!isC17) {
            "com.oplus.smartsidebar.panelview.edgepanel.data.entrybeans.ToolEntryHelper".toClass()
                .resolve().apply {
                    firstMethod { name = "loadTools" }.hook {
                        after {
                            val context =
                                firstField { type = Context::class; superclass() }.of(instance)
                                    .get<Context>() ?: return@after
                            val tool = targetTool.createInstance(context, isPublic = false)
                            firstMethod { name = "put" }.of(instance).invoke(tool)
                        }
                    }
                }
        }

        //Source App
        "com.coloros.common.App".toClass().resolve().apply {
            firstMethod {
                name = "attachBaseContext"
                parameters(Context::class)
            }.intercept {
                val context = firstArg() as? Context
                context?.injectModuleResources()
                proceed()
            }
            firstMethod {
                name = "getDialogContext"
                emptyParameters()
                returnType = Context::class
            }.intercept {
                val context = proceed() as? Context
                context?.injectModuleResources()
                context
            }
        }
    }
}
