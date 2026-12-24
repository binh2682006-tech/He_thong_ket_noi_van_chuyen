package com.doan.backend.service;

import com.doan.backend.dto.KhieuNaiRequest;
import com.doan.backend.dto.XuLyKhieuNaiRequest;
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
public class KhieuNaiService {
    private final KhieuNaiRepository khieuNaiRepo;
    private final BangChungKnRepository bangChungRepo;
    private final ChuyenRepository chuyenRepo;
    private final LoaiKhieuNaiRepository loaiKnRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final GiaoDichRepository giaoDichRepo;
    private final AnhGiaoRepository anhGiaoRepo;
    private final TrangThaiChuyenRepository trangThaiRepo;
    private final LichSuTrangThaiRepository lichSuRepo;
    private final ThamSoService thamSoService;
    private final ViService viService;
    private final ThongBaoService thongBaoService;
    private final NhatKyService nhatKyService;

    @Transactional
    public Map<String, Object> guiKhieuNai(TaiKhoan currentUser, KhieuNaiRequest req) {
        Chuyen chuyen = chuyenRepo.findById(req.getMaChuyen())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy chuyến #" + req.getMaChuyen()));

        Integer maKH = chuyen.getBaoGia().getBaiDang().getKhachHang().getMaTK();
        Integer maTX = chuyen.getBaoGia().getTaiXe().getMaTX();
        if (!currentUser.getMaTK().equals(maKH) && !currentUser.getMaTK().equals(maTX)) {
            throw new ForbiddenException("Bạn không thuộc chuyến hàng này!");
        }

        if (chuyen.getTgGiaoThucTe() == null) {
            throw new RuntimeException("Chỉ có thể gửi khiếu nại sau khi tài xế báo Đã giao (bước 4)!");
        }
        int maxHours = thamSoService.getInt("TS04");
        if (chuyen.getTgGiaoThucTe().plusHours(maxHours).isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Đã quá thời hạn " + maxHours + " giờ gửi khiếu nại kể từ lúc giao hàng (QĐ10)!");
        }

        LoaiKhieuNai loaiKn = loaiKnRepo.findById(req.getMaLoaiKN())
                .orElseThrow(() -> new RuntimeException("Loại khiếu nại không tồn tại!"));
        TaiKhoan nguoiGui = taiKhoanRepo.findById(currentUser.getMaTK()).orElseThrow();

        KhieuNai saved = khieuNaiRepo.save(KhieuNai.builder()
                .chuyen(chuyen)
                .nguoiGui(nguoiGui)
                .loaiKhieuNai(loaiKn)
                .noiDung(req.getNoiDung().trim())
                .deNghi(req.getDeNghi())
                .thoiGianGui(LocalDateTime.now())
                .build());

        if (req.getDanhSachBangChung() != null) {
            for (String url : req.getDanhSachBangChung()) {
                if (url != null && !url.isBlank()) {
                    bangChungRepo.save(BangChungKn.builder().khieuNai(saved).duongDan(url.trim()).build());
                }
            }
        }

        Integer partnerId = currentUser.getMaTK().equals(maKH) ? maTX : maKH;
        String knAlert = "Chuyến #" + chuyen.getMaChuyen() + " vừa phát sinh khiếu nại #" + saved.getMaKN()
                + " (" + loaiKn.getTenLoaiKN() + ") — tạm đóng băng giải ngân.";
        thongBaoService.guiThongBao(partnerId, "KHIEU_NAI_MOI", knAlert);
        for (TaiKhoan admin : taiKhoanRepo.findByNhomNguoiDung_MaNhom(3)) {
            thongBaoService.guiThongBao(admin.getMaTK(), "KHIEU_NAI",
                    "Có khiếu nại mới #" + saved.getMaKN() + " từ " + nguoiGui.getHoTen()
                            + " cho Chuyến #" + chuyen.getMaChuyen() + " (" + loaiKn.getTenLoaiKN() + ").");
        }

        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getDanhSachKhieuNai(TaiKhoan currentUser) {
        List<KhieuNai> list = Integer.valueOf(3).equals(currentUser.getNhomNguoiDung().getMaNhom())
                ? khieuNaiRepo.findAllByOrderByThoiGianGuiDesc()
                : khieuNaiRepo.findRelatedByUser(currentUser.getMaTK());
        return list.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getChiTiet(Integer maKN) {
        KhieuNai kn = khieuNaiRepo.findById(maKN)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy khiếu nại #" + maKN));
        return toDto(kn);
    }

    @Transactional
    public Map<String, Object> adminXuLyKhieuNai(Integer maKN, TaiKhoan admin, XuLyKhieuNaiRequest req) {
        KhieuNai kn = khieuNaiRepo.findById(maKN)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy khiếu nại #" + maKN));
        if (kn.getKetQua() != null) {
            throw new RuntimeException("Khiếu nại này đã được xử lý trước đó!");
        }

        String kq = req.getKetQua().trim();
        if (!"Chấp nhận".equals(kq) && !"Từ chối".equals(kq)) {
            throw new RuntimeException("Kết quả xử lý phải là 'Chấp nhận' hoặc 'Từ chối'!");
        }
        if ("Từ chối".equals(kq) && (req.getGhiChuXL() == null || req.getGhiChuXL().isBlank())) {
            throw new RuntimeException("Bắt buộc nhập ghi chú xử lý khi từ chối khiếu nại!");
        }

        Chuyen chuyen = kn.getChuyen();
        BigDecimal soTienHoan = BigDecimal.ZERO;
        if ("Chấp nhận".equals(kq)) {
            soTienHoan = req.getSoTienHoan() != null ? req.getSoTienHoan() : BigDecimal.ZERO;
            Optional<GiaoDich> optGd = giaoDichRepo.findTopByChuyen_MaChuyenOrderByThoiGianDesc(chuyen.getMaChuyen());
            if (optGd.isPresent() && soTienHoan.compareTo(optGd.get().getSoTien()) > 0) {
                throw new RuntimeException("Số tiền hoàn không được vượt quá tổng tiền giao dịch (" + optGd.get().getSoTien() + "đ)!");
            }
        }

        TaiKhoan managedAdmin = taiKhoanRepo.findById(admin.getMaTK()).orElseThrow();
        kn.setKetQua(kq);
        kn.setSoTienHoan(soTienHoan);
        kn.setGhiChuXL(req.getGhiChuXL());
        kn.setNguoiXL(managedAdmin);
        kn.setThoiGianXL(LocalDateTime.now());
        KhieuNai saved = khieuNaiRepo.save(kn);

        // Close trip to step 5 if still at step 4
        if (!Integer.valueOf(5).equals(chuyen.getTrangThaiChuyen().getThuTu())) {
            TrangThaiChuyen tt5 = trangThaiRepo.findByThuTu(5).orElseThrow();
            chuyen.setTrangThaiChuyen(tt5);
            chuyen.setKhachDaNhan(true);
            chuyen.setTgXacNhanNhan(LocalDateTime.now());
            chuyenRepo.save(chuyen);
            lichSuRepo.save(LichSuTrangThai.builder().chuyen(chuyen).trangThaiChuyen(tt5).thoiGian(LocalDateTime.now()).build());
        }

        // Disburse remaining amount (after refund) minus TS01 commission to driver
        viService.giaiNganVoiHoanTien(chuyen.getMaChuyen(), soTienHoan);

        nhatKyService.ghiNhatKy(admin.getMaTK(), "XU_LY_KHIEU_NAI", "KHIEUNAI", String.valueOf(maKN),
                "Kết quả: " + kq + ", Hoàn: " + soTienHoan + "đ");

        Integer maKH = chuyen.getBaoGia().getBaiDang().getKhachHang().getMaTK();
        Integer maTX = chuyen.getBaoGia().getTaiXe().getMaTX();
        String msg = "Khiếu nại #" + maKN + " (Chuyến #" + chuyen.getMaChuyen() + ") đã được Admin xử lý: " + kq + " (Hoàn: " + soTienHoan + "đ).";
        thongBaoService.guiThongBao(maKH, "KET_QUA_KHIEU_NAI", msg);
        thongBaoService.guiThongBao(maTX, "KET_QUA_KHIEU_NAI", msg);

        return toDto(saved);
    }

    private Map<String, Object> toDto(KhieuNai kn) {
        List<String> urls = bangChungRepo.findByKhieuNai_MaKN(kn.getMaKN())
                .stream().map(BangChungKn::getDuongDan).toList();
        Chuyen ch = kn.getChuyen();
        BaiDang bd = ch.getBaoGia().getBaiDang();
        TaiKhoan kh = bd.getKhachHang();
        TaiKhoan tx = ch.getBaoGia().getTaiXe().getTaiKhoan();
        Optional<GiaoDich> latestGd = giaoDichRepo.findTopByChuyen_MaChuyenOrderByThoiGianDesc(ch.getMaChuyen());
        List<String> anhGiao = anhGiaoRepo.findByChuyen_MaChuyen(ch.getMaChuyen())
                .stream().map(AnhGiao::getDuongDan).toList();
        LocalDateTime hanGiaoNhanh = (Boolean.TRUE.equals(bd.getGiaoNhanh()) && ch.getThoiGianBatDau() != null)
                ? ch.getThoiGianBatDau().plusHours(1)
                : null;
        boolean giaoTreHan = hanGiaoNhanh != null && ch.getTgGiaoThucTe() != null && ch.getTgGiaoThucTe().isAfter(hanGiaoNhanh);

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("maKN", kn.getMaKN());
        m.put("maChuyen", ch.getMaChuyen());
        m.put("tieuDe", bd.getTieuDe());
        m.put("diemLay", bd.getDiemLay());
        m.put("diemGiao", bd.getDiemGiao());
        m.put("tenKH", kh.getHoTen());
        m.put("sdtKH", kh.getSdt());
        m.put("tenTaiXe", tx.getHoTen());
        m.put("sdtTaiXe", tx.getSdt());
        m.put("bienSo", ch.getBaoGia().getXe().getBienSo());
        m.put("thuTuChuyen", ch.getTrangThaiChuyen().getThuTu());
        m.put("trangThaiChuyen", ch.getTrangThaiChuyen().getTenTT());
        m.put("giaoNhanh", Boolean.TRUE.equals(bd.getGiaoNhanh()));
        m.put("phiDichVuThem", bd.getPhiDichVuThem());
        m.put("thoiGianBatDau", ch.getThoiGianBatDau());
        m.put("tgGiaoThucTe", ch.getTgGiaoThucTe());
        m.put("hanGiaoNhanh", hanGiaoNhanh);
        m.put("giaoTreHan", giaoTreHan);
        m.put("tinhTrangHang", ch.getTinhTrangHang());
        m.put("moTaSuCo", ch.getMoTaSuCo());
        m.put("tongTienEscrow", latestGd.map(GiaoDich::getSoTien).orElse(BigDecimal.ZERO));
        m.put("trangThaiEscrow", latestGd.map(GiaoDich::getTrangThai).orElse("Chưa thanh toán"));
        m.put("tienGiaiNgan", latestGd.map(GiaoDich::getTienGiaiNgan).orElse(null));
        m.put("anhGiao", anhGiao);
        m.put("nguoiGui", kn.getNguoiGui().getHoTen());
        m.put("vaiTroNguoiGui", kn.getNguoiGui().getNhomNguoiDung().getTenNhom());
        m.put("loaiKN", kn.getLoaiKhieuNai().getTenLoaiKN());
        m.put("noiDung", kn.getNoiDung());
        m.put("deNghi", kn.getDeNghi());
        m.put("thoiGianGui", kn.getThoiGianGui());
        m.put("ketQua", kn.getKetQua());
        m.put("soTienHoan", kn.getSoTienHoan());
        m.put("ghiChuXL", kn.getGhiChuXL());
        m.put("nguoiXL", kn.getNguoiXL() != null ? kn.getNguoiXL().getHoTen() : null);
        m.put("thoiGianXL", kn.getThoiGianXL());
        m.put("danhSachBangChung", urls);
        return m;
    }
}
