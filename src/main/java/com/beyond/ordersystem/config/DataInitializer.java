package com.beyond.ordersystem.config;

import com.beyond.ordersystem.member.domain.Member;
import com.beyond.ordersystem.member.domain.Role;
import com.beyond.ordersystem.member.repository.MemberRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        ensureMember("admin", "admin@naver.com", "12341234", Role.ADMIN);
        ensureMember("test", "test@naver.com", "12341234", Role.USER);
    }

    private void ensureMember(String name, String email, String rawPassword, Role role) {
        memberRepository.findByEmail(email).ifPresentOrElse(
                m -> {
                },
                () -> {
                    Member member = Member.builder()
                            .name(name)
                            .email(email)
                            .password(passwordEncoder.encode(rawPassword))
                            .role(role)
                            .build();
                    memberRepository.save(member);
                }
        );
    }
}
