package nghia0106.Interface;

public interface tokenInterface {
    String generateAccessToken(String username,String role);
    String generateRefreshToken();

    }

