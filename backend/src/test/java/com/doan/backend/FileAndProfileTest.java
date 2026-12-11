package com.doan.backend;

import com.doan.backend.repository.OtpRepository;
import com.doan.backend.repository.PhienDangNhapRepository;
import com.doan.backend.repository.TaiKhoanRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FileAndProfileTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TaiKhoanRepository taiKhoanRepo;
    @Autowired
    private PhienDangNhapRepository phienRepo;
    @Autowired
    private OtpRepository otpRepo;

    private final String email = "profiletest@demo.com";
    private final String sdt = "0977223344";

    @AfterEach
    void cleanup() {
        taiKhoanRepo.findBySdtOrEmail(sdt, email).ifPresent(tk -> {
            otpRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            phienRepo.deleteByTaiKhoan_MaTK(tk.getMaTK());
            taiKhoanRepo.delete(tk);
        });
    }

    @Test
    void uploadValidationAndProfileUpdateFlow() throws Exception {
        cleanup();
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maNhom":1,"hoTen":"Profile User","sdt":"0977223344","email":"profiletest@demo.com","matKhau":"OldPass123"}
                                """))
                .andExpect(status().isOk());

        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sdtHoacEmail\":\"profiletest@demo.com\",\"matKhau\":\"OldPass123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(loginRes.getResponse().getContentAsString());
        assertTrue(m.find());
        String token = m.group(1);

        // Upload valid PNG
        MockMultipartFile validPng = new MockMultipartFile("file", "avatar.png", "image/png", new byte[]{1, 2, 3, 4});
        MvcResult uploadRes = mockMvc.perform(multipart("/api/files/upload")
                        .file(validPng)
                        .param("folder", "avatars")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").isNotEmpty())
                .andReturn();

        Matcher urlMatcher = Pattern.compile("\"url\"\\s*:\\s*\"([^\"]+)\"").matcher(uploadRes.getResponse().getContentAsString());
        assertTrue(urlMatcher.find());
        String url = urlMatcher.group(1);
        Path savedPath = Paths.get(url.substring(1)).toAbsolutePath().normalize();
        assertTrue(Files.exists(savedPath));
        Files.deleteIfExists(savedPath);

        // Upload invalid .exe -> 400
        MockMultipartFile badExe = new MockMultipartFile("file", "virus.exe", "application/octet-stream", new byte[]{1, 2});
        mockMvc.perform(multipart("/api/files/upload")
                        .file(badExe)
                        .param("folder", "avatars")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());

        // Update profile
        mockMvc.perform(put("/api/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"hoTen\":\"Profile Updated\",\"diaChi\":\"Quận 3\",\"avatar\":\"" + url + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hoTen").value("Profile Updated"));

        // Change password wrong old pass -> 400
        mockMvc.perform(put("/api/profile/password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matKhauCu\":\"Wrong1234\",\"matKhauMoi\":\"NewPass456\"}"))
                .andExpect(status().isBadRequest());

        // Change password right old pass -> 200
        mockMvc.perform(put("/api/profile/password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matKhauCu\":\"OldPass123\",\"matKhauMoi\":\"NewPass456\"}"))
                .andExpect(status().isOk());

        // Login with new password -> 200
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sdtHoacEmail\":\"profiletest@demo.com\",\"matKhau\":\"NewPass456\"}"))
                .andExpect(status().isOk());
    }
}
