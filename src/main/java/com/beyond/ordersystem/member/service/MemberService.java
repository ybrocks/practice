package com.beyond.ordersystem.member.service;

import com.beyond.ordersystem.member.domain.Member;
import com.beyond.ordersystem.member.domain.Role;
import com.beyond.ordersystem.member.dto.*;
import com.beyond.ordersystem.member.repository.MemberRepository;
import com.beyond.ordersystem.security.JwtTokenProvider;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    // 1) 회원가입
    public void create(MemberCreateDto dto) {
        memberRepository.findByEmail(dto.getEmail()).ifPresent(m -> {
            throw new IllegalArgumentException("email already exists");
        });

        Member member = Member.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(Role.USER)
                .build();

        memberRepository.save(member);
    }

    // 2) 로그인 (JWT 발급)
    @Transactional(readOnly = true)
    public TokenResponseDto login(MemberLoginDto dto) {
        Member member = memberRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new EntityNotFoundException("member not found"));

        if (!passwordEncoder.matches(dto.getPassword(), member.getPassword())) {
            throw new IllegalArgumentException("invalid credentials");
        }

        String token = jwtTokenProvider.createToken(member.getEmail(), member.getRole());
        return TokenResponseDto.builder()
                .accessToken(token)
                .role(member.getRole().name())
                .build();
    }

    // 3) 회원목록조회(ADMIN)
    @Transactional(readOnly = true)
    public List<MemberListDto> findAll() {
        return memberRepository.findAll().stream()
                .map(MemberListDto::fromEntity)
                .toList();
    }

    // 4) 회원상세조회(ADMIN)
    @Transactional(readOnly = true)
    public MemberDetailDto findById(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("member not found"));
        return MemberDetailDto.fromEntity(member);
    }

    // 5) 내정보조회(USER)
    @Transactional(readOnly = true)
    public MemberMyInfoDto findMyInfo(String email) {
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("member not found"));
        return MemberMyInfoDto.fromEntity(member);
    }
}
