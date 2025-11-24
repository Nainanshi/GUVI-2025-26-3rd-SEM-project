package com.financeapp.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MonthlySummary {
    private LocalDate month; // first day of month
    private BigDecimal totalSavings = BigDecimal.ZERO;
    private BigDecimal totalExpenditure = BigDecimal.ZERO;

    public MonthlySummary() {}

    public MonthlySummary(LocalDate month, BigDecimal totalSavings, BigDecimal totalExpenditure) {
        this.month = month;
        this.totalSavings = totalSavings != null ? totalSavings : BigDecimal.ZERO;
        this.totalExpenditure = totalExpenditure != null ? totalExpenditure : BigDecimal.ZERO;
    }

    public LocalDate getMonth() { return month; }
    public void setMonth(LocalDate month) { this.month = month; }

    public BigDecimal getTotalSavings() { return totalSavings; }
    public void setTotalSavings(BigDecimal totalSavings) { this.totalSavings = totalSavings; }

    public BigDecimal getTotalExpenditure() { return totalExpenditure; }
    public void setTotalExpenditure(BigDecimal totalExpenditure) { this.totalExpenditure = totalExpenditure; }

    public java.math.BigDecimal getNet() {
        return totalSavings.subtract(totalExpenditure);
    }
}