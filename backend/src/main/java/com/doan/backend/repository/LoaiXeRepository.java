package com.doan.backend.repository;

import com.doan.backend.entity.LoaiXe;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LoaiXeRepository extends JpaRepository<LoaiXe, Integer> {
    Optional<LoaiXe> findByTenLoaiXe(String tenLoaiXe);
}