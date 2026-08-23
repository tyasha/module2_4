package service;

import model.Event;

import java.util.List;

public interface EventService {
    Event getById(Integer id);
    List<Event> getAll();
    List<Event> getByUserId(Integer userId);
}
