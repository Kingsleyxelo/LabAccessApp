package com.ufort.labaccess;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface StudentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertStudent(Student student);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(Student... students);

    @Query("SELECT * FROM students WHERE studentNumber = :studentNumber LIMIT 1")
    Student findByStudentNumber(String studentNumber);

    @Query("SELECT COUNT(*) FROM students")
    int getStudentCount();

    @Query("DELETE FROM students")
    void deleteAll();
}
