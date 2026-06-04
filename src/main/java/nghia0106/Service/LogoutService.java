package nghia0106.Service;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.Duration;
import java.util.Map;

@Service
public class LogoutService {
    public ResponseEntity logout(HttpServletResponse response){
    try {
        ResponseCookie cookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(true) // https
                .sameSite("None")
                .path("/")
                .maxAge(Duration.ofMinutes(0))
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        ResponseCookie cookie2 = ResponseCookie.from("accessToken", "")
                .httpOnly(true)
                .secure(true) // https
                .sameSite("None")
                .path("/")
                .maxAge(Duration.ofMinutes(0))
                .build();
//        ResponseCookie cookie3 = ResponseCookie.from("maintainStatus", "")
//                .secure(true) // https
//                .sameSite("None")
//                .path("/")
//                .maxAge(Duration.ofMinutes(0))
//                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, cookie2.toString());
//        response.addHeader(HttpHeaders.SET_COOKIE, cookie3.toString());

        return ResponseEntity.status(HttpStatus.OK).body(Map.of("message","Success to logout"));
    }
    catch (Exception e)
    {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message","Success to logout"));
    }

}}
