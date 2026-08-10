package util;

import exception.BadRequestException;
import jakarta.servlet.http.HttpServletRequest;

public class ControllerUtils {

    public static Integer parseId(HttpServletRequest request) {
        return Integer.parseInt(request.getPathInfo().substring(1));
    }

    public static Integer parseUserId(HttpServletRequest request) {
        String header = request.getHeader("User-Id");
        if (header == null || header.isBlank()) {
            throw new BadRequestException("Header 'User-Id' is required");
        }
        try {
            return Integer.parseInt(header);
        } catch (NumberFormatException e) {
            throw new BadRequestException("Header 'User-Id' must be a number");
        }
    }
}
