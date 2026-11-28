package com.example.caffeto.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Genera los tokens JWT que entrega el endpoint /api/auth/login. */
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final long minutos;

    public JwtService(JwtEncoder jwtEncoder, @Value("${app.jwt.expiracion-minutos}") long minutos) {
        this.jwtEncoder = jwtEncoder;
        this.minutos = minutos;
    }

    public long getMinutosDeVigencia() {
        return minutos;
    }

    public String generarToken(Authentication auth) {
        Instant ahora = Instant.now();
        // "ROLE_ADMIN" -> "ADMIN"
        List<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.replaceFirst("^ROLE_", ""))
                .toList();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("don-caffeto")
                .issuedAt(ahora)
                .expiresAt(ahora.plus(minutos, ChronoUnit.MINUTES))
                .subject(auth.getName())
                .claim("roles", roles)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
