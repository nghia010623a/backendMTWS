package nghia0106.DTO.Response;

import java.time.LocalDate;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Response {
    Integer id;
    String name;
    LocalDate dob;
    Date createAt;

}
