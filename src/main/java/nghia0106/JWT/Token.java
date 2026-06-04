package nghia0106.JWT;

import java.security.Key;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

// import org.springframework.boot.security.oauth2.server.resource.autoconfigure.OAuth2ResourceServerProperties.Jwt;
// import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;

@Slf4j
@Component
public class Token {
  private final Key key;
  public Token(@Value("${secretKey}") String secretKey) {
    this.key = Keys.hmacShaKeyFor(secretKey.getBytes());
    log.warn(secretKey);
    System.out.println("SECRET = [" + secretKey + "]");
    System.out.println("LENGTH = " + secretKey.length());
  }
  public String generateToken(String username,String role,String id)
  {
    String token = Jwts.builder()
            .setSubject(username)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + 15 * 60 * 1000))
            .claim("role",role)
            .claim("accountId",id)
            .signWith(key)

            .compact();
    return token;
    // Payload payload = new Payload(jwtClaimsSet.toJSONObject());

    // JWSObject jwsObject = new JWSObject(header, payload);


  }
  public String generateRefreshToken(String username,String role,String id)
  {
    String rfToken=Jwts.builder()
            .setId(UUID.randomUUID().toString())
            .setSubject(username)
            .setIssuedAt(new Date())
            .setExpiration(new Date(
                    System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
            ))
            .claim("role",role)
            .claim("accountId",id)
            .signWith(key)
            .compact();
    return rfToken;
  }

  public Jws<Claims> verifyToken(String token) {
    try {
      Jws<Claims> claims=Jwts.parserBuilder()
              .setSigningKey(key)
              .build()
              .parseClaimsJws(token);
      log.info("Claims: {}", claims);
      return claims;


    } catch (Exception e) {
      e.printStackTrace();

      return null;
    }
  }
  public List<String> displayUser(HttpServletRequest request)
  {
    Cookie[] cookies=request.getCookies();
    String token = null;
    for(Cookie cookie:cookies)
    {
      if ("accessToken".equals(cookie.getName()))
        token=cookie.getValue();
      else token=null;
    }
    List<String> all=new ArrayList<>();
    String name= Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getSubject();
    String scope= Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().get("scope",String.class);
    all.add(name);
    all.add(scope);
    return all;
  }



  // public
}