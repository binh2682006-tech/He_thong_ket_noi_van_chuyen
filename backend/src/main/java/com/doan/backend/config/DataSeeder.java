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
                new LoaiGdVi(null, "Phí hủy nhận được", 1));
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
                new ThamSo("TS13", new BigDecimal("8"), "Độ dài mật khẩu tối thiểu (ký tự)"));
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
        ChucNang cnQuotes = getOrCreateCN(gVanChuyen, "Báo giá đơn hàng", "/quotes", true, 5);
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