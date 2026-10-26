package com.example.bookmanager.models;

import com.example.bookmanager.enums.BookGenre;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Book {
    private String id;
    private String title;
    private boolean available;
    private BookGenre bookGenre;

    public Book(String id, String title, boolean available, BookGenre bookGenre){
        this.id=id;
        this.title=title;
        this.available=available;
        this.bookGenre = bookGenre;
    }
}
