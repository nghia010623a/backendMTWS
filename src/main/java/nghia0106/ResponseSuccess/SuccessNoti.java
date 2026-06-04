package nghia0106.ResponseSuccess;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import lombok.Getter;
import lombok.Setter;
//generic : <trả về dữ liệu kiểu gì>
public class SuccessNoti<T> extends ResponseEntity<SuccessNoti.Body<T>>
{
    public SuccessNoti(HttpStatus status, String message, T data) {
        super(new Body<T>(status.value(),message,data),HttpStatus.CREATED);

    }
    public SuccessNoti(HttpStatus status, String message) {
        super(new Body<T>(status.value(),message),HttpStatus.UNAUTHORIZED);

    }
    @Getter
    @Setter
    public static class Body<T>{
       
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
        // public Integer getStatus() {
        //     return status;
        // }
        // public void setStatus(Integer status) {
        //     this.status = status;
        // }
        // public String getMessage() {
        //     return message;
        // }
        // public void setMessage(String message) {
        //     this.message = message;
        // }
        // public T getData() {
        //     return data;
        // }
        // public void setData(T data) {
        //     this.data = data;
        // }

    }
}