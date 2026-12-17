# Báo tiền về (MoneyNotify)

App Android đọc thông báo của app ngân hàng trên chính điện thoại bạn. Khi thấy tiền VÀO tài khoản
(có dạng +1,500,000 VND), app hiện thông báo riêng và đọc to "Đã nhận 1 triệu 500 nghìn đồng".

- Không xin quyền Internet, không gửi dữ liệu đi đâu, mọi thứ xử lý ngay trên máy.
- Cần bật thông báo cho app ngân hàng thì mới có gì để đọc.

## Build ra APK

### Cách 1: GitHub Actions (không cần cài gì)
1. Tạo repo mới trên GitHub, đẩy toàn bộ thư mục này lên (giữ nguyên thư mục `.github`).
2. Vào tab Actions, chạy workflow "Build APK" (hoặc nó tự chạy khi push).
3. Khi xong, tải file `MoneyNotify-apk` ở mục Artifacts, giải nén ra `app-debug.apk`.

### Cách 2: Android Studio
Mở thư mục này, chờ Gradle đồng bộ, chọn Build > Build APK(s). File nằm ở `app/build/outputs/apk/debug/`.

## Cài và dùng
1. Cài APK (cho phép cài từ nguồn không rõ nếu máy hỏi).
2. Mở app, bấm "Cấp quyền đọc thông báo", bật công tắc cho "Báo tiền về".
   Nếu máy chặn ("cài đặt bị hạn chế"): vào Cài đặt > Ứng dụng > Báo tiền về > menu ⋮ > Cho phép cài đặt bị hạn chế, rồi làm lại.
3. Bấm "Cho phép app hiện thông báo".
4. Cài giọng đọc Tiếng Việt: Cài đặt > Ngôn ngữ > Chuyển văn bản thành giọng nói (Google), tải dữ liệu tiếng Việt. Bấm "Thử giọng đọc" để kiểm tra.
5. Nhờ ai đó chuyển một khoản nhỏ, hoặc chờ tiền về. App sẽ hiện tên gói app ngân hàng ở mục "Thông báo gần nhất". Bấm "Thêm app vừa thấy", rồi "Lưu" để chỉ nghe đúng app ngân hàng.
6. Cho app chạy nền: Cài đặt pin của máy, đặt "Báo tiền về" ở chế độ không giới hạn / cho tự khởi động, và khóa app trong màn hình đa nhiệm để hệ thống không tự tắt.
