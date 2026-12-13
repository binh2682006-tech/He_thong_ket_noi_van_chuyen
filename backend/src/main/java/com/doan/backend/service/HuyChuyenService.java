package com.doan.backend.service;

import com.doan.backend.dto.HuyChuyenRequest;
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
public class HuyChuyenService {
    private final HuyChuyenRepository huyChuyenRepo;
    private final ChuyenRepository chuyenRepo;
    private final BaiDangRepository baiDangRepo;
    private final GiaoDichRepository giaoDichRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final PhienDangNhapRepository phienRepo;
    private final ThamSoService thamSoService;
    private final ViService viService;
    private final ThongBaoService thongBaoService;
    private final NhatKyService nhatKyService;

    @Transactional
    public Map<String, Object> huyChuyen(Integer maChuyen, TaiKhoan currentUser, HuyChuyenRequest req) {
        Chuyen chuyen = chuyenRepo.findById(maChuyen)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy chuyến #" + maChuyen));

        if (huyChuyenRepo.existsById(maChuyen)) {
            throw new RuntimeException("Chuyến hàng này đã bị hủy trước đó!");
        }

        int step = chuyen.getTrangThaiChuyen().getThuTu();
        if (step >= 4) {
            throw new RuntimeException("Không thể hủy chuyến khi hàng đã giao (bước 4–5). Vui lòng dùng chức năng Khiếu nại!");
        }

        Integer maKH = chuyen.getBaoGia().getBaiDang().getKhachHang().getMaTK();
        Integer maTX = chuyen.getBaoGia().getTaiXe().getMaTX();
        boolean isCustomer = currentUser.getMaTK().equals(maKH);
        boolean isDriver = currentUser.getMaTK().equals(maTX);
        if (!isCustomer && !isDriver) {
            throw new ForbiddenException("Bạn không thuộc chuyến hàng này nên không có quyền hủy!");
        }

        BigDecimal phiHuy = BigDecimal.ZERO;
        Optional<GiaoDich> optGd = giaoDichRepo.findTopByChuyen_MaChuyenOrderByThoiGianDesc(maChuyen);
        boolean hasEscrow = optGd.isPresent() && "Đang giữ trung gian".equals(optGd.get().getTrangThai());

        if (isCustomer) {
            if (step >= 2 && hasEscrow) {
                BigDecimal tyLePhiHuy = thamSoService.getDecimal("TS02"); // 20%
                phiHuy = optGd.get().getSoTien().multiply(tyLePhiHuy)
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                viService.congTienPhiHuy(maTX, chuyen, phiHuy);
            }
            if (hasEscrow) {
                GiaoDich gd = optGd.get();
                gd.setTrangThai("Đã hoàn tiền");
                giaoDichRepo.save(gd);
            }
            thongBaoService.guiThongBao(maTX, "HUY_CHUYEN",
                    "Khách hàng đã hủy Chuyến #" + maChuyen + ". Phí hủy bồi thường: " + phiHuy + "đ.");
        } else {
            // Driver cancels -> refund 100%, check TS11 cancellations within TS12 days
            if (hasEscrow) {
                GiaoDich gd = optGd.get();
                gd.setTrangThai("Đã hoàn tiền");
                giaoDichRepo.save(gd);
            }
            thongBaoService.guiThongBao(maKH, "HUY_CHUYEN",
                    "Tài xế đã hủy Chuyến #" + maChuyen + ". Tiền Escrow (nếu có) được hoàn 100%.");
        }

        TaiKhoan managedUser = taiKhoanRepo.findById(currentUser.getMaTK()).orElseThrow();
        HuyChuyen saved = huyChuyenRepo.save(HuyChuyen.builder()
                .chuyen(chuyen)
                .nguoiHuy(managedUser)
                .lyDo(req.getLyDo().trim())
                .thoiGianHuy(LocalDateTime.now())
                .phiHuy(phiHuy)
                .build());

        BaiDang baiDang = chuyen.getBaoGia().getBaiDang();
        baiDang.setTrangThai("Đã hủy");
        baiDangRepo.save(baiDang);

        boolean taiKhoanBiKhoa = false;
        if (isDriver) {
            int maxHuy = thamSoService.getInt("TS11"); // 3
            int windowDays = thamSoService.getInt("TS12"); // 30
            long count = huyChuyenRepo.countByNguoiHuy_MaTKAndThoiGianHuyAfter(
                    maTX, LocalDateTime.now().minusDays(windowDays));
            if (count >= maxHuy) {
                managedUser.setTrangThai("Bị khóa");
                managedUser.setLyDoKhoa("Tự động khóa do hủy chuyến " + count + " lần trong " + windowDays + " ngày (QĐ6)");
                taiKhoanRepo.save(managedUser);
                phienRepo.deleteByTaiKhoan_MaTK(maTX);
                nhatKyService.ghiNhatKy(maTX, "TU_DONG_KHOA_TAI_XE", "TAIKHOAN", String.valueOf(maTX),
                        managedUser.getLyDoKhoa());
                taiKhoanBiKhoa = true;
            }
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("maChuyen", saved.getMaChuyen());
        res.put("nguoiHuy", saved.getNguoiHuy().getMaTK());
        res.put("lyDo", saved.getLyDo());
        res.put("phiHuy", saved.getPhiHuy());
        res.put("thoiGianHuy", saved.getThoiGianHuy());
        res.put("taiKhoanBiKhoa", taiKhoanBiKhoa);
        return res;
    }
}
