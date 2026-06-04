package nghia0106.Controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import nghia0106.Service.LogoutService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class logoutController {
    @Autowired
    LogoutService logoutService;
    @GetMapping("/api/logout")
    public ResponseEntity logout(HttpServletResponse response)
    {
        return logoutService.logout(response);
    }
}
