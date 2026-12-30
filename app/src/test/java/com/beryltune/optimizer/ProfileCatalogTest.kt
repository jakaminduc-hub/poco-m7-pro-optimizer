package com.beryltune.optimizer

import com.beryltune.optimizer.core.BloatwareCatalog
import com.beryltune.optimizer.core.ProfileCatalog
import com.beryltune.optimizer.model.BloatRiskLevel
import com.beryltune.optimizer.model.ProfileType
import com.beryltune.optimizer.model.SettingSnapshotEntry
import com.beryltune.optimizer.model.SettingsNamespace
import com.beryltune.optimizer.model.TweakAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileCatalogTest {

    @Test
    fun hyperOs1UsesLegacyUserRefreshRateKey() {
        val gaming = ProfileCatalog.buildProfile(ProfileType.GAMING, hyperOsMajor = 1)
        val keys = gaming.actions.filterIsInstance<TweakAction.PutSetting>().map { it.key to it.value }
        assertTrue(keys.contains("user_refresh_rate" to "1"))
        assertTrue(keys.none { it.first == "miui_refresh_rate" })
    }

    @Test
    fun hyperOs2And3UseMiuiRefreshRateKey() {
        val gaming = ProfileCatalog.buildProfile(ProfileType.GAMING, hyperOsMajor = 2)
        val powerSaver = ProfileCatalog.buildProfile(ProfileType.POWER_SAVER, hyperOsMajor = 3)
        val gamingKeys = gaming.actions.filterIsInstance<TweakAction.PutSetting>().map { it.key to it.value }
        val saverKeys = powerSaver.actions.filterIsInstance<TweakAction.PutSetting>().map { it.key to it.value }
        assertTrue(gamingKeys.contains("miui_refresh_rate" to "120"))
        assertTrue(saverKeys.contains("miui_refresh_rate" to "60"))
    }

    @Test
    fun snapshotRestoreGeneratesDeleteWhenOriginallyAbsent() {
        val absent = SettingSnapshotEntry(SettingsNamespace.SYSTEM, "speed_mode", null)
        val present = SettingSnapshotEntry(SettingsNamespace.SYSTEM, "peak_refresh_rate", "120")
        assertEquals("settings delete system speed_mode", absent.restoreCommand())
        assertEquals("settings put system peak_refresh_rate 120", present.restoreCommand())
    }

    @Test
    fun securityCenterAndPowerKeeperAreProtected() {
        val byPkg = BloatwareCatalog.items.associateBy { it.packageName }
        assertEquals(BloatRiskLevel.PROTECTED, byPkg["com.miui.securitycenter"]?.risk)
        assertEquals(BloatRiskLevel.PROTECTED, byPkg["com.miui.powerkeeper"]?.risk)
        assertEquals(BloatRiskLevel.PROTECTED, byPkg["com.mi.android.globallauncher"]?.risk)
    }

    @Test
    fun extremeProfileEnablesFixedPerformanceModeAndBalancedResetsIt() {
        val extreme = ProfileCatalog.buildProfile(ProfileType.EXTREME, hyperOsMajor = 2)
        val balanced = ProfileCatalog.buildProfile(ProfileType.BALANCED, hyperOsMajor = 2)
        val extremeCmds = extreme.actions.map { it.toShellCommand() }
        val balancedCmds = balanced.actions.map { it.toShellCommand() }
        assertTrue(extremeCmds.contains("cmd power set-fixed-performance-mode-enabled true"))
        assertTrue(extremeCmds.contains("settings put global activity_manager_constants max_cached_processes=8"))
        assertTrue(balancedCmds.contains("cmd power set-fixed-performance-mode-enabled false"))
    }
}
