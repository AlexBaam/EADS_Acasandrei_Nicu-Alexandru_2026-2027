package com.example.bookmanager;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class BorrowEventListener {
    @EventListener
    public void handleExcessiveBorrowing(ExcessiveBorrowingEvent event) {
        System.out.println("Member " + event.memberId() + " has borrowed " + event.count() + " books.");
    }
}
