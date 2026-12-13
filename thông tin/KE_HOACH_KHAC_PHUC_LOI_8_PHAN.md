# KẾ HOẠCH RÀ SOÁT & KHẮC PHỤC LỖI HỆ THỐNG QUẢN LÝ GIAO HÀNG (8 PHẦN)

Tài liệu này tổng hợp toàn bộ các lỗi người dùng phản ánh và các lỗi tương tự phát hiện qua rà soát trực tiếp mã nguồn `backend/` (Spring Boot) và `frontend/` (React + Vite + Leaflet), chia thành **8 phần theo thứ tự ưu tiên** từ nghiêm trọng nhất (`P0`) đến hoàn thiện UX & kiểm thử (`P3`).

---

## TỔNG QUAN MỨC ĐỘ ƯU TIÊN

| Phần | Tên phần | Mức độ | Nhóm vấn đề chính |
|---|---|---|---|
| **Phần 1** | Bảo mật & Phân quyền quản trị (Chặn khóa Admin & lỗi tương tự) | **P0 – Nghiêm trọng** | Admin khóa được Admin/chính mình, thiếu `@Valid` controller, sửa tham số không giới hạn miền |
| **Phần 2** | Ràng buộc dữ liệu đầu vào (Frontend + Backend) & Nhập địa chỉ | **P0 – Nghiêm trọng** | Thiếu validation form, thiếu ô địa chỉ khi đăng ký, thiếu hiển thị lỗi theo từng ô |
| **Phần 3** | Bản đồ 2 chiều: Chọn điểm trên bản đồ ↔ Tự cập nhật địa chỉ & Tìm kiếm | **P0 – Cốt lõi** | Click bản đồ không điền Điểm lấy/Điểm giao, không tìm/gợi ý địa chỉ, chưa tính km |
| **Phần 4** | Dữ liệu ảo (Seed Data) đầy đủ cho từng tài khoản & vai trò | **P1 – Cao** | Các tài khoản đăng nhập vào trống dữ liệu, khó demo và kiểm thử |
| **Phần 5** | Thiết kế lại bố cục tổng thể & màn hình Đặt đơn theo phong cách Lalamove | **P1 – Cao** | Bố cục dàn trải, thiếu phân cấp trực quan, còn ký hiệu thô `(MH05)` |
| **Phần 6** | Tối ưu UX các màn hình Tài xế, So sánh báo giá & Theo dõi chuyến | **P2 – Trung bình** | Thẻ tin rời rạc, thiếu preview ảnh, thiếu modal xác nhận thao tác quan trọng |
| **Phần 7** | Tối ưu UX màn hình Quản trị, Modal nhập lý do & Lọc báo cáo theo ngày | **P2 – Trung bình** | Hardcode lý do khóa, báo cáo tổng chưa lọc theo ngày, thiếu tìm kiếm/lọc bảng |
| **Phần 8** | Kiểm thử tự động (Backend + Build) & Checklist E2E 3 vai trò | **P3 – Kiểm chứng** | Đảm bảo không phát sinh lỗi hồi quy sau khi sửa |

---

## PHẦN 1 (P0): BẢO MẬT & PHÂN QUYỀN QUẢN TRỊ (CHẶN KHÓA ADMIN & LỖI TƯƠNG TỰ)

### Vấn đề phát hiện trong mã nguồn
1. **Admin khóa được tài khoản Admin (kể cả tự khóa chính mình):**
   - `AdminSystemService.khoaHoacMoTaiKhoan()` (`L57–83`) chỉ kiểm tra trạng thái hợp lệ và lý do khóa, **không kiểm tra vai trò của tài khoản bị khóa** (`Admin`) và **không kiểm tra `maTK.equals(admin.getMaTK())`**.
   - `AdminOperationsPage.jsx` (`L98–103`) vẫn hiển thị nút **Khóa** trên dòng tài khoản Admin.
2. **Sửa tham số hệ thống không ràng buộc miền giá trị:**
   - `AdminSystemService.capNhatThamSo()` (`L107–119`) cho phép lưu số âm hoặc vượt 100% cho `TS01` (hoa hồng %), `TS02` (phí hủy %), `TS03`/`TS04` (số giờ), `TS05` (rút tối thiểu).
3. **Thiếu `@Valid` tại Controller & DTO:**
   - `BaoGiaController.java`, `ChuyenController.java`, `ViController.java` còn endpoint nhận `@RequestBody` nhưng thiếu `@Valid`.
   - `CapNhatTrangThaiChuyenRequest.java` chưa có annotation `@NotNull` / `@Min` / `@Max`.
4. **Rà soát tương tự trên tài khoản bị khóa:**
   - Đảm bảo `AuthFilter` luôn chặn ngay phiên của tài khoản đang ở trạng thái `"Bị khóa"` dù token chưa hết hạn.

### Danh sách file cần sửa
- `backend/.../service/AdminSystemService.java`: chặn khóa nếu `tk.getNhomNguoiDung().getTenNhom()` là `"Admin"` hoặc `tk.getMaTK().equals(admin.getMaTK())`; thêm ràng buộc miền giá trị cho từng mã tham số `TS01–TS06`.
- `backend/.../dto/CapNhatTrangThaiChuyenRequest.java`: bổ sung `@NotNull`, `@Min(1)`, `@Max(5)`.
- `backend/.../controller/BaoGiaController.java`, `ChuyenController.java`, `ViController.java`: bổ sung `@Valid` đầy đủ cho mọi `@RequestBody`.
- `frontend/src/pages/admin/AdminOperationsPage.jsx`: ẩn/vô hiệu hóa nút `Khóa` với mọi dòng có `vaiTro === 'Admin'` hoặc trùng `user.maTK`.

### Tiêu chí kiểm thử
- Gọi API khóa tài khoản Admin hoặc tự khóa chính mình → trả `400/403` với thông báo rõ ràng; giao diện không hiển thị nút Khóa ở dòng Admin.
- Cập nhật `TS01 = -5` hoặc `150` → bị từ chối.

---

## PHẦN 2 (P0): RÀNG BUỘC DỮ LIỆU ĐẦU VÀO (FRONTEND + BACKEND) & NHẬP ĐỊA CHỈ

### Vấn đề phát hiện trong mã nguồn
1. **Thiếu ô nhập địa chỉ khi đăng ký & UX nhập địa chỉ kém:**
   - `RegisterPage.jsx` không có ô nhập **Địa chỉ**, khiến tài khoản tạo mới bị trống `diaChi`.
   - `RegisterRequest.java` & `AuthService.java` cần hỗ trợ nhận và lưu `diaChi` ngay lúc đăng ký.
   - `ProfilePage.jsx` & `CustomerPostsPage.jsx` cần đảm bảo ô địa chỉ luôn nhập tay tự do (không bao giờ khóa), có placeholder rõ ràng và trim khoảng trắng thừa.
2. **Thiếu ràng buộc dữ liệu ở các form Frontend:**
   - `CustomerPostsPage.jsx`: `khoiLuongKg`, `giaMongMuon`, `phiDichVuThem` chưa có `min`/`max`; `thoiGianLay` chưa chặn thời gian quá khứ (`min`); `sdtNguoiNhan` chưa kiểm tra `^0[0-9]{9}$`; chưa kiểm tra `diemLay !== diemGiao`; đăng bài xong không reset form.
   - `DriverProfilePage.jsx`: `cccd` chưa ràng buộc đúng 12 chữ số; `ngaySinh` chưa kiểm tra đủ 18 tuổi; `ngayHetHanGPLX`, `hanDangKiem`, `hanBaoHiem` chưa chặn ngày đã hết hạn; `taiTrongKg` chưa có `min="1"`; `bienSo` chưa kiểm tra định dạng biển số VN; bấm **Xóa xe** xóa thẳng không hỏi xác nhận.
   - `DriverWalletPage.jsx`: `soTien` rút chưa có `min={50000}` và `max={soDu}`; `soTaiKhoan` chưa ràng buộc chỉ gồm chữ số (8–20 ký tự).
   - `RegisterPage.jsx` & `ProfilePage.jsx`: thiếu ô "Xác nhận mật khẩu" và kiểm tra regex mật khẩu mạnh (`≥ 8 ký tự, có cả chữ và số`) ngay trước khi gọi API.
3. **Thông báo lỗi validation chưa chi tiết theo từng ô:**
   - `GlobalExceptionHandler.java` nên trả thêm `fieldErrors` (map `tênTrường → thôngBáo`) để Frontend hiển thị viền đỏ + dòng lỗi nhỏ ngay dưới ô nhập sai.

### Danh sách file cần sửa
- **Backend:** `RegisterRequest.java`, `AuthService.java`, `BaiDangRequest.java`, `BaiDangService.java`, `TaiXeProfileRequest.java`, `XeRequest.java`, `RutTienRequest.java`, `GlobalExceptionHandler.java`.
- **Frontend:** `frontend/src/utils/validators.js` (tạo mới bộ hàm validate dùng chung), `RegisterPage.jsx`, `ProfilePage.jsx`, `CustomerPostsPage.jsx`, `DriverProfilePage.jsx`, `DriverWalletPage.jsx`.

### Tiêu chí kiểm thử
- Nhập khối lượng âm, SĐT sai 10 số, ngày lấy trong quá khứ, CCCD khác 12 số, rút tiền vượt số dư → bị chặn ngay tại Frontend kèm thông báo dưới đúng ô nhập, và nếu gửi thẳng API (Postman/curl) thì Backend vẫn chặn `400 Bad Request`.

---

## PHẦN 3 (P0): BẢN ĐỒ TƯƠNG TÁC 2 CHIỀU (CHỌN ĐIỂM ↔ CẬP NHẬT ĐỊA CHỈ & TÌM KIẾM)

### Vấn đề phát hiện trong mã nguồn
- Trong `RoutePickerMap.jsx` (`L12–20`, `L61–67`) và `CustomerPostsPage.jsx` (`L145–149`):
  - Khi người dùng click lên bản đồ, component chỉ gọi `onChange({ toaDoLay, toaDoGiao })` mà **không cập nhật `diemLay` / `diemGiao`** (2 ô địa chỉ vẫn giữ nguyên hoặc trống).
  - Người dùng gõ địa chỉ bằng tay vào ô `diemLay` / `diemGiao` nhưng bản đồ không tự tìm vị trí (thiếu Forward Geocoding / gợi ý địa chỉ).
  - Marker chưa hỗ trợ kéo thả (`draggable`), chưa phân biệt màu sắc trực quan giữa Điểm lấy (Cam/Xanh dương) và Điểm giao (Xanh lá), chưa tính khoảng cách (km) và chưa tự `fitBounds` khi cả 2 điểm được chọn.

### Giải pháp chi tiết
1. **Reverse Geocoding (Bản đồ → Ô địa chỉ):** Khi click bản đồ hoặc kéo thả marker, gọi Nominatim OpenStreetMap (`reverse?format=json&lat=...&lon=...&accept-language=vi`) để tự động điền địa chỉ chuẩn vào `diemLay` hoặc `diemGiao` (có trạng thái loading nhẹ và fallback về tọa độ nếu mất mạng).
2. **Forward Geocoding / Autocomplete (Ô địa chỉ → Bản đồ):** Thêm ô tìm kiếm/gợi ý địa chỉ (debounce 400ms, giới hạn `countrycodes=vn`) cho cả Điểm lấy và Điểm giao: chọn 1 gợi ý → vừa điền text địa chỉ vừa tự cập nhật tọa độ & di chuyển marker trên bản đồ, **đồng thời vẫn cho phép gõ/chỉnh sửa địa chỉ tay tự do**.
3. **Tính khoảng cách & Cước gợi ý:** Tự tính khoảng cách `km` (ưu tiên tuyến đường OSRM, fallback Haversine × 1.25) và hiển thị giá cước tham khảo theo loại xe đang chọn.
4. **Đồng bộ `LiveTrackingMap.jsx`:** Dùng icon tùy chỉnh phân biệt Điểm lấy / Điểm giao / Vị trí tài xế + tự động zoom vừa khít tuyến đường.

### Danh sách file cần sửa
- `frontend/src/utils/geocoding.js` (tạo mới: `reverseGeocode`, `searchAddress`, `calcDistanceKm`).
- `frontend/src/components/Map/RoutePickerMap.jsx`.
- `frontend/src/pages/customer/CustomerPostsPage.jsx`.
- `frontend/src/components/Map/LiveTrackingMap.jsx`.

### Tiêu chí kiểm thử
- Click chọn Điểm lấy / Điểm giao trên bản đồ → cả 2 ô địa chỉ `diemLay`/`diemGiao`, tọa độ, đường nối tuyến và khoảng cách km tự cập nhật ngay lập tức.
- Gõ địa chỉ bằng tay (ví dụ *"280 An Dương Vương, Quận 5"*) → có gợi ý, chọn là marker nhảy đúng vị trí; vẫn sửa tay số nhà/hẻm bình thường.

---

## PHẦN 4 (P1): DỮ LIỆU ẢO (SEED DATA) ĐẦY ĐỦ CHO TỪNG TÀI KHOẢN

### Vấn đề phát hiện trong mã nguồn
- `DataSeeder.java` hiện mới chỉ seed danh mục + 3 tài khoản (`admin`, `khach1`, `taixe1`) và 1 xe. Khi đăng nhập vào bất kỳ vai trò nào, toàn bộ bảng Bài đăng, Báo giá, Chuyến hàng, Ví, Rút tiền, Khiếu nại, Đánh giá, Thông báo, Tin nhắn, Nhật ký đều trống.

### Dữ liệu ảo cần bổ sung (Idempotent — chỉ tạo khi chưa tồn tại)
1. **Tài khoản mẫu (6 tài khoản, mật khẩu chung `12345678` hoặc `Admin@123` ghi chú rõ ở màn hình Login):**
   - `admin@delivery.vn` (Admin)
   - `khach1@delivery.vn`, `khach2@delivery.vn` (Khách hàng — có sẵn địa chỉ TP.HCM đầy đủ)
   - `taixe1@delivery.vn` (Tài xế đã duyệt, 2 xe: Xe máy + Xe tải nhỏ, ví có sẵn số dư `2.450.000 đ`)
   - `taixe2@delivery.vn` (Tài xế đã duyệt, Xe bán tải, ví có sẵn số dư `1.200.000 đ`)
   - `taixe3@delivery.vn` (Tài xế mới, hồ sơ `Chờ duyệt` để Admin test chức năng duyệt hồ sơ)
2. **Bài đăng vận chuyển (6 bài đăng trải đủ trạng thái):**
   - 1 bài `Chờ duyệt` (để Admin test duyệt bài), 2 bài `Đã duyệt` (để Tài xế test gửi báo giá & Khách test so sánh), 1 bài `Đã chọn tài xế` / `Đang giao`, 2 bài `Hoàn thành`.
3. **Báo giá, Chuyến hàng, Thanh toán, Ví, Rút tiền, Đánh giá, Khiếu nại, Chat & Thông báo:**
   - 3 báo giá cạnh tranh từ `taixe1` và `taixe2` trên bài đăng đang mở.
   - 1 chuyến đang ở bước 3 (`Đang vận chuyển`) có lịch sử trạng thái, tọa độ GPS và 3 tin nhắn chat mẫu giữa khách & tài xế.
   - 1 chuyến ở bước 4 (`Đã giao`) chờ khách xác nhận / test gửi khiếu nại.
   - 2 chuyến ở bước 5 (`Hoàn thành`) có giao dịch Escrow `Đã giải ngân`, lịch sử cộng tiền ví, đánh giá 5 sao.
   - 1 khiếu nại `Đang xử lý` và 1 yêu cầu rút tiền `Chờ duyệt` cho Admin thao tác ngay.
   - Thông báo chuông mẫu cho từng tài khoản + Nhật ký hoạt động mẫu.

### Danh sách file cần sửa
- `backend/.../config/DataSeeder.java` (mở rộng các hàm `seedDemoBusinessData()`).
- `frontend/src/pages/LoginPage.jsx` (thêm nút điền nhanh 1-click tài khoản demo Admin / Khách hàng / Tài xế để dễ thuyết trình & test).

---

## PHẦN 5 (P1): THIẾT KẾ LẠI BỐ CỤC TỔNG THỂ & MÀN HÌNH ĐẶT ĐƠN KIỂU LALAMOVE

### Vấn đề phát hiện trong mã nguồn
- Giao diện hiện tại (`AppShell.jsx`, `CustomerPostsPage.jsx`) dùng form dài đơn điệu, xanh dương mặc định, còn hiện mã nội bộ `(MH03)`, `(MH05)` trên tiêu đề trang, bản đồ bị nén nhỏ `h-64` ở góc phải.

### Thiết kế lại tham khảo Lalamove
1. **Hệ thống màu & Typography (`index.css`, `AppShell.jsx`):**
   - Tông chủ đạo **Cam Lalamove (`#F26722` / hover `#D95314`)** kết hợp nền xám sạch `#F8FAFC`, thẻ trắng bo góc `rounded-2xl`, viền mảnh `border-slate-200`, shadow nhẹ.
   - Sidebar gọn đẹp có icon `lucide-react` cho từng menu; Topbar hiển thị lời chào, badge vai trò, số dư ví (nếu là Tài xế), chuông thông báo; **gỡ bỏ hoàn toàn các mã `(MH03)`, `(MH05)`**.
2. **Màn hình Đặt đơn kiểu Lalamove (`CustomerPostsPage.jsx`):**
   - Chia 2 tab rõ ràng: **"Đặt giao hàng"** và **"Đơn hàng của tôi"**.
   - Ở tab **"Đặt giao hàng"**: bố cục **Split-Screen**:
     - **Cột trái (`440px`, cuộn độc lập):**
       - Thẻ **Lộ trình** có chấm tròn màu cam (Điểm lấy) nối nét đứt tới chấm xanh (Điểm giao) + nút đảo chiều `⇅` + gợi ý địa chỉ.
       - **Chọn loại xe dạng lưới thẻ trực quan** (icon xe, tên xe, tải trọng tối đa, cước tham khảo).
       - Thông tin hàng hóa & người nhận gọn trong 2 khối thu gọn được.
       - **Thanh tóm tắt cước ước tính + nút "Đặt giao hàng" cố định ở đáy cột trái**.
     - **Cột phải (chiếm phần còn lại, `min-h-[620px]`):** **Bản đồ lớn full-height** có thanh công cụ nổi chọn nhanh Điểm lấy / Điểm giao + huy hiệu hiển thị khoảng cách `km`.

### Danh sách file cần sửa
- `frontend/src/index.css`, `frontend/src/components/Layout/AppShell.jsx`.
- `frontend/src/pages/customer/CustomerPostsPage.jsx`, `frontend/src/components/Map/RoutePickerMap.jsx`.

---

## PHẦN 6 (P2): TỐI ƯU UX CÁC MÀN HÌNH TÀI XẾ, SO SÁNH BÁO GIÁ & THEO DÕI CHUYẾN

### Cải tiến cụ thể
1. **Bảng tin tài xế (`DriverFeedPage.jsx`):**
   - Hiển thị mỗi đơn hàng như thẻ lộ trình (Điểm lấy → Điểm giao, khoảng cách, khối lượng, loại xe, tag `Giao nhanh 1h`, giá mong muốn nổi bật màu cam).
   - Bộ lọc nhanh trên cùng (Loại xe, Loại hàng, Chỉ đơn giao nhanh, Từ khóa); bấm **"Gửi báo giá"** mở Modal gọn gàng có ràng buộc giá & thời gian.
2. **So sánh báo giá (`QuoteComparePage.jsx`):**
   - Sắp xếp theo Giá thấp nhất / Đánh giá cao nhất; hiển thị thông tin tài xế, biển số, thời gian dự kiến, nút **"Chọn tài xế"** có hộp thoại xác nhận trước khi chốt.
3. **Theo dõi chuyến (`TripTrackingPage.jsx`):**
   - Thanh tiến trình 5 bước dạng **Stepper ngang** (Đã chọn tài xế → Đang lấy hàng → Đang vận chuyển → Đã giao → Hoàn thành) + bản đồ live tracking lớn + preview ảnh giao hàng + nút mở nhanh Chat / Hủy chuyến / Đánh giá / Khiếu nại theo đúng trạng thái hiện tại.

### Danh sách file cần sửa
- `frontend/src/pages/driver/DriverFeedPage.jsx`.
- `frontend/src/pages/shared/QuoteComparePage.jsx`.
- `frontend/src/pages/shared/TripTrackingPage.jsx`.

---

## PHẦN 7 (P2): TỐI ƯU UX TRANG QUẢN TRỊ, MODAL NHẬP LÝ DO & BÁO CÁO

### Cải tiến cụ thể
1. **Thay hardcode lý do bằng Modal xác nhận (`AdminOperationsPage.jsx`, `AdminModerationPage.jsx`):**
   - Khi khóa tài khoản, từ chối bài đăng, từ chối hồ sơ tài xế hoặc từ chối rút tiền → mở Modal bắt buộc nhập lý do (tối thiểu 5 ký tự) thay vì gán cứng chuỗi mặc định.
   - Tách tab rõ ràng + thêm ô tìm kiếm theo tên/email/SĐT và bộ lọc theo vai trò/trạng thái.
2. **Sửa lỗi thống kê báo cáo chưa lọc theo khoảng ngày (`AdminSystemService.java`):**
   - Kiểm tra `tuNgay <= denNgay` (nếu sai trả lỗi `400`).
   - Lọc đồng bộ `tongBaiDang`, `tongChuyenHoanThanh`, `tongHuyChuyen`, `tongKhieuNai` theo khoảng `tuNgay..denNgay` (thay vì `.count()` toàn bộ DB).
3. **Cảnh báo & Xác nhận an toàn:**
   - Thêm hộp thoại xác nhận trước các hành động không thể hoàn tác (hủy đơn, xóa xe, duyệt giải ngân/rút tiền, khóa tài khoản).

### Danh sách file cần sửa
- `backend/.../service/AdminSystemService.java`, `backend/.../repository/*Repository.java` (thêm query count theo khoảng thời gian).
- `frontend/src/pages/admin/AdminOperationsPage.jsx`, `frontend/src/pages/admin/AdminModerationPage.jsx`.

---

## PHẦN 8 (P3): KIỂM THỬ HỒI QUY & CHECKLIST NGHIỆM THU

### Công việc kiểm thử
1. **Backend Test (`mvn test`):**
   - Thêm test case mới kiểm chứng: Admin không thể khóa Admin khác hoặc tự khóa chính mình; validate miền giá trị `ThamSo`; validate `BaiDangRequest` / `CapNhatTrangThaiChuyenRequest`; `DataSeeder` chạy lại nhiều lần không sinh trùng dữ liệu.
2. **Frontend Build (`npm run build`):**
   - Đảm bảo không lỗi JSX/CSS/import sau khi nâng cấp giao diện Lalamove và bản đồ.
3. **Checklist E2E thủ công trên trình duyệt (3 vai trò):**
   - **Khách hàng (`khach1`):** thấy ngay đơn mẫu → tạo đơn mới bằng cách click bản đồ (tự điền địa chỉ) + gõ tay tìm địa chỉ → thử nhập sai dữ liệu (bị chặn ngay) → chọn báo giá → thanh toán → theo dõi & xác nhận.
   - **Tài xế (`taixe1`):** thấy ngay chuyến đang chạy, lịch sử ví, số dư → gửi báo giá đơn mới → cập nhật tiến trình → tạo yêu cầu rút tiền hợp lệ.
   - **Admin (`admin`):** thấy đủ KPI/nhật ký/khiếu nại/rút tiền mẫu → xác nhận không có nút khóa ở tài khoản Admin → khóa/mở khóa tài khoản thường qua Modal nhập lý do → lọc báo cáo & xuất Excel/PDF.
