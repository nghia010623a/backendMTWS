package nghia0106.Controller;

import jakarta.servlet.http.HttpServletRequest;
import nghia0106.DTO.Request.accountDTO;
import nghia0106.Service.registService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class registController {
    @Autowired
    registService registService;
    @PostMapping("/regist")
    ResponseEntity registAccount(@RequestBody accountDTO accountDTO)
    {
            return registService.registAccount(accountDTO);
    }
}
