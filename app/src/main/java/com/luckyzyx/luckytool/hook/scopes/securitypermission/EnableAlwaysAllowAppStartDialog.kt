package com.luckyzyx.luckytool.hook.scopes.securitypermission

import android.app.Activity
import android.content.ComponentCallbacks
import android.content.DialogInterface
import android.content.res.Configuration
import android.os.Bundle
import com.highcapable.kavaref.KavaRef.Companion.asResolver
import com.highcapable.kavaref.KavaRef.Companion.resolve
import com.highcapable.kavaref.extension.classOf
import com.highcapable.yukihookapi.extension.kavaref.hook
import com.highcapable.yukihookapi.extension.kavaref.toClass
import com.highcapable.yukihookapi.hook.entity.YukiBaseHooker
import com.luckyzyx.luckytool.utils.DexkitUtils.checkDataList
import com.highcapable.yukihookapi.hook.log.YLog
import org.lsposed.lsparanoid.Obfuscate
import org.luckypray.dexkit.DexKitBridge

@Obfuscate
class EnableAlwaysAllowAppStartDialog(val dexKitBridge: DexKitBridge) : YukiBaseHooker() {
    override fun onHook() {
        loadHooker(HookAlwaysAllowButton(dexKitBridge))
        loadHooker(HookValidTime(dexKitBridge))
    }

    @Obfuscate
    class HookAlwaysAllowButton(val dexKitBridge: DexKitBridge) : YukiBaseHooker() {
        override fun onHook() {
            //Source COUIAlertDialogBuilder
            //ColorOS 17 把 COUI 弹窗构建器混淆成 fk，字段结构也变了，
            //原来的 fields{...} 条件直接搜不到类；这里只用日志 tag 找候选类，
            //再按「(int, OnClickListener, boolean) 且用到 android.R.id.button3」定位 setButton
            dexKitBridge.findClass {
                matcher {
                    usingStrings("COUIAlertDialogBuilder")
                }
            }.findMethod {
                matcher {
                    paramTypes(
                        classOf<Int>(),
                        classOf<DialogInterface.OnClickListener>(),
                        classOf<Boolean>()
                    )
                    usingNumbers(android.R.id.button3)
                }
            }.apply {
                val target = runCatching { single() }.getOrNull()
                if (target == null) {
                    YLog.error("EnableAlwaysAllowAppStartDialog -> setButton not found")
                    return
                }
                target.className.toClass().resolve().apply {
                        firstMethod {
                            name = target.methodName
                            parameters(
                                Int::class,
                                DialogInterface.OnClickListener::class,
                                Boolean::class
                            )
                        }.hook {
                            before {
                                val resId = firstArg().get<Int>() ?: 0
                                val listener = arg(1).get() ?: return@before
                                val activity =
                                    listener.asResolver().firstField { type = Activity::class }
                                        .get<Activity>() ?: return@before
                                val allow30Id = activity.resources.getIdentifier(
                                    "app_start_dialog_allow_30", "string",
                                    this@HookAlwaysAllowButton.packageName
                                ).takeIf { it > 0 } ?: return@before
                                val alwaysAllowId = activity.resources.getIdentifier(
                                    "app_start_dialog_always_allow", "string",
                                    this@HookAlwaysAllowButton.packageName
                                ).takeIf { it > 0 } ?: return@before
                                if (resId == allow30Id) firstArg().set(alwaysAllowId)
                            }
                        }
                }
            }
        }
    }

    @Obfuscate
    class HookValidTime(val dexKitBridge: DexKitBridge) : YukiBaseHooker() {
        override fun onHook() {
            //Source OplusPermissionManager
            dexKitBridge.findClass {
                matcher {
                    fields {
                        addForType("android.os.ISecurityPermissionService")
                    }
                    usingStrings("OplusPermissionManager")
                }
            }.apply {
                checkDataList("OplusPermissionManager")

                findMethod {
                    matcher {
                        paramTypes(classOf<Bundle>())
                        usingStrings("OplusPermissionManager", "putActivityStartWhiteList")
                    }
                }.apply {
                    checkDataList("putActivityStartWhiteList")

                    single().className.toClass().resolve().apply {
                        firstMethod {
                            name = single().methodName
                            parameters(Bundle::class)
                        }.hook {
                            before {
                                val bundle = firstArg().get<Bundle>() ?: return@before
                                bundle.remove("valid_time")
                            }
                        }
                    }
                }
            }
        }
    }
}