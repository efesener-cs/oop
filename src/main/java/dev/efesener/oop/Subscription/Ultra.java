package dev.efesener.oop.Subscription;

public final class Ultra implements Subscription {
    private static final PlanTerms TERMS = new PlanTerms("Ultra", 39, 100);

    @Override
    public PlanTerms terms() {
        return TERMS;
    }
}
