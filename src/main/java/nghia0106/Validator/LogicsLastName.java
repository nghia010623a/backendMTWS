package nghia0106.Validator;

import java.util.List;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import nghia0106.other.LastName;
//ConstraintValidator<A,T> A=annotation nào sẽ dùng interface này,T=kiểu dữ liệu mà annotation sẽ validate
public class LogicsLastName implements ConstraintValidator<AnnotationLastName, LastName> {

    List<LastName> ln;
     @Override
    public void initialize(AnnotationLastName annotation) {
        this.ln = List.of(annotation.anyOf());
    }
    @Override
    public boolean isValid(LastName value, ConstraintValidatorContext context) {
       return ln.contains(value);
    }
    
}
