package int221.integratedBackend.annotations;

import int221.integratedBackend.validations.NationalIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = NationalIdValidator.class)
@Target({ ElementType.FIELD, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidNationalId {
    String message() default "National ID number must be 13 digits";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
