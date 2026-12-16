package com.example.tayloriancampushub.models;

public class User {
    private final int userId;
    private final String fullName,email,role,accountStatus;
    public User(int userId,String fullName,String email,String role,String accountStatus){this.userId=userId;this.fullName=fullName;this.email=email;this.role=role;this.accountStatus=accountStatus;}
    public int getUserId(){return userId;} public String getFullName(){return fullName;} public String getEmail(){return email;} public String getRole(){return role;} public String getAccountStatus(){return accountStatus;}
}


