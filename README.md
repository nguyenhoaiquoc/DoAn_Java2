# HỆ THỐNG QUẢN LÝ TÀI LIỆU (DOCUMENT MANAGEMENT SYSTEM)

Dự án phần mềm quản lý tài liệu được phát triển dựa trên nền tảng Java Spring Boot. Hệ thống cung cấp giải pháp lưu trữ, phân quyền, xem trước và quản lý các loại văn bản đa phương tiện một cách an toàn và tập trung, phục vụ cho cả người dùng cuối và quản trị viên.

---

## 1. Tính năng chi tiết của hệ thống

### Phân hệ Người dùng (User)
- Xác thực bảo mật: Hỗ trợ đăng ký và đăng nhập truyền thống (mật khẩu được mã hóa chuẩn BCrypt).
- Đăng nhập bằng mã QR: Cấp phát token QR động có thời hạn 2 phút để đăng nhập nhanh (tích hợp hệ thống dọn dẹp token hết hạn tự động mỗi 10 phút).
- Quản lý tải lên (Upload):
  - Cho phép tải lên nhiều tài liệu cùng lúc với giới hạn kiểm soát tổng dung lượng tối đa 10MB/lượt.
  - Cơ chế chống ghi đè: Tự động lưu file vào phân vùng tạm và yêu cầu người dùng xác nhận tên mới nếu phát hiện tệp trùng lặp.
- Xem trước tài liệu (Preview): Tích hợp Apache POI cho phép người dùng xem trước trực tiếp nội dung tệp tin ngay trên trình duyệt mà không cần tải về. Các định dạng hỗ trợ:
  - Hình ảnh và văn bản tĩnh: PDF, PNG, JPG, JPEG, GIF, TXT, MD.
  - Microsoft Office: Word (DOCX), Excel (XLSX, XLS), PowerPoint (PPTX).
- Quản lý cá nhân: Tìm kiếm, lọc theo định dạng, tải xuống và xóa các tệp tin thuộc sở hữu cá nhân.

### Phân hệ Quản trị viên (Admin)
- Bảng điều khiển (Dashboard): Thống kê trực quan tổng số người dùng, tổng tài liệu, dung lượng lưu trữ (quy đổi tự động sang GB) và phân loại định dạng tệp.
- Tạo tài khoản tự động: Tự động khởi tạo tài khoản quản trị viên mặc định (`admin`/`123`) trong lần chạy đầu tiên.
- Kiểm duyệt tài liệu: 
  - Xem và quản lý toàn bộ tài liệu trên hệ thống.
  - Xét duyệt tài liệu từ người dùng (chuyển đổi trạng thái từ Chờ duyệt sang Công khai/Riêng tư).
  - Tải lên tài liệu và gán quyền sở hữu cho một người dùng bất kỳ.
- Quản lý thành viên: 
  - Xem danh sách người dùng, thống kê số lượng/loại tệp tin của từng cá nhân.
  - Thay đổi phân quyền (cấp quyền ADMIN/USER).
  - Xóa tài khoản (hệ thống sẽ tự động dọn dẹp toàn bộ tài liệu và file vật lý liên quan đến người dùng bị xóa).

---

## 2. Nền tảng công nghệ

- Ngôn ngữ lập trình: Java (JDK 17+)
- Framework & Backend: 
  - Spring Boot (Spring MVC, Spring Web)
  - Spring Data JPA, Hibernate (ORM)
  - Spring Security (BCryptPasswordEncoder)
  - Spring Scheduling (Tác vụ chạy ngầm)
- Xử lý tài liệu đa phương tiện: Apache POI (xwpf, xslf, ss)
- Cơ sở dữ liệu: Microsoft SQL Server

---

## 3. Cài đặt và Khởi chạy (Môi trường Local)

### 3.1. Chuẩn bị Cơ sở dữ liệu
1. Khởi động hệ quản trị Microsoft SQL Server.
2. Tạo một cơ sở dữ liệu trống với tên: `document_db`.
3. Đảm bảo tài khoản kết nối SQL Server có quyền cao nhất để hệ thống tự động sinh cấu trúc bảng (cấu hình `ddl-auto=update`). Nếu thôngত্তি đăng nhập máy bạn khác với mặc định, vui lòng sửa lại `spring.datasource.username` và `spring.datasource.password` trong file `application.properties`.

### 3.2. Cấu hình không gian lưu trữ tệp tin
Hệ thống lưu trữ tệp tin vật lý trực tiếp trên ổ đĩa máy tính. Bạn có thể thiết lập nơi lưu file trên bất kỳ ổ đĩa nào bằng các bước sau:

1. Tạo một thư mục trống trên ổ đĩa của bạn (Ví dụ: `D:/uploads` hoặc `C:/uploads`).
2. Mở file mã nguồn: `src/main/resources/application.properties`.
3. Tìm đến dòng `upload.dir=E:/uploads` và thay thế bằng đường dẫn thư mục bạn vừa tạo ở Bước 1.

### 3.3. Khởi chạy dự án
1. Clone mã nguồn về máy và mở bằng IDE (Eclipse / IntelliJ IDEA / VS Code).
2. Chờ hệ thống tải hoàn tất các thư viện phụ thuộc (Maven dependencies).
3. Chạy file lớp chính chứa hàm main: `De3DoAn1Java2Application.java`.
4. Mở trình duyệt và truy cập hệ thống tại: `http://localhost:8080`.
5. Đăng nhập bằng tài khoản quản trị mặc định: 
   - Tên đăng nhập: `admin`
   - Mật khẩu: `123`
