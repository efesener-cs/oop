package dev.efesener.oop;

import java.util.UUID;

final class Trainer extends Person {
    Trainer(UUID id, String name, String phone) {
        super(id, name, phone);
    }

    @Override
    public String toString() {
        return getName() + " · " + getPhone();
    }
}
