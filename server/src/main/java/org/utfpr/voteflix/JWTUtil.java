package org.utfpr.voteflix;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JWTUtil {
    private static final String SECRET_KEY = "NotSoSecretKeyVoteFlix2025-ButGoodEnoughForThisKindOfThing";
    private static final Key key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    /**
     * Generates a JWT token for a user with username and id
     * 
     * @param username The username
     * @param userId The user's ID
     * @return JWT token as a String
     */
    public static String generateToken(String username, int userId) {
        String funcao = username == "admin" ? "admin" : "user";

        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("id", userId);
        claims.put("funcao", funcao);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Validates a JWT token and returns the claims if valid
     * 
     * @param token The JWT token to validate
     * @return Claims object containing the token data
     * @throws Exception if the token is invalid or expired
     */
    public static Claims validateToken(String token) throws Exception {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            throw new Exception("Token inválido ou expirado: " + e.getMessage());
        }
    }

    /**
     * Extracts the username from a token
     * 
     * @param token The JWT token
     * @return The username
     * @throws Exception if the token is invalid
     */
    public static String getUsernameFromToken(String token) throws Exception {
        Claims claims = validateToken(token);
        return claims.get("username", String.class);
    }

    /**
     * Extracts the user ID from a token
     * 
     * @param token The JWT token
     * @return The user ID
     * @throws Exception if the token is invalid
     */
    public static int getUserIdFromToken(String token) throws Exception {
        Claims claims = validateToken(token);
        return claims.get("id", Integer.class);
    }

    /**
     * Checks if a token is expired
     * 
     * @param token The JWT token
     * @return true if the token is expired, false otherwise
     */
    public static boolean isTokenExpired(String token) {
        try {
            Claims claims = validateToken(token);
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}
