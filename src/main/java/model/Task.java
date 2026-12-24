package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Task {

    private Integer id;
    private Property property;
    private String title;
    private String description;
    private TaskStatus status;
    private BigDecimal cost;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private boolean active = true;

    public Task() {
    }

    public Task(Integer id, Property property, String title, String description,
                TaskStatus status, BigDecimal cost, LocalDateTime createdAt,
                LocalDateTime completedAt, boolean active) {
        this.id = id;
        this.property = property;
        this.title = title;
        this.description = description;
        this.status = status;
        this.cost = cost;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}