package com.example.bookmanager.policies;

import com.example.bookmanager.interfaces.BorrowingPolicy;
import com.example.bookmanager.models.Member;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "library.policy", havingValue = "role")
public class RolePolicy implements BorrowingPolicy {
    @Override
    public boolean canBorrow(Member member) {
        int limit = switch (member.getRole()){
            case PREMIUM -> 5;
            case REGULAR -> 3;
            case STUDENT -> 4;
        };
        return member.getBorrowedBooksCount() < limit;
    }
}
