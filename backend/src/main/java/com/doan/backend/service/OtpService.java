package com.doan.backend.service;

import com.doan.backend.entity.Otp;
import com.doan.backend.entity.TaiKhoan;
import com.doan.backend.repository.OtpRepository;
import com.doan.backend.repository.TaiKhoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OtpService {
    public static final String DEV_OTP_CODE = "123456";

    private final OtpRepository otpRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final ThamSoService thamSoService;

    @Transactional
    public Otp taoOtp(TaiKhoan taiKhoan, String mucDich) {
        otpRepo.deleteByTaiKhoan_MaTKAndMucDich(taiKhoan.getMaTK(), mucDich);
        int phutHieuLuc = thamSoService.getInt("TS07");
        Otp otp = Otp.builder()
                .taiKhoan(taiKhoan)
                .maXacThuc(DEV_OTP_CODE)
                .mucDich(mucDich)
                .hetHanLuc(LocalDateTime.now().plusMinutes(phutHieuLuc))
                .soLanSai(0)
                .build();
        return otpRepo.save(otp);
    }

    @Transactional
    public Otp guiOtp(String sdtHoacEmail, String mucDich) {
        TaiKhoan tk = taiKhoanRepo.findBySdtOrEmail(sdtHoacEmail, sdtHoacEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản với SĐT/Email này!"));
        return taoOtp(tk, mucDich);
    }

    @Transactional(noRollbackFor = RuntimeException.class)
    public TaiKhoan xacThucOtp(String sdtHoacEmail, String maXacThuc, String mucDich) {
        TaiKhoan tk = taiKhoanRepo.findBySdtOrEmail(sdtHoacEmail, sdtHoacEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản!"));

        Otp otp = otpRepo.findTopByTaiKhoan_MaTKAndMucDichOrderByMaOTPDesc(tk.getMaTK(), mucDich)
                .orElseThrow(() -> new RuntimeException("Chưa có mã OTP hoặc mã đã hết hiệu lực. Vui lòng gửi lại OTP!"));

        int maxSai = thamSoService.getInt("TS08");
        if (otp.getSoLanSai() >= maxSai) {
            otpRepo.delete(otp);
            throw new RuntimeException("Mã OTP đã bị vô hiệu hóa do nhập sai quá " + maxSai + " lần. Vui lòng gửi lại mã!");
        }

        if (otp.getHetHanLuc().isBefore(LocalDateTime.now())) {
            otpRepo.delete(otp);
            throw new RuntimeException("Mã OTP đã hết hạn. Vui lòng gửi lại mã mới!");
        }

        if (!otp.getMaXacThuc().equals(maXacThuc)) {
            int lanSaiMoi = otp.getSoLanSai() + 1;
            otp.setSoLanSai(lanSaiMoi);
            if (lanSaiMoi >= maxSai) {
                otpRepo.delete(otp);
                throw new RuntimeException("Bạn đã nhập sai OTP " + maxSai + " lần. Mã OTP đã bị hủy, vui lòng gửi lại!");
            }
            otpRepo.save(otp);
            int conLai = maxSai - lanSaiMoi;
            throw new RuntimeException("Mã OTP không chính xác. Còn lại " + conLai + " lần thử.");
        }

        otpRepo.delete(otp);
        return tk;
    }
}
