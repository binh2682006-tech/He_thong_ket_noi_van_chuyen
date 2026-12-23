# KẾ HOẠCH NÂNG CẤP NGHIỆP VỤ — VERSION 6 (6 PHẦN)

Tài liệu **Version 6** tổng hợp đầy đủ 4 nhóm nâng cấp nghiệp vụ cốt lõi đã thống nhất, được thiết kế đồng bộ từ Cơ sở dữ liệu → Backend (Spring Boot + Scheduler) → Frontend (React) → Kiểm thử tự động, sẵn sàng triển khai tuần tự:

1. **Đăng đơn lên bản tin ngay không cần Admin tiền duyệt + Chuyển Admin sang Hậu kiểm (Post-moderation).**
2. **Gợi ý Khách hàng tăng giá sau 15–20 phút chưa có tài xế báo giá / chốt đơn**, kèm nút tăng giá nhanh (`+10%`, `+20%`, tự nhập) và tự đẩy đơn lên đầu bản tin tài xế.
3. **Tự động hủy bài đăng quá hạn chưa chốt tài xế** theo chuẩn vận hành các nền tảng lớn (Lalamove / Ahamove), cấu hình linh hoạt qua bảng `ThamSo`.
4. **Điều chỉnh báo giá 2 chiều (Counter-offer) trực tiếp trong đoạn Chat 1-1** giữa Tài xế và Khách hàng (gửi thẻ Đề xuất giá → Đối phương bấm Chấp nhận / Từ chối → Tự động cập nhật `BaoGia.giaBao`).

---

## TƯ VẤN & ĐỐI CHIẾU THỜI GIAN TỰ HỦY THEO CÁC APP LỚN (LALAMOVE / AHAMOVE)

| Loại dịch vụ | Thực tế trên Lalamove / Ahamove | Đề xuất áp dụng trong hệ thống (lưu vào `THAMSO`) | Lý do |
|---|---|---|---|
| **Giao nhanh 1h (Xe máy / Siêu tốc nội thành)** | Tự động hủy sau **30 – 60 phút** nếu không tìm được tài xế nhận (Lalamove ~30–45p với đơn giao ngay; Ahamove ~30–60p). | **`TS15 = 45` (phút)** kể từ lúc đăng (hoặc lần đẩy đơn gần nhất) mà chưa chốt tài xế. | Khách cần gấp; để quá 45p đơn mất ý nghĩa "giao nhanh 1h", nên hủy sớm để khách đổi phương án hoặc đăng lại. |
| **Đơn thường / Xe bán tải / Xe tải (Sàn đấu giá báo giá)** | Đơn hẹn giờ / xe tải cần thời gian để nhiều tài xế khảo sát & gửi báo giá cạnh tranh; thường hủy khi quá thời gian chờ dài hoặc quá giờ lấy hàng. | **`TS16 = 240` (phút = 4 giờ)** kể từ lúc đăng **HOẶC** quá **`thoiGianLay + TS17 (60 phút)`** mà chưa chốt tài xế *(lấy mốc an toàn: với đơn hẹn trước nhiều ngày, ưu tiên tự hủy khi quá `thoiGianLay + 60p`; với đơn đặt lấy sớm/trong ngày, tự hủy sau 4 giờ không chốt)*. | Tránh hủy oan đơn đặt lịch trước cho ngày mai, đồng thời dọn sạch các đơn bỏ quên trên bản tin. |
| **Mốc gợi ý tăng giá (Boost Price)** | Các app thường nhắc khách thêm tip / tăng cước sau **10 – 20 phút** khi cung thấp hơn cầu. | **`TS14 = 15` (phút)** nếu có **0 báo giá**; và **20 phút** (`TS14 + 5`) nếu đã có báo giá nhưng khách chưa chốt tài xế. | Đủ thời gian cho tài xế đọc bản tin mà vẫn kịp thời kích thích tài xế trước khi đơn quá hạn tự hủy. |

> **Lợi ích khi lưu vào bảng `THAMSO` (`TS14`–`TS17`):** Admin có thể chỉnh trực tiếp trên tab **Tham số hệ thống** (`/admin/operations`). Khi bảo vệ đồ án / demo thực tế, chỉ cần hạ `TS14 = 1`, `TS15 = 2` (phút) là giảng viên thấy ngay hệ thống tự gợi ý tăng giá và tự hủy bài đăng trực tiếp không cần chờ 15–45 phút!

---

## PHẦN 1 (P0): CƠ SỞ DỮ LIỆU & THAM SỐ HỆ THỐNG (`THAMSO`, `BAIDANG`, `TINNHAN`)

### 1.1. Bổ sung Tham số hệ thống mới trong `DataSeeder.java`
Cập nhật `seedThamSo()` trong `backend/src/main/java/com/doan/backend/config/DataSeeder.java` thêm 4 tham số (idempotent qua `existsById`):
- `TS14` = `15` — *"Thời gian chờ chưa có báo giá để gợi ý tăng giá (phút)"*
- `TS15` = `45` — *"Thời hạn tự hủy đơn Giao nhanh 1h nếu chưa chốt tài xế (phút)"*
- `TS16` = `240` — *"Thời hạn tự hủy đơn thường/xe tải nếu chưa chốt tài xế (phút)"*
- `TS17` = `60` — *"Số phút cho phép trễ sau giờ lấy hàng dự kiến trước khi tự hủy đơn hẹn trước (phút)"*

### 1.2. Mở rộng Entity `BaiDang.java`
File: `backend/src/main/java/com/doan/backend/entity/BaiDang.java`
- Đổi giá trị mặc định của `trangThai` từ `"Chờ duyệt"` sang `"Đã duyệt"`.
- Bổ sung 4 trường phục vụ đẩy đơn, chống spam gợi ý tăng giá và ghi nhận lý do tự hủy:
  ```java
  @Builder.Default
  @Column(name = "DaGoiYTangGia", nullable = false, columnDefinition = "BIT(1) DEFAULT 0")
  private Boolean daGoiYTangGia = false;

  @Column(name = "ThoiGianGoiYTangGia")
  private LocalDateTime thoiGianGoiYTangGia;

  @Column(name = "ThoiGianDayDon")
  private LocalDateTime thoiGianDayDon; // Cập nhật khi khách tăng giá -> đưa bài lên đầu bản tin tài xế

  @Builder.Default
  @Column(name = "SoLanTangGia", nullable = false, columnDefinition = "INT DEFAULT 0")
  private Integer soLanTangGia = 0;
  ```
- *(Tái sử dụng cột `lyDoTuChoi` có sẵn hoặc ghi chú lý do hủy hệ thống khi tự hủy / Admin hậu kiểm gỡ bài để không phá vỡ schema cũ).*

### 1.3. Mở rộng Entity `TinNhan.java` cho Thẻ Đề xuất điều chỉnh giá (Counter-offer)
File: `backend/src/main/java/com/doan/backend/entity/TinNhan.java`
- Thay vì tạo thêm bảng phức tạp, mở rộng trực tiếp `TINNHAN` để tin nhắn thường và thẻ Đề xuất giá nằm chung dòng thời gian hội thoại 1-1:
  ```java
  @Builder.Default
  @Column(name = "LoaiTinNhan", nullable = false, length = 30, columnDefinition = "VARCHAR(30) DEFAULT 'TEXT'")
  private String loaiTinNhan = "TEXT"; // 'TEXT' | 'PRICE_OFFER' | 'PRICE_ACCEPTED' | 'PRICE_REJECTED'

  @Column(name = "GiaDeXuat", precision = 18, scale = 2)
  private BigDecimal giaDeXuat; // Giá mới đề xuất trong thẻ PRICE_OFFER

  @Column(name = "TrangThaiDeXuat", length = 30)
  private String trangThaiDeXuat; // 'Đang chờ' | 'Đã chấp nhận' | 'Đã từ chối' | 'Đã thay thế' | null
  ```
- Hibernate `ddl-auto=update` sẽ tự thêm các cột mới an toàn trên MySQL hiện có mà không làm mất dữ liệu cũ.

---

## PHẦN 2 (P0): BACKEND & FRONTEND — ĐĂNG ĐƠN LÊN BẢN TIN NGAY + HẬU KIỂM ADMIN

### 2.1. Backend
1. **`backend/src/main/java/com/doan/backend/service/BaiDangService.java`**
   - Trong `taoBaiDang()`:
     - Giữ nguyên toàn bộ chốt chặn tự động: kiểm tra `laHangCam` (QĐ3), `PricingHelper.kiemTraKhoiLuong()`, `PricingHelper.kiemTraGia()`, `resolvePhiGiaoNhanh()`, `validatePostRules()`.
     - Đổi `.trangThai("Chờ duyệt")` → **`.trangThai("Đã duyệt")`** và đặt `.thoiGianDayDon(LocalDateTime.now())`.
   - Trong `capNhatBaiDang()`:
     - Khi khách sửa đơn ở trạng thái `"Đã duyệt"` (chưa chốt tài xế), giữ nguyên `"Đã duyệt"` (không đẩy ngược về `"Chờ duyệt"`).
   - Trong `toBaiDangDto()`:
     - Trả thêm các trường: `daGoiYTangGia`, `thoiGianGoiYTangGia`, `thoiGianDayDon`, `soLanTangGia`, `hanTuHuy` (tính theo `TS15` / `TS16` / `TS17`), và cờ `canGoiYTangGia` (boolean: bài đang `"Đã duyệt"`, chưa có tài xế chốt, quá `TS14` phút chưa có báo giá hoặc quá `TS14 + 5` phút chưa chốt).
2. **`backend/src/main/java/com/doan/backend/service/AdminBaiDangService.java`**
   - Cập nhật `duyetBaiDang(Integer maBD, TaiKhoan admin, DuyetRequest req)` hỗ trợ **Hậu kiểm (Post-moderation)**:
     - Cho phép Admin xử lý bài đang ở trạng thái **`"Chờ duyệt"`** HOẶC **`"Đã duyệt"`** (để gỡ bài vi phạm đã lên bản tin nhưng chưa chốt tài xế).
     - Chặn nếu bài đã ở trạng thái `"Đã chọn tài xế"`, `"Hoàn thành"`, `"Đã hủy"`, `"Từ chối"`.
     - Khi Admin chọn **`"Từ chối"`** (bắt buộc có `lyDoTuChoi >= 5 ký tự`):
       - Đổi `bd.trangThai = "Từ chối"`, lưu `lyDoTuChoi`, `nguoiDuyet`.
       - Tự động chuyển toàn bộ báo giá `"Còn hiệu lực"` của bài này sang **`"Hết hạn"`** và gửi thông báo cho khách hàng lẫn các tài xế đã báo giá.
       - Ghi nhật ký hệ thống `GO_BAI_VI_PHAM` / `TU_CHOI_BAI_DANG`.
3. **`backend/src/main/java/com/doan/backend/service/BanTinService.java`**
   - Sắp xếp bản tin ưu tiên theo `COALESCE(thoiGianDayDon, ngayDang) DESC` để các đơn mới đăng hoặc vừa tăng giá luôn nổi lên đầu danh sách tài xế!

### 2.2. Frontend
1. **`frontend/src/pages/customer/CustomerPostsPage.jsx`**
   - Đổi thông báo sau khi tạo đơn thành công: *"Đăng đơn thành công! Đơn hàng đã hiển thị ngay trên Bản tin để tài xế báo giá."*
2. **`frontend/src/pages/admin/AdminModerationPage.jsx`**
   - Ở tab **Bài đăng**: mặc định bộ lọc là **`Đã duyệt`** (hoặc **`Tất cả`**) thay vì chỉ `Chờ duyệt` để Admin xem và hậu kiểm ngay các bài đang chạy.
   - Đổi nhãn nút từ chối trên bài `Đã duyệt` thành **`Gỡ bài vi phạm`** (vẫn mở modal bắt buộc nhập lý do).
   - Thêm ghi chú nhỏ: *"Bài đăng hợp lệ tự động lên bản tin ngay; Admin hậu kiểm và gỡ bài vi phạm khi chưa có tài xế chốt."*

---

## PHẦN 3 (P0): BACKEND & FRONTEND — GỢI Ý KHÁCH HÀNG TĂNG GIÁ SAU 15–20 PHÚT

### 3.1. Backend API Tăng giá nhanh (`Boost Price`)
1. **Endpoint mới trong `BaiDangController.java`:**
   - `PATCH /api/bai-dang/{maBD}/tang-gia`
   - Request body (`TangGiaRequest` hoặc `Map`): `{ "giaMoi": 420000 }` (BigDecimal, bắt buộc).
2. **Xử lý trong `BaiDangService.java` (`tangGiaBaiDang`):**
   - Kiểm tra đúng chủ đơn (`maKH == currentUser.maTK`) và đơn đang ở trạng thái `"Đã duyệt"`.
   - Kiểm tra `giaMoi > bd.giaMongMuon` (hoặc `giaMoi > 0` nếu trước đó khách để trống giá mong muốn).
   - Kiểm tra khung giá hợp lệ qua `PricingHelper.kiemTraGia(...)` (không cho vượt `giaMax`).
   - Cập nhật:
     - `bd.setGiaMongMuon(giaMoi)`
     - `bd.setThoiGianDayDon(LocalDateTime.now())` *(đẩy bài lên đầu bản tin tài xế)*
     - `bd.setSoLanTangGia(bd.getSoLanTangGia() + 1)`
     - `bd.setDaGoiYTangGia(false)` *(reset cờ để chỉ nhắc tiếp nếu lại chờ thêm 15–20p nữa)*
   - Gửi thông báo cho các tài xế đã báo giá bài này (nếu có): *"Khách hàng vừa tăng giá mong muốn đơn #{maBD} lên {giaMoi}đ."*
   - Trả về `toBaiDangDto(saved)` kèm thông tin khung giá mới (`giaMin`, `giaMax`, `giaDeXuat`).

### 3.2. Backend Scheduler Quét gợi ý tăng giá
File mới: **`backend/src/main/java/com/doan/backend/scheduler/BaiDangLifecycleScheduler.java`**
- Chạy định kỳ `@Scheduled(fixedRate = 60000)` (mỗi 1 phút — nhẹ, chính xác cao).
- Truy vấn tất cả bài đăng có `trangThai = "Đã duyệt"`.
- Với mỗi bài đăng `bd`:
  - Mốc tính thời gian chờ: `LocalDateTime moc = bd.getThoiGianDayDon() != null ? bd.getThoiGianDayDon() : bd.getNgayDang();`
  - Đếm số báo giá `"Còn hiệu lực"` của `bd`: `long soBaoGia = baoGiaRepo.countByBaiDang_MaBDAndTrangThai(bd.getMaBD(), "Còn hiệu lực");`
  - Lấy `int phutGoiY = thamSoService.getInt("TS14");` (mặc định 15 phút).
  - Điều kiện kích hoạt gợi ý (chỉ gửi 1 lần cho mỗi chu kỳ đẩy đơn nhờ `Boolean.FALSE.equals(bd.getDaGoiYTangGia())`):
    - **Trường hợp A (0 báo giá):** `soBaoGia == 0 && moc.plusMinutes(phutGoiY).isBefore(now)`
    - **Trường hợp B (có báo giá nhưng sau 20 phút chưa chốt):** `soBaoGia > 0 && moc.plusMinutes(phutGoiY + 5L).isBefore(now)`
  - Khi thỏa điều kiện:
    - Đặt `bd.setDaGoiYTangGia(true); bd.setThoiGianGoiYTangGia(now); baiDangRepo.save(bd);`
    - Tính 2 mức gợi ý tăng `+10%` và `+20%` (làm tròn 1.000đ, chặn không vượt `giaMax`).
    - Gửi thông báo tới Khách hàng (`GOI_Y_TANG_GIA`):
      - Nếu 0 báo giá: *"Đơn #{maBD} đã chờ hơn {phutGoiY} phút nhưng chưa có tài xế báo giá. Bạn có thể tăng giá +10% hoặc +20% để hút tài xế nhanh hơn!"*
      - Nếu đã có báo giá chưa chốt: *"Đơn #{maBD} đã chờ hơn {phutGoiY + 5} phút chưa chốt tài xế. Hãy kiểm tra báo giá hoặc điều chỉnh giá mong muốn để chốt sớm trước khi đơn tự hủy."*

### 3.3. Frontend UX Tăng giá nhanh
1. **`frontend/src/api/baiDangApi.js`**: thêm `boostPrice: (maBD, giaMoi) => axiosClient.patch(`/bai-dang/${maBD}/tang-gia`, { giaMoi })`.
2. **`frontend/src/pages/customer/CustomerMyPostsPage.jsx`**:
   - Trên mỗi thẻ bài đăng đang `"Đã duyệt"`, nếu `post.daGoiYTangGia === true` (hoặc `post.canGoiYTangGia === true`):
     - Hiển thị **Banner vàng cam nổi bật** ngay trong thẻ đơn:
       > *"Đơn đang chờ lâu chưa có tài xế chốt — Gợi ý tăng giá để ưu tiên lên đầu bản tin tài xế (Đơn sẽ tự hủy lúc HH:mm nếu chưa có tài xế)."*
     - Cung cấp **3 thao tác nhanh ngay tại chỗ**:
       - Nút **`+10%`** (hiển thị sẵn số tiền sau khi cộng, tự giới hạn `<= giaMax`).
       - Nút **`+20%`** (hiển thị sẵn số tiền sau khi cộng, tự giới hạn `<= giaMax`).
       - Ô **Tự nhập giá mới** + nút **`Cập nhật & Đẩy đơn`** (kèm validate khung `[giaMin, giaMax]` từ `PricingHelper`).
     - Sau khi bấm thành công: hiện toast xanh *"Đã tăng giá mong muốn và đẩy đơn lên đầu bản tin tài xế!"* và ẩn banner gợi ý.

---

## PHẦN 4 (P0): BACKEND & FRONTEND — TỰ HỦY BÀI ĐĂNG QUÁ HẠN CHƯA CHỐT TÀI XẾ

### 4.1. Logic Tự hủy trong `BaiDangLifecycleScheduler.java`
Trong cùng `@Scheduled(fixedRate = 60000)` (chạy kiểm tra tự hủy **trước** bước gợi ý tăng giá để không gợi ý đơn vừa hết hạn):
- Lấy tham số:
  - `int phutHuyNhanh = thamSoService.getInt("TS15");` (mặc định `45` phút)
  - `int phutHuyThuong = thamSoService.getInt("TS16");` (mặc định `240` phút = 4 giờ)
  - `int phutTreGioLay = thamSoService.getInt("TS17");` (mặc định `60` phút)
- Tính mốc hết hạn (`hanTuHuy`) cho bài đăng `bd` đang ở trạng thái `"Đã duyệt"`:
  - `LocalDateTime mocBatDau = bd.getThoiGianDayDon() != null ? bd.getThoiGianDayDon() : bd.getNgayDang();`
  - **Nếu `Boolean.TRUE.equals(bd.getGiaoNhanh())` (Đơn Giao nhanh 1h):**
    - `hanTuHuy = mocBatDau.plusMinutes(phutHuyNhanh)` *(45 phút kể từ lúc đăng / đẩy đơn)*.
  - **Nếu đơn thường / xe tải (`giaoNhanh = false`):**
    - Phân biệt đơn lấy sớm vs đơn hẹn lịch trước:
      - `LocalDateTime mocTheoNgayDang = mocBatDau.plusMinutes(phutHuyThuong);` *(+4 giờ)*
      - `LocalDateTime mocTheoGioLay = bd.getThoiGianLay().plusMinutes(phutTreGioLay);` *(quá giờ lấy dự kiến + 60p)*
      - `hanTuHuy = mocTheoGioLay.isAfter(mocTheoNgayDang) ? mocTheoGioLay : mocTheoNgayDang;`
        *(Giải thích: nếu khách đặt trước cho ngày mai, đơn không bị hủy sau 4 tiếng mà sống tới quá giờ lấy hàng + 60 phút; nếu khách đặt lấy ngay trong 1–2 tiếng tới, đơn có tối thiểu 4 tiếng chờ báo giá rồi mới tự hủy).*
- Khi `now.isAfter(hanTuHuy)` (và đảm bảo bài chưa có chuyến `chuyenRepo.findFirstByBaoGia_BaiDang_MaBDOrderByMaChuyenDesc(bd.getMaBD()).isEmpty()`):
  1. Đổi `bd.setTrangThai("Đã hủy")`.
  2. Ghi rõ lý do: `bd.setLyDoTuChoi("Hệ thống tự động hủy do quá thời hạn chờ mà chưa có tài xế được chốt.")`.
  3. Chuyển tất cả báo giá `"Còn hiệu lực"` của bài này sang **`"Hết hạn"`**.
  4. Gửi thông báo cho **Khách hàng** (`TU_HUY_BAI_DANG`): *"Đơn #{maBD} ('{tieuDe}') đã tự động hủy do quá thời hạn chờ mà chưa chốt được tài xế. Bạn có thể đăng lại với mức giá hấp dẫn hơn."*
  5. Gửi thông báo cho các **Tài xế** có báo giá bị chuyển sang `Hết hạn`: *"Đơn #{maBD} đã tự động hủy do hết thời hạn chờ chốt."*
  6. Ghi `NhatKy` hệ thống (`hanhDong = "TU_HUY_BAI_DANG"`, `doiTuong = "BAIDANG"`).

> **Lưu ý an toàn cho Dữ liệu Demo (`DataSeeder.java`):**
> Các bài đăng demo đang `"Đã duyệt"` trong `DataSeeder.java` cần có `thoiGianLay = now.plusDays(1)` (hoặc `now.plusHours(6)`) và `ngayDang = now` để không bị Scheduler tự hủy ngay khi khởi động server demo! Đối với bài demo Giao nhanh 1h đang mở (`pCompareExpress`), đặt `ngayDang = now` (sống đủ 45 phút demo) hoặc bổ sung 1 bài đăng mẫu đã quá 20 phút chưa có báo giá (`ngayDang = now.minusMinutes(25)`) để trình diễn ngay Banner **Gợi ý tăng giá**!

### 4.2. Frontend Hiển thị đếm ngược / thời hạn tự hủy
- Trên **`CustomerMyPostsPage.jsx`** và **`DriverFeedPage.jsx`**:
  - Với bài đăng đang `"Đã duyệt"` và có `hanTuHuy` trả về từ Backend: hiển thị badge nhỏ gọn **"Tự hủy lúc HH:mm dd/MM"** (đổi màu đỏ cam nếu còn dưới 15 phút) để cả khách lẫn tài xế biết rõ thời hạn chốt đơn.
  - Với bài đăng đã bị hệ thống tự hủy (`trangThai === 'Đã hủy'` và có `lyDoTuChoi`): hiển thị rõ dòng lý do tự hủy + nút **"Đăng lại đơn tương tự"** (dẫn tới `/customer/posts` điền sẵn hoặc tạo mới).

---

## PHẦN 5 (P0): BACKEND & FRONTEND — ĐIỀU CHỈNH BÁO GIÁ 2 CHIỀU TRONG CHAT 1-1

### 5.1. Quy tắc nghiệp vụ chốt (Counter-offer 2 chiều)
- Chỉ áp dụng khi:
  - Hội thoại chat 1-1 gắn với một báo giá (`maBG != null`).
  - Bài đăng đang ở trạng thái **`"Đã duyệt"`** và báo giá đang ở trạng thái **`"Còn hiệu lực"`**.
  - Người thao tác bắt buộc phải là **Khách hàng chủ đơn** hoặc **Tài xế chủ báo giá** của chính hội thoại đó.
- **Luồng thực hiện:**
  1. Bên A (Khách hoặc Tài xế) bấm nút **"Điều chỉnh giá"** ngay trong khung chat → nhập **Giá mới** + ghi chú ngắn (tùy chọn).
  2. Backend kiểm tra giá mới hợp lệ theo `PricingHelper.kiemTraGia(...)` (nằm trong `[giaMin, giaMax]` của đơn hàng) và khác giá hiện tại (hoặc `> 0`).
  3. Nếu trước đó trong cùng hội thoại có thẻ đề xuất giá đang ở trạng thái `"Đang chờ"` → tự động cập nhật thẻ cũ sang **`"Đã thay thế"`** (chống bấm nhầm thẻ cũ).
  4. Tạo tin nhắn mới `loaiTinNhan = "PRICE_OFFER"`, `giaDeXuat = giaMoi`, `trangThaiDeXuat = "Đang chờ"`, `noiDung = "Đề xuất điều chỉnh giá: {giaCu}đ → {giaMoi}đ" + (ghiChu)`.
  5. Gửi thông báo cho Bên B (`DE_XUAT_DIEU_CHINH_GIA`).
  6. **Bên B** (bắt buộc là `nguoiNhan` — cấm tự bấm chấp nhận đề xuất của chính mình!) thấy 2 nút trên thẻ giá:
     - **`Chấp nhận`**:
       - Kiểm tra lại bài đăng vẫn `"Đã duyệt"` và báo giá vẫn `"Còn hiệu lực"` và thẻ đề xuất vẫn `"Đang chờ"`.
       - Kiểm tra lại khung giá `PricingHelper.kiemTraGia(...)`.
       - Cập nhật `bg.setGiaBao(tn.getGiaDeXuat()); baoGiaRepo.save(bg);`
       - Đổi thẻ đề xuất `tn.setTrangThaiDeXuat("Đã chấp nhận");`
       - Tạo tin nhắn hệ thống tự động (`loaiTinNhan = "PRICE_ACCEPTED"`): *"Đã chốt điều chỉnh giá báo mới: {giaMoi}đ. Khách hàng có thể bấm Chốt tài xế ngay!"*
       - Gửi thông báo cho Bên A (`CHAP_NHAN_DIEU_CHINH_GIA`).
     - **`Từ chối`**:
       - Đổi thẻ đề xuất `tn.setTrangThaiDeXuat("Đã từ chối");`
       - Tạo tin nhắn phản hồi (`loaiTinNhan = "PRICE_REJECTED"`): *"Đã từ chối đề xuất mức giá {giaMoi}đ. Giá báo giữ nguyên: {giaHienTai}đ."*
       - Gửi thông báo cho Bên A (`TU_CHOI_DIEU_CHINH_GIA`).
  7. Khách hàng thấy giá mới cập nhật ngay trên **Thẻ đơn hàng đầu khung chat** và bấm **`Chốt tài xế`** bình thường theo mức giá mới đã đồng thuận.

### 5.2. Backend API mới (`TinNhanController.java` & `TinNhanService.java`)
1. **`POST /api/tin-nhan/de-xuat-gia`**
   - Request body: `{ maBD, maBG, maNguoiNhan, giaMoi, ghiChu }`
   - Trả về DTO tin nhắn `PRICE_OFFER` vừa tạo.
2. **`PATCH /api/tin-nhan/de-xuat-gia/{maTN}`**
   - Request body: `{ hanhDong: "ACCEPT" | "REJECT" }`
   - Kiểm tra `currentUser.getMaTK().equals(tn.getNguoiNhan().getMaTK())` (chỉ đối phương mới được phản hồi).
   - Trả về `{ tinNhan: ..., giaBaoMoi: ... }`.
3. **Cập nhật `TinNhanService.toDto(TinNhan tn)`:**
   - Trả thêm `loaiTinNhan`, `giaDeXuat`, `trangThaiDeXuat`.
4. **Repository (`TinNhanRepository.java`):**
   - Thêm method tìm các đề xuất đang chờ trong cùng `maBG`:
     ```java
     List<TinNhan> findByBaoGia_MaBGAndLoaiTinNhanAndTrangThaiDeXuat(
             Integer maBG, String loaiTinNhan, String trangThaiDeXuat);
     ```

### 5.3. Frontend UX Điều chỉnh giá trong `ChatPage.jsx`
1. **`frontend/src/api/tinNhanApi.js`**:
   - Thêm:
     ```js
     proposePrice: (data) => axiosClient.post('/tin-nhan/de-xuat-gia', data),
     respondPriceOffer: (maTN, hanhDong) =>
       axiosClient.patch(`/tin-nhan/de-xuat-gia/${maTN}`, { hanhDong }),
     ```
2. **`frontend/src/pages/shared/ChatPage.jsx`**:
   - **Trên thẻ thông tin đơn & báo giá đầu khung chat** (khi `postInfo?.trangThai === 'Đã duyệt'` và `quoteInfo?.trangThai === 'Còn hiệu lực'`):
     - Hiển thị nút **`Điều chỉnh giá`** (cả Tài xế và Khách hàng đều thấy).
     - Khi bấm: mở form nhỏ gọn inline/modal gồm:
       - Giá hiện tại (`quoteInfo.giaBao`) + khung giá hợp lệ gợi ý (`giaMin – giaMax` tính từ `estimatePrice` trong `pricing.js`).
       - Ô nhập **Giá đề xuất mới (đ)** + **Ghi chú lý do** (VD: *"Hỗ trợ thêm phí bốc xếp lên lầu 2"* hoặc *"Giảm nhẹ 20k mình chốt luôn"*).
       - Nút **Gửi đề xuất vào chat**.
   - **Trong danh sách bong bóng tin nhắn:**
     - Nếu `m.loaiTinNhan === 'PRICE_OFFER'`: render **Thẻ Đề xuất điều chỉnh giá (Offer Card)** nổi bật (viền vàng/xanh, hiển thị rõ **Giá đề xuất mới** chữ lớn + badge trạng thái `Đang chờ` / `Đã chấp nhận` / `Đã từ chối` / `Đã thay thế`).
     - Nếu `m.trangThaiDeXuat === 'Đang chờ'` và `m.maNguoiNhan === user.maTK` (tức mình là đối phương): hiện 2 nút **`Chấp nhận giá này`** (xanh lá) và **`Từ chối`** (đỏ nhạt).
     - Khi đối phương bấm `Chấp nhận` (hoặc khi polling 3s tải về tin `PRICE_ACCEPTED`): tự động gọi lại `baoGiaApi.listByPost(active.maBD)` để cập nhật `quoteInfo.giaBao` ngay trên đầu khung chat mà không cần F5!

---

## PHẦN 6 (P1): CẬP NHẬT TEST CŨ, VIẾT TEST V6 & ĐỒNG BỘ 5 FILE ZIP

### 6.1. Cập nhật các bài kiểm thử hiện có bị ảnh hưởng (Regression)
1. **`backend/src/test/java/com/doan/backend/DataSeederTest.java`**:
   - Cập nhật `assertEquals(17, thamSoRepo.count());` (tăng từ 13 lên 17 sau khi thêm `TS14`–`TS17`).
2. **`backend/src/test/java/com/doan/backend/AdminBaiDangTest.java`**:
   - Cập nhật kịch bản test theo quy tắc **Hậu kiểm**:
     - Tạo đơn hợp lệ → trạng thái là **`"Đã duyệt"`** ngay (không còn `"Chờ duyệt"`).
     - Admin gọi `PATCH /api/admin/bai-dang/{maBD}/duyet` với `ketQua = "Từ chối"` không có lý do → `400`.
     - Admin gọi gỡ bài vi phạm (`ketQua = "Từ chối"`, có lý do hợp lệ) trên bài `"Đã duyệt"` → `200`, chuyển sang `"Từ chối"`.
     - Admin thử gỡ bài đã `"Đã hủy"` → `400`.
3. **`backend/src/test/java/com/doan/backend/BaiDangServiceTest.java`** (kiểm tra dòng assert trạng thái sau `POST /api/bai-dang`):
   - Đổi kỳ vọng trạng thái mới tạo thành `"Đã duyệt"` nếu có assert `"Chờ duyệt"`.

### 6.2. Viết bộ Test tích hợp mới: `V6AutoPublishBoostAndChatOfferTest.java`
Kiểm chứng đầy đủ 5 kịch bản cốt lõi của V6:
1. **Đăng đơn lên bản tin ngay + Hậu kiểm:** Khách đăng đơn hợp lệ → `trangThai == "Đã duyệt"` và xuất hiện ngay trên `GET /api/ban-tin`; Admin gỡ bài vi phạm → báo giá liên quan chuyển sang `"Hết hạn"`.
2. **Gợi ý tăng giá & Tăng giá nhanh:** Đặt bài đăng có `ngayDang = now.minusMinutes(20)` → chạy `baiDangLifecycleScheduler.processOpenPosts()` → kiểm tra `daGoiYTangGia == true` và có thông báo `GOI_Y_TANG_GIA` cho khách; khách gọi `PATCH /api/bai-dang/{maBD}/tang-gia` → cập nhật `giaMongMuon`, tăng `soLanTangGia`, reset `daGoiYTangGia = false`; chặn giá vượt `giaMax` (`400`).
3. **Tự hủy đơn quá hạn:**
   - Đơn Giao nhanh 1h có `ngayDang = now.minusMinutes(50)` (`> TS15 = 45`) → chạy Scheduler → tự chuyển `"Đã hủy"`, báo giá `"Còn hiệu lực"` chuyển `"Hết hạn"`.
   - Đơn thường hẹn ngày mai (`thoiGianLay = now.plusDays(1)`, `ngayDang = now.minusHours(5)`) → chạy Scheduler → **KHÔNG** bị hủy oan!
4. **Điều chỉnh giá 2 chiều trong Chat 1-1:**
   - Khách gửi `POST /api/tin-nhan/de-xuat-gia` (giá hợp lệ) → sinh thẻ `PRICE_OFFER` (`Đang chờ`).
   - Khách tự bấm `ACCEPT` đề xuất của chính mình → bị chặn (`403`/`400`).
   - Tài xế gửi đề xuất phản hồi (`Counter-offer`) → thẻ cũ của khách tự đổi thành `"Đã thay thế"`.
   - Khách bấm `ACCEPT` thẻ của tài xế → `BaoGia.giaBao` tự động đổi đúng giá mới và sinh tin nhắn `PRICE_ACCEPTED`.
   - Đề xuất giá ngoài khung `PricingHelper` → bị chặn (`400`).
5. **Chạy toàn bộ Verification:**
   - Backend: `mvn clean test` — 100% PASS toàn bộ test cũ + mới.
   - Frontend: `npm.cmd run build` — `VITE_EXIT=0`, không lỗi biên dịch.
   - Đồng bộ lại 5 file zip chia nhóm (`pack_5_zips.py` — `100% PASS`).

---

## TÓM TẮT DANH SÁCH FILE DỰ KIẾN THAY ĐỔI (THEO PHÂN CÔNG NHÓM)

| Nhóm | File thay đổi / tạo mới |
|---|---|
| **Backend — Entity & Config** | `entity/BaiDang.java`, `entity/TinNhan.java`, `config/DataSeeder.java` |
| **Backend — Repository** | `repository/BaoGiaRepository.java` (nếu thiếu `countBy...`), `repository/TinNhanRepository.java` |
| **Backend — Service & Controller** | `service/BaiDangService.java`, `controller/BaiDangController.java`, `service/BanTinService.java`, `service/AdminBaiDangService.java`, `service/TinNhanService.java`, `controller/TinNhanController.java` |
| **Backend — Scheduler** | `scheduler/BaiDangLifecycleScheduler.java` *(tạo mới)* |
| **Frontend — API & Pages** | `api/baiDangApi.js`, `api/tinNhanApi.js`, `pages/customer/CustomerPostsPage.jsx`, `pages/customer/CustomerMyPostsPage.jsx`, `pages/driver/DriverFeedPage.jsx`, `pages/shared/ChatPage.jsx`, `pages/admin/AdminModerationPage.jsx` |
| **Backend — Tests** | `DataSeederTest.java`, `AdminBaiDangTest.java`, `BaiDangServiceTest.java`, `V6AutoPublishBoostAndChatOfferTest.java` *(tạo mới)* |
