package com.example.contact.app;

import com.example.contact.application.ValidateContactUseCase;
import com.example.contact.domain.ContactValidationService;
import com.example.contact.ui.ContactFormFrame;

import javax.swing.*;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ContactValidationService validationService = new ContactValidationService();
            ValidateContactUseCase useCase = new ValidateContactUseCase(validationService);
            ContactFormFrame frame = new ContactFormFrame(useCase);
            frame.setVisible(true);
        });
    }
}
