package com.beryltune.optimizer.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beryltune.optimizer.model.BloatRiskLevel
import com.beryltune.optimizer.model.BloatwareItem
import com.beryltune.optimizer.ui.MainUiState
import com.beryltune.optimizer.ui.components.SectionCard
import com.beryltune.optimizer.ui.components.StatusPill
import com.beryltune.optimizer.ui.theme.BerylColors

@Composable
fun TweaksScreen(
    state: MainUiState,
    onApplyRefreshRate: (Int) -> Unit,
    onApplyAnimationScale: (String) -> Unit,
    onTargetGameChange: (String) -> Unit,
    onRunDexopt: (mode: String, wholeDevice: Boolean) -> Unit,
    onToggleBloatware: (BloatwareItem, Boolean) -> Unit,
    onRefreshBloatware: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Refresh Rate Control
        item {
            SectionCard {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = BerylColors.PocoYellow, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tần số quét màn hình AMOLED", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = BerylColors.TextPrimary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Tự động áp dụng đúng khóa HyperOS (${if ((state.deviceSpec?.hyperOsMajor ?: 2) == 1) "user_refresh_rate" else "miui_refresh_rate"}).",
                        fontSize = 12.sp,
                        color = BerylColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(60 to "60Hz", 0 to "Adaptive", 120 to "Khóa 120Hz").forEach { (mode, label) ->
                            val selected = state.selectedRefreshRateMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onApplyRefreshRate(mode) },
                                enabled = !state.isBusy,
                                label = { Text(label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BerylColors.PocoYellowDim,
                                    selectedLabelColor = BerylColors.PocoYellow
                                )
                            )
                        }
                    }
                }
            }
        }

        // Animation Scale Control
        item {
            SectionCard {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Animation, contentDescription = null, tint = BerylColors.Balanced, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tốc độ hoạt ảnh hệ thống", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = BerylColors.TextPrimary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Khuyên dùng 0.5x (cân bằng) hoặc 0.25x (gaming). Tránh 0.0x vì một số app/game có thể bị giật layout.",
                        fontSize = 12.sp,
                        color = BerylColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("1.0", "0.5", "0.25", "0.0").forEach { scale ->
                            val selected = state.selectedAnimScale == scale
                            FilterChip(
                                selected = selected,
                                onClick = { onApplyAnimationScale(scale) },
                                enabled = !state.isBusy,
                                label = { Text("${scale}x", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BerylColors.BalancedBg,
                                    selectedLabelColor = BerylColors.Balanced
                                )
                            )
                        }
                    }
                }
            }
        }

        // ART Dexopt Optimizer
        item {
            SectionCard {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = BerylColors.Gaming, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tối ưu biên dịch ART (Dexopt)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = BerylColors.TextPrimary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Giúp mở app & load game nhanh hơn sau khi cập nhật HyperOS (tương đương lệnh adb shell cmd package compile).",
                        fontSize = 12.sp,
                        color = BerylColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.targetGamePackage,
                        onValueChange = onTargetGameChange,
                        label = { Text("Package game/app", fontSize = 12.sp) },
                        placeholder = { Text("com.garena.game.kgvn") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onRunDexopt("speed-profile", false) },
                            enabled = !state.isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = BerylColors.PocoYellow),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("speed-profile", color = Color(0xFF111318), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { onRunDexopt("speed", false) },
                            enabled = !state.isBusy,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("speed (Game)", fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { onRunDexopt("bg-dexopt-job", true) },
                        enabled = !state.isBusy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Chạy bg-dexopt-job toàn hệ thống (1–3 phút)", fontSize = 12.sp)
                    }
                }
            }
        }

        // Bloatware Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Quản lý gói rác HyperOS (Tắt tạm, có thể bật lại)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = BerylColors.TextPrimary
                    )
                    Text(
                        text = "Dùng lệnh an toàn pm disable-user --user 0 (không xóa hệ thống).",
                        fontSize = 11.sp,
                        color = BerylColors.TextSecondary
                    )
                }
                TextButton(onClick = onRefreshBloatware) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Quét lại", fontSize = 12.sp)
                }
            }
        }

        items(state.bloatware, key = { it.packageName }) { item ->
            BloatwareCard(
                item = item,
                enabled = !state.isBusy,
                onToggle = { disable -> onToggleBloatware(item, disable) }
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun BloatwareCard(
    item: BloatwareItem,
    enabled: Boolean,
    onToggle: (disable: Boolean) -> Unit
) {
    val isProtected = item.risk == BloatRiskLevel.PROTECTED
    val (riskColor, riskBg) = when (item.risk) {
        BloatRiskLevel.SAFE -> BerylColors.PowerSaver to BerylColors.PowerSaverBg
        BloatRiskLevel.CAUTION -> BerylColors.Warning to BerylColors.WarningBg
        BloatRiskLevel.PROTECTED -> BerylColors.Danger to BerylColors.DangerBg
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = BerylColors.Surface,
        border = BorderStroke(1.dp, if (isProtected) BerylColors.Danger.copy(alpha = 0.35f) else BerylColors.Border)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.displayName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BerylColors.TextPrimary
                    )
                    StatusPill(text = item.risk.label, dotColor = riskColor, backgroundColor = riskBg)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.packageName,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = BerylColors.TextMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.description,
                    fontSize = 11.sp,
                    color = BerylColors.TextSecondary,
                    lineHeight = 15.sp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            if (isProtected) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Đã khóa an toàn",
                    tint = BerylColors.Danger,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                // Switch ON = active (enabled), Switch OFF = disabled to save RAM/ads
                Switch(
                    checked = !item.isDisabled,
                    onCheckedChange = { wantEnabled -> onToggle(!wantEnabled) },
                    enabled = enabled
                )
            }
        }
    }
}
