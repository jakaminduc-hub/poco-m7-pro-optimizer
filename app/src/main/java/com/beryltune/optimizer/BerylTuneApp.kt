package com.beryltune.optimizer

import android.app.Application
import com.beryltune.optimizer.core.DeviceDetector
import com.beryltune.optimizer.core.ShizukuBridge
import com.beryltune.optimizer.core.SnapshotStore

class BerylTuneApp : Application() {
    lateinit var deviceDetector: DeviceDetector
        private set
    lateinit var shizukuBridge: ShizukuBridge
        private set
    lateinit var snapshotStore: SnapshotStore
        private set

    override fun onCreate() {
        super.onCreate()
        deviceDetector = DeviceDetector(this)
        shizukuBridge = ShizukuBridge(this)
        snapshotStore = SnapshotStore(this)
    }
}
