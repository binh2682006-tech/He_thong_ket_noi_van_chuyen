# KẾ HOẠCH NÂNG CẤP GIAO DIỆN (IMPECCABLE) & SỬA LỖI LOGIC — VERSION 4 (6 PHẦN)

Tài liệu **Version 4** kết hợp kết quả **Impeccable Audit (Operate Mode)** trên toàn bộ `frontend/src` với **6 lỗi logic/validation** vừa rà soát được trên cả `backend/` và `frontend/`.

---

## ĐIỂM IMPECCABLE AUDIT TRƯỚC KHI NÂNG CẤP

| # | Tiêu chí | Điểm | Phát hiện chính trong mã nguồn |
|---|---|---|---|
| 1 | **Accessibility (A11y)** | **2/4** | 8 trang có input chỉ dùng `placeholder` không có `<label>` (`DriverWalletPage` 4/0, `QuoteComparePage` 5/0, `TripTrackingPage` 4/0, `CustomerPostsPage` 12/2); 13 trang thiếu `focus-visible:ring` |
| 2 | **Performance** | **3/4** | Build nhanh nhưng bundle JS đơn `635 kB` (>500 kB), chưa `React.lazy()` theo vai trò |
| 3 | **Theming & Design System** | **1/4** | **Trôi màu & đổi tông chủ đạo:** Hiện `index.css` đang dùng cam `#f26722` còn **14/16 file `.jsx`** (47 vị trí) vẫn dùng `bg-blue-600` / `text-blue-700` → cần đồng bộ 100% sang **tông Xanh lá đậm (`#15803d`)** theo yêu cầu |
| 4 | **Responsive Design** | **2/4** | 3 bảng (`EscrowPaymentPage`, `DriverWalletPage`, `RatingDisputePage`) thiếu `overflow-x-auto` gây tràn ngang mobile |
| 5 | **Implementation Integrity** | **2/4** | Còn 8 chỗ dùng `window.confirm()` thô; lỗi logic ở `EscrowPaymentPage` (`canPay` sai tên trạng thái + thiếu `tongTien`), `ChatPage` (thiếu fallback `maTX === doiTacId`), 4 form tên người cho nhập `"123"` |
| **Tổng** | | **10/20** | **Acceptable — Cần đồng bộ Design System, A11y & vá 6 lỗi logic** |

---

## PHẦN 1 (P0): VÁ 6 LỖI LOGIC & VALIDATION TỒN ĐỌNG (BACKEND + FRONTEND)

### 1.1. Chặn nhập số / ký tự đặc biệt ở 4 trường Tên người (`"123"` → lỗi)
- **Quy tắc chung:** Chỉ gồm chữ cái (hỗ trợ đầy đủ tiếng Việt có dấu) và khoảng trắng giữa các từ, độ dài `2–100` ký tự; normalize nhiều khoảng trắng liên tiếp thành 1 khoảng trắng trước khi validate/lưu.
  - **Java regex:** `^[\\p{L}]+(?:\\s[\\p{L}]+)*$`
  - **JS regex:** `/^[\p{L}]+(?:\s[\p{L}]+)*$/u`
- **File cần sửa:**
  - `backend/.../dto/UpdateProfileRequest.java` (`hoTen`), `RegisterRequest.java` (`hoTen`), `BaiDangRequest.java` (`nguoiNhan`), `RutTienRequest.java` (`tenChuTK`): bổ sung `@Size(min = 2, max = 100)` + `@Pattern(...)`.
  - `frontend/src/utils/validators.js`: thêm `NAME_REGEX`, `normalizeSpaces(v)`, `isValidName(v)`.
  - `frontend/src/pages/ProfilePage.jsx`, `RegisterPage.jsx`, `CustomerPostsPage.jsx`, `DriverWalletPage.jsx`: kiểm tra `isValidName()` trước khi submit và hiển thị lỗi đỏ ngay dưới ô nhập.

### 1.2. Sửa lỗi sai trạng thái & thiếu tổng tiền ở `EscrowPaymentPage`
- **`backend/.../service/ChuyenService.java` (`toDto`):** bổ sung trường `tongTien = giaBao + (phiDichVuThem != null ? phiDichVuThem : 0)` để danh sách chuyến hiển thị đúng tổng tiền thanh toán Escrow.
- **`frontend/src/pages/customer/EscrowPaymentPage.jsx`:**
  - Sửa `canPay(t)` ở dòng 55 thành:
    ```js
    const canPay = (t) => !t.trangThaiEscrow || t.trangThaiEscrow === 'Chưa thanh toán' || t.trangThaiEscrow === 'Thất bại';
    ```
  - Trên thẻ `summary`, nếu chuyến đã ở trạng thái `"Đang giữ trung gian"` / `"Đã giải ngân"` / `"Đã hoàn tiền"` thì hiển thị badge xanh đã thanh toán và **ẩn/khóa 2 nút thanh toán**.

### 1.3. Sửa fallback tìm báo giá trong `ChatPage.jsx` (`L78–81`)
- Khi Khách hàng (`maNhom === 1`) mở chat với tài xế mà không có `maBG`, đổi thứ tự tìm thành:
  ```js
  if (!mine && user?.maNhom === 1) {
    mine = list.find((q) => q.maTX === active.doiTacId) || list.find((q) => q.trangThai === 'Được chọn') || null;
  }
  ```
  để nút **"Chốt tài xế này"** luôn hiển thị đúng cho báo giá đang `Còn hiệu lực` của tài xế đang chat.

### 1.4. Bổ sung validation cho `ForgotPasswordPage.jsx`
- Kiểm tra `maXacThuc` đúng 6 chữ số (`^[0-9]{6}$`), `isStrongPassword(matKhauMoi)` và thêm ô **Xác nhận mật khẩu mới** khớp với `matKhauMoi`.

---

## PHẦN 2 (P1): ĐỒNG BỘ DESIGN SYSTEM (IMPECCABLE OPERATE MODE — TÔNG XANH LÁ ĐẬM `#15803d`)

### Mục tiêu
Chuyển toàn bộ hệ màu thương hiệu sang **tông Xanh lá hơi đậm (Deep Forest / Emerald Green — chuẩn WCAG AA/AAA)**, loại bỏ hoàn toàn tình trạng trộn màu xanh dương (`blue-600`) và cam cũ (`#f26722`), chuẩn hóa bộ component tái sử dụng theo chuẩn **Operate Mode** (rõ ràng, nhất quán, không trang trí thừa).

### Bảng màu thương hiệu chuẩn (Xanh lá đậm)
- `--color-brand: #15803d` (Xanh lá đậm chủ đạo — nút Primary, icon thương hiệu, đường tuyến bản đồ; độ tương phản trên chữ trắng **5.13:1**, đạt WCAG AA)
- `--color-brand-dark: #166534` (Hover/Active & chữ nhấn đậm — độ tương phản **7.14:1**, đạt WCAG AAA)
- `--color-brand-soft: #ecfdf5` (Nền xanh lá rất nhạt cho menu đang chọn, thẻ xe đang chọn, badge nhẹ)
- `--color-brand-border: #bbf7d0` (Viền nhấn nhẹ đi kèm `brand-soft`)
- Nền & chữ trung tính: `--color-surface: #ffffff`, `--color-surface-muted: #f8fafc`, `--color-border: #e2e8f0`, `--color-ink: #0f172a`, `--color-ink-muted: #475569`.
- **Phân biệt màu trên bản đồ (`RoutePickerMap.jsx`, `LiveTrackingMap.jsx`):** Đường lộ trình OSRM `#15803d`, Marker Điểm lấy `#15803d` (xanh lá đậm), Marker Điểm giao `#ea580c` (cam đất tương phản để dễ phân biệt 2 đầu tuyến), Marker Tài xế `#0284c7` (xanh dương).

### Thay đổi chi tiết
1. **`frontend/src/index.css`**
   - Cập nhật `@theme`: đổi `--color-brand: #15803d`, `--color-brand-dark: #166534`, `--color-brand-soft: #ecfdf5`, thêm `--color-brand-border: #bbf7d0` và các token trung tính (`--color-surface`, `--color-surface-muted`, `--color-border`, `--color-ink`, `--color-ink-muted`).
   - Thêm quy tắc focus toàn cục cho bàn phím (`input, select, textarea, button, a` với `:focus-visible`) dùng vòng sáng `outline: 2px solid #15803d; outline-offset: 2px`.
   - Thêm `@media (prefers-reduced-motion: reduce)` giảm thời lượng chuyển động hợp lý.
2. **Tạo bộ component dùng chung trong `frontend/src/components/UI/`:**
   - `Button.jsx`: variants `primary` (`bg-brand hover:bg-brand-dark text-white`), `secondary` (`bg-white border border-slate-300 text-slate-700 hover:bg-slate-50`), `danger` (`bg-red-600 hover:bg-red-700 text-white`), `ghost`; chuẩn `min-h-[38px]`, trạng thái `disabled`/`loading`.
   - `ConfirmModal.jsx`: modal xác nhận đồng nhất (tiêu đề, mô tả, nút Hủy + Xác nhận, hỗ trợ đóng bằng phím `Esc` và click nền mờ) — **thay thế toàn bộ 8 chỗ gọi `window.confirm()`** trên:
     - `AdminModerationPage.jsx`, `AdminOperationsPage.jsx`, `CustomerMyPostsPage.jsx`, `DriverFeedPage.jsx`, `DriverProfilePage.jsx`, `ChatPage.jsx`, `QuoteComparePage.jsx`, `TripTrackingPage.jsx`.
   - `StatusBadge.jsx`: 1 component badge semantic duy nhất dùng chung cho mọi trạng thái (`Chờ duyệt` amber, `Đã duyệt`/`Còn hiệu lực` green/emerald, `Đã chọn tài xế`/`Đang giữ trung gian` sky, `Hoàn thành`/`Đã giải ngân` slate/emerald, `Đã hủy`/`Bị khóa`/`Từ chối` red).
   - `EmptyState.jsx` & `Skeleton.jsx`: trạng thái trống có icon + mô tả hướng dẫn + nút CTA hành động tiếp theo; skeleton mượt khi đang tải dữ liệu.
3. **Quét sạch 47 vị trí trôi màu `blue-600/700` (và mọi mã cam `#f26722` hardcode) về `brand` (`#15803d`):**
   - Đồng bộ trên 14 file: `LoginPage.jsx`, `RegisterPage.jsx`, `ForgotPasswordPage.jsx`, `ProfilePage.jsx`, `EscrowPaymentPage.jsx`, `ChatPage.jsx`, `QuoteComparePage.jsx`, `RatingDisputePage.jsx`, `DriverProfilePage.jsx`, `DriverFeedPage.jsx`, `CustomerMyPostsPage.jsx`, `AdminModerationPage.jsx`, `AdminOperationsPage.jsx`, `NotificationBell.jsx`, cùng `RoutePickerMap.jsx` & `LiveTrackingMap.jsx`.
   - Giữ màu xanh dương (`sky`) **chỉ dùng cho badge trạng thái thông tin (info / đang vận chuyển)**, KHÔNG dùng cho nút hành động chính (Primary CTA luôn là `bg-brand` xanh lá đậm).

---

## PHẦN 3 (P1): NÂNG CẤP ACCESSIBILITY (A11Y) & FORM CRAFT

### Thay đổi chi tiết
1. **Bổ sung `<label>` rõ ràng cho mọi ô nhập liệu (không dùng placeholder thay label):**
   - `DriverWalletPage.jsx`: thêm label cho Ngân hàng, Số tài khoản, Tên chủ TK, Số tiền rút.
   - `QuoteComparePage.jsx`: thêm label cho Chọn xe, Giá báo, Ghi chú, Thời gian lấy dự kiến, Thời gian giao dự kiến.
   - `TripTrackingPage.jsx`: thêm label cho Tình trạng hàng, Mô tả sự cố, Ảnh giao hàng, Lý do hủy chuyến.
   - `CustomerPostsPage.jsx`, `DriverFeedPage.jsx`, `DriverProfilePage.jsx`, `RatingDisputePage.jsx`, `AdminOperationsPage.jsx`: bổ sung đủ `<label>` và đánh dấu `*` đỏ cho trường bắt buộc.
2. **Focus ring & Keyboard UX:**
   - Mọi `input`/`select`/`textarea` có `focus:outline-none focus:ring-2 focus:ring-brand/30 focus:border-brand transition`.
   - Mọi nút icon-only (chuông thông báo, nút `⇅`, nút đóng modal `×`) đều có `aria-label` rõ ràng.

---

## PHẦN 4 (P2): RESPONSIVE MOBILE, BẢNG DỮ LIỆU & NOTIFICATIONBELL THÔNG MINH

### Thay đổi chi tiết
1. **Sửa tràn ngang bảng trên mobile:**
   - Bọc `<div className="overflow-x-auto">` (kèm `min-w-[640px]` trên `<table>`) cho 3 trang: `EscrowPaymentPage.jsx`, `DriverWalletPage.jsx`, `RatingDisputePage.jsx`.
   - Đảm bảo mọi nút bấm trên mobile có chiều cao tối thiểu `36–40px` (loại bỏ nút quá nhỏ `py-1`).
2. **Nâng cấp `frontend/src/components/NotificationBell.jsx`:**
   - Khi click vào 1 thông báo: đánh dấu đã đọc, đóng dropdown và **tự điều hướng** theo `loaiSuKien`:
     - `DUYET_BAI_DANG`, `BAO_GIA_MOI` → `/customer/my-posts` (hoặc `/quotes`)
     - `CHON_TAI_XE`, `CAP_NHAT_CHUYEN`, `HOAN_THANH_CHUYEN`, `HUY_CHUYEN` → `/trips`
     - `THANH_TOAN`, `GIAI_NGAN`, `RUT_TIEN` → `/driver/wallet` (Tài xế) hoặc `/customer/escrow` (Khách)
     - `KHIEU_NAI`, `XU_LY_KHIEU_NAI` → `/disputes`
   - Thêm `useRef` + listener `mousedown` & `Escape` để tự đóng dropdown khi click ra ngoài.

---

## PHẦN 5 (P2): TỐI ƯU PERFORMANCE BUNDLE FRONTEND (CODE SPLITTING)

### Thay đổi chi tiết
- **`frontend/src/App.jsx`:**
  - Chuyển các trang nặng theo vai trò (`CustomerPostsPage`, `CustomerMyPostsPage`, `EscrowPaymentPage`, `DriverFeedPage`, `DriverProfilePage`, `DriverWalletPage`, `AdminOperationsPage`, `AdminModerationPage`, `TripTrackingPage`, `ChatPage`, `QuoteComparePage`, `RatingDisputePage`) sang `React.lazy(() => import(...))` bọc trong `<Suspense fallback={<PageSkeleton />}>`.
- **`frontend/vite.config.js`:**
  - Cấu hình `manualChunks` tách riêng `leaflet` + `react-leaflet` và `lucide-react` khỏi bundle chính để xóa cảnh báo `chunk > 500 kB` và tăng tốc độ mở trang Login/Dashboard.

---

## PHẦN 6 (P3): KIỂM THỬ HỒI QUY & NGHIỆM THU VERSION 4

### Checklist kiểm thử
1. **Backend (`mvn test`):**
   - Thêm test xác nhận `UpdateProfileRequest`, `RegisterRequest`, `BaiDangRequest`, `RutTienRequest` từ chối tên `"123"`, `"@@@"`, `"a"` và chấp nhận `"Nguyễn Văn An"`.
   - Test `ChuyenService.toDto()` trả đúng `tongTien = giaBao + phiDichVuThem`.
2. **Frontend (`npm.cmd run build`):**
   - Biên dịch sạch 0 lỗi, không còn cảnh báo chunk > 500 kB.
   - Kiểm tra nhanh 0 chỗ `window.confirm(`, 0 nút Primary CTA còn `bg-blue-600` hoặc cam `#f26722` cũ (toàn bộ đồng nhất tông xanh lá đậm `#15803d`).
3. **Kiểm thử thủ công trên trình duyệt (Desktop + Mobile 390px):**
   - Thử đổi tên thành `"123"` ở Trang cá nhân → bị chặn ngay với lỗi rõ ràng.
   - Mở `EscrowPaymentPage` → chuyến đã thanh toán không còn hiện nút "Thanh toán", hiện đúng tổng tiền.
   - Mở `ChatPage` từ hội thoại không có `maBG` → vẫn hiện thẻ báo giá & nút Chốt tài xế.
   - Bấm thông báo ở `NotificationBell` → tự nhảy đúng trang, click ngoài tự đóng.
