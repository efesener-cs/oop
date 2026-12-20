package dev.efesener.oop;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

final class Member extends Person {
    private final Plan plan;
    private final LocalDate start;
    private final BigDecimal paid;
    private final UUID trainerId;

    Member(UUID id, String name, String phone, Plan plan, LocalDate start,
           BigDecimal paid, UUID trainerId) {
        super(id, name, phone);
        if (start == null || start.getYear() < 1 || start.getYear() > 9998)
            throw new IllegalArgumentException("Choose a valid start date.");
        if (paid.scale() > 2 || paid.signum() < 0 || paid.compareTo(plan.price()) > 0)
            throw new IllegalArgumentException("Payment must be between zero and the fee, with at most two decimals.");
        this.plan = plan;
        this.start = start;
        this.paid = paid;
        this.trainerId = trainerId;
    }

    Plan getPlan() { return plan; }
    LocalDate getStart() { return start; }
    LocalDate getEnd() { return plan.endsOn(start); }
    UUID getTrainerId() { return trainerId; }
    BigDecimal getPaid() { return paid; }
    BigDecimal balance() { return plan.price().subtract(paid); }

    String status(LocalDate today) {
        if (today.isBefore(start)) return "Upcoming";
        return today.isAfter(getEnd()) ? "Expired" : "Active";
    }
}
