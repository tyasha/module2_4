package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import dto.EventDto;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mapper.EventMapper;
import model.Event;
import service.EventService;
import service.impl.EventServiceImpl;
import util.ControllerUtils;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@WebServlet("/api/v1/events/*")
public class EventServlet extends HttpServlet {

    private final EventService eventService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public EventServlet() {
        this(new EventServiceImpl());
    }

    EventServlet(EventService eventService) {
        this.eventService = eventService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();

        if (Objects.isNull(pathInfo) || pathInfo.equals("/")) {
            List<EventDto> all = eventService.getAll()
                    .stream()
                    .map(EventMapper.INSTANCE::toDto)
                    .toList();
            objectMapper.writeValue(resp.getWriter(), all);
            return;
        }

        Event event = eventService.getById(ControllerUtils.parseId(req));
        objectMapper.writeValue(resp.getWriter(), EventMapper.INSTANCE.toDto(event));
    }
}
