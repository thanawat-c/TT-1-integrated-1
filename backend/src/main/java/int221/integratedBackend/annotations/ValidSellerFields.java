package int221.integratedBackend.annotations;

import int221.integratedBackend.validations.SellerFieldsValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = SellerFieldsValidator.class)
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidSellerFields {
    String message() default "Seller fields validation failed";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
