# GÓI CHIA CODE 5 THÀNH VIÊN — VÒNG 2 (V8)

Thư mục này chứa 5 gói zip mới, nối tiếp 5 gói vòng 1 trong `thông tin/Goi_chia_code_5_thanh_vien/`.

## Quy tắc chung

- Mỗi gói giữ đúng danh sách file và đường dẫn như gói vòng 1 của cùng thành viên. Nội dung file lấy từ repo hiện tại sau khi làm xong V8.
- Mỗi gói có thêm 1 file `GOI_Y_COMMIT_V8.txt` (chỉ để đọc, không cần commit) ghi thứ tự, tên gói và gợi ý commit.
- Không đóng gói `thông tin/KE_HOACH_KHAC_PHUC_LOI_V8.md`.
- Thứ tự tạo, gửi, commit: TV1 → TV2 → TV3 → TV4 → TV5.

## Danh sách 5 gói

| Thứ tự | Gói | File nguồn | Gợi ý commit | SHA-256 |
|---|---|---|---|---|
| 1 | `TV1_HaTang_Auth_HoSoXe_V8.zip` | 116 | `V8 TV1: bổ sung @Transactional cho TaiXeService, đồng bộ .gitignore` | `a801c32f9afbf00f8544d4043285a1af5d277f47b9b56ff92bd499ba083c151e` |
| 2 | `TV2_DatDon_BanTin_BaoGia_V8.zip` | 34 | `V8 TV2: chia tab đơn đăng, bổ sung readOnly cho BanTin/BaoGia` | `2b9f88245722ea95698ad3dcbaa22de729fb90013d81ad368bd99bbd0d0435d1` |
| 3 | `TV3_ChuyenHang_GPS_Chat_ThongBao_V8.zip` | 44 | `V8 TV3: chia tab chuyến đang chạy, bổ sung route thông báo, readOnly ChuyenService` | `b38ead407fe701b29e5262a5250e92aee7eaf998374db553bd06062e0ddb088b` |
| 4 | `TV4_TaiChinh_Vi_DanhGia_KhieuNai_V8.zip` | 41 | `V8 TV4: sửa lỗi Admin xem khiếu nại, chia tab Escrow, đồng bộ hạn mức rút tiền` | `08d82388a2e71be05e33a537c6c45a6f9c8e651daf7d5a3e09585fed48e867ef` |
| 5 | `TV5_Admin_KiemDuyet_BaoCao_ThamSo_V8.zip` | 24 | `V8 TV5: bổ sung readOnly cho các hàm đọc của Admin` | `57364d7bb573b776e4191fd7953516f1267e3d7076bcc662d340e061d7d59f39` |

Tổng: 259 file nguồn + 5 file gợi ý commit. Không trùng file giữa 5 gói.

## File V8 đã sửa trong từng gói

- TV1: `backend/src/main/java/com/doan/backend/service/TaiXeService.java`, `.gitignore`.
- TV2: `backend/src/main/java/com/doan/backend/service/BaiDangService.java`, `BanTinService.java`, `BaoGiaService.java`, `frontend/src/pages/customer/CustomerMyPostsPage.jsx`, `frontend/src/pages/driver/DriverFeedPage.jsx`.
- TV3: `backend/src/main/java/com/doan/backend/service/ChuyenService.java`, `frontend/src/components/NotificationBell.jsx`, `frontend/src/pages/shared/TripTrackingPage.jsx`.
- TV4: `backend/src/main/java/com/doan/backend/repository/KhieuNaiRepository.java`, `backend/src/main/java/com/doan/backend/service/KhieuNaiService.java`, `backend/src/test/java/com/doan/backend/DanhGiaKhieuNaiTest.java`, `frontend/src/pages/shared/RatingDisputePage.jsx`, `frontend/src/pages/customer/EscrowPaymentPage.jsx`, `frontend/src/pages/driver/DriverWalletPage.jsx`.
- TV5: `backend/src/main/java/com/doan/backend/service/AdminBaiDangService.java`, `AdminSystemService.java`, `AdminTaiXeService.java`.

## Cách dùng

1. Gửi đúng gói cho từng thành viên, theo thứ tự 1 → 5.
2. Thành viên giải nén đè vào thư mục dự án, xóa hoặc bỏ qua `GOI_Y_COMMIT_V8.txt` (không commit file này).
3. Chạy `git status` để chắc chỉ có file của mình, rồi commit bằng gợi ý ở ong.
4. Trưởng nhóm kiểm `git log` đủ 5 commit đúng thứ tự.
