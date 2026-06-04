package nghia0106.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class userMailservice {
    @Autowired
    private JavaMailSender mailSender;
    public ResponseEntity sendMail(String to, String subject, String content) {
        return sendMail(to, subject, content, null);
    }

    public ResponseEntity sendMail(String to, String subject, String content, String from) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            if (from != null && !from.isBlank()) {
                message.setFrom(from);
            }
            mailSender.send(message);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (MailException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
}
