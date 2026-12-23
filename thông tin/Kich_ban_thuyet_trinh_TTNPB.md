# Kịch bản Thuyết trình Hệ thống TTNPB (Theo 6 Cụm Sơ đồ Lớn)

- **File PowerPoint đi kèm:** [Thuyet_trinh_He_thong_TTNPB.pptx](./Thuyet_trinh_He_thong_TTNPB.pptx) (20 slide, tỷ lệ 16:9, chuẩn tối đa 3 màu Trắng – Navy – Xanh Dương, đã gắn đủ 16 ảnh PNG HD tối ưu sắc nét từ [TTNPB_CNPM_CKdocx.docx](./TTNPB_CNPM_CKdocx.docx) và nạp sẵn nội dung dưới đây vào **Speaker Notes** của từng slide).
- **Thời lượng mục tiêu:** **10–12 phút** (~11 phút 45 giây).
- **Trục xuyên suốt:** **Nhóm 2 – Đăng bài, báo giá và chọn tài xế (8 UC)** & **UC15 – Chọn báo giá và tạo chuyến**.
- **Gợi ý chia lượt (tùy chọn):** Kịch bản viết thống nhất không khóa tên, có 6 điểm ngắt chặng tự nhiên:
  - *Chặng A (Slide 1–4):* Mở đầu + Cụm 1 Nghiệp vụ (~2p25s)
  - *Chặng B (Slide 5–7):* Cụm 2 Use Case (~2p05s)
  - *Chặng C (Slide 8–10):* Cụm 3 Phân tích BCE / Sequence / Class (~1p50s)
  - *Chặng D (Slide 11–12):* Cụm 4 Dữ liệu ERD & 36 bảng (~1p20s)
  - *Chặng E (Slide 13–16):* Cụm 5 Kiến trúc & Lớp chi tiết (~2p20s)
  - *Chặng F (Slide 17–20):* Cụm 6 Giao diện & Tổng kết (~1p55s)

---

## MỞ ĐẦU (Slide 1–2)

### Slide 1 — Trang bìa (~30s)
- Chào Thầy và các bạn, đại diện nhóm **TTNPB** (5 thành viên) trình bày đề tài **Hệ thống Sàn giao dịch Vận tải và Giao hàng Đa phương tiện**.
- Thay vì đọc lại báo cáo theo mục lục Chương 1–7, bài trình bày đi thẳng vào **cách xây dựng 6 cụm sơ đồ lớn** để mô tả trọn vẹn hệ thống.
- Nhóm chọn **Nhóm 2 (Đăng bài, báo giá & chọn tài xế – 8 UC)** và **UC15 (Chọn báo giá và tạo chuyến)** làm trục xuyên suốt từ yêu cầu xuống tới CSDL và giao diện.
- **→ Chuyển slide:** Trước hết, hệ thống này giải quyết bài toán thực tế gì và gồm những vai trò nào?

### Slide 2 — Bài toán thực tế & Mô hình Hệ thống TTNPB (~40s)
- Xuất phát từ thực tế tìm xe và điều phối giao hàng qua Zalo, Excel dễ rời rạc khi quy mô tăng: thiếu minh bạch báo giá, khó theo dõi tiến độ và khó đối soát.
- TTNPB giải quyết bằng mô hình **sàn giao dịch 2 chiều đa phương tiện** (xe máy có giao nhanh & xe tải), xoay quanh 3 vai trò: **Khách hàng – Tài xế – Admin**.
- Điểm nổi bật: kết hợp cả **báo giá cạnh tranh (Bid)** lẫn **Nhận đơn nhanh**, thanh toán giữ tiền **Escrow mô phỏng** trước khi giải ngân ví tài xế.
- Quy mô hệ thống gói gọn trong 4 con số: **36 UC – 36 bảng CSDL – 82 REST API – 14 mã màn hình**.
- **→ Chuyển slide:** Để hiện thực hóa mô hình này, cụm sơ đồ đầu tiên nhóm xây dựng là luồng nghiệp vụ tổng quát và phân cấp chức năng.

---

## CỤM 1: NGHIỆP VỤ TỔNG QUÁT (Slide 3–4)

### Slide 3 — Biểu đồ Hoạt động Nghiệp vụ Tổng quát | `Hình 1.2` (tr.17) (~45s)
- Sơ đồ trả lời câu hỏi: toàn bộ vòng đời một đơn hàng vận chuyển chạy như thế nào?
- Cách xây dựng: tách làm **2 làn chuẩn bị song song** (Khách tạo bài chờ duyệt – Tài xế nộp hồ sơ xe chờ duyệt) rồi **hội tụ** tại điểm khớp lệnh báo giá.
- Sau khi khách chọn đúng 1 báo giá tạo chuyến, luồng mới mở khóa thanh toán Escrow mô phỏng → giao hàng 5 mốc (kèm GPS & ảnh bàn giao) → xác nhận nhận hàng → trừ hoa hồng và giải ngân ví tài xế.
- **→ Chuyển slide:** Từ luồng nghiệp vụ ngang này, nhóm gom các hoạt động theo cây phân cấp chức năng (BFD).

### Slide 4 — Biểu đồ Phân cấp Chức năng (BFD) | `Hình 1.3` (tr.17) (~40s)
- BFD nhìn cấu trúc tĩnh toàn hệ thống theo dạng cây **2 tầng**: **5 phân hệ lớn** phân rã xuống **38 chức năng con**.
- Giải thích vì sao 38 chức năng (so với 36 YC/UC): tách chi tiết `YC01` thành *Đăng ký + Xác thực OTP*, tách `YC02` thành *Đăng nhập + Khôi phục mật khẩu*, và bổ sung `5.7` (*Thay đổi tham số quy định – YC36*).
- Mọi nút lá trên BFD đều đánh mã (`1.1` → `5.7`) để truy vết thẳng sang danh mục Use Case.
- **→ Chuyển slide:** Sang Cụm 2, từ 5 phân hệ BFD này nhóm chuyển hóa sang mô hình Use Case tổng quan, phân rã và đặc tả chi tiết.

---

## CỤM 2: CHUỖI USE CASE — TỔNG QUAN → PHÂN RÃ → ĐẶC TẢ (Slide 5–7)

### Slide 5 — Biểu đồ Use Case Tổng quan | `Hình 2.1` (tr.27) (~45s)
- Bức tranh mức 1 gom toàn bộ **36 Use Case** vào **5 nhóm chức năng**:
  - Nhóm 1 (Tài khoản & hồ sơ): **6 UC** (`UC01–UC06`)
  - Nhóm 2 (Đăng bài, báo giá & chọn tài xế): **8 UC** (`UC07, 08, 10–15`) ★
  - Nhóm 3 (Thực hiện & theo dõi chuyến): **7 UC** (`UC16–UC22`)
  - Nhóm 4 (Thanh toán & ví): **8 UC** (`UC23–UC30`)
  - Nhóm 5 (Đánh giá, khiếu nại & quản trị): **7 UC** (`UC09, 31–36`)
- Điểm chuẩn xác về **4 tác nhân**: chỉ vẽ các tác nhân ngoài biên hệ thống (**Khách hàng, Tài xế, Admin** và **Dịch vụ bản đồ OSM/Nominatim/OSRM** nét đứt); các phần mô phỏng nội bộ (Escrow mô phỏng, thông báo trong app) không vẽ sai thành tác nhân ngoài.
- **→ Chuyển slide:** Từ 1 hình elip tổng quan là Nhóm 2, slide tiếp theo phân rã sâu xem bên trong gồm bao nhiêu UC con.

### Slide 6 — Phân rã Nhóm 2: Đăng bài, Báo giá & Chọn tài xế | `Hình 2.3` (tr.29) (~45s)
- Phân rã 1 nhóm lớn thành đúng **8 UC con** (`UC07, UC08, UC10, UC11, UC12, UC13, UC14, UC15`):
  - **Khách hàng (5 UC):** Đăng bài (`UC07`), Sửa/hủy (`UC08`), So sánh (`UC13`), Chat (`UC14`), Chọn báo giá & tạo chuyến (`UC15`).
  - **Tài xế (4 UC):** Duyệt bản tin (`UC10`), Lọc đơn (`UC11`), Báo giá / Nhận nhanh (`UC12`), Chat (`UC14`).
- Điểm tinh tế nghiệp vụ: ở `UC12`, dù tài xế chọn **Bid** hay **Nhận đơn nhanh** đều chỉ tạo bản ghi `BAOGIA`; khách vẫn nắm quyền chốt duy nhất 1 tài xế ở **UC15**.
- `UC09` (Kiểm duyệt bài đăng) thuộc quyền Admin nên tách sang `Hình 2.6` để rạch ròi vai trò.
- **→ Chuyển slide:** Vậy trong báo cáo Word, một UC con cụ thể như **UC15** được đặc tả gồm mấy phần?

### Slide 7 — Cấu trúc Đặc tả 1 UC trong Word (Minh họa UC15) | `Bảng 2.19` (tr.46) (~50s)
- Cả **36 bảng đặc tả** trong Word (`Bảng 2.6–2.41`) đều tuân theo 1 khuôn mẫu thống nhất gồm đúng **10 phần chuẩn**:
  1. Mã & Tên Use Case (`UC15 – Chọn báo giá và tạo chuyến`)
  2. Mục đích sử dụng
  3. Tác nhân (`Khách hàng`)
  4. Sự kiện kích hoạt
  5. Điều kiện tiên quyết
  6. Hậu điều kiện (`Tạo đúng 01 CHUYEN liên kết báo giá được chọn`)
  7. Tham chiếu truy vết (`YC15; BFD 2.8; QĐ4, QĐ13; BM4`)
  8. **Luồng chính (4 bước):** Khách chọn → HT kiểm tra quyền/hiệu lực → Đánh dấu `BAOGIA` chọn, hết hạn các báo giá khác, `BAIDANG` = Đã chọn tài xế → Tạo `CHUYEN` mốc 1 & thông báo.
  9. **Luồng thay thế (`2a`):** Báo giá hết hạn hoặc bài đã chốt → từ chối, không tạo chuyến thứ hai.
  10. **Dữ liệu liên quan:** `BAOGIA`, `BAIDANG`, `CHUYEN(baoGia)`.
- **→ Chuyển slide:** Bước sang Cụm 3 (Phân tích), ta sẽ thấy đúng 4 bước và 3 thực thể của UC15 chuyển thành lớp phân tích BCE ra sao.

---

## CỤM 3: PHÂN TÍCH HƯỚNG ĐỐI TƯỢNG (Slide 8–10)

### Slide 8 — Xác định Lớp Phân tích (BCE) cho UC15 | `Hình 3.14` (tr.84) (~40s)
- Với cả 36 UC, nhóm đều tách theo 3 loại lớp chuẩn **Boundary – Control – Entity** (`Hình 3.1–3.36`).
- Riêng UC15 (`Hình 3.14`):
  - **1 Boundary:** `QuoteComparePage` (màn hình so sánh báo giá).
  - **1 Control:** `Chọn báo giá và tạo chuyến` (điều phối toàn bộ logic kiểm tra & cập nhật).
  - **4 Entity:** `BAIDANG`, `BAOGIA` (tách 2 nhánh: được chọn vs hết hạn), `CHUYEN` (nối qua `baoGia`), `THONGBAO`.
- **→ Chuyển slide:** Đã biết CÓ những lớp nào tham gia, sơ đồ tiếp theo cho thấy chúng TƯƠNG TÁC theo trình tự thời gian ra sao.

### Slide 9 — Biểu đồ Trình tự (Sequence Diagram) cho UC15 | `Hình 3.50` (tr.120) (~45s)
- Đưa đúng **7 đối tượng (lifeline)** từ sơ đồ BCE sang trục thời gian (`Khách hàng → QuoteComparePage → Control → BAIDANG → BAOGIA → CHUYEN → THONGBAO`), gọi API `POST /bao-gia/{id}/chon`.
- Nổi bật với **2 khung kiểm soát UML**:
  - **Khung `alt`:** xử lý đúng luồng thay thế `2a` (bài đã chốt hoặc báo giá hết hạn → trả lỗi ngay, chặn tạo chuyến trùng).
  - **Khung `loop`:** duyệt tất cả báo giá còn hiệu lực khác của cùng bài → chuyển `Hết hạn` (`1.1.4`) và gửi `THONGBAO` (`1.1.5`) cho các tài xế bị loại.
- Kết thúc bằng cập nhật `BAIDANG` (`1.1.6`), tạo `CHUYEN` mốc 1 (`1.1.7`) và báo tài xế chờ thanh toán (`1.1.8`).
- **→ Chuyển slide:** Gom toàn bộ lớp từ 8 UC Nhóm 2 lại, ta thu được Biểu đồ lớp phân tích của phân hệ.

### Slide 10 — Biểu đồ Lớp Phân tích — Nhóm 2 | `Hình 3.74` (tr.142) (~40s)
- Tổng hợp 8 sơ đồ BCE thành 1 bức tranh lớp tĩnh của Nhóm 2 (1 trong 5 biểu đồ lớp phân tích `Hình 3.73–3.77`).
- Nhấn mạnh trục quan hệ cốt lõi của sàn:
  - `BAIDANG (1) ── (*) BAOGIA`
  - `BAOGIA (1) ── (*) TINNHAN` (chat 1-1 gắn theo từng báo giá)
  - `BAOGIA (1) ── (0..1) CHUYEN` (điểm chuyển từ tìm xe sang thực hiện chuyến)
- **→ Chuyển slide:** Toàn bộ thực thể ở tầng phân tích này hội tụ vào Cụm 4: Thiết kế mô hình dữ liệu ERD và CSDL 36 bảng.

---

## CỤM 4: DỮ LIỆU — ERD → CSDL 36 BẢNG (Slide 11–12)

### Slide 11 — Biểu đồ Thực thể Liên kết (ERD) Tổng thể | `Hình 3.78` (tr.156) (~45s)
- Kết nối trọn vẹn 8 cụm thực thể từ Tài khoản → Hồ sơ xe → Bài đăng/Báo giá → Chuyến/GPS → Escrow/Ví → Đánh giá/Khiếu nại.
- **Điểm sáng chuẩn hóa (tránh dư thừa):** `CHUYEN` chỉ cần liên kết khóa ngoại tới `BAOGIA` mà **không** lưu trùng lặp mã khách hàng hay mã tài xế, vì từ `BAOGIA` đã xác định duy nhất `XE`, `TAIXE` và `BAIDANG`/`KHACHHANG`.
- **→ Chuyển slide:** Từ ERD khái niệm, nhóm chuyển sang lược đồ quan hệ vật lý 36 bảng trên MySQL.

### Slide 12 — Thiết kế CSDL Vật lý: 36 Bảng MySQL | `Hình 4.3` (tr.160) (~45s)
- CSDL `delivery_management` (MySQL 8.4) gồm **36 bảng**, **8 nhóm dữ liệu**, **212 thuộc tính**, ánh xạ 1-1 qua **37 Entity** & **36 Repository** (Spring Data JPA).
- Chỉ nhanh cụm trọng tâm: Nhóm 3 (`BAIDANG, ANH_BAIDANG, BAOGIA, TINNHAN`) nối thẳng xuống Nhóm 4 (`CHUYEN, LICHSU_TRANGTHAI, VITRI...`) và Nhóm 5 (`GIAODICH, VI, RUTTIEN`).
- Tách riêng **Nhóm 8 (Danh mục)** và bảng `THAMSO` giúp Admin điều chỉnh hoa hồng, phí hủy, mức rút tối thiểu linh hoạt không cần sửa code.
- **→ Chuyển slide:** Đã có dữ liệu 36 bảng, Cụm 5 trình bày cách tổ chức kiến trúc phần mềm và các gói/lớp mã nguồn.

---

## CỤM 5: KIẾN TRÚC & THIẾT KẾ CHI TIẾT (Slide 13–16)

### Slide 13 — Kiến trúc Tổng thể 3 Tầng | `Hình 4.1` (tr.157) (~35s)
- Frontend **React 19 + Vite 8 + Tailwind CSS 4** (tích hợp bản đồ mở OpenStreetMap, Nominatim, OSRM) ↔ **82 REST API** (`/api`) ↔ Backend **Spring Boot 4.2 (Java 21)** ↔ **MySQL 8.4**.
- Mọi kiểm tra quyền sở hữu bài đăng, tính giá và đổi trạng thái đều được chốt chặt tại máy chủ.
- **→ Chuyển slide:** Bên trong máy chủ Spring Boot, mã nguồn được chia thành mấy gói và phụ thuộc nhau thế nào?

### Slide 14 — Phân lớp & Phụ thuộc 8 Gói Backend | `Hình 4.2` (tr.158) (~35s)
- Chia chuẩn **8 gói `com.doan.backend`**: `controller (20)`, `dto (29)`, `service (24)`, `repository (36)`, `entity (37)`, `scheduler (1 – AutoConfirmTripScheduler chạy mỗi 5 phút)`, `config (4)`, `exception (2)`.
- Luồng phụ thuộc đi 1 chiều sạch (`controller → service → repository → entity`), dễ phát triển song song cho 5 thành viên.
- **→ Chuyển slide:** Đi sâu vào bên trong gói `service`, xem cách thiết kế chi tiết lớp lõi tính giá & báo giá.

### Slide 15 — Chi tiết Lớp lõi: `PricingHelper` & `BaoGiaService` | `Hình 4.10` (tr.186) (~35s)
- `PricingHelper`: tính quãng đường = đường chim bay × `1,25` (làm tròn `0,1 km`, mặc định `12 km` nếu thiếu tọa độ); cước = giá mở cửa + tiền km + phụ phí vượt tải + phí giao nhanh, làm tròn đến nghìn đồng; dùng chung hệ số với `utils/pricing.js` ở Frontend.
- `BaoGiaService`: khống chế giá sàn báo giá `= max(giá mở cửa, 70% giá đề xuất)` để chống phá giá, đồng thời điều phối cả `UC12` và `UC15`.
- **→ Chuyển slide:** Mở rộng ra toàn bộ phân hệ, ta có Sơ đồ lớp chi tiết của Nhóm 2.

### Slide 16 — Sơ đồ Lớp Chi tiết — Nhóm 2 | `Hình 4.15` (tr.193) (~35s)
- Nâng cấp trực tiếp từ Biểu đồ lớp phân tích (Slide 10): bổ sung đầy đủ kiểu dữ liệu thuộc tính, chữ ký phương thức, API và lớp cài đặt thật cho cả 8 UC (`UC07–08`, `UC10–15`).
- Ánh xạ 1-1 vào mã nguồn thực tế trong dự án (áp dụng tương tự cho 4 phân hệ còn lại `Hình 4.14–4.18`).
- **→ Chuyển slide:** Sang Cụm 6 cuối cùng — toàn bộ thiết kế này lên thành luồng màn hình và giao diện thực tế như thế nào?

---

## CỤM 6: GIAO DIỆN & TỔNG KẾT (Slide 17–20)

### Slide 17 — Sơ đồ Chuyển tiếp Giao diện theo Vai trò | `Hình 4.19` (tr.198) (~35s)
- Tổ chức thành **14 mã màn hình (`MH01–MH14`)** tương ứng **16 trang React** (3 trang công khai `/login`, `/register`, `/forgot-password` + 13 trang sau đăng nhập).
- Menu động theo nhóm tài khoản + kiểm tra quyền 2 lớp (đường dẫn trang & quyền dữ liệu từng chuyến).
- Khớp trực tiếp trục Nhóm 2: `MH05` (Tạo đơn bản đồ) → `MH07/MH08` (Bản tin & Báo giá) → `MH09` (So sánh, chat 1-1 & chốt `UC15`).
- **→ Chuyển slide:** Xem 2 màn hình sản phẩm thực tế đã cài đặt đúng theo luồng thiết kế này.

### Slide 18 — Giao diện Thực tế: Lập Yêu cầu Vận chuyển & Bản đồ (UC07) | `Hình 5.7` (tr.222) (~25s)
- Giao diện `MH05` hiển thị toàn chiều rộng: khách chọn loại phương tiện (xe máy / các cỡ xe tải, giao nhanh), ghim điểm nhận – giao trên bản đồ mở Leaflet/OSM và nhận ngay giá đề xuất tự động từ `PricingHelper`.
- **→ Chuyển slide:** Sau khi tài xế gửi báo giá, khách hàng mở màn hình so sánh để chốt tài xế.

### Slide 19 — Giao diện Thực tế: So sánh Báo giá & Chọn Tài xế (UC13 & UC15) | `Hình 5.12` (tr.225) (~25s)
- Giao diện `MH09` chính là lớp Boundary `QuoteComparePage` xuyên suốt từ sơ đồ BCE và Sequence của `UC15`: đối chiếu song song báo giá, bấm Chat 1-1 (`UC14`) hoặc Chọn tài xế (`UC15`) để khởi tạo `CHUYEN` mốc 1.
- **→ Chuyển slide:** Khép lại bài trình bày với bức tranh tổng kết toàn hệ thống.

### Slide 20 — Tổng kết & Cảm ơn (~30s)
- Chốt sợi chỉ đỏ xuyên suốt 6 cụm sơ đồ: truy vết liền mạch **36 UC → 36 BCE/Sequence → 36 bảng CSDL → 82 REST API → 14 màn hình**.
- Nêu minh bạch phần mô phỏng trong phạm vi đồ án (OTP cố định, Escrow mô phỏng, GPS/chat polling) và hướng nâng cấp (VNPay/MoMo, SMS/Email OTP, WebSocket, kiểm thử tích hợp).
- Cảm ơn Thầy và các bạn đã lắng nghe, sẵn sàng trả lời Q&A!

---

## PHỤ LỤC: DỰ ĐOÁN CÂU HỎI PHẢN BIỆN (Q&A) & GỢI Ý TRẢ LỜI

1. **Tại sao bảng `CHUYEN` trong ERD (`Hình 3.78`) không lưu trực tiếp `maKH` và `maTX`?**
   - *Trả lời:* Vì mỗi `CHUYEN` bắt buộc sinh ra từ đúng 1 `BAOGIA` được chọn (quan hệ `1–0..1`), mà `BAOGIA` đã liên kết tới `XE`/`TAIXE` và `BAIDANG` (chứa `khachHang`). Không lưu dư thừa giúp đạt chuẩn hóa 3NF và loại bỏ hoàn toàn nguy cơ lệch dữ liệu chủ hàng/tài xế.
2. **Tại sao trong Use Case tổng quan (`Hình 2.1`) không vẽ Cổng thanh toán làm tác nhân?**
   - *Trả lời:* Trong phạm vi đồ án hiện tại, thanh toán Escrow/đối soát là bộ mô phỏng chạy nội bộ trong máy chủ Spring Boot (không kết nối API ngân hàng thật), nên theo chuẩn UML không vẽ là tác nhân ngoài. Chỉ **Dịch vụ bản đồ (OSM/Nominatim/OSRM)** gọi thực tế ra ngoài nên mới vẽ bằng nét đứt.
3. **Điểm khác nhau giữa "Gửi báo giá (Bid)" và "Nhận đơn nhanh" ở `UC12` là gì?**
   - *Trả lời:* Cả hai đều sinh bản ghi `BAOGIA` (Nhận đơn nhanh lấy ngay giá mong muốn của khách để rút ngắn thao tác). Điểm chốt an toàn là hệ thống **không tự ép tạo chuyến** khi có người bấm nhận nhanh — khách hàng vẫn là người chọn duy nhất 1 báo giá ở `UC15` để tạo chuyến.
4. **Làm sao chống trường hợp 2 tài xế hoặc 1 khách bấm chốt 2 lần gây tạo 2 chuyến cho 1 bài đăng?**
   - *Trả lời:* Thể hiện rõ ở nhánh `alt` trong Sequence `UC15` (`Hình 3.50`) và `BaoGiaService`: kiểm tra điều kiện bài đăng chưa chốt & báo giá còn hiệu lực trước khi tạo `CHUYEN`, đồng thời chuyển toàn bộ báo giá còn lại sang `Hết hạn` trong cùng giao dịch xử lý.
5. **Tại sao cần tới 36 bảng CSDL, có bị chia nhỏ quá không?**
   - *Trả lời:* 36 bảng được tách khoa học thành 8 nhóm, trong đó có 7 bảng **Danh mục** (`LOAIXE`, `LOAIHANG`, `NGANHANG`, `TRANGTHAI_CHUYEN`...) và nhóm **Hệ thống** (`THAMSO`, `NHATKY`, `PHANQUYEN`) để tránh hard-code, đảm bảo toàn vẹn khóa ngoại và cho phép Admin cấu hình động.
6. **Chức năng tự động xác nhận nhận hàng chạy bằng cơ chế gì?**
   - *Trả lời:* Nằm trong gói `scheduler` của Backend (`AutoConfirmTripScheduler`), chạy định kỳ mỗi **5 phút** để quét các chuyến ở mốc *Đã giao* đã quá thời hạn chờ (lấy từ bảng `THAMSO`) và không có khiếu nại mở, tự động hoàn tất chuyến và kích hoạt giải ngân ví tài xế.
