package repository;

import domain.Page;
import domain.Pageable;
import domain.User;

import java.util.List;
import java.util.Optional;

public interface Repository<ID, E> {
    void add(E entity);
    Optional<E> findById(ID id);
    List<E> findAll();

    Page<E> findAll(Pageable pageable);

    void update(E entity);
    void delete(ID id);

}