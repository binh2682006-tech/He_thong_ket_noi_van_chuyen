package com.doan.backend.config;

import com.doan.backend.entity.PhienDangNhap;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.repository.PhienDangNhapRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AuthFilter extends OncePerRequestFilter {

    private final PhienDangNhapRepository phienRepo;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String path = request.getRequestURI();
        if (isPublicPath(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            writeUnauthorized(response, "Vui lòng đăng nhập để tiếp tục");
            return;
        }

        String token = authHeader.substring(7).trim();
        Optional<PhienDangNhap> optPhien = phienRepo.findByToken(token);
        if (optPhien.isEmpty()) {
            writeUnauthorized(response, "Phiên đăng nhập không hợp lệ hoặc đã đăng xuất");
            return;
        }

        PhienDangNhap phien = optPhien.get();
        if (phien.getHetHanLuc().isBefore(LocalDateTime.now())) {
            phienRepo.delete(phien);
            writeUnauthorized(response, "Phiên đăng nhập đã hết hạn");
            return;
        }

        TaiKhoan tk = phien.getTaiKhoan();
        if (!"Hoạt động".equals(tk.getTrangThai())) {
            writeUnauthorized(response, "Tài khoản đã bị khóa");
            return;
        }

        request.setAttribute("currentUser", tk);
        request.setAttribute("currentToken", token);
        filterChain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        return path.equals("/api/auth/login")
                || path.equals("/api/auth/register")
                || path.startsWith("/api/auth/otp/")
                || path.equals("/api/auth/forgot-password")
                || path.startsWith("/api/danh-muc/")
                || path.startsWith("/uploads/")
                || path.equals("/error");
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        String escaped = message.replace("\"", "\\\"");
        String body = String.format(
                "{\"status\":401,\"message\":\"%s\",\"errors\":null,\"timestamp\":\"%s\"}",
                escaped, LocalDateTime.now()
        );
        response.getWriter().write(body);
    }
}
