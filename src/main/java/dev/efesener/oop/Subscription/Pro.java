package dev.efesener.oop.Subscription;

public final class Pro implements Subscription {
    private static final PlanTerms TERMS = new PlanTerms("Pro", 19, 30);

    @Override
    public PlanTerms terms() {
        return TERMS;
    }
}
