package nghia0106.Configuration;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

@Configuration
public class readToken {

    @Autowired
    cookieReader cookieReader;
    public String readToken(HttpServletRequest request,String typeToken)
    {

        return cookieReader.read(request,typeToken);
    }
}
