package com.doan.backend.service;

import com.doan.backend.dto.BanTinFilterRequest;
import com.doan.backend.entity.BaiDang;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.entity.TaiXe;
import com.doan.backend.entity.Xe;
import com.doan.backend.exception.ForbiddenException;
import com.doan.backend.repository.BaiDangRepository;
import com.doan.backend.repository.TaiXeRepository;
import com.doan.backend.repository.XeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BanTinService {
    private final TaiXeRepository taiXeRepo;
    private final XeRepository xeRepo;
    private final BaiDangRepository baiDangRepo;
    private final BaiDangService baiDangService;
    private final TaiXeService taiXeService;

    public List<Map<String, Object>> getBanTinPhuHop(TaiKhoan currentUser, BanTinFilterRequest filter) {
        if (!Integer.valueOf(2).equals(currentUser.getNhomNguoiDung().getMaNhom())) {
            throw new ForbiddenException("Chỉ Tài xế mới được xem Bản tin đơn hàng!");
        }
        TaiXe tx = taiXeRepo.findById(currentUser.getMaTK())
                .orElseThrow(() -> new ForbiddenException("Bạn chưa khai báo hồ sơ tài xế (MH04)!"));
        if (!"Đã duyệt".equals(tx.getTrangThaiDuyet())) {
            throw new ForbiddenException("Hồ sơ tài xế chưa được duyệt (trạng thái: " + tx.getTrangThaiDuyet() + ")!");
        }

        List<Xe> myVehicles = xeRepo.findByTaiXe_MaTX(tx.getMaTX());
        if (myVehicles.isEmpty()) {
            return List.of();
        }

        BigDecimal maxKg = myVehicles.stream()
                .map(Xe::getTaiTrongKg)
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);

        List<BaiDang> posts = baiDangRepo
                .findByTrangThaiAndKhoiLuongKgLessThanEqualOrderByNgayDangDesc("Đã duyệt", maxKg);

        List<Map<String, Object>> result = new ArrayList<>();
        for (BaiDang bd : posts) {
            if (filter != null) {
                if (filter.getKhuVuc() != null && !filter.getKhuVuc().isBlank()) {
                    String kw = filter.getKhuVuc().trim().toLowerCase();
                    if (!bd.getDiemLay().toLowerCase().contains(kw) && !bd.getDiemGiao().toLowerCase().contains(kw)) {
                        continue;
                    }
                }
                if (filter.getMaLoaiXe() != null && !filter.getMaLoaiXe().equals(bd.getLoaiXe().getMaLoaiXe())) {
                    continue;
                }
                if (filter.getGiaoNhanh() != null && !filter.getGiaoNhanh().equals(bd.getGiaoNhanh())) {
                    continue;
                }
                if (filter.getTuNgay() != null && bd.getThoiGianLay().toLocalDate().isBefore(filter.getTuNgay())) {
                    continue;
                }
                if (filter.getDenNgay() != null && bd.getThoiGianLay().toLocalDate().isAfter(filter.getDenNgay())) {
                    continue;
                }
            }

            List<Map<String, Object>> xePhuHop = myVehicles.stream()
                    .filter(x -> x.getTaiTrongKg().compareTo(bd.getKhoiLuongKg()) >= 0)
                    .map(taiXeService::toXeDto)
                    .toList();

            Map<String, Object> dto = new LinkedHashMap<>(baiDangService.toBaiDangDto(bd));
            dto.put("xePhuHop", xePhuHop);
            result.add(dto);
        }
        return result;
    }
}
