package nghia0106.DTO;

public class DtoResponse {

    public record DashboardStats(long users, long orders, long products, long promos) {}

    // ProductResponse.java
    public record ProductResponse(Long id, String name, String categoryName, int price,
                                  int quantity, int rating, boolean active) {}

    // OrderResponse.java
    public record OrderResponse(Long id, String account, String orderDate, String method,
                                double amount, String status) {}

    // ReviewResponse.java
    public record ReviewResponse(Long id, String productName, String username, int rating,
                                 String content, boolean active) {}

    // NotificationResponse.java
    public record NotificationResponse(Long id, String title, String content, String createdAt,
                                       boolean read, String to) {}

    // BannerResponse.java
    public record BannerResponse(Long id, String name, String site, int priority,
                                 boolean active, String color, String imageUrl, String description) {}
}
