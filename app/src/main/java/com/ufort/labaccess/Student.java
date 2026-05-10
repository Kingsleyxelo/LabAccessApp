package com.ufort.labaccess;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;
@Entity(tableName = "students")
public class Student {

    @PrimaryKey
    @NonNull
    private String studentNumber;

    private String studentName;
    private boolean accessAllowed;

    // Constructor
    public Student(@NonNull String studentNumber, String studentName, boolean accessAllowed) {
        this.studentNumber = studentNumber;
        this.studentName = studentName;
        this.accessAllowed = accessAllowed;
    }

    // Getters and Setters
    @NonNull
    public String getStudentNumber() {
        return studentNumber;
    }

    public void setStudentNumber(@NonNull String studentNumber) {
        this.studentNumber = studentNumber;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public boolean isAccessAllowed() {
        return accessAllowed;
    }

    public void setAccessAllowed(boolean accessAllowed) {
        this.accessAllowed = accessAllowed;
    }
}
