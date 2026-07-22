package org.example.domain.loginandregister.Dto;

import lombok.Builder;

@Builder
public record UserDto(String id,
                      String username,
                      String password) {
}
