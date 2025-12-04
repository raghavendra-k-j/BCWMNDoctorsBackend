package sentia.aryamba.clinic_mgmt.modules.password.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.password.models.EmailOtp;
import sentia.aryamba.clinic_mgmt.modules.password.repo.EmailOtpRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final EmailOtpRepository otpRepo;
    private final EmailService emailService;

    public String generateOtp(String email) {

        // Rate limit: get last OTP
        Optional<EmailOtp> lastOtp = otpRepo.findTopByEmailOrderByCreatedAtDesc(email);
        if (lastOtp.isPresent()) {
            LocalDateTime lastTime = lastOtp.get().getCreatedAt();
            if (Duration.between(lastTime, LocalDateTime.now()).getSeconds() < 60) {
                throw new RuntimeException("OTP already sent. Try after 1 minute.");
            }
        }

        // Create OTP
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);

        EmailOtp emailOtp = new EmailOtp();
        emailOtp.setEmail(email);
        emailOtp.setOtp(otp);
        emailOtp.setCreatedAt(LocalDateTime.now());
        emailOtp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        emailOtp.setAttempts(0);

        otpRepo.save(emailOtp);

        // Send email
        emailService.sendOtp(email, otp);

        return "OTP sent to email!";
    }


    public String validateOtp(String email, String otp) {
        EmailOtp savedOtp = otpRepo.findTopByEmailOrderByCreatedAtDesc(email)
                .orElseThrow(() -> new RuntimeException("OTP not found or expired."));

        if (savedOtp.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired!");
        }

        if (savedOtp.getAttempts() >= 5) {
            throw new RuntimeException("Too many invalid attempts. Try after some time.");
        }

        if (!savedOtp.getOtp().equals(otp)) {
            savedOtp.setAttempts(savedOtp.getAttempts() + 1);
            otpRepo.save(savedOtp);
            throw new RuntimeException("Invalid OTP!");
        }

        // Success case → delete or invalidate
        otpRepo.delete(savedOtp);

        return "OTP verified successfully!";
    }
}
