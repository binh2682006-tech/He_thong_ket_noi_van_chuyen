# KẾ HOẠCH TẠO 5 GÓI ZIP CHIA THÀNH VIÊN — VÒNG 2 (V8)

## 1. Bối cảnh và nguyên tắc

- 5 gói zip hiện có trong `thông tin/Goi_chia_code_5_thanh_vien/` (tạo 23/12, 11:41) là ảnh chụp mã nguồn **trước khi làm V8**. Chúng chia đủ 259 file, không trùng file nào giữa 5 thành viên:
  - TV1: 116 file
  - TV2: 34 file
  - TV3: 44 file
  - TV4: 41 file
  - TV5: 24 file
- V8 đã sửa **18 file** (17 file nghiệp vụ + 1 file test). Mỗi file đã có đúng một chủ sở hữu theo bảng phân công 5 thành viên. V8 **không thêm file mới, không xóa file**.
- Gói mới là **Vòng 2 — V8**: giữ nguyên danh sách file và đường dẫn như gói cũ của cùng thành viên, chỉ thay nội dung các file bằng bản mới nhất trong repo hiện tại.
- Lấy đủ file như gói cũ (không chỉ các file đã sửa) để thành viên chỉ cần giải nén đè lên thư mục dự án là đồng bộ xong, không sót file nào của vòng 1. Đã đối chiếu: các file không sửa trong gói mới giống hệt gói cũ.
- **Không** đóng gói `thông tin/KE_HOACH_KHAC_PHUC_LOI_V8.md` vì 5 gói cũ đều không chứa thư mục `thông tin/`; tài liệu này gửi kèm riêng (hoặc Trưởng nhóm giữ).
- Không sửa 5 file zip cũ. Gói mới đặt cạnh gói cũ, cùng thư mục `thông tin/Goi_chia_code_5_thanh_vien/`. Thư mục này đã được `.gitignore` bỏ qua `*.zip` nên zip không vào git.

## 2. Tên gói và thứ tự

Quy ước: tên gói cũ + hậu tố `_V8`.

| Thứ tự | Tên gói mới | Thành viên | Số file | Số file V8 sửa |
|---|---|---|---|---|
| 1 | `TV1_HaTang_Auth_HoSoXe_V8.zip` | TV1 — Trưởng nhóm: hạ tầng, xác thực, hồ sơ/xe | 116 | 1 (+1 `.gitignore` đồng bộ) |
| 2 | `TV2_DatDon_BanTin_BaoGia_V8.zip` | TV2 — Đặt đơn, bản tin, báo giá | 34 | 5 |
| 3 | `TV3_ChuyenHang_GPS_Chat_ThongBao_V8.zip` | TV3 — Chuyến hàng, GPS, chat, thông báo | 44 | 3 |
| 4 | `TV4_TaiChinh_Vi_DanhGia_KhieuNai_V8.zip` | TV4 — Tài chính, ví, đánh giá, khiếu nại | 41 | 6 |
| 5 | `TV5_Admin_KiemDuyet_BaoCao_ThamSo_V8.zip` | TV5 — Admin, kiểm duyệt, báo cáo, tham số | 24 | 3 |

Thứ tự 1 → 2 → 3 → 4 → 5 là thứ tự **tạo gói, gửi và commit**:
- Giữ đúng thứ tự kế thừa 5 gói vòng 1 và luồng nghiệp vụ: nền tảng → đơn hàng → chuyến hàng → thanh toán/khiếu nại → admin.
- Mỗi lần commit của một thành viên đều làm backend compile được và test cũ vẫn đạt, vì các file V8 không phụ thuộc chéo giữa các thành viên. Riêng TV4 chứa test mới và fix gốc nhưng test chỉ gọi controller/service của chính TV4 (`DanhGiaKhieuNaiController`, `KhieuNaiService`), nên commit riêng TV4 vẫn xanh.

## 3. Nội dung từng gói

### Gói 1 — `TV1_HaTang_Auth_HoSoXe_V8.zip`
Danh sách file: giữ đủ 116 file như `TV1_HaTang_Auth_HoSoXe.zip`.
File V8 đã sửa:
- `backend/src/main/java/com/doan/backend/service/TaiXeService.java`: thêm `@Transactional(readOnly = true)` cho `getHoSo`, `getDanhSachXe`, `getDanhSachGiayTo`.
- `.gitignore`: gói TV1 cũ còn bản cũ hơn repo (thiếu `frontend/dist/`, `backend/target/`, các thư mục uploads, `.freebuff/`, dòng bỏ qua zip thành viên). Đưa bản hiện tại của repo vào gói mới để gói khớp repo. Đây là file của TV1 nên không ảnh hưởng thành viên khác.
- Các file còn lại (gồm `App.jsx`) không đổi.

Gợi ý commit: `V8 TV1: bổ sung @Transactional cho TaiXeService, đồng bộ .gitignore`

### Gói 2 — `TV2_DatDon_BanTin_BaoGia_V8.zip`
Danh sách file: giữ đủ 34 file như `TV2_DatDon_BanTin_BaoGia.zip`.
File V8 đã sửa:
- `backend/src/main/java/com/doan/backend/service/BaiDangService.java`: `@Transactional(readOnly = true)` cho `getBaiDangCuaToi`, `getChiTiet`.
- `backend/src/main/java/com/doan/backend/service/BanTinService.java`: thêm import `Transactional`; gắn `@Transactional(readOnly = true)` cho `getBanTinPhuHop`.
- `backend/src/main/java/com/doan/backend/service/BaoGiaService.java`: gắn cho `getBaoGiaCuaToi`, `getBaoGiaTheoBaiDang`.
- `frontend/src/pages/customer/CustomerMyPostsPage.jsx`: 3 tab `Đang đợi | Đã hoàn thành | Đã hủy` có bộ đếm (mặc định `Đang đợi`); bộ lọc con trong `Đang đợi` 4 mức `Tất cả đang đợi | Chờ báo giá | Đã có báo giá chờ chốt | Đã chọn tài xế`; thông báo rỗng theo từng tab; tab `Đã hủy` hiện lý do hủy/từ chối (có chuỗi dự phòng nếu `lyDoTuChoi` trống, gồm cả `Từ chối`) và nút "Đăng lại đơn tương tự".
- `frontend/src/pages/driver/DriverFeedPage.jsx`: câu rỗng mới "Hiện chưa có đơn hàng phù hợp với loại xe, tải trọng và các xe đủ giấy tờ đã duyệt của bạn."

Gợi ý commit: `V8 TV2: chia tab đơn đăng, bổ sung readOnly cho BanTin/BaoGia`

### Gói 3 — `TV3_ChuyenHang_GPS_Chat_ThongBao_V8.zip`
Danh sách file: giữ đủ 44 file như `TV3_ChuyenHang_GPS_Chat_ThongBao.zip`.
File V8 đã sửa:
- `backend/src/main/java/com/doan/backend/service/ChuyenService.java`: `@Transactional(readOnly = true)` cho `getChuyenCuaToi`, `getChuyenDangChayCuaTaiXe`, `getChiTiet`.
- `frontend/src/components/NotificationBell.jsx`: thêm route tĩnh `DUYET_GIAY_TO`, `TU_CHOI_GIAY_TO` → `/driver/profile`; `GOI_Y_TANG_GIA`, `TU_HUY_BAI_DANG`, `TU_CHOI_BAI_DANG`, `GO_BAI_VI_PHAM` → `/customer/my-posts`; `TANG_GIA_BAI_DANG` → `/driver/feed`; `DE_XUAT_DIEU_CHINH_GIA`, `CHAP_NHAN_DIEU_CHINH_GIA`, `TU_CHOI_DIEU_CHINH_GIA` → `/chat`; `BAO_GIA_HET_HAN` → `/quotes`. Các route này đã có sẵn trong `App.jsx`.
- `frontend/src/pages/shared/TripTrackingPage.jsx`: 2 tab `Đơn hiện tại (N)` (mặc định) | `Các đơn đã qua (N)`; URL `?maChuyen=` tự bật đúng tab; tab rỗng thì `selectedId = null`, không tự lấy đơn đã qua hiển thị; tab hiện tại rỗng hiện "Hiện chưa có đơn"; khung phải hiện thẻ rỗng kèm nút dẫn tới `/driver/feed` (tài xế) hoặc `/customer/my-posts` + `/customer/posts` (khách).
- Các file còn lại không đổi.

Gợi ý commit: `V8 TV3: chia tab chuyến đang chạy, bổ sung route thông báo, readOnly ChuyenService`

### Gói 4 — `TV4_TaiChinh_Vi_DanhGia_KhieuNai_V8.zip`
Danh sách file: giữ đủ 41 file như `TV4_TaiChinh_Vi_DanhGia_KhieuNai.zip`.
File V8 đã sửa:
- `backend/src/main/java/com/doan/backend/repository/KhieuNaiRepository.java`: thêm query `findRelatedByUser` (lọc theo người gửi, khách hàng của chuyến, tài xế của chuyến; sắp xếp `thoiGianGui DESC`).
- `backend/src/main/java/com/doan/backend/service/KhieuNaiService.java`: `@Transactional(readOnly = true)` cho `getDanhSachKhieuNai`, `getChiTiet`; user thường dùng `findRelatedByUser` thay cho `findByNguoiGui_MaTK...`; Admin vẫn dùng `findAllByOrderByThoiGianGuiDesc`.
- `backend/src/test/java/com/doan/backend/DanhGiaKhieuNaiTest.java`: thêm test `adminAndRelatedDriverShouldLoadDisputeListBeforeAndAfterProcessing`.
- `frontend/src/pages/shared/RatingDisputePage.jsx`: nhãn chọn chuyến mới `${tieuDe} — Chuyến #${maChuyen} (${nhanVat})`; khung tóm tắt chuyến `ChuyenTomTat` dưới 2 ô select; `useEffect` deps `[user?.maTK, isAdmin]`; báo lỗi khi `dsRes`/`ratingRes` rejected kèm nút Tải lại; bộ lọc Admin gộp trong dãy nút hiện có: `Tất cả (n) | Chờ xử lý (n) | Đã xử lý (n)` + 1 dòng cảnh báo nhỏ khi `pendingCount > 0`.
- `frontend/src/pages/customer/EscrowPaymentPage.jsx`: 2 tab `Chuyến cần thanh toán (N)` (mặc định) | `Chuyến đã thanh toán (N)` (các chuyến `!canPay(t)`), thông báo rỗng riêng.
- `frontend/src/pages/driver/DriverWalletPage.jsx`: đổi mức rút tối thiểu 50.000 → 100.000 đồng (validation, thông báo lỗi, `min`, placeholder).
- Các file còn lại không đổi.

Gợi ý commit: `V8 TV4: sửa lỗi Admin xem khiếu nại, chia tab Escrow, đồng bộ hạn mức rút tiền`

### Gói 5 — `TV5_Admin_KiemDuyet_BaoCao_ThamSo_V8.zip`
Danh sách file: giữ đủ 24 file như `TV5_Admin_KiemDuyet_BaoCao_ThamSo.zip`.
File V8 đã sửa:
- `backend/src/main/java/com/doan/backend/service/AdminBaiDangService.java`: `@Transactional(readOnly = true)` cho `getDanhSachBaiDang`.
- `backend/src/main/java/com/doan/backend/service/AdminTaiXeService.java`: gắn cho `getDanhSachTaiXe`, `getChiTietHoSo`.
- `backend/src/main/java/com/doan/backend/service/AdminSystemService.java`: gắn cho `getDanhSachTaiKhoan`, `traCuuNhatKy`, `getAllThamSo`, `doiSoatGiaoDich`, `thongKeChuyenBiPhat`.
- Các file còn lại không đổi.

Gợi ý commit: `V8 TV5: bổ sung readOnly cho các hàm đọc của Admin`

## 4. Các bước thực hiện

1. **Chốt trạng thái nguồn**: xác nhận working tree đúng 18 file V8 + tài liệu V8; không có thay đổi lạ khác. Nếu có sửa thêm sau thời điểm này thì chạy lại test/build trước khi đóng gói.
2. **Tạo gói theo thứ tự TV1 → TV5**: với mỗi gói, đọc danh sách file từ gói cũ cùng thành viên rồi ghi gói mới `_V8` với nội dung file lấy từ repo hiện tại (giữ nguyên đường dẫn tương đối). Không ghi đè hay sửa 5 gói cũ. Có thể dùng một script Python `zipfile` nhỏ để làm việc này.
3. **Kiểm tra gói mới**:
   - Giải nén thử từng gói ra thư mục tạm và so từng file với repo: phải giống 100%.
   - Đúng số lượng file: 116 / 34 / 44 / 41 / 24; tổng 259 file, không trùng file giữa 5 gói.
   - Xác nhận mỗi gói có đúng danh sách file V8 của thành viên đó như mục 3, không chứa file V8 của người khác.
   - Ghi SHA-256 của 5 gói mới để đối chiếu khi gửi.
4. **Gửi theo thứ tự 1 → 5**: mỗi thành viên chỉ nhận gói của mình. Hướng dẫn: giải nén đè vào thư mục dự án, kiểm tra nhanh (`git status` chỉ thấy file của mình), rồi commit bằng gợi ý ở mục 3, đúng lượt TV1 → TV2 → TV3 → TV4 → TV5.
5. **Chốt sau khi commit**: Trưởng nhóm kiểm `git log` đúng 5 commit theo thứ tự; chạy lại kiểm thử backend (`mvn test`, kỳ vọng 49/49 PASS) và build frontend (`npm.cmd run build`) trên mã đã nhận; đối chiếu SHA-256 các file đã commit với gói.

## 5. Lưu ý

- V8 không có file mới nên không cần gói file lạ; `App.jsx` không đổi nên gói TV3 không cần thêm file nào ngoài 44 file cũ.
- Gói TV1 mới dùng `.gitignore` hiện tại của repo thay cho bản cũ trong gói TV1 vòng 1.
- Nếu sau này muốn gói nhẹ hơn, có thể chỉ đóng các file đã sửa và gọi rõ là "gói vá"; kế hoạch này chọn bản đầy đủ để nối liền mạch với 5 gói trước.
