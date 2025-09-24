package com.example.employeemanagementproject.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.employeemanagementproject.data.entity.User;

import java.util.List;

@Dao
public interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    User authenticate(String username, String password);

    @Query("SELECT * FROM users WHERE role = 'employee'")
    List<User> getAllEmployees();

    @Query("SELECT * FROM users WHERE username = :username")
    User getUserByUsername(String username);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(User user);

    @Update
    void update(User user);

    @Delete
    void delete(User user);

    @Query("SELECT COUNT(*) FROM users WHERE role = 'admin'")
    int getAdminCount();

    @Query("SELECT * FROM users WHERE role = :role")
    List<User> getUsersByRole(String role);
} 