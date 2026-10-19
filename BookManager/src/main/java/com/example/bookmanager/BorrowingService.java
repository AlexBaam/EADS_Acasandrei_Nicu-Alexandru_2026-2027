package com.example.bookmanager;

import com.example.bookmanager.interfaces.BorrowingPolicy;
import com.example.bookmanager.models.Book;
import com.example.bookmanager.models.Member;
import com.example.bookmanager.repository.BookRepository;
import com.example.bookmanager.repository.MemberRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class BorrowingService {
    private final BorrowingPolicy policy;
    private final MemberRepository memberRepo;
    private final BookRepository bookRepo;
    private final ApplicationEventPublisher publisher;

    public BorrowingService(BorrowingPolicy policy, MemberRepository memberRepo,
                            BookRepository bookRepo, ApplicationEventPublisher publisher) {
        this.policy = policy;
        this.memberRepo = memberRepo;
        this.bookRepo = bookRepo;
        this.publisher = publisher;
    }

    public void borrowBook(String memberId, String bookId) {
        Member member = memberRepo.findById(memberId);
        Book book = bookRepo.findById(bookId);

        book.setAvailable(false);
        member.setBorrowedBooksCount(member.getBorrowedBooksCount() + 1);

        bookRepo.add(book);
        memberRepo.add(member);

        if (member.getBorrowedBooksCount() > 3) {
            publisher.publishEvent(new ExcessiveBorrowingEvent(member.getId(), member.getBorrowedBooksCount()));
        }
    }

    public void returnBook(String memberId, String bookId) {
        Member member = memberRepo.findById(memberId);
        Book book = bookRepo.findById(bookId);

        book.setAvailable(true);
        member.setBorrowedBooksCount(member.getBorrowedBooksCount() - 1);

        bookRepo.add(book);
        memberRepo.add(member);
    }
}