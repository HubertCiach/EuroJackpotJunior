package org.example.domain.loginandregister.Dto;

import lombok.Builder;

@Builder
public record RegistrationResultDto(String id, boolean created, String username) {
}
