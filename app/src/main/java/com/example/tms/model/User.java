package com.example.tms.model;

public class User {
    private String userId;
    private String fullName;
    private String email;
    private String role;
    private String department;
    private String phoneNumber;

    public User() {}

    public User(String userId, String fullName, String email, String role, String department, String phoneNumber) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.department = department;
        this.phoneNumber = phoneNumber;
    }

    public String getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getDepartment() { return department; }
    public String getPhoneNumber() { return phoneNumber; }
}
