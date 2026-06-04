package nghia0106.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "address")
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "address_id")

    private Long addressId;

    @ManyToOne
    @JoinColumn(name = "account_id")
    @JsonBackReference
    private Account account;

    @Column(length = 100)
    private String name;

    @Column(length = 10)
    private String phone;

    @Column(length = 100)
    private String address;

    private Boolean isDefault;
    private LocalDateTime createdAt= LocalDateTime.now();
}