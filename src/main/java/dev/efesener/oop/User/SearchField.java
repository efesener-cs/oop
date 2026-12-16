package dev.efesener.oop.User;

import java.util.Locale;
import java.util.function.Function;

public enum SearchField {
    USERNAME("Username", User::username),
    ID("ID", User::id),
    PLAN("Plan", user -> user.subscription().terms().name());

    private final String label;
    private final Function<User, String> value;

    SearchField(String label, Function<User, String> value) {
        this.label = label;
        this.value = value;
    }

    public boolean matches(User user, String normalizedQuery) {
        String text = value.apply(user);
        return normalizedQuery.isEmpty()
                || (text != null && text.toLowerCase(Locale.ROOT).contains(normalizedQuery));
    }

    @Override
    public String toString() {
        return label;
    }
}
