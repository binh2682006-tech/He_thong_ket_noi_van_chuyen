package com.doan.backend.scheduler;

import com.doan.backend.entity.BaiDang;
import com.doan.backend.entity.BaoGia;
import com.doan.backend.repository.BaiDangRepository;
import com.doan.backend.repository.BaoGiaRepository;
import com.doan.backend.repository.ChuyenRepository;
import com.doan.backend.service.BaiDangService;
import com.doan.backend.service.NhatKyService;
import com.doan.backend.service.PricingHelper;
import com.doan.backend.service.ThamSoService;
import com.doan.backend.service.ThongBaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Scheduler vòng đời bài đăng (V6):
 * 1. Tự động hủy bài đăng quá hạn chưa chốt tài xế (TS15 / TS16 / TS17).
 * 2. Gợi ý khách hàng tăng giá khi chờ lâu chưa có tài xế báo giá / chốt đơn (TS14).
 */
@Component
@RequiredArgsConstructor
public class BaiDangLifecycleScheduler {
    private final BaiDangRepository baiDangRepo;
    private final BaoGiaRepository baoGiaRepo;
    private final ChuyenRepository chuyenRepo;
    private final ThamSoService thamSoService;
    private final ThongBaoService thongBaoService;
    private final NhatKyService nhatKyService;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void processOpenPosts() {
        LocalDateTime now = LocalDateTime.now();
        int phutGoiY = thamSoService.getInt("TS14");
        int phutHuyNhanh = thamSoService.getInt("TS15");
        int phutHuyThuong = thamSoService.getInt("TS16");
        int phutTreGioLay = thamSoService.getInt("TS17");

        List<BaiDang> openPosts = baiDangRepo.findByTrangThaiOrderByNgayDangDesc("Đã duyệt");
        for (BaiDang bd : openPosts) {
            // Bài đã có chuyến (đã chốt tài xế) thì bỏ qua.
            if (chuyenRepo.findFirstByBaoGia_BaiDang_MaBDOrderByMaChuyenDesc(bd.getMaBD()).isPresent()) {
                continue;
            }

            // Bước 1: kiểm tra tự hủy trước để không gợi ý tăng giá cho đơn vừa hết hạn.
            LocalDateTime hanTuHuy = BaiDangService.tinhHanTuHuy(bd, phutHuyNhanh, phutHuyThuong, phutTreGioLay);
            if (now.isAfter(hanTuHuy)) {
                autoCancel(bd);
                continue;
            }

            // Bước 2: gợi ý tăng giá (chỉ 1 lần cho mỗi chu kỳ đẩy đơn).
            if (Boolean.FALSE.equals(bd.getDaGoiYTangGia())) {
                long soBaoGia = baoGiaRepo.countByBaiDang_MaBDAndTrangThai(bd.getMaBD(), "Còn hiệu lực");
                LocalDateTime moc = bd.getThoiGianDayDon() != null ? bd.getThoiGianDayDon() : bd.getNgayDang();
                boolean khongCoBaoGia = soBaoGia == 0 && moc.plusMinutes(phutGoiY).isBefore(now);
                boolean coBaoGiaChuaChot = soBaoGia > 0 && moc.plusMinutes(phutGoiY + 5L).isBefore(now);
                if (khongCoBaoGia || coBaoGiaChuaChot) {
                    sendBoostSuggestion(bd, soBaoGia, phutGoiY, now);
                }
            }
        }
    }

    private void autoCancel(BaiDang bd) {
        for (BaoGia bg : baoGiaRepo.findByBaiDang_MaBDOrderByGiaBaoAsc(bd.getMaBD())) {
            if ("Còn hiệu lực".equals(bg.getTrangThai())) {
                bg.setTrangThai("Hết hạn");
                baoGiaRepo.save(bg);
                thongBaoService.guiThongBao(bg.getTaiXe().getMaTX(), "TU_HUY_BAI_DANG",
                        "Đơn #" + bd.getMaBD() + " đã tự động hủy do hết thời hạn chờ chốt.");
            }
        }
        bd.setTrangThai("Đã hủy");
        bd.setLyDoTuChoi("Hệ thống tự động hủy do quá thời hạn chờ mà chưa có tài xế được chốt.");
        baiDangRepo.save(bd);

        thongBaoService.guiThongBao(bd.getKhachHang().getMaTK(), "TU_HUY_BAI_DANG",
                "Đơn #" + bd.getMaBD() + " ('" + bd.getTieuDe() + "') đã tự động hủy do quá thời hạn chờ mà chưa chốt được tài xế. Bạn có thể đăng lại với mức giá hấp dẫn hơn.");
        nhatKyService.ghiNhatKy(null, "TU_HUY_BAI_DANG", "BAIDANG", String.valueOf(bd.getMaBD()),
                "Hệ thống tự động hủy bài đăng #" + bd.getMaBD() + " do quá thời hạn chờ chốt tài xế.");
    }

    private void sendBoostSuggestion(BaiDang bd, long soBaoGia, int phutGoiY, LocalDateTime now) {
        bd.setDaGoiYTangGia(true);
        bd.setThoiGianGoiYTangGia(now);
        baiDangRepo.save(bd);

        Map<String, Object> bangGia = PricingHelper.tinhGia(bd.getLoaiXe(), bd.getToaDoLay(), bd.getToaDoGiao(),
                bd.getKhoiLuongKg(), bd.getGiaoNhanh(), bd.getPhiDichVuThem());
        BigDecimal giaMax = (BigDecimal) bangGia.get("giaMax");
        BigDecimal giaDeXuat = (BigDecimal) bangGia.get("giaDeXuat");
        BigDecimal giaGoc = bd.getGiaMongMuon() != null && bd.getGiaMongMuon().compareTo(BigDecimal.ZERO) > 0
                ? bd.getGiaMongMuon() : giaDeXuat;
        BigDecimal goiY10 = tinhGoiY(giaGoc, "1.10", giaMax);
        BigDecimal goiY20 = tinhGoiY(giaGoc, "1.20", giaMax);

        String noiDung;
        if (soBaoGia == 0) {
            noiDung = "Đơn #" + bd.getMaBD() + " đã chờ hơn " + phutGoiY
                    + " phút nhưng chưa có tài xế báo giá. Bạn có thể tăng giá +10% ("
                    + goiY10.toPlainString() + "đ) hoặc +20% (" + goiY20.toPlainString()
                    + "đ) để hút tài xế nhanh hơn!";
        } else {
            noiDung = "Đơn #" + bd.getMaBD() + " đã chờ hơn " + (phutGoiY + 5)
                    + " phút chưa chốt tài xế. Hãy kiểm tra báo giá hoặc điều chỉnh giá mong muốn (gợi ý +10%: "
                    + goiY10.toPlainString() + "đ) để chốt sớm trước khi đơn tự hủy.";
        }
        thongBaoService.guiThongBao(bd.getKhachHang().getMaTK(), "GOI_Y_TANG_GIA", noiDung);
    }

    private BigDecimal tinhGoiY(BigDecimal giaGoc, String heSo, BigDecimal giaMax) {
        BigDecimal muc = giaGoc.multiply(new BigDecimal(heSo))
                .divide(new BigDecimal("1000"), 0, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("1000"));
        return muc.compareTo(giaMax) > 0 ? giaMax : muc;
    }
}
