package com.doan.backend;

import com.doan.backend.config.DataSeeder;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.repository.BaiDangRepository;
import com.doan.backend.repository.BaoGiaRepository;
import com.doan.backend.repository.ChuyenRepository;
import com.doan.backend.repository.TaiKhoanRepository;
import com.doan.backend.repository.ThongBaoRepository;
import com.doan.backend.repository.ViRepository;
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
class Phase8RegressionTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private TaiKhoanRepository taiKhoanRepo;
    @Autowired private DataSeeder dataSeeder;
    @Autowired private BaiDangRepository baiDangRepo;
    @Autowired private BaoGiaRepository baoGiaRepo;
    @Autowired private ChuyenRepository chuyenRepo;
    @Autowired private ViRepository viRepo;
    @Autowired private ThongBaoRepository thongBaoRepo;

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
    void adminCannotLockAdminAccountOrSelf() throws Exception {
        String adminToken = login("admin@demo.com", "Demo1234");
        TaiKhoan admin = taiKhoanRepo.findBySdtOrEmail("admin@demo.com", "admin@demo.com").orElseThrow();

        mockMvc.perform(patch("/api/admin/tai-khoan/" + admin.getMaTK() + "/trang-thai")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThai\":\"Bị khóa\",\"lyDoKhoa\":\"Thử tự khóa\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Admin")));

        // Tài khoản Admin vẫn hoạt động sau khi bị từ chối khóa.
        TaiKhoan after = taiKhoanRepo.findById(admin.getMaTK()).orElseThrow();
        assertEquals("Hoạt động", after.getTrangThai());
    }

    @Test
    void thamSoOutOfRangeIsRejected() throws Exception {
        String adminToken = login("admin@demo.com", "Demo1234");

        mockMvc.perform(put("/api/admin/tham-so")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maTS\":\"TS01\",\"giaTri\":-5}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/admin/tham-so")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maTS\":\"TS01\",\"giaTri\":150}"))
                .andExpect(status().isBadRequest());

        // Giá trị hợp lệ vẫn lưu được.
        mockMvc.perform(put("/api/admin/tham-so")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maTS\":\"TS01\",\"giaTri\":10}"))
                .andExpect(status().isOk());
    }

    @Test
    void tripStepValidationRejectsOutOfRange() throws Exception {
        String taixeToken = login("taixe@demo.com", "Demo1234");
        mockMvc.perform(patch("/api/chuyen/1/buoc-tiep-theo")
                        .header("Authorization", "Bearer " + taixeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"thuTuMucTieu\":9}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reportRejectsInvertedDateRange() throws Exception {
        String adminToken = login("admin@demo.com", "Demo1234");
        mockMvc.perform(get("/api/admin/bao-cao")
                        .param("tuNgay", "2026-12-31")
                        .param("denNgay", "2026-01-01")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void dataSeederRunsTwiceWithoutDuplicates() {
        dataSeeder.run();
        long baiDang = baiDangRepo.count();
        long baoGia = baoGiaRepo.count();
        long chuyen = chuyenRepo.count();
        long vi = viRepo.count();
        long thongBao = thongBaoRepo.count();

        dataSeeder.run();
        dataSeeder.run();

        assertEquals(baiDang, baiDangRepo.count());
        assertEquals(baoGia, baoGiaRepo.count());
        assertEquals(chuyen, chuyenRepo.count());
        assertEquals(vi, viRepo.count());
        assertEquals(thongBao, thongBaoRepo.count());
    }
}
