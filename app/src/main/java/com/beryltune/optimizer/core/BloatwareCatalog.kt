package com.beryltune.optimizer.core

import com.beryltune.optimizer.model.BloatRiskLevel
import com.beryltune.optimizer.model.BloatwareItem

/**
 * Curated HyperOS package list for POCO M7 Pro 5G (Global / India / EEA).
 * Uses non-destructive pm disable-user --user 0 / pm enable so everything is 100% reversible.
 */
object BloatwareCatalog {

    val items: List<BloatwareItem> = listOf(
        // SAFE — Telemetry, ads, analytics
        BloatwareItem(
            packageName = "com.miui.msa.global",
            displayName = "MSA (Quảng cáo hệ thống)",
            category = "Quảng cáo & Theo dõi",
            risk = BloatRiskLevel.SAFE,
            description = "Dịch vụ hiển thị quảng cáo trong app Xiaomi/POCO. Tắt giúp sạch quảng cáo và giảm RAM nền."
        ),
        BloatwareItem(
            packageName = "com.miui.analytics",
            displayName = "MIUI Analytics",
            category = "Quảng cáo & Theo dõi",
            risk = BloatRiskLevel.SAFE,
            description = "Thu thập dữ liệu phân tích hành vi và gửi telemetry ngầm."
        ),
        BloatwareItem(
            packageName = "com.miui.daemon",
            displayName = "MIUI Daemon",
            category = "Quảng cáo & Theo dõi",
            risk = BloatRiskLevel.SAFE,
            description = "Dịch vụ chạy nền gửi báo cáo hiệu năng định kỳ về máy chủ Xiaomi."
        ),
        BloatwareItem(
            packageName = "com.miui.bugreport",
            displayName = "Báo lỗi & Phản hồi",
            category = "Quảng cáo & Theo dõi",
            risk = BloatRiskLevel.SAFE,
            description = "Công cụ gửi bug report thủ công, không ảnh hưởng hệ thống nếu tắt."
        ),
        BloatwareItem(
            packageName = "com.facebook.services",
            displayName = "Facebook Services",
            category = "Dịch vụ nền bên thứ 3",
            risk = BloatRiskLevel.SAFE,
            description = "Dịch vụ nền cài sẵn của Meta (vẫn dùng Facebook/Messenger bình thường nếu tải lại)."
        ),
        BloatwareItem(
            packageName = "com.facebook.appmanager",
            displayName = "Facebook App Manager",
            category = "Dịch vụ nền bên thứ 3",
            risk = BloatRiskLevel.SAFE,
            description = "Trình cập nhật ngầm cho app Meta."
        ),
        BloatwareItem(
            packageName = "com.facebook.system",
            displayName = "Facebook App Installer",
            category = "Dịch vụ nền bên thứ 3",
            risk = BloatRiskLevel.SAFE,
            description = "Trình cài đặt gói Meta cài sẵn."
        ),
        BloatwareItem(
            packageName = "com.xiaomi.glgm",
            displayName = "Xiaomi Games / Game Center",
            category = "Ứng dụng cài sẵn",
            risk = BloatRiskLevel.SAFE,
            description = "Kho game cài sẵn có nhiều thông báo và gợi ý quảng cáo."
        ),
        BloatwareItem(
            packageName = "com.mi.globalminusscreen",
            displayName = "App Vault",
            category = "Ứng dụng cài sẵn",
            risk = BloatRiskLevel.SAFE,
            description = "Màn hình phụ bên trái trang chủ Poco Launcher (chứa widget & tin gợi ý)."
        ),
        BloatwareItem(
            packageName = "com.miui.yellowpage",
            displayName = "Trang vàng (Yellow Pages)",
            category = "Ứng dụng cài sẵn",
            risk = BloatRiskLevel.SAFE,
            description = "Danh bạ doanh nghiệp ít dùng tại Việt Nam."
        ),
        BloatwareItem(
            packageName = "com.miui.videoplayer",
            displayName = "Mi Video",
            category = "Ứng dụng cài sẵn",
            risk = BloatRiskLevel.SAFE,
            description = "Trình phát video chứa quảng cáo; có thể thay bằng VLC hoặc Google Photos."
        ),
        BloatwareItem(
            packageName = "com.mi.globalbrowser",
            displayName = "Mi Browser",
            category = "Ứng dụng cài sẵn",
            risk = BloatRiskLevel.SAFE,
            description = "Trình duyệt mặc định có nhiều thông báo tin tức; khuyên dùng Chrome/Firefox/Brave."
        ),
        BloatwareItem(
            packageName = "com.xiaomi.mipicks",
            displayName = "GetApps (Kho ứng dụng Xiaomi)",
            category = "Ứng dụng cài sẵn",
            risk = BloatRiskLevel.SAFE,
            description = "Kho ứng dụng phụ hay báo cập nhật trùng với CH Play."
        ),

        // CAUTION — Feature trade-off
        BloatwareItem(
            packageName = "com.xiaomi.joyose",
            displayName = "Joyose (Cloud Game/Thermal)",
            category = "Hiệu năng game (Cân nhắc)",
            risk = BloatRiskLevel.CAUTION,
            description = "Quản lý giới hạn FPS & nhiệt độ cloud khi chơi game. Tắt có thể mở khóa FPS cao hơn nhưng máy sẽ nóng hơn và có thể ảnh hưởng SMS/bảo hành ảo."
        ),
        BloatwareItem(
            packageName = "com.miui.player",
            displayName = "Mi Music",
            category = "Ứng dụng cài sẵn",
            risk = BloatRiskLevel.CAUTION,
            description = "Tắt nếu bạn dùng Spotify/YouTube Music."
        ),
        BloatwareItem(
            packageName = "com.miui.cloudservice",
            displayName = "Xiaomi Cloud Service",
            category = "Đồng bộ Xiaomi",
            risk = BloatRiskLevel.CAUTION,
            description = "Chỉ tắt nếu bạn KHÔNG sao lưu danh bạ/ảnh/tin nhắn qua Xiaomi Cloud."
        ),

        // PROTECTED — Never allow disabling from UI
        BloatwareItem(
            packageName = "com.miui.powerkeeper",
            displayName = "Battery & Performance (PowerKeeper)",
            category = "Hệ thống cốt lõi",
            risk = BloatRiskLevel.PROTECTED,
            description = "Quản lý pin và nhiệt HyperOS. Tắt có thể gây lỗi hao pin hoặc khởi động lại."
        ),
        BloatwareItem(
            packageName = "com.miui.securitycenter",
            displayName = "Security Center (Bảo mật)",
            category = "Hệ thống cốt lõi",
            risk = BloatRiskLevel.PROTECTED,
            description = "Tắt sẽ gây BOOTLOOP trên HyperOS! Ứng dụng khóa nút tắt để bảo vệ máy."
        ),
        BloatwareItem(
            packageName = "com.mi.android.globallauncher",
            displayName = "POCO Launcher",
            category = "Hệ thống cốt lõi",
            risk = BloatRiskLevel.PROTECTED,
            description = "Trình khởi chạy màn hình chính của POCO M7 Pro 5G."
        )
    )
}
