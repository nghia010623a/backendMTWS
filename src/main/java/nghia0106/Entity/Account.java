package nghia0106.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "accounts")


public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_id")
    private Long accountId;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    private String email;
    private String image;

    private LocalDateTime createAt= LocalDateTime.now();;
    private Integer point = 0;
    @Column(name="isActive")
    private Boolean isActive = true;
    @Column(name="isUpdateProfile")
    @OneToMany(mappedBy = "account")
    @JsonManagedReference
    private List<Order> orders;
    private Boolean isUpdateProfile=false;

    @ManyToOne
    @JoinColumn(name = "role_id")
    private Role role;
    public Long getId() {
        return accountId;
    }
}
