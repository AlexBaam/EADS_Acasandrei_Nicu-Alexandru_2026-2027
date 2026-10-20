package com.example.bookmanager;

import com.example.bookmanager.exceptions.BorrowingException;
import com.example.bookmanager.interfaces.BorrowingPolicy;
import com.example.bookmanager.models.Book;
import com.example.bookmanager.models.Member;
import com.example.bookmanager.repository.BookRepository;
import com.example.bookmanager.repository.MemberRepository;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LibraryAspects {

    private final MemberRepository memberRepo;
    private final BookRepository bookRepo;
    private final BorrowingPolicy policy;

    public LibraryAspects(MemberRepository memberRepo, BookRepository bookRepo, BorrowingPolicy policy) {
        this.memberRepo = memberRepo;
        this.bookRepo = bookRepo;
        this.policy = policy;
    }

    @Around("execution(* com.example.bookmanager.BorrowingService.borrowBook(..)) || " +
            "execution(* com.example.bookmanager.BorrowingService.returnBook(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object[] args = joinPoint.getArgs();
        String memberId = (String) args[0];
        String bookId = (String) args[1];

        try {
            Object proceed = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - start;
            System.out.printf("Method [%s] - Member: %s, Book: %s executed in %dms%n",
                    joinPoint.getSignature().getName(), memberId, bookId, executionTime);
            return proceed;
        } catch (Throwable ex) {
            System.err.printf("Operation [%s] failed: %s%n",
                    joinPoint.getSignature().getName(), ex.getMessage());
            throw ex;
        }
    }

    @Before("execution(* com.example.bookmanager.BorrowingService.borrowBook(..)) && args(memberId, bookId)")
    public void validateBorrowing(String memberId, String bookId) {
        Member member = memberRepo.findById(memberId);
        Book book = bookRepo.findById(bookId);

        if((member == null)||(book == null))
        {
            throw new BorrowingException("Member or book not found!");
        }

        if (!book.isAvailable()) {
            throw new BorrowingException("Book is currently unavailable");
        }
        if (!policy.canBorrow(member)) {
            throw new BorrowingException("Member has exceeded their borrowing limit");
        }
    }

    @AfterThrowing(pointcut = "execution(* com.example.bookmanager.BorrowingService.*(..))", throwing = "ex")
    public void logExceptions(JoinPoint joinPoint, Throwable ex) {
        System.err.printf("Operation [%s] failed: %s%n", joinPoint.getSignature().getName(), ex.getMessage());
    }
}