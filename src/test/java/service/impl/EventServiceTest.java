package service.impl;

import exception.EventNotFoundException;
import model.Event;
import model.File;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.EventRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    private EventServiceImpl eventService;

    @BeforeEach
    void setUp() {
        eventService = new EventServiceImpl(eventRepository);
    }

    private static Event sampleEvent() {
        return new Event(new User("Yakov"), new File("report.pdf", "/uploads/report.pdf"));
    }

    @Test
    void getById_found() {
        Event event = sampleEvent();
        when(eventRepository.findById(5)).thenReturn(Optional.of(event));

        assertEquals(event, eventService.getById(5));
    }

    @Test
    @DisplayName("getById: события нет → EventNotFoundException")
    void getById_notFound_throwsException() {
        when(eventRepository.findById(5)).thenReturn(Optional.empty());

        assertThrows(EventNotFoundException.class, () -> eventService.getById(5));
    }

    @Test
    void getAll() {
        List<Event> events = List.of(sampleEvent(), sampleEvent());
        when(eventRepository.findAll()).thenReturn(events);

        assertEquals(events, eventService.getAll());
    }
}
