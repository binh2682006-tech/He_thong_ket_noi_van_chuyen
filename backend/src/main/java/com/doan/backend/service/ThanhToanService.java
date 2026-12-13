package com.doan.backend.service;

import com.doan.backend.dto.ThanhToanRequest;
import com.doan.backend.entity.*;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.repository.ChuyenRepository;
import com.doan.backend.repository.GiaoDichRepository;
import com.doan.backend.repository.HuyChuyenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ThanhToanService {
    private final GiaoDichRepository giaoDichRepo;
    private final ChuyenRepository chuyenRepo;
    private final HuyChuyenRepository huyChuyenRepo;
    private final ThongBaoService thongBaoService;

    public Map<String, Object> getThongTinThanhToanChuyen(Integer maChuyen, TaiKhoan currentUser) {
        Chuyen chuyen = chuyenRepo.findById(maChuyen)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy chuyến #" + maChuyen));
        BaiDang bd = chuyen.getBaoGia().getBaiDang();
        Integer maKH = bd.getKhachHang().getMaTK();
        Integer maTX = chuyen.getBaoGia().getTaiXe().getMaTX();
        if (!currentUser.getMaTK().equals(maKH)
                && !currentUser.getMaTK().equals(maTX)
                && !Integer.valueOf(3).equals(currentUser.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Bạn không có quyền xem thông tin thanh toán của chuyến này!");
        }

        BigDecimal giaBao = chuyen.getBaoGia().getGiaBao();
        BigDecimal phiThem = bd.getPhiDichVuThem() != null ? bd.getPhiDichVuThem() : BigDecimal.ZERO;
        BigDecimal tongTien = giaBao.add(phiThem);

        Optional<GiaoDich> latest = giaoDichRepo.findTopByChuyen_MaChuyenOrderByThoiGianDesc(maChuyen);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("maChuyen", maChuyen);
        res.put("tieuDe", bd.getTieuDe());
        res.put("giaBao", giaBao);
        res.put("phiDichVuThem", phiThem);
        res.put("tongTien", tongTien);
        res.put("giaoDichMoiNhat", latest.map(this::toDto).orElse(null));
        return res;
    }

    @Transactional
    public Map<String, Object> thanhToanEscrow(TaiKhoan currentUser, ThanhToanRequest req) {
        Chuyen chuyen = chuyenRepo.findById(req.getMaChuyen())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy chuyến #" + req.getMaChuyen()));
        if (huyChuyenRepo.existsById(chuyen.getMaChuyen())) {
            throw new RuntimeException("Chuyến hàng #" + chuyen.getMaChuyen() + " đã bị hủy — không thể thanh toán Escrow!");
        }
        BaiDang bd = chuyen.getBaoGia().getBaiDang();
        if (!bd.getKhachHang().getMaTK().equals(currentUser.getMaTK())) {
            throw new ForbiddenException("Chỉ chủ đơn hàng mới được thanh toán Escrow!");
        }

        boolean alreadyPaid = giaoDichRepo.existsByChuyen_MaChuyenAndTrangThaiIn(
                chuyen.getMaChuyen(), List.of("Đang giữ trung gian", "Đã giải ngân"));
        if (alreadyPaid) {
            throw new RuntimeException("Chuyến hàng này đã được thanh toán Escrow trước đó!");
        }

        BigDecimal giaBao = chuyen.getBaoGia().getGiaBao();
        BigDecimal phiThem = bd.getPhiDichVuThem() != null ? bd.getPhiDichVuThem() : BigDecimal.ZERO;
        BigDecimal tongTien = giaBao.add(phiThem);

        String prefix = req.getPhuongThuc().trim().toUpperCase().replaceAll("[^A-Z0-9]", "");
        if (prefix.length() > 4) prefix = prefix.substring(0, 4);
        String maGDCong = prefix + "-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        boolean failSim = Boolean.TRUE.equals(req.getMoPhongThatBai());
        String status = failSim ? "Thất bại" : "Đang giữ trung gian";

        GiaoDich gd = giaoDichRepo.save(GiaoDich.builder()
                .chuyen(chuyen)
                .maGDCong(maGDCong)
                .soTien(tongTien)
                .phuongThuc(req.getPhuongThuc().trim())
                .trangThai(status)
                .thoiGian(LocalDateTime.now())
                .build());

        if (!failSim) {
            thongBaoService.guiThongBao(chuyen.getBaoGia().getTaiXe().getMaTX(), "THANH_TOAN",
                    "Khách đã thanh toán Escrow " + tongTien + "đ cho Chuyến #" + chuyen.getMaChuyen() + ". Bạn có thể bắt đầu chuyến.");
        }

        return toDto(gd);
    }

    public List<Map<String, Object>> lichSuGiaoDich(Integer maKH) {
        return giaoDichRepo.findByChuyen_BaoGia_BaiDang_KhachHang_MaTKOrderByThoiGianDesc(maKH)
                .stream().map(this::toDto).toList();
    }

    public Map<String, Object> toDto(GiaoDich gd) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("maGD", gd.getMaGD());
        m.put("maChuyen", gd.getChuyen().getMaChuyen());
        m.put("maGDCong", gd.getMaGDCong());
        m.put("soTien", gd.getSoTien());
        m.put("phuongThuc", gd.getPhuongThuc());
        m.put("trangThai", gd.getTrangThai());
        m.put("thoiGian", gd.getThoiGian());
        m.put("hoaHong", gd.getHoaHong());
        m.put("tienGiaiNgan", gd.getTienGiaiNgan());
        return m;
    }
}
