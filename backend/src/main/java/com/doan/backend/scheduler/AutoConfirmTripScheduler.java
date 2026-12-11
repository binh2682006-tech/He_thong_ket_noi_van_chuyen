package com.doan.backend.scheduler;

import com.doan.backend.entity.Chuyen;
import com.doan.backend.repository.ChuyenRepository;
import com.doan.backend.repository.KhieuNaiRepository;
import com.doan.backend.service.ChuyenService;
import com.doan.backend.service.ThamSoService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AutoConfirmTripScheduler {
    private final ChuyenRepository chuyenRepo;
    private final KhieuNaiRepository khieuNaiRepo;
    private final ChuyenService chuyenService;
    private final ThamSoService thamSoService;

    @Scheduled(fixedRate = 300000)
    public void autoConfirmDeliveredTrips() {
        int hours = thamSoService.getInt("TS03");
        LocalDateTime cutoff = LocalDateTime.now().minusHours(hours);
        List<Chuyen> delivered = chuyenRepo.findByTrangThaiChuyen_ThuTu(4);
        for (Chuyen c : delivered) {
            if (c.getTgGiaoThucTe() != null && !c.getTgGiaoThucTe().isAfter(cutoff)
                    && !khieuNaiRepo.existsByChuyen_MaChuyenAndKetQuaIsNull(c.getMaChuyen())) {
                try {
                    chuyenService.hoanThanhChuyen(c);
                } catch (Exception ignored) {
                }
            }
        }
    }
}
