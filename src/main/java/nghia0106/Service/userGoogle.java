package nghia0106.Service;

import jakarta.servlet.http.HttpServletResponse;
import nghia0106.DTO.Request.accountDTO;
import nghia0106.Interface.IAccountCheck;
import nghia0106.Interface.IAccountDTO;
import nghia0106.Interface.tokenInterface;
import nghia0106.JWT.Token;
import nghia0106.Repository.accountRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Duration;
import java.util.Map;

@Service
public class userGoogle {
    @Autowired
    Token token;
    @Autowired
    accountRepo accountRepo;
    @Autowired
    registService registService;

    // KHÔNG khai báo accountDTO ở đây
    public ResponseEntity<?> loginGoogle(OAuth2User user, HttpServletResponse response) {
        try {
            String email = user.getAttribute("email");
            String name = user.getAttribute("name");
            String pic = user.getAttribute("picture");

            System.out.println(">>> Đang xử lý Login Google cho email: " + email);

            IAccountCheck result = accountRepo.checkExistAccount(email);
            String idMain = "";
            boolean isUpdateProfile = false;

            if (result == null) {
                // Trường hợp: USER MỚI TINH
                accountDTO currentAccount = new accountDTO();
                currentAccount.setEmail(email);
                currentAccount.setUsername(name);
                currentAccount.setPassword("GOOGLE_ACCOUNT");
                currentAccount.setImage(pic);

                // Tiến hành lưu user mới vào DB
                registService.registAccount(currentAccount);
                isUpdateProfile = false;

                // Sau khi regist xong, cần truy vấn lại để lấy ID vừa sinh ra
                IAccountDTO newId = accountRepo.checkLogin(email);
                if (newId != null && newId.getAccountId() != null) {
                    idMain = newId.getAccountId().toString();
                }
            } else {
                // Trường hợp: USER ĐÃ TỒN TẠI
                isUpdateProfile = (result.getIsUpdateProfile() != null && result.getIsUpdateProfile());

                IAccountDTO existingId = accountRepo.checkLogin(email);
                if (existingId != null && existingId.getAccountId() != null) {
                    idMain = existingId.getAccountId().toString();
                }
            }

            // Tạo Token (đảm bảo idMain không bị rỗng)
            String accessToken = token.generateToken(email, "USER", idMain);
            String refreshToken = token.generateRefreshToken(email, "USER", idMain);

            // 1. Xác định URL của Frontend
            String targetUrl = "https://fe-pearl-tau.vercel.app/HTML/loadingscreen.html";

            // 2. Xây dựng URL kèm tham số mã hóa an toàn
            String redirectUrl = UriComponentsBuilder.fromUriString(targetUrl)
                    .queryParam("email", email)
                    .queryParam("isUpdateProfile", isUpdateProfile)
                    .queryParam("userImage", pic)
                    .queryParam("loginWithGoogle", "true")
                    .build().toUriString();

            // 3. Cấu hình Cookie mã hóa gửi kèm về trình duyệt
            ResponseCookie cookie = ResponseCookie.from("refreshToken", refreshToken)
                    .httpOnly(true)
                    .secure(true) // Bắt buộc true để chạy qua Cloudflare/Ngrok (HTTPS)
                    .sameSite("None") // Hỗ trợ nhận cookie từ domain khác
                    .path("/")
                    .maxAge(Duration.ofMinutes(43200))
                    .build();

            ResponseCookie cookie2 = ResponseCookie.from("accessToken", accessToken)
                    .httpOnly(true)
                    .secure(true)
                    .sameSite("None")
                    .path("/")
                    .maxAge(Duration.ofMinutes(15))
                    .build();

            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            response.addHeader(HttpHeaders.SET_COOKIE, cookie2.toString());

            System.out.println(">>> Chuẩn bị redirect sang URL: " + redirectUrl);

            // 4. Thực hiện lệnh Redirect
            response.sendRedirect(redirectUrl);

            // Vì controller gọi void/sendRedirect nên ta trả về null ở đây để kết thúc luồng đi của Spring
            return null;

        } catch (Exception e) {
            System.err.println(">>> LỖI CỰC NGHIÊM TRỌNG TRONG HÀM LOGIN GOOGLE: ");
            e.printStackTrace(); // In ra log console để bạn nhìn thấy lỗi gì

            // Nếu có lỗi, đá user về trang login kèm lỗi cụ thể thay vì để màn hình trắng tinh
            try {
                response.sendRedirect("https://fe-pearl-tau.vercel.app/HTML/login.html?error=google_login_fail");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            return new ResponseEntity<>("Login with google Fail", HttpStatus.FORBIDDEN);
        }
    }


    private ResponseCookie createCookie(String name, String value) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(true)
                .sameSite("None")
                .path("/")
                .maxAge(Duration.ofMinutes(15))
                .build();
    }
    private void addCookie(HttpServletResponse response, String name, String value, boolean isHttpOnly) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
                .httpOnly(isHttpOnly)
                .secure(true)         // Bắt buộc true khi dùng SameSite=None
                .sameSite("None")     // Bắt buộc None để chạy qua Ngrok/Cross-site
                .path("/")
                .maxAge(Duration.ofMinutes(5)) // Sống 5 phút là đủ để FE lấy dữ liệu
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}