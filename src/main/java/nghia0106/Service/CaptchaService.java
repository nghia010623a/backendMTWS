package nghia0106.Service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Service
public class CaptchaService {

    private static final String CAPTCHA_KEY_PREFIX = "captcha:";
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final long CAPTCHA_TTL_SECONDS = 300;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Redis redis;

    public CaptchaService(Redis redis) {
        this.redis = redis;
    }

    public Map<String, Object> createCaptcha() {
        String captchaId = UUID.randomUUID().toString();
        String code = generateCode();
        redis.setValue(CAPTCHA_KEY_PREFIX + captchaId, code, CAPTCHA_TTL_SECONDS);

        return Map.of(
                "captchaId", captchaId,
                "image", buildSvgDataUri(code),
                "expiresIn", CAPTCHA_TTL_SECONDS
        );
    }

    public boolean verify(String captchaId, String answer) {
        if (captchaId == null || captchaId.isBlank() || answer == null || answer.isBlank()) {
            return false;
        }

        String key = CAPTCHA_KEY_PREFIX + captchaId.trim();
        String expected = redis.getValue(key);
        redis.deleteKey(key);
        return expected != null && expected.equalsIgnoreCase(answer.trim());
    }

    private String generateCode() {
        StringBuilder sb = new StringBuilder(5);
        for (int i = 0; i < 5; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    private String buildSvgDataUri(String code) {
        StringBuilder letters = new StringBuilder();
        for (int i = 0; i < code.length(); i++) {
            int x = 22 + i * 24;
            int y = 42 + RANDOM.nextInt(6);
            int rotate = RANDOM.nextInt(17) - 8;
            letters.append("""
                    <text x="%d" y="%d" transform="rotate(%d %d %d)" font-size="26" font-family="Verdana,Arial,sans-serif" font-weight="800" fill="#0f172a">%s</text>
                    """.formatted(x, y, rotate, x, y, code.charAt(i)));
        }

        String svg = """
                <svg xmlns="http://www.w3.org/2000/svg" width="160" height="56" viewBox="0 0 160 56">
                  <rect width="160" height="56" rx="14" fill="#eef8ff"/>
                  <path d="M8 16 C42 4, 78 52, 152 18" stroke="#38bdf8" stroke-width="2" fill="none" opacity=".65"/>
                  <path d="M4 42 C38 22, 90 8, 156 40" stroke="#f59e0b" stroke-width="2" fill="none" opacity=".5"/>
                  <circle cx="22" cy="12" r="2" fill="#0ea5e9" opacity=".7"/>
                  <circle cx="132" cy="45" r="2" fill="#0ea5e9" opacity=".7"/>
                  %s
                </svg>
                """.formatted(letters);
        String base64 = Base64.getEncoder().encodeToString(svg.getBytes(StandardCharsets.UTF_8));
        return "data:image/svg+xml;base64," + base64;
    }
}
