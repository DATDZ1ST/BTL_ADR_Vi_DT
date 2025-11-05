package com.example.btl_adr_vi_dt.model;

public class User {
    public String uid;
    public String name;
    public String email;
    public long balance;

    public User() {
        // Required empty constructor for Firebase
    }

    public User(String uid, String name, String email, long balance) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.balance = balance;
    }
}
