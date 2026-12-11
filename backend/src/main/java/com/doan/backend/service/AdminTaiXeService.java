package com.doan.backend.service;

import com.doan.backend.dto.DuyetRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.entity.TaiXe;
import com.doan.backend.repository.TaiKhoanRepository;
import com.doan.backend.repository.TaiXeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminTaiXeService {
    private final TaiXeRepository taiXeRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final TaiXeService taiXeService;
    private final NhatKyService nhatKyService;
    private final ThongBaoService thongBaoService;

    public List<Map<String, Object>> getDanhSachTaiXe(String trangThai) {
        List<TaiXe> list = (trangThai == null || trangThai.isBlank())
                ? taiXeRepo.findAll()
                : taiXeRepo.findByTrangThaiDuyetOrderByMaTXDesc(trangThai);
        List<Map<String, Object>> res = new ArrayList<>();
        for (TaiXe tx : list) {
            res.add(taiXeService.toTaiXeDto(tx));
        }
        return res;
    }

    public Map<String, Object> getChiTietHoSo(Integer maTX) {
        TaiXe tx = taiXeRepo.findById(maTX)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy hồ sơ tài xế #" + maTX));
        Map<String, Object> detail = new LinkedHashMap<>(taiXeService.toTaiXeDto(tx));
        detail.put("danhSachXe", taiXeService.getDanhSachXe(maTX));
        detail.put("danhSachGiayTo", taiXeService.getDanhSachGiayTo(maTX));
        return detail;
    }

    @Transactional
    public Map<String, Object> duyetHoSo(Integer maTX, TaiKhoan admin, DuyetRequest req) {
        TaiXe tx = taiXeRepo.findById(maTX)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy hồ sơ tài xế #" + maTX));

        String ketQua = req.getKetQua().trim();
        if (!"Đã duyệt".equals(ketQua) && !"Từ chối".equals(ketQua)) {
            throw new RuntimeException("Kết quả duyệt phải là 'Đã duyệt' hoặc 'Từ chối'!");
        }
        if ("Từ chối".equals(ketQua) && (req.getLyDoTuChoi() == null || req.getLyDoTuChoi().isBlank())) {
            throw new RuntimeException("Vui lòng nhập lý do từ chối hồ sơ tài xế!");
        }

        TaiKhoan managedAdmin = taiKhoanRepo.findById(admin.getMaTK()).orElseThrow();
        tx.setTrangThaiDuyet(ketQua);
        tx.setNguoiDuyet(managedAdmin);
        tx.setNgayDuyet(LocalDateTime.now());
        tx.setLyDoTuChoi("Từ chối".equals(ketQua) ? req.getLyDoTuChoi().trim() : null);

        TaiXe saved = taiXeRepo.save(tx);

        String action = "Đã duyệt".equals(ketQua) ? "DUYET_TAI_XE" : "TU_CHOI_TAI_XE";
        String detail = "Đã duyệt".equals(ketQua)
                ? "Duyệt hồ sơ tài xế #" + maTX
                : "Từ chối hồ sơ tài xế #" + maTX + ": " + tx.getLyDoTuChoi();
        nhatKyService.ghiNhatKy(admin.getMaTK(), action, "TAIXE", String.valueOf(maTX), detail);

        String tbMsg = "Đã duyệt".equals(ketQua)
                ? "Hồ sơ tài xế của bạn đã được duyệt! Bạn có thể nhận đơn hàng ngay."
                : "Hồ sơ tài xế bị từ chối. Lý do: " + tx.getLyDoTuChoi();
        thongBaoService.guiThongBao(maTX, action, tbMsg);

        return taiXeService.toTaiXeDto(saved);
    }
}
