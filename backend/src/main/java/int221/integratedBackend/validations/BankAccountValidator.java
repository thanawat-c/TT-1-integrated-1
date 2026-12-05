package int221.integratedBackend.validations;

import int221.integratedBackend.annotations.ValidBankAccount;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class BankAccountValidator implements ConstraintValidator<ValidBankAccount, String> {

    @Override
    public boolean isValid(String bankAccount, ConstraintValidatorContext context) {
        if (bankAccount == null || bankAccount.trim().isEmpty()) {
            return false;
        }

        // Remove any spaces or dashes
        String cleanedAccount = bankAccount.replaceAll("[\\s-]", "");
        
        // Check if it's 10-15 digits
        return cleanedAccount.matches("\\d{10,15}");
    }
}
