package com.beryltune.optimizer.core

import com.beryltune.optimizer.model.OptimizationProfile
import com.beryltune.optimizer.model.ProfileType
import com.beryltune.optimizer.model.SettingsNamespace
import com.beryltune.optimizer.model.TweakAction

/**
 * Generates POCO M7 Pro 5G (beryl / mt6855 / Dimensity 7025 Ultra) optimization profiles.
 * Adapts Xiaomi HyperOS refresh-rate vendor keys automatically:
 * - HyperOS 1 (Android 14): secure user_refresh_rate (0 = 60Hz, 1 = 120Hz)
 * - HyperOS 2 / 3 (Android 15/16): secure miui_refresh_rate (60 / 120)
 */
object ProfileCatalog {

    fun buildProfile(type: ProfileType, hyperOsMajor: Int): OptimizationProfile {
        val useLegacyHyperOs1Key = hyperOsMajor == 1
        return when (type) {
            ProfileType.BALANCED -> buildBalanced(useLegacyHyperOs1Key)
            ProfileType.GAMING -> buildGaming(useLegacyHyperOs1Key)
            ProfileType.EXTREME -> buildExtreme(useLegacyHyperOs1Key)
            ProfileType.POWER_SAVER -> buildPowerSaver(useLegacyHyperOs1Key)
        }
    }

    fun getAllProfiles(hyperOsMajor: Int): List<OptimizationProfile> =
        ProfileType.entries.map { buildProfile(it, hyperOsMajor) }

    fun refreshRateActions(targetHz: Int, hyperOsMajor: Int): List<TweakAction.PutSetting> {
        val useLegacyHyperOs1Key = hyperOsMajor == 1
        val minHz = if (targetHz == 0) 60 else targetHz // 0 represents adaptive 60-120Hz

        val list = mutableListOf<TweakAction.PutSetting>()
        when (targetHz) {
            0 -> {
                list += TweakAction.PutSetting(
                    SettingsNamespace.SYSTEM, "min_refresh_rate", "60",
                    "Tần số tối thiểu (Adaptive)", "Cho phép màn AMOLED hạ về 60Hz khi đứng yên"
                )
                list += TweakAction.PutSetting(
                    SettingsNamespace.SYSTEM, "peak_refresh_rate", "120",
                    "Tần số tối đa (Adaptive)", "Lên 120Hz khi cuộn và tương tác"
                )
                list += vendorRefreshRateAction(120, useLegacyHyperOs1Key, "Khóa HyperOS Adaptive 120Hz")
            }
            120 -> {
                list += TweakAction.PutSetting(
                    SettingsNamespace.SYSTEM, "min_refresh_rate", "120",
                    "Khóa tối thiểu 120Hz", "Hạn chế tụt xuống 60Hz trong app & game hỗ trợ"
                )
                list += TweakAction.PutSetting(
                    SettingsNamespace.SYSTEM, "peak_refresh_rate", "120",
                    "Khóa tối đa 120Hz", "Đặt trần quét cao nhất cho màn 6.67\" AMOLED"
                )
                list += TweakAction.PutSetting(
                    SettingsNamespace.SYSTEM, "thermal_limit_refresh_rate", "120",
                    "Gỡ hạ Hz theo nhiệt nhẹ", "Giữ 120Hz lâu hơn khi chơi game (vẫn bảo vệ pin)"
                )
                list += vendorRefreshRateAction(120, useLegacyHyperOs1Key, "Ưu tiên 120Hz HyperOS")
            }
            else -> {
                list += TweakAction.PutSetting(
                    SettingsNamespace.SYSTEM, "min_refresh_rate", minHz.toString(),
                    "Cố định tối thiểu ${minHz}Hz", "Tiết kiệm đáng kể điện năng màn hình AMOLED"
                )
                list += TweakAction.PutSetting(
                    SettingsNamespace.SYSTEM, "peak_refresh_rate", minHz.toString(),
                    "Giới hạn tối đa ${minHz}Hz", "Chặn tăng lên 120Hz để kéo dài pin 5110mAh"
                )
                list += vendorRefreshRateAction(minHz, useLegacyHyperOs1Key, "Cố định ${minHz}Hz HyperOS")
            }
        }
        return list
    }

    fun animationScaleActions(scale: String): List<TweakAction.PutSetting> = listOf(
        TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "window_animation_scale", scale,
            "Hoạt ảnh cửa sổ", "Đặt tỷ lệ mở/đóng cửa sổ = ${scale}x"
        ),
        TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "transition_animation_scale", scale,
            "Hoạt ảnh chuyển cảnh", "Đặt tỷ lệ chuyển trang/app = ${scale}x"
        ),
        TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "animator_duration_scale", scale,
            "Thời lượng animator", "Đặt tốc độ hiệu ứng giao diện = ${scale}x"
        )
    )

    fun toAdbScript(profile: OptimizationProfile): String {
        return buildString {
            appendLine("# BerylTune — POCO M7 Pro 5G (${profile.type.title})")
            appendLine("# Chạy qua máy tính khi cắm cáp USB Debugging:")
            profile.actions.forEach { action ->
                appendLine("adb shell ${action.toShellCommand()}")
            }
            profile.recommendedDexoptMode?.let { mode ->
                appendLine("# Tùy chọn biên dịch ART (mất 1-3 phút):")
                appendLine("adb shell cmd package bg-dexopt-job")
                appendLine("# Hoặc cho game cụ thể: adb shell cmd package compile -m $mode -f <package_name>")
            }
        }.trimEnd()
    }

    private fun vendorRefreshRateAction(
        hz: Int,
        useLegacyHyperOs1Key: Boolean,
        label: String
    ): TweakAction.PutSetting {
        return if (useLegacyHyperOs1Key) {
            val hyperOs1Val = if (hz >= 120) "1" else "0"
            TweakAction.PutSetting(
                SettingsNamespace.SECURE,
                "user_refresh_rate",
                hyperOs1Val,
                label,
                "Khóa chuyên biệt HyperOS 1 (1=120Hz, 0=60Hz)"
            )
        } else {
            TweakAction.PutSetting(
                SettingsNamespace.SECURE,
                "miui_refresh_rate",
                hz.toString(),
                label,
                "Khóa chuyên biệt HyperOS 2/3 ($hz Hz)"
            )
        }
    }

    private fun buildBalanced(useLegacyHyperOs1Key: Boolean): OptimizationProfile {
        val actions = mutableListOf<TweakAction>()
        actions += refreshRateActions(0, if (useLegacyHyperOs1Key) 1 else 2)
        actions += animationScaleActions("0.5")
        actions += TweakAction.PutSetting(
            SettingsNamespace.SYSTEM, "speed_mode", "0",
            "Chế độ tốc độ mặc định", "Cân bằng xung nhịp Dimensity 7025 Ultra & nhiệt độ"
        )
        actions += TweakAction.ShellCommand(
            command = "cmd power set-fixed-performance-mode-enabled false",
            label = "Tắt Fixed Performance Mode",
            note = "Cho phép CPU/GPU hạ xung tự nhiên khi nhàn rỗi"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "cached_apps_freezer", "device_default",
            "Cached Apps Freezer", "Giữ đa nhiệm tự nhiên trên 8/12GB LPDDR4X"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "wifi_scan_throttle_enabled", "1",
            "Giới hạn quét Wi-Fi nền", "Giảm đánh thức CPU khi chờ"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "adaptive_battery_management_enabled", "1",
            "Pin thích ứng (Adaptive Battery)", "Tự tối ưu app ít dùng"
        )
        return OptimizationProfile(
            type = ProfileType.BALANCED,
            actions = actions,
            recommendedDexoptMode = "speed-profile"
        )
    }

    private fun buildGaming(useLegacyHyperOs1Key: Boolean): OptimizationProfile {
        val actions = mutableListOf<TweakAction>()
        actions += refreshRateActions(120, if (useLegacyHyperOs1Key) 1 else 2)
        actions += animationScaleActions("0.25")
        actions += TweakAction.PutSetting(
            SettingsNamespace.SYSTEM, "speed_mode", "1",
            "Bật HyperOS Speed Mode", "Ưu tiên hiệu năng xử lý cho Dimensity 7025 Ultra"
        )
        actions += TweakAction.ShellCommand(
            command = "cmd power set-fixed-performance-mode-enabled false",
            label = "Tắt Fixed Performance Mode",
            note = "Giữ nhiệt ổn định hơn khi chơi game dài (bật chế độ Esports nếu muốn ép sàn xung)"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "cached_apps_freezer", "enabled",
            "Đóng băng app chạy nền", "Giải phóng RAM & CPU khi chơi game nặng"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "wifi_scan_throttle_enabled", "1",
            "Chặn quét Wi-Fi nền", "Giảm giật ping/packet spike trong game online"
        )
        actions += TweakAction.ShellCommand(
            command = "am kill-all",
            label = "Dọn tiến trình nền tạm thời",
            note = "Giải phóng RAM trống trước khi vào game (an toàn, không xóa dữ liệu)"
        )
        return OptimizationProfile(
            type = ProfileType.GAMING,
            actions = actions,
            recommendedDexoptMode = "speed",
            cautionNote = "Màn khóa 120Hz & speed_mode=1 có thể tăng nhiệt nhẹ (+2–4°C). Không ép driver ANGLE vì GPU IMG BXM-8-256 chạy ổn định nhất với driver gốc."
        )
    }

    private fun buildExtreme(useLegacyHyperOs1Key: Boolean): OptimizationProfile {
        val actions = mutableListOf<TweakAction>()
        actions += refreshRateActions(120, if (useLegacyHyperOs1Key) 1 else 2)
        actions += animationScaleActions("0.0")
        actions += TweakAction.PutSetting(
            SettingsNamespace.SYSTEM, "speed_mode", "1",
            "Bật HyperOS Speed Mode", "Ép ưu tiên hiệu năng cao nhất trên HyperOS"
        )
        actions += TweakAction.ShellCommand(
            command = "cmd power set-fixed-performance-mode-enabled true",
            label = "Bật Fixed Performance Mode",
            note = "Giữ sàn xung CPU/GPU ở mức cao khi màn hình sáng (mức tối đa không cần root)"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "cached_apps_freezer", "enabled",
            "Đóng băng mạnh app nền", "Ngăn app nền tranh chấp CPU với game"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "activity_manager_constants", "max_cached_processes=8",
            "Giới hạn cache nền = 8", "Dành tối đa RAM LPDDR4X cho game nặng"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "wifi_scan_throttle_enabled", "1",
            "Giới hạn quét Wi-Fi nền", "Hạn chế tụt FPS & tăng ping khi giao tranh"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "wifi_scan_always_enabled", "0",
            "Tắt quét Wi-Fi khi tắt Wi-Fi", "Giảm đánh thức modem & CPU"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "ble_scan_always_enabled", "0",
            "Tắt quét Bluetooth nền", "Cắt ngắt quãng từ dịch vụ định vị BLE"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.SECURE, "long_press_timeout", "300",
            "Giảm độ trễ nhấn giữ (300ms)", "Cảm giác phản hồi cảm ứng nhanh hơn"
        )
        actions += TweakAction.ShellCommand(
            command = "am kill-all",
            label = "Giải phóng RAM ngay lập tức",
            note = "Đóng các tiến trình nền tạm trước khi vào trận"
        )
        return OptimizationProfile(
            type = ProfileType.EXTREME,
            actions = actions,
            recommendedDexoptMode = "speed",
            cautionNote = "Cảnh báo: Chế độ Esports có thể làm máy nóng hơn +4–6°C và hao pin nhanh. Nên tháo ốp lưng hoặc dùng quạt tản nhiệt khi chơi dài; chuyển về Cân bằng sau khi chơi xong."
        )
    }

    private fun buildPowerSaver(useLegacyHyperOs1Key: Boolean): OptimizationProfile {
        val actions = mutableListOf<TweakAction>()
        actions += refreshRateActions(60, if (useLegacyHyperOs1Key) 1 else 2)
        actions += animationScaleActions("0.5")
        actions += TweakAction.PutSetting(
            SettingsNamespace.SYSTEM, "speed_mode", "0",
            "Tắt Speed Mode", "Hạ mức ưu tiên xung đỉnh, ưu tiên mát và tiết kiệm pin"
        )
        actions += TweakAction.ShellCommand(
            command = "cmd power set-fixed-performance-mode-enabled false",
            label = "Tắt Fixed Performance Mode",
            note = "Tối đa thời lượng pin 5110mAh"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "wifi_scan_throttle_enabled", "1",
            "Giới hạn quét Wi-Fi", "Giảm tiêu hao pin chế độ chờ"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "wifi_scan_always_enabled", "0",
            "Tắt quét Wi-Fi khi Wi-Fi tắt", "Tránh vị trí/dịch vụ nền đánh thức modem"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "ble_scan_always_enabled", "0",
            "Tắt quét Bluetooth nền", "Tiết kiệm pin 5110mAh khi không dùng thiết bị BLE"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "adaptive_battery_management_enabled", "1",
            "Bật Adaptive Battery", "Học thói quen để siết ứng dụng hao pin"
        )
        actions += TweakAction.PutSetting(
            SettingsNamespace.GLOBAL, "cached_apps_freezer", "enabled",
            "Bật Cached Apps Freezer", "Đóng băng ứng dụng nằm nền"
        )
        return OptimizationProfile(
            type = ProfileType.POWER_SAVER,
            actions = actions,
            recommendedDexoptMode = "speed-profile"
        )
    }
}
