package nghia0106.Controller;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import nghia0106.Configuration.cookieReader;
import nghia0106.JWT.Token;
import nghia0106.Service.AuthenticPassword;
import nghia0106.Service.refreshService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
public class refreshController {
    @Autowired
    refreshService refreshService;
    @Autowired
    cookieReader cookieReader;

    @PostMapping("/api/refresh")
    public ResponseEntity<Claims> refresh(HttpServletRequest request, HttpServletResponse response)
    {
        String refreshToken=cookieReader.read(request,"refreshToken");

        return refreshService.refreshToken(refreshToken,response);
    }
}
