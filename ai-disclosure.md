# Khai báo sử dụng AI - Lab 9

| Mục | Nội dung |
|---|---|
| Công cụ AI đã dùng | Gemini (ngày sử dụng: 25/12/2026) |
| Prompt đã dùng | Sửa lỗi cấu hình Gradle/JVM trên máy lab; rà soát lỗi cú pháp OCR từ PDF trong `libs.versions.toml`, `MainActivity.kt`, `OcrAnalyzer.kt`, `OcrViewModel.kt`; bổ sung `scanBitmap` để test ảnh mẫu tĩnh; hướng dẫn tạo nhánh Git và soạn `README.md`, `ai-disclosure.md`. |
| Đoạn code do AI hỗ trợ | Rà soát `gradle/libs.versions.toml`, `MainActivity.kt`, `OcrAnalyzer.kt`, `OcrViewModel.kt` (hàm `scanBitmap`), `README.md` và `ai-disclosure.md`. |
| Phần sinh viên tự viết | Khởi tạo dự án Android Studio (`vn.edu.vlsc.lab9`), cấu hình `AndroidManifest.xml`, `strings.xml`, `themes.xml`, `activity_main.xml`, `OcrRepository.kt`, chạy thử trên máy ảo, chụp ảnh minh chứng và đẩy mã nguồn/tags lên GitHub. |
| Sinh viên đã kiểm chứng | Chạy thử ứng dụng trên Emulator (`Pixel 3a XL API 30` / `Pixel_3a_API_34`), kiểm tra Logcat và đối chiếu tài liệu Buổi 12 – ML Kit OCR (Lab 9). |
| Giới hạn đã biết | Mô hình Latin bundled (`16.0.1`) có thể nhận sai một số dấu tiếng Việt chồng (`ệ`, `ữ`, `ổ`, `đ`, `ơ`, `ư`) hoặc đường kẻ bảng; OCR kém chính xác với chữ viết tay hoặc chữ quá nhỏ; máy lab bị xung đột Gradle 8.13 với OpenJDK 25.0.4.1 và chặn kết nối tải Gradle từ `services.gradle.org`. |
