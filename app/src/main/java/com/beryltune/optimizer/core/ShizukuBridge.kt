package com.beryltune.optimizer.core

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import com.beryltune.optimizer.BuildConfig
import com.beryltune.optimizer.IShellService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

enum class ShizukuStatus(val label: String, val detail: String) {
    NOT_INSTALLED(
        "Chưa cài Shizuku",
        "Cài Shizuku từ Google Play/GitHub hoặc copy lệnh ADB sang máy tính."
    ),
    NOT_RUNNING(
        "Shizuku chưa chạy",
        "Mở ứng dụng Shizuku và khởi động qua Gỡ lỗi không dây (Wireless Debugging)."
    ),
    PERMISSION_REQUIRED(
        "Chưa cấp quyền Shizuku",
        "Nhấn \"Cấp quyền\" để cho phép BerylTune thực thi lệnh tối ưu không cần root."
    ),
    CONNECTING(
        "Đang kết nối Shell Service...",
        "Đang ràng buộc Shizuku UserService (uid 2000)."
    ),
    READY(
        "Shizuku sẵn sàng",
        "Quyền ADB shell (uid 2000) đã hoạt động trực tiếp trên máy."
    )
}

data class ShellResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String,
    val isSimulated: Boolean = false
) {
    val isSuccess: Boolean get() = exitCode == 0
    val displayOutput: String
        get() = listOf(stdout, stderr)
            .filter { it.isNotBlank() }
            .joinToString("\n")
            .ifBlank { if (isSuccess) "OK" else "Mã thoát: $exitCode" }
}

/**
 * Coordinates Shizuku binder state, permission flow, and safe UserService binding.
 */
class ShizukuBridge(private val context: Context) {

    private val _status = MutableStateFlow(ShizukuStatus.NOT_INSTALLED)
    val status: StateFlow<ShizukuStatus> = _status.asStateFlow()

    @Volatile
    private var shellService: IShellService? = null

    @Volatile
    private var isBinding: Boolean = false

    private val userServiceArgs by lazy {
        Shizuku.UserServiceArgs(ComponentName(context.packageName, ShellService::class.java.name))
            .daemon(false)
            .processNameSuffix("shell")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            isBinding = false
            shellService = IShellService.Stub.asInterface(service)
            _status.value = ShizukuStatus.READY
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBinding = false
            shellService = null
            refreshStatus()
        }
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshStatus()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        isBinding = false
        shellService = null
        refreshStatus()
    }

    private val permissionResultListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQUEST_CODE_SHIZUKU) {
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                bindShellService()
            } else {
                _status.value = ShizukuStatus.PERMISSION_REQUIRED
            }
        }
    }

    fun start() {
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permissionResultListener)
        refreshStatus()
    }

    fun stop() {
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        Shizuku.removeRequestPermissionResultListener(permissionResultListener)
        try {
            if (shellService != null || isBinding) {
                Shizuku.unbindUserService(userServiceArgs, serviceConnection, true)
            }
        } catch (_: Throwable) {
        }
        isBinding = false
        shellService = null
    }

    fun refreshStatus() {
        if (!isShizukuPackageInstalled()) {
            _status.value = ShizukuStatus.NOT_INSTALLED
            return
        }
        val alive = try {
            Shizuku.pingBinder()
        } catch (_: Throwable) {
            false
        }
        if (!alive) {
            isBinding = false
            shellService = null
            _status.value = ShizukuStatus.NOT_RUNNING
            return
        }

        val granted = try {
            if (Shizuku.isPreV11()) {
                false
            } else {
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            }
        } catch (_: Throwable) {
            false
        }

        if (!granted) {
            _status.value = ShizukuStatus.PERMISSION_REQUIRED
            return
        }

        if (shellService != null) {
            _status.value = ShizukuStatus.READY
        } else {
            bindShellService()
        }
    }

    fun requestPermissionOrBind() {
        if (!isShizukuPackageInstalled()) {
            _status.value = ShizukuStatus.NOT_INSTALLED
            return
        }
        val alive = try {
            Shizuku.pingBinder()
        } catch (_: Throwable) {
            false
        }
        if (!alive) {
            _status.value = ShizukuStatus.NOT_RUNNING
            return
        }
        val granted = try {
            !Shizuku.isPreV11() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Throwable) {
            false
        }
        if (granted) {
            bindShellService()
        } else {
            try {
                Shizuku.requestPermission(REQUEST_CODE_SHIZUKU)
            } catch (_: Throwable) {
                refreshStatus()
            }
        }
    }

    private fun bindShellService() {
        if (shellService != null) {
            _status.value = ShizukuStatus.READY
            return
        }
        if (isBinding) return
        isBinding = true
        _status.value = ShizukuStatus.CONNECTING
        try {
            Shizuku.bindUserService(userServiceArgs, serviceConnection)
        } catch (_: Throwable) {
            isBinding = false
            _status.value = ShizukuStatus.NOT_RUNNING
        }
    }

    suspend fun runCommand(command: String, timeoutMillis: Long = 15_000L): ShellResult =
        withContext(Dispatchers.IO) {
            val svc = shellService
            if (svc == null) {
                return@withContext ShellResult(
                    exitCode = 0,
                    stdout = "[Xem trước / Chưa kết nối Shizuku] adb shell $command",
                    stderr = "",
                    isSimulated = true
                )
            }
            try {
                val raw = svc.exec(command, timeoutMillis)
                parseServiceOutput(raw)
            } catch (t: Throwable) {
                shellService = null
                refreshStatus()
                ShellResult(
                    exitCode = -3,
                    stdout = "",
                    stderr = "Mất kết nối Shizuku: ${t.message ?: t.javaClass.simpleName}"
                )
            }
        }

    private fun parseServiceOutput(raw: String): ShellResult {
        val stdoutMarker = "\nSTDOUT:\n"
        val stderrMarker = "\nSTDERR:\n"
        val exitLineEnd = raw.indexOf('\n')
        if (!raw.startsWith("EXIT:") || exitLineEnd < 0) {
            return ShellResult(exitCode = -4, stdout = raw, stderr = "")
        }
        val exitCode = raw.substring(5, exitLineEnd).trim().toIntOrNull() ?: -4
        val stdoutStart = raw.indexOf(stdoutMarker)
        val stderrStart = raw.indexOf(stderrMarker)
        val stdout = if (stdoutStart >= 0 && stderrStart > stdoutStart) {
            raw.substring(stdoutStart + stdoutMarker.length, stderrStart).trim()
        } else {
            ""
        }
        val stderr = if (stderrStart >= 0) {
            raw.substring(stderrStart + stderrMarker.length).trim()
        } else {
            ""
        }
        return ShellResult(exitCode, stdout, stderr)
    }

    private fun isShizukuPackageInstalled(): Boolean {
        return try {
            context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    companion object {
        const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
        private const val REQUEST_CODE_SHIZUKU = 7025
    }
}
