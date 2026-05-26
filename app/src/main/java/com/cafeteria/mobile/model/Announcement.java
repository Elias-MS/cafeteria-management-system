package com.cafeteria.mobile.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "announcements")
public class Announcement {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public String body;
    public String date;

    public Announcement(String title, String body, String date) {
        this.title = title;
        this.body = body;
        this.date = date;
    }
}
