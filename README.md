# Bài tập số 2: Vibe coding ứng dụng Android với AI Studio

## Tác giả

- **Họ và tên**: Hoàng Đình Điệp
- **Mã sinh viên**: K235480106016
- **Lớp**: K59KTP

# Sổ Deadline

**Sổ Deadline** là ứng dụng Android native được phát triển bằng **Kotlin**, **Jetpack Compose (Material 3)** và **Room**, giúp sinh viên quản lý hạn nộp bài tập một cách trực quan, gọn nhẹ và hoạt động hoàn toàn ngoại tuyến.

---

## Ý tưởng

Sinh viên thường có nhiều bài tập, đồ án và báo cáo đến hạn cùng lúc ở nhiều môn học khác nhau. **Sổ Deadline** được xây dựng như một cuốn sổ tay điện tử tối giản, tập trung vào câu hỏi quan trọng nhất: *"Bài nào cần nộp gấp nhất và còn bao lâu nữa?"*

Ứng dụng **không cần Internet**, **không cần đăng nhập** và **không cần API key** — toàn bộ dữ liệu được lưu an toàn ngay trên thiết bị.

---

## Chức năng chính

1. **Danh sách hạn nộp thông minh**
   - Sắp xếp tự động theo hạn nộp gần nhất lên đầu.
   - Hiển thị đầy đủ: tên bài tập, môn học, ngày giờ hạn nộp và thời gian còn lại (hoặc đã quá hạn bao lâu).
   - Tự động cập nhật bộ đếm thời gian còn lại theo thời gian thực khi mở ứng dụng.

2. **Màu cảnh báo trực quan**
   - **Đỏ**: Quá hạn hoặc còn dưới **24 giờ**.
   - **Cam**: Còn từ **24 giờ đến dưới 3 ngày**.
   - **Xanh**: Còn từ **3 ngày trở lên**.
   - Thanh tóm tắt số lượng bài theo từng mức độ ngay đầu màn hình chính.

3. **Thêm & sửa bài tập tiện lợi**
   - Nhấn nút **+** để mở màn hình thêm bài tập mới.
   - Tên bài tập là bắt buộc (có kiểm tra lỗi khi bỏ trống).
   - Hỗ trợ gợi ý nhanh các môn học đã từng nhập trước đó.
   - Bộ chọn ngày và giờ hạn nộp chuẩn Material 3 (định dạng 24 giờ), kèm khung **xem trước màu cảnh báo** trước khi lưu.
   - Chạm vào bất kỳ mục nào trong danh sách để chỉnh sửa.

4. **Đánh dấu hoàn thành & xóa an toàn**
   - Ô tích tròn ngay bên trái mỗi mục để đánh dấu xong / chưa xong, kèm thanh thông báo có nút **Hoàn tác**.
   - Xóa bài tập luôn có **hộp thoại xác nhận** để tránh thao tác nhầm.

5. **Bộ lọc linh hoạt**
   - Chuyển nhanh giữa 3 chế độ: **Chưa xong** / **Đã xong** / **Tất cả**, kèm số lượng bài tập tương ứng.

6. **Trải nghiệm tinh chỉnh**
   - Hỗ trợ đầy đủ **giao diện Sáng và Tối** theo hệ thống.
   - Hiển thị màn hình hướng dẫn thân thiện kèm minh họa khi danh sách trống.
   - Phông chữ tiếng Việt sắc nét (**Be Vietnam Pro** & **JetBrains Mono**).

---

## Công nghệ & Kiến trúc

- **Ngôn ngữ**: Kotlin
- **Giao diện**: Jetpack Compose, Material Design 3
- **Lưu trữ cục bộ**: Room Database (SQLite) + KSP
- **Bất đồng bộ & trạng thái**: Kotlin Coroutines, `Flow`, `StateFlow`, `ViewModel` (MVVM + Repository Pattern)
- **Tải ảnh minh họa**: Coil Compose

### Cấu trúc mã nguồn chính

```text
app/src/main/java/com/example/
├── MainActivity.kt              # Điều hướng màn hình, khởi tạo Room & ViewModel
├── data/
│   ├── AssignmentEntity.kt      # Bảng dữ liệu bài tập (Room Entity)
│   ├── AssignmentDao.kt         # Truy vấn SQL & Flow (Room DAO)
│   ├── AppDatabase.kt           # Singleton RoomDatabase
│   └── AssignmentRepository.kt  # Tầng Repository
└── ui/
    ├── DeadlineUtils.kt         # Tính mức cảnh báo & định dạng thời gian tiếng Việt
    ├── DeadlineViewModel.kt     # Quản lý trạng thái & thao tác CRUD
    ├── components/              # Thẻ bài tập, hộp thoại xóa, trạng thái trống
    ├── screens/                 # Màn hình chính & màn hình thêm/sửa
    └── theme/                   # Bảng màu sáng/tối, kiểu chữ & hình khối
```

---

## Cách biên dịch và chạy bằng Android Studio

1. Mở **Android Studio** (bản mới có hỗ trợ AGP 9.x & Kotlin 2.x).
2. Chọn **Open** và trỏ tới thư mục gốc của dự án `Sổ Deadline`.
3. Chờ Gradle đồng bộ (Sync Project with Gradle Files).
4. Chọn thiết bị ảo (Emulator) hoặc điện thoại Android thật (Android 7.0 / API 24 trở lên).
5. Nhấn **Run (▶)** để biên dịch và cài đặt ứng dụng.

---
## Nhật ký thực hiện
Xem tại [nhatky.md](nhatky.md).
