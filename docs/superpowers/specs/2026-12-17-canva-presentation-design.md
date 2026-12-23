# Thiết kế Bộ Slide Canva & Kịch bản Thuyết trình Hệ thống TTNPB

## 1. Mục tiêu & Ý định (Intent)
- **Đề tài:** Hệ thống sàn giao dịch vận tải và giao hàng đa phương tiện (**TTNPB** — xe máy & xe tải, báo giá cạnh tranh / nhận đơn nhanh, theo dõi chuyến 5 bước, thanh toán Escrow mô phỏng, ví tài xế, đánh giá & khiếu nại).
- **Mục tiêu cốt lõi:** Xây dựng bộ slide thuyết trình trực tiếp trên **Canva** (kèm kịch bản nói dạng *bullet talking points* trong **Speaker Notes** của từng slide và 1 file Markdown đồng bộ trong `thông tin/`) giúp người nghe nắm rõ **cách xây dựng hệ thống thông qua 6 cụm sơ đồ lớn** trong báo cáo [TTNPB_CNPM_CKdocx.docx](../../thông%20tin/TTNPB_CNPM_CKdocx.docx) — **không đi máy móc theo mục lục Chương 1–7**.
- **Thời lượng thuyết trình mục tiêu:** **10–12 phút** (18 slide, trung bình 30–45 giây/slide).
- **Phân vai:** Kịch bản thống nhất, không gắn tên cố định; đánh dấu rõ điểm ngắt giữa 6 cụm sơ đồ để nhóm 5 thành viên (Bình, Nhật, Phi, Tài, Tú) dễ tự phân công khi cần.

## 2. Phạm vi, Mục tiêu & Giới hạn
- **Goals (Phải đạt):**
  - Bao phủ trọn bộ **6 cụm sơ đồ lớn** từ nghiệp vụ → yêu cầu → phân tích → dữ liệu → kiến trúc & thiết kế chi tiết → luồng giao diện.
  - Thể hiện rõ cấu trúc **Tổng thể → Phân rã → Chi tiết** xuyên suốt một trục nghiệp vụ xương sống duy nhất: **Nhóm 2 – Đăng bài, báo giá và chọn tài xế (8 UC: UC07, UC08, UC10–UC15)** và UC đại diện **UC15 – Chọn báo giá và tạo chuyến**.
  - Dùng **100% ảnh PNG sơ đồ gốc độ phân giải cao** trích trực tiếp từ `TTNPB_CNPM_CKdocx.docx` (không để AI vẽ lại sơ đồ UML/ERD gây sai chữ, sai quan hệ).
  - Nạp sẵn **bullet talking points** + câu chuyển slide vào **Speaker Notes** trên Canva và xuất bản sao Markdown kèm mục **Q&A phản biện nhanh** (lưu ý trung thực các thành phần mô phỏng OTP/Escrow/GPS).
- **Non-goals (Không làm):**
  - Không trình bày theo trình tự Chương 1–7 hay liệt kê hết 36 bảng đặc tả, 36 Sequence, 36 bảng CSDL.
  - Không trình bày chi tiết Chương 6 (Kiểm thử) và Chương 7 (Cài đặt).
- **Anti-goals (Tránh tuyệt đối):**
  - Không để ảnh sơ đồ nền trắng bị lọt thỏm trên nền tối hoặc bị Canva AI tự ý cắt xén (crop) làm mất nhãn/mũi tên.
  - Không nhồi văn bản dài lên mặt slide (mặt slide chỉ chứa tiêu đề, sơ đồ lớn sắc nét và 2–4 callout số liệu chốt; lời nói chi tiết nằm ở Speaker Notes).

## 3. Phương án triển khai (Approaches)
Đã cân nhắc 3 phương án:
1. **Cách 1 (Đã chọn) — Canva AI dựng khung + Chèn trực tiếp ảnh gốc & Speaker Notes qua `edit-design`:**
   - Trích 16 ảnh PNG gốc từ `TTNPB_CNPM_CKdocx.docx`, upload trực tiếp lên Canva qua `create-upload-url`.
   - Gọi `create-design` (format `Presentation (16:9)`) dựng khung thẩm mỹ đồng bộ **nền sáng sạch (trắng/xám nhạt + nhấn xanh navy `#0F2942` & cam vận tải `#EA580C`)** theo đúng dàn ý 18 slide.
   - Mở transaction `read-design` + `edit-design` để gắn chính xác từng ảnh PNG gốc (`insert_fill` / `update_fill`), căn chỉnh bố cục không bị crop chữ, và nạp **bullet talking points** vào `replace_speaker_notes` của từng trang.
   - Đồng bộ xuất file `thông tin/Kich_ban_thuyet_trinh_TTNPB.md` kèm Q&A phản biện.
   - *Lý do chọn:* Đảm bảo thẩm mỹ Canva đồng bộ, giữ nguyên độ sắc nét của 100% sơ đồ draw.io gốc và sẵn sàng trình chiếu ngay.
2. **Cách 2 (Không chọn):** Chỉ dùng `create-design` truyền tối đa 10 `references` + tự kéo thả phần còn lại — nhanh nhưng giới hạn 10 ảnh và AI dễ crop/bỏ sót sơ đồ kỹ thuật.
3. **Cách 3 (Không chọn):** Dựng `.pptx` bằng Python rồi import lên Canva — chính xác tuyệt đối về tọa độ nhưng thẩm mỹ ban đầu tối giản hơn template Canva AI.

## 4. Kiến trúc chi tiết 18 Slide (Map Hình/Bảng từ Word)

| Slide | Cụm | Tiêu đề Slide | Hình/Bảng trích từ Word | Media gốc trong `.docx` | Thời lượng | Trọng tâm nói (Bullet talking points) |
|---|---|---|---|---|---:|---|
| 1 | Mở đầu | Hệ thống Sàn giao dịch Vận tải & Giao hàng Đa phương tiện (TTNPB) | Trang bìa & Bảng nhóm | *(Logo/minh họa Canva)* | 30s | Giới thiệu tên đề tài, nhóm TTNPB (5 thành viên), GVHD ThS. Trần Thanh Nhã, mục tiêu bài trình bày qua 6 cụm sơ đồ lớn |
| 2 | Mở đầu | Bài toán thực tế & Mô hình hệ thống TTNPB | Lời nói đầu & Bảng 2.1 | *(Sơ đồ tóm tắt 3 vai trò)* | 40s | Vấn đề gọi xe/Zalo/Excel thiếu minh bạch → Sàn 2 chiều đa phương tiện (xe máy & xe tải), 3 vai trò (Khách – Tài xế – Admin), giữ tiền Escrow mô phỏng |
| 3 | Cụm 1: Nghiệp vụ | Biểu đồ Hoạt động nghiệp vụ tổng quát | **Hình 1.2** (tr.17) | `media/image3.png` (125KB) | 45s | Cách xây dựng 2 luồng độc lập (Khách đăng đơn – Tài xế chuẩn bị hồ sơ/xe) giao nhau tại bước báo giá → chọn tài xế → thanh toán → giao hàng → quyết toán |
| 4 | Cụm 1: Nghiệp vụ | Biểu đồ Phân cấp chức năng (BFD) | **Hình 1.3** (tr.17) | `media/image4.png` (146KB) | 40s | Cách gom yêu cầu thành **5 phân hệ lớn & 38 chức năng con** (YC01 tách 2, YC02 tách 2, bổ sung 5.7 cấu hình tham số) |
| 5 | Cụm 2: Use Case | Biểu đồ Use Case tổng quan | **Hình 2.1** (tr.27) | `media/image5.png` (110KB) | 45s | Tổng thể **36 Use Case**, **5 nhóm chức năng**, **4 tác nhân** (Khách hàng, Tài xế, Admin, Hệ thống tự động); cách ánh xạ từ BFD sang UC |
| 6 | Cụm 2: Use Case | Phân rã 1 nhóm UC đại diện: Đăng bài, báo giá & chọn tài xế | **Hình 2.3** (tr.29) | `media/image7.png` (129KB) | 45s | Mổ xẻ Nhóm 2 gồm **8 UC con** (`UC07, UC08, UC10–UC15`): 2 nhánh báo giá (Bid & Nhận đơn nhanh), so sánh, chat 1-1, chốt bằng **UC15** |
| 7 | Cụm 2: Use Case | Cấu trúc Đặc tả Use Case trong Word (Minh họa **UC15**) | **Bảng 2.19** (tr.46) | *(Bảng cấu trúc 10 phần)* | 50s | Giải thích 1 bảng đặc tả trong Word gồm đúng **10 phần chuẩn** (Mã/Tên, Mục đích, Tác nhân, Kích hoạt, Tiên quyết, Hậu điều kiện, Tham chiếu, Luồng chính 4 bước, Luồng thay thế `2a`, Dữ liệu `BAOGIA–BAIDANG–CHUYEN`) |
| 8 | Cụm 3: Phân tích | Xác định lớp phân tích (BCE) cho **UC15** | **Hình 3.14** (tr.84) | `media/image24.png` (66KB) | 40s | Từ 4 bước luồng chính của UC15 tách thành 3 loại lớp chuẩn UML: **Boundary** (màn hình báo giá), **Control** (xử lý chọn & tạo chuyến), **Entity** (`BAOGIA`, `BAIDANG`, `CHUYEN`) |
| 9 | Cụm 3: Phân tích | Biểu đồ Trình tự (Sequence Diagram) cho **UC15** | **Hình 3.50** (tr.120) | `media/image60.png` (74KB) | 45s | Cách mô hình hóa thứ tự thông điệp theo thời gian: kiểm tra quyền chủ bài & hiệu lực → cập nhật trạng thái đồng bộ → tạo chuyến mốc 1 + xử lý nhánh ngoại lệ `2a` |
| 10 | Cụm 3: Phân tích | Biểu đồ Lớp phân tích – Nhóm Đăng bài & Báo giá | **Hình 3.74** (tr.142) | `media/image84.png` (408KB) | 40s | Gom toàn bộ lớp từ 8 UC Nhóm 2 thành bức tranh tĩnh cấp phân tích (1 bài đăng nhận nhiều báo giá, kết thúc bằng 1 chuyến duy nhất) |
| 11 | Cụm 4: Dữ liệu | Biểu đồ Thực thể liên kết (ERD) tổng thể | **Hình 3.78** (tr.156) | `media/image88.png` (1128KB) | 45s | Cách thiết kế mô hình dữ liệu toàn hệ thống; nhấn mạnh điểm chuẩn hóa: `CHUYEN` chỉ liên kết `BAOGIA` (từ đó truy ngược ra tài xế, xe, bài đăng, khách hàng — tránh dư thừa dữ liệu) |
| 12 | Cụm 4: Dữ liệu | Thiết kế CSDL vật lý: Sơ đồ quan hệ 36 bảng | **Hình 4.3** (tr.160) | `media/image91.png` (771KB) | 45s | Chuyển ERD sang **MySQL 8.4** gồm **36 bảng** chia **8 nhóm** và **212 thuộc tính** (nhấn cụm `BAIDANG–BAOGIA–CHUYEN` và nhóm `VI–GIAODICH`) |
| 13 | Cụm 5: Kiến trúc | Kiến trúc tổng thể & Phân lớp 8 gói Backend | **Hình 4.1** & **Hình 4.2** (tr.157–158) | `media/image89.png` (49KB) + `media/image90.png` (43KB) | 45s | Mô hình 3 tầng: **React 19 + Vite 8** ↔ **82 REST API** ↔ **Spring Boot 4.2 (Java 21)** ↔ **MySQL 8.4**; 8 gói backend (`controller`, `service`, `repository`, `entity`, `dto`, `config`, `scheduler`, `exception`) |
| 14 | Cụm 5: Kiến trúc | Thiết kế chi tiết lớp lõi tính giá & Sơ đồ lớp chi tiết Nhóm 2 | **Hình 4.10** (tr.186) | `media/image98.png` (83KB) | 40s | Đi sâu cách thiết kế `PricingHelper` & `BaoGiaService` (khoảng cách × 1.25, làm tròn nghìn đồng, sàn 70% giá đề xuất, đồng bộ công thức giữa Backend và Frontend) |
| 15 | Cụm 5: Kiến trúc | Sơ đồ Lớp chi tiết – Nhóm Đăng bài, báo giá & chọn tài xế | **Hình 4.15** (tr.193) | `media/image103.png` (140KB) | 35s | Chuyển từ lớp phân tích (Slide 10) sang lớp cài đặt thật có đủ thuộc tính, phương thức, Repository & Service ánh xạ 1-1 vào mã nguồn |
| 16 | Cụm 6: Giao diện | Sơ đồ Chuyển tiếp giao diện theo vai trò | **Hình 4.19** (tr.198) | `media/image107.png` (140KB) | 40s | Thiết kế luồng điều hướng gồm **14 mã màn hình (MH01–MH14)** ứng với **16 trang React** (3 trang công khai + 13 trang sau đăng nhập), tách rạch ròi quyền Khách – Tài xế – Admin |
| 17 | Cụm 6: Giao diện | Giao diện minh họa thực tế luồng Đăng bài & So sánh báo giá | **Hình 5.7** & **Hình 5.12** (tr.222, 225) | `media/image128.png` (1000KB) + `media/image133.png` (296KB) | 40s | Chứng minh thiết kế đã lên thành sản phẩm chạy thực tế: chọn tuyến trên bản đồ Leaflet/OSM (`Hình 5.7`) và so sánh báo giá để chốt UC15 (`Hình 5.12`) |
| 18 | Kết thúc | Tổng kết sợi chỉ đỏ mô hình hóa & Phạm vi hoàn thiện | Tóm tắt & Lời cảm ơn | *(Sơ đồ luồng tóm tắt 6 cụm)* | 30s | Chốt lại quy mô hệ thống (**36 UC – 36 bảng – 82 API – 14 màn hình**), nêu minh bạch các phần mô phỏng (OTP, Escrow, GPS polling) & hướng phát triển, cảm ơn hội đồng |

**Tổng thời lượng dự kiến:** ~11 phút 45 giây (khớp hoàn hảo khung **10–12 phút**).

## 5. Quy trình kiểm duyệt & Bàn giao
1. Sau khi bạn duyệt bản thiết kế này, tôi sẽ lập kế hoạch thực thi chi tiết và tiến hành:
   - Trích xuất 16 file PNG gốc từ `TTNPB_CNPM_CKdocx.docx` vào thư mục scratch, upload hết lên Canva (`create-upload-url`).
   - Dựng bộ 18 slide bằng `create-design` trên tài khoản **Binh Nguyễn Phương**.
   - Dùng `read-design` + `edit-design` (`finalize: "keep_open"`) gắn đúng 16 ảnh gốc vào đúng từng trang, tinh chỉnh vị trí không bị cắt mất chữ, và nạp đủ **Speaker Notes** cho 18 trang.
   - Xuất song song file [Kich_ban_thuyet_trinh_TTNPB.md](../../thông%20tin/Kich_ban_thuyet_trinh_TTNPB.md) (kèm bảng Q&A phản biện nhanh).
2. Trước khi `commit` bản chỉnh sửa cuối cùng trên Canva (theo quy tắc của `canva-edit-design`), tôi sẽ tóm tắt kết quả bản nháp & kiểm tra thumbnail để bạn xác nhận lưu vĩnh viễn.
