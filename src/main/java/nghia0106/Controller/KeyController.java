package nghia0106.Controller;

import nghia0106.Service.CryptoService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin(origins = {
        "http://localhost:5500",
        "https://nghia010623a.github.io"
})
public class KeyController {

    private final CryptoService cryptoService;

    public KeyController(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    @GetMapping("/getkey")
    public Map<String, String> getPrivateKey() {
        return Map.of("privateKey", cryptoService.getPrivateKeyBase64());
    }
}