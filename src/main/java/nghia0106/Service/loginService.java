package nghia0106.Service;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import nghia0106.DTO.Request.ReceiveInf;
import nghia0106.DTO.Request.accountDTO;
import nghia0106.Configuration.SqlInjectionGuard;
import nghia0106.Interface.IAccountDTO;
import nghia0106.JWT.Token;
import nghia0106.Repository.accountRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.Duration;
import java.util.Map;

@Service
@Slf4j
public class loginService {
    @Autowired
    Redis redis;
    @Autowired
    Token token;
    @Autowired
    accountRepo accountRepo;
    @Autowired
    CaptchaService captchaService;
    @Autowired
    SqlInjectionGuard sqlInjectionGuard;
    public ResponseEntity checkLogin(accountDTO dto, HttpServletResponse response)
    {
        if (!captchaService.verify(dto.getCaptchaId(), dto.getCaptchaAnswer())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Mã captcha không đúng hoặc đã hết hạn"));
        }

        if (sqlInjectionGuard.isSuspicious(dto.getIdentifier())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Dữ liệu đăng nhập không hợp lệ"));
        }

        IAccountDTO accountDTO=accountRepo.checkLogin(dto.getIdentifier());
        if (accountDTO == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Tài khoản không tồn tại"));
        }
        String role=accountRepo.checkRole(dto.getIdentifier());
        if (role == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Tài khoản không có quyền đăng nhập"));
        }
        IAccountDTO id=accountRepo.checkLogin(dto.getIdentifier());
        if (id == null || id.getAccountId() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Tài khoản không tồn tại"));
        }
        String idMain=id.getAccountId().toString();
        String accessToken=token.generateToken(dto.getIdentifier(),role,idMain);
        log.debug(accessToken);
        final String refreshToken=token.generateRefreshToken(dto.getIdentifier(),role,idMain);
        log.info(refreshToken);
        if(!AuthenticPassword.decode(dto.getPassword(),accountDTO.getPassword()))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message","Mật khẩu sai"));
        else
        {

            if(role.equals("ADMIN") || role.equals("MANAGER"))
            {
                ResponseCookie cookie = ResponseCookie.from("refreshToken", refreshToken)
                        .httpOnly(true)
                        .secure(true) // https
                        .sameSite("None")
                        .path("/")
                        .maxAge(Duration.ofMinutes(43200))
                        //43200
                        .build();

                ResponseCookie cookie2 = ResponseCookie.from("accessToken", accessToken)
                        .httpOnly(true)
                        .secure(true) // https
                        .sameSite("None")
                        .path("/")
                        .maxAge(Duration.ofMinutes(15))
                        .build();
                response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
                response.addHeader(HttpHeaders.SET_COOKIE, cookie2.toString());



////                token.displayUser(accessToken);
//                Authentication auth=SecurityContextHolder.getContext().getAuthentication();
//                log.info(auth.getAuthorities().toString());

                return ResponseEntity.status(HttpStatus.OK)
                        .body(Map.of(
                                "role",role,
                                        "imageUser", accountDTO.getImage(),
                                        "loginWithGoogle", "false",
                                        "isUpdateProfile", accountDTO.getIsUpdateProfile(),
                                        "email", accountDTO.getEmail(),
                                        "currentUser", Map.of(
                                                "image", accountDTO.getImage(),
                                                "username", accountDTO.getUsername()
                                        )
                                )
                        );
            }
            else{


//            redis.saveToken(refreshToken,dto.getIdentifier() , 2592000);
            ResponseCookie cookie = ResponseCookie.from("refreshToken", refreshToken)
                    .httpOnly(true)
                    .secure(true) // https
                    .sameSite("None")
                    .path("/")
                    .maxAge(Duration.ofMinutes(43200))
                    //43200
                    .build();

            ResponseCookie cookie2 = ResponseCookie.from("accessToken", accessToken)
                    .httpOnly(true)
                    .secure(true) // https
                    .sameSite("None")
                    .path("/")
                    .maxAge(Duration.ofMinutes(15))
                    .build();
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            response.addHeader(HttpHeaders.SET_COOKIE, cookie2.toString());



////                token.displayUser(accessToken);
//                Authentication auth=SecurityContextHolder.getContext().getAuthentication();
//                log.info(auth.getAuthorities().toString());

            return ResponseEntity.status(HttpStatus.OK)
                    .body(Map.of(
                                    "role",role,

                                    "imageUser", accountDTO.getImage(),
                            "loginWithGoogle", "false",
                            "isUpdateProfile", accountDTO.getIsUpdateProfile(),
                            "email", accountDTO.getEmail(),
                            "currentUser", Map.of(
                                    "image", accountDTO.getImage(),
                                    "username", accountDTO.getUsername()
                            )
                    )
                    );
        }}
    }
    public ResponseEntity updateAccount(String username,accountDTO accountDTO,Long accountId)
    {


        if(accountRepo.updateAccount(username)>0) {
            accountRepo.updateAddress(accountId,accountDTO.getName(),accountDTO.getPhone(),accountDTO.getAddress(),accountDTO.getIsDefault());
            return ResponseEntity.status(HttpStatus.OK).body(Map.of("message","success"));

        }
        else return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message","fail"));
    }
//    @Autowired
//    userGoogle google;
//    @GetMapping("/loginSuccessGoogle")
//    public void loginSuccess(@AuthenticationPrincipal OAuth2User user, HttpServletResponse response) {
//        //403
//        ResponseEntity res=google.sttloginSuccessGoogle(user,response);
//        try{
//        if (res.getStatusCode() == HttpStatus.OK) {
//            String token = res.getBody().toString().substring(43); // Hoặc cách bạn lấy token
//
//            Cookie cookie = new Cookie("accessToken", token);
//            cookie.setPath("/");
//            cookie.setMaxAge(3600);
//            // cookie.setHttpOnly(true); // Bật nếu muốn bảo mật cao hơn (không đọc được bằng JS)
//            response.addCookie(cookie);
//
//            response.sendRedirect("http://localhost:5500/nghia/successlogin.html");
//        } else {
//            response.sendRedirect("http://localhost:5500/nghia?error=failed");
//        }}
//        catch(Exception e)
//        {
//            throw new RuntimeException();
//        }
//

}
