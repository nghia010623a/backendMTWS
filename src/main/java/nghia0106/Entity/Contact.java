package nghia0106.Entity;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
@Data
@Entity
@Table(name = "contact")
public class Contact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long contactId;

    @Column(length = 10)
    private String phone;

    @Column(length = 100)
    private String email;

    @Column(length = 100)
    private String name;

    private LocalDateTime updateAt= LocalDateTime.now();;
    private LocalDateTime createAt= LocalDateTime.now();;
    private Boolean isActive = true;
}