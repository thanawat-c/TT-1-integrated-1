package int221.integratedBackend.validations;

import int221.integratedBackend.annotations.ValidNationalId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NationalIdValidator implements ConstraintValidator<ValidNationalId, String> {

    @Override
    public boolean isValid(String nationalId, ConstraintValidatorContext context) {
        if (nationalId == null || nationalId.trim().isEmpty()) {
            return false;
        }

        String cleanedId = nationalId.replaceAll("[\\s-]", "");

        if (!cleanedId.matches("\\d{13}")) {
            return false;
        }

        return validateThaiNationalId(cleanedId);
    }

    private boolean validateThaiNationalId(String id) {
        if (id.length() != 13) return false;

        int sum = 0;
        for (int i = 0; i < 12; i++) {
            sum += Character.getNumericValue(id.charAt(i)) * (13 - i);
        }
        
        int checkDigit = (11 - (sum % 11)) % 10;
        return checkDigit == Character.getNumericValue(id.charAt(12));
    }
}
