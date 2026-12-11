package com.luckyzyx.luckytool.hook.hookers

import com.highcapable.yukihookapi.hook.entity.YukiBaseHooker
import com.luckyzyx.luckytool.hook.scopes.calendar.RemoveAlmanacPageInformationFlow
import com.luckyzyx.luckytool.hook.scopes.calendar.RemoveHolidayPageInformationFlow
import com.luckyzyx.luckytool.hook.scopes.calendar.RemoveHoroscopePageInformationFlow
import com.luckyzyx.luckytool.utils.ModulePrefs
import org.lsposed.lsparanoid.Obfuscate

@Obfuscate
object HookCalendar : YukiBaseHooker() {
    override fun onHook() {
        //移除节假日页面信息流
        if (preferences(ModulePrefs).getBoolean("remove_holiday_page_information_flow", false)) {
            loadHooker(RemoveHolidayPageInformationFlow)
        }
        //移除黄历页面信息流
        // (x) ColorOS 17 失效：com.android.calendar.module.subscription.almanac.adapter.AlmanacPagesAdapter
        //     整类不存在（ClassNotFoundException，RemoveAlmanacPageInformationFlow.kt:13，
        //     实测 2026-12-11T13:13:21 com.coloros.calendar）。C17 日历把 subscription 子包整体重排，
        //     未找到同义 Adapter，无法定位 getAlmanacUrl 的调用点。
//        if (preferences(ModulePrefs).getBoolean("remove_almanac_page_information_flow", false)) {
//            loadHooker(RemoveAlmanacPageInformationFlow)
//        }
        //移除星座页面信息流
        // (x) ColorOS 17 失效：com.android.calendar.module.subscription.horoscope.HoroscopeFragment
        //     整类不存在（ClassNotFoundException，RemoveHoroscopePageInformationFlow.kt:20，
        //     实测 2026-12-11T13:13:21 com.coloros.calendar）。同属 subscription 子包重排。
//        if (preferences(ModulePrefs).getBoolean("remove_horoscope_page_information_flow", false)) {
//            loadHooker(RemoveHoroscopePageInformationFlow)
//        }
    }
}