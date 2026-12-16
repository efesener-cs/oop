package dev.efesener.oop.Subscription;

public enum SubscriptionTier {
    BASE(new Base()),
    PLUS(new Plus()),
    PRO(new Pro()),
    ULTRA(new Ultra());

    private final Subscription subscription;

    SubscriptionTier(Subscription subscription) {
        this.subscription = subscription;
    }

    public Subscription subscription() {
        return subscription;
    }
}
