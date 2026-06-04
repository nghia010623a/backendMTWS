package nghia0106.Validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
//AnnotationPhoneValid, cái truyền vào í là đang inform với interface Constraint...... là làm việc với Annotation này nhé
public class LogicPhoneValid implements ConstraintValidator<AnnotationPhoneValid, String> {
    @Override
    public boolean isValid(String t, ConstraintValidatorContext cvc) {
        if(t == null) return false;
        if (t.matches("\\d{10}")) return true;
        else if(t.matches("\\d{3}[-\\.\\s]\\d{3}[-\\.\\s]\\d{4}")) return true;
        else if(t.matches("\\d{3}-\\d{3}-\\d{4}\\s(x|(ext))\\d{3,5}")) return true;
        else return t.matches("\\(\\d{3}\\)-\\d{3}-\\d{4}");
    }
    
    
}
