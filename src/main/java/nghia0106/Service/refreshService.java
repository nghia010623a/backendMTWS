package nghia0106.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import nghia0106.JWT.Token;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
@Slf4j
@Service
public class refreshService {
    @Autowired
    Token token;

    public ResponseEntity refreshToken(String refreshToken, HttpServletResponse response) {
        try {
            Jws<Claims> claims = token.verifyToken(refreshToken);
            String sub=claims.getBody().getSubject();
            String id=claims.getBody().get("accountId").toString();
            ResponseCookie cookie3 = null;
            ResponseCookie API_BASE = null;

            if (claims != null) {
                String role = claims.getBody().get("role").toString();
                String accessToken = token.generateToken(sub, role,id);
                cookie3 = ResponseCookie.from("accessToken", accessToken)
                        .httpOnly(true)
                        .secure(true) // https
                        .sameSite("None")
                        .path("/")
                        .maxAge(Duration.ofMinutes(15))
                        .build();
                response.addHeader(HttpHeaders.SET_COOKIE, cookie3.toString());
//                API_BASE = ResponseCookie.from("APIBASE", "https://abstracts-difficulty-ecological-especially.trycloudflare.com")
//                        .httpOnly(true)
//                        .secure(true) // https
//                        .sameSite("None")
//                        .path("/")
//                        .build();
//                response.addHeader(HttpHeaders.SET_COOKIE, API_BASE.toString());
                return ResponseEntity.status(HttpStatus.OK).body(Map.of("message", "Success"));
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "refreshToken hết hạn"));
        } catch (Exception e) {
            log.warn(e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Lỗi token"));

        }

    }
}
