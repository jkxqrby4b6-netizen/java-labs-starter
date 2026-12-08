package edu.course.lab06;
import java.util.List;
import java.util.Optional;
public interface Repository<ID, T> {
    void save(ID id, T item);
    Optional<T> findById(ID id);
    List<T> findAll();
    boolean existsById(ID id);
    boolean deleteById(ID id);
    int count();
}
