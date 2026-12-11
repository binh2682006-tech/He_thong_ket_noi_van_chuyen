package com.doan.backend;

import com.doan.backend.entity.*;
import com.doan.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ThanhToanServiceTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private TaiXeRepository taiXeRepo;
    @Autowired private XeRepository xeRepo;
    @Autowired private LoaiHangRepository loaiHangRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;
    @Autowired private TrangThaiChuyenRepository trangThaiRepo;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private BaoGiaRepository baoGiaRepo;
    @Autowired private ChuyenRepository chuyenRepo;
    @Autowired private GiaoDichRepository giaoDichRepo;

    private String login(String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sdtHoacEmail\":\"" + email + "\",\"matKhau\":\"Demo1234\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(res.getResponse().getContentAsString());
        assertTrue(m.find());
        return m.group(1);
    }

    @Test
    void escrowCalculationRetryAndDuplicateProtectionShouldWork() throws Exception {
        String khachToken = login("khach@demo.com");
        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();

        BaiDang bd = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach)
                .loaiHang(loaiHangRepo.findByTenLoaiHang("Hàng tiêu dùng").orElseThrow())
                .loaiXe(loaiXeRepo.findByTenLoaiXe("Xe máy").orElseThrow())
                .tieuDe("ESCROW_TEST").diemLay("Q1").diemGiao("Q7")
                .khoiLuongKg(new BigDecimal("10")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("100000")).giaoNhanh(true).phiDichVuThem(new BigDecimal("25000"))
                .nguoiNhan("Anh G").sdtNguoiNhan("0955555555").trangThai("Đã chọn tài xế").build());

        BaoGia bg = baoGiaRepo.save(BaoGia.builder()
                .baiDang(bd).taiXe(taiXeRepo.findById(driverTk.getMaTK()).orElseThrow())
                .xe(xeRepo.findById("59X1-12345").orElseThrow())
                .giaBao(new BigDecimal("100000"))
                .tgLayDuKien(LocalDateTime.now().plusDays(1))
                .tgGiaoDuKien(LocalDateTime.now().plusDays(1).plusHours(1))
                .hieuLucDen(LocalDateTime.now().plusHours(24))
                .trangThai("Được chọn").build());

        Chuyen chuyen = chuyenRepo.save(Chuyen.builder()
                .baoGia(bg).trangThaiChuyen(trangThaiRepo.findByThuTu(1).orElseThrow())
                .khachDaNhan(false).build());

        try {
            // Simulate failed payment -> saves Thất bại and allows retry
            mockMvc.perform(post("/api/thanh-toan/escrow")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"maChuyen\":" + chuyen.getMaChuyen() + ",\"phuongThuc\":\"VNPay\",\"moPhongThatBai\":true}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.trangThai").value("Thất bại"));

            // Retry real success -> 100000 + 25000 = 125000, Đang giữ trung gian
            mockMvc.perform(post("/api/thanh-toan/escrow")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"maChuyen\":" + chuyen.getMaChuyen() + ",\"phuongThuc\":\"VNPay\",\"moPhongThatBai\":false}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.soTien").value(125000))
                    .andExpect(jsonPath("$.trangThai").value("Đang giữ trung gian"));

            // Duplicate payment -> 400
            mockMvc.perform(post("/api/thanh-toan/escrow")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"maChuyen\":" + chuyen.getMaChuyen() + ",\"phuongThuc\":\"MoMo\"}"))
                    .andExpect(status().isBadRequest());
        } finally {
            giaoDichRepo.deleteByChuyen_MaChuyen(chuyen.getMaChuyen());
            chuyenRepo.deleteById(chuyen.getMaChuyen());
            baoGiaRepo.deleteByBaiDang_MaBD(bd.getMaBD());
            baiDangRepo.deleteById(bd.getMaBD());
        }
    }
}
