package com.example.contact.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class ContactValidationService {
    private static final Pattern ALPHA_ONLY = Pattern.compile("^[A-Za-z]+$");
    private static final Pattern EIGHT_DIGITS = Pattern.compile("^\\d{8}$");
    private static final Pattern PASSPORT_FORMAT = Pattern.compile("^[A-Z]\\d{8}$");
    private static final Pattern PHONE_ALLOWED = Pattern.compile("^[0-9+()\\- ]+$");
    private static final Pattern POSTAL_CODE_FORMAT = Pattern.compile("^\\d{4}$");

    public ValidationResult validate(Contact contact) {
        List<String> errors = new ArrayList<>();

        validateName(contact.firstName(), "First name", errors);
        validateName(contact.lastName(), "Last name", errors);
        validateIdentity(contact.dni(), contact.passport(), errors);
        validatePhone(contact.phone(), errors);
        validatePostalCode(contact.postalCode(), errors);
        validateAddress(contact.address(), errors);

        return errors.isEmpty() ? ValidationResult.valid() : ValidationResult.invalid(errors);
    }

    private void validateName(String value, String fieldName, List<String> errors) {
        if (value == null || value.isBlank()) {
            errors.add(fieldName + " is required.");
            return;
        }
        if (value.length() > 20) {
            errors.add(fieldName + " must have at most 20 characters.");
        }
        if (!ALPHA_ONLY.matcher(value).matches()) {
            errors.add(fieldName + " must contain only alphabetic characters.");
        }
    }

    private void validateIdentity(String dni, String passport, List<String> errors) {
        boolean hasDni = dni != null && !dni.isBlank();
        boolean hasPassport = passport != null && !passport.isBlank();

        if (hasDni && hasPassport) {
            errors.add("Only one identity field can be provided: DNI or Passport.");
            return;
        }
        if (!hasDni && !hasPassport) {
            errors.add("Either DNI or Passport is required.");
            return;
        }

        if (hasDni) {
            if (!EIGHT_DIGITS.matcher(dni).matches()) {
                errors.add("DNI must have exactly 8 numeric digits.");
            } else if (!isInIdentityRange(dni)) {
                errors.add("DNI must be between 10000000 and 60000000.");
            }
        }

        if (hasPassport) {
            if (!PASSPORT_FORMAT.matcher(passport).matches()) {
                errors.add("Passport must follow format: one uppercase letter and 8 digits.");
            } else {
                String numericPart = passport.substring(1);
                if (!isInIdentityRange(numericPart)) {
                    errors.add("Passport numeric part must be between 10000000 and 60000000.");
                }
            }
        }
    }

    private boolean isInIdentityRange(String value) {
        int numeric = Integer.parseInt(value);
        return numeric >= 10_000_000 && numeric <= 60_000_000;
    }

    private void validatePhone(String phone, List<String> errors) {
        if (phone == null || phone.isBlank()) {
            errors.add("Phone is required.");
            return;
        }
        String numericOnly = phone.replaceAll("\\D", "");
        if (numericOnly.length() <= 6) {
            errors.add("Phone must include more than 6 numeric digits.");
        }
        if (!PHONE_ALLOWED.matcher(phone).matches()) {
            errors.add("Phone contains invalid characters.");
        }
    }

    private void validatePostalCode(String postalCode, List<String> errors) {
        if (postalCode == null || postalCode.isBlank()) {
            errors.add("Postal code is required.");
            return;
        }
        if (!POSTAL_CODE_FORMAT.matcher(postalCode).matches()) {
            errors.add("Postal code must have exactly 4 digits.");
        }
    }

    private void validateAddress(String address, List<String> errors) {
        if (address == null || address.isBlank()) {
            errors.add("Address is required.");
            return;
        }
        if (address.length() > 50) {
            errors.add("Address must have at most 50 characters.");
        }
    }
}
