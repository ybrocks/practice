package com.beyond.ordersystem.member.controller;

import com.beyond.ordersystem.member.dto.*;
import com.beyond.ordersystem.member.service.MemberService;
import com.beyond.ordersystem.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/member")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    // POST 회원가입
    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody @Valid MemberCreateDto dto) {
        memberService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body("OK");
    }

    // POST 로그인(JWT 발급)
    @PostMapping("/doLogin")
    public ResponseEntity<?> doLogin(@RequestBody @Valid MemberLoginDto dto) {
        TokenResponseDto tokenDto = memberService.login(dto);
        return ResponseEntity.status(HttpStatus.OK).body(tokenDto);
    }

    // GET 회원목록조회 (ADMIN)
    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> list() {
        List<MemberListDto> dtoList = memberService.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(dtoList);
    }

    // GET 회원상세조회 (ADMIN)
    @GetMapping("/detail/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> detail(@PathVariable Long id) {
        MemberDetailDto dto = memberService.findById(id);
        return ResponseEntity.status(HttpStatus.OK).body(dto);
    }

    // GET 내정보조회 (USER)
    @GetMapping("/myinfo")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<?> myinfo(@AuthenticationPrincipal CustomUserDetails principal) {
        String email = principal.getUsername();
        MemberMyInfoDto dto = memberService.findMyInfo(email);
        return ResponseEntity.status(HttpStatus.OK).body(dto);
    }
}
