package com.example.sqlidemo;

public class User {
    public int id;
    public String username, fullName, role;

    public User(int id, String username, String fullName, String role) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }
}
