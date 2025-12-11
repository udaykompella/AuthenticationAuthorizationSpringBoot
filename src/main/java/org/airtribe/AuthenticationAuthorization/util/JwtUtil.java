package org.airtribe.AuthenticationAuthorization.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.SignatureException;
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
        try{
            Claims claims = Jwts.parser()
                    .setSigningKey("belairtribebelairtribebelairtribebelairtribebelairtribebelairtribe")
                    .build().parseClaimsJws(jwtToken).getBody();
            System.out.println("Claims"+claims);
            return claims;
        }catch (ExpiredJwtException e) {
            System.out.println("Token expired: " + e.getMessage());
            return null;
        } catch (UnsupportedJwtException e) {
            System.out.println("Unsupported JWT: " + e.getMessage());
            return null;
        } catch (MalformedJwtException e) {
            System.out.println("Malformed JWT: " + e.getMessage());
            return null;
        } catch (SecurityException e) {
            System.out.println("Invalid signature: " + e.getMessage());
            return null;
        } catch (SignatureException e) {
            System.out.println("Signature validation failed: " + e.getMessage());
            return null;
        } catch (IllegalArgumentException e) {
            System.out.println("Illegal argument: " + e.getMessage());
            return null;
        } catch (JwtException e) {
            System.out.println("General JWT error: " + e.getMessage());
            return null;
        }

    }
}
