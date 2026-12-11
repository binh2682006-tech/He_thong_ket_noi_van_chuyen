package com.doan.backend.service;

import com.doan.backend.dto.DuyetRequest;
import com.doan.backend.entity.BaiDang;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.repository.BaiDangRepository;
import com.doan.backend.repository.TaiKhoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminBaiDangService {
    private final BaiDangRepository baiDangRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final BaiDangService baiDangService;
    private final NhatKyService nhatKyService;
    private final ThongBaoService thongBaoService;

    public List<Map<String, Object>> getDanhSachBaiDang(String trangThai) {
        List<BaiDang> list = (trangThai == null || trangThai.isBlank())
                ? baiDangRepo.findAll()
                : baiDangRepo.findByTrangThaiOrderByNgayDangDesc(trangThai);
        List<Map<String, Object>> res = new ArrayList<>();
        for (BaiDang bd : list) {
            res.add(baiDangService.toBaiDangDto(bd));
        }
        return res;
    }

    @Transactional
    public Map<String, Object> duyetBaiDang(Integer maBD, TaiKhoan admin, DuyetRequest req) {
        BaiDang bd = baiDangRepo.findById(maBD)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bài đăng #" + maBD));
        if (!"Chờ duyệt".equals(bd.getTrangThai())) {
            throw new RuntimeException("Chỉ được duyệt bài đăng đang ở trạng thái Chờ duyệt (hiện tại: " + bd.getTrangThai() + ")");
        }

        String ketQua = req.getKetQua().trim();
        if (!"Đã duyệt".equals(ketQua) && !"Từ chối".equals(ketQua)) {
            throw new RuntimeException("Kết quả phải là 'Đã duyệt' hoặc 'Từ chối'!");
        }
        if ("Từ chối".equals(ketQua) && (req.getLyDoTuChoi() == null || req.getLyDoTuChoi().isBlank())) {
            throw new RuntimeException("Bắt buộc nhập lý do từ chối bài đăng!");
        }

        TaiKhoan managedAdmin = taiKhoanRepo.findById(admin.getMaTK()).orElseThrow();
        bd.setTrangThai(ketQua);
        bd.setNguoiDuyet(managedAdmin);
        bd.setLyDoTuChoi("Từ chối".equals(ketQua) ? req.getLyDoTuChoi().trim() : null);

        BaiDang saved = baiDangRepo.save(bd);

        String action = "Đã duyệt".equals(ketQua) ? "DUYET_BAI_DANG" : "TU_CHOI_BAI_DANG";
        nhatKyService.ghiNhatKy(admin.getMaTK(), action, "BAIDANG", String.valueOf(maBD),
                "Đã duyệt".equals(ketQua) ? "Duyệt bài đăng #" + maBD : "Từ chối bài đăng #" + maBD + ": " + bd.getLyDoTuChoi());

        String tbMsg = "Đã duyệt".equals(ketQua)
                ? "Bài đăng '" + bd.getTieuDe() + "' đã được duyệt và hiển thị lên bản tin."
                : "Bài đăng '" + bd.getTieuDe() + "' bị từ chối. Lý do: " + bd.getLyDoTuChoi();
        thongBaoService.guiThongBao(bd.getKhachHang().getMaTK(), action, tbMsg);

        return baiDangService.toBaiDangDto(saved);
    }
}
