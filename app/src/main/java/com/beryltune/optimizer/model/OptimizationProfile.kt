package com.beryltune.optimizer.model

enum class ProfileType(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val description: String,
    val highlights: List<String>
) {
    BALANCED(
        id = "balanced",
        title = "Cân bằng",
        subtitle = "Mượt mà & ổn định hàng ngày",
        badge = "KHUYÊN DÙNG",
        description = "Tối ưu cho Dimensity 7025 Ultra & màn AMOLED 120Hz: giữ chuyển cảnh mượt 0.5x, tự thích ứng 60–120Hz và giữ đa nhiệm tốt trên 8/12GB RAM.",
        highlights = listOf(
            "Tần số quét thích ứng 60–120 Hz",
            "Tốc độ hoạt ảnh 0.5x (mượt, nhanh hơn gốc)",
            "Chế độ hiệu năng gốc (tiết kiệm điện nền)",
            "Giới hạn quét Wi-Fi nền khi chờ"
        )
    ),
    GAMING(
        id = "gaming",
        title = "Gaming",
        subtitle = "Tối đa khung hình & độ nhạy",
        badge = "HIỆU NĂNG CAO",
        description = "Kích hoạt chế độ tốc độ HyperOS, khóa 120Hz (hỗ trợ cả HyperOS 1/2/3), giảm hoạt ảnh xuống 0.25x và giữ driver gốc ổn định cho GPU IMG BXM-8-256.",
        highlights = listOf(
            "Khóa ưu tiên 120 Hz & gỡ trần thermal Hz",
            "Bật speed_mode = 1 (HyperOS Performance)",
            "Hoạt ảnh tối giản 0.25x, bật Cached Apps Freezer",
            "Giữ driver GPU gốc tránh lỗi đồ họa PowerVR/IMG"
        )
    ),
    EXTREME(
        id = "extreme",
        title = "Esports",
        subtitle = "Vắt kiệt xung nhịp & khóa 120Hz",
        badge = "MAX HIỆU NĂNG",
        description = "Chế độ ép xung mềm tối đa không cần root: bật Fixed Performance Mode (giữ sàn xung CPU/GPU cao), tắt sạch hoạt ảnh 0.0x, siết cache nền còn 8 app và tối ưu phản hồi cảm ứng.",
        highlights = listOf(
            "Bật Fixed Performance Mode (Android CPU/GPU boost)",
            "Khóa 120 Hz + speed_mode = 1 + hoạt ảnh 0.0x",
            "Siết tối đa app nền (max_cached_processes=8) + kill-all",
            "Tắt quét Wi-Fi/BLE ngầm giảm ping spike & giật lag"
        )
    ),
    POWER_SAVER(
        id = "power_saver",
        title = "Tiết kiệm pin",
        subtitle = "Tối đa pin 5110 mAh & giảm nhiệt",
        badge = "BỀN BỈ",
        description = "Cố định 60Hz trên tấm nền AMOLED 6.67\", tắt quét Wi-Fi/BLE ngầm và siết Adaptive Battery + Freezer giúp kéo dài thời gian On-Screen.",
        highlights = listOf(
            "Cố định 60 Hz (giảm hao pin AMOLED rõ rệt)",
            "Tắt quét Wi-Fi & Bluetooth nền liên tục",
            "Bật Adaptive Battery & Cached Apps Freezer",
            "Hoạt ảnh 0.5x giữ thao tác vẫn nhẹ nhàng"
        )
    )
}

enum class SettingsNamespace(val cliName: String) {
    SYSTEM("system"),
    SECURE("secure"),
    GLOBAL("global")
}

sealed interface TweakAction {
    val label: String
    val note: String
    fun toShellCommand(): String

    data class PutSetting(
        val namespace: SettingsNamespace,
        val key: String,
        val value: String,
        override val label: String,
        override val note: String
    ) : TweakAction {
        override fun toShellCommand(): String = "settings put ${namespace.cliName} $key $value"
        fun snapshotKey(): String = "${namespace.cliName}:$key"
    }

    data class ShellCommand(
        val command: String,
        override val label: String,
        override val note: String
    ) : TweakAction {
        override fun toShellCommand(): String = command
    }
}

data class OptimizationProfile(
    val type: ProfileType,
    val actions: List<TweakAction>,
    val recommendedDexoptMode: String?,
    val cautionNote: String? = null
)

data class CommandLogEntry(
    val timestamp: String,
    val command: String,
    val success: Boolean,
    val output: String,
    val isSimulated: Boolean = false
)

data class SettingSnapshotEntry(
    val namespace: SettingsNamespace,
    val key: String,
    val originalValue: String? // null means setting was unset / absent before tweak
) {
    fun restoreCommand(): String {
        return if (originalValue == null || originalValue == "null") {
            "settings delete ${namespace.cliName} $key"
        } else {
            "settings put ${namespace.cliName} $key $originalValue"
        }
    }
}
