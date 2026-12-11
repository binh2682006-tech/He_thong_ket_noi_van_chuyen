package com.doan.backend.repository;

import com.doan.backend.entity.GiaoDich;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface GiaoDichRepository extends JpaRepository<GiaoDich, Integer> {
    Optional<GiaoDich> findTopByChuyen_MaChuyenOrderByThoiGianDesc(Integer maChuyen);
    boolean existsByChuyen_MaChuyenAndTrangThaiIn(Integer maChuyen, Collection<String> trangThais);
    Optional<GiaoDich> findByMaGDCong(String maGDCong);
    List<GiaoDich> findByChuyen_BaoGia_BaiDang_KhachHang_MaTKOrderByThoiGianDesc(Integer maKH);
    List<GiaoDich> findByThoiGianBetweenOrderByThoiGianDesc(LocalDateTime from, LocalDateTime to);

    @Transactional
    void deleteByChuyen_MaChuyen(Integer maChuyen);
}
