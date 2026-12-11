package com.doan.backend;

import com.doan.backend.repository.*;
import com.doan.backend.service.ThamSoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DataSeederTest {

    @Autowired
    private HangGplxRepository hangGplxRepo;
    @Autowired
    private LoaiXeRepository loaiXeRepo;
    @Autowired
    private LoaiHangRepository loaiHangRepo;
    @Autowired
    private TrangThaiChuyenRepository trangThaiChuyenRepo;
    @Autowired
    private ThamSoRepository thamSoRepo;
    @Autowired
    private NhomNguoiDungRepository nhomRepo;
    @Autowired
    private TaiKhoanRepository taiKhoanRepo;
    @Autowired
    private ThamSoService thamSoService;

    @Test
    void seedDataShouldBeComplete() {
        assertEquals(4, hangGplxRepo.count());
        assertEquals(5, loaiXeRepo.count());
        assertEquals(5, loaiHangRepo.count());
        assertEquals(5, trangThaiChuyenRepo.count());
        assertEquals(13, thamSoRepo.count());
        assertTrue(nhomRepo.count() >= 3);
        assertTrue(taiKhoanRepo.existsByEmail("khach@demo.com"));
        assertTrue(taiKhoanRepo.existsByEmail("taixe@demo.com"));
        assertTrue(taiKhoanRepo.existsByEmail("admin@demo.com"));
        assertEquals(0, new BigDecimal("10").compareTo(thamSoService.getDecimal("TS01")));
    }
}