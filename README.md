# Hệ thống Quản lý Giao hàng (TTNPB Logistics)

Ứng dụng web kết nối **Khách hàng**, **Tài xế** và **Quản trị viên (Admin)** cho nghiệp vụ đặt giao hàng, báo giá cạnh tranh, thanh toán giữ tiền trung gian (Escrow), theo dõi hành trình trực tuyến trên bản đồ, ví tài xế và xử lý khiếu nại.

---

## 1. Công nghệ sử dụng

| Thành phần                            | Công nghệ                                                                                                 |
| --------------------------------------- | ----------------------------------------------------------------------------------------------------------- |
| **Backend**                       | Java 21, Spring Boot 4.2.0, Spring Data JPA (Hibernate), Bean Validation, Apache POI (Excel), OpenPDF (PDF) |
| **Frontend**                      | React 19, Vite 8, Tailwind CSS 4, React Router 7, Axios, Lucide React                                       |
| **Bản đồ & Định tuyến**     | Leaflet 1.9 + React-Leaflet 5, OpenStreetMap (Nominatim Geocoding & OSRM Routing)                           |
| **Cơ sở dữ liệu & Hạ tầng** | MySQL 8.4, phpMyAdmin, Docker Compose                                                                       |

---

## 2. Chức năng chính theo vai trò

### Khách hàng

- Đăng ký (xác thực OTP), đăng nhập, quên mật khẩu, quản lý hồ sơ cá nhân & ảnh đại diện.
- **Đặt giao hàng mới:** chọn điểm lấy/điểm giao 2 chiều trên bản đồ (OSRM vẽ tuyến đường bộ thực tế + tính khoảng cách km, thời gian dự kiến), chọn loại xe/loại hàng, tự động gợi ý & giới hạn khung giá theo quãng đường và khối lượng.
- **Đơn đăng của tôi:** theo dõi trạng thái bài đăng, xem số lượng báo giá, so sánh báo giá, **chat thương lượng 1-1** gắn trực tiếp thẻ đơn hàng và **chốt tài xế ngay**.
- **Thanh toán Escrow:** giữ tiền trung gian (VNPay / MoMo / QR mô phỏng), theo dõi hành trình 5 bước, xác nhận nhận hàng, hủy chuyến, đánh giá 2 chiều & gửi khiếu nại kèm bằng chứng.

### Tài xế

- Đăng ký hồ sơ tài xế (CCCD, GPLX, hạng bằng) và quản lý phương tiện (xe, tải trọng, hạn đăng kiểm/bảo hiểm).
- **Bản tin đơn hàng:** lọc đơn phù hợp tải trọng/loại xe, gửi báo giá cạnh tranh hoặc nhận đơn nhanh, theo dõi tab **Đơn tôi đã báo giá** và chat 1-1 với khách.
- **Thực hiện chuyến hàng:** cập nhật tiến trình 5 bước, phát tọa độ GPS mô phỏng, tải ảnh bằng chứng giao hàng.
- **Ví tài xế:** tự động nhận giải ngân sau khi khách xác nhận hoàn thành (trừ hoa hồng nền tảng), xem lịch sử giao dịch và gửi yêu cầu rút tiền.

### Quản trị viên (Admin)

- Kiểm duyệt hồ sơ tài xế và bài đăng vận chuyển (duyệt / từ chối kèm lý do).
- Quản lý tài khoản (khóa/mở khóa có nhật ký, chặn khóa tài khoản Admin), quản lý tham số hệ thống (`TS01–TS12`), xử lý khiếu nại & hoàn tiền/giải ngân, duyệt yêu cầu rút tiền.
- Thống kê báo cáo doanh thu, đối soát giao dịch, nhật ký hoạt động và xuất báo cáo **Excel / PDF**.

---

## 3. Cấu trúc thư mục

```text
Hệ thống quản lý giao hàng/
├── backend/                  # Spring Boot REST API + JPA Entities + Unit/Integration Tests
├── frontend/                 # React + Vite + Tailwind CSS SPA
├── thông tin/                # Kế hoạch xây dựng (20 phần) & các tài liệu rà soát nâng cấp (V1–V4)
├── docker-compose.yml        # Container MySQL 8.4 + phpMyAdmin
├── .env.example              # Mẫu biến môi trường cho Docker & Database
└── run-backend.cmd           # Script khởi chạy Backend (tương thích đường dẫn tiếng Việt trên Windows)
```

---

## 4. Yêu cầu môi trường

- **Docker Desktop** (để chạy MySQL 8.4 và phpMyAdmin)
- **JDK 21+**
- **Node.js 20+** & npm

---

## 5. Hướng dẫn cài đặt và chạy dự án

### Bước 1: Khởi chạy Cơ sở dữ liệu (Docker)

1. Sao chép file `.env.example` thành `.env` (nếu chưa có) và điều chỉnh mật khẩu nếu cần.
2. Mở Docker Desktop, sau đó chạy tại thư mục gốc dự án:

   ```powershell
   docker compose up -d
   ```

   - **MySQL:** `localhost:3306` (database: `delivery_management`)
   - **phpMyAdmin:** `http://localhost:8081`

### Bước 2: Khởi chạy Backend (Spring Boot)

Chạy trực tiếp script có sẵn tại thư mục gốc (đã xử lý sẵn đường dẫn Unicode trên Windows):

```powershell
.\run-backend.cmd
```

- Backend API chạy tại: `http://localhost:8080`
- Khi khởi động lần đầu, `DataSeeder` sẽ tự động tạo toàn bộ danh mục, phân quyền RBAC, tham số hệ thống và dữ liệu mẫu cho các tài khoản demo.

### Bước 3: Khởi chạy Frontend (React + Vite)

Mở terminal mới:

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

- Giao diện web chạy tại: `http://localhost:5173`

*(Lưu ý: Trên Windows PowerShell nếu bị chặn script `.ps1`, dùng `npm.cmd` thay cho `npm`.)*

---

## 6. Tài khoản Demo mặc định

Mật khẩu chung cho tất cả tài khoản demo: **`Demo1234`**

| Vai trò                 | Email               | Số điện thoại | Ghi chú                                                                     |
| ------------------------ | ------------------- | ----------------- | ---------------------------------------------------------------------------- |
| **Admin**          | `admin@demo.com`  | `0903333333`    | Toàn quyền kiểm duyệt, quản lý tài khoản, tham số, báo cáo        |
| **Khách hàng 1** | `khach@demo.com`  | `0901111111`    | Có sẵn đơn đăng, báo giá, chuyến đang chạy & lịch sử            |
| **Khách hàng 2** | `khach2@demo.com` | `0904444444`    | Tài khoản khách hàng mẫu thứ 2                                         |
| **Tài xế 1**     | `taixe@demo.com`  | `0902222222`    | Đã duyệt hồ sơ, có sẵn xe, chuyến hàng và số dư ví              |
| **Tài xế 2**     | `taixe2@demo.com` | `0905555555`    | Đã duyệt hồ sơ, tham gia cạnh tranh báo giá                          |
| **Tài xế 3**     | `taixe3@demo.com` | `0906666666`    | Hồ sơ đang ở trạng thái **Chờ duyệt** (để Admin test duyệt) |

---

## 7. Kiểm thử & Build

### Kiểm thử Frontend (Production Build)

```powershell
cd frontend
npm.cmd run build
```

### Kiểm thử Backend (JUnit / Spring Boot Test)

Đảm bảo Docker MySQL đang chạy, sau đó chạy từ PowerShell:

```powershell
$short = (New-Object -ComObject Scripting.FileSystemObject).GetFolder("$PWD\backend").ShortPath
$mvn = "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.10.2\029671b4cede4cdd1ecdf50317a87c5a891b68e78ab1d012b4086b815835387d\bin\mvn.cmd"
Push-Location C:\
& $mvn -f "$short\pom.xml" test
Pop-Location
```

---

## 8. Tài liệu phát triển

Các tài liệu kế hoạch và nâng cấp được lưu trong thư mục `thông tin/`:

- `KE_HOACH_XAY_DUNG_20_PHAN.md` — Kế hoạch xây dựng 20 phần cốt lõi
- `KE_HOACH_KHAC_PHUC_LOI_8_PHAN.md` — Kế hoạch khắc phục lỗi & dữ liệu mẫu (V1)
- `KE_HOACH_KHAC_PHUC_LOI_V2.md` — Routing OSRM, khung giá, hủy chuyến, chọn chuyến lịch sử (V2)
- `KE_HOACH_KHAC_PHUC_LOI_V3.md` — Trang Đơn đăng của tôi, báo giá tài xế, chat gắn đơn (V3)
- `KE_HOACH_KHAC_PHUC_LOI_V4.md` — Đồng bộ Design System (tông xanh lá đậm), A11y & tối ưu hiệu năng (V4)
