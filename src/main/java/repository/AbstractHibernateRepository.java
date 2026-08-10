package repository;

import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public abstract class AbstractHibernateRepository<T, ID> {

    private final Class<T> entityClass;

    protected AbstractHibernateRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    public T add(T entity) {
        return executeInTransaction(session -> {
            session.persist(entity);
            return entity;
        });
    }

    public Optional<T> findById(ID id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            T entity = session.find(entityClass, id);
            return Optional.ofNullable(entity);
        }
    }

    public List<T> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from " + entityClass.getSimpleName(), entityClass).list();
        }
    }

    public boolean update(T entity) {
        return executeInTransaction(session -> {
            session.merge(entity);
            return true;
        });
    }

    public boolean delete(ID id) {
        return executeInTransaction(session -> {
            T entity = session.find(entityClass, id);
            if (Objects.nonNull(entity)) {
                session.remove(entity);
                return true;
            }
            return false;
        });
    }

    protected <R> R executeInTransaction(Function<Session, R> action) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                R result = action.apply(session);
                tx.commit();
                return result;
            } catch (Exception e) {
                if (Objects.nonNull(tx)) tx.rollback();
                throw e;
            }
        }
    }
}
