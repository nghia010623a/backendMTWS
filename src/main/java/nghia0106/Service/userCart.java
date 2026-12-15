package nghia0106.Service;

import nghia0106.DTO.Request.cartDTO;
import nghia0106.Repository.userCartRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class userCart {
    @Autowired
    userCartRepo cartRepo;
    public ResponseEntity addCart(String accountId, cartDTO cartDTO)
    {
            Long cartId = cartRepo.findCartId(Long.parseLong(accountId));
            cartRepo.insertDetailCart(cartDTO.getProductId(),cartId,cartDTO.getQuantity());
            return ResponseEntity.status(HttpStatus.OK).body("OK");
    }
    public ResponseEntity getCart(String accountId)
    {
        Long cartId = cartRepo.findCartId(Long.parseLong(accountId));
        Integer quantity=cartRepo.getCart(cartId);
        return ResponseEntity.status(HttpStatus.OK).body(Map.of("quantity",quantity));
    }
    public ResponseEntity getDataCart(String accountId)
    {
        return ResponseEntity.status(HttpStatus.OK).body(cartRepo.getdataCart(Long.parseLong(accountId)));
    }
    public ResponseEntity updateQuantity(String accountId, cartDTO cartDTO)
    {
        Long cartId = cartRepo.findCartId(Long.parseLong(accountId));
        cartRepo.setDetailCartQuantity(cartDTO.getProductId(), cartId, cartDTO.getQuantity());
        return ResponseEntity.status(HttpStatus.OK).body("OK");
    }
    public ResponseEntity deleteInCart(String accountId,String productId)
    {
        Long cartId = cartRepo.findCartId(Long.parseLong(accountId));
        cartRepo.deleteInCart(Long.parseLong(productId),cartId);
        return ResponseEntity.status(HttpStatus.OK).body("OK");

    }
}
