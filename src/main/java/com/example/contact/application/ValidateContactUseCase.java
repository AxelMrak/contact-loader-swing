package com.example.contact.application;

import com.example.contact.domain.Contact;
import com.example.contact.domain.ContactValidationService;
import com.example.contact.domain.ValidationResult;

public final class ValidateContactUseCase {
    private final ContactValidationService validationService;

    public ValidateContactUseCase(ContactValidationService validationService) {
        this.validationService = validationService;
    }

    public ValidationResult execute(Contact contact) {
        return validationService.validate(contact);
    }
}
