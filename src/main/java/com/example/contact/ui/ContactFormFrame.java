package com.example.contact.ui;

import com.example.contact.application.ValidateContactUseCase;
import com.example.contact.domain.Contact;
import com.example.contact.domain.ValidationResult;
import com.example.contact.ui.filter.RegexDocumentFilter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import java.awt.*;

public final class ContactFormFrame extends JFrame {
    private final JTextField firstNameField = new JTextField();
    private final JTextField lastNameField = new JTextField();
    private final JTextField dniField = new JTextField();
    private final JTextField passportField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField postalCodeField = new JTextField();
    private final JTextField addressField = new JTextField();

    private final ValidateContactUseCase validateContactUseCase;

    public ContactFormFrame(ValidateContactUseCase validateContactUseCase) {
        super("Contact Loader");
        this.validateContactUseCase = validateContactUseCase;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(560, 370);
        setLocationRelativeTo(null);
        setContentPane(buildMainPanel());
        configureFilters();
    }

    private JPanel buildMainPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel titleLabel = new JLabel("Contact Loader");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        root.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addRow(formPanel, gbc, row++, "First name:", firstNameField);
        addRow(formPanel, gbc, row++, "Last name:", lastNameField);
        addRow(formPanel, gbc, row++, "DNI:", dniField);
        addRow(formPanel, gbc, row++, "Passport:", passportField);
        addRow(formPanel, gbc, row++, "Phone:", phoneField);
        addRow(formPanel, gbc, row++, "Postal code:", postalCodeField);
        addRow(formPanel, gbc, row, "Address:", addressField);

        root.add(formPanel, BorderLayout.CENTER);
        root.add(buildButtonsPanel(), BorderLayout.SOUTH);
        return root;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private JPanel buildButtonsPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton validateButton = new JButton("Validate");
        JButton clearButton = new JButton("Clear");
        JButton closeButton = new JButton("Close");

        validateButton.addActionListener(event -> onValidate());
        clearButton.addActionListener(event -> onClear());
        closeButton.addActionListener(event -> dispose());

        buttons.add(validateButton);
        buttons.add(clearButton);
        buttons.add(closeButton);
        return buttons;
    }

    private void configureFilters() {
        ((AbstractDocument) firstNameField.getDocument()).setDocumentFilter(new RegexDocumentFilter("^[A-Za-z]*$", 20));
        ((AbstractDocument) lastNameField.getDocument()).setDocumentFilter(new RegexDocumentFilter("^[A-Za-z]*$", 20));
        ((AbstractDocument) dniField.getDocument()).setDocumentFilter(new RegexDocumentFilter("^\\d*$", 8));
        ((AbstractDocument) passportField.getDocument()).setDocumentFilter(new RegexDocumentFilter("^[A-Za-z0-9]*$", 9));
        ((AbstractDocument) phoneField.getDocument()).setDocumentFilter(new RegexDocumentFilter("^[0-9+()\\- ]*$", 30));
        ((AbstractDocument) postalCodeField.getDocument()).setDocumentFilter(new RegexDocumentFilter("^\\d*$", 4));
        ((AbstractDocument) addressField.getDocument()).setDocumentFilter(new RegexDocumentFilter("^.{0,50}$", 50));
    }

    private void onValidate() {
        Contact contact = new Contact(
                firstNameField.getText().trim(),
                lastNameField.getText().trim(),
                dniField.getText().trim(),
                passportField.getText().trim().toUpperCase(),
                phoneField.getText().trim(),
                postalCodeField.getText().trim(),
                addressField.getText().trim()
        );

        ValidationResult result = validateContactUseCase.execute(contact);
        if (result.isValid()) {
            JOptionPane.showMessageDialog(this, "Valid contact.", "Validation", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String message = String.join("\n", result.getErrors());
        JOptionPane.showMessageDialog(this, message, "Validation errors", JOptionPane.WARNING_MESSAGE);
    }

    private void onClear() {
        firstNameField.setText("");
        lastNameField.setText("");
        dniField.setText("");
        passportField.setText("");
        phoneField.setText("");
        postalCodeField.setText("");
        addressField.setText("");
    }
}
