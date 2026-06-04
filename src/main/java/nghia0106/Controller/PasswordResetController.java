package nghia0106.Controller;

import jakarta.validation.Valid;
import nghia0106.DTO.DtoRequest;
import nghia0106.Service.PasswordResetService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> body) {
        return passwordResetService.requestReset(body.get("email"));
    }

    @PostMapping("/verify-reset-code")
    public ResponseEntity<?> verifyCode(@RequestBody Map<String, String> body) {
        return passwordResetService.verifyCode(body.get("email"), body.get("code"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        return passwordResetService.resetPassword(
                body.get("email"),
                body.get("code"),
                body.get("newPassword")
        );
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@AuthenticationPrincipal Jwt jwt,
                                            @Valid @RequestBody DtoRequest.ChangePasswordRequest body) {
        return passwordResetService.changePassword(
                Long.valueOf(jwt.getClaim("accountId").toString()),
                body.currentPassword(),
                body.newPassword()
        );
    }
}
