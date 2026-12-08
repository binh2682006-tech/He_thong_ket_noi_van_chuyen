# KẾ HOẠCH XÂY DỰNG DỰ ÁN (20 PHẦN) — SÀN GIAO DỊCH VẬN TẢI & GIAO HÀNG ĐA PHƯƠNG TIỆN

> **Nguồn đặc tả:** [c_t_t_ng_th_d_n_s_n_giao_d_ch_v_n_t_i_giao_h_ng.md](./c_t_t_ng_th_d_n_s_n_giao_d_ch_v_n_t_i_giao_h_ng.md) & [Bao_Cao_Tong_Hop_Du_An_Van_Tai_TTNPB.docx](./Bao_Cao_Tong_Hop_Du_An_Van_Tai_TTNPB.docx)  
> **Nhóm thực hiện:** TTNPB  
> **Phạm vi:** Đầy đủ 36 bảng CSDL, 14 màn hình (`MH01`–`MH14`), 13 tham số động (`TS01`–`TS13`), 3 vai trò (`Khách hàng`, `Tài xế`, `Admin`).

---

## Kiến trúc & Quy ước kỹ thuật đã chốt

| Thành phần | Công nghệ / Quy ước |
| :--- | :--- |
| **Backend** | Spring Boot 4.2.0 (Java 21, Maven), Spring Web MVC, Spring Data JPA, Spring Validation, `spring-security-crypto` (BCrypt), Lombok. Package gốc: `com.doan.backend`. |
| **Database** | MySQL 8.4 LTS + phpMyAdmin trên Docker (`delivery_management`, `utf8mb4_unicode_ci`, `+07:00`). Giữ nguyên tên bảng/cột viết hoa bằng `PhysicalNamingStrategyStandardImpl`. |
| **Frontend** | React 19 + Vite 8 (JavaScript `.jsx`) + **Tailwind CSS** + **Lucide Icons** (`lucide-react`) + `react-router-dom` + **Leaflet** (`leaflet`, `react-leaflet`) + `axios`. |
| **Xác thực & Phân quyền** | Token phiên lưu trong bảng `PHIENDANGNHAP` + Custom Auth Filter (`OncePerRequestFilter`) + RBAC động 5 bảng (`NHOMNGUOIDUNG`, `TAIKHOAN`, `NHOMCHUCNANG`, `CHUCNANG`, `PHANQUYEN`). |
| **Cập nhật trực tiếp** | **HTTP Polling** (3–5 giây) cho Chat (`MH09`), GPS (`MH10`) và Thông báo (`MH03`). |
| **Lưu trữ tệp** | Lưu cục bộ tại `backend/uploads/...` và phục vụ qua `/uploads/**` (tối đa 5MB/tệp: JPG, PNG, PDF). |
| **Kiểm thử & Demo** | Mỗi phần gồm: JUnit 5 + MockMvc (Backend) + kịch bản test API (`curl`/Postman) + kịch bản chạy Demo trực quan trên trình duyệt. |

### Lệnh chạy nhanh dùng chung
- **Bật Database:** `docker compose up -d` (phpMyAdmin tại `http://localhost:8081`)
- **Chạy Backend:** Mở `BackendApplication.java` và bấm Run trong IDE (hoặc chạy Maven qua đường dẫn ngắn 8.3 nếu thư mục còn dấu tiếng Việt).
- **Chạy Frontend:** `cd frontend` → `npm.cmd run dev` (mở tại `http://localhost:5173`).

---

## Bảng theo dõi tiến độ tổng thể (20 Phần)

- [ ] **Phần 1:** Nền tảng CSDL Danh mục tiến hóa, Tham số động (`THAMSO`) & Data Seeding
- [ ] **Phần 2:** Xác thực phiên (`PHIENDANGNHAP`), Auth Filter & Chuẩn hóa API Auth
- [ ] **Phần 3:** Đăng ký, Xác thực OTP & Quên mật khẩu (`MH02`)
- [ ] **Phần 4:** Phân quyền động RBAC 5 bảng & Khung giao diện Responsive (`MH01`)
- [ ] **Phần 5:** Hạ tầng Upload tệp cục bộ (`/uploads/**`) & Hồ sơ cá nhân (`MH03`)
- [ ] **Phần 6:** Hệ thống Thông báo (`THONGBAO`) & Nhật ký kiểm toán (`NHATKY`)
- [ ] **Phần 7:** Hồ sơ Tài xế, Quản lý nhiều Phương tiện & Giấy tờ (`MH04`)
- [ ] **Phần 8:** Admin Duyệt / Từ chối Hồ sơ Tài xế (`MH06` - phần Tài xế)
- [ ] **Phần 9:** Tạo & Quản lý Bài đăng vận chuyển kèm Bản đồ Leaflet (`MH05`)
- [ ] **Phần 10:** Admin Kiểm duyệt Bài đăng vận chuyển (`MH06` - phần Bài đăng)
- [ ] **Phần 11:** Bản tin Đơn hàng & Lọc đơn theo tải trọng cho Tài xế (`MH07`)
- [ ] **Phần 12:** Báo giá cạnh tranh, Nhận đơn nhanh & Chọn tài xế (`MH08`)
- [ ] **Phần 13:** Chat thương lượng 1-1 theo Báo giá (`MH09`)
- [ ] **Phần 14:** Thanh toán giữ tiền trung gian Escrow (`MH11`)
- [ ] **Phần 15:** Thực hiện Chuyến hàng tuần tự 5 bước, Ảnh giao hàng & Tự động xác nhận (`MH10`)
- [ ] **Phần 16:** Theo dõi GPS thời gian thực trên Bản đồ Leaflet (`MH10` - Bản đồ)
- [ ] **Phần 17:** Ví Tài xế, Tự động Giải ngân Hoa hồng & Rút tiền (`MH12`)
- [ ] **Phần 18:** Hủy chuyến, Tính phí hủy & Tự động khóa Tài xế vi phạm (QĐ6)
- [ ] **Phần 19:** Đánh giá 2 chiều & Khiếu nại Hoàn tiền (`MH13`)
- [ ] **Phần 20:** Quản trị Admin: Khóa/Mở tài khoản, Báo cáo Excel/PDF, Đối soát & Tham số (`MH14`)

---

## PHẦN 1: Nền tảng CSDL Danh mục tiến hóa, Tham số động (`THAMSO`) & Data Seeding

- **Tên chức năng:** Khởi tạo 7 bảng danh mục, bảng `THAMSO` (13 tham số `TS01`–`TS13`) và bộ nạp dữ liệu mẫu tự động khi khởi động (3 nhóm người dùng + 3 tài khoản demo).
- **Bảng CSDL liên quan:** `HANGGPLX`, `LOAIXE`, `LOAIHANG`, `TRANGTHAI_CHUYEN`, `LOAIKHIEUNAI`, `NGANHANG`, `LOAIGDVI`, `THAMSO`, `NHOMNGUOIDUNG`, `TAIKHOAN`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/HangGplx.java` | Entity ánh xạ bảng `HANGGPLX` (`MaHang`, `TenHang`: A1, A2, B2, C). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/LoaiXe.java` | Entity bảng `LOAIXE` (`MaLoaiXe`, `TenLoaiXe`, FK `MaHangYeuCau` → `HANGGPLX`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/LoaiHang.java` | Entity bảng `LOAIHANG` (`MaLoaiHang`, `TenLoaiHang`, `LaHangCam`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/TrangThaiChuyen.java` | Entity bảng `TRANGTHAI_CHUYEN` (`MaTT`, `TenTT`, `ThuTu` 1..5). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/LoaiKhieuNai.java` | Entity bảng `LOAIKHIEUNAI` (`MaLoaiKN`, `TenLoaiKN`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/NganHang.java` | Entity bảng `NGANHANG` (`MaNH`, `TenNH`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/LoaiGdVi.java` | Entity bảng `LOAIGDVI` (`MaLoaiGD`, `TenLoaiGD`, `Dau`: +1/-1). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/ThamSo.java` | Entity bảng `THAMSO` (`MaTS`, `GiaTri`, `GhiChu`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/*Repository.java` (8 file) | Các `JpaRepository` tương ứng cho 7 bảng danh mục và `ThamSoRepository`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ThamSoService.java` | Service đọc giá trị `THAMSO` theo mã (`TS01`–`TS13`) kèm hàm chuyển kiểu `BigDecimal`/`int`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/DanhMucController.java` | API công khai `GET /api/danh-muc/*` trả về loại xe, loại hàng, hạng GPLX, ngân hàng, loại khiếu nại. |
| Tạo mới | `backend/src/main/java/com/doan/backend/config/DataSeeder.java` | `CommandLineRunner` nạp sẵn danh mục, 13 tham số, 3 `NHOMNGUOIDUNG` và 3 tài khoản demo (nếu chưa có, idempotent). |
| Tạo mới | `backend/src/test/java/com/doan/backend/DataSeederTest.java` | Kiểm thử sau khi boot: đủ 13 `THAMSO`, 5 `TRANGTHAI_CHUYEN`, 4 `HANGGPLX`, 5 `LOAIXE`, 3 `NHOMNGUOIDUNG`. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `DataSeederTest` xác nhận seed lặp lại 2 lần không bị trùng bản ghi, `GET /api/danh-muc/loai-xe` trả HTTP 200 với đủ 5 loại xe (có `Xe máy` yêu cầu `A1`).
- **Test API:** Gọi `GET http://localhost:8080/api/danh-muc/loai-xe` và `GET http://localhost:8080/api/danh-muc/loai-hang`.
- **Chạy Demo:** Khởi động Backend → mở phpMyAdmin (`http://localhost:8081`) → kiểm tra đủ 10 bảng đã tạo cùng dữ liệu seed chuẩn tiếng Việt (`utf8mb4`).

---

## PHẦN 2: Xác thực phiên (`PHIENDANGNHAP`), Auth Filter & Chuẩn hóa API Auth

- **Tên chức năng:** Lưu phiên đăng nhập bằng Token trong `PHIENDANGNHAP`, kiểm tra token qua `OncePerRequestFilter`, đăng xuất thu hồi phiên, chuẩn hóa response không lộ `matKhauHash` và chuẩn hóa lỗi JSON toàn cục.
- **Bảng CSDL / Quy định:** `PHIENDANGNHAP`, `TAIKHOAN` (QĐ1: mật khẩu $\ge 8$ ký tự gồm cả chữ và số).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/PhienDangNhap.java` | Entity bảng `PHIENDANGNHAP` (`MaPhien`, FK `MaTK`, `Token` unique, `HetHanLuc`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/PhienDangNhapRepository.java` | Tìm phiên theo `token`, xóa phiên theo `token` hoặc `maTK`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/AuthResponse.java` | DTO trả về `token`, `maTK`, `hoTen`, `email`, `sdt`, `maNhom`, `vaiTro` (không lộ `matKhauHash`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/ApiErrorResponse.java` | Cấu trúc lỗi JSON thống nhất (`status`, `message`, `errors`, `timestamp`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/exception/GlobalExceptionHandler.java` | `@RestControllerAdvice` bắt lỗi `@Valid`, `RuntimeException`, `401/403/404`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/config/AuthFilter.java` | `OncePerRequestFilter` đọc header `Authorization: Bearer <token>`, kiểm tra `PHIENDANGNHAP` còn hạn & tài khoản không `Bị khóa`, gắn `currentUser` vào request attribute. |
| Tạo mới | `backend/src/main/java/com/doan/backend/config/CorsConfig.java` | Cấu hình CORS chuẩn cho Frontend `http://localhost:5173`. |
| Sửa | `backend/src/main/java/com/doan/backend/dto/RegisterRequest.java` | Bổ sung `@Pattern` kiểm tra mật khẩu có cả chữ và số (QĐ1). |
| Sửa | `backend/src/main/java/com/doan/backend/service/AuthService.java` | Sinh UUID token lưu `PHIENDANGNHAP` khi login, thêm `dangXuat(token)` và `getCurrentUser(maTK)`. |
| Sửa | `backend/src/main/java/com/doan/backend/controller/AuthController.java` | Trả `AuthResponse`, thêm `POST /api/auth/logout` và `GET /api/auth/me`. |
| Tạo mới | `backend/src/test/java/com/doan/backend/AuthFlowTest.java` | Test đăng ký, đăng nhập nhận token, gọi `/api/auth/me` thành công, logout xong gọi lại nhận `401`. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `AuthFlowTest` kiểm tra đủ các case: mật khẩu thiếu số bị `400`, trùng SĐT bị `400`, login thành công trả token, logout xong token bị vô hiệu hóa (`401`).
- **Test API (`curl`/Postman):** `POST /api/auth/login` → copy `token` → gọi `GET /api/auth/me` với `Authorization: Bearer <token>` → gọi `POST /api/auth/logout`.
- **Chạy Demo:** Mở phpMyAdmin bảng `PHIENDANGNHAP` thấy bản ghi token xuất hiện sau khi login và biến mất ngay sau khi logout.

---

## PHẦN 3: Đăng ký, Xác thực OTP & Quên mật khẩu (`MH02`)

- **Tên chức năng:** Hoàn thiện quy trình đăng ký kèm xác thực OTP 6 số (mock `123456` ở dev, đếm ngược `TS07`=5 phút, sai tối đa `TS08`=3 lần) và luồng Quên mật khẩu trên cả Backend & Frontend.
- **Bảng CSDL / Màn hình:** `OTP`, `TAIKHOAN` — `MH02` (QĐ1).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/Otp.java` | Entity bảng `OTP` (`MaOTP`, FK `MaTK`, `MaXacThuc`, `MucDich`, `HetHanLuc`, `SoLanSai`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/OtpRepository.java` | Lấy OTP mới nhất theo `maTK` và `mucDich`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/OtpVerifyRequest.java` | DTO xác thực OTP (`sdtHoacEmail`, `maXacThuc`, `mucDich`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/ForgotPasswordRequest.java` | DTO yêu cầu gửi OTP và đặt lại mật khẩu mới. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/OtpService.java` | Tạo OTP (môi trường dev trả/log `123456`), kiểm tra hạn `TS07`, tăng `SoLanSai`, khóa OTP khi quá `TS08`. |
| Sửa | `backend/src/main/java/com/doan/backend/controller/AuthController.java` | Thêm `POST /api/auth/otp/send`, `POST /api/auth/otp/verify`, `POST /api/auth/forgot-password`. |
| Tạo mới | `frontend/src/api/axiosClient.js` | Khởi tạo `axios` trỏ `http://localhost:8080/api`, tự gắn `Authorization: Bearer <token>` và xử lý `401`. |
| Tạo mới | `frontend/src/api/authApi.js` | Các hàm gọi API `register`, `login`, `logout`, `sendOtp`, `verifyOtp`, `forgotPassword`, `getMe`. |
| Tạo mới | `frontend/src/pages/RegisterPage.jsx` | Màn hình `MH02`: chọn Khách hàng / Tài xế, nhập BM1, chuyển sang bước nhập 6 số OTP đếm ngược 5 phút. |
| Tạo mới | `frontend/src/pages/ForgotPasswordPage.jsx` | Luồng Quên mật khẩu: nhập SĐT/Email → nhận OTP → nhập mật khẩu mới. |
| Tạo mới | `backend/src/test/java/com/doan/backend/OtpServiceTest.java` | Test nhập đúng OTP, nhập sai quá 3 lần bị chặn, OTP hết hạn bị từ chối, đổi mật khẩu thành công. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `OtpServiceTest` xác minh QĐ1 (hạn 5 phút, tối đa 3 lần sai).
- **Chạy Demo:** Mở `http://localhost:5173/register` → đăng ký tài khoản Khách hàng mới → nhập OTP `123456` (thử nhập sai 1 lần thấy thông báo còn 2 lần) → thử luồng Quên mật khẩu → đăng nhập lại bằng mật khẩu mới.

---

## PHẦN 4: Phân quyền động RBAC 5 bảng & Khung giao diện Responsive (`MH01`)

- **Tên chức năng:** Hoàn thiện 5 bảng RBAC động, API trả về danh sách menu theo quyền của người dùng, cài đặt Tailwind CSS + `react-router-dom` + Lucide Icons, xây dựng trang Đăng nhập (`MH01`) và Layout Responsive (Sidebar Desktop / Bottom Tab Bar Mobile).
- **Bảng CSDL / Màn hình:** `NHOMCHUCNANG`, `CHUCNANG`, `PHANQUYEN` — `MH01`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/NhomChucNang.java` | Entity bảng `NHOMCHUCNANG` (`MaNhomCN`, `TenNhomCN`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/ChucNang.java` | Entity bảng `CHUCNANG` (`MaCN`, FK `MaNhomCN`, `TenCN`, `Url`, `HienThiMenu`, `ThuTu`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/PhanQuyenId.java` | Khóa phức hợp `(MaNhom, MaCN)` cho bảng `PHANQUYEN`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/PhanQuyen.java` | Entity bảng `PHANQUYEN` (`Xem`, `Them`, `Sua`, `Xoa`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/PhanQuyenRepository.java` | Truy vấn danh sách `ChucNang` được phép xem theo `maNhom`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/PhanQuyenService.java` | Kiểm tra quyền `hasPermission(maNhom, url, action)` và trả menu động cho Frontend. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/MenuController.java` | API `GET /api/menu/me` trả về cây menu theo vai trò đang đăng nhập. |
| Sửa | `backend/src/main/java/com/doan/backend/config/DataSeeder.java` | Seed toàn bộ `NHOMCHUCNANG`, `CHUCNANG` (`MH01`–`MH14`) và ma trận `PHANQUYEN` cho 3 nhóm. |
| Sửa | `frontend/package.json` | Cài `tailwindcss`, `@tailwindcss/vite`, `react-router-dom`, `lucide-react`. |
| Sửa | `frontend/vite.config.js` & `frontend/src/index.css` | Kích hoạt Tailwind CSS v4. |
| Tạo mới | `frontend/src/context/AuthContext.jsx` | Quản lý trạng thái đăng nhập, `user`, `menus`, hàm `login`/`logout`. |
| Tạo mới | `frontend/src/components/Layout/AppShell.jsx` | Khung Responsive: Sidebar bên trái (Desktop `md+`) và Bottom Tab Bar (Mobile), render menu động từ `/api/menu/me`. |
| Tạo mới | `frontend/src/components/ProtectedRoute.jsx` | Chặn truy cập trái phép theo trạng thái đăng nhập và `maNhom`. |
| Tạo mới | `frontend/src/pages/LoginPage.jsx` | Màn hình `MH01` đăng nhập SĐT/Email + Mật khẩu, link Đăng ký/Quên MK. |
| Sửa | `frontend/src/App.jsx` | Khai báo `BrowserRouter` và các route nền tảng theo vai trò. |
| Tạo mới | `backend/src/test/java/com/doan/backend/PhanQuyenTest.java` | Test `/api/menu/me` trả đúng menu khác nhau cho Khách hàng, Tài xế, Admin. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `PhanQuyenTest` xác nhận Khách hàng không nhận menu Admin và ngược lại.
- **Chạy Demo:** Đăng nhập lần lượt bằng 3 tài khoản demo (`Khách hàng`, `Tài xế`, `Admin`) → kiểm tra menu tự đổi tương ứng; thu nhỏ trình duyệt sang chế độ Mobile (DevTools) → Sidebar tự chuyển thành Bottom Tab Bar.

---

## PHẦN 5: Hạ tầng Upload tệp cục bộ (`/uploads/**`) & Hồ sơ cá nhân (`MH03`)

- **Tên chức năng:** Xây dựng dịch vụ upload tệp cục bộ có kiểm tra dung lượng $\le 5\text{MB}$ và định dạng (`JPG`, `PNG`, `PDF`), mở static URL `/uploads/**`; màn hình Hồ sơ cá nhân cập nhật Avatar, Họ tên, Địa chỉ và Đổi mật khẩu.
- **Bảng CSDL / Màn hình:** `TAIKHOAN` — `MH03`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/config/WebMvcConfig.java` | Cấu hình `ResourceHandler("/uploads/**")` trỏ tới thư mục `backend/uploads/`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/FileStorageService.java` | Validate dung lượng $\le 5\text{MB}$, phần mở rộng JPG/PNG/PDF, lưu file kèm UUID tránh trùng tên. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/FileController.java` | API `POST /api/files/upload` (nhận `MultipartFile` + `folder`) trả về đường dẫn `/uploads/...`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/UpdateProfileRequest.java` | DTO cập nhật `hoTen`, `diaChi`, `avatar`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/ChangePasswordRequest.java` | DTO đổi mật khẩu (`matKhauCu`, `matKhauMoi`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ProfileService.java` | Xử lý cập nhật hồ sơ và kiểm tra mật khẩu cũ bằng BCrypt trước khi đổi. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/ProfileController.java` | `GET /api/profile`, `PUT /api/profile`, `PUT /api/profile/password`. |
| Sửa | `backend/src/main/resources/application.properties` | Cấu hình `spring.servlet.multipart.max-file-size=5MB`, `max-request-size=20MB`. |
| Tạo mới | `frontend/src/api/profileApi.js` | Gọi API cập nhật hồ sơ, đổi mật khẩu và upload ảnh. |
| Tạo mới | `frontend/src/pages/ProfilePage.jsx` | Màn hình `MH03`: xem/đổi Avatar (preview ảnh), sửa Địa chỉ, form Đổi mật khẩu. |
| Tạo mới | `backend/src/test/java/com/doan/backend/FileAndProfileTest.java` | Test upload file hợp lệ (`200`), file sai định dạng `.exe` (`400`), đổi mật khẩu sai mật khẩu cũ (`400`). |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `FileAndProfileTest` bằng `MockMultipartFile`.
- **Chạy Demo:** Vào `MH03` → chọn ảnh đại diện mới → lưu → F5 tải lại trang thấy ảnh tải từ `http://localhost:8080/uploads/...` → đổi mật khẩu → đăng xuất và đăng nhập lại bằng mật khẩu mới.

---

## PHẦN 6: Hệ thống Thông báo (`THONGBAO`) & Nhật ký kiểm toán (`NHATKY`)

- **Tên chức năng:** Xây dựng dịch vụ gửi thông báo (`THONGBAO`) và ghi nhật ký hệ thống (`NHATKY`) dùng chung cho mọi nghiệp vụ sau này; hiển thị chuông thông báo trên thanh điều hướng có số chưa đọc (HTTP Polling 5s) và danh sách thông báo trong `MH03`.
- **Bảng CSDL / Màn hình:** `THONGBAO`, `NHATKY` — `MH03`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/ThongBao.java` | Entity bảng `THONGBAO` (`MaTB`, FK `MaTK`, `LoaiSuKien`, `Kenh`, `NoiDung`, `DaDoc`, `ThoiGian`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/NhatKy.java` | Entity bảng `NHATKY` (`MaNK`, FK `MaTK`, `HanhDong`, `DoiTuong`, `MaDoiTuong`, `ChiTiet`, `ThoiGian`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/ThongBaoRepository.java` | Lấy danh sách thông báo mới nhất và đếm số thông báo `daDoc = false` theo `maTK`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/NhatKyRepository.java` | Lưu và truy vấn lịch sử thao tác theo đối tượng/thời gian (cho Admin xem ở Phần 20). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ThongBaoService.java` | Hàm `guiThongBao(maTK, loaiSuKien, noiDung)` và `danhDauDaDoc(maTB, maTK)`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/NhatKyService.java` | Hàm `ghiNhatKy(maTK, hanhDong, doiTuong, maDoiTuong, chiTiet)`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/ThongBaoController.java` | `GET /api/thong-bao`, `GET /api/thong-bao/unread-count`, `PATCH /api/thong-bao/{id}/read`, `PATCH /api/thong-bao/read-all`. |
| Tạo mới | `frontend/src/api/thongBaoApi.js` | Gọi API lấy thông báo, đếm chưa đọc và đánh dấu đã đọc. |
| Tạo mới | `frontend/src/components/NotificationBell.jsx` | Icon chuông trên Header, tự động polling 5 giây cập nhật badge số chưa đọc, dropdown xem nhanh. |
| Sửa | `frontend/src/components/Layout/AppShell.jsx` | Gắn `NotificationBell` vào thanh Header. |
| Tạo mới | `backend/src/test/java/com/doan/backend/ThongBaoNhatKyTest.java` | Test tạo thông báo, đếm unread, đánh dấu đã đọc và ghi nhật ký. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `ThongBaoNhatKyTest` xác nhận đếm đúng số chưa đọc trước và sau khi đánh dấu đã đọc.
- **Chạy Demo:** Chèn 1 bản ghi mẫu vào `THONGBAO` (hoặc kích hoạt sự kiện đổi mật khẩu) → không cần F5, sau tối đa 5 giây badge đỏ trên chuông tự nhảy lên `1` → bấm vào thông báo → badge về `0`.

---

## PHẦN 7: Hồ sơ Tài xế, Quản lý nhiều Phương tiện & Giấy tờ (`MH04`)

- **Tên chức năng:** Tài xế khai báo thông tin cá nhân (CCCD 12 số, GPLX, ngày sinh $\ge 18$ tuổi theo `TS10`), thêm nhiều phương tiện (Xe máy không bắt buộc đăng kiểm, Xe tải bắt buộc đăng kiểm), tải lên giấy tờ minh chứng và xem trạng thái duyệt.
- **Bảng CSDL / Màn hình:** `TAIXE`, `XE`, `GIAYTO` — `MH04` (QĐ2).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/TaiXe.java` | Entity bảng `TAIXE` (`MaTX` [PK=FK `TAIKHOAN`], `NgaySinh`, `CCCD`, `SoGPLX`, FK `MaHang`, `NgayHetHanGPLX`, `TrangThaiDuyet`, `NguoiDuyet`, `NgayDuyet`, `LyDoTuChoi`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/Xe.java` | Entity bảng `XE` (`BienSo` [PK], FK `MaTX`, FK `MaLoaiXe`, `TaiTrongKg`, `KichThuoc`, `HanDangKiem` nullable, `HanBaoHiem`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/GiayTo.java` | Entity bảng `GIAYTO` (`MaGT`, FK `MaTX`, FK `BienSo` nullable, `LoaiGT`, `DuongDan`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/TaiXeRepository.java` | Kiểm tra trùng `cccd`, `soGPLX`, tìm theo `trangThaiDuyet`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/XeRepository.java` | Lấy danh sách xe theo `maTX`, kiểm tra biển số tồn tại. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/GiayToRepository.java` | Lấy giấy tờ theo `maTX` và `bienSo`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/TaiXeProfileRequest.java` | DTO khai báo/cập nhật hồ sơ tài xế. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/XeRequest.java` | DTO thêm/sửa phương tiện (`bienSo`, `maLoaiXe`, `taiTrongKg`, `kichThuoc`, `hanDangKiem`, `hanBaoHiem`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/TaiXeService.java` | Validate QĐ2: đủ `TS10` (18 tuổi), CCCD 12 số không trùng, GPLX còn hạn, hạng GPLX đáp ứng `LOAIXE.MaHangYeuCau`, xe tải bắt buộc `hanDangKiem > today`, xe máy cho phép `null`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/TaiXeController.java` | `GET/POST/PUT /api/tai-xe/ho-so`, `GET/POST/DELETE /api/tai-xe/xe`, `POST /api/tai-xe/giay-to`. |
| Sửa | `backend/src/main/java/com/doan/backend/config/DataSeeder.java` | Seed sẵn cho Tài xế demo: hồ sơ `Đã duyệt`, 1 Xe máy (`59X1-12345`, 30kg) và 1 Xe tải nhỏ (`51C-67890`, 1500kg). |
| Tạo mới | `frontend/src/api/taiXeApi.js` | Gọi API hồ sơ tài xế, quản lý xe và upload giấy tờ. |
| Tạo mới | `frontend/src/pages/driver/DriverProfilePage.jsx` | Màn hình `MH04`: form CCCD/GPLX, danh sách xe (thêm/xóa xe máy & xe tải), upload ảnh giấy tờ, badge trạng thái duyệt. |
| Tạo mới | `backend/src/test/java/com/doan/backend/TaiXeServiceTest.java` | Test đủ QĐ2: tài xế <18 tuổi bị chặn, bằng A1 thêm xe tải bị chặn, xe tải thiếu đăng kiểm bị chặn, xe máy không cần đăng kiểm hợp lệ. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `TaiXeServiceTest` xác minh tất cả ràng buộc QĐ2.
- **Chạy Demo:** Đăng nhập tài khoản Tài xế mới đăng ký → vào `MH04` → nhập CCCD 12 số, chọn bằng `B2`, thêm 1 xe máy + 1 xe tải, tải ảnh CCCD/GPLX → thấy trạng thái `Chờ duyệt`.

---

## PHẦN 8: Admin Duyệt / Từ chối Hồ sơ Tài xế (`MH06` - phần Tài xế)

- **Tên chức năng:** Admin xem danh sách hồ sơ tài xế đang chờ duyệt, mở xem chi tiết ảnh CCCD/GPLX/đăng ký xe, thực hiện Duyệt hoặc Từ chối (bắt buộc nhập lý do), tự động ghi `NHATKY` và gửi `THONGBAO` cho tài xế.
- **Bảng CSDL / Màn hình:** `TAIXE`, `XE`, `GIAYTO`, `NHATKY`, `THONGBAO` — `MH06`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/DuyetRequest.java` | DTO dùng chung cho duyệt/từ chối (`ketQua`: `Đã duyệt`/`Từ chối`, `lyDoTuChoi`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/AdminTaiXeService.java` | Liệt kê hồ sơ theo trạng thái, duyệt/từ chối (bắt buộc lý do khi từ chối), tự tạo ví `VI` (hoặc chuẩn bị ở Phần 17), ghi `NHATKY` & gửi `THONGBAO`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/AdminTaiXeController.java` | `GET /api/admin/tai-xe`, `GET /api/admin/tai-xe/{maTX}`, `PATCH /api/admin/tai-xe/{maTX}/duyet`. |
| Tạo mới | `frontend/src/api/adminApi.js` | Tập hợp các hàm gọi API phân hệ Admin. |
| Tạo mới | `frontend/src/pages/admin/AdminModerationPage.jsx` | Màn hình `MH06` (Tab 1: Duyệt hồ sơ tài xế — modal xem ảnh giấy tờ phóng to, nút Duyệt / Từ chối nhập lý do). |
| Tạo mới | `backend/src/test/java/com/doan/backend/AdminTaiXeTest.java` | Test duyệt thành công, từ chối thiếu lý do bị `400`, xác nhận sinh bản ghi `NHATKY` và `THONGBAO`. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `AdminTaiXeTest` kiểm tra cả 2 nhánh Duyệt & Từ chối + log `NHATKY`.
- **Chạy Demo:** Đăng nhập `Admin` → vào `MH06` → mở hồ sơ tài xế vừa tạo ở Phần 7 → xem ảnh giấy tờ → bấm **Duyệt** → chuyển sang tab Tài xế thấy chuông thông báo báo "Hồ sơ đã được duyệt" và trạng thái đổi sang `Đã duyệt`.

---

## PHẦN 9: Tạo & Quản lý Bài đăng vận chuyển kèm Bản đồ Leaflet (`MH05`)

- **Tên chức năng:** Khách hàng tạo bài đăng vận chuyển (chọn điểm lấy/điểm giao trên bản đồ Leaflet + OpenStreetMap, chọn loại hàng/loại xe, nhập khối lượng kg, tùy chọn Giao nhanh + phí dịch vụ thêm, upload ảnh hàng hóa), xem danh sách theo tab trạng thái, sửa hoặc hủy bài khi chưa chọn tài xế.
- **Bảng CSDL / Màn hình:** `BAIDANG`, `ANH_BAIDANG` — `MH05` (QĐ3).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/BaiDang.java` | Entity bảng `BAIDANG` đầy đủ cột (`MaBD`, FK `MaKH`, `MaLoaiHang`, `MaLoaiXe`, `TieuDe`, `DiemLay`, `DiemGiao`, `ToaDoLay`, `ToaDoGiao`, `KhoiLuongKg`, `KichThuoc`, `ThoiGianLay`, `GiaMongMuon`, `GiaoNhanh`, `PhiDichVuThem`, `NguoiNhan`, `SDTNguoiNhan`, `GhiChu`, `TrangThai`, `NguoiDuyet`, `LyDoTuChoi`, `NgayDang`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/AnhBaiDang.java` | Entity bảng `ANH_BAIDANG` (`MaAnh`, FK `MaBD`, `DuongDan`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/BaiDangRepository.java` | Truy vấn bài đăng theo `maKH`, theo `trangThai`, sắp xếp mới nhất. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/AnhBaiDangRepository.java` | Lưu và lấy danh sách ảnh theo `maBD`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/BaiDangRequest.java` | DTO tạo/sửa bài đăng kèm validation. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/BaiDangService.java` | Validate QĐ3 (`DiemLay != DiemGiao`, `KhoiLuongKg > 0`, `ThoiGianLay > NOW()`, chặn tuyệt đối `LOAIHANG.LaHangCam = 1`); chỉ cho sửa/hủy khi trạng thái là `Chờ duyệt` hoặc `Đã duyệt`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/BaiDangController.java` | `POST /api/bai-dang`, `GET /api/bai-dang/cua-toi`, `GET /api/bai-dang/{id}`, `PUT /api/bai-dang/{id}`, `PATCH /api/bai-dang/{id}/huy`. |
| Sửa | `frontend/package.json` | Cài `leaflet`, `react-leaflet`. |
| Tạo mới | `frontend/src/components/Map/RoutePickerMap.jsx` | Component bản đồ Leaflet cho phép click chọn tọa độ Điểm lấy & Điểm giao và vẽ đường nối. |
| Tạo mới | `frontend/src/api/baiDangApi.js` | Gọi API CRUD bài đăng của khách hàng. |
| Tạo mới | `frontend/src/pages/customer/CustomerPostsPage.jsx` | Màn hình `MH05`: form đăng bài song song bản đồ (Desktop) / xếp dọc (Mobile), tab lọc trạng thái, nút Sửa/Hủy. |
| Tạo mới | `backend/src/test/java/com/doan/backend/BaiDangServiceTest.java` | Test chặn hàng cấm (`LaHangCam=1`), điểm lấy trùng điểm giao, khối lượng $\le 0$, sửa bài đã chọn tài xế bị chặn. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `BaiDangServiceTest` xác minh đủ QĐ3 và state machine bài đăng.
- **Chạy Demo:** Đăng nhập `Khách hàng` → vào `MH05` → thử chọn loại hàng "Hàng cấm" thấy bị chặn ngay → đổi sang "Đồ nội thất", click 2 điểm trên bản đồ Leaflet, nhập 25kg (Xe máy + bật Giao nhanh), upload 1 ảnh → tạo thành công ở trạng thái `Chờ duyệt`.

---

## PHẦN 10: Admin Kiểm duyệt Bài đăng vận chuyển (`MH06` - phần Bài đăng)

- **Tên chức năng:** Admin kiểm duyệt danh sách bài đăng `Chờ duyệt`, xem ảnh hàng & tuyến đường, duyệt sang `Đã duyệt` (hiển thị lên bản tin tài xế) hoặc `Từ chối` kèm lý do bắt buộc, tự động ghi `NHATKY` và gửi `THONGBAO` cho chủ hàng.
- **Bảng CSDL / Màn hình:** `BAIDANG`, `NHATKY`, `THONGBAO` — `MH06`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/AdminBaiDangService.java` | Lấy hàng đợi bài `Chờ duyệt`, xử lý chuyển `Chờ duyệt` → `Đã duyệt` hoặc `Từ chối` (bắt buộc `lyDoTuChoi`), ghi `NHATKY` và gửi `THONGBAO`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/AdminBaiDangController.java` | `GET /api/admin/bai-dang`, `PATCH /api/admin/bai-dang/{maBD}/duyet`. |
| Sửa | `frontend/src/api/adminApi.js` | Bổ sung hàm `getPendingPosts`, `reviewPost`. |
| Sửa | `frontend/src/pages/admin/AdminModerationPage.jsx` | Hoàn thiện Tab 2 của `MH06`: danh sách bài đăng chờ duyệt, xem ảnh & chi tiết hàng hóa, nút Duyệt / Từ chối. |
| Tạo mới | `backend/src/test/java/com/doan/backend/AdminBaiDangTest.java` | Test duyệt bài chuyển đúng `Đã duyệt`, từ chối thiếu lý do báo `400`, duyệt lại bài đã hủy bị chặn. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `AdminBaiDangTest`.
- **Chạy Demo:** Đăng nhập `Admin` → vào `MH06` Tab Bài đăng → duyệt bài đăng tạo ở Phần 9 → chuyển sang tài khoản `Khách hàng` thấy thông báo bài đã được duyệt và tab trạng thái chuyển sang `Đã duyệt`.

---

## PHẦN 11: Bản tin Đơn hàng & Lọc đơn theo tải trọng cho Tài xế (`MH07`)

- **Tên chức năng:** Tài xế đã được Admin duyệt (`TrangThaiDuyet = 'Đã duyệt'`) xem danh sách bài đăng `Đã duyệt` phù hợp với tải trọng xe sở hữu (`KhoiLuongKg <= TaiTrongKg` của ít nhất 1 xe tài xế), hỗ trợ bộ lọc khu vực, loại xe, đơn Giao nhanh và khoảng thời gian.
- **Bảng CSDL / Màn hình:** `BAIDANG`, `TAIXE`, `XE` — `MH07` (QĐ2, QĐ4).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/BanTinFilterRequest.java` | DTO tham số lọc (`khuVuc`, `maLoaiXe`, `giaoNhanh`, `tuNgay`, `denNgay`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/BanTinService.java` | Kiểm tra `TAIXE.TrangThaiDuyet == 'Đã duyệt'`, tính `maxTaiTrongKg` từ danh sách `XE` của tài xế, truy vấn bài `Đã duyệt` có `KhoiLuongKg <= maxTaiTrongKg` kèm bộ lọc. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/BanTinController.java` | `GET /api/ban-tin` (trả danh sách đơn phù hợp kèm gợi ý xe đủ tải trọng của tài xế). |
| Tạo mới | `frontend/src/api/banTinApi.js` | Gọi API lấy bản tin đơn hàng kèm query params lọc. |
| Tạo mới | `frontend/src/pages/driver/DriverFeedPage.jsx` | Màn hình `MH07`: thanh bộ lọc, hiển thị dạng thẻ (Card), tự quy đổi kg sang Tấn khi $\ge 1000\text{kg}$, badge "Giao nhanh", thông báo khóa nếu tài xế chưa được duyệt. |
| Tạo mới | `backend/src/test/java/com/doan/backend/BanTinServiceTest.java` | Test tài xế `Chờ duyệt` bị trả `403`, tài xế chỉ có xe máy 30kg không thấy đơn 500kg, tài xế có xe tải 1500kg thấy cả hai. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `BanTinServiceTest` xác minh lọc chính xác theo tải trọng và trạng thái duyệt tài xế.
- **Chạy Demo:** Tạo 2 bài đã duyệt (đơn A: 20kg, đơn B: 800kg) → đăng nhập tài xế chỉ có xe máy 30kg vào `MH07` chỉ thấy đơn A → đăng nhập tài xế demo (có cả xe máy & xe tải 1500kg) thấy cả đơn A và đơn B.

---

## PHẦN 12: Báo giá cạnh tranh, Nhận đơn nhanh & Chọn tài xế (`MH08`)

- **Tên chức năng:** Cơ chế khớp đơn Hybrid: (1) Đấu giá cạnh tranh — tài xế chọn xe đủ tải gửi báo giá (`BAOGIA`, hiệu lực `TS09`=24h); (2) Nhận đơn nhanh — tài xế bấm "Nhận đơn ngay" tự sinh 1 `BAOGIA` khớp `GiaMongMuon`; Khách hàng so sánh danh sách báo giá kèm điểm đánh giá tài xế và bấm "Chọn tài xế" (tự sinh bản ghi `CHUYEN` bước 1).
- **Bảng CSDL / Màn hình:** `BAOGIA`, `BAIDANG`, `CHUYEN`, `LICHSU_TRANGTHAI` — `MH08` (QĐ4).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/BaoGia.java` | Entity bảng `BAOGIA` (`MaBG`, FK `MaBD`, FK `MaTX`, FK `BienSo`, `GiaBao`, `TGLayDuKien`, `TGGiaoDuKien`, `HieuLucDen`, `GhiChu`, `TrangThai`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/Chuyen.java` | Entity bảng `CHUYEN` (`MaChuyen`, FK unique `MaBG`, FK `MaTT`, `ThoiGianBatDau`, `TGGiaoThucTe`, `TinhTrangHang`, `MoTaSuCo`, `KhachDaNhan`, `TGXacNhanNhan`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/LichSuTrangThai.java` | Entity bảng `LICHSU_TRANGTHAI` (`MaLS`, FK `MaChuyen`, FK `MaTT`, `ThoiGian`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/BaoGiaRepository.java` | Kiểm tra tồn tại báo giá `Còn hiệu lực` của `(maBD, maTX)`, lấy danh sách báo giá theo `maBD` hoặc `maTX`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/ChuyenRepository.java` | Truy vấn chuyến theo `maBG`, `maKH`, `maTX`, `maTT`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/LichSuTrangThaiRepository.java` | Lưu và lấy lịch sử mốc thời gian chuyển trạng thái của chuyến. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/BaoGiaRequest.java` | DTO gửi báo giá (`maBD`, `bienSo`, `giaBao`, `tgLayDuKien`, `tgGiaoDuKien`, `ghiChu`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/BaoGiaService.java` | Validate QĐ4 (1 báo giá `Còn hiệu lực`/tài xế/bài, `TaiTrongKg >= KhoiLuongKg`, `TGGiaoDuKien > TGLayDuKien`), xử lý `nhanDonNhanh`, `rutLaiBaoGia`, và `chonTaiXe` (`@Transactional`: đổi `BAOGIA` → `Được chọn`, các báo giá khác → `Hết hạn`, `BAIDANG` → `Đã chọn tài xế`, sinh `CHUYEN` bước 1 + `LICHSU_TRANGTHAI` + gửi `THONGBAO`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/BaoGiaController.java` | `POST /api/bao-gia`, `POST /api/bao-gia/nhan-nhanh`, `PATCH /api/bao-gia/{id}/rut-lai`, `GET /api/bai-dang/{maBD}/bao-gia`, `POST /api/bao-gia/{id}/chon`. |
| Tạo mới | `frontend/src/api/baoGiaApi.js` | Gọi API báo giá, nhận đơn nhanh, rút lại và chọn tài xế. |
| Tạo mới | `frontend/src/pages/shared/QuoteComparePage.jsx` | Màn hình `MH08`: modal gửi báo giá/nhận nhanh cho Tài xế; bảng so sánh báo giá kèm số sao tài xế và nút "Chọn tài xế" cho Khách hàng. |
| Tạo mới | `backend/src/test/java/com/doan/backend/BaoGiaServiceTest.java` | Test gửi trùng báo giá bị chặn, chọn xe thiếu tải bị chặn, chọn tài xế sinh đúng `CHUYEN` bước 1 và đóng các báo giá còn lại. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `BaoGiaServiceTest` kiểm tra trọn vẹn QĐ4 và transaction chọn tài xế.
- **Chạy Demo:** Tài xế gửi báo giá trên đơn A (thử gửi lần 2 bị chặn) → Khách hàng vào `MH08` xem bảng báo giá → bấm **Chọn tài xế** → kiểm tra bài đăng chuyển `Đã chọn tài xế` và sinh chuyến bước 1.

---

## PHẦN 13: Chat thương lượng 1-1 theo Báo giá (`MH09`)

- **Tên chức năng:** Khung chat thương lượng 1-1 gắn theo `(MaBD, MaBG, MaNguoiNhan)` để tách biệt hoàn toàn hội thoại giữa Chủ hàng và từng Tài xế trên cùng một bài đăng; tự động đồng bộ tin nhắn mới bằng HTTP Polling 3 giây.
- **Bảng CSDL / Màn hình:** `TINNHAN` — `MH09`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/TinNhan.java` | Entity bảng `TINNHAN` (`MaTN`, FK `MaBD`, FK `MaBG` nullable, FK `MaNguoiGui`, FK `MaNguoiNhan`, `NoiDung`, `ThoiGian`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/TinNhanRepository.java` | Lấy lịch sử tin nhắn giữa 2 người theo `(maBD, maBG)` sắp xếp theo `thoiGian` tăng dần. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/TinNhanRequest.java` | DTO gửi tin nhắn (`maBD`, `maBG`, `maNguoiNhan`, `noiDung`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/TinNhanService.java` | Kiểm tra người gửi/nhận phải là Chủ hàng hoặc Tài xế thuộc bài đăng/báo giá đó, lưu tin nhắn và gửi `THONGBAO`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/TinNhanController.java` | `GET /api/tin-nhan?maBD=&maBG=&doiTacId=`, `POST /api/tin-nhan`. |
| Tạo mới | `frontend/src/api/tinNhanApi.js` | Gọi API lấy và gửi tin nhắn. |
| Tạo mới | `frontend/src/pages/shared/ChatPage.jsx` | Màn hình `MH09`: danh sách hội thoại bên trái, khung chat 1-1 bên phải, HTTP Polling 3 giây tự cuộn xuống tin mới nhất. |
| Tạo mới | `backend/src/test/java/com/doan/backend/TinNhanServiceTest.java` | Test gửi & đọc tin nhắn 1-1, kiểm tra tài xế B không đọc được tin nhắn giữa Khách và Tài xế A trên cùng bài đăng. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `TinNhanServiceTest` xác minh cách ly dữ liệu chat giữa nhiều tài xế.
- **Chạy Demo:** Mở 2 cửa sổ trình duyệt (1 Khách hàng, 1 Tài xế) cùng vào `MH09` của 1 báo giá → gửi tin qua lại → tin nhắn hiện sau tối đa 3 giây mà không cần tải lại trang.

---

## PHẦN 14: Thanh toán giữ tiền trung gian Escrow (`MH11`)

- **Tên chức năng:** Sau khi chốt tài xế (`CHUYEN` bước 1), Khách hàng xem bảng tóm tắt `TongTien = BAOGIA.GiaBao + BAIDANG.PhiDichVuThem`, chọn phương thức thanh toán (Mock VNPay / MoMo / QR), thực hiện thanh toán giả lập chuyển `GIAODICH.TrangThai` sang `Đang giữ trung gian` để mở khóa nút "Bắt đầu chuyến" cho tài xế.
- **Bảng CSDL / Màn hình:** `GIAODICH`, `CHUYEN`, `THONGBAO` — `MH11`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/GiaoDich.java` | Entity bảng `GIAODICH` (`MaGD`, FK `MaChuyen`, `MaGDCong`, `SoTien`, `PhuongThuc`, `TrangThai`, `ThoiGian`, `HoaHong`, `TienGiaiNgan`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/GiaoDichRepository.java` | Tìm giao dịch theo `maChuyen`, `maGDCong`, lọc theo trạng thái và thời gian. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/ThanhToanRequest.java` | DTO thanh toán (`maChuyen`, `phuongThuc`: `VNPay`/`MoMo`/`QR`, `moPhongThatBai` boolean để test case thất bại). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ThanhToanService.java` | Tính `TongTien = GiaBao + PhiDichVuThem`, sinh mã giao dịch cổng `MaGDCong`, xử lý thành công (`Đang giữ trung gian`) hoặc thất bại (`Thất bại`), chặn thanh toán trùng, gửi `THONGBAO` cho tài xế. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/ThanhToanController.java` | `GET /api/thanh-toan/chuyen/{maChuyen}`, `POST /api/thanh-toan/escrow`, `GET /api/thanh-toan/lich-su`. |
| Tạo mới | `frontend/src/api/thanhToanApi.js` | Gọi API xem tóm tắt cước, thanh toán Escrow và lịch sử giao dịch. |
| Tạo mới | `frontend/src/pages/customer/EscrowPaymentPage.jsx` | Màn hình `MH11`: hiển thị giá báo + phí giao nhanh = tổng tiền, chọn VNPay/MoMo/QR, màn hình mô phỏng xác nhận thanh toán thành công/thất bại. |
| Tạo mới | `backend/src/test/java/com/doan/backend/ThanhToanServiceTest.java` | Test tính đúng `TongTien`, lưu `Đang giữ trung gian`, chặn thanh toán 2 lần cho 1 chuyến, test case giả lập thất bại. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `ThanhToanServiceTest`.
- **Chạy Demo:** Từ chuyến bước 1 tạo ở Phần 12 → Khách hàng vào `MH11` → chọn `VNPay` → bấm **Thanh toán giữ tiền trung gian** → thấy trạng thái đổi sang `Đang giữ trung gian` và Tài xế nhận thông báo "Khách đã thanh toán, có thể bắt đầu chuyến".

---

## PHẦN 15: Thực hiện Chuyến hàng tuần tự 5 bước, Ảnh giao hàng & Tự động xác nhận (`MH10`)

- **Tên chức năng:** Máy trạng thái chuyến hàng bắt buộc đi tuần tự (`ThuTu_moi = ThuTu_hien_tai + 1`), ghi `LICHSU_TRANGTHAI` ở mọi bước: Bước 1 (`Đã chọn tài xế`, khóa nút Bắt đầu nếu chưa thanh toán Escrow) → Bước 2 (`Đang đến lấy hàng`) → Bước 3 (`Đang vận chuyển`) → Bước 4 (`Đã giao`, bắt buộc chụp/upload `ANH_GIAO`, chọn `TinhTrangHang`, nhập `MoTaSuCo` nếu hư hỏng/thiếu) → Bước 5 (`Hoàn thành` khi khách xác nhận hoặc Scheduled Job tự động xác nhận sau `TS03`=24h).
- **Bảng CSDL / Màn hình:** `CHUYEN`, `LICHSU_TRANGTHAI`, `ANH_GIAO` — `MH10` (QĐ5).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/AnhGiao.java` | Entity bảng `ANH_GIAO` (`MaAnh`, FK `MaChuyen`, `DuongDan`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/AnhGiaoRepository.java` | Lưu và lấy ảnh minh chứng giao hàng theo `maChuyen`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/CapNhatTrangThaiChuyenRequest.java` | DTO cập nhật trạng thái (kèm `tinhTrangHang`, `moTaSuCo`, `danhSachAnh` cho bước 4). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ChuyenService.java` | Kiểm tra Escrow đã `Đang giữ trung gian` trước bước 2; ép tuần tự `ThuTu + 1` (chặn nhảy cóc); lưu `ANH_GIAO` bước 4; xử lý `khachXacNhanNhanHang` lên bước 5 (sẽ gọi giải ngân ở Phần 17). |
| Tạo mới | `backend/src/main/java/com/doan/backend/scheduler/AutoConfirmTripScheduler.java` | `@Scheduled` định kỳ kiểm tra các chuyến ở bước 4 quá `TS03` (24 giờ) và không có khiếu nại đang mở → tự động chuyển bước 5. |
| Sửa | `backend/src/main/java/com/doan/backend/BackendApplication.java` | Thêm `@EnableScheduling`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/ChuyenController.java` | `GET /api/chuyen/cua-toi`, `GET /api/chuyen/{id}`, `PATCH /api/chuyen/{id}/buoc-tiep-theo`, `POST /api/chuyen/{id}/xac-nhan-nhan`. |
| Tạo mới | `frontend/src/api/chuyenApi.js` | Gọi API chi tiết chuyến, chuyển bước và xác nhận nhận hàng. |
| Tạo mới | `frontend/src/pages/shared/TripTrackingPage.jsx` | Màn hình `MH10` (phần tiến trình): thanh stepper 5 bước + mốc thời gian `LICHSU_TRANGTHAI`, form upload ảnh giao hàng & tình trạng hàng (Tài xế), nút "Xác nhận đã nhận hàng" (Khách). |
| Tạo mới | `backend/src/test/java/com/doan/backend/ChuyenServiceTest.java` | Test chặn bắt đầu khi chưa thanh toán Escrow, chặn nhảy cóc từ bước 1 sang bước 3, bước 4 thiếu ảnh bị `400`, đi đủ 1→2→3→4→5 thành công. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `ChuyenServiceTest` kiểm tra toàn bộ máy trạng thái 5 bước.
- **Chạy Demo:** Tài xế bấm lần lượt **Bắt đầu chuyến** (2) → **Đã lấy hàng** (3) → **Đã giao** kèm tải ảnh giao hàng (4) → Khách hàng xem ảnh giao hàng và bấm **Xác nhận đã nhận hàng** (5) → xem bảng `LICHSU_TRANGTHAI` ghi đủ 5 mốc thời gian.

---

## PHẦN 16: Theo dõi GPS thời gian thực trên Bản đồ Leaflet (`MH10` - Bản đồ)

- **Tên chức năng:** Tài xế gửi tọa độ GPS thực từ trình duyệt (`navigator.geolocation`) hoặc dùng nút **Mô phỏng di chuyển GPS** (cho demo mượt mà) khi chuyến ở bước 2–3; Khách hàng theo dõi vị trí tài xế di chuyển trực tiếp trên bản đồ Leaflet qua HTTP Polling 3 giây.
- **Bảng CSDL / Màn hình:** `VITRI`, `CHUYEN` — `MH10`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/ViTri.java` | Entity bảng `VITRI` (`MaVT`, FK `MaChuyen`, `KinhDo`, `ViDo`, `ThoiGian`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/ViTriRepository.java` | Lấy vị trí mới nhất và toàn bộ lộ trình `VITRI` của một `maChuyen`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/ViTriRequest.java` | DTO tọa độ (`kinhDo`, `viDo`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ViTriService.java` | Chỉ cho phép tài xế của chuyến ghi tọa độ khi chuyến đang ở bước 2 hoặc 3; trả về điểm mới nhất + polyline lộ trình. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/ViTriController.java` | `POST /api/chuyen/{maChuyen}/vi-tri`, `GET /api/chuyen/{maChuyen}/vi-tri`. |
| Tạo mới | `frontend/src/components/Map/LiveTrackingMap.jsx` | Component Leaflet hiển thị điểm lấy, điểm giao, đường đi thực tế và marker xe tài xế tự động cập nhật mỗi 3 giây. |
| Sửa | `frontend/src/pages/shared/TripTrackingPage.jsx` | Nhúng `LiveTrackingMap` vào `MH10`, thêm nút "Phát GPS" và "Mô phỏng di chuyển" ở giao diện Tài xế. |
| Tạo mới | `backend/src/test/java/com/doan/backend/ViTriServiceTest.java` | Test ghi tọa độ ở bước 2 thành công, ghi khi chuyến đã hoàn thành bị chặn (`400`), lấy đúng tọa độ mới nhất. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `ViTriServiceTest`.
- **Chạy Demo:** Mở 2 tab (Tài xế & Khách hàng) cùng xem `MH10` của 1 chuyến đang ở bước 3 → Tài xế bấm **Mô phỏng di chuyển GPS** → bên tab Khách hàng thấy biểu tượng xe tự động trượt dần từ Điểm lấy tới Điểm giao trên bản đồ Leaflet.

---

## PHẦN 17: Ví Tài xế, Tự động Giải ngân Hoa hồng & Rút tiền (`MH12`)

- **Tên chức năng:** Khi chuyến đạt bước 5 (`Hoàn thành`) và không có khiếu nại, hệ thống tự động tính `HoaHong = TongTien * TS01 / 100` (10%), lưu cứng `HoaHong` & `TienGiaiNgan` vào `GIAODICH`, cộng tiền vào `VI.SoDu` của tài xế và ghi sao kê `GIAODICH_VI`; Tài xế xem số dư, sao kê, biểu đồ thu nhập và gửi lệnh rút tiền (`RUTTIEN`) theo QĐ9; Admin duyệt lệnh rút tiền.
- **Bảng CSDL / Màn hình:** `VI`, `GIAODICH_VI`, `RUTTIEN`, `GIAODICH`, `NGANHANG`, `LOAIGDVI` — `MH12` (QĐ8, QĐ9).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/Vi.java` | Entity bảng `VI` (`MaTK` [PK=FK `TAIKHOAN`], `SoDu` $\ge 0$). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/GiaoDichVi.java` | Entity bảng `GIAODICH_VI` (`MaGDV`, FK `MaTK`, FK `MaChuyen` nullable, FK `MaLoaiGD`, `SoTien`, `SoDuSau`, `NoiDung`, `ThoiGian`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/RutTien.java` | Entity bảng `RUTTIEN` (`MaRT`, FK `MaTK`, FK `MaNH`, `SoTaiKhoan`, `TenChuTK`, `SoTien`, `TrangThai`, `ThoiGianYC`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/*Repository.java` (3 file) | `ViRepository`, `GiaoDichViRepository`, `RutTienRepository`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/RutTienRequest.java` | DTO tạo lệnh rút tiền (`maNH`, `soTaiKhoan`, `tenChuTK`, `soTien`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ViService.java` | `@Transactional` cho `giaiNganChoTaiXe(maChuyen)` (đọc `TS01`, lưu cứng `HoaHong`, `TienGiaiNgan`, cập nhật `VI` & `GIAODICH_VI`); `taoLenhRutTien` kiểm tra QĐ9 (`SoTien >= TS06`=100.000đ, `SoTien <= VI.SoDu`, `TenChuTK` khớp tên tài xế); `adminXuLyRutTien` (`Hoàn tất`/`Từ chối` hoàn lại số dư nếu từ chối). |
| Sửa | `backend/src/main/java/com/doan/backend/service/ChuyenService.java` | Tự động gọi `viService.giaiNganChoTaiXe(maChuyen)` ngay khi chuyến đạt bước 5 và không có khiếu nại. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/ViController.java` | `GET /api/vi`, `GET /api/vi/sao-ke`, `GET /api/vi/rut-tien`, `POST /api/vi/rut-tien`, `PATCH /api/admin/rut-tien/{maRT}`. |
| Tạo mới | `frontend/src/api/viApi.js` | Gọi API ví, sao kê và rút tiền. |
| Tạo mới | `frontend/src/pages/driver/DriverWalletPage.jsx` | Màn hình `MH12`: thẻ số dư khả dụng, biểu đồ thu nhập, bảng sao kê `GIAODICH_VI`, form tạo lệnh rút tiền & lịch sử rút. |
| Tạo mới | `backend/src/test/java/com/doan/backend/ViServiceTest.java` | Test giải ngân cước 500.000đ trừ hoa hồng 10% = 50.000đ, ví tăng 450.000đ; rút <100.000đ bị chặn; rút quá số dư bị chặn; `TenChuTK` không khớp bị chặn. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `ViServiceTest` kiểm tra chính xác đến từng đồng số dư và QĐ8, QĐ9.
- **Chạy Demo:** Hoàn thành 1 chuyến cước 500.000đ → Tài xế mở `MH12` thấy số dư `+450.000đ` và 1 dòng sao kê `Giải ngân` → thử rút 50.000đ bị báo lỗi tối thiểu 100.000đ → rút 200.000đ thành công, số dư còn 250.000đ.

---

## PHẦN 18: Hủy chuyến, Tính phí hủy & Tự động khóa Tài xế vi phạm (QĐ6)

- **Tên chức năng:** Xử lý hủy chuyến theo đủ 3 kịch bản QĐ6: (1) Khách hủy ở bước 1 → `PhiHuy = 0`, hoàn 100% tiền; (2) Khách hủy ở bước 2–3 → `PhiHuy = TongTien * TS02 / 100` (20%) chuyển vào ví tài xế (`Phí hủy nhận được`), hoàn 80% cho khách; (3) Tài xế hủy → hoàn 100% cho khách, nếu tổng số lần tài xế hủy trong `TS12` (30 ngày) $\ge$ `TS11` (3 lần) → tự động đổi `TAIKHOAN.TrangThai = 'Bị khóa'`, thu hồi phiên `PHIENDANGNHAP` và ghi `NHATKY`.
- **Bảng CSDL / Màn hình:** `HUYCHUYEN`, `CHUYEN`, `GIAODICH`, `VI`, `GIAODICH_VI`, `TAIKHOAN`, `NHATKY` — tích hợp vào `MH10`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/HuyChuyen.java` | Entity bảng `HUYCHUYEN` (`MaChuyen` [PK=FK], FK `NguoiHuy`, `LyDo`, `ThoiGianHuy`, `PhiHuy`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/HuyChuyenRepository.java` | Đếm số lần hủy của `nguoiHuy` trong khoảng `N` ngày gần nhất. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/HuyChuyenRequest.java` | DTO hủy chuyến (`lyDo` bắt buộc). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/HuyChuyenService.java` | `@Transactional` xử lý trọn vẹn 3 nhánh QĐ6, chặn hủy khi đã bước 4–5, tự động khóa tài khoản tài xế khi đạt ngưỡng `TS11`/`TS12` + xóa `PHIENDANGNHAP` + ghi `NHATKY`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/HuyChuyenController.java` | `POST /api/chuyen/{maChuyen}/huy`. |
| Sửa | `frontend/src/pages/shared/TripTrackingPage.jsx` | Bổ sung nút & modal "Hủy chuyến" kèm cảnh báo mức phí hủy (0% hoặc 20%) trước khi xác nhận. |
| Tạo mới | `backend/src/test/java/com/doan/backend/HuyChuyenServiceTest.java` | Test đủ 4 case: khách hủy bước 1 (`PhiHuy=0`), khách hủy bước 2 (`PhiHuy=20%` vào ví tài xế), tài xế hủy lần thứ 3 trong 30 ngày tự động khóa tài khoản, hủy ở bước 4 bị chặn. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `HuyChuyenServiceTest` xác minh tự động khóa tài xế ở lần hủy thứ 3.
- **Chạy Demo:** Tạo chuyến đã thanh toán 500.000đ, cho tài xế bấm Bắt đầu (bước 2) → Khách bấm **Hủy chuyến** → thấy ví tài xế nhận `+100.000đ` (`Phí hủy nhận được`) và giao dịch đổi `Đã hoàn tiền`.

---

## PHẦN 19: Đánh giá 2 chiều & Khiếu nại Hoàn tiền (`MH13`)

- **Tên chức năng:** (1) Đánh giá 2 chiều 1–5 sao (`DANHGIA`, mỗi bên đánh giá đúng 1 lần khi chuyến `Hoàn thành` — QĐ11); (2) Gửi khiếu nại kèm ảnh bằng chứng trong vòng `TS04` (24h) từ khi tài xế báo `Đã giao` → **Đóng băng giải ngân**; (3) Admin xử lý khiếu nại: Chấp nhận (hoàn toàn bộ hoặc hoàn một phần, phần còn lại trừ hoa hồng giải ngân tài xế) hoặc Từ chối (bắt buộc `GhiChuXL`, mở khóa giải ngân cho tài xế — QĐ10).
- **Bảng CSDL / Màn hình:** `DANHGIA`, `KHIEUNAI`, `BANGCHUNG_KN`, `GIAODICH`, `VI` — `MH13` (QĐ10, QĐ11).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/DanhGia.java` | Entity bảng `DANHGIA` (`MaDG`, FK `MaChuyen`, FK `NguoiDanhGia`, FK `NguoiDuocDG`, `SoSao` 1..5, `NhanXet`, `ThoiGian`, `UNIQUE(MaChuyen, NguoiDanhGia)`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/KhieuNai.java` | Entity bảng `KHIEUNAI` (`MaKN`, FK `MaChuyen`, FK `NguoiGui`, FK `MaLoaiKN`, `NoiDung` 20..1000 ký tự, `DeNghi`, `ThoiGianGui`, `KetQua`, `SoTienHoan`, `GhiChuXL`, FK `NguoiXL`, `ThoiGianXL`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/BangChungKn.java` | Entity bảng `BANGCHUNG_KN` (`MaBC`, FK `MaKN`, `DuongDan`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/*Repository.java` (3 file) | `DanhGiaRepository` (có hàm tính điểm sao trung bình), `KhieuNaiRepository`, `BangChungKnRepository`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/DanhGiaRequest.java` | DTO gửi đánh giá (`maChuyen`, `soSao`, `nhanXet`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/KhieuNaiRequest.java` & `XuLyKhieuNaiRequest.java` | DTO gửi khiếu nại và DTO Admin xử lý hoàn tiền / từ chối. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/DanhGiaService.java` | Validate chuyến đã `Hoàn thành`, mỗi bên đánh giá đúng 1 lần, cập nhật điểm sao hiển thị ở `MH08`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/KhieuNaiService.java` | Validate thời hạn `TS04` (24h), đóng băng giải ngân; Admin xử lý hoàn tiền toàn bộ/một phần hoặc từ chối (bắt buộc `GhiChuXL`), ghi `NHATKY` & gửi `THONGBAO`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/DanhGiaKhieuNaiController.java` | `POST /api/danh-gia`, `GET /api/danh-gia/user/{maTK}`, `POST /api/khieu-nai`, `GET /api/khieu-nai`, `PATCH /api/admin/khieu-nai/{maKN}/xu-ly`. |
| Tạo mới | `frontend/src/api/danhGiaKhieuNaiApi.js` | Gọi API đánh giá và khiếu nại. |
| Tạo mới | `frontend/src/pages/shared/RatingDisputePage.jsx` | Màn hình `MH13`: Modal đánh giá 1–5 sao, form gửi khiếu nại kèm ảnh bằng chứng, giao diện Admin duyệt hoàn tiền / từ chối khiếu nại. |
| Tạo mới | `backend/src/test/java/com/doan/backend/DanhGiaKhieuNaiTest.java` | Test đánh giá 2 lần bị chặn, khiếu nại quá 24h bị chặn, Admin hoàn một phần chia tiền chính xác giữa khách & ví tài xế. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `DanhGiaKhieuNaiTest` kiểm tra đủ QĐ10 và QĐ11.
- **Chạy Demo:** (1) Trên chuyến đã Hoàn thành → Khách & Tài xế đánh giá 5 sao cho nhau (thử đánh giá lần 2 bị chặn); (2) Trên chuyến ở bước 4 → Khách gửi khiếu nại kèm ảnh → Admin vào `MH13` chấp nhận hoàn 200.000đ trên đơn 500.000đ → kiểm tra tài xế nhận phần còn lại sau hoa hồng.

---

## PHẦN 20: Quản trị Admin Toàn diện: Khóa/Mở tài khoản, Báo cáo Excel/PDF, Đối soát & Tham số (`MH14`)

- **Tên chức năng:** Hoàn thiện trung tâm quản trị `MH14` gồm 4 phân hệ: (1) Quản lý tài khoản (Khóa/Mở kèm lý do + xem `NHATKY`); (2) Báo cáo thống kê theo kỳ (doanh thu, hoa hồng, số chuyến, tỷ lệ hủy) và xuất file **Excel (`.xlsx`) / PDF (`.pdf`)**; (3) Bảng đối soát giao dịch hệ thống vs. cổng thanh toán (kỳ vọng chênh lệch = `0`); (4) Bảng chỉnh sửa trực tiếp 13 tham số `THAMSO` (`TS01`–`TS13`) áp dụng ngay không cần khởi động lại server; và kiểm thử hồi quy End-to-End toàn dự án.
- **Bảng CSDL / Màn hình:** `TAIKHOAN`, `NHATKY`, `GIAODICH`, `CHUYEN`, `THAMSO` — `MH14`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chức năng |
| :--- | :--- | :--- |
| Sửa | `backend/pom.xml` | Bổ sung `org.apache.poi:poi-ooxml` (xuất Excel `.xlsx`) và `com.github.librepdf:openpdf` (xuất PDF hỗ trợ font Unicode tiếng Việt). |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/KhoaTaiKhoanRequest.java` & `ThamSoUpdateRequest.java` | DTO khóa/mở tài khoản (bắt buộc `lyDoKhoa`) và cập nhật giá trị `THAMSO`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/BaoCaoResponse.java` & `DoiSoatRowDto.java` | DTO số liệu báo cáo theo kỳ và từng dòng đối soát hệ thống vs. cổng thanh toán. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/AdminSystemService.java` | Khóa/mở tài khoản (xóa `PHIENDANGNHAP` khi khóa + ghi `NHATKY`), cập nhật `THAMSO` (+ ghi `NHATKY`), tổng hợp báo cáo, tính bảng đối soát, xuất byte[] Excel & PDF. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/AdminSystemController.java` | `GET /api/admin/tai-khoan`, `PATCH /api/admin/tai-khoan/{maTK}/trang-thai`, `GET /api/admin/nhat-ky`, `GET/PUT /api/admin/tham-so`, `GET /api/admin/bao-cao`, `GET /api/admin/bao-cao/export?type=excel\|pdf`, `GET /api/admin/doi-soat`. |
| Sửa | `frontend/src/api/adminApi.js` | Bổ sung các hàm gọi API quản lý tài khoản, nhật ký, tham số, báo cáo, tải file Excel/PDF và đối soát. |
| Tạo mới | `frontend/src/pages/admin/AdminOperationsPage.jsx` | Màn hình `MH14` gồm 4 tab: **Tài khoản & Nhật ký**, **Báo cáo & Xuất Excel/PDF**, **Đối soát tài chính**, **Cấu hình Tham số (`THAMSO`)**. |
| Tạo mới | `backend/src/test/java/com/doan/backend/AdminSystemAndE2ETest.java` | Test khóa tài khoản thu hồi phiên tức thì, đổi `TS01` từ 10% sang 12% áp dụng ngay cho chuyến mới nhưng không đổi dữ liệu `GIAODICH` cũ, xuất file Excel/PDF trả về nội dung hợp lệ, kiểm tra chênh lệch đối soát = `0`. |

### Kiểm thử & Chạy Demo Tổng kết
- **JUnit 5 + MockMvc:** Chạy toàn bộ test suite (`mvn test`) xác nhận 100% test của cả 20 phần đều xanh (`Failures: 0, Errors: 0`).
- **Chạy Demo Tổng kết End-to-End (1 vòng khép kín 3 vai trò):**
  1. `Admin` đổi `TS01` trên `MH14` → xuất thử file Excel & PDF báo cáo → xem bảng đối soát chênh lệch `0đ` → thử khóa 1 tài khoản thấy ghi ngay vào `NHATKY`.
  2. Chạy trọn vẹn 1 luồng đặt đơn từ `MH05` (Khách) → `MH06` (Admin duyệt) → `MH07`/`MH08` (Tài xế báo giá) → `MH09` (Chat) → `MH11` (Escrow) → `MH10` (5 bước + GPS + Ảnh giao) → `MH12` (Giải ngân ví + Rút tiền) → `MH13` (Đánh giá).
