package com.doan.backend.repository;

import com.doan.backend.entity.Xe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface XeRepository extends JpaRepository<Xe, String> {
    List<Xe> findByTaiXe_MaTX(Integer maTX);

    @Transactional
    void deleteByTaiXe_MaTX(Integer maTX);
}
