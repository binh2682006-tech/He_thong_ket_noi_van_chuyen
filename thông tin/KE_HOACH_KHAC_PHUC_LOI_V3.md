# KẾ HOẠCH NÂNG CẤP LUỒNG NGHIỆP VỤ & UX — VERSION 3 (5 PHẦN)

Tài liệu **Version 3** tập trung giải quyết triệt để **4 điểm nghẽn trải nghiệm người dùng (UX/Workflow)** khiến ứng dụng hiện khó thao tác:
1. Không có chỗ xem đơn nào đã báo giá (cho cả Tài xế lẫn Khách hàng).
2. Khung chat chưa liên kết thật với đơn hàng (thiếu thẻ đơn, thiếu nút chuyển trang, hội thoại mới bị trống header).
3. Không chốt ngay được từ danh sách đơn đăng, trang `/quotes` (khi mở từ sidebar) và ngay trong khung chat.
4. Không có trang & menu riêng để Khách hàng theo dõi đơn đã đăng.

> **Lưu ý cho coding agent:** Thực hiện tuần tự từ Phần 1 → Phần 5. Sau mỗi phần, đảm bảo `mvn test` (Backend) và `npm run build` (Frontend) chạy xanh trước khi chuyển phần tiếp theo.

---

## PHẦN 1 (P0): BACKEND API — BÁO GIÁ CỦA TÔI, SỐ BÁO GIÁ & LIÊN KẾT CHUYẾN

### Mục tiêu
Cung cấp đủ dữ liệu liên kết giữa `BaiDang` ↔ `BaoGia` ↔ `Chuyen` ↔ `TinNhan` để Frontend hiển thị mượt mà, không cần gọi chắp vá.

### Thay đổi chi tiết
1. **`backend/src/main/java/com/doan/backend/repository/BaoGiaRepository.java`**
   - Bổ sung (nếu chưa có):
     - `List<BaoGia> findByTaiXe_MaTXOrderByThoiGianTaoDesc(Integer maTX);`
     - `long countByBaiDang_MaBDAndTrangThai(Integer maBD, String trangThai);`
     - `Optional<BaoGia> findTopByBaiDang_MaBDAndTaiXe_MaTXOrderByThoiGianTaoDesc(Integer maBD, Integer maTX);`
2. **`backend/src/main/java/com/doan/backend/repository/ChuyenRepository.java`**
   - Bổ sung (nếu chưa có):
     - `Optional<Chuyen> findByBaoGia_BaiDang_MaBD(Integer maBD);`
     - `Optional<Chuyen> findByBaoGia_MaBG(Integer maBG);`
3. **`backend/src/main/java/com/doan/backend/service/BaoGiaService.java` & `controller/BaoGiaController.java`**
   - Thêm endpoint **`GET /api/bao-gia/cua-toi`** (chỉ Tài xế `maNhom == 2`):
     - Trả danh sách báo giá của tài xế đang đăng nhập, mỗi phần tử gồm:
       - `maBG`, `giaBao`, `trangThai`, `tgLayDuKien`, `tgGiaoDuKien`, `hieuLucDen`, `ghiChu`, `bienSo`, `tenLoaiXe`
       - Thông tin bài đăng liên kết: `maBD`, `tieuDe`, `diemLay`, `diemGiao`, `khoiLuongKg`, `trangThaiBaiDang`, `maKH`, `tenKhachHang`
       - Liên kết chuyến (nếu đã được chọn): `maChuyen` (tra từ `chuyenRepo.findByBaoGia_MaBG(bg.getMaBG())`, null nếu chưa có).
4. **`backend/src/main/java/com/doan/backend/service/BaiDangService.java`**
   - Trong `toDto(BaiDang bd)` (dùng cho `getMyPosts()` và `getPostDetail()`):
     - Thêm `soBaoGia`: số báo giá có `trangThai = "Còn hiệu lực"`.
     - Thêm `tongBaoGia`: tổng số báo giá của bài đăng.
     - Thêm `maChuyen`: mã chuyến nếu bài đăng đã có chuyến (null nếu chưa).
5. **`backend/src/main/java/com/doan/backend/service/BanTinService.java`**
   - Trong mỗi item trả về của bản tin cho Tài xế (`getFeed`), kiểm tra xem tài xế hiện tại đã từng báo giá trên `maBD` chưa (`findTopByBaiDang_MaBDAndTaiXe_MaTXOrderByThoiGianTaoDesc`):
     - Thêm `daBaoGia` (`boolean`), `maBGCuaToi` (`Integer`), `giaDaBao` (`BigDecimal`), `trangThaiBaoGiaCuaToi` (`String`).
6. **`backend/src/main/java/com/doan/backend/config/DataSeeder.java`**
   - Trong `seedRbac()`:
     - Đổi tên hiển thị menu `/customer/posts` thành **"Đặt giao hàng mới"**.
     - Thêm menu mới cho Khách hàng (`maNhom = 1`): **"Đơn đăng của tôi"** với `url = "/customer/my-posts"` (đặt ngay dưới "Đặt giao hàng mới", idempotent — chỉ tạo nếu chưa tồn tại).

---

## PHẦN 2 (P0): TRANG RIÊNG "ĐƠN ĐĂNG CỦA TÔI" (`/customer/my-posts`) CHO KHÁCH HÀNG

### Mục tiêu
Tách bạch hoàn toàn giữa **màn hình Đặt giao hàng mới** (Split-Screen bản đồ lớn kiểu Lalamove) và **trang theo dõi Đơn đăng của tôi** (chốt báo giá trực tiếp tại chỗ).

### Thay đổi chi tiết
1. **`frontend/src/pages/customer/CustomerPostsPage.jsx`**
   - Gỡ bỏ tab "Đơn hàng của tôi" khỏi trang này (chỉ tập trung form Đặt giao hàng + bản đồ lớn full-height).
   - Sau khi đăng bài thành công: hiển thị thông báo kèm nút **"Xem đơn đăng của tôi →"** dẫn sang `/customer/my-posts`.
2. **Tạo mới `frontend/src/pages/customer/CustomerMyPostsPage.jsx`**
   - Thanh lọc nhanh theo trạng thái: `Tất cả`, `Chờ duyệt`, `Đã duyệt`, `Đã chọn tài xế`, `Hoàn thành`, `Đã hủy` + ô tìm kiếm theo tiêu đề / địa chỉ.
   - Mỗi thẻ đơn đăng hiển thị:
     - Mã `#maBD`, Tiêu đề, tag `Giao nhanh 1h`, Badge trạng thái màu rõ ràng.
     - Lộ trình `Điểm lấy → Điểm giao`, `Khối lượng • Loại xe • Loại hàng`, `Giá mong muốn`.
     - **Badge nổi bật số báo giá** (VD: `3 báo giá đang chờ` màu cam nếu `soBaoGia > 0`).
   - **Xem & Chốt báo giá ngay tại chỗ (Inline Expand):**
     - Bấm nút **"Xem báo giá (N)"** → gọi `baoGiaApi.listByPost(p.maBD)` và bung danh sách báo giá ngay bên dưới thẻ đơn!
     - Trên mỗi báo giá `Còn hiệu lực`, có sẵn nút **"Chat 1-1"** (`/chat?maBD=...&maBG=...&doiTacId=...`) và nút **"Chốt ngay"** (mở modal xác nhận → gọi `baoGiaApi.chooseDriver(q.maBG)` → chuyển sang `/customer/escrow?maChuyen=...`).
   - Các nút hành động khác theo trạng thái:
     - Nếu có `p.maChuyen`: nút **"Theo dõi chuyến"** (`/trips?maChuyen=...`) và **"Thanh toán Escrow"** (`/customer/escrow?maChuyen=...`).
     - Nếu `Chờ duyệt` hoặc `Đã duyệt`: nút **"Hủy bài"** (có xác nhận).
3. **`frontend/src/App.jsx`**
   - Đăng ký route `<Route path="customer/my-posts" element={<ProtectedRoute allowedRoles={[1]}><CustomerMyPostsPage /></ProtectedRoute>} />`.

---

## PHẦN 3 (P0): XEM ĐƠN ĐÃ BÁO GIÁ (TÀI XẾ) & NÂNG CẤP TRANG BÁO GIÁ (`/quotes`)

### Mục tiêu
- Tài xế luôn biết rõ đơn nào mình đã báo giá, giá bao nhiêu và trạng thái hiện tại.
- Vào thẳng `/quotes` từ Sidebar **không bao giờ bị trống trang**, luôn chọn được đơn để so sánh & chốt ngay.

### Thay đổi chi tiết
1. **`frontend/src/api/baoGiaApi.js`**
   - Thêm `getMyQuotes: () => axiosClient.get('/bao-gia/cua-toi')`.
2. **`frontend/src/pages/driver/DriverFeedPage.jsx`**
   - Thêm 2 tab trên đầu trang:
     - **Tab 1 — Bản tin đơn mới:** trên mỗi thẻ đơn, nếu `item.daBaoGia === true` thì hiển thị badge **"Đã báo giá: xxx đ (trạng thái)"** và nút chuyển nhanh sang tab Báo giá của tôi / Chat 1-1 (tránh báo giá nhầm lại).
     - **Tab 2 — Đơn tôi đã báo giá:** gọi `baoGiaApi.getMyQuotes()`, có bộ lọc trạng thái (`Tất cả`, `Còn hiệu lực`, `Được chọn`, `Bị từ chối`, `Đã rút`, `Hết hạn`). Mỗi thẻ hiển thị: `#maBD — Tiêu đề`, lộ trình, khách hàng, **Giá bạn đã báo**, hiệu lực đến, badge trạng thái và các nút:
       - `Chat 1-1` (`/chat?maBD=...&maBG=...&doiTacId=...`)
       - `Rút lại báo giá` (nếu `Còn hiệu lực`, có confirm)
       - `Theo dõi chuyến` (`/trips?maChuyen=...` nếu `Được chọn` và có `maChuyen`).
3. **`frontend/src/pages/shared/QuoteComparePage.jsx`**
   - **Sửa lỗi mở `/quotes` không có `?maBD=...`:**
     - Nếu `user.maNhom === 1` (Khách): tự tải `baiDangApi.getMyPosts()`, hiển thị danh sách đơn bên trái (ưu tiên đơn có `soBaoGia > 0` lên đầu) và tự động chọn đơn đầu tiên nếu URL chưa có `maBD`.
     - Nếu `user.maNhom === 2` (Tài xế): tự tải `baoGiaApi.getMyQuotes()`, hiển thị danh sách đơn tài xế đã báo giá bên trái để bấm xem chi tiết.
   - Đảm bảo nút **"Chốt ngay (Chọn tài xế)"** luôn hiển thị rõ ràng, hoạt động mượt mà với modal xác nhận và chuyển ngay sang `/customer/escrow?maChuyen=...`.

---

## PHẦN 4 (P1): LIÊN KẾT KHUNG CHAT (`ChatPage.jsx`) VỚI ĐƠN HÀNG & CHỐT NGAY TRONG CHAT

### Mục tiêu
Biến khung chat từ chat rời rạc thành **khung thương lượng gắn chặt với đơn hàng** (xem đủ thông tin đơn, nhảy qua lại đơn/chuyến, và Khách hàng có thể **Chốt giá ngay trong khung chat**).

### Thay đổi chi tiết
1. **`frontend/src/pages/shared/ChatPage.jsx`**
   - Khi `active` thay đổi (`active.maBD`, `active.doiTacId`, `active.maBG`):
     - Tự động gọi `Promise.all([baiDangApi.getPostDetail(active.maBD), baoGiaApi.listByPost(active.maBD)])` để luôn có dữ liệu đơn hàng & báo giá thật — **khắc phục hoàn toàn lỗi header trắng trơn khi mở hội thoại mới chưa có tin nhắn**.
   - **Thẻ Đơn hàng gắn cố định trên đầu khung chat:**
     - Dòng 1: Tên đối tác + `#maBD — Tiêu đề` + Badge trạng thái đơn.
     - Dòng 2: Lộ trình `Điểm lấy → Điểm giao` • `Khối lượng kg` • `Loại xe` • `Giá mong muốn`.
     - Dòng 3 (nếu tìm thấy báo giá của tài xế trong hội thoại): hiển thị nổi bật **Báo giá hiện tại: `xxx.000 đ`** (`trangThai`, `bienSo`).
     - **Thanh nút hành động nhanh trên thẻ đơn:**
       - Nếu là **Khách hàng** (`maNhom === 1`) và báo giá đang `Còn hiệu lực` và bài đăng đang `Đã duyệt`: hiện nút nổi bật màu xanh/cam **"Chốt tài xế này"** (bấm mở modal xác nhận → gọi `baoGiaApi.chooseDriver(quote.maBG)` → chuyển sang `/customer/escrow?maChuyen=...`).
       - Nếu đơn đã có `maChuyen`: hiện nút **"Theo dõi chuyến"** (`/trips?maChuyen=...`).
       - Luôn có nút **"Xem báo giá đơn"** (`/quotes?maBD=...`).
   - Sau khi gửi tin nhắn (`handleSend`): gọi thêm `tinNhanApi.getConversations()` để hội thoại mới xuất hiện ngay ở cột danh sách bên trái và đánh dấu highlight hội thoại đang chọn.

---

## PHẦN 5 (P2): KIỂM THỬ TỰ ĐỘNG & NGHIỆM THU VERSION 3

### Checklist kiểm thử bắt buộc
1. **Backend (`mvn test`):**
   - Test `GET /api/bao-gia/cua-toi` trả đúng báo giá của tài xế kèm thông tin bài đăng & `maChuyen`.
   - Test `BaiDangService.getMyPosts()` trả đúng `soBaoGia` và `maChuyen`.
   - Test `BanTinService.getFeed()` trả đúng `daBaoGia = true` sau khi tài xế gửi báo giá.
2. **Frontend (`npm run build`):**
   - Biên dịch sạch không lỗi import/JSX.
3. **Kiểm thử luồng thực tế trên trình duyệt:**
   - **Khách hàng (`khach1`):**
     - Sidebar có 2 mục tách biệt: **Đặt giao hàng mới** (`/customer/posts`) và **Đơn đăng của tôi** (`/customer/my-posts`).
     - Vào **Đơn đăng của tôi** → thấy badge số báo giá → bung báo giá & bấm **Chốt ngay** tại chỗ (hoặc bấm vào `/quotes` từ sidebar vẫn thấy ngay danh sách đơn để chốt).
     - Mở **Chat 1-1** từ báo giá → đầu khung chat hiện đủ thẻ đơn hàng + giá báo + nút **Chốt tài xế này** ngay trong chat.
   - **Tài xế (`taixe1`):**
     - Trên **Bản tin đơn hàng**, đơn đã báo giá có badge `"Đã báo giá"`.
     - Chuyển sang tab **Đơn tôi đã báo giá** → thấy toàn bộ đơn đã báo giá + trạng thái + nút Chat / Rút lại / Theo dõi chuyến.
