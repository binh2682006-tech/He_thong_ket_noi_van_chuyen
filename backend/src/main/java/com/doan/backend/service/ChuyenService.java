package com.doan.backend.service;

import com.doan.backend.dto.CapNhatTrangThaiChuyenRequest;
import com.doan.backend.entity.*;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ChuyenService {
    private final ChuyenRepository chuyenRepo;
    private final TrangThaiChuyenRepository trangThaiRepo;
    private final LichSuTrangThaiRepository lichSuRepo;
    private final AnhGiaoRepository anhGiaoRepo;
    private final GiaoDichRepository giaoDichRepo;
    private final KhieuNaiRepository khieuNaiRepo;
    private final DanhGiaRepository danhGiaRepo;
    private final HuyChuyenRepository huyChuyenRepo;
    private final BaiDangRepository baiDangRepo;
    private final ThongBaoService thongBaoService;
    private final ViService viService;

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getChuyenCuaToi(TaiKhoan currentUser) {
        Integer maNhom = currentUser.getNhomNguoiDung().getMaNhom();
        List<Chuyen> list;
        if (Integer.valueOf(1).equals(maNhom)) {
            list = chuyenRepo.findByBaoGia_BaiDang_KhachHang_MaTKOrderByMaChuyenDesc(currentUser.getMaTK());
        } else if (Integer.valueOf(2).equals(maNhom)) {
            list = chuyenRepo.findByBaoGia_TaiXe_MaTXOrderByMaChuyenDesc(currentUser.getMaTK());
        } else {
            list = chuyenRepo.findAll();
        }
        return list.stream().map(c -> toDto(c, currentUser.getMaTK())).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getChuyenDangChayCuaTaiXe(TaiKhoan currentUser) {
        Map<String, Object> res = new LinkedHashMap<>();
        if (!Integer.valueOf(2).equals(currentUser.getNhomNguoiDung().getMaNhom())) {
            res.put("dangBan", false);
            return res;
        }
        List<Chuyen> active = chuyenRepo.findActiveTripsByDriver(currentUser.getMaTK());
        if (active.isEmpty()) {
            res.put("dangBan", false);
            res.put("maChuyen", null);
            res.put("tieuDe", null);
            res.put("trangThai", null);
            return res;
        }
        Chuyen c = active.get(0);
        res.put("dangBan", true);
        res.put("maChuyen", c.getMaChuyen());
        res.put("tieuDe", c.getBaoGia().getBaiDang().getTieuDe());
        res.put("trangThai", c.getTrangThaiChuyen().getTenTT());
        res.put("thuTu", c.getTrangThaiChuyen().getThuTu());
        return res;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getChiTiet(Integer maChuyen, TaiKhoan currentUser) {
        Chuyen chuyen = chuyenRepo.findById(maChuyen)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy chuyến #" + maChuyen));
        checkParticipantOrAdmin(chuyen, currentUser);
        return toDto(chuyen, currentUser.getMaTK());
    }

    @Transactional
    public Map<String, Object> chuyenBuocTiepTheo(Integer maChuyen, TaiKhoan currentUser, CapNhatTrangThaiChuyenRequest req) {
        Chuyen chuyen = chuyenRepo.findById(maChuyen)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy chuyến #" + maChuyen));
        if (huyChuyenRepo.existsById(maChuyen)) {
            throw new RuntimeException("Chuyến hàng #" + maChuyen + " đã bị hủy — không thể chuyển bước tiếp theo!");
        }
        Integer maTX = chuyen.getBaoGia().getTaiXe().getMaTX();
        if (!currentUser.getMaTK().equals(maTX)) {
            throw new ForbiddenException("Chỉ tài xế phụ trách chuyến này mới được cập nhật trạng thái!");
        }

        int currentStep = chuyen.getTrangThaiChuyen().getThuTu();
        if (currentStep >= 4) {
            throw new RuntimeException("Tài xế chỉ có thể tiến bước từ 1 đến 4; bước 5 do Khách hàng xác nhận!");
        }

        int nextStep = currentStep + 1;
        if (req != null && req.getThuTuMucTieu() != null && !req.getThuTuMucTieu().equals(nextStep)) {
            throw new RuntimeException("Không được nhảy cóc trạng thái! Bước hợp lệ tiếp theo là bước " + nextStep);
        }

        if (nextStep == 2) {
            if (chuyenRepo.hasOtherActiveTrip(maTX, maChuyen)) {
                throw new RuntimeException("Bạn đang có chuyến hàng khác chưa giao xong, không thể bắt đầu song song nhiều chuyến!");
            }
            boolean escrowPaid = giaoDichRepo.existsByChuyen_MaChuyenAndTrangThaiIn(
                    maChuyen, List.of("Đang giữ trung gian", "Đã giải ngân"));
            if (!escrowPaid) {
                throw new RuntimeException("Khách hàng chưa thanh toán Escrow — không thể bắt đầu chuyến!");
            }
            chuyen.setThoiGianBatDau(LocalDateTime.now());
        }

        if (nextStep == 4) {
            if (req == null || req.getDanhSachAnh() == null || req.getDanhSachAnh().isEmpty()) {
                throw new RuntimeException("Bắt buộc phải tải ít nhất 1 ảnh bàn giao hàng ở bước 4!");
            }
            String tinhTrang = (req.getTinhTrangHang() == null || req.getTinhTrangHang().isBlank())
                    ? "Nguyên vẹn"
                    : req.getTinhTrangHang().trim();
            if (("Hư hỏng".equalsIgnoreCase(tinhTrang) || "Thiếu hàng".equalsIgnoreCase(tinhTrang))
                    && (req.getMoTaSuCo() == null || req.getMoTaSuCo().isBlank())) {
                throw new RuntimeException("Phải nhập mô tả sự cố khi tình trạng hàng là " + tinhTrang + "!");
            }
            chuyen.setTinhTrangHang(tinhTrang);
            chuyen.setMoTaSuCo(req.getMoTaSuCo());
            chuyen.setTgGiaoThucTe(LocalDateTime.now());

            for (String url : req.getDanhSachAnh()) {
                if (url != null && !url.isBlank()) {
                    anhGiaoRepo.save(AnhGiao.builder().chuyen(chuyen).duongDan(url.trim()).build());
                }
            }
        }

        TrangThaiChuyen nextTT = trangThaiRepo.findByThuTu(nextStep)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy trạng thái bước " + nextStep));
        chuyen.setTrangThaiChuyen(nextTT);
        Chuyen saved = chuyenRepo.save(chuyen);

        lichSuRepo.save(LichSuTrangThai.builder()
                .chuyen(saved)
                .trangThaiChuyen(nextTT)
                .thoiGian(LocalDateTime.now())
                .build());

        Integer maKH = saved.getBaoGia().getBaiDang().getKhachHang().getMaTK();
        boolean treHanGiaoNhanh = nextStep == 4
                && Boolean.TRUE.equals(saved.getBaoGia().getBaiDang().getGiaoNhanh())
                && saved.getThoiGianBatDau() != null
                && saved.getTgGiaoThucTe() != null
                && saved.getTgGiaoThucTe().isAfter(saved.getThoiGianBatDau().plusHours(1));
        thongBaoService.guiThongBao(maKH, "CAP_NHAT_CHUYEN",
                "Chuyến #" + maChuyen + " đã chuyển sang trạng thái: " + nextTT.getTenTT()
                        + (treHanGiaoNhanh ? " (Lưu ý: Giao trễ hơn cam kết Giao nhanh 1h)" : ""));

        return toDto(saved);
    }

    @Transactional
    public Map<String, Object> xacNhanNhanHang(Integer maChuyen, TaiKhoan currentUser) {
        Chuyen chuyen = chuyenRepo.findById(maChuyen)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy chuyến #" + maChuyen));
        Integer maKH = chuyen.getBaoGia().getBaiDang().getKhachHang().getMaTK();
        if (!currentUser.getMaTK().equals(maKH)) {
            throw new ForbiddenException("Chỉ khách hàng của chuyến mới được xác nhận đã nhận hàng!");
        }
        return hoanThanhChuyen(chuyen);
    }

    @Transactional
    public Map<String, Object> hoanThanhChuyen(Chuyen chuyen) {
        if (huyChuyenRepo.existsById(chuyen.getMaChuyen())) {
            throw new RuntimeException("Chuyến hàng #" + chuyen.getMaChuyen() + " đã bị hủy — không thể hoàn thành!");
        }
        if (!Integer.valueOf(4).equals(chuyen.getTrangThaiChuyen().getThuTu())) {
            throw new RuntimeException("Chỉ có thể xác nhận hoàn thành khi chuyến đang ở bước 4 (Đã giao)!");
        }
        TrangThaiChuyen tt5 = trangThaiRepo.findByThuTu(5).orElseThrow();
        chuyen.setTrangThaiChuyen(tt5);
        chuyen.setKhachDaNhan(true);
        chuyen.setTgXacNhanNhan(LocalDateTime.now());
        Chuyen saved = chuyenRepo.save(chuyen);

        BaiDang baiDang = saved.getBaoGia().getBaiDang();
        baiDang.setTrangThai("Hoàn thành");
        baiDangRepo.save(baiDang);

        lichSuRepo.save(LichSuTrangThai.builder()
                .chuyen(saved)
                .trangThaiChuyen(tt5)
                .thoiGian(LocalDateTime.now())
                .build());

        thongBaoService.guiThongBao(saved.getBaoGia().getTaiXe().getMaTX(), "HOAN_THANH_CHUYEN",
                "Chuyến #" + saved.getMaChuyen() + " đã hoàn thành!");

        if (!khieuNaiRepo.existsByChuyen_MaChuyenAndKetQuaIsNull(saved.getMaChuyen())) {
            boolean treHanGiaoNhanh = Boolean.TRUE.equals(baiDang.getGiaoNhanh())
                    && saved.getThoiGianBatDau() != null
                    && saved.getTgGiaoThucTe() != null
                    && saved.getTgGiaoThucTe().isAfter(saved.getThoiGianBatDau().plusHours(1));
            java.math.BigDecimal phiNhanh = baiDang.getPhiDichVuThem() != null
                    ? baiDang.getPhiDichVuThem()
                    : java.math.BigDecimal.ZERO;
            if (treHanGiaoNhanh && phiNhanh.compareTo(java.math.BigDecimal.ZERO) > 0) {
                viService.giaiNganVoiHoanTien(saved.getMaChuyen(), phiNhanh);
                thongBaoService.guiThongBao(baiDang.getKhachHang().getMaTK(), "HOAN_TIEN_GIAO_TRE",
                        "Chuyến #" + saved.getMaChuyen() + " giao trễ cam kết Giao nhanh 1h — hệ thống tự động hoàn phí giao nhanh "
                                + phiNhanh + "đ cho bạn.");
                thongBaoService.guiThongBao(saved.getBaoGia().getTaiXe().getMaTX(), "PHAT_GIAO_TRE",
                        "Chuyến #" + saved.getMaChuyen() + " giao trễ hơn 1 giờ — đã khấu trừ phí giao nhanh "
                                + phiNhanh + "đ trước khi giải ngân.");
            } else {
                viService.giaiNganChoTaiXe(saved.getMaChuyen());
            }
        }

        return toDto(saved);
    }

    private void checkParticipantOrAdmin(Chuyen chuyen, TaiKhoan user) {
        Integer maKH = chuyen.getBaoGia().getBaiDang().getKhachHang().getMaTK();
        Integer maTX = chuyen.getBaoGia().getTaiXe().getMaTX();
        if (!user.getMaTK().equals(maKH)
                && !user.getMaTK().equals(maTX)
                && !Integer.valueOf(3).equals(user.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Bạn không có quyền xem chuyến hàng này!");
        }
    }

    public Map<String, Object> toDto(Chuyen c) {
        return toDto(c, null);
    }

    public Map<String, Object> toDto(Chuyen c, Integer maTK) {
        BaiDang bd = c.getBaoGia().getBaiDang();
        List<Map<String, Object>> timeline = lichSuRepo.findByChuyen_MaChuyenOrderByThoiGianAsc(c.getMaChuyen())
                .stream().map(ls -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("thuTu", ls.getTrangThaiChuyen().getThuTu());
                    item.put("tenTT", ls.getTrangThaiChuyen().getTenTT());
                    item.put("thoiGian", ls.getThoiGian());
                    return item;
                }).toList();

        List<String> anhGiao = anhGiaoRepo.findByChuyen_MaChuyen(c.getMaChuyen())
                .stream().map(AnhGiao::getDuongDan).toList();

        Optional<GiaoDich> latestGd = giaoDichRepo.findTopByChuyen_MaChuyenOrderByThoiGianDesc(c.getMaChuyen());
        Optional<HuyChuyen> huy = huyChuyenRepo.findById(c.getMaChuyen());

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("maChuyen", c.getMaChuyen());
        m.put("maBD", bd.getMaBD());
        m.put("tieuDe", bd.getTieuDe());
        m.put("diemLay", bd.getDiemLay());
        m.put("diemGiao", bd.getDiemGiao());
        m.put("toaDoLay", bd.getToaDoLay());
        m.put("toaDoGiao", bd.getToaDoGiao());
        m.put("maKH", bd.getKhachHang().getMaTK());
        m.put("tenKH", bd.getKhachHang().getHoTen());
        m.put("maTX", c.getBaoGia().getTaiXe().getMaTX());
        m.put("tenTaiXe", c.getBaoGia().getTaiXe().getTaiKhoan().getHoTen());
        m.put("bienSo", c.getBaoGia().getXe().getBienSo());
        m.put("giaBao", c.getBaoGia().getGiaBao());
        m.put("giaoNhanh", Boolean.TRUE.equals(bd.getGiaoNhanh()));
        m.put("phiDichVuThem", bd.getPhiDichVuThem());
        m.put("tongTien", c.getBaoGia().getGiaBao()
                .add(bd.getPhiDichVuThem() != null ? bd.getPhiDichVuThem() : java.math.BigDecimal.ZERO));
        LocalDateTime hanGiaoNhanh = (Boolean.TRUE.equals(bd.getGiaoNhanh()) && c.getThoiGianBatDau() != null)
                ? c.getThoiGianBatDau().plusHours(1)
                : null;
        boolean giaoTreHan = hanGiaoNhanh != null
                && !huy.isPresent()
                && ((c.getTgGiaoThucTe() != null && c.getTgGiaoThucTe().isAfter(hanGiaoNhanh))
                || (c.getTgGiaoThucTe() == null && c.getTrangThaiChuyen().getThuTu() < 4 && LocalDateTime.now().isAfter(hanGiaoNhanh)));
        m.put("hanGiaoNhanh", hanGiaoNhanh);
        m.put("giaoTreHan", giaoTreHan);
        m.put("thuTu", c.getTrangThaiChuyen().getThuTu());
        m.put("trangThai", c.getTrangThaiChuyen().getTenTT());
        m.put("trangThaiEscrow", latestGd.map(GiaoDich::getTrangThai).orElse("Chưa thanh toán"));
        m.put("thoiGianBatDau", c.getThoiGianBatDau());
        m.put("tgGiaoThucTe", c.getTgGiaoThucTe());
        m.put("tinhTrangHang", c.getTinhTrangHang());
        m.put("moTaSuCo", c.getMoTaSuCo());
        m.put("khachDaNhan", c.getKhachDaNhan());
        m.put("tgXacNhanNhan", c.getTgXacNhanNhan());
        m.put("timeline", timeline);
        m.put("anhGiao", anhGiao);
        m.put("daHuy", huy.isPresent());
        m.put("lyDoHuy", huy.map(HuyChuyen::getLyDo).orElse(null));
        m.put("nguoiHuy", huy.map(h -> h.getNguoiHuy().getMaTK()).orElse(null));
        m.put("tenNguoiHuy", huy.map(h -> h.getNguoiHuy().getHoTen()).orElse(null));
        m.put("thoiGianHuy", huy.map(HuyChuyen::getThoiGianHuy).orElse(null));
        m.put("phiHuy", huy.map(HuyChuyen::getPhiHuy).orElse(null));
        // Cờ đánh giá tính theo người dùng đang đăng nhập (null = không xác định).
        m.put("daDanhGia", maTK != null
                && danhGiaRepo.existsByChuyen_MaChuyenAndNguoiDanhGia_MaTK(c.getMaChuyen(), maTK));
        return m;
    }
}
