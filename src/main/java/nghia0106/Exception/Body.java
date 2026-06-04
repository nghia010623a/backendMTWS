package nghia0106.Exception;

import java.util.Date;

public class Body {
    private Date timestamp;
    private Integer status;
    private String message;
    private String error;
   
    public void setError(String error) {
        this.error = error;
    }
    public Date getTimestamp() {
        return timestamp;
    }
    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
   

   
   
    public Integer getStatus() {
        return status;
    }
    public void setStatus(Integer status) {
        this.status = status;
    }
    public String getError() {
        return error;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    
}
