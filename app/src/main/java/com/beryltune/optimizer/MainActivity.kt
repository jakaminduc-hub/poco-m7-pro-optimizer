package com.beryltune.optimizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.beryltune.optimizer.ui.MainViewModel
import com.beryltune.optimizer.ui.screens.DashboardScreen
import com.beryltune.optimizer.ui.screens.LogScreen
import com.beryltune.optimizer.ui.screens.ProfilesScreen
import com.beryltune.optimizer.ui.screens.TweaksScreen
import com.beryltune.optimizer.ui.theme.BerylColors
import com.beryltune.optimizer.ui.theme.BerylTuneTheme

private data class NavTab(val label: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        (application as BerylTuneApp).shizukuBridge.start()

        setContent {
            BerylTuneTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                var selectedTab by rememberSaveable { mutableIntStateOf(0) }

                val tabs = listOf(
                    NavTab("Tổng quan", Icons.Rounded.Dashboard),
                    NavTab("Hồ sơ", Icons.Rounded.Layers),
                    NavTab("Tinh chỉnh", Icons.Rounded.Tune),
                    NavTab("Nhật ký", Icons.Rounded.Terminal)
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = BerylColors.Background,
                    topBar = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BerylColors.Surface)
                                .statusBarsPadding()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = BerylColors.PocoYellow
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = Color(0xFF111318),
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "BerylTune",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = BerylColors.TextPrimary
                                    )
                                    Text(
                                        text = "POCO M7 Pro 5G • Shizuku Optimizer",
                                        fontSize = 11.sp,
                                        color = BerylColors.TextSecondary
                                    )
                                }
                            }
                            if (state.isBusy) {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = BerylColors.PocoYellow,
                                    trackColor = BerylColors.SurfaceElevated
                                )
                            }
                        }
                    },
                    bottomBar = {
                        NavigationBar(containerColor = BerylColors.Surface) {
                            tabs.forEachIndexed { index, tab ->
                                NavigationBarItem(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF111318),
                                        selectedTextColor = BerylColors.PocoYellow,
                                        indicatorColor = BerylColors.PocoYellow,
                                        unselectedIconColor = BerylColors.TextSecondary,
                                        unselectedTextColor = BerylColors.TextSecondary
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            state.statusBanner?.let { banner ->
                                StatusFeedbackBanner(
                                    message = banner,
                                    onDismiss = viewModel::clearBanner
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                when (selectedTab) {
                                    0 -> DashboardScreen(
                                        state = state,
                                        onRequestShizuku = viewModel::requestShizukuPermission,
                                        onRefreshShizuku = viewModel::refreshShizuku,
                                        onOpenShizuku = viewModel::openShizukuApp,
                                        onApplyProfile = viewModel::applyProfile,
                                        onRestoreAll = viewModel::restoreOriginalSettings,
                                        onOpenProfilesTab = { selectedTab = 1 }
                                    )
                                    1 -> ProfilesScreen(
                                        state = state,
                                        onApplyProfile = viewModel::applyProfile
                                    )
                                    2 -> TweaksScreen(
                                        state = state,
                                        onApplyRefreshRate = viewModel::applyRefreshRate,
                                        onApplyAnimationScale = viewModel::applyAnimationScale,
                                        onTargetGameChange = viewModel::updateTargetGamePackage,
                                        onRunDexopt = viewModel::runDexopt,
                                        onToggleBloatware = viewModel::toggleBloatware,
                                        onRefreshBloatware = viewModel::refreshBloatware
                                    )
                                    3 -> LogScreen(
                                        state = state,
                                        onRestoreAll = viewModel::restoreOriginalSettings,
                                        onClearLogs = viewModel::clearLogs
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        (application as BerylTuneApp).shizukuBridge.stop()
        super.onDestroy()
    }
}

@Composable
private fun StatusFeedbackBanner(message: String, onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        color = BerylColors.PocoYellowDim
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                fontSize = 12.sp,
                color = BerylColors.PocoYellow,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Đóng",
                    tint = BerylColors.PocoYellow,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
