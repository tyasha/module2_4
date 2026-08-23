package service.impl;

import exception.EventNotFoundException;
import model.Event;
import repository.EventRepository;
import repository.impl.EventRepositoryImpl;
import service.EventService;

import java.util.List;

public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;

    public EventServiceImpl() {
        this.eventRepository = new EventRepositoryImpl();
    }

    EventServiceImpl(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    public Event getById(Integer id) {
        return eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException("Event not found"));
    }

    @Override
    public List<Event> getAll() {
        return eventRepository.findAll();
    }

    @Override
    public List<Event> getByUserId(Integer userId) {
        return eventRepository.findByUserId(userId);
    }
}
