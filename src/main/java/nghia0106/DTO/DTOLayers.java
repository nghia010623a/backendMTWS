package nghia0106.DTO;

import lombok.Builder;
import lombok.Data;

import java.util.List;

public class DTOLayers {
    @Data
    public static class CreateOrderRequest {
        private Long       orderCode;
        private Integer    amount;
        private String     paymentMethod;
        private String     deliveryMode;
        private AddressDTO address;
        private PickupDTO  pickupTime;
        private String     voucherCode;
        private List<OrderItemDTO> items;
        private Integer    subtotal;
        private Integer    shippingFee;
        private Integer    discount;
        private Integer    total;
        private Integer    pointsUsed;

        @Data
        public static class AddressDTO {
            private String name;
            private String phone;
            private String address;
        }

        @Data
        public static class PickupDTO {
            private String date;
            private String time;
            private String dayLabel;
        }

        @Data
        public static class OrderItemDTO {
            private Long    productId;
            private Integer quantity;
            private Integer price;
            private String  size;
            private String  note;
            private List<String> toppings;
        }
    }

    @Data
    @Builder
    public static class CreateOrderResponse {
        private Long   orderCode;
        private String status;
        private String paymentMethod;
        private String message;
        private Integer pointsUsed;
        private Integer earnedPoints;
        private Integer currentPoint;
    }
}
