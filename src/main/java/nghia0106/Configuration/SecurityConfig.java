package nghia0106.Configuration;

import java.io.IOException;
import java.util.List;

import javax.crypto.spec.SecretKeySpec;

import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.payos.PayOS;
//import vn.payos.type.PaymentData;
//import vn.payos.type.CheckoutResponseData;
//import vn.payos.type.ItemData;
//import vn.payos.type.WebhookData;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import nghia0106.JWT.Token;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
@Slf4j
@EnableMethodSecurity
@Configuration
public class SecurityConfig {
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Cho phép mọi port localhost (Live Server 5500, 5501, ...)
        config.setAllowedOriginPatterns(List.of(
                "http://localhost:*",
                "http://127.0.0.1:*",
                "https://nghia010623a.github.io",
                "https://fe-pearl-tau.vercel.app"
        ));

        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS","PATCH"));

        // Cho phép tất cả các header để tránh thiếu sót (ngrok-skip-browser-warning, v.v.)
        config.setAllowedHeaders(List.of("*"));

        config.setAllowCredentials(true); // Cho phép gửi Cookie hoặc Auth Header

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthoritiesClaimName("role");
        grantedAuthoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        // Ép Spring lấy Principal từ claim "sub" (Subject)
        converter.setPrincipalClaimName("sub");
        converter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
        return converter;
    }

    //dùng để xem những url nào cần phải xác thực mới được request
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        String url = "api";

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, url + "/postdl").permitAll()
                        .requestMatchers(HttpMethod.POST, url + "/refresh").permitAll()
                        .requestMatchers(HttpMethod.POST, url + "/email").permitAll()
                        .requestMatchers(HttpMethod.GET, url + "/logout").permitAll()
                        .requestMatchers(HttpMethod.GET, url + "/captcha").permitAll()
                        .requestMatchers(HttpMethod.GET, url + "/readText").permitAll()
                        .requestMatchers(HttpMethod.POST, url + "/regist").permitAll()
                        .requestMatchers(HttpMethod.POST, url + "/checkLogin").permitAll()
                        .requestMatchers(HttpMethod.POST, url + "/forgot-password").permitAll()
                        .requestMatchers(HttpMethod.POST, url + "/verify-reset-code").permitAll()
                        .requestMatchers(HttpMethod.POST, url + "/reset-password").permitAll()
                        .requestMatchers("/nghiaws").permitAll()
                        .requestMatchers("/getkey").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/users/products").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/users/products/*/reviews").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/users/products/*").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/users/ai/chat").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/users/ai/refresh-catalog").permitAll()

//                                .requestMatchers(HttpMethod.GET, "/api/users/sendMessage").permitAll()


                        .requestMatchers("/userImages/**").permitAll()
                        .requestMatchers("/uploads/**").permitAll()
                        .requestMatchers("/booking/flashsaleSingletonAdvance", "/booking/flashsaleSingletonNormal", "/booking/flashsalePrototype").permitAll()
                        .requestMatchers("/", "/*.png", "/*.jpg", "/*.jpeg", "/*.gif", "/*.webp", "/static/**", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/api/payment/webhook", "/api/payment/createQrCode").permitAll()
                        .requestMatchers("/nghiaws/**", "/error", "/test/displayUser").permitAll()
                        .requestMatchers(HttpMethod.POST, "/test/readText").permitAll()
                        .requestMatchers(HttpMethod.GET, url + "/findAll").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
//                .sessionManagement(session -> session
//                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED) // Chỉ tạo session khi cần
//                )
                // CẤU HÌNH LẠI OAUTH2 RESOURCE SERVER TẠI ĐÂY
                .oauth2ResourceServer(oauth -> oauth
                        // 1. Chỉ cho Spring biết cách lấy Token từ Cookie

                        .bearerTokenResolver(request -> {
                            if (request.getRequestURI().contains("/api/loginGoogle")) {
                                return null;
                            }
                            Cookie[] cookies = request.getCookies();
                            if (cookies != null) {
                                for (Cookie cookie : cookies) {
                                    if ("accessToken".equals(cookie.getName())) {
                                        log.warn(cookie.getValue());
                                        return cookie.getValue();
                                    }
                                }
                            }
                            // Fallback: Vẫn cho phép lấy từ Header Authorization mặc định
                            String header = request.getHeader("Authorization");
                            if (header != null && header.startsWith("Bearer ")) {
                                return header.substring(7);
                            }
                            return null;
                        })
                        // 2. Cấu hình Decoder và Converter
                        .jwt(jwt -> jwt
                                .decoder(jwtDecoder())
                                .jwtAuthenticationConverter(jwtAuthenticationConverter()) // Gắn bean converter của bạn vào đây!
                        )

                )

                .oauth2Login(oauth -> oauth
                        .defaultSuccessUrl("/api/loginGoogle", true)
                );

        return http.build();
    }

   @Bean("jwtDecoder")
    public JwtDecoder jwtDecoder()
   {//jwtdecoder la 1 interface return jwt chua claims
    byte[] keyBytes = ".1b5L8tEO?i2\"d7BSxyG3qTah.;H;wk)".getBytes();
    SecretKeySpec secretKey =
        new SecretKeySpec(keyBytes, "HmacSHA256");

    return NimbusJwtDecoder.withSecretKey(secretKey).build();
}
//@Bean("jwtDecoderGoogle")
//public JwtDecoder jwtDecoderGoogle()
//{
//    return NimbusJwtDecoder.withJwkSetUri(
//            "https://www.googleapis.com/oauth2/v3/certs"
//    ).build();
//}



    public class PayOSConfig {
        @Value("${payos.client-id}")
        private String clientId;

        @Value("${payos.api-key}")
        private String apiKey;

        @Value("${payos.checksum-key}")
        private String checksumKey;

        @Bean
        public PayOS payOs() {
            return new PayOS(clientId, apiKey, checksumKey);
        }
    }

//@Bean
//protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
//        throws ServletException, IOException{
//    Cookie[] cookies=request.getCookies();
//    String token = null;
//    for(Cookie cookie:cookies)
//    {
//        if ("accessToken".equals(cookie.getName())) {
//            token = cookie.getValue();
//                break;
//        }
//        else token=null;
//    }
//    if(token!=null)
//    {
//        if(tokenSer.verifyToken(token)!=null)
//        {
//            BearerTokenAuthenticationFilter auth= new BearerTokenAuthenticationFilter();
//        }
//    }
//
//}

    public class CookieTokenFilter extends OncePerRequestFilter {
        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                throws ServletException, IOException {

            // 1. Tìm cookie có tên là "accessToken"
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("accessToken".equals(cookie.getName())) {
                        // 2. Wrap request để giả lập Header Authorization
                        // Hoặc bạn có thể tự decode JWT tại đây và set vào SecurityContextHolder
                        String token = cookie.getValue();
                        request = new HttpServletRequestWrapper(request) {
                            @Override
                            public String getHeader(String name) {
                                if ("Authorization".equalsIgnoreCase(name)) {
                                    return "Bearer " + token;
                                }
                                return super.getHeader(name);
                            }
                        };
                    }
                }
            }
            filterChain.doFilter(request, response);
        }
    }
}
