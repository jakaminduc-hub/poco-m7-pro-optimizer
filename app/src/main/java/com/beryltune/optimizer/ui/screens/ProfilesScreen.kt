package com.beryltune.optimizer.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beryltune.optimizer.core.ProfileCatalog
import com.beryltune.optimizer.core.ShizukuStatus
import com.beryltune.optimizer.model.OptimizationProfile
import com.beryltune.optimizer.model.ProfileType
import com.beryltune.optimizer.ui.MainUiState
import com.beryltune.optimizer.ui.components.SectionCard
import com.beryltune.optimizer.ui.components.StatusPill
import com.beryltune.optimizer.ui.components.profileAccent
import com.beryltune.optimizer.ui.components.profileBg
import com.beryltune.optimizer.ui.theme.BerylColors

@Composable
fun ProfilesScreen(
    state: MainUiState,
    onApplyProfile: (ProfileType) -> Unit
) {
    val context = LocalContext.current
    val isReady = state.shizukuStatus == ShizukuStatus.READY

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Hồ sơ tối ưu POCO M7 Pro 5G",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = BerylColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tự động chọn khóa tần số quét theo HyperOS ${state.deviceSpec?.hyperOsMajor?.takeIf { it > 0 } ?: 2}. Bạn có thể áp dụng trực tiếp qua Shizuku hoặc sao chép script ADB.",
                    fontSize = 12.sp,
                    color = BerylColors.TextSecondary
                )
            }
        }

        items(state.profiles, key = { it.type.id }) { profile ->
            ProfileDetailCard(
                profile = profile,
                isActive = state.activeProfileId == profile.type.id,
                isShizukuReady = isReady,
                isBusy = state.isBusy,
                onApply = { onApplyProfile(profile.type) },
                onCopyAdb = {
                    copyToClipboard(context, "BerylTune ${profile.type.title}", ProfileCatalog.toAdbScript(profile))
                }
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ProfileDetailCard(
    profile: OptimizationProfile,
    isActive: Boolean,
    isShizukuReady: Boolean,
    isBusy: Boolean,
    onApply: () -> Unit,
    onCopyAdb: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val accent = profileAccent(profile.type)
    val bg = profileBg(profile.type)
    val icon = when (profile.type) {
        ProfileType.BALANCED -> Icons.Rounded.Balance
        ProfileType.GAMING -> Icons.Rounded.SportsEsports
        ProfileType.EXTREME -> Icons.Rounded.WarningAmber
        ProfileType.POWER_SAVER -> Icons.Rounded.BatterySaver
    }

    SectionCard(
        borderColor = if (isActive) accent else BerylColors.Border,
        backgroundColor = if (isActive) bg.copy(alpha = 0.45f) else BerylColors.Surface
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = profile.type.title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = BerylColors.TextPrimary
                        )
                        Text(
                            text = profile.type.subtitle,
                            fontSize = 12.sp,
                            color = BerylColors.TextSecondary
                        )
                    }
                }
                StatusPill(
                    text = if (isActive) "ĐANG DÙNG" else profile.type.badge,
                    dotColor = accent,
                    backgroundColor = bg
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = profile.type.description,
                fontSize = 12.sp,
                color = BerylColors.TextSecondary,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))
            profile.type.highlights.forEach { bullet ->
                Row(
                    modifier = Modifier.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = bullet, fontSize = 12.sp, color = BerylColors.TextPrimary)
                }
            }

            profile.cautionNote?.let { note ->
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BerylColors.WarningBg,
                    border = BorderStroke(1.dp, BerylColors.Warning.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = BerylColors.Warning,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = note, fontSize = 11.sp, color = BerylColors.TextPrimary, lineHeight = 15.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onApply,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF0D0F14), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isShizukuReady) "Áp dụng ngay" else "Xem trước",
                        color = Color(0xFF0D0F14),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                OutlinedButton(onClick = onCopyAdb) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy ADB", fontSize = 12.sp)
                }
            }

            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = if (expanded) "Ẩn chi tiết lệnh (${profile.actions.size})" else "Xem chi tiết lệnh (${profile.actions.size})",
                    fontSize = 12.sp,
                    color = BerylColors.TextSecondary
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = BerylColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BerylColors.Background,
                    border = BorderStroke(1.dp, BerylColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        profile.actions.forEach { action ->
                            Column {
                                Text(
                                    text = action.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BerylColors.TextPrimary
                                )
                                Text(
                                    text = action.toShellCommand(),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = BerylColors.PocoYellow
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Đã sao chép lệnh ADB vào clipboard", Toast.LENGTH_SHORT).show()
}
