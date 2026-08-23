package servlet;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import exception.BadRequestException;
import exception.FileTooLargeException;
import exception.InvalidUserReferenceException;
import exception.NotFoundException;
import exception.ResourceInUseException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

@WebFilter("/api/v1/*")
public class ExceptionHandlingFilter extends HttpFilter {

    private static final Logger logger = LoggerFactory.getLogger(ExceptionHandlingFilter.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilter(HttpServletRequest req,
                             HttpServletResponse resp,
                             FilterChain chain) throws IOException {
        try {
            req.setCharacterEncoding("UTF-8");
            resp.setCharacterEncoding("UTF-8");
            resp.setContentType("application/json;charset=UTF-8");
            chain.doFilter(req, resp);
        } catch (NumberFormatException | JsonProcessingException | BadRequestException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            objectMapper.writeValue(resp.getWriter(), Map.of(
                    "error", e.getMessage(),
                    "status", HttpServletResponse.SC_BAD_REQUEST
            ));
        } catch (ServletException e) {
            resp.setStatus(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE);
            objectMapper.writeValue(resp.getWriter(), Map.of(
                    "error", e.getMessage(),
                    "status", HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE
            ));
        } catch (IOException e) {
            logger.error("I/O failure in request {} {}", req.getMethod(), req.getRequestURI(), e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            objectMapper.writeValue(resp.getWriter(), Map.of(
                    "error", "Internal server error",
                    "status", HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            ));
        } catch (InvalidUserReferenceException e) {
            resp.setStatus(HttpServletResponse.SC_UNPROCESSABLE_CONTENT);
            objectMapper.writeValue(resp.getWriter(), Map.of(
                    "error", e.getMessage(),
                    "status", HttpServletResponse.SC_UNPROCESSABLE_CONTENT
            ));
        } catch (FileTooLargeException e) {
            resp.setStatus(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            objectMapper.writeValue(resp.getWriter(), Map.of(
                    "error", e.getMessage(),
                    "status", HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE
            ));
        } catch (ResourceInUseException e) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            objectMapper.writeValue(resp.getWriter(), Map.of(
                    "error", e.getMessage(),
                    "status", HttpServletResponse.SC_CONFLICT
            ));
        } catch (NotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            objectMapper.writeValue(resp.getWriter(), Map.of(
                    "error", e.getMessage(),
                    "status", HttpServletResponse.SC_NOT_FOUND
            ));
        } catch (RuntimeException e) {
            logger.error("Unhandled exception in request {} {}", req.getMethod(), req.getRequestURI(), e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            objectMapper.writeValue(resp.getWriter(), Map.of(
                    "error", "Internal server error",
                    "status", HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            ));
        }
    }
}
