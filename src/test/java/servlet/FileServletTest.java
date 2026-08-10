package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import dto.FileDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import model.File;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import service.FileService;

import java.io.ByteArrayInputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileServletTest {

    @Mock
    private FileService fileService;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private Part part;

    private FileServlet fileServlet;
    private StringWriter responseBody;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() throws Exception {
        fileServlet = new FileServlet(fileService);

        responseBody = new StringWriter();
        lenient().when(response.getWriter()).thenReturn(new PrintWriter(responseBody));
    }

    private static File sampleFile() {
        return new File("report.pdf", "/uploads/report.pdf");
    }

    @Test
    @DisplayName("doGet без id: отдаёт список всех файлов")
    void doGet_withoutId_returnsAllFiles() throws Exception {
        when(request.getPathInfo()).thenReturn(null);
        when(fileService.getAll()).thenReturn(List.of(sampleFile(), sampleFile()));

        fileServlet.doGet(request, response);

        List<Map<String, Object>> body = objectMapper.readValue(responseBody.toString(), List.class);
        Assertions.assertEquals(2, body.size());
        verify(fileService).getAll();
    }

    @Test
    @DisplayName("doGet с id: отдаёт один файл")
    void doGet_withId_returnsFileById() throws Exception {
        when(request.getPathInfo()).thenReturn("/5");
        when(fileService.getById(5)).thenReturn(sampleFile());

        fileServlet.doGet(request, response);

        Map<String, Object> body = objectMapper.readValue(responseBody.toString(), Map.class);
        Assertions.assertEquals("report.pdf", body.get("name"));
        verify(fileService).getById(5);
    }

    @Test
    @DisplayName("doPost: принимает файл через Part, зовёт fileService.uploadFile и выставляет 201")
    void doPost_uploadsFile_andSetsCreatedStatus() throws Exception {
        when(request.getPart("file")).thenReturn(part);
        when(request.getHeader("User-Id")).thenReturn("1");
        when(part.getSubmittedFileName()).thenReturn("report.pdf");
        when(part.getInputStream()).thenReturn(new ByteArrayInputStream("content".getBytes()));

        FileDto uploadedDto = new FileDto(1, "report.pdf", "uploads/report.pdf");
        when(fileService.uploadFile(eq(1), eq("report.pdf"), any())).thenReturn(uploadedDto);

        fileServlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_CREATED);
        verify(fileService).uploadFile(eq(1), eq("report.pdf"), any());
    }

    @Test
    @DisplayName("doDelete: удаляет файл и выставляет 204")
    void doDelete_deletesFile_andSetsNoContentStatus() throws Exception {
        when(request.getPathInfo()).thenReturn("/5");

        fileServlet.doDelete(request, response);

        verify(fileService).delete(5);
        verify(response).setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
