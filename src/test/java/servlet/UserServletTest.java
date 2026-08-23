package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import service.EventService;
import service.UserService;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServletTest {

    @Mock
    private UserService userService;
    @Mock
    private EventService eventService;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;

    private UserServlet userServlet;
    private StringWriter responseBody;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() throws Exception {
        userServlet = new UserServlet(userService, eventService);

        responseBody = new StringWriter();
        lenient().when(response.getWriter()).thenReturn(new PrintWriter(responseBody));
    }

    @Test
    @DisplayName("doGet без id: отдаёт список всех юзеров")
    void doGet_withoutId_returnsAllUsers() throws Exception {
        when(request.getPathInfo()).thenReturn(null);
        when(userService.getAll()).thenReturn(List.of(new User("Yakov"), new User("Ivan")));

        userServlet.doGet(request, response);

        List<Map<String, Object>> body = objectMapper.readValue(responseBody.toString(), List.class);
        Assertions.assertEquals(2, body.size());
        verify(userService).getAll();
    }

    @Test
    @DisplayName("doGet с id: отдаёт одного юзера")
    void doGet_withId_returnsUserById() throws Exception {
        when(request.getPathInfo()).thenReturn("/5");
        when(userService.getById(5)).thenReturn(new User("Yakov"));

        userServlet.doGet(request, response);

        Map<String, Object> body = objectMapper.readValue(responseBody.toString(), Map.class);
        Assertions.assertEquals("Yakov", body.get("name"));
        verify(userService).getById(5);
    }

    @Test
    @DisplayName("doPost: создаёт юзера и выставляет 201")
    void doPost_createsUser_andSetsCreatedStatus() throws Exception {
        when(request.getReader()).thenReturn(new BufferedReader(new StringReader("{\"name\": \"Yakov\"}")));
        User added = new User("Yakov");
        when(userService.add(any(User.class))).thenReturn(added);

        userServlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_CREATED);
        verify(userService).add(any(User.class));
    }

    @Test
    @DisplayName("doPut: обновляет юзера и выставляет 200")
    void doPut_updatesUser_andSetsOkStatus() throws Exception {
        when(request.getPathInfo()).thenReturn("/5");
        when(request.getReader()).thenReturn(new BufferedReader(new StringReader("{\"name\": \"Updated\"}")));
        when(userService.update(eq(5), any(User.class))).thenReturn(new User("Updated"));

        userServlet.doPut(request, response);

        verify(response).setStatus(HttpServletResponse.SC_OK);
        verify(userService).update(eq(5), any(User.class));
    }

    @Test
    @DisplayName("doDelete: удаляет юзера и выставляет 204")
    void doDelete_deletesUser_andSetsNoContentStatus() throws Exception {
        when(request.getPathInfo()).thenReturn("/5");

        userServlet.doDelete(request, response);

        verify(userService).delete(5);
        verify(response).setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
