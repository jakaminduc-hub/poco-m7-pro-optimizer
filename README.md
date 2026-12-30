# BerylTune — Tối ưu hiệu năng cho POCO M7 Pro 5G

Ứng dụng Android gốc (**Kotlin + Jetpack Compose + Material 3 + Shizuku**) thiết kế riêng cho **POCO M7 Pro 5G** (`2409FPCC4G` / `2409FPCC4I`, codename `beryl` / `citrine`, chip **MediaTek Dimensity 7025 Ultra / `mt6855`**, GPU **IMG BXM-8-256**, màn **6.67" AMOLED 120Hz**, pin **5110 mAh**).

> **Không cần Root** — sử dụng **Shizuku** (ADB shell uid 2000 qua Wireless Debugging hoặc USB). Nếu chưa bật Shizuku, ứng dụng vẫn hoạt động ở **chế độ xem trước** và cho phép sao chép lệnh ADB chạy từ máy tính.

## Tính năng chính

1. **Nhận diện phần cứng & HyperOS tự động (`DeviceDetector`)**
   - Khớp chính xác mã máy `2409FPCC4G`, `2409FPCC4I`, codename `beryl`/`citrine`, platform `mt6855`.
   - Tự phát hiện phiên bản HyperOS (`ro.mi.os.version.name`) để dùng đúng khóa tần số quét:
     - **HyperOS 1 (Android 14)**: `secure user_refresh_rate` (`1` = 120Hz, `0` = 60Hz)
     - **HyperOS 2 / 3 (Android 15/16)**: `secure miui_refresh_rate` (`120` / `60`)
   - Theo dõi thời gian thực: RAM, pin, nhiệt độ pin, tần số quét thực tế (Hz) và trạng thái nhiệt / thermal headroom.

2. **3 Profile tối ưu riêng biệt (`ProfileCatalog`)**
   - **Cân bằng (Balanced)**: Adaptive 60–120Hz, hoạt ảnh `0.5x`, `speed_mode = 0`, giữ đa nhiệm mượt mà trên 8/12GB RAM.
   - **Gaming**: Khóa ưu tiên 120Hz (`peak_refresh_rate`, `min_refresh_rate`, `thermal_limit_refresh_rate = 120`), bật `speed_mode = 1`, hoạt ảnh `0.25x`, bật Cached Apps Freezer, dọn RAM tạm (`am kill-all`), giữ driver GPU gốc để ổn định trên **IMG BXM-8-256**.
   - **Tiết kiệm pin (Power Saver)**: Cố định `60Hz` trên AMOLED, tắt quét Wi-Fi & Bluetooth nền, bật Adaptive Battery + Freezer.

3. **Tinh chỉnh chuyên sâu (`TweaksScreen`)**
   - Chỉnh nhanh tần số quét (`60Hz` / `Adaptive` / `Khóa 120Hz`) & tỷ lệ hoạt ảnh (`1.0x` / `0.5x` / `0.25x` / `0.0x`).
   - Biên dịch ART (`cmd package compile -m speed-profile|speed -f <pkg>` hoặc `bg-dexopt-job`).
   - Quản lý gói rác HyperOS an toàn bằng `pm disable-user --user 0` / `pm enable` (không xóa vĩnh viễn) và **khóa cứng** các gói cốt lõi (`com.miui.securitycenter`, `com.miui.powerkeeper`, `com.mi.android.globallauncher`) để tránh bootloop.

4. **Sao lưu & Khôi phục gốc (1-Click Rollback)**
   - Tự động lưu trạng thái & giá trị gốc trước lần chỉnh sửa đầu tiên vào `SnapshotStore`.
   - Hoàn tác chính xác (dùng `settings delete` nếu khóa trước đó chưa tồn tại).

## Cấu trúc dự án

```text
app/src/main/
├── aidl/com/beryltune/optimizer/IShellService.aidl   # Giao tiếp Shizuku UserService
├── java/com/beryltune/optimizer/
│   ├── core/
│   │   ├── DeviceDetector.kt       # Nhận diện POCO M7 Pro 5G & telemetry
│   │   ├── ShellService.kt         # Thực thi lệnh trong process Shizuku (uid 2000)
│   │   ├── ShizukuBridge.kt        # Quản lý kết nối, quyền & vòng đời UserService
│   │   ├── ProfileCatalog.kt       # 3 profile Cân bằng / Gaming / Tiết kiệm pin
│   │   ├── BloatwareCatalog.kt     # Danh sách gói Safe / Caution / Protected
│   │   ├── SnapshotStore.kt        # Lưu thiết lập gốc để rollback
│   │   └── OptimizationEngine.kt   # Bộ điều phối áp dụng & khôi phục
│   ├── model/                      # Data models
│   └── ui/                         # Theme POCO + 4 màn hình Jetpack Compose
└── res/                            # Strings, Theme, Icon launcher
```

## Cách cài đặt & sử dụng trên POCO M7 Pro 5G

1. **Build APK** bằng Android Studio (mở thư mục `poco-m7-pro-optimizer`) hoặc dòng lệnh:
   ```bash
   gradle :app:assembleDebug
   ```
   File APK nằm tại `app/build/outputs/apk/debug/app-debug.apk`.
2. Cài đặt **Shizuku** trên điện thoại (Google Play hoặc GitHub `RikkaApps/Shizuku`).
3. Bật **Tùy chọn nhà phát triển → Gỡ lỗi không dây (Wireless Debugging)** trên HyperOS, ghép nối và khởi động Shizuku.
4. *(Lưu ý HyperOS)* Nếu nút cấp quyền hoặc adb báo bị chặn, hãy bật thêm **Gỡ lỗi USB (Cài đặt bảo mật) / USB debugging (Security settings)**.
5. Mở **BerylTune**, cấp quyền Shizuku và chọn Profile mong muốn (**Cân bằng / Gaming / Tiết kiệm pin**).

## Kiểm thử

```bash
gradle :app:testDebugUnitTest
```
