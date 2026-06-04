package nghia0106.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "promotions")
public class Promotion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "promotion_id")

    private Long promotionId;

    @Column(unique = true, length = 50)
    private String code;

    private Integer discountPercent;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isActive = true;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Integer minOrderAmount = 0;

    @Column(nullable = false)
    private Boolean applyToAll = true;
}
