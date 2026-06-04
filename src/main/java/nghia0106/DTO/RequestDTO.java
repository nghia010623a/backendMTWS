package nghia0106.DTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import nghia0106.Validator.AnnotationGender;
import nghia0106.Validator.AnnotationPhoneValid;
import nghia0106.other.Gender;
import nghia0106.other.LastName;

public class RequestDTO {
    //truyền giá trị của biến anyOf đến Annotation
    // @AnnotationLastName(anyOf={LastName.NGUYEN})
    private LastName ho;
    @NotBlank(message="Name must be not blank")
    @Pattern(regexp="^NGHIA$")
    private String ten;
    @NotNull
    private Integer tuoi;
    @AnnotationPhoneValid
    private String phonenum;
    @AnnotationGender(anyOf={Gender.MALE, Gender.FEMALE})
    private Gender gender;
    public Gender getGender() {
        return gender;
    }
    public void setGender(Gender gender) {
        this.gender = gender;
    }
    public String getPhonenum() {
        return phonenum;
    }
    public void setPhonenum(String phonenum) {
        this.phonenum = phonenum;
    }
    public LastName getHo() {
        return ho;
    }
    public String getTen() {
        return ten;
    }

    public int getTuoi() {
        return tuoi;
    }

    public void setHo(LastName ho) {
        this.ho = ho;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public void setTuoi(int tuoi) {
        this.tuoi = tuoi;
    }
    
}
