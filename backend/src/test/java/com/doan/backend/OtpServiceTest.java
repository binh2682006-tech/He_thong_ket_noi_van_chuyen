package com.doan.backend;

import com.doan.backend.entity.Otp;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.repository.OtpRepository;
import com.doan.backend.repository.PhienDangNhapRepository;
import com.doan.backend.repository.TaiKhoanRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OtpServiceTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TaiKhoanRepository taiKhoanRepo;
    @Autowired
    private OtpRepository otpRepo;
    @Autowired
    private PhienDangNhapRepository phienRepo;

    private final String testEmail = "otptest@demo.com";
    private final String testSdt = "0977112233";

    @AfterEach
    void cleanup() {
        taiKhoanRepo.findBySdtOrEmail(testSdt, testEmail).ifPresent(tk -> {
            otpRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            phienRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            taiKhoanRepo.delete(tk);
        });
    }

    @Test
    void registerOtpWrong3TimesExpiredAndForgotPasswordFlow() throws Exception {
        cleanup();

        // 1. Register user (auto creates DANG_KY OTP = 123456)
        String regBody = """
                {
                  "maNhom": 1,
                  "hoTen": "OTP Tester",
                  "sdt": "0977112233",
                  "email": "otptest@demo.com",
                  "matKhau": "Pass1234"
                }
                """;
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(regBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(testEmail));

        // 2. Enter wrong OTP 3 times -> 3rd time deletes/locks OTP
        String wrongOtp = """
                {
                  "sdtHoacEmail": "otptest@demo.com",
                  "maXacThuc": "999999",
                  "mucDich": "DANG_KY"
                }
                """;
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/auth/otp/verify")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(wrongOtp))
                    .andExpect(status().isBadRequest());
        }

        // Now even correct OTP fails because it was invalidated after 3 failures
        String rightOtp = """
                {
                  "sdtHoacEmail": "otptest@demo.com",
                  "maXacThuc": "123456",
                  "mucDich": "DANG_KY"
                }
                """;
        mockMvc.perform(post("/api/auth/otp/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rightOtp))
                .andExpect(status().isBadRequest());

        // 3. Resend OTP, force expire it, verify -> 400
        String sendOtpBody = """
                {
                  "sdtHoacEmail": "otptest@demo.com",
                  "mucDich": "DANG_KY"
                }
                """;
        mockMvc.perform(post("/api/auth/otp/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sendOtpBody))
                .andExpect(status().isOk());

        TaiKhoan tk = taiKhoanRepo.findBySdtOrEmail(testSdt, testEmail).orElseThrow();
        Otp otp = otpRepo.findTopByTaiKhoan_MaTKAndMucDichOrderByMaOTPDesc(tk.getMaTK(), "DANG_KY").orElseThrow();
        otp.setHetHanLuc(LocalDateTime.now().minusMinutes(1));
        otpRepo.save(otp);

        mockMvc.perform(post("/api/auth/otp/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rightOtp))
                .andExpect(status().isBadRequest());

        // 4. Forgot password flow
        String sendForgotOtp = """
                {
                  "sdtHoacEmail": "otptest@demo.com",
                  "mucDich": "QUEN_MAT_KHAU"
                }
                """;
        mockMvc.perform(post("/api/auth/otp/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sendForgotOtp))
                .andExpect(status().isOk());

        String resetBody = """
                {
                  "sdtHoacEmail": "otptest@demo.com",
                  "maXacThuc": "123456",
                  "matKhauMoi": "NewPass5678"
                }
                """;
        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(resetBody))
                .andExpect(status().isOk());

        // Login with new password succeeds
        String loginNew = """
                {
                  "sdtHoacEmail": "otptest@demo.com",
                  "matKhau": "NewPass5678"
                }
                """;
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginNew))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }
}
