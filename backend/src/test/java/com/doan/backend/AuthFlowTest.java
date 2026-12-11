package com.doan.backend;

import com.doan.backend.repository.PhienDangNhapRepository;
import com.doan.backend.repository.TaiKhoanRepository;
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
class AuthFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PhienDangNhapRepository phienRepo;

    @Autowired
    private TaiKhoanRepository taiKhoanRepo;

    @Test
    void registerPasswordWithoutNumberShouldReturn400() throws Exception {
        String body = """
                {
                  "maNhom": 1,
                  "hoTen": "Test User",
                  "sdt": "0988776655",
                  "email": "weakpass@test.com",
                  "matKhau": "abcdefgh"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.matKhau").exists());
    }

    @Test
    void registerAdminRoleShouldReturn400() throws Exception {
        String body = """
                {
                  "maNhom": 3,
                  "hoTen": "Fake Admin",
                  "sdt": "0988776644",
                  "email": "fakeadmin@test.com",
                  "matKhau": "Admin1234"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void registerDuplicatePhoneShouldReturn400() throws Exception {
        taiKhoanRepo.findBySdtOrEmail("0900000001", "dup_phone_unique@test.com").ifPresent(taiKhoanRepo::delete);
        String body = """
                {
                  "maNhom": 1,
                  "hoTen": "Dup Phone",
                  "sdt": "0901111111",
                  "email": "dup_phone_unique@test.com",
                  "matKhau": "Demo1234"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginMeAndLogoutFlowShouldWork() throws Exception {
        // Without token -> 401
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());

        // Login with seeded demo customer
        String loginBody = """
                {
                  "sdtHoacEmail": "khach@demo.com",
                  "matKhau": "Demo1234"
                }
                """;

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value("khach@demo.com"))
                .andExpect(jsonPath("$.matKhauHash").doesNotExist())
                .andReturn();

        String json = loginResult.getResponse().getContentAsString();
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        assertTrue(m.find(), "Response should contain token");
        String token = m.group(1);

        assertTrue(phienRepo.findByToken(token).isPresent());

        // Call /me with valid token -> 200
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("khach@demo.com"));

        // Logout -> 200 and remove session
        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        assertTrue(phienRepo.findByToken(token).isEmpty());

        // Call /me again with old token -> 401
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }
}
