package org.airtribe.AuthenticationAuthorization.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.airtribe.AuthenticationAuthorization.entity.User;

import java.util.Date;

public class JwtUtil {
    public static String generateToken(User user) {
        return Jwts.builder()
                .subject(user.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 8 * 60 * 60 * 1000 ))
                .claim("roles","ROLE_"+user.getRole())
                .signWith(SignatureAlgorithm.HS256, "belairtribebelairtribebelairtribebelairtribebelairtribebelairtribe")
                .compact();
    }

    public static Claims validateSignedToken(String jwtToken) {
        Claims claims = Jwts.parser()
                .setSigningKey("belairtribebelairtribebelairtribebelairtribebelairtribebelairtribe")
                .build().parseClaimsJws(jwtToken).getBody();
        System.out.println("Claims"+claims);
        return claims;
    }
}
