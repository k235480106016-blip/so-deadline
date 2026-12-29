# Nhật ký thực hiện: Sổ Deadline
Hoàng Đình Điệp · K235480106016 · K59KTP

## Ý tưởng và yêu cầu
Ứng dụng quản lý hạn nộp bài cho sinh viên: thêm/sửa/xóa, đếm thời gian còn lại, tô màu cảnh báo, lưu trên máy.

### Vấn đề cần giải quyết
Sinh viên học nhiều môn, hạn nộp bài nằm rải rác nên dễ quên hoặc làm sát giờ. Cần một ứng dụng nhỏ, mở ra là thấy ngay bài nào gấp nhất.

### Yêu cầu giao diện
- Tiếng Việt, Material 3, hỗ trợ sáng và tối
- Màn hình danh sách, màn hình thêm và sửa bài
- Màu cảnh báo: đỏ (quá hạn hoặc dưới 24 giờ), cam (dưới 3 ngày), xanh (còn lại)

### Yêu cầu kỹ thuật
- Kotlin, Jetpack Compose
- Lưu dữ liệu bằng Room, không cần mạng hay đăng nhập
- Biên dịch được bằng Android Studio

## Công cụ sử dụng
| Công cụ | Dùng để |
|---|---|
| Claude | Chọn ý tưởng, viết prompt |
| Google AI Studio | Sinh mã nguồn |
| GitHub | Lưu mã nguồn và nhật ký |
| Android Studio | Biên dịch, chạy trên máy ảo |

## Bước 1. Xây dựng prompt
Công cụ AI hỗ trợ: Claude. Quá trình trao đổi:
1. Tôi gửi đề bài và thông tin sinh viên.
2. Từ đề bài, Claude đề xuất ý tưởng "Sổ Deadline" và soạn prompt, README, khung nhật ký.
3. Tôi nêu điều kiện không có điện thoại Android thật, nên chọn chạy thử trên máy ảo.
4. Tôi yêu cầu bổ sung README và nhật ký cho đầy đủ.

Yêu cầu của tôi trong quá trình trao đổi: chạy thử bằng máy ảo vì không có điện thoại thật, bổ sung README và nhật ký đầy đủ hơn, hướng dẫn thực hiện từng bước. Tôi dùng nguyên prompt bên dưới, không chỉnh sửa thêm chức năng.

<img src="images/01-y-tuong-prompt.png" width="600">

Prompt dùng trong AI Studio:

```
Tạo một ứng dụng Android native bằng Kotlin và Jetpack Compose (Material 3), tên "Sổ Deadline", giúp sinh viên quản lý hạn nộp bài. Toàn bộ giao diện bằng tiếng Việt.

Chức năng:
1. Màn hình chính: danh sách bài tập, sắp xếp theo hạn gần nhất. Mỗi mục hiện tên bài, môn học, ngày giờ hạn và thời gian còn lại.
2. Màu cảnh báo: đỏ nếu quá hạn hoặc còn dưới 24 giờ, cam nếu còn dưới 3 ngày, xanh nếu còn lâu hơn.
3. Nút "+" mở màn hình thêm bài: tên bài (bắt buộc), môn học, chọn ngày và giờ hạn.
4. Chạm vào một mục để sửa; đánh dấu hoàn thành bằng ô tích; xóa có hộp thoại xác nhận.
5. Bộ lọc: Chưa xong / Đã xong / Tất cả.

Yêu cầu kỹ thuật:
- Lưu dữ liệu cục bộ bằng Room, tắt ứng dụng mở lại vẫn còn. Không cần mạng, đăng nhập hay API key.
- Hỗ trợ giao diện sáng và tối.
- Khi danh sách trống, hiện lời hướng dẫn thêm bài đầu tiên.
- Dự án phải biên dịch được bằng Android Studio.

Tạo thêm file README.md giới thiệu tên ứng dụng, ý tưởng, chức năng chính và tác giả: Hoàng Đình Điệp, mã sinh viên K235480106016, lớp K59KTP.
```

Prompt được viết theo ba phần: mô tả ứng dụng, danh sách chức năng và yêu cầu kỹ thuật, để AI Studio có đủ thông tin và dễ kiểm tra lại từng ý.

## Bước 2. Sinh mã nguồn bằng Google AI Studio
1. Vào aistudio.google.com, chọn chế độ Build và tạo ứng dụng Android.
2. Dán prompt ở Bước 1 và chờ sinh mã.
3. Chạy thử trên máy ảo trong trình duyệt.

Kết quả: AI Studio (Gemini Helium) sinh mã trong 5 phút 55 giây và báo biên dịch thành công. Tôi thêm bài thử và thấy đủ ba màu đỏ, cam, xanh.

<img src="images/02-aistudio-sinh-code.png" width="600">

<img src="images/02b-app-ba-mau.png" width="600">

Đưa mã nguồn lên GitHub bằng chức năng xuất của AI Studio, để repo Public. Link repo: https://github.com/k235480106016-blip/so-deadline (57 file, commit "Tao ung dung So Deadline")

<img src="images/03-push-github.png" width="600">

### Kiểm tra mã nguồn sau khi đẩy lên
- Repo ở chế độ Public: có
- Có đủ thư mục `app/` và các file Gradle: có
- Số lần sửa prompt trên AI Studio: 0

## Bước 3. Biên dịch bằng Android Studio

<img src="images/06-clone-android-studio.png" width="600">

1. Clone repo từ GitHub về Android Studio.
2. Đợi Gradle sync xong.
3. Vào menu Build để tạo file APK.

Công cụ: Android Studio Rabbit 3. Lần build đầu bị lỗi thiếu `debug.keystore`. Theo hướng dẫn của Claude, tôi xóa dòng `signingConfig` của bản debug rồi build lại thành công.

<img src="images/loi-keystore.png" width="600">

<img src="images/04-android-studio-build.png" width="600">

## Bước 4. Chạy thử trên máy ảo
Do không có điện thoại Android thật, tôi dùng Android Emulator: tôi dùng máy ảo có sẵn trong Android Studio và bấm Run.

Máy ảo: Medium Phone, API 37.0

<img src="images/05-app-chay-tren-dien-thoai.png" width="600">

### Kiểm thử chức năng
| Chức năng | Kết quả |
|---|---|
| Thêm bài tập | Đạt |
| Sửa bài tập | Đạt |
| Xóa có xác nhận | Đạt |
| Đánh dấu hoàn thành và lọc | Đạt |
| Màu cảnh báo | Đạt: hiện đủ đỏ, cam, xanh |
| Tắt app mở lại vẫn còn dữ liệu | Đạt |

## Lỗi gặp phải và cách khắc phục
| Bước | Lỗi | Cách khắc phục |
|---|---|---|
| Build APK | Không tìm thấy `debug.keystore` (`validateSigningDebug`) | Xóa dòng `signingConfig` của bản debug trong `app/build.gradle.kts` |

## Cấu trúc repo
```
├── app/            (mã nguồn)
├── README.md
├── nhatky.md
└── images/         (ảnh chụp màn hình)
```

## Kết luận
Qua bài tập này, tôi đã đi hết quy trình làm một ứng dụng Android cùng AI: chuẩn bị prompt với Claude, sinh mã bằng Google AI Studio, đưa lên GitHub, clone về Android Studio, build APK và chạy trên máy ảo.

Khó khăn chính là cài đặt Android Studio lần đầu và lỗi thiếu `debug.keystore` khi build. Tôi nhận ra mã do AI sinh ra chạy được trên AI Studio chưa chắc build được ngay trên máy, nên cần đọc thông báo lỗi và kiểm tra lại.

Hướng phát triển: thêm thông báo nhắc trước hạn và tìm kiếm bài tập.
