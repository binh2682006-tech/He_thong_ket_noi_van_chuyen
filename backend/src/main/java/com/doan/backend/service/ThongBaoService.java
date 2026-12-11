package com.doan.backend.service;

import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.entity.ThongBao;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.repository.TaiKhoanRepository;
import com.doan.backend.repository.ThongBaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ThongBaoService {
    private final ThongBaoRepository thongBaoRepo;
    private final TaiKhoanRepository taiKhoanRepo;

    @Transactional
    public ThongBao guiThongBao(Integer maTK, String loaiSuKien, String noiDung) {
        TaiKhoan tk = taiKhoanRepo.findById(maTK)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người nhận thông báo"));
        return thongBaoRepo.save(ThongBao.builder()
                .taiKhoan(tk)
                .loaiSuKien(loaiSuKien)
                .kenh("Ứng dụng")
                .noiDung(noiDung)
                .daDoc(false)
                .thoiGian(LocalDateTime.now())
                .build());
    }

    public List<Map<String, Object>> layThongBaoCuaToi(Integer maTK) {
        List<ThongBao> list = thongBaoRepo.findTop30ByTaiKhoan_MaTKOrderByThoiGianDesc(maTK);
        List<Map<String, Object>> res = new ArrayList<>();
        for (ThongBao tb : list) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("maTB", tb.getMaTB());
            m.put("loaiSuKien", tb.getLoaiSuKien());
            m.put("kenh", tb.getKenh());
            m.put("noiDung", tb.getNoiDung());
            m.put("daDoc", tb.getDaDoc());
            m.put("thoiGian", tb.getThoiGian());
            res.add(m);
        }
        return res;
    }

    public long demChuaDoc(Integer maTK) {
        return thongBaoRepo.countByTaiKhoan_MaTKAndDaDocFalse(maTK);
    }

    @Transactional
    public void danhDauDaDoc(Integer maTB, Integer maTK) {
        ThongBao tb = thongBaoRepo.findById(maTB)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy thông báo"));
        if (!tb.getTaiKhoan().getMaTK().equals(maTK)) {
            throw new ForbiddenException("Bạn không có quyền thao tác thông báo của người khác");
        }
        tb.setDaDoc(true);
        thongBaoRepo.save(tb);
    }

    @Transactional
    public void danhDauTatCaDaDoc(Integer maTK) {
        thongBaoRepo.markAllReadByMaTK(maTK);
    }
}
