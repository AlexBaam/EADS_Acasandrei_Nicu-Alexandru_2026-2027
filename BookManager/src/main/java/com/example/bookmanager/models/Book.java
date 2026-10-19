package com.example.bookmanager.models;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Book {
    private String id;
    private String title;
    private boolean available;

    public Book(String id, String title, boolean available){
        this.id=id;
        this.title=title;
        this.available=available;
    }
}
