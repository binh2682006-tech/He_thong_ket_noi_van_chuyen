package com.doan.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private String token;
    private Integer maTK;
    private String hoTen;
    private String email;
    private String sdt;
    private String avatar;
    private String diaChi;
    private Integer maNhom;
    private String vaiTro;
}
