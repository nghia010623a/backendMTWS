package nghia0106.Controller;

import nghia0106.Service.ProductAdvisorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/users/ai")
public class AiAdvisorController {

    private final ProductAdvisorService productAdvisorService;

    public AiAdvisorController(ProductAdvisorService productAdvisorService) {
        this.productAdvisorService = productAdvisorService;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> body) {
        String message = body.getOrDefault("message", "");
        return ResponseEntity.ok(productAdvisorService.advise(message));
    }

    @PostMapping("/refresh-catalog")
    public ResponseEntity<Map<String, String>> refreshCatalog() {
        productAdvisorService.refreshCatalog();
        return ResponseEntity.ok(Map.of("message", "Đã cập nhật dữ liệu RAG"));
    }
}
