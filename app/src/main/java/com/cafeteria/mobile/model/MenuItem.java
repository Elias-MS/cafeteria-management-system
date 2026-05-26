package com.cafeteria.mobile.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

@Entity(tableName = "menu_table")
public class MenuItem {
    
    @PrimaryKey(autoGenerate = true)
    private int id;

    @SerializedName("day")
    private String day;
    
    @SerializedName("type")
    private String type;
    
    @SerializedName("photo")
    private String photo;
    
    @SerializedName("desc")
    private String desc;
    
    @SerializedName("time")
    private String time;

    public MenuItem(String day, String type, String photo, String desc, String time) {
        this.day = day;
        this.type = type;
        this.photo = photo;
        this.desc = desc;
        this.time = time;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDay() { return day; }
    public String getType() { return type; }
    public String getPhoto() { return photo; }
    public String getDesc() { return desc; }
    public String getTime() { return time; }
}
