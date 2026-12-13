package com.doan.backend;

import com.doan.backend.entity.*;
import com.doan.backend.repository.*;
import org.junit.jupiter.api.AfterEach;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * V3 Phần 1: kiểm tra báo giá của tôi, số báo giá trong DTO bài đăng và cờ daBaoGia ở bản tin.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BaoGiaCuaToiTest {

    private static final String TITLE = "V3_CHECK_QUOTE_OF_MINE";

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private TaiXeRepository taiXeRepo;
    @Autowired private XeRepository xeRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;
    @Autowired private LoaiHangRepository loaiHangRepo;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private BaoGiaRepository baoGiaRepo;

    private Integer postId;
    private Integer quoteId;

    @AfterEach
    void cleanup() {
        if (quoteId != null) { baoGiaRepo.deleteById(quoteId); quoteId = null; }
        if (postId != null) { baiDangRepo.deleteById(postId); postId = null; }
    }

    private String login(String email, String pass) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sdtHoacEmail\":\"" + email + "\",\"matKhau\":\"" + pass + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(res.getResponse().getContentAsString());
        assertTrue(m.find());
        return m.group(1);
    }

    @Test
    void quoteOfMinePostCountsAndFeedFlag() throws Exception {
        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();
        TaiXe driver = taiXeRepo.findById(driverTk.getMaTK()).orElseThrow();
        Xe xe = xeRepo.findByTaiXe_MaTX(driver.getMaTX()).stream()
                .filter(x -> x.getTaiTrongKg().compareTo(new BigDecimal("500")) >= 0)
                .findFirst().orElseThrow();

        LoaiXe loaiXe = loaiXeRepo.findByTenLoaiXe("Xe tải nhỏ").orElseThrow();
        LoaiHang loaiHang = loaiHangRepo.findByTenLoaiHang("Hàng tiêu dùng").orElseThrow();

        BaiDang bd = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach).loaiHang(loaiHang).loaiXe(loaiXe)
                .tieuDe(TITLE).diemLay("Quận 1").diemGiao("Quận 7")
                .khoiLuongKg(new BigDecimal("100")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("300000")).giaoNhanh(false).phiDichVuThem(BigDecimal.ZERO)
                .nguoiNhan("Người nhận").sdtNguoiNhan("0901234567")
                .trangThai("Đã duyệt").ngayDang(LocalDateTime.now())
                .build());
        postId = bd.getMaBD();

        BaoGia bg = baoGiaRepo.save(BaoGia.builder()
                .baiDang(bd).taiXe(driver).xe(xe)
                .giaBao(new BigDecimal("310000"))
                .tgLayDuKien(LocalDateTime.now().plusHours(3))
                .tgGiaoDuKien(LocalDateTime.now().plusHours(6))
                .hieuLucDen(LocalDateTime.now().plusHours(12))
                .ghiChu("V3 test")
                .trangThai("Còn hiệu lực")
                .build());
        quoteId = bg.getMaBG();

        String driverToken = login("taixe@demo.com", "Demo1234");

        // 1. GET /api/bao-gia/cua-toi trả báo giá của tài xế + thông tin bài đăng + maChuyen
        String myQuotes = mockMvc.perform(get("/api/bao-gia/cua-toi")
                        .header("Authorization", "Bearer " + driverToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(myQuotes.contains(TITLE));
        assertTrue(myQuotes.contains("\"maBD\":" + bd.getMaBD()));
        assertTrue(myQuotes.contains("\"maKH\":" + khach.getMaTK()));
        assertTrue(myQuotes.contains("\"maChuyen\":null"));

        // 2. DTO bài đăng có soBaoGia / tongBaoGia / maChuyen
        String customerToken = login("khach@demo.com", "Demo1234");
        String postJson = mockMvc.perform(get("/api/bai-dang/" + bd.getMaBD())
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(postJson.contains("\"soBaoGia\":1"));
        assertTrue(postJson.contains("\"tongBaoGia\":1"));
        assertTrue(postJson.contains("\"maChuyen\":null"));

        // 3. Bản tin đánh dấu tài xế đã báo giá đơn này
        String feed = mockMvc.perform(get("/api/ban-tin")
                        .header("Authorization", "Bearer " + driverToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(feed.contains(TITLE));
        int titleIdx = feed.indexOf(TITLE);
        int quoteIdIdx = feed.indexOf("\"maBGCuaToi\":" + bg.getMaBG());
        assertTrue(quoteIdIdx > 0);
        assertTrue(feed.indexOf("\"daBaoGia\":true") > 0);
        assertTrue(Math.abs(quoteIdIdx - titleIdx) < 2000);
    }
}
