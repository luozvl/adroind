# VLSC Smart OCR Scanner (Lab 9)

Ứng dụng quét và nhận diện văn bản thời gian thực trên Android sử dụng **CameraX** và **ML Kit Text Recognition** (bundled `16.0.1`), tổ chức theo kiến trúc MVVM (`OcrViewModel`, `OcrRepository`, `OcrAnalyzer`, `MainActivity`).

## Thông tin kỹ thuật
- **Package:** `vn.edu.vlsc.lab9`
- **Thư viện chính:** CameraX `1.6.2`, ML Kit Text Recognition `16.0.1`
- **SDK:** `minSdk = 24`, `compileSdk = 36` (hoặc `37` theo cấu hình project)

## Tính năng chính
- Xem trước camera trực tiếp (`Preview`) và phân tích khung hình (`ImageAnalysis`, `STRATEGY_KEEP_ONLY_LATEST`).
- Lọc độ ổn định văn bản qua nhiều khung liên tiếp trước khi cập nhật giao diện (`OcrViewModel`).
- Tạm dừng / tiếp tục quét và sao chép văn bản vào clipboard.
- Hỗ trợ quét ảnh mẫu tĩnh (`sample_ocr.png`) qua `OcrViewModel.scanBitmap(...)` khi kiểm thử offline.

## Ảnh chụp minh chứng

### Quét trực tiếp (`scan_live.png`)
![Quét trực tiếp](screenshots/1.png)

### Quét 1 lần (`scan_one_shot.png`)
![Quét 1 lần](screenshots/2.png)

## Cách chạy thử
1. Mở dự án `VLSCSmartOCRScanner` bằng Android Studio (khuyến nghị JDK 17 hoặc 21).
2. Đồng bộ Gradle và chạy trên thiết bị thật hoặc Emulator đã cấp quyền `CAMERA`.
3. Xuất APK debug bằng lệnh:
   ```powershell
   .\gradlew.bat assembleDebug
