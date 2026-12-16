package dev.efesener.oop.User;

import dev.efesener.oop.Subscription.Subscription;
import dev.efesener.oop.Subscription.SubscriptionTier;

public record User(String id, String username, SubscriptionTier tier) {
    public Subscription subscription() {
        return tier.subscription();
    }
}
