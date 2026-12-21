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
        if (!isValidStartDate(start)) {
            throw new IllegalArgumentException("Choose a valid start date.");
        }
        if (paid.scale() > 2) {
            throw new IllegalArgumentException("Enter at most two decimal places.");
        }
        if (paid.compareTo(BigDecimal.ZERO) < 0 || paid.compareTo(plan.price()) > 0) {
            throw new IllegalArgumentException("Payment must be between zero and the fee.");
        }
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

    static boolean isValidStartDate(LocalDate date) {
        return date != null && date.getYear() >= 1 && date.getYear() <= 9998;
    }

    BigDecimal balance() {
        return plan.price().subtract(paid);
    }

    boolean isActive(LocalDate today) {
        return !today.isBefore(start) && !today.isAfter(getEnd());
    }

    String status(LocalDate today) {
        if (isActive(today)) return "Active";
        if (today.isBefore(start)) return "Upcoming";
        return "Expired";
    }
}
