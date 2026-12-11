package com.doan.backend.repository;

import com.doan.backend.entity.LoaiGdVi;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LoaiGdViRepository extends JpaRepository<LoaiGdVi, Integer> {
    Optional<LoaiGdVi> findByTenLoaiGD(String tenLoaiGD);
}