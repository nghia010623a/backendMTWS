package nghia0106.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import nghia0106.Entity.Role;

import java.time.LocalDateTime;

@AllArgsConstructor // Bắt buộc phải có cái này
@NoArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class accountDTO {
     Long accountId;
    int isDefault;
    String phone;
    String username;
    @NotBlank(message = "Vui lòng nhập email hoặc tên đăng nhập")
    @Pattern(
            regexp = "^[A-Za-z0-9@._+\\-]{3,100}$",
            message = "Tài khoản/email không hợp lệ"
    )
    String identifier;
    @NotBlank(message = "Vui lòng nhập mật khẩu")
    String password;
    String image;
     String email;
     String name;
     String address;
     LocalDateTime createAt;
     Integer point = 0;
     Boolean isActive = true;
     Role role;
     @NotBlank(message = "Captcha không hợp lệ, vui lòng tải lại mã")
     String captchaId;
     @NotBlank(message = "Vui lòng nhập mã captcha")
     String captchaAnswer;
}
