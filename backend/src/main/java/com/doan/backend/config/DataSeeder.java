package com.doan.backend.config;

import com.doan.backend.entity.*;
import com.doan.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final HangGplxRepository hangGplxRepo;
    private final LoaiXeRepository loaiXeRepo;
    private final LoaiHangRepository loaiHangRepo;
    private final TrangThaiChuyenRepository trangThaiChuyenRepo;
    private final LoaiKhieuNaiRepository loaiKhieuNaiRepo;
    private final NganHangRepository nganHangRepo;
    private final LoaiGdViRepository loaiGdViRepo;
    private final ThamSoRepository thamSoRepo;
    private final NhomNguoiDungRepository nhomRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final NhomChucNangRepository nhomChucNangRepo;
    private final ChucNangRepository chucNangRepo;
    private final PhanQuyenRepository phanQuyenRepo;
    private final TaiXeRepository taiXeRepo;
    private final XeRepository xeRepo;
    private final BaiDangRepository baiDangRepo;
    private final BaoGiaRepository baoGiaRepo;
    private final ChuyenRepository chuyenRepo;
    private final GiaoDichRepository giaoDichRepo;
    private final ViRepository viRepo;
    private final GiaoDichViRepository giaoDichViRepo;
    private final RutTienRepository rutTienRepo;
    private final DanhGiaRepository danhGiaRepo;
    private final KhieuNaiRepository khieuNaiRepo;
    private final ThongBaoRepository thongBaoRepo;
    private final TinNhanRepository tinNhanRepo;
    private final NhatKyRepository nhatKyRepo;
    private final ViTriRepository viTriRepo;
    private final LichSuTrangThaiRepository lichSuTTRepo;
    private final GiayToRepository giayToRepo;
    private final HuyChuyenRepository huyChuyenRepo;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional
    public void run(String... args) {
        seedHangGplx();
        seedLoaiXe();
        seedLoaiHang();
        seedTrangThaiChuyen();
        seedLoaiKhieuNai();
        seedNganHang();
        seedLoaiGdVi();
        seedThamSo();
        seedNhomNguoiDung();
        seedTaiKhoanDemo();
        seedRbac();
        seedDemoDriverAndVehicles();
        seedDemoBusinessData();
        seedDemoRichShowcase();
        fixDemoDocumentUrls();
        ensureApprovedDemoVehicleDocs();
    }

    private void seedHangGplx() {
        List<HangGplx> list = List.of(
                new HangGplx("A1", "Hạng A1 - Xe máy dưới 175cc"),
                new HangGplx("A2", "Hạng A2 - Xe mô tô trên 175cc"),
                new HangGplx("B2", "Hạng B2 - Ô tô, xe tải dưới 3.5 tấn"),
                new HangGplx("C", "Hạng C - Xe tải trên 3.5 tấn"));
        for (HangGplx h : list) {
            if (!hangGplxRepo.existsById(h.getMaHang())) {
                hangGplxRepo.save(h);
            }
        }
    }

    private void seedLoaiXe() {
        HangGplx a1 = hangGplxRepo.findById("A1").orElseThrow();
        HangGplx b2 = hangGplxRepo.findById("B2").orElseThrow();
        HangGplx c = hangGplxRepo.findById("C").orElseThrow();

        List<LoaiXe> list = List.of(
                new LoaiXe(null, "Xe máy", a1),
                new LoaiXe(null, "Xe tải nhỏ", b2),
                new LoaiXe(null, "Xe bán tải", b2),
                new LoaiXe(null, "Xe tải thùng", c),
                new LoaiXe(null, "Xe tải lớn", c));
        for (LoaiXe lx : list) {
            if (loaiXeRepo.findByTenLoaiXe(lx.getTenLoaiXe()).isEmpty()) {
                loaiXeRepo.save(lx);
            }
        }
    }

    private void seedLoaiHang() {
        List<LoaiHang> list = List.of(
                new LoaiHang(null, "Hàng tiêu dùng", false),
                new LoaiHang(null, "Vật liệu xây dựng", false),
                new LoaiHang(null, "Đồ nội thất", false),
                new LoaiHang(null, "Tài liệu / Bưu phẩm", false),
                new LoaiHang(null, "Hàng cấm", true));
        for (LoaiHang lh : list) {
            if (loaiHangRepo.findByTenLoaiHang(lh.getTenLoaiHang()).isEmpty()) {
                loaiHangRepo.save(lh);
            }
        }
    }

    private void seedTrangThaiChuyen() {
        List<TrangThaiChuyen> list = List.of(
                new TrangThaiChuyen(1, "Đã chọn tài xế", 1),
                new TrangThaiChuyen(2, "Đang đến lấy hàng", 2),
                new TrangThaiChuyen(3, "Đang vận chuyển", 3),
                new TrangThaiChuyen(4, "Đã giao", 4),
                new TrangThaiChuyen(5, "Hoàn thành", 5));
        for (TrangThaiChuyen tt : list) {
            if (!trangThaiChuyenRepo.existsById(tt.getMaTT())) {
                trangThaiChuyenRepo.save(tt);
            }
        }
    }

    private void seedLoaiKhieuNai() {
        List<String> list = List.of(
                "Hàng hóa bị hư hỏng",
                "Thiếu hàng / Giao sai hàng",
                "Giao hàng trễ hẹn nghiêm trọng",
                "Thái độ phục vụ không tốt",
                "Khác");
        for (String ten : list) {
            if (loaiKhieuNaiRepo.findByTenLoaiKN(ten).isEmpty()) {
                loaiKhieuNaiRepo.save(new LoaiKhieuNai(null, ten));
            }
        }
    }

    private void seedNganHang() {
        List<String> list = List.of(
                "Vietcombank (VCB)",
                "Techcombank (TCB)",
                "MB Bank (MB)",
                "BIDV",
                "ACB",
                "VPBank");
        for (String ten : list) {
            if (nganHangRepo.findByTenNH(ten).isEmpty()) {
                nganHangRepo.save(new NganHang(null, ten));
            }
        }
    }

    private void seedLoaiGdVi() {
        List<LoaiGdVi> list = List.of(
                new LoaiGdVi(null, "Giải ngân", 1),
                new LoaiGdVi(null, "Rút tiền", -1),
                new LoaiGdVi(null, "Hoàn tiền", 1),
                new LoaiGdVi(null, "Phí hủy nhận được", 1),
                new LoaiGdVi(null, "Phạt / Truy thu khiếu nại", -1));
        for (LoaiGdVi lg : list) {
            if (loaiGdViRepo.findByTenLoaiGD(lg.getTenLoaiGD()).isEmpty()) {
                loaiGdViRepo.save(lg);
            }
        }
    }

    private void seedThamSo() {
        List<ThamSo> list = List.of(
                new ThamSo("TS01", new BigDecimal("10"), "Tỷ lệ hoa hồng nền tảng (%)"),
                new ThamSo("TS02", new BigDecimal("20"), "Phí hủy khi khách hủy sau khi chuyến bắt đầu (% cước)"),
                new ThamSo("TS03", new BigDecimal("24"),
                        "Hạn khách xác nhận nhận hàng trước khi tự động xác nhận (giờ)"),
                new ThamSo("TS04", new BigDecimal("24"), "Hạn gửi khiếu nại tính từ khi tài xế báo đã giao (giờ)"),
                new ThamSo("TS05", new BigDecimal("3"), "Thời hạn Admin xử lý khiếu nại (ngày làm việc)"),
                new ThamSo("TS06", new BigDecimal("100000"), "Số tiền rút tối thiểu mỗi lần (VNĐ)"),
                new ThamSo("TS07", new BigDecimal("5"), "Hiệu lực mã OTP (phút)"),
                new ThamSo("TS08", new BigDecimal("3"), "Số lần nhập sai OTP tối đa"),
                new ThamSo("TS09", new BigDecimal("24"), "Hiệu lực mặc định của báo giá (giờ)"),
                new ThamSo("TS10", new BigDecimal("18"), "Tuổi tối thiểu của tài xế (năm)"),
                new ThamSo("TS11", new BigDecimal("3"), "Số lần tài xế hủy chuyến bị khóa tạm thời"),
                new ThamSo("TS12", new BigDecimal("30"), "Khoảng ngày tính số lần hủy chuyến"),
                new ThamSo("TS13", new BigDecimal("8"), "Độ dài mật khẩu tối thiểu (ký tự)"),
                new ThamSo("TS14", new BigDecimal("15"), "Thời gian chờ chưa có báo giá để gợi ý tăng giá (phút)"),
                new ThamSo("TS15", new BigDecimal("45"), "Thời hạn tự hủy đơn Giao nhanh 1h nếu chưa chốt tài xế (phút)"),
                new ThamSo("TS16", new BigDecimal("240"), "Thời hạn tự hủy đơn thường/xe tải nếu chưa chốt tài xế (phút)"),
                new ThamSo("TS17", new BigDecimal("60"), "Số phút cho phép trễ sau giờ lấy hàng dự kiến trước khi tự hủy đơn hẹn trước (phút)"));
        for (ThamSo ts : list) {
            if (!thamSoRepo.existsById(ts.getMaTS())) {
                thamSoRepo.save(ts);
            }
        }
    }

    private void seedNhomNguoiDung() {
        List<NhomNguoiDung> list = List.of(
                new NhomNguoiDung(null, "Khách hàng", "Đăng bài, chọn tài xế, thanh toán"),
                new NhomNguoiDung(null, "Tài xế", "Báo giá, vận chuyển, rút tiền"),
                new NhomNguoiDung(null, "Admin", "Duyệt hồ sơ, kiểm duyệt, xử lý khiếu nại"));
        List<NhomNguoiDung> existing = nhomRepo.findAll();
        for (NhomNguoiDung nhom : list) {
            boolean exists = existing.stream().anyMatch(e -> e.getTenNhom().equals(nhom.getTenNhom()));
            if (!exists) {
                nhomRepo.save(nhom);
            }
        }
    }

    private void seedTaiKhoanDemo() {
        List<NhomNguoiDung> groups = nhomRepo.findAll();
        NhomNguoiDung khach = groups.stream().filter(g -> g.getTenNhom().equals("Khách hàng")).findFirst()
                .orElseThrow();
        NhomNguoiDung taixe = groups.stream().filter(g -> g.getTenNhom().equals("Tài xế")).findFirst().orElseThrow();
        NhomNguoiDung admin = groups.stream().filter(g -> g.getTenNhom().equals("Admin")).findFirst().orElseThrow();

        createDemoUserIfAbsent(khach, "Nguyễn Văn Khách", "0901111111", "khach@demo.com", "Demo1234", "Quận 1, TP.HCM");
        createDemoUserIfAbsent(taixe, "Trần Văn Tài Xế", "0902222222", "taixe@demo.com", "Demo1234", "Quận 7, TP.HCM");
        createDemoUserIfAbsent(admin, "Quản Trị Viên", "0903333333", "admin@demo.com", "Demo1234", "Trụ sở TTNPB");
    }

    private TaiKhoan createDemoUserIfAbsent(NhomNguoiDung nhom, String hoTen, String sdt, String email, String rawPass,
            String diaChi) {
        if (!taiKhoanRepo.existsByEmail(email) && !taiKhoanRepo.existsBySdt(sdt)) {
            TaiKhoan tk = TaiKhoan.builder()
                    .nhomNguoiDung(nhom)
                    .hoTen(hoTen)
                    .sdt(sdt)
                    .email(email)
                    .matKhauHash(passwordEncoder.encode(rawPass))
                    .diaChi(diaChi)
                    .trangThai("Hoạt động")
                    .ngayTao(LocalDateTime.now())
                    .build();
            taiKhoanRepo.save(tk);
        }
        return taiKhoanRepo.findBySdtOrEmail(sdt, email).orElseThrow();
    }

    private void seedRbac() {
        NhomChucNang gTaiKhoan = getOrCreateNhomCN("Tài khoản");
        NhomChucNang gVanChuyen = getOrCreateNhomCN("Vận chuyển");
        NhomChucNang gTaiChinh = getOrCreateNhomCN("Tài chính");
        NhomChucNang gQuanTri = getOrCreateNhomCN("Quản trị");

        ChucNang cnProfile = getOrCreateCN(gTaiKhoan, "Hồ sơ cá nhân", "/profile", true, 1);
        ChucNang cnDriverProfile = getOrCreateCN(gTaiKhoan, "Hồ sơ & Phương tiện", "/driver/profile", true, 2);
        ChucNang cnCustomerPosts = getOrCreateCN(gVanChuyen, "Đặt giao hàng mới", "/customer/posts", true, 3);
        ChucNang cnMyPosts = getOrCreateCN(gVanChuyen, "Đơn đăng của tôi", "/customer/my-posts", true, 13);
        ChucNang cnDriverFeed = getOrCreateCN(gVanChuyen, "Bản tin đơn hàng", "/driver/feed", true, 4);
        ChucNang cnQuotes = getOrCreateCN(gVanChuyen, "Báo giá đã gửi", "/quotes", true, 5);
        ChucNang cnChat = getOrCreateCN(gVanChuyen, "Tin nhắn thương lượng", "/chat", true, 6);
        ChucNang cnTrips = getOrCreateCN(gVanChuyen, "Theo dõi chuyến hàng", "/trips", true, 7);
        ChucNang cnEscrow = getOrCreateCN(gTaiChinh, "Thanh toán Escrow", "/customer/escrow", true, 8);
        ChucNang cnWallet = getOrCreateCN(gTaiChinh, "Ví tài xế & Rút tiền", "/driver/wallet", true, 9);
        ChucNang cnRating = getOrCreateCN(gVanChuyen, "Đánh giá & Khiếu nại", "/disputes", true, 10);
        ChucNang cnAdminMod = getOrCreateCN(gQuanTri, "Kiểm duyệt tài xế & bài", "/admin/moderation", true, 11);
        ChucNang cnAdminOps = getOrCreateCN(gQuanTri, "Quản trị & Báo cáo", "/admin/operations", true, 12);

        List<NhomNguoiDung> groups = nhomRepo.findAll();
        NhomNguoiDung khach = groups.stream().filter(g -> g.getTenNhom().equals("Khách hàng")).findFirst().orElseThrow();
        NhomNguoiDung taixe = groups.stream().filter(g -> g.getTenNhom().equals("Tài xế")).findFirst().orElseThrow();
        NhomNguoiDung admin = groups.stream().filter(g -> g.getTenNhom().equals("Admin")).findFirst().orElseThrow();

        // Khách hàng
        grantIfAbsent(khach, cnProfile, true, false, true, false);
        grantIfAbsent(khach, cnCustomerPosts, true, true, true, true);
        grantIfAbsent(khach, cnMyPosts, true, true, true, true);
        grantIfAbsent(khach, cnQuotes, true, false, true, false);
        grantIfAbsent(khach, cnChat, true, true, false, false);
        grantIfAbsent(khach, cnTrips, true, false, true, false);
        grantIfAbsent(khach, cnEscrow, true, true, false, false);
        grantIfAbsent(khach, cnRating, true, true, false, false);

        // Tài xế
        grantIfAbsent(taixe, cnProfile, true, false, true, false);
        grantIfAbsent(taixe, cnDriverProfile, true, true, true, true);
        grantIfAbsent(taixe, cnDriverFeed, true, true, false, false);
        grantIfAbsent(taixe, cnQuotes, true, true, true, false);
        grantIfAbsent(taixe, cnChat, true, true, false, false);
        grantIfAbsent(taixe, cnTrips, true, false, true, false);
        grantIfAbsent(taixe, cnWallet, true, true, false, false);
        grantIfAbsent(taixe, cnRating, true, true, false, false);

        // Admin
        grantIfAbsent(admin, cnProfile, true, false, true, false);
        grantIfAbsent(admin, cnAdminMod, true, true, true, true);
        grantIfAbsent(admin, cnRating, true, true, true, false);
        grantIfAbsent(admin, cnAdminOps, true, true, true, true);
    }

    private NhomChucNang getOrCreateNhomCN(String ten) {
        return nhomChucNangRepo.findByTenNhomCN(ten)
                .orElseGet(() -> nhomChucNangRepo.save(NhomChucNang.builder().tenNhomCN(ten).build()));
    }

        private ChucNang getOrCreateCN(
            NhomChucNang nhom, String ten, String url, boolean hienThi, int thuTu) {
        return chucNangRepo.findByUrl(url)
                .map(cn -> {
                    if (!ten.equals(cn.getTenCN()) || hienThi != Boolean.TRUE.equals(cn.getHienThiMenu())
                            || !Integer.valueOf(thuTu).equals(cn.getThuTu())) {
                        cn.setTenCN(ten);
                        cn.setHienThiMenu(hienThi);
                        cn.setThuTu(thuTu);
                        return chucNangRepo.save(cn);
                    }
                    return cn;
                })
                .orElseGet(() -> chucNangRepo.save(ChucNang.builder()
                        .nhomChucNang(nhom)
                        .tenCN(ten)
                        .url(url)
                        .hienThiMenu(hienThi)
                        .thuTu(thuTu)
                        .build()));
    }

    private void grantIfAbsent(NhomNguoiDung nhom, ChucNang cn, boolean xem, boolean them, boolean sua, boolean xoa) {
        PhanQuyenId id = new PhanQuyenId(nhom.getMaNhom(), cn.getMaCN());
        if (!phanQuyenRepo.existsById(id)) {
            phanQuyenRepo.save(PhanQuyen.builder()
                    .id(id)
                    .nhomNguoiDung(nhom)
                    .chucNang(cn)
                    .xem(xem)
                    .them(them)
                    .sua(sua)
                    .xoa(xoa)
                    .build());
        }
    }

    private void seedDemoDriverAndVehicles() {
        taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").ifPresent(tk -> {
            TaiXe tx = taiXeRepo.findById(tk.getMaTK()).orElseGet(() -> {
                HangGplx b2 = hangGplxRepo.findById("B2").orElseThrow();
                TaiKhoan admin = taiKhoanRepo.findBySdtOrEmail("admin@demo.com", "admin@demo.com").orElse(null);
                return taiXeRepo.save(TaiXe.builder()
                        .taiKhoan(tk)
                        .ngaySinh(LocalDate.of(1995, 5, 15))
                        .cccd("079095001234")
                        .soGPLX("790195001234")
                        .hangGplx(b2)
                        .ngayHetHanGPLX(LocalDate.now().plusYears(5))
                        .trangThaiDuyet("Đã duyệt")
                        .nguoiDuyet(admin)
                        .ngayDuyet(LocalDateTime.now())
                        .build());
            });

            if (!xeRepo.existsById("59X1-12345")) {
                LoaiXe xeMay = loaiXeRepo.findByTenLoaiXe("Xe máy").orElseThrow();
                xeRepo.save(Xe.builder()
                        .bienSo("59X1-12345")
                        .taiXe(tx)
                        .loaiXe(xeMay)
                        .taiTrongKg(new BigDecimal("30.00"))
                        .kichThuoc("60x40x40 cm")
                        .hanDangKiem(null)
                        .hanBaoHiem(LocalDate.now().plusYears(1))
                        .build());
            }
            if (!xeRepo.existsById("51C-67890")) {
                LoaiXe xeTaiNho = loaiXeRepo.findByTenLoaiXe("Xe tải nhỏ").orElseThrow();
                xeRepo.save(Xe.builder()
                        .bienSo("51C-67890")
                        .taiXe(tx)
                        .loaiXe(xeTaiNho)
                        .taiTrongKg(new BigDecimal("1500.00"))
                        .kichThuoc("3.2x1.6x1.7 m")
                        .hanDangKiem(LocalDate.now().plusYears(1))
                        .hanBaoHiem(LocalDate.now().plusYears(1))
                        .build());
            }
        });
    }

    /**
     * Dữ liệu nghiệp vụ mẫu: bài đăng, báo giá, chuyến, ví, khiếu nại...
     * Chạy nhiều lần không sinh trùng nhờ kiểm tra tiêu đề bài đăng mốc.
     */
    private void seedDemoBusinessData() {
        final String marker = "Giao máy lạnh 2 chiều từ Quận 1 đến Thủ Đức";
        if (baiDangRepo.existsByTieuDe(marker)) {
            return;
        }

        NhomNguoiDung khachNhom = nhomRepo.findAll().stream()
                .filter(g -> "Khách hàng".equals(g.getTenNhom())).findFirst().orElseThrow();
        NhomNguoiDung taiXeNhom = nhomRepo.findAll().stream()
                .filter(g -> "Tài xế".equals(g.getTenNhom())).findFirst().orElseThrow();
        TaiKhoan admin = taiKhoanRepo.findBySdtOrEmail("admin@demo.com", "admin@demo.com").orElseThrow();
        TaiKhoan khach1 = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan taixe1Tk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();
        TaiKhoan khach2 = createDemoUserIfAbsent(khachNhom, "Hoàng Thị Khách", "0904444444", "khach2@demo.com",
                "Demo1234", "12 Nguyễn Trãi, Quận 5, TP.HCM");
        TaiKhoan taixe2Tk = createDemoUserIfAbsent(taiXeNhom, "Lê Văn Tài", "0905555555", "taixe2@demo.com",
                "Demo1234", "88 Lê Văn Việt, Quận 9, TP.HCM");
        TaiKhoan taixe3Tk = createDemoUserIfAbsent(taiXeNhom, "Phạm Văn Mới", "0906666666", "taixe3@demo.com",
                "Demo1234", "20 Tạ Quang Bửu, Quận 8, TP.HCM");

        TaiXe tx1 = taiXeRepo.findById(taixe1Tk.getMaTK()).orElseThrow();
        TaiXe tx2 = taoTaiXe(taixe2Tk, "079093005678", "790193005678", "B2", "Đã duyệt", admin);
        taoTaiXe(taixe3Tk, "079099009999", "790199009999", "A1", "Chờ duyệt", admin);

        Xe xeMay1 = xeRepo.findById("59X1-12345").orElseThrow();
        Xe xeTaiNho1 = xeRepo.findById("51C-67890").orElseThrow();
        Xe xeBanTai2 = taoXe("51D-24680", tx2, "Xe bán tải", "900", "2.2x1.5x0.8 m");

        // ----- Bài đăng -----
        LocalDateTime now = LocalDateTime.now();
        BaiDang p1 = taoBaiDang(khach1, marker, "12 Nguyễn Huệ, Quận 1, TP.HCM",
                "45 Võ Văn Ngân, Thủ Đức, TP.HCM", "10.774300,106.703800", "10.850600,106.771900",
                "35", "Hàng tiêu dùng", "Xe máy", now.plusDays(2), new BigDecimal("80000"), "Chờ duyệt", admin);

        BaiDang p2 = taoBaiDang(khach1, "Chuyển 20 thùng mỹ phẩm Quận 5 sang Bình Thạnh",
                "280 An Dương Vương, Quận 5, TP.HCM", "120 Xô Viết Nghệ Tĩnh, Bình Thạnh, TP.HCM",
                "10.762600,106.682700", "10.803100,106.711700", "400", "Hàng tiêu dùng", "Xe tải nhỏ",
                now.plusDays(1), new BigDecimal("380000"), "Đã duyệt", admin);

        BaiDang p3 = taoBaiDang(khach2, "Vận chuyển bàn ghế văn phòng Quận 3 sang Quận 7",
                "50 Cách Mạng Tháng 8, Quận 3, TP.HCM", "15 Nguyễn Thị Thập, Quận 7, TP.HCM",
                "10.779800,106.679800", "10.735000,106.721000", "250", "Đồ nội thất", "Xe tải nhỏ",
                now.minusHours(6), new BigDecimal("450000"), "Đã chọn tài xế", admin);

        BaiDang p4 = taoBaiDang(khach1, "Nội thất phòng khách Quận 10 sang Quận 2",
                "300 Tô Hiến Thành, Quận 10, TP.HCM", "80 Trần Não, Quận 2, TP.HCM",
                "10.771500,106.666800", "10.789000,106.735000", "600", "Đồ nội thất", "Xe tải nhỏ",
                now.minusHours(4), new BigDecimal("500000"), "Đã chọn tài xế", admin);

        BaiDang p5 = taoBaiDang(khach1, "Giao thiết bị điện tử Quận 1 sang Quận 4",
                "70 Lê Lợi, Quận 1, TP.HCM", "9 Nguyễn Tất Thành, Quận 4, TP.HCM",
                "10.773000,106.701000", "10.760000,106.703000", "30", "Hàng tiêu dùng", "Xe máy",
                now.minusDays(3), new BigDecimal("120000"), "Hoàn thành", admin);

        BaiDang p6 = taoBaiDang(khach2, "Chuyển tài liệu hợp đồng Quận 1 sang Quận 5",
                "1 Đồng Khởi, Quận 1, TP.HCM", "220 Trần Hưng Đạo, Quận 5, TP.HCM",
                "10.776000,106.703000", "10.754000,106.680000", "5", "Tài liệu / Bưu phẩm", "Xe máy",
                now.minusDays(5), new BigDecimal("60000"), "Hoàn thành", admin);

        // ----- Báo giá -----
        taoBaoGia(p2, tx1, xeTaiNho1, "350000", "Còn hiệu lực", now.plusHours(20));
        taoBaoGia(p2, tx2, xeBanTai2, "320000", "Còn hiệu lực", now.plusHours(22));

        BaoGia bg3 = taoBaoGia(p3, tx1, xeTaiNho1, "450000", "Được chọn", now.minusHours(5));
        BaoGia bg4 = taoBaoGia(p4, tx1, xeTaiNho1, "500000", "Được chọn", now.minusHours(3));
        BaoGia bg5 = taoBaoGia(p5, tx1, xeMay1, "120000", "Được chọn", now.minusDays(3));
        BaoGia bg6 = taoBaoGia(p6, tx2, xeBanTai2, "60000", "Được chọn", now.minusDays(5));

        // ----- Chuyến hàng -----
        Chuyen c3 = taoChuyen(bg3, 4, "Nguyên vẹn", now.minusHours(4), false, null);
        taoGiaoDich(c3, "DEMO-ESCROW-3", "450000", "Đang giữ trung gian", null, null, now.minusHours(4));
        c3.setTgGiaoThucTe(now.minusMinutes(40));
        chuyenRepo.save(c3);

        Chuyen c4 = taoChuyen(bg4, 3, "Nguyên vẹn", now.minusHours(3), false, null);
        taoGiaoDich(c4, "DEMO-ESCROW-4", "500000", "Đang giữ trung gian", null, null, now.minusHours(3));
        taoViTri(c4, 10.771500, 106.666800, now.minusMinutes(150));
        taoViTri(c4, 10.776800, 106.689000, now.minusMinutes(90));
        taoViTri(c4, 10.781200, 106.705500, now.minusMinutes(30));
        taoTinNhan(p4, bg4, khach1, taixe1Tk, "Anh ơi, hàng đã lấy chưa?", now.minusMinutes(80));
        taoTinNhan(p4, bg4, taixe1Tk, khach1, "Dạ đang trên đường giao, khoảng 30 phút nữa tới.", now.minusMinutes(70));
        taoTinNhan(p4, bg4, khach1, taixe1Tk, "Cảm ơn anh, giao xong gọi em nhé.", now.minusMinutes(60));

        Chuyen c5 = taoChuyen(bg5, 5, "Nguyên vẹn", now.minusDays(3), true, now.minusDays(3).plusHours(3));
        taoGiaoDich(c5, "DEMO-ESCROW-5", "120000", "Đã giải ngân", "12000", "108000", now.minusDays(3));

        Chuyen c6 = taoChuyen(bg6, 5, "Nguyên vẹn", now.minusDays(5), true, now.minusDays(5).plusHours(2));
        taoGiaoDich(c6, "DEMO-ESCROW-6", "60000", "Đã giải ngân", "6000", "54000", now.minusDays(5));

        // ----- Ví, sao kê, rút tiền -----
        Vi vi1 = layHoacTaoVi(taixe1Tk, new BigDecimal("2450000"));
        if (giaoDichViRepo.findByVi_MaTKOrderByThoiGianDesc(vi1.getMaTK()).isEmpty()) {
            taoGiaoDichVi(vi1, "Giải ngân", new BigDecimal("108000"), new BigDecimal("2396000"),
                    "Giải ngân chuyến #" + c5.getMaChuyen(), c5, now.minusDays(3));
            taoGiaoDichVi(vi1, "Giải ngân", new BigDecimal("54000"), new BigDecimal("2450000"),
                    "Giải ngân chuyến #" + c6.getMaChuyen(), c6, now.minusDays(5));
        }

        Vi vi2 = layHoacTaoVi(taixe2Tk, new BigDecimal("1200000"));
        if (giaoDichViRepo.findByVi_MaTKOrderByThoiGianDesc(vi2.getMaTK()).isEmpty()) {
            taoGiaoDichVi(vi2, "Giải ngân", new BigDecimal("54000"), new BigDecimal("1200000"),
                    "Giải ngân chuyến #" + c6.getMaChuyen(), c6, now.minusDays(5));
        }

        NganHang vcb = nganHangRepo.findByTenNH("Vietcombank (VCB)").orElseThrow();
        if (rutTienRepo.findByTrangThaiOrderByThoiGianYCAsc("Chờ xử lý").isEmpty()) {
            rutTienRepo.save(RutTien.builder()
                    .vi(vi1).nganHang(vcb).soTaiKhoan("0071000123456").tenChuTK("TRAN VAN TAI XE")
                    .soTien(new BigDecimal("200000")).trangThai("Chờ xử lý")
                    .thoiGianYC(now.minusHours(2)).build());
        }

        // ----- Đánh giá, khiếu nại -----
        if (!danhGiaRepo.existsByChuyen_MaChuyenAndNguoiDanhGia_MaTK(c5.getMaChuyen(), khach1.getMaTK())) {
            danhGiaRepo.save(DanhGia.builder()
                    .chuyen(c5).nguoiDanhGia(khach1).nguoiDuocDG(taixe1Tk)
                    .soSao(5).nhanXet("Tài xế thân thiện, giao hàng đúng giờ.")
                    .thoiGian(now.minusDays(3)).build());
        }
        if (!danhGiaRepo.existsByChuyen_MaChuyenAndNguoiDanhGia_MaTK(c6.getMaChuyen(), khach2.getMaTK())) {
            danhGiaRepo.save(DanhGia.builder()
                    .chuyen(c6).nguoiDanhGia(khach2).nguoiDuocDG(taixe2Tk)
                    .soSao(5).nhanXet("Giao nhanh, đóng gói cẩn thận.")
                    .thoiGian(now.minusDays(5)).build());
        }

        LoaiKhieuNai loaiKN = loaiKhieuNaiRepo.findByTenLoaiKN("Giao hàng trễ hẹn nghiêm trọng")
                .orElseGet(() -> loaiKhieuNaiRepo.findAll().get(0));
        if (!khieuNaiRepo.existsByChuyen_MaChuyenAndKetQuaIsNull(c3.getMaChuyen())) {
            khieuNaiRepo.save(KhieuNai.builder()
                    .chuyen(c3).nguoiGui(khach2).loaiKhieuNai(loaiKN)
                    .noiDung("Đơn hàng giao trễ hơn 3 giờ so với cam kết, mong được hoàn một phần phí.")
                    .deNghi("Hoàn 20% cước phí")
                    .thoiGianGui(now.minusMinutes(30)).build());
        }

        // ----- Thông báo, nhật ký -----
        taoThongBao(khach1, "Trạng thái chuyến", "Chuyến #" + c4.getMaChuyen() + " đang vận chuyển.", false);
        taoThongBao(khach1, "Báo giá mới", "Đơn mỹ phẩm của bạn có 2 báo giá mới.", false);
        taoThongBao(khach2, "Khiếu nại", "Khiếu nại của bạn đang được Admin xử lý.", true);
        taoThongBao(taixe1Tk, "Giải ngân", "Bạn đã nhận 108.000 đ từ chuyến #" + c5.getMaChuyen() + ".", true);
        taoThongBao(taixe1Tk, "Rút tiền", "Yêu cầu rút 200.000 đ đang chờ duyệt.", false);
        taoThongBao(admin, "Yêu cầu rút tiền", "Có 1 yêu cầu rút tiền đang chờ xử lý.", false);
        taoThongBao(admin, "Khiếu nại mới", "Có 1 khiếu nại đang xử lý.", false);

        nhatKyRepo.save(NhatKy.builder()
                .taiKhoan(admin).hanhDong("DUYET_BAI_DANG").doiTuong("BAIDANG")
                .maDoiTuong(String.valueOf(p2.getMaBD())).chiTiet("Duyệt bài đăng demo")
                .thoiGian(now.minusDays(1)).build());
        nhatKyRepo.save(NhatKy.builder()
                .taiKhoan(admin).hanhDong("GIAI_NGAN").doiTuong("CHUYEN")
                .maDoiTuong(String.valueOf(c5.getMaChuyen())).chiTiet("Giải ngân chuyến demo")
                .thoiGian(now.minusDays(3)).build());
    }

    /**
     * Dữ liệu demo mở rộng (V6): nhiều tài xế với mức sao khác nhau (5.0★ -> 2.5★),
     * đơn có 4-5 báo giá cạnh tranh để demo lọc/sắp xếp sao, đơn Giao nhanh 1h,
     * hồ sơ tài xế chờ duyệt kèm đủ loại giấy tờ, và đủ 3 nhóm chuyến bị phạt/hoàn tiền.
     * Hoàn toàn idempotent nhờ bài đăng mốc riêng biệt.
     */
    private void seedDemoRichShowcase() {
        final String showcaseMarker = "Vận chuyển 15 kiện thiết bị văn phòng Quận 1 sang Thủ Đức";
        if (baiDangRepo.existsByTieuDe(showcaseMarker)) {
            return;
        }

        NhomNguoiDung khachNhom = nhomRepo.findAll().stream()
                .filter(g -> "Khách hàng".equals(g.getTenNhom())).findFirst().orElseThrow();
        NhomNguoiDung taiXeNhom = nhomRepo.findAll().stream()
                .filter(g -> "Tài xế".equals(g.getTenNhom())).findFirst().orElseThrow();

        TaiKhoan admin = taiKhoanRepo.findBySdtOrEmail("admin@demo.com", "admin@demo.com").orElseThrow();
        TaiKhoan khach1 = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan khach2 = taiKhoanRepo.findBySdtOrEmail("khach2@demo.com", "khach2@demo.com").orElseThrow();
        TaiKhoan khach3 = createDemoUserIfAbsent(khachNhom, "Trần Thị Hương", "0908888881", "khach3@demo.com",
                "Demo1234", "185 Phan Xích Long, Phú Nhuận, TP.HCM");

        TaiKhoan taixe2Tk = taiKhoanRepo.findBySdtOrEmail("taixe2@demo.com", "taixe2@demo.com").orElseThrow();
        TaiKhoan taixe4Tk = createDemoUserIfAbsent(taiXeNhom, "Nguyễn Minh Tuấn", "0907777771", "taixe4@demo.com",
                "Demo1234", "42 Điện Biên Phủ, Bình Thạnh, TP.HCM");
        TaiKhoan taixe5Tk = createDemoUserIfAbsent(taiXeNhom, "Võ Hoàng Long", "0907777772", "taixe5@demo.com",
                "Demo1234", "95 Nguyễn Văn Linh, Quận 7, TP.HCM");
        TaiKhoan taixe6Tk = createDemoUserIfAbsent(taiXeNhom, "Đặng Quốc Hùng", "0907777773", "taixe6@demo.com",
                "Demo1234", "110 Cộng Hòa, Tân Bình, TP.HCM");
        TaiKhoan taixe7Tk = createDemoUserIfAbsent(taiXeNhom, "Trịnh Văn Khải", "0907777774", "taixe7@demo.com",
                "Demo1234", "250 Kinh Dương Vương, Bình Tân, TP.HCM");
        TaiKhoan taixe8Tk = createDemoUserIfAbsent(taiXeNhom, "Bùi Thành Công", "0907777775", "taixe8@demo.com",
                "Demo1234", "68 Kha Vạn Cân, Thủ Đức, TP.HCM");

        TaiXe tx2 = taiXeRepo.findById(taixe2Tk.getMaTK()).orElseThrow();
        TaiXe tx4 = taoTaiXe(taixe4Tk, "079090004401", "790190004401", "C", "Đã duyệt", admin);
        TaiXe tx5 = taoTaiXe(taixe5Tk, "079092005502", "790192005502", "B2", "Đã duyệt", admin);
        TaiXe tx6 = taoTaiXe(taixe6Tk, "079094006603", "790194006603", "B2", "Đã duyệt", admin);
        TaiXe tx7 = taoTaiXe(taixe7Tk, "079096007704", "790196007704", "B2", "Đã duyệt", admin);
        TaiXe tx8 = taoTaiXe(taixe8Tk, "079098008805", "790198008805", "B2", "Chờ duyệt", admin);

        // Phương tiện cho các tài xế mới
        Xe xeBanTai2 = xeRepo.findById("51D-24680").orElseThrow();
        Xe xeTaiNho4 = taoXe("51C-88401", tx4, "Xe tải nhỏ", "1200", "3.2x1.6x1.7 m");
        Xe xeMay4 = taoXe("59D2-88401", tx4, "Xe máy", "45", "60x40x40 cm");
        taoXe("51C-88409", tx4, "Xe tải thùng", "2500", "4.3x1.8x1.9 m");

        Xe xeTaiNho5 = taoXe("51C-88502", tx5, "Xe tải nhỏ", "1000", "3.0x1.6x1.6 m");
        Xe xeMay5 = taoXe("59E1-88502", tx5, "Xe máy", "40", "55x40x40 cm");

        Xe xeTaiNho6 = taoXe("51C-88603", tx6, "Xe tải nhỏ", "1000", "3.0x1.6x1.6 m");
        Xe xeMay6 = taoXe("59F1-88603", tx6, "Xe máy", "35", "55x40x40 cm");

        Xe xeTaiNho7 = taoXe("51C-88704", tx7, "Xe tải nhỏ", "1000", "2.8x1.5x1.5 m");
        Xe xeMay7 = taoXe("59G1-88704", tx7, "Xe máy", "35", "50x40x40 cm");

        Xe xeBanTai8 = taoXe("51D-88805", tx8, "Xe bán tải", "850", "2.1x1.5x0.8 m");

        LocalDateTime now = LocalDateTime.now();

        // Giấy tờ minh chứng đang "Chờ duyệt" cho taixe8 (để Admin demo xem chi tiết & duyệt giấy tờ)
        taoGiayTo(tx8, null, "CCCD mặt trước", "/uploads/drivers/demo-cccd-truoc-tx8.png", "Chờ duyệt", now.minusHours(3));
        taoGiayTo(tx8, null, "CCCD mặt sau", "/uploads/drivers/demo-cccd-sau-tx8.png", "Chờ duyệt", now.minusHours(3));
        taoGiayTo(tx8, null, "GPLX hạng B2", "/uploads/drivers/demo-gplx-b2-tx8.png", "Chờ duyệt", now.minusHours(3));
        taoGiayTo(tx8, xeBanTai8, "Cà-vẹt xe", "/uploads/drivers/demo-cavet-51D88805.png", "Chờ duyệt", now.minusHours(2));
        taoGiayTo(tx8, xeBanTai8, "Bảo hiểm", "/uploads/drivers/demo-baohiem-51D88805.png", "Chờ duyệt", now.minusHours(2));
        taoGiayTo(tx8, xeBanTai8, "Đăng kiểm", "/uploads/drivers/demo-dangkiem-51D88805.png", "Chờ duyệt", now.minusHours(2));

        // Giấy tờ "Đã duyệt" mẫu cho taixe4 (để giao diện hồ sơ đẹp)
        taoGiayTo(tx4, null, "CCCD mặt trước", "/uploads/drivers/demo-cccd-truoc-tx4.png", "Đã duyệt", now.minusDays(20));
        taoGiayTo(tx4, null, "CCCD mặt sau", "/uploads/drivers/demo-cccd-sau-tx4.png", "Đã duyệt", now.minusDays(20));
        taoGiayTo(tx4, null, "GPLX hạng C", "/uploads/drivers/demo-gplx-c-tx4.png", "Đã duyệt", now.minusDays(20));
        taoGiayTo(tx4, xeTaiNho4, "Cà-vẹt xe", "/uploads/drivers/demo-cavet-51C88401.png", "Đã duyệt", now.minusDays(20));
        taoGiayTo(tx4, xeTaiNho4, "Bảo hiểm", "/uploads/drivers/demo-baohiem-51C88401.png", "Đã duyệt", now.minusDays(20));
        taoGiayTo(tx4, xeTaiNho4, "Đăng kiểm", "/uploads/drivers/demo-dangkiem-51C88401.png", "Đã duyệt", now.minusDays(20));

        // =========================================================================
        // 1. LỊCH SỬ CHUYẾN HOÀN THÀNH + ĐÁNH GIÁ ĐỂ TẠO THANG SAO RÕ RỆT
        //    - taixe4: 5.0★ (5, 5, 5)
        //    - taixe2: 4.5★ (đã có 5★ ở c6 + thêm 4★ ở đây)
        //    - taixe5: 4.3★ (5, 4, 4)
        //    - taixe6: 3.3★ (4, 3, 3)
        //    - taixe7: 2.5★ (3, 2)
        // =========================================================================
        Chuyen hTx2 = taoChuyenHoanThanhDemo(khach3, tx2, xeBanTai2, admin,
                "Giao 12 thùng nước giải khát Quận 4 sang Quận 7",
                "88 Hoàng Diệu, Quận 4, TP.HCM", "200 Nguyễn Thị Thập, Quận 7, TP.HCM",
                "10.759500,106.701200", "10.736800,106.716500", "320", "Hàng tiêu dùng", "Xe bán tải",
                "260000", "DEMO-V6-ESC-01", now.minusDays(6), false, BigDecimal.ZERO, 2);
        taoDanhGia(hTx2, khach3, taixe2Tk, 4, "Xe sạch sẽ, bốc xếp tốt, trễ nhẹ 10 phút do kẹt xe.", now.minusDays(6));

        // taixe4: 3 chuyến 5★ -> 5.0★
        Chuyen hTx4a = taoChuyenHoanThanhDemo(khach1, tx4, xeTaiNho4, admin,
                "Chuyển dàn máy tính văn phòng Quận 1 sang Bình Thạnh",
                "33 Lê Duẩn, Quận 1, TP.HCM", "90 Ung Văn Khiêm, Bình Thạnh, TP.HCM",
                "10.781100,106.700500", "10.802200,106.719100", "450", "Hàng tiêu dùng", "Xe tải nhỏ",
                "400000", "DEMO-V6-ESC-02", now.minusDays(9), false, BigDecimal.ZERO, 2);
        taoDanhGia(hTx4a, khach1, taixe4Tk, 5, "Tài xế cực kỳ chuyên nghiệp, chằng buộc rất kỹ!", now.minusDays(9));

        Chuyen hTx4b = taoChuyenHoanThanhDemo(khach2, tx4, xeTaiNho4, admin,
                "Vận chuyển tủ hồ sơ gỗ Quận 3 sang Phú Nhuận",
                "120 Võ Văn Tần, Quận 3, TP.HCM", "45 Hoàng Văn Thụ, Phú Nhuận, TP.HCM",
                "10.774900,106.688100", "10.799500,106.678900", "520", "Đồ nội thất", "Xe tải nhỏ",
                "420000", "DEMO-V6-ESC-03", now.minusDays(7), false, BigDecimal.ZERO, 2);
        taoDanhGia(hTx4b, khach2, taixe4Tk, 5, "Đúng giờ tuyệt đối, hỗ trợ bưng bê nhiệt tình.", now.minusDays(7));

        Chuyen hTx4c = taoChuyenHoanThanhDemo(khach3, tx4, xeMay4, admin,
                "Giao gấp mẫu hợp đồng in màu Phú Nhuận sang Quận 1",
                "185 Phan Xích Long, Phú Nhuận, TP.HCM", "10 Nguyễn Huệ, Quận 1, TP.HCM",
                "10.799100,106.687300", "10.774100,106.703900", "4", "Tài liệu / Bưu phẩm", "Xe máy",
                "95000", "DEMO-V6-ESC-04", now.minusDays(4), true, new BigDecimal("25000"), 1);
        taoDanhGia(hTx4c, khach3, taixe4Tk, 5, "Giao nhanh đúng hẹn trong 40 phút, rất hài lòng!", now.minusDays(4));

        // taixe5: 3 chuyến (5★, 4★, 4★) -> 4.3★
        Chuyen hTx5a = taoChuyenHoanThanhDemo(khach1, tx5, xeTaiNho5, admin,
                "Giao 18 thùng hàng gia dụng Quận 7 sang Quận 5",
                "75 Nguyễn Văn Linh, Quận 7, TP.HCM", "190 Hùng Vương, Quận 5, TP.HCM",
                "10.729500,106.706100", "10.757900,106.669500", "380", "Hàng tiêu dùng", "Xe tải nhỏ",
                "330000", "DEMO-V6-ESC-05", now.minusDays(8), false, BigDecimal.ZERO, 2);
        taoDanhGia(hTx5a, khach1, taixe5Tk, 5, "Tài xế vui vẻ, giá hợp lý, giao đúng hẹn.", now.minusDays(8));

        Chuyen hTx5b = taoChuyenHoanThanhDemo(khach2, tx5, xeTaiNho5, admin,
                "Chuyển kệ trưng bày cửa hàng Quận 10 sang Tân Bình",
                "250 Ba Tháng Hai, Quận 10, TP.HCM", "88 Hoàng Hoa Thám, Tân Bình, TP.HCM",
                "10.768900,106.665400", "10.799400,106.647800", "420", "Đồ nội thất", "Xe tải nhỏ",
                "360000", "DEMO-V6-ESC-06", now.minusDays(5), false, BigDecimal.ZERO, 2);
        taoDanhGia(hTx5b, khach2, taixe5Tk, 4, "Giao hàng an toàn, liên lạc rõ ràng.", now.minusDays(5));

        Chuyen hTx5c = taoChuyenHoanThanhDemo(khach3, tx5, xeMay5, admin,
                "Giao bưu kiện thời trang Phú Nhuận sang Quận 3",
                "150 Phan Đăng Lưu, Phú Nhuận, TP.HCM", "220 Điện Biên Phủ, Quận 3, TP.HCM",
                "10.801200,106.684500", "10.781900,106.688900", "10", "Hàng tiêu dùng", "Xe máy",
                "70000", "DEMO-V6-ESC-07", now.minusDays(3), false, BigDecimal.ZERO, 1);
        taoDanhGia(hTx5c, khach3, taixe5Tk, 4, "Ổn áp, giao gọn lẹ.", now.minusDays(3));

        // taixe6: 3 chuyến (4★, 3★, 3★) -> 3.3★ (gồm 1 chuyến bị khiếu nại chấp nhận hoàn 80k!)
        Chuyen hTx6a = taoChuyenHoanThanhDemo(khach1, tx6, xeTaiNho6, admin,
                "Vận chuyển 25 thùng giấy in Tân Bình sang Quận 1",
                "110 Cộng Hòa, Tân Bình, TP.HCM", "65 Pasteur, Quận 1, TP.HCM",
                "10.801500,106.652400", "10.777600,106.698900", "500", "Hàng tiêu dùng", "Xe tải nhỏ",
                "310000", "DEMO-V6-ESC-08", now.minusDays(7), false, BigDecimal.ZERO, 2);
        taoDanhGia(hTx6a, khach1, taixe6Tk, 4, "Giá mềm, xe tới hơi chậm 15 phút.", now.minusDays(7));

        Chuyen hTx6b = taoChuyenHoanThanhDemo(khach2, tx6, xeTaiNho6, admin,
                "Chuyển 10 thùng gốm sứ Quận 6 sang Quận 10",
                "120 Hậu Giang, Quận 6, TP.HCM", "400 Lý Thái Tổ, Quận 10, TP.HCM",
                "10.747800,106.638200", "10.768200,106.671200", "300", "Hàng tiêu dùng", "Xe tải nhỏ",
                "320000", "DEMO-V6-ESC-09", now.minusDays(4), false, BigDecimal.ZERO, 3);
        taoDanhGia(hTx6b, khach2, taixe6Tk, 3, "Bị móp 2 thùng hàng do xếp chồng quá cao, đã được hỗ trợ hoàn một phần.", now.minusDays(4));

        Chuyen hTx6c = taoChuyenHoanThanhDemo(khach3, tx6, xeMay6, admin,
                "Giao đơn hàng phụ kiện điện thoại Tân Bình sang Gò Vấp",
                "55 Trường Chinh, Tân Bình, TP.HCM", "300 Quang Trung, Gò Vấp, TP.HCM",
                "10.805100,106.637800", "10.831200,106.665400", "12", "Hàng tiêu dùng", "Xe máy",
                "65000", "DEMO-V6-ESC-10", now.minusDays(2), false, BigDecimal.ZERO, 2);
        taoDanhGia(hTx6c, khach3, taixe6Tk, 3, "Giao được nhưng ít cập nhật vị trí.", now.minusDays(2));

        // taixe7: 2 chuyến (3★, 2★) -> 2.5★ (chuyến thứ 2 là Giao nhanh 1h bị trễ 2 giờ!)
        Chuyen hTx7a = taoChuyenHoanThanhDemo(khach2, tx7, xeTaiNho7, admin,
                "Vận chuyển sắt thép nhẹ Bình Tân sang Quận 11",
                "200 Tên Lửa, Bình Tân, TP.HCM", "90 Lạc Long Quân, Quận 11, TP.HCM",
                "10.749100,106.612200", "10.766900,106.645100", "650", "Vật liệu xây dựng", "Xe tải nhỏ",
                "290000", "DEMO-V6-ESC-11", now.minusDays(5), false, BigDecimal.ZERO, 3);
        taoDanhGia(hTx7a, khach2, taixe7Tk, 3, "Giá rẻ nhưng giao trễ hơn dự kiến 1 tiếng.", now.minusDays(5));

        Chuyen hTx7bLate = taoChuyenHoanThanhDemo(khach3, tx7, xeMay7, admin,
                "Giao gấp mẫu bánh kem sự kiện Phú Nhuận sang Quận 1 (Giao nhanh 1h)",
                "185 Phan Xích Long, Phú Nhuận, TP.HCM", "92 Nam Kỳ Khởi Nghĩa, Quận 1, TP.HCM",
                "10.799100,106.687300", "10.774500,106.699100", "6", "Hàng tiêu dùng", "Xe máy",
                "85000", "DEMO-V6-ESC-12", now.minusDays(1).minusHours(4), true, new BigDecimal("25000"), 2);
        // Cố tình để giao thực tế trễ 2 giờ (> 60 phút) so với bắt đầu -> hiển thị trên tab Chuyến bị phạt & Hoàn tiền
        hTx7bLate.setTgGiaoThucTe(hTx7bLate.getThoiGianBatDau().plusHours(2));
        chuyenRepo.save(hTx7bLate);
        taoDanhGia(hTx7bLate, khach3, taixe7Tk, 2, "Đặt giao nhanh 1h nhưng tài xế giao trễ gần 2 tiếng, hệ thống đã hoàn 25k phí nhanh.", now.minusDays(1));

        // =========================================================================
        // 2. VÍ & SAO KÊ CHO CÁC TÀI XẾ MỚI + YÊU CẦU RÚT TIỀN
        // =========================================================================
        Vi vi4 = layHoacTaoVi(taixe4Tk, new BigDecimal("3250000"));
        taoGiaoDichVi(vi4, "Giải ngân", new BigDecimal("360000"), new BigDecimal("2785000"),
                "Giải ngân chuyến #" + hTx4a.getMaChuyen(), hTx4a, now.minusDays(9));
        taoGiaoDichVi(vi4, "Giải ngân", new BigDecimal("378000"), new BigDecimal("3163000"),
                "Giải ngân chuyến #" + hTx4b.getMaChuyen(), hTx4b, now.minusDays(7));
        taoGiaoDichVi(vi4, "Giải ngân", new BigDecimal("87000"), new BigDecimal("3250000"),
                "Giải ngân chuyến #" + hTx4c.getMaChuyen(), hTx4c, now.minusDays(4));

        Vi vi5 = layHoacTaoVi(taixe5Tk, new BigDecimal("1850000"));
        taoGiaoDichVi(vi5, "Giải ngân", new BigDecimal("297000"), new BigDecimal("1460000"),
                "Giải ngân chuyến #" + hTx5a.getMaChuyen(), hTx5a, now.minusDays(8));
        taoGiaoDichVi(vi5, "Giải ngân", new BigDecimal("324000"), new BigDecimal("1780000"),
                "Giải ngân chuyến #" + hTx5b.getMaChuyen(), hTx5b, now.minusDays(5));

        Vi vi6 = layHoacTaoVi(taixe6Tk, new BigDecimal("1120000"));
        taoGiaoDichVi(vi6, "Giải ngân", new BigDecimal("288000"), new BigDecimal("1200000"),
                "Giải ngân chuyến #" + hTx6b.getMaChuyen(), hTx6b, now.minusDays(4));
        taoGiaoDichVi(vi6, "Phạt / Truy thu khiếu nại", new BigDecimal("80000"), new BigDecimal("1120000"),
                "Truy thu hoàn tiền khiếu nại chuyến #" + hTx6b.getMaChuyen(), hTx6b, now.minusDays(3));

        Vi vi7 = layHoacTaoVi(taixe7Tk, new BigDecimal("640000"));
        taoGiaoDichVi(vi7, "Giải ngân", new BigDecimal("261000"), new BigDecimal("586000"),
                "Giải ngân chuyến #" + hTx7a.getMaChuyen(), hTx7a, now.minusDays(5));
        taoGiaoDichVi(vi7, "Giải ngân", new BigDecimal("54000"), new BigDecimal("640000"),
                "Giải ngân chuyến #" + hTx7bLate.getMaChuyen() + " (đã khấu trừ 25.000đ phí giao nhanh do giao trễ > 1h)",
                hTx7bLate, now.minusDays(1));

        NganHang tcb = nganHangRepo.findByTenNH("Techcombank (TCB)")
                .orElseGet(() -> nganHangRepo.findAll().get(0));
        rutTienRepo.save(RutTien.builder()
                .vi(vi4).nganHang(tcb).soTaiKhoan("190368889999").tenChuTK("NGUYEN MINH TUAN")
                .soTien(new BigDecimal("500000")).trangThai("Chờ xử lý")
                .thoiGianYC(now.minusHours(3)).build());

        // =========================================================================
        // 3. CHUYẾN BỊ PHẠT HỦY + KHIẾU NẠI ĐÃ XỬ LÝ + KHIẾU NẠI MỚI CHỜ ADMIN
        // =========================================================================
        // 3A. Chuyến bị khách hủy ở bước 2 -> phạt 20% = 70.000đ bù vào ví taixe5
        BaiDang bdCancelled = taoBaiDangChiTiet(khach3, "Chuyển tủ lạnh công nghiệp Quận 7 sang Quận 2",
                "100 Nguyễn Thị Thập, Quận 7, TP.HCM", "45 Xuân Thủy, Quận 2, TP.HCM",
                "10.739200,106.712300", "10.803500,106.734100", "280", "Hàng tiêu dùng", "Xe tải nhỏ",
                now.minusDays(2), new BigDecimal("350000"), false, BigDecimal.ZERO, "Đã hủy", admin);
        BaoGia bgCancelled = taoBaoGiaChiTiet(bdCancelled, tx5, xeTaiNho5, "350000", "Được chọn",
                now.minusDays(2), now.minusDays(2).plusHours(2), now.minusDays(1), "Xe có bửng nâng hỗ trợ lên xuống");
        Chuyen cCancelled = taoChuyen(bgCancelled, 2, null, now.minusDays(2), false, null);
        taoGiaoDich(cCancelled, "DEMO-V6-ESC-CANCEL", "350000", "Đã hoàn tiền", "0", "0", now.minusDays(2));
        huyChuyenRepo.save(HuyChuyen.builder()
                .chuyen(cCancelled)
                .nguoiHuy(khach3)
                .lyDo("Khách đổi lịch giao hàng đột xuất khi tài xế đã di chuyển tới gần điểm lấy.")
                .thoiGianHuy(now.minusDays(2).plusMinutes(45))
                .phiHuy(new BigDecimal("70000"))
                .build());
        taoGiaoDichVi(vi5, "Phí hủy nhận được", new BigDecimal("70000"), new BigDecimal("1850000"),
                "Bù phí hủy 20% chuyến #" + cCancelled.getMaChuyen(), cCancelled, now.minusDays(2).plusMinutes(45));

        // 3B. Khiếu nại ĐÃ XỬ LÝ (Chấp nhận hoàn 80.000đ trên chuyến hTx6b)
        LoaiKhieuNai loaiHuHong = loaiKhieuNaiRepo.findByTenLoaiKN("Hàng hóa bị hư hỏng")
                .orElseGet(() -> loaiKhieuNaiRepo.findAll().get(0));
        khieuNaiRepo.save(KhieuNai.builder()
                .chuyen(hTx6b)
                .nguoiGui(khach2)
                .loaiKhieuNai(loaiHuHong)
                .noiDung("2 thùng gốm sứ bị móp góc và vỡ 3 chén do xếp hàng không lót xốp.")
                .deNghi("Hoàn 80.000đ chi phí hư hại")
                .thoiGianGui(now.minusDays(4).plusHours(3))
                .ketQua("Chấp nhận")
                .soTienHoan(new BigDecimal("80000"))
                .ghiChuXL("Admin xác minh ảnh hiện trường đúng phản ánh — chấp nhận hoàn 80.000đ cho khách và truy thu ví tài xế.")
                .nguoiXL(admin)
                .thoiGianXL(now.minusDays(3))
                .build());

        // 3C. Chuyến bước 4 (Đã giao) kèm 1 Khiếu nại MỚI đang chờ Admin xử lý
        BaiDang bdDisputePending = taoBaiDangChiTiet(khach3, "Giao 6 thùng linh kiện máy in Tân Bình sang Quận 1",
                "120 Cộng Hòa, Tân Bình, TP.HCM", "45 Lý Tự Trọng, Quận 1, TP.HCM",
                "10.801800,106.651200", "10.775500,106.700200", "180", "Hàng tiêu dùng", "Xe tải nhỏ",
                now.minusHours(5), new BigDecimal("280000"), false, BigDecimal.ZERO, "Đã chọn tài xế", admin);
        BaoGia bgDisputePending = taoBaoGiaChiTiet(bdDisputePending, tx6, xeTaiNho6, "280000", "Được chọn",
                now.minusHours(5), now.minusHours(3), now.plusHours(10), "Giao trực tiếp tận kho");
        Chuyen cDisputePending = taoChuyen(bgDisputePending, 4, "Có 1 thùng bị rách vỏ ngoài", now.minusHours(4), false, null);
        cDisputePending.setTgGiaoThucTe(now.minusHours(1));
        chuyenRepo.save(cDisputePending);
        taoGiaoDich(cDisputePending, "DEMO-V6-ESC-DISP", "280000", "Đang giữ trung gian", null, null, now.minusHours(4));
        khieuNaiRepo.save(KhieuNai.builder()
                .chuyen(cDisputePending)
                .nguoiGui(khach3)
                .loaiKhieuNai(loaiHuHong)
                .noiDung("1 thùng hộp mực bị rách ướt do không phủ bạt khi đi mưa, khách đề nghị hỗ trợ 50% cước.")
                .deNghi("Hoàn 140.000đ")
                .thoiGianGui(now.minusMinutes(25))
                .build());

        // =========================================================================
        // 4. BÀI ĐĂNG MỞ CÓ NHIỀU BÁO GIÁ CẠNH TRANH ĐỂ DEMO LỌC SAO & SO SÁNH GIÁ
        //    (Thuộc khach@demo.com -> vào /quotes tự mở ngay bài có 5 báo giá!)
        // =========================================================================
        // Post A: Xe tải nhỏ — 5 báo giá (giá tăng dần nhưng sao tăng dần từ 2.5★ -> 5.0★)
        BaiDang pCompareStar = taoBaiDangChiTiet(khach1, showcaseMarker,
                "22 Lê Lợi, Quận 1, TP.HCM", "180 Võ Văn Ngân, Thủ Đức, TP.HCM",
                "10.773400,106.701900", "10.850900,106.768800", "650", "Hàng tiêu dùng", "Xe tải nhỏ",
                now.plusHours(6), new BigDecimal("360000"), false, BigDecimal.ZERO, "Đã duyệt", admin);

        BaoGia qCompare7 = taoBaoGiaChiTiet(pCompareStar, tx7, xeTaiNho7, "290000", "Còn hiệu lực",
                now.plusHours(6), now.plusHours(9), now.plusDays(30), "Giá tiết kiệm nhất, xe sẵn ở Bình Tân");
        taoBaoGiaChiTiet(pCompareStar, tx6, xeTaiNho6, "315000", "Còn hiệu lực",
                now.plusHours(6), now.plusHours(8).plusMinutes(30), now.plusDays(30), "Nhận chạy trong ngày, hỗ trợ kéo xe đẩy");
        BaoGia qCompare5 = taoBaoGiaChiTiet(pCompareStar, tx5, xeTaiNho5, "345000", "Còn hiệu lực",
                now.plusHours(5).plusMinutes(30), now.plusHours(8), now.plusDays(30), "Xe thùng kín sạch sẽ, giao đúng hẹn");
        taoBaoGiaChiTiet(pCompareStar, tx2, xeBanTai2, "360000", "Còn hiệu lực",
                now.plusHours(5), now.plusHours(7).plusMinutes(30), now.plusDays(30), "Chuyên tuyến Q1 - Thủ Đức, có dây ràng");
        BaoGia qCompare4 = taoBaoGiaChiTiet(pCompareStar, tx4, xeTaiNho4, "385000", "Còn hiệu lực",
                now.plusHours(5), now.plusHours(7), now.plusDays(30), "Tài xế 5 sao, thùng chống sốc + hỗ trợ bốc xếp tận nơi");

        // Tin nhắn thương lượng chưa đọc gắn với đơn pCompareStar -> sáng chấm đỏ ở mục Tin nhắn thương lượng
        taoTinNhan(pCompareStar, qCompare4, taixe4Tk, khach1,
                "Chào anh, em đang ở gần Quận 1, xe thùng kín có bạt che mưa và hỗ trợ khiêng đồ lên lầu ạ!",
                now.minusMinutes(18));
        taoTinNhan(pCompareStar, qCompare5, taixe5Tk, khach1,
                "Anh cần lấy sớm trước 2h chiều em giảm nhẹ 10k nhé.",
                now.minusMinutes(12));
        taoTinNhan(pCompareStar, qCompare7, taixe7Tk, khach1,
                "Em báo giá 290k thấp nhất sàn, anh chốt em qua liền.",
                now.minusMinutes(8));

        // Post B: Giao nhanh 1h ⚡ (Xe máy, phụ phí 25.000đ) — 4 báo giá ≤ 60 phút từ 4 mức sao
        BaiDang pCompareExpress = taoBaiDangChiTiet(khach1, "Giao gấp hồ sơ đấu thầu Quận 1 sang Quận 3 (Giao nhanh 1h)",
                "37 Tôn Đức Thắng, Quận 1, TP.HCM", "150 Nam Kỳ Khởi Nghĩa, Quận 3, TP.HCM",
                "10.780500,106.706200", "10.783400,106.688100", "3", "Tài liệu / Bưu phẩm", "Xe máy",
                now.plusHours(1), new BigDecimal("70000"), true, new BigDecimal("25000"), "Đã duyệt", admin);

        taoBaoGiaChiTiet(pCompareExpress, tx7, xeMay7, "55000", "Còn hiệu lực",
                now.plusHours(1), now.plusHours(1).plusMinutes(55), now.plusDays(30), "Nhận giao liền giá mềm");
        taoBaoGiaChiTiet(pCompareExpress, tx6, xeMay6, "62000", "Còn hiệu lực",
                now.plusHours(1), now.plusHours(1).plusMinutes(50), now.plusDays(30), "Có túi chống nước bảo vệ hồ sơ");
        taoBaoGiaChiTiet(pCompareExpress, tx5, xeMay5, "68000", "Còn hiệu lực",
                now.plusHours(1), now.plusHours(1).plusMinutes(45), now.plusDays(30), "Đang ở gần trung tâm Q1, giao trong 45 phút");
        taoBaoGiaChiTiet(pCompareExpress, tx4, xeMay4, "75000", "Còn hiệu lực",
                now.plusHours(1), now.plusHours(1).plusMinutes(35), now.plusDays(30), "Cam kết giao tận tay trong 35 phút, 100% đúng hẹn");

        // =========================================================================
        // 5. THÊM BÀI ĐĂNG MỞ ĐA DẠNG LOẠI XE CHO BẢN TIN TÀI XẾ (/driver/feed) + 1 BÀI CHỜ DUYỆT
        // =========================================================================
        taoBaiDangChiTiet(khach2, "Giao hỏa tốc đơn thuốc & vật tư y tế Quận 3 sang Phú Nhuận",
                "200 Hai Bà Trưng, Quận 3, TP.HCM", "95 Phan Đăng Lưu, Phú Nhuận, TP.HCM",
                "10.787500,106.691500", "10.802100,106.686500", "8", "Hàng tiêu dùng", "Xe máy",
                now.plusHours(2), new BigDecimal("85000"), true, new BigDecimal("25000"), "Đã duyệt", admin);

        taoBaiDangChiTiet(khach3, "Chuyển 15 chậu cây cảnh văn phòng Quận 7 sang Bình Thạnh",
                "450 Nguyễn Hữu Thọ, Quận 7, TP.HCM", "220 Điện Biên Phủ, Bình Thạnh, TP.HCM",
                "10.735100,106.701800", "10.801200,106.711200", "350", "Hàng tiêu dùng", "Xe bán tải",
                now.plusHours(8), new BigDecimal("320000"), false, BigDecimal.ZERO, "Đã duyệt", admin);

        taoBaiDangChiTiet(khach2, "Vận chuyển bộ sofa & bàn trà Tân Bình sang Thảo Điền Quận 2",
                "320 Hoàng Văn Thụ, Tân Bình, TP.HCM", "18 Quốc Hương, Quận 2, TP.HCM",
                "10.799800,106.662500", "10.804800,106.733500", "700", "Đồ nội thất", "Xe tải nhỏ",
                now.plusDays(1), new BigDecimal("480000"), false, BigDecimal.ZERO, "Đã duyệt", admin);

        taoBaiDangChiTiet(khach3, "Chở 40 bao xi măng & gạch ốp lát Bình Chánh sang Thủ Đức",
                "800 Nguyễn Văn Linh, Bình Chánh, TP.HCM", "550 Xa lộ Hà Nội, Thủ Đức, TP.HCM",
                "10.717800,106.631200", "10.848200,106.784500", "1800", "Vật liệu xây dựng", "Xe tải thùng",
                now.plusDays(1).plusHours(4), new BigDecimal("950000"), false, BigDecimal.ZERO, "Đã duyệt", admin);

        taoBaiDangChiTiet(khach3, "Chuyển kho quần áo thời trang 30 thùng Quận 10 sang Gò Vấp",
                "155 Sư Vạn Hạnh, Quận 10, TP.HCM", "410 Phan Văn Trị, Gò Vấp, TP.HCM",
                "10.770500,106.667900", "10.826500,106.688900", "550", "Hàng tiêu dùng", "Xe tải nhỏ",
                now.plusDays(2), new BigDecimal("410000"), false, BigDecimal.ZERO, "Chờ duyệt", admin);

        // Bài mẫu V6: đã đăng 25 phút, chưa có tài xế báo giá -> hiện ngay Banner Gợi ý tăng giá trên "Đơn đăng của tôi".
        BaiDang pBoostDemo = taoBaiDangChiTiet(khach1, "Cần gấp xe tải nhỏ chuyển máy móc Quận 5 sang Bình Tân (chưa có báo giá)",
                "280 An Dương Vương, Quận 5, TP.HCM", "10 Tên Lửa, Bình Tân, TP.HCM",
                "10.762600,106.682700", "10.749100,106.612200", "450", "Hàng tiêu dùng", "Xe tải nhỏ",
                now.plusHours(4), new BigDecimal("420000"), false, BigDecimal.ZERO, "Đã duyệt", admin);
        pBoostDemo.setNgayDang(LocalDateTime.now().minusMinutes(25));
        baiDangRepo.save(pBoostDemo);

        // =========================================================================
        // 6. THÔNG BÁO MỚI CHO KHÁCH & ADMIN
        // =========================================================================
        taoThongBao(khach1, "Báo giá mới", "Đơn thiết bị văn phòng Q1 → Thủ Đức vừa nhận 5 báo giá từ 2.5★ đến 5.0★!", false);
        taoThongBao(khach1, "Báo giá mới", "Đơn Giao nhanh 1h hồ sơ đấu thầu đã có 4 tài xế báo giá.", false);
        taoThongBao(admin, "HO_SO_TAI_XE_CHO_DUYET", "Tài xế Bùi Thành Công (taixe8@demo.com) vừa nộp 6 giấy tờ hồ sơ & xe 51D-88805 — đang chờ duyệt.", false);
        taoThongBao(admin, "Khiếu nại mới", "Khách Trần Thị Hương vừa gửi khiếu nại hư hỏng hàng hóa trên chuyến #" + cDisputePending.getMaChuyen() + ".", false);
        taoThongBao(admin, "Yêu cầu rút tiền", "Tài xế Nguyễn Minh Tuấn yêu cầu rút 500.000 đ về Techcombank.", false);
    }

    private BaiDang taoBaiDangChiTiet(TaiKhoan kh, String tieuDe, String diemLay, String diemGiao,
            String toaDoLay, String toaDoGiao, String khoiLuong, String tenLoaiHang, String tenLoaiXe,
            LocalDateTime thoiGianLay, BigDecimal giaMongMuon, boolean giaoNhanh, BigDecimal phiDichVuThem,
            String trangThai, TaiKhoan admin) {
        return baiDangRepo.save(BaiDang.builder()
                .khachHang(kh)
                .loaiHang(loaiHangRepo.findByTenLoaiHang(tenLoaiHang).orElseThrow())
                .loaiXe(loaiXeRepo.findByTenLoaiXe(tenLoaiXe).orElseThrow())
                .tieuDe(tieuDe)
                .diemLay(diemLay)
                .diemGiao(diemGiao)
                .toaDoLay(toaDoLay)
                .toaDoGiao(toaDoGiao)
                .khoiLuongKg(new BigDecimal(khoiLuong))
                .kichThuoc("80x60x50 cm")
                .thoiGianLay(thoiGianLay)
                .giaMongMuon(giaMongMuon)
                .giaoNhanh(giaoNhanh)
                .phiDichVuThem(phiDichVuThem != null ? phiDichVuThem : BigDecimal.ZERO)
                .nguoiNhan("Anh Minh (Người nhận)")
                .sdtNguoiNhan("0909888666")
                .ghiChu(giaoNhanh ? "Ưu tiên giao nhanh trong 60 phút kể từ lúc lấy hàng." : "Liên hệ trước 15 phút khi tới nơi.")
                .trangThai(trangThai)
                .nguoiDuyet("Chờ duyệt".equals(trangThai) ? null : admin)
                // Bài đang mở cần ngayDang = now để không bị Scheduler tự hủy khi khởi động demo.
                .ngayDang("Đã duyệt".equals(trangThai) ? LocalDateTime.now() : LocalDateTime.now().minusHours(12))
                .build());
    }

    private BaoGia taoBaoGiaChiTiet(BaiDang bd, TaiXe tx, Xe xe, String gia, String trangThai,
            LocalDateTime tgLay, LocalDateTime tgGiao, LocalDateTime hieuLucDen, String ghiChu) {
        return baoGiaRepo.save(BaoGia.builder()
                .baiDang(bd)
                .taiXe(tx)
                .xe(xe)
                .giaBao(new BigDecimal(gia))
                .tgLayDuKien(tgLay)
                .tgGiaoDuKien(tgGiao)
                .hieuLucDen(hieuLucDen)
                .ghiChu(ghiChu)
                .trangThai(trangThai)
                .build());
    }

    private Chuyen taoChuyenHoanThanhDemo(TaiKhoan kh, TaiXe tx, Xe xe, TaiKhoan admin,
            String tieuDe, String diemLay, String diemGiao, String toaDoLay, String toaDoGiao,
            String khoiLuong, String tenLoaiHang, String tenLoaiXe, String gia, String maGDCong,
            LocalDateTime batDau, boolean giaoNhanh, BigDecimal phiNhanh, int soGioGiao) {
        BaiDang bd = taoBaiDangChiTiet(kh, tieuDe, diemLay, diemGiao, toaDoLay, toaDoGiao,
                khoiLuong, tenLoaiHang, tenLoaiXe, batDau, new BigDecimal(gia), giaoNhanh, phiNhanh,
                "Hoàn thành", admin);
        BaoGia bg = taoBaoGiaChiTiet(bd, tx, xe, gia, "Được chọn",
                batDau, batDau.plusHours(Math.max(1, soGioGiao)), batDau.plusDays(1), "Báo giá chuyến hoàn thành");
        Chuyen ch = taoChuyen(bg, 5, "Nguyên vẹn", batDau, true, batDau.plusHours(soGioGiao).plusMinutes(20));
        ch.setTgGiaoThucTe(batDau.plusHours(soGioGiao));
        chuyenRepo.save(ch);
        BigDecimal total = new BigDecimal(gia);
        BigDecimal hoaHong = total.multiply(new BigDecimal("0.10"));
        BigDecimal giaiNgan = total.subtract(hoaHong);
        taoGiaoDich(ch, maGDCong, gia, "Đã giải ngân", hoaHong.toPlainString(), giaiNgan.toPlainString(), batDau);
        return ch;
    }

    private void taoDanhGia(Chuyen c, TaiKhoan nguoiDG, TaiKhoan nguoiDuocDG, int soSao,
            String nhanXet, LocalDateTime thoiGian) {
        if (!danhGiaRepo.existsByChuyen_MaChuyenAndNguoiDanhGia_MaTK(c.getMaChuyen(), nguoiDG.getMaTK())) {
            danhGiaRepo.save(DanhGia.builder()
                    .chuyen(c)
                    .nguoiDanhGia(nguoiDG)
                    .nguoiDuocDG(nguoiDuocDG)
                    .soSao(soSao)
                    .nhanXet(nhanXet)
                    .thoiGian(thoiGian)
                    .build());
        }
    }

    private void taoGiayTo(TaiXe tx, Xe xe, String loaiGT, String duongDan, String trangThai, LocalDateTime ngayTaiLen) {
        giayToRepo.save(GiayTo.builder()
                .taiXe(tx)
                .xe(xe)
                .loaiGT(loaiGT)
                .duongDan(duongDan)
                .trangThai(trangThai)
                .ngayTaiLen(ngayTaiLen)
                .build());
    }

    /** Chuyển các đường dẫn demo PDF cũ (/uploads/demo-*.pdf) sang ảnh PNG thật (/uploads/drivers/demo-*.png). */
    private void fixDemoDocumentUrls() {
        for (GiayTo gt : giayToRepo.findAll()) {
            String path = gt.getDuongDan();
            if (path != null && path.startsWith("/uploads/demo-") && path.endsWith(".pdf")) {
                String fixed = "/uploads/drivers/" + path.substring("/uploads/".length(), path.length() - 4) + ".png";
                gt.setDuongDan(fixed);
                giayToRepo.save(gt);
            }
        }
    }

    /** Đảm bảo mọi xe của các tài xế demo "Đã duyệt" đều có đủ giấy tờ bắt buộc ở trạng thái "Đã duyệt". */
    private void ensureApprovedDemoVehicleDocs() {
        LocalDateTime now = LocalDateTime.now().minusDays(15);
        for (TaiXe tx : taiXeRepo.findByTrangThaiDuyetOrderByMaTXDesc("Đã duyệt")) {
            String email = tx.getTaiKhoan() != null ? tx.getTaiKhoan().getEmail() : "";
            if (email == null || !email.endsWith("@demo.com")) continue;
            for (Xe xe : xeRepo.findByTaiXe_MaTX(tx.getMaTX())) {
                List<GiayTo> docs = giayToRepo.findByXe_BienSo(xe.getBienSo());
                boolean isMoto = xe.getLoaiXe() != null && "Xe máy".equalsIgnoreCase(xe.getLoaiXe().getTenLoaiXe());
                if (docs.stream().noneMatch(g -> g.getLoaiGT().toLowerCase().contains("cà-vẹt"))) {
                    taoGiayTo(tx, xe, "Cà-vẹt xe", "/uploads/drivers/demo-cavet-51C88401.png", "Đã duyệt", now);
                }
                if (docs.stream().noneMatch(g -> g.getLoaiGT().toLowerCase().contains("bảo hiểm"))) {
                    taoGiayTo(tx, xe, "Bảo hiểm", "/uploads/drivers/demo-baohiem-51C88401.png", "Đã duyệt", now);
                }
                if (!isMoto && docs.stream().noneMatch(g -> g.getLoaiGT().toLowerCase().contains("đăng kiểm"))) {
                    taoGiayTo(tx, xe, "Đăng kiểm", "/uploads/drivers/demo-dangkiem-51C88401.png", "Đã duyệt", now);
                }
            }
        }
    }

    private TaiXe taoTaiXe(TaiKhoan tk, String cccd, String soGPLX, String maHang, String trangThai, TaiKhoan admin) {
        return taiXeRepo.findById(tk.getMaTK()).orElseGet(() -> {
            HangGplx hang = hangGplxRepo.findById(maHang).orElseThrow();
            return taiXeRepo.save(TaiXe.builder()
                    .taiKhoan(tk)
                    .ngaySinh(LocalDate.of(1993, 3, 10))
                    .cccd(cccd)
                    .soGPLX(soGPLX)
                    .hangGplx(hang)
                    .ngayHetHanGPLX(LocalDate.now().plusYears(4))
                    .trangThaiDuyet(trangThai)
                    .nguoiDuyet("Đã duyệt".equals(trangThai) ? admin : null)
                    .ngayDuyet("Đã duyệt".equals(trangThai) ? LocalDateTime.now() : null)
                    .build());
        });
    }

    private Xe taoXe(String bienSo, TaiXe tx, String tenLoaiXe, String taiTrongKg, String kichThuoc) {
        return xeRepo.findById(bienSo).orElseGet(() -> xeRepo.save(Xe.builder()
                .bienSo(bienSo)
                .taiXe(tx)
                .loaiXe(loaiXeRepo.findByTenLoaiXe(tenLoaiXe).orElseThrow())
                .taiTrongKg(new BigDecimal(taiTrongKg))
                .kichThuoc(kichThuoc)
                .hanDangKiem("Xe máy".equals(tenLoaiXe) ? null : LocalDate.now().plusYears(1))
                .hanBaoHiem(LocalDate.now().plusYears(1))
                .build()));
    }

    private BaiDang taoBaiDang(TaiKhoan kh, String tieuDe, String diemLay, String diemGiao,
            String toaDoLay, String toaDoGiao, String khoiLuong, String tenLoaiHang, String tenLoaiXe,
            LocalDateTime thoiGianLay, BigDecimal giaMongMuon, String trangThai, TaiKhoan admin) {
        return baiDangRepo.save(BaiDang.builder()
                .khachHang(kh)
                .loaiHang(loaiHangRepo.findByTenLoaiHang(tenLoaiHang).orElseThrow())
                .loaiXe(loaiXeRepo.findByTenLoaiXe(tenLoaiXe).orElseThrow())
                .tieuDe(tieuDe)
                .diemLay(diemLay)
                .diemGiao(diemGiao)
                .toaDoLay(toaDoLay)
                .toaDoGiao(toaDoGiao)
                .khoiLuongKg(new BigDecimal(khoiLuong))
                .kichThuoc("60x40x40 cm")
                .thoiGianLay(thoiGianLay)
                .giaMongMuon(giaMongMuon)
                .giaoNhanh(false)
                .phiDichVuThem(BigDecimal.ZERO)
                .nguoiNhan("Người nhận demo")
                .sdtNguoiNhan("0909888777")
                .ghiChu("Dữ liệu mẫu để demo và kiểm thử.")
                .trangThai(trangThai)
                .nguoiDuyet("Chờ duyệt".equals(trangThai) ? null : admin)
                .ngayDang(LocalDateTime.now().minusDays(2))
                .build());
    }

    private BaoGia taoBaoGia(BaiDang bd, TaiXe tx, Xe xe, String gia, String trangThai, LocalDateTime tgLay) {
        return baoGiaRepo.save(BaoGia.builder()
                .baiDang(bd)
                .taiXe(tx)
                .xe(xe)
                .giaBao(new BigDecimal(gia))
                .tgLayDuKien(tgLay)
                .tgGiaoDuKien(tgLay.plusHours(3))
                .hieuLucDen(LocalDateTime.now().plusHours(24))
                .ghiChu("Báo giá mẫu")
                .trangThai(trangThai)
                .build());
    }

    private Chuyen taoChuyen(BaoGia bg, int thuTu, String tinhTrang, LocalDateTime batDau,
            boolean daNhan, LocalDateTime tgXacNhan) {
        Chuyen c = chuyenRepo.save(Chuyen.builder()
                .baoGia(bg)
                .trangThaiChuyen(trangThaiChuyenRepo.findByThuTu(thuTu).orElseThrow())
                .thoiGianBatDau(batDau)
                .tgGiaoThucTe(thuTu >= 4 ? batDau.plusHours(2) : null)
                .tinhTrangHang(tinhTrang)
                .khachDaNhan(daNhan)
                .tgXacNhanNhan(tgXacNhan)
                .build());
        for (int i = 1; i <= thuTu; i++) {
            lichSuTTRepo.save(LichSuTrangThai.builder()
                    .chuyen(c)
                    .trangThaiChuyen(trangThaiChuyenRepo.findByThuTu(i).orElseThrow())
                    .thoiGian(batDau.plusMinutes(30L * i))
                    .build());
        }
        return c;
    }

    private void taoGiaoDich(Chuyen c, String maGDCong, String soTien, String trangThai,
            String hoaHong, String giaiNgan, LocalDateTime thoiGian) {
        giaoDichRepo.save(GiaoDich.builder()
                .chuyen(c)
                .maGDCong(maGDCong)
                .soTien(new BigDecimal(soTien))
                .phuongThuc("Cổng thanh toán")
                .trangThai(trangThai)
                .hoaHong(hoaHong != null ? new BigDecimal(hoaHong) : null)
                .tienGiaiNgan(giaiNgan != null ? new BigDecimal(giaiNgan) : null)
                .thoiGian(thoiGian)
                .build());
    }

    private Vi layHoacTaoVi(TaiKhoan tk, BigDecimal soDu) {
        Vi vi = viRepo.findById(tk.getMaTK())
                .orElseGet(() -> viRepo.save(Vi.builder().taiKhoan(tk).soDu(BigDecimal.ZERO).build()));
        if (vi.getSoDu() == null || vi.getSoDu().compareTo(BigDecimal.ZERO) == 0) {
            vi.setSoDu(soDu);
            vi = viRepo.save(vi);
        }
        return vi;
    }

    private void taoGiaoDichVi(Vi vi, String tenLoai, BigDecimal soTien, BigDecimal soDuSau,
            String noiDung, Chuyen chuyen, LocalDateTime thoiGian) {
        giaoDichViRepo.save(GiaoDichVi.builder()
                .vi(vi)
                .chuyen(chuyen)
                .loaiGdVi(loaiGdViRepo.findByTenLoaiGD(tenLoai).orElseThrow())
                .soTien(soTien)
                .soDuSau(soDuSau)
                .noiDung(noiDung)
                .thoiGian(thoiGian)
                .build());
    }

    private void taoViTri(Chuyen c, double viDo, double kinhDo, LocalDateTime thoiGian) {
        viTriRepo.save(ViTri.builder()
                .chuyen(c)
                .viDo(viDo)
                .kinhDo(kinhDo)
                .thoiGian(thoiGian)
                .build());
    }

    private void taoTinNhan(BaiDang bd, BaoGia bg, TaiKhoan nguoiGui, TaiKhoan nguoiNhan,
            String noiDung, LocalDateTime thoiGian) {
        tinNhanRepo.save(TinNhan.builder()
                .baiDang(bd)
                .baoGia(bg)
                .nguoiGui(nguoiGui)
                .nguoiNhan(nguoiNhan)
                .noiDung(noiDung)
                .thoiGian(thoiGian)
                .build());
    }

    private void taoThongBao(TaiKhoan tk, String loaiSuKien, String noiDung, boolean daDoc) {
        thongBaoRepo.save(ThongBao.builder()
                .taiKhoan(tk)
                .loaiSuKien(loaiSuKien)
                .noiDung(noiDung)
                .daDoc(daDoc)
                .thoiGian(LocalDateTime.now().minusHours(1))
                .build());
    }
}