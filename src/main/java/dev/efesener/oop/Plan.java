package dev.efesener.oop;

import java.math.BigDecimal;
import java.time.LocalDate;

enum Plan {
    MONTHLY(1) {
        @Override BigDecimal price() { return MONTHLY_FEE; }
    },
    QUARTERLY(3) {
        @Override BigDecimal price() { return MONTHLY_FEE.multiply(new BigDecimal("2.70")); }
    },
    ANNUAL(12) {
        @Override BigDecimal price() { return MONTHLY_FEE.multiply(BigDecimal.TEN); }
    };

    private static final BigDecimal MONTHLY_FEE = new BigDecimal("1000");
    private final int months;

    Plan(int months) { this.months = months; }

    abstract BigDecimal price();

    LocalDate endsOn(LocalDate start) {
        return start.plusMonths(months).minusDays(1);
    }

    @Override public String toString() {
        return months == 1 ? "1 month" : months + " months";
    }
}
