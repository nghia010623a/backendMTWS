package nghia0106.Configuration;

import java.time.LocalDateTime;

import nghia0106.Entity.Account;
import nghia0106.Entity.Role;
import nghia0106.Repository.accountRepo;
import nghia0106.Repository.roleRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import nghia0106.Service.AuthenticPassword;

@Configuration
public class ApplicationRunnera {
    @Autowired RedisConfig redis;

    
    @Bean
    ApplicationRunner createAdmin(@Autowired accountRepo database, @Autowired AuthenticPassword encrypt,@Autowired roleRepo roleRepo)
    {
        return args -> {
            if (roleRepo.findByRoleNameIgnoreCase("USER").isEmpty()) {
                roleRepo.save(new Role(0, "USER"));
            }
            if (roleRepo.findByRoleNameIgnoreCase("ADMIN").isEmpty()) {
                roleRepo.save(new Role(1, "ADMIN"));
            }
            if (roleRepo.findByRoleNameIgnoreCase("MANAGER").isEmpty()) {
                roleRepo.save(new Role(2, "MANAGER"));
            }

            if(database.checkAdminExist("admin")<1)
            {
                Role role = roleRepo.findByRoleNameIgnoreCase("ADMIN")
                        .orElseGet(() -> roleRepo.getReferenceById(1L));
                Account account = Account.builder()
                        .username("admin")
                        .password("nghia0106")
                        .role(role)
                        .email("duc91055@gmail.com")
                        .createAt(LocalDateTime.now())
                        .isActive(true)
//                        .phonenum("0921775711")
                        .point(0)
                        .build();
                database.save(account);
            }
//            redis.

        };
    }
}
