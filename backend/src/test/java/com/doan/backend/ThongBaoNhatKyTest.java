package com.doan.backend;

import com.doan.backend.entity.NhatKy;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.entity.ThongBao;
import com.doan.backend.repository.NhatKyRepository;
import com.doan.backend.repository.TaiKhoanRepository;
import com.doan.backend.repository.ThongBaoRepository;
import com.doan.backend.service.NhatKyService;
import com.doan.backend.service.ThongBaoService;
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
class ThongBaoNhatKyTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TaiKhoanRepository taiKhoanRepo;
    @Autowired
    private ThongBaoService thongBaoService;
    @Autowired
    private NhatKyService nhatKyService;
    @Autowired
    private ThongBaoRepository thongBaoRepo;
    @Autowired
    private NhatKyRepository nhatKyRepo;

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
    void notificationLifecycleAndAuditLogShouldWork() throws Exception {
        TaiKhoan khach = taiKhoanRepo.findBySdtOrEmail("khach@demo.com", "khach@demo.com").orElseThrow();
        String khachToken = login("khach@demo.com");
        String taixeToken = login("taixe@demo.com");

        thongBaoService.danhDauTatCaDaDoc(khach.getMaTK());
        ThongBao tb = thongBaoService.guiThongBao(khach.getMaTK(), "TEST_EVENT", "Thông báo kiểm thử");

        // Unread count = 1
        mockMvc.perform(get("/api/thong-bao/unread-count")
                        .header("Authorization", "Bearer " + khachToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(1));

        // Another user cannot mark khach's notification as read -> 403
        mockMvc.perform(patch("/api/thong-bao/" + tb.getMaTB() + "/read")
                        .header("Authorization", "Bearer " + taixeToken))
                .andExpect(status().isForbidden());

        // Owner marks as read -> 200 and unreadCount = 0
        mockMvc.perform(patch("/api/thong-bao/" + tb.getMaTB() + "/read")
                        .header("Authorization", "Bearer " + khachToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/thong-bao/unread-count")
                        .header("Authorization", "Bearer " + khachToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(0));

        // Audit log saved
        NhatKy nk = nhatKyService.ghiNhatKy(khach.getMaTK(), "TEST_ACTION", "TAIKHOAN", String.valueOf(khach.getMaTK()), "Chi tiết test");
        assertNotNull(nk.getMaNK());

        // Cleanup test records
        thongBaoRepo.deleteById(tb.getMaTB());
        nhatKyRepo.deleteById(nk.getMaNK());
    }
}
