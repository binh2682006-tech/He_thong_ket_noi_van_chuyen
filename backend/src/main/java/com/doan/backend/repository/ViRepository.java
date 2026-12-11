package com.doan.backend.repository;

import com.doan.backend.entity.Vi;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ViRepository extends JpaRepository<Vi, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vi v WHERE v.maTK = :maTK")
    Optional<Vi> findByIdForUpdate(@Param("maTK") Integer maTK);
}
