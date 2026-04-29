package com.example.contact.domain;

public record Contact(
        String firstName,
        String lastName,
        String dni,
        String passport,
        String phone,
        String postalCode,
        String address
) {}
