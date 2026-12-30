package com.beryltune.optimizer.model

enum class BloatRiskLevel(val label: String) {
    SAFE("An toàn"),
    CAUTION("Cân nhắc"),
    PROTECTED("Tuyệt đối giữ")
}

data class BloatwareItem(
    val packageName: String,
    val displayName: String,
    val category: String,
    val risk: BloatRiskLevel,
    val description: String,
    val isInstalled: Boolean = false,
    val isDisabled: Boolean = false
)
