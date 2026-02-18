package com.example.demo.model;


import java.time.LocalDate;

public class Expense {
    private int id;
    private int userId;
    private LocalDate date;
    private String category;
    private double amount;
    private String note;

    public Expense(int id, int userId, LocalDate date, String category, double amount, String note) {
        this.id = id; this.userId = userId; this.date = date;
        this.category = category; this.amount = amount; this.note = note;
    }

    public Expense(int userId, LocalDate date, String category, double amount, String note) {
        this(0, userId, date, category, amount, note);
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public LocalDate getDate() { return date; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getNote() { return note; }

    @Override
    public String toString() {
        return date + " | " + category + " | ₹" + amount + " | " + (note == null ? "" : note);
    }
}
