package com.studentportal.security;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;
@Component
public class JwtUtil {
    @Value("${app.jwt.secret}") private String secret;
    @Value("${app.jwt.expiration}") private long expiration;
    private Key key() { return Keys.hmacShaKeyFor(secret.getBytes()); }
    public String generate(UserDetails u) {
        return Jwts.builder().setSubject(u.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+expiration))
                .signWith(key(), SignatureAlgorithm.HS256).compact();
    }
    public String extractEmail(String t) {
        return Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(t).getBody().getSubject();
    }
    public boolean validate(String t, UserDetails u) {
        try {
            String e = extractEmail(t);
            Date exp = Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(t).getBody().getExpiration();
            return e.equals(u.getUsername()) && exp.after(new Date());
        } catch (Exception ex) { return false; }
    }
}
