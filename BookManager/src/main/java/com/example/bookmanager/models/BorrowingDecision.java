package com.example.bookmanager.models;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class BorrowingDecision {
    private boolean allowed = true;
    private String reason;
    private int borrowingPeriodDays = 14;

    public void reject(String reason) {
        this.allowed = false;
        this.reason = reason;
    }
}
