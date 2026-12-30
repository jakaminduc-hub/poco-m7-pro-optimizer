package com.beryltune.optimizer.core

import com.beryltune.optimizer.model.BloatRiskLevel
import com.beryltune.optimizer.model.BloatwareItem
import com.beryltune.optimizer.model.CommandLogEntry
import com.beryltune.optimizer.model.OptimizationProfile
import com.beryltune.optimizer.model.SettingSnapshotEntry
import com.beryltune.optimizer.model.SettingsNamespace
import com.beryltune.optimizer.model.TweakAction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Executes optimization profiles, individual tweaks, reversible bloatware toggles,
 * ART dexopt compilation, and full 1-click rollback while logging every command.
 */
class OptimizationEngine(
    private val shizuku: ShizukuBridge,
    private val snapshotStore: SnapshotStore,
    private val onLog: (CommandLogEntry) -> Unit
) {
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    suspend fun applyProfile(profile: OptimizationProfile): Pair<Int, Int> {
        var ok = 0
        var fail = 0
        profile.actions.forEach { action ->
            val result = executeAction(action)
            if (result.isSuccess) ok++ else fail++
        }
        if (ok > 0 && !isAllSimulated(ok)) {
            snapshotStore.setActiveProfileId(profile.type.id)
            snapshotStore.setLastAppliedTimestamp(now())
        } else if (shizuku.status.value != ShizukuStatus.READY) {
            snapshotStore.setActiveProfileId(profile.type.id)
            snapshotStore.setLastAppliedTimestamp("${now()} (xem trước)")
        }
        return ok to fail
    }

    suspend fun executeAction(action: TweakAction): ShellResult {
        if (action is TweakAction.PutSetting) {
            captureSnapshotIfNeeded(action.namespace, action.key)
        }
        val cmd = action.toShellCommand()
        val result = shizuku.runCommand(cmd)
        onLog(
            CommandLogEntry(
                timestamp = now(),
                command = cmd,
                success = result.isSuccess,
                output = result.displayOutput,
                isSimulated = result.isSimulated
            )
        )
        return result
    }

    suspend fun applyActions(actions: List<TweakAction>): Pair<Int, Int> {
        var ok = 0
        var fail = 0
        actions.forEach {
            if (executeAction(it).isSuccess) ok++ else fail++
        }
        return ok to fail
    }

    suspend fun restoreAllSnapshots(): Pair<Int, Int> {
        val snapshots = snapshotStore.getSnapshots()
        if (snapshots.isEmpty()) {
            onLog(
                CommandLogEntry(
                    timestamp = now(),
                    command = "# rollback",
                    success = true,
                    output = "Không có thiết lập nào đã chỉnh sửa cần khôi phục."
                )
            )
            return 0 to 0
        }
        var ok = 0
        var fail = 0
        snapshots.forEach { entry ->
            val cmd = entry.restoreCommand()
            val result = shizuku.runCommand(cmd)
            onLog(
                CommandLogEntry(
                    timestamp = now(),
                    command = cmd,
                    success = result.isSuccess,
                    output = result.displayOutput,
                    isSimulated = result.isSimulated
                )
            )
            if (result.isSuccess) ok++ else fail++
        }
        if (fail == 0) {
            snapshotStore.clearSnapshots()
            snapshotStore.setActiveProfileId(null)
            snapshotStore.setLastAppliedTimestamp(null)
        }
        return ok to fail
    }

    suspend fun refreshBloatwareStates(
        baseItems: List<BloatwareItem>,
        installedPackages: Set<String>,
        disabledPackages: Set<String>
    ): List<BloatwareItem> {
        val shellDisabled = if (shizuku.status.value == ShizukuStatus.READY) {
            val res = shizuku.runCommand("pm list packages -d --user 0")
            if (res.isSuccess) {
                res.stdout.lines()
                    .mapNotNull { it.removePrefix("package:").trim().takeIf(String::isNotEmpty) }
                    .toSet()
            } else {
                emptySet()
            }
        } else {
            emptySet()
        }
        val mergedDisabled = disabledPackages + shellDisabled
        return baseItems.map { item ->
            item.copy(
                isInstalled = installedPackages.contains(item.packageName) || mergedDisabled.contains(item.packageName),
                isDisabled = mergedDisabled.contains(item.packageName)
            )
        }
    }

    suspend fun setPackageDisabled(item: BloatwareItem, disable: Boolean): ShellResult {
        if (disable && item.risk == BloatRiskLevel.PROTECTED) {
            val blocked = ShellResult(
                exitCode = -10,
                stdout = "",
                stderr = "Bị chặn: ${item.displayName} là gói cốt lõi của HyperOS, tắt có thể gây bootloop!"
            )
            onLog(CommandLogEntry(now(), "pm disable-user --user 0 ${item.packageName}", false, blocked.stderr))
            return blocked
        }
        val cmd = if (disable) {
            "pm disable-user --user 0 ${item.packageName}"
        } else {
            "pm enable --user 0 ${item.packageName}"
        }
        val result = shizuku.runCommand(cmd)
        onLog(
            CommandLogEntry(
                timestamp = now(),
                command = cmd,
                success = result.isSuccess,
                output = result.displayOutput,
                isSimulated = result.isSimulated
            )
        )
        return result
    }

    suspend fun runDexopt(mode: String, targetPackage: String? = null): ShellResult {
        val cmd = if (targetPackage.isNullOrBlank()) {
            "cmd package bg-dexopt-job"
        } else {
            "cmd package compile -m $mode -f $targetPackage"
        }
        val result = shizuku.runCommand(cmd, timeoutMillis = 90_000L)
        onLog(
            CommandLogEntry(
                timestamp = now(),
                command = cmd,
                success = result.isSuccess,
                output = result.displayOutput,
                isSimulated = result.isSimulated
            )
        )
        return result
    }

    private suspend fun captureSnapshotIfNeeded(namespace: SettingsNamespace, key: String) {
        if (shizuku.status.value != ShizukuStatus.READY) return
        val result = shizuku.runCommand("settings get ${namespace.cliName} $key")
        if (result.isSuccess && !result.isSimulated) {
            val orig = result.stdout.trim().takeUnless { it.isEmpty() || it == "null" }
            snapshotStore.saveOriginalIfAbsent(SettingSnapshotEntry(namespace, key, orig))
        }
    }

    private fun isAllSimulated(@Suppress("UNUSED_PARAMETER") count: Int): Boolean =
        shizuku.status.value != ShizukuStatus.READY

    private fun now(): String = timeFormat.format(Date())
}
