package com.example.demo.security;

import com.example.demo.model.Role;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class JwtUtil {
  private final Key key;
  private final long expMs;
  public JwtUtil(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-ms}") long expMs){
    this.key = Keys.hmacShaKeyFor(secret.getBytes());
    this.expMs = expMs;
  }
  public String generate(String username, Set<Role> roles){
    Map<String,Object> claims = Map.of("roles", roles.stream().map(Enum::name).collect(Collectors.toList()));
    Date now=new Date(); Date exp=new Date(now.getTime()+expMs);
    return Jwts.builder().setClaims(claims).setSubject(username).setIssuedAt(now).setExpiration(exp)
        .signWith(key, SignatureAlgorithm.HS256).compact();
  }
  public Claims parse(String token){ return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody(); }
}
