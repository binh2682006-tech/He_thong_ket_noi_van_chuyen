# ĐẶC TẢ TỔNG THỂ DỰ ÁN: SÀN GIAO DỊCH VẬN TẢI & GIAO HÀNG ĐA PHƯƠNG TIỆN

*(Freight & Express Delivery Marketplace — Master Blueprint for Vibe Coding)*

## 1. Tổng quan sản phẩm (Product Vision)

* **Tên hệ thống:** Sàn giao dịch Vận tải & Giao hàng Đa phương tiện (hỗ trợ từ giao hàng nhanh nội thành bằng xe máy đến vận tải hàng hóa cồng kềnh bằng xe tải).

* **Nền tảng:** **Responsive Web Application (Mobile-First / PWA)**.

  * **Desktop (Admin & Chủ hàng doanh nghiệp):** Sidebar điều hướng, bảng dữ liệu (Data Table), bản đồ song song form nhập liệu.

  * **Mobile (Khách hàng & Tài xế):** Bottom Tab Bar, giao diện dạng thẻ (Card), thao tác một tay, tích hợp camera chụp ảnh giao hàng và GPS trình duyệt.

* **Mô hình kinh doanh:** Sàn trung gian không sở hữu phương tiện, kết nối **Chủ hàng (Khách hàng)** và **Tài xế độc lập**.

* **Cơ chế khớp đơn (Hybrid):**

  1. **Đấu giá cạnh tranh (Bidding — chủ yếu cho Xe tải/Đơn lớn):** Chủ hàng đăng bài → Tài xế xem đơn phù hợp tải trọng và gửi báo giá → Hai bên chat thương lượng → Chủ hàng chọn 1 tài xế.

  2. **Nhận đơn nhanh (Instant Accept — tối ưu cho Xe máy/Đơn nhỏ):** Chủ hàng nhập giá mong muốn (và tùy chọn *Giao nhanh 1 giờ*) → Tài xế bấm "Nhận đơn ngay" (hệ thống tự sinh 1 bản ghi `BAOGIA` khớp giá mong muốn để đồng nhất luồng dữ liệu).

* **Cơ chế thanh toán:** **Giữ tiền trung gian (Escrow 100%)**. Khách hàng thanh toán toàn bộ cước phí qua cổng thanh toán sau khi chốt tài xế. Hệ thống tạm giữ tiền, chỉ tự động trừ hoa hồng và giải ngân vào ví tài xế khi khách xác nhận nhận hàng (hoặc quá hạn 24h không có khiếu nại).

## 2. Tech Stack khuyến nghị cho Vibe Coding

* **Frontend & Backend:** Next.js (App Router) + TypeScript + Tailwind CSS + `shadcn/ui` + Lucide Icons.

* **Database & ORM:** PostgreSQL (Supabase / Neon) hoặc SQL Server + **Prisma ORM**.

* **Real-time (Chat & GPS):** Supabase Realtime hoặc Socket.io.

* **Bản đồ (Map & Tracking):** Leaflet + OpenStreetMap (miễn phí, không cần thẻ tín dụng).

* **Lưu trữ ảnh/giấy tờ:** Supabase Storage / Cloudinary / Local Upload (giới hạn 5MB/tệp: JPG, PNG, PDF).

* **Xác thực:** JWT / Session lưu trong `PHIENDANGNHAP`, mật khẩu băm bằng `bcryptjs` hoặc `argon2`.

## 3. Vai trò & Phân quyền (RBAC — 5 bảng động)

Hệ thống phân quyền động qua 5 bảng (`NHOMNGUOIDUNG`, `TAIKHOAN`, `NHOMCHUCNANG`, `CHUCNANG`, `PHANQUYEN`) với 3 nhóm người dùng chính:

1. **Khách hàng (Chủ hàng):**

   * Đăng ký/OTP, đăng nhập, quên mật khẩu, quản lý hồ sơ cá nhân.

   * Tạo, sửa, hủy bài đăng vận chuyển (chưa chốt tài xế).

   * Xem & so sánh báo giá, chat thương lượng 1-1 với từng tài xế, chọn tài xế.

   * Thanh toán cước phí trung gian (Escrow).

   * Theo dõi GPS thời gian thực, xác nhận nhận hàng, hủy chuyến, đánh giá tài xế, gửi khiếu nại, xem lịch sử giao dịch.

2. **Tài xế:**

   * Đăng ký/OTP, quản lý hồ sơ cá nhân.

   * Khai báo nhiều phương tiện (xe máy/xe tải) và tải giấy tờ xác minh (CCCD, GPLX, đăng ký xe, bảo hiểm, đăng kiểm nếu là xe tải).

   * Duyệt & lọc bản tin đơn hàng phù hợp tải trọng (chỉ mở khi Admin đã duyệt hồ sơ).

   * Gửi báo giá / Nhận đơn nhanh, chat thương lượng.

   * Thực hiện chuyến hàng (cập nhật tuần tự 5 trạng thái), phát tọa độ GPS, chụp ảnh giao hàng, hủy chuyến.

   * Quản lý ví (xem số dư, sao kê thu nhập) và tạo lệnh rút tiền về ngân hàng.

   * Đánh giá khách hàng, gửi khiếu nại.

3. **Admin (Quản trị viên):**

   * Duyệt / Từ chối hồ sơ tài xế và giấy tờ xe.

   * Kiểm duyệt bài đăng vận chuyển (chặn hàng cấm/vi phạm).

   * Xử lý khiếu nại và quyết định hoàn tiền (toàn bộ / một phần / từ chối).

   * Khóa / Mở khóa tài khoản người dùng (kèm lý do, tự động ghi nhật ký).

   * Đối soát giao dịch với cổng thanh toán (kỳ vọng chênh lệch = 0).

   * Xem và xuất báo cáo thống kê (PDF/Excel).

   * Cấu hình bảng tham số động (`THAMSO`) không cần sửa code.

## 4. Kiến trúc Cơ sở dữ liệu chuẩn hóa (36 bảng)

> **Các bản vá & mở rộng so với thiết kế gốc:**
>
> 1. **Vá lỗi bảng `TINNHAN`:** Thêm `MaBG` (nullable) và `MaNguoiNhan` để tách biệt luồng chat 1-1 giữa Chủ hàng và từng Tài xế.
>
> 2. **Mở rộng xe máy:** Thêm hạng bằng lái `A1`, `A2` vào `HANGGPLX`; thêm `Xe máy` vào `LOAIXE`; cho phép `XE.HanDangKiem` nhận giá trị `NULL` (vì xe máy không có đăng kiểm).
>
> 3. **Chuẩn hóa đơn vị:** Mọi khối lượng (`KhoiLuongKg`, `TaiTrongKg`) lưu bằng **kg** (UI tự quy đổi sang Tấn nếu $\ge 1000\text{ kg}$).
>
> 4. **Dịch vụ giao nhanh đơn nhỏ:** Thêm `GiaoNhanh` (Boolean) và `PhiDichVuThem` (Decimal) vào `BAIDANG`.

### 4.1. Nhóm Tài khoản & Phân quyền (7 bảng)

* `NHOMNGUOIDUNG(MaNhom [PK], TenNhom [UNIQUE], MoTa)`

* `TAIKHOAN(MaTK [PK], MaNhom [FK], HoTen, SDT [UNIQUE, 10 số], Email [UNIQUE], MatKhauHash, Avatar, DiaChi, TrangThai ['Hoạt động' | 'Bị khóa'], LyDoKhoa, NgayTao)`

* `OTP(MaOTP [PK], MaTK [FK], MaXacThuc [6 số], MucDich, HetHanLuc, SoLanSai)`

* `PHIENDANGNHAP(MaPhien [PK], MaTK [FK], Token [UNIQUE], HetHanLuc)`

* `NHOMCHUCNANG(MaNhomCN [PK], TenNhomCN)`

* `CHUCNANG(MaCN [PK], MaNhomCN [FK], TenCN, Url, HienThiMenu, ThuTu)`

* `PHANQUYEN(MaNhom [PK, FK], MaCN [PK, FK], Xem, Them, Sua, Xoa)`

### 4.2. Nhóm Tài xế & Phương tiện (3 bảng)

* `TAIXE(MaTX [PK, FK -> TAIKHOAN], NgaySinh, CCCD [UNIQUE, 12 số], SoGPLX [UNIQUE], MaHang [FK -> HANGGPLX], NgayHetHanGPLX, TrangThaiDuyet ['Chờ duyệt' | 'Đã duyệt' | 'Từ chối'], NguoiDuyet [FK], NgayDuyet, LyDoTuChoi)`

* `XE(BienSo [PK], MaTX [FK -> TAIXE], MaLoaiXe [FK -> LOAIXE], TaiTrongKg [>0], KichThuoc, HanDangKiem [NULLABLE cho xe máy], HanBaoHiem)`

* `GIAYTO(MaGT [PK], MaTX [FK], BienSo [FK, NULLABLE], LoaiGT, DuongDan)`

### 4.3. Nhóm Bài đăng & Đấu giá (4 bảng)

* `BAIDANG(MaBD [PK], MaKH [FK], MaLoaiHang [FK], MaLoaiXe [FK], TieuDe, DiemLay, DiemGiao, ToaDoLay, ToaDoGiao, KhoiLuongKg [>0], KichThuoc, ThoiGianLay, GiaMongMuon, GiaoNhanh [BIT, default 0], PhiDichVuThem [default 0], NguoiNhan, SDTNguoiNhan, GhiChu, TrangThai ['Chờ duyệt' | 'Đã duyệt' | 'Từ chối' | 'Đã chọn tài xế' | 'Đã hủy'], NguoiDuyet [FK], LyDoTuChoi, NgayDang)`

* `ANH_BAIDANG(MaAnh [PK], MaBD [FK], DuongDan)`

* `BAOGIA(MaBG [PK], MaBD [FK], MaTX [FK], BienSo [FK], GiaBao [>0], TGLayDuKien, TGGiaoDuKien [> TGLayDuKien], HieuLucDen, GhiChu, TrangThai ['Còn hiệu lực' | 'Được chọn' | 'Hết hạn' | 'Rút lại'])`

  * *Ràng buộc:* Unique filtered index trên `(MaBD, MaTX)` khi `TrangThai = 'Còn hiệu lực'`.

* `TINNHAN(MaTN [PK], MaBD [FK], MaBG [FK, NULLABLE], MaNguoiGui [FK], MaNguoiNhan [FK], NoiDung, ThoiGian)`

### 4.4. Nhóm Chuyến hàng & Định vị (5 bảng)

* `CHUYEN(MaChuyen [PK], MaBG [UNIQUE, FK], MaTT [FK -> TRANGTHAI_CHUYEN], ThoiGianBatDau, TGGiaoThucTe, TinhTrangHang ['Nguyên vẹn' | 'Hư hỏng' | 'Thiếu hàng'], MoTaSuCo, KhachDaNhan [BIT], TGXacNhanNhan)`

* `LICHSU_TRANGTHAI(MaLS [PK], MaChuyen [FK], MaTT [FK], ThoiGian)`

* `VITRI(MaVT [PK], MaChuyen [FK], KinhDo, ViDo, ThoiGian)`

* `ANH_GIAO(MaAnh [PK], MaChuyen [FK], DuongDan)`

* `HUYCHUYEN(MaChuyen [PK, FK], NguoiHuy [FK], LyDo, ThoiGianHuy, PhiHuy [default 0])`

### 4.5. Nhóm Thanh toán & Ví (4 bảng)

* `GIAODICH(MaGD [PK], MaChuyen [FK], MaGDCong, SoTien [>0], PhuongThuc, TrangThai ['Chờ thanh toán' | 'Đang giữ trung gian' | 'Thất bại' | 'Đã giải ngân' | 'Đã hoàn tiền'], ThoiGian, HoaHong, TienGiaiNgan)`

* `VI(MaTK [PK, FK], SoDu [>=0])`

* `GIAODICH_VI(MaGDV [PK], MaTK [FK -> VI], MaChuyen [FK, NULLABLE], MaLoaiGD [FK -> LOAIGDVI], SoTien [>0], SoDuSau, NoiDung, ThoiGian)`

* `RUTTIEN(MaRT [PK], MaTK [FK -> VI], MaNH [FK -> NGANHANG], SoTaiKhoan, TenChuTK, SoTien [>0], TrangThai ['Chờ xử lý' | 'Hoàn tất' | 'Từ chối'], ThoiGianYC)`

### 4.6. Nhóm Đánh giá & Khiếu nại (3 bảng)

* `DANHGIA(MaDG [PK], MaChuyen [FK], NguoiDanhGia [FK], NguoiDuocDG [FK], SoSao [1..5], NhanXet, ThoiGian)`

  * *Ràng buộc:* `UNIQUE(MaChuyen, NguoiDanhGia)`.

* `KHIEUNAI(MaKN [PK], MaChuyen [FK], NguoiGui [FK], MaLoaiKN [FK], NoiDung [20..1000 ký tự], DeNghi, ThoiGianGui, KetQua ['Chấp nhận' | 'Từ chối'], SoTienHoan, GhiChuXL, NguoiXL [FK], ThoiGianXL)`

* `BANGCHUNG_KN(MaBC [PK], MaKN [FK], DuongDan)`

### 4.7. Nhóm Hệ thống (3 bảng)

* `THONGBAO(MaTB [PK], MaTK [FK], LoaiSuKien, Kenh ['Ứng dụng' | 'Email' | 'SMS'], NoiDung, DaDoc [BIT], ThoiGian)`

* `NHATKY(MaNK [PK], MaTK [FK], HanhDong, DoiTuong, MaDoiTuong, ChiTiet, ThoiGian)`

* `THAMSO(MaTS [PK], GiaTri [DECIMAL], GhiChu)`

### 4.8. Nhóm Danh mục tiến hóa (7 bảng)

* `HANGGPLX(MaHang [PK], TenHang)` — Seed: `A1`, `A2`, `B2`, `C`.

* `LOAIXE(MaLoaiXe [PK], TenLoaiXe, MaHangYeuCau [FK -> HANGGPLX])` — Seed: `Xe máy` (A1), `Xe tải nhỏ` (B2), `Xe bán tải` (B2), `Xe tải thùng` (C), `Xe tải lớn` (C).

* `LOAIHANG(MaLoaiHang [PK], TenLoaiHang, LaHangCam [BIT])` — Seed: Hàng tiêu dùng (0), Vật liệu (0), Đồ nội thất (0), Tài liệu/Bưu phẩm (0), Hàng cấm (1).

* `TRANGTHAI_CHUYEN(MaTT [PK], TenTT, ThuTu [UNIQUE])` — Seed: 1–5.

* `LOAIKHIEUNAI(MaLoaiKN [PK], TenLoaiKN)`

* `NGANHANG(MaNH [PK], TenNH)`

* `LOAIGDVI(MaLoaiGD [PK], TenLoaiGD, Dau [+1 | -1])` — Seed: `Giải ngân` (+1), `Rút tiền` (-1), `Hoàn tiền` (+1), `Phí hủy nhận được` (+1).

## 5. Bảng Tham số cấu hình động (`THAMSO`)

Mọi công thức tính toán đều đọc từ bảng này và **lưu cứng số tiền đã tính** vào `GIAODICH` / `HUYCHUYEN` tại thời điểm phát sinh để việc đổi cấu hình sau này không làm lệch dữ liệu cũ.

| MaTS | Giá trị mặc định | Ý nghĩa | Quy định | 
| ----- | ----- | ----- | ----- | 
| `TS01` | `10` | Tỷ lệ hoa hồng nền tảng (%) | QĐ8 | 
| `TS02` | `20` | Phí hủy khi khách hủy sau khi chuyến bắt đầu (% cước) | QĐ6 | 
| `TS03` | `24` | Hạn khách xác nhận nhận hàng trước khi tự động xác nhận (giờ) | QĐ5 | 
| `TS04` | `24` | Hạn gửi khiếu nại tính từ khi tài xế báo đã giao (giờ) | QĐ10 | 
| `TS05` | `3` | Thời hạn Admin xử lý khiếu nại (ngày làm việc) | QĐ10 | 
| `TS06` | `100000` | Số tiền rút tối thiểu mỗi lần (VNĐ) | QĐ9 | 
| `TS07` | `5` | Hiệu lực mã OTP (phút) | QĐ1 | 
| `TS08` | `3` | Số lần nhập sai OTP tối đa | QĐ1 | 
| `TS09` | `24` | Hiệu lực mặc định của báo giá (giờ) | QĐ4 | 
| `TS10` | `18` | Tuổi tối thiểu của tài xế (năm) | QĐ2 | 
| `TS11` | `3` | Số lần tài xế hủy chuyến bị khóa tạm thời | QĐ6 | 
| `TS12` | `30` | Khoảng ngày tính số lần hủy chuyến | QĐ6 | 
| `TS13` | `8` | Độ dài mật khẩu tối thiểu (ký tự) | QĐ1 | 

## 6. Luồng nghiệp vụ & Máy trạng thái (State Machines)

### 6.1. Vòng đời Bài đăng (`BAIDANG.TrangThai`)

`Chờ duyệt` $\xrightarrow{\text{Admin duyệt}}$ `Đã duyệt` $\xrightarrow{\text{Khách chọn 1 báo giá}}$ `Đã chọn tài xế`

* Nhánh phụ: `Chờ duyệt` $\rightarrow$ `Từ chối` (bắt buộc có `LyDoTuChoi`).

* Nhánh hủy: `Chờ duyệt` / `Đã duyệt` $\rightarrow$ `Đã hủy` (chỉ cho phép sửa/hủy khi chưa chọn tài xế).

### 6.2. Vòng đời Chuyến hàng (`TRANGTHAI_CHUYEN.ThuTu`)

Bắt buộc đi tuần tự (`ThuTu_moi = ThuTu_hien_tai + 1`), mỗi lần chuyển đều ghi vào `LICHSU_TRANGTHAI`:

1. **`Đã chọn tài xế` (1):** Sinh ra khi khách chọn báo giá. Khách phải thanh toán Escrow thành công mới mở khóa nút "Bắt đầu chuyến" cho tài xế.

2. **`Đang đến lấy hàng` (2):** Tài xế nhấn "Bắt đầu chuyến", hệ thống ghi `ThoiGianBatDau` và bắt đầu nhận tọa độ GPS vào `VITRI`.

3. **`Đang vận chuyển` (3):** Tài xế đã lấy hàng và di chuyển tới điểm giao.

4. **`Đã giao` (4):** Tài xế chụp ảnh giao hàng (`ANH_GIAO`), chọn `TinhTrangHang` (nếu hư hỏng/thiếu phải nhập `MoTaSuCo`), ghi `TGGiaoThucTe`. Bắt đầu đếm ngược 24h (`TS03`).

5. **`Hoàn thành` (5):** Khách xác nhận nhận hàng (hoặc hết 24h tự động xác nhận) và không có khiếu nại đang mở. Kích hoạt giải ngân và mở quyền đánh giá 2 chiều.

### 6.3. Luồng tiền trung gian (Escrow Money Flow)

1. **Thanh toán (Thu hộ):**

   * `TongTien = BAOGIA.GiaBao + BAIDANG.PhiDichVuThem`

   * Khách thanh toán qua cổng thanh toán → `GIAODICH.TrangThai = 'Đang giữ trung gian'`.

2. **Giải ngân (Khi chuyến đạt bước 5 và không có khiếu nại):**

   * $\text{HoaHong} = \text{TongTien} \times \frac{\text{TS01}}{100}$

   * $\text{TienGiaiNgan} = \text{TongTien} - \text{HoaHong}$

   * Cập nhật `GIAODICH.TrangThai = 'Đã giải ngân'`, cộng `TienGiaiNgan` vào `VI.SoDu` của tài xế và ghi `GIAODICH_VI` (loại `Giải ngân`).

3. **Hủy chuyến (QĐ6):**

   * **Khách hủy ở bước 1 (chưa bắt đầu):** `PhiHuy = 0`, hoàn 100% tiền cho khách (`GIAODICH.TrangThai = 'Đã hoàn tiền'`).

   * **Khách hủy ở bước 2–3 (đã bắt đầu):** $\text{PhiHuy} = \text{TongTien} \times \frac{\text{TS02}}{100}$. Chuyển `PhiHuy` vào ví tài xế, hoàn phần còn lại cho khách.

   * **Tài xế hủy:** Hoàn 100% cho khách, ghi `HUYCHUYEN`. Kiểm tra số lần tài xế hủy trong `TS12` (30 ngày): nếu $\ge \text{TS11}$ (3 lần) → tự động đổi `TAIKHOAN.TrangThai = 'Bị khóa'` và ghi `NHATKY`.

4. **Khiếu nại (QĐ10):**

   * Gửi trong vòng `TS04` (24h) từ lúc tài xế báo `Đã giao` → **Đóng băng giải ngân**.

   * Admin xử lý:

     * *Chấp nhận:* Hoàn `SoTienHoan` ($\le \text{TongTien}$) cho khách; nếu hoàn một phần thì phần còn lại (sau trừ hoa hồng) giải ngân cho tài xế.

     * *Từ chối:* Bắt buộc nhập `GhiChuXL`, mở khóa giải ngân cho tài xế.

## 7. Quy tắc kiểm tra bắt buộc (Validation Rules)

* **QĐ1 (Tài khoản):** SĐT 10 số & Email không trùng; mật khẩu $\ge 8$ ký tự gồm cả chữ và số; OTP 6 số, hạn 5 phút, sai tối đa 3 lần.

* **QĐ2 (Tài xế & Xe):** Đủ 18 tuổi; CCCD 12 số và Số GPLX không trùng; hạng GPLX phải đáp ứng `LOAIXE.MaHangYeuCau`; giấy tờ còn hạn; chỉ được duyệt bản tin và báo giá khi `TAIXE.TrangThaiDuyet = 'Đã duyệt'`.

* **QĐ3 (Bài đăng):** `DiemLay != DiemGiao`; `KhoiLuongKg > 0`; `ThoiGianLay > NOW()`; chặn tuyệt đối `LOAIHANG.LaHangCam = 1`.

* **QĐ4 (Báo giá):** Mỗi tài xế chỉ có tối đa 1 báo giá `Còn hiệu lực` trên 1 bài đăng; xe chọn báo giá phải thỏa `XE.TaiTrongKg >= BAIDANG.KhoiLuongKg`; `TGGiaoDuKien > TGLayDuKien`.

* **QĐ9 (Rút tiền):** `SoTien >= TS06` (100.000đ) và `SoTien <= VI.SoDu`; `TenChuTK` phải khớp tên tài xế.

* **QĐ11 (Đánh giá):** Chỉ mở khi chuyến `Hoàn thành`; mỗi bên đánh giá đúng 1 lần (1–5 sao).

## 8. Bản đồ Màn hình & UI/UX Responsive (MH01 – MH14)

| Mã MH | Tên màn hình | Đối tượng | Chức năng & Thành phần UI chính | 
| ----- | ----- | ----- | ----- | 
| **MH01** | Đăng nhập & Trang chính | Tất cả | Form SĐT/Email + Mật khẩu, link Đăng ký/Quên MK; điều hướng động theo vai trò (Sidebar Desktop / Bottom Bar Mobile). | 
| **MH02** | Đăng ký & Xác thực OTP | Khách, Tài xế | Chọn vai trò, nhập BM1, màn hình nhập 6 số OTP đếm ngược 5 phút, luồng Quên mật khẩu. | 
| **MH03** | Hồ sơ cá nhân & Thông báo | Tất cả | Cập nhật Avatar, Địa chỉ, đổi mật khẩu; chuông thông báo real-time (đánh dấu đã đọc). | 
| **MH04** | Hồ sơ Tài xế & Quản lý Xe | Tài xế | Nhập thông tin CCCD/GPLX, thêm nhiều xe (Xe máy / Xe tải), upload giấy tờ, xem trạng thái duyệt của Admin. | 
| **MH05** | Tạo & Quản lý Bài đăng | Khách hàng | Form chọn tuyến đường kèm bản đồ Leaflet, chọn loại xe (Xe máy $\le 30\text{kg}$ hoặc Xe tải), khối lượng (kg), tùy chọn *Giao nhanh*, upload ảnh hàng; danh sách bài đăng theo tab trạng thái (sửa/hủy). | 
| **MH06** | Duyệt hồ sơ & Kiểm duyệt bài | Admin | Hàng đợi duyệt tài xế (xem ảnh CCCD/GPLX/xe) và duyệt bài đăng; nút Duyệt / Từ chối (nhập lý do), tự ghi `NHATKY`. | 
| **MH07** | Bản tin & Lọc đơn phù hợp | Tài xế (Đã duyệt) | Chỉ hiển thị bài `Đã duyệt` có `KhoiLuongKg <= TaiTrongKg` của xe tài xế; bộ lọc khu vực, loại xe, thời gian; nút "Gửi báo giá" hoặc "Nhận đơn nhanh". | 
| **MH08** | Gửi báo giá & So sánh báo giá | Tài xế, Khách | Tài xế chọn xe và nhập giá/thời gian dự kiến; Khách xem bảng so sánh các báo giá kèm số sao đánh giá tài xế, nút "Chọn tài xế". | 
| **MH09** | Chat thương lượng 1-1 | Khách, Tài xế | Khung chat real-time gắn theo `(MaBD, MaBG, MaNguoiNhan)`, tách biệt từng tài xế. | 
| **MH10** | Theo dõi & Thực hiện chuyến | Khách, Tài xế | Bản đồ GPS hiển thị vị trí tài xế, thanh tiến trình 5 bước, nút thao tác theo vai trò (Bắt đầu, Cập nhật bước, Upload ảnh giao, Xác nhận nhận hàng, Hủy chuyến). | 
| **MH11** | Thanh toán Escrow | Khách hàng | Tóm tắt cước phí + phí giao nhanh, chọn phương thức thanh toán (Mock VNPay/MoMo/QR), xác nhận giữ tiền trung gian. | 
| **MH12** | Ví tài xế & Rút tiền | Tài xế | Hiển thị số dư khả dụng, biểu đồ thu nhập, bảng sao kê `GIAODICH_VI`, form tạo lệnh rút tiền (`RUTTIEN`). | 
| **MH13** | Đánh giá & Khiếu nại | Khách, Tài xế, Admin | Modal đánh giá 1–5 sao; form gửi khiếu nại kèm ảnh bằng chứng; giao diện Admin duyệt hoàn tiền/từ chối khiếu nại. | 
| **MH14** | Quản trị, Báo cáo, Đối soát & Tham số | Admin | Khóa/mở tài khoản kèm lý do; báo cáo thống kê theo kỳ (xuất Excel/PDF); bảng đối soát hệ thống vs. cổng thanh toán; bảng chỉnh sửa trực tiếp 13 tham số `THAMSO`. | 

## 9. Lộ trình Vibe Coding theo từng Phase (Build Order)

Khi đưa tài liệu này vào công cụ AI coding (Cursor, Windsurf, Bolt, v.v.), hãy yêu cầu AI xây dựng tuần tự theo 6 Phase sau để tránh lỗi chéo:

1. **Phase 1 — Foundation & Database:**

   * Khởi tạo dự án Next.js + Tailwind + `shadcn/ui` + Prisma.

   * Tạo đầy đủ schema cho các bảng ở Mục 4 và viết file `seed.ts` nạp sẵn danh mục (`HANGGPLX` A1–C, `LOAIXE` Xe máy–Xe tải lớn, `LOAIHANG`, `TRANGTHAI_CHUYEN`, `THAMSO`) cùng 3 tài khoản demo (1 Khách hàng, 1 Tài xế đã duyệt sở hữu cả 1 xe máy và 1 xe tải, 1 Admin).

2. **Phase 2 — Auth & Responsive Shell:**

   * Xây dựng MH01, MH02, MH03 (mock OTP `123456` ở môi trường dev).

   * Xây dựng Layout Responsive: Sidebar trên Desktop, Bottom Tab Bar trên Mobile, tự động ẩn/hiện menu theo `PHANQUYEN`.

3. **Phase 3 — Marketplace Core (Đăng bài → Duyệt → Báo giá → Chat):**

   * Xây dựng MH04, MH05 (tích hợp bản đồ Leaflet chọn điểm đi/đến), MH06 (Admin duyệt bài/tài xế), MH07 (lọc đơn theo tải trọng), MH08 (Báo giá / Nhận đơn nhanh), MH09 (Chat 1-1).

4. **Phase 4 — Escrow & Execution (Thanh toán → Chuyến hàng → GPS):**

   * Xây dựng MH11 (Mock Payment Gateway chuyển trạng thái sang `Đang giữ trung gian`).

   * Xây dựng MH10: cập nhật tuần tự 5 trạng thái, nút mô phỏng di chuyển GPS trên bản đồ Leaflet, upload ảnh giao hàng, xác nhận nhận hàng và tự động tính hoa hồng 10% cộng vào ví tài xế.

5. **Phase 5 — Wallet, Cancel, Rating & Dispute:**

   * Xây dựng MH12 (Ví, sao kê, rút tiền), logic hủy chuyến theo QĐ6 (tự động khóa tài xế nếu hủy $\ge 3$ lần/30 ngày), MH13 (Đánh giá 2 chiều & Khiếu nại hoàn tiền).

6. **Phase 6 — Admin Operations:**

   * Xây dựng MH14: Khóa/mở tài khoản kèm `NHATKY`, Dashboard thống kê, bảng đối soát tài chính, và form chỉnh sửa trực tiếp bảng `THAMSO`.