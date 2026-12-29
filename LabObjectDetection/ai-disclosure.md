@'
# AI Disclosure

## 1. Công cụ đã sử dụng
- Gemini (hỗ trợ rà soát cấu trúc, giải thích lỗi/log và quy trình Git).

## 2. Prompt / Mã được AI hỗ trợ
- Gợi ý cấu trúc tài liệu, kiểm tra `.gitignore` và hướng dẫn tách nhánh/đẩy repository.

## 3. Xác nhận kiểm chứng của sinh viên
- Đã tự kiểm tra mã nguồn, cấu hình `build.gradle.kts` / `libs.versions.toml`, và chạy thử trên thiết bị/môi trường của mình.

## 4. Giới hạn đã biết
- Chưa xác nhận đầy đủ mọi kịch bản thiết bị/ánh sáng hoặc các lỗi phát sinh khi chuyển nền nếu chưa chụp logcat trực tiếp.
  '@ | Out-File -FilePath .\ai-disclosure.md -Encoding utf8