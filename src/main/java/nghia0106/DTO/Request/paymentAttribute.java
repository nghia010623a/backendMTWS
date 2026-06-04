package nghia0106.DTO.Request;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Data
@Slf4j
@FieldDefaults(level= AccessLevel.PRIVATE)
public class paymentAttribute {
    Long amount;
    String description;
    Long orderCode;
}
