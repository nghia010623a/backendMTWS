package nghia0106.Service;

import nghia0106.DTO.Request.accountDTO;
import nghia0106.Entity.Account;
import nghia0106.Repository.accountPromotionRepo;
import nghia0106.Repository.accountRepo;
import nghia0106.Entity.Role;
import nghia0106.Repository.roleRepo;
import nghia0106.Repository.userCartRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class registService {
    @Autowired
    AuthenticPassword authenticPassword;
    @Autowired
    accountRepo accountRepo;
    @Autowired
    roleRepo roleRepo;
    @Autowired
    userCartRepo cartRepo;
@Autowired
accountPromotionRepo promotionRepo;
    public ResponseEntity registAccount(accountDTO accountDTO)
    {
        Role role = roleRepo.getReferenceById(0L);
        String username=accountDTO.getUsername();
        String email=accountDTO.getEmail();
        String password=accountDTO.getPassword();

        String encryptedPassword=authenticPassword.encode(password);
        try {
            Map<String, Object> result = accountRepo.checkExist(username, email);
            boolean usernameExists = ((Number) result.get("usernameExists")).intValue() == 1;
            boolean emailExists = ((Number) result.get("emailExists")).intValue() == 1;
            if(usernameExists)
            {
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(Map.of("message","Tên đăng nhập đã tồn tại"));            }
            else if(emailExists)
            {
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(Map.of("message","Email đã tồn tại"));            }
            else{
                Account account = Account.builder()
                        .username(username)
                        .password(encryptedPassword)
                        .role(role)
                        .email(email)
                        .createAt(LocalDateTime.now())
                        .isActive(true)
                        .image("default.png")
                        .isUpdateProfile(false)
//                        .phonenum(phonenum)
                        .point(0)
                        .build();
                Long id = accountRepo.save(account).getId();
                cartRepo.insertCart(id);
                promotionRepo.voucherWelcome(id);
                return new ResponseEntity(HttpStatus.OK);
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return new ResponseEntity(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

}
