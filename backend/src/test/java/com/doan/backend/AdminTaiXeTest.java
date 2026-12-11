package com.doan.backend;

import com.doan.backend.entity.TaiKhoan;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminTaiXeTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private TaiXeRepository taiXeRepo;
    @Autowired private PhienDangNhapRepository phienRepo;
    @Autowired private OtpRepository otpRepo;
    @Autowired private ThongBaoRepository thongBaoRepo;

    private final String email = "drivertest8@demo.com";
    private final String sdt = "0977445566";

    @AfterEach
    void cleanup() {
        taiKhoanRepo.findBySdtOrEmail(sdt, email).ifPresent(tk -> {
            thongBaoRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            taiXeRepo.findById(tk.getMaTK()).ifPresent(taiXeRepo::delete);
            otpRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            phienRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            taiKhoanRepo.delete(tk);
        });
    }

    private String login(String userEmail, String pass) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sdtHoacEmail\":\"" + userEmail + "\",\"matKhau\":\"" + pass + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(res.getResponse().getContentAsString());
        assertTrue(m.find());
        return m.group(1);
    }

    @Test
    void adminReviewDriverEnforcesAuthReasonAndCreatesLogs() throws Exception {
        cleanup();
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maNhom\":2,\"hoTen\":\"Driver Review\",\"sdt\":\"0977445566\",\"email\":\"drivertest8@demo.com\",\"matKhau\":\"Pass1234\"}"))
                .andExpect(status().isOk());

        String driverToken = login(email, "Pass1234");
        String khachToken = login("khach@demo.com", "Demo1234");
        String adminToken = login("admin@demo.com", "Demo1234");

        String futureDate = LocalDate.now().plusYears(3).toString();
        mockMvc.perform(post("/api/tai-xe/ho-so")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ngaySinh\":\"1997-02-02\",\"cccd\":\"079097008811\",\"soGPLX\":\"GPLX8811\",\"maHang\":\"B2\",\"ngayHetHanGPLX\":\"" + futureDate + "\"}"))
                .andExpect(status().isOk());

        TaiKhoan driverTk = taiKhoanRepo.findBySdtOrEmail(sdt, email).orElseThrow();

        // Non-admin calling admin API -> 403
        mockMvc.perform(get("/api/admin/tai-xe")
                        .header("Authorization", "Bearer " + khachToken))
                .andExpect(status().isForbidden());

        // Reject without reason -> 400
        mockMvc.perform(patch("/api/admin/tai-xe/" + driverTk.getMaTK() + "/duyet")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ketQua\":\"Từ chối\",\"lyDoTuChoi\":\"\"}"))
                .andExpect(status().isBadRequest());

        // Approve -> 200 + notification created
        mockMvc.perform(patch("/api/admin/tai-xe/" + driverTk.getMaTK() + "/duyet")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ketQua\":\"Đã duyệt\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThaiDuyet").value("Đã duyệt"));

        assertTrue(thongBaoRepo.countByTaiKhoan_MaTKAndDaDocFalse(driverTk.getMaTK()) >= 1);
    }
}
