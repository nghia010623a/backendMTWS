package nghia0106.Configuration;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class SqlInjectionGuard {

    private static final Pattern COMMENT_PATTERN = Pattern.compile("(--|/\\*|\\*/)");
    private static final Pattern UNION_PATTERN = Pattern.compile("(?i)\\bunion\\b\\s+\\bselect\\b");
    private static final Pattern TAUTOLOGY_PATTERN = Pattern.compile("(?i)\\bor\\b\\s+\\d+\\s*=\\s*\\d+");
    private static final Pattern XP_PATTERN = Pattern.compile("(?i)\\bxp_\\w+\\b");

    public boolean isSuspicious(String value) {
        if (value == null || value.isBlank()) return false;
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        return COMMENT_PATTERN.matcher(normalized).find()
                || UNION_PATTERN.matcher(normalized).find()
                || TAUTOLOGY_PATTERN.matcher(normalized).find()
                || XP_PATTERN.matcher(normalized).find();
    }
}
