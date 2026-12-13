# KẾ HOẠCH KHẮC PHỤC LỖI & NÂNG CẤP HỆ THỐNG GIAO HÀNG — VERSION 2 (7 PHẦN)

Tài liệu **Version 2** này tiếp nối kết quả rà soát trước đó, tập trung vào **5 lỗi mới phát hiện khi chạy thử thực tế** cùng **các lỗi logic/đồng bộ tương tự** tìm thấy trực tiếp trong mã nguồn `backend/` và `frontend/`, chia thành **7 phần theo mức độ ưu tiên (`P0 → P3`)**.

---

## TỔNG QUAN 7 PHẦN (VERSION 2)

| Phần | Tên phần | Mức độ | Lỗi gốc & Lỗi tương tự đi kèm |
|---|---|---|---|
| **Phần 1** | Đồng bộ trạng thái Hủy chuyến & Hoàn thành chuyến (Backend + UI) | **P0 – Nghiêm trọng** | Hủy chuyến không cập nhật `BaiDang`, `ChuyenService.toDto` thiếu thông tin hủy, vẫn bấm được bước tiếp/GPS/thanh toán sau khi hủy; hoàn thành bước 5 chưa đổi `BaiDang` sang `Hoàn thành` |
| **Phần 2** | Tuyến đường thực tế theo đường bộ trên bản đồ (OSRM Routing) | **P0 – Cốt lõi** | `RoutePickerMap` & `LiveTrackingMap` đang vẽ đường thẳng nối 2 điểm thay vì lộ trình đường bộ thực tế + quãng đường km & thời gian dự kiến |
| **Phần 3** | Công thức đề xuất giá & Giới hạn khung giá theo Quãng đường + Khối lượng + Loại xe | **P0 – Cốt lõi** | Chưa tính cước đề xuất, chưa chặn giá quá thấp/quá cao (Min–Max) ở cả Tạo đơn và Gửi báo giá; chưa kiểm tra khối lượng vượt tải trọng loại xe trên UI |
| **Phần 4** | Sửa lỗi chọn Loại hàng & Hiển thị thông tin đơn rõ ràng trên form Đặt đơn | **P1 – Cao** | Ô chọn Loại hàng bị ẩn trong `<details>` đóng mặc định, thiếu label, còn hiện mục `"Hàng cấm"` trong dropdown, dễ lỗi khi chọn |
| **Phần 5** | Chọn chuyến lịch sử trực tiếp trên màn hình Đánh giá & Khiếu nại (và màn hình liên quan) | **P1 – Cao** | `RatingDisputePage` bắt gõ tay số `maChuyen`, không đọc `?maChuyen=` từ URL, không lọc danh sách chuyến đã giao/hoàn thành & không báo đã đánh giá |
| **Phần 6** | Rà soát & Chuẩn hóa các điểm tương tự trên Escrow, Chat, Báo giá & Hủy đơn | **P2 – Trung bình** | Chặn thanh toán/GPS/chuyển bước trên chuyến đã hủy; hiển thị badge trạng thái thống nhất (`Đã hủy`, `Hoàn thành`, `Đang giao`); đồng bộ chọn đơn/chuyến thay vì nhập mã tay |
| **Phần 7** | Kiểm thử tự động (Backend Test + Frontend Build) & Nghiệm thu E2E | **P3 – Kiểm chứng** | Bổ sung test cho hủy chuyến, tính giá min–max, hoàn thành đồng bộ `BaiDang`, chạy `mvn test` & `npm run build` |

---

## PHẦN 1 (P0): ĐỒNG BỘ TRẠNG THÁI HỦY CHUYẾN & HOÀN THÀNH CHUYẾN

### Lỗi phát hiện trong mã nguồn
1. **`HuyChuyenService.huyChuyen()` (`L29–114`):**
   - Khi hủy chuyến thành công, chỉ lưu bảng `HuyChuyen` và cập nhật `GiaoDich`, **KHÔNG cập nhật `BaiDang.trangThai = "Đã hủy"`** (bài đăng vẫn kẹt ở `"Đã chọn tài xế"`).
2. **`ChuyenService.toDto()` (`L162–203`):**
   - Không truy vấn `HuyChuyenRepository`, nên API `GET /api/chuyen` và `GET /api/chuyen/{id}` **không trả về `daHuy`, `lyDoHuy`, `nguoiHuy`, `tenNguoiHuy`, `thoiGianHuy`, `phiHuy`**.
   - `ChuyenService.capNhatTrangThai()` & `hoanThanhChuyen()` **không kiểm tra `huyChuyenRepo.existsById(maChuyen)`** → vẫn cho cập nhật bước hoặc hoàn thành trên chuyến đã bị hủy!
3. **Lỗi tương tự — Hoàn thành chuyến không đồng bộ `BaiDang`:**
   - `ChuyenService.hoanThanhChuyen()` (`L126–150`) chuyển `Chuyen` sang bước 5 (`Hoàn thành`) nhưng **không đổi `BaiDang.trangThai = "Hoàn thành"`**, khiến tab *Đơn hàng của tôi* không bao giờ thấy đơn hoàn thành.
4. **`TripTrackingPage.jsx` (`L123–180`):**
   - Sau khi hủy chuyến chỉ gọi `loadDetail()`, **không gọi `loadTrips()`** để cập nhật cột danh sách bên trái.
   - Không hiển thị khối cảnh báo đỏ thông tin hủy chuyến (Người hủy, Lý do, Phí hủy, Thời gian hủy) và không ẩn các nút `Bước tiếp theo`, `Xác nhận nhận hàng`, `Phát GPS`, `Hủy chuyến` khi `detail.daHuy === true`.

### Danh sách file cần sửa
- `backend/.../service/HuyChuyenService.java`: cập nhật `BaiDang.setTrangThai("Đã hủy")` và lưu `baiDangRepo.save(bd)`.
- `backend/.../service/ChuyenService.java`: inject `HuyChuyenRepository` & `BaiDangRepository`; trả đầy đủ `daHuy`, `thongTinHuy` trong `toDto()`; chặn `capNhatTrangThai()`/`hoanThanhChuyen()` nếu đã hủy; cập nhật `BaiDang.setTrangThai("Hoàn thành")` khi hoàn thành bước 5.
- `backend/.../service/ViTriService.java` & `ThanhToanService.java`: chặn phát GPS và chặn thanh toán Escrow nếu chuyến đã bị hủy.
- `frontend/src/pages/shared/TripTrackingPage.jsx`: hiển thị badge `"Đã hủy"` ở danh sách trái & chi tiết; hiện khung thông tin hủy chuyến đầy đủ; ẩn toàn bộ nút thao tác hành trình khi `detail.daHuy === true`; gọi cả `loadDetail()` và `loadTrips()` sau khi hủy/xác nhận.

### Tiêu chí kiểm thử
- Hủy chuyến → danh sách chuyến & chi tiết chuyển ngay sang trạng thái **Đã hủy** kèm đầy đủ lý do, người hủy, phí hủy, thời gian; bài đăng tương ứng đổi sang **Đã hủy**; mọi nút bước tiếp/GPS/thanh toán bị khóa ở cả UI lẫn API.

---

## PHẦN 2 (P0): TUYẾN ĐƯỜNG THỰC TẾ THEO ĐƯỜNG BỘ TRÊN BẢN ĐỒ (OSRM ROUTING)

### Lỗi phát hiện trong mã nguồn
- `RoutePickerMap.jsx` & `LiveTrackingMap.jsx` hiện vẽ `<Polyline positions={[p1, p2]} />` — chỉ là **1 đoạn thẳng nối chim bay** giữa Điểm lấy và Điểm giao, không bám theo đường phố thực tế.

### Giải pháp chi tiết
1. Thêm hàm `fetchDrivingRoute(p1, p2)` trong `frontend/src/utils/geocoding.js`:
   - Gọi OSRM public API: `https://router.project-osrm.org/route/v1/driving/{lng1},{lat1};{lng2},{lat2}?overview=full&geometries=geojson`.
   - Trả về `{ coordinates: [[lat, lng], ...], distanceKm, durationMin, isFallback: false }`.
   - Có cache theo cặp tọa độ (tránh gọi lặp) và fallback an toàn về đường thẳng nét đứt + `Haversine × 1.25` nếu mạng chập chờn/timeout 5s.
2. Cập nhật `RoutePickerMap.jsx`:
   - Vẽ `<Polyline positions={routeCoords} pathOptions={{ color: '#F26722', weight: 5, opacity: 0.9 }} />` bám sát đường bộ thực tế.
   - Hiển thị huy hiệu nổi trên bản đồ: **Quãng đường thực tế (`xx.x km`) • Thời gian dự kiến (`~xx phút`)** và callback `onRouteChange({ distanceKm, durationMin })` lên `CustomerPostsPage.jsx`.
3. Cập nhật `LiveTrackingMap.jsx`:
   - Vẽ tuyến đường bộ dự kiến (nét đứt cam/xám) từ Điểm lấy → Điểm giao, chồng lên tuyến GPS thực tế tài xế đã đi (nét liền xanh lá).

### Danh sách file cần sửa
- `frontend/src/utils/geocoding.js`
- `frontend/src/components/Map/RoutePickerMap.jsx`
- `frontend/src/components/Map/LiveTrackingMap.jsx`

---

## PHẦN 3 (P0): ĐỀ XUẤT GIÁ & GIỚI HẠN KHUNG GIÁ THEO QUÃNG ĐƯỜNG + KHỐI LƯỢNG + LOẠI XE

### Lỗi phát hiện trong mã nguồn
- `CustomerPostsPage.jsx` chỉ kiểm tra `giaMongMuon >= 1000` (không phụ thuộc km, kg hay loại xe); thẻ chọn loại xe chưa hiển thị tải trọng tối đa và giá cước ước tính.
- `BaiDangService.java` và `BaoGiaService.java` chưa tính khung giá tham khảo (`min – max`) để ngăn nhập giá phá giá vô lý (VD: 1.000đ cho 300kg đi 25km) hoặc hét giá quá cao.
- Chưa cảnh báo/chặn khi `khoiLuongKg` vượt tải trọng hợp lý của loại xe khách chọn (VD: chọn *Xe máy* nhưng nhập `500 kg`).

### Giải pháp đề xuất (chuẩn hóa cả Backend & Frontend)
1. **Bảng cấu hình giá & tải trọng theo `LoaiXe` (dùng chung Frontend + Backend):**
   - **Xe máy:** tối đa `50 kg` | Mở cửa `15.000 đ` | `5.000 đ/km` | Phụ phí `500 đ/kg` (vượt `15 kg`).
   - **Xe bán tải:** tối đa `500 kg` | Mở cửa `60.000 đ` | `12.000 đ/km` | Phụ phí `300 đ/kg` (vượt `100 kg`).
   - **Xe tải nhỏ:** tối đa `1.000 kg` | Mở cửa `100.000 đ` | `15.000 đ/km` | Phụ phí `250 đ/kg` (vượt `200 kg`).
   - **Xe tải thùng:** tối đa `3.500 kg` | Mở cửa `180.000 đ` | `22.000 đ/km` | Phụ phí `200 đ/kg` (vượt `500 kg`).
   - **Xe tải lớn:** tối đa `10.000 kg` | Mở cửa `300.000 đ` | `30.000 đ/km` | Phụ phí `150 đ/kg` (vượt `1.000 kg`).
2. **Công thức đề xuất & biên độ giới hạn:**
   - `giaDeXuat = lamTronNghin(giaMoCua + distanceKm * donGiaKm + phuPhiKg + (giaoNhanh ? phiGiaoNhanh : 0))`
   - **Giới hạn hợp lệ:** `giaMin = max(giaMoCua, 0.7 × giaDeXuat)` đến `giaMax = 2.0 × giaDeXuat`.
3. **Trải nghiệm trên giao diện:**
   - `CustomerPostsPage.jsx`: hiển thị hộp **"Giá đề xuất: xxx.000 đ (Khung hợp lệ: min – max)"** + nút **"Dùng giá đề xuất"** 1-click; tự báo lỗi đỏ nếu nhập `giaMongMuon` ngoài `[giaMin, giaMax]` hoặc `khoiLuongKg` vượt tải trọng tối đa của loại xe (kèm nút gợi ý chuyển nhanh sang loại xe phù hợp).
   - `DriverFeedPage.jsx`: hiển thị khung giá tham khảo khi tài xế gửi báo giá thương lượng và chặn nhập ngoài biên độ hợp lý.
   - `BaiDangService.java` & `BaoGiaService.java`: bổ sung hàm `PricingHelper` phía Backend kiểm tra cùng quy tắc để không bị bypass qua API.

### Danh sách file cần sửa
- **Backend:** `backend/.../service/PricingHelper.java` (tạo mới), `BaiDangService.java`, `BaoGiaService.java`.
- **Frontend:** `frontend/src/utils/pricing.js` (tạo mới), `CustomerPostsPage.jsx`, `DriverFeedPage.jsx`.

---

## PHẦN 4 (P1): SỬA LỖI KHÔNG CHO CHỌN LOẠI HÀNG & CẢI THIỆN FORM ĐẶT ĐƠN

### Lỗi phát hiện trong mã nguồn
- Trong `CustomerPostsPage.jsx` (`L286–297`):
  - Ô `<select>` chọn **Loại hàng** đang bị nhét trong thẻ `<details>` **đóng mặc định** (không có thuộc tính `open`), không có nhãn `Loại hàng`, khiến người dùng không thấy hoặc không chọn được.
  - Dropdown đang hiển thị cả `"Hàng cấm"` (dù Backend cấm đăng theo QĐ3) và thiếu hiển thị lỗi nếu chưa chọn loại hàng.
  - Khối *Thông tin người nhận* cũng nên mở rõ ràng (hoặc tự động bung `<details>` khi có lỗi validation bên trong để người dùng thấy ngay ô bị tô đỏ!).

### Giải pháp chi tiết
1. Đưa trường **Loại hàng** ra trực tiếp khu vực chọn chính ngay dưới **Loại xe** (dạng chip/button hoặc dropdown có nhãn `Loại hàng *` rõ ràng), **lọc/disable mục `"Hàng cấm"`** kèm chú thích nhỏ *"Không hỗ trợ vận chuyển hàng cấm (QĐ3)"*.
2. Mở mặc định các khối form cần nhập (`<details open>`) hoặc thay bằng các section gọn gàng có tiêu đề rõ (Lộ trình → Loại xe & Loại hàng → Hàng hóa & Giá → Người nhận), đảm bảo không có trường bắt buộc nào bị ẩn.
3. Đảm bảo `maLoaiHang` và `maLoaiXe` luôn khởi tạo an toàn bằng giá trị đầu tiên hợp lệ (không phải Hàng cấm).

### Danh sách file cần sửa
- `frontend/src/pages/customer/CustomerPostsPage.jsx`.

---

## PHẦN 5 (P1): CHỌN CHUYẾN LỊCH SỬ TRỰC TIẾP TRÊN MÀN HÌNH ĐÁNH GIÁ & KHIẾU NẠI

### Lỗi phát hiện trong mã nguồn
- Trong `RatingDisputePage.jsx` (`L93`, `L105`):
  - Cả 2 form **Đánh giá** và **Khiếu nại** đều dùng `<input type="number" placeholder="Mã chuyến" />`, bắt người dùng tự nhớ mã chuyến để gõ tay.
  - Không gọi `chuyenApi.getMyTrips()` để nạp danh sách chuyến lịch sử.
  - Không đọc query param `?maChuyen=...` từ URL khi bấm nút *"Đánh giá / Khiếu nại"* từ trang `TripTrackingPage.jsx`.

### Giải pháp chi tiết
1. Nạp danh sách chuyến của người dùng qua `chuyenApi.getMyTrips()` (đã trả kèm `daHuy`, `daDanhGia`, `thuTu`, `diemLay`, `diemGiao`, `tenTaiXe`/`tenKH`, `tgGiaoThucTe`).
2. **Form Đánh giá:** Thay ô nhập số bằng **Dropdown chọn chuyến lịch sử** chỉ hiển thị các chuyến đủ điều kiện (`thuTu === 5 && !daHuy`), hiển thị dạng: `#12 — Giao thùng hàng (Quận 1 → Quận 7) • Tài xế A [Chưa đánh giá / Đã đánh giá]`, vô hiệu hóa chuyến đã đánh giá.
3. **Form Khiếu nại:** Thay ô nhập số bằng **Dropdown chọn chuyến lịch sử** hiển thị các chuyến ở bước `4 (Đã giao)` hoặc `5 (Hoàn thành)` chưa bị hủy, kèm ghi chú rõ hạn khiếu nại (`TS04 = 24h`).
4. Đọc `useSearchParams()` (`?maChuyen=...`) để tự động chọn sẵn chuyến tương ứng khi điều hướng từ `TripTrackingPage`.
5. Hiển thị thêm **Lịch sử đánh giá đã gửi/nhận** ngay trên trang để người dùng đối chiếu trực quan.

### Danh sách file cần sửa
- `backend/.../service/ChuyenService.java` (trả thêm cờ `daDanhGia` cho người dùng hiện tại trong `toDto()`).
- `frontend/src/pages/shared/RatingDisputePage.jsx`.

---

## PHẦN 6 (P2): RÀ SOÁT CÁC LỖI TƯƠNG TỰ TRÊN ESCROW, CHAT & LỊCH SỬ ĐƠN

### Các lỗi tương tự phát hiện thêm
1. **`EscrowPaymentPage.jsx`:** Kiểm tra & lọc bỏ các chuyến đã bị hủy khỏi danh sách cần thanh toán; hiển thị rõ số tiền, tuyến đường và trạng thái thanh toán của từng chuyến.
2. **`ChatPage.jsx`:** Hiển thị rõ danh sách hội thoại theo bài đăng/chuyến (kèm trạng thái đơn) để không bao giờ phải nhớ mã bài đăng hay mã đối tác.
3. **`CustomerPostsPage.jsx` (tab Đơn hàng của tôi):** Thêm bộ lọc theo trạng thái (`Tất cả`, `Chờ duyệt`, `Đã duyệt`, `Đã chọn tài xế`, `Hoàn thành`, `Đã hủy`) và nút đi thẳng sang **Theo dõi chuyến** nếu bài đăng đã có chuyến.
4. **Chuẩn hóa hiển thị tiền & ngày giờ:** Dùng formatter thống nhất `formatVND()` và `formatDateTime()` (`vi-VN`) trên toàn bộ Frontend.

### Danh sách file cần sửa
- `frontend/src/pages/customer/EscrowPaymentPage.jsx`
- `frontend/src/pages/shared/ChatPage.jsx`
- `frontend/src/pages/customer/CustomerPostsPage.jsx`

---

## PHẦN 7 (P3): KIỂM THỬ HỒI QUY & NGHIỆM THU VERSION 2

### Checklist kiểm thử
1. **Backend (`mvn test`):**
   - Test `HuyChuyenService`: hủy chuyến → `BaiDang.trangThai == "Đã hủy"`, `ChuyenService.getDetail()` trả `daHuy == true` + đầy đủ lý do/phí hủy; chặn `nextStep`, `hoanThanhChuyen`, `postLocation`, `thanhToan` trên chuyến đã hủy.
   - Test `ChuyenService.hoanThanhChuyen()`: hoàn thành bước 5 → `BaiDang.trangThai == "Hoàn thành"`.
   - Test `PricingHelper` / `BaiDangService` / `BaoGiaService`: từ chối giá dưới `giaMin` hoặc trên `giaMax`, từ chối khối lượng vượt tải trọng loại xe.
2. **Frontend (`npm run build`):** Biên dịch sạch không lỗi.
3. **E2E trên trình duyệt:**
   - Chọn 2 điểm trên bản đồ → thấy đường cong bám theo đường phố thực tế + số km & phút + tự điền địa chỉ + tự tính giá đề xuất & khung min–max.
   - Chọn được Loại hàng trực tiếp trên form (không bị ẩn, không cho chọn Hàng cấm).
   - Hủy 1 chuyến → trạng thái & thông tin hủy cập nhật tức thì ở cả chi tiết, danh sách chuyến và đơn hàng.
   - Mở trang Đánh giá & Khiếu nại → chọn trực tiếp từ dropdown chuyến lịch sử (không phải gõ mã tay).
