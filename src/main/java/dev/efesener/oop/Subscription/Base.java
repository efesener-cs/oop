package dev.efesener.oop.Subscription;

public final class Base implements Subscription {
    private static final PlanTerms TERMS = new PlanTerms("Base", 0, 2);

    @Override
    public PlanTerms terms() {
        return TERMS;
    }
}
