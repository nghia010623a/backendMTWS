package nghia0106.ResponseSuccess;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import lombok.Getter;
import lombok.Setter;
//generic : <trả về dữ liệu kiểu gì>
public class FailNoti<T> extends ResponseEntity<FailNoti.Body<T>>
{
    public FailNoti(HttpStatus status, String message, T data) {
        super(new Body<T>(status.value(),message,data),HttpStatus.FORBIDDEN);

    }
    public FailNoti(HttpStatus status, String message) {
        super(new Body<T>(status.value(),message),HttpStatus.FORBIDDEN);

    }
    @Getter
    @Setter
    public static class Body<T> {

        private Integer status;

        private String message;

        private T data;

        public Body(Integer status, String message, T data) {
            this.status = status;
            this.message = message;
            this.data = data;
        }

        public Body(Integer status, String message) {
            this.status = status;
            this.message = message;

        }
    }}