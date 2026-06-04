package nghia0106.Validator;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import nghia0106.other.LastName;

@Documented
@Target(ElementType.FIELD)
@Constraint(validatedBy=LogicsLastName.class)
@Retention(RetentionPolicy.RUNTIME)
public @interface AnnotationLastName {
    String message() default "Invalid LastName";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    //initialize anyOf, nếu không initialize ở đây thì @AnnotationLastName() không truyền được vào biêns vì chưa initialize
    LastName[] anyOf();
}
