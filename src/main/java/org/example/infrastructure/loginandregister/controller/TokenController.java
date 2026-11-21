package org.example.infrastructure.loginandregister.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.infrastructure.loginandregister.controller.dto.JwtResponseDto;
import org.example.infrastructure.loginandregister.controller.dto.LoginRequestDto;
import org.example.infrastructure.security.JwtAuthenticator.JwtAuthenticatorFacade;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class TokenController {

    private final JwtAuthenticatorFacade jwtAuthenticatorFacade;

    @PostMapping("/api/auth/token")
    public ResponseEntity<JwtResponseDto> authenticateAndGenerateToken(@Valid @RequestBody LoginRequestDto loginRequestDto) {
        final JwtResponseDto jwtResponseDto = jwtAuthenticatorFacade.authenticateAndGenerateToken(loginRequestDto);
        return ResponseEntity.ok(jwtResponseDto);
    }
}
