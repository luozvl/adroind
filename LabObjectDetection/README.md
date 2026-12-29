@'
# Buổi 13 – CameraX + ML Kit OCR & Object Detection

## Tổng quan
Ứng dụng Android (Kotlin DSL, ViewBinding, Material 3) sử dụng CameraX (`Preview` + `ImageAnalysis` với `STRATEGY_KEEP_ONLY_LATEST`) và Google ML Kit.

## Yêu cầu môi trường
- Android Studio + JDK 17
- Thiết bị thật hoặc AVD có hỗ trợ camera (khuyến nghị API 24–35)

## Cách chạy
1. Mở thư mục dự án trong Android Studio và chờ Gradle sync (`gradle/libs.versions.toml`).
2. Cấp quyền `CAMERA` khi mở ứng dụng.
3. Chạy qua nút **Run** hoặc build debug APK bằng `.\gradlew.bat assembleDebug`.

## Minh chứng
![Ảnh 1 – Màn hình camera / nhận diện](screenshots/anh1.jpg)
![Ảnh 2 – Kết quả / trạng thái hoạt động](screenshots/anh2.jpg)

## Trade-off & Lưu ý kỹ thuật
- `STRATEGY_KEEP_ONLY_LATEST` + `imageProxy.close()` trong `addOnCompleteListener`: ưu tiên độ trễ thấp, tránh kẹt bộ đệm/đứng hình khi suy luận chậm hơn FPS.
- Giải phóng tài nguyên trong `onDestroy()`: `unbindAll()`, `close()` detector/analyzer, `shutdown()` executor.
- Bảo mật: không commit `local.properties`, thư mục `build/`, hoặc file `.zip`/`.rar`.
  '@ | Out-File -FilePath .\README.md -Encoding utf8
