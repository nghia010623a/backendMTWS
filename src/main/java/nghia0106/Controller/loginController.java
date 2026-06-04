package nghia0106.Controller;

import io.jsonwebtoken.io.IOException;
import jakarta.validation.Valid;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import nghia0106.DTO.Request.ReceiveInf;
import nghia0106.DTO.Request.accountDTO;
//import nghia0106.Entity.Food;
import nghia0106.JWT.Token;
import nghia0106.ResponseSuccess.SuccessNoti;
import nghia0106.Service.CaptchaService;
import nghia0106.Service.loginService;
import nghia0106.Service.userGoogle;
import nghia0106.Service.userMailservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RequestMapping("/api")
@RestController
public class loginController {
    @Autowired
    loginService loginService;
    @Autowired
    CaptchaService captchaService;

    @GetMapping("/captcha")
    public ResponseEntity<?> captcha()
    {
        return ResponseEntity.ok(captchaService.createCaptcha());
    }

    @PostMapping("/checkLogin")
    public ResponseEntity checkLogin(@Valid @RequestBody accountDTO dto, HttpServletResponse response)
    {

            return loginService.checkLogin(dto,response);
    }
    @PatchMapping("/accounts/me")
    public ResponseEntity<?> updateAccount(@RequestBody accountDTO dto, Authentication authentication, @AuthenticationPrincipal Jwt jwt) {
        String id = jwt.getClaim("accountId");
        String username = jwt.getSubject();
        return loginService.updateAccount(username, dto,Long.parseLong(id));
    }

//    @PostMapping("/checkValidToken")
//    public String checkValidToken(@RequestHeader("Authorization") String authorization)
//    {
//        String token = authorization.substring(7); // bỏ "Bearer "
//        return loginService.checkValidToken(token);
//
//    }
    //    @PostMapping("/authToken")
//    String authToken(@RequestBody ReceiveInf dto)
//    {
//        return UserService.authToken(dto);
//    }
//    @PostMapping("/checkToken")
//    String checkToken(@RequestHeader("Authorization") String auth)
//    {
//        return loginService.checkToken(auth);
//    }
    @Autowired
    Token token1;
    @GetMapping("/displayUser")
    public List<String> displayUser(HttpServletRequest request)
    {
        return token1.displayUser(request);
    }
//    @GetMapping("/showMenu")
//    public List<Page<Food>> showMenu(@RequestParam int pageNum, int pageSize)
//    {
//        return loginService.showMenu(pageNum,pageSize);
//    }
//    @GetMapping("/refreshAccesstoken")
//    public String refreshAccesstoken(@RequestHeader("accessToken") String accessToken,HttpServletRequest request)
//    {
//        String refreshToken=null;
//        Cookie[] cookies=request.getCookies();
//        if(cookies!=null) {
//            for (Cookie cookie : cookies) {
//                if ("refreshToken".equals(cookie.getName()))
//                {
//                    refreshToken=cookie.getValue();
//                }
//            }
//        }
//        return UserService.refreshAccesstoken(accessToken,refreshToken);
//    }
//    @GetMapping("/logout")
//    public ResponseEntity logout(HttpServletResponse response)
//    {
//        return UserService.logout(response);
//    }
//    @Autowired
    private userMailservice mailservice;
    @PostMapping("/email")
    public ResponseEntity email(@RequestHeader String to,@RequestHeader String sub,@RequestHeader String content)
    {
        return mailservice.sendMail(to,sub,content);
    }
    @Autowired
    userGoogle google;
    @GetMapping("/loginGoogle")
    public void loginSuccess(HttpServletResponse response) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof OAuth2User)) {
            try {
                response.sendRedirect("http://localhost:5500/HTML/login.html?error=not_authenticated");
                return;
            } catch (IOException | java.io.IOException e) {
                e.printStackTrace();
            }
        }

        OAuth2User user = (OAuth2User) auth.getPrincipal();
        // Service sẽ tự lo việc logic và redirect về trang đích
        google.loginGoogle(user, response);

    }


}
