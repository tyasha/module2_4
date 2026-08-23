package repository;

import model.Event;

import java.util.List;

public interface EventRepository extends GenericRepository<Event, Integer> {
    List<Event> findByUserId(Integer userId);
}
