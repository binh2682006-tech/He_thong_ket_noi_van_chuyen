package com.doan.backend.repository;

import com.doan.backend.entity.BaoGia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface BaoGiaRepository extends JpaRepository<BaoGia, Integer> {
    boolean existsByBaiDang_MaBDAndTaiXe_MaTXAndTrangThai(Integer maBD, Integer maTX, String trangThai);
    boolean existsByXe_BienSo(String bienSo);
    List<BaoGia> findByBaiDang_MaBDOrderByGiaBaoAsc(Integer maBD);
    List<BaoGia> findByTaiXe_MaTXOrderByMaBGDesc(Integer maTX);
    List<BaoGia> findByTaiXe_MaTXAndTrangThai(Integer maTX, String trangThai);
    long countByBaiDang_MaBDAndTrangThai(Integer maBD, String trangThai);
    long countByBaiDang_MaBD(Integer maBD);
    Optional<BaoGia> findTopByBaiDang_MaBDAndTaiXe_MaTXOrderByMaBGDesc(Integer maBD, Integer maTX);

    @Transactional
    void deleteByBaiDang_MaBD(Integer maBD);
}
