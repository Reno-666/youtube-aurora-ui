# YouTube Aurora — Dark Mode Glassmorphism UI (Web + Android APK)

Giao diện mô phỏng **YouTube Dark Mode phiên bản tiếng Việt** mang phong cách **Material You / Glassmorphism tím đen** hiện đại, xây dựng bằng **React + TypeScript + Tailwind CSS + Lucide Icons + Framer Motion**, và đóng gói thành ứng dụng **Android APK** hoàn chỉnh qua **Capacitor**.

## Tính năng nổi bật

- **Phong cách Aurora Dark Glass**: Nền đen tím sâu (`#090712` -> `#120e24`) kết hợp mảng sáng gradient tím/xanh mờ (`aurora glow blobs` + dải lụa tím nền sau).
- **Header hiện đại**: Logo YouTube đỏ/trắng đậm, nút khám phá thông minh AI (Sparkle tím nhạt), chuông thông báo với badge `9+`, và avatar phong cách anime.
- **Left Navigation Rail cố định**: 4 mục điều hướng dọc (`Trang chủ`, `Shorts`, `Kênh đăng ký`, `Bạn`) với hiệu ứng trượt mượt `Framer Motion` trong khối bo góc kính tím đậm (`#5b2e91`).
- **Category Chips cuộn ngang**: Nút pill `Tất cả` nổi bật với nền gradient tím sáng (`#7c3aed` -> `#a855f7`) cùng các danh mục lọc động `Trực tiếp`, `Âm nhạc`, `Trò chơi`, `Mới nhất`.
- **Thẻ Công Chiếu (Hero Premiere Card)**: Ảnh bìa anime công chiếu `【MV】春を待つ (Waiting for Spring)` (`Rikka Music ✓`), dòng trạng thái `Video sẽ phát sau 12 giờ`, menu 3 chấm kính mờ, và nút pill tím nhạt `Đặt lời nhắc` có thể bật/tắt.
- **Mục "Dành cho bạn" (2 cột)**:
  - `[Minecraft] Sinh Tồn 1.21 - Xây Dựng Căn Nhà Đầu Tiên` (`Oopz Zeros ✓`, `24:12`, `2,7 Tr lượt xem • 1 năm trước`)
  - `lofi hip hop radio - chill beats, study` (`Lofi Girl ✓`, `((•)) TRỰC TIẾP`, `75 Tr lượt xem • 5 năm trước`)
- **Mục "Thịnh hành" (3 cột)**:
  - `Xinh quá trời luôn á~💗` (`Fufu Channel`, `0:31`)
  - `Ganyu cute 💙` (`Z Zénith`, `1:05`)
  - `Genshin Impact - Natlan Trailer` (`Genshin Impact ✓`, `0:32`)
- **Mini-Player nổi cố định dưới đáy**: Thumbnail con mắt anime xanh tím, tiêu đề `【AMV】Anime Mix - Feel...` (`Muii`), thanh tiến trình phát tím sáng, hiệu ứng equalizer, nút Play/Pause và nút đóng `✕`.
- **Hoạt động 100% Offline trên Android**: Toàn bộ font chữ `Inter` tiếng Việt và ảnh minh họa được đóng gói trực tiếp trong ứng dụng, không bị vỡ ảnh hay lỗi tải tài nguyên.

## Tải file Android APK

- **Tải trực tiếp (GitHub Releases)**: [YouTube-Aurora-v1.0.0.apk (Release v1.0.0)](https://github.com/Reno-666/youtube-aurora-ui/releases/tag/v1.0.0)
- **Tải trực tiếp từ repository**: [releases/YouTube-Aurora-v1.0.0.apk](https://github.com/Reno-666/youtube-aurora-ui/raw/main/releases/YouTube-Aurora-v1.0.0.apk) (5.0 MB, đã zipalign & ký số, hỗ trợ Android 6.0+)

## Cài đặt & Phát triển cục bộ

```bash
# Cài đặt dependencies
npm install

# Chạy bản dev web
npm run dev

# Build bản web production
npm run build

# Đồng bộ sang Android & build APK
npx cap sync android
cd android && ./gradlew assembleDebug
```

## Công nghệ sử dụng

- **Frontend**: React 19, TypeScript, Vite 6, Tailwind CSS 3, Lucide React, Framer Motion
- **Mobile Packaging**: Capacitor 7 (`@capacitor/android`, `@capacitor/status-bar`)
- **Android**: Target SDK 35, Min SDK 23 (Android 6.0+)
