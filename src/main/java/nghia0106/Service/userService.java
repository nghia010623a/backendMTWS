package nghia0106.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.time.LocalDateTime;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import nghia0106.DTO.DtoRequest;
import nghia0106.DTO.Request.accountDTO;
//import nghia0106.Entity.Food;
import nghia0106.Interface.IAccountDTO;
import nghia0106.Interface.IDetailAccount;
import nghia0106.Interface.IProducts;
import nghia0106.Repository.accountPromotionRepo;
import nghia0106.Repository.accountRepo;
//import nghia0106.Repository.userFood;
import nghia0106.Repository.addressRepo;
import nghia0106.Entity.Account;
import nghia0106.Entity.Address;
import nghia0106.Entity.Banner;
import nghia0106.Entity.Ingredient;
import nghia0106.Entity.Product;
import nghia0106.Entity.ProductImage;
import nghia0106.Entity.ProductIngredient;
import nghia0106.Repository.bannerRepo;
import nghia0106.Repository.productImageRepo;
import nghia0106.Repository.productIngredientRepo;
import nghia0106.Repository.productRepo;
import nghia0106.Repository.promotionRepo;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
// import org.springframework.security.access.method.P;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import nghia0106.DTO.Request.ReceiveInf;
import nghia0106.DTO.RequestDTO;
import nghia0106.DTO.Response.Response;
import nghia0106.JWT.Token;
@Slf4j
@Service
public class userService {


    @Autowired Redis redis;
    @Autowired Token token;

    public String checkValidToken(String token1)
    {
        if(token.verifyToken(token1)!=null)
            return "ok";
        else return "false";
    }
    @Autowired
    accountRepo accountRepo;
    @Autowired
    bannerRepo bannerRepo;
    public ResponseEntity detailAccount(String username) {
        {
            IDetailAccount account = accountRepo.detailAccount(username);
            System.out.println("Account data: " + account); // Xem log console Java có null không
            if (account == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy user");
            }
            return ResponseEntity.ok(account);

        }
    }

//    public String authToken(ReceiveInf dto)
//    {
//        String rawPassword=usrepo2.checkLogin(dto.getUsername());
//        if(!AuthenticPassword.decode(dto.getPassword(),rawPassword))
//            return ("Wrong password");
//        else {
//            String accessToken=token.generateToken(dto.getUsername(),usrepo2.checkRole(dto.getUsername()));
//            String refreshToken=token.generateRefreshToken();
//
//            redis.saveToken(refreshToken,dto.getUsername() , 2592000);
//                return "Success Verify";
//
//        }
//    }
//    public String checkToken(String auth)
//    {
//        String authMain=auth.substring(7);
//        if(token.verifyToken(authMain)!=null)
//        {
//            Authentication abc=SecurityContextHolder.getContext().getAuthentication();
//            log.info(abc.getAuthorities().toString());
//            Jwt userDetail=(Jwt)abc.getPrincipal();
//            log.info(userDetail.getSubject());
//            log.info(userDetail.getClaim("scope"));
//
//            return "ok";
//
//        }
//        else return "false";
//    }
//    @Autowired
//    userFood Menu;
//    public List<Page<Food>> showMenu(int pageNum,int pageSize)
//    {
//        Pageable pageable=PageRequest.of(pageNum,pageSize);
//        return List.of(Menu.findAll(pageable));
//    }
//
//    public String refreshAccesstoken(String accessToken,String refreshToken)
//    {
//        Jws<Claims> claims=token.verifyToken(refreshToken);
//        if(claims!=null)
//        {
//            String username=claims.getBody().getSubject();
//            String role=claims.getBody().get("scope",String.class);
//            return token.generateToken("username","role");
//        }
//        else return "refreshToken is not valid";
//    }
//    public ResponseEntity getuserImage()
//    {
//
//    }
    @Autowired
productRepo repo;
    @Autowired
    productImageRepo productImageRepo;
    @Autowired
    productIngredientRepo productIngredientRepo;

    @Transactional(readOnly = true)
    public ResponseEntity<?> getProductDetail(Long productId) {
        try {
            Product product = repo.findById(productId).orElse(null);
            if (product == null || !Boolean.TRUE.equals(product.getIsActive())) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Không tìm thấy sản phẩm"));
            }

            List<ProductImage> images = productImageRepo.findByProduct_ProductId(productId);
            images.sort((a, b) -> {
                boolean aMain = Boolean.TRUE.equals(a.getIsMain());
                boolean bMain = Boolean.TRUE.equals(b.getIsMain());
                if (aMain == bMain) return 0;
                return aMain ? -1 : 1;
            });
            List<String> imageUrls = images.stream()
                    .map(ProductImage::getImageUrl)
                    .filter(url -> url != null && !url.isBlank())
                    .collect(Collectors.toList());

            List<ProductIngredient> ingredients = productIngredientRepo.findByProductIdWithIngredient(productId);
            List<Map<String, Object>> ingredientList = ingredients.stream().map(pi -> {
                Ingredient ing = pi.getIngredient();
                Map<String, Object> row = new HashMap<>();
                row.put("name", ing != null ? ing.getIngredientName() : "");
                row.put("quantity", pi.getQuantity());
                row.put("unit", pi.getUnit());
                return row;
            }).collect(Collectors.toList());

            int stockQuantity = computeStock(ingredients);

            Map<String, Object> body = new HashMap<>();
            body.put("productId", product.getProductId());
            body.put("productName", product.getProductName());
            body.put("description", product.getDescription() != null ? product.getDescription() : "");
            body.put("price", product.getPrice());
            body.put("rating", product.getRating());
            body.put("quantity", product.getQuantity() != null ? product.getQuantity() : 100);
            body.put("category", product.getCategory() != null ? product.getCategory().getCategoryName() : "");
            body.put("categoryId", product.getCategory() != null ? product.getCategory().getCategoryId() : null);
            body.put("images", imageUrls);
            body.put("imageUrl", imageUrls.isEmpty() ? "" : imageUrls.get(0));
            body.put("stockQuantity", stockQuantity);
            body.put("ingredients", ingredientList);

            return ResponseEntity.ok(body);
        } catch (Exception e) {
            log.error("getProductDetail failed for id={}", productId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Không tải được chi tiết sản phẩm: " + e.getMessage()));
        }
    }

    private int computeStock(List<ProductIngredient> ingredients) {
        if (ingredients == null || ingredients.isEmpty()) {
            return 99;
        }
        int min = Integer.MAX_VALUE;
        for (ProductIngredient pi : ingredients) {
            if (pi.getIngredient() == null || pi.getQuantity() == null || pi.getQuantity() <= 0) {
                continue;
            }
            int available = pi.getIngredient().getStockQuantity() != null
                    ? pi.getIngredient().getStockQuantity() : 0;
            int portions = available / pi.getQuantity();
            min = Math.min(min, portions);
        }
        return min == Integer.MAX_VALUE ? 99 : Math.max(0, min);
    }

    public ResponseEntity getProducts()
{
    try{
        List<IProducts> products =new ArrayList<>();
        products=repo.getProducts();
        return ResponseEntity.status(HttpStatus.OK).body(products);


    } catch (Exception e) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(null);
    }

}
    public ResponseEntity getBanners(String site) {
        try {
            List<Map<String, Object>> banners = bannerRepo.findAll().stream()
                    .filter(b -> Boolean.TRUE.equals(b.getIsActive()))
                    .filter(b -> site == null || site.isBlank()
                            || (b.getBannerSite() != null && b.getBannerSite().equalsIgnoreCase(site)))
                    .sorted((a, b) -> {
                        int pa = a.getPriority() != null ? a.getPriority() : 999;
                        int pb = b.getPriority() != null ? b.getPriority() : 999;
                        return Integer.compare(pa, pb);
                    })
                    .map(this::bannerToMap)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(banners);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    private Map<String, Object> bannerToMap(Banner b) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", b.getBannerId());
        map.put("name", b.getBannerName());
        map.put("site", b.getBannerSite());
        map.put("priority", b.getPriority() != null ? b.getPriority() : 1);
        map.put("active", b.getIsActive());
        map.put("imageUrl", b.getBannerImage());
        map.put("description", b.getDescription());
        return map;
    }
    @Autowired
    promotionRepo promotionRepo;
    public ResponseEntity getAccountVoucher(String accountId)
    {
        try{
            Long id = Long.parseLong(accountId);
            List<Map<String, Object>> vouchers = promotionRepo.findAvailableForAccount(id).stream()
                    .map(p -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("id", p.getPromotionId());
                        map.put("code", p.getCode());
                        map.put("discountPercent", p.getDiscountPercent());
                        map.put("quantity", p.getQuantity());
                        map.put("minOrderAmount", p.getMinOrderAmount() != null ? p.getMinOrderAmount() : 0);
                        map.put("applyToAll", Boolean.TRUE.equals(p.getApplyToAll()));
                        map.put("scope", Boolean.TRUE.equals(p.getApplyToAll()) ? "all" : "selected");
                        map.put("startDate", p.getStartDate() != null ? p.getStartDate().toString() : null);
                        map.put("endDate", p.getEndDate() != null ? p.getEndDate().toString() : null);
                        return map;
                    })
                    .collect(Collectors.toList());
            return ResponseEntity.status(HttpStatus.OK).body(vouchers);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }

    }

    @Autowired
    addressRepo addressRepo;
    public ResponseEntity getAddress(String accountId)
    {
        Long id = Long.parseLong(accountId);
        List<Map<String, Object>> result = addressRepo.findAllByAccountId(id).stream()
                .map(this::addressToMap)
                .collect(Collectors.toList());
        return ResponseEntity.status(HttpStatus.OK).body(result);

    }
    @Transactional
    public ResponseEntity postAddress(String accountId, DtoRequest.UpsertAddressRequest accountDTO) {
        try {
            Long id = Long.parseLong(accountId);
            Account account = accountRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));
            boolean isFirstAddress = addressRepo.findAllByAccountId(id).isEmpty();
            boolean isDefault = Boolean.TRUE.equals(accountDTO.isDefault()) || isFirstAddress;
            if (isDefault) {
                addressRepo.clearAllDefault(id);
            }

            Address address = new Address();
            address.setAccount(account);
            address.setName(accountDTO.name().trim());
            address.setPhone(accountDTO.phone().trim());
            address.setAddress(accountDTO.address().trim());
            address.setIsDefault(isDefault);
            address.setCreatedAt(LocalDateTime.now());
            address = addressRepo.save(address);
            return ResponseEntity.status(HttpStatus.OK).body(addressToMap(address));

        } catch(Exception e)
        {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @Transactional
    public ResponseEntity updateAddress(String accountId, Long addressId, DtoRequest.UpsertAddressRequest accountDTO) {
        Long id = Long.parseLong(accountId);
        Address address = addressRepo.findById(addressId).orElse(null);
        if (address == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Không tìm thấy địa chỉ"));
        }
        if (address.getAccount() == null || !id.equals(address.getAccount().getAccountId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Không có quyền sửa địa chỉ này"));
        }

        address.setName(accountDTO.name().trim());
        address.setPhone(accountDTO.phone().trim());
        address.setAddress(accountDTO.address().trim());
        if (Boolean.TRUE.equals(accountDTO.isDefault())) {
            addressRepo.clearAllDefault(id);
            address.setIsDefault(true);
        } else {
            address.setIsDefault(false);
        }

        address = addressRepo.save(address);
        return ResponseEntity.ok(addressToMap(address));
    }

    @Transactional
    public ResponseEntity updateProfile(String accountId, DtoRequest.UpdateProfileRequest req) {
        Long id = Long.parseLong(accountId);
        Account account = accountRepo.findById(id).orElse(null);
        if (account == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Không tìm thấy tài khoản"));
        }

        String email = req.email().trim().toLowerCase();
        Account emailOwner = accountRepo.findByEmail(email).orElse(null);
        if (emailOwner != null && !emailOwner.getAccountId().equals(id)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Email đã được sử dụng"));
        }

        account.setEmail(email);
        accountRepo.save(account);

        Address address = addressRepo.findDefaultByAccountId(id)
                .orElseGet(() -> addressRepo.findAllByAccountId(id).stream().findFirst().orElseGet(() -> {
                    Address newAddress = new Address();
                    newAddress.setAccount(account);
                    newAddress.setName(account.getUsername());
                    newAddress.setAddress("");
                    newAddress.setCreatedAt(LocalDateTime.now());
                    newAddress.setIsDefault(true);
                    return newAddress;
                }));
        address.setPhone(req.phone().trim());
        if (address.getName() == null || address.getName().isBlank()) {
            address.setName(account.getUsername());
        }
        if (address.getAddress() == null) {
            address.setAddress("");
        }
        address.setIsDefault(true);
        addressRepo.save(address);

        return ResponseEntity.ok(Map.of(
                "message", "Cập nhật thông tin thành công",
                "email", account.getEmail(),
                "phone", address.getPhone()
        ));
    }

    @Transactional
    public ResponseEntity deleteAddress(String accountId, Long addressId) {
        Long id = Long.parseLong(accountId);
        Address address = addressRepo.findById(addressId).orElse(null);
        if (address == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Không tìm thấy địa chỉ"));
        }
        if (address.getAccount() == null || !id.equals(address.getAccount().getAccountId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Không có quyền xóa địa chỉ này"));
        }

        boolean wasDefault = Boolean.TRUE.equals(address.getIsDefault());
        addressRepo.delete(address);
        if (wasDefault) {
            addressRepo.findAllByAccountId(id).stream().findFirst().ifPresent(next -> {
                next.setIsDefault(true);
                addressRepo.save(next);
            });
        }
        return ResponseEntity.ok(Map.of("message", "Đã xóa địa chỉ"));
    }

    private Map<String, Object> addressToMap(Address address) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", address.getAddressId());
        map.put("addressId", address.getAddressId());
        map.put("name", address.getName());
        map.put("phone", address.getPhone());
        map.put("address", address.getAddress());
        map.put("isDefault", Boolean.TRUE.equals(address.getIsDefault()));
        return map;
    }
}
