package com.doan.backend.controller;

import com.doan.backend.dto.DeXuatGiaRequest;
import com.doan.backend.dto.TinNhanRequest;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.service.TinNhanService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tin-nhan")
@RequiredArgsConstructor
public class TinNhanController {
    private final TinNhanService tinNhanService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getMessages(
            @RequestParam Integer maBD,
            @RequestParam(required = false) Integer maBG,
            @RequestParam Integer doiTacId,
            HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(tinNhanService.getMessages(user, maBD, maBG, doiTacId));
    }

    @GetMapping("/hoi-thoai")
    public ResponseEntity<List<Map<String, Object>>> getConversations(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(tinNhanService.getConversations(user));
    }

    @GetMapping("/chua-doc")
    public ResponseEntity<Map<String, Object>> unreadCount(HttpServletRequest request) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(Map.of("unreadCount", tinNhanService.getUnreadCount(user)));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> send(HttpServletRequest request,
                                                    @Valid @RequestBody TinNhanRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(tinNhanService.sendMessage(user, req));
    }

    @PostMapping("/de-xuat-gia")
    public ResponseEntity<Map<String, Object>> proposePrice(HttpServletRequest request,
                                                            @RequestBody DeXuatGiaRequest req) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        return ResponseEntity.ok(tinNhanService.proposePrice(user, req));
    }

    @PatchMapping("/de-xuat-gia/{maTN}")
    public ResponseEntity<Map<String, Object>> respondPriceOffer(@PathVariable Integer maTN,
                                                                 HttpServletRequest request,
                                                                 @RequestBody Map<String, Object> body) {
        TaiKhoan user = (TaiKhoan) request.getAttribute("currentUser");
        Object raw = body == null ? null : body.get("hanhDong");
        return ResponseEntity.ok(tinNhanService.respondPriceOffer(maTN, user, raw != null ? String.valueOf(raw) : null));
    }
}
