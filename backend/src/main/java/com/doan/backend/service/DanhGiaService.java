package com.doan.backend.service;

import com.doan.backend.dto.DanhGiaRequest;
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
public class DanhGiaService {
    private final DanhGiaRepository danhGiaRepo;
    private final ChuyenRepository chuyenRepo;
    private final TaiKhoanRepository taiKhoanRepo;

    @Transactional
    public Map<String, Object> taoDanhGia(TaiKhoan currentUser, DanhGiaRequest req) {
        Chuyen chuyen = chuyenRepo.findById(req.getMaChuyen())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy chuyến #" + req.getMaChuyen()));

        if (!Integer.valueOf(5).equals(chuyen.getTrangThaiChuyen().getThuTu())) {
            throw new RuntimeException("Chỉ được đánh giá khi chuyến hàng đã Hoàn thành (bước 5) (QĐ11)!");
        }

        Integer maKH = chuyen.getBaoGia().getBaiDang().getKhachHang().getMaTK();
        Integer maTX = chuyen.getBaoGia().getTaiXe().getMaTX();
        Integer me = currentUser.getMaTK();

        Integer targetId;
        if (me.equals(maKH)) {
            targetId = maTX;
        } else if (me.equals(maTX)) {
            targetId = maKH;
        } else {
            throw new ForbiddenException("Bạn không thuộc chuyến hàng này nên không thể đánh giá!");
        }

        if (danhGiaRepo.existsByChuyen_MaChuyenAndNguoiDanhGia_MaTK(chuyen.getMaChuyen(), me)) {
            throw new RuntimeException("Bạn đã đánh giá chuyến hàng này rồi (QĐ11)!");
        }

        TaiKhoan nguoiDG = taiKhoanRepo.findById(me).orElseThrow();
        TaiKhoan nguoiDuocDG = taiKhoanRepo.findById(targetId).orElseThrow();

        DanhGia saved = danhGiaRepo.save(DanhGia.builder()
                .chuyen(chuyen)
                .nguoiDanhGia(nguoiDG)
                .nguoiDuocDG(nguoiDuocDG)
                .soSao(req.getSoSao())
                .nhanXet(req.getNhanXet())
                .thoiGian(LocalDateTime.now())
                .build());

        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDanhGiaCuaUser(Integer maTK) {
        Double avg = danhGiaRepo.findAvgRatingByUser(maTK);
        List<Map<String, Object>> list = danhGiaRepo.findByNguoiDuocDG_MaTKOrderByThoiGianDesc(maTK)
                .stream().map(this::toDto).toList();
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("maTK", maTK);
        res.put("diemTrungBinh", avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0);
        res.put("soLuotDanhGia", list.size());
        res.put("danhSach", list);
        res.put("daGui", danhGiaRepo.findByNguoiDanhGia_MaTKOrderByThoiGianDesc(maTK)
                .stream().map(this::toDto).toList());
        return res;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTatCaDanhGia() {
        return danhGiaRepo.findAll().stream()
                .sorted(Comparator.comparing(DanhGia::getThoiGian, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toDto)
                .toList();
    }

    private Map<String, Object> toDto(DanhGia dg) {
        BaiDang bd = dg.getChuyen().getBaoGia().getBaiDang();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("maDG", dg.getMaDG());
        m.put("maChuyen", dg.getChuyen().getMaChuyen());
        m.put("tieuDe", bd.getTieuDe());
        m.put("diemLay", bd.getDiemLay());
        m.put("diemGiao", bd.getDiemGiao());
        m.put("nguoiDanhGia", dg.getNguoiDanhGia().getHoTen());
        m.put("vaiTroNguoiDG", dg.getNguoiDanhGia().getNhomNguoiDung().getTenNhom());
        m.put("nguoiDuocDG", dg.getNguoiDuocDG().getHoTen());
        m.put("vaiTroNguoiDuocDG", dg.getNguoiDuocDG().getNhomNguoiDung().getTenNhom());
        m.put("soSao", dg.getSoSao());
        m.put("nhanXet", dg.getNhanXet());
        m.put("thoiGian", dg.getThoiGian());
        return m;
    }
}
