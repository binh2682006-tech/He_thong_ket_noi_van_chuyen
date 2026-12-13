package com.doan.backend;

import com.doan.backend.dto.BaiDangRequest;
import com.doan.backend.dto.RegisterRequest;
import com.doan.backend.dto.RutTienRequest;
import com.doan.backend.dto.UpdateProfileRequest;
import com.doan.backend.entity.*;
import com.doan.backend.repository.*;
import com.doan.backend.service.ChuyenService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * V4 Phần 1 và Phần 6: chặn tên người không hợp lệ và kiểm tra tổng tiền Escrow.
 */
@SpringBootTest
class ValidationV4Test {

    @Autowired private Validator validator;
    @Autowired private ChuyenService chuyenService;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private TaiXeRepository taiXeRepo;
    @Autowired private XeRepository xeRepo;
    @Autowired private LoaiHangRepository loaiHangRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;
    @Autowired private TrangThaiChuyenRepository trangThaiRepo;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private BaoGiaRepository baoGiaRepo;
    @Autowired private ChuyenRepository chuyenRepo;

    private boolean invalid(String field, Object dto) {
        Set<ConstraintViolation<Object>> errors = validator.validate(dto);
        return errors.stream().anyMatch((ConstraintViolation<Object> v) -> v.getPropertyPath().toString().equals(field));
    }

    private UpdateProfileRequest profile(String hoTen) {
        UpdateProfileRequest r = new UpdateProfileRequest();
        r.setHoTen(hoTen);
        return r;
    }

    @Test
    void rejectsInvalidVietnameseNamesAndAcceptsValidOnes() {
        // UpdateProfileRequest.hoTen
        assertTrue(invalid("hoTen", profile("123")));
        assertTrue(invalid("hoTen", profile("@@@")));
        assertTrue(invalid("hoTen", profile("a")));
        assertFalse(invalid("hoTen", profile("Nguyễn Văn An")));
        // Nhiều khoảng trắng được gộp lại trước khi validate.
        UpdateProfileRequest normalized = profile("  Nguyễn   Văn  An  ");
        assertEquals("Nguyễn Văn An", normalized.getHoTen());
        assertFalse(invalid("hoTen", normalized));
    }

    @Test
    void registerRejectsNameWithDigits() {
        RegisterRequest r = new RegisterRequest();
        r.setMaNhom(1);
        r.setHoTen("123");
        r.setSdt("0901234567");
        r.setEmail("test@example.com");
        r.setMatKhau("Demo1234");
        assertTrue(invalid("hoTen", r));

        r.setHoTen("Trần Thị Bích");
        assertFalse(invalid("hoTen", r));
    }

    @Test
    void postReceiverAndWithdrawNameRejectSymbols() {
        BaiDangRequest post = new BaiDangRequest();
        post.setNguoiNhan("@@@");
        assertTrue(invalid("nguoiNhan", post));
        post.setNguoiNhan("Nguyễn Văn An");
        assertFalse(invalid("nguoiNhan", post));

        RutTienRequest rut = new RutTienRequest();
        rut.setTenChuTK("123");
        assertTrue(invalid("tenChuTK", rut));
        rut.setTenChuTK("Nguyễn Văn An");
        assertFalse(invalid("tenChuTK", rut));
    }

    @Test
    void tripDtoTotalEqualsQuotePlusServiceFee() {
        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();

        BaiDang bd = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach)
                .loaiHang(loaiHangRepo.findByTenLoaiHang("Hàng tiêu dùng").orElseThrow())
                .loaiXe(loaiXeRepo.findByTenLoaiXe("Xe máy").orElseThrow())
                .tieuDe("V4_TOTAL_TEST").diemLay("Q1").diemGiao("Q7")
                .khoiLuongKg(new BigDecimal("10")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("100000")).giaoNhanh(true).phiDichVuThem(new BigDecimal("5000"))
                .nguoiNhan("Anh H").sdtNguoiNhan("0966666666").trangThai("Đã chọn tài xế").build());

        BaoGia bg = baoGiaRepo.save(BaoGia.builder()
                .baiDang(bd).taiXe(taiXeRepo.findById(driverTk.getMaTK()).orElseThrow())
                .xe(xeRepo.findById("59X1-12345").orElseThrow())
                .giaBao(new BigDecimal("100000"))
                .tgLayDuKien(LocalDateTime.now().plusDays(1))
                .tgGiaoDuKien(LocalDateTime.now().plusDays(1).plusHours(2))
                .hieuLucDen(LocalDateTime.now().plusHours(24))
                .trangThai("Được chọn").build());

        Chuyen chuyen = chuyenRepo.save(Chuyen.builder()
                .baoGia(bg).trangThaiChuyen(trangThaiRepo.findByThuTu(1).orElseThrow())
                .khachDaNhan(false).build());

        try {
            Map<String, Object> dto = chuyenService.toDto(chuyen);
            assertEquals(0, new BigDecimal("105000").compareTo((BigDecimal) dto.get("tongTien")));
        } finally {
            chuyenRepo.deleteById(chuyen.getMaChuyen());
            baoGiaRepo.deleteByBaiDang_MaBD(bd.getMaBD());
            baiDangRepo.deleteById(bd.getMaBD());
        }
    }
}
