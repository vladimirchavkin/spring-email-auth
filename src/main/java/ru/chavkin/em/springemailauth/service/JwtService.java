package ru.chavkin.em.springemailauth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import ru.chavkin.em.springemailauth.entity.User;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    private static final long TOKEN_VALIDITY_DURATION_MS = 1000 * 60 * 60 * 24; // 24 часа

    @Value("${jwt.secret}")
    private String jwtSecret;

    private final JwtParser jwtParser;

    public JwtService(@Value("${jwt.secret}") String jwtSecret) {
        this.jwtSecret = jwtSecret;
        this.jwtParser = Jwts.parser()
                .verifyWith(getSigningKey())
                .build();
    }

    /**
     * Извлекает email из JWT токена.
     *
     * @param token JWT токен
     * @return email пользователя
     * @throws io.jsonwebtoken.JwtException если токен некорректен
     */
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Генерирует JWT токен для пользователя.
     *
     * @param userDetails данные пользователя
     * @return сгенерированный токен
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        if (userDetails instanceof User customUserDetails) {
            claims.put("id", customUserDetails.getId());
            claims.put("email", customUserDetails.getEmail());
        }
        return generateToken(claims, userDetails);
    }

    /**
     * Проверяет валидность JWT токена.
     *
     * @param token       JWT токен
     * @param userDetails данные пользователя
     * @return true, если токен валиден
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            final String email = extractEmail(token);
            return email.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Извлекает конкретное значение из токена.
     *
     * @param token          JWT токен
     * @param claimsResolver функция для извлечения данных
     * @param <T>           тип возвращаемого значения
     * @return извлеченное значение
     * @throws io.jsonwebtoken.JwtException если токен некорректен
     */
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Генерирует JWT токен с дополнительными claims.
     *
     * @param extraClaims дополнительные данные
     * @param userDetails данные пользователя
     * @return сгенерированный токен
     */
    private String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .claims(extraClaims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + TOKEN_VALIDITY_DURATION_MS))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Проверяет, истек ли срок действия токена.
     *
     * @param token JWT токен
     * @return true, если токен истек
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Извлекает дату истечения срока действия токена.
     *
     * @param token JWT токен
     * @return дата истечения
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Извлекает все claims из токена.
     *
     * @param token JWT токен
     * @return объект Claims
     * @throws io.jsonwebtoken.JwtException если токен некорректен
     */
    private Claims extractAllClaims(String token) {
        return jwtParser.parseSignedClaims(token).getPayload();
    }

    /**
     * Возвращает ключ для подписи токена.
     *
     * @return ключ подписи
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = java.util.Base64.getDecoder().decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}