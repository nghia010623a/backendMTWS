package nghia0106.Service;

import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class userMailservice {
    @Autowired
    private JavaMailSender mailSender;
    @Value("${spring.mail.username}")
    private String defaultFrom;
    public ResponseEntity sendMail(String to, String subject, String content) {
        return sendMail(to, subject, content, null);
    }

    public ResponseEntity sendMail(String to, String subject, String content, String from) {
        return sendMail(to, subject, content, from, false);
    }

    public ResponseEntity sendHtmlMail(String to, String subject, String htmlContent) {
        return sendMail(to, subject, htmlContent, null, true);
    }

    public ResponseEntity sendHtmlMail(String to, String subject, String htmlContent, String from) {
        return sendMail(to, subject, htmlContent, from, true);
    }

    private ResponseEntity sendMail(String to, String subject, String content, String from, boolean html) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setFrom(from != null && !from.isBlank() ? from : defaultFrom);
            helper.setText(content, html);
            mailSender.send(message);
            log.info("Sent mail successfully to {}, subject={}", to, subject);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (MailException e) {
            log.error("MailException when sending to {}, subject={}: {}", to, subject, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("Unexpected error when sending to {}, subject={}: {}", to, subject, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
}
