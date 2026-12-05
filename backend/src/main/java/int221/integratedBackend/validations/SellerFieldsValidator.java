package int221.integratedBackend.validations;

import int221.integratedBackend.annotations.ValidSellerFields;
import int221.integratedBackend.dtos.request.UserRegistrationRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class SellerFieldsValidator implements ConstraintValidator<ValidSellerFields, UserRegistrationRequest> {

    @Override
    public boolean isValid(UserRegistrationRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }

        if (!"SELLER".equals(request.getUserType())) {
            return true;
        }

        boolean isValid = true;
        context.disableDefaultConstraintViolation();

        if (request.getPhoneNumber() == null || request.getPhoneNumber().trim().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Mobile number is required for seller")
                    .addPropertyNode("phoneNumber")
                    .addConstraintViolation();
            isValid = false;
        } else {
            String cleanedMobile = request.getPhoneNumber().replaceAll("[\\s\\-()]", "");
            if (!cleanedMobile.matches("^(06|08|09)\\d{8}$")) {
                context.buildConstraintViolationWithTemplate("Mobile number must be a valid Thai mobile number (10 digits starting with 06, 08, or 09)")
                        .addPropertyNode("phoneNumber")
                        .addConstraintViolation();
                isValid = false;
            }
        }

        if (request.getBankAccount() == null || request.getBankAccount().trim().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Bank account number is required for seller")
                    .addPropertyNode("bankAccount")
                    .addConstraintViolation();
            isValid = false;
        } else {
            String cleanedAccount = request.getBankAccount().replaceAll("[\\s-]", "");
            if (!cleanedAccount.matches("\\d{10,15}")) {
                context.buildConstraintViolationWithTemplate("Bank account number must be 10-15 digits")
                        .addPropertyNode("bankAccount")
                        .addConstraintViolation();
                isValid = false;
            }
        }

        if (request.getBankName() == null || request.getBankName().trim().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Bank name is required for seller")
                    .addPropertyNode("bankName")
                    .addConstraintViolation();
            isValid = false;
        }

        if (request.getIdCardNumber() == null || request.getIdCardNumber().trim().isEmpty()) {
            context.buildConstraintViolationWithTemplate("National ID number is required for seller")
                    .addPropertyNode("idCardNumber")
                    .addConstraintViolation();
            isValid = false;
        } else {
            String cleanedId = request.getIdCardNumber().replaceAll("[\\s-]", "");
            if (!cleanedId.matches("\\d{13}")) {
                context.buildConstraintViolationWithTemplate("National ID number must be 13 digits")
                        .addPropertyNode("idCardNumber")
                        .addConstraintViolation();
                isValid = false;
            } else if (!validateThaiNationalId(cleanedId)) {
                context.buildConstraintViolationWithTemplate("National ID number is not valid")
                        .addPropertyNode("idCardNumber")
                        .addConstraintViolation();
                isValid = false;
            }
        }

        return isValid;
    }

    private boolean validateThaiNationalId(String id) {
        if (id == null) return false;
        String cleaned = id.replaceAll("[\\s-]", "");
        return cleaned.matches("\\d{13}");
    }
}
