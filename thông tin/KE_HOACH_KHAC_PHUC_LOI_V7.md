# KẾ HOẠCH NÂNG CẤP GIAO DIỆN & LUỒNG BÁO GIÁ — VERSION 7 (PHƯƠNG ÁN A)

Tài liệu **Version 7** giải quyết dứt điểm tình trạng trùng lặp menu và khó phân biệt đơn hàng khi xem báo giá theo **Phương án A**:
- **Khách hàng (`maNhom === 1`):** Gộp gọn về đúng **1 nơi duy nhất** là **Đơn đăng của tôi** (`/customer/my-posts`). Khi bấm **`Xem báo giá (N)`**, toàn bộ danh sách báo giá, sắp xếp giá/sao, lọc sao, chat 1-1 và chốt tài xế sẽ **xổ xuống dạng lưới ô thẻ ngay bên dưới bài đăng đó**.
- **Tài xế (`maNhom === 2`):** Giữ nguyên mục **`Báo giá đơn hàng`** (`/quotes`) làm trang *"Báo giá đã gửi của tôi"*, đồng thời làm rõ từng báo giá thuộc đơn nào (`#Mã đơn`, tuyến đường, giá mong muốn gốc vs giá báo của tôi).

---

## PHẦN 1 (P0): DỌN MENU TRÙNG LẶP CHO KHÁCH HÀNG

### Thay đổi chi tiết
1. **`frontend/src/components/Layout/AppShell.jsx`**
   - Khi tạo danh sách `menus` hiển thị trên **Sidebar** và **Mobile Bottom Bar**:
     - Nếu `user?.maNhom === 1` (Khách hàng), **ẩn mục `item.url === '/quotes'`** (chỉ giữ **`Đặt giao hàng mới`** `/customer/posts` và **`Đơn đăng của tôi`** `/customer/my-posts`).
   - *(Không xóa `PhanQuyen` ở Backend để không làm gãy link thông báo cũ `/quotes?maBD=...` hoặc quyền API của Khách hàng; Tài xế `maNhom === 2` vẫn thấy menu `/quotes` bình thường).*
2. **Tuỳ chọn bổ sung ở `frontend/src/pages/shared/QuoteComparePage.jsx`:**
   - Khi **Khách hàng** (`user?.maNhom === 1`) truy cập `/quotes` **không kèm `?maBD=`**, tự động chuyển về **`/customer/my-posts`** (bỏ hẳn logic cũ tự động nhảy vào `rows[0]` gây nhầm lẫn!).
   - Khi **Khách hàng** truy cập `/quotes?maBD={id}` (ví dụ từ thông báo cũ), hiển thị nút **`← Quay lại Đơn đăng của tôi`** nổi bật ở đầu trang.

---

## PHẦN 2 (P0): THIẾT KẾ LẠI Ô XEM BÁO GIÁ DẠNG LƯỚI NGAY BÊN DƯỚI BÀI ĐĂNG (`CustomerMyPostsPage.jsx`)

File: **`frontend/src/pages/customer/CustomerMyPostsPage.jsx`**

### 2.1. Trạng thái & dữ liệu riêng theo từng bài đăng
Thay vì mở sang trang khác, quản lý state lọc & sắp xếp **độc lập cho từng đơn `maBD`**:
```js
const [quoteSortByPost, setQuoteSortByPost] = useState({});   // { [maBD]: 'price-asc' | 'rating-desc' | 'price-desc' | 'date-asc' }
const [quoteMinStarByPost, setQuoteMinStarByPost] = useState({}); // { [maBD]: 0 | 4.5 | 4 | 3 }
const [quoteViewByPost, setQuoteViewByPost] = useState({});   // { [maBD]: 'active' | 'all' }
```

### 2.2. Nút mở rộng & badge trạng thái trên thẻ bài đăng
- Khi bài đăng đang ở trạng thái `"Đã duyệt"` và có `soBaoGia > 0`:
  - Hiển thị badge nổi bật **`Chờ bạn chọn tài xế`** (hoặc `{soBaoGia} báo giá đang chờ`).
  - Nút **`Xem báo giá ({soBaoGia})`** đổi màu nổi hơn (xanh thương hiệu `bg-brand text-white`) để khách biết cần bấm vào xem; khi đang mở thì đổi thành **`Thu gọn báo giá ▲`**.
- **Nút làm mới (`↻`)** nhỏ ở góc trên ô báo giá để khách cập nhật báo giá mới mà không cần F5 cả trang.

### 2.3. Thiết kế bên trong ô báo giá xổ xuống (dưới phần bài đăng)
Khi `isOpen === true`, render khung nền nhạt bo đáy (`border-t border-slate-200 bg-slate-50/80 p-4 rounded-b-2xl space-y-3`):

1. **Thanh tiêu đề ngữ cảnh đơn hàng:**
   - *"So sánh báo giá cho đơn **#{p.maBD} — {p.tieuDe}** • Giá mong muốn: **{formatVND(p.giaMongMuon)}**"*
   - Bên phải: nút chuyển **`Đang hiệu lực`** / **`Tất cả (kể cả đã hết hạn/rút)`** (mặc định chỉ hiện `Còn hiệu lực` & `Được chọn` cho gọn).
2. **Thanh Sắp xếp & Lọc sao (gắn ngay trong ô của đơn đó):**
   - **Sắp xếp:** `Giá thấp nhất` | `★ Sao cao nhất` | `Giá cao nhất` | `Lấy sớm nhất`.
   - **Lọc sao:** `Tất cả` | `≥ 4.5★` | `≥ 4★` | `≥ 3★` + bộ đếm `(X/Y)`.
3. **Danh sách báo giá dạng lưới ô thẻ (`grid grid-cols-1 md:grid-cols-2 gap-3`):**
   - Tự động tính 2 mốc nổi bật trong danh sách `Còn hiệu lực` của đơn đó:
     - `minPrice`: báo giá rẻ nhất → gắn badge xanh lá **`Rẻ nhất`**.
     - `maxRating`: tài xế có điểm sao cao nhất (khi `soLuotDanhGia > 0`) → gắn badge vàng **`Sao cao nhất`**.
   - **Nội dung mỗi ô báo giá:**
     - **Hàng đầu:** Tên tài xế + badge sao **`★ X.X (N đánh giá)`** + các badge nổi bật (`Rẻ nhất`, `Sao cao nhất`) + trạng thái (`Còn hiệu lực` / `Được chọn`).
     - **Góc phải:** Giá báo chữ lớn in đậm + **chênh lệch nhỏ so với giá mong muốn** (ví dụ: *`-15.000 đ`* màu xanh lá hoặc *`+20.000 đ`* màu cam).
     - **Thông tin xe & thời gian:** SĐT • Biển số (Loại xe) • Lấy dự kiến • Giao dự kiến • Hiệu lực đến.
     - **Ghi chú tài xế** (nếu có, hiển thị in nghiêng trong khung nhạt).
     - **Hàng nút thao tác:**
       - **`Chat 1-1`** (mở đúng `/chat?maBD={p.maBD}&maBG={q.maBG}&doiTacId={q.maTX}`).
       - **`Chốt ngay`** (nếu `canChoose && q.trangThai === 'Còn hiệu lực'`), hoặc badge **`Tài xế đang bận chuyến khác`** nếu `q.taiXeDangBan === true`.
4. **Bỏ link thừa** *"Mở trang so sánh báo giá"* ở cuối khung (mọi thao tác so sánh & lọc đã nằm trọn ngay dưới bài đăng).

---

## PHẦN 3 (P1): LÀM RÕ TRANG `/quotes` CHO TÀI XẾ ("BÁO GIÁ ĐÃ GỬI CỦA TÔI")

File: **`frontend/src/pages/shared/QuoteComparePage.jsx`**

1. Khi `user?.maNhom === 2` (Tài xế) và đang ở `/quotes` (chưa chọn `maBD`):
   - Đổi tiêu đề trang thành **`Báo giá đã gửi của tôi`** (phân biệt rõ với *Bản tin đơn hàng*).
   - Trên mỗi thẻ đơn đã báo giá, bổ sung rõ:
     - **Tiêu đề & mã đơn:** `#{p.maBD} — {p.tieuDe}` + tuyến `{p.diemLay} → {p.diemGiao}`.
     - **So sánh nhanh giá:** `Giá mong muốn: ...` | `Bạn đã báo: ...` (in đậm màu xanh).
     - **Badge trạng thái kép:** Trạng thái đơn (`Đã duyệt` / `Đã chọn tài xế`...) + Trạng thái báo giá của tôi (`Còn hiệu lực` / `Được chọn` / `Rút lại` / `Hết hạn`).
   - Giữ nguyên 2 tab **`Đang xử lý`** / **`Lịch sử đã xong / đã hủy`**.
2. Cập nhật nhãn menu trong **`DataSeeder.java`** (tuỳ chọn nhỏ):
   - Có thể đổi tên hiển thị chức năng `/quotes` ở Sidebar (vốn chỉ còn Tài xế thấy sau Phần 1) thành **`Báo giá đã gửi`** cho trực quan hơn *(kiểm tra không ảnh hưởng test nào)*.

---

## PHẦN 4 (P1): KIỂM CHỨNG & ĐỒNG BỘ

1. **Build Frontend:** `npm.cmd run build` → `VITE_EXIT=0`, không lỗi syntax/import.
2. **Kiểm tra thủ công 2 luồng:**
   - **Khách hàng (`khach@demo.com` / `Demo1234`):**
     - Sidebar chỉ còn `Đặt giao hàng mới` và `Đơn đăng của tôi` (hết mục `Báo giá đơn hàng` trùng lặp).
     - Bấm **`Xem báo giá (5)`** ở đơn thiết bị văn phòng → ô báo giá dạng lưới 2 cột xổ xuống ngay bên dưới bài đăng, có đủ badge `Rẻ nhất` / `Sao cao nhất`, thanh sắp xếp `★ Sao cao nhất` / `Giá thấp nhất`, bộ lọc `≥ 4.5★`, `≥ 4★`, `≥ 3★`, nút `Chat 1-1` và `Chốt ngay`.
     - Truy cập thẳng `/quotes` (không có `maBD`) → tự động quay về `/customer/my-posts`.
   - **Tài xế (`taixe4@demo.com` / `Demo1234`):**
     - Sidebar vẫn có mục `/quotes` → mở thấy rõ từng thẻ ghi mã đơn, tuyến đường, giá mong muốn của khách và giá báo của mình.
3. **Đồng bộ 5 file zip chia nhóm** bằng `pack_5_zips.py` (`100% PASS SHA-256`).

---

## TÓM TẮT FILE DỰ KIẾN THAY ĐỔI

| File | Nội dung thay đổi |
|---|---|
| `frontend/src/components/Layout/AppShell.jsx` | Ẩn mục `/quotes` khỏi Sidebar & Mobile tab bar đối với Khách hàng (`maNhom === 1`) |
| `frontend/src/pages/customer/CustomerMyPostsPage.jsx` | Nâng cấp khung báo giá xổ xuống dạng lưới ô thẻ 2 cột kèm Sắp xếp, Lọc sao, badge `Rẻ nhất` / `Sao cao nhất`, chênh lệch giá & nút làm mới |
| `frontend/src/pages/shared/QuoteComparePage.jsx` | Chuyển Khách hàng truy cập `/quotes` không `maBD` về `/customer/my-posts`; làm rõ tên đơn, giá mong muốn vs giá đã báo cho Tài xế |
