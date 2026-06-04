package nghia0106.DTO;

import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class DtoRequest {

    public record CreateAccountRequest(String username, String email, String password, String role) {}

    // UpdateAccountRequest.java
    public record UpdateAccountRequest(Boolean active, String email, Integer point, String role) {}

    // CreateProductRequest.java
    public record CreateProductRequest(String name, int price, Long categoryId, Integer quantity, String description) {}

    // UpdateProductRequest.java
    public record UpdateProductRequest(Boolean active, String name, Integer price, Integer quantity, String description) {}

    // CreateCategoryRequest.java
    public record CreateCategoryRequest(String name, String description) {}

    // CreateBannerRequest.java
    public record CreateBannerRequest(String bannerName, String description, String bannerImage,
                                      String bannerSite, Byte priority) {}

    // UpdateBannerRequest.java
    public record UpdateBannerRequest(Boolean active, String bannerName, String description,
                                      String bannerImage, String bannerSite, Byte priority) {}

    // CreatePromotionRequest.java
    public record CreatePromotionRequest(
            @NotBlank(message = "Vui lòng nhập mã giảm giá")
            @Size(max = 50, message = "Mã giảm giá không được vượt quá 50 ký tự")
            String code,

            @NotNull(message = "Vui lòng nhập phần trăm giảm giá")
            Integer discountPercent,

            @NotNull(message = "Vui lòng nhập số lượng mã")
            Integer quantity,

            Integer minOrderAmount,

            @NotNull(message = "Vui lòng chọn phạm vi áp dụng")
            Boolean applyToAll,

            List<Long> userIds,

            @NotBlank(message = "Vui lòng chọn ngày bắt đầu")
            String startDate,

            @NotBlank(message = "Vui lòng chọn ngày kết thúc")
            String endDate
    ) {}

    // UpdatePromotionRequest.java
    public record UpdatePromotionRequest(
            Boolean active,
            Integer discountPercent,
            Integer quantity,
            Integer minOrderAmount,
            Boolean applyToAll,
            List<Long> userIds,
            String startDate,
            String endDate
    ) {}

    // CreateIngredientRequest.java
    public record CreateIngredientRequest(String name, int stock, String unit) {}

    // SendNotificationRequest.java
    public record SendNotificationRequest(String to, String title, String content) {}

    // UpdateOrderStatusRequest.java
    public record UpdateOrderStatusRequest(String status) {}

    // CreateReviewRequest.java
    public record CreateReviewRequest(Long productId, Integer rating, String content) {}

    // ReplyReviewRequest.java
    public record ReplyReviewRequest(String content) {}

    public record ChangePasswordRequest(
            @NotBlank(message = "Vui lòng nhập mật khẩu hiện tại")
            String currentPassword,

            @NotBlank(message = "Vui lòng nhập mật khẩu mới")
            @Size(min = 6, max = 100, message = "Mật khẩu mới phải từ 6 đến 100 ký tự")
            String newPassword
    ) {}

    public record UpdateProfileRequest(
            @NotBlank(message = "Vui lòng nhập email")
            @Email(message = "Email không hợp lệ")
            @Size(max = 100, message = "Email không được vượt quá 100 ký tự")
            String email,

            @NotBlank(message = "Vui lòng nhập số điện thoại")
            @Pattern(regexp = "^0\\d{9}$", message = "Số điện thoại không hợp lệ")
            String phone
    ) {}

    public record UpsertAddressRequest(
            @NotBlank(message = "Vui lòng nhập họ tên")
            @Size(max = 100, message = "Họ tên không được vượt quá 100 ký tự")
            String name,

            @NotBlank(message = "Vui lòng nhập số điện thoại")
            @Pattern(regexp = "^0\\d{9}$", message = "Số điện thoại không hợp lệ")
            String phone,

            @NotBlank(message = "Vui lòng nhập địa chỉ")
            @Size(max = 100, message = "Địa chỉ không được vượt quá 100 ký tự")
            String address,

            @NotNull(message = "Thiếu trạng thái mặc định của địa chỉ")
            Boolean isDefault
    ) {}
}
