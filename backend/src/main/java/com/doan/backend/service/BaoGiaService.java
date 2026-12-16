package com.doan.backend.service;

import com.doan.backend.dto.BaoGiaRequest;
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
public class BaoGiaService {
    private final BaoGiaRepository baoGiaRepo;
    private final BaiDangRepository baiDangRepo;
    private final TaiXeRepository taiXeRepo;
    private final XeRepository xeRepo;
    private final ChuyenRepository chuyenRepo;
    private final TrangThaiChuyenRepository trangThaiRepo;
    private final LichSuTrangThaiRepository lichSuRepo;
    private final ThamSoService thamSoService;
    private final ThongBaoService thongBaoService;

    @Transactional
    public Map<String, Object> guiBaoGia(TaiKhoan currentUser, BaoGiaRequest req) {
        return taoBaoGiaNoiBo(currentUser, req.getMaBD(), req.getBienSo(), req.getGiaBao(),
                req.getTgLayDuKien(), req.getTgGiaoDuKien(), req.getGhiChu());
    }

    @Transactional
    public Map<String, Object> nhanDonNhanh(TaiKhoan currentUser, Integer maBD, String bienSo) {
        BaiDang bd = baiDangRepo.findById(maBD)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bài đăng #" + maBD));
        if (bd.getGiaMongMuon() == null || bd.getGiaMongMuon().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Bài đăng này chưa có giá mong muốn, vui lòng gửi báo giá thương lượng!");
        }
        LocalDateTime tgLay = bd.getThoiGianLay().isAfter(LocalDateTime.now())
                ? bd.getThoiGianLay()
                : LocalDateTime.now().plusHours(1);
        LocalDateTime tgGiao = tgLay.plusHours(Boolean.TRUE.equals(bd.getGiaoNhanh()) ? 1 : 4);
        return taoBaoGiaNoiBo(currentUser, maBD, bienSo, bd.getGiaMongMuon(), tgLay, tgGiao, "Nhận đơn nhanh theo giá mong muốn");
    }

    private Map<String, Object> taoBaoGiaNoiBo(TaiKhoan currentUser, Integer maBD, String bienSo,
                                               BigDecimal giaBao, LocalDateTime tgLay, LocalDateTime tgGiao, String ghiChu) {
        if (!Integer.valueOf(2).equals(currentUser.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Chỉ Tài xế mới được gửi báo giá!");
        }
        TaiXe tx = taiXeRepo.findById(currentUser.getMaTK())
                .orElseThrow(() -> new ForbiddenException("Bạn chưa khai báo hồ sơ tài xế!"));
        if (!"Đã duyệt".equals(tx.getTrangThaiDuyet())) {
            throw new ForbiddenException("Hồ sơ tài xế chưa được duyệt!");
        }
        if (chuyenRepo.hasActiveTrip(tx.getMaTX())) {
            throw new RuntimeException("Bạn đang thực hiện một chuyến hàng chưa giao xong, không thể gửi báo giá hoặc nhận thêm đơn mới!");
        }

        BaiDang bd = baiDangRepo.findById(maBD)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bài đăng #" + maBD));
        if (!"Đã duyệt".equals(bd.getTrangThai())) {
            throw new RuntimeException("Chỉ có thể báo giá cho bài đăng đang ở trạng thái Đã duyệt!");
        }

        if (baoGiaRepo.existsByBaiDang_MaBDAndTaiXe_MaTXAndTrangThai(maBD, tx.getMaTX(), "Còn hiệu lực")) {
            throw new RuntimeException("Bạn đã có báo giá còn hiệu lực cho bài đăng này (QĐ4). Vui lòng rút lại báo giá cũ trước!");
        }

        Xe xe = xeRepo.findById(bienSo.trim().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phương tiện " + bienSo));
        if (!xe.getTaiXe().getMaTX().equals(tx.getMaTX())) {
            throw new ForbiddenException("Phương tiện này không thuộc sở hữu của bạn!");
        }
        if (xe.getTaiTrongKg().compareTo(bd.getKhoiLuongKg()) < 0) {
            throw new RuntimeException("Tải trọng xe (" + xe.getTaiTrongKg() + "kg) nhỏ hơn khối lượng hàng (" + bd.getKhoiLuongKg() + "kg)!");
        }
        PricingHelper.kiemTraGia(bd.getLoaiXe(), bd.getToaDoLay(), bd.getToaDoGiao(),
                bd.getKhoiLuongKg(), bd.getGiaoNhanh(), bd.getPhiDichVuThem(), giaBao);
        if (!tgGiao.isAfter(tgLay)) {
            throw new RuntimeException("Thời gian giao dự kiến phải sau thời gian lấy dự kiến!");
        }

        int gioHieuLuc = thamSoService.getInt("TS09");
        BaoGia bg = baoGiaRepo.save(BaoGia.builder()
                .baiDang(bd)
                .taiXe(tx)
                .xe(xe)
                .giaBao(giaBao)
                .tgLayDuKien(tgLay)
                .tgGiaoDuKien(tgGiao)
                .hieuLucDen(LocalDateTime.now().plusHours(gioHieuLuc))
                .ghiChu(ghiChu)
                .trangThai("Còn hiệu lực")
                .build());

        thongBaoService.guiThongBao(bd.getKhachHang().getMaTK(), "BAO_GIA_MOI",
                "Tài xế " + tx.getTaiKhoan().getHoTen() + " vừa báo giá " + giaBao + "đ cho bài #" + maBD);

        return toBaoGiaDto(bg);
    }

    @Transactional
    public Map<String, Object> rutLaiBaoGia(Integer maBG, TaiKhoan currentUser) {
        BaoGia bg = baoGiaRepo.findById(maBG)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy báo giá #" + maBG));
        if (!bg.getTaiXe().getMaTX().equals(currentUser.getMaTK())) {
            throw new ForbiddenException("Bạn không có quyền rút báo giá của tài xế khác!");
        }
        if (!"Còn hiệu lực".equals(bg.getTrangThai())) {
            throw new RuntimeException("Chỉ được rút lại báo giá đang còn hiệu lực!");
        }
        bg.setTrangThai("Rút lại");
        return toBaoGiaDto(baoGiaRepo.save(bg));
    }

    public List<Map<String, Object>> getBaoGiaCuaToi(TaiKhoan currentUser) {
        TaiXe tx = taiXeRepo.findById(currentUser.getMaTK())
                .orElseThrow(() -> new ForbiddenException("Bạn chưa khai báo hồ sơ tài xế!"));
        List<BaoGia> list = baoGiaRepo.findByTaiXe_MaTXOrderByMaBGDesc(tx.getMaTX());
        List<Map<String, Object>> res = new ArrayList<>();
        for (BaoGia bg : list) {
            Map<String, Object> m = toBaoGiaDto(bg);
            BaiDang bd = bg.getBaiDang();
            m.put("tieuDe", bd.getTieuDe());
            m.put("diemLay", bd.getDiemLay());
            m.put("diemGiao", bd.getDiemGiao());
            m.put("khoiLuongKg", bd.getKhoiLuongKg());
            m.put("giaMongMuon", bd.getGiaMongMuon());
            m.put("giaoNhanh", bd.getGiaoNhanh());
            m.put("trangThaiBaiDang", bd.getTrangThai());
            m.put("maKH", bd.getKhachHang().getMaTK());
            m.put("tenKH", bd.getKhachHang().getHoTen());
            m.put("sdtKH", bd.getKhachHang().getSdt());
            m.put("maChuyen", chuyenRepo.findByBaoGia_MaBG(bg.getMaBG())
                    .map(Chuyen::getMaChuyen).orElse(null));
            res.add(m);
        }
        return res;
    }

    public List<Map<String, Object>> getBaoGiaTheoBaiDang(Integer maBD) {
        List<BaoGia> list = baoGiaRepo.findByBaiDang_MaBDOrderByGiaBaoAsc(maBD);
        List<Map<String, Object>> res = new ArrayList<>();
        for (BaoGia bg : list) {
            res.add(toBaoGiaDto(bg));
        }
        return res;
    }

    @Transactional
    public Map<String, Object> chonTaiXe(Integer maBG, TaiKhoan currentUser) {
        BaoGia selected = baoGiaRepo.findById(maBG)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy báo giá #" + maBG));
        BaiDang bd = selected.getBaiDang();

        if (!bd.getKhachHang().getMaTK().equals(currentUser.getMaTK())) {
            throw new ForbiddenException("Chỉ chủ bài đăng mới có quyền chọn tài xế!");
        }
        if (!"Đã duyệt".equals(bd.getTrangThai())) {
            throw new RuntimeException("Bài đăng không ở trạng thái Đã duyệt để chọn tài xế!");
        }
        if (!"Còn hiệu lực".equals(selected.getTrangThai()) || selected.getHieuLucDen().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Báo giá này không còn hiệu lực!");
        }
        Integer chosenDriverId = selected.getTaiXe().getMaTX();
        if (chuyenRepo.hasActiveTrip(chosenDriverId)) {
            throw new RuntimeException("Tài xế này hiện đang thực hiện một chuyến hàng khác, vui lòng chọn tài xế khác!");
        }

        selected.setTrangThai("Được chọn");
        baoGiaRepo.save(selected);

        List<BaoGia> allQuotes = baoGiaRepo.findByBaiDang_MaBDOrderByGiaBaoAsc(bd.getMaBD());
        for (BaoGia other : allQuotes) {
            if (!other.getMaBG().equals(selected.getMaBG()) && "Còn hiệu lực".equals(other.getTrangThai())) {
                other.setTrangThai("Hết hạn");
                baoGiaRepo.save(other);
                thongBaoService.guiThongBao(other.getTaiXe().getMaTX(), "BAO_GIA_HET_HAN",
                        "Đơn hàng #" + bd.getMaBD() + " đã chọn tài xế khác.");
            }
        }

        // Hủy hiệu lực các báo giá còn lại của chính tài xế này trên các đơn khác để chống chọn trùng
        List<BaoGia> driverOtherQuotes = baoGiaRepo.findByTaiXe_MaTXAndTrangThai(chosenDriverId, "Còn hiệu lực");
        for (BaoGia dq : driverOtherQuotes) {
            if (!dq.getMaBG().equals(selected.getMaBG())) {
                dq.setTrangThai("Hết hạn");
                baoGiaRepo.save(dq);
            }
        }

        bd.setTrangThai("Đã chọn tài xế");
        baiDangRepo.save(bd);

        TrangThaiChuyen tt1 = trangThaiRepo.findByThuTu(1)
                .orElseThrow(() -> new RuntimeException("Thiếu cấu hình trạng thái chuyến bước 1!"));

        Chuyen chuyen = chuyenRepo.save(Chuyen.builder()
                .baoGia(selected)
                .trangThaiChuyen(tt1)
                .khachDaNhan(false)
                .build());

        lichSuRepo.save(LichSuTrangThai.builder()
                .chuyen(chuyen)
                .trangThaiChuyen(tt1)
                .thoiGian(LocalDateTime.now())
                .build());

        thongBaoService.guiThongBao(selected.getTaiXe().getMaTX(), "DUOC_CHON_CHUYEN",
                "Bạn đã được chọn cho đơn #" + bd.getMaBD() + " (Chuyến #" + chuyen.getMaChuyen() + "). Vui lòng chờ khách thanh toán Escrow.");

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("maChuyen", chuyen.getMaChuyen());
        res.put("maBG", selected.getMaBG());
        res.put("maBD", bd.getMaBD());
        res.put("trangThaiChuyen", tt1.getTenTT());
        res.put("thuTu", tt1.getThuTu());
        return res;
    }

    public Map<String, Object> toBaoGiaDto(BaoGia bg) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("maBG", bg.getMaBG());
        m.put("maBD", bg.getBaiDang().getMaBD());
        m.put("maTX", bg.getTaiXe().getMaTX());
        m.put("tenTaiXe", bg.getTaiXe().getTaiKhoan().getHoTen());
        m.put("sdtTaiXe", bg.getTaiXe().getTaiKhoan().getSdt());
        m.put("bienSo", bg.getXe().getBienSo());
        m.put("tenLoaiXe", bg.getXe().getLoaiXe().getTenLoaiXe());
        m.put("taiTrongKg", bg.getXe().getTaiTrongKg());
        m.put("giaBao", bg.getGiaBao());
        m.put("tgLayDuKien", bg.getTgLayDuKien());
        m.put("tgGiaoDuKien", bg.getTgGiaoDuKien());
        m.put("hieuLucDen", bg.getHieuLucDen());
        m.put("ghiChu", bg.getGhiChu());
        m.put("trangThai", bg.getTrangThai());
        m.put("taiXeDangBan", chuyenRepo.hasActiveTrip(bg.getTaiXe().getMaTX()));
        return m;
    }
}
