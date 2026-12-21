package dev.efesener.oop;

import java.util.UUID;

abstract class Person {
    private final UUID id;
    private String name;
    private String phone;

    Person(UUID id, String name, String phone) {
        this.id = id;
        setName(name);
        setPhone(phone);
    }

    UUID getId() { return id; }
    String getName() { return name; }
    String getPhone() { return phone; }

    final void setName(String name) {
        if (name.isBlank()) throw new IllegalArgumentException("Enter a full name.");
        if (name.matches("(?s).*[\t\r\n].*")) throw new IllegalArgumentException("Use a single line for the name.")
        this.name = name.strip();
    }

    final void setPhone(String phone) {
        if (!phone.matches("[+0-9() .-]*[0-9][0-9() .-]*"))
            throw new IllegalArgumentException("Enter a phone number.");
        this.phone = phone.strip();
    }
}
