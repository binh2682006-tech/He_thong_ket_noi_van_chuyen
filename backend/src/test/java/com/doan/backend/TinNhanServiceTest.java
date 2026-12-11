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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TinNhanServiceTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private TaiXeRepository taiXeRepo;
    @Autowired private XeRepository xeRepo;
    @Autowired private LoaiHangRepository loaiHangRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private BaoGiaRepository baoGiaRepo;
    @Autowired private TinNhanRepository tinNhanRepo;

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
    void oneToOneChatIsIsolatedPerQuote() throws Exception {
        String khachToken = login("khach@demo.com");
        String driverToken = login("taixe@demo.com");
        String adminToken = login("admin@demo.com");

        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail("taixe@demo.com", "taixe@demo.com").orElseThrow();
        TaiXe tx = taiXeRepo.findById(driverTk.getMaTK()).orElseThrow();
        Xe xe = xeRepo.findById("51C-67890").orElseThrow();

        BaiDang bd = baiDangRepo.save(BaiDang.builder()
                .khachHang(khach)
                .loaiHang(loaiHangRepo.findByTenLoaiHang("Hàng tiêu dùng").orElseThrow())
                .loaiXe(loaiXeRepo.findByTenLoaiXe("Xe tải nhỏ").orElseThrow())
                .tieuDe("CHAT_TEST_POST").diemLay("Q1").diemGiao("Q7")
                .khoiLuongKg(new BigDecimal("100")).thoiGianLay(LocalDateTime.now().plusDays(1))
                .giaMongMuon(new BigDecimal("200000")).giaoNhanh(false).phiDichVuThem(BigDecimal.ZERO)
                .nguoiNhan("Anh F").sdtNguoiNhan("0944444444").trangThai("Đã duyệt").build());

        BaoGia bg = baoGiaRepo.save(BaoGia.builder()
                .baiDang(bd).taiXe(tx).xe(xe)
                .giaBao(new BigDecimal("190000"))
                .tgLayDuKien(LocalDateTime.now().plusDays(1))
                .tgGiaoDuKien(LocalDateTime.now().plusDays(1).plusHours(2))
                .hieuLucDen(LocalDateTime.now().plusHours(24))
                .trangThai("Còn hiệu lực").build());

        try {
            // Customer sends to Driver -> 200
            mockMvc.perform(post("/api/tin-nhan")
                            .header("Authorization", "Bearer " + khachToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"maBD":%d,"maBG":%d,"maNguoiNhan":%d,"noiDung":"Bớt 10k được không tài xế?"}
                                    """.formatted(bd.getMaBD(), bg.getMaBG(), driverTk.getMaTK())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.noiDung").value("Bớt 10k được không tài xế?"));

            // Driver reads conversation -> 200
            mockMvc.perform(get("/api/tin-nhan?maBD=" + bd.getMaBD() + "&maBG=" + bg.getMaBG() + "&doiTacId=" + khach.getMaTK())
                            .header("Authorization", "Bearer " + driverToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].noiDung").value("Bớt 10k được không tài xế?"));

            // Third party (admin) trying to read or send in this quote chat -> 403
            mockMvc.perform(get("/api/tin-nhan?maBD=" + bd.getMaBD() + "&maBG=" + bg.getMaBG() + "&doiTacId=" + khach.getMaTK())
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isForbidden());
        } finally {
            tinNhanRepo.deleteByBaiDang_MaBD(bd.getMaBD());
            baoGiaRepo.deleteByBaiDang_MaBD(bd.getMaBD());
            baiDangRepo.deleteById(bd.getMaBD());
        }
    }
}
