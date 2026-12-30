package com.beryltune.optimizer.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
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
import com.beryltune.optimizer.model.CommandLogEntry
import com.beryltune.optimizer.ui.MainUiState
import com.beryltune.optimizer.ui.components.SectionCard
import com.beryltune.optimizer.ui.components.StatusPill
import com.beryltune.optimizer.ui.theme.BerylColors

@Composable
fun LogScreen(
    state: MainUiState,
    onRestoreAll: () -> Unit,
    onClearLogs: () -> Unit
) {
    val context = LocalContext.current
    var showConfirmRestore by remember { mutableStateOf(false) }

    if (showConfirmRestore) {
        AlertDialog(
            onDismissRequest = { showConfirmRestore = false },
            containerColor = BerylColors.SurfaceElevated,
            title = { Text("Khôi phục thiết lập gốc?", color = BerylColors.TextPrimary) },
            text = {
                Text(
                    "Ứng dụng sẽ khôi phục toàn bộ ${state.snapshots.size} thiết lập đã lưu về đúng giá trị ban đầu trước khi tối ưu.",
                    color = BerylColors.TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmRestore = false
                        onRestoreAll()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BerylColors.PocoYellow)
                ) {
                    Text("Khôi phục ngay", color = Color(0xFF111318), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmRestore = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Backup / Rollback Card
        item {
            SectionCard(borderColor = BerylColors.PocoYellow.copy(alpha = 0.4f)) {
                Column {
                    Text(
                        text = "Sao lưu & Khôi phục gốc (1-Click Rollback)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = BerylColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (state.snapshots.isEmpty()) {
                            "Chưa có snapshot nào. Khi bạn áp dụng Profile qua Shizuku, ứng dụng sẽ tự động lưu giá trị gốc trước khi sửa."
                        } else {
                            "Đang giữ ${state.snapshots.size} thiết lập gốc để hoàn tác bất kỳ lúc nào."
                        },
                        fontSize = 12.sp,
                        color = BerylColors.TextSecondary
                    )
                    if (state.snapshots.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        state.snapshots.take(8).forEach { snap ->
                            Text(
                                text = "• ${snap.namespace.cliName}:${snap.key}  →  gốc: ${snap.originalValue ?: "<chưa đặt>"}",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = BerylColors.TextMuted
                            )
                        }
                        if (state.snapshots.size > 8) {
                            Text(
                                text = "... và ${state.snapshots.size - 8} thiết lập khác",
                                fontSize = 11.sp,
                                color = BerylColors.TextMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { showConfirmRestore = true },
                            enabled = !state.isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = BerylColors.PocoYellow)
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, tint = Color(0xFF111318), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Khôi phục toàn bộ gốc", color = Color(0xFF111318), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Console Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null, tint = BerylColors.PocoYellow, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Nhật ký lệnh (${state.logs.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BerylColors.TextPrimary
                    )
                }
                Row {
                    OutlinedButton(
                        onClick = {
                            val dumped = state.logs.joinToString("\n\n") {
                                "[${it.timestamp}] ${it.command}\n-> ${it.output}"
                            }
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("BerylTune Logs", dumped))
                            Toast.makeText(context, "Đã copy nhật ký", Toast.LENGTH_SHORT).show()
                        },
                        enabled = state.logs.isNotEmpty()
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy", fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    TextButton(onClick = onClearLogs, enabled = state.logs.isNotEmpty()) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        if (state.logs.isEmpty()) {
            item {
                SectionCard {
                    Text(
                        text = "Chưa có lệnh nào được thực thi. Hãy chọn một Profile hoặc Tinh chỉnh để xem chi tiết lệnh chạy tại đây.",
                        fontSize = 12.sp,
                        color = BerylColors.TextMuted
                    )
                }
            }
        } else {
            items(state.logs) { entry ->
                LogEntryCard(entry)
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun LogEntryCard(entry: CommandLogEntry) {
    val (dot, bg, statusText) = when {
        entry.isSimulated -> Triple(BerylColors.Warning, BerylColors.WarningBg, "XEM TRƯỚC")
        entry.success -> Triple(BerylColors.PowerSaver, BerylColors.PowerSaverBg, "OK")
        else -> Triple(BerylColors.Danger, BerylColors.DangerBg, "LỖI")
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = BerylColors.Surface,
        border = BorderStroke(1.dp, BerylColors.Border)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.timestamp,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = BerylColors.TextMuted
                )
                StatusPill(text = statusText, dotColor = dot, backgroundColor = bg)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$ ${entry.command}",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = BerylColors.PocoYellow
            )
            if (entry.output.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = entry.output,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = BerylColors.TextSecondary
                )
            }
        }
    }
}
