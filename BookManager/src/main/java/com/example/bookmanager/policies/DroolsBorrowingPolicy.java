package com.example.bookmanager.policies;

import com.example.bookmanager.interfaces.BorrowingPolicy;
import com.example.bookmanager.models.Book;
import com.example.bookmanager.models.BorrowingDecision;
import com.example.bookmanager.models.Member;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "library.policy", havingValue = "drools")
public class DroolsBorrowingPolicy implements BorrowingPolicy {

    private final KieContainer kieContainer;

    public DroolsBorrowingPolicy(KieContainer kieContainer) {
        this.kieContainer = kieContainer;
    }

    public BorrowingDecision evaluateBorrowing(Member member, Book book) {
        KieSession kieSession = kieContainer.newKieSession();
        BorrowingDecision decision = new BorrowingDecision();

        try {
            kieSession.insert(member);
            if (book != null) {
                kieSession.insert(book);
            }
            kieSession.insert(decision);

            kieSession.fireAllRules();
        } finally {
            kieSession.dispose();
        }

        return decision;
    }

    @Override
    public boolean canBorrow(Member member) {
        return evaluateBorrowing(member, null).isAllowed();
    }
}