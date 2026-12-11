package com.doan.backend.repository;

import com.doan.backend.entity.ChucNang;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChucNangRepository extends JpaRepository<ChucNang, Integer> {
    Optional<ChucNang> findByUrl(String url);
}
