package com.doan.backend.repository;

import com.doan.backend.entity.NhatKy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface NhatKyRepository extends JpaRepository<NhatKy, Integer> {
    List<NhatKy> findTop100ByOrderByThoiGianDesc();

    List<NhatKy> findByHanhDongOrderByThoiGianDesc(String hanhDong);

    List<NhatKy> findByThoiGianBetweenOrderByThoiGianDesc(LocalDateTime from, LocalDateTime to);

    @Transactional
    void deleteByTaiKhoan_MaTK(Integer maTK);
}
