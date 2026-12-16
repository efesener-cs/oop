package dev.efesener.oop.Subscription;

public sealed interface Subscription permits Base, Plus, Pro, Ultra {
    PlanTerms terms();
}
