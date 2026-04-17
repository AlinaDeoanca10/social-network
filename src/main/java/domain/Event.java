package domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.time.format.DateTimeFormatter;

public class Event extends Entity<Long> {

    private String nume;
    private String description;
    private LocalDateTime date;
    private List<User> subscribers = new ArrayList<>();

    public Event(Long id, String nume, String description, LocalDateTime date) {
        this.setId(id);
        this.nume = nume;
        this.description = description;
        this.date = date;
    }

    public String getNume() {
        return nume;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public List<User> getSubscribers() {
        return subscribers;
    }

    public void subscribe(User user) {
        if (!subscribers.contains(user)) {
            subscribers.add(user);
        }
    }

    public void unsubscribe(User user) {
        subscribers.remove(user);
    }

    public void notifySubscribers(String msg) {
        for (User u : subscribers) {
            System.out.println("[" + nume + "] -> " + u.getUsername() + ": " + msg);
        }
    }


    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String dateStr = (date != null) ? date.format(formatter) : "Dată TBD";

        return getId() + ". " + getNume() + " (" + dateStr + ") - 👥 " + subscribers.size() + " participanți";
    }
}