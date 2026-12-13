package com.doan.backend.service;

import com.doan.backend.dto.ViTriRequest;
import com.doan.backend.entity.*;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.repository.ChuyenRepository;
import com.doan.backend.repository.HuyChuyenRepository;
import com.doan.backend.repository.ViTriRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ViTriService {
    private final ViTriRepository viTriRepo;
    private final ChuyenRepository chuyenRepo;
    private final HuyChuyenRepository huyChuyenRepo;

    @Transactional
    public Map<String, Object> capNhatViTri(Integer maChuyen, TaiKhoan currentUser, ViTriRequest req) {
        Chuyen chuyen = chuyenRepo.findById(maChuyen)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy chuyến #" + maChuyen));
        if (huyChuyenRepo.existsById(maChuyen)) {
            throw new RuntimeException("Chuyến hàng #" + maChuyen + " đã bị hủy — không thể phát tọa độ GPS!");
        }
        if (!chuyen.getBaoGia().getTaiXe().getMaTX().equals(currentUser.getMaTK())) {
            throw new ForbiddenException("Chỉ tài xế phụ trách chuyến này mới được gửi tọa độ GPS!");
        }
        int step = chuyen.getTrangThaiChuyen().getThuTu();
        if (step != 2 && step != 3) {
            throw new RuntimeException("Chỉ được phát tọa độ GPS khi chuyến đang ở bước 2 hoặc bước 3!");
        }

        ViTri saved = viTriRepo.save(ViTri.builder()
                .chuyen(chuyen)
                .kinhDo(req.getKinhDo())
                .viDo(req.getViDo())
                .thoiGian(LocalDateTime.now())
                .build());

        return toPoint(saved);
    }

    public Map<String, Object> getViTriChuyen(Integer maChuyen, TaiKhoan currentUser) {
        Chuyen chuyen = chuyenRepo.findById(maChuyen)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy chuyến #" + maChuyen));
        Integer maKH = chuyen.getBaoGia().getBaiDang().getKhachHang().getMaTK();
        Integer maTX = chuyen.getBaoGia().getTaiXe().getMaTX();
        if (!currentUser.getMaTK().equals(maKH)
                && !currentUser.getMaTK().equals(maTX)
                && !Integer.valueOf(3).equals(currentUser.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Bạn không có quyền xem vị trí GPS của chuyến này!");
        }

        List<ViTri> path = viTriRepo.findByChuyen_MaChuyenOrderByThoiGianAsc(maChuyen);
        Optional<ViTri> latest = viTriRepo.findTopByChuyen_MaChuyenOrderByThoiGianDesc(maChuyen);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("maChuyen", maChuyen);
        res.put("toaDoLay", chuyen.getBaoGia().getBaiDang().getToaDoLay());
        res.put("toaDoGiao", chuyen.getBaoGia().getBaiDang().getToaDoGiao());
        res.put("viTriHienTai", latest.map(this::toPoint).orElse(null));
        res.put("loTrinh", path.stream().map(this::toPoint).toList());
        return res;
    }

    private Map<String, Object> toPoint(ViTri vt) {
        Map<String, Object> p = new LinkedHashMap<>();
        p.put("maVT", vt.getMaVT());
        p.put("kinhDo", vt.getKinhDo());
        p.put("viDo", vt.getViDo());
        p.put("thoiGian", vt.getThoiGian());
        return p;
    }
}
