# BÁO CÁO MINH BẠCH SỬ DỤNG GENERATIVE AI (AI DISCLOSURE)

- **Sinh viên thực hiện:** Phí Văn Công — MSSV: 2500116169
- **Công cụ AI sử dụng:** Google Gemini
- **Phạm vi hỗ trợ:**
    1. Tra cứu cấu hình Gradle Kotlin DSL tương thích Android Gradle Plugin (AGP 9.4.1) và khắc phục lỗi xung đột tài nguyên `AndroidManifest.xml` / `mipmap-anydpi`.
    2. Tham khảo cấu trúc xử lý Android Runtime Permissions (`ActivityResultContracts.RequestMultiplePermissions`) cho quyền Camera và Storage.
    3. Hoàn thiện luồng chụp ảnh CameraX (`Preview`, `ImageCapture`), giải mã `Bitmap`, lưu tệp qua `MediaStore` và giải phóng bộ đệm `image.close()`.