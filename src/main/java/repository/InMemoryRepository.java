package repository;

import domain.Page;
import domain.Pageable;
import java.util.*;

public class InMemoryRepository<ID, E> implements Repository<ID, E> {
    protected Map<ID, E> storage = new HashMap<>();

    @Override
    public void add(E entity) {
        throw new UnsupportedOperationException("Metoda add() trebuie suprascrisa.");
    }

    @Override
    public Optional<E> findById(ID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<E> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Page<E> findAll(Pageable pageable) {
        throw new UnsupportedOperationException("Metoda findAll(Pageable) trebuie suprascrisa.");
    }

    @Override
    public void update(E entity) {
        throw new UnsupportedOperationException("Metoda update() trebuie suprascrisa.");
    }

    @Override
    public void delete(ID id) {
        storage.remove(id);
    }
}