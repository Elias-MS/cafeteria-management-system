package com.cafeteria.mobile.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "meal_records")
public class MealRecord {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String mealType;
    public String date;

    public MealRecord(String mealType, String date) {
        this.mealType = mealType;
        this.date = date;
    }
}
