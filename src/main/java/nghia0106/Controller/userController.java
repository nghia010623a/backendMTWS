package nghia0106.Controller;

import java.util.List;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import nghia0106.Configuration.readToken;
import nghia0106.DTO.Request.accountDTO;
import nghia0106.DTO.Request.cartDTO;
import nghia0106.DTO.DtoRequest;
import nghia0106.Service.OcrService;
import nghia0106.Service.userCart;
import nghia0106.Service.userGoogle;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import nghia0106.DTO.Request.ReceiveInf;
import nghia0106.DTO.RequestDTO;
import nghia0106.DTO.Response.Response;
import nghia0106.JWT.Token;
import nghia0106.ResponseSuccess.SuccessNoti;
import nghia0106.Service.userService;

@RestController
@RequestMapping("/api/users")
@Slf4j
public class userController {
    @Autowired
    private userService UserService;
    @Autowired
    readToken tokenSer;
    @GetMapping("/me")
    public ResponseEntity detailAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Bạn chưa đăng nhập hoặc Token không hợp lệ");
        }

        String username = authentication.getName();
        log.info(">>> Đang lấy thông tin cho user: {}", username);
        return UserService.detailAccount(username);
    }
    @GetMapping("/products")
    public ResponseEntity getProduct()
    {
        return UserService.getProducts();
    }

    @GetMapping("/banners")
    public ResponseEntity getBanners(@RequestParam(required = false) String site) {
        return UserService.getBanners(site);
    }

    @GetMapping("/products/{productId}")
    public ResponseEntity<?> getProductDetail(@PathVariable Long productId) {
        return UserService.getProductDetail(productId);
    }

//    @GetMapping("/test")
//    public String test(@AuthenticationPrincipal Jwt jwt) {
//        String username = jwt.getBody().toString();
//        return username;
//    }
    @Autowired
userCart userCart;
    @PostMapping("/cart")

public ResponseEntity addCart(@AuthenticationPrincipal Jwt jwt,@RequestBody cartDTO cartDTO) {

    String id = jwt.getClaim("accountId"); // claim "sub" = "nghia"
    return userCart.addCart(id,cartDTO);

//        return UserService.addCart();
    }
    @PutMapping("/cart/updateQuantity")
    public ResponseEntity updateQuantity(@AuthenticationPrincipal Jwt jwt, @RequestBody cartDTO cartDTO) {
        String id = jwt.getClaim("accountId");
        return userCart.updateQuantity(id, cartDTO);
    }
    @GetMapping("/cart")

    public ResponseEntity getCart(@AuthenticationPrincipal Jwt jwt) {

        String id = jwt.getClaim("accountId");
        return userCart.getCart(id);

//        return UserService.addCart();
    }
    @GetMapping("/cart/getDataCart")
    public ResponseEntity getDataCart(@AuthenticationPrincipal Jwt jwt) {

        String id = jwt.getClaim("accountId");
        return userCart.getDataCart(id);

//        return UserService.addCart();
    }
    @GetMapping("/addresses")
    public ResponseEntity getAddress(@AuthenticationPrincipal Jwt jwt) {

        String id = jwt.getClaim("accountId");
        return UserService.getAddress(id);

//        return UserService.addCart();
    }
    @PostMapping("/addresses")
    public ResponseEntity postAddress(@AuthenticationPrincipal Jwt jwt,
                                      @Valid @RequestBody DtoRequest.UpsertAddressRequest accountdto) {

        String id = jwt.getClaim("accountId");
        return UserService.postAddress(id,accountdto);

//        return UserService.addCart();
    }

    @PutMapping("/addresses/{addressId}")
    public ResponseEntity updateAddress(@AuthenticationPrincipal Jwt jwt,
                                        @PathVariable Long addressId,
                                        @Valid @RequestBody DtoRequest.UpsertAddressRequest accountdto) {
        String id = jwt.getClaim("accountId");
        return UserService.updateAddress(id, addressId, accountdto);
    }

    @PatchMapping("/me")
    public ResponseEntity updateProfile(@AuthenticationPrincipal Jwt jwt,
                                        @Valid @RequestBody DtoRequest.UpdateProfileRequest req) {
        String id = jwt.getClaim("accountId");
        return UserService.updateProfile(id, req);
    }

    @DeleteMapping("/addresses/{addressId}")
    public ResponseEntity deleteAddress(@AuthenticationPrincipal Jwt jwt,
                                        @PathVariable Long addressId) {
        String id = jwt.getClaim("accountId");
        return UserService.deleteAddress(id, addressId);
    }


    @DeleteMapping("/cart/deleteInCart")
    public ResponseEntity delete(@AuthenticationPrincipal Jwt jwt,@RequestParam String productId) {

        String id = jwt.getClaim("accountId");
        return userCart.deleteInCart(id,productId);

//        return UserService.addCart();
    }


    @GetMapping("/vouchers")
    public ResponseEntity getVoucher(@AuthenticationPrincipal Jwt jwt) {

        String id = jwt.getClaim("accountId");
        return UserService.getAccountVoucher(id);

    }
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @PostMapping("/sendMessage")
    public ResponseEntity sendMessage(@AuthenticationPrincipal Jwt jwt)
    {
        String username = jwt.getSubject();
        messagingTemplate.convertAndSend("/noticeonly/user/"+username,"aaaaaaaaa");
        return ResponseEntity.status(HttpStatus.OK).body("OK");
    }
//    @PutMapping("/cart/updateQuantity")
//    public ResponseEntity updateQuantity(@AuthenticationPrincipal Jwt jwt) {
//
//        String id = jwt.getClaim("accountId");
//        return userCart.updateQuantityt(id);
//
////        return UserService.addCart();
//    }















//     @PostMapping("/postdl")
//     User callServiceAdd(@Valid @RequestBody RequestDTO requestDTO)
//     {
//        return UserService.createUser(requestDTO);
//
//     }
    @Autowired Token token;
//    @PostMapping("/postdl")

    // SuccessNoti<User> callServiceAdd(@Valid @RequestBody RequestDTO requestDTO)
//    String callServiceAdd(@Valid @RequestBody ReceiveInf inf)
//    {
//        log.error("ok1111");
//        SuccessNoti status = new SuccessNoti<>(HttpStatus.CREATED, "Create Success", UserService.createUser(inf));
//        if (status != null) {
//            return token.generateToken(inf.getUsername(),"USER");
//        }
//        return "no";
//
//    }
//
//    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
//    @GetMapping("/findAll")
//    SuccessNoti<List<Page<User>>> findAll(@RequestParam int pageNum,@RequestParam int pageSize)
//    {
//        return new SuccessNoti<List<Page<User>>>(HttpStatus.CREATED,"Thanh Cong12",UserService.findAll(pageNum,pageSize));
//    }
//    @PutMapping("/update/{id}")
//    User updateUser(@PathVariable Integer id,@RequestBody RequestDTO dto)
//    {
//        return UserService.updateUser(id,dto);
//    }
//    @DeleteMapping("/delete/{id}")
//    String delete(@PathVariable Integer id)
//    {
//        return UserService.deleteUser(id);
//    }
//    @GetMapping("findbyAge")
//    List<User> findbyAge(@RequestParam Integer age)
//    {
//        return UserService.findbyAge(age);
//    }
//    @GetMapping("/abc")
//    SuccessNoti<Integer> abc()
//    {
//      if(UserService.updategender() > 0)
//        return new SuccessNoti<>(HttpStatus.CREATED, "Thanh Cong12", 1);
//      else
//        return new SuccessNoti<>(HttpStatus.OK, "No Update", 0);
//    }
//    @GetMapping("/filteruser")
//    List<User> ftus (@RequestParam String gender,@RequestParam String ho)
//    {
//        return UserService.filterUsers(ho, gender);
//    }
//    @PostMapping("/postdlsc")
//    Response hehe(@RequestBody ReceiveInf inf)
//    {
//        return UserService.saveUwithsecurity(inf);
//    }
    // @PostMapping("/login")
    // public Response loginSaveToken(@RequestBody ReceiveInf dto)
    // {
    //     return new ResponseUserService.loginSaveToken();
    // }
//
//    @Autowired
//    private OcrService ocr;
//    @PostMapping("/readText")
//    public String readText(@RequestBody String imagePath) {
//        return ocr.readTextFromImage(imagePath);
//    }
//
//    @Autowired
//    userGoogle google;
//    @GetMapping("/loginSuccessGoogle")
//    public void loginSuccess(@AuthenticationPrincipal OAuth2User user,HttpServletResponse response) {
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
//
//}
//        @GetMapping("/api/userImage")
//        public ResponseEntity getuserImage()
//        {
//            return userService.getuserImage();
//        }
//    @PostMapping("/account")
//{
//    return
//}
}
