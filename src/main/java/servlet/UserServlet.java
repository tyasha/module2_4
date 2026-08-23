package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import dto.EventDto;
import dto.UserDto;
import exception.BadRequestException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mapper.EventMapper;
import mapper.UserMapper;
import model.User;
import service.EventService;
import service.UserService;
import service.impl.EventServiceImpl;
import service.impl.UserServiceImpl;
import util.ControllerUtils;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@WebServlet("/api/v1/users/*")
public class UserServlet extends HttpServlet {

    private final UserService userService;
    private final EventService eventService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public UserServlet() {
        this(new UserServiceImpl(), new EventServiceImpl());
    }

    UserServlet(UserService userService, EventService eventService) {
        this.userService = userService;
        this.eventService = eventService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        String pathInfo = req.getPathInfo();

        if (Objects.isNull(pathInfo) || pathInfo.equals("/")) {
            List<UserDto> all = userService.getAll().stream().map(UserMapper.INSTANCE::toDto).toList();
            objectMapper.writeValue(resp.getWriter(), all);
            return;
        }

        String[] parts = pathInfo.split("/");
        if (parts.length == 3 && parts[2].equals("events")) {
            Integer userId = Integer.parseInt(parts[1]);
            userService.getById(userId);
            List<EventDto> events = eventService.getByUserId(userId)
                    .stream()
                    .map(EventMapper.INSTANCE::toDto)
                    .toList();
            objectMapper.writeValue(resp.getWriter(), events);
            return;
        }

        User user = userService.getById(ControllerUtils.parseId(req));
        objectMapper.writeValue(resp.getWriter(), UserMapper.INSTANCE.toDto(user));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDto dto = objectMapper.readValue(req.getReader(), UserDto.class);
        validate(dto);
        User added = userService.add(UserMapper.INSTANCE.toEntity(dto));

        resp.setStatus(HttpServletResponse.SC_CREATED);
        objectMapper.writeValue(resp.getWriter(), UserMapper.INSTANCE.toDto(added));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserDto dto = objectMapper.readValue(req.getReader(), UserDto.class);
        validate(dto);
        User update = userService.update(ControllerUtils.parseId(req), UserMapper.INSTANCE.toEntity(dto));

        resp.setStatus(HttpServletResponse.SC_OK);
        objectMapper.writeValue(resp.getWriter(), UserMapper.INSTANCE.toDto(update));
    }

    private void validate(UserDto dto) {
        if (dto.name() == null || dto.name().isBlank()) {
            throw new BadRequestException("User name must not be blank");
        }
        if (dto.name().length() > 30) {
            throw new BadRequestException("User name must not exceed 30 characters");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        userService.delete(ControllerUtils.parseId(req));
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
