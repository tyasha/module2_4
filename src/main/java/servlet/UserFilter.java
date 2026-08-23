package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebFilter(urlPatterns = {"/api/v1/files/*", "/api/v1/events/*"})
public class UserFilter extends HttpFilter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilter(HttpServletRequest req,
                            HttpServletResponse resp,
                            FilterChain chain) throws IOException, ServletException {

        if (!"POST".equals(req.getMethod())) {
            chain.doFilter(req, resp);
            return;
        }

        String userId = req.getHeader("User-Id");

        if (userId == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.setContentType("application/json;charset=UTF-8");
            objectMapper.writeValue(resp.getWriter(), Map.of(
                    "error", "User-Id header is required",
                    "status", HttpServletResponse.SC_BAD_REQUEST
            ));
        } else {
            chain.doFilter(req, resp);
        }
    }
}
