package nghia0106.Validator;

import java.util.List;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import nghia0106.other.Gender;

public class GenderLogic implements ConstraintValidator<AnnotationGender, Gender> {
    private List<Gender> genders;

    @Override
    public void initialize(AnnotationGender annotation) {
        this.genders = List.of(annotation.anyOf());
    }

    @Override
    public boolean isValid(Gender value, ConstraintValidatorContext context) {
        if (value == null) return true; 
        return genders.contains(value);
    }

   

    
}
