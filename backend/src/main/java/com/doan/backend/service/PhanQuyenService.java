package com.doan.backend.service;

import com.doan.backend.entity.PhanQuyen;
import com.doan.backend.repository.PhanQuyenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class PhanQuyenService {
    private final PhanQuyenRepository phanQuyenRepo;

    public List<Map<String, Object>> getMenuTheoNhom(Integer maNhom) {
        List<PhanQuyen> list = phanQuyenRepo
                .findByNhomNguoiDung_MaNhomAndXemTrueAndChucNang_HienThiMenuTrueOrderByChucNang_ThuTuAsc(maNhom);

        List<Map<String, Object>> result = new ArrayList<>();
        for (PhanQuyen pq : list) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("maCN", pq.getChucNang().getMaCN());
            item.put("tenCN", pq.getChucNang().getTenCN());
            item.put("url", pq.getChucNang().getUrl());
            item.put("thuTu", pq.getChucNang().getThuTu());
            item.put("nhom", pq.getChucNang().getNhomChucNang().getTenNhomCN());
            item.put("xem", pq.getXem());
            item.put("them", pq.getThem());
            item.put("sua", pq.getSua());
            item.put("xoa", pq.getXoa());
            result.add(item);
        }
        return result;
    }

    public boolean hasPermission(Integer maNhom, String url, String action) {
        Optional<PhanQuyen> opt = phanQuyenRepo.findByNhomNguoiDung_MaNhomAndChucNang_Url(maNhom, url);
        if (opt.isEmpty()) return false;
        PhanQuyen pq = opt.get();
        return switch (action.toLowerCase()) {
            case "xem" -> Boolean.TRUE.equals(pq.getXem());
            case "them" -> Boolean.TRUE.equals(pq.getThem());
            case "sua" -> Boolean.TRUE.equals(pq.getSua());
            case "xoa" -> Boolean.TRUE.equals(pq.getXoa());
            default -> false;
        };
    }
}
