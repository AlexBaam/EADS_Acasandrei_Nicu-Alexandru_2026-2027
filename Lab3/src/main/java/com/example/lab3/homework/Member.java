package com.example.lab3.homework;

import java.util.ArrayList;
import java.util.List;

public class Member {
    private String id;
    private String name;
    private MemberRole role;
    private List<String> borrowedBookIds = new ArrayList<>();

    // Constructors, Getters, and Setters
    public Member(String id, String name, MemberRole role) {
        this.id = id; this.name = name; this.role = role;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public MemberRole getRole() { return role; }
    public List<String> getBorrowedBookIds() { return borrowedBookIds; }
}
