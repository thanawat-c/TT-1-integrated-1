package int221.integratedBackend.annotations;

import int221.integratedBackend.validations.BankAccountValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = BankAccountValidator.class)
@Target({ ElementType.FIELD, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidBankAccount {
    String message() default "Bank account number must be 10-15 digits";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
