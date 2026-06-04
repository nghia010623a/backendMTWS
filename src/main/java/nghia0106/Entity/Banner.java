package nghia0106.Entity;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
@Data
@Entity
@Table(name = "banner")
public class Banner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bannerId;

    @Column(length = 200)
    private String bannerName;

    @Column(length = 200)
    private String bannerImage;

    @Column(length = 200)
    private String bannerSite;

    @Column(length = 200)
    private String description;

    private Boolean isActive = true;
    private Byte priority;
    private LocalDateTime createAt= LocalDateTime.now();;
    private LocalDateTime updateAt= LocalDateTime.now();;
}