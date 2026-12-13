# KẾ HOẠCH THỰC THI 8 GIAI ĐOẠN (theo KE_HOACH_KHAC_PHUC_LOI_8_PHAN.md)

Tài liệu này chia kế hoạch khắc phục thành **các bước chạy được**, theo thứ tự, mỗi giai đoạn có:
mục tiêu, việc cần làm, lệnh kiểm tra, điều kiện hoàn thành và cách quay lui.

Quy tắc chung:
- Làm đúng thứ tự. Giai đoạn trước phải chạy qua bước kiểm tra rồi mới sang giai đoạn sau.
- Cuối mỗi giai đoạn: `git commit` riêng 1 lần để dễ quay lui.
- Không gộp nhiều giai đoạn trong 1 lần sửa, vì lỗi sẽ khó tìm nguyên nhân.

---

## BƯỚC 0 — CHUẨN BỊ MÔI TRƯỜNG (làm 1 lần, ~15 phút)

1. Chạy database: `docker compose up -d` (MySQL 8.4 + phpMyAdmin ở cổng 8081).
2. Chạy backend: `run-backend.cmd` (hoặc `mvn -f backend/pom.xml spring-boot:run`).
3. Chạy frontend: `cd frontend && npm install && npm run dev`.
4. Chạy kiểm tra gốc (baseline) để biết hiện trạng trước khi sửa:
   - `mvn -f backend/pom.xml test` (hiện có 21 file test).
   - `cd frontend && npm run build`.
5. Ghi lại kết quả baseline (số test pass/fail). Đây là mốc để so sánh về sau.

Điều kiện hoàn thành: cả 3 dịch vụ chạy được, đăng nhập được bằng `admin` / `khach1` / `taixe1`.

---

## GIAI ĐOẠN 1 — BẢO MẬT & PHÂN QUYỀN QUẢN TRỊ (P0) — ~0,5 ngày

Mục tiêu: Admin không khóa được Admin hoặc chính mình; tham số hệ thống có giới hạn; controller có `@Valid`.

Các bước:
1. Backend `AdminSystemService.khoaHoacMoTaiKhoan()`: chặn khi tài khoản bị khóa có nhóm `"Admin"` hoặc `maTK` trùng người đang đăng nhập. Trả lỗi 400/403 kèm thông báo.
2. Backend `AdminSystemService.capNhatThamSo()`: thêm giới hạn cho `TS01`–`TS06` (ví dụ % trong `0..100`, giờ `> 0`...).
3. Backend `CapNhatTrangThaiChuyenRequest.java`: thêm `@NotNull`, `@Min(1)`, `@Max(5)`.
4. Thêm `@Valid` cho mọi `@RequestBody` trong `BaoGiaController`, `ChuyenController`, `ViController`.
5. Kiểm tra `AuthFilter` chặn ngay tài khoản đang `"Bị khóa"` dù token còn hạn.
6. Frontend `AdminOperationsPage.jsx`: ẩn hoặc vô hiệu nút **Khóa** với dòng `vaiTro === 'Admin'` hoặc trùng `user.maTK`.

Kiểm tra:
- `mvn -f backend/pom.xml test -Dtest=AdminSystemAndE2ETest,PhanQuyenTest` (thêm test case mới cho 2 trường hợp khóa).
- Gọi API bằng curl: khóa Admin → nhận 400/403; `TS01 = -5` và `150` → bị từ chối.
- Mở trang Quản trị: dòng Admin không có nút Khóa (xem bằng mắt).

Hoàn thành khi: test pass + 3 kiểm tra trên đúng.

---

## GIAI ĐOẠN 2 — RÀNG BUỘC DỮ LIỆU ĐẦU VÀO (P0) — ~1 ngày

Mục tiêu: Form chặn dữ liệu sai ngay tại ô nhập; Backend vẫn chặn nếu gọi thẳng API; lỗi hiển thị theo từng ô.

Các bước:
1. Tạo mới `frontend/src/utils/validators.js`: hàm kiểm tra SĐT (`^0[0-9]{9}$`), CCCD 12 số, mật khẩu mạnh, biển số VN, ngày trong quá khứ, khoảng số.
2. Backend: `RegisterRequest` + `AuthService` nhận và lưu `diaChi`; thêm validate cho `BaiDangRequest`, `TaiXeProfileRequest`, `XeRequest`, `RutTienRequest`.
3. Backend `GlobalExceptionHandler`: trả thêm `fieldErrors` (map `tênTrường → thôngBáo`).
4. Frontend `RegisterPage.jsx`: thêm ô Địa chỉ + ô Xác nhận mật khẩu + kiểm tra mật khẩu mạnh.
5. Frontend `ProfilePage.jsx`, `CustomerPostsPage.jsx`: ô địa chỉ luôn nhập tay được, có placeholder, trim khoảng trắng; form bài đăng có `min`/`max` cho `khoiLuongKg`, `giaMongMuon`, `phiDichVuThem`; `thoiGianLay >= hiện tại`; kiểm tra `diemLay !== diemGiao`; đăng xong reset form.
6. Frontend `DriverProfilePage.jsx`: CCCD 12 số, đủ 18 tuổi, giấy tờ chưa hết hạn, `taiTrongKg min=1`, biển số đúng định dạng, hỏi xác nhận trước khi **Xóa xe**.
7. Frontend `DriverWalletPage.jsx`: `soTien min=50000, max=soDu`; `soTaiKhoan` chỉ chữ số 8–20 ký tự.
8. Hiển thị lỗi: viền đỏ + dòng chữ nhỏ dưới ô sai, lấy từ `fieldErrors` hoặc từ `validators.js`.

Kiểm tra:
- `mvn -f backend/pom.xml test -Dtest=BaiDangServiceTest,AuthFlowTest,FileAndProfileTest`.
- Curl gửi dữ liệu sai (khối lượng âm, SĐT 9 số) → nhận 400.
- Trên trình duyệt: nhập sai từng ô, thấy lỗi đúng ô đó (xem bằng mắt).

Hoàn thành khi: dữ liệu sai bị chặn ở cả 2 lớp, lỗi hiện đúng vị trí.

Lưu ý: giai đoạn này sửa `CustomerPostsPage.jsx`, mà Giai đoạn 5 sẽ thiết kế lại trang này. Chấp nhận sửa 2 lần, hoặc gộp Phần 2 + Phần 5 nếu muốn tiết kiệm (xem ghi chú cuối).

---

## GIAI ĐOẠN 3 — BẢN ĐỒ 2 CHIỀU (P0) — ~1,5 ngày

Mục tiêu: Click bản đồ tự điền địa chỉ; gõ địa chỉ có gợi ý và marker nhảy đúng; tự tính km.

Các bước:
1. Tạo mới `frontend/src/utils/geocoding.js`:
   - `reverseGeocode(lat, lon)` gọi Nominatim, `accept-language=vi`.
   - `searchAddress(q)` gọi Nominatim, debounce, `countrycodes=vn`.
   - `calcDistanceKm()` dùng OSRM, fallback Haversine × 1.25.
2. `RoutePickerMap.jsx`: marker `draggable`; click/kéo marker gọi `reverseGeocode` rồi cập nhật cả `diemLay`/`diemGiao` và tọa độ; phân biệt màu điểm lấy (cam) và điểm giao (xanh lá); `fitBounds` khi có đủ 2 điểm; có trạng thái loading và fallback tọa độ khi mất mạng.
3. `CustomerPostsPage.jsx`: ô địa chỉ vừa có gợi ý vừa cho gõ tay; chọn gợi ý → cập nhật marker; hiện khoảng cách km và cước tham khảo theo loại xe.
4. `LiveTrackingMap.jsx`: icon riêng cho điểm lấy / điểm giao / tài xế; tự zoom vừa tuyến.
5. Chặn gọi Nominatim quá nhanh (debounce 400ms, không gọi khi đang gõ liên tục).

Kiểm tra:
- `cd frontend && npm run build` (bắt lỗi import/JSX).
- Trên trình duyệt: click bản đồ → 2 ô địa chỉ và km tự đổi; gõ "280 An Dương Vương, Quận 5" → có gợi ý, chọn là marker nhảy đúng; vẫn sửa tay số nhà được (xem bằng mắt).

Hoàn thành khi: 2 chiều bản đồ ↔ địa chỉ hoạt động, km hiển thị.

---

## GIAI ĐOẠN 4 — DỮ LIỆU ẢO ĐẦY ĐỦ (P1) — ~1 ngày

Mục tiêu: Đăng nhập vai trò nào cũng thấy dữ liệu để demo và test.

Các bước:
1. Mở rộng `DataSeeder.java` với `seedDemoBusinessData()`, chạy **idempotent** (chỉ tạo khi chưa có, kiểm tra bằng email/mã duy nhất).
2. Thêm 6 tài khoản mẫu (admin, khach1/2, taixe1/2/3) với mật khẩu ghi rõ.
3. Thêm 6 bài đăng đủ trạng thái (Chờ duyệt, Đã duyệt, Đang giao, Hoàn thành).
4. Thêm: 3 báo giá, 1 chuyến đang giao (có lịch sử + GPS + 3 tin nhắn), 1 chuyến đã giao, 2 chuyến hoàn thành (có giao dịch ví + đánh giá 5 sao), 1 khiếu nại đang xử lý, 1 lệnh rút tiền chờ duyệt, thông báo và nhật ký mẫu.
5. `LoginPage.jsx`: thêm nút điền nhanh tài khoản demo (Admin / Khách / Tài xế).

Kiểm tra:
- `mvn -f backend/pom.xml test -Dtest=DataSeederTest` (chạy seed 2 lần, không sinh trùng).
- Xóa DB demo rồi khởi động lại backend, đăng nhập từng vai trò, thấy dữ liệu (xem bằng mắt).

Hoàn thành khi: 3 vai trò đều có dữ liệu, seed lại không nhân đôi.

---

## GIAI ĐOẠN 5 — THIẾT KẾ LẠI BỐ CỤC & MÀN HÌNH ĐẶT ĐƠN (P1) — ~2 ngày

Mục tiêu: Giao diện sạch theo phong cách Lalamove, bỏ mã `(MH03)`, `(MH05)`.

Các bước:
1. `index.css`: khai báo màu chủ đạo cam `#F26722` (hover `#D95314`), nền `#F8FAFC`, thẻ trắng `rounded-2xl`, viền `border-slate-200`.
2. `AppShell.jsx`: sidebar có icon `lucide-react`; topbar có lời chào, badge vai trò, số dư ví (tài xế), chuông thông báo; gỡ toàn bộ mã màn hình khỏi tiêu đề.
3. `CustomerPostsPage.jsx`: 2 tab "Đặt giao hàng" / "Đơn hàng của tôi"; tab đặt đơn chia 2 cột:
   - Trái 440px: thẻ lộ trình (chấm cam → chấm xanh, nút đảo chiều), chọn loại xe dạng lưới thẻ, khối hàng hóa/người nhận thu gọn được, thanh cước + nút đặt đơn cố định đáy.
   - Phải: bản đồ lớn full-height, thanh công cụ nổi chọn điểm, huy hiệu km.
4. Kiểm tra lại responsive: màn hình hẹp thì cột trái xếp trên bản đồ.

Kiểm tra:
- `cd frontend && npm run build` + `npm run lint`.
- Mở trang đặt đơn: đúng 2 tab, bản đồ lớn, không còn `(MH..)` (xem bằng mắt).

Hoàn thành khi: build sạch, giao diện mới hiển thị đúng, có ảnh chụp màn hình để đối chiếu.

---

## GIAI ĐOẠN 6 — UX TÀI XẾ, SO SÁNH BÁO GIÁ, THEO DÕI CHUYẾN (P2) — ~1,5 ngày

Các bước:
1. `DriverFeedPage.jsx`: thẻ đơn dạng lộ trình (lấy → giao, km, khối lượng, loại xe, tag "Giao nhanh 1h", giá nổi bật); bộ lọc nhanh (loại xe, loại hàng, chỉ đơn nhanh, từ khóa); nút "Gửi báo giá" mở modal có ràng buộc giá và thời gian.
2. `QuoteComparePage.jsx`: sắp xếp theo giá thấp nhất / đánh giá cao nhất; hiện tài xế, biển số, thời gian dự kiến; nút "Chọn tài xế" có hộp thoại xác nhận.
3. `TripTrackingPage.jsx`: stepper 5 bước ngang, bản đồ lớn, preview ảnh giao hàng, nút Chat / Hủy / Đánh giá / Khiếu nại theo đúng trạng thái.

Kiểm tra:
- `npm run build` + `npm run lint`.
- Đi 1 vòng bằng mắt với tài khoản `taixe1` và `khach1`.

Hoàn thành khi: 3 trang hiển thị đúng dữ liệu, không lỗi console.

---

## GIAI ĐOẠN 7 — UX QUẢN TRỊ, MODAL LÝ DO, LỌC BÁO CÁO (P2) — ~1 ngày

Các bước:
1. `AdminOperationsPage.jsx`, `AdminModerationPage.jsx`: bỏ chuỗi lý do hardcode, mở modal bắt buộc nhập lý do (tối thiểu 5 ký tự) khi khóa tài khoản / từ chối bài / từ chối hồ sơ / từ chối rút tiền; thêm tìm kiếm theo tên/email/SĐT và lọc theo vai trò/trạng thái.
2. `AdminSystemService.java`: kiểm tra `tuNgay <= denNgay` (sai thì trả 400); lọc `tongBaiDang`, `tongChuyenHoanThanh`, `tongHuyChuyen`, `tongKhieuNai` theo khoảng ngày.
3. Repository: thêm query `count` theo khoảng thời gian.
4. Thêm hộp thoại xác nhận trước hành động không hoàn tác được (hủy đơn, xóa xe, duyệt giải ngân/rút tiền, khóa tài khoản).

Kiểm tra:
- `mvn -f backend/pom.xml test -Dtest=AdminSystemAndE2ETest,AdminBaiDangTest,AdminTaiXeTest`.
- Trên trình duyệt: lọc báo cáo 2 mốc ngày khác nhau, số liệu đổi theo (xem bằng mắt).

Hoàn thành khi: báo cáo lọc đúng, mọi thao tác nguy hiểm đều có xác nhận.

---

## GIAI ĐOẠN 8 — KIỂM THỬ HỒI QUY & NGHIỆM THU (P3) — ~1 ngày

Các bước:
1. Chạy toàn bộ: `mvn -f backend/pom.xml test` và `cd frontend && npm run build && npm run lint`.
2. Bổ sung test: không khóa được Admin/tự khóa; giới hạn `ThamSo`; validate `BaiDangRequest` và `CapNhatTrangThaiChuyenRequest`; `DataSeeder` chạy 2 lần không trùng.
3. Checklist E2E tay trên trình duyệt:
   - Khách: thấy đơn mẫu → tạo đơn bằng click bản đồ → gõ địa chỉ → nhập sai (bị chặn) → chọn báo giá → thanh toán → theo dõi → xác nhận.
   - Tài xế: thấy chuyến đang chạy, ví → gửi báo giá → cập nhật tiến trình → rút tiền hợp lệ và không hợp lệ (bị chặn).
   - Admin: đủ KPI/nhật ký/khiếu nại/rút tiền → không có nút khóa ở dòng Admin → khóa/mở khóa qua modal lý do → lọc báo cáo, xuất Excel/PDF.
4. Ghi kết quả vào bảng checklist (đạt / không đạt / chưa kiểm tra).

Hoàn thành khi: toàn bộ test pass, checklist 3 vai trò đạt 100%.

---

## THỨ TỰ & THỜI GIAN TÓM TẮT

| Giai đoạn | Nội dung | Ưu tiên | Thời gian |
|---|---|---|---|
| 0 | Chuẩn bị môi trường | — | 15 phút |
| 1 | Bảo mật & phân quyền | P0 | 0,5 ngày |
| 2 | Ràng buộc dữ liệu đầu vào | P0 | 1 ngày |
| 3 | Bản đồ 2 chiều | P0 | 1,5 ngày |
| 4 | Dữ liệu ảo | P1 | 1 ngày |
| 5 | Thiết kế lại giao diện | P1 | 2 ngày |
| 6 | UX tài xế / báo giá / theo dõi | P2 | 1,5 ngày |
| 7 | UX quản trị & báo cáo | P2 | 1 ngày |
| 8 | Kiểm thử hồi quy & nghiệm thu | P3 | 1 ngày |

Tổng: khoảng **9,5 ngày làm việc**.

## GHI CHÚ VỀ THỨ TỰ

- Nếu muốn ít sửa lại: làm Giai đoạn 5 (bố cục + trang đặt đơn) **trước** Giai đoạn 2 và 3 ở phần `CustomerPostsPage.jsx`. Khi đó thứ tự là 1 → 5 → 2 → 3 → 4 → 6 → 7 → 8. Đổi lại, giao diện chưa được bảo vệ dữ liệu sớm hơn.
- Giữ nhánh git riêng cho toàn bộ đợt sửa (ví dụ `fix/8-giai-doan`), mỗi giai đoạn 1 commit.
- Giai đoạn 8 phải chạy lại sau mỗi lần sửa ở các giai đoạn trước, không chỉ chạy 1 lần ở cuối.
