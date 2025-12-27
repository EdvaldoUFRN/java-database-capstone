package com.project.back_end.services;

import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

@Component
public class TokenService {

    @Value("${jwt.secret}")
    private String secret;

    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    @Autowired
    public TokenService(AdminRepository adminRepository,
                        DoctorRepository doctorRepository,
                        PatientRepository patientRepository) {
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    // 3. Recuperar a chave de assinatura
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // 4. Gerar Token (Subject: email/username, Id, Role)
    public String generateToken(String identifier, String id, String role) {
        long expirationTime = 1000 * 60 * 60 * 24 * 7; // 7 dias em milissegundos

        return Jwts.builder()
                .setSubject(identifier)
                .claim("id", id)
                .claim("role", role)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // 5. Extrair e-mail/identificador do Subject
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Extrair ID customizado (extraído via claims)
    public String extractId(String token) {
        final Claims claims = extractAllClaims(token);
        return claims.get("id", String.class);
    }

    // 6. Validar Token conforme o tipo de usuário
    public boolean validateToken(String token, String userType) {
        try {
            String identifier = extractEmail(token);
            if (identifier == null || isTokenExpired(token)) return false;

            return switch (userType.toUpperCase()) {
                case "ADMIN" -> adminRepository.findByUsername(identifier) != null;
                case "DOCTOR" -> doctorRepository.findByEmail(identifier) != null;
                case "PATIENT" -> patientRepository.findByEmail(identifier) != null;
                default -> false;
            };
        } catch (Exception e) {
            return false;
        }
    }

    // --- Métodos Auxiliares de Parsing ---

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }
}