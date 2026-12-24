package com.doan.backend.service;

import com.doan.backend.dto.DuyetRequest;
import com.doan.backend.entity.GiayTo;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.entity.TaiXe;
import com.doan.backend.repository.GiayToRepository;
import com.doan.backend.repository.TaiKhoanRepository;
import com.doan.backend.repository.TaiXeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminTaiXeService {
    private final TaiXeRepository taiXeRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final GiayToRepository giayToRepo;
    private final TaiXeService taiXeService;
    private final NhatKyService nhatKyService;
    private final ThongBaoService thongBaoService;

    private List<String> getPendingDocLabels(List<Map<String, Object>> docs) {
        List<String> pending = new ArrayList<>();
        for (Map<String, Object> d : docs) {
            if ("Chờ duyệt".equals(d.get("trangThai"))) {
                String loai = String.valueOf(d.get("loaiGT"));
                Object bs = d.get("bienSo");
                pending.add(bs != null ? loai + " (" + bs + ")" : loai);
            }
        }
        return pending;
    }

    private List<String> getMissingDocLabels(List<Map<String, Object>> xeList, List<Map<String, Object>> docs) {
        List<String> missing = new ArrayList<>();
        boolean hasCccdTruoc = docs.stream().anyMatch(d -> d.get("bienSo") == null
                && String.valueOf(d.get("loaiGT")).toLowerCase(Locale.ROOT).contains("cccd mặt trước"));
        boolean hasCccdSau = docs.stream().anyMatch(d -> d.get("bienSo") == null
                && String.valueOf(d.get("loaiGT")).toLowerCase(Locale.ROOT).contains("cccd mặt sau"));
        boolean hasGplx = docs.stream().anyMatch(d -> d.get("bienSo") == null
                && String.valueOf(d.get("loaiGT")).toLowerCase(Locale.ROOT).contains("gplx"));
        if (!hasCccdTruoc) missing.add("CCCD mặt trước");
        if (!hasCccdSau) missing.add("CCCD mặt sau");
        if (!hasGplx) missing.add("GPLX");

        for (Map<String, Object> xe : xeList) {
            String bs = String.valueOf(xe.get("bienSo"));
            boolean isMotorbike = "Xe máy".equalsIgnoreCase(String.valueOf(xe.get("tenLoaiXe")));
            boolean hasCaVet = docs.stream().anyMatch(d -> bs.equals(d.get("bienSo"))
                    && String.valueOf(d.get("loaiGT")).toLowerCase(Locale.ROOT).contains("cà-vẹt"));
            boolean hasBaoHiem = docs.stream().anyMatch(d -> bs.equals(d.get("bienSo"))
                    && String.valueOf(d.get("loaiGT")).toLowerCase(Locale.ROOT).contains("bảo hiểm"));
            boolean hasDangKiem = docs.stream().anyMatch(d -> bs.equals(d.get("bienSo"))
                    && String.valueOf(d.get("loaiGT")).toLowerCase(Locale.ROOT).contains("đăng kiểm"));
            if (!hasCaVet) missing.add("Cà-vẹt (" + bs + ")");
            if (!hasBaoHiem) missing.add("Bảo hiểm (" + bs + ")");
            if (!isMotorbike && !hasDangKiem) missing.add("Đăng kiểm (" + bs + ")");
        }
        return missing;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getDanhSachTaiXe(String trangThai) {
        List<TaiXe> list;
        if (trangThai == null || trangThai.isBlank() || "Chờ duyệt".equals(trangThai)) {
            list = taiXeRepo.findAll();
        } else {
            list = taiXeRepo.findByTrangThaiDuyetOrderByMaTXDesc(trangThai);
        }
        List<Map<String, Object>> res = new ArrayList<>();
        for (TaiXe tx : list) {
            List<Map<String, Object>> xeList = taiXeService.getDanhSachXe(tx.getMaTX());
            List<Map<String, Object>> docs = taiXeService.getDanhSachGiayTo(tx.getMaTX());
            List<String> pendingDocs = getPendingDocLabels(docs);
            // Khi lọc "Chờ duyệt": hiển thị cả tài xế đang Chờ duyệt LẪN tài xế đã duyệt nhưng có giấy tờ mới chờ duyệt
            if ("Chờ duyệt".equals(trangThai)
                    && !"Chờ duyệt".equals(tx.getTrangThaiDuyet())
                    && pendingDocs.isEmpty()) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>(taiXeService.toTaiXeDto(tx));
            row.put("soXe", xeList.size());
            row.put("soGiayTo", docs.size());
            row.put("giayToChoDuyet", pendingDocs);
            row.put("soGiayToChoDuyet", pendingDocs.size());
            res.add(row);
        }
        res.sort((a, b) -> {
            int pendB = Integer.compare((int) b.get("soGiayToChoDuyet"), (int) a.get("soGiayToChoDuyet"));
            if (pendB != 0) return pendB;
            return Integer.compare((int) b.get("maTX"), (int) a.get("maTX"));
        });
        return res;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getChiTietHoSo(Integer maTX) {
        TaiXe tx = taiXeRepo.findById(maTX)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy hồ sơ tài xế #" + maTX));
        Map<String, Object> detail = new LinkedHashMap<>(taiXeService.toTaiXeDto(tx));
        List<Map<String, Object>> xeList = taiXeService.getDanhSachXe(maTX);
        List<Map<String, Object>> docs = taiXeService.getDanhSachGiayTo(maTX);
        List<String> pendingDocs = getPendingDocLabels(docs);
        List<String> missingDocs = getMissingDocLabels(xeList, docs);
        detail.put("danhSachXe", xeList);
        detail.put("danhSachGiayTo", docs);
        detail.put("giayToChoDuyet", pendingDocs);
        detail.put("soGiayToChoDuyet", pendingDocs.size());
        detail.put("giayToThieu", missingDocs);
        return detail;
    }

    @Transactional
    public Map<String, Object> duyetHoSo(Integer maTX, TaiKhoan admin, DuyetRequest req) {
        TaiXe tx = taiXeRepo.findById(maTX)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy hồ sơ tài xế #" + maTX));

        String ketQua = req.getKetQua().trim();
        if (!"Đã duyệt".equals(ketQua) && !"Từ chối".equals(ketQua)) {
            throw new RuntimeException("Kết quả duyệt phải là 'Đã duyệt' hoặc 'Từ chối'!");
        }
        if ("Từ chối".equals(ketQua) && (req.getLyDoTuChoi() == null || req.getLyDoTuChoi().isBlank())) {
            throw new RuntimeException("Vui lòng nhập lý do từ chối hồ sơ tài xế!");
        }

        TaiKhoan managedAdmin = taiKhoanRepo.findById(admin.getMaTK()).orElseThrow();
        tx.setTrangThaiDuyet(ketQua);
        tx.setNguoiDuyet(managedAdmin);
        tx.setNgayDuyet(LocalDateTime.now());
        tx.setLyDoTuChoi("Từ chối".equals(ketQua) ? req.getLyDoTuChoi().trim() : null);

        TaiXe saved = taiXeRepo.save(tx);

        // Cập nhật trạng thái tất cả giấy tờ đang Chờ duyệt của tài xế sang kết quả duyệt mới
        List<String> reviewedLabels = new ArrayList<>();
        for (GiayTo gt : giayToRepo.findByTaiXe_MaTX(maTX)) {
            if (gt.getTrangThai() == null || gt.getTrangThai().isBlank() || "Chờ duyệt".equals(gt.getTrangThai())) {
                gt.setTrangThai(ketQua);
                giayToRepo.save(gt);
                reviewedLabels.add(gt.getXe() != null ? gt.getLoaiGT() + " (" + gt.getXe().getBienSo() + ")" : gt.getLoaiGT());
            }
        }

        String action = "Đã duyệt".equals(ketQua) ? "DUYET_TAI_XE" : "TU_CHOI_TAI_XE";
        String docSummary = reviewedLabels.isEmpty() ? "" : " [" + String.join(", ", reviewedLabels) + "]";
        String detail = "Đã duyệt".equals(ketQua)
                ? "Duyệt hồ sơ tài xế #" + maTX + docSummary
                : "Từ chối hồ sơ tài xế #" + maTX + docSummary + ": " + tx.getLyDoTuChoi();
        nhatKyService.ghiNhatKy(admin.getMaTK(), action, "TAIXE", String.valueOf(maTX), detail);

        String tbMsg = "Đã duyệt".equals(ketQua)
                ? "Hồ sơ & giấy tờ tài xế" + docSummary + " đã được Admin phê duyệt! Bạn có thể nhận đơn hàng ngay."
                : "Hồ sơ & giấy tờ tài xế" + docSummary + " bị từ chối. Lý do: " + tx.getLyDoTuChoi();
        thongBaoService.guiThongBao(maTX, action, tbMsg);

        return taiXeService.toTaiXeDto(saved);
    }

    @Transactional
    public Map<String, Object> duyetGiayTo(Integer maGT, TaiKhoan admin, DuyetRequest req) {
        GiayTo gt = giayToRepo.findById(maGT)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy giấy tờ #" + maGT));

        String ketQua = req.getKetQua() == null ? "" : req.getKetQua().trim();
        if (!"Đã duyệt".equals(ketQua) && !"Từ chối".equals(ketQua)) {
            throw new RuntimeException("Kết quả duyệt giấy tờ phải là 'Đã duyệt' hoặc 'Từ chối'!");
        }
        String lyDo = req.getLyDoTuChoi() == null ? "" : req.getLyDoTuChoi().trim();
        if ("Từ chối".equals(ketQua) && lyDo.length() < 5) {
            throw new RuntimeException("Vui lòng nhập lý do từ chối giấy tờ (tối thiểu 5 ký tự)!");
        }

        gt.setTrangThai(ketQua);
        GiayTo saved = giayToRepo.save(gt);

        Integer maTX = gt.getTaiXe().getMaTX();
        String label = gt.getXe() != null ? gt.getLoaiGT() + " (" + gt.getXe().getBienSo() + ")" : gt.getLoaiGT();
        String action = "Đã duyệt".equals(ketQua) ? "DUYET_GIAY_TO" : "TU_CHOI_GIAY_TO";
        String detail = "Đã duyệt".equals(ketQua)
                ? "Duyệt giấy tờ #" + maGT + " [" + label + "] của tài xế #" + maTX
                : "Từ chối giấy tờ #" + maGT + " [" + label + "] của tài xế #" + maTX + ": " + lyDo;
        nhatKyService.ghiNhatKy(admin.getMaTK(), action, "GIAYTO", String.valueOf(maGT), detail);

        String tbMsg = "Đã duyệt".equals(ketQua)
                ? "Giấy tờ \"" + label + "\" của bạn đã được Admin phê duyệt!"
                : "Giấy tờ \"" + label + "\" bị từ chối. Lý do: " + lyDo + ". Vui lòng tải lại ảnh rõ nét hơn.";
        thongBaoService.guiThongBao(maTX, action, tbMsg);

        return taiXeService.toGiayToDto(saved);
    }
}
