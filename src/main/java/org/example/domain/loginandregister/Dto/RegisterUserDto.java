package org.example.domain.loginandregister.Dto;

import lombok.Builder;

@Builder
public record RegisterUserDto(String username, String password) {
}
