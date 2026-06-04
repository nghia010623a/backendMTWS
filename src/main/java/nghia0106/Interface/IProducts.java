package nghia0106.Interface;
//why can use interface like a data type object, because inside when we call this interface,nó ngầm tạo 1 object proxy(giả) object này implement interface, hứng tất cả các dữ liệu, sau  trả về object đó , nên thực chất List<IProduct> là trả về 1 list bao gồm các object giả implement interface
public interface IProducts {

    Integer getPrice();

    Integer getQuantity();
    Long getProductId();

    Integer getCategory();
    String getProductName();

    Double getRating();
    String getImageUrl();
}
