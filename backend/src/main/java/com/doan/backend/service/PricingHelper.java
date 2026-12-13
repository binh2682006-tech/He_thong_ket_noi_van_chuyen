package com.doan.backend.service;

import com.doan.backend.entity.LoaiXe;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Quy tắc giá dùng chung: giá đề xuất và khung giá hợp lệ theo
 * quãng đường + khối lượng + loại xe. Không phụ thuộc Spring để dễ test.
 */
public final class PricingHelper {

    /** Khoảng cách mặc định (km) khi bài đăng chưa có tọa độ. */
    public static final double DEFAULT_DISTANCE_KM = 12.0;

    private static final BigDecimal GIA_TRI_NGHIN = new BigDecimal("1000");
    private static final BigDecimal TY_LE_MIN = new BigDecimal("0.7");
    private static final BigDecimal TY_LE_MAX = new BigDecimal("2.0");

    public record CauHinh(
            BigDecimal taiTrongToiDa,
            BigDecimal giaMoCua,
            BigDecimal donGiaKm,
            BigDecimal nguongKg,
            BigDecimal phuPhiKg) {
    }

    private static final Map<String, CauHinh> CAU_HINH = Map.of(
            "Xe máy", new CauHinh(bd("50"), bd("15000"), bd("5000"), bd("15"), bd("500")),
            "Xe bán tải", new CauHinh(bd("500"), bd("60000"), bd("12000"), bd("100"), bd("300")),
            "Xe tải nhỏ", new CauHinh(bd("1000"), bd("100000"), bd("15000"), bd("200"), bd("250")),
            "Xe tải thùng", new CauHinh(bd("3500"), bd("180000"), bd("22000"), bd("500"), bd("200")),
            "Xe tải lớn", new CauHinh(bd("10000"), bd("300000"), bd("30000"), bd("1000"), bd("150"))
    );

    private static final CauHinh MAC_DINH = CAU_HINH.get("Xe tải nhỏ");

    private PricingHelper() {
    }

    private static BigDecimal bd(String v) {
        return new BigDecimal(v);
    }

    public static CauHinh cauHinh(LoaiXe loaiXe) {
        return cauHinh(loaiXe != null ? loaiXe.getTenLoaiXe() : null);
    }

    public static CauHinh cauHinh(String tenLoaiXe) {
        if (tenLoaiXe == null) return MAC_DINH;
        return CAU_HINH.getOrDefault(tenLoaiXe.trim(), MAC_DINH);
    }

    /** Khoảng cách đường bộ ước tính (km): Haversine x 1.25, hoặc mặc định nếu thiếu tọa độ. */
    public static double khoangCachKm(String toaDoLay, String toaDoGiao) {
        double[] a = parse(toaDoLay);
        double[] b = parse(toaDoGiao);
        if (a == null || b == null) return DEFAULT_DISTANCE_KM;
        double R = 6371;
        double dLat = Math.toRadians(b[0] - a[0]);
        double dLng = Math.toRadians(b[1] - a[1]);
        double h = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(a[0])) * Math.cos(Math.toRadians(b[0]))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double km = 2 * R * Math.asin(Math.sqrt(h));
        return Math.round(km * 1.25 * 10) / 10.0;
    }

    /** Tính giá đề xuất và khung hợp lệ [min, max]. */
    public static Map<String, Object> tinhGia(String tenLoaiXe, double distanceKm,
                                              BigDecimal khoiLuongKg, boolean giaoNhanh,
                                              BigDecimal phiGiaoNhanh) {
        CauHinh cfg = cauHinh(tenLoaiXe);
        double km = Math.max(0, distanceKm);
        double kg = khoiLuongKg != null ? khoiLuongKg.doubleValue() : 0;
        double phuPhiKg = Math.max(0, kg - cfg.nguongKg().doubleValue()) * cfg.phuPhiKg().doubleValue();
        double phiNhanh = giaoNhanh && phiGiaoNhanh != null ? phiGiaoNhanh.doubleValue() : 0;
        double deXuat = cfg.giaMoCua().doubleValue() + km * cfg.donGiaKm().doubleValue() + phuPhiKg + phiNhanh;

        BigDecimal giaDeXuat = lamTronNghin(deXuat);
        BigDecimal giaMin = lamTronNghin(Math.max(cfg.giaMoCua().doubleValue(),
                giaDeXuat.doubleValue() * TY_LE_MIN.doubleValue()));
        BigDecimal giaMax = lamTronNghin(giaDeXuat.doubleValue() * TY_LE_MAX.doubleValue());

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("giaDeXuat", giaDeXuat);
        m.put("giaMin", giaMin);
        m.put("giaMax", giaMax);
        m.put("taiTrongToiDa", cfg.taiTrongToiDa());
        m.put("distanceKm", Math.round(km * 10) / 10.0);
        return m;
    }

    public static Map<String, Object> tinhGia(LoaiXe loaiXe, String toaDoLay, String toaDoGiao,
                                              BigDecimal khoiLuongKg, Boolean giaoNhanh,
                                              BigDecimal phiGiaoNhanh) {
        return tinhGia(loaiXe != null ? loaiXe.getTenLoaiXe() : null,
                khoangCachKm(toaDoLay, toaDoGiao), khoiLuongKg,
                Boolean.TRUE.equals(giaoNhanh), phiGiaoNhanh);
    }

    /** Chặn khối lượng vượt tải trọng tối đa của loại xe. */
    public static void kiemTraKhoiLuong(LoaiXe loaiXe, BigDecimal khoiLuongKg) {
        if (khoiLuongKg == null) return;
        CauHinh cfg = cauHinh(loaiXe);
        if (khoiLuongKg.compareTo(cfg.taiTrongToiDa()) > 0) {
            String ten = loaiXe != null ? loaiXe.getTenLoaiXe() : "loại xe đã chọn";
            throw new RuntimeException("Khối lượng " + khoiLuongKg.stripTrailingZeros().toPlainString()
                    + " kg vượt tải trọng tối đa của " + ten + " ("
                    + cfg.taiTrongToiDa().stripTrailingZeros().toPlainString() + " kg)!");
        }
    }

    /** Chặn giá ngoài khung [min, max]. */
    public static void kiemTraGia(LoaiXe loaiXe, String toaDoLay, String toaDoGiao,
                                  BigDecimal khoiLuongKg, Boolean giaoNhanh,
                                  BigDecimal phiGiaoNhanh, BigDecimal gia) {
        if (gia == null) return;
        Map<String, Object> info = tinhGia(loaiXe, toaDoLay, toaDoGiao, khoiLuongKg, giaoNhanh, phiGiaoNhanh);
        BigDecimal min = (BigDecimal) info.get("giaMin");
        BigDecimal max = (BigDecimal) info.get("giaMax");
        if (gia.compareTo(min) < 0 || gia.compareTo(max) > 0) {
            throw new RuntimeException("Giá " + dinhDang(gia) + " nằm ngoài khung hợp lệ "
                    + dinhDang(min) + " – " + dinhDang(max) + " (giá đề xuất "
                    + dinhDang((BigDecimal) info.get("giaDeXuat")) + ")!");
        }
    }

    private static BigDecimal lamTronNghin(double value) {
        return BigDecimal.valueOf(value)
                .divide(GIA_TRI_NGHIN, 0, RoundingMode.HALF_UP)
                .multiply(GIA_TRI_NGHIN);
    }

    private static String dinhDang(BigDecimal value) {
        return String.format("%,dđ", value.longValue());
    }

    private static double[] parse(String coord) {
        if (coord == null || !coord.contains(",")) return null;
        String[] parts = coord.split(",");
        if (parts.length < 2) return null;
        try {
            double lat = Double.parseDouble(parts[0].trim());
            double lng = Double.parseDouble(parts[1].trim());
            return new double[]{lat, lng};
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
