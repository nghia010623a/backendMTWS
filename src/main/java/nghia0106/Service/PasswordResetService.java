package nghia0106.Service;

import nghia0106.Entity.Account;
import nghia0106.Repository.accountRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Map;
import java.util.Optional;

@Service
public class PasswordResetService {

    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
    private static final int CODE_LENGTH = 8;
    private static final long CODE_TTL_SECONDS = 900;

    private final accountRepo accountRepo;
    private final Redis redis;
    private final userMailservice mailService;
    private final AuthenticPassword passwordEncoder;
    private final AuditLogService auditLogService;

    @Value("${spring.mail.username}")
    private String mailFrom;

    public PasswordResetService(accountRepo accountRepo, Redis redis,
                                userMailservice mailService, AuthenticPassword passwordEncoder,
                                AuditLogService auditLogService) {
        this.accountRepo = accountRepo;
        this.redis = redis;
        this.mailService = mailService;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    public ResponseEntity<?> requestReset(String email) {
        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Vui lòng nhập email"));
        }
        String normalized = email.trim().toLowerCase();
        Optional<Account> accountOpt = accountRepo.findByEmail(normalized);
        if (accountOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Không tìm thấy tài khoản với email này"));
        }

        String code = generateCode();
        redis.setValue(resetKey(normalized), code, CODE_TTL_SECONDS);

        String subject = "BingChun - Mã đặt lại mật khẩu";
        String content = """
                Xin chào,

                Bạn vừa yêu cầu đặt lại mật khẩu tại BingChun.
                Mã xác nhận của bạn là: %s

                Mã có hiệu lực trong 15 phút. Nếu bạn không yêu cầu, hãy bỏ qua email này.

                Trân trọng,
                BingChun
                """.formatted(code);

        ResponseEntity<?> mailResult = mailService.sendMail(normalized, subject, content, mailFrom);
        if (!mailResult.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("message", "Không gửi được email. Vui lòng thử lại sau"));
        }

        return ResponseEntity.ok(Map.of("message", "Mã xác nhận đã được gửi tới email của bạn"));
    }

    public ResponseEntity<?> verifyCode(String email, String code) {
        if (!isCodeValid(email, code)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Mã xác nhận không đúng hoặc đã hết hạn"));
        }
        return ResponseEntity.ok(Map.of("message", "Mã hợp lệ"));
    }

    public ResponseEntity<?> resetPassword(String email, String code, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("message", "Mật khẩu mới phải có ít nhất 6 ký tự"));
        }
        if (!isCodeValid(email, code)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Mã xác nhận không đúng hoặc đã hết hạn"));
        }

        String normalized = email.trim().toLowerCase();
        Account account = accountRepo.findByEmail(normalized)
                .orElseThrow(() -> new IllegalStateException("Account not found"));

        account.setPassword(passwordEncoder.encode(newPassword));
        accountRepo.save(account);
        redis.deleteKey(resetKey(normalized));

        return ResponseEntity.ok(Map.of("message", "Đặt lại mật khẩu thành công"));
    }

    public ResponseEntity<?> changePassword(Long accountId, String currentPassword, String newPassword) {
        if (currentPassword == null || currentPassword.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Vui lòng nhập mật khẩu hiện tại"));
        }
        if (newPassword == null || newPassword.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("message", "Mật khẩu mới phải có ít nhất 6 ký tự"));
        }

        Account account = accountRepo.findById(accountId)
                .orElseThrow(() -> new IllegalStateException("Account not found"));
        if (account.getPassword() == null || account.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Tài khoản này chưa có mật khẩu để đổi"));
        }
        if (!AuthenticPassword.decode(currentPassword, account.getPassword())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Mật khẩu hiện tại không đúng"));
        }

        account.setPassword(passwordEncoder.encode(newPassword));
        accountRepo.save(account);
        auditLogService.log("Đổi mật khẩu tài khoản: " + account.getUsername());

        return ResponseEntity.ok(Map.of("message", "Đổi mật khẩu thành công"));
    }

    private boolean isCodeValid(String email, String code) {
        if (email == null || code == null || email.isBlank() || code.isBlank()) {
            return false;
        }
        String stored = redis.getValue(resetKey(email.trim().toLowerCase()));
        return stored != null && stored.equals(code.trim());
    }

    private String resetKey(String email) {
        return "reset:code:" + email;
    }

    private String generateCode() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }
}
