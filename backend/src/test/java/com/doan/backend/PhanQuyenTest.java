package com.doan.backend;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PhanQuyenTest {

    @Autowired
    private MockMvc mockMvc;

    private String loginAndGetToken(String email) throws Exception {
        String body = String.format("{\"sdtHoacEmail\":\"%s\",\"matKhau\":\"Demo1234\"}", email);
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(res.getResponse().getContentAsString());
        assertTrue(m.find());
        return m.group(1);
    }

    @Test
    void customerAndAdminReceiveDistinctMenus() throws Exception {
        String khachToken = loginAndGetToken("khach@demo.com");
        String adminToken = loginAndGetToken("admin@demo.com");

        String khachMenu = mockMvc.perform(get("/api/menu/me")
                        .header("Authorization", "Bearer " + khachToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(khachMenu.contains("/customer/posts"));
        assertFalse(khachMenu.contains("/admin/moderation"));
        assertFalse(khachMenu.contains("/admin/operations"));

        String adminMenu = mockMvc.perform(get("/api/menu/me")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(adminMenu.contains("/admin/moderation"));
        assertTrue(adminMenu.contains("/admin/operations"));
        assertFalse(adminMenu.contains("/driver/feed"));
    }
}
