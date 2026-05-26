package com.cafeteria.mobile.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Cached student credentials stored locally in Room for offline login support.
 * The password is stored as a SHA-256 hash for security.
 */
@Entity(tableName = "cached_students")
public class CachedStudent {

    @PrimaryKey
    public int studentId;

    public String studentName;
    public String department;
    public String studentType;
    public String photo;
    public String accountStatus;

    /** SHA-256 hash of the student's password. Never stored as plain text. */
    public String passwordHash;

    public CachedStudent(int studentId, String studentName, String department,
                          String studentType, String photo, String accountStatus,
                          String passwordHash) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.studentType = studentType;
        this.photo = photo;
        this.accountStatus = accountStatus;
        this.passwordHash = passwordHash;
    }
}
