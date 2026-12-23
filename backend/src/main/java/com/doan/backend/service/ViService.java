package com.doan.backend.service;

import com.doan.backend.dto.RutTienRequest;
import com.doan.backend.entity.*;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ViService {
    private final ViRepository viRepo;
    private final GiaoDichViRepository gdViRepo;
    private final RutTienRepository rutTienRepo;
    private final GiaoDichRepository giaoDichRepo;
    private final ChuyenRepository chuyenRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final LoaiGdViRepository loaiGdViRepo;
    private final NganHangRepository nganHangRepo;
    private final ThamSoService thamSoService;
    private final ThongBaoService thongBaoService;
    private final NhatKyService nhatKyService;

    @Transactional
    public Vi getOrCreateVi(Integer maTK) {
        return viRepo.findByIdForUpdate(maTK).orElseGet(() -> {
            TaiKhoan tk = taiKhoanRepo.findById(maTK)
                    .orElseThrow(() -> new NoSuchElementException("Không tìm thấy tài khoản #" + maTK));
            return viRepo.save(Vi.builder().taiKhoan(tk).soDu(BigDecimal.ZERO).build());
        });
    }

    @Transactional
    public void giaiNganChoTaiXe(Integer maChuyen) {
        giaiNganVoiHoanTien(maChuyen, BigDecimal.ZERO);
    }

    @Transactional
    public void giaiNganVoiHoanTien(Integer maChuyen, BigDecimal soTienHoan) {
        Optional<GiaoDich> optGd = giaoDichRepo.findTopByChuyen_MaChuyenOrderByThoiGianDesc(maChuyen);
        if (optGd.isEmpty()) return;
        GiaoDich gd = optGd.get();
        BigDecimal hoan = (soTienHoan != null) ? soTienHoan : BigDecimal.ZERO;

        // Trường hợp chuyến đã hoàn thành & đã giải ngân trước đó (Bước 5), nay Admin duyệt hoàn tiền khiếu nại -> truy thu trừ ví tài xế
        if ("Đã giải ngân".equals(gd.getTrangThai())) {
            if (hoan.compareTo(BigDecimal.ZERO) <= 0) {
                return;
            }
            if (hoan.compareTo(gd.getSoTien()) > 0) {
                throw new RuntimeException("Số tiền hoàn vượt quá tổng tiền giao dịch!");
            }
            Chuyen chuyen = chuyenRepo.findById(maChuyen).orElseThrow();
            Integer maTX = chuyen.getBaoGia().getTaiXe().getMaTX();
            Vi vi = getOrCreateVi(maTX);
            BigDecimal newBalance = vi.getSoDu().subtract(hoan);
            vi.setSoDu(newBalance);
            viRepo.save(vi);

            LoaiGdVi loaiTruyThu = loaiGdViRepo.findByTenLoaiGD("Phạt / Truy thu khiếu nại")
                    .orElseGet(() -> loaiGdViRepo.save(new LoaiGdVi(null, "Phạt / Truy thu khiếu nại", -1)));
            gdViRepo.save(GiaoDichVi.builder()
                    .vi(vi)
                    .chuyen(chuyen)
                    .loaiGdVi(loaiTruyThu)
                    .soTien(hoan)
                    .soDuSau(newBalance)
                    .noiDung("Truy thu hoàn tiền khiếu nại Chuyến #" + maChuyen + " (-" + hoan + "đ)")
                    .thoiGian(LocalDateTime.now())
                    .build());

            gd.setTrangThai("Đã hoàn tiền");
            giaoDichRepo.save(gd);

            thongBaoService.guiThongBao(maTX, "TRUY_THU_VI",
                    "Ví của bạn bị trừ -" + hoan + "đ để hoàn tiền khiếu nại cho Chuyến #" + maChuyen);
            return;
        }

        if (!"Đang giữ trung gian".equals(gd.getTrangThai())) {
            return;
        }

        Chuyen chuyen = chuyenRepo.findById(maChuyen).orElseThrow();
        BigDecimal tongTien = gd.getSoTien();
        BigDecimal phanConLai = tongTien.subtract(hoan);
        if (phanConLai.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Số tiền hoàn vượt quá tổng tiền giao dịch!");
        }

        if (phanConLai.compareTo(BigDecimal.ZERO) == 0) {
            gd.setHoaHong(BigDecimal.ZERO);
            gd.setTienGiaiNgan(BigDecimal.ZERO);
            gd.setTrangThai("Đã hoàn tiền");
            giaoDichRepo.save(gd);
            return;
        }

        BigDecimal tyLeHoaHong = thamSoService.getDecimal("TS01"); // e.g. 10
        BigDecimal hoaHong = phanConLai.multiply(tyLeHoaHong)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        BigDecimal tienGiaiNgan = phanConLai.subtract(hoaHong);

        gd.setHoaHong(hoaHong);
        gd.setTienGiaiNgan(tienGiaiNgan);
        gd.setTrangThai(hoan.compareTo(BigDecimal.ZERO) > 0 ? "Đã hoàn tiền" : "Đã giải ngân");
        giaoDichRepo.save(gd);

        Integer maTX = chuyen.getBaoGia().getTaiXe().getMaTX();
        Vi vi = getOrCreateVi(maTX);
        BigDecimal newBalance = vi.getSoDu().add(tienGiaiNgan);
        vi.setSoDu(newBalance);
        viRepo.save(vi);

        LoaiGdVi loaiGiaiNgan = loaiGdViRepo.findByTenLoaiGD("Giải ngân").orElseThrow();
        gdViRepo.save(GiaoDichVi.builder()
                .vi(vi)
                .chuyen(chuyen)
                .loaiGdVi(loaiGiaiNgan)
                .soTien(tienGiaiNgan)
                .soDuSau(newBalance)
                .noiDung("Giải ngân Chuyến #" + maChuyen + " (Hoa hồng " + tyLeHoaHong + "%: " + hoaHong + "đ)")
                .thoiGian(LocalDateTime.now())
                .build());

        thongBaoService.guiThongBao(maTX, "GIAI_NGAN_VI",
                "Ví của bạn vừa được cộng +" + tienGiaiNgan + "đ từ Chuyến #" + maChuyen);
    }

    @Transactional
    public void congTienPhiHuy(Integer maTX, Chuyen chuyen, BigDecimal phiHuy) {
        if (phiHuy == null || phiHuy.compareTo(BigDecimal.ZERO) <= 0) return;
        Vi vi = getOrCreateVi(maTX);
        BigDecimal newBalance = vi.getSoDu().add(phiHuy);
        vi.setSoDu(newBalance);
        viRepo.save(vi);

        LoaiGdVi loaiPhiHuy = loaiGdViRepo.findByTenLoaiGD("Phí hủy nhận được").orElseThrow();
        gdViRepo.save(GiaoDichVi.builder()
                .vi(vi)
                .chuyen(chuyen)
                .loaiGdVi(loaiPhiHuy)
                .soTien(phiHuy)
                .soDuSau(newBalance)
                .noiDung("Phí hủy nhận được từ Chuyến #" + chuyen.getMaChuyen())
                .thoiGian(LocalDateTime.now())
                .build());

        thongBaoService.guiThongBao(maTX, "PHI_HUY",
                "Bạn nhận được +" + phiHuy + "đ phí hủy từ Chuyến #" + chuyen.getMaChuyen());
    }

    @Transactional
    public Map<String, Object> getViCuaToi(TaiKhoan currentUser) {
        Vi vi = getOrCreateVi(currentUser.getMaTK());
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("maTK", vi.getMaTK());
        m.put("hoTen", vi.getTaiKhoan().getHoTen());
        m.put("soDu", vi.getSoDu());
        return m;
    }

    public List<Map<String, Object>> getSaoKe(Integer maTK) {
        return gdViRepo.findByVi_MaTKOrderByThoiGianDesc(maTK).stream().map(g -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("maGDV", g.getMaGDV());
            m.put("maChuyen", g.getChuyen() != null ? g.getChuyen().getMaChuyen() : null);
            m.put("loaiGD", g.getLoaiGdVi().getTenLoaiGD());
            m.put("dau", g.getLoaiGdVi().getDau());
            m.put("soTien", g.getSoTien());
            m.put("soDuSau", g.getSoDuSau());
            m.put("noiDung", g.getNoiDung());
            m.put("thoiGian", g.getThoiGian());
            return m;
        }).toList();
    }

    @Transactional
    public Map<String, Object> taoLenhRutTien(TaiKhoan currentUser, RutTienRequest req) {
        if (!Integer.valueOf(2).equals(currentUser.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Chỉ Tài xế mới có thể rút tiền từ ví!");
        }
        BigDecimal minRut = thamSoService.getDecimal("TS06");
        if (req.getSoTien().compareTo(minRut) < 0) {
            throw new RuntimeException("Số tiền rút tối thiểu là " + minRut + "đ (QĐ9)!");
        }

        String normInput = normalizeName(req.getTenChuTK());
        String normOwner = normalizeName(currentUser.getHoTen());
        if (!normInput.equals(normOwner)) {
            throw new RuntimeException("Tên chủ tài khoản ngân hàng phải khớp với họ tên tài xế (" + currentUser.getHoTen() + ") (QĐ9)!");
        }

        Vi vi = getOrCreateVi(currentUser.getMaTK());
        if (req.getSoTien().compareTo(vi.getSoDu()) > 0) {
            throw new RuntimeException("Số dư ví không đủ để thực hiện lệnh rút tiền!");
        }

        NganHang nh = nganHangRepo.findById(req.getMaNH())
                .orElseThrow(() -> new RuntimeException("Ngân hàng không tồn tại!"));

        BigDecimal newBalance = vi.getSoDu().subtract(req.getSoTien());
        vi.setSoDu(newBalance);
        viRepo.save(vi);

        LoaiGdVi loaiRut = loaiGdViRepo.findByTenLoaiGD("Rút tiền").orElseThrow();
        gdViRepo.save(GiaoDichVi.builder()
                .vi(vi)
                .loaiGdVi(loaiRut)
                .soTien(req.getSoTien())
                .soDuSau(newBalance)
                .noiDung("Yêu cầu rút tiền về " + nh.getTenNH() + " - " + req.getSoTaiKhoan())
                .thoiGian(LocalDateTime.now())
                .build());

        RutTien rt = rutTienRepo.save(RutTien.builder()
                .vi(vi)
                .nganHang(nh)
                .soTaiKhoan(req.getSoTaiKhoan().trim())
                .tenChuTK(req.getTenChuTK().trim())
                .soTien(req.getSoTien())
                .trangThai("Chờ xử lý")
                .thoiGianYC(LocalDateTime.now())
                .build());

        return toRutTienDto(rt);
    }

    public List<Map<String, Object>> getLichSuRutTien(Integer maTK) {
        return rutTienRepo.findByVi_MaTKOrderByThoiGianYCDesc(maTK).stream().map(this::toRutTienDto).toList();
    }

    public List<Map<String, Object>> getDanhSachRutTienAdmin(String trangThai) {
        List<RutTien> list = (trangThai == null || trangThai.isBlank())
                ? rutTienRepo.findAll()
                : rutTienRepo.findByTrangThaiOrderByThoiGianYCAsc(trangThai);
        return list.stream().map(this::toRutTienDto).toList();
    }

    @Transactional
    public Map<String, Object> adminXuLyRutTien(Integer maRT, TaiKhoan admin, String ketQua) {
        RutTien rt = rutTienRepo.findById(maRT)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy lệnh rút tiền #" + maRT));
        if (!"Chờ xử lý".equals(rt.getTrangThai())) {
            throw new RuntimeException("Lệnh rút tiền đã được xử lý trước đó!");
        }
        String kq = ketQua.trim();
        if (!"Hoàn tất".equals(kq) && !"Từ chối".equals(kq)) {
            throw new RuntimeException("Trạng thái xử lý phải là 'Hoàn tất' hoặc 'Từ chối'!");
        }

        rt.setTrangThai(kq);
        rutTienRepo.save(rt);

        Integer maTX = rt.getVi().getMaTK();
        if ("Từ chối".equals(kq)) {
            Vi vi = getOrCreateVi(maTX);
            BigDecimal refundedBalance = vi.getSoDu().add(rt.getSoTien());
            vi.setSoDu(refundedBalance);
            viRepo.save(vi);

            LoaiGdVi loaiHoan = loaiGdViRepo.findByTenLoaiGD("Hoàn tiền").orElseThrow();
            gdViRepo.save(GiaoDichVi.builder()
                    .vi(vi)
                    .loaiGdVi(loaiHoan)
                    .soTien(rt.getSoTien())
                    .soDuSau(refundedBalance)
                    .noiDung("Hoàn tiền do từ chối lệnh rút #" + maRT)
                    .thoiGian(LocalDateTime.now())
                    .build());
        }

        nhatKyService.ghiNhatKy(admin.getMaTK(), "XU_LY_RUT_TIEN", "RUTTIEN", String.valueOf(maRT),
                "Cập nhật lệnh rút #" + maRT + " -> " + kq);
        thongBaoService.guiThongBao(maTX, "RUT_TIEN",
                "Yêu cầu rút tiền #" + maRT + " (" + rt.getSoTien() + "đ) đã chuyển trạng thái: " + kq);

        return toRutTienDto(rt);
    }

    private String normalizeName(String s) {
        return s == null ? "" : s.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private Map<String, Object> toRutTienDto(RutTien rt) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("maRT", rt.getMaRT());
        m.put("maTK", rt.getVi().getMaTK());
        m.put("tenTaiXe", rt.getVi().getTaiKhoan().getHoTen());
        m.put("tenNH", rt.getNganHang().getTenNH());
        m.put("soTaiKhoan", rt.getSoTaiKhoan());
        m.put("tenChuTK", rt.getTenChuTK());
        m.put("soTien", rt.getSoTien());
        m.put("trangThai", rt.getTrangThai());
        m.put("thoiGianYC", rt.getThoiGianYC());
        return m;
    }
}
