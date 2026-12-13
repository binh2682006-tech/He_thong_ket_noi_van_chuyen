package com.doan.backend;

import com.doan.backend.entity.LoaiXe;
import com.doan.backend.service.PricingHelper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PricingHelperTest {

    @Test
    void suggestedPriceAndRangeFollowFormula() {
        Map<String, Object> info = PricingHelper.tinhGia(
                "Xe máy", 10, new BigDecimal("20"), false, BigDecimal.ZERO);

        // 15.000 + 10*5.000 + (20-15)*500 = 67.500 -> làm tròn 68.000
        assertEquals(0, new BigDecimal("68000").compareTo((BigDecimal) info.get("giaDeXuat")));
        assertEquals(0, new BigDecimal("48000").compareTo((BigDecimal) info.get("giaMin")));
        assertEquals(0, new BigDecimal("136000").compareTo((BigDecimal) info.get("giaMax")));
        assertEquals(0, BigDecimal.valueOf(50).compareTo((BigDecimal) info.get("taiTrongToiDa")));
    }

    @Test
    void expressFeeIsIncludedInSuggestion() {
        Map<String, Object> info = PricingHelper.tinhGia(
                "Xe máy", 5, new BigDecimal("10"), true, new BigDecimal("20000"));

        // 15.000 + 5*5.000 + 0 + 20.000 = 60.000
        assertEquals(0, new BigDecimal("60000").compareTo((BigDecimal) info.get("giaDeXuat")));
    }

    @Test
    void missingCoordinatesUseDefaultDistance() {
        assertEquals(PricingHelper.DEFAULT_DISTANCE_KM,
                PricingHelper.khoangCachKm(null, null), 0.001);
    }

    @Test
    void weightOverVehicleCapacityIsRejected() {
        LoaiXe xeMay = new LoaiXe(null, "Xe máy", null);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> PricingHelper.kiemTraKhoiLuong(xeMay, new BigDecimal("60")));
        assertTrue(ex.getMessage().contains("vượt tải trọng"));
    }

    @Test
    void priceBelowMinOrAboveMaxIsRejected() {
        assertThrows(RuntimeException.class, () -> PricingHelper.kiemTraGia(
                null, null, null, new BigDecimal("20"), false, BigDecimal.ZERO, new BigDecimal("1000")));
        assertThrows(RuntimeException.class, () -> PricingHelper.kiemTraGia(
                null, null, null, new BigDecimal("20"), false, BigDecimal.ZERO, new BigDecimal("900000")));
        assertDoesNotThrow(() -> PricingHelper.kiemTraGia(
                null, null, null, new BigDecimal("20"), false, BigDecimal.ZERO, new BigDecimal("300000")));
    }
}
