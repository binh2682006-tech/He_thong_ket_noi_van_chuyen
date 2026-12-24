# KẾ HOẠCH KHẮC PHỤC LỖI & NÂNG CẤP GIAO DIỆN — VERSION 8 (6 PHẦN)

Tài liệu **Version 8** xử lý dứt điểm lỗi Admin không nhận/xem được đơn khiếu nại, chuẩn hóa hiển thị danh sách chọn đơn khiếu nại/đánh giá, phân tách rõ các vùng trạng thái đơn hàng/chuyến hàng và đồng bộ các lỗi hiển thị tương tự ở Ví, Escrow, Chuông thông báo và Bản tin:

1. **Backend — Sửa lỗi gốc Admin & đối tác không tải được Khiếu nại** (`open-in-view=false` + `LazyInitializationException` trên `nguoiXL`).
2. **Frontend (`/disputes`) — Đưa tiêu đề đơn hàng lên đầu khi chọn Đánh giá & Khiếu nại**, thêm khung tóm tắt chuyến bên dưới và sửa `useEffect` / hiển thị lỗi tải cho Admin.
3. **Frontend (`/customer/my-posts`) — Chia 3 vùng bằng Tab** (`Đang đợi`, `Đã hoàn thành`, `Đã hủy`) kèm bộ đếm & giữ nguyên ô lưới so sánh báo giá V7.
4. **Frontend (`/trips`) — Chia 2 vùng Tab** (`Đơn hiện tại`, `Các đơn đã qua`) cho cả Tài xế lẫn Khách hàng; mặc định mở `Đơn hiện tại`, nếu trống hiển thị `"Hiện chưa có đơn"`.
5. **Frontend — Sửa 4 lỗi hiển thị & lệch logic tương tự ở các trang khác** (`DriverWalletPage`, `EscrowPaymentPage`, `NotificationBell`, `DriverFeedPage`).
6. **Kiểm thử tự động & Đồng bộ 5 file zip.**

---

## PHẦN 1 (P0): BACKEND — SỬA LỖI ADMIN KHÔNG TẢI ĐƯỢC ĐƠN KHIẾU NẠI & CHO PHÉP ĐỐI TÁC XEM KHIẾU NẠI LIÊN QUAN

### Nguyên nhân gốc đã xác định
- Trong `backend/src/main/resources/application.properties`, cấu hình **`spring.jpa.open-in-view=false`**.
- Ở `KhieuNai.java`, trường `nguoiXL` khai báo `@ManyToOne(fetch = FetchType.LAZY)`.
- Hàm đọc `KhieuNaiService.getDanhSachKhieuNai(...)` và `getChiTiet(...)` **chưa gắn `@Transactional(readOnly = true)`**, nên khi `toDto()` gọi `kn.getNguoiXL().getHoTen()` trên bất kỳ khiếu nại nào đã xử lý (`nguoiXL != null`), Hibernate ném `LazyInitializationException` làm API `GET /api/khieu-nai` lỗi 400/500. Ở Frontend, `Promise.allSettled` nuốt lỗi nên Admin thấy `0` khiếu nại!
- Ngoài ra, `getDanhSachKhieuNai()` cho người dùng thường hiện mới lọc `findByNguoiGui_MaTK`, nên khi Khách gửi khiếu nại cho Tài xế (và Tài xế nhận chuông `KHIEU_NAI_MOI`), Tài xế bấm vào cũng không thấy khiếu nại gắn trên chuyến của mình.

### Thay đổi chi tiết
1. **`backend/src/main/java/com/doan/backend/repository/KhieuNaiRepository.java`**
   - Bổ sung query lấy các khiếu nại mà user là người gửi, khách hàng hoặc tài xế của chuyến:
     ```java
     @Query("""
             SELECT k FROM KhieuNai k
             WHERE k.nguoiGui.maTK = :maTK
                OR k.chuyen.baoGia.baiDang.khachHang.maTK = :maTK
                OR k.chuyen.baoGia.taiXe.maTX = :maTK
             ORDER BY k.thoiGianGui DESC
             """)
     List<KhieuNai> findRelatedByUser(@Param("maTK") Integer maTK);
     ```
2. **`backend/src/main/java/com/doan/backend/service/KhieuNaiService.java`**
   - Gắn **`@Transactional(readOnly = true)`** cho `getDanhSachKhieuNai(TaiKhoan currentUser)` và `getChiTiet(Integer maKN)`.
   - Khi `currentUser` là Admin (`maNhom == 3`): giữ nguyên `khieuNaiRepo.findAllByOrderByThoiGianGuiDesc()`.
   - Khi `currentUser` là Khách hàng / Tài xế: dùng `khieuNaiRepo.findRelatedByUser(currentUser.getMaTK())`.
3. **Rà soát đồng bộ `@Transactional(readOnly = true)` cho các hàm đọc khác đụng `LAZY`:**
   - Bổ sung `@Transactional(readOnly = true)` cho các hàm `get...` trả DTO ở `AdminBaiDangService`, `AdminTaiXeService`, `AdminSystemService`, `BaiDangService`, `BanTinService`, `BaoGiaService`, `ChuyenService`, `TaiXeService` để tránh hoàn toàn lỗi `LazyInitializationException` khi `open-in-view=false`.

---

## PHẦN 2 (P0): FRONTEND (`/disputes`) — TIÊU ĐỀ ĐƠN LÊN ĐẦU KHI CHỌN KHIẾU NẠI & SỬA TẢI CHO ADMIN

File: **`frontend/src/pages/shared/RatingDisputePage.jsx`**

### Thay đổi chi tiết
1. **Đưa tiêu đề đơn hàng lên đầu trong dropdown chọn chuyến (cả Đánh giá lẫn Khiếu nại):**
   - Sửa `nhanChuyen(t, coDanhGia)` thành định dạng gọn sạch, dễ đọc (bỏ chuỗi địa chỉ dài khỏi thẻ `<option>`):
     ```js
     const nhanChuyen = (t, coDanhGia) =>
       `${t.tieuDe} — Chuyến #${t.maChuyen} (${nhanVat(t) || 'chưa rõ'})` +
       (coDanhGia ? ` [${t.daDanhGia ? 'Đã đánh giá' : 'Chưa đánh giá'}]` : '');
     ```
   - Ngay bên dưới ô `<select>` của **Form Đánh giá** và **Form Gửi khiếu nại**, hiển thị **Khung tóm tắt chuyến đang chọn** (nếu đã chọn `maChuyen`):
     - Tiêu đề đơn + Mã chuyến `#...`
     - Tuyến đường (`diemLay → diemGiao`)
     - Cước (`tongTien`) + Trạng thái chuyến (`Bước X/5`) + Cảnh báo nếu trễ `Giao nhanh 1h` hoặc quá 24h (`TS04`).
2. **Sửa lỗi tải danh sách khiếu nại & đánh giá của Admin:**
   - Đổi dependency `useEffect` từ `[]` thành **`[user?.maTK, isAdmin]`** để luôn gọi lại đúng nhánh `isAdmin` khi phiên đăng nhập sẵn sàng.
   - Kiểm tra `dsRes.status === 'rejected'` (và `ratingRes.status === 'rejected'`): hiển thị thông báo lỗi rõ ràng trên giao diện nếu API lỗi, không nuốt âm thầm thành `[]`.
   - Khi `isAdmin === true`: thêm thanh tóm tắt nhanh đầu bảng khiếu nại gồm số đơn **`Chờ Admin xử lý (N)`** (nổi bật) và **`Đã xử lý (M)`** để Admin bấm lọc nhanh ngay lập tức.

---

## PHẦN 3 (P0): FRONTEND (`/customer/my-posts`) — CHIA 3 VÙNG TAB ĐƠN ĐĂNG KHÁCH HÀNG

File: **`frontend/src/pages/customer/CustomerMyPostsPage.jsx`**

### Thay đổi chi tiết
1. **Phân nhóm 3 vùng rõ ràng bằng Tab kèm bộ đếm (mặc định mở vùng `Đang đợi`):**
   - **Tab 1 — `Đang đợi (N)`** (`activeTab = 'waiting'`): gồm các đơn ở trạng thái `'Đã duyệt'`, `'Chờ duyệt'`, `'Đã chọn tài xế'`.
     - Cho phép chọn lọc con nhẹ bên trong (tùy chọn): `Tất cả đang đợi` | `Đang chờ báo giá` (`soBaoGia === 0 && 'Đã duyệt'`) | `Đã có báo giá chờ chốt` (`soBaoGia > 0 && 'Đã duyệt'`) | `Đã chọn tài xế`.
     - Giữ nguyên toàn bộ banner gợi ý tăng giá V6 + ô lưới so sánh/chốt báo giá 2 cột V7 ngay bên dưới bài đăng.
   - **Tab 2 — `Đã hoàn thành (N)`** (`activeTab = 'completed'`): gồm các đơn `'Hoàn thành'`.
   - **Tab 3 — `Đã hủy (N)`** (`activeTab = 'cancelled'`): gồm các đơn `'Đã hủy'` và `'Từ chối'` (hiển thị lý do hủy/từ chối và nút *"Đăng lại đơn tương tự"*).
2. **Trạng thái rỗng theo từng vùng:**
   - Nếu vùng đang chọn không có đơn, hiển thị thông báo đúng ngữ cảnh (ví dụ: *"Hiện chưa có đơn hàng nào đang đợi."* / *"Chưa có đơn hàng nào hoàn thành."* / *"Chưa có đơn hàng nào bị hủy."*).

---

## PHẦN 4 (P0): FRONTEND (`/trips`) — CHIA 2 VÙNG ĐƠN HIỆN TẠI & ĐƠN ĐÃ QUA

File: **`frontend/src/pages/shared/TripTrackingPage.jsx`**

### Thay đổi chi tiết
1. **Phân chia danh sách chuyến (áp dụng cho cả Tài xế lẫn Khách hàng):**
   - **`Đơn hiện tại`** (`activeTab = 'current'`): lọc các chuyến thỏa `!t.daHuy && t.thuTu < 5` (từ bước `1` đến bước `4`).
   - **`Các đơn đã qua`** (`activeTab = 'past'`): lọc các chuyến thỏa `t.daHuy || t.thuTu === 5` (`Hoàn thành` hoặc `Đã hủy`).
2. **Giao diện 2 Tab ở đầu cột danh sách bên trái:**
   - Nút **`Đơn hiện tại ({currentTrips.length})`** (mặc định mở khi vào trang) và **`Các đơn đã qua ({pastTrips.length})`**.
3. **Quy tắc tự chọn chuyến (`selectedId`) & thông báo rỗng:**
   - Nếu URL có `?maChuyen={id}`: tìm chuyến `id` trong `trips` → tự động bật đúng tab chứa chuyến đó (`current` hoặc `past`) và chọn `id`.
   - Nếu URL **không** có `?maChuyen`: mặc định ở tab **`Đơn hiện tại`**:
     - Nếu `currentTrips.length > 0`: tự động chọn `currentTrips[0].maChuyen`.
     - Nếu `currentTrips.length === 0`: đặt `selectedId = null` và `detail = null` (tuyệt đối **không** tự lấy đơn đã qua hiển thị sang bên phải!).
   - Khi chuyển tab qua lại: cập nhật `selectedId` sang phần tử đầu tiên của tab vừa bấm (hoặc `null` nếu tab đó trống).
4. **Thông báo khi chưa có đơn:**
   - Ở danh sách bên trái khi tab `Đơn hiện tại` rỗng: hiển thị nổi bật **`Hiện chưa có đơn`**.
   - Ở khung chi tiết bên phải khi `!detail`: hiển thị card trạng thái trống rõ ràng (*"Hiện chưa có đơn hàng nào đang thực hiện"*) kèm nút dẫn nhanh tới **`Bản tin đơn hàng`** (Tài xế) hoặc **`Đơn đăng của tôi` / `Đặt giao hàng mới`** (Khách hàng).

---

## PHẦN 5 (P1): SỬA CÁC LỖI HIỂN THỊ & LỆCH LOGIC TƯƠNG TỰ Ở CÁC TRANG KHÁC

1. **`frontend/src/pages/driver/DriverWalletPage.jsx` — Đồng bộ hạn mức rút tiền tối thiểu `100.000đ` (`TS06`):**
   - Hiện tiêu đề ghi `"tối thiểu 100.000đ"` (khớp tham số `TS06 = 100000` ở Backend) nhưng validation JS + thuộc tính `min` + placeholder lại ghi `50000` / `50.000`.
   - Sửa đồng nhất toàn bộ sang **`100000`** (`min={100000}`, placeholder `"Tối thiểu 100.000"`, lỗi `"Số tiền rút tối thiểu 100.000 đ"`).
2. **`frontend/src/pages/customer/EscrowPaymentPage.jsx` — Tách rõ chuyến cần thanh toán vs đã thanh toán:**
   - Hiện khung `"Chuyến cần thanh toán ({trips.length})"` lại hiển thị lẫn cả các chuyến `"Đã giải ngân"` / `"Đang giữ trung gian"`.
   - Tách thành 2 tab rõ ràng: **`Chuyến cần thanh toán (N)`** (mặc định, lọc đúng `canPay(t)`, trống thì báo *"Hiện chưa có chuyến nào cần thanh toán"*) và **`Chuyến đã thanh toán (N)`**.
3. **`frontend/src/components/NotificationBell.jsx` — Bổ sung đủ route điều hướng thông báo V6 & giấy tờ:**
   - Thêm vào `ROUTES`:
     - `DUYET_GIAY_TO`, `TU_CHOI_GIAY_TO` → `/driver/profile`
     - `GOI_Y_TANG_GIA`, `TU_HUY_BAI_DANG`, `TU_CHOI_BAI_DANG`, `GO_BAI_VI_PHAM` → `/customer/my-posts`
     - `TANG_GIA_BAI_DANG` → `/driver/feed`
     - `DE_XUAT_DIEU_CHINH_GIA`, `CHAP_NHAN_DIEU_CHINH_GIA`, `TU_CHOI_DIEU_CHINH_GIA` → `/chat`
     - `BAO_GIA_HET_HAN` → `/quotes`
4. **`frontend/src/pages/driver/DriverFeedPage.jsx` — Cập nhật thông báo bản tin rỗng:**
   - Sửa câu thông báo khi `items.length === 0`: *"Hiện chưa có đơn hàng phù hợp với tải trọng xe của bạn."* → *"Hiện chưa có đơn hàng phù hợp với loại xe, tải trọng và các xe đủ giấy tờ đã duyệt của bạn."*

---

## PHẦN 6 (P1): KIỂM THỬ TỰ ĐỘNG & ĐỒNG BỘ 5 FILE ZIP

1. **`backend/src/test/java/com/doan/backend/DanhGiaKhieuNaiTest.java`**
   - Bổ sung kiểm thử `GET /api/khieu-nai` bằng **token Admin** cả trước và sau khi Admin xử lý khiếu nại (`nguoiXL != null`) để chắc chắn không bao giờ dính `LazyInitializationException`, đồng thời xác nhận **Tài xế của chuyến** cũng xem được khiếu nại liên quan trên chuyến mình chạy.
2. **Chạy toàn bộ kiểm thử & build:**
   - Backend: `mvn test` (`>= 48/48 PASS`, `BUILD SUCCESS`).
   - Frontend: `npm.cmd run build` (`VITE_EXIT=0`).
   - Đồng bộ lại 5 file zip chia nhóm (`pack_5_zips.py` — `100% PASS SHA-256`).

---

## TÓM TẮT FILE DỰ KIẾN THAY ĐỔI

| Lớp | File thay đổi |
|---|---|
| **Backend Repository & Service** | `repository/KhieuNaiRepository.java`, `service/KhieuNaiService.java`, các service đọc DTO gắn `@Transactional(readOnly = true)` |
| **Backend Test** | `test/.../DanhGiaKhieuNaiTest.java` |
| **Frontend Pages & Components** | `pages/shared/RatingDisputePage.jsx`, `pages/customer/CustomerMyPostsPage.jsx`, `pages/shared/TripTrackingPage.jsx`, `pages/driver/DriverWalletPage.jsx`, `pages/customer/EscrowPaymentPage.jsx`, `pages/driver/DriverFeedPage.jsx`, `components/NotificationBell.jsx` |
