package nghia0106.DTO.Request;

import java.time.LocalDate;
import java.util.Date;

import lombok.*;
import lombok.experimental.FieldDefaults;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level=AccessLevel.PRIVATE)
public class ReceiveInf {
    Integer id;
    String username;
    String password;
    LocalDate dob;
    Date createAt;
    String token;

    
}
