package com.beryltune.optimizer.model

/**
 * Hardware & OS fingerprint detected at runtime.
 * Explicitly identifies POCO M7 Pro 5G variants (Global 2409FPCC4G, India 2409FPCC4I,
 * codename beryl / citrine, MediaTek Dimensity 7025 Ultra / mt6855).
 */
data class DeviceSpec(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val deviceCodename: String,
    val board: String,
    val hardware: String,
    val socModel: String,
    val androidVersion: String,
    val sdkInt: Int,
    val hyperOsVersion: String,
    val hyperOsMajor: Int,
    val buildIncremental: String,
    val isPocoM7Pro5G: Boolean,
    val matchReason: String,
    val ramTotalMb: Long,
    val ramAvailableMb: Long,
    val currentRefreshRateHz: Float,
    val supportedRefreshRatesHz: List<Int>,
    val batteryPercent: Int,
    val batteryTempC: Float,
    val isCharging: Boolean,
    val thermalStatusLabel: String
)

data class TelemetrySnapshot(
    val ramUsedMb: Long,
    val ramTotalMb: Long,
    val ramPercent: Int,
    val batteryPercent: Int,
    val batteryTempC: Float,
    val isCharging: Boolean,
    val refreshRateHz: Float,
    val thermalHeadroom: Float?,
    val thermalStatusLabel: String,
    val uptimeHours: Float
)
