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
            if (!req.getRequestURI().endsWith("/download")) {
                resp.setCharacterEncoding("UTF-8");
                resp.setContentType("application/json;charset=UTF-8");
            }
            chain.doFilter(req, resp);
        } catch (NumberFormatException | JsonProcessingException | BadRequestException e) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (ServletException e) {
            writeError(resp, HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, e.getMessage());
        } catch (IOException e) {
            logger.error("I/O failure in request {} {}", req.getMethod(), req.getRequestURI(), e);
            writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Internal server error");
        } catch (InvalidUserReferenceException e) {
            writeError(resp, HttpServletResponse.SC_UNPROCESSABLE_CONTENT, e.getMessage());
        } catch (FileTooLargeException e) {
            writeError(resp, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, e.getMessage());
        } catch (ResourceInUseException e) {
            writeError(resp, HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (NotFoundException e) {
            writeError(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (RuntimeException e) {
            logger.error("Unhandled exception in request {} {}", req.getMethod(), req.getRequestURI(), e);
            writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Internal server error");
        }
    }

    private void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(resp.getWriter(), Map.of(
                "error", message,
                "status", status
        ));
    }
}
