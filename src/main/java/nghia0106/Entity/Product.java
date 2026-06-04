package nghia0106.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long productId;

    @Column(nullable = false, length = 150)
    private String productName;

    private Integer price;
    @Column(nullable = false)
    private Integer quantity = 100;
    private String description;
    private Boolean isActive = true;

    @OneToMany(mappedBy = "product")
    @JsonManagedReference
    private List<ProductImage> images;
    @Column(name = "created_at")
    private LocalDateTime createdAt= LocalDateTime.now();;
    private int rating;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    @JsonBackReference
    private Category category;
}
