package com.beryltune.optimizer.ui

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.beryltune.optimizer.BerylTuneApp
import com.beryltune.optimizer.core.BloatwareCatalog
import com.beryltune.optimizer.core.OptimizationEngine
import com.beryltune.optimizer.core.ProfileCatalog
import com.beryltune.optimizer.core.ShizukuBridge
import com.beryltune.optimizer.core.ShizukuStatus
import com.beryltune.optimizer.model.BloatwareItem
import com.beryltune.optimizer.model.CommandLogEntry
import com.beryltune.optimizer.model.DeviceSpec
import com.beryltune.optimizer.model.OptimizationProfile
import com.beryltune.optimizer.model.ProfileType
import com.beryltune.optimizer.model.SettingSnapshotEntry
import com.beryltune.optimizer.model.TelemetrySnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MainUiState(
    val deviceSpec: DeviceSpec? = null,
    val telemetry: TelemetrySnapshot? = null,
    val shizukuStatus: ShizukuStatus = ShizukuStatus.NOT_INSTALLED,
    val profiles: List<OptimizationProfile> = emptyList(),
    val activeProfileId: String? = null,
    val lastAppliedTime: String? = null,
    val bloatware: List<BloatwareItem> = BloatwareCatalog.items,
    val snapshots: List<SettingSnapshotEntry> = emptyList(),
    val logs: List<CommandLogEntry> = emptyList(),
    val isBusy: Boolean = false,
    val statusBanner: String? = null,
    val selectedRefreshRateMode: Int = 0, // 0 = adaptive, 60, 120
    val selectedAnimScale: String = "0.5",
    val targetGamePackage: String = "com.garena.game.kgvn"
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as BerylTuneApp
    private val detector = app.deviceDetector
    private val shizuku = app.shizukuBridge
    private val store = app.snapshotStore

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val engine = OptimizationEngine(shizuku, store) { entry ->
        _uiState.update { state ->
            state.copy(logs = (listOf(entry) + state.logs).take(150))
        }
    }

    init {
        loadInitialState()
        observeShizuku()
        startTelemetryLoop()
    }

    private fun loadInitialState() {
        val spec = detector.detect()
        val profiles = ProfileCatalog.getAllProfiles(spec.hyperOsMajor)
        _uiState.update {
            it.copy(
                deviceSpec = spec,
                telemetry = detector.readTelemetry(),
                profiles = profiles,
                activeProfileId = store.getActiveProfileId(),
                lastAppliedTime = store.getLastAppliedTimestamp(),
                snapshots = store.getSnapshots()
            )
        }
        refreshBloatware()
    }

    private fun observeShizuku() {
        viewModelScope.launch {
            shizuku.status.collect { status ->
                _uiState.update { it.copy(shizukuStatus = status) }
                if (status == ShizukuStatus.READY) {
                    refreshBloatware()
                }
            }
        }
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            while (true) {
                val sample = withContext(Dispatchers.Default) { detector.readTelemetry() }
                _uiState.update { it.copy(telemetry = sample) }
                delay(3_000L)
            }
        }
    }

    fun requestShizukuPermission() {
        shizuku.requestPermissionOrBind()
    }

    fun refreshShizuku() {
        shizuku.refreshStatus()
        refreshBloatware()
    }

    fun openShizukuApp() {
        val launchIntent = app.packageManager.getLaunchIntentForPackage(ShizukuBridge.SHIZUKU_PACKAGE)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            app.startActivity(launchIntent)
        } else {
            showBanner("Chưa cài ứng dụng Shizuku trên máy.")
        }
    }

    fun applyProfile(type: ProfileType) {
        val state = _uiState.value
        val profile = state.profiles.firstOrNull { it.type == type } ?: return
        if (state.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, statusBanner = null) }
            val (ok, fail) = engine.applyProfile(profile)
            val modeLabel = if (shizuku.status.value == ShizukuStatus.READY) "Đã áp dụng" else "Xem trước"
            _uiState.update {
                it.copy(
                    isBusy = false,
                    activeProfileId = store.getActiveProfileId(),
                    lastAppliedTime = store.getLastAppliedTimestamp(),
                    snapshots = store.getSnapshots(),
                    telemetry = detector.readTelemetry(),
                    statusBanner = "$modeLabel Profile ${type.title}: $ok thành công, $fail lỗi."
                )
            }
        }
    }

    fun applyRefreshRate(modeHz: Int) {
        val hyperOsMajor = _uiState.value.deviceSpec?.hyperOsMajor ?: 2
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, selectedRefreshRateMode = modeHz) }
            val (ok, fail) = engine.applyActions(ProfileCatalog.refreshRateActions(modeHz, hyperOsMajor))
            val label = if (modeHz == 0) "Adaptive 60–120Hz" else "${modeHz}Hz"
            _uiState.update {
                it.copy(
                    isBusy = false,
                    snapshots = store.getSnapshots(),
                    telemetry = detector.readTelemetry(),
                    statusBanner = "Tần số quét $label: $ok OK / $fail lỗi."
                )
            }
        }
    }

    fun applyAnimationScale(scale: String) {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, selectedAnimScale = scale) }
            val (ok, fail) = engine.applyActions(ProfileCatalog.animationScaleActions(scale))
            _uiState.update {
                it.copy(
                    isBusy = false,
                    snapshots = store.getSnapshots(),
                    statusBanner = "Hoạt ảnh ${scale}x: $ok OK / $fail lỗi."
                )
            }
        }
    }

    fun updateTargetGamePackage(pkg: String) {
        _uiState.update { it.copy(targetGamePackage = pkg.trim()) }
    }

    fun runDexopt(mode: String, wholeDevice: Boolean) {
        if (_uiState.value.isBusy) return
        val pkg = if (wholeDevice) null else _uiState.value.targetGamePackage
        if (!wholeDevice && pkg.isNullOrBlank()) {
            showBanner("Hãy nhập tên package game (ví dụ: com.garena.game.kgvn).")
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isBusy = true,
                    statusBanner = if (wholeDevice) "Đang chạy bg-dexopt-job..." else "Đang biên dịch $pkg ($mode)..."
                )
            }
            val result = engine.runDexopt(mode, pkg)
            _uiState.update {
                it.copy(
                    isBusy = false,
                    statusBanner = if (result.isSuccess) "Biên dịch ART hoàn tất." else "Biên dịch thất bại: ${result.displayOutput}"
                )
            }
        }
    }

    fun toggleBloatware(item: BloatwareItem, disable: Boolean) {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val result = engine.setPackageDisabled(item, disable)
            refreshBloatware()
            _uiState.update {
                it.copy(
                    isBusy = false,
                    statusBanner = when {
                        result.isSimulated -> "Xem trước lệnh ${if (disable) "tắt" else "bật"} ${item.displayName} (xem tab Nhật ký)."
                        result.isSuccess -> "Đã ${if (disable) "tắt" else "bật lại"} ${item.displayName}."
                        else -> "Lỗi: ${result.displayOutput}"
                    }
                )
            }
        }
    }

    fun refreshBloatware() {
        viewModelScope.launch(Dispatchers.IO) {
            val pm = app.packageManager
            val installed = mutableSetOf<String>()
            val disabled = mutableSetOf<String>()
            BloatwareCatalog.items.forEach { item ->
                try {
                    val info = pm.getApplicationInfo(item.packageName, PackageManager.MATCH_DISABLED_COMPONENTS)
                    installed += item.packageName
                    if (!info.enabled) disabled += item.packageName
                } catch (_: PackageManager.NameNotFoundException) {
                }
            }
            val updated = engine.refreshBloatwareStates(BloatwareCatalog.items, installed, disabled)
            _uiState.update { it.copy(bloatware = updated) }
        }
    }

    fun restoreOriginalSettings() {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val (ok, fail) = engine.restoreAllSnapshots()
            _uiState.update {
                it.copy(
                    isBusy = false,
                    snapshots = store.getSnapshots(),
                    activeProfileId = store.getActiveProfileId(),
                    lastAppliedTime = store.getLastAppliedTimestamp(),
                    telemetry = detector.readTelemetry(),
                    statusBanner = if (ok == 0 && fail == 0) {
                        "Chưa có thay đổi nào cần khôi phục."
                    } else {
                        "Khôi phục gốc: $ok OK, $fail lỗi."
                    }
                )
            }
        }
    }

    fun clearLogs() {
        _uiState.update { it.copy(logs = emptyList()) }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    private fun showBanner(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
    }
}
