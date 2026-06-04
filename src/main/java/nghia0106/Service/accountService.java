package nghia0106.Service;

import nghia0106.DTO.Request.accountDTO;
import nghia0106.Entity.Account;
import nghia0106.Repository.accountRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class accountService {
    @Autowired
    accountRepo accountRepo;
    public ResponseEntity updateAccount(accountDTO accountDTO)
    {
        try {
            Account account = Account.builder()
                    .email(accountDTO.getEmail())
                    .username(accountDTO.getUsername())
                    .email(accountDTO.getEmail())
                    .isUpdateProfile(true)
                    .build();
            accountRepo.save(account);
            return ResponseEntity.status(HttpStatus.OK).body(Map.of("message","Update success"));
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message","Update fail"));

        }
    }
}
