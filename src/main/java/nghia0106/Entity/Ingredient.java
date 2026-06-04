package nghia0106.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
@Data
@Entity
@Table(name = "ingredients")
public class Ingredient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ingredient_id")
    private Long ingredientId;

    @Column(length = 100)
    private String ingredientName;

    @Column(length = 50)
    private String unit;

    private Integer stockQuantity;
    private LocalDateTime createdAt= LocalDateTime.now();;
    private Boolean isActive = true;
}
