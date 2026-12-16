package dev.efesener.oop.Subscription;

public final class Plus implements Subscription {
    private static final PlanTerms TERMS = new PlanTerms("Plus", 9, 10);

    @Override
    public PlanTerms terms() {
        return TERMS;
    }
}
