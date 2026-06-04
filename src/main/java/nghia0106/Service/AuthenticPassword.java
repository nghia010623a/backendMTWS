package nghia0106.Service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
@FieldDefaults(level=AccessLevel.PRIVATE)
@Component
public class AuthenticPassword {
    
    static PasswordEncoder toolEncrypt= new BCryptPasswordEncoder(10);
    public String encode(String rawPassword)
    {
        return toolEncrypt.encode(rawPassword);
    }
    //sao lại check được?
    //b1 : lấy salt từ encryptedpw,xong hash lai(rawpw+salt)
    //giống nhu salt la random, mình gán salr
    public static boolean decode(String rawpw,String encryptedpw)
    {
        return toolEncrypt.matches(rawpw, encryptedpw);
    }
}
