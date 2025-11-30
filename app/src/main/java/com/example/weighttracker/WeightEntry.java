package com.example.weighttracker;

import java.util.Date;

public class WeightEntry {
    private int id;
    private int userId;
    private float weight;
    private Date date;
    private String notes;

    public WeightEntry() {
        this.notes = "";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public float getWeight() {
        return weight;
    }

    public void setWeight(float weight) {
        this.weight = weight;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getNotes() {
        return notes != null ? notes : "";
    }

    public void setNotes(String notes) {
        this.notes = notes != null ? notes : "";
    }

    public boolean hasNotes() {
        return notes != null && !notes.trim().isEmpty();
    }
}