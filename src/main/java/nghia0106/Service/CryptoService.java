package nghia0106.Service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

@Service
@Slf4j
public class CryptoService {

    private KeyPair rsaKeyPair;

    public CryptoService() throws Exception {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        this.rsaKeyPair = keyGen.generateKeyPair();
        String pvkey=Base64.getEncoder().encodeToString(rsaKeyPair.getPrivate().getEncoded());
        System.out.println(pvkey);
        System.out.println("[HỆ THỐNG] Đã sinh cặp khóa RSA-2048 thành công.");
//
//        String envKey = System.getenv("MY_RSA_PRIVATE_KEY");
//
//        if (envKey != null && !envKey.isEmpty()) {
//            try {
//                byte[] keyBytes = Base64.getDecoder().decode(envKey);
//                PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
//                KeyFactory kf = KeyFactory.getInstance("RSA");
//                this.privateKey = kf.generatePrivate(spec);
//                System.out.println("[HỆ THỐNG] Đã nạp thành công Private Key từ biến môi trường.");
//            } catch (Exception e) {
//                System.out.println("[LỖI] Key trong biến môi trường sai định dạng. Đang sinh mới...");
//                generateAndPrintNewKey();
//            }
//        } else {
//            generateAndPrintNewKey();
//        }



    }

    public String getPrivateKeyBase64() {

        String pvkey=Base64.getEncoder().encodeToString(rsaKeyPair.getPrivate().getEncoded());
        System.out.println(pvkey);
        return pvkey;


    }

    public String[] encryptMessage(String plainText) throws Exception {
        // 1. Sinh khóa phiên AES-256
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(256);
        SecretKey aesKey = keyGen.generateKey();
        System.out.println("DEBUG: Vừa sinh 1 khóa AES mới cho tin nhắn: " + plainText.substring(0, Math.min(5, plainText.length())) + "...");
        System.out.println(aesKey);
        // 2. Mã hóa dữ liệu bằng AES-GCM
        Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, spec);
        byte[] cipherTextBytes = aesCipher.doFinal(plainText.getBytes());

        // 3. Mã hóa khóa AES bằng RSA-OAEP (ÉP SHA-256 CHO CẢ MGF1)
        Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        OAEPParameterSpec oaepSpec = new OAEPParameterSpec(
                "SHA-256",
                "MGF1",
                MGF1ParameterSpec.SHA256, // Đây là điểm mấu chốt để khớp với Browser
                PSource.PSpecified.DEFAULT
        );
        rsaCipher.init(Cipher.ENCRYPT_MODE, rsaKeyPair.getPublic(), oaepSpec);
        byte[] encryptedAesKey = rsaCipher.doFinal(aesKey.getEncoded());

        return new String[]{
                Base64.getEncoder().encodeToString(cipherTextBytes),
                Base64.getEncoder().encodeToString(encryptedAesKey),
                Base64.getEncoder().encodeToString(iv)
        };
    }

    public String decryptMessage(String cipherText, String encryptedAesKey, String iv) throws Exception {
        // 1. Giải mã lấy lại khóa AES (Cũng phải dùng oaepSpec tương tự)
        Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        OAEPParameterSpec oaepSpec = new OAEPParameterSpec(
                "SHA-256",
                "MGF1",
                MGF1ParameterSpec.SHA256,
                PSource.PSpecified.DEFAULT
        );
        rsaCipher.init(Cipher.DECRYPT_MODE, rsaKeyPair.getPrivate(), oaepSpec);

        byte[] decryptedAesKeyBytes = rsaCipher.doFinal(Base64.getDecoder().decode(encryptedAesKey));
        SecretKey aesKey = new SecretKeySpec(decryptedAesKeyBytes, "AES");

        // 2. Giải mã tin nhắn bằng AES-GCM
        Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(128, Base64.getDecoder().decode(iv));
        aesCipher.init(Cipher.DECRYPT_MODE, aesKey, spec);
        byte[] plainTextBytes = aesCipher.doFinal(Base64.getDecoder().decode(cipherText));

        return new String(plainTextBytes);
    }
}