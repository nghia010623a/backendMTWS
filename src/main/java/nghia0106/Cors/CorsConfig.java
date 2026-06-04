// package nghia0106.Cors;

// import java.io.IOException;

// import org.springframework.stereotype.Component;
// import org.springframework.web.filter.OncePerRequestFilter;

// import jakarta.servlet.FilterChain;
// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;

// @Component
// public class CorsConfig extends OncePerRequestFilter {

//     @Override
//     protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
//         response.setHeader(
//             "Access-Control-Allow-Origin",
//             "http://127.0.0.1:5500"
//         );
//         response.setHeader(
//             "Access-Control-Allow-Methods",
//             "POST,PUT,DELETE,OPTIONS"
//         );
//         response.setHeader(
//             "Access-Control-Allow-Headers",
//             "Content-Type, Authorization"
//         );
//         response.setHeader(
//             "Access-Control-Allow-Credentials",
//             "true"
//         );

       

//         filterChain.doFilter(request, response);

//     }
   
    
// }
