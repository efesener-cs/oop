package dev.efesener.oop;

import java.math.BigDecimal;
import java.time.LocalDate;

enum Plan {
    MONTHLY(1) {
        @Override
        BigDecimal price() {
            return MONTHLY_FEE;
        }
    },
    QUARTERLY(3) {
        @Override
        BigDecimal price() {
            BigDecimal fullPrice = MONTHLY_FEE.multiply(BigDecimal.valueOf(3));
            BigDecimal discount = fullPrice.multiply(new BigDecimal("0.10"));
            return fullPrice.subtract(discount);
        }
    },
    ANNUAL(12) {
        @Override
        BigDecimal price() {
            // Two of the twelve months are free.
            return MONTHLY_FEE.multiply(BigDecimal.valueOf(10));
        }
    };

    private static final BigDecimal MONTHLY_FEE = BigDecimal.valueOf(1000);
    private final int months;

    Plan(int months) {
        this.months = months;
    }

    abstract BigDecimal price();

    LocalDate endsOn(LocalDate start) {
        LocalDate renewalDate = start.plusMonths(months);
        return renewalDate.minusDays(1);
    }

    @Override
    public String toString() {
        return months == 1 ? "1 month" : months + " months";
    }
}
