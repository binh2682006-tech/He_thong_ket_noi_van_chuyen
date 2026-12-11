package com.doan.backend.repository;

import com.doan.backend.entity.AnhBaiDang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface AnhBaiDangRepository extends JpaRepository<AnhBaiDang, Integer> {
    List<AnhBaiDang> findByBaiDang_MaBD(Integer maBD);

    @Transactional
    void deleteByBaiDang_MaBD(Integer maBD);
}
