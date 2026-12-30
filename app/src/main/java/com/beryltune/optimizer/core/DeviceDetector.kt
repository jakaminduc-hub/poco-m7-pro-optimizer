package com.beryltune.optimizer.core

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.view.Display
import com.beryltune.optimizer.model.DeviceSpec
import com.beryltune.optimizer.model.TelemetrySnapshot
import kotlin.math.roundToInt

/**
 * Identifies hardware, HyperOS build, and live telemetry for POCO M7 Pro 5G.
 * Reference identifiers:
 * - Global model: 2409FPCC4G
 * - India model: 2409FPCC4I
 * - Codename / board: beryl, citrine
 * - SoC / hardware: MediaTek Dimensity 7025 Ultra (mt6855)
 */
class DeviceDetector(private val context: Context) {

    private val knownModels = setOf("2409FPCC4G", "2409FPCC4I")
    private val knownCodenames = setOf("beryl", "citrine", "beryl_global", "beryl_in", "beryl_eea")

    fun detect(): DeviceSpec {
        val model = Build.MODEL.orEmpty().trim()
        val device = Build.DEVICE.orEmpty().trim()
        val board = Build.BOARD.orEmpty().trim()
        val hardware = Build.HARDWARE.orEmpty().trim()
        val socModel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MODEL.orEmpty().trim().ifEmpty { hardware }
        } else {
            hardware
        }

        val hyperOsName = getSystemProperty("ro.mi.os.version.name")
        val hyperOsIncremental = getSystemProperty("ro.build.version.incremental")
        val hyperOsMajor = parseHyperOsMajor(hyperOsName, hyperOsIncremental)
        val hyperOsLabel = when {
            hyperOsName.isNotBlank() -> hyperOsName
            hyperOsIncremental.isNotBlank() -> hyperOsIncremental
            else -> "Không xác định (không phải HyperOS)"
        }

        val lowerModel = model.uppercase()
        val lowerDevice = device.lowercase()
        val lowerBoard = board.lowercase()
        val lowerHw = hardware.lowercase()

        val (isMatch, reason) = when {
            knownModels.contains(lowerModel) -> true to "Khớp mã máy POCO M7 Pro 5G ($model)"
            knownCodenames.contains(lowerDevice) -> true to "Khớp mã codename ($device)"
            knownCodenames.contains(lowerBoard) -> true to "Khớp board phần cứng ($board)"
            lowerHw.contains("mt6855") && (Build.BRAND.equals("POCO", true) || Build.BRAND.equals("Xiaomi", true)) ->
                true to "Khớp nền tảng Dimensity 7025 Ultra (mt6855)"
            else -> false to "Thiết bị khác ($model / $device) — chạy chế độ tương thích an toàn"
        }

        val (totalRam, availRam) = readRamMb()
        val displayRates = readDisplayRates()
        val battery = readBatteryInfo()
        val thermalLabel = readThermalStatusLabel()

        return DeviceSpec(
            manufacturer = Build.MANUFACTURER.orEmpty(),
            brand = Build.BRAND.orEmpty(),
            model = model,
            deviceCodename = device,
            board = board,
            hardware = hardware,
            socModel = socModel,
            androidVersion = Build.VERSION.RELEASE.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            hyperOsVersion = hyperOsLabel,
            hyperOsMajor = hyperOsMajor,
            buildIncremental = hyperOsIncremental,
            isPocoM7Pro5G = isMatch,
            matchReason = reason,
            ramTotalMb = totalRam,
            ramAvailableMb = availRam,
            currentRefreshRateHz = displayRates.first,
            supportedRefreshRatesHz = displayRates.second,
            batteryPercent = battery.percent,
            batteryTempC = battery.tempC,
            isCharging = battery.isCharging,
            thermalStatusLabel = thermalLabel
        )
    }

    fun readTelemetry(): TelemetrySnapshot {
        val (totalRam, availRam) = readRamMb()
        val usedRam = (totalRam - availRam).coerceAtLeast(0L)
        val ramPct = if (totalRam > 0L) ((usedRam * 100f) / totalRam).roundToInt().coerceIn(0, 100) else 0
        val battery = readBatteryInfo()
        val refreshRate = readDisplayRates().first
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val headroom = try {
            powerManager?.getThermalHeadroom(10)?.takeIf { it.isFinite() && it >= 0f }
        } catch (_: Exception) {
            null
        }

        return TelemetrySnapshot(
            ramUsedMb = usedRam,
            ramTotalMb = totalRam,
            ramPercent = ramPct,
            batteryPercent = battery.percent,
            batteryTempC = battery.tempC,
            isCharging = battery.isCharging,
            refreshRateHz = refreshRate,
            thermalHeadroom = headroom,
            thermalStatusLabel = readThermalStatusLabel(),
            uptimeHours = SystemClock.elapsedRealtime() / 3_600_000f
        )
    }

    private fun readRamMb(): Pair<Long, Long> {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return 0L to 0L
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        return (info.totalMem / (1024L * 1024L)) to (info.availMem / (1024L * 1024L))
    }

    private fun readDisplayRates(): Pair<Float, List<Int>> {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val display = dm?.getDisplay(Display.DEFAULT_DISPLAY) ?: return 60f to listOf(60, 120)
        val current = display.refreshRate
        val supported = display.supportedModes
            .map { it.refreshRate.roundToInt() }
            .distinct()
            .sorted()
            .ifEmpty { listOf(60, 120) }
        return current to supported
    }

    private data class BatteryReading(val percent: Int, val tempC: Float, val isCharging: Boolean)

    private fun readBatteryInfo(): BatteryReading {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) (level * 100 / scale) else 0
        val rawTemp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = rawTemp / 10f
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return BatteryReading(percent, tempC, charging)
    }

    private fun readThermalStatusLabel(): String {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return "Không rõ"
        return when (pm.currentThermalStatus) {
            PowerManager.THERMAL_STATUS_NONE -> "Mát (Bình thường)"
            PowerManager.THERMAL_STATUS_LIGHT -> "Ấm nhẹ"
            PowerManager.THERMAL_STATUS_MODERATE -> "Hơi nóng"
            PowerManager.THERMAL_STATUS_SEVERE -> "Nóng (Giảm xung)"
            PowerManager.THERMAL_STATUS_CRITICAL -> "Rất nóng (Cảnh báo)"
            PowerManager.THERMAL_STATUS_EMERGENCY, PowerManager.THERMAL_STATUS_SHUTDOWN -> "Quá nhiệt nghiêm trọng"
            else -> "Không rõ"
        }
    }

    private fun parseHyperOsMajor(versionName: String, incremental: String): Int {
        val regex = Regex("""OS(\d+)\.""", RegexOption.IGNORE_CASE)
        regex.find(versionName)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { return it }
        regex.find(incremental)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { return it }
        return when {
            Build.VERSION.SDK_INT >= 36 -> 3
            Build.VERSION.SDK_INT >= 35 -> 2
            Build.VERSION.SDK_INT >= 34 -> 1
            else -> 0
        }
    }

    private fun getSystemProperty(key: String): String {
        return try {
            val clazz = Class.forName("android.os.SystemProperties")
            val method = clazz.getMethod("get", String::class.java, String::class.java)
            (method.invoke(null, key, "") as? String).orEmpty().trim()
        } catch (_: Exception) {
            ""
        }
    }
}
