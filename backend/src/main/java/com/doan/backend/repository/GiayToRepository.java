package com.doan.backend.repository;

import com.doan.backend.entity.GiayTo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface GiayToRepository extends JpaRepository<GiayTo, Integer> {
    List<GiayTo> findByTaiXe_MaTX(Integer maTX);
    List<GiayTo> findByXe_BienSo(String bienSo);
    boolean existsByXe_BienSoAndTrangThaiIn(String bienSo, List<String> trangThais);

    @Transactional
    void deleteByTaiXe_MaTX(Integer maTX);

    @Transactional
    void deleteByXe_BienSo(String bienSo);
}
