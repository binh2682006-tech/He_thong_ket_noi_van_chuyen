package com.doan.backend;

import com.doan.backend.entity.LoaiXe;
import com.doan.backend.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaiXeServiceTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private TaiXeRepository taiXeRepo;
    @Autowired private XeRepository xeRepo;
    @Autowired private GiayToRepository giayToRepo;
    @Autowired private PhienDangNhapRepository phienRepo;
    @Autowired private OtpRepository otpRepo;
    @Autowired private LoaiXeRepository loaiXeRepo;

    private final String email = "drivertest7@demo.com";
    private final String sdt = "0977334455";

    @AfterEach
    void cleanup() {
        taiKhoanRepo.findBySdtOrEmail(sdt, email).ifPresent(tk -> {
            giayToRepo.deleteByTaiXe_MaTX(tk.getMaTK());
            xeRepo.deleteByTaiXe_MaTX(tk.getMaTK());
            taiXeRepo.findById(tk.getMaTK()).ifPresent(taiXeRepo::delete);
            otpRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            phienRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            taiKhoanRepo.delete(tk);
        });
    }

    @Test
    void qd2ValidationRulesShouldBeEnforced() throws Exception {
        cleanup();
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maNhom\":2,\"hoTen\":\"Driver Test\",\"sdt\":\"0977334455\",\"email\":\"drivertest7@demo.com\",\"matKhau\":\"Pass1234\"}"))
                .andExpect(status().isOk());

        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sdtHoacEmail\":\"drivertest7@demo.com\",\"matKhau\":\"Pass1234\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(loginRes.getResponse().getContentAsString());
        assertTrue(m.find());
        String token = m.group(1);

        String futureDate = LocalDate.now().plusYears(2).toString();

        // Under 18 years old -> 400
        String underageDob = LocalDate.now().minusYears(16).toString();
        mockMvc.perform(post("/api/tai-xe/ho-so")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ngaySinh\":\"" + underageDob + "\",\"cccd\":\"079099007711\",\"soGPLX\":\"GPLX7711\",\"maHang\":\"A1\",\"ngayHetHanGPLX\":\"" + futureDate + "\"}"))
                .andExpect(status().isBadRequest());

        // Duplicate CCCD (same as demo driver) -> 400
        mockMvc.perform(post("/api/tai-xe/ho-so")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ngaySinh\":\"1998-01-01\",\"cccd\":\"079095001234\",\"soGPLX\":\"GPLX7712\",\"maHang\":\"A1\",\"ngayHetHanGPLX\":\"" + futureDate + "\"}"))
                .andExpect(status().isBadRequest());

        // Valid A1 profile -> 200
        mockMvc.perform(post("/api/tai-xe/ho-so")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ngaySinh\":\"1998-01-01\",\"cccd\":\"079098007711\",\"soGPLX\":\"GPLX7711\",\"maHang\":\"A1\",\"ngayHetHanGPLX\":\"" + futureDate + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThaiDuyet").value("Chờ duyệt"));

        LoaiXe xeMay = loaiXeRepo.findByTenLoaiXe("Xe máy").orElseThrow();
        LoaiXe xeTaiNho = loaiXeRepo.findByTenLoaiXe("Xe tải nhỏ").orElseThrow();

        // A1 adding truck -> 400
        mockMvc.perform(post("/api/tai-xe/xe")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bienSo\":\"51C-77111\",\"maLoaiXe\":" + xeTaiNho.getMaLoaiXe() + ",\"taiTrongKg\":1200,\"hanDangKiem\":\"" + futureDate + "\",\"hanBaoHiem\":\"" + futureDate + "\"}"))
                .andExpect(status().isBadRequest());

        // A1 adding motorbike with null hanDangKiem -> 200
        mockMvc.perform(post("/api/tai-xe/xe")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bienSo\":\"59T1-77111\",\"maLoaiXe\":" + xeMay.getMaLoaiXe() + ",\"taiTrongKg\":35,\"hanDangKiem\":null,\"hanBaoHiem\":\"" + futureDate + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bienSo").value("59T1-77111"));

        // Upgrade license to B2 and try truck without hanDangKiem -> 400
        mockMvc.perform(post("/api/tai-xe/ho-so")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ngaySinh\":\"1998-01-01\",\"cccd\":\"079098007711\",\"soGPLX\":\"GPLX7711\",\"maHang\":\"B2\",\"ngayHetHanGPLX\":\"" + futureDate + "\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/tai-xe/xe")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bienSo\":\"51C-77112\",\"maLoaiXe\":" + xeTaiNho.getMaLoaiXe() + ",\"taiTrongKg\":1200,\"hanDangKiem\":null,\"hanBaoHiem\":\"" + futureDate + "\"}"))
                .andExpect(status().isBadRequest());
    }
}
