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
- **Chạy Backend:** Chạy `.\run-backend.cmd` ở thư mục gốc dự án (hoặc bấm Run `BackendApplication.java` trong IDE nếu thư mục không dấu).
- **Chạy Frontend:** `cd frontend` → `npm.cmd run dev` (mở tại `http://localhost:5173`).

---

## Bảng theo dõi tiến độ tổng thể (20 Phần)

- [X] **Phần 1:** Nền tảng CSDL Danh mục tiến hóa, Tham số động (`THAMSO`) & Data Seeding
- [X] **Phần 2:** Xác thực phiên (`PHIENDANGNHAP`), Auth Filter & Chuẩn hóa API Auth
- [X] **Phần 3:** Đăng ký, Xác thực OTP & Quên mật khẩu (`MH02`)
- [X] **Phần 4:** Phân quyền động RBAC 5 bảng & Khung giao diện Responsive (`MH01`)
- [X] **Phần 5:** Hạ tầng Upload tệp cục bộ (`/uploads/**`) & Hồ sơ cá nhân (`MH03`)
- [X] **Phần 6:** Hệ thống Thông báo (`THONGBAO`) & Nhật ký kiểm toán (`NHATKY`)
- [X] **Phần 7:** Hồ sơ Tài xế, Quản lý nhiều Phương tiện & Giấy tờ (`MH04`)
- [X] **Phần 8:** Admin Duyệt / Từ chối Hồ sơ Tài xế (`MH06` - phần Tài xế)
- [X] **Phần 9:** Tạo & Quản lý Bài đăng vận chuyển kèm Bản đồ Leaflet (`MH05`)
- [X] **Phần 10:** Admin Kiểm duyệt Bài đăng vận chuyển (`MH06` - phần Bài đăng)
- [X] **Phần 11:** Bản tin Đơn hàng & Lọc đơn theo tải trọng cho Tài xế (`MH07`)
- [X] **Phần 12:** Báo giá cạnh tranh, Nhận đơn nhanh & Chọn tài xế (`MH08`)
- [X] **Phần 13:** Chat thương lượng 1-1 theo Báo giá (`MH09`)
- [X] **Phần 14:** Thanh toán giữ tiền trung gian Escrow (`MH11`)
- [X] **Phần 15:** Thực hiện Chuyến hàng tuần tự 5 bước, Ảnh giao hàng & Tự động xác nhận (`MH10`)
- [X] **Phần 16:** Theo dõi GPS thời gian thực trên Bản đồ Leaflet (`MH10` - Bản đồ)
- [X] **Phần 17:** Ví Tài xế, Tự động Giải ngân Hoa hồng & Rút tiền (`MH12`)
- [X] **Phần 18:** Hủy chuyến, Tính phí hủy & Tự động khóa Tài xế vi phạm (QĐ6)
- [X] **Phần 19:** Đánh giá 2 chiều & Khiếu nại Hoàn tiền (`MH13`)
- [X] **Phần 20:** Quản trị Admin: Khóa/Mở tài khoản, Báo cáo Excel/PDF, Đối soát & Tham số (`MH14`)

---

## PHẦN 1: Nền tảng CSDL Danh mục tiến hóa, Tham số động (`THAMSO`) & Data Seeding

- **Tên chức năng:** Khởi tạo 7 bảng danh mục, bảng tham số động `THAMSO` (`TS01`–`TS13`) và bộ nạp dữ liệu mẫu tự động (`DataSeeder`).
- **Bảng CSDL liên quan:** `HANGGPLX`, `LOAIXE`, `LOAIHANG`, `TRANGTHAI_CHUYEN`, `LOAIKHIEUNAI`, `NGANHANG`, `LOAIGDVI`, `THAMSO`, `NHOMNGUOIDUNG`, `TAIKHOAN`.

### Mô tả chức năng & Workflow chi tiết
Phần này xây dựng toàn bộ tầng dữ liệu nền (master data & configuration) để hệ thống không phải hardcode các giá trị nghiệp vụ trong code:
- **Danh mục tiến hóa (7 bảng):** Tách riêng hạng GPLX (`A1`, `A2`, `B2`, `C`), loại xe (`Xe máy` yêu cầu `A1`, `Xe tải nhỏ`/`Xe bán tải` yêu cầu `B2`, `Xe tải thùng`/`Xe tải lớn` yêu cầu `C`), loại hàng (có cờ `LaHangCam = true` cho `Hàng cấm`), 5 trạng thái chuyến tuần tự (`ThuTu` 1→5), loại khiếu nại, ngân hàng rút tiền, và loại giao dịch ví (kèm dấu `+1`/`-1`).
- **Tham số động (`THAMSO`):** Lưu 13 ngưỡng nghiệp vụ (`TS01`–`TS13` như 10% hoa hồng, 20% phí hủy, 24h tự động xác nhận, 100.000đ rút tối thiểu...) dưới dạng `BigDecimal` qua `ThamSoService` để các module sau đọc trực tiếp mà không sửa code.
- **API danh mục công khai (`DanhMucController`):** Phục vụ dropdown/filter cho Frontend mà không cần đăng nhập.

**Workflow khởi động & phục vụ dữ liệu:**
1. Spring Boot khởi động → Hibernate (`ddl-auto=update`) tạo/cập nhật schema 10 bảng nền trong MySQL với tên viết hoa chuẩn theo `PhysicalNamingStrategyStandardImpl`.
2. `DataSeeder` (`CommandLineRunner`) chạy tuần tự theo đúng thứ tự phụ thuộc khóa ngoại: `HANGGPLX` → `LOAIXE` → `LOAIHANG` → `TRANGTHAI_CHUYEN` → `LOAIKHIEUNAI` → `NGANHANG` → `LOAIGDVI` → `THAMSO` → `NHOMNGUOIDUNG` → 3 `TAIKHOAN` demo (`khach@demo.com`, `taixe@demo.com`, `admin@demo.com`).
3. Trước khi chèn mỗi dòng, `DataSeeder` kiểm tra tồn tại (`existsById` / `findBy...`) để đảm bảo chạy lại bao nhiêu lần cũng **idempotent** (không trùng lặp, không lỗi).
4. Khi Frontend hoặc Client cần dữ liệu dropdown, gọi `GET /api/danh-muc/{loai}` → `DanhMucController` truy vấn Repository tương ứng và trả về JSON.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/HangGplx.java` | Entity ánh xạ bảng `HANGGPLX`. Khóa chính `maHang` (`VARCHAR(10)`, không auto-increment) lưu mã hạng bằng lái (`A1`, `A2`, `B2`, `C`); cột `tenHang` (`VARCHAR(100)`, `NOT NULL`, `UNIQUE`) lưu mô tả hạng bằng để dùng làm bảng tra cứu chuẩn cho `TAIXE` và `LOAIXE`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/LoaiXe.java` | Entity ánh xạ bảng `LOAIXE`. Gồm `maLoaiXe` (`PK`, `IDENTITY`), `tenLoaiXe` (`UNIQUE`, `NOT NULL`: Xe máy, Xe tải nhỏ, Xe bán tải, Xe tải thùng, Xe tải lớn) và quan hệ `@ManyToOne` `hangYeuCau` (FK `MaHangYeuCau` → `HANGGPLX`) để kiểm tra tài xế có đủ hạng bằng lái loại xe đó hay không (QĐ2). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/LoaiHang.java` | Entity ánh xạ bảng `LOAIHANG`. Gồm `maLoaiHang` (`PK`, `IDENTITY`), `tenLoaiHang` (`UNIQUE`) và cột boolean `laHangCam` (`BIT`, mặc định `false`) đánh dấu nhóm hàng bị cấm vận chuyển nhằm chặn tuyệt đối ở QĐ3. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/TrangThaiChuyen.java` | Entity ánh xạ bảng `TRANGTHAI_CHUYEN`. Dùng `maTT` cố định `1..5` (không auto-increment), `tenTT` (`Đã chọn tài xế`, `Đang đến lấy hàng`, `Đang vận chuyển`, `Đã giao`, `Hoàn thành`) và `thuTu` (`UNIQUE`, `1..5`) làm trục chuẩn cho máy trạng thái chuyển bước tuần tự. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/LoaiKhieuNai.java` | Entity ánh xạ bảng `LOAIKHIEUNAI` gồm `maLoaiKN` (`PK`, `IDENTITY`) và `tenLoaiKN` (`UNIQUE`: Hàng hư hỏng, Thiếu hàng, Giao trễ...) phục vụ dropdown khi người dùng gửi khiếu nại ở `MH13`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/NganHang.java` | Entity ánh xạ bảng `NGANHANG` gồm `maNH` (`PK`, `IDENTITY`) và `tenNH` (`UNIQUE`: Vietcombank, Techcombank, MB...) dùng khi tài xế tạo lệnh rút tiền ở `MH12`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/LoaiGdVi.java` | Entity ánh xạ bảng `LOAIGDVI` gồm `maLoaiGD` (`PK`), `tenLoaiGD` (`UNIQUE`: Giải ngân, Rút tiền, Hoàn tiền, Phí hủy nhận được) và `dau` (`+1` cộng tiền hoặc `-1` trừ tiền) để tính toán biến động số dư ví nhất quán. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/ThamSo.java` | Entity ánh xạ bảng `THAMSO` với khóa chính `maTS` (`VARCHAR(10)`, `TS01`–`TS13`), `giaTri` (`DECIMAL(18,2)` dùng `BigDecimal` tránh sai số) và `ghiChu` giải thích ý nghĩa từng tham số nghiệp vụ. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/HangGplxRepository.java` | Interface kế thừa `JpaRepository<HangGplx, String>` phục vụ truy xuất danh mục hạng GPLX và kiểm tra mã hạng tồn tại khi seed/validate hồ sơ tài xế. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/LoaiXeRepository.java` | Kế thừa `JpaRepository<LoaiXe, Integer>`, bổ sung `findByTenLoaiXe(String)` để seed idempotent và kiểm tra tên loại xe. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/LoaiHangRepository.java` | Kế thừa `JpaRepository<LoaiHang, Integer>`, bổ sung `findByTenLoaiHang(String)` để seed idempotent và truy xuất cờ `laHangCam`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/TrangThaiChuyenRepository.java` | Kế thừa `JpaRepository<TrangThaiChuyen, Integer>`, bổ sung `findByThuTu(Integer)` để dịch bước tiếp theo (`ThuTu + 1`) sang đúng entity `TrangThaiChuyen`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/LoaiKhieuNaiRepository.java` | Kế thừa `JpaRepository<LoaiKhieuNai, Integer>`, bổ sung `findByTenLoaiKN(String)` phục vụ seed và tra cứu loại khiếu nại. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/NganHangRepository.java` | Kế thừa `JpaRepository<NganHang, Integer>`, bổ sung `findByTenNH(String)` phục vụ seed danh sách ngân hàng hỗ trợ rút tiền. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/LoaiGdViRepository.java` | Kế thừa `JpaRepository<LoaiGdVi, Integer>`, bổ sung `findByTenLoaiGD(String)` để các service tài chính lấy đúng loại giao dịch ví (`Giải ngân`, `Rút tiền`, `Hoàn tiền`, `Phí hủy nhận được`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/ThamSoRepository.java` | Kế thừa `JpaRepository<ThamSo, String>` để đọc và cập nhật 13 cấu hình tham số động `TS01`–`TS13`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ThamSoService.java` | Service trung tâm cung cấp `getDecimal(maTS)`, `getInt(maTS)` và `getAll()`, ném exception rõ ràng nếu thiếu mã tham số; giúp mọi module khác đọc cấu hình động trực tiếp từ DB. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/DanhMucController.java` | REST Controller mở 7 endpoint GET công khai dưới `/api/danh-muc/*` (`/hang-gplx`, `/loai-xe`, `/loai-hang`, `/trang-thai-chuyen`, `/loai-khieu-nai`, `/ngan-hang`, `/loai-gd-vi`) cho Frontend nạp dữ liệu dropdown/bộ lọc. |
| Tạo mới | `backend/src/main/java/com/doan/backend/config/DataSeeder.java` | Component chạy `CommandLineRunner` tự động nạp dữ liệu mẫu chuẩn cho 7 bảng danh mục, 13 tham số `TS01`–`TS13`, 3 nhóm người dùng và 3 tài khoản demo (`khach@demo.com`, `taixe@demo.com`, `admin@demo.com` / `Demo1234`), kiểm tra tồn tại trước khi insert để an toàn khi khởi động lại. |
| Tạo mới | `backend/src/test/java/com/doan/backend/DataSeederTest.java` | Integration Test (`@SpringBootTest`) xác minh sau khi boot hệ thống có đủ 4 `HANGGPLX`, 5 `LOAIXE`, 5 `LOAIHANG`, 5 `TRANGTHAI_CHUYEN`, 13 `THAMSO`, 3 `NHOMNGUOIDUNG`, 3 tài khoản demo và `ThamSoService.getDecimal("TS01") == 10`. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `DataSeederTest` xác nhận seed lặp lại 2 lần không bị trùng bản ghi, `GET /api/danh-muc/loai-xe` trả HTTP 200 với đủ 5 loại xe (có `Xe máy` yêu cầu `A1`).
- **Test API:** Gọi `GET http://localhost:8080/api/danh-muc/loai-xe` và `GET http://localhost:8080/api/danh-muc/loai-hang`.
- **Chạy Demo:** Khởi động Backend → mở phpMyAdmin (`http://localhost:8081`) → kiểm tra đủ 10 bảng đã tạo cùng dữ liệu seed chuẩn tiếng Việt (`utf8mb4`).

---

## PHẦN 2: Xác thực phiên (`PHIENDANGNHAP`), Auth Filter & Chuẩn hóa API Auth

- **Tên chức năng:** Quản lý phiên đăng nhập bằng Token trong bảng `PHIENDANGNHAP`, kiểm tra xác thực mọi request bảo vệ qua `AuthFilter`, hỗ trợ đăng xuất thu hồi phiên, ẩn `matKhauHash` và chuẩn hóa JSON lỗi toàn cục.
- **Bảng CSDL / Quy định:** `PHIENDANGNHAP`, `TAIKHOAN` (QĐ1: mật khẩu $\ge 8$ ký tự gồm cả chữ và số).

### Mô tả chức năng & Workflow chi tiết
Phần này thay thế cách trả trực tiếp entity `TaiKhoan` (lộ `matKhauHash`) bằng cơ chế xác thực phiên có trạng thái (stateful token) đúng theo thiết kế CSDL:
- **Đăng nhập & tạo phiên:** Xác thực SĐT/Email + BCrypt mật khẩu; chặn ngay nếu `TrangThai = 'Bị khóa'`; sinh UUID token lưu vào `PHIENDANGNHAP` với `HetHanLuc = NOW() + 7 ngày` và trả về `AuthResponse`.
- **Kiểm soát request (`AuthFilter`):** Chạy trước mọi Controller qua `OncePerRequestFilter`, cho qua các endpoint công khai (`/api/auth/login`, `/api/auth/register`, `/api/auth/otp/**`, `/api/auth/forgot-password`, `/api/danh-muc/**`, `/uploads/**`), còn lại bắt buộc kiểm tra Bearer Token.
- **Chuẩn hóa lỗi (`GlobalExceptionHandler`):** Mọi lỗi `@Valid` hoặc `RuntimeException` trả về cấu trúc JSON thống nhất (`status`, `message`, `errors`, `timestamp`) để Frontend hiển thị chính xác từng trường lỗi.

**Workflow đăng nhập → gọi API bảo vệ → đăng xuất:**
1. **Login (`POST /api/auth/login`):** Client gửi `{sdtHoacEmail, matKhau}` → `AuthService` kiểm tra tài khoản tồn tại, kiểm tra `TrangThai != 'Bị khóa'`, đối chiếu BCrypt → tạo bản ghi `PHIENDANGNHAP` → trả `AuthResponse` chứa `token` và thông tin cơ bản user.
2. **Gọi API cần đăng nhập (ví dụ `GET /api/auth/me`):** Client gắn header `Authorization: Bearer <token>` → `AuthFilter` tách token → tìm trong `PHIENDANGNHAP` → kiểm tra `HetHanLuc > NOW()` và `taiKhoan.TrangThai == 'Hoạt động'` → nếu hợp lệ, gán `currentUser` vào `request.setAttribute("currentUser", tk)` để Controller sử dụng; nếu không hợp lệ hoặc hết hạn, ngắt ngay và trả `401 Unauthorized`.
3. **Logout (`POST /api/auth/logout`):** `AuthService` xóa bản ghi tương ứng với `token` trong `PHIENDANGNHAP` → kể từ thời điểm đó, token cũ gọi lại bất kỳ API nào đều bị `AuthFilter` chặn `401` ngay lập tức.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/PhienDangNhap.java` | Entity ánh xạ bảng `PHIENDANGNHAP` gồm `maPhien` (`PK`, `IDENTITY`), quan hệ `@ManyToOne` `taiKhoan` (FK `MaTK` → `TAIKHOAN`), `token` (`UNIQUE`, `NOT NULL`, lưu UUID phiên) và `hetHanLuc` (`LocalDateTime`, hạn dùng của token). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/PhienDangNhapRepository.java` | Repository quản lý phiên đăng nhập, định nghĩa `findByToken(String)`, `deleteByToken(String)` khi đăng xuất và `deleteByTaiKhoan_MaTK(Integer)` để thu hồi toàn bộ phiên khi khóa tài khoản hoặc đặt lại mật khẩu. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/AuthResponse.java` | DTO phản hồi chuẩn cho `/login` và `/me`, chỉ chứa `token`, `maTK`, `hoTen`, `email`, `sdt`, `avatar`, `maNhom`, `vaiTro`; loại bỏ hoàn toàn trường nhạy cảm `matKhauHash`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/ApiErrorResponse.java` | DTO định dạng lỗi thống nhất cho toàn hệ thống gồm `status` (HTTP code), `message` (thông báo chính), `errors` (`Map<String, String>` lỗi từng field form) và `timestamp`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/exception/GlobalExceptionHandler.java` | Class `@RestControllerAdvice` bắt tập trung `MethodArgumentNotValidException` (lỗi `@Valid` trả `400` kèm map field lỗi), `IllegalAccessException` (`403`), `NoSuchElementException` (`404`) và `RuntimeException` (`400`) thành `ApiErrorResponse`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/config/AuthFilter.java` | Bộ lọc `OncePerRequestFilter` chặn mọi request trừ danh sách public URL; đọc header `Authorization: Bearer <token>`, truy vấn `PHIENDANGNHAP`, kiểm tra token còn hạn và `taiKhoan.trangThai == 'Hoạt động'`, gắn đối tượng `TaiKhoan` vào request attribute `currentUser`, ngược lại trả JSON `401`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/config/CorsConfig.java` | Cấu hình `WebMvcConfigurer` mở CORS cho origin Frontend (`http://localhost:5173`), cho phép đầy đủ method `GET, POST, PUT, PATCH, DELETE, OPTIONS` và header `Authorization, Content-Type`. |
| Sửa | `backend/src/main/java/com/doan/backend/dto/RegisterRequest.java` | Bổ sung `@Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$")` bắt buộc mật khẩu phải có cả chữ và số (QĐ1) thay vì chỉ kiểm tra độ dài. |
| Sửa | `backend/src/main/java/com/doan/backend/service/AuthService.java` | Sửa `dangKy` chặn đăng ký nhóm `Admin` (`maNhom == 3`) và trả DTO an toàn; sửa `dangNhap` sinh UUID token lưu `PHIENDANGNHAP` và trả `AuthResponse`; bổ sung `dangXuat(token)` và `toAuthResponse(TaiKhoan)`. |
| Sửa | `backend/src/main/java/com/doan/backend/controller/AuthController.java` | Cập nhật `/register` và `/login` trả `AuthResponse`, thêm `POST /api/auth/logout` (lấy Bearer token để hủy phiên) và `GET /api/auth/me` (đọc `currentUser` từ `AuthFilter` trả về thông tin user hiện tại). |
| Tạo mới | `backend/src/test/java/com/doan/backend/AuthFlowTest.java` | Test tích hợp bằng `MockMvc`: kiểm tra mật khẩu thiếu số bị `400`, trùng SĐT bị `400`, login đúng trả token lưu DB, gọi `/api/auth/me` với token thành công `200`, sau khi `/logout` gọi lại `/me` bị chặn `401`. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `AuthFlowTest` kiểm tra đủ các case: mật khẩu thiếu số bị `400`, trùng SĐT bị `400`, login thành công trả token, logout xong token bị vô hiệu hóa (`401`).
- **Test API (`curl`/Postman):** `POST /api/auth/login` → copy `token` → gọi `GET /api/auth/me` với `Authorization: Bearer <token>` → gọi `POST /api/auth/logout`.
- **Chạy Demo:** Mở phpMyAdmin bảng `PHIENDANGNHAP` thấy bản ghi token xuất hiện sau khi login và biến mất ngay sau khi logout.

---

## PHẦN 3: Đăng ký, Xác thực OTP & Quên mật khẩu (`MH02`)

- **Tên chức năng:** Quy trình đăng ký tài khoản Khách hàng/Tài xế kèm xác thực OTP 6 số (hiệu lực `TS07`=5 phút, sai tối đa `TS08`=3 lần) và luồng Quên mật khẩu đặt lại mật khẩu qua OTP trên Backend & Frontend (`MH02`).
- **Bảng CSDL / Màn hình:** `OTP`, `TAIKHOAN` — `MH02` (QĐ1).

### Mô tả chức năng & Workflow chi tiết
Phần này hoàn thiện cổng vào cho người dùng mới và xử lý quên mật khẩu theo đúng QĐ1, đồng thời thiết lập `axiosClient` ở Frontend để tự động đính kèm token và xử lý hết phiên `401`:
- **OTP 6 số (môi trường Dev dùng mã giả lập `123456`):** Gắn `MucDich` (`DANG_KY` hoặc `QUEN_MAT_KHAU`), đọc thời hạn `TS07` (5 phút) và ngưỡng sai tối đa `TS08` (3 lần) từ `ThamSoService`.
- **Giao diện `MH02`:** Cho phép chọn vai trò đăng ký (chỉ mở Khách hàng `1` và Tài xế `2`, không cho tự đăng ký Admin `3`), nhập form BM1 có validate ngay tại client, chuyển qua màn hình 6 ô OTP có đồng hồ đếm ngược 05:00 và nút gửi lại OTP.

**Workflow 1 — Đăng ký & Xác thực OTP:**
1. Người dùng vào `/register` (`MH02`), chọn vai trò (`Khách hàng` hoặc `Tài xế`), điền Họ tên, SĐT 10 số, Email, Mật khẩu ($\ge 8$ ký tự gồm chữ + số).
2. Frontend gọi `POST /api/auth/register` → `AuthService` kiểm tra trùng SĐT/Email, chặn chọn nhóm `Admin`, lưu `TAIKHOAN` và gọi `OtpService.taoOtp(maTK, "DANG_KY")` lưu bản ghi `OTP` với `HetHanLuc = NOW() + TS07 phút`, `SoLanSai = 0`.
3. UI chuyển sang bước nhập 6 số OTP kèm bộ đếm ngược 5 phút → người dùng nhập `123456` → gọi `POST /api/auth/otp/verify`.
4. `OtpService` kiểm tra OTP chưa hết hạn và `SoLanSai < TS08`:
   - **Nếu sai mã:** Tăng `SoLanSai + 1`; nếu chạm ngưỡng `TS08` (3 lần) → vô hiệu hóa OTP và yêu cầu bấm "Gửi lại OTP".
   - **Nếu đúng mã:** Xác nhận thành công, xóa OTP đã dùng và chuyển người dùng về trang đăng nhập (hoặc tự đăng nhập).

**Workflow 2 — Quên mật khẩu:**
1. Người dùng vào `/forgot-password` → nhập SĐT hoặc Email → gọi `POST /api/auth/otp/send` (`mucDich = "QUEN_MAT_KHAU"`).
2. Sau khi nhận OTP (`123456`), người dùng nhập OTP + mật khẩu mới → gọi `POST /api/auth/forgot-password` → `OtpService` xác thực OTP hợp lệ → `AuthService` băm BCrypt mật khẩu mới, cập nhật `TAIKHOAN` và xóa các phiên đăng nhập cũ trong `PHIENDANGNHAP`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/Otp.java` | Entity ánh xạ bảng `OTP` gồm `maOTP` (`PK`, `IDENTITY`), quan hệ `@ManyToOne` `taiKhoan` (FK `MaTK`), `maXacThuc` (6 ký tự), `mucDich` (`DANG_KY` / `QUEN_MAT_KHAU`), `hetHanLuc` (`LocalDateTime`) và `soLanSai` (mặc định `0`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/OtpRepository.java` | Interface JPA cung cấp `findTopByTaiKhoan_MaTKAndMucDichOrderByMaOTPDesc(...)` để lấy mã OTP mới nhất của user theo mục đích và `deleteByTaiKhoan_MaTKAndMucDich(...)` dọn OTP cũ. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/OtpVerifyRequest.java` | DTO nhận dữ liệu xác thực OTP gồm `sdtHoacEmail` (`@NotBlank`), `maXacThuc` (`@Pattern` đúng 6 chữ số) và `mucDich` (`@NotBlank`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/ForgotPasswordRequest.java` | DTO đặt lại mật khẩu gồm `sdtHoacEmail`, `maXacThuc` (6 số) và `matKhauMoi` (validate đủ 8 ký tự gồm chữ và số theo QĐ1). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/OtpService.java` | Service quản lý vòng đời OTP: `taoOtp(maTK, mucDich)` xóa mã cũ và tạo mã mới (`123456` ở dev) có hạn `NOW() + TS07 phút`; `xacThucOtp(...)` kiểm tra quá hạn, đếm `soLanSai`, chặn khi đạt `TS08` (3 lần) và xóa OTP sau khi dùng thành công. |
| Sửa | `backend/src/main/java/com/doan/backend/controller/AuthController.java` | Bổ sung 3 endpoint public: `POST /api/auth/otp/send` (gửi/gửi lại OTP), `POST /api/auth/otp/verify` (xác thực OTP đăng ký) và `POST /api/auth/forgot-password` (xác thực OTP + đổi mật khẩu mới + hủy phiên cũ). |
| Tạo mới | `frontend/src/api/axiosClient.js` | Instance `axios` cấu hình `baseURL: 'http://localhost:8080/api'`; request interceptor tự chèn `Authorization: Bearer <token>` từ `localStorage`; response interceptor tự động xóa phiên và chuyển về `/login` nếu gặp `401`. |
| Tạo mới | `frontend/src/api/authApi.js` | Module gom toàn bộ hàm gọi API Auth: `register`, `login`, `logout`, `sendOtp`, `verifyOtp`, `forgotPassword`, `getMe`. |
| Tạo mới | `frontend/src/pages/RegisterPage.jsx` | Màn hình `MH02` gồm 2 bước: Bước 1 chọn vai trò (Khách hàng/Tài xế), nhập form BM1 có validate real-time; Bước 2 nhập 6 số OTP kèm đồng hồ đếm ngược 5 phút và nút "Gửi lại mã". |
| Tạo mới | `frontend/src/pages/ForgotPasswordPage.jsx` | Trang Quên mật khẩu gồm 2 bước: Bước 1 nhập SĐT/Email gửi OTP; Bước 2 nhập mã OTP 6 số + mật khẩu mới để khôi phục tài khoản và quay về `/login`. |
| Tạo mới | `backend/src/test/java/com/doan/backend/OtpServiceTest.java` | Unit/Integration Test kiểm tra: gửi OTP thành công, nhập sai 3 lần bị khóa OTP, OTP hết hạn bị từ chối `400`, đặt lại mật khẩu mới thành công và đăng nhập lại được bằng mật khẩu mới. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `OtpServiceTest` xác minh QĐ1 (hạn 5 phút, tối đa 3 lần sai).
- **Chạy Demo:** Mở `http://localhost:5173/register` → đăng ký tài khoản Khách hàng mới → nhập OTP `123456` (thử nhập sai 1 lần thấy thông báo còn 2 lần) → thử luồng Quên mật khẩu → đăng nhập lại bằng mật khẩu mới.

---

## PHẦN 4: Phân quyền động RBAC 5 bảng & Khung giao diện Responsive (`MH01`)

- **Tên chức năng:** Hoàn thiện mô hình phân quyền động 5 bảng (`NHOMNGUOIDUNG`, `TAIKHOAN`, `NHOMCHUCNANG`, `CHUCNANG`, `PHANQUYEN`), API sinh menu động theo vai trò, dựng khung giao diện Responsive (`AppShell`: Sidebar Desktop + Bottom Tab Bar Mobile) và màn hình Đăng nhập `MH01`.
- **Bảng CSDL / Màn hình:** `NHOMCHUCNANG`, `CHUCNANG`, `PHANQUYEN` — `MH01`.

### Mô tả chức năng & Workflow chi tiết
Phần này biến hệ thống từ các API rời rạc thành một ứng dụng Web Responsive hoàn chỉnh có phân quyền động từ CSDL:
- **RBAC 5 bảng:** Thay vì hardcode `if (role == ADMIN)` khắp Frontend, các màn hình/chức năng (`MH01`–`MH14`) được lưu trong `CHUCNANG` (thuộc `NHOMCHUCNANG`) và cấp quyền chi tiết (`Xem`, `Them`, `Sua`, `Xoa`) cho từng `NHOMNGUOIDUNG` trong `PHANQUYEN`.
- **Responsive Layout (`AppShell`):**
  - Trên Desktop (`>= 768px`): Hiển thị Sidebar cố định bên trái với danh sách menu nhóm theo `NHOMCHUCNANG` + Header có thông tin user và nút đăng xuất.
  - Trên Mobile (`< 768px`): Tự động ẩn Sidebar, chuyển các mục chính thành **Bottom Tab Bar** dễ thao tác một tay cho Tài xế & Khách hàng.

**Workflow đăng nhập & điều hướng theo vai trò:**
1. Người dùng mở `/login` (`MH01`), nhập SĐT/Email + mật khẩu → `AuthContext.login()` gọi `POST /api/auth/login` → lưu `token` và `user` vào `localStorage` + React State.
2. Ngay sau khi có `token`, `AuthContext` gọi `GET /api/menu/me` → `PhanQuyenService` truy vấn `PHANQUYEN` JOIN `CHUCNANG` theo `user.maNhom` (chỉ lấy các chức năng có `Xem = true` và `HienThiMenu = true`, sắp theo `ThuTu`).
3. Frontend lưu danh sách `menus` vào `AuthContext` và tự động điều hướng tới trang mặc định của vai trò (`Khách hàng` → `/customer/posts`, `Tài xế` → `/driver/feed`, `Admin` → `/admin/moderation`).
4. Khi người dùng truy cập một URL trực tiếp trên thanh địa chỉ, `ProtectedRoute` kiểm tra đã đăng nhập chưa và route đó có nằm trong quyền `menus` của user không; nếu không hợp lệ thì điều hướng về trang lỗi `403` hoặc `/login`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/NhomChucNang.java` | Entity ánh xạ bảng `NHOMCHUCNANG` gồm `maNhomCN` (`PK`, `IDENTITY`) và `tenNhomCN` (`UNIQUE`: Tài khoản, Vận chuyển, Tài chính, Quản trị) để phân nhóm các mục trên Sidebar. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/ChucNang.java` | Entity ánh xạ bảng `CHUCNANG` gồm `maCN` (`PK`), quan hệ `@ManyToOne` `nhomChucNang` (FK `MaNhomCN`), `tenCN` (tên hiển thị menu), `url` (route Frontend/API), `hienThiMenu` (`BIT`) và `thuTu` (sắp xếp thứ tự menu). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/PhanQuyenId.java` | Class `@Embeddable` (implements `Serializable`) biểu diễn khóa chính phức hợp `(maNhom, maCN)` cho bảng trung gian `PHANQUYEN`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/PhanQuyen.java` | Entity ánh xạ bảng `PHANQUYEN` dùng `@EmbeddedId` `PhanQuyenId`, liên kết `@MapsId` tới `NhomNguoiDung` và `ChucNang`, cùng 4 cờ quyền boolean: `xem`, `them`, `sua`, `xoa`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/PhanQuyenRepository.java` | Repository truy vấn các bản ghi `PhanQuyen` theo `maNhom` có `xem = true` và `chucNang.hienThiMenu = true`, sắp xếp tăng dần theo `chucNang.thuTu`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/PhanQuyenService.java` | Service trả về danh sách DTO menu nhóm theo `NhomChucNang` cho user đang đăng nhập, đồng thời cung cấp hàm `hasPermission(maNhom, url, action)` cho các Controller/Interceptor kiểm tra quyền CRUD. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/MenuController.java` | REST Controller mở endpoint `GET /api/menu/me` đọc `currentUser` từ request attribute và trả về danh sách menu + quyền (`xem/them/sua/xoa`) tương ứng với nhóm người dùng. |
| Sửa | `backend/src/main/java/com/doan/backend/config/DataSeeder.java` | Mở rộng `CommandLineRunner` để seed đầy đủ các `NHOMCHUCNANG`, toàn bộ chức năng màn hình (`MH01`–`MH14`) trong `CHUCNANG` và ma trận `PHANQUYEN` chi tiết cho 3 vai trò (`Khách hàng`, `Tài xế`, `Admin`). |
| Sửa | `frontend/package.json` | Thêm dependencies `react-router-dom` (định tuyến SPA), `lucide-react` (bộ icon chuẩn) và devDependencies `tailwindcss`, `@tailwindcss/vite`. |
| Sửa | `frontend/vite.config.js` | Đăng ký plugin `@tailwindcss/vite` vào mảng `plugins` của Vite để biên dịch Tailwind CSS v4 tự động. |
| Sửa | `frontend/src/index.css` | Khai báo `@import "tailwindcss";` và định nghĩa biến màu/font chuẩn cho giao diện Mobile-First. |
| Tạo mới | `frontend/src/context/AuthContext.jsx` | React Context lưu `user`, `token`, `menus`, `loading`; tự khôi phục phiên từ `/api/auth/me` + `/api/menu/me` khi reload trang; cung cấp `login()`, `logout()` và `hasRouteAccess()`. |
| Tạo mới | `frontend/src/components/Layout/AppShell.jsx` | Khung Layout Responsive dùng `<Outlet />`: hiển thị Sidebar bên trái ở màn hình `md+` (Desktop), tự chuyển thành thanh Bottom Tab Bar ở màn hình nhỏ (Mobile), render các mục điều hướng động từ `menus` kèm Header user & nút đăng xuất. |
| Tạo mới | `frontend/src/components/ProtectedRoute.jsx` | Wrapper bảo vệ route: chuyển về `/login` nếu chưa đăng nhập; kiểm tra vai trò (`allowedRoles`) và quyền từ `menus`, hiển thị trang `403 Không có quyền` nếu user truy cập trái phép. |
| Tạo mới | `frontend/src/pages/LoginPage.jsx` | Màn hình `MH01`: form đăng nhập SĐT/Email + Mật khẩu (có nút hiện/ẩn mật khẩu), hiển thị lỗi từ API, link sang `/register` và `/forgot-password`, kèm gợi ý 3 tài khoản demo để test nhanh. |
| Sửa | `frontend/src/App.jsx` | Bọc ứng dụng trong `AuthProvider` + `BrowserRouter`, khai báo các route công khai (`/login`, `/register`, `/forgot-password`) và các route được bảo vệ bên trong `AppShell`. |
| Tạo mới | `backend/src/test/java/com/doan/backend/PhanQuyenTest.java` | Test `MockMvc` gọi `GET /api/menu/me` bằng token của từng vai trò: xác nhận Khách hàng thấy menu Đăng bài nhưng không thấy menu Admin; Admin thấy menu Duyệt/Quản trị nhưng không lẫn menu Tài xế. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `PhanQuyenTest` xác nhận Khách hàng không nhận menu Admin và ngược lại.
- **Chạy Demo:** Đăng nhập lần lượt bằng 3 tài khoản demo (`Khách hàng`, `Tài xế`, `Admin`) → kiểm tra menu tự đổi tương ứng; thu nhỏ trình duyệt sang chế độ Mobile (DevTools) → Sidebar tự chuyển thành Bottom Tab Bar.

---

## PHẦN 5: Hạ tầng Upload tệp cục bộ (`/uploads/**`) & Hồ sơ cá nhân (`MH03`)

- **Tên chức năng:** Dịch vụ upload và phục vụ tệp cục bộ (giới hạn 5MB/tệp: `JPG`, `PNG`, `PDF`) dùng chung cho toàn dự án, cùng màn hình Hồ sơ cá nhân `MH03` (cập nhật Avatar, Họ tên, Địa chỉ và Đổi mật khẩu).
- **Bảng CSDL / Màn hình:** `TAIKHOAN` — `MH03`.

### Mô tả chức năng & Workflow chi tiết
Tất cả các phần sau (giấy tờ tài xế `MH04`, ảnh bài đăng `MH05`, ảnh giao hàng `MH10`, bằng chứng khiếu nại `MH13`) đều dùng chung dịch vụ lưu file này:
- **Lưu trữ cục bộ an toàn:** `FileStorageService` kiểm tra kích thước ($\le 5\text{MB}$), kiểm tra định dạng hợp lệ (`image/jpeg`, `image/png`, `application/pdf` + đuôi file), làm sạch tên file và lưu vào `backend/uploads/{folder}/{uuid}.{ext}` để tránh ghi đè trùng tên hoặc lỗi path traversal.
- **Phục vụ file tĩnh:** `WebMvcConfig` ánh xạ `/uploads/**` trỏ trực tiếp tới thư mục vật lý `backend/uploads/` để thẻ `<img>` ở Frontend hiển thị ảnh ngay.
- **Hồ sơ cá nhân (`MH03`):** Cho phép mọi vai trò xem thông tin tài khoản, đổi Avatar (preview trước khi lưu), sửa Họ tên/Địa chỉ và đổi mật khẩu (bắt buộc nhập đúng mật khẩu cũ và mật khẩu mới thỏa QĐ1).

**Workflow Upload Avatar & Cập nhật hồ sơ (`MH03`):**
1. Người dùng vào `MH03` → `GET /api/profile` tải thông tin hiện tại lên form.
2. Khi người dùng chọn ảnh đại diện mới, Frontend gọi trước `POST /api/files/upload` (`multipart/form-data` với `folder=avatars`) → `FileStorageService` validate dung lượng & định dạng, lưu file xuống ổ đĩa và trả về URL tương đối `/uploads/avatars/<uuid>.jpg`.
3. Frontend hiển thị preview ảnh từ `http://localhost:8080/uploads/avatars/<uuid>.jpg` → người dùng bấm **Lưu hồ sơ** → gọi `PUT /api/profile` lưu `hoTen`, `diaChi`, `avatar` vào bảng `TAIKHOAN` và cập nhật lại `AuthContext`.
4. Nếu người dùng đổi mật khẩu → gọi `PUT /api/profile/password` → `ProfileService` đối chiếu `matKhauCu` với `matKhauHash` (BCrypt), nếu đúng thì mã hóa `matKhauMoi` lưu DB.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/config/WebMvcConfig.java` | Implement `WebMvcConfigurer.addResourceHandlers` ánh xạ đường dẫn URL `/uploads/**` trỏ trực tiếp tới thư mục cục bộ `file:uploads/` để trình duyệt truy cập ảnh và file PDF đã upload. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/FileStorageService.java` | Service xử lý lưu trữ file: tự động tạo thư mục con (`avatars`, `drivers`, `posts`, `deliveries`, `disputes`), validate file không rỗng, kích thước $\le 5\text{MB}$, chỉ cho phép định dạng `JPG`/`PNG`/`PDF`, đổi tên file thành `<UUID>.<ext>` chống trùng lặp và trả về URL tương đối. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/FileController.java` | REST Controller mở `POST /api/files/upload` nhận `@RequestParam("file") MultipartFile` và `@RequestParam("folder")`, gọi `FileStorageService` lưu file và trả JSON `{ "url": "/uploads/..." }`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/UpdateProfileRequest.java` | DTO cập nhật thông tin cá nhân gồm `hoTen` (`@NotBlank`), `diaChi` và `avatar` (URL ảnh đã upload). |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/ChangePasswordRequest.java` | DTO đổi mật khẩu gồm `matKhauCu` (`@NotBlank`) và `matKhauMoi` (`@Pattern` tối thiểu 8 ký tự gồm chữ và số theo QĐ1). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ProfileService.java` | Service xử lý `getProfile(maTK)`, `updateProfile(maTK, req)` cập nhật bảng `TAIKHOAN` và `changePassword(maTK, req)` kiểm tra khớp BCrypt `matKhauCu` trước khi ghi `matKhauHash` mới. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/ProfileController.java` | REST Controller mở `GET /api/profile`, `PUT /api/profile` và `PUT /api/profile/password` cho mọi tài khoản đã đăng nhập. |
| Sửa | `backend/src/main/resources/application.properties` | Cấu hình `spring.servlet.multipart.max-file-size=5MB` và `max-request-size=20MB` để Tomcat nhận file upload an toàn đúng giới hạn đặc tả. |
| Tạo mới | `frontend/src/api/profileApi.js` | Module gọi API `/profile`, `/profile/password` và hàm `uploadFile(file, folder)` gửi `FormData` kèm header `multipart/form-data`. |
| Tạo mới | `frontend/src/pages/ProfilePage.jsx` | Màn hình `MH03` gồm 2 thẻ: Thẻ thông tin cá nhân (chọn file ảnh Avatar, xem preview ngay, sửa Họ tên & Địa chỉ) và Thẻ bảo mật (form Đổi mật khẩu cũ/mới/nhập lại). |
| Tạo mới | `backend/src/test/java/com/doan/backend/FileAndProfileTest.java` | Test `MockMvc` dùng `MockMultipartFile`: upload file `.png` hợp lệ trả `200` + đường dẫn tồn tại trên ổ đĩa, upload file `.exe` bị chặn `400`, đổi mật khẩu sai mật khẩu cũ trả `400`, đổi đúng mật khẩu đăng nhập lại được. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `FileAndProfileTest` bằng `MockMultipartFile`.
- **Chạy Demo:** Vào `MH03` → chọn ảnh đại diện mới → lưu → F5 tải lại trang thấy ảnh tải từ `http://localhost:8080/uploads/...` → đổi mật khẩu → đăng xuất và đăng nhập lại bằng mật khẩu mới.

---

## PHẦN 6: Hệ thống Thông báo (`THONGBAO`) & Nhật ký kiểm toán (`NHATKY`)

- **Tên chức năng:** Xây dựng dịch vụ lõi gửi thông báo (`THONGBAO`) và ghi nhật ký kiểm toán (`NHATKY`) cho toàn hệ thống; hiển thị chuông thông báo theo thời gian gần thực bằng HTTP Polling 5 giây trên thanh Header và danh sách trong `MH03`.
- **Bảng CSDL / Màn hình:** `THONGBAO`, `NHATKY` — `MH03`.

### Mô tả chức năng & Workflow chi tiết
Phần này cung cấp 2 service dùng chung cho mọi nghiệp vụ từ Phần 7 đến Phần 20:
- **`ThongBaoService`:** Tạo thông báo gắn `MaTK`, `LoaiSuKien` (ví dụ `DUYET_HO_SO`, `BAO_GIA_MOI`, `THANH_TOAN`, `KHIEU_NAI`), `Kenh` (`Ứng dụng`), `NoiDung`, `DaDoc = false`.
- **`NhatKyService`:** Ghi lại dấu vết không thể chối cãi mọi thao tác nhạy cảm của Admin hoặc sự kiện hệ thống (`MaTK`, `HanhDong`, `DoiTuong`, `MaDoiTuong`, `ChiTiet`, `ThoiGian`) như duyệt tài xế, duyệt bài, khóa tài khoản, sửa `THAMSO`, xử lý khiếu nại.
- **Chuông thông báo (`NotificationBell`):** Gắn trên Header của `AppShell`, dùng `setInterval` mỗi 5 giây gọi nhẹ `GET /api/thong-bao/unread-count` để hiển thị badge đỏ số thông báo chưa đọc mà không gây nặng server.

**Workflow phát sinh & đọc thông báo:**
1. Khi một sự kiện nghiệp vụ xảy ra (ví dụ Admin duyệt hồ sơ, hoặc người dùng đổi mật khẩu ở Phần 5), Service nghiệp vụ gọi `thongBaoService.guiThongBao(nguoiNhanId, loaiSuKien, noiDung)` → lưu 1 dòng vào `THONGBAO` (`DaDoc = false`).
2. Trên trình duyệt của người nhận, `NotificationBell` polling mỗi 5 giây → nhận `unreadCount` tăng lên → cập nhật badge đỏ trên icon chuông.
3. Người dùng bấm vào chuông → gọi `GET /api/thong-bao` tải danh sách thông báo mới nhất → bấm vào 1 thông báo (hoặc "Đọc tất cả") → gọi `PATCH /api/thong-bao/{id}/read` cập nhật `DaDoc = true` và giảm badge tương ứng.
4. Song song đó, với các hành động quản trị/hệ thống, Service gọi `nhatKyService.ghiNhatKy(...)` lưu vào `NHATKY` để Admin tra cứu kiểm toán ở Phần 20.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/ThongBao.java` | Entity ánh xạ bảng `THONGBAO` gồm `maTB` (`PK`, `IDENTITY`), quan hệ `@ManyToOne` `taiKhoan` (FK `MaTK`), `loaiSuKien`, `kenh` (`Ứng dụng`/`Email`/`SMS`), `noiDung`, `daDoc` (`BIT`, mặc định `false`) và `thoiGian`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/NhatKy.java` | Entity ánh xạ bảng `NHATKY` gồm `maNK` (`PK`, `IDENTITY`), quan hệ `@ManyToOne` `taiKhoan` (FK `MaTK`), `hanhDong` (`DUYET_TAI_XE`, `KHOA_TAI_KHOAN`, `SUA_THAM_SO`...), `doiTuong`, `maDoiTuong`, `chiTiet` và `thoiGian`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/ThongBaoRepository.java` | Interface JPA định nghĩa `findTop30ByTaiKhoan_MaTKOrderByThoiGianDesc(maTK)` lấy thông báo mới nhất, `countByTaiKhoan_MaTKAndDaDocFalse(maTK)` đếm số chưa đọc và query cập nhật đọc tất cả. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/NhatKyRepository.java` | Interface JPA định nghĩa các query lọc nhật ký theo `maTK`, `hanhDong`, `doiTuong` và khoảng thời gian (sắp xếp giảm dần theo `thoiGian`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ThongBaoService.java` | Service dùng chung cung cấp `guiThongBao(maTK, loaiSuKien, noiDung)`, `layThongBaoCuaToi(maTK)`, `demChuaDoc(maTK)`, `danhDauDaDoc(maTB, maTK)` (kiểm tra đúng chủ sở hữu) và `danhDauTatCaDaDoc(maTK)`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/NhatKyService.java` | Service kiểm toán dùng chung cung cấp `ghiNhatKy(maTK, hanhDong, doiTuong, maDoiTuong, chiTiet)` để các service Admin và hệ thống tự động lưu vết thay đổi. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/ThongBaoController.java` | REST Controller mở 4 endpoint cho user đang đăng nhập: `GET /api/thong-bao`, `GET /api/thong-bao/unread-count`, `PATCH /api/thong-bao/{id}/read`, `PATCH /api/thong-bao/read-all`. |
| Tạo mới | `frontend/src/api/thongBaoApi.js` | Module gọi các endpoint thông báo: `getNotifications`, `getUnreadCount`, `markAsRead`, `markAllAsRead`. |
| Tạo mới | `frontend/src/components/NotificationBell.jsx` | Component chuông thông báo trên Header: chạy `setInterval` mỗi 5 giây gọi `/unread-count`, hiển thị badge đỏ, mở dropdown danh sách thông báo khi click và đánh dấu đã đọc từng mục/tất cả. |
| Sửa | `frontend/src/components/Layout/AppShell.jsx` | Nhúng `NotificationBell` vào thanh Header phía trên (hiển thị cho cả Desktop và Mobile). |
| Tạo mới | `backend/src/test/java/com/doan/backend/ThongBaoNhatKyTest.java` | Test `MockMvc` kiểm tra: gửi thông báo → `unread-count` tăng lên 1 → gọi `PATCH /read` → `unread-count` về 0; user khác không được đánh dấu đọc thông báo của user A; `NhatKyService` lưu đúng bản ghi vào `NHATKY`. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `ThongBaoNhatKyTest` xác nhận đếm đúng số chưa đọc trước và sau khi đánh dấu đã đọc.
- **Chạy Demo:** Chèn 1 bản ghi mẫu vào `THONGBAO` (hoặc kích hoạt sự kiện đổi mật khẩu) → không cần F5, sau tối đa 5 giây badge đỏ trên chuông tự nhảy lên `1` → bấm vào thông báo → badge về `0`.

---

## PHẦN 7: Hồ sơ Tài xế, Quản lý nhiều Phương tiện & Giấy tờ (`MH04`)

- **Tên chức năng:** Tài xế khai báo hồ sơ hành nghề (`CCCD`, `SoGPLX`, hạng bằng, ngày sinh $\ge 18$ tuổi), đăng ký một hoặc nhiều phương tiện (hỗ trợ cả Xe máy và Xe tải), upload giấy tờ minh chứng và theo dõi trạng thái xét duyệt (`MH04`).
- **Bảng CSDL / Màn hình:** `TAIXE`, `XE`, `GIAYTO` — `MH04` (QĐ2).

### Mô tả chức năng & Workflow chi tiết
Phần này hiện thực hóa mô hình **1 Tài xế — nhiều Phương tiện** và toàn bộ ràng buộc pháp lý QĐ2:
- **Kiểm tra tuổi & giấy tờ tài xế:** Tính tuổi từ `NgaySinh` phải $\ge$ `TS10` (18 tuổi), `CCCD` đúng 12 chữ số không trùng, `SoGPLX` không trùng, `NgayHetHanGPLX > NOW()`.
- **Kiểm tra tính tương thích Bằng lái ↔ Loại xe:** So sánh bậc hạng bằng của tài xế với `LOAIXE.MaHangYeuCau` (ví dụ `A1` chỉ chạy được `Xe máy`; `B2` chạy được `Xe tải nhỏ`/`Xe bán tải`; `C` chạy được mọi xe tải).
- **Phân biệt Xe máy và Xe tải:** `XE.HanDangKiem` cho phép `NULL` đối với `Xe máy` (vì xe máy không có sổ đăng kiểm), nhưng **bắt buộc nhập và còn hạn** đối với các loại xe tải; `TaiTrongKg > 0` lưu thống nhất bằng kg.

**Workflow Tài xế nộp hồ sơ & đăng ký xe:**
1. Tài xế mới đăng nhập → vào `MH04` → điền `NgaySinh`, `CCCD`, `SoGPLX`, chọn `MaHang` (`A1`/`A2`/`B2`/`C`), `NgayHetHanGPLX` → gọi `POST /api/tai-xe/ho-so`.
2. `TaiXeService` kiểm tra QĐ2 → tạo/cập nhật bản ghi `TAIXE` với `TrangThaiDuyet = 'Chờ duyệt'`. (Nếu tài xế đã được duyệt mà sửa lại thông tin bằng lái/CCCD nhạy cảm, trạng thái quay về `'Chờ duyệt'` để Admin duyệt lại).
3. Tài xế thêm từng phương tiện qua form Xe (`POST /api/tai-xe/xe`): nhập `BienSo`, chọn `MaLoaiXe`, nhập `TaiTrongKg`, `KichThuoc`, `HanBaoHiem`, và `HanDangKiem` (nếu là xe tải) → `TaiXeService` kiểm tra hạng GPLX đủ điều kiện lái loại xe này mới cho lưu vào `XE`.
4. Tài xế upload ảnh/PDF giấy tờ (CCCD mặt trước/sau, GPLX, Cà-vẹt xe, Bảo hiểm, Đăng kiểm) qua `/api/files/upload` rồi gắn vào `POST /api/tai-xe/giay-to` lưu vào `GIAYTO`.
5. Giao diện `MH04` hiển thị badge trạng thái (`Chờ duyệt` / `Đã duyệt` / `Từ chối` kèm `LyDoTuChoi` nếu có).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/TaiXe.java` | Entity ánh xạ bảng `TAIXE` dùng shared primary key `maTX` (`@OneToOne @MapsId` trỏ `TAIKHOAN`), gồm `ngaySinh`, `cccd` (`UNIQUE`, 12 số), `soGPLX` (`UNIQUE`), FK `hangGplx` (`MaHang`), `ngayHetHanGPLX`, `trangThaiDuyet` (`Chờ duyệt`/`Đã duyệt`/`Từ chối`), `nguoiDuyet`, `ngayDuyet`, `lyDoTuChoi`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/Xe.java` | Entity ánh xạ bảng `XE` với khóa chính `bienSo` (`VARCHAR(20)`), FK `taiXe` (`MaTX`), FK `loaiXe` (`MaLoaiXe`), `taiTrongKg` (`> 0`), `kichThuoc`, `hanDangKiem` (`LocalDate`, `NULLABLE` cho xe máy) và `hanBaoHiem`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/GiayTo.java` | Entity ánh xạ bảng `GIAYTO` gồm `maGT` (`PK`, `IDENTITY`), FK `taiXe` (`MaTX`), FK `xe` (`BienSo`, `NULLABLE` vì CCCD/GPLX gắn với tài xế còn Đăng kiểm/Cà-vẹt gắn với xe), `loaiGT` và `duongDan` (URL từ `/uploads/drivers/...`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/TaiXeRepository.java` | Interface JPA định nghĩa `existsByCccd(String)`, `existsBySoGPLX(String)` (và các biến thể loại trừ `maTX` khi cập nhật) cùng `findByTrangThaiDuyetOrderByMaTXDesc(String)`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/XeRepository.java` | Interface JPA định nghĩa `findByTaiXe_MaTX(Integer)` lấy toàn bộ xe của tài xế và `existsByBienSo(String)` kiểm tra trùng biển số toàn hệ thống. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/GiayToRepository.java` | Interface JPA định nghĩa `findByTaiXe_MaTX(Integer)` và `findByXe_BienSo(String)` lấy danh sách giấy tờ đính kèm. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/TaiXeProfileRequest.java` | DTO nhận thông tin khai báo/cập nhật tài xế: `ngaySinh` (`@Past`), `cccd` (`@Pattern("^[0-9]{12}$")`), `soGPLX` (`@NotBlank`), `maHang` (`@NotBlank`), `ngayHetHanGPLX` (`@Future`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/XeRequest.java` | DTO thêm/cập nhật phương tiện gồm `bienSo` (`@NotBlank`), `maLoaiXe` (`@NotNull`), `taiTrongKg` (`@Positive`), `kichThuoc`, `hanDangKiem` (nullable), `hanBaoHiem` (`@Future`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/TaiXeService.java` | Service kiểm tra đầy đủ QĐ2: đủ tuổi `TS10` (18 tuổi), không trùng CCCD/GPLX, ánh xạ thứ bậc bằng lái `A1 < A2 < B2 < C` để kiểm tra `hangGplx >= loaiXe.hangYeuCau`, bắt buộc `hanDangKiem > today` nếu là xe tải và cho phép `null` với `Xe máy`; cung cấp CRUD hồ sơ, xe và giấy tờ. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/TaiXeController.java` | REST Controller mở các endpoint riêng cho vai trò Tài xế: `GET/POST/PUT /api/tai-xe/ho-so`, `GET/POST/DELETE /api/tai-xe/xe`, `GET/POST/DELETE /api/tai-xe/giay-to`. |
| Sửa | `backend/src/main/java/com/doan/backend/config/DataSeeder.java` | Bổ sung seed sẵn hồ sơ `TAIXE` (`Đã duyệt`, bằng `B2`) cùng 2 phương tiện cho tài khoản `taixe@demo.com`: 1 Xe máy (`59X1-12345`, 30kg) và 1 Xe tải nhỏ (`51C-67890`, 1500kg). |
| Tạo mới | `frontend/src/api/taiXeApi.js` | Module gọi API hồ sơ tài xế, danh sách xe (thêm/xóa) và đính kèm URL giấy tờ đã upload. |
| Tạo mới | `frontend/src/pages/driver/DriverProfilePage.jsx` | Màn hình `MH04` gồm 3 khu vực: Banner trạng thái duyệt (`Chờ duyệt`/`Đã duyệt`/`Từ chối` + lý do), Form CCCD/GPLX, Bảng quản lý nhiều xe (tự ẩn/hiện trường Hạn đăng kiểm khi chọn Xe máy vs Xe tải) và Upload giấy tờ minh chứng. |
| Tạo mới | `backend/src/test/java/com/doan/backend/TaiXeServiceTest.java` | Test JUnit + `MockMvc` cho đủ các case QĐ2: tài xế dưới 18 tuổi bị `400`, trùng CCCD bị `400`, bằng `A1` thêm xe tải bị `400`, xe tải thiếu đăng kiểm bị `400`, xe máy `hanDangKiem = null` tạo thành công `200`. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `TaiXeServiceTest` xác minh tất cả ràng buộc QĐ2.
- **Chạy Demo:** Đăng nhập tài khoản Tài xế mới đăng ký → vào `MH04` → nhập CCCD 12 số, chọn bằng `B2`, thêm 1 xe máy + 1 xe tải, tải ảnh CCCD/GPLX → thấy trạng thái `Chờ duyệt`.

---

## PHẦN 8: Admin Duyệt / Từ chối Hồ sơ Tài xế (`MH06` - phần Tài xế)

- **Tên chức năng:** Admin kiểm tra hàng đợi hồ sơ tài xế `Chờ duyệt`, đối chiếu thông tin xe & ảnh giấy tờ đính kèm, quyết định `Đã duyệt` hoặc `Từ chối` (bắt buộc nhập lý do), kèm tự động ghi nhật ký & gửi thông báo.
- **Bảng CSDL / Màn hình:** `TAIXE`, `XE`, `GIAYTO`, `NHATKY`, `THONGBAO` — `MH06`.

### Mô tả chức năng & Workflow chi tiết
Phần này đóng vai trò "cổng kiểm soát chất lượng đầu vào" trước khi tài xế được phép vào bản tin nhận đơn (QĐ2):
- **Xem chi tiết đầy đủ:** Khi Admin chọn 1 tài xế trong hàng đợi, hệ thống trả về cả thông tin `TAIXE`, danh sách `XE` sở hữu và toàn bộ ảnh/PDF `GIAYTO` để phóng to kiểm tra.
- **Ràng buộc duyệt/từ chối:** Chỉ được xét duyệt tài xế có quyền Admin; nếu chọn `Từ chối`, bắt buộc nhập `LyDoTuChoi` (không cho để trống); nếu chọn `Đã duyệt`, ghi nhận `NguoiDuyet`, `NgayDuyet` và xóa lý do từ chối cũ (nếu có).

**Workflow Admin duyệt hồ sơ tài xế:**
1. Admin vào `MH06` (Tab 1: Hồ sơ tài xế) → Frontend gọi `GET /api/admin/tai-xe?trangThai=Chờ duyệt` hiển thị danh sách tài xế đang chờ.
2. Admin bấm **Xem chi tiết** 1 hồ sơ → gọi `GET /api/admin/tai-xe/{maTX}` → đối chiếu CCCD, GPLX, thông tin xe và ảnh đính kèm.
3. Admin bấm **Duyệt** hoặc **Từ chối (nhập lý do)** → Frontend gọi `PATCH /api/admin/tai-xe/{maTX}/duyet`.
4. `AdminTaiXeService` thực hiện trong `@Transactional`:
   - Cập nhật `TAIXE.TrangThaiDuyet`, `NguoiDuyet`, `NgayDuyet`, `LyDoTuChoi`.
   - Ghi 1 dòng kiểm toán vào `NHATKY` (`HanhDong = "DUYET_TAI_XE"` hoặc `"TU_CHOI_TAI_XE"`).
   - Gửi thông báo tức thì vào `THONGBAO` cho tài xế biết kết quả để tài xế bắt đầu nhận đơn hoặc bổ sung giấy tờ.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/DuyetRequest.java` | DTO dùng chung cho các tác vụ kiểm duyệt của Admin gồm `ketQua` (`Đã duyệt` hoặc `Từ chối`) và `lyDoTuChoi` (tùy chọn khi duyệt, bắt buộc không rỗng khi từ chối). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/AdminTaiXeService.java` | Service dành cho Admin: `getDanhSachTaiXe(trangThai)` lọc hàng đợi; `getChiTietHoSo(maTX)` gom thông tin `TaiXe` + danh sách `Xe` + danh sách `GiayTo`; `duyetHoSo(maTX, admin, req)` chạy trong `@Transactional` cập nhật trạng thái duyệt, gọi `NhatKyService` và `ThongBaoService`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/AdminTaiXeController.java` | REST Controller kiểm tra quyền Admin (`maNhom == 3` / `PhanQuyenService`), mở `GET /api/admin/tai-xe`, `GET /api/admin/tai-xe/{maTX}` và `PATCH /api/admin/tai-xe/{maTX}/duyet`. |
| Tạo mới | `frontend/src/api/adminApi.js` | Module gọi các API quản trị dành cho Admin, khởi đầu với `getDriversByStatus`, `getDriverDetail` và `reviewDriver`. |
| Tạo mới | `frontend/src/pages/admin/AdminModerationPage.jsx` | Màn hình `MH06` (gồm 2 tab, xây dựng Tab 1 trước): bảng hồ sơ tài xế theo trạng thái, modal xem chi tiết thông tin cá nhân/xe/lightbox phóng to ảnh giấy tờ và nút Duyệt / Từ chối kèm ô nhập lý do. |
| Tạo mới | `backend/src/test/java/com/doan/backend/AdminTaiXeTest.java` | Test `MockMvc`: user thường gọi API Admin bị `403`, từ chối không có lý do bị `400`, duyệt thành công cập nhật `nguoiDuyet` + `ngayDuyet` và sinh bản ghi trong `NHATKY` và `THONGBAO`. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `AdminTaiXeTest` kiểm tra cả 2 nhánh Duyệt & Từ chối + log `NHATKY`.
- **Chạy Demo:** Đăng nhập `Admin` → vào `MH06` → mở hồ sơ tài xế vừa tạo ở Phần 7 → xem ảnh giấy tờ → bấm **Duyệt** → chuyển sang tab Tài xế thấy chuông thông báo báo "Hồ sơ đã được duyệt" và trạng thái đổi sang `Đã duyệt`.

---

## PHẦN 9: Tạo & Quản lý Bài đăng vận chuyển kèm Bản đồ Leaflet (`MH05`)

- **Tên chức năng:** Khách hàng tạo, xem, sửa, hủy bài đăng vận chuyển đa phương tiện (Xe máy hoặc Xe tải) tích hợp bản đồ Leaflet chọn tọa độ điểm lấy/điểm giao, tùy chọn Giao nhanh và upload ảnh hàng hóa (`MH05`).
- **Bảng CSDL / Màn hình:** `BAIDANG`, `ANH_BAIDANG` — `MH05` (QĐ3).

### Mô tả chức năng & Workflow chi tiết
Phần này xây dựng chức năng khởi tạo nhu cầu vận chuyển của Chủ hàng với đầy đủ quy tắc QĐ3 và hỗ trợ cả 2 phân khúc đơn:
- **Kiểm tra dữ liệu QĐ3:** `DiemLay != DiemGiao`, `KhoiLuongKg > 0` (lưu theo đơn vị **kg**), `ThoiGianLay > NOW()`, và **chặn tuyệt đối** nếu chọn loại hàng có `LOAIHANG.LaHangCam = true` (Hàng cấm).
- **Hỗ trợ đơn Xe máy & Giao nhanh:** Cho phép chọn tùy chọn `GiaoNhanh` (bật/tắt) kèm `PhiDichVuThem` (phí ưu tiên giao nhanh 1 giờ), nhập `GiaMongMuon` để tài xế có thể "Nhận đơn ngay" ở Phần 12.
- **Vòng đời bài đăng (State Machine):** Bài mới tạo ở `Chờ duyệt`; khách hàng **chỉ được sửa hoặc hủy** bài khi trạng thái là `Chờ duyệt` hoặc `Đã duyệt` (một khi đã `Đã chọn tài xế` thì khóa sửa/hủy bài đăng).

**Workflow Khách hàng tạo & quản lý bài đăng (`MH05`):**
1. Khách hàng mở `MH05` → chọn `MaLoaiHang`, `MaLoaiXe` (ví dụ `Xe máy` hoặc `Xe tải nhỏ`), nhập `TieuDe`, `KhoiLuongKg`, `KichThuoc`, `ThoiGianLay`, `GiaMongMuon`, thông tin người nhận.
2. Trên bản đồ `RoutePickerMap` (Leaflet + OpenStreetMap), khách click chọn 2 điểm trên bản đồ để lấy `ToaDoLay` & `ToaDoGiao` (tự vẽ đường nối tuyến giữa 2 điểm) kèm địa chỉ text `DiemLay` & `DiemGiao`.
3. Nếu cần gửi hình hàng hóa, Frontend upload qua `/api/files/upload` (`folder=posts`) lấy danh sách đường dẫn ảnh.
4. Khách bấm **Đăng bài** → gọi `POST /api/bai-dang` → `BaiDangService` validate QĐ3, lưu `BAIDANG` (`TrangThai = 'Chờ duyệt'`) và các bản ghi `ANH_BAIDANG`.
5. Trong danh sách bài đăng theo tab trạng thái (`Chờ duyệt`, `Đã duyệt`, `Đã chọn tài xế`, `Từ chối`, `Đã hủy`), khách có thể bấm **Sửa** (`PUT /api/bai-dang/{id}` — nếu đang `Đã duyệt` mà sửa lại nội dung thì có thể đưa về `Chờ duyệt`) hoặc **Hủy** (`PATCH /api/bai-dang/{id}/huy` → đổi sang `Đã hủy`).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/BaiDang.java` | Entity ánh xạ bảng `BAIDANG` gồm `maBD` (`PK`), FK `khachHang` (`MaKH`), FK `loaiHang` (`MaLoaiHang`), FK `loaiXe` (`MaLoaiXe`), `tieuDe`, `diemLay`, `diemGiao`, `toaDoLay`, `toaDoGiao`, `khoiLuongKg` (kg), `kichThuoc`, `thoiGianLay`, `giaMongMuon`, `giaoNhanh` (boolean default `false`), `phiDichVuThem` (`BigDecimal` default `0`), `nguoiNhan`, `sdtNguoiNhan`, `ghiChu`, `trangThai`, `nguoiDuyet`, `lyDoTuChoi`, `ngayDang`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/AnhBaiDang.java` | Entity ánh xạ bảng `ANH_BAIDANG` gồm `maAnh` (`PK`, `IDENTITY`), quan hệ `@ManyToOne` `baiDang` (FK `MaBD`) và `duongDan` (URL ảnh hàng hóa). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/BaiDangRepository.java` | Interface JPA định nghĩa `findByKhachHang_MaTKOrderByNgayDangDesc(...)`, truy vấn theo `trangThai`, và query lọc bài đăng `Đã duyệt` phù hợp tải trọng cho Phần 11. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/AnhBaiDangRepository.java` | Interface JPA định nghĩa `findByBaiDang_MaBD(Integer)` và `deleteByBaiDang_MaBD(Integer)` để thay thế danh sách ảnh khi khách sửa bài đăng. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/BaiDangRequest.java` | DTO tạo/cập nhật bài đăng chứa đầy đủ validation (`@NotNull`, `@NotBlank`, `@Positive` cho khối lượng, `@Pattern` SĐT người nhận 10 số, `@Future` thời gian lấy và `danhSachAnh`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/BaiDangService.java` | Service xử lý CRUD bài đăng của khách hàng: validate QĐ3 (`diemLay != diemGiao`, `khoiLuongKg > 0`, `thoiGianLay > NOW()`, chặn tuyệt đối `loaiHang.laHangCam == true`), lưu `BAIDANG` + `ANH_BAIDANG`; kiểm tra chính chủ và trạng thái (`Chờ duyệt`/`Đã duyệt`) mới cho phép sửa hoặc hủy. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/BaiDangController.java` | REST Controller mở 5 endpoint cho Khách hàng: `POST /api/bai-dang`, `GET /api/bai-dang/cua-toi`, `GET /api/bai-dang/{id}`, `PUT /api/bai-dang/{id}`, `PATCH /api/bai-dang/{id}/huy`. |
| Sửa | `frontend/package.json` | Cài đặt thêm thư viện `leaflet` và `react-leaflet` để nhúng bản đồ OpenStreetMap miễn phí không cần API key. |
| Tạo mới | `frontend/src/components/Map/RoutePickerMap.jsx` | Component bản đồ Leaflet tương tác: cho phép người dùng chuyển chế độ "Chọn điểm lấy" / "Chọn điểm giao", click trên map lấy tọa độ `"lat,lng"` trả về form và vẽ đường Polyline nối tuyến đường giữa 2 điểm. |
| Tạo mới | `frontend/src/api/baiDangApi.js` | Module gọi các endpoint bài đăng (`createPost`, `getMyPosts`, `getPostDetail`, `updatePost`, `cancelPost`). |
| Tạo mới | `frontend/src/pages/customer/CustomerPostsPage.jsx` | Màn hình `MH05`: bố cục 2 cột trên Desktop (Form nhập + Bản đồ `RoutePickerMap` song song) và xếp dọc trên Mobile; có công tắc Giao nhanh, upload nhiều ảnh hàng, danh sách bài đăng chia theo tab trạng thái kèm nút Sửa / Hủy / Xem báo giá. |
| Tạo mới | `backend/src/test/java/com/doan/backend/BaiDangServiceTest.java` | Test JUnit + `MockMvc` kiểm tra QĐ3: chọn loại hàng `LaHangCam = true` bị chặn `400`, điểm lấy trùng điểm giao bị `400`, sửa bài của người khác bị `403`, sửa bài đã `Đã chọn tài xế` bị chặn `400`. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `BaiDangServiceTest` xác minh đủ QĐ3 và state machine bài đăng.
- **Chạy Demo:** Đăng nhập `Khách hàng` → vào `MH05` → thử chọn loại hàng "Hàng cấm" thấy bị chặn ngay → đổi sang "Đồ nội thất", click 2 điểm trên bản đồ Leaflet, nhập 25kg (Xe máy + bật Giao nhanh), upload 1 ảnh → tạo thành công ở trạng thái `Chờ duyệt`.

---

## PHẦN 10: Admin Kiểm duyệt Bài đăng vận chuyển (`MH06` - phần Bài đăng)

- **Tên chức năng:** Admin rà soát hàng đợi bài đăng `Chờ duyệt` để ngăn hàng cấm/thông tin gian lận, chuyển bài hợp lệ sang `Đã duyệt` (lên sàn cho tài xế thấy) hoặc `Từ chối` kèm lý do, tự động ghi `NHATKY` và gửi `THONGBAO` (`MH06`).
- **Bảng CSDL / Màn hình:** `BAIDANG`, `NHATKY`, `THONGBAO` — `MH06`.

### Mô tả chức năng & Workflow chi tiết
Phần này hoàn thiện nửa còn lại của màn hình `MH06` (cùng với Tab Duyệt tài xế ở Phần 8):
- **Kiểm tra chuyển trạng thái hợp lệ:** Chỉ bài đăng đang ở `Chờ duyệt` mới được Admin duyệt/từ chối; nếu khách hàng vừa bấm Hủy bài (`Đã hủy`) trước lúc Admin bấm nút thì hệ thống chặn lại và báo lỗi xung đột trạng thái.
- **Minh bạch lý do:** Nếu chọn `Từ chối`, bắt buộc nhập `LyDoTuChoi` để hiển thị cho Khách hàng biết lý do sửa lại bài.

**Workflow Admin kiểm duyệt bài đăng:**
1. Admin vào `MH06` (Tab 2: Kiểm duyệt bài đăng) → gọi `GET /api/admin/bai-dang?trangThai=Chờ duyệt`.
2. Admin mở xem chi tiết bài đăng (tên hàng, khối lượng, giá mong muốn, tuyến đường lấy/giao, ảnh hàng hóa).
3. Admin bấm **Duyệt** hoặc **Từ chối (nhập lý do)** → Frontend gọi `PATCH /api/admin/bai-dang/{maBD}/duyet`.
4. `AdminBaiDangService` kiểm tra bài đang `Chờ duyệt` → cập nhật `TrangThai` (`Đã duyệt` / `Từ chối`), `NguoiDuyet`, `LyDoTuChoi` → ghi `NHATKY` (`DUYET_BAI_DANG` / `TU_CHOI_BAI_DANG`) → gửi `THONGBAO` tới `MaKH` chủ bài đăng.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/AdminBaiDangService.java` | Service dành cho Admin: `getDanhSachBaiDang(trangThai)` liệt kê bài đăng kèm danh sách ảnh; `duyetBaiDang(maBD, admin, req)` kiểm tra bài phải đang ở `Chờ duyệt`, chuyển sang `Đã duyệt` hoặc `Từ chối` (bắt buộc `lyDoTuChoi`), lưu `nguoiDuyet`, gọi `NhatKyService` và `ThongBaoService`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/AdminBaiDangController.java` | REST Controller kiểm tra quyền Admin, mở `GET /api/admin/bai-dang` và `PATCH /api/admin/bai-dang/{maBD}/duyet`. |
| Sửa | `frontend/src/api/adminApi.js` | Bổ sung các hàm `getPostsByStatus(trangThai)` và `reviewPost(maBD, data)` gọi sang API kiểm duyệt bài đăng. |
| Sửa | `frontend/src/pages/admin/AdminModerationPage.jsx` | Hoàn thiện Tab 2 của `MH06` (Kiểm duyệt bài đăng): hiển thị bảng hàng đợi bài đăng, modal xem ảnh hàng & tuyến đường, nút Duyệt / Từ chối có validate lý do bắt buộc. |
| Tạo mới | `backend/src/test/java/com/doan/backend/AdminBaiDangTest.java` | Test `MockMvc`: duyệt bài `Chờ duyệt` chuyển thành `Đã duyệt` + có `NHATKY` & `THONGBAO`, từ chối thiếu lý do trả `400`, duyệt bài đã bị khách hủy (`Đã hủy`) bị chặn `400`. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `AdminBaiDangTest`.
- **Chạy Demo:** Đăng nhập `Admin` → vào `MH06` Tab Bài đăng → duyệt bài đăng tạo ở Phần 9 → chuyển sang tài khoản `Khách hàng` thấy thông báo bài đã được duyệt và tab trạng thái chuyển sang `Đã duyệt`.

---

## PHẦN 11: Bản tin Đơn hàng & Lọc đơn theo tải trọng cho Tài xế (`MH07`)

- **Tên chức năng:** Hiển thị bản tin các đơn hàng đã được duyệt phù hợp với năng lực phương tiện của từng tài xế (`KhoiLuongKg <= TaiTrongKg` của ít nhất 1 xe tài xế sở hữu), hỗ trợ lọc theo khu vực, loại xe, đơn Giao nhanh và ngày lấy hàng (`MH07`).
- **Bảng CSDL / Màn hình:** `BAIDANG`, `TAIXE`, `XE` — `MH07` (QĐ2, QĐ4).

### Mô tả chức năng & Workflow chi tiết
Phần này giải quyết triệt để vấn đề ghép cung-cầu giữa **1 tài xế có nhiều xe** và **khối lượng đơn hàng tính bằng kg**:
- **Cổng kiểm tra hồ sơ (QĐ2):** Nếu tài khoản Tài xế chưa nộp hồ sơ, đang `Chờ duyệt` hoặc bị `Từ chối`, API trả `403 Forbidden` và UI hiển thị màn hình nhắc hoàn thiện/chờ duyệt hồ sơ tại `MH04`.
- **Lọc tự động theo năng lực xe (QĐ4):** Hệ thống lấy toàn bộ danh sách `XE` thuộc tài xế, tìm `maxTaiTrongKg` và chỉ truy vấn các `BAIDANG` có `TrangThai = 'Đã duyệt'` và `KhoiLuongKg <= maxTaiTrongKg`. Đồng thời gắn kèm danh sách biển số xe của tài xế đủ tải trọng cho từng đơn để dùng ở bước báo giá.
- **Hiển thị thông minh:** Đơn vị trong DB luôn là `kg`, trên UI tự hiển thị `kg` nếu $< 1000\text{kg}$ và quy đổi sang `Tấn` (ví dụ `1.5 Tấn`) nếu $\ge 1000\text{kg}$.

**Workflow Tài xế duyệt bản tin đơn hàng (`MH07`):**
1. Tài xế mở `MH07` (chọn thêm bộ lọc khu vực, loại xe, chỉ xem đơn Giao nhanh, khoảng thời gian nếu cần) → gọi `GET /api/ban-tin`.
2. `BanTinService` kiểm tra `TAIXE.TrangThaiDuyet == 'Đã duyệt'` → lấy toàn bộ `XE` của tài xế → tính `maxTaiTrongKg`.
3. Nếu tài xế chưa đăng ký xe nào, trả danh sách rỗng kèm cảnh báo; ngược lại, truy vấn `BAIDANG` (`Đã duyệt`, `KhoiLuongKg <= maxTaiTrongKg`, thỏa điều kiện lọc) và lọc ra các xe của tài xế đáp ứng từng bài đăng.
4. UI render dạng danh sách thẻ (Card) tối ưu trên Mobile, hiển thị rõ tuyến đường, khối lượng, `GiaMongMuon`, badge `Giao nhanh 1h` (nếu có) và các nút thao tác **Gửi báo giá** / **Nhận đơn ngay** (nối sang Phần 12).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/BanTinFilterRequest.java` | DTO gom các tham số query lọc bản tin: `khuVuc` (tìm theo điểm lấy/giao), `maLoaiXe`, `giaoNhanh` (Boolean), `tuNgay` và `denNgay`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/BanTinService.java` | Service kiểm tra tài xế phải có `TrangThaiDuyet == 'Đã duyệt'` (nếu không ném `403`); lấy danh sách `XE` của tài xế tìm `maxTaiTrongKg`; lọc các `BAIDANG` có `TrangThai == 'Đã duyệt'` và `KhoiLuongKg <= maxTaiTrongKg` kết hợp bộ lọc; trả kèm `xePhuHop` cho từng đơn. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/BanTinController.java` | REST Controller mở `GET /api/ban-tin` nhận query params bind vào `BanTinFilterRequest` và trả danh sách đơn phù hợp tải trọng cho tài xế đang đăng nhập. |
| Tạo mới | `frontend/src/api/banTinApi.js` | Module gọi `GET /api/ban-tin` với các tham số lọc và xử lý lỗi `403` khi tài xế chưa được duyệt hồ sơ. |
| Tạo mới | `frontend/src/pages/driver/DriverFeedPage.jsx` | Màn hình `MH07`: thanh bộ lọc (khu vực, loại xe, toggle Giao nhanh, ngày lấy), danh sách thẻ đơn hàng mobile-friendly tự quy đổi `kg` sang `Tấn` khi $\ge 1000\text{kg}$, hiển thị badge "Giao nhanh" và nút chuyển sang Gửi báo giá / Nhận đơn ngay. |
| Tạo mới | `backend/src/test/java/com/doan/backend/BanTinServiceTest.java` | Test `MockMvc`: tài xế chưa duyệt (`Chờ duyệt`) bị trả `403`; tài xế chỉ có xe máy `30kg` không thấy bài `500kg`; tài xế có xe tải `1500kg` thấy cả bài `20kg` và `500kg`; kiểm tra lọc `giaoNhanh = true` chính xác. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `BanTinServiceTest` xác minh lọc chính xác theo tải trọng và trạng thái duyệt tài xế.
- **Chạy Demo:** Tạo 2 bài đã duyệt (đơn A: 20kg, đơn B: 800kg) → đăng nhập tài xế chỉ có xe máy 30kg vào `MH07` chỉ thấy đơn A → đăng nhập tài xế demo (có cả xe máy & xe tải 1500kg) thấy cả đơn A và đơn B.

---

## PHẦN 12: Báo giá cạnh tranh, Nhận đơn nhanh & Chọn tài xế (`MH08`)

- **Tên chức năng:** Cơ chế khớp đơn lai (Hybrid): (1) **Đấu giá cạnh tranh** — tài xế chọn xe phù hợp và gửi báo giá (`BAOGIA`, hiệu lực `TS09`=24h); (2) **Nhận đơn nhanh** — tài xế bấm "Nhận đơn ngay" theo giá mong muốn; (3) **So sánh & Chọn tài xế** — Khách hàng xem các báo giá kèm số sao đánh giá và chốt 1 tài xế để sinh `CHUYEN` bước 1 (`MH08`).
- **Bảng CSDL / Màn hình:** `BAOGIA`, `BAIDANG`, `CHUYEN`, `LICHSU_TRANGTHAI` — `MH08` (QĐ4).

### Mô tả chức năng & Workflow chi tiết
Phần này hiện thực hóa hai luồng khớp đơn cốt lõi trên cùng một cấu trúc dữ liệu thống nhất (`BAOGIA` → `CHUYEN`):
- **Ràng buộc báo giá (QĐ4):** Mỗi tài xế chỉ được có tối đa **1 báo giá `Còn hiệu lực`** trên 1 bài đăng (nếu muốn đổi giá phải rút lại báo giá cũ trước); xe được chọn (`BienSo`) phải thuộc tài xế đó và có `TaiTrongKg >= KhoiLuongKg`; `TGGiaoDuKien > TGLayDuKien`; `GiaBao > 0`.
- **Đồng nhất Nhận đơn nhanh:** Khi tài xế bấm "Nhận đơn ngay" trên đơn có `GiaMongMuon`, hệ thống tự sinh 1 `BAOGIA` với `GiaBao = BAIDANG.GiaMongMuon` để toàn bộ luồng Chat, Chọn tài xế, Thanh toán Escrow và Chuyến hàng phía sau dùng chung 1 pipeline.
- **Transaction chốt tài xế:** Bảo vệ bằng `@Transactional` tránh trường hợp khách bấm chọn 2 tài xế hoặc 2 tab chọn cùng lúc.

**Workflow Đấu giá / Nhận đơn nhanh → Chốt tài xế (`MH08`):**
1. **Tài xế gửi báo giá (`POST /api/bao-gia`) hoặc Nhận đơn nhanh (`POST /api/bao-gia/nhan-nhanh`):** Chọn `BienSo` đủ tải trọng, nhập `GiaBao` (hoặc lấy `GiaMongMuon`), `TGLayDuKien`, `TGGiaoDuKien` → `BaoGiaService` validate QĐ4, đặt `HieuLucDen = NOW() + TS09 giờ`, lưu `BAOGIA` (`TrangThai = 'Còn hiệu lực'`) và gửi `THONGBAO` cho Chủ hàng. *(Tài xế có thể bấm Rút lại → `TrangThai = 'Rút lại'` nếu khách chưa chọn).*
2. **Khách hàng so sánh báo giá (`GET /api/bai-dang/{maBD}/bao-gia`):** `MH08` hiển thị danh sách tài xế đã báo giá kèm biển số, loại xe, giá báo, thời gian dự kiến và điểm đánh giá sao trung bình. Khách có thể mở chat 1-1 với từng tài xế (Phần 13) trước khi quyết định.
3. **Khách hàng bấm "Chọn tài xế" (`POST /api/bao-gia/{id}/chon`):** Trong `@Transactional`:
   - Kiểm tra `BAIDANG.TrangThai == 'Đã duyệt'` và `BAOGIA` còn hiệu lực.
   - Đổi `BAOGIA` được chọn sang `'Được chọn'`; tự động đổi tất cả `BAOGIA` khác của bài đăng đó sang `'Hết hạn'`.
   - Đổi `BAIDANG.TrangThai` sang `'Đã chọn tài xế'`.
   - Khởi tạo bản ghi `CHUYEN` ở trạng thái bước 1 (`MaTT = 1` — `Đã chọn tài xế`) và ghi mốc đầu tiên vào `LICHSU_TRANGTHAI`.
   - Gửi `THONGBAO` cho tài xế được chọn (và thông báo cho các tài xế khác biết đơn đã chốt) → điều hướng khách sang thanh toán Escrow (`MH11`).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/BaoGia.java` | Entity ánh xạ bảng `BAOGIA` gồm `maBG` (`PK`), FK `baiDang` (`MaBD`), FK `taiXe` (`MaTX`), FK `xe` (`BienSo`), `giaBao` (`BigDecimal > 0`), `tgLayDuKien`, `tgGiaoDuKien`, `hieuLucDen`, `ghiChu` và `trangThai` (`Còn hiệu lực`/`Được chọn`/`Hết hạn`/`Rút lại`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/Chuyen.java` | Entity ánh xạ bảng `CHUYEN` gồm `maChuyen` (`PK`), FK duy nhất `@OneToOne` `baoGia` (`MaBG`), FK `trangThaiChuyen` (`MaTT`), `thoiGianBatDau`, `tgGiaoThucTe`, `tinhTrangHang` (`Nguyên vẹn`/`Hư hỏng`/`Thiếu hàng`), `moTaSuCo`, `khachDaNhan` (`BIT`) và `tgXacNhanNhan`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/LichSuTrangThai.java` | Entity ánh xạ bảng `LICHSU_TRANGTHAI` gồm `maLS` (`PK`), FK `chuyen` (`MaChuyen`), FK `trangThaiChuyen` (`MaTT`) và `thoiGian` (`LocalDateTime`) ghi dấu từng cột mốc của chuyến hàng. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/BaoGiaRepository.java` | Interface JPA định nghĩa `existsByBaiDang_MaBDAndTaiXe_MaTXAndTrangThai(...)` chặn báo giá trùng còn hiệu lực, `findByBaiDang_MaBDOrderByGiaBaoAsc(maBD)` và `findByTaiXe_MaTXOrderByMaBGDesc(maTX)`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/ChuyenRepository.java` | Interface JPA định nghĩa truy vấn chuyến theo `baoGia.maBG`, theo `khachHang` (`baoGia.baiDang.khachHang.maTK`), theo `taiXe` (`baoGia.taiXe.maTK`) và theo `trangThaiChuyen.thuTu`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/LichSuTrangThaiRepository.java` | Interface JPA định nghĩa `findByChuyen_MaChuyenOrderByThoiGianAsc(maChuyen)` lấy timeline tiến độ chuyến. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/BaoGiaRequest.java` | DTO nhận thông tin báo giá từ tài xế gồm `maBD` (`@NotNull`), `bienSo` (`@NotBlank`), `giaBao` (`@Positive`), `tgLayDuKien` (`@Future`), `tgGiaoDuKien` (`@Future`) và `ghiChu`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/BaoGiaService.java` | Service xử lý toàn bộ nghiệp vụ khớp đơn: validate QĐ4 (tài xế `Đã duyệt`, chưa có báo giá `Còn hiệu lực` trên bài, xe thuộc tài xế & `taiTrongKg >= khoiLuongKg`, `tgGiaoDuKien > tgLayDuKien`); `nhanDonNhanh` lấy giá mong muốn; `rutLaiBaoGia`; và `chonTaiXe` (`@Transactional` chốt báo giá + đóng các báo giá khác + sinh `CHUYEN` bước 1 + `LICHSU_TRANGTHAI` + gửi `THONGBAO`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/BaoGiaController.java` | REST Controller mở 5 endpoint: `POST /api/bao-gia`, `POST /api/bao-gia/nhan-nhanh`, `PATCH /api/bao-gia/{id}/rut-lai`, `GET /api/bai-dang/{maBD}/bao-gia`, `POST /api/bao-gia/{id}/chon`. |
| Tạo mới | `frontend/src/api/baoGiaApi.js` | Module gọi API gửi báo giá, nhận đơn nhanh, rút lại báo giá, lấy danh sách báo giá của bài đăng và chọn tài xế. |
| Tạo mới | `frontend/src/pages/shared/QuoteComparePage.jsx` | Màn hình `MH08`: phía Tài xế hiển thị modal chọn xe đủ tải & nhập giá/thời gian hoặc bấm Nhận đơn ngay; phía Khách hàng hiển thị bảng so sánh báo giá (giá, loại xe, thời gian dự kiến, sao trung bình), nút mở Chat 1-1 và nút "Chọn tài xế". |
| Tạo mới | `backend/src/test/java/com/doan/backend/BaoGiaServiceTest.java` | Test `MockMvc`: tài xế gửi 2 báo giá còn hiệu lực trên cùng 1 bài bị chặn `400`, chọn xe tải trọng nhỏ hơn hàng bị chặn `400`, khách chọn 1 báo giá tự động chuyển các báo giá khác sang `Hết hạn` và tạo đúng 1 `CHUYEN` ở bước 1. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `BaoGiaServiceTest` kiểm tra trọn vẹn QĐ4 và transaction chọn tài xế.
- **Chạy Demo:** Tài xế gửi báo giá trên đơn A (thử gửi lần 2 bị chặn) → Khách hàng vào `MH08` xem bảng báo giá → bấm **Chọn tài xế** → kiểm tra bài đăng chuyển `Đã chọn tài xế` và sinh chuyến bước 1.

---

## PHẦN 13: Chat thương lượng 1-1 theo Báo giá (`MH09`)

- **Tên chức năng:** Hệ thống nhắn tin thương lượng 1-1 giữa Chủ hàng và từng Tài xế, gắn chặt theo bộ `(MaBD, MaBG, MaNguoiNhan)` để tách biệt hoàn toàn từng hội thoại và cập nhật tin mới qua HTTP Polling 3 giây (`MH09`).
- **Bảng CSDL / Màn hình:** `TINNHAN` — `MH09`.

### Mô tả chức năng & Workflow chi tiết
Phần này giải quyết lỗi thiết kế cũ khi nhiều tài xế cùng báo giá trên 1 bài đăng dễ bị trộn chung tin nhắn:
- **Cô lập hội thoại 1-1:** Mỗi bản ghi `TINNHAN` lưu cả `MaBD`, `MaBG`, `MaNguoiGui`, `MaNguoiNhan`. Nhờ đó, trên cùng `MaBD`, cuộc trò chuyện giữa Khách hàng và Tài xế A tách biệt hoàn toàn với cuộc trò chuyện giữa Khách hàng và Tài xế B.
- **Bảo mật quyền đọc/gửi:** `TinNhanService` xác minh người đang đăng nhập chỉ được xem và gửi tin nhắn trong các cặp mà mình là `Chủ hàng của MaBD` hoặc `Tài xế của MaBG` đó; tài xế ngoài cuộc bị chặn `403`.

**Workflow Chat thương lượng 1-1 (`MH09`):**
1. Từ bảng so sánh báo giá (`MH08`) hoặc chi tiết đơn, Khách hàng bấm **Chat với tài xế** (hoặc Tài xế bấm **Nhắn tin cho chủ hàng**) → mở `MH09` với cặp `(maBD, maBG, doiTacId)`.
2. Frontend gọi `GET /api/tin-nhan?maBD=&maBG=&doiTacId=` tải lịch sử tin nhắn sắp theo `ThoiGian` tăng dần và thiết lập `setInterval` mỗi 3 giây lấy tin nhắn mới (tự động cuộn xuống cuối khung chat khi có tin mới).
3. Khi người dùng gửi tin nhắn → gọi `POST /api/tin-nhan` → `TinNhanService` kiểm tra quyền tham gia, lưu bản ghi `TINNHAN` và gửi 1 `THONGBAO` (`TIN_NHAN_MOI`) cho `MaNguoiNhan`.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/TinNhan.java` | Entity ánh xạ bảng `TINNHAN` gồm `maTN` (`PK`), FK `baiDang` (`MaBD`), FK `baoGia` (`MaBG`, nullable để hỗ trợ chat trước/trong báo giá), FK `nguoiGui` (`MaNguoiGui`), FK `nguoiNhan` (`MaNguoiNhan`), `noiDung` và `thoiGian`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/TinNhanRepository.java` | Interface JPA với câu JPQL truy vấn tin nhắn 2 chiều giữa `(userA, userB)` gắn đúng `(maBD, maBG)` sắp xếp tăng dần theo `thoiGian`, kèm query lấy danh sách hội thoại gần nhất của user. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/TinNhanRequest.java` | DTO gửi tin nhắn gồm `maBD` (`@NotNull`), `maBG` (nullable), `maNguoiNhan` (`@NotNull`) và `noiDung` (`@NotBlank`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/TinNhanService.java` | Service kiểm tra tính hợp lệ của cặp giao tiếp (phải là Chủ hàng của `MaBD` và Tài xế liên quan đến `MaBG`, chặn người thứ ba `403`), lưu `TINNHAN` và gửi `THONGBAO` cho người nhận. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/TinNhanController.java` | REST Controller mở `GET /api/tin-nhan?maBD=&maBG=&doiTacId=`, `GET /api/tin-nhan/hoi-thoai` và `POST /api/tin-nhan`. |
| Tạo mới | `frontend/src/api/tinNhanApi.js` | Module gọi API lấy danh sách hội thoại, lấy luồng tin nhắn 1-1 và gửi tin nhắn mới. |
| Tạo mới | `frontend/src/pages/shared/ChatPage.jsx` | Màn hình `MH09`: chia 2 vùng — cột trái liệt kê các hội thoại theo đơn/báo giá, cột phải là khung chat 1-1 chạy HTTP Polling 3 giây, tự cuộn xuống tin nhắn mới nhất và hỗ trợ gửi bằng phím Enter. |
| Tạo mới | `backend/src/test/java/com/doan/backend/TinNhanServiceTest.java` | Test `MockMvc`: Khách và Tài xế A nhắn tin qua lại theo `maBG_A` thành công; Tài xế B cố đọc hoặc gửi tin vào `maBG_A` bị chặn `403`, đảm bảo tách biệt hoàn toàn hai luồng chat. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `TinNhanServiceTest` xác minh cách ly dữ liệu chat giữa nhiều tài xế.
- **Chạy Demo:** Mở 2 cửa sổ trình duyệt (1 Khách hàng, 1 Tài xế) cùng vào `MH09` của 1 báo giá → gửi tin qua lại → tin nhắn hiện sau tối đa 3 giây mà không cần tải lại trang.

---

## PHẦN 14: Thanh toán giữ tiền trung gian Escrow (`MH11`)

- **Tên chức năng:** Cổng thanh toán Escrow 100% giả lập (VNPay / MoMo / QR) cho Khách hàng nạp tiền cước trước khi chuyến hàng bắt đầu, tính chuẩn `TongTien = GiaBao + PhiDichVuThem` và lưu `GIAODICH` ở trạng thái `Đang giữ trung gian` (`MH11`).
- **Bảng CSDL / Màn hình:** `GIAODICH`, `CHUYEN`, `THONGBAO` — `MH11`.

### Mô tả chức năng & Workflow chi tiết
Phần này hiện thực hóa bước 1 trong luồng tiền trung gian Escrow để bảo vệ quyền lợi cả hai bên:
- **Công thức tính tiền:** `TongTien = BAOGIA.GiaBao + BAIDANG.PhiDichVuThem` (lưu cứng vào `GIAODICH.SoTien`).
- **Chống thanh toán trùng & Sai chủ sở hữu:** Chỉ chính `MaKH` chủ chuyến mới được thanh toán; nếu chuyến đã có giao dịch `Đang giữ trung gian` / `Đã giải ngân` thì chặn thanh toán lại; nếu lần trước `Thất bại` thì cho phép thử thanh toán lại.
- **Mô phỏng cổng thanh toán:** Hỗ trợ chọn `VNPay`, `MoMo`, `QR` và cờ `moPhongThatBai` để kiểm thử cả nhánh thành công lẫn nhánh thất bại; sinh mã giao dịch cổng duy nhất (`MaGDCong` kiểu `VNP2026...`) dùng cho bảng đối soát ở Phần 20.

**Workflow Thanh toán Escrow (`MH11`):**
1. Ngay sau khi Khách chọn tài xế (`CHUYEN` ở bước 1), hệ thống dẫn Khách tới `MH11` → gọi `GET /api/thanh-toan/chuyen/{maChuyen}` hiển thị hóa đơn chi tiết (`GiaBao`, `PhiDichVuThem`, `TongTien`).
2. Khách chọn phương thức (`VNPay` / `MoMo` / `QR`) và bấm **Thanh toán ngay** → gọi `POST /api/thanh-toan/escrow`.
3. `ThanhToanService` kiểm tra quyền chủ đơn, kiểm tra chưa thanh toán thành công trước đó, tính `TongTien` và sinh `MaGDCong`:
   - **Nếu thành công:** Lưu `GIAODICH` với `TrangThai = 'Đang giữ trung gian'`, gửi `THONGBAO` cho Tài xế báo "Khách đã thanh toán Escrow, bạn có thể bắt đầu chuyến".
   - **Nếu giả lập thất bại:** Lưu `GIAODICH` với `TrangThai = 'Thất bại'` và trả thông báo để Khách chọn thanh toán lại.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/GiaoDich.java` | Entity ánh xạ bảng `GIAODICH` gồm `maGD` (`PK`), FK `chuyen` (`MaChuyen`), `maGDCong` (mã tham chiếu cổng thanh toán), `soTien` (`BigDecimal > 0`), `phuongThuc`, `trangThai` (`Chờ thanh toán`/`Đang giữ trung gian`/`Thất bại`/`Đã giải ngân`/`Đã hoàn tiền`), `thoiGian`, `hoaHong` và `tienGiaiNgan` (lưu cứng khi giải ngân). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/GiaoDichRepository.java` | Interface JPA định nghĩa `findTopByChuyen_MaChuyenOrderByThoiGianDesc(maChuyen)`, `existsByChuyen_MaChuyenAndTrangThaiIn(...)`, `findByMaGDCong(String)` và các query thống kê theo khoảng thời gian cho Phần 20. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/ThanhToanRequest.java` | DTO nhận yêu cầu thanh toán gồm `maChuyen` (`@NotNull`), `phuongThuc` (`VNPay`/`MoMo`/`QR`) và cờ boolean `moPhongThatBai` (mặc định `false`) để demo kịch bản cổng lỗi. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ThanhToanService.java` | Service xử lý thanh toán Escrow: kiểm tra đúng `MaKH` sở hữu chuyến, chặn thanh toán trùng khi đã `Đang giữ trung gian`, tính `TongTien = GiaBao + PhiDichVuThem`, sinh `MaGDCong` duy nhất, lưu `GIAODICH` và gửi `THONGBAO` mở khóa chuyến cho Tài xế. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/ThanhToanController.java` | REST Controller mở `GET /api/thanh-toan/chuyen/{maChuyen}` (xem hóa đơn & trạng thái giao dịch), `POST /api/thanh-toan/escrow` và `GET /api/thanh-toan/lich-su` (lịch sử giao dịch của khách hàng). |
| Tạo mới | `frontend/src/api/thanhToanApi.js` | Module gọi API lấy tóm tắt thanh toán chuyến, thực hiện thanh toán Escrow và xem lịch sử giao dịch. |
| Tạo mới | `frontend/src/pages/customer/EscrowPaymentPage.jsx` | Màn hình `MH11`: hiển thị tóm tắt đơn hàng, bảng tính `Giá báo + Phí giao nhanh = Tổng tiền`, chọn phương thức VNPay/MoMo/QR, nút Thanh toán thành công & nút Thử mô phỏng lỗi, kèm lịch sử giao dịch. |
| Tạo mới | `backend/src/test/java/com/doan/backend/ThanhToanServiceTest.java` | Test `MockMvc`: tính chuẩn `TongTien = GiaBao + PhiDichVuThem`, thanh toán thành công lưu `Đang giữ trung gian`, bấm thanh toán lần 2 bị chặn `400`, giả lập thất bại lưu `Thất bại` và cho phép thanh toán lại thành công. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `ThanhToanServiceTest`.
- **Chạy Demo:** Từ chuyến bước 1 tạo ở Phần 12 → Khách hàng vào `MH11` → chọn `VNPay` → bấm **Thanh toán giữ tiền trung gian** → thấy trạng thái đổi sang `Đang giữ trung gian` và Tài xế nhận thông báo "Khách đã thanh toán, có thể bắt đầu chuyến".

---

## PHẦN 15: Thực hiện Chuyến hàng tuần tự 5 bước, Ảnh giao hàng & Tự động xác nhận (`MH10`)

- **Tên chức năng:** Máy trạng thái chuyến hàng bắt buộc đi tuần tự từng bước `1 → 2 → 3 → 4 → 5` (chặn nhảy cóc), lưu nhật ký thời gian `LICHSU_TRANGTHAI`, bắt buộc ảnh giao hàng (`ANH_GIAO`) và tình trạng hàng ở bước 4, cùng Scheduler tự động xác nhận hoàn thành sau `TS03` (24 giờ) (`MH10`).
- **Bảng CSDL / Màn hình:** `CHUYEN`, `LICHSU_TRANGTHAI`, `ANH_GIAO` — `MH10` (QĐ5).

### Mô tả chức năng & Workflow chi tiết
Phần này đảm bảo toàn bộ vòng đời thực hiện chuyến hàng minh bạch, không thể gian lận thứ tự:
- **Khóa bước 1 → 2 bằng Escrow:** Tài xế chỉ bấm được "Bắt đầu chuyến" (chuyển sang bước 2) khi `GIAODICH` của chuyến đã ở trạng thái `Đang giữ trung gian`.
- **Ép tuần tự nghiêm ngặt:** Mọi lần chuyển trạng thái phải thỏa `ThuTu_moi == ThuTu_hien_tai + 1`; mỗi lần chuyển tự động ghi thêm 1 dòng `LICHSU_TRANGTHAI` để đối chiếu thời gian thực tế.
- **Bằng chứng giao hàng (Bước 4):** Tài xế bắt buộc upload ít nhất 1 ảnh vào `ANH_GIAO`, chọn `TinhTrangHang` (`Nguyên vẹn` / `Hư hỏng` / `Thiếu hàng`); nếu chọn `Hư hỏng` hoặc `Thiếu hàng` thì bắt buộc nhập `MoTaSuCo`.
- **Tự động xác nhận (QĐ5):** `AutoConfirmTripScheduler` chạy định kỳ mỗi 5 phút, tìm các chuyến đang ở bước 4 đã quá `TS03` (24 giờ) tính từ `TGGiaoThucTe` mà chưa có khiếu nại đang mở → tự động chuyển sang bước 5 (`Hoàn thành`).

**Workflow 5 bước thực hiện chuyến hàng (`MH10`):**
1. **Bước 1 (`Đã chọn tài xế`):** Cả Khách & Tài xế xem chi tiết chuyến (`GET /api/chuyen/{id}`). Nếu chưa thanh toán Escrow, nút "Bắt đầu chuyến" bị khóa.
2. **Bước 2 (`Đang đến lấy hàng`):** Tài xế bấm "Bắt đầu chuyến" (`PATCH /api/chuyen/{id}/buoc-tiep-theo`) → kiểm tra Escrow OK → ghi `ThoiGianBatDau = NOW()`, cập nhật `MaTT = 2`, ghi `LICHSU_TRANGTHAI`, gửi `THONGBAO` cho Khách (và mở quyền gửi tọa độ GPS ở Phần 16).
3. **Bước 3 (`Đang vận chuyển`):** Tài xế đã nhận hàng và bấm "Đã lấy hàng, bắt đầu giao" → cập nhật `MaTT = 3`, ghi `LICHSU_TRANGTHAI`.
4. **Bước 4 (`Đã giao`):** Tài xế upload ảnh bằng chứng (`/api/files/upload` với `folder=deliveries`), chọn `TinhTrangHang` → bấm "Xác nhận đã giao" → lưu `ANH_GIAO`, ghi `TGGiaoThucTe = NOW()`, cập nhật `MaTT = 4`, gửi `THONGBAO` nhắc Khách kiểm tra hàng trong `TS03` (24h).
5. **Bước 5 (`Hoàn thành`):** Khách xem ảnh giao hàng và bấm "Xác nhận đã nhận hàng" (`POST /api/chuyen/{id}/xac-nhan-nhan`) — hoặc `AutoConfirmTripScheduler` tự kích hoạt sau 24h nếu không có khiếu nại → đặt `KhachDaNhan = true`, `TGXacNhanNhan = NOW()`, `MaTT = 5`, ghi `LICHSU_TRANGTHAI` (và kích hoạt giải ngân tự động ở Phần 17).

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/AnhGiao.java` | Entity ánh xạ bảng `ANH_GIAO` gồm `maAnh` (`PK`, `IDENTITY`), quan hệ `@ManyToOne` `chuyen` (FK `MaChuyen`) và `duongDan` (URL ảnh chụp lúc giao hàng). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/AnhGiaoRepository.java` | Interface JPA định nghĩa `findByChuyen_MaChuyen(Integer)` lấy toàn bộ ảnh bàn giao hàng hóa để hiển thị cho Khách hàng và Admin đối chiếu. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/CapNhatTrangThaiChuyenRequest.java` | DTO truyền thông tin khi tài xế chuyển bước gồm `thuTuMucTieu` (tùy chọn kiểm tra chéo), `tinhTrangHang`, `moTaSuCo` và `danhSachAnh` (bắt buộc khi chuyển sang bước 4 `Đã giao`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ChuyenService.java` | Service điều phối máy trạng thái 5 bước: kiểm tra quyền (chỉ tài xế của chuyến được tiến bước 1→4; chỉ khách hàng hoặc scheduler được lên bước 5), ép điều kiện đã thanh toán Escrow trước bước 2, ép tuần tự `ThuTu + 1`, lưu `ANH_GIAO` + `LICHSU_TRANGTHAI` và gửi `THONGBAO`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/scheduler/AutoConfirmTripScheduler.java` | Component chạy định kỳ (`@Scheduled(fixedRate = 300000)`) quét các chuyến ở bước 4 có `tgGiaoThucTe + TS03 giờ <= NOW()` và chưa bị khiếu nại đóng băng → tự động xác nhận lên bước 5 (`Hoàn thành`). |
| Sửa | `backend/src/main/java/com/doan/backend/BackendApplication.java` | Gắn annotation `@EnableScheduling` lên class chính để Spring Boot kích hoạt `AutoConfirmTripScheduler`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/ChuyenController.java` | REST Controller mở 4 endpoint: `GET /api/chuyen/cua-toi` (danh sách chuyến theo vai trò), `GET /api/chuyen/{id}` (chi tiết + timeline + ảnh giao), `PATCH /api/chuyen/{id}/buoc-tiep-theo` (tài xế chuyển bước), `POST /api/chuyen/{id}/xac-nhan-nhan` (khách xác nhận nhận hàng). |
| Tạo mới | `frontend/src/api/chuyenApi.js` | Module gọi API lấy danh sách chuyến, chi tiết chuyến, chuyển bước tiếp theo và xác nhận nhận hàng. |
| Tạo mới | `frontend/src/pages/shared/TripTrackingPage.jsx` | Màn hình `MH10`: thanh tiến trình 5 bước kèm mốc thời gian `LICHSU_TRANGTHAI`, nút thao tác theo vai trò và trạng thái (khóa nếu chưa Escrow), form upload ảnh giao hàng & chọn tình trạng hàng bước 4 cho Tài xế, gallery ảnh giao & nút "Xác nhận đã nhận hàng" cho Khách hàng. |
| Tạo mới | `backend/src/test/java/com/doan/backend/ChuyenServiceTest.java` | Test `MockMvc`: bắt đầu chuyến khi chưa thanh toán Escrow bị chặn `400`; nhảy cóc bước 1→3 bị `400`; chuyển bước 4 không có ảnh bị `400`; chọn `Hư hỏng` thiếu mô tả sự cố bị `400`; chạy tuần tự 1→2→3→4→5 ghi đủ 5 mốc trong `LICHSU_TRANGTHAI`. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `ChuyenServiceTest` kiểm tra toàn bộ máy trạng thái 5 bước.
- **Chạy Demo:** Tài xế bấm lần lượt **Bắt đầu chuyến** (2) → **Đã lấy hàng** (3) → **Đã giao** kèm tải ảnh giao hàng (4) → Khách hàng xem ảnh giao hàng và bấm **Xác nhận đã nhận hàng** (5) → xem bảng `LICHSU_TRANGTHAI` ghi đủ 5 mốc thời gian.

---

## PHẦN 16: Theo dõi GPS thời gian thực trên Bản đồ Leaflet (`MH10` - Bản đồ)

- **Tên chức năng:** Phát và lưu tọa độ GPS của tài xế trong khi thực hiện chuyến hàng (bước 2–3), hỗ trợ cả GPS trình duyệt lẫn chế độ **Mô phỏng di chuyển GPS** để demo trực quan trên bản đồ Leaflet qua HTTP Polling 3 giây (`MH10`).
- **Bảng CSDL / Màn hình:** `VITRI`, `CHUYEN` — `MH10`.

### Mô tả chức năng & Workflow chi tiết
Phần này tích hợp bản đồ theo dõi hành trình trực tiếp vào màn hình `MH10`:
- **Điều kiện ghi tọa độ:** Chỉ tài xế phụ trách chuyến và chỉ khi chuyến đang ở bước 2 (`Đang đến lấy hàng`) hoặc bước 3 (`Đang vận chuyển`) mới được phép gửi tọa độ vào bảng `VITRI`; chuyến ở bước 1, 4, 5 hoặc đã hủy sẽ bị chặn.
- **Lộ trình + Vị trí mới nhất:** API `GET` trả về cả điểm hiện tại (để đặt icon xe) và danh sách các điểm lịch sử (để vẽ đường Polyline lộ trình thực tế đã đi) song song với điểm lấy và điểm giao gốc.

**Workflow Phát & Theo dõi GPS (`MH10`):**
1. Khi chuyến ở bước 2 hoặc 3, giao diện Tài xế kích hoạt gửi vị trí:
   - *Chế độ thực:* Đọc `navigator.geolocation.getCurrentPosition` định kỳ mỗi 3 giây.
   - *Chế độ mô phỏng demo:* Bấm nút **Mô phỏng di chuyển GPS** để tự động nội suy tọa độ dịch chuyển dần từ `ToaDoLay` tới `ToaDoGiao` và gọi `POST /api/chuyen/{maChuyen}/vi-tri`.
2. `ViTriService` xác minh đúng tài xế và bước 2–3 → lưu `KinhDo`, `ViDo`, `ThoiGian` vào `VITRI`.
3. Ở phía Khách hàng (hoặc Admin), `LiveTrackingMap` trên `MH10` polling `GET /api/chuyen/{maChuyen}/vi-tri` mỗi 3 giây → tự động cập nhật vị trí marker xe tài xế và kéo dài đường polyline hành trình trên bản đồ Leaflet.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/ViTri.java` | Entity ánh xạ bảng `VITRI` gồm `maVT` (`PK`, `IDENTITY`), FK `chuyen` (`MaChuyen`), `kinhDo` (`Double`), `viDo` (`Double`) và `thoiGian` (`LocalDateTime`) ghi dấu từng điểm GPS tài xế phát lên. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/ViTriRepository.java` | Interface JPA định nghĩa `findByChuyen_MaChuyenOrderByThoiGianAsc(maChuyen)` trả toàn bộ đường đi và `findTopByChuyen_MaChuyenOrderByThoiGianDesc(maChuyen)` lấy tọa độ mới nhất của tài xế. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/ViTriRequest.java` | DTO nhận tọa độ gồm `kinhDo` (`@NotNull`, hợp lệ `[-180..180]`) và `viDo` (`@NotNull`, hợp lệ `[-90..90]`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ViTriService.java` | Service kiểm tra chỉ tài xế của chuyến và chỉ khi `thuTu` là `2` hoặc `3` mới được ghi `VITRI`; hàm đọc trả về DTO gồm `viTriHienTai`, `loTrinh` (list tọa độ) và `toaDoLay`/`toaDoGiao` (chỉ cho Khách hàng/Tài xế/Admin liên quan xem). |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/ViTriController.java` | REST Controller mở `POST /api/chuyen/{maChuyen}/vi-tri` (Tài xế phát GPS) và `GET /api/chuyen/{maChuyen}/vi-tri` (Khách hàng/Admin lấy vị trí mới nhất & đường đi). |
| Tạo mới | `frontend/src/components/Map/LiveTrackingMap.jsx` | Component Leaflet chuyên dụng hiển thị: marker Điểm lấy, marker Điểm giao, icon xe tải/xe máy tại `viTriHienTai`, đường Polyline nối các điểm `VITRI` đã đi và tự động `setInterval` 3 giây gọi API cập nhật khi chuyến đang chạy. |
| Sửa | `frontend/src/pages/shared/TripTrackingPage.jsx` | Nhúng `LiveTrackingMap` vào màn hình `MH10`; ở giao diện Tài xế khi chuyến ở bước 2–3 bổ sung nút "Bật phát GPS thực" (`navigator.geolocation`) và nút "Mô phỏng di chuyển GPS" nội suy từng bước từ điểm lấy đến điểm giao. |
| Tạo mới | `backend/src/test/java/com/doan/backend/ViTriServiceTest.java` | Test `MockMvc`: ghi tọa độ khi chuyến ở bước 2 thành công `200`, ghi khi chuyến ở bước 1 hoặc đã hoàn thành bị chặn `400`, người lạ đọc vị trí chuyến bị `403`, `GET` trả đúng điểm mới nhất. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `ViTriServiceTest`.
- **Chạy Demo:** Mở 2 tab (Tài xế & Khách hàng) cùng xem `MH10` của 1 chuyến đang ở bước 3 → Tài xế bấm **Mô phỏng di chuyển GPS** → bên tab Khách hàng thấy biểu tượng xe tự động trượt dần từ Điểm lấy tới Điểm giao trên bản đồ Leaflet.

---

## PHẦN 17: Ví Tài xế, Tự động Giải ngân Hoa hồng & Rút tiền (`MH12`)

- **Tên chức năng:** Tự động tính hoa hồng (`TS01`=10%) và giải ngân tiền vào ví tài xế (`VI`) kèm sao kê (`GIAODICH_VI`) ngay khi chuyến hoàn thành không khiếu nại; giao diện Ví tài xế xem thu nhập, tạo lệnh rút tiền (`RUTTIEN`) theo QĐ9 và luồng Admin duyệt chi (`MH12`).
- **Bảng CSDL / Màn hình:** `VI`, `GIAODICH_VI`, `RUTTIEN`, `GIAODICH`, `NGANHANG`, `LOAIGDVI` — `MH12` (QĐ8, QĐ9).

### Mô tả chức năng & Workflow chi tiết
Phần này hoàn tất vòng lặp tài chính của Escrow và quản lý dòng tiền của Tài xế:
- **Lưu cứng dữ liệu tài chính (QĐ8):** Tại thời điểm giải ngân, hệ thống đọc `TS01` từ `THAMSO`, tính $\text{HoaHong} = \text{TongTien} \times \frac{\text{TS01}}{100}$ và $\text{TienGiaiNgan} = \text{TongTien} - \text{HoaHong}$, rồi **lưu cứng** 2 con số này vào `GIAODICH` để nếu sau này Admin có đổi `TS01` thì lịch sử giao dịch cũ không bị biến động.
- **Chống giải ngân trùng & Khóa âm số dư:** Kiểm tra `GIAODICH.TrangThai == 'Đang giữ trung gian'` và không có khiếu nại đang mở trước khi cộng ví; `VI.SoDu` luôn $\ge 0$.
- **Quy tắc rút tiền (QĐ9):** `SoTien >= TS06` (100.000đ), `SoTien <= VI.SoDu`, `TenChuTK` phải khớp tên tài xế trên `TAIKHOAN` (so sánh chuẩn hóa không phân biệt hoa thường/khoảng trắng dư).

**Workflow 1 — Giải ngân tự động (Bước 5 chuyến hàng):**
1. Khi `ChuyenService` (hoặc `AutoConfirmTripScheduler`) đưa chuyến lên bước 5 (`Hoàn thành`) và xác nhận không có `KHIEUNAI` đang chờ xử lý, hệ thống gọi `viService.giaiNganChoTaiXe(maChuyen)` trong `@Transactional`.
2. `ViService` đọc `TS01`, tính & lưu cứng `HoaHong`, `TienGiaiNgan`, đổi `GIAODICH.TrangThai = 'Đã giải ngân'`.
3. Tìm (hoặc tự khởi tạo nếu chưa có) ví `VI` của `MaTX`, cộng `SoDu += TienGiaiNgan`, ghi 1 dòng sao kê `GIAODICH_VI` (loại `Giải ngân`, dấu `+1`, lưu `SoDuSau`) và gửi `THONGBAO` báo biến động số dư cho tài xế.

**Workflow 2 — Tạo lệnh rút tiền & Admin duyệt chi (`MH12`):**
1. Tài xế vào `MH12` xem số dư khả dụng, biểu đồ thu nhập, bảng sao kê → điền form rút tiền (`MaNH`, `SoTaiKhoan`, `TenChuTK`, `SoTien`) → gọi `POST /api/vi/rut-tien`.
2. `ViService` validate QĐ9 → trừ tạm `VI.SoDu -= SoTien` ngay để tránh rút trùng vượt số dư → ghi `GIAODICH_VI` (`Rút tiền`, dấu `-1`) → tạo bản ghi `RUTTIEN` (`TrangThai = 'Chờ xử lý'`).
3. Admin kiểm tra lệnh rút (`PATCH /api/admin/rut-tien/{maRT}`):
   - **Nếu `Hoàn tất`:** Cập nhật `RUTTIEN.TrangThai = 'Hoàn tất'`, ghi `NHATKY`, gửi `THONGBAO`.
   - **Nếu `Từ chối`:** Cập nhật `RUTTIEN.TrangThai = 'Từ chối'`, hoàn trả lại `SoTien` vào `VI.SoDu` và ghi sao kê `Hoàn tiền` (+1) để cân bằng sổ cái.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/Vi.java` | Entity ánh xạ bảng `VI` dùng shared primary key `maTK` (`@OneToOne @MapsId` trỏ `TAIKHOAN`) và cột `soDu` (`DECIMAL(18,2)`, luôn $\ge 0$, mặc định `0`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/GiaoDichVi.java` | Entity ánh xạ bảng `GIAODICH_VI` gồm `maGDV` (`PK`), FK `vi` (`MaTK`), FK `chuyen` (`MaChuyen`, nullable với giao dịch rút tiền), FK `loaiGdVi` (`MaLoaiGD`), `soTien`, `soDuSau` (ảnh chụp số dư ngay sau giao dịch), `noiDung` và `thoiGian`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/RutTien.java` | Entity ánh xạ bảng `RUTTIEN` gồm `maRT` (`PK`), FK `vi` (`MaTK`), FK `nganHang` (`MaNH`), `soTaiKhoan`, `tenChuTK`, `soTien`, `trangThai` (`Chờ xử lý`/`Hoàn tất`/`Từ chối`) và `thoiGianYC`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/ViRepository.java` | Interface JPA quản lý bảng `VI`, hỗ trợ khóa bi quan `@Lock(LockModeType.PESSIMISTIC_WRITE)` khi cộng/trừ số dư để tránh race condition. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/GiaoDichViRepository.java` | Interface JPA định nghĩa `findByVi_MaTKOrderByThoiGianDesc(maTK)` lấy sao kê ví và query tổng hợp thu nhập theo ngày/tháng. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/RutTienRepository.java` | Interface JPA định nghĩa `findByVi_MaTKOrderByThoiGianYCDesc(maTK)` và `findByTrangThaiOrderByThoiGianYCAsc(trangThai)` cho Admin duyệt chi. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/RutTienRequest.java` | DTO tạo lệnh rút tiền gồm `maNH` (`@NotNull`), `soTaiKhoan` (`@NotBlank`), `tenChuTK` (`@NotBlank`) và `soTien` (`@Positive`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/ViService.java` | Service tài chính chạy trong `@Transactional`: `giaiNganChoTaiXe(maChuyen)` đọc `TS01`, lưu cứng `HoaHong` & `TienGiaiNgan` vào `GIAODICH`, cộng ví & ghi `GIAODICH_VI`; `taoLenhRutTien` kiểm tra QĐ9 (`SoTien >= TS06`, `<= SoDu`, `TenChuTK` khớp tên tài xế), trừ ví + tạo `RUTTIEN`; `adminXuLyRutTien` duyệt `Hoàn tất` hoặc `Từ chối` (hoàn tiền lại vào ví). |
| Sửa | `backend/src/main/java/com/doan/backend/service/ChuyenService.java` | Tích hợp gọi `viService.giaiNganChoTaiXe(maChuyen)` ngay sau khi chuyến chuyển lên bước 5 (`Hoàn thành`) và kiểm tra không có khiếu nại đang mở. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/ViController.java` | REST Controller mở `GET /api/vi` (xem số dư & thống kê thu nhập), `GET /api/vi/sao-ke`, `GET /api/vi/rut-tien`, `POST /api/vi/rut-tien` (Tài xế) và `GET /api/admin/rut-tien`, `PATCH /api/admin/rut-tien/{maRT}` (Admin). |
| Tạo mới | `frontend/src/api/viApi.js` | Module gọi API số dư ví, sao kê biến động, tạo lệnh rút tiền và duyệt lệnh rút tiền. |
| Tạo mới | `frontend/src/pages/driver/DriverWalletPage.jsx` | Màn hình `MH12`: thẻ hiển thị số dư khả dụng, biểu đồ thu nhập, bảng lịch sử sao kê `GIAODICH_VI` (phân biệt màu `+` xanh / `-` đỏ), form gửi yêu cầu rút tiền kèm bảng theo dõi trạng thái các lệnh `RUTTIEN`. |
| Tạo mới | `backend/src/test/java/com/doan/backend/ViServiceTest.java` | Test `MockMvc`: chuyến 500.000đ hoàn thành tính `hoaHong = 50.000đ`, ví tăng `450.000đ`; rút `50.000đ < TS06` bị chặn `400`; rút quá số dư bị chặn `400`; `tenChuTK` khác tên tài xế bị chặn `400`; Admin từ chối lệnh rút thì số dư ví được cộng trả lại chính xác. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `ViServiceTest` kiểm tra chính xác đến từng đồng số dư và QĐ8, QĐ9.
- **Chạy Demo:** Hoàn thành 1 chuyến cước 500.000đ → Tài xế mở `MH12` thấy số dư `+450.000đ` và 1 dòng sao kê `Giải ngân` → thử rút 50.000đ bị báo lỗi tối thiểu 100.000đ → rút 200.000đ thành công, số dư còn 250.000đ.

---

## PHẦN 18: Hủy chuyến, Tính phí hủy & Tự động khóa Tài xế vi phạm (QĐ6)

- **Tên chức năng:** Xử lý hủy chuyến đang diễn ra (bước 1–3) với 3 kịch bản tính phí hủy/hoàn tiền Escrow và cơ chế đếm số lần tài xế hủy chuyến trong `TS12` (30 ngày) để tự động khóa tài khoản khi đạt ngưỡng `TS11` (3 lần) theo QĐ6.
- **Bảng CSDL / Màn hình:** `HUYCHUYEN`, `CHUYEN`, `GIAODICH`, `VI`, `GIAODICH_VI`, `TAIKHOAN`, `NHATKY` — tích hợp vào `MH10`.

### Mô tả chức năng & Workflow chi tiết
Phần này bảo vệ tính công bằng khi một trong hai bên hủy chuyến giữa chừng:
- **Giới hạn trạng thái được hủy:** Chỉ cho phép hủy khi chuyến đang ở bước 1 (`Đã chọn tài xế`), bước 2 (`Đang đến lấy hàng`) hoặc bước 3 (`Đang vận chuyển`); khi tài xế đã báo `Đã giao` (bước 4) hoặc `Hoàn thành` (bước 5) thì **khóa nút hủy** (nếu có vấn đề ở bước 4 phải đi qua luồng Khiếu nại ở Phần 19).
- **3 nhánh xử lý tài chính & kỷ luật (QĐ6):**
  1. **Khách hủy ở bước 1 (chưa bắt đầu):** `PhiHuy = 0`, hoàn 100% tiền Escrow cho khách (`GIAODICH.TrangThai = 'Đã hoàn tiền'`, nếu đã thanh toán).
  2. **Khách hủy ở bước 2 hoặc 3 (tài xế đã di chuyển):** $\text{PhiHuy} = \text{TongTien} \times \frac{\text{TS02}}{100}$ (20%). Cộng `PhiHuy` vào `VI.SoDu` của tài xế kèm sao kê `Phí hủy nhận được` (+1), phần còn lại (80%) hoàn cho khách.
  3. **Tài xế hủy ở bước 1, 2 hoặc 3:** `PhiHuy = 0`, hoàn 100% cho khách. Hệ thống đếm tổng số lần tài xế tự hủy trong `TS12` (30 ngày) gần nhất: nếu $\ge$ `TS11` (3 lần) → tự động đặt `TAIKHOAN.TrangThai = 'Bị khóa'`, ghi `LyDoKhoa`, xóa toàn bộ phiên của tài xế trong `PHIENDANGNHAP` (đăng xuất cưỡng bức) và ghi `NHATKY`.

**Workflow Hủy chuyến (`MH10`):**
1. Tại màn hình `MH10`, Khách hàng hoặc Tài xế bấm **Hủy chuyến** → UI hiển thị modal cảnh báo mức phí hủy (0% hoặc 20% tùy bước hiện tại, hoặc cảnh báo khóa tài khoản đối với tài xế) và yêu cầu nhập `LyDo`.
2. Người dùng xác nhận → gọi `POST /api/chuyen/{maChuyen}/huy`.
3. `HuyChuyenService` (`@Transactional`) kiểm tra quyền thuộc chuyến & bước $\le 3$ → lưu bản ghi `HUYCHUYEN` → xử lý 1 trong 3 nhánh hoàn tiền/cộng ví ở trên → gửi `THONGBAO` cho đối tác → kiểm tra ngưỡng kỷ luật nếu người hủy là Tài xế.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/HuyChuyen.java` | Entity ánh xạ bảng `HUYCHUYEN` dùng shared primary key `maChuyen` (`@OneToOne @MapsId` trỏ `CHUYEN` để mỗi chuyến chỉ hủy tối đa 1 lần), FK `nguoiHuy` (`TAIKHOAN`), `lyDo`, `thoiGianHuy` và `phiHuy` (`BigDecimal`, mặc định `0`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/HuyChuyenRepository.java` | Interface JPA định nghĩa `countByNguoiHuy_MaTKAndThoiGianHuyAfter(maTK, tuNgay)` để đếm chính xác số lần tài xế vi phạm hủy chuyến trong `TS12` ngày gần nhất. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/HuyChuyenRequest.java` | DTO nhận yêu cầu hủy chuyến gồm `lyDo` (`@NotBlank`, yêu cầu nêu rõ nguyên nhân hủy). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/HuyChuyenService.java` | Service chạy `@Transactional` xử lý trọn vẹn QĐ6: chặn hủy nếu chuyến đã hủy hoặc ở bước 4–5; nhánh Khách hủy bước 1 (`PhiHuy=0`); nhánh Khách hủy bước 2–3 (`PhiHuy = TongTien * TS02 / 100` cộng vào ví tài xế + ghi sao kê `Phí hủy nhận được`, hoàn phần còn lại); nhánh Tài xế hủy (hoàn 100%, đếm lần hủy trong `TS12` ngày — nếu $\ge$ `TS11` tự động đổi `TAIKHOAN.TrangThai = 'Bị khóa'`, xóa `PHIENDANGNHAP`, ghi `NHATKY`) và gửi `THONGBAO`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/HuyChuyenController.java` | REST Controller mở `POST /api/chuyen/{maChuyen}/huy` cho Khách hàng hoặc Tài xế thuộc chuyến đó thực hiện hủy. |
| Sửa | `frontend/src/pages/shared/TripTrackingPage.jsx` | Bổ sung nút "Hủy chuyến" (ẩn khi chuyến ở bước 4–5 hoặc đã hủy) và Modal xác nhận hiển thị rõ mức phí phạt ước tính (0% nếu chưa chạy, 20% nếu tài xế đang đi) cùng ô nhập lý do bắt buộc. |
| Tạo mới | `backend/src/test/java/com/doan/backend/HuyChuyenServiceTest.java` | Test `MockMvc`: Khách hủy bước 1 phí `0đ`; Khách hủy bước 2 trên chuyến `500.000đ` cộng `100.000đ` vào ví tài xế; Tài xế hủy đến lần thứ 3 trong 30 ngày tự động chuyển `TrangThai = 'Bị khóa'` và token cũ bị `401`; hủy ở bước 4 bị chặn `400`. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `HuyChuyenServiceTest` xác minh tự động khóa tài xế ở lần hủy thứ 3.
- **Chạy Demo:** Tạo chuyến đã thanh toán 500.000đ, cho tài xế bấm Bắt đầu (bước 2) → Khách bấm **Hủy chuyến** → thấy ví tài xế nhận `+100.000đ` (`Phí hủy nhận được`) và giao dịch đổi `Đã hoàn tiền`.

---

## PHẦN 19: Đánh giá 2 chiều & Khiếu nại Hoàn tiền (`MH13`)

- **Tên chức năng:** (1) Đánh giá 2 chiều 1–5 sao khi chuyến hoàn thành (QĐ11); (2) Gửi khiếu nại kèm ảnh bằng chứng trong vòng `TS04` (24h) làm đóng băng giải ngân; (3) Admin phân xử khiếu nại: chấp nhận hoàn toàn bộ/một phần hoặc từ chối kèm ghi chú (QĐ10) (`MH13`).
- **Bảng CSDL / Màn hình:** `DANHGIA`, `KHIEUNAI`, `BANGCHUNG_KN`, `GIAODICH`, `VI` — `MH13` (QĐ10, QĐ11).

### Mô tả chức năng & Workflow chi tiết
Phần này xử lý toàn bộ khâu hậu mãi & giải quyết tranh chấp dựa trên cơ chế giữ tiền trung gian Escrow:
- **Đánh giá 2 chiều (QĐ11):** Chỉ mở khi chuyến đạt bước 5 (`Hoàn thành`); ràng buộc `UNIQUE(MaChuyen, NguoiDanhGia)` đảm bảo Khách đánh giá Tài xế đúng 1 lần và Tài xế đánh giá Khách đúng 1 lần (1–5 sao + nhận xét). Điểm trung bình của tài xế được hiển thị lại ở màn hình chọn báo giá `MH08`.
- **Khiếu nại & Đóng băng giải ngân (QĐ10):** Cho phép gửi trong vòng `TS04` (24 giờ) từ lúc tài xế báo `Đã giao` (bước 4), `NoiDung` dài 20–1000 ký tự kèm ảnh bằng chứng (`BANGCHUNG_KN`). Ngay khi có khiếu nại đang chờ xử lý, `AutoConfirmTripScheduler` không được tự động xác nhận hoàn thành và `ViService` không được giải ngân cho tài xế.
- **Phân xử hoàn tiền của Admin:**
  - *Chấp nhận hoàn toàn bộ:* `SoTienHoan = TongTien` → hoàn 100% cho khách (`GIAODICH.TrangThai = 'Đã hoàn tiền'`), tài xế nhận 0đ.
  - *Chấp nhận hoàn một phần:* `0 < SoTienHoan < TongTien` → hoàn `SoTienHoan` cho khách; phần còn lại (`TongTien - SoTienHoan`) trừ hoa hồng `TS01` được giải ngân vào ví tài xế.
  - *Từ chối khiếu nại:* Bắt buộc nhập `GhiChuXL`, mở khóa và giải ngân đầy đủ cho tài xế.

**Workflow Đánh giá & Khiếu nại (`MH13`):**
1. **Đánh giá:** Trên chuyến bước 5, người dùng mở modal đánh giá → chọn 1–5 sao + nhận xét → `POST /api/danh-gia` → `DanhGiaService` kiểm tra chưa đánh giá trước đó và lưu `DANHGIA`.
2. **Gửi khiếu nại:** Trên chuyến bước 4 (trong hạn 24h), Khách/Tài xế upload ảnh bằng chứng (`/api/files/upload`), chọn `MaLoaiKN`, nhập `NoiDung` & `DeNghi` → `POST /api/khieu-nai` → `KhieuNaiService` lưu `KHIEUNAI` + `BANGCHUNG_KN` (`KetQua = null`, trạng thái đóng băng giải ngân) và thông báo cho Admin + đối tác.
3. **Admin xử lý khiếu nại:** Admin mở `MH13` xem nội dung, ảnh giao hàng bước 4 và ảnh bằng chứng `BANGCHUNG_KN` → chọn `Chấp nhận` (nhập `SoTienHoan <= TongTien`) hoặc `Từ chối` (nhập `GhiChuXL`) → `PATCH /api/admin/khieu-nai/{maKN}/xu-ly`.
4. `KhieuNaiService` (`@Transactional`) cập nhật `KHIEUNAI`, chốt `CHUYEN` sang bước 5, chia tiền chính xác giữa hoàn khách và ví tài xế, ghi `NHATKY` và gửi `THONGBAO` kết quả cho cả hai bên.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/DanhGia.java` | Entity ánh xạ bảng `DANHGIA` kèm `@UniqueConstraint(columnNames = {"MaChuyen", "NguoiDanhGia"})` bảo đảm mỗi bên chỉ đánh giá đúng 1 lần/chuyến; gồm `maDG`, FK `chuyen`, FK `nguoiDanhGia`, FK `nguoiDuocDG`, `soSao` (`1..5`), `nhanXet` và `thoiGian`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/KhieuNai.java` | Entity ánh xạ bảng `KHIEUNAI` gồm `maKN`, FK `chuyen`, FK `nguoiGui`, FK `loaiKhieuNai`, `noiDung` (`20..1000` ký tự), `deNghi`, `thoiGianGui`, `ketQua` (`null`/`Chấp nhận`/`Từ chối`), `soTienHoan`, `ghiChuXL`, FK `nguoiXL` (Admin) và `thoiGianXL`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/entity/BangChungKn.java` | Entity ánh xạ bảng `BANGCHUNG_KN` gồm `maBC` (`PK`), FK `khieuNai` (`MaKN`) và `duongDan` (URL ảnh/PDF bằng chứng). |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/DanhGiaRepository.java` | Interface JPA định nghĩa `existsByChuyen_MaChuyenAndNguoiDanhGia_MaTK(...)`, `findByNguoiDuocDG_MaTKOrderByThoiGianDesc(maTK)` và query `AVG(soSao)` để tính điểm uy tín tài xế. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/KhieuNaiRepository.java` | Interface JPA định nghĩa `existsByChuyen_MaChuyenAndKetQuaIsNull(maChuyen)` (dùng kiểm tra đóng băng giải ngân), `findByNguoiGui_MaTKOrderByThoiGianGuiDesc(...)` và `findByKetQuaIsNullOrderByThoiGianGuiAsc()`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/repository/BangChungKnRepository.java` | Interface JPA định nghĩa `findByKhieuNai_MaKN(Integer)` lấy toàn bộ ảnh bằng chứng của một khiếu nại. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/DanhGiaRequest.java` | DTO gửi đánh giá gồm `maChuyen` (`@NotNull`), `soSao` (`@Min(1) @Max(5)`) và `nhanXet`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/KhieuNaiRequest.java` | DTO gửi khiếu nại gồm `maChuyen` (`@NotNull`), `maLoaiKN` (`@NotNull`), `noiDung` (`@Size(min=20, max=1000)`), `deNghi` và `danhSachBangChung` (list URL ảnh). |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/XuLyKhieuNaiRequest.java` | DTO Admin phân xử khiếu nại gồm `ketQua` (`Chấp nhận`/`Từ chối`), `soTienHoan` (`BigDecimal >= 0`) và `ghiChuXL` (bắt buộc khi từ chối). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/DanhGiaService.java` | Service kiểm tra chuyến phải ở bước 5 (`Hoàn thành`), xác định tự động `nguoiDuocDG` (nếu Khách đánh giá thì đối tượng là Tài xế và ngược lại), chặn đánh giá trùng (QĐ11) và trả danh sách đánh giá + điểm trung bình. |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/KhieuNaiService.java` | Service kiểm tra thời hạn `TS04` (24h từ `tgGiaoThucTe`), lưu `KHIEUNAI` + `BANGCHUNG_KN` làm đóng băng giải ngân; `adminXuLyKhieuNai` chạy `@Transactional` xử lý hoàn toàn bộ, hoàn một phần (phần còn lại trừ hoa hồng `TS01` chuyển ví tài xế) hoặc từ chối (giải ngân đủ cho tài xế), chốt chuyến bước 5, ghi `NHATKY` và gửi `THONGBAO`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/DanhGiaKhieuNaiController.java` | REST Controller mở `POST /api/danh-gia`, `GET /api/danh-gia/user/{maTK}`, `POST /api/khieu-nai`, `GET /api/khieu-nai`, `GET /api/khieu-nai/{maKN}` và `PATCH /api/admin/khieu-nai/{maKN}/xu-ly`. |
| Tạo mới | `frontend/src/api/danhGiaKhieuNaiApi.js` | Module gọi API gửi/xem đánh giá và gửi/xem/xử lý khiếu nại. |
| Tạo mới | `frontend/src/pages/shared/RatingDisputePage.jsx` | Màn hình `MH13`: Modal chọn 1–5 sao đánh giá 2 chiều; Form gửi khiếu nại kèm upload ảnh bằng chứng; Giao diện Admin đối chiếu ảnh giao hàng + ảnh bằng chứng, nhập số tiền hoàn/ghi chú và ra quyết định xử lý. |
| Tạo mới | `backend/src/test/java/com/doan/backend/DanhGiaKhieuNaiTest.java` | Test `MockMvc`: đánh giá khi chưa hoàn thành bị `400`, đánh giá lần 2 bị `400`, gửi khiếu nại quá `24h` bị `400`, Admin chấp nhận hoàn `200.000đ` trên đơn `500.000đ` → phần còn lại `300.000đ` trừ `10%` hoa hồng cộng đúng `270.000đ` vào ví tài xế. |

### Kiểm thử & Chạy Demo
- **JUnit 5 + MockMvc:** Chạy `DanhGiaKhieuNaiTest` kiểm tra đủ QĐ10 và QĐ11.
- **Chạy Demo:** (1) Trên chuyến đã Hoàn thành → Khách & Tài xế đánh giá 5 sao cho nhau (thử đánh giá lần 2 bị chặn); (2) Trên chuyến ở bước 4 → Khách gửi khiếu nại kèm ảnh → Admin vào `MH13` chấp nhận hoàn 200.000đ trên đơn 500.000đ → kiểm tra tài xế nhận phần còn lại sau hoa hồng.

---

## PHẦN 20: Quản trị Admin Toàn diện: Khóa/Mở tài khoản, Báo cáo Excel/PDF, Đối soát & Tham số (`MH14`)

- **Tên chức năng:** Trung tâm quản trị cấp cao `MH14` cho Admin gồm 4 phân hệ: (1) Quản lý & Khóa/Mở khóa tài khoản + tra cứu `NHATKY`; (2) Báo cáo thống kê theo kỳ & xuất file Excel (`.xlsx`) / PDF (`.pdf`); (3) Đối soát giao dịch hệ thống vs. cổng thanh toán; (4) Chỉnh sửa trực tiếp 13 tham số `THAMSO` (`TS01`–`TS13`) không cần restart server; kèm kiểm thử hồi quy End-to-End toàn hệ thống.
- **Bảng CSDL / Màn hình:** `TAIKHOAN`, `NHATKY`, `GIAODICH`, `CHUYEN`, `THAMSO` — `MH14`.

### Mô tả chức năng & Workflow chi tiết
Phần cuối cùng hoàn thiện bức tranh vận hành thực tế cho Quản trị viên và kiểm chứng sự liên thông của cả 36 bảng:
1. **Quản lý Tài khoản & Nhật ký (`NHATKY`):** Khi Admin khóa một tài khoản (bắt buộc nhập `LyDoKhoa`), hệ thống không chỉ đổi `TAIKHOAN.TrangThai = 'Bị khóa'` mà còn xóa sạch token của user đó trong `PHIENDANGNHAP` để ngắt phiên tức thì và ghi `NHATKY`. Tab Nhật ký cho phép lọc lịch sử thao tác theo người thực hiện, hành động, thời gian.
2. **Báo cáo thống kê & Xuất Excel/PDF:** Tổng hợp theo khoảng ngày (`tuNgay` – `denNgay`): tổng số đơn, tổng doanh thu cước, tổng hoa hồng nền tảng, tổng đã giải ngân, tổng đã hoàn tiền, tỷ lệ hủy/khiếu nại; xuất file `.xlsx` (Apache POI) và `.pdf` (OpenPDF hỗ trợ font Unicode tiếng Việt) trực tiếp từ Backend (`Content-Disposition: attachment`).
3. **Đối soát giao dịch tài chính:** So khớp từng `GIAODICH` (`MaGDCong`, `SoTien`, `HoaHong`, `TienGiaiNgan`) với tổng biến động `GIAODICH_VI` và dữ liệu cổng thanh toán giả lập, tính cột `ChenhLech` (kỳ vọng toàn bộ hợp lệ có `ChenhLech = 0`).
4. **Cấu hình Tham số động (`THAMSO`):** Chỉnh trực tiếp `TS01`–`TS13` trên giao diện → lưu DB + ghi `NHATKY` → áp dụng ngay cho mọi giao dịch phát sinh sau thời điểm sửa mà không ảnh hưởng các giao dịch cũ đã lưu cứng.

**Workflow vận hành trên `MH14`:**
1. Admin truy cập `MH14` gồm 4 tab chức năng:
   - **Tab Tài khoản & Nhật ký:** Tìm user → bấm Khóa/Mở khóa (`PATCH /api/admin/tai-khoan/{maTK}/trang-thai`) → `AdminSystemService` cập nhật trạng thái, xóa `PHIENDANGNHAP`, ghi `NHATKY`.
   - **Tab Báo cáo & Xuất file:** Chọn khoảng thời gian → `GET /api/admin/bao-cao` hiển thị KPI + biểu đồ → bấm **Xuất Excel** hoặc **Xuất PDF** (`GET /api/admin/bao-cao/export?type=excel|pdf`) tải file về máy.
   - **Tab Đối soát:** `GET /api/admin/doi-soat` hiển thị từng dòng đối soát và cảnh báo nếu có giao dịch chênh lệch $\ne 0$.
   - **Tab Tham số hệ thống:** Sửa giá trị tham số (ví dụ `TS01` từ `10` → `12`) → `PUT /api/admin/tham-so` → ghi `NHATKY` và các chuyến mới hoàn thành sau đó tự động tính hoa hồng 12%.

### Danh sách file thay đổi / tạo mới

| Loại | Đường dẫn file | Mô tả chi tiết chức năng từng file |
| :--- | :--- | :--- |
| Sửa | `backend/pom.xml` | Khai báo 2 thư viện xuất file báo cáo: `org.apache.poi:poi-ooxml` (tạo workbook `.xlsx` nhiều sheet) và `com.github.librepdf:openpdf` (tạo tài liệu `.pdf` nhúng font Unicode hiển thị chuẩn dấu tiếng Việt). |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/KhoaTaiKhoanRequest.java` | DTO khóa/mở khóa tài khoản gồm `trangThai` (`Hoạt động`/`Bị khóa`) và `lyDoKhoa` (bắt buộc nhập khi khóa tài khoản). |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/ThamSoUpdateRequest.java` | DTO cập nhật giá trị tham số hệ thống gồm `maTS` (`TS01`–`TS13`), `giaTri` (`@NotNull @DecimalMin("0")`) và `ghiChu`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/BaoCaoResponse.java` | DTO trả về các chỉ số tổng hợp theo kỳ (`tuNgay`, `denNgay`): tổng bài đăng, tổng chuyến hoàn thành, tỷ lệ hủy/khiếu nại, tổng doanh thu cước, tổng hoa hồng thu được, tổng giải ngân tài xế và chuỗi dữ liệu biểu đồ theo ngày. |
| Tạo mới | `backend/src/main/java/com/doan/backend/dto/DoiSoatRowDto.java` | DTO biểu diễn 1 dòng đối soát gồm `maGD`, `maChuyen`, `maGDCong`, `soTienHeThong`, `soTienCongThanhToan`, `hoaHong`, `tienGiaiNgan`, `trangThai` và `chenhLech` (`soTienHeThong - soTienCongThanhToan`). |
| Tạo mới | `backend/src/main/java/com/doan/backend/service/AdminSystemService.java` | Service quản trị tổng hợp: `khoaHoacMoTaiKhoan` (cập nhật `TAIKHOAN`, xóa phiên `PHIENDANGNHAP` nếu khóa, ghi `NHATKY`); `capNhatThamSo` (lưu `THAMSO` + ghi `NHATKY`); `traCuuNhatKy`; `thongKeBaoCao`; `doiSoatGiaoDich`; và `xuatBaoCaoExcel` / `xuatBaoCaoPdf` trả về `byte[]`. |
| Tạo mới | `backend/src/main/java/com/doan/backend/controller/AdminSystemController.java` | REST Controller kiểm tra quyền Admin, mở 8 endpoint: `GET /api/admin/tai-khoan`, `PATCH /api/admin/tai-khoan/{maTK}/trang-thai`, `GET /api/admin/nhat-ky`, `GET /api/admin/tham-so`, `PUT /api/admin/tham-so`, `GET /api/admin/bao-cao`, `GET /api/admin/bao-cao/export?type=excel\|pdf`, `GET /api/admin/doi-soat`. |
| Sửa | `frontend/src/api/adminApi.js` | Bổ sung toàn bộ hàm gọi API cho `MH14`: quản lý tài khoản, tra cứu nhật ký, đọc/sửa tham số, lấy số liệu báo cáo, tải file nhị phân (`responseType: 'blob'`) cho Excel/PDF và lấy bảng đối soát. |
| Tạo mới | `frontend/src/pages/admin/AdminOperationsPage.jsx` | Màn hình `MH14` gồm 4 tab trực quan: (1) **Tài khoản & Nhật ký** (khóa/mở user kèm modal lý do, bảng lọc `NHATKY`); (2) **Báo cáo & Xuất file** (chọn kỳ, thẻ KPI, tải `.xlsx`/`.pdf`); (3) **Đối soát tài chính** (bảng so khớp nổi bật dòng lệch nếu có); (4) **Tham số `THAMSO`** (chỉnh sửa inline và lưu từng tham số `TS01`–`TS13`). |
| Tạo mới | `backend/src/test/java/com/doan/backend/AdminSystemAndE2ETest.java` | Test `MockMvc` tổng hợp: khóa tài khoản xóa ngay `PHIENDANGNHAP` làm token cũ nhận `401`; sửa `TS01` từ `10` sang `12` áp dụng cho chuyến mới nhưng không làm thay đổi giao dịch cũ đã giải ngân; xuất Excel & PDF trả HTTP `200` + đúng `Content-Type` + `byte.length > 0`; đối soát trả `chenhLech = 0`. |

### Kiểm thử & Chạy Demo Tổng kết
- **JUnit 5 + MockMvc:** Chạy toàn bộ test suite (`mvn test`) xác nhận 100% test của cả 20 phần đều xanh (`Failures: 0, Errors: 0`).
- **Chạy Demo Tổng kết End-to-End (1 vòng khép kín 3 vai trò):**
  1. `Admin` đổi `TS01` trên `MH14` → xuất thử file Excel & PDF báo cáo → xem bảng đối soát chênh lệch `0đ` → thử khóa 1 tài khoản thấy ghi ngay vào `NHATKY`.
  2. Chạy trọn vẹn 1 luồng đặt đơn từ `MH05` (Khách) → `MH06` (Admin duyệt) → `MH07`/`MH08` (Tài xế báo giá) → `MH09` (Chat) → `MH11` (Escrow) → `MH10` (5 bước + GPS + Ảnh giao) → `MH12` (Giải ngân ví + Rút tiền) → `MH13` (Đánh giá).
