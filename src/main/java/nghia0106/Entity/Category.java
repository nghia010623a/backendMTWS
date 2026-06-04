package nghia0106.Entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id") // Đảm bảo tên này khớp 100% với tên cột trong SQL của bạn
    private Long categoryId;

    @Column(nullable = false, length = 100)
    private String categoryName;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Boolean isActive = true;
    @OneToMany(mappedBy = "category")
    @JsonManagedReference
    private List<Product> products;
}