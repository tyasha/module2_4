package repository.impl;

import model.Event;
import org.hibernate.Session;
import repository.AbstractHibernateRepository;
import repository.EventRepository;
import util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class EventRepositoryImpl extends AbstractHibernateRepository<Event, Integer> implements EventRepository {

    public EventRepositoryImpl() {
        super(Event.class);
    }

    public Optional<Event> findById(Integer id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
           return session.createQuery("from Event e join fetch e.user " +
                    " join fetch e.file where e.id = ?1", Event.class).setParameter(1, id).uniqueResultOptional();
        }
    }

    public List<Event> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Event e join fetch e.user " +
                    " join fetch e.file", Event.class).list();
        }
    }

    @Override
    public List<Event> findByUserId(Integer userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Event e join fetch e.user " +
                    " join fetch e.file where e.user.id = ?1", Event.class).setParameter(1, userId).list();
        }
    }
}
