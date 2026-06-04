package nghia0106.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "roles")
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    @Id
    @Column(name = "role_id") // Ánh xạ rõ ràng với cột role_id dưới DB
    private int roleId;

    @Column(name = "role_name", unique = true, nullable = false, length = 50)
    private String roleName;
}