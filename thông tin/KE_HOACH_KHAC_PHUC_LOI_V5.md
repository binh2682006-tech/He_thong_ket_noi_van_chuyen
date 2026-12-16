# KẾ HOẠCH NÂNG CẤP NGHIỆP VỤ & THÔNG BÁO CHAT — VERSION 5 (4 PHẦN)

Tài liệu **Version 5** bổ sung 2 yêu cầu nghiệp vụ & UX quan trọng, sẵn sàng để coding agent triển khai tuần tự và kiểm thử tự động:
1. **Chặn cứng 1 tài xế chỉ thực hiện tối đa 1 chuyến hàng tại 1 thời điểm** (chặn triệt để cả Backend + UI, chống xung đột khi nhiều khách cùng chốt 1 tài xế).
2. **Hiển thị chấm đỏ / badge số tin nhắn chưa đọc** ngay trên mục menu **"Tin nhắn thương lượng"** ở Sidebar (và mobile bar) + từng hội thoại trong `ChatPage`, tự động xóa tức thì khi mở đọc.

---

## PHẦN 1 (P0): BACKEND — CHẶN CỨNG 1 TÀI XẾ / 1 CHUYẾN HÀNG TẠI 1 THỜI ĐIỂM

### Quy tắc nghiệp vụ chốt
- Một chuyến hàng của tài xế `maTX` được tính là **đang hoạt động (active)** khi:
  - `trangThaiChuyen.thuTu IN (1, 2, 3)` (`1: Đã chọn tài xế`, `2: Đang đến lấy hàng`, `3: Đang vận chuyển`).
  - **Và chưa bị hủy** (`NOT EXISTS` trong bảng `HUYCHUYEN`).
- *(Khi tài xế đã giao hàng xong sang bước `4: Đã giao` hoặc `5: Hoàn thành`, hoặc chuyến đã bị hủy → tài xế được giải phóng để nhận chuyến mới, tránh bị kẹt chờ khách bấm xác nhận 24h).*

### Thay đổi chi tiết
1. **`backend/src/main/java/com/doan/backend/repository/ChuyenRepository.java`**
   - Bổ sung 3 query:
     ```java
     @Query("select count(c) > 0 from Chuyen c " +
            "where c.baoGia.taiXe.maTX = :maTX " +
            "and c.trangThaiChuyen.thuTu in (1, 2, 3) " +
            "and not exists (select 1 from HuyChuyen h where h.maChuyen = c.maChuyen)")
     boolean hasActiveTrip(@Param("maTX") Integer maTX);

     @Query("select c from Chuyen c " +
            "where c.baoGia.taiXe.maTX = :maTX " +
            "and c.trangThaiChuyen.thuTu in (1, 2, 3) " +
            "and not exists (select 1 from HuyChuyen h where h.maChuyen = c.maChuyen) " +
            "order by c.maChuyen desc")
     List<Chuyen> findActiveTripsByDriver(@Param("maTX") Integer maTX);

     @Query("select count(c) > 0 from Chuyen c " +
            "where c.baoGia.taiXe.maTX = :maTX " +
            "and c.maChuyen <> :excludeMaChuyen " +
            "and c.trangThaiChuyen.thuTu in (1, 2, 3) " +
            "and not exists (select 1 from HuyChuyen h where h.maChuyen = c.maChuyen)")
     boolean hasOtherActiveTrip(@Param("maTX") Integer maTX, @Param("excludeMaChuyen") Integer excludeMaChuyen);
     ```
2. **`backend/src/main/java/com/doan/backend/service/BaoGiaService.java`**
   - **Trong `guiBaoGia()` (và `nhanDonNhanh()`):**
     - Kiểm tra `if (chuyenRepo.hasActiveTrip(tx.getMaTX()))` → ném `RuntimeException("Bạn đang thực hiện một chuyến hàng chưa giao xong, không thể gửi báo giá hoặc nhận thêm đơn mới!")`.
   - **Trong `chonTaiXe()` (chống race condition khi 2 khách cùng chốt 1 tài xế):**
     - Kiểm tra `Integer maTX = selected.getTaiXe().getMaTX();`
     - Nếu `chuyenRepo.hasActiveTrip(maTX)` → ném `RuntimeException("Tài xế này hiện đang thực hiện một chuyến hàng khác, vui lòng chọn tài xế khác!")`.
     - Sau khi tạo chuyến thành công cho `selected`: tìm các báo giá khác của **chính tài xế `maTX`** đang ở trạng thái `"Còn hiệu lực"` trên các bài đăng khác và chuyển sang `"Hết hạn"` (ghi chú lý do tài xế đã nhận chuyến khác) để không có khách nào khác chọn trùng.
   - **Trong `getBaoGiaTheoBaiDang()`:**
     - Trả thêm trường `taiXeDangBan: chuyenRepo.hasActiveTrip(bg.getTaiXe().getMaTX())` vào DTO mỗi báo giá để Frontend biết và khóa nút *Chốt ngay*.
3. **`backend/src/main/java/com/doan/backend/service/ChuyenService.java`**
   - Trong `capNhatTrangThai()`: phòng vệ lớp cuối — nếu `chuyenRepo.hasOtherActiveTrip(maTX, maChuyen)` → ném `RuntimeException("Bạn đang có chuyến hàng khác chưa giao xong!")`.
   - Thêm endpoint **`GET /api/chuyen/dang-chay`** trong `ChuyenController.java` (cho Tài xế): trả `{ dangBan: boolean, maChuyen: Integer|null, tieuDe: String|null, trangThai: String|null }`.
4. **Kiểm tra lại `DataSeeder.java`:**
   - Đảm bảo mỗi tài xế demo (`taixe1`, `taixe2`) có **tối đa 1 chuyến** đang ở bước `1–3` (các chuyến mẫu khác để bước `4` hoặc `5`) để không xung đột với quy tắc mới.

---

## PHẦN 2 (P0): FRONTEND — HIỂN THỊ TRẠNG THÁI BẬN & KHÓA NHẬN/CHỐT ĐƠN TRÙNG

### Thay đổi chi tiết
1. **`frontend/src/api/chuyenApi.js`**
   - Thêm `getActiveTrip: () => axiosClient.get('/chuyen/dang-chay')`.
2. **`frontend/src/pages/driver/DriverFeedPage.jsx`**
   - Khi mở trang, gọi thêm `chuyenApi.getActiveTrip()`.
   - Nếu `activeTrip?.dangBan === true`:
     - Hiện banner cảnh báo rõ ràng đầu trang: *"Bạn đang thực hiện Chuyến #{activeTrip.maChuyen} ({activeTrip.trangThai}). Hoàn tất giao hàng (bước 4) trước khi gửi báo giá hoặc nhận đơn mới."* kèm nút **"Đi tới chuyến đang chạy →"** (`/trips?maChuyen=${activeTrip.maChuyen}`).
     - Vô hiệu hóa (`disabled`) các nút **Gửi báo giá** và **Nhận ngay** trên mọi thẻ đơn hàng.
3. **`frontend/src/pages/shared/QuoteComparePage.jsx`, `CustomerMyPostsPage.jsx`, `ChatPage.jsx`**
   - Khi hiển thị thẻ báo giá cho Khách hàng: nếu `q.taiXeDangBan === true` (và `q.trangThai === 'Còn hiệu lực'`), hiển thị badge xám/vàng **"Tài xế đang bận chuyến khác"** và vô hiệu hóa nút **Chốt ngay / Chọn tài xế**.

---

## PHẦN 3 (P0): BACKEND & FRONTEND — CHẤM ĐỎ THÔNG BÁO TIN NHẮN CHƯA ĐỌC

### Nguyên nhân hiện tại
- Bảng `TINNHAN` (`TinNhan.java`) chưa có cột `DaDoc`, chưa có API đếm số tin chưa đọc, và `AppShell.jsx` chưa render badge đỏ trên mục menu `/chat` ("Tin nhắn thương lượng").

### Thay đổi Backend
1. **`backend/src/main/java/com/doan/backend/entity/TinNhan.java`**
   - Thêm trường:
     ```java
     @Builder.Default
     @Column(name = "DaDoc", nullable = false, columnDefinition = "BIT(1) DEFAULT 0")
     private Boolean daDoc = false;
     ```
2. **`backend/src/main/java/com/doan/backend/repository/TinNhanRepository.java`**
   - Bổ sung:
     ```java
     long countByNguoiNhan_MaTKAndDaDocFalse(Integer maNguoiNhan);

     @Query("select count(t) from TinNhan t " +
            "where t.baiDang.maBD = :maBD " +
            "and ((:maBG is null and t.baoGia is null) or t.baoGia.maBG = :maBG) " +
            "and t.nguoiGui.maTK = :doiTacId and t.nguoiNhan.maTK = :me " +
            "and t.daDoc = false")
     long countUnreadInConversation(@Param("maBD") Integer maBD,
                                    @Param("maBG") Integer maBG,
                                    @Param("doiTacId") Integer doiTacId,
                                    @Param("me") Integer me);

     @Modifying
     @Query("update TinNhan t set t.daDoc = true " +
            "where t.baiDang.maBD = :maBD " +
            "and (:maBG is null or t.baoGia.maBG = :maBG) " +
            "and t.nguoiGui.maTK = :doiTacId and t.nguoiNhan.maTK = :me " +
            "and t.daDoc = false")
     int markConversationAsRead(@Param("maBD") Integer maBD,
                                @Param("maBG") Integer maBG,
                                @Param("doiTacId") Integer doiTacId,
                                @Param("me") Integer me);
     ```
3. **`backend/src/main/java/com/doan/backend/service/TinNhanService.java` & `controller/TinNhanController.java`**
   - Thêm endpoint **`GET /api/tin-nhan/chua-doc`** → trả `Map.of("unreadCount", tinNhanRepo.countByNguoiNhan_MaTKAndDaDocFalse(user.getMaTK()))`.
   - Trong **`getMessages(...)`** (gắn `@Transactional`): ngay khi user tải tin nhắn của hội thoại, gọi `tinNhanRepo.markConversationAsRead(maBD, maBG, doiTacId, currentUser.getMaTK())` để đánh dấu đã đọc toàn bộ tin nhắn đối tác gửi đến mình.
   - Trong **`getConversations(...)`**: trả thêm trường `soChuaDoc` cho từng hội thoại (dùng `countUnreadInConversation`).
   - Trong **`sendMessage(...)`**: lưu rõ `.daDoc(false)`.
   - Trong **`toDto(...)`**: trả thêm `daDoc: Boolean.TRUE.equals(tn.getDaDoc())`.
   - Trong **`DataSeeder.java`**: khi seed tin nhắn mẫu, để tin nhắn cuối cùng gửi tới `khach1` có `daDoc = false` (các tin cũ `daDoc = true`) để mở app lên thấy chấm đỏ hoạt động ngay.

### Thay đổi Frontend
1. **`frontend/src/api/tinNhanApi.js`**
   - Thêm `getUnreadCount: () => axiosClient.get('/tin-nhan/chua-doc')`.
2. **`frontend/src/components/Layout/AppShell.jsx`**
   - Thêm state `unreadChat` (mặc định `0`).
   - Trong `useEffect`: gọi `tinNhanApi.getUnreadCount()` ngay khi đăng nhập + polling mỗi **5 giây** + lắng nghe sự kiện `window.addEventListener('chat-unread-changed', fetchUnreadChat)` để cập nhật tức thì khi người dùng vừa đọc tin.
   - Khi render danh sách menu Sidebar (`item.url === '/chat'`):
     - Nếu `unreadChat > 0`, hiển thị badge đỏ bên phải tên mục **"Tin nhắn thương lượng"**:
       ```jsx
       <span className="ml-auto inline-flex items-center justify-center min-w-[20px] h-5 px-1.5 rounded-full bg-red-600 text-white text-[10px] font-bold">
         {unreadChat > 99 ? '99+' : unreadChat}
       </span>
       ```
     - Trên thanh điều hướng Mobile (nếu có icon `/chat`): hiển thị chấm đỏ tròn nhỏ `w-2.5 h-2.5 rounded-full bg-red-600` ở góc trên bên phải icon.
3. **`frontend/src/pages/shared/ChatPage.jsx`**
   - Trên mỗi dòng hội thoại ở cột trái: nếu `c.soChuaDoc > 0`, hiển thị chấm/badge số đỏ `{c.soChuaDoc}` và in đậm nội dung tin nhắn cuối.
   - Sau khi `tinNhanApi.getMessages(active)` chạy thành công: cập nhật `soChuaDoc = 0` cho hội thoại đang mở trong state `conversations` **và bắn `window.dispatchEvent(new Event('chat-unread-changed'))`** để chấm đỏ trên menu *"Tin nhắn thương lượng"* biến mất ngay lập tức!
4. **`frontend/src/components/NotificationBell.jsx`**
   - Đảm bảo khi click vào thông báo loại `TIN_NHAN_MOI` sẽ điều hướng sang `/chat`.

---

## PHẦN 4 (P1): KIỂM THỬ HỒI QUY & NGHIỆM THU VERSION 5

### Checklist kiểm thử
1. **Backend (`mvn test`):**
   - Test `BaoGiaService`: tài xế đang có 1 chuyến bước 1/2/3 (chưa hủy) → gọi `guiBaoGia()` và `nhanDonNhanh()` bị chặn; khách khác gọi `chonTaiXe()` với tài xế đang bận bị chặn; sau khi chuyến chuyển sang bước `4 (Đã giao)` hoặc bị hủy → tài xế báo giá/nhận chuyến mới thành công.
   - Test `TinNhanService`: gửi tin nhắn mới → `getUnreadCount()` của người nhận tăng lên `1` (`getConversations()` có `soChuaDoc = 1`); người nhận gọi `getMessages()` → `getUnreadCount()` giảm ngay về `0`.
2. **Frontend (`npm.cmd run build`):** Biên dịch sạch 0 lỗi.
3. **Kiểm thử trực tiếp trên trình duyệt:**
   - Đăng nhập **Tài xế 1** (đang có chuyến bước 3) → mở **Bản tin đơn hàng** thấy banner cảnh báo đang bận + các nút Gửi báo giá/Nhận ngay bị khóa.
   - Đăng nhập **Tài xế 1** nhắn 1 tin cho **Khách 1** → sang tab **Khách 1** thấy **chấm/badge đỏ** hiện ngay trên mục **"Tin nhắn thương lượng"** ở Sidebar → bấm vào đọc hội thoại → chấm đỏ biến mất ngay lập tức.
