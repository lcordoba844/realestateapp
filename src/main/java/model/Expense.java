package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

public class Expense {

    private Integer id;
    private Property property;
    private Task task;
    private String description;
    private ExpenseCategory category;
    private BigDecimal amount;
    private YearMonth period;
    private LocalDate date;
    private ChargedTo chargedTo;
    private boolean active = true;

    public Expense() {
    }

    public Expense(Integer id, Property property, Task task, String description,
                   ExpenseCategory category, BigDecimal amount, YearMonth period,
                   LocalDate date, ChargedTo chargedTo, boolean active) {
        this.id = id;
        this.property = property;
        this.task = task;
        this.description = description;
        this.category = category;
        this.amount = amount;
        this.period = period;
        this.date = date;
        this.chargedTo = chargedTo;
        this.active = active;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Property getProperty() {
        return property;
    }

    public void setProperty(Property property) {
        this.property = property;
    }

    public Task getTask() {
        return task;
    }

    public void setTask(Task task) {
        this.task = task;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ExpenseCategory getCategory() {
        return category;
    }

    public void setCategory(ExpenseCategory category) {
        this.category = category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public YearMonth getPeriod() {
        return period;
    }

    public void setPeriod(YearMonth period) {
        this.period = period;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public ChargedTo getChargedTo() {
        return chargedTo;
    }

    public void setChargedTo(ChargedTo chargedTo) {
        this.chargedTo = chargedTo;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}