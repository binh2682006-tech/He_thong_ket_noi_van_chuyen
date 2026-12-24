package com.doan.backend.service;

import com.doan.backend.dto.BaiDangRequest;
import com.doan.backend.entity.*;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BaiDangService {
    private final BaiDangRepository baiDangRepo;
    private final AnhBaiDangRepository anhRepo;
    private final LoaiHangRepository loaiHangRepo;
    private final LoaiXeRepository loaiXeRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final ChuyenRepository chuyenRepo;
    private final BaoGiaRepository baoGiaRepo;
    private final ThamSoService thamSoService;
    private final ThongBaoService thongBaoService;

    private static final BigDecimal PHI_GIAO_NHANH_MAC_DINH = new BigDecimal("25000");
    private static final BigDecimal PHI_GIAO_NHANH_TOI_THIEU = new BigDecimal("10000");

    private BigDecimal resolvePhiGiaoNhanh(LoaiXe loaiXe, boolean giaoNhanh, BigDecimal requestedFee) {
        if (!giaoNhanh) {
            return BigDecimal.ZERO;
        }
        if (loaiXe == null || !"Xe máy".equalsIgnoreCase(loaiXe.getTenLoaiXe())) {
            throw new RuntimeException("Dịch vụ Giao nhanh 1h chỉ áp dụng cho phương tiện Xe máy!");
        }
        if (requestedFee == null || requestedFee.compareTo(BigDecimal.ZERO) == 0) {
            return PHI_GIAO_NHANH_MAC_DINH;
        }
        if (requestedFee.compareTo(PHI_GIAO_NHANH_TOI_THIEU) < 0) {
            throw new RuntimeException("Phí giao nhanh 1h tối thiểu là 10.000đ!");
        }
        return requestedFee;
    }

    @Transactional
    public Map<String, Object> taoBaiDang(TaiKhoan currentUser, BaiDangRequest req) {
        if (!Integer.valueOf(1).equals(currentUser.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Chỉ Khách hàng mới được tạo bài đăng vận chuyển!");
        }
        validatePostRules(req);

        LoaiHang loaiHang = loaiHangRepo.findById(req.getMaLoaiHang())
                .orElseThrow(() -> new RuntimeException("Loại hàng không tồn tại!"));
        if (Boolean.TRUE.equals(loaiHang.getLaHangCam())) {
            throw new RuntimeException("Không được phép đăng vận chuyển Hàng cấm (QĐ3)!");
        }
        LoaiXe loaiXe = loaiXeRepo.findById(req.getMaLoaiXe())
                .orElseThrow(() -> new RuntimeException("Loại xe không tồn tại!"));
        TaiKhoan kh = taiKhoanRepo.findById(currentUser.getMaTK()).orElseThrow();

        boolean giaoNhanh = Boolean.TRUE.equals(req.getGiaoNhanh());
        BigDecimal phiThem = resolvePhiGiaoNhanh(loaiXe, giaoNhanh, req.getPhiDichVuThem());
        PricingHelper.kiemTraKhoiLuong(loaiXe, req.getKhoiLuongKg());
        PricingHelper.kiemTraGia(loaiXe, req.getToaDoLay(), req.getToaDoGiao(),
                req.getKhoiLuongKg(), giaoNhanh, phiThem, req.getGiaMongMuon());

        BaiDang bd = BaiDang.builder()
                .khachHang(kh)
                .loaiHang(loaiHang)
                .loaiXe(loaiXe)
                .tieuDe(req.getTieuDe().trim())
                .diemLay(req.getDiemLay().trim())
                .diemGiao(req.getDiemGiao().trim())
                .toaDoLay(req.getToaDoLay())
                .toaDoGiao(req.getToaDoGiao())
                .khoiLuongKg(req.getKhoiLuongKg())
                .kichThuoc(req.getKichThuoc())
                .thoiGianLay(req.getThoiGianLay())
                .giaMongMuon(req.getGiaMongMuon())
                .giaoNhanh(giaoNhanh)
                .phiDichVuThem(phiThem)
                .nguoiNhan(req.getNguoiNhan().trim())
                .sdtNguoiNhan(req.getSdtNguoiNhan().trim())
                .ghiChu(req.getGhiChu())
                .trangThai("Đã duyệt")
                .ngayDang(LocalDateTime.now())
                .thoiGianDayDon(LocalDateTime.now())
                .build();

        BaiDang saved = baiDangRepo.save(bd);
        saveImages(saved, req.getDanhSachAnh());
        return toBaiDangDto(saved);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getBaiDangCuaToi(Integer maKH) {
        List<BaiDang> list = baiDangRepo.findByKhachHang_MaTKOrderByNgayDangDesc(maKH);
        List<Map<String, Object>> res = new ArrayList<>();
        for (BaiDang bd : list) {
            res.add(toBaiDangDto(bd));
        }
        return res;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getChiTiet(Integer maBD) {
        BaiDang bd = baiDangRepo.findById(maBD)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bài đăng #" + maBD));
        return toBaiDangDto(bd);
    }

    @Transactional
    public Map<String, Object> capNhatBaiDang(Integer maBD, TaiKhoan currentUser, BaiDangRequest req) {
        BaiDang bd = baiDangRepo.findById(maBD)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bài đăng #" + maBD));
        if (!bd.getKhachHang().getMaTK().equals(currentUser.getMaTK())) {
            throw new ForbiddenException("Bạn không có quyền sửa bài đăng của người khác!");
        }
        if (!"Chờ duyệt".equals(bd.getTrangThai()) && !"Đã duyệt".equals(bd.getTrangThai())) {
            throw new RuntimeException("Chỉ được sửa bài đăng khi đang ở trạng thái Chờ duyệt hoặc Đã duyệt!");
        }
        validatePostRules(req);

        LoaiHang loaiHang = loaiHangRepo.findById(req.getMaLoaiHang())
                .orElseThrow(() -> new RuntimeException("Loại hàng không tồn tại!"));
        if (Boolean.TRUE.equals(loaiHang.getLaHangCam())) {
            throw new RuntimeException("Không được phép đăng vận chuyển Hàng cấm (QĐ3)!");
        }
        LoaiXe loaiXe = loaiXeRepo.findById(req.getMaLoaiXe())
                .orElseThrow(() -> new RuntimeException("Loại xe không tồn tại!"));

        boolean giaoNhanh = Boolean.TRUE.equals(req.getGiaoNhanh());
        BigDecimal phiThemCapNhat = resolvePhiGiaoNhanh(loaiXe, giaoNhanh, req.getPhiDichVuThem());
        PricingHelper.kiemTraKhoiLuong(loaiXe, req.getKhoiLuongKg());
        PricingHelper.kiemTraGia(loaiXe, req.getToaDoLay(), req.getToaDoGiao(),
                req.getKhoiLuongKg(), giaoNhanh, phiThemCapNhat, req.getGiaMongMuon());

        bd.setLoaiHang(loaiHang);
        bd.setLoaiXe(loaiXe);
        bd.setTieuDe(req.getTieuDe().trim());
        bd.setDiemLay(req.getDiemLay().trim());
        bd.setDiemGiao(req.getDiemGiao().trim());
        bd.setToaDoLay(req.getToaDoLay());
        bd.setToaDoGiao(req.getToaDoGiao());
        bd.setKhoiLuongKg(req.getKhoiLuongKg());
        bd.setKichThuoc(req.getKichThuoc());
        bd.setThoiGianLay(req.getThoiGianLay());
        bd.setGiaMongMuon(req.getGiaMongMuon());
        bd.setGiaoNhanh(giaoNhanh);
        bd.setPhiDichVuThem(phiThemCapNhat);
        bd.setNguoiNhan(req.getNguoiNhan().trim());
        bd.setSdtNguoiNhan(req.getSdtNguoiNhan().trim());
        bd.setGhiChu(req.getGhiChu());
        // Hậu kiểm: bài đã lên bản tin khi khách sửa đơn vẫn giữ trạng thái "Đã duyệt".

        BaiDang saved = baiDangRepo.save(bd);
        if (req.getDanhSachAnh() != null) {
            anhRepo.deleteByBaiDang_MaBD(maBD);
            saveImages(saved, req.getDanhSachAnh());
        }
        return toBaiDangDto(saved);
    }

    @Transactional
    public Map<String, Object> tangGiaBaiDang(Integer maBD, TaiKhoan currentUser, BigDecimal giaMoi) {
        BaiDang bd = baiDangRepo.findById(maBD)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bài đăng #" + maBD));
        if (!bd.getKhachHang().getMaTK().equals(currentUser.getMaTK())) {
            throw new ForbiddenException("Bạn không có quyền tăng giá bài đăng của người khác!");
        }
        if (!"Đã duyệt".equals(bd.getTrangThai())) {
            throw new RuntimeException("Chỉ được tăng giá bài đăng đang ở trạng thái Đã duyệt (hiện tại: " + bd.getTrangThai() + ")!");
        }
        if (giaMoi == null || giaMoi.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Giá mới phải lớn hơn 0!");
        }
        if (bd.getGiaMongMuon() != null && giaMoi.compareTo(bd.getGiaMongMuon()) <= 0) {
            throw new RuntimeException("Giá mới phải cao hơn giá mong muốn hiện tại (" + bd.getGiaMongMuon().toPlainString() + "đ)!");
        }
        PricingHelper.kiemTraGia(bd.getLoaiXe(), bd.getToaDoLay(), bd.getToaDoGiao(),
                bd.getKhoiLuongKg(), bd.getGiaoNhanh(), bd.getPhiDichVuThem(), giaMoi);

        bd.setGiaMongMuon(giaMoi);
        bd.setThoiGianDayDon(LocalDateTime.now());
        bd.setSoLanTangGia((bd.getSoLanTangGia() != null ? bd.getSoLanTangGia() : 0) + 1);
        bd.setDaGoiYTangGia(false);
        BaiDang saved = baiDangRepo.save(bd);

        for (BaoGia bg : baoGiaRepo.findByBaiDang_MaBDOrderByGiaBaoAsc(maBD)) {
            if ("Còn hiệu lực".equals(bg.getTrangThai())) {
                thongBaoService.guiThongBao(bg.getTaiXe().getMaTX(), "TANG_GIA_BAI_DANG",
                        "Khách hàng vừa tăng giá mong muốn đơn #" + maBD + " lên " + giaMoi.toPlainString() + "đ.");
            }
        }
        return toBaiDangDto(saved);
    }

    @Transactional
    public Map<String, Object> huyBaiDang(Integer maBD, TaiKhoan currentUser) {
        BaiDang bd = baiDangRepo.findById(maBD)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bài đăng #" + maBD));
        if (!bd.getKhachHang().getMaTK().equals(currentUser.getMaTK())) {
            throw new ForbiddenException("Bạn không có quyền hủy bài đăng của người khác!");
        }
        if (!"Chờ duyệt".equals(bd.getTrangThai()) && !"Đã duyệt".equals(bd.getTrangThai())) {
            throw new RuntimeException("Không thể hủy bài đăng ở trạng thái: " + bd.getTrangThai());
        }
        bd.setTrangThai("Đã hủy");
        return toBaiDangDto(baiDangRepo.save(bd));
    }

    private void validatePostRules(BaiDangRequest req) {
        if (req.getDiemLay().trim().equalsIgnoreCase(req.getDiemGiao().trim())) {
            throw new RuntimeException("Điểm lấy hàng và điểm giao hàng không được trùng nhau (QĐ3)!");
        }
        if (!req.getThoiGianLay().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("Thời gian lấy hàng phải lớn hơn hiện tại!");
        }
    }

    private void saveImages(BaiDang bd, List<String> urls) {
        if (urls == null) return;
        for (String url : urls) {
            if (url != null && !url.isBlank()) {
                anhRepo.save(AnhBaiDang.builder().baiDang(bd).duongDan(url.trim()).build());
            }
        }
    }

    public Map<String, Object> toBaiDangDto(BaiDang bd) {
        List<String> anhList = anhRepo.findByBaiDang_MaBD(bd.getMaBD())
                .stream().map(AnhBaiDang::getDuongDan).toList();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("maBD", bd.getMaBD());
        m.put("maKH", bd.getKhachHang().getMaTK());
        m.put("tenKH", bd.getKhachHang().getHoTen());
        m.put("maLoaiHang", bd.getLoaiHang().getMaLoaiHang());
        m.put("tenLoaiHang", bd.getLoaiHang().getTenLoaiHang());
        m.put("maLoaiXe", bd.getLoaiXe().getMaLoaiXe());
        m.put("tenLoaiXe", bd.getLoaiXe().getTenLoaiXe());
        m.put("tieuDe", bd.getTieuDe());
        m.put("diemLay", bd.getDiemLay());
        m.put("diemGiao", bd.getDiemGiao());
        m.put("toaDoLay", bd.getToaDoLay());
        m.put("toaDoGiao", bd.getToaDoGiao());
        m.put("khoiLuongKg", bd.getKhoiLuongKg());
        m.put("kichThuoc", bd.getKichThuoc());
        m.put("thoiGianLay", bd.getThoiGianLay());
        m.put("giaMongMuon", bd.getGiaMongMuon());
        m.put("giaoNhanh", bd.getGiaoNhanh());
        m.put("phiDichVuThem", bd.getPhiDichVuThem());
        m.put("nguoiNhan", bd.getNguoiNhan());
        m.put("sdtNguoiNhan", bd.getSdtNguoiNhan());
        m.put("ghiChu", bd.getGhiChu());
        m.put("trangThai", bd.getTrangThai());
        m.put("maChuyen", chuyenRepo.findFirstByBaoGia_BaiDang_MaBDOrderByMaChuyenDesc(bd.getMaBD())
                .map(Chuyen::getMaChuyen).orElse(null));
        m.put("soBaoGia", baoGiaRepo.countByBaiDang_MaBDAndTrangThai(bd.getMaBD(), "Còn hiệu lực"));
        m.put("tongBaoGia", baoGiaRepo.countByBaiDang_MaBD(bd.getMaBD()));
        m.put("lyDoTuChoi", bd.getLyDoTuChoi());
        m.put("ngayDang", bd.getNgayDang());
        m.put("daGoiYTangGia", Boolean.TRUE.equals(bd.getDaGoiYTangGia()));
        m.put("thoiGianGoiYTangGia", bd.getThoiGianGoiYTangGia());
        m.put("thoiGianDayDon", bd.getThoiGianDayDon());
        m.put("soLanTangGia", bd.getSoLanTangGia() != null ? bd.getSoLanTangGia() : 0);
        long soBaoGia = baoGiaRepo.countByBaiDang_MaBDAndTrangThai(bd.getMaBD(), "Còn hiệu lực");
        LocalDateTime hanTuHuy = "Đã duyệt".equals(bd.getTrangThai()) ? tinhHanTuHuy(bd) : null;
        m.put("hanTuHuy", hanTuHuy);
        m.put("canGoiYTangGia", canGoiYTangGia(bd, soBaoGia, LocalDateTime.now()));
        Map<String, Object> bangGia = PricingHelper.tinhGia(bd.getLoaiXe(), bd.getToaDoLay(), bd.getToaDoGiao(),
                bd.getKhoiLuongKg(), bd.getGiaoNhanh(), bd.getPhiDichVuThem());
        m.put("giaDeXuat", bangGia.get("giaDeXuat"));
        m.put("giaMin", bangGia.get("giaMin"));
        m.put("giaMax", bangGia.get("giaMax"));
        m.put("danhSachAnh", anhList);
        return m;
    }

    /** Mốc thời gian tự động hủy bài đăng chưa chốt tài xế (tính theo TS15/TS16/TS17). */
    public LocalDateTime tinhHanTuHuy(BaiDang bd) {
        int phutHuyNhanh = thamSoService.getInt("TS15");
        int phutHuyThuong = thamSoService.getInt("TS16");
        int phutTreGioLay = thamSoService.getInt("TS17");
        return tinhHanTuHuy(bd, phutHuyNhanh, phutHuyThuong, phutTreGioLay);
    }

    public static LocalDateTime tinhHanTuHuy(BaiDang bd, int phutHuyNhanh, int phutHuyThuong, int phutTreGioLay) {
        LocalDateTime mocBatDau = bd.getThoiGianDayDon() != null ? bd.getThoiGianDayDon() : bd.getNgayDang();
        if (Boolean.TRUE.equals(bd.getGiaoNhanh())) {
            return mocBatDau.plusMinutes(phutHuyNhanh);
        }
        LocalDateTime mocTheoNgayDang = mocBatDau.plusMinutes(phutHuyThuong);
        LocalDateTime mocTheoGioLay = bd.getThoiGianLay().plusMinutes(phutTreGioLay);
        return mocTheoGioLay.isAfter(mocTheoNgayDang) ? mocTheoGioLay : mocTheoNgayDang;
    }

    /** Cờ gợi ý tăng giá: bài Đã duyệt, chưa chốt tài xế, quá TS14 phút (0 báo giá) hoặc TS14 + 5 phút (đã có báo giá). */
    private boolean canGoiYTangGia(BaiDang bd, long soBaoGia, LocalDateTime now) {
        if (!"Đã duyệt".equals(bd.getTrangThai())) return false;
        if (chuyenRepo.findFirstByBaoGia_BaiDang_MaBDOrderByMaChuyenDesc(bd.getMaBD()).isPresent()) return false;
        LocalDateTime moc = bd.getThoiGianDayDon() != null ? bd.getThoiGianDayDon() : bd.getNgayDang();
        int phutGoiY = thamSoService.getInt("TS14");
        long phutCho = soBaoGia == 0 ? phutGoiY : phutGoiY + 5L;
        return moc.plusMinutes(phutCho).isBefore(now);
    }
}
