package nghia0106.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "order_details")
public class OrderDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_detail_id")

    private Long orderDetailId;

    private Integer quantity;
    private BigDecimal price;
    private String note;
    private String toppings;

    @Enumerated(EnumType.STRING)
    private SugarIceLevel sugarLevel;

    @Enumerated(EnumType.STRING)
    private SugarIceLevel iceLevel;

    @Enumerated(EnumType.STRING)
    private Size size;

    @ManyToOne
    @JoinColumn(name = "order_id")
    @JsonBackReference
    private Order order;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
}
