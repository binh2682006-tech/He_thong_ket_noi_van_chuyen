package com.doan.backend.service;

import com.doan.backend.dto.DuyetRequest;
import com.doan.backend.entity.BaiDang;
import com.doan.backend.entity.BaoGia;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.repository.BaiDangRepository;
import com.doan.backend.repository.BaoGiaRepository;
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
    private final BaoGiaRepository baoGiaRepo;

    @Transactional(readOnly = true)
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
        // Hậu kiểm (Post-moderation): Admin xử lý được bài đang "Chờ duyệt" hoặc đang "Đã duyệt" (chưa chốt tài xế).
        if (!"Chờ duyệt".equals(bd.getTrangThai()) && !"Đã duyệt".equals(bd.getTrangThai())) {
            throw new RuntimeException("Chỉ được duyệt/gỡ bài đăng đang ở trạng thái Chờ duyệt hoặc Đã duyệt (hiện tại: " + bd.getTrangThai() + ")");
        }

        String ketQua = req.getKetQua() == null ? "" : req.getKetQua().trim();
        if (!"Đã duyệt".equals(ketQua) && !"Từ chối".equals(ketQua)) {
            throw new RuntimeException("Kết quả phải là 'Đã duyệt' hoặc 'Từ chối'!");
        }
        if ("Từ chối".equals(ketQua)) {
            String lyDo = req.getLyDoTuChoi() == null ? "" : req.getLyDoTuChoi().trim();
            if (lyDo.length() < 5) {
                throw new RuntimeException("Bắt buộc nhập lý do từ chối/gỡ bài đăng (tối thiểu 5 ký tự)!");
            }
        }

        TaiKhoan managedAdmin = taiKhoanRepo.findById(admin.getMaTK()).orElseThrow();
        bd.setTrangThai(ketQua);
        bd.setNguoiDuyet(managedAdmin);
        bd.setLyDoTuChoi("Từ chối".equals(ketQua) ? req.getLyDoTuChoi().trim() : null);

        BaiDang saved = baiDangRepo.save(bd);

        if ("Từ chối".equals(ketQua)) {
            // Gỡ bài vi phạm: làm hết hiệu lực toàn bộ báo giá còn lại và thông báo cho các bên liên quan.
            for (BaoGia bg : baoGiaRepo.findByBaiDang_MaBDOrderByGiaBaoAsc(maBD)) {
                if ("Còn hiệu lực".equals(bg.getTrangThai())) {
                    bg.setTrangThai("Hết hạn");
                    baoGiaRepo.save(bg);
                    thongBaoService.guiThongBao(bg.getTaiXe().getMaTX(), "BAO_GIA_HET_HAN",
                            "Bài đăng #" + maBD + " đã bị gỡ khỏi bản tin. Lý do: " + bd.getLyDoTuChoi());
                }
            }
            nhatKyService.ghiNhatKy(admin.getMaTK(), "GO_BAI_VI_PHAM", "BAIDANG", String.valueOf(maBD),
                    "Gỡ bài đăng #" + maBD + " (từ chối): " + bd.getLyDoTuChoi());
            thongBaoService.guiThongBao(bd.getKhachHang().getMaTK(), "TU_CHOI_BAI_DANG",
                    "Bài đăng '" + bd.getTieuDe() + "' bị gỡ khỏi bản tin. Lý do: " + bd.getLyDoTuChoi());
        } else {
            nhatKyService.ghiNhatKy(admin.getMaTK(), "DUYET_BAI_DANG", "BAIDANG", String.valueOf(maBD),
                    "Duyệt bài đăng #" + maBD);
            thongBaoService.guiThongBao(bd.getKhachHang().getMaTK(), "DUYET_BAI_DANG",
                    "Bài đăng '" + bd.getTieuDe() + "' đã được duyệt và hiển thị lên bản tin.");
        }

        return baiDangService.toBaiDangDto(saved);
    }
}
