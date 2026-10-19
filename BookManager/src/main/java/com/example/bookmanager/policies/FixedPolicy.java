package com.example.bookmanager.policies;

import com.example.bookmanager.interfaces.BorrowingPolicy;
import com.example.bookmanager.models.Member;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "library.policy", havingValue = "fixed", matchIfMissing = true)
public class FixedPolicy implements BorrowingPolicy {
    private static final int LIMIT = 3;

    @Override
    public boolean canBorrow(Member member){
        return member.getBorrowedBooksCount() < LIMIT;
    }
}
