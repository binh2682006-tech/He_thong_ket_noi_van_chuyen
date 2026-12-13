package com.doan.backend.repository;

import com.doan.backend.entity.KhieuNai;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface KhieuNaiRepository extends JpaRepository<KhieuNai, Integer> {
    long countByThoiGianGuiBetween(LocalDateTime from, LocalDateTime to);

    boolean existsByChuyen_MaChuyenAndKetQuaIsNull(Integer maChuyen);
    List<KhieuNai> findByNguoiGui_MaTKOrderByThoiGianGuiDesc(Integer maTK);
    List<KhieuNai> findByKetQuaIsNullOrderByThoiGianGuiAsc();
    List<KhieuNai> findAllByOrderByThoiGianGuiDesc();

    @Transactional
    void deleteByChuyen_MaChuyen(Integer maChuyen);
}
