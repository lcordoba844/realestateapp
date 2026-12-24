package model;

import java.math.BigDecimal;
import java.time.YearMonth;

public class RentalRate {
    private Integer id;
    private Rental rental;
    private YearMonth effectivePeriod;
    private BigDecimal monthlyRent;
    private boolean active = true;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Rental getRental() {
        return rental;
    }

    public void setRental(Rental rental) {
        this.rental = rental;
    }

    public YearMonth getEffectivePeriod() {
        return effectivePeriod;
    }

    public void setEffectivePeriod(YearMonth effectivePeriod) {
        this.effectivePeriod = effectivePeriod;
    }

    public BigDecimal getMonthlyRent() {
        return monthlyRent;
    }

    public void setMonthlyRent(BigDecimal monthlyRent) {
        this.monthlyRent = monthlyRent;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
