# YouTube Aurora — Native Android YouTube Client (Kotlin + Jetpack Compose + Aurora Dark Glass)

Ứng dụng **Android xem YouTube thật** viết bằng **100% Kotlin + Jetpack Compose + Media3 ExoPlayer + Official YouTube IFrame Player + Room DB + Android Keystore**, giữ trọn phong cách **YouTube Dark Mode tiếng Việt — Material You / Glassmorphism tím đen**, kèm đầy đủ hệ thống **Đăng nhập & Quản lý tài khoản** như YouTube thường.

*(Phiên bản Web/React preview ban đầu vẫn được lưu giữ ở thư mục gốc `src/`; ứng dụng Android native nằm trong `android-native/`.)*

## Tải file Android APK (v2.0.0 Native)

- **Tải trực tiếp (GitHub Releases — Khuyên dùng)**: [YouTube-Aurora-Native-v2.0.0.apk (Release v2.0.0)](https://github.com/Reno-666/youtube-aurora-ui/releases/tag/v2.0.0)
- **Tải trực tiếp từ repository**: [releases/YouTube-Aurora-Native-v2.0.0.apk](https://github.com/Reno-666/youtube-aurora-ui/raw/main/releases/YouTube-Aurora-Native-v2.0.0.apk) (R8 minified, đã zipalign & ký v2/v3, hỗ trợ Android 8.0+)

## Tính năng nổi bật (v2.0.0 Native)

- **Xem & Tìm kiếm video YouTube thật ngay lập tức (không bắt buộc API Key)**:
  - Tìm kiếm trực tiếp YouTube Việt Nam (`hl=vi`, `gl=VN`) kèm gợi ý từ khóa tự động, lịch sử tìm kiếm, bộ lọc (`Tất cả`, `Video`, `Shorts`, `Trực tiếp`), và hỗ trợ dán trực tiếp link `youtube.com` / `youtu.be` / `.m3u8` / `.mpd` / `.mp4`.
  - Lọc trực tiếp theo các chip danh mục: `Tất cả`, `Trực tiếp`, `Âm nhạc`, `Trò chơi`, `Mới nhất`, `Anime`, `Việt Nam`.
  - Giao diện **Shorts dọc 9:16** (`VerticalPager`) vuốt lên xuống kèm Thích, Lưu, Chia sẻ và Đăng ký kênh.
- **Trình phát Dual-Engine chuyên nghiệp**:
  - **Official YouTube IFrame Player**: Phát trực tiếp video YouTube thật, giữ phiên phát mượt khi thu nhỏ xuống **Mini-Player nổi dưới đáy**, hỗ trợ tua `±10s`, tốc độ `0.5x–2.0x`, **Picture-in-Picture (PiP)** tự động khi bấm Home, bình luận & danh sách Video tiếp theo.
  - **Android Media3 ExoPlayer + `MediaSessionService`**: Phát các luồng HTTPS mở (`HLS`/`DASH`/`MP4`) kèm **phát nền khi tắt màn hình** và bộ điều khiển ngoài màn hình khóa.
- **Đầy đủ mục Đăng nhập & Tài khoản giống YouTube thường**:
  - **Đăng nhập Google OAuth 2.0 (Chrome Custom Tabs PKCE)** & **Android Credential Manager** (đồng bộ Kênh đăng ký YouTube thật qua YouTube Data API v3; tự hiển thị `Package ID`, `Redirect URI` và `SHA-1` để sao chép 1 chạm).
  - **Đăng nhập nhanh đa tài khoản trên máy** (không cần thiết lập Google Cloud) — tách biệt hoàn toàn **Lịch sử xem** (kèm thanh tiến độ xem dở), **Video đã thích**, **Xem sau**, **Danh sách phát**, và **Kênh đăng ký** cho từng tài khoản trong **Room DB**.
  - **Chuyển đổi tài khoản**, **Bật/Tắt Chế độ ẩn danh** (không lưu lịch sử xem/tìm kiếm), **Thời lượng đã xem** thực tế, **Dữ liệu của bạn trong YouTube**, **Đăng xuất**, và mã hóa khóa API/OAuth phần cứng bằng **Android Keystore (`AES-256-GCM`)**.
- **Giao diện Aurora Dark Glass tím đen**:
  - Nền đen tím sâu `#090712`–`#120e24` kèm mảng sáng aurora glow và dải lụa tím nền sau, Left Navigation Rail cố định (`Trang chủ`, `Shorts`, `Kênh đăng ký`, `Bạn`), hỗ trợ 3 chế độ màu (**Aurora Tím Đêm**, **Tím Neon Rực Rỡ**, **Đen OLED**).

## Build ứng dụng Android Native cục bộ

```bash
cd android-native

# Chạy Unit Tests
./gradlew testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug

# Build Release APK (R8 minified)
./gradlew assembleRelease
```
