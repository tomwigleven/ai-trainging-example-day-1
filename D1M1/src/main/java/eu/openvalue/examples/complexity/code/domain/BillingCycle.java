package eu.openvalue.examples.complexity.code.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BillingCycle {

    private final LocalDate startDate;
    private final LocalDate endDate;

    public BillingCycle(LocalDate startDate, LocalDate endDate) {
        this.startDate = startDate;
        this.endDate   = endDate;
    }

    public int totalDays() {
        return (int) ChronoUnit.DAYS.between(startDate, endDate);
    }

    public int remainingDays(LocalDate fromDate) {
        return (int) ChronoUnit.DAYS.between(fromDate, endDate);
    }

    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate()   { return endDate; }
}
