package com.beryltune.optimizer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beryltune.optimizer.core.ShizukuStatus
import com.beryltune.optimizer.model.ProfileType
import com.beryltune.optimizer.ui.MainUiState
import com.beryltune.optimizer.ui.components.MetricCard
import com.beryltune.optimizer.ui.components.SectionCard
import com.beryltune.optimizer.ui.components.StatusPill
import com.beryltune.optimizer.ui.components.profileAccent
import com.beryltune.optimizer.ui.components.profileBg
import com.beryltune.optimizer.ui.theme.BerylColors
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    state: MainUiState,
    onRequestShizuku: () -> Unit,
    onRefreshShizuku: () -> Unit,
    onOpenShizuku: () -> Unit,
    onApplyProfile: (ProfileType) -> Unit,
    onRestoreAll: () -> Unit,
    onOpenProfilesTab: () -> Unit
) {
    val spec = state.deviceSpec
    val telemetry = state.telemetry

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Device Recognition Card
        item {
            val isPoco = spec?.isPocoM7Pro5G == true
            SectionCard(
                borderColor = if (isPoco) BerylColors.PocoYellow.copy(alpha = 0.55f) else BerylColors.Warning.copy(alpha = 0.55f)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Smartphone,
                                contentDescription = null,
                                tint = if (isPoco) BerylColors.PocoYellow else BerylColors.Warning,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPoco) "POCO M7 Pro 5G" else (spec?.model ?: "Đang nhận diện..."),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = BerylColors.TextPrimary
                            )
                        }
                        StatusPill(
                            text = if (isPoco) "BERYL MATCH" else "TƯƠNG THÍCH",
                            dotColor = if (isPoco) BerylColors.PocoYellow else BerylColors.Warning,
                            backgroundColor = if (isPoco) BerylColors.PocoYellowDim else BerylColors.WarningBg
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = spec?.matchReason ?: "Đang đọc thông số Build & HyperOS...",
                        fontSize = 12.sp,
                        color = BerylColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DeviceSpecChip(
                            label = "Chip",
                            value = if (isPoco) "Dimensity 7025 Ultra" else (spec?.socModel?.ifBlank { spec.hardware } ?: "-"),
                            modifier = Modifier.weight(1f)
                        )
                        DeviceSpecChip(
                            label = "Hệ điều hành",
                            value = "Android ${spec?.androidVersion ?: "-"} • ${spec?.hyperOsVersion ?: "-"}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DeviceSpecChip(
                            label = "Mã / Board",
                            value = "${spec?.model ?: "-"} (${spec?.deviceCodename ?: "-"})",
                            modifier = Modifier.weight(1f)
                        )
                        DeviceSpecChip(
                            label = "Khóa tần số quét",
                            value = if ((spec?.hyperOsMajor ?: 2) == 1) "user_refresh_rate" else "miui_refresh_rate",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Shizuku Status Banner
        item {
            val ready = state.shizukuStatus == ShizukuStatus.READY
            SectionCard(
                borderColor = if (ready) BerylColors.PowerSaver.copy(alpha = 0.45f) else BerylColors.Border,
                backgroundColor = if (ready) BerylColors.PowerSaverBg.copy(alpha = 0.6f) else BerylColors.Surface
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (ready) Icons.Rounded.CheckCircle else Icons.Rounded.Security,
                                contentDescription = null,
                                tint = if (ready) BerylColors.PowerSaver else BerylColors.PocoYellow,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = state.shizukuStatus.label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BerylColors.TextPrimary
                            )
                        }
                        TextButton(onClick = onRefreshShizuku) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Làm mới", fontSize = 12.sp)
                        }
                    }
                    Text(
                        text = state.shizukuStatus.detail,
                        fontSize = 12.sp,
                        color = BerylColors.TextSecondary
                    )
                    if (!ready) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            when (state.shizukuStatus) {
                                ShizukuStatus.PERMISSION_REQUIRED -> {
                                    Button(
                                        onClick = onRequestShizuku,
                                        colors = ButtonDefaults.buttonColors(containerColor = BerylColors.PocoYellow)
                                    ) {
                                        Text("Cấp quyền Shizuku", color = Color(0xFF111318), fontWeight = FontWeight.Bold)
                                    }
                                }
                                ShizukuStatus.NOT_RUNNING -> {
                                    Button(
                                        onClick = onOpenShizuku,
                                        colors = ButtonDefaults.buttonColors(containerColor = BerylColors.PocoYellow)
                                    ) {
                                        Text("Mở Shizuku", color = Color(0xFF111318), fontWeight = FontWeight.Bold)
                                    }
                                }
                                else -> {}
                            }
                            OutlinedButton(onClick = onOpenProfilesTab) {
                                Text("Xem lệnh ADB", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Live Telemetry 2x2 Grid
        item {
            Text(
                text = "Thông số thời gian thực",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = BerylColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val ramPct = telemetry?.ramPercent ?: 0
                MetricCard(
                    title = "Bộ nhớ RAM",
                    value = "$ramPct%",
                    subtitle = "${telemetry?.ramUsedMb ?: 0} / ${telemetry?.ramTotalMb ?: 0} MB",
                    icon = Icons.Rounded.Memory,
                    accent = BerylColors.Balanced,
                    progress = ramPct / 100f,
                    modifier = Modifier.weight(1f)
                )
                val temp = telemetry?.batteryTempC ?: 0f
                val tempAccent = when {
                    temp >= 41f -> BerylColors.Danger
                    temp >= 37f -> BerylColors.Warning
                    else -> BerylColors.PowerSaver
                }
                MetricCard(
                    title = "Pin & Nhiệt",
                    value = "${telemetry?.batteryPercent ?: 0}%",
                    subtitle = "${"%.1f".format(temp)}°C • ${if (telemetry?.isCharging == true) "Đang sạc" else "Dùng pin"}",
                    icon = Icons.Rounded.BatteryChargingFull,
                    accent = tempAccent,
                    progress = (telemetry?.batteryPercent ?: 0) / 100f,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    title = "Tần số quét",
                    value = "${telemetry?.refreshRateHz?.roundToInt() ?: 60} Hz",
                    subtitle = "Hỗ trợ: ${spec?.supportedRefreshRatesHz?.joinToString("/") ?: "60/120"} Hz",
                    icon = Icons.Rounded.Speed,
                    accent = BerylColors.PocoYellow,
                    modifier = Modifier.weight(1f)
                )
                val isHot = (telemetry?.batteryTempC ?: 0f) >= 40f
                MetricCard(
                    title = "Trạng thái nhiệt",
                    value = if (telemetry?.thermalHeadroom != null) "${"%.2f".format(telemetry.thermalHeadroom)}" else "Ổn định",
                    subtitle = telemetry?.thermalStatusLabel ?: "Mát",
                    icon = if (isHot) Icons.Rounded.WarningAmber else Icons.Rounded.Thermostat,
                    accent = if (isHot) BerylColors.Danger else BerylColors.PowerSaver,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Profile Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Chuyển nhanh Profile",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BerylColors.TextSecondary
                )
                state.lastAppliedTime?.let {
                    Text("Lần cuối: $it", fontSize = 11.sp, color = BerylColors.TextMuted)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickProfileTile(
                    type = ProfileType.BALANCED,
                    icon = Icons.Rounded.Balance,
                    isActive = state.activeProfileId == ProfileType.BALANCED.id,
                    enabled = !state.isBusy,
                    onClick = { onApplyProfile(ProfileType.BALANCED) },
                    modifier = Modifier.weight(1f)
                )
                QuickProfileTile(
                    type = ProfileType.GAMING,
                    icon = Icons.Rounded.SportsEsports,
                    isActive = state.activeProfileId == ProfileType.GAMING.id,
                    enabled = !state.isBusy,
                    onClick = { onApplyProfile(ProfileType.GAMING) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickProfileTile(
                    type = ProfileType.EXTREME,
                    icon = Icons.Rounded.Speed,
                    isActive = state.activeProfileId == ProfileType.EXTREME.id,
                    enabled = !state.isBusy,
                    onClick = { onApplyProfile(ProfileType.EXTREME) },
                    modifier = Modifier.weight(1f)
                )
                QuickProfileTile(
                    type = ProfileType.POWER_SAVER,
                    icon = Icons.Rounded.BatterySaver,
                    isActive = state.activeProfileId == ProfileType.POWER_SAVER.id,
                    enabled = !state.isBusy,
                    onClick = { onApplyProfile(ProfileType.POWER_SAVER) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Rollback strip if snapshots exist
        if (state.snapshots.isNotEmpty()) {
            item {
                SectionCard(
                    borderColor = BerylColors.PocoYellow.copy(alpha = 0.35f),
                    backgroundColor = BerylColors.SurfaceElevated
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Đã lưu ${state.snapshots.size} thiết lập gốc",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BerylColors.TextPrimary
                            )
                            Text(
                                text = "Có thể khôi phục về mặc định bất cứ lúc nào.",
                                fontSize = 11.sp,
                                color = BerylColors.TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(onClick = onRestoreAll, enabled = !state.isBusy) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Khôi phục", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun DeviceSpecChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = BerylColors.SurfaceElevated
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(text = label, fontSize = 10.sp, color = BerylColors.TextMuted)
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = BerylColors.TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickProfileTile(
    type: ProfileType,
    icon: ImageVector,
    isActive: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = profileAccent(type)
    val bg = if (isActive) profileBg(type) else BerylColors.Surface
    Surface(
        modifier = modifier.clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, if (isActive) accent else BerylColors.Border)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = type.title,
                tint = if (isActive) accent else BerylColors.TextSecondary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = type.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) accent else BerylColors.TextPrimary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isActive) "Đang bật" else "Chạm để bật",
                fontSize = 10.sp,
                color = BerylColors.TextMuted
            )
        }
    }
}
