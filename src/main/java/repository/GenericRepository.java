package repository;

import java.util.List;
import java.util.Optional;

public interface GenericRepository <T,ID>{
    T add(T entity);
    boolean update(T entity);
    boolean delete(ID id);
    Optional<T> findById(ID id);
    List<T> findAll();
}
