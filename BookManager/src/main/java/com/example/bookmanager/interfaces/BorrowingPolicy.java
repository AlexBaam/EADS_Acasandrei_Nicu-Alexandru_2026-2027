package com.example.bookmanager.interfaces;

import com.example.bookmanager.models.Member;

public interface BorrowingPolicy {
    boolean canBorrow(Member member);
}
