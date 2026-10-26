package com.example.bookmanager.repository;

import com.example.bookmanager.enums.MemberRole;
import com.example.bookmanager.models.Member;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

@Repository
public class MemberRepository {
    private final Map<String, Member> members = new HashMap<>();

    @PostConstruct
    public void init() {
        members.put("M1", new Member("M1", "Alice", MemberRole.STUDENT, 0));
        members.put("M2", new Member("M2", "Bob", MemberRole.PREMIUM, 2));
    }

    public Member findById(String id) { return members.get(id); }
    public void add(Member member) { members.put(member.getId(), member); }
}