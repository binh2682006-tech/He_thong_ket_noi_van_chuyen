package com.doan.backend.repository;

import com.doan.backend.entity.HuyChuyen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public interface HuyChuyenRepository extends JpaRepository<HuyChuyen, Integer> {
    long countByNguoiHuy_MaTKAndThoiGianHuyAfter(Integer maTK, LocalDateTime tuNgay);
    long countByThoiGianHuyBetween(LocalDateTime from, LocalDateTime to);

    @Transactional
    void deleteByNguoiHuy_MaTK(Integer maTK);
}
