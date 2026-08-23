package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import dto.FileDto;
import exception.BadRequestException;
import exception.FileTooLargeException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import mapper.FileMapper;
import model.File;
import service.FileService;
import service.impl.FileServiceImpl;
import util.ControllerUtils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

@WebServlet("/api/v1/files/*")
@MultipartConfig(
        maxFileSize = 10L * 1024 * 1024,      // 10 MB на файл
        maxRequestSize = 15L * 1024 * 1024    // 15 MB на весь запрос
)
public class FileServlet extends HttpServlet {

    private final FileService fileService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public FileServlet() {
        this(new FileServiceImpl());
    }

    FileServlet(FileService fileService) {
        this.fileService = fileService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();

        if (Objects.isNull(pathInfo) || pathInfo.equals("/")) {
            List<FileDto> all = fileService.getAll().stream().map(FileMapper.INSTANCE::toDto).toList();
            objectMapper.writeValue(resp.getWriter(), all);
            return;
        }

        String[] parts = pathInfo.split("/");
        if (parts.length == 3 && parts[2].equals("download")) {
            Integer id = Integer.parseInt(parts[1]);
            File file = fileService.getById(id);

            try (InputStream content = fileService.getContentStream(id)) {
                String contentType = getServletContext().getMimeType(file.getName());
                resp.setContentType(contentType != null ? contentType : "application/octet-stream");
                resp.setHeader("Content-Disposition", contentDisposition(file.getName()));
                content.transferTo(resp.getOutputStream());
            }
            return;
        }

        File file = fileService.getById(ControllerUtils.parseId(req));
        objectMapper.writeValue(resp.getWriter(), FileMapper.INSTANCE.toDto(file));
    }

    private static String contentDisposition(String filename) {
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        return "attachment; filename*=UTF-8''" + encoded;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        Part part;
        try {
            part = req.getPart("file");
        } catch (IllegalStateException e) {
            throw new FileTooLargeException("File is too large");
        }

        if (Objects.isNull(part)) {
            throw new BadRequestException("Part 'file' is required");
        }

        Integer userId = ControllerUtils.parseUserId(req);
        FileDto dto = fileService.uploadFile(userId, part.getSubmittedFileName(), part.getInputStream());

        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.setHeader("Location", "/api/v1/files/" + dto.id());
        objectMapper.writeValue(resp.getWriter(), dto);
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        fileService.delete(ControllerUtils.parseId(req));
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
