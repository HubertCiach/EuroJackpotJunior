package org.example.infrastructure.security.JwtAuthenticator;

import org.springframework.context.annotation.Configuration;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.springframework.context.annotation.Bean;

@Configuration
public class JwtConfiguration {

    @Bean
    public Algorithm jwtAlgorithm(JwtConfigurationProperties properties) {
        return Algorithm.HMAC256(properties.secret());
    }

    @Bean
    public JWTVerifier jwtVerifier(
            Algorithm jwtAlgorithm,
            JwtConfigurationProperties properties
    ) {
        return JWT.require(jwtAlgorithm)
                .withIssuer(properties.issuer())
                .build();
    }
}
