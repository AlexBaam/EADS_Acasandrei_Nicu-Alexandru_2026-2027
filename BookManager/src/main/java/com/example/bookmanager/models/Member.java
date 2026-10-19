package com.example.bookmanager.models;

import com.example.bookmanager.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Member {
    private String id;
    private String name;
    private Role role;
    private int borrowedBooksCount;

    public Member(String id, String name, Role role, int borrowedBooksCount){
        this.id = id;
        this.name = name;
        this.role = role;
        this.borrowedBooksCount = borrowedBooksCount;
    }
}
