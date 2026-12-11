package com.doan.backend.config;

import com.doan.backend.entity.*;
import com.doan.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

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

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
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

    private void createDemoUserIfAbsent(NhomNguoiDung nhom, String hoTen, String sdt, String email, String rawPass,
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
    }

    private void seedRbac() {
        NhomChucNang gTaiKhoan = getOrCreateNhomCN("Tài khoản");
        NhomChucNang gVanChuyen = getOrCreateNhomCN("Vận chuyển");
        NhomChucNang gTaiChinh = getOrCreateNhomCN("Tài chính");
        NhomChucNang gQuanTri = getOrCreateNhomCN("Quản trị");

        ChucNang cnProfile = getOrCreateCN(gTaiKhoan, "Hồ sơ cá nhân", "/profile", true, 1);
        ChucNang cnDriverProfile = getOrCreateCN(gTaiKhoan, "Hồ sơ & Phương tiện", "/driver/profile", true, 2);
        ChucNang cnCustomerPosts = getOrCreateCN(gVanChuyen, "Bài đăng vận chuyển", "/customer/posts", true, 3);
        ChucNang cnDriverFeed = getOrCreateCN(gVanChuyen, "Bản tin đơn hàng", "/driver/feed", true, 4);
        ChucNang cnQuotes = getOrCreateCN(gVanChuyen, "So sánh báo giá", "/quotes", false, 5);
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

    private ChucNang getOrCreateCN(NhomChucNang nhom, String ten, String url, boolean hienThi, int thuTu) {
        return chucNangRepo.findByUrl(url)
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
}