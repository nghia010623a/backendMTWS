package nghia0106.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id") // <--- PHẢI KHỚP VỚI TÊN CỘT TRONG MYSQL CỦA ÔNG
    private Long orderId;

    private LocalDateTime orderDate = LocalDateTime.now();
    private BigDecimal amount;
    private String status;

    @Enumerated(EnumType.STRING)
    private OrderMethod orderMethod;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    @JsonBackReference
    private Account account;
    @ManyToOne
    @JoinColumn(name = "promotion_id")
    private Promotion promotion;
    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY)
    private List<OrderDetail> orderDetails; // thêm cái này
    @ManyToOne
    @JoinColumn(name = "address_id")
    private Address address;
    public enum OrderMethod {
        takeaway,
        delivery
    }
}

