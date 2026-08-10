package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Event;
import model.File;
import model.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import service.EventService;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServletTest {

    @Mock
    private EventService eventService;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;

    private EventServlet eventServlet;
    private StringWriter responseBody;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() throws Exception {
        eventServlet = new EventServlet(eventService);

        responseBody = new StringWriter();
        lenient().when(response.getWriter()).thenReturn(new PrintWriter(responseBody));
    }

    private static Event sampleEvent() {
        return new Event(new User("Yakov"), new File("report.pdf", "/uploads/report.pdf"));
    }

    @Test
    @DisplayName("doGet без id: отдаёт список всех событий")
    void doGet_withoutId_returnsAllEvents() throws Exception {
        when(request.getPathInfo()).thenReturn(null);
        when(eventService.getAll()).thenReturn(List.of(sampleEvent(), sampleEvent()));

        eventServlet.doGet(request, response);

        List<Map<String, Object>> body = objectMapper.readValue(responseBody.toString(), List.class);
        Assertions.assertEquals(2, body.size());
        verify(eventService).getAll();
    }

    @Test
    @DisplayName("doGet с id: отдаёт одно событие")
    void doGet_withId_returnsEventById() throws Exception {
        when(request.getPathInfo()).thenReturn("/5");
        when(eventService.getById(5)).thenReturn(sampleEvent());

        eventServlet.doGet(request, response);

        Map<String, Object> body = objectMapper.readValue(responseBody.toString(), Map.class);
        Assertions.assertEquals("report.pdf", ((Map<String, Object>) body.get("file")).get("name"));
        verify(eventService).getById(5);
    }
}
