package com.example.expense.tracker;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Expense
{
    private Long id;
        private String title;
        private BigDecimal amount;
        private Category category;
        private LocalDate date;

    public Expense()
    {

    }
    public Expense(Long id, String title,BigDecimal amount,Category category, LocalDate date  )

    {
    this.id=id;
    this.title=title;
    this.amount=amount;
    this.category=category;
    this.date =date;

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}


