package com.doan.backend;

import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminSystemAndE2ETest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private PhienDangNhapRepository phienRepo;
    @Autowired private OtpRepository otpRepo;
    @Autowired private NhatKyRepository nhatKyRepo;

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
    void adminAccountLockParamUpdateExcelPdfAndReconciliationShouldWork() throws Exception {
        String adminToken = login("admin@demo.com", "Demo1234");
        String tmpEmail = "locktest20@demo.com";
        String tmpSdt = "0977990011";

        taiKhoanRepo.findBySdtOrEmail(tmpSdt, tmpEmail).ifPresent(tk -> {
            otpRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            phienRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            taiKhoanRepo.delete(tk);
        });

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maNhom\":1,\"hoTen\":\"Lock Target\",\"sdt\":\"0977990011\",\"email\":\"locktest20@demo.com\",\"matKhau\":\"Pass1234\"}"))
                .andExpect(status().isOk());

        TaiKhoan target = taiKhoanRepo.findBySdtOrEmail(tmpSdt, tmpEmail).orElseThrow();
        String targetToken = login(tmpEmail, "Pass1234");

        try {
            // Lock account -> revokes session immediately (401)
            mockMvc.perform(patch("/api/admin/tai-khoan/" + target.getMaTK() + "/trang-thai")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"trangThai\":\"Bị khóa\",\"lyDoKhoa\":\"Vi phạm điều khoản\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.trangThai").value("Bị khóa"));

            mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + targetToken))
                    .andExpect(status().isUnauthorized());

            // Update TS01 -> 12 then restore to 10
            mockMvc.perform(put("/api/admin/tham-so")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"maTS\":\"TS01\",\"giaTri\":12}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.giaTri").value(12));

            mockMvc.perform(put("/api/admin/tham-so")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"maTS\":\"TS01\",\"giaTri\":10}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.giaTri").value(10));

            // Report JSON
            mockMvc.perform(get("/api/admin/bao-cao").header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.tongBaiDang").exists());

            // Export Excel -> 200 & non-empty bytes
            MvcResult xlsxRes = mockMvc.perform(get("/api/admin/bao-cao/export?type=excel")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andReturn();
            assertTrue(xlsxRes.getResponse().getContentAsByteArray().length > 100);

            // Export PDF -> 200 & non-empty bytes
            MvcResult pdfRes = mockMvc.perform(get("/api/admin/bao-cao/export?type=pdf")
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                    .andReturn();
            assertTrue(pdfRes.getResponse().getContentAsByteArray().length > 100);

            // Reconciliation -> 200
            mockMvc.perform(get("/api/admin/doi-soat").header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk());

            // Audit logs -> 200
            mockMvc.perform(get("/api/admin/nhat-ky").header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk());
        } finally {
            otpRepo.deleteByTaiKhoan_MaTK(target.getMaTK());
            phienRepo.deleteByTaiKhoan_MaTK(target.getMaTK());
            taiKhoanRepo.deleteById(target.getMaTK());
        }
    }
}
