package com.doan.backend.repository;

import com.doan.backend.entity.KhieuNai;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface KhieuNaiRepository extends JpaRepository<KhieuNai, Integer> {
    long countByThoiGianGuiBetween(LocalDateTime from, LocalDateTime to);

    boolean existsByChuyen_MaChuyenAndKetQuaIsNull(Integer maChuyen);
    List<KhieuNai> findByNguoiGui_MaTKOrderByThoiGianGuiDesc(Integer maTK);
    List<KhieuNai> findByKetQuaIsNullOrderByThoiGianGuiAsc();
    List<KhieuNai> findAllByOrderByThoiGianGuiDesc();

    @Query("""
            SELECT k FROM KhieuNai k
            WHERE k.nguoiGui.maTK = :maTK
               OR k.chuyen.baoGia.baiDang.khachHang.maTK = :maTK
               OR k.chuyen.baoGia.taiXe.maTX = :maTK
            ORDER BY k.thoiGianGui DESC
            """)
    List<KhieuNai> findRelatedByUser(@Param("maTK") Integer maTK);

    @Transactional
    void deleteByChuyen_MaChuyen(Integer maChuyen);
}
