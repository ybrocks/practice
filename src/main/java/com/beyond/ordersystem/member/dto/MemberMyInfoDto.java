package com.beyond.ordersystem.member.dto;

import com.beyond.ordersystem.member.domain.Member;
import com.beyond.ordersystem.member.domain.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class MemberMyInfoDto {
    private Long id;
    private String name;
    private String email;
    private Role role;

    public static MemberMyInfoDto fromEntity(Member member) {
        return MemberMyInfoDto.builder()
                .id(member.getId())
                .name(member.getName())
                .email(member.getEmail())
                .role(member.getRole())
                .build();
    }
}
