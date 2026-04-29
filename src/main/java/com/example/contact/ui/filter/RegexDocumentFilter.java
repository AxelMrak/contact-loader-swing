package com.example.contact.ui.filter;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.util.regex.Pattern;

public final class RegexDocumentFilter extends DocumentFilter {
    private final Pattern pattern;
    private final int maxLength;

    public RegexDocumentFilter(String regex, int maxLength) {
        this.pattern = Pattern.compile(regex);
        this.maxLength = maxLength;
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
        if (string == null) {
            return;
        }
        replace(fb, offset, 0, string, attr);
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
        String incoming = text == null ? "" : text;
        String current = fb.getDocument().getText(0, fb.getDocument().getLength());
        String candidate = new StringBuilder(current).replace(offset, offset + length, incoming).toString();

        if (candidate.length() <= maxLength && pattern.matcher(candidate).matches()) {
            super.replace(fb, offset, length, incoming, attrs);
        }
    }
}
