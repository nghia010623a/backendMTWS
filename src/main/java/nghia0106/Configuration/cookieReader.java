package nghia0106.Configuration;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Configuration;

@Configuration
public class cookieReader {
    public String read(HttpServletRequest request,String typeToken)
    {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (typeToken.equals(cookie.getName())) {
                   return cookie.getValue();
    }
}}
    return null;}}
