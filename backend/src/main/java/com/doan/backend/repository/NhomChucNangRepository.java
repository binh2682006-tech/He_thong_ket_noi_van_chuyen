package com.doan.backend.repository;

import com.doan.backend.entity.NhomChucNang;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NhomChucNangRepository extends JpaRepository<NhomChucNang, Integer> {
    Optional<NhomChucNang> findByTenNhomCN(String tenNhomCN);
}
