package com.doan.backend.service;

import com.doan.backend.entity.ThamSo;
import com.doan.backend.repository.ThamSoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ThamSoService {

    private final ThamSoRepository thamSoRepo;

    public BigDecimal getDecimal(String maTS) {
        return thamSoRepo.findById(maTS)
                .map(ThamSo::getGiaTri)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tham số: " + maTS));
    }

    public int getInt(String maTS) {
        return getDecimal(maTS).intValue();
    }

    public List<ThamSo> getAll() {
        return thamSoRepo.findAll();
    }
}