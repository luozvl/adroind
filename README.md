# LAB 07 (BUỔI 09): ỨNG DỤNG CAMERA X TÙY CHỈNH (ANDROID NATIVE - KOTLIN)

## 1. Thông tin sinh viên
- **Họ và tên:** Phí Văn Công
- **MSSV:** 2500116169
- **Trường:** Trường Cao đẳng Văn Lang Sài Gòn (VLSC)
- **Môn học:** Phát triển Ứng dụng Di động (Mobile App) tích hợp AI

## 2. Chức năng đã hoàn thiện
- **Runtime Permissions:** Kiểm tra và xin quyền truy cập Camera và Bộ nhớ (`CAMERA`, `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE`) an toàn trước khi khởi tạo luồng camera.
- **CameraX Viewfinder & Lifecycle:** Cấu hình `Preview` và `ImageCapture`, gắn kết với `LifecycleOwner` (`bindToLifecycle`) để kiểm soát vòng đời phần cứng khi đóng/mở ứng dụng.
- **Chuyển đổi Camera & Chụp ảnh:** Hỗ trợ chuyển đổi linh hoạt giữa Camera sau (`DEFAULT_BACK_CAMERA`) và Camera trước (`DEFAULT_FRONT_CAMERA`), chuyển đổi dữ liệu sang `Bitmap`, hiển thị ảnh thu nhỏ (Thumbnail) và lưu tệp `.jpg` vào cả bộ nhớ trong (`filesDir`) lẫn thư viện ảnh thiết bị (`MediaStore` / `Pictures/VLSC_Lab7`).
- **Bảo mật & Quản lý tài nguyên:** Giải phóng bộ đệm khung hình bằng `image.close()` trong khối `finally`, không hard-code thông tin nhạy cảm và loại trừ tệp cấu hình cục bộ qua `.gitignore`.

## 3. Minh chứng vận hành thực tế

### 3.1. Hộp thoại xin quyền Runtime Permissions (Camera & Storage)
![Xin quyền Runtime Permissions](img/img2.png)

### 3.2. Chụp ảnh bằng Camera Sau & hiển thị Thumbnail
![Chụp ảnh Camera Sau](img/img4.png)

### 3.3. Chuyển đổi & chụp ảnh bằng Camera Trước
![Chụp ảnh Camera Trước](img/img3.png)

### 3.4. Ảnh lưu trữ trong thư viện hệ thống (Images / MediaStore)
![Ảnh lưu trong thư viện hệ thống](img/img1.png)