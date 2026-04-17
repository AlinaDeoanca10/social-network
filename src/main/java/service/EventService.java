package service;

import domain.Event;
import domain.User;
import repository.Repository;

import java.util.List;
import java.util.Optional;

public class EventService {
    private final Repository<Long, Event> eventRepo;

    public EventService(Repository<Long, Event> eventRepo) {
        this.eventRepo = eventRepo;
    }

    public void createEvent(Event e) {
        eventRepo.add(e);
    }

    public void subscribeUser(Long eventId, User user) {
        Optional<Event> eventOpt = eventRepo.findById(eventId);
        if (eventOpt.isPresent()) {
            Event event = eventOpt.get();
            event.subscribe(user);

            eventRepo.update(event);
        } else {
            throw new RuntimeException("Evenimentul " + eventId + " nu a fost găsit.");
        }
    }

    public void unsubscribeUser(Long eventId, User u) {
        Optional<Event> eventOpt = eventRepo.findById(eventId);
        if (eventOpt.isPresent()) {
            Event event = eventOpt.get();
            event.unsubscribe(u);

            eventRepo.update(event);
        } else {
            throw new RuntimeException("Evenimentul " + eventId + " nu a fost găsit.");
        }
    }

    public void notifyEvent(Long eventId, String msg) {
        eventRepo.findById(eventId).ifPresent(e -> e.notifySubscribers(msg));
    }
    public void deleteEvent(Long id) {
        if (eventRepo.findById(id).isPresent()) {
            eventRepo.delete(id);
        } else {
            throw new RuntimeException("Evenimentul cu ID-ul " + id + " nu există!");
        }
    }

    public List<Event> getAllEvents() {
        return eventRepo.findAll();
    }
}